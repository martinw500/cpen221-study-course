# Course practice: testing

This lesson mixes questions from the course (each one is labelled with where it comes from) with a few new ones. Use it after the four testing lessons. Nothing new is taught here, and you can do the parts in any order.

## Part 1: Design tests for `meanOfPositive`

This is the style of question that appears on the quizzes. You write test cases from the spec alone, and they are run on a correct version and on four broken ones.

```code
title: From PR1.3: test meanOfPositive
hint: Press Check and read which bugs were missed. Each bug name says what kind of input shows it.
hint: Zero is not positive, and a mean need not be a whole number. Think about an array with no positive values at all, and about very large values that add up past the limit of an `int`.
hint: Try `{0, 4}` (zero must not count), `{1, 2, 4}` (the mean is 2.3333), `{}` and `{-3, 0}` (nothing is positive), and an array holding `Integer.MAX_VALUE` twice.
**From PR1.3.** `meanOfPositive(a)` returns the mean of the positive values in `a`. A value is positive when it is 1 or more, so zero does not count. If `a` contains no positive values at all, because it is empty or because every value is zero or negative, the method returns -1.

~~~java
/**
 * requires: a is not null
 * @return the mean of the positive values in a,
 *         or -1 if a contains no positive values
 */
double meanOfPositive(int[] a)
~~~

For example, `meanOfPositive({2, 3, 7})` is `4.0`, and `meanOfPositive({5})` is `5.0`.

You have not seen the implementation, and you will not see it. Write test cases from the specification alone. They run against the correct implementation and against four incorrect ones. A test earns nothing unless it is valid: its input must respect the precondition, and its expected result must be the one the specification requires. An invalid test is ignored. There is room for 6 tests. The values are Java `int`s, so they run from `-2147483648` to `2147483647` (`Integer.MIN_VALUE` and `Integer.MAX_VALUE`). The method returns a `double`, so the check accepts an expected value within a relative tolerance of `1e-3`.

Write `static Object[][] tests()` that returns one row per test: the array, then the expected result. A row looks like `new Object[]{new int[]{2, 3, 7}, 4.0}`. Write the expected result as a decimal, such as `-1.0`.

~~~starter
static Object[][] tests() {
    return new Object[][]{
        // new Object[]{new int[]{...}, expected}
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
Object[][] rows = tests();
ToDoubleFunction<int[]> truth = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) sum / count;
};
ToDoubleFunction<int[]> countsZero = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 0) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) sum / count;
};
ToDoubleFunction<int[]> wholeNumberMean = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) (sum / count);
};
ToDoubleFunction<int[]> returnsZeroWhenNone = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? 0.0 : (double) sum / count;
};
ToDoubleFunction<int[]> intOverflow = v -> {
    int sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) sum / count;
};
BiPredicate<Double, Double> close = (got, want) -> Math.abs(got - want) <= 1e-3 * Math.abs(want);
List<String> bad = new ArrayList<>();
List<Object[]> good = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    Object[] r = rows[i];
    if (r.length == 2 && r[0] == null) {
        bad.add("row " + (i + 1) + ": breaks the precondition, a is not null");
        continue;
    }
    if (r.length != 2 || !(r[0] instanceof int[]) || !(r[1] instanceof Number)) {
        bad.add("row " + (i + 1) + " must be new Object[]{ an int array, a number }");
        continue;
    }
    double want = truth.applyAsDouble((int[]) r[0]);
    double given = ((Number) r[1]).doubleValue();
    if (!close.test(given, want)) bad.add("row " + (i + 1) + " " + Arrays.toString((int[]) r[0]) + ": the spec says " + want + ", not " + given);
    else good.add(r);
}
Check.check("rows in use (at most 6)", "6 or fewer", () -> rows.length <= 6 ? "6 or fewer" : rows.length + " rows");
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("bug 'zero counts as positive'", "caught", () -> good.stream().anyMatch(r -> !close.test(countsZero.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
Check.check("bug 'the mean is rounded down to a whole number'", "caught", () -> good.stream().anyMatch(r -> !close.test(wholeNumberMean.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
Check.check("bug 'no positive values gives 0, not -1'", "caught", () -> good.stream().anyMatch(r -> !close.test(returnsZeroWhenNone.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
Check.check("bug 'very large values overflow'", "caught", () -> good.stream().anyMatch(r -> !close.test(intOverflow.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
~~~
~~~solution
static Object[][] tests() {
    return new Object[][]{
        new Object[]{new int[]{0, 4}, 4.0},
        new Object[]{new int[]{1, 2, 4}, 2.3333333},
        new Object[]{new int[]{}, -1.0},
        new Object[]{new int[]{-3, 0}, -1.0},
        new Object[]{new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, 2147483647.0}
    };
}
~~~
```

