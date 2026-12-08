# CPEN 221 study course

A self-paced course for UBC CPEN 221 (Software Construction, Java). Lessons go one small step at a time. Each step explains one idea, then you write Java code in an editor on the page and it is checked right there. Quizzes and larger Gradle exercises come too. An **Ask** panel on the site helps with questions about the lesson you're on.

These are study notes written by a student and shared with the professor's permission. They are not official UBC course material. Labs, quizzes and the final ban AI, so use this to learn and do graded work on your own.

## Setup (once, about 10 minutes)

Find your computer below, open the terminal it names, and paste the commands one block at a time.

**Choosing where the course goes:** `git clone` makes a `cpen221-study-course` folder wherever your terminal currently is, which is your home folder when you first open it. To put it somewhere else, go there first: type `cd` and a space, drag the folder you want into the terminal window, and press Enter. On Windows, avoid folders that OneDrive syncs (often Desktop and Documents).

### Windows

Open **PowerShell** (press Start, type `powershell`, press Enter). Paste this, and click Yes if Windows asks for permission:

```powershell
winget install -e --id Git.Git --accept-source-agreements --accept-package-agreements
winget install -e --id Python.Python.3.13 --accept-source-agreements --accept-package-agreements
winget install -e --id EclipseAdoptium.Temurin.25.JDK --accept-source-agreements --accept-package-agreements
```

**Close PowerShell and open it again.** Go to the folder you want (see above), then paste:

```powershell
git clone https://github.com/martinw500/cpen221-study-course.git
cd cpen221-study-course
python app/server.py
```

### Mac

Open **Terminal** (press Cmd+Space, type `terminal`, press Enter). This installs Git and Python. Click Install in the window that pops up and wait for it to finish. If it says the tools are already installed, carry on.

```bash
xcode-select --install
```

This installs Java 25. It asks for your Mac password, and nothing shows while you type it:

```bash
curl -fL -o /tmp/java25.pkg "https://api.adoptium.net/v3/installer/latest/25/ga/mac/$(uname -m | sed 's/arm64/aarch64/;s/x86_64/x64/')/jdk/hotspot/normal/eclipse"
sudo installer -pkg /tmp/java25.pkg -target /
```

Go to the folder you want (see above), then get the course and start it:

```bash
git clone https://github.com/martinw500/cpen221-study-course.git
cd cpen221-study-course
python3 app/server.py
```

### Linux (Ubuntu 22.04 or newer)

On another distro, install Git, Python 3.9+ and JDK 25 with its package manager, then skip to the second block.

```bash
sudo apt update && sudo apt install -y git python3 openjdk-25-jdk
```

Go to the folder you want (see above), then:

```bash
git clone https://github.com/martinw500/cpen221-study-course.git
cd cpen221-study-course
python3 app/server.py
```

The course opens in your browser. If it doesn't, go to http://localhost:8221. The first Gradle test run downloads Gradle and JUnit, which takes a minute or two.

## Start it again later

Open the terminal and paste the block for your computer. If you put the course somewhere other than your home folder, change the first line to that path. Leave that window open while you study, and close it when you're done.

Windows:

```powershell
cd ~/cpen221-study-course
python app/server.py
```

Mac / Linux:

```bash
cd ~/cpen221-study-course
python3 app/server.py
```

On a Mac you can also double-click `start.command` in the folder. To get the latest lessons, run `git pull` in the folder before starting.

## Something didn't work?

- **"Java 25 not found":** close the terminal, open a new one and start the course again. If it still says that, install [Temurin 25](https://adoptium.net/temurin/releases/?version=25) by hand.
- **Windows: `winget` is not recognized:** install [Git](https://git-scm.com/downloads), [Python](https://www.python.org/downloads/) (tick "Add to PATH") and [Temurin 25](https://adoptium.net/temurin/releases/?version=25) by hand, then reopen PowerShell.
- **"Address already in use":** the course is already running. Go to http://localhost:8221.

## Optional extras

- **The Ask panel** works with any AI. If Claude Code isn't installed, its button reads **Ask an AI** and copies your question, with the lesson it's about, for you to paste into ChatGPT, Gemini, Claude.ai or any other chat. If Claude Code is installed and logged in, it reads **Ask Claude** and answers right in the panel. To use Claude Code (needs a Claude Pro or Max plan, or an Anthropic API account), install it, then run `claude` once **in the course folder**, log in, say yes when it asks whether to trust the folder, type `/exit`, and restart the course.
  - Mac / Linux: `curl -fsSL https://claude.ai/install.sh | bash`
  - Windows: `winget install Anthropic.ClaudeCode`
- **VS Code:** every exercise has an editor on the page. The "Open in VS Code" links are there if you prefer it.

## How to use it

1. Read a step, then do its practice: write code in the editor and press **Check**, or answer the quiz. Wrong answers show a hint or a reason. All the steps are on the page, so you can jump around. Stuck? Press **Ask Claude about this** (or **Ask AI about this**).
2. At a Gradle exercise, write the code in the editor on the page (or click **Open in VS Code**) and save.
3. Click **Run quick tests**. Make them green, then click **Run full grading tests**.
4. Stuck on an exercise? **Ask Claude for a hint** (or **Ask AI for a hint**) sends your latest test results to the panel. The tutor is told to give hints, not to write the answer for you.

- **Java reference** (a tab on the right edge): a cheat sheet of Java methods (Map, List, String, streams, threads...). Type in its box to filter it, e.g. `getOrDefault`.
- **Layout:** **Ask Claude** and **Java reference** open beside the lesson, alone or side by side, and the lesson moves over to make room. Drag a panel's left edge to make it wider or narrower (double-click the edge to reset). The **‹** button next to the course name, or the `[` key, hides the lesson list; **☰ Lessons** brings it back. Modules and units fold up on their own and stay the way you left them. `/` jumps to search, and a lesson reopens where you left it. The steps of the lesson you're on are listed under it in the sidebar; click one to jump to it. Text boxes grow as you type, and code blocks have a **Copy** button (hover over them). **History** in the Ask panel lists your past chats (kept in this browser); click one to pick it up where you left off. In a code editor, **Cmd+Enter** (Ctrl+Enter on Windows) runs Check or the quick tests, and Tab / Shift+Tab indent the lines you selected.

Your progress is saved in your browser. The answers are in `practice/solutions/`. Look at them after a real attempt, not before.

### If the Ask Claude panel doesn't work

- **"No such file" / command not found:** Claude Code isn't installed, or the terminal can't find it. Run `claude --version` in a new terminal. If that fails, reinstall it, then restart the server.
- **It says you aren't logged in:** run `claude` once in this folder and log in (see Optional extras).
- **It's slow:** answers take about 5 to 15 seconds. That's normal.

The panel can read the lessons and your practice files but can't edit anything. If you want Claude to change files, use Claude Code in VS Code with this folder open. `CLAUDE.md` holds the tutor rules it follows. To give it notes about you (your weak spots, for example), create `CLAUDE.local.md`. Git ignores that file.

## What's here

- `app/`: the site and its small Python server.
- `lessons/`: lesson text, in Markdown.
- `practice/`: the Java exercises and tests (a Gradle project). Answers are in `practice/solutions/`.
- `PROGRESS.md` and `CLAUDE.local.md`: where the tutor writes down ideas you keep missing and how you learn. They stay on your computer (not in git). The Ask panel can change these two files and nothing else.
