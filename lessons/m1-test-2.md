# Partitions and boundaries

```video
uydAyjqTSiw | Equivalence partitioning and boundary values, with an example · Software and Testing Training · 10 min
```

By the end of this lesson you can split a method's inputs into groups that should behave the same, choose test inputs from each group and from every edge, and spot a test that the spec does not allow.

## Step 1: You cannot test every input

An `int` has about four billion values. A method with two `int` inputs has more pairs than you could ever run. So testing is about **choosing** a few inputs that are most likely to find a bug.

The trick is to notice that many inputs are treated alike. Read this spec:

```java
/**
 * Entry fee in dollars.
 *   under 5:  0
 *   5 to 17:  6
 *   18 to 64: 10
 *   65 up:    7
 * @throws IllegalArgumentException if age < 0
 */
static int entryFee(int age)
```

Ages 30 and 31 are treated the same way, so if the code is right for 30 it is very likely right for 31. A **partition** is a group of inputs that the spec treats the same way. Here the groups are:

| Group | Example from the group |
| --- | --- |
| age < 0 (throws) | -10 |
| 0 to 4 | 2 |
| 5 to 17 | 10 |
| 18 to 64 | 40 |
| 65 and up | 80 |

You test **one input from each group**. A promised exception is a group too, and it is the one people forget.

A precondition is not a group. If the spec says `requires: age >= 0` instead of throwing, then a negative age is not allowed, so nothing is promised for it and there is nothing to test.

```quiz
Spec for a parking lot:

~~~java
// requires: hours >= 1
// effects:  returns the fee in dollars:
//           0 for 1 or 2 hours, 10 for 3 to 8 hours, 25 for 9 hours or more
static int parkingFee(int hours)
~~~

How many groups does this spec define for `hours`?

= 3
hint: Count the lines of `effects`. The `requires` line is not a group, because the method promises nothing for those inputs.

> Three groups: 1 to 2, 3 to 8, and 9 or more. `hours < 1` is not a fourth group. The client must not pass it, so the spec promises nothing there and no test can be written for it.
```

```code
title: Which group?
hint: There are three groups, so return `0`, `1` or `2`.
hint: Use `if` and `else if` with the edges of the groups: 1 to 2, 3 to 8, and 9 or more.
hint: `if (hours <= 2) return 0; if (hours <= 8) return 1; return 2;`
Write `static int groupOf(int hours)` for the `parkingFee` spec above. It returns the number of the group that `hours` belongs to: `0` for 1 or 2 hours, `1` for 3 to 8 hours, and `2` for 9 or more. It requires `hours >= 1`.

~~~starter
static int groupOf(int hours) {
    return 0;
}
~~~
~~~check
Check.check("groupOf(1)", 0, () -> groupOf(1));
Check.check("groupOf(2)", 0, () -> groupOf(2));
Check.check("groupOf(3)", 1, () -> groupOf(3));
Check.check("groupOf(8)", 1, () -> groupOf(8));
Check.check("groupOf(9)", 2, () -> groupOf(9));
Check.check("groupOf(40)", 2, () -> groupOf(40));
~~~
~~~solution
static int groupOf(int hours) {
    if (hours <= 2) return 0;
    if (hours <= 8) return 1;
    return 2;
}
~~~
```

## Step 2: Methods with more than one input

When a method has two inputs, partition each one on its own. Then choose tests so that **every group of every input appears at least once**. You do not need every combination: with 3 groups for one input and 3 for another, all combinations would be 9 tests, and with more inputs it explodes. Each test should have a reason.

An example. Spec:

```java
// requires: n >= 0
// effects:  returns s repeated n times in a row; "" if n is 0
static String repeat(String s, int n)
```

Groups for `s`: empty (`""`), or not empty. Groups for `n`: `0`, `1`, or more than `1`. One test can use one group of each input, so three tests are enough to see every group. For example `("", 1)`, `("ab", 0)` and `("cd", 4)`.

```quiz
Which sets of tests for `repeat(s, n)` use every group of both inputs (`s` empty and not empty; `n` equal to 0, equal to 1, more than 1)? Select all.

- [x] `("", 0)`, `("ab", 1)`, `("x", 3)`
- [ ] `("ab", 1)`, `("ab", 2)`, `("ab", 5)` :: `s` is never empty, and `n` is never `0`. Two groups are missing.
- [x] `("", 1)`, `("ab", 0)`, `("cd", 4)`
- [ ] `("", 0)`, `("", 1)`, `("", 2)` :: `s` is empty every time, so the "not empty" group is never tried.

> A set is good when each group of each input shows up at least once. Both correct sets get there with three tests, because one test can use a group of `s` and a group of `n` at the same time. All six combinations would also work, but that is more tests than the groups need.
```

