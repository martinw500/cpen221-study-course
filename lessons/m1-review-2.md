# Review: testing and spec strength

By the end of this lesson you can choose tests from a spec (as code and as data), say what coverage does and does not prove, compare specs in a table, and pick the tests that tell two specs apart.

The steps are mixed on purpose. If something feels rusty, the hints and the explanations after each question repeat the key point.

## Step 1: Choose tests from the spec

Ideas from Unit 3:

- Split the inputs into **groups** the spec treats alike, and test one input from each group. Test **boundaries** (the edges of a group) as well. A promised exception is a group too.
- A test is **valid** for a spec if every correct implementation passes it. A test that breaks the precondition, or expects more than the spec promises, is not valid.
- **Coverage** says which parts of the code ran. It does not say the answers were checked.

```quiz
`firstN` has this spec. In every test below, `a` is `{5, 6, 7}`.

~~~text
requires: a is not null
effects:  returns a new array with the first n elements of a
throws:   IllegalArgumentException if n < 0 or n > a.length
~~~

Which suites contain only valid tests **and** use every group of `n` (below 0, equal to 0, between 0 and the length, equal to the length, above the length)? Select all.

- [x] `n = -1` throws, `n = 0` gives `{}`, `n = 2` gives `{5, 6}`, `n = 3` gives `{5, 6, 7}`, `n = 4` throws.
- [x] `n = -1` throws, `n = 0` gives `{}`, `n = 1` gives `{5}`, `n = 3` gives `{5, 6, 7}`, `n = 4` throws.
- [ ] `n = -1` throws, `n = 0` gives `{}`, `n = 2` gives `{5, 6}`, `n = 3` gives `{5, 6, 7}`. :: No test has `n` above the length, so that exception group is never tried.
- [ ] The first suite, plus one more test: `firstN(null, 1)` throws `NullPointerException`. :: That test breaks `requires: a is not null`, so the spec promises nothing about it. A suite with an invalid test is not allowed.
- [ ] `n = 0` gives `{}`, `n = 2` gives `{6, 7}`, `n = 3` gives `{5, 6, 7}`, `n = 4` throws. :: `firstN(a, 2)` is `{5, 6}`, the *first* two. This test expects the wrong answer, and it also skips `n < 0`.

> Count the groups first: below 0, 0, in between, equal to the length, above it. Then check that each test obeys `requires` and expects only what the spec promises.
```

Tests can also be written as **data**: a table of rows, where each row is an input and the expected answer. The exercise below asks for the rows only. The page runs them against a correct version and against three broken versions.

```code
title: Catch three broken leap-year checks
mode: method
hint: Press Check and read which bugs are still missed. Each name says what the bug does wrong.
hint: The rule has three groups, so try one year from each, plus one ordinary year: 2024 (divisible by 4), 2023 (not), 1900 (divisible by 100), 2000 (divisible by 400).
hint: The last bug treats every multiple of 200 as a leap year. 1900 is not a multiple of 200, so this bug gets 1900 right. You need a year divisible by 200 but not by 400, such as 1800.
Write `static int[][] tests()` that returns rows `{year, expected}` for `isLeap(year)`. Use `1` for a leap year and `0` for a year that is not.

~~~text
requires: year >= 1
effects:  returns true exactly when year is a leap year:
          divisible by 4, except years divisible by 100 are not,
          except years divisible by 400 are
~~~

Every row must be valid and have the right answer. Together the rows must catch all three broken versions. For example, `{2023, 0}` says `isLeap(2023)` should be `false`.

~~~starter
static int[][] tests() {
    return new int[][]{
        {2023, 0},
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
int[][] rows = tests();
IntPredicate truth = y -> (y % 4 == 0 && y % 100 != 0) || y % 400 == 0;
IntPredicate noHundredRule = y -> y % 4 == 0;
IntPredicate noFourHundredRule = y -> y % 4 == 0 && y % 100 != 0;
IntPredicate twoHundredRule = y -> (y % 4 == 0 && y % 100 != 0) || y % 200 == 0;
List<String> bad = new ArrayList<>();
List<int[]> good = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    int[] r = rows[i];
    if (r.length != 2) bad.add("row " + (i + 1) + " needs exactly 2 numbers: year, expected");
    else if (r[0] < 1) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": breaks the precondition year >= 1");
    else if (r[1] != (truth.test(r[0]) ? 1 : 0)) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": the right answer for " + r[0] + " is " + (truth.test(r[0]) ? 1 : 0));
    else good.add(r);
}
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("bug 'only checks divisible by 4'", "caught", () -> good.stream().anyMatch(r -> (noHundredRule.test(r[0]) ? 1 : 0) != r[1]) ? "caught" : "missed");
Check.check("bug 'forgets the 400 rule'", "caught", () -> good.stream().anyMatch(r -> (noFourHundredRule.test(r[0]) ? 1 : 0) != r[1]) ? "caught" : "missed");
Check.check("bug 'treats every multiple of 200 as leap'", "caught", () -> good.stream().anyMatch(r -> (twoHundredRule.test(r[0]) ? 1 : 0) != r[1]) ? "caught" : "missed");
~~~
~~~solution
static int[][] tests() {
    return new int[][]{
        {2024, 1},
        {2023, 0},
        {1900, 0},
        {2000, 1},
        {1800, 0}
    };
}
~~~
```

