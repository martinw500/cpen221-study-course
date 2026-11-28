# Stronger and weaker statements

By the end of this lesson you can compare two statements about a value, say which one is stronger (or that they are equivalent, or not comparable), and prove a "no" with a single value.

## Step 1: A statement is a set of values

A precondition such as `requires: x > 5` is a **statement**: for each value of `x` it is either true or false. In Java, a statement about an `int` is just a `boolean` expression, like `x > 5`.

A useful way to picture a statement is as the **set of values that make it true**:

```text
x > 0   is true for   1  2  3  4  5  6  7  8  9 ...
x > 5   is true for                  6  7  8  9 ...
```

Every value that makes `x > 5` true also makes `x > 0` true. The set for `x > 5` sits inside the set for `x > 0`. So knowing "`x > 5`" tells you more than knowing "`x > 0`": it pins `x` down to fewer values.

That is the definition this unit is built on:

**P is stronger than Q when every value that makes P true also makes Q true.** Then Q is **weaker** than P.

So `x > 5` is stronger than `x > 0`. Stronger means *more specific*: its set sits inside the other one.

Why care? A spec's precondition and postcondition are statements. In the next lesson you will compare whole specs, and that comes down to comparing these statements.

```quiz
P is `x > 3 && x < 8`. Q is `x >= 0 && x < 10`. (`x` is an `int`.) Which values make Q true but P false? Select all.

- [x] `0`
- [x] `3`
- [ ] `5` :: `5 > 3` and `5 < 8`, so P is true. Q is true too. A value in both sets is not in the gap.
- [x] `8`
- [ ] `10` :: `10 < 10` is false, so Q is false. The gap holds values where Q is true and P is false.

> P's set is 4 to 7, and Q's set is 0 to 9. The values only Q allows are 0, 1, 2, 3, 8 and 9. Watch the edges: `x > 3` leaves out 3 itself, and `x < 8` leaves out 8.
```

```code
title: The values in the gap
hint: Loop `x` from `lo` to `hi`, both included.
hint: Add `x` to the list when Q is true and P is false: `x >= 0 && !(1 <= x && x <= 12)`.
hint: `for (int x = lo; x <= hi; x++) { if (x >= 0 && !(1 <= x && x <= 12)) out.add(x); }`
P is `1 <= x && x <= 12` (a month number). Q is `x >= 0`. Every month number is at least 0, so P is stronger.

Write `static List<Integer> onlyInQ(int lo, int hi)`. It returns, smallest first, every `x` from `lo` to `hi` (both included) that makes Q true and P false.

For example, `onlyInQ(-2, 15)` is `[0, 13, 14, 15]`.

~~~starter
import java.util.*;

static List<Integer> onlyInQ(int lo, int hi) {
    List<Integer> out = new ArrayList<>();
    return out;
}
~~~
~~~check
import java.util.*;
Check.check("onlyInQ(-2, 15)", List.of(0, 13, 14, 15), () -> onlyInQ(-2, 15));
Check.check("onlyInQ(1, 12)", List.of(), () -> onlyInQ(1, 12));
Check.check("onlyInQ(-5, -1)", List.of(), () -> onlyInQ(-5, -1));
Check.check("onlyInQ(0, 0)", List.of(0), () -> onlyInQ(0, 0));
Check.check("onlyInQ(12, 14)", List.of(13, 14), () -> onlyInQ(12, 14));
~~~
~~~solution
import java.util.*;

static List<Integer> onlyInQ(int lo, int hi) {
    List<Integer> out = new ArrayList<>();
    for (int x = lo; x <= hi; x++) {
        if (x >= 0 && !(1 <= x && x <= 12)) {
            out.add(x);
        }
    }
    return out;
}
~~~
```

## Step 2: Four possible answers

When you compare two statements P and Q, there are exactly four possible answers:

- **P is stronger than Q**: P's set is inside Q's set.
- **Q is stronger than P**: Q's set is inside P's set.
- **Equivalent**: each is stronger than the other, so the sets are the same. For an `int`, `x > 5` and `x >= 6` are equivalent.
- **Not comparable**: neither set is inside the other.

When P is stronger than Q and they are not equivalent, P is **strictly stronger**.

