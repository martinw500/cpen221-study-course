const test = require("node:test");
const assert = require("node:assert/strict");
const { parseQuiz, parseCode, parseKV, flattenCourse } = require("../app/parse.js");

test("parseQuiz splits option reasons and collects hints", () => {
  const r = parseQuiz("Pick one\n- [x] yes :: because a :: b\n- [ ] no\nhint: think\n= 42\n> why text");
  assert.equal(r.q, "Pick one");
  assert.deepEqual(r.opts, [
    { text: "yes", right: true, why: "because a :: b" },
    { text: "no", right: false, why: "" },
  ]);
  assert.deepEqual(r.accept, ["42"]);
  assert.equal(r.why, "why text");
  assert.deepEqual(r.hints, ["think"]);
});

test("parseCode reads keys, sections, and keeps ~~~java in the prompt", () => {
  const r = parseCode([
    "title: Sum", "mode: main", "hint: one", "hint: two", "Write sum.", "",
    "~~~java", "hint: not a key", "int x;", "~~~",
    "~~~starter", "int f() {", "    return 0;", "}", "~~~",
    "~~~check", "assert f() == 1;", "~~~",
    "~~~solution", "return 1;", "~~~",
  ].join("\n"));
  assert.equal(r.title, "Sum");
  assert.equal(r.mode, "main");
  assert.deepEqual(r.hints, ["one", "two"]);
  assert.match(r.prompt, /Write sum\./);
  assert.match(r.prompt, /~~~java\nhint: not a key\nint x;\n~~~/);
  assert.equal(r.starter, "int f() {\n    return 0;\n}");
  assert.equal(r.check, "assert f() == 1;");
  assert.equal(r.solution, "return 1;");
  assert.equal(r.starterPasses, false);
});

test("parseCode defaults mode and handles starter: passes", () => {
  const r = parseCode("title: T\nstarter: passes\nDo it.");
  assert.equal(r.mode, "method");
  assert.equal(r.starterPasses, true);
  assert.equal(r.starter, "");
});

test("parseKV", () => assert.deepEqual(parseKV("a: 1\nb: x: y"), { a: "1", b: "x: y" }));

test("flattenCourse handles old and unit modules, skips coming", () => {
  const out = flattenCourse({ modules: [
    { n: 0, lessons: [{ id: "a", title: "A" }, { id: "b", title: "B", coming: true }] },
    { n: 1, units: [{ title: "U1", lessons: [{ id: "c", title: "C" }] }] },
  ] });
  assert.deepEqual(out, [
    { id: "a", title: "A", module: 0, unit: null, stepped: false },
    { id: "c", title: "C", module: 1, unit: "U1", stepped: true },
  ]);
});
