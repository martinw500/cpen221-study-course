# CPEN 221 study course

A self-paced course for UBC CPEN 221 (Software Construction, Java). Lessons go one small step at a time. Each step explains one idea, then you write Java code in an editor on the page and it is checked right there. Quizzes and larger Gradle exercises come too. An **Ask Claude** panel on the site answers questions about the lesson you're on.

These are unofficial study notes written by a student. They are not course material from UBC. Labs, quizzes and the final ban AI, so use this to learn and do graded work on your own.

## Setup (once)

You need four things:

1. **Python 3**: runs the local site. macOS: `python3 --version` (install from python.org if missing). Windows: install from python.org and tick "Add to PATH".
2. **Java 25 JDK**: checks your code on the page and runs the exercises. The server finds it through `JAVA_HOME`, your `PATH`, or the usual install folders. Install [Temurin 25](https://adoptium.net/temurin/releases/?version=25), then check that `java -version` says 25.
3. **VS Code** (optional): coding checks and exercises have an editor on the page. The "Open in VS Code" links are there if you prefer it. Install the Java extension pack when VS Code offers it.
4. **Claude Code** (only for the Ask Claude panel): you need a Claude Pro or Max plan, or an Anthropic API account.
   - macOS / Linux: `curl -fsSL https://claude.ai/install.sh | bash`
   - Windows (PowerShell): `irm https://claude.ai/install.ps1 | iex`
   - Then open a terminal **in this folder** and run `claude` once. Log in, say yes when it asks whether to trust the folder, then type `/exit`.

Then get the course:

```bash
git clone <this repo's URL>
cd <repo folder>
```

The first test run downloads Gradle and JUnit, which takes a minute or two. After that, runs are fast.

## Start

- **macOS:** double-click `start.command`. If macOS blocks it, right-click it, choose Open, then Open again. Or run `python3 app/server.py` from this folder.
- **Windows / Linux:** run `python app/server.py` (or `python3`) from this folder, then open http://localhost:8221.

Leave that terminal running while you study. Close it when you're done.

## How to use it

1. Read a step, then do its practice: write code in the editor and press **Check**, or answer the quiz. Wrong answers show a hint or a reason. Press **Continue** for the next step. Stuck? Press **Ask Claude about this**.
2. At a Gradle exercise, write the code in the editor on the page (or click **Open in VS Code**) and save.
3. Click **Run quick tests**. Make them green, then click **Run full grading tests**.
4. Stuck on an exercise? **Ask Claude for a hint** sends your latest test results to the panel. The tutor is told to give hints, not to write the answer for you.

Your progress is saved in your browser. The answers are in `practice/solutions/`. Look at them after a real attempt, not before.

### If the Ask Claude panel doesn't work

- **"No such file" / command not found:** Claude Code isn't installed, or the terminal can't find it. Run `claude --version` in a new terminal. If that fails, reinstall it, then restart the server.
- **It says you aren't logged in:** run `claude` once in this folder and log in (see Setup step 4).
- **It's slow:** answers take about 5 to 15 seconds. That's normal.

The panel can read the lessons and your practice files but can't edit anything. If you want Claude to change files, use Claude Code in VS Code with this folder open. `CLAUDE.md` holds the tutor rules it follows. To give it notes about you (your weak spots, for example), create `CLAUDE.local.md`. Git ignores that file.

## What's here

- `app/`: the site and its small Python server.
- `lessons/`: lesson text, in Markdown.
- `practice/`: the Java exercises and tests (a Gradle project). Answers are in `practice/solutions/`.
- `PROGRESS.md`: where Claude writes down ideas you keep missing.
