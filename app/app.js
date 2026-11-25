// CPEN 221 course page. Lessons are markdown in /lessons; ```quiz and ```exercise
// blocks become interactive. Progress lives in localStorage.
const KEY = "cpen221-progress";
const state = JSON.parse(localStorage.getItem(KEY) || '{"quiz":{},"ex":{},"seen":{}}');
const save = () => localStorage.setItem(KEY, JSON.stringify(state));
let course, practiceRoot, lessons = [], counts = {};
const $ = (s, el = document) => el.querySelector(s);
const esc = s => s.replace(/[&<>"]/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));

// ---- block parsing ----
function parseQuiz(text) {
  const q = [], opts = [], accept = [], why = [];
  for (const line of text.split("\n")) {
    let m;
    if ((m = line.match(/^- \[( |x)\] (.*)$/))) opts.push({ text: m[2], right: m[1] === "x" });
    else if ((m = line.match(/^= (.*)$/))) accept.push(m[1]);
    else if ((m = line.match(/^> ?(.*)$/))) why.push(m[1]);
    else q.push(line);
  }
  return { q: q.join("\n"), opts, accept, why: why.join("\n") };
}
function parseKV(text) {
  return Object.fromEntries(text.split("\n").filter(l => l.includes(":")).map(l => {
    const i = l.indexOf(":");
    return [l.slice(0, i).trim(), l.slice(i + 1).trim()];
  }));
}
const countBlocks = md => (md.match(/^```(quiz|exercise)\s*$/gm) || []).length;

// ---- progress ----
function lessonDone(id) {
  const ids = Object.keys(state.quiz).concat(Object.keys(state.ex));
  return ids.filter(k => k.startsWith(id + ":") && (state.quiz[k] || state.ex[k] === "done")).length;
}
function dotClass(id) {
  const n = counts[id], d = lessonDone(id);
  if (n === 0) return state.seen[id] ? "done" : "";
  return d >= n ? "done" : d > 0 || state.seen[id] ? "part" : "";
}

// ---- sidebar + home ----
function renderToc(current) {
  $("#toc").innerHTML = course.modules.map(m => `
    <section class="mod"><h2>Module ${m.n}<b>${esc(m.title)}</b></h2><ol>
      ${m.lessons.map(l => l.coming
        ? `<li><span><i class="dot"></i>${esc(l.title)} (coming)</span></li>`
        : `<li><a href="#/${l.id}" ${l.id === current ? 'aria-current="page"' : ""}><i class="dot ${dotClass(l.id)}"></i>${esc(l.title)}</a></li>`
      ).join("")}
    </ol></section>`).join("");
}
function renderHome() {
  renderToc(null);
  const next = lessons.find(l => dotClass(l.id) !== "done") || lessons[0];
  $("#main").innerHTML = `<article class="sheet">
    <p class="kicker">UBC CPEN 221, Fall 2026</p>
    <h1>Learn it by writing the code.</h1>
    <p>Each lesson explains one idea, asks you a few questions, then hands you a Java file with failing tests. Open it in VS Code, make the tests pass, and come back here to check.</p>
    <p><a href="#/${next.id}"><b>Continue: ${esc(next.title)}</b></a></p>
    <div class="mods">${course.modules.map(m => {
      const ls = m.lessons.filter(l => !l.coming);
      const total = ls.reduce((a, l) => a + Math.max(counts[l.id], 1), 0);
      const done = ls.reduce((a, l) => a + (counts[l.id] ? lessonDone(l.id) : state.seen[l.id] ? 1 : 0), 0);
      const first = ls[0];
      return `<a class="modcard" href="${first ? "#/" + first.id : "#/"}"><span class="n">${m.n}</span><div>
        <h3>${esc(m.title)}</h3><p>${esc(m.blurb)}</p>
        <div class="meter"><span style="width:${total ? Math.round(100 * done / total) : 0}%"></span></div></div></a>`;
    }).join("")}</div></article>`;
}

// ---- lesson ----
async function renderLesson(id) {
  const i = lessons.findIndex(l => l.id === id);
  if (i < 0) return renderHome();
  const lesson = lessons[i], md = await (await fetch(`/lessons/${id}.md`, { cache: "no-cache" })).text();
  const quizzes = [], exercises = [];
  const renderer = {
    code({ text, lang }) {
      if (lang === "quiz") { quizzes.push(parseQuiz(text)); return `<div class="quiz" data-i="${quizzes.length - 1}"></div>`; }
      if (lang === "exercise") { exercises.push(parseKV(text)); return `<div class="ex" data-i="${exercises.length - 1}"></div>`; }
      if (lang === "video") return `<div class="videos"><p class="kicker">Watch first</p>${text.trim().split("\n").map(l => {
        const [vid, title] = l.split("|").map(s => s.trim());
        return `<figure><iframe src="https://www.youtube-nocookie.com/embed/${encodeURIComponent(vid)}" title="${esc(title)}" loading="lazy" allowfullscreen
          allow="encrypted-media; picture-in-picture" referrerpolicy="strict-origin-when-cross-origin"></iframe><figcaption>${esc(title)}</figcaption></figure>`;
      }).join("")}</div>`;
      return false;
    },
  };
  const html = new marked.Marked({ renderer }).parse(md);
  const prev = lessons[i - 1], next = lessons[i + 1];
  $("#main").innerHTML = `<article class="sheet"><p class="kicker">Module ${lesson.module}</p>${html}
    <nav class="pager">${prev ? `<a href="#/${prev.id}">Back: ${esc(prev.title)}</a>` : "<span></span>"}
    ${next ? `<a href="#/${next.id}">Next: ${esc(next.title)}</a>` : `<a href="#/">All modules</a>`}</nav></article>`;
  document.querySelectorAll(".quiz").forEach(el => mountQuiz(el, quizzes[el.dataset.i], `${id}:q${el.dataset.i}`));
  document.querySelectorAll(".ex").forEach(el => mountExercise(el, exercises[el.dataset.i], `${id}:e${el.dataset.i}`, lesson));
  document.querySelectorAll("pre code").forEach(c => hljs.highlightElement(c));
  state.seen[id] = true; save();
  renderToc(id);
  window.scrollTo(0, 0); $("#main").focus({ preventScroll: true });
}

function mountQuiz(el, quiz, key) {
  const multi = quiz.opts.filter(o => o.right).length > 1, typed = quiz.accept.length > 0;
  el.innerHTML = `<div class="q">${marked.parse(quiz.q)}</div>
    ${typed ? `<input type="text" aria-label="Your answer" placeholder="Type your answer">`
      : `<div class="opts" role="group">${quiz.opts.map((o, j) => `<label><input type="${multi ? "checkbox" : "radio"}" name="${key}" value="${j}"> <span>${marked.parseInline(o.text)}</span></label>`).join("")}</div>`}
    ${multi ? "<p><small>Select every correct answer.</small></p>" : ""}
    <button>Check</button> <button class="quiet" data-ask>Ask Claude about this</button> <div class="verdict" hidden></div>`;
  if (state.quiz[key]) el.classList.add("solved");
  el.querySelectorAll("pre code").forEach(c => hljs.highlightElement(c));
  $("[data-ask]", el).onclick = () => {
    const mine = typed ? $("input", el).value : [...el.querySelectorAll("input:checked")].map(x => quiz.opts[+x.value].text).join("; ");
    openAsk(`About this quiz question:\n\n${quiz.q.trim()}\n${quiz.opts.map(o => "- " + o.text).join("\n")}\n\nMy answer: ${mine || "(none yet)"}\n\nI don't get `);
  };
  const norm = s => s.toLowerCase().replace(/\s+/g, "");
  $("button", el).onclick = () => {
    let right;
    if (typed) right = quiz.accept.some(a => norm(a) === norm($("input", el).value));
    else {
      const picked = [...el.querySelectorAll("input:checked")].map(x => +x.value);
      right = quiz.opts.every((o, j) => o.right === picked.includes(j));
      el.querySelectorAll("label").forEach((lab, j) => {
        lab.classList.toggle("right", quiz.opts[j].right && picked.includes(j));
        lab.classList.toggle("wrong", !quiz.opts[j].right && picked.includes(j));
      });
    }
    const v = $(".verdict", el);
    v.hidden = false;
    v.className = "verdict " + (right ? "right" : "wrong");
    v.innerHTML = right
      ? `<strong>Correct.</strong>${marked.parse(quiz.why)}`
      : `<strong>Not yet.</strong><p>Read the code again stage by stage, then try once more.</p><button class="quiet">Show the answer</button>`;
    if (!right) $("button", v).onclick = () => {
      const ans = typed ? `<p>Answer: <code>${esc(quiz.accept[0])}</code></p>` : "";
      v.innerHTML = `<strong>Answer</strong>${ans}${marked.parse(quiz.why)}`;
      if (!typed) el.querySelectorAll("label").forEach((lab, j) => lab.classList.toggle("right", quiz.opts[j].right));
    };
    if (right) { state.quiz[key] = true; el.classList.add("solved"); save(); renderToc(location.hash.slice(2)); }
  };
}

function mountExercise(el, ex, key, lesson) {
  const vs = p => `vscode://file${practiceRoot}/${p}`;
  el.innerHTML = `<h3>${esc(ex.title)}</h3><div class="file">${esc(ex.file)}</div>
    <div class="bar"><a class="vs" href="${vs(ex.file)}">Open in VS Code</a>
      <button data-t="test">Run quick tests</button>
      ${ex.grade ? `<button data-t="grade">Run full grading tests</button>` : ""}
      <button class="quiet" data-copy>Ask Claude for a hint</button>
      ${ex.solution ? `<a class="vs sol" href="${vs(ex.solution)}" hidden style="background:transparent;border:1.5px solid #6c7f94">Compare with the solution</a>` : ""}</div>
    <div class="strip"></div><div class="status">${state.ex[key] === "done" ? "Passed before. Run again any time." : "Not run yet. The tests fail until you write the code."}</div>
    <ul class="results"></ul>`;
  let last = "not run yet", runs = 0;
  el.querySelectorAll("button[data-t]").forEach(b => b.onclick = async () => {
    const full = b.dataset.t === "grade";
    el.querySelectorAll("button").forEach(x => x.disabled = true);
    $(".status", el).className = "status";
    $(".status", el).textContent = "Compiling and running tests…";
    const classes = full ? [ex.smoke, ex.grade] : [ex.smoke];
    let r;
    try {
      r = await (await fetch("/api/run", { method: "POST", body: JSON.stringify({ task: full ? "grade" : "test", classes }) })).json();
    } catch {
      r = { ok: false, compileError: "The course server is not running. Double-click start.command in the course folder." };
    }
    el.querySelectorAll("button").forEach(x => x.disabled = false);
    if (!r.ok) {
      $(".strip", el).innerHTML = "";
      $(".status", el).textContent = "It did not compile. All exercises share one project, so an error in ANY exercise file (check the file name below) stops every test, like on the quiz.";
      $(".results", el).innerHTML = `<li><pre class="err">${esc(r.compileError)}</pre></li>`;
      last = "compile error:\n" + r.compileError;
      return;
    }
    const pass = r.tests.filter(t => t.passed).length, all = pass === r.tests.length;
    $(".strip", el).innerHTML = r.tests.map(t => `<i class="${t.passed ? "p" : "f"}" title="${esc(t.name)}"></i>`).join("");
    const s = $(".status", el);
    s.textContent = `${pass} of ${r.tests.length} ${full ? "grading" : "quick"} tests pass.` + (all ? (full || !ex.grade ? " Done." : " Now run the full grading tests.") : "");
    s.classList.toggle("win", all);
    const human = n => n.replace(/([A-Z])/g, " $1").toLowerCase();
    $(".results", el).innerHTML = r.tests.map(t => `<li class="${t.passed ? "p" : "f"}"><b>${esc(t.cls.replace(/(Smoke|Grade)Test$/, ""))}: ${esc(human(t.name))}</b>
      ${t.message ? `<pre>${esc(t.message)}</pre>` : ""}</li>`).join("");
    last = r.tests.map(t => `${t.passed ? "PASS" : "FAIL"} ${t.cls}.${t.name}${t.message ? "\n  " + t.message.split("\n")[0] : ""}`).join("\n");
    if (all && (full || !ex.grade)) { state.ex[key] = "done"; save(); renderToc(lesson.id); }
    const sol = $(".sol", el); if (sol && (all || ++runs >= 3)) sol.hidden = false;  // peek only after a real attempt
  });
  $("[data-copy]", el).onclick = () => {
    openAsk(
      `I'm doing the CPEN 221 practice lesson "${lesson.title}", exercise "${ex.title}" in course/practice/${ex.file}.\n` +
      `My latest test results:\n${last}\n\nGive me a hint about the one idea I'm missing. Don't write the code for me.`);
  };
}

// ---- Ask Claude panel: /api/ask runs Claude Code in the course folder ----
let askSession = sessionStorage.getItem("ask-session");
$("#ask-log").innerHTML = sessionStorage.getItem("ask-log") || "";
function openAsk(text) {
  $("#ask").hidden = false; $("#ask-toggle").setAttribute("aria-expanded", "true");
  if (text) $("#ask-input").value = text;
  $("#ask-input").focus();
}
function closeAsk() { $("#ask").hidden = true; $("#ask-toggle").setAttribute("aria-expanded", "false"); $("#ask-toggle").focus(); }
function addMsg(who, html) {
  const d = document.createElement("div");
  d.className = "msg " + who; d.innerHTML = html;
  $("#ask-log").append(d); d.scrollIntoView({ block: "end" });
  return d;
}
$("#ask-toggle").onclick = () => $("#ask").hidden ? openAsk() : closeAsk();
$("#ask-close").onclick = closeAsk;
$("#ask-new").onclick = () => { askSession = null; $("#ask-log").innerHTML = ""; sessionStorage.removeItem("ask-session"); sessionStorage.removeItem("ask-log"); $("#ask-input").focus(); };
$("#ask").onkeydown = e => { if (e.key === "Escape") closeAsk(); };
$("#ask-input").onkeydown = e => { if (e.key === "Enter" && !e.shiftKey) { e.preventDefault(); $("#ask-form").requestSubmit(); } };
$("#ask-form").onsubmit = async e => {
  e.preventDefault();
  const text = $("#ask-input").value.trim(), send = $("#ask-form button");
  if (!text || send.disabled) return;
  $("#ask-input").value = ""; send.disabled = true;
  addMsg("me", `<p>${esc(text).replace(/\n/g, "<br>")}</p>`);
  const wait = addMsg("claude", "<p><i>Thinking…</i></p>");
  const id = location.hash.slice(2);
  const where = id ? `(I'm on the course site, lesson course/lessons/${id}.md.)\n\n` : "(I'm on the course site home page.)\n\n";
  try {
    const r = await (await fetch("/api/ask", { method: "POST", body: JSON.stringify({ message: where + text, session: askSession }) })).json();
    if (r.session) sessionStorage.setItem("ask-session", askSession = r.session);
    wait.innerHTML = r.ok ? marked.parse(r.reply) : `<p class="err">${esc(r.error || "Claude did not answer.")}</p>`;
  } catch {
    wait.innerHTML = "<p>The course server is not running. Double-click start.command in the course folder.</p>";
  }
  wait.querySelectorAll("pre code").forEach(c => hljs.highlightElement(c));
  wait.scrollIntoView({ block: "end" });
  sessionStorage.setItem("ask-log", $("#ask-log").innerHTML);
  send.disabled = false; $("#ask-input").focus();
};

// ---- boot ----
async function boot() {
  [course, { practiceRoot }] = await Promise.all([
    fetch("/lessons/course.json", { cache: "no-cache" }).then(r => r.json()),
    fetch("/api/config").then(r => r.json()),
  ]);
  lessons = course.modules.flatMap(m => m.lessons.filter(l => !l.coming).map(l => ({ ...l, module: m.n })));
  await Promise.all(lessons.map(async l => counts[l.id] = countBlocks(await (await fetch(`/lessons/${l.id}.md`, { cache: "no-cache" })).text())));
  const route = () => { const id = location.hash.slice(2); id ? renderLesson(id) : renderHome(); };
  window.onhashchange = route;
  route();
}
boot();