Branch coverage asks whether each `if` condition as a whole came out both `true` and `false`. It does not look at the parts inside `&&` and `||` one by one.

```quiz
~~~java
static String zone(int x, int y) {
    if (x > 0 && y > 0) {
        return "both";
    }
    return "other";
}
~~~

A suite has two tests: `zone(1, 1)` is `"both"`, and `zone(-1, 1)` is `"other"`. It runs every statement and gives the `if` both outcomes. Which changes to the code would the suite **not** notice? Select all.

- [x] Change `x > 0` to `x >= 0`. :: Neither test uses `x = 0`, the only value where the two differ.
- [x] Change `y > 0` to `y >= 0`. :: Both tests use `y = 1`, so no test sits on the edge.
- [x] Delete the `&& y > 0` part, leaving `if (x > 0)`. :: In both tests `y` is positive, so the missing check never matters.
- [ ] Change `&&` to `||`. :: The test `zone(-1, 1)` would then return `"both"` (because `y > 0` is true) and fail, so the suite does notice.
- [ ] Change `y > 0` to `y > 5`. :: `zone(1, 1)` would then return `"other"` and fail, so the suite does notice.

> 100% coverage means every line and both outcomes happened, not that every part of the condition was tested. To notice a changed `y` check, a test needs `y` on each side of 0, with `x > 0`: for example `zone(1, 0)`.
```

## Step 2: Compare specs in a table

Ideas from Unit 4. A spec is **stronger** when it accepts at least as many inputs (a weaker precondition) and promises at least as much about the results (a stronger postcondition). Two specs can also be **not comparable**: one accepts more inputs, but the other promises more.

Here are four specs for `String shortest(List<String> words)`:

| Spec | requires | effects | for an empty list |
| --- | --- | --- | --- |
| P | `words` is not empty | returns a shortest word (any one of them) | not allowed (precondition) |
| Q | `words` is not empty | returns the **first** shortest word | not allowed (precondition) |
| R | nothing | returns a shortest word (any one of them) | throws `NoSuchElementException` |
| S | `words` is not empty, and no word is `""` | returns the **first** shortest word | not allowed (precondition) |

To compare two rows, ask two questions: which one accepts more inputs, and which one allows fewer answers on the inputs they share.

```quiz
Use the table. Which claims are true? Select all.

- [x] Q is stronger than P. :: Same inputs, and Q allows only one answer where P allows any shortest word.
- [x] R is stronger than P. :: R accepts every input P accepts, and also the empty list. On the other inputs, it makes the same promise.
- [ ] R is stronger than Q. :: R accepts more inputs, but on a list like `{"a", "b"}` it allows `"b"`, which Q does not allow. R promises less about the answer, so the two are not comparable.
- [x] S is weaker than Q. :: S refuses more inputs (lists with `""`) and promises the same answer on the rest.
- [ ] P is stronger than S. :: P accepts more inputs, but allows any shortest word where S insists on the first one. Each wins in one way, so they are not comparable.
- [x] R and S are not comparable. :: R accepts more inputs, and S gives a firmer answer on the inputs it accepts.

> Stronger means "accepts at least as much and promises at least as much". When one spec wins on inputs and the other wins on answers, neither is stronger.
>
> The four true claims: Q beats P on answers with the same inputs. R beats P on inputs with the same answers. Q beats S on inputs with the same answers, so S is weaker. R wins on inputs but S wins on answers, so they are not comparable.
```