## Part 2: Lecture 5, testing `abs` and `max`

These come from Lecture 5, class activities 1 and 2. You test using the spec only.

```quiz
**From Lecture 5, class activity 1.** The spec of `abs`:

~~~java
/**
 * @param a the argument whose absolute value is to be determined
 * @return the absolute value of the argument.
 */
public static int abs(int a)
~~~

The lecture's plan has regular cases (a positive number such as `42`, a negative number such as `-17`) and boundary cases `0`, `Integer.MAX_VALUE` and `Integer.MIN_VALUE`. What does `Math.abs(Integer.MIN_VALUE)` return in Java?

- [ ] `2147483648` :: That number does not fit in an `int`. The largest `int` is `2147483647`.
- [x] `-2147483648`
- [ ] `0` :: Nothing in the calculation gives zero.
- [ ] It throws `ArithmeticException`. :: Java does not check for overflow here. It silently wraps around.

> An `int` runs from -2147483648 to 2147483647. The positive version of `Integer.MIN_VALUE` would be 2147483648, which does not fit, so it wraps back around to -2147483648. The "absolute value" comes out negative, with no error. This is why the extreme values of a type belong in your test plan. (The spec says nothing about this case, so a test for it is a good question to ask the spec's author before you write it.)
```

```quiz
**From Lecture 5, class activity 2.** The spec of `max`:

~~~java
/**
 * @param a an argument
 * @param b another argument
 * @return the larger of a and b.
 */
public static int max(int a, int b)
~~~

The lecture partitions on the relationship between `a` and `b`: `a < b`, `a > b` and `a = b`. Which of these sets of tests (written `(a, b)`) covers all three relationships? Select all.

- [x] `(1, 2)`, `(10, 5)`, `(2, 2)`
- [ ] `(1, 2)`, `(3, 4)`, `(5, 6)` :: In all three, `a < b`. The other two relationships are missing.
- [x] `(Integer.MIN_VALUE, 0)`, `(Integer.MAX_VALUE, Integer.MIN_VALUE)`, `(0, 0)`
- [ ] `(1, 2)`, `(2, 1)` :: These cover `a < b` and `a > b`, but there is no test with `a = b`.

> Both correct sets have one test for each relationship, and the second set also uses the extreme values. The lecture counts 75 tests for the full Cartesian product of all the partitions and boundaries, and says to pick a small set instead, each test with a reason.
```

## Part 3: Lecture 6, coverage

Here is the class activity from Lecture 6.

```java
// Computes a normalized distance for any x and y
public static int normalizeDistance(int x, int y) {
    int distance = 0;
    int steps = 0;
    if (x != 0) {
        if (y != 0) {
            distance = x + y;
            steps = 2;
        } else {
            distance = x;
            steps = 1;
        }
    }
    return distance / steps;
}
```

```quiz
**From Lecture 6, class activity (part A).** What is the smallest set of tests that achieves full line coverage but not full branch coverage? How many tests is that?

= 2
hint: One test cannot do it, because the `then` and `else` blocks of the inner `if` never run in the same call.

> Two tests, for example `(x = 1, y = 2)` and `(x = 3, y = 0)`. One test is never enough, because the inner `if` and `else` blocks are mutually exclusive. With these two, every line runs, but the condition `x != 0` was never false, so branch coverage is not full.
```