Now pick the tests yourself, as rows like in the last lesson. The spec:

```java
// requires: nothing
// effects:  returns -1 if a * b is negative, 0 if it is zero, 1 if it is positive
static int signOfProduct(int a, int b)
```

Groups for `a`: negative, zero, positive. Groups for `b`: the same three.

```code
title: Every group in three rows
hint: Press Check. It lists the groups of `a` and of `b` that no row uses yet.
hint: Each row uses one group of `a` and one group of `b`. Give each row a different group of `a` and a different group of `b`.
hint: For example `{-2, 0, 0}`, `{0, 5, 0}` and `{3, -4, -1}`. Work out each expected value from the spec.
Write `static int[][] tests()` that returns rows `{a, b, expected}` for `signOfProduct`. Every row must be valid, every group of `a` and every group of `b` must appear in some row, and you may use at most 3 rows.

~~~starter
static int[][] tests() {
    return new int[][]{
        {1, 1, 1}
    };
}
~~~
~~~check
import java.util.*;
int[][] rows = tests();
String[] names = {"negative", "zero", "positive"};
Set<String> aSeen = new TreeSet<>(), bSeen = new TreeSet<>();
List<String> bad = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    int[] r = rows[i];
    if (r.length != 3) { bad.add("row " + (i + 1) + " needs exactly 3 numbers: a, b, expected"); continue; }
    int want = Integer.signum(r[0]) * Integer.signum(r[1]);
    if (r[2] != want) { bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": the spec gives " + want + ", not " + r[2]); continue; }
    aSeen.add(names[Integer.signum(r[0]) + 1]);
    bSeen.add(names[Integer.signum(r[1]) + 1]);
}
List<String> aMissing = new ArrayList<>(), bMissing = new ArrayList<>();
for (String n : names) { if (!aSeen.contains(n)) aMissing.add(n); if (!bSeen.contains(n)) bMissing.add(n); }
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("groups of a that no valid row uses", "none", () -> aMissing.isEmpty() ? "none" : String.join(", ", aMissing));
Check.check("groups of b that no valid row uses", "none", () -> bMissing.isEmpty() ? "none" : String.join(", ", bMissing));
Check.check("rows used (at most 3)", "3 or fewer", () -> rows.length <= 3 ? "3 or fewer" : rows.length + " rows");
~~~
~~~solution
static int[][] tests() {
    return new int[][]{
        {-2, 0, 0},
        {0, 5, 0},
        {3, -4, -1}
    };
}
~~~
```

## Step 3: Test the edges

Bugs gather at the **edges** between groups, because that is where `<` and `<=` differ. A **boundary** value is an input right next to an edge: one on each side of it. For `entryFee` the edges are at 5, 18 and 65, so the boundary values are `4` and `5`, `17` and `18`, `64` and `65`. Add the smallest allowed value (`0`) and the largest (`Integer.MAX_VALUE`).

For other kinds of input, the usual boundaries are:

- numbers: `0`, `1`, `-1`, `Integer.MIN_VALUE`, `Integer.MAX_VALUE`
- strings and arrays: empty, one element, two elements
- values on both sides of every `if` in the spec

Two tests that sit on each side of an edge catch a `<` that should be `<=`. Two tests deep inside the groups do not.

```code
title: Find the edge
hint: Read the spec, not the code. The spec says which ages count as a teenager. Which ages are the first and last ones?
hint: A bug at an edge shows up only on an age that is right at the edge, so try the first or last age that counts.
hint: Return `13` (or `19`). The buggy code uses `>` and `<` where the spec says "to".
This method has a bug, and the spec says the ages `13` to `19` count as a teenager, both ends included:

~~~java
// requires: age >= 0
// effects:  returns true if age is from 13 to 19 inclusive, otherwise false
static boolean isTeen(int age) {
    return age > 13 && age < 19;     // buggy
}
~~~

Write `static int edgeInput()` that returns one age (from `0` to `120`) on which `isTeen` gives the wrong answer. That is the test that would catch the bug.

~~~starter
static int edgeInput() {
    return 40;
}
~~~
~~~check
Check.check("the age you chose is allowed (0 to 120)", true, () -> { int age = edgeInput(); return age >= 0 && age <= 120; });
Check.check("the buggy isTeen gives the wrong answer on your age", true, () -> {
    int age = edgeInput();
    boolean spec = age >= 13 && age <= 19;
    boolean buggy = age > 13 && age < 19;
    return spec != buggy;
});
~~~
~~~solution
static int edgeInput() {
    return 13;
}
~~~
```

