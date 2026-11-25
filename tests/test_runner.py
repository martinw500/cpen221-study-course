import json
import sys
import threading
import time
import unittest
import urllib.error
import urllib.request
from http.server import ThreadingHTTPServer
from pathlib import Path
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "app"))
import runner  # noqa: E402
from runner import find_java, run_check  # noqa: E402
from server import Handler  # noqa: E402


@unittest.skipIf(find_java() is None, "Java 25 not installed")
class RunnerTests(unittest.TestCase):
    def test_method_mode_pass(self):
        r = run_check("static int sum(int[] a){int t=0;for(int x:a)t+=x;return t;}",
                      'Check.check("sum([1,2,3])", 6, () -> sum(new int[]{1,2,3}));', "method")
        self.assertTrue(r["ok"])
        self.assertEqual(r["cases"][0]["name"], "sum([1,2,3])")

    def test_method_mode_fail_message(self):
        r = run_check("static int sum(int[] a){return 0;}", 'Check.check("sum([1,2,3])", 6, () -> sum(new int[]{1,2,3}));', "method")
        self.assertFalse(r["ok"])
        self.assertEqual(r["cases"][0]["message"], "expected 6, got 0")

    def test_array_message(self):
        r = run_check("static int[] f(){return new int[]{1};}", 'Check.check("f", new int[]{1,2}, () -> f());', "method")
        self.assertEqual(r["cases"][0]["message"], "expected [1, 2], got [1]")

    def test_main_mode_capture(self):
        r = run_check('System.out.println("hi");', 'Check.check("prints hi", "hi\\n", () -> Check.capture(Main::studentMain));', "main")
        self.assertTrue(r["ok"])

    def test_class_mode(self):
        r = run_check("class Box { int v; Box(int v){this.v=v;} }", 'Check.check("v", 3, () -> new Box(3).v);', "class")
        self.assertTrue(r["ok"])

    def test_compile_error_line_is_student_line(self):
        r = run_check("static int f(){\n  return x;\n}", 'Check.check("f", 1, () -> f());', "method")
        self.assertIn("line 2", r["compileError"])
        self.assertNotIn("Main.java", r["compileError"])

    def test_infinite_loop_case_times_out(self):
        t = time.time()
        r = run_check("static int f(){while(true){}}", 'Check.check("f", 1, () -> f());', "method")
        self.assertIn("never finished", r["cases"][0]["message"])
        self.assertLess(time.time() - t, 8)

    def test_exception_is_readable(self):
        r = run_check("static int f(){return 1/0;}", 'Check.check("f", 1, () -> f());', "method")
        self.assertIn("ArithmeticException", r["cases"][0]["message"])

    def test_system_exit(self):
        r = run_check("static int f(){System.exit(0);return 1;}", 'Check.check("f", 1, () -> f());', "method")
        self.assertFalse(r["ok"])
        self.assertIn("stopped early", r["error"])

    def test_imports_hoisted_and_lines_kept(self):
        r = run_check("import java.util.List;\nclass Box { List<Integer> v = List.of(3); }", 'Check.check("v", 3, () -> new Box().v.get(0));', "class")
        self.assertTrue(r["ok"])
        r = run_check("import java.util.List;\n\nstatic int f(){ return x; }", 'import java.util.*;\nCheck.check("f", 1, () -> f());', "method")
        self.assertIn("line 3", r["compileError"])

    def test_big_output_still_parsed(self):
        r = run_check('static int f(){for(int i=0;i<3000;i++)System.out.println("xxxxxxxxxx");return 1;}', 'Check.check("f", 1, () -> f());', "method")
        self.assertTrue(r["ok"])

    def test_print_without_newline(self):
        r = run_check('static int f(){System.out.print("x");return 1;}', 'Check.check("f", 1, () -> f());', "method")
        self.assertTrue(r["ok"])

    def test_non_ascii_message(self):
        r = run_check('static String f(){return "caf\u00e9";}', 'Check.check("f", "x", () -> f());', "method")
        self.assertEqual(r["cases"][0]["message"], "expected x, got caf\u00e9")

    def test_repeat(self):
        r = run_check("static boolean f(){return true;}", 'Check.repeat("race", 50, () -> f(), "lost an update");', "method")
        self.assertEqual(r["cases"][0]["message"], "passed 50 runs")


class MissingJavaTest(unittest.TestCase):
    def test_missing_java(self):
        with mock.patch("runner.find_java", return_value=None):
            self.assertIn("Java 25 not found", run_check("", "", "method")["error"])


class HttpTests(unittest.TestCase):
    def post(self, origin):
        body = json.dumps({"code": "", "check": "", "mode": "method"}).encode()
        req = urllib.request.Request(f"http://127.0.0.1:{self.port}/api/check", body, {"Content-Type": "application/json"})
        if origin:
            req.add_header("Origin", origin)
        try:
            with urllib.request.urlopen(req) as r:
                return r.status
        except urllib.error.HTTPError as e:
            e.close()
            return e.code

    def setUp(self):
        self.srv = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        self.port = self.srv.server_address[1]
        threading.Thread(target=self.srv.serve_forever, daemon=True).start()
        self.addCleanup(self.srv.server_close)
        self.addCleanup(self.srv.shutdown)

    def test_missing_origin_forbidden(self):
        self.assertEqual(self.post(None), 403)

    def test_foreign_origin_forbidden(self):
        self.assertEqual(self.post("http://evil.example"), 403)

    def test_good_origin(self):
        self.assertEqual(self.post("http://localhost:8221"), 200)


if __name__ == "__main__":
    unittest.main()