```quiz
**From Lecture 6, class activity (parts B and C).** Which further test gives full branch coverage, and what happens when you run it?

- [ ] `(x = 3, y = 0)`: it returns `3`. :: That test is already one of the two from part A. It does not make `x != 0` false.
- [x] `(x = 0, y = 5)`: it throws `ArithmeticException: / by zero`, because `distance` and `steps` are both `0`. The bug is in the code.
- [ ] `(x = 0, y = 5)`: it returns `0`. :: `distance / steps` is `0 / 0`, and integer division by zero throws instead of returning `0`.
- [ ] `(x = 0, y = 5)`: it throws, and the bug is in the test, because the test should not use `x = 0`. :: The comment promises a result "for any x and y", so `x = 0` is allowed. The test is right.

> Any input with `x == 0` takes the missing false branch. There `steps` stays `0`, so `distance / steps` is `0 / 0`. The comment says the method works for any `x` and `y`, so `x = 0` is inside the spec. The code is wrong. Either fix the code or change the spec to `requires: x != 0`.
```

```quiz
**From Lecture 6, class activity (part D).** Does full branch coverage guarantee that a division-by-zero bug is found?

- [ ] Yes, because every `if` has gone both ways. :: Each branch ran, but possibly only with values that never divide by zero. Compare `ratio(a, z)` in the Black-box, glass-box and coverage lesson: both branches ran and the crash was still missed.
- [x] No

> Here the failing input happens to lie on the branch that was missing, so the test finds it. But a bug that needs one specific value on a branch you already covered can hide behind 100% branch coverage and even 100% path coverage. Coverage forces you through the code. It never forces particular values.
```

```code
title: Fix normalizeDistance
hint: Press Check. The failing rows have `x == 0`.
hint: When `x == 0`, `steps` is `0` and the division throws. Only divide when `steps` is not `0`.
hint: Replace the last line with `if (steps == 0) return 0; return distance / steps;`.
Fix `normalizeDistance` so that it works for any `x` and `y`: when there is nothing to divide by, return `0`.

~~~starter
static int normalizeDistance(int x, int y) {
    int distance = 0;
    int steps = 0;
    if (x != 0) {
        if (y != 0) {
            distance = x + y;
            steps = 2;
        } else {
            distance = x;
            steps = 1;
        }
    }
    return distance / steps;
}
~~~
~~~check
Check.check("normalizeDistance(1, 2)", 1, () -> normalizeDistance(1, 2));
Check.check("normalizeDistance(3, 0)", 3, () -> normalizeDistance(3, 0));
Check.check("normalizeDistance(-4, 6)", 1, () -> normalizeDistance(-4, 6));
Check.check("normalizeDistance(0, 5)", 0, () -> normalizeDistance(0, 5));
Check.check("normalizeDistance(0, 0)", 0, () -> normalizeDistance(0, 0));
~~~
~~~solution
static int normalizeDistance(int x, int y) {
    int distance = 0;
    int steps = 0;
    if (x != 0) {
        if (y != 0) {
            distance = x + y;
            steps = 2;
        } else {
            distance = x;
            steps = 1;
        }
    }
    if (steps == 0) return 0;
    return distance / steps;
}
~~~
```

## Part 4: Textbook exercises

These are two of the exercises at the end of the textbook chapter on exceptions, testing and evidence. They use a parser, `PredictionParser.parse`, that reads a feed line such as `"UBC_EXCHANGE|4"`: a stop identifier, a `|`, and the number of minutes until the next bus. It returns a prediction, or throws `FeedFormatException` if the line is malformed (a missing or extra field, a blank stop identifier, minutes that are not a number, or negative minutes). The tests already written are for these lines: `UBC_EXCHANGE|0` (works), `UBC_EXCHANGE|` (missing minutes), `UBC_EXCHANGE|4|EXTRA` (extra field), `UBC_EXCHANGE|soon` (not a number) and `UBC_EXCHANGE|-1` (negative minutes).