```quiz
`double average(int[] a)` has the spec `requires: a is not null and not empty`, and returns the mean of the elements. Which inputs are boundary values worth a test? Select all.

- [x] An array with exactly one element, such as `{7}`.
- [x] An array with `Integer.MAX_VALUE` twice, `{Integer.MAX_VALUE, Integer.MAX_VALUE}`.
- [ ] An array of 1000 ordinary numbers. :: It is bigger than the others, but it behaves like a short array of ordinary numbers. It is not an edge.
- [ ] An empty array `{}`. :: The precondition forbids it, so the spec promises nothing for it and a test would not be valid.

> The smallest allowed array has one element, and an array that holds the largest `int` twice makes a naive `int` sum overflow. The empty array is a boundary of the data, but this spec rules it out, so it is not a test. A boundary only matters where the spec makes a promise.
```

## Step 4: Only test what the spec promises

A test is a client of the method, so it may rely only on what the spec promises. A test is **invalid** if it could fail on a correct implementation. That happens in two ways:

1. The **input** breaks the precondition. The spec promises nothing, so any result is allowed.
2. The **expected result** is not the one the spec requires. Either it is simply wrong, or the spec allows several answers and the test insists on one.

Invalid tests are ignored in the course's own grading, so they earn nothing.

```quiz
Spec: `requires: a is not null and not empty`, `effects: returns the mean of the elements of a, as a double`. A student writes five tests (shown as input, expected result). Which are valid? Select all.

- [x] `{1, 2}` expects `1.5`
- [x] `{4}` expects `4.0`
- [ ] `{}` expects `0.0` :: An empty array breaks the precondition, so the spec says nothing about it. A correct method may throw or return anything.
- [ ] `{2, 3}` expects `2.0` :: The mean of 2 and 3 is `2.5`. This expected value is wrong, so it would fail a correct method.
- [ ] `null` expects an `IllegalArgumentException` :: `null` breaks the precondition too. The spec promises no exception.

> A valid test follows both rules: the input meets the precondition, and the expected result is what the spec says. Only the first two do.
```

Some specs allow more than one correct answer:

```java
// requires: a is not null
// effects:  returns an index i such that a[i] == v, or -1 if v is not in a
static int indexOf(int[] a, int v)
```

For `a = {5, 7, 7}` and `v = 7`, both `1` and `2` are correct answers. The spec is **underdetermined**, as in the Specifications unit: some inputs allow more than one answer. A test that expects `1` could fail a correct method that returns `2`, so it is invalid. A test is only safe when exactly one answer is allowed.

```code
title: Is this test valid?
hint: There are three cases for `v`: it is not in `a`, it is in `a` exactly once, or it is in `a` more than once.
hint: Not in `a`: the only allowed answer is `-1`. Once: the only allowed answer is that one index. More than once: no single expected value is safe.
hint: Loop over `a`, count the matches and remember the last matching index. Then: `count == 0` means `expected == -1`; `count == 1` means `expected == index`; otherwise `return false`.
Write `static boolean isValidTest(int[] a, int v, int expected)` for the `indexOf` spec above. `a` is never null. It returns `true` if a test that expects `expected` from `indexOf(a, v)` is valid: that is, a correct `indexOf` is **forced** to return `expected`.

For example, `isValidTest(new int[]{5, 7}, 7, 1)` is `true`, and `isValidTest(new int[]{5, 7, 7}, 7, 1)` is `false`.

~~~starter
static boolean isValidTest(int[] a, int v, int expected) {
    return true;
}
~~~
~~~check
Check.check("isValidTest({5,7}, 7, 1)", true, () -> isValidTest(new int[]{5, 7}, 7, 1));
Check.check("isValidTest({5,7}, 7, 0)", false, () -> isValidTest(new int[]{5, 7}, 7, 0));
Check.check("isValidTest({5,7,7}, 7, 1)", false, () -> isValidTest(new int[]{5, 7, 7}, 7, 1));
Check.check("isValidTest({5,7,7}, 7, 2)", false, () -> isValidTest(new int[]{5, 7, 7}, 7, 2));
Check.check("isValidTest({5}, 9, -1)", true, () -> isValidTest(new int[]{5}, 9, -1));
Check.check("isValidTest({5}, 9, 0)", false, () -> isValidTest(new int[]{5}, 9, 0));
Check.check("isValidTest({}, 3, -1)", true, () -> isValidTest(new int[]{}, 3, -1));
~~~
~~~solution
static boolean isValidTest(int[] a, int v, int expected) {
    int count = 0;
    int index = -1;
    for (int i = 0; i < a.length; i++) {
        if (a[i] == v) {
            count++;
            index = i;
        }
    }
    if (count == 0) return expected == -1;
    if (count == 1) return expected == index;
    return false;
}
~~~
```

