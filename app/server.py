"""Local CPEN 221 course site. Serves the lessons and runs the practice tests.

Run: python3 app/server.py   (or double-click start.command)
"""
import json
import os
import re
import shutil
import subprocess
import xml.etree.ElementTree as ET
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from pathlib import Path

from runner import run_check

COURSE = Path(__file__).resolve().parent.parent
PRACTICE = COURSE / "practice"
PORT = 8221
CLASS_RE = re.compile(r"^practice\.[a-z]+\.[A-Za-z0-9]+$")
SESSION_RE = re.compile(r"^[0-9a-f-]{36}$")
CLAUDE = shutil.which("claude") or str(Path.home() / ".local/bin/claude")  # Finder launches have a bare PATH
ORIGINS = (f"http://localhost:{PORT}", f"http://127.0.0.1:{PORT}")


def ask_claude(message, session):
    """Runs Claude Code in the course folder so it uses CLAUDE.md (tutor rules). Read-only tools."""
    cmd = [CLAUDE, "-p", "--output-format", "json", "--allowedTools", "Read,Grep,Glob"]
    if session:
        cmd += ["--resume", session]
    proc = subprocess.run(cmd, input=message, cwd=COURSE, capture_output=True, text=True, timeout=300)
    try:
        out = json.loads(proc.stdout)
    except json.JSONDecodeError:
        return {"ok": False, "error": (proc.stderr or proc.stdout or "Claude gave no answer.")[-1500:]}
    return {"ok": not out.get("is_error"), "reply": out.get("result", ""), "error": out.get("result"), "session": out.get("session_id")}


def parse_results(task, classes):
    """Read JUnit XML for each class. Returns a list of tests, or None if no XML exists."""
    tests, found = [], False
    for cls in classes:
        f = PRACTICE / "build" / "test-results" / task / f"TEST-{cls}.xml"
        if not f.exists():
            continue
        found = True
        for case in ET.parse(f).getroot().iter("testcase"):
            fail = case.find("failure")
            if fail is None:
                fail = case.find("error")
            if fail is not None and (fail.get("message") or "").endswith("UnsupportedOperationException: TODO"):
                fail.set("message", "Not written yet: a method this test calls still throws TODO.")
            tests.append({
                "cls": cls.rsplit(".", 1)[1],
                "name": case.get("name").removesuffix("()"),
                "passed": fail is None,
                "message": None if fail is None else re.sub(r"^org\.opentest4j\.\w+: ", "", fail.get("message") or fail.text or "")[:1500],
            })
    return tests if found else None


def run_tests(task, classes):
    for cls in classes:  # stale XML would hide a compile error
        (PRACTICE / "build" / "test-results" / task / f"TEST-{cls}.xml").unlink(missing_ok=True)
    cmd = ["gradlew.bat" if os.name == "nt" else "./gradlew", task, "--console=plain"]
    for cls in classes:
        cmd += ["--tests", cls]
    proc = subprocess.run(cmd, cwd=PRACTICE, shell=os.name == "nt", capture_output=True, text=True, timeout=300)
    tests = parse_results(task, classes)
    if tests is None:
        out = proc.stdout + proc.stderr
        start = out.find(str(PRACTICE / "src"))  # javac output: from the first error onward
        msg = out[start:].split("\nFAILURE:")[0] if start >= 0 else out[-3000:]
        return {"ok": False, "compileError": msg.replace(str(PRACTICE) + "/", "")[:3000]}
    return {"ok": True, "tests": tests}


class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *a, **kw):
        super().__init__(*a, directory=str(COURSE), **kw)

    def log_message(self, *a):
        pass

    def send_json(self, obj, code=200):
        body = json.dumps(obj).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        self.path = self.path.split("?", 1)[0]
        if self.path in ("/", "/index.html"):
            self.path = "/app/index.html"
        if self.path == "/api/config":
            return self.send_json({"practiceRoot": "/" + PRACTICE.as_posix().lstrip("/")})  # vscode://file/C:/... on Windows
        if not (self.path.startswith("/app/") or self.path.startswith("/lessons/")):
            return self.send_error(404)
        super().do_GET()

    def origin_ok(self):
        """Other websites can't drive the server: every POST/PUT must name our own origin."""
        if self.headers.get("Origin") in ORIGINS:
            return True
        self.send_error(403)
        return False

    def do_POST(self):
        if not self.origin_ok():
            return
        req = json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))))
        if self.path == "/api/ask":
            session = req.get("session") or None
            if session and not SESSION_RE.match(session):
                session = None
            try:
                return self.send_json(ask_claude(str(req.get("message", ""))[:20000], session))
            except subprocess.TimeoutExpired:
                return self.send_json({"ok": False, "error": "Claude took over 5 minutes. Try a smaller question."})
        if self.path == "/api/check":
            return self.send_json(run_check(str(req.get("code", "")), str(req.get("check", "")), str(req.get("mode", ""))))
        if self.path != "/api/run":
            return self.send_error(404)
        try:
            task, classes = req["task"], req["classes"]
            if task not in ("test", "grade") or not classes or not all(CLASS_RE.match(c) for c in classes):
                return self.send_json({"ok": False, "compileError": "Bad test request."}, 400)
            self.send_json(run_tests(task, classes))
        except subprocess.TimeoutExpired:
            self.send_json({"ok": False, "compileError": "Tests ran for 5 minutes and were stopped. Look for an infinite loop or a recursion that never reaches its base case."})


if __name__ == "__main__":
    print(f"CPEN 221 course running at http://localhost:{PORT}  (Ctrl+C to stop)")
    ThreadingHTTPServer(("127.0.0.1", PORT), Handler).serve_forever()