```code
title: One implementation for every spec
mode: method
hint: Start with the empty list. Spec R wants an exception there, and P, Q and S never call it that way, so throwing is safe for all four.
hint: Spec Q wants the first shortest word, which also satisfies "any shortest word" and S. Keep the best word so far and replace it only when a word is strictly shorter.
hint: `if (words.isEmpty()) throw new NoSuchElementException(); String best = words.get(0); for (String w : words) { if (w.length() < best.length()) best = w; } return best;`
Write `static String shortest(List<String> words)` so that it satisfies **P, Q, R and S** all at once: it returns the first shortest word, and it throws `NoSuchElementException` for an empty list.

For example, `shortest(List.of("bb", "a", "c"))` is `"a"`.

~~~starter
import java.util.*;

static String shortest(List<String> words) {
    return "";
}
~~~
~~~check
import java.util.*;
Check.check("shortest([bb, a, c])", "a", () -> shortest(List.of("bb", "a", "c")));
Check.check("shortest([b, a])", "b", () -> shortest(List.of("b", "a")));
Check.check("shortest([ccc])", "ccc", () -> shortest(List.of("ccc")));
Check.check("shortest([a, bb, a])", "a", () -> shortest(List.of("a", "bb", "a")));
Check.check("shortest([]) throws", "NoSuchElementException", () -> {
    try { return shortest(List.of()); }
    catch (NoSuchElementException e) { return "NoSuchElementException"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
import java.util.*;

static String shortest(List<String> words) {
    if (words.isEmpty()) throw new NoSuchElementException();
    String best = words.get(0);
    for (String w : words) {
        if (w.length() < best.length()) best = w;
    }
    return best;
}
~~~
```

## Step 3: When the spec changes, the tests change

A spec decides which tests are valid. If you move a case from "throws" into the precondition, the spec gets weaker there, and tests that used the case stop being valid.

```quiz
Old spec of `firstN`: `requires: a is not null`, and `throws: IllegalArgumentException if n < 0 or n > a.length`. New spec: `requires: a is not null, and 0 <= n <= a.length`, and no `throws` line. Which statements are true? Select all.

- [x] The old spec is stronger than the new one. :: The old one accepts every `n` and says what happens. The new one refuses some `n`.
- [x] The old test `firstN(a, -1)` throws `IllegalArgumentException` is not valid for the new spec. :: It calls the method outside the new precondition, so the new spec promises nothing about it.
- [x] Every implementation that satisfies the old spec also satisfies the new one. :: It is the one-way rule for a stronger spec. The old code behaves well on every input the new spec allows.
- [ ] Every implementation that satisfies the new spec also satisfies the old one. :: A new-spec implementation may do anything for `n = -1`, such as returning an empty array. That breaks the old promise to throw.

> A stronger spec can replace a weaker one, never the other way round. The tests follow the spec: drop the tests that fall outside the new precondition, and keep the rest.
```

Last question. A test **tells two specs apart** if it is valid for one of them and not for the other. Use specs Q and R from the table for `shortest`.

```quiz
Which tests tell **Q** and **R** apart? Select all.

- [x] `shortest(List.of("bb", "a", "c"))` is `"a"`. :: Valid for Q, which demands the first shortest word. Not valid for R, where a correct implementation may return `"c"`.
- [x] `shortest(List.of())` throws `NoSuchElementException`. :: Valid for R. For Q the empty list breaks the precondition, so the test is not valid.
- [ ] `shortest(List.of("bb", "a"))` is `"a"`. :: There is only one shortest word, so every correct implementation of Q and of R returns it. The test is valid for both.
- [ ] `shortest(List.of("a", "a"))` is `"a"`. :: Both words are the same, so any shortest word is `"a"`. Valid for both.
- [ ] `shortest(List.of("ccc"))` is `"ccc"`. :: A single word is the answer under either spec. Valid for both.

> Q and R are not comparable, so you can find a test in each direction: one that only Q allows (it uses Q's firmer answer) and one that only R allows (it uses R's wider inputs). A test that every correct implementation of both specs passes tells them nothing apart.
```

## Recap

- Choose tests from the spec: one input from every group, the boundaries, and each promised exception. A test must obey `requires` and expect only what the spec promises.
- Tests can be data (rows of input and expected answer). A good set of rows catches the broken versions at their edges.
- 100% coverage means the code ran, not that each part of a condition was tested or that answers were checked.
- A spec is stronger when it accepts at least as many inputs and promises at least as much. When one wins on inputs and the other on answers, they are not comparable.
- A test tells two specs apart when it is valid for one and not for the other.
