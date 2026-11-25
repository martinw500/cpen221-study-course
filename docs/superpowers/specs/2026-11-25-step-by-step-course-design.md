# Step-by-step course: CodeHS / Khan Academy style

Date: 2026-11-25. Status: approved.

## Why

The course site works, but the lessons read like a textbook: 700 to 3,400 words per lesson, about 205 quiz questions against 28 coding exercises, and every coding exercise sends the student out to VS Code. The student says it is hard to learn from and feels like "just reading a textbook". They want it to feel like lessons: one idea at a time, explained slowly, practised right away by writing code on the page, in the style of CodeHS and Khan Academy. He also likes the embedded YouTube videos and wants them kept. A friend will use the course too, from the public repo.

Success: the student can work through a lesson in one sitting without getting lost, and writes code on nearly every screen instead of reading for long stretches.

## Goals

- Short lessons, each built around one idea, taught in small steps. Each step is followed right away by practice.
- Practice mixes coding with multiple choice and typed answers, with coding as the main activity.
- Code is written and checked on the page. VS Code becomes optional.
- Wrong answers get specific feedback or hints, not only "try again".
- YouTube videos stay, one or two per lesson where a good one exists.
- Order of work: Module 4 (Concurrency) first, then Modules 0, 1, 2 and 3.
- Every lesson passes an automatic check and a teaching-quality review before it ships.

## Non-goals

- Accounts, a hosted server, or syncing progress across machines. The site stays local (`python3 app/server.py`).
- A general-purpose IDE in the browser: no debugger, file tree or autocomplete.
- Content beyond CPEN 221.

## Anti-goals (failure even if it works)

- Lessons that are the old lessons chopped into pieces with the same dense prose. The wording has to be rewritten for a beginner, not just split.
- Quizzes that test memorised trivia instead of the idea just taught.
- Any help with an assessment that is still ahead: Quiz 4 while it is open, and the final exam. Past, graded material is in scope (see Official course practice).
- Putting the student's own graded submissions into lessons.
- A build step or npm dependency. Vendored files only, like `marked.min.js` today.

## Constraints