```quiz
**From the textbook, "Complete the partition".** Add one test for a blank stop identifier and one for a positive arrival time. Explain which partition each represents and why neither duplicates an existing test. Which of these new lines each add a **new** partition? Select all.

- [x] `|4` :: Correct: the stop identifier is blank, and no existing test has a blank stop identifier.
- [x] `UBC_EXCHANGE|7` :: Correct: minutes are positive. The existing tests only have zero and `-1`, so this partition is new.
- [ ] `UBC_EXCHANGE|0` :: This is the existing zero-minutes test again.
- [ ] `UBC_EXCHANGE|-5` :: This is a second member of the negative-minutes partition, which `UBC_EXCHANGE|-1` already tests.

> A good test adds a group the others do not reach. `|4` tests the blank-stop group, and `UBC_EXCHANGE|7` tests the positive-minutes group. The other two repeat a group already tested.
```

```quiz
**From the textbook, "Distinguish coverage from checking".** The test `executesParserWithoutCheckingResult` calls `PredictionParser.parse("UBC_EXCHANGE|4")` and checks nothing. Which assertions would check the parser's public result? Select all.

- [x] `assertEquals(new StopId("UBC_EXCHANGE"), prediction.stopId());`
- [x] `assertEquals(4, prediction.minutesUntilArrival());`
- [ ] `assertNotNull(prediction);` :: The parser could return a prediction with the wrong stop and the wrong minutes and still pass this.
- [ ] `assertTrue(prediction.minutesUntilArrival() >= 0);` :: It passes for any non-negative answer, including a wrong one such as `99`.

> To check the result, compare each part with the value the spec requires. Even with both good assertions, some properties are still untested, for example that the parser rejects a blank stop identifier, or how it handles very large minutes.
```

## Part 5: New questions

```quiz
A method `String pad(String s, int width)` has the spec `requires: width >= 0`; `effects: returns s with spaces added on the left until it is width characters long; if s is already width characters or longer, returns s unchanged`. The groups depend on how the length of `s` compares with `width`: shorter, equal, longer. Which sets of tests `(s, width)` cover all three? Select all.

- [x] `("ab", 5)`, `("ab", 2)`, `("ab", 1)`
- [ ] `("ab", 5)`, `("abc", 6)`, `("a", 9)` :: In all three tests, `s` is shorter than `width`.
- [x] `("", 3)`, `("", 0)`, `("abcd", 2)`
- [ ] `("ab", 2)`, `("cd", 2)`, `("ef", 2)` :: In all three tests the length equals `width`. Shorter and longer are missing.

> The first set has shorter (`2 < 5`), equal (`2 = 2`) and longer (`2 > 1`). The second correct set has shorter (`0 < 3`), equal (`0 = 0`) and longer (`4 > 2`). The other two sets stay in a single group.
```

```quiz
A method `int secondLargest(int[] a)` has the spec `requires: a has at least 2 elements`; `effects: returns the element at index a.length - 2 once a is sorted in increasing order` (so duplicates count: for `{5, 5, 3}` the sorted array is `{3, 5, 5}` and the answer is `5`). Which of these tests (input, expected result) are valid? Select all.

- [x] `{4, 9, 1}` expects `4`
- [x] `{5, 5, 3}` expects `5`
- [ ] `{7}` expects `7` :: The array has only one element, which breaks the precondition. The spec promises nothing for it.
- [ ] `{2, 8}` expects `8` :: Sorted, the array is `{2, 8}`, and index `0` holds `2`. The expected value is wrong.
- [ ] `{}` expects an exception :: The array is empty, which breaks the precondition. No exception is promised.

> A test is valid only when its input meets the precondition and its expected result is what the spec gives. `{4, 9, 1}` sorts to `{1, 4, 9}`, which gives `4`. `{5, 5, 3}` gives `5` because duplicates count.
```

## Recap

- To test a method, partition each input, test every edge, and use only what the spec promises.
- Statement, branch and path coverage measure what ran, in increasing strictness. A bug that needs one specific value can hide behind 100% branch coverage.
- A test is only useful if it checks the result. Assertions compare each part of the answer with the value the spec requires.