A real JUnit test for such a spec asserts only what every correct answer shares. For the `{5, 7, 7}` case that is "the result is `1` or `2`", for example `assertTrue(result == 1 || result == 2)`.

## Step 5: Put it together: test `clamp`

You will write rows again, like in the last lesson. The spec:

```java
// requires: lo <= hi
// effects:  returns x if lo <= x <= hi; returns lo if x < lo; returns hi if x > hi
static int clamp(int x, int lo, int hi)
```

Think first. What are the groups for `x`, compared with the range `lo` to `hi`? Is there an interesting range? What are the biggest and smallest `int`s? A row is `{x, lo, hi, expected}`. A row is **invalid** if it breaks `lo <= hi`, if its expected value is wrong, or if it does not have 4 numbers. The page ignores invalid rows and names them.

There are **four** hidden buggy versions. Each one is wrong for a different kind of input.

```code
title: Catch four buggy clamps
hint: Press Check and read which bugs are still missed. Each name says what the bug gets wrong.
hint: You need an `x` below the range, one above it, and one inside. Then think about a range with only one number in it (`lo == hi`).
hint: The last bug is the binary search bug again: `hi - lo` is too big for an `int`. Use `Integer.MIN_VALUE` as `lo` and `Integer.MAX_VALUE` as `hi`, with `x` equal to `lo` or any negative `x`.
Write `static int[][] tests()` that returns rows `{x, lo, hi, expected}` for `clamp`. Every row must be valid, and together they must catch all four buggy versions. `Integer.MIN_VALUE` and `Integer.MAX_VALUE` can be written in a row as they are.

For example, the row `{15, 0, 10, 10}` says `clamp(15, 0, 10)` should be `10`.

~~~starter
static int[][] tests() {
    return new int[][]{
        // {x, lo, hi, expected}
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
int[][] rows = tests();
ToIntFunction<int[]> truth = r -> Math.min(r[2], Math.max(r[1], r[0]));
ToIntFunction<int[]> neverRaises = r -> Math.min(r[0], r[2]);
ToIntFunction<int[]> neverLowers = r -> Math.max(r[0], r[1]);
ToIntFunction<int[]> singlePoint = r -> r[1] == r[2] ? r[0] : truth.applyAsInt(r);
ToIntFunction<int[]> overflow = r -> {
    int x = r[0], lo = r[1], hi = r[2];
    int width = hi - lo;
    if (x - lo > width) return hi;
    if (x < lo) return lo;
    return x;
};
List<String> bad = new ArrayList<>();
List<int[]> good = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    int[] r = rows[i];
    if (r.length != 4) bad.add("row " + (i + 1) + " needs exactly 4 numbers: x, lo, hi, expected");
    else if (r[1] > r[2]) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": breaks the precondition lo <= hi");
    else if (r[3] != truth.applyAsInt(r)) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": clamp of those is " + truth.applyAsInt(r) + ", not " + r[3]);
    else good.add(r);
}
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("bug 'never raises x up to lo'", "caught", () -> good.stream().anyMatch(r -> neverRaises.applyAsInt(r) != r[3]) ? "caught" : "missed");
Check.check("bug 'never lowers x down to hi'", "caught", () -> good.stream().anyMatch(r -> neverLowers.applyAsInt(r) != r[3]) ? "caught" : "missed");
Check.check("bug 'a range with one number in it'", "caught", () -> good.stream().anyMatch(r -> singlePoint.applyAsInt(r) != r[3]) ? "caught" : "missed");
Check.check("bug 'a range so wide that hi - lo overflows'", "caught", () -> good.stream().anyMatch(r -> overflow.applyAsInt(r) != r[3]) ? "caught" : "missed");
~~~
~~~solution
static int[][] tests() {
    return new int[][]{
        {5, 0, 10, 5},
        {-3, 0, 10, 0},
        {15, 0, 10, 10},
        {9, 4, 4, 4},
        {-1, Integer.MIN_VALUE, Integer.MAX_VALUE, -1}
    };
}
~~~
```

## Recap

- A **partition** is a group of inputs the spec treats the same way. Test one input from each group, and remember that a promised exception is a group too.
- For several inputs, partition each one and make sure every group of every input appears at least once. You do not need every combination.
- Test the **boundaries**: values right next to each edge between groups, plus `0`, `1`, `-1`, empty, one element and the extreme `int` values where they matter.
- Only test what the spec promises. A test is **invalid** if its input breaks the precondition, or its expected result is wrong or is just one of several allowed answers.