Here is a pair that is not comparable, `x % 2 == 0` (even) and `x > 0`:

```text
x % 2 == 0   ... -4  -2   0       2       4       6 ...
x > 0                         1   2   3   4   5   6 ...
```

- `-2` makes "even" true and "`x > 0`" false. So "even" is **not** stronger than "`x > 0`".
- `3` makes "`x > 0`" true and "even" false. So "`x > 0`" is **not** stronger than "even".

Neither is stronger: not comparable.

Notice how each "not" was proved: with **one value**, a **counterexample**. To show P is *not* stronger than Q, find one value that makes P true and Q false. To show P *is* stronger, you have to be sure about every value. This is the same pattern as "does this code satisfy the spec?" from earlier in the module.

You will also hear "P **implies** Q". It means the same as "P is stronger than Q": whenever P is true, Q is true too.

```quiz
In which pairs is the first statement stronger than the second? (`x` is an `int`; `s` is a `String` that is not null.) Select all.

- [x] `x == 4` and `x % 2 == 0`
- [ ] `x > 0` and `x > 5` :: `3` makes `x > 0` true and `x > 5` false. That one value shows the first is not stronger. It is the second that is stronger.
- [ ] `x % 2 == 0` and `x % 3 == 0` :: `2` makes the first true and the second false. (And `3` does the opposite, so this pair is not comparable.)
- [x] `s.length() >= 3` and `!s.isEmpty()`
- [x] `x > 0 && x < 50` and `x < 100`
- [ ] `x == 3` and `x > 5` :: `x == 3` is true for only one value, but 3 is not above 5. A smaller set is not enough: it has to sit *inside* the other set. (This pair is not comparable.)

> Check each pair by hunting for a value that makes the first true and the second false. For `x == 4` the only value is 4, and 4 is even. Every string with at least 3 characters is not empty. Every `x` between 1 and 49 is below 100. In those three pairs no counterexample exists, so the first is stronger. For the other three, a single value breaks the claim.
```

```code
title: One value each
hint: For each pair you need a value that makes P **true** and Q **false**. Check both halves.
hint: Pair 1: an even number that is not above 0. Pair 2: a number below 10 that is not between 1 and 9.
hint: For example `return new int[]{-2, 0, 5};` (5 is a multiple of 5 but not of 10).
None of these three pairs has "P stronger than Q". Prove each one with a counterexample.

| Pair | P | Q |
| --- | --- | --- |
| 1 | `x % 2 == 0` | `x > 0` |
| 2 | `x < 10` | `0 < x && x < 10` |
| 3 | `x % 5 == 0` | `x % 10 == 0` |

Write `static int[] counterexamples()`. It returns three values, one per pair in order. Each value must make that pair's P true and its Q false.

~~~starter
static int[] counterexamples() {
    return new int[]{1, 1, 1};
}
~~~
~~~check
int[] c = counterexamples();
Check.check("you returned 3 values", true, () -> c != null && c.length == 3);
Check.check("pair 1: x % 2 == 0 is true and x > 0 is false", true, () -> c.length > 0 && c[0] % 2 == 0 && !(c[0] > 0));
Check.check("pair 2: x < 10 is true and 0 < x && x < 10 is false", true, () -> c.length > 1 && c[1] < 10 && !(0 < c[1] && c[1] < 10));
Check.check("pair 3: x % 5 == 0 is true and x % 10 == 0 is false", true, () -> c.length > 2 && c[2] % 5 == 0 && !(c[2] % 10 == 0));
~~~
~~~solution
static int[] counterexamples() {
    return new int[]{-2, 0, 5};
}
~~~
```

## Step 3: Making a statement stronger or weaker

Two tools change a statement's set:

- `&&` adds a condition. `P && R` is true only when P is true, so `P && R` is **stronger than or equivalent to** P. It can only drop values.
- `||` adds an alternative. `P || R` is true whenever P is true, so `P || R` is **weaker than or equivalent to** P. It can only add values.

The "or equivalent" part matters. If the new condition drops no value, nothing changes. `x > 10 && x > 3` is just `x > 10`: every value above 10 is already above 3.

Take Q = `0 < x && x < 100`:

```java
static boolean q(int x)       { return 0 < x && x < 100; }
static boolean tighter(int x) { return 0 < x && x < 100 && x % 2 == 0; }   // drops the odd numbers: strictly stronger
static boolean looser(int x)  { return (0 < x && x < 100) || x == -1; }    // adds -1: strictly weaker
```

To be sure a change is *strict*, name a value it dropped or added. `tighter` drops 1. `looser` adds -1.

```quiz
P is `x >= 0 && x < 100`. Q is `x >= 0 && x < 100 && x != -5`. Compared with P, is Q stronger, weaker, equivalent, or not comparable? Type one word.

= equivalent
= equal
= the same
hint: `&&` can only drop values. Which value does `&& x != -5` drop?
hint: Is there a value that makes P true and Q false? It would have to be `-5`. Does `-5` make P true?

> `&& x != -5` would drop the value -5, but -5 already fails `x >= 0`, so it was never in P's set. No value is dropped, so the two statements have exactly the same set: equivalent. Adding a condition does not always make a statement strictly stronger.
```

```code
title: One stronger, one weaker
hint: Right now both return Q itself, which is equivalent, not strictly stronger or weaker. Each one must drop or add at least one value.
hint: For `stronger`, keep Q and add a condition with `&&` that some value in 1 to 99 fails. For `weaker`, keep Q and add an alternative with `||` that some value outside 1 to 99 meets.
hint: For example `return 0 < x && x < 100 && x != 50;` and `return (0 < x && x < 100) || x == 0;`
Q is `0 < x && x < 100`. Write two statements as methods:

- `static boolean stronger(int x)`: strictly stronger than Q, and still true for at least one value.
- `static boolean weaker(int x)`: strictly weaker than Q, and still false for at least one value.

The checks try every `x` from -1000 to 1000. Use statements different from the examples above.

~~~starter
static boolean stronger(int x) {
    return 0 < x && x < 100;
}

static boolean weaker(int x) {
    return 0 < x && x < 100;
}
~~~
~~~check
import java.util.function.IntPredicate;
IntPredicate q = x -> 0 < x && x < 100;
java.util.function.BiFunction<IntPredicate, IntPredicate, String> firstGap = (pp, qq) -> {
    for (int x = -1000; x <= 1000; x++) if (pp.test(x) && !qq.test(x)) return "x = " + x;
    return "none";
};
IntPredicate s = x -> stronger(x), w = x -> weaker(x);
Check.check("stronger: a value where stronger(x) is true but Q is false", "none", () -> firstGap.apply(s, q));
Check.check("stronger: drops at least one value of Q", true, () -> !firstGap.apply(q, s).equals("none"));
Check.check("stronger: true for at least one value", true, () -> { for (int x = -1000; x <= 1000; x++) if (stronger(x)) return true; return false; });
Check.check("weaker: a value where Q is true but weaker(x) is false", "none", () -> firstGap.apply(q, w));
Check.check("weaker: adds at least one value outside Q", true, () -> !firstGap.apply(w, q).equals("none"));
Check.check("weaker: false for at least one value", true, () -> { for (int x = -1000; x <= 1000; x++) if (!weaker(x)) return true; return false; });
~~~
~~~solution
static boolean stronger(int x) {
    return 0 < x && x < 100 && x != 50;
}

static boolean weaker(int x) {
    return (0 < x && x < 100) || x == 0;
}
~~~
```

## Step 4: Put it together: longer is not stronger

A common wrong rule: "the statement with more words is stronger." Length tells you nothing. Three examples:

- `x > 0 || x < -5` is longer than `x > 0`, but **weaker**: the `||` adds -6, -7, and so on.
- `x == 42` is much shorter than `0 < x && x < 100`, but **stronger**: its set is just {42}.
- `s.startsWith("a")` shares no words with `!s.isEmpty()`, but it is **stronger**: a string that starts with "a" cannot be empty.

The only reliable method is the one from Step 2. Never count words. Look for a value that one statement allows and the other does not.

