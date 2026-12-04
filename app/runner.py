"""Compiles and runs a student's Java against a check, using the Java 25 source launcher."""
import functools
import glob
import os
import re
import shutil
import subprocess
import tempfile
from pathlib import Path

HARNESS = (Path(__file__).parent / "Check.java").read_text(encoding="utf-8")
CAP = 20000
NO_JAVA = "Java 25 not found. Install JDK 25 (https://adoptium.net) and restart the course."


def _major(java):
    try:
        out = subprocess.run([java, "-version"], capture_output=True, text=True, timeout=10)
    except (OSError, subprocess.TimeoutExpired):
        return 0
    m = re.search(r'version "(\d+)', out.stderr + out.stdout)
    return int(m[1]) if m else 0


@functools.cache
def find_java():
    """First java that really is version 25+ (macOS /usr/bin/java is a stub even with no JDK)."""
    cands = []
    if os.environ.get("JAVA_HOME"):
        cands.append(str(Path(os.environ["JAVA_HOME"]) / "bin" / "java"))
    cands.append(shutil.which("java"))
    try:
        home = subprocess.run(["/usr/libexec/java_home", "-v", "25"], capture_output=True, text=True, timeout=10).stdout.strip()
        cands.append(home and str(Path(home) / "bin" / "java"))
    except (OSError, subprocess.TimeoutExpired):
        pass
    cands += glob.glob("/Library/Java/JavaVirtualMachines/*/Contents/Home/bin/java")
    cands += glob.glob("/opt/homebrew/opt/openjdk*/bin/java") + glob.glob("/usr/local/opt/openjdk*/bin/java")
    cands += glob.glob("/usr/lib/jvm/*/bin/java")  # Linux: an older default Java can hide a newly installed 25
    cands += glob.glob(r"C:\Program Files\Eclipse Adoptium\*\bin\java.exe") + glob.glob(r"C:\Program Files\Java\*\bin\java.exe")
    cands += glob.glob(r"C:\Program Files\Microsoft\jdk-*\bin\java.exe")
    return next((c for c in cands if c and _major(c) >= 25), None)


def _unesc(s):
    return re.sub(r"\\(.)", lambda m: {"t": "\t", "n": "\n"}.get(m[1], m[1]), s)


def hoist_imports(code):
    """Leading import lines -> (code with them blanked so line numbers hold, list of imports)."""
    lines, imports = code.split("\n"), []
    for i, line in enumerate(lines):
        if line.strip().startswith("import "):
            imports.append(line.strip())
            lines[i] = ""
        elif line.strip():
            break
    return "\n".join(lines), imports


def build_source(code, check, mode):
    """Returns (Main.java text, number of lines before the student's first line)."""
    code, imp1 = hoist_imports(code)
    check, imp2 = hoist_imports(check)
    top = " ".join(imp1 + imp2) + " "  # same line as the class so line numbers don't shift
    if mode == "method":
        head, tail = "public class Main {\n", f"\npublic static void main(String[] a) {{\n{check}\nCheck.end();\n}}\n}}\n{HARNESS}\n"
    elif mode == "main":
        head = f"public class Main {{\npublic static void main(String[] a) {{\n{check}\nCheck.end();\n}}\nstatic void studentMain() {{\n"
        tail = f"\n}}\n}}\n{HARNESS}\n"
    elif mode == "class":
        head = f"public class Main {{\npublic static void main(String[] a) {{\n{check}\nCheck.end();\n}}\n}}\n{HARNESS}\n"
        tail = ""
    else:
        raise ValueError(f"unknown mode {mode!r}")
    return top + head + code + tail, head.count("\n")


def run_check(code, check, mode):
    result = {"ok": False, "cases": [], "compileError": None, "error": None}
    java = find_java()
    if java is None:
        result["error"] = NO_JAVA
        return result
    try:
        src, offset = build_source(code, check, mode)
    except ValueError as e:
        result["error"] = str(e)
        return result
    with tempfile.TemporaryDirectory() as tmp:
        (Path(tmp) / "Main.java").write_text(src, encoding="utf-8")
        try:
            # ponytail: output is capped after the run, so a huge print loop still fills memory for up to 10 s.
            proc = subprocess.run([java, "-Dstdout.encoding=UTF-8", "Main.java"], cwd=tmp, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=10)
        except subprocess.TimeoutExpired:
            result["error"] = "Your program ran for over 10 seconds and was stopped. Look for an infinite loop."
            return result
    out, err = proc.stdout, proc.stderr  # parse everything, cap only what is returned
    lines = out.split("\n")
    for line in lines:
        if line.startswith("@@CASE\t"):
            _, status, name, msg = (line.split("\t", 3) + [""])[:4]
            result["cases"].append({"name": _unesc(name), "passed": status == "pass", "message": _unesc(msg)[:CAP]})
    if "@@END" in lines:
        result["ok"] = bool(result["cases"]) and all(c["passed"] for c in result["cases"])
    elif "error: compilation failed" in err:
        result["compileError"] = re.sub(r"Main\.java:(\d+)", lambda m: f"line {int(m[1]) - offset}", err)[:CAP]
    else:
        result["error"] = "Your program stopped early (System.exit or a crash)." + (f"\n{err[:CAP]}" if err else "")
    return result
