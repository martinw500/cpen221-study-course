# Step-by-step Course Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn the course site into a CodeHS / Khan Academy style course: short step-by-step lessons, coding checks on the page, official course practice. Rebuild Module 4 first, then Modules 0 to 3.

**Architecture:** The Python stdlib server gains `/api/check`, which runs student Java with the single-file launcher plus an injected `Check` harness, and `/api/file` for embedded editing of Gradle exercise stubs. The front end gets a pure parsing module (`app/parse.js`, tested with `node --test`), a vendored CodeMirror 5 editor, units in `course.json`, and step-by-step unlocking. Content is produced by an agent pipeline (Opus outline and model lesson, Sonnet/Opus writers, `tools/validate.py`, a Haiku fresh student, an Opus xhigh reviewer).

**Tech Stack:** Python 3 stdlib (`unittest`), vanilla JS (Node built-in test runner for pure functions), CodeMirror 5.65.18 (vendored), Java 25 single-file launcher, existing Gradle/JUnit 6 project.

**Spec:** `docs/superpowers/specs/2026-11-25-step-by-step-course-design.md`

## Global Constraints

- No build step and no npm dependencies. Third-party JS/CSS goes in `app/vendor/` as plain files.
- The server binds to `127.0.0.1:8221`. Every `POST`/`PUT` must carry `Origin` equal to `http://localhost:8221` or `http://127.0.0.1:8221`. A missing Origin gets a 403.
- Must work on macOS and Windows: no shell-only commands in the server; use `gradlew.bat` with `os.name == "nt"`.
- Each check run has a 10 s hard timeout and a 3 s per-case timeout. Output is capped at 20,000 chars.
- Lessons: one idea each, about 10 to 15 minutes, `## Step N: ...` sections, at least 2 `code` blocks and at least 1 `quiz` block, with coding at least half of all checks. Ends with "Put it together" and a Recap.
- Any course material is in scope, every quiz and lab included (the professor OK'd it for this study guide). Use question text, never the student's own submissions or scores.
- Official questions (PR1 to PR4, QZ1 to QZ3, reading questions, LB1 to LB8) are mixed with new questions: official ones are used inside steps where they fit, and the rest go in a "Course practice" lesson per unit, labelled `From PR4.2` / `From Lab 6`.
- A lesson ships only when every rubric criterion in `docs/teaching-rubric.md` scores 4 or higher.
- Push to GitHub only when the student says to. The repo was private at first (the professor's condition). Changed 2026-12-02: the professor asked for it to be public.

## Review Focus

1. A student's infinite loop or deadlock: that case reports "never finished (infinite loop or deadlock?)" within about 3 s, and the server keeps serving other requests. Test in Task 1.
2. A compile error: the reported line numbers match the line in the student's editor, not the generated file. Test in Task 1.
3. Student code that calls `System.exit` or throws: a readable failure for that case, never a blank result. Test in Task 1.
4. The server launched from Finder (bare PATH) with no `java` on PATH: Java is found via `JAVA_HOME` or the usual install dirs; if absent, `/api/check` returns `{"ok": false, "error": "Java 25 not found..."}` and the page shows it. Test in Task 1.
5. Path tricks on `/api/file` (`../`, absolute paths, backslashes, non-`.java`, symlinks): rejected with 400, and the file is untouched. Test in Task 2.

---

### Task 1: Java runner and `/api/check`

**Files:**
- Create: `app/runner.py`, `app/Check.java` (the harness source, read as text and injected), `tests/test_runner.py`
- Modify: `app/server.py` (route `POST /api/check`; require Origin on every POST/PUT)

**Interfaces:**
- Produces: `find_java() -> str | None`
- Produces: `run_check(code: str, check: str, mode: str) -> dict` with result `{"ok": bool, "cases": [{"name": str, "passed": bool, "message": str}], "compileError": str | None, "error": str | None}`. `ok` is true when it compiled and every case passed.
- Produces: HTTP `POST /api/check` with body `{"code", "check", "mode"}`, returning the `run_check` dict.
- Produces, in the Java harness `Check`:
  - `static void check(String name, Object expected, java.util.function.Supplier<Object> actual)`: compares with `Objects.deepEquals`. On a mismatch the message is `expected <X>, got <Y>`, formatting arrays with `Arrays.deepToString`.
  - `static String capture(Runnable r)`: captures `System.out` while `r` runs and returns the text.
  - `static void repeat(String name, int times, java.util.function.BooleanSupplier trial, String failMessage)`: passes only if every trial returns true. The pass message is `passed <times> runs`.
- Wire format, one line per case on stdout: `@@CASE\t{pass|fail}\t{name}\t{message}`, with `\t`, `\n` and `\\` escaped. The last line is `@@END`. A missing `@@END` without a timeout means: "Your program stopped early (System.exit or a crash)."
- Generated file layout (`Main.java` in a fresh temp dir): `public class Main { [mode=method: student code here] public static void main(String[] a) { [check code] Check.end(); } [mode=main: static void studentMain() { student code }] }`, then the harness, then (`mode=class`) the student's top-level classes. The server records the first student line's offset and rewrites `Main.java:N` in javac output to `line N-offset`.

- [ ] **Step 1: Write failing tests in `tests/test_runner.py`** (unittest, skip all if `find_java()` is None)

```python
def test_method_mode_pass(self):
    r = run_check("static int sum(int[] a){int t=0;for(int x:a)t+=x;return t;}",
                  'Check.check("sum([1,2,3])", 6, () -> sum(new int[]{1,2,3}));', "method")
    self.assertTrue(r["ok"]); self.assertEqual(r["cases"][0]["name"], "sum([1,2,3])")
def test_method_mode_fail_message(self):
    r = run_check("static int sum(int[] a){return 0;}", 'Check.check("sum([1,2,3])", 6, () -> sum(new int[]{1,2,3}));', "method")
    self.assertFalse(r["ok"]); self.assertEqual(r["cases"][0]["message"], "expected 6, got 0")
def test_main_mode_capture(self):
    r = run_check('System.out.println("hi");', 'Check.check("prints hi", "hi\\n", () -> Check.capture(Main::studentMain));', "main")
    self.assertTrue(r["ok"])
def test_class_mode(self):
    r = run_check("class Box { int v; Box(int v){this.v=v;} }", 'Check.check("v", 3, () -> new Box(3).v);', "class")
    self.assertTrue(r["ok"])
def test_compile_error_line_is_student_line(self):
    r = run_check("static int f(){\n  return x;\n}", 'Check.check("f", 1, () -> f());', "method")
    self.assertIn("line 2", r["compileError"]); self.assertNotIn("Main.java", r["compileError"])
def test_infinite_loop_case_times_out(self):
    t = time.time()
    r = run_check("static int f(){while(true){}}", 'Check.check("f", 1, () -> f());', "method")
    self.assertIn("never finished", r["cases"][0]["message"]); self.assertLess(time.time() - t, 8)
def test_exception_is_readable(self):
    r = run_check("static int f(){return 1/0;}", 'Check.check("f", 1, () -> f());', "method")
    self.assertIn("ArithmeticException", r["cases"][0]["message"])
def test_system_exit(self):
    r = run_check("static int f(){System.exit(0);return 1;}", 'Check.check("f", 1, () -> f());', "method")
    self.assertFalse(r["ok"]); self.assertIn("stopped early", r["error"])
def test_repeat(self):
    r = run_check("static boolean f(){return true;}", 'Check.repeat("race", 50, () -> f(), "lost an update");', "method")
    self.assertEqual(r["cases"][0]["message"], "passed 50 runs")
def test_missing_java(self):
    with mock.patch("runner.find_java", return_value=None):
        self.assertIn("Java 25 not found", run_check("", "", "method")["error"])
```

Also add an HTTP test: start `ThreadingHTTPServer(("127.0.0.1", 0), Handler)` in a thread. `POST /api/check` with no Origin returns 403. With `Origin: http://localhost:8221` it returns 200.

- [ ] **Step 2: Run, expect failure.** `python3 -m unittest tests/test_runner.py -v` should fail with `ModuleNotFoundError: runner`.
- [ ] **Step 3: Implement `app/Check.java`, `app/runner.py`, and the server route.** `find_java` order: `$JAVA_HOME/bin/java`, `shutil.which("java")`, `/usr/libexec/java_home -v 25` (macOS), `/Library/Java/JavaVirtualMachines/*/Contents/Home/bin/java`, `C:\Program Files\Eclipse Adoptium\*\bin\java.exe`. Run with `subprocess.run([java, "Main.java"], cwd=tmpdir, timeout=10)`. The per-case timeout lives in the harness: each case runs on a daemon thread with `join(3000)`. On a timeout the harness prints the fail line and `@@END`, then calls `Runtime.getRuntime().halt(0)`. Move `server.py`'s existing `ask_claude`-style Origin check so it applies to all POST/PUT and rejects a missing header.
- [ ] **Step 4: Run, expect pass.** `python3 -m unittest tests/test_runner.py -v` should show all tests OK.
- [ ] **Step 5: Commit** with `git add app/runner.py app/Check.java app/server.py tests/test_runner.py && git commit -m "feat: run coding checks on the page"`

### Task 2: `/api/file` for embedded Gradle exercises

**Files:**
- Modify: `app/server.py`
- Test: `tests/test_files.py`

**Interfaces:**
- Produces: `safe_practice_path(rel: str) -> Path | None`. It returns the resolved path only if the target is an existing `.java` file strictly inside `PRACTICE/src/main/java/practice/` after `resolve()`, which rejects symlinks escaping that folder.
- Produces: `GET /api/file?path=<rel to practice/>` returning `{"path", "text"}`; `PUT /api/file` with `{"path", "text"}` returning `{"ok": true}`; `POST /api/file/reset` with `{"path"}` returning `{"ok": true, "text": <git HEAD version>}`. A bad path gets 400 `{"ok": false, "error": "Bad path."}`.

- [ ] **Step 1: Write failing tests.** `safe_practice_path` accepts `src/main/java/practice/streams/Tracks.java`. It returns `None` for `../app/server.py`, `/etc/passwd`, `src\\main\\..\\..\\..\\app\\server.py`, `src/main/java/practice/streams/README.md`, a symlink inside the folder pointing outside it (create it in a temp copy), and a missing file. Over HTTP: a PUT with a bad path returns 400 and leaves the file unchanged; a PUT then a GET round-trips the text; reset restores the `git show HEAD:practice/<path>` content.
- [ ] **Step 2: Run, expect failure.** `python3 -m unittest tests/test_files.py -v`
- [ ] **Step 3: Implement.** Reset uses `subprocess.run(["git", "show", f"HEAD:practice/{rel}"], cwd=COURSE)`.
- [ ] **Step 4: Run, expect pass.**
- [ ] **Step 5: Commit** with message `feat: edit exercise files from the page`.

### Task 3: Pure parsing module

**Files:**
- Create: `app/parse.js` (loaded by a `<script>` tag before `app.js`; also `module.exports` when `typeof module !== "undefined"`), `tests/parse.test.js`
- Modify: `app/app.js` (remove `parseQuiz`/`parseKV` and use the ones in `parse.js`), `app/index.html` (script tag)

**Interfaces:**
- Produces: `parseQuiz(text) -> {q, opts: [{text, right, why}], accept: string[], why: string, hints: string[]}`. An option line `- [ ] text :: reason` splits into `text` and `why`. `hint: ...` lines go into `hints`.
- Produces: `parseCode(text) -> {title, mode, prompt, hints: string[], starter, check, solution, starterPasses: boolean}`. In the block format, `title:`, `mode:` (`method` | `main` | `class`, default `method`), `hint:` and `starter: passes` are key lines. `~~~starter`, `~~~check` and `~~~solution` are fenced sections. Every other line is prompt Markdown, including `~~~java` blocks.
- Produces: `flattenCourse(course) -> [{id, title, module, unit: string | null, stepped: boolean}]`. A module has either `lessons` (old format, `stepped: false`) or `units: [{title, lessons}]` (`stepped: true`).

- [ ] **Step 1: Write failing tests** (`node --test tests/parse.test.js`). Cover a quiz option with `::`; a code block with all sections plus a `~~~java` block inside the prompt that stays in `prompt`; mode defaulting to `method`; `starter: passes`; and `flattenCourse` on a mixed course with one old module and one unit module.
- [ ] **Step 2: Run, expect failure.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run, expect pass.** Load the site and confirm the old lessons still render (`m1-exceptions`, quizzes still work).
- [ ] **Step 5: Commit** with message `refactor: pure lesson parsing with tests`.

### Task 4: Editor and `code` block UI

**Files:**
- Create: `app/vendor/codemirror.min.js`, `app/vendor/codemirror.min.css`, `app/vendor/clike.min.js` (from `https://cdnjs.cloudflare.com/ajax/libs/codemirror/5.65.18/`)
- Modify: `app/app.js`, `app/index.html`, `app/style.css`

**Interfaces:**
- Consumes: `parseCode`, `POST /api/check`, and `/api/file` (Tasks 1 to 3).
- Produces: `mountCode(el, block, key)`. The editor is CodeMirror with `mode: "text/x-java"`, and the code is saved to `localStorage["code:"+key]` on change. **Check** posts to the server and renders one row per case (✓/✗, name, message), or the compile error. After each failed check the next hint is revealed. A **Show solution** button appears after 2 failed checks or a pass. **Reset** returns the editor to the starter. A pass sets `state.quiz[key] = true`.
- Produces: in `mountExercise`, an embedded CodeMirror on the stub. It is loaded via GET, saved via PUT before each test run, and reloaded on `window` focus if not dirty. It has a **Reset to starter** button. "Open in VS Code" becomes a quiet secondary link.
- Produces: quiz feedback. A wrong pick shows that option's `why`; typed answers reveal `hints` one at a time.

- [ ] **Step 1: Vendor the files** and verify they load (no console errors on `/#/m1-exceptions`).
- [ ] **Step 2: Implement.**
- [ ] **Step 3: Browser check with Playwright.** Add a temporary `lessons/_demo.md` with one code block in each mode. Confirm a wrong answer shows ✗ with the message, a right answer shows ✓, an infinite loop shows "never finished", the hint appears after a fail, and the code survives a reload. On an exercise, edit the stub in the page, run quick tests, and confirm the file changed on disk. Delete `_demo.md` afterwards.
- [ ] **Step 4: Commit** with message `feat: code editor and coding checks on the page`.

### Task 5: Units sidebar and step unlocking

**Files:**
- Modify: `app/app.js`, `app/style.css`

**Interfaces:**
- Consumes: `flattenCourse` (Task 3).
- Produces: a sidebar where each module is a `<details>`, `open` only for the current lesson's module. Unit lessons are listed under a unit heading showing `done/total`.
- Produces: for `stepped` lessons, the rendered article is split at each `h2`. Sections after `state.step[id]` (default 0) are hidden. Once every practice block in the visible last section is solved or skipped, a **Continue** button reveals the next section and saves `state.step[id]`. Each practice block gets **Skip**, enabled after one attempt. Old lessons are unchanged.
- Produces: "done" for a stepped lesson means every `quiz` and `code` key in it is solved.

- [ ] **Step 1: Implement** against a temporary 3-step `lessons/_demo.md` added to a unit module in `course.json`.
- [ ] **Step 2: Playwright check.** Only step 1 is visible at first. Continue appears after a solve. Skip appears after a wrong try. The step position survives a reload. The sidebar collapses other modules. Old lessons are still fully visible. Remove the demo.
- [ ] **Step 3: Commit** with message `feat: units and step-by-step lessons`.

### Task 6: Validator

**Files:**
- Create: `tools/validate.py`, `tests/test_validate.py`

**Interfaces:**
- Consumes: `runner.run_check` (Task 1). Python parsing mirrors `parseCode`/`parseQuiz`.
- Produces: the CLI `python3 tools/validate.py [lesson ids...]`, which prints one line per problem (`<id>: <block #>: <problem>`) and exits 1 on any problem. Checks:
  1. Each `code` solution passes. Its starter fails unless `starter: passes`. Blocks containing `Check.repeat` run 3 times, and any differing result is reported as "flaky".
  2. Each `quiz` has an explanation. A multiple-choice quiz has at least one `[x]`. A typed quiz has at least one `=`.
  3. Stepped lessons have at least 2 `code` blocks, at least 1 `quiz`, `code` ≥ half of all checks, and `## Step` headings.
  4. Every video id returns HTTP 200 from `https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=<id>&format=json`.
  5. `exercise` blocks: in a temp copy of `practice/`, solutions over stubs pass `./gradlew grade --tests <grade>`, and the stubs fail.
  6. No student submission text: flag any lesson line that matches a line under a `Score:`/submission section of `../study-kit/CPEN221-prairielearn.md`.
- [ ] **Step 1: Write failing tests** with fixture lessons in `tests/fixtures/`: one good lesson that passes, and one bad lesson with a passing starter, a failing solution, a quiz without an explanation and a copied submission line. All four bad cases must be reported.
- [ ] **Step 2: Run, expect failure. Step 3: Implement. Step 4: Run, expect pass.**
- [ ] **Step 5: Commit** with message `feat: lesson validator`.

### Task 7: Rubric, agent prompts, docs

**Files:**
- Create: `docs/teaching-rubric.md` (the 9 criteria from the spec, each with what 2, 4 and 5 look like), `docs/pipeline/writer.md`, `docs/pipeline/fresh-student.md`, `docs/pipeline/reviewer.md`
- Modify: `CLAUDE.md` ("How the course is built": the new `code` block and `::`/`hint:` syntax, units and steps; replace "Building new lessons" with the pipeline and point to the rubric), `README.md` (coding checks on the page; VS Code is optional)

**Interfaces:**
- Produces: prompt templates with `{{LESSON_ID}}`, `{{OUTLINE_ENTRY}}`, `{{SOURCES}}` and `{{MODEL_LESSON}}` placeholders.
  - The writer prompt includes the block syntax, the lesson shape, the Global Constraints, the course-practice rules, and "run `python3 tools/validate.py {{LESSON_ID}}` until clean".
  - The fresh-student prompt says: "you are a beginner who has only done the earlier lessons; answer every check before reading its answer; report confusing spots, things used before being taught, checks you could not recover from; score nothing".
  - The reviewer prompt says: score each rubric criterion 1 to 5 with a reason, fix anything below 4 directly, re-run the validator, and output a score table.
- [ ] **Step 1: Write the files. Step 2: Commit** with message `docs: rubric and lesson pipeline`.

### Task 8: Module 4 outline (gate: the student approves)

**Files:** Create `docs/outlines/m4.md`

- [ ] **Step 1: Write the outline (Opus).** It has units such as Threads, Fork-join, Shared memory and locks, Networking, and Module review. Each unit lists 3 to 6 lessons with an id (`m4-threads-1`), a title, one learning goal, the source sections in `../study-kit/` (textbook chapter, slides, tutorial), video picks, which existing `practice/` exercises are reused, and the PR / QZ / reading / LB questions for its Course practice lesson. Mark which units get Opus writers (shared memory and locks at least).
- [ ] **Step 2: Show the student the outline and wait for approval.** Commit with message `docs: module 4 outline`.

### Task 9: Model lesson (gate: the student approves)

**Files:** Create `lessons/m4-threads-1.md`. Modify `lessons/course.json` (Module 4 becomes units; old Module 4 lessons stay listed until Task 10 finishes).

- [ ] **Step 1: Write it (Opus) to the rubric.** It must pass `python3 tools/validate.py m4-threads-1`.
- [ ] **Step 2: Run the fresh-student agent (Haiku) on it, then fix what confused it.**
- [ ] **Step 3: Ask the student to do the lesson on the site and say what to change.** Iterate. When they approve, copy its path into `{{MODEL_LESSON}}` in `docs/pipeline/writer.md` and commit with message `content: model lesson m4-threads-1`.

### Task 10: Module 4 fan-out

**Files:** Create `lessons/m4-*.md` per the outline, plus any new `practice/` stubs, tests and solutions. Delete the old `lessons/m4-threads.md`, `m4-forkjoin.md`, `m4-review.md`, `m4-network.md`, `m4-shared-memory.md` and `m4-practice.md`. Modify `lessons/course.json`.

- [ ] **Step 1: Dispatch writers in parallel**, one agent per unit, using `docs/pipeline/writer.md`. Sonnet by default; Opus where the outline marks a unit hard.
- [ ] **Step 2: Run `python3 tools/validate.py` on all Module 4 lessons.** It must be clean.
- [ ] **Step 3: Run the fresh student (Haiku)** on each lesson in course order. Collect the reports.
- [ ] **Step 4: Run the reviewer (Opus, xhigh)** on each lesson with its report. It must score 4 or higher on every criterion; a lesson needing a rewrite goes back to Step 1. Run the validator again.
- [ ] **Step 5: Integrate.** Update `course.json`, delete the old files, and check every lesson on the site with Playwright (no console errors, steps unlock). The student spot-checks. Commit with message `content: module 4 rebuilt`.

### Task 11: Modules 0, 1, 2, 3 (in that order)

For each module N: Task 8 (outline `docs/outlines/mN.md`, student approval), then Task 10 (fan-out, validate, fresh student, reviewer, integrate). Hard units for Opus writers: rep invariants and abstraction functions, subtyping, and recursive data types. Commit each module separately, with message `content: module N rebuilt`.
