import json
import sys
import tempfile
import threading
import unittest
import urllib.error
import urllib.request
from http.server import ThreadingHTTPServer
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "app"))
from server import Handler, PRACTICE, safe_practice_path  # noqa: E402

REL = "src/main/java/practice/streams/Tracks.java"
ORIGIN = {"Origin": "http://localhost:8221"}


class PathTests(unittest.TestCase):
    def test_good_path(self):
        self.assertEqual(safe_practice_path(REL), (PRACTICE / REL).resolve())
        test_rel = "src/test/java/practice/specs/PostageTest.java"
        self.assertEqual(safe_practice_path(test_rel), (PRACTICE / test_rel).resolve())

    def test_bad_paths(self):
        for rel in ["../app/server.py", "/etc/passwd", "src\\main\\..\\..\\..\\app\\server.py",
                    "src/main/java/practice/streams/README.md", "src/main/java/practice/streams/Nope.java", ""]:
            self.assertIsNone(safe_practice_path(rel), rel)

    def test_symlink_out_is_rejected(self):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d)
            pkg = root / "src/main/java/practice/x"
            pkg.mkdir(parents=True)
            (root / "secret.java").write_text("x")
            (pkg / "Evil.java").symlink_to(root / "secret.java")
            (pkg / "Ok.java").write_text("x")
            self.assertIsNone(safe_practice_path("src/main/java/practice/x/Evil.java", root))
            self.assertIsNotNone(safe_practice_path("src/main/java/practice/x/Ok.java", root))


class HttpTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.srv = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        cls.base = f"http://127.0.0.1:{cls.srv.server_port}"
        threading.Thread(target=cls.srv.serve_forever, daemon=True).start()

    @classmethod
    def tearDownClass(cls):
        cls.srv.shutdown()
        cls.srv.server_close()

    def call(self, method, url, body=None, headers=ORIGIN):
        data = json.dumps(body).encode() if body is not None else None
        req = urllib.request.Request(self.base + url, data=data, method=method, headers=headers)
        try:
            with urllib.request.urlopen(req) as r:
                return r.status, json.loads(r.read())
        except urllib.error.HTTPError as e:
            raw = e.read()
            e.close()
            return e.code, json.loads(raw) if raw[:1] == b"{" else None

    def setUp(self):
        self.file = PRACTICE / REL
        self.orig = self.file.read_bytes()
        self.addCleanup(self.file.write_bytes, self.orig)

    def test_bad_put_leaves_files_alone(self):
        code, body = self.call("PUT", "/api/file", {"path": "../app/server.py", "text": "x"})
        self.assertEqual((code, body), (400, {"ok": False, "error": "Bad path."}))
        self.assertEqual(self.file.read_bytes(), self.orig)

    def test_put_get_round_trip(self):
        self.assertEqual(self.call("PUT", "/api/file", {"path": REL, "text": "// hi\n"}), (200, {"ok": True}))
        self.assertEqual(self.call("GET", "/api/file?path=" + REL), (200, {"path": REL, "text": "// hi\n"}))

    def test_get_bad_path(self):
        self.assertEqual(self.call("GET", "/api/file?path=../app/server.py")[0], 400)

    def test_reset_restores_head(self):
        self.call("PUT", "/api/file", {"path": REL, "text": "junk"})
        code, body = self.call("POST", "/api/file/reset", {"path": REL})
        self.assertEqual(code, 200)
        self.assertEqual(body["text"], self.orig.decode())
        self.assertEqual(self.file.read_bytes(), self.orig)

    def test_put_without_origin_is_403(self):
        self.assertEqual(self.call("PUT", "/api/file", {"path": REL, "text": "x"}, headers={})[0], 403)
        self.assertEqual(self.file.read_bytes(), self.orig)


if __name__ == "__main__":
    unittest.main()