```quiz
Sam says `s.length() > 4 || s.equals("hi")` is stronger than `s.length() > 4`, because it says more. Which string proves Sam wrong?

- [x] `"hi"`
- [ ] `"hello"` :: It has 5 characters, so both statements are true. A value that makes both true proves nothing.
- [ ] `""` :: Both statements are false for `""`. A counterexample must make Sam's statement true and the other one false.
- [ ] `"hey"` :: 3 characters, and it is not `"hi"`, so both statements are false.

> For Sam's statement to be stronger, every string it allows must also have more than 4 characters. `"hi"` makes it true (through the `||`) but has only 2 characters. One counterexample is enough. The `||` made the statement weaker, not stronger.
```

Checking every value by hand gets slow, so let the computer try them. Here a statement is an object with one method:

```java
interface Statement {
    boolean holds(int x);   // true when x makes the statement true
}
```

If `p` is a `Statement`, `p.holds(7)` says whether 7 is in its set. The checks build the statements and pass them in.

```code
title: Compare two statements
hint: Loop `x` from `lo` to `hi`. Keep two `boolean` flags: one for "found a value where P is true and Q is false", one for the opposite.
hint: P is stronger when the first flag never got set (no counterexample). Q is stronger when the second flag never got set. Both unset means equivalent.
hint: After the loop: `if (!pOnly && !qOnly) return "equivalent"; if (!pOnly) return "P stronger"; if (!qOnly) return "Q stronger"; return "not comparable";`
Write `static String compare(Statement p, Statement q, int lo, int hi)`. It tries every `x` from `lo` to `hi` and returns one of:

- `"P stronger"`: P is strictly stronger than Q on that range
- `"Q stronger"`: Q is strictly stronger than P
- `"equivalent"`: they agree on every value
- `"not comparable"`: each one has a value the other does not

For example, with P = `x > 5` and Q = `x > 0` on -50 to 50, the answer is `"P stronger"`.

~~~starter
interface Statement {
    boolean holds(int x);
}

static String compare(Statement p, Statement q, int lo, int hi) {
    return "not comparable";
}
~~~
~~~check
Check.check("compare(x > 5, x > 0, -50, 50)", "P stronger", () -> compare(x -> x > 5, x -> x > 0, -50, 50));
Check.check("compare(x > 0, x > 5, -50, 50)", "Q stronger", () -> compare(x -> x > 0, x -> x > 5, -50, 50));
Check.check("compare(x > 5, x >= 6, -50, 50)", "equivalent", () -> compare(x -> x > 5, x -> x >= 6, -50, 50));
Check.check("compare(x % 2 == 0, x > 0, -50, 50)", "not comparable", () -> compare(x -> x % 2 == 0, x -> x > 0, -50, 50));
Check.check("compare(x > 0 || x < -5, x > 0, -50, 50)", "Q stronger", () -> compare(x -> x > 0 || x < -5, x -> x > 0, -50, 50));
Check.check("compare(x == 42, 0 < x && x < 100, -50, 150)", "P stronger", () -> compare(x -> x == 42, x -> 0 < x && x < 100, -50, 150));
~~~
~~~solution
interface Statement {
    boolean holds(int x);
}

static String compare(Statement p, Statement q, int lo, int hi) {
    boolean pOnly = false;
    boolean qOnly = false;
    for (int x = lo; x <= hi; x++) {
        if (p.holds(x) && !q.holds(x)) pOnly = true;
        if (q.holds(x) && !p.holds(x)) qOnly = true;
    }
    if (!pOnly && !qOnly) return "equivalent";
    if (!pOnly) return "P stronger";
    if (!qOnly) return "Q stronger";
    return "not comparable";
}
~~~
```

One honest limit: your method only looks at `lo` to `hi`. On -100 to 100, `x < 1000` and `x < 2000` look equivalent, but 1500 tells them apart. A "no" from one value is a proof. A "yes" from a range is only evidence, unless you reason about every value.

## Recap

- A statement is the set of values that make it true.
- P is **stronger** than Q when every value that makes P true also makes Q true ("P implies Q"). Stronger means more specific: its set sits inside the other set.
- Two statements can be: one stronger, the other stronger, equivalent (same set), or **not comparable** (neither set inside the other).
- One counterexample (P true, Q false) proves P is not stronger than Q.
- `&&` can only make a statement stronger or leave it equivalent; `||` can only make it weaker or leave it equivalent. Length proves nothing: look for a value.
