# Final review outline (Module 5)

A drill module for the final exam. The final has five parts. Parts 1 to 4 repeat Quizzes 1 to 4, and the better of quiz and exam counts for each. Part 5 is on the final only. Each quiz mixed **conceptual questions** with **one workspace programming question**: a class to finish, `Tests.java` smoke tests to run yourself, and hidden grading tests. This module copies that format, one unit per part, three lessons per unit:

| Lesson | What it is |
| --- | --- |
| `final-pN-official` | **Every official question for that part in one place** (PrairieLearn practice, reading questions, lab questions), in original wording, labelled, with explanations. Programming questions are Gradle exercises. |
| `final-pN-concepts` | **New conceptual questions in the quiz's own formats**, about 15 per part, plus a few small `code` blocks where a question is really "write it". |
| `final-pN-code` | **New workspace-style programming questions**, 3 or 4 per part, each a Gradle exercise with smoke and grading tests. |

There are no teaching steps and no videos: this module is practice. The validator skips the step-shape rule for ids starting `final-`.

| Unit | Quiz | Official sources | Writer |
| --- | --- | --- | --- |
| 1. Part 1: specs, exceptions, testing | Quiz 1 (PR1) | PR1.1-1.4, CN2.1-2.6, Labs 1-3 | Sonnet |
| 2. Part 2: ADTs, mutability, rep invariants, subtypes, equality | Quiz 2 (PR2) | PR2.1-2.6, Labs 4-7 | Sonnet |
| 3. Part 3: recursion and recursive datatypes | Quiz 3 (PR3) | PR3.1-3.3 | **Opus** (trees are the hardest part of the course) |
| 4. Part 4: streams, threads, fork-join | Quiz 4 (PR4) | PR4.1-4.4, Lab 8 | **Opus** |
| 5. Part 5: shared memory, locks, thread safety, networking | final only | none on PrairieLearn: lecture and textbook questions | **Opus** |

Part 5's topic is our reading: PR4 already covers streams, threads and fork-join, so the rest of Module 4 (shared memory, locks, thread-safety arguments, networking) is what only the final can test. Say so in one line at the top of the Part 5 lessons.

## Notes for every writer

- **Sources.** `../study-kit/CPEN221-prairielearn.md` (question headings `#### PR1.1` and so on; `grep -n '^#### '` lists them with line numbers) and `../study-kit/CPEN221-lab-handouts.md` (`## Lab N:` headings). **Never use anything inside `<details>` "Your submission / status" blocks or score/test-result lines**: those are the student's own work. Lab programming questions in the PrairieLearn file are mostly score reports; write those tasks from the lab handout instead.
- **Official questions already written in the course.** Many are already lessons blocks: `grep -n 'From PR\|From Lab\|From CN\|From Reading' lessons/*.md`. In `final-pN-official`, reuse those blocks (copy them, they are validated), and write the missing ones. Keep original wording; label every one (`From PR2.5`, `From Lab 6`).
- **Conceptual questions copy the quiz formats.** Read the part's PR questions first and write new ones of the same shapes, with new names and situations. Examples of shapes: "three specs × three implementations, which satisfies which" (PR1.1); "what does this method return / which line runs" through try/catch (PR1.2); "what is true at the end of the client code" with select-all options (PR2.2-2.4); "minimum tests for statement/branch/path coverage" as typed answers (PR2.1); "which methods can break the rep invariant" (PR2.5); "what does this pipeline print" (PR4.1); "fill in MISSING (A) and (B)" (PR4.2); "which main printed this" (PR4.3). Every quiz has `::` reasons on wrong options and a `>` explanation that teaches.
- **Black-box test writing (PR1.3 format)** works as a `code` block: the student writes `static List<int[]> tests()` or similar returning (input, expected) rows; the check runs them against a correct implementation (every row must be valid) and against 4 hidden buggy ones written inside the check, and reports which bugs were caught. The existing exercise `practice/src/main/java/practice/specs/Postage.java` with `solutions/PostageTest.java` is the same idea as a Gradle exercise.
- **Gradle exercises (the workspace questions).**
  - Stubs in `practice/src/main/java/practice/exam/` (package `practice.exam`). A multi-file question (an interface plus variants) gets its own subpackage, for example `practice.exam.inttree`. Tests in `practice/src/test/java/practice/exam/...`: one `@Tag("smoke")` class (a few basic tests, like `Tests.java` on PrairieLearn) and one `@Tag("grade")` class (thorough: edge cases, exceptions, immutability, rep exposure). Solutions in `practice/solutions/exam/` (multi-file: `practice/solutions/exam/<subpackage>/`).
  - The stub compiles (methods return a dummy value or throw `UnsupportedOperationException`), keeps the javadoc specs, and fails the smoke tests. The solution passes `./gradlew grade --tests <GradeClass>`. Confirm both in a scratch copy of `practice/`, as `tools/validate.py` also does.
  - The exercise intro in the lesson states the task the way the quiz does: what is provided and must not change, what to finish, the spec of each method, and a worked example. Add a line "On the quiz: 10 grading attempts, so debug with the smoke tests first" where it fits.
  - Streams-only questions (PR4.4 format) enforce "no loops" with a grade test that reads the student's source file (`Files.readString(Path.of("src/main/java/practice/exam/X.java"))`, the test's working directory is `practice/`) and fails on `for`, `while` or `do` keywords outside comments.
  - Concurrency tests must never be flaky: start, `join`, then check; for races, enough threads and iterations that a broken stub fails every time while each test stays under a few seconds.