- Stack stays as it is: Python stdlib server (`app/server.py`), vanilla JS (`app/app.js`), Markdown lessons with custom fenced blocks, and the Gradle project in `practice/` (Java 25, JUnit 6).
- The site must work on macOS and Windows (the friend's machine is unknown).
- The server binds to 127.0.0.1 and rejects foreign `Origin` headers. New endpoints must do the same.
- Course AI rules apply to everything the agents write (see Anti-goals). The repo is private (changed 2026-11-25) because lessons now include official course questions.

## Approaches considered

1. **Mixed-model agent pipeline (picked).** Opus plans each module and writes one model lesson. Sonnet agents write the rest in parallel. A script checks every code answer. A Haiku agent takes each lesson cold, as a beginner. Opus on xhigh scores lessons against a rubric and fixes the weak ones. Hard topics get Opus writers. Picked because it keeps quality high where it matters, and the cheap "confused beginner" pass finds unclear explanations.
2. **All Opus.** Better first drafts, at roughly 3 to 4 times the cost, with the same checks. Rejected on cost: the review pass already catches what weaker drafts miss.
3. **One lesson at a time in a single chat.** No orchestration, but slow, and the conversation outgrows its context long before Module 4 is done.

The student picked 1.

## Design

### Course structure

`lessons/course.json` gains a units level: module → unit (one old lesson topic, such as "Threads") → lessons (about 3 to 6 short ones). Lesson ids look like `m4-threads-1`. The sidebar shows the current module expanded and the other modules collapsed, so 60+ lessons stay usable. A unit header shows progress, for example "Threads 2/4".

Old lesson files are deleted when their module is replaced (git keeps them). Progress keys change with the new ids, so Module 4 progress resets once. That is acceptable.

### Lesson shape

Each lesson takes about 10 to 15 minutes and teaches one idea.

1. Title, one sentence on what you will be able to do, and the video (if any).
2. Steps (`## Step 1: ...`). Each step explains one small piece in plain words, shows a worked example, then gives practice right away. A step is short, roughly 100 to 250 words of prose before its practice.
3. A final "Put it together" coding task that uses the whole lesson.
4. Recap: three to five bullets.

**Steps unlock one at a time (the student's choice).** The page shows Step 1 and its practice. When the student has tried the practice, by getting it right or by pressing Skip after an attempt, a Continue button reveals the next step below. Earlier steps stay visible so the student can scroll back. The unlocked step for each lesson is saved in localStorage. Old-format lessons are not gated.

Targets per lesson: at least two coding checks, at least one non-coding check, and coding as at least half of all checks. Where it helps, the first step briefly recalls something from an earlier lesson.

### New block: ```code (coding check on the page)

A lesson block with:

- `title:` and a prompt (Markdown) saying what to write.
- `starter:` the code the editor opens with.
- `check:` hidden Java that calls the student's code and reports each case as pass or fail, with a readable message ("sum([1,2,3]) should be 6, got 5").
- `hint:` lines, revealed one at a time after a failed check.
- `solution:` shown on request after two failed attempts, or after a pass.
- Optional `mode:`, which says what the student writes: a method body, a whole method, or a whole class. The builder defines the exact wrapping.

The server endpoint `POST /api/check` combines the check code and the student code into one source file and runs it with the Java single-file launcher (`java File.java`, about 0.2 s). Each run has a 10-second timeout that kills the process and an output cap. The endpoint returns per-case results, or the compile error mapped to the student's line numbers. Concurrency checks may need to run a case several times to catch races; the check code decides that.

The editor is CodeMirror (version 5, vendored as one JS file and one CSS file, Java mode). It saves the student's code per block in localStorage.

### Existing exercises, embedded

` ```exercise ` blocks stay, for the larger multi-file Gradle tasks. They gain an embedded editor on the stub file, loaded and saved through `GET`/`PUT /api/file`. Those endpoints only allow paths under `practice/src/main/java/practice/`. The existing quick-test and full-grading buttons run the tests. "Open in VS Code" stays as a secondary link.

### Better feedback on non-coding checks

Multiple-choice options can carry a short reason that shows when that wrong option is picked, using the syntax `- [ ] option :: why it is wrong`. Typed answers can carry `hint:` lines. Explanations (`> `) still show on a right answer or on "show answer".

### Official course practice (the student's request)

The student checked with the professor in office hours: any course resource may be used for this study guide, on the condition that it stays private and is not passed to anyone outside the course. So the repo stays private, and it is shared only with people already enrolled in CPEN 221 who have access to the same material. Mix new questions with official ones: write new questions to teach each step, use official questions wherever one fits a step, and collect the rest in each unit's Course practice lesson. Each unit ends with a **Course practice** lesson built from the official questions on its topic, from `../study-kit/CPEN221-prairielearn.md` and `CPEN221-lab-handouts.md`:

- **PrairieLearn practice quizzes PR1 to PR4.** These are ungraded practice, open until Dec 31, and outside the syllabus AI-ban table. The questions are included in their original wording, as the same block types (multiple choice, typed answers, and coding checks for the programming questions). Each gets a written explanation.
- **Graded quizzes QZ1 to QZ3** and the **reading questions**: original wording, with explanations.
- **Completed, graded labs LB1 to LB8.** Conceptual questions are included with explanations. The programming tasks become `exercise` or `code` blocks, with new reference solutions written from the handout. The student's own submissions are never used.
- Each question is labelled with its source, for example "From PR4.2" or "From Lab 6".
- The writers map questions to units from the PrairieLearn file's section headers and the lab handouts.
- The validator's "matches PrairieLearn text" check is dropped, because copying these questions is now intended. The guard against assessments still ahead stays: no Quiz 4 or final exam content (neither is in the study kit).

### Videos

The ` ```video ` block is unchanged. Every video id is checked as embeddable (YouTube oEmbed) by the validator. Prefer Coding with John, then widely watched channels, and keep each video under about 15 minutes.

### Teaching-quality rubric (`docs/teaching-rubric.md`)

No existing plugin rates teaching quality, so the course defines its own. Each lesson is scored 1 to 5 on:

1. One idea per lesson. It can be named in one short phrase.
2. Steps are small. Nothing is used before it is taught.
3. A worked example comes before each practice item.
4. Practice follows each step. Coding is at least half the checks.
5. Plain language for a beginner. Terms are defined when first used.
6. Feedback: every wrong path gets a useful hint or reason.
7. Checks test understanding, not trivia or tricks.
8. Correct, and consistent with how CPEN 221 teaches it.
9. Length: about 10 to 15 minutes. No wall of text.

A lesson ships only when every criterion scores 4 or higher.

### Content pipeline (per module)

1. **Outline (Opus, me).** Split the module into units and lessons, with one learning goal per lesson, the source material in `../study-kit/`, the video picks, and which Gradle exercises are reused. The student sees the outline before writing starts.
2. **Model lesson (Opus, me), once.** The first Module 4 lesson, built on the new platform. The student approves it before any fan-out. It becomes the example every writer copies.
3. **Writers (Sonnet, in parallel; Opus for the hard units).** Hard units: shared memory and locks, rep invariants and abstraction functions, subtyping, recursive data types. Each writer gets the rubric, the model lesson, its outline entry, source pointers, and the course rules.
4. **Validator (script, `tools/validate.py`).** Parses every lesson and checks that the block syntax is valid, that each `code` block's solution passes and its starter fails, that every quiz has an explanation, that video ids are embeddable, and that Gradle exercises' solutions pass the grading tests while their stubs fail.
5. **Fresh student (Haiku).** Takes each lesson cold and attempts every check before reading its answer. It reports where it got confused, anything used before it was taught, and wrong answers it could not recover from.
6. **Reviewer (Opus xhigh).** Reads the lesson and the fresh-student report, scores the lesson against the rubric, and fixes anything below 4 directly. A lesson needing a rewrite goes back to step 3.
7. **Integration (me).** Final read of the module and an update of `course.json`. The student spot-checks, then I commit. I push only when the student says to.

The pipeline repeats for Modules 0, 1, 2 and 3, in that order.

### Docs to update

- `CLAUDE.md` "How the course is built" and "Building new lessons": the new block syntax, lesson shape, rubric and pipeline.
- `README.md`: how coding checks work and that VS Code is optional.

### Decisions from the builder check (author's calls unless marked)

- **Java on the machine.** The site needs a Java 25 JDK on the machine; the README already requires it. The server looks for `java` in `JAVA_HOME`, then `PATH`, then the usual install folders, because Finder launches have a bare PATH. If no JDK is found, it shows a clear banner instead of failing silently. The hidden checks do not use JUnit.
- **Check protocol.** The server injects a small helper class into every check file. Check code calls things like `check("sum([1,2,3])", 6, sum(new int[]{1,2,3}))`. The helper prints one result line per case in a fixed format, which the server parses. Each case runs inside a try/catch, so a thrown exception fails that case with its message. Each case also runs under its own short timeout, so a hang is reported as "case X never finished" before the 10-second limit for the whole run. The helper reports any call to `System.exit` as a failure.
- **Running code locally.** Student code runs unsandboxed on the student's own machine. That is the same trust as the Gradle test runs today. For `POST` and `PUT`, the server now **requires** an `Origin` header from the site itself, and a missing header counts as rejected. Browsers always send `Origin` on these requests.
- **Starter-fails rule.** By default, the validator requires every starter to fail. A block can opt out with `starter: passes` for read-and-predict or warm-up steps.
- **Module size and practice pages.** The outline sets the count; Module 4 is expected at about 15 to 22 short lessons. The old `mN-practice` and `m4-review` pages become a final "Module review" unit of mixed practice lessons (coding plus questions), written new.
- **Old and new formats together.** Until every module is rebuilt, the app renders both: the old whole-page lessons keep working unchanged, the new blocks are added, and `course.json` may mix flat modules with unit-based ones. A new lesson counts as done when all its checks have passed. A student may skip a check and move on.
- **Races.** Concurrency checks are probabilistic. A race check repeats its case many times, and the feedback says so ("passed 50 runs"). The validator runs each concurrency block's solution and starter several times, and a block fails validation on any flaky result.
- **`/api/file`.** The embedded editor and VS Code edit the same file on disk. The editor reloads the file when the tab regains focus. Writes are limited to existing `.java` files under `practice/src/main/java/practice/`. Paths are resolved and checked against that folder, so `..` and symlinks are rejected. "Reset to starter" restores the original stub from git (`git show HEAD:<path>`).
- **Review gates.** The student approves each module's outline and the first model lesson. Later modules have no further gate before the spot-check at integration. "Hard unit, Opus writer" is decided per unit in the outline.

## Left to the builder

The exact `course.json` and `/api/check` JSON shapes, the `mode:` wrapping rules, the CodeMirror version and theme, CSS, how the validator runs the Gradle checks, and how concurrency checks repeat their cases.