- **Length.** These pages are long on purpose. Split a page with `## ` headings by topic (`## Specifications`, `## Exceptions`, ...) so the sidebar lists them; the step rule is off, but the headings still help navigation.
- Every `code` block still needs a starter that fails, a solution that passes, and hints from nudge to near-answer.
- Run `python3 tools/validate.py <ids>` until it prints no problems. Do not edit `lessons/course.json`, `app/`, `tools/` or other modules' lessons. Do not commit.

---

## Unit 1: Part 1, specs, exceptions and testing (Sonnet)

Covers Modules 0-1: specifications (pre/postconditions, comparing specs, stronger/weaker, deterministic/underdetermined), exceptions (checked vs unchecked, throws clauses, try/catch/finally control flow, when to throw vs precondition), testing (partitions, boundary values, black-box vs glass-box, writing tests that catch bugs).

### final-p1-official: Official questions: Part 1

- PR1.1 (three specs, three implementations of firstNegative), PR1.2 (checkSorted / search with a checked exception), PR1.3 (meanOfPositive test writing, as a `code` block per the note above), PR1.4 (DNA, as a Gradle exercise in `practice.exam`, original task wording; it is the Lab 2 DNA type, so cover Lab 2's programming part with it, adding any Lab 2 handout methods PR1.4 lacks).
- CN2.1-CN2.6 (Reading 2, types and specifications).
- Lab 1 LB1.1-LB1.3, Lab 2 conceptual LB2.2.1-2.2.3, Lab 3 conceptual LB3.2.1-3.2.7.
- Lab 3 programming (cut-and-splice, from the handout) as a second Gradle exercise.

### final-p1-concepts: Practice questions: Part 1

About 15 quizzes and 3 `code` blocks, grouped under `## Specifications`, `## Exceptions`, `## Testing`. Include: 2 spec-vs-implementation tables in the PR1.1 shape; stronger/weaker spec comparisons; which implementations satisfy an underdetermined spec; try/catch/finally return-value traces with checked and unchecked exceptions; "does this compile" for checked exceptions not declared; partition and boundary choices; one PR1.3-style test-writing `code` block with 4 hidden bugs.

### final-p1-code: Programming questions: Part 1

Three Gradle exercises in the PR1.4 shape: a small immutable class wrapping a `String` or array with a constructor that validates and throws `IllegalArgumentException`, and 4-5 methods whose specs have edge cases (empty input, junk characters, case, counts, sets). Suggested: `Rna` or `Isbn` (validate and checksum), `TimeOfDay` or `Interval` (parse "hh:mm", compare, overlap), and a `Gradebook` style class whose specs say which exceptions are thrown. Plus one test-writing exercise in the `Postage` shape: the student writes a JUnit test class against a spec; the grade test runs it against hidden buggy implementations.

---

## Unit 2: Part 2, ADTs, mutability, rep invariants, subtypes, equality (Sonnet)

Covers Module 2 and the coverage part of testing: statement/branch/path coverage, mutability and aliasing, `final` vs immutable, unmodifiable views, rep exposure and defensive copies, rep invariants and abstraction functions, `checkRep`, subtypes and the substitution principle, `equals`/`hashCode`.

### final-p2-official: Official questions: Part 2

- PR2.1-PR2.5 as quizzes in original wording; PR2.6 ProbableGroup reuses the existing exercise (`practice/src/main/java/practice/adts/ProbableGroup.java`, see `lessons/m2-adt-practice.md`).
- Lab 4 LB4.2.1, Lab 5 LB5.2.1, Lab 6 LB6.2, Lab 7 LB7.1 as quizzes.
- Lab programming from the handouts: Lab 4 (if it asks for more than PR2.6 covers, otherwise skip it with one line), Labs 5-6 JobManager (one Gradle exercise: the ADT with its rep invariant and `checkRep`), Lab 7 (the Robot subtypes, one Gradle exercise). Keep each lab exercise to what fits in about 45 minutes.

### final-p2-concepts: Practice questions: Part 2

About 15 quizzes and 3 `code` blocks under `## Coverage`, `## Aliasing and mutability`, `## Rep invariants`, `## Subtypes`, `## Equality`. Include: 2 coverage-count questions (typed answers, with an infeasible path in one); 4 "what is true at the end of the client code" in the PR2.2-2.4 shape (aliasing through constructor, `final` reassignment does not compile, unmodifiable view, getter returning the rep); 2 "which methods can break the rep invariant" in the PR2.5 shape; one abstraction-function question; 2 substitution-principle questions (is B's spec a valid subtype spec of A's: preconditions weaker, postconditions stronger); 2 equals/hashCode contract questions.

### final-p2-code: Programming questions: Part 2

Three Gradle exercises in the PR2.6 shape: an immutable ADT with a written rep invariant, `checkRep`, a validating constructor and no rep exposure (grade tests mutate inputs and returned collections and check the object is unchanged); a mutable ADT with observers, mutators and defensive copies; a pair of classes where the student implements `equals` and `hashCode` (tests: symmetric, consistent with hashCode, works in a `HashSet`) and a subtype that keeps the supertype's spec.

---

## Unit 3: Part 3, recursion and recursive datatypes (Opus)

Covers Module 3's recursion units: recursive methods (base case, recursive step, helper methods with extra parameters), recursive datatypes as interface plus variants (`IntTree = EmptyTree + TreeNode`), immutable trees, BSTs (insert, contains, in-order), n-ary trees (`OrgMember`, `Message` with a list of children). Trees are where students struggle most, so the official page explains every PR3 method's solution idea in a sentence or two below the exercise.

### final-p3-official: Official questions: Part 3

- PR3.1 IntTree: new multi-file Gradle exercise in `practice.exam.inttree`, the original methods and wording.
- PR3.2 OrgMember: reuse the existing exercise (`practice/src/main/java/practice/org/`, see `lessons/m3-tree-practice.md`).
- PR3.3 Message (email threads): new Gradle exercise in `practice.exam.message`, the original methods and wording.

### final-p3-concepts: Practice questions: Part 3

Fewer quizzes, more `code`: about 10 quizzes and 6 `code` blocks under `## Tracing recursion`, `## Trees`, `## BSTs`. Quizzes: what does this recursive method return, which base case is missing, how many calls, pre/in/post-order of a drawn tree, which tree does this sequence of BST inserts build, is this a valid BST. Code: short recursive methods on a small `record`-based tree given in the block (height, count leaves, mirror, path sum, BST contains that skips a subtree, n-ary tree depth).

### final-p3-code: Programming questions: Part 3

Four Gradle exercises in the PR3 shape (an interface plus variants, fields and constructors provided, 4-6 methods to write, each method's tests separate so one broken method does not fail the rest):
1. `IntList = Empty + Cons(head, tail)`: size, sum, contains, append, reverse, max with an exception on empty.
2. An arithmetic `Expr = Num + Add + Mul + Var`: eval with an environment, count of variables, simplify (`x + 0` to `x`, `x * 1` to `x`, constant folding), toString with parentheses.
3. An immutable string BST: insert, contains, height, range count that skips subtrees, kth smallest, isBalanced.
4. An n-ary category or file tree like `Message`: total, depth, find by name, list of leaves in order, path to a node.

---

## Unit 4: Part 4, streams, threads, fork-join (Opus)

Covers Module 3's lambdas and streams and Module 4's threads and fork-join: `map`/`filter`/`reduce`/`collect`/`groupingBy`/`sorted`/`Comparator.comparing`, laziness and terminal operations; `start`/`run`/`join`, possible interleavings; divide and conquer with threads and `RecursiveTask`, cutoffs, `fork`/`compute`/`join` order.

### final-p4-official: Official questions: Part 4

- PR4.1 (Player stream snippets), PR4.2 (ContainsThread MISSING parts), PR4.3 (which main printed this) as quizzes in original wording.
- PR4.4 Flights: a new Gradle exercise with the original `Flight` class and methods (the course has only an adapted `Track` version), with the no-loops grade test.
- Lab 8 LB8.2, LB8.3 as quizzes; LB8.1 TikTok analysis as a Gradle exercise from the handout (streams only).

### final-p4-concepts: Practice questions: Part 4

About 15 quizzes and 3 `code` blocks under `## Streams`, `## Threads`, `## Fork-join`. Include: 5 "what does this pipeline print" on a given list (groupingBy, sorted with thenComparing, reduce, count after filter, laziness with peek or no terminal op); 2 "which pipeline does the job"; 3 "which main printed this" with three threads; 2 fork-join MISSING-part questions; one "how many threads are started" count; `code`: write three one-pipeline methods, an interleavings enumerator, a fork-join sum with `RecursiveTask`.

### final-p4-code: Programming questions: Part 4

Three Gradle exercises: a streams-only class in the PR4.4 shape on a new immutable record (for example `Order` or `Song`) with 6 methods and the no-loops test; a fork-join `RecursiveTask` question (max, count matching, or contains) with a cutoff, where the grade test also checks the answer on large arrays and on ranges smaller than the cutoff; a threads question that splits work across N `Thread`s and joins them (results through an array, no shared counter).

---

## Unit 5: Part 5, shared memory, locks, thread safety, networking (Opus)

Covers Module 4's shared-memory and networking units: race conditions, `synchronized` methods and blocks, the monitor pattern, deadlock and lock ordering, visibility, thread-safety arguments (confinement, immutability, thread-safe datatypes, synchronization), sockets, one thread per client, line-based protocols, blocking reads.

### final-p5-official: Lecture and textbook questions: Part 5

No PrairieLearn questions cover this part. Collect the labelled lecture and textbook questions already in `lessons/m4-shared-*.md`, `m4-network-*.md` and their practice lessons, and add any more from the slides in `../study-kit/slides/` and the textbook chapter *Thread Safety, Integration, and Reliability* (practice exercises), labelled `From Lecture 20`, `From the textbook, ... 13.11`.

### final-p5-concepts: Practice questions: Part 5

About 15 quizzes and 3 `code` blocks under `## Races`, `## Locks and deadlock`, `## Thread-safety arguments`, `## Networking`. Include: which final values of a shared counter are possible; which methods must be synchronized; is this class thread-safe and which argument works; a deadlock between two transfers and the fix; why a `synchronized` getter matters (visibility); what a blocked `readLine` waits for; what goes wrong when two clients share one server thread. `code`: replay an interleaving schedule against a shared variable, a lock-ordered transfer, a protocol line parser.

### final-p5-code: Programming questions: Part 5

Three Gradle exercises: a thread-safe class (for example a ticket counter or bank with `transfer`) using the monitor pattern with lock ordering, where the grade test hammers it from many threads and checks totals and that it finishes; a thread-safe cache or registry with check-then-act made atomic; a line-protocol request handler that reads from a `BufferedReader` and writes to a `PrintWriter` (tested with in-memory streams, plus one test over a real localhost socket).
