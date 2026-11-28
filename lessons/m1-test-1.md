# Unit tests and JUnit

```video
vZm0lHciFsQ | Unit testing with JUnit · Coding with John · 22 min
```

By the end of this lesson you can read and write a JUnit test (`@Test`, `assertEquals`, `assertThrows`) and say what a passing test does and does not prove.

## Step 1: Why we test

Code that looks right can still be wrong. Here is binary search, a method that finds a value in a sorted array by repeatedly looking at the middle element. It was proved correct and used in Java's own library for about nine years:

```java
public static int binarySearch(int[] a, int key) {
    int low = 0;
    int high = a.length - 1;
    while (low <= high) {
        int mid = (low + high) / 2;      // the middle index
        int midVal = a[mid];
        if (midVal < key)      low = mid + 1;
        else if (midVal > key) high = mid - 1;
        else                   return mid;   // found
    }
    return -(low + 1);                   // not found
}
```

The bug is in `(low + high) / 2`. An `int` holds at most `2147483647`. Add one more and it **wraps around** to a large negative number. For an array of about a billion elements, `low + high` goes past that limit, `mid` becomes negative, and `a[mid]` crashes. The proof was about whole numbers with no limit, not about 32-bit `int`s. Nobody had tried an array that large.

A **test** is code that runs your code on chosen inputs and checks the answers. Tests catch the gap between "should work" and "does work". This lesson shows how to write them in Java.

```code
title: Fix the middle
hint: Check `mid(2000000000, 2100000000)`. Adding the two inputs gives more than `2147483647`.
hint: Do not add the two big numbers. Start at `low` and add half of the distance between them.
hint: `low + (high - low) / 2`. The distance `high - low` is small, so it never overflows.
Write `static int mid(int low, int high)` that returns the index halfway between `low` and `high`, rounded down. It requires `0 <= low <= high`. The starter has the buggy line.

For example, `mid(0, 10)` is `5` and `mid(3, 4)` is `3`.

~~~starter
static int mid(int low, int high) {
    return (low + high) / 2;
}
~~~
~~~check
Check.check("mid(0, 10)", 5, () -> mid(0, 10));
Check.check("mid(3, 4)", 3, () -> mid(3, 4));
Check.check("mid(2000000000, 2100000000)", 2050000000, () -> mid(2000000000, 2100000000));
Check.check("mid(1500000000, 2147483647)", 1823741823, () -> mid(1500000000, 2147483647));
~~~
~~~solution
static int mid(int low, int high) {
    return low + (high - low) / 2;
}
~~~
```

```quiz
The binary search was proved correct, and it still failed on huge arrays. Why?

- [ ] The proof of the algorithm had a mistake in its logic. :: The logic was fine. The steps do find the key, as long as every number behaves like a normal whole number.
- [x] The proof used whole numbers with no limit, but a Java `int` has a limit, and nobody tested an input that reached it.
- [ ] Java's `/` operator is wrong for large numbers. :: `/` works. The overflow happens earlier, when `low + high` is added.
- [ ] The array was not sorted. :: The spec says the array must be sorted, and the failing arrays were. Even a correct, sorted input crashed it.

> A proof only covers what its assumptions cover. This one assumed numbers never run out of room, and `int` does. A test with a huge array would have caught it. That is why we test the edges of the real types, not just the easy middle.
```

## Step 2: Anatomy of a JUnit test

**JUnit** is the library Java programmers use to write tests. A test is an ordinary method with `@Test` above it. In this lesson you only read and write these; you run them in the Gradle exercise at the end of the unit.

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class IsPositiveTest {
    @Test                                     // 1. marks this method as a test
    void oneIsPositive() {
        boolean result = isPositive(1);       // 2. call the code under test
        assertTrue(result);                   // 3. check the answer
    }
}
```

An **assertion** is a call such as `assertTrue` that checks a fact. If the fact is true, nothing happens. If it is false, the assertion throws an error, and JUnit marks the test **red** (failed). A test where nothing fails is **green** (passed). The three parts above are: set up the input, call the code, check the answer.

Now a method with a bug. The spec says `isPositive(x)` returns true when `x` is `1` or more:

```java
static boolean isPositive(int x) {
    return x >= 0;      // bug: 0 is not positive
}
```

```quiz
Here are four tests for the buggy `isPositive` above. Which one goes red?

~~~java
@Test void oneIsPositive()    { assertTrue(isPositive(1)); }
@Test void minusOneIsNot()    { assertFalse(isPositive(-1)); }
@Test void zeroIsNotPositive() { assertFalse(isPositive(0)); }
@Test void zeroRuns()         { isPositive(0); }
~~~

- [ ] `oneIsPositive` :: The buggy method returns `true` for `1`, which is right, so this one passes.
- [ ] `minusOneIsNot` :: The buggy method returns `false` for `-1`, which is right, so this one passes.
- [x] `zeroIsNotPositive`
- [ ] `zeroRuns` :: This test calls the buggy method with `0`, but it has no assertion, so there is nothing to fail. It runs the bug and stays green.

> Only `zeroIsNotPositive` goes red, because it is the only test that asks the question the bug gets wrong. `zeroRuns` shows the trap: a test with no assertion checks nothing, even though it runs the code. Two green tests (`1` and `-1`) also said nothing about the edge at `0`.
```

## Step 3: assertEquals

The assertion you will use most is `assertEquals(expected, actual)`. The **expected** value comes first: the correct answer according to the spec. The **actual** value comes second: what the code returned. If they differ, the test fails with a message built from them:

```text
expected: <4> but was: <5>
```

The assertions you will meet most:

| Assertion | Passes when |
| --- | --- |
| `assertEquals(expected, actual)` | the two are equal |
| `assertEquals(expected, actual, delta)` | two doubles are within `delta` of each other |
| `assertTrue(cond)` / `assertFalse(cond)` | `cond` is true / false |
| `assertThrows(...)` | the code throws (next step) |

The `delta` is there because a `double` often cannot store a decimal exactly: in Java, `0.1 + 0.2` is `0.30000000000000004`. So `assertEquals(0.3, 0.1 + 0.2)` fails, and `assertEquals(0.3, 0.1 + 0.2, 1e-9)` passes. (`1e-9` means `0.000000001`.)

To see what an assertion does, write one yourself. It only needs the exceptions you already know: `throw`, and `AssertionError`, a built-in unchecked error that JUnit also uses.

```code
title: Write assertEq
hint: Compare the two numbers with `!=`. If they are equal, the method does nothing.
hint: When they differ, `throw new AssertionError(...)`. The message goes inside the brackets.
hint: `throw new AssertionError("expected: <" + expected + "> but was: <" + actual + ">");`
Write `static void assertEq(int expected, int actual)`. If the two numbers are equal it returns normally. If they differ it throws `new AssertionError(message)` with this message, where the numbers are filled in:

~~~text
expected: <4> but was: <5>
~~~

~~~starter
static void assertEq(int expected, int actual) {
}
~~~
~~~check
java.util.function.BiFunction<Integer, Integer, String> run = (exp, act) -> {
    try { assertEq(exp, act); return "passes"; }
    catch (AssertionError err) { return err.getMessage(); }
};
Check.check("assertEq(4, 4)", "passes", () -> run.apply(4, 4));
Check.check("assertEq(4, 5)", "expected: <4> but was: <5>", () -> run.apply(4, 5));
Check.check("assertEq(-1, 0)", "expected: <-1> but was: <0>", () -> run.apply(-1, 0));
~~~
~~~solution
static void assertEq(int expected, int actual) {
    if (expected != actual) {
        throw new AssertionError("expected: <" + expected + "> but was: <" + actual + ">");
    }
}
~~~
```

```quiz
`add(2, 3)` returns `5`, and the test author wants to check that. They write the arguments the wrong way round:

~~~java
assertEquals(add(2, 3), 6);
~~~

Which message does JUnit print?

- [ ] `expected: <6> but was: <5>` :: That is what you would get with the arguments the right way round. Here the first argument is `add(2, 3)`, which JUnit takes to be the expected value.
- [x] `expected: <5> but was: <6>`
- [ ] Nothing: the test passes. :: `5` and `6` are different, so the assertion fails whichever order they are in.

> JUnit calls the first argument the expected value, whatever it really is. With them swapped, the message says the code should have produced `5` and instead produced `6`, which is the opposite of the truth. The test still fails, but the message sends you looking in the wrong place. Always put the spec's answer first.
```

## Step 4: assertThrows

Some specs promise an exception, for example "throws `IllegalArgumentException` if `month` is not 1 to 12". A test for that promise uses `assertThrows`:

```java
@Test
void monthThirteenIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> daysIn(13));
}
```

The test passes only when `daysIn(13)` throws an `IllegalArgumentException`. If it throws a different exception, or returns normally, the test fails. (The `() ->` part is a lambda, which you meet properly in Module 3. For now, read it as "run this code".)

You could write the same test with `try` and `catch`, but it has a hole:

```java
@Test
void weakVersion() {
    try {
        daysIn(13);
    } catch (IllegalArgumentException e) {
        // fine
    }
}
```

If `daysIn(13)` returns normally, nothing is thrown, the `catch` never runs, and the test is green. It cannot fail when the exception is missing. `assertThrows` fails in that case, which is the whole point.

```code
title: Close the hole by hand
hint: Press Check. The test is green even when `daysIn(13)` returns `31`, because nothing after the call makes it fail.
hint: If the line after `m.daysIn(13);` runs at all, no exception was thrown. That is exactly when the test should go red.
hint: Add `throw new AssertionError("expected IllegalArgumentException");` on the line right after `m.daysIn(13);`.
Here is the weak test as a plain method. A test is **red** if it throws anything, and **green** if it returns normally. It gets the code under test as `m`, an object with a `daysIn` method, so the page can hand it a correct `daysIn` and some broken ones.

Change `monthThirteenIsRejected` so that it does what `assertThrows` does: green only when `daysIn(13)` throws an `IllegalArgumentException`, red when it returns normally or throws a different exception.

~~~starter
interface Months { int daysIn(int month); }

static void monthThirteenIsRejected(Months m) {
    try {
        m.daysIn(13);
    } catch (IllegalArgumentException e) {
        // fine
    }
}
~~~
~~~check
java.util.function.Function<Months, String> run = m -> {
    try { monthThirteenIsRejected(m); return "green"; }
    catch (Throwable t) { return "red"; }
};
Check.check("correct daysIn, throws IllegalArgumentException for 13", "green", () -> run.apply(month -> { if (month < 1 || month > 12) throw new IllegalArgumentException("bad month"); return 31; }));
Check.check("broken daysIn, returns 31 for 13", "red", () -> run.apply(month -> 31));
Check.check("broken daysIn, throws ArrayIndexOutOfBoundsException", "red", () -> run.apply(month -> { throw new ArrayIndexOutOfBoundsException(month); }));
~~~
~~~solution
interface Months { int daysIn(int month); }

static void monthThirteenIsRejected(Months m) {
    try {
        m.daysIn(13);
        throw new AssertionError("expected IllegalArgumentException");
    } catch (IllegalArgumentException e) {
        // fine: the exception the spec promises
    }
}
~~~
```

The third case shows one more thing `assertThrows` does: a different exception escapes the `catch`, so the test goes red. That is right, because the spec promised `IllegalArgumentException`, not any exception.

Tests can also be read as a spec. Here are three tests. Write the method that passes them.

```java
assertEquals(3, safeDivide(7, 2));
assertEquals(-3, safeDivide(-7, 2));
assertThrows(IllegalArgumentException.class, () -> safeDivide(1, 0));
```

```code
title: Write the method the tests describe
hint: The first two tests are Java's normal integer division, `a / b`.
hint: The third test says dividing by `0` must throw `IllegalArgumentException`, not the `ArithmeticException` that `/` throws by itself. Check `b` before you divide.
hint: `if (b == 0) throw new IllegalArgumentException("b is 0");` then `return a / b;`
Write `static int safeDivide(int a, int b)` so that all three tests above pass. The message of the exception does not matter.

~~~starter
static int safeDivide(int a, int b) {
    return a / b;
}
~~~
~~~check
Check.check("safeDivide(7, 2)", 3, () -> safeDivide(7, 2));
Check.check("safeDivide(-7, 2)", -3, () -> safeDivide(-7, 2));
Check.check("safeDivide(0, 5)", 0, () -> safeDivide(0, 5));
Check.check("safeDivide(1, 0) throws", "IllegalArgumentException", () -> {
    try { safeDivide(1, 0); return "nothing was thrown"; }
    catch (Exception e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
static int safeDivide(int a, int b) {
    if (b == 0) throw new IllegalArgumentException("b is 0");
    return a / b;
}
~~~
```

## Step 5: Put it together: write the test inputs

You cannot run JUnit on this page, so here a test is a row of numbers: the inputs, then the expected answer. You write the rows, and the page runs them against the correct `max3` and two **hidden buggy versions**. It tells you which bugs your rows caught.

The spec:

```java
// requires: nothing
// effects:  returns the largest of a, b and c
static int max3(int a, int b, int c)
```

A row is `{a, b, c, expected}`. A row is **invalid** when its expected value is not what the spec says, or it does not have exactly 4 numbers. An invalid test could fail on a correct implementation, so it is ignored, and the page names it so you can fix it.

```code
title: Catch two buggy max3s
hint: Press Check once with no rows. It lists what is missing.
hint: One bug ignores `c` completely, so you need a row where `c` is the biggest. The other starts its search at `0`, so think about what is special about the inputs it never looked at.
hint: Try `{1, 2, 3, 3}` for the first bug. For the second, use three negative numbers, such as `{-5, -2, -9, -2}`.
Write `static int[][] tests()` that returns rows `{a, b, c, expected}`. Use as many rows as you like. Every row must be valid, and together they must catch both buggy versions.

For example, the row `{4, 9, 2, 9}` says `max3(4, 9, 2)` should be `9`.

~~~starter
static int[][] tests() {
    return new int[][]{
        // {a, b, c, expected}
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
int[][] rows = tests();
ToIntFunction<int[]> truth = r -> Math.max(r[0], Math.max(r[1], r[2]));
ToIntFunction<int[]> ignoresC = r -> Math.max(r[0], r[1]);
ToIntFunction<int[]> startsAtZero = r -> { int m = 0; for (int i = 0; i < 3; i++) if (r[i] > m) m = r[i]; return m; };
List<String> bad = new ArrayList<>();
List<int[]> good = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    int[] r = rows[i];
    if (r.length != 4) bad.add("row " + (i + 1) + " needs exactly 4 numbers: a, b, c, expected");
    else if (r[3] != truth.applyAsInt(r)) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": max3 of those is " + truth.applyAsInt(r) + ", not " + r[3]);
    else good.add(r);
}
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("bug 'ignores c' is caught by a valid row", "caught", () -> good.stream().anyMatch(r -> ignoresC.applyAsInt(r) != r[3]) ? "caught" : "missed");
Check.check("bug 'starts the search at 0' is caught by a valid row", "caught", () -> good.stream().anyMatch(r -> startsAtZero.applyAsInt(r) != r[3]) ? "caught" : "missed");
~~~
~~~solution
static int[][] tests() {
    return new int[][]{
        {1, 2, 3, 3},
        {-5, -2, -9, -2},
        {7, 3, 5, 7}
    };
}
~~~
```

```quiz
Your rows pass on the correct `max3` and catch both buggy versions. Which claims can you make? Select all.

- [x] The correct `max3` gives the expected answer on each of your rows.
- [x] Both hidden bugs are real bugs: each one gives a wrong answer on at least one row.
- [ ] `max3` is correct for every possible input. :: There are far too many triples of `int`s to try them all. A few rows are samples, not a proof.
- [ ] A third hidden bug could not exist. :: A bug that only shows on inputs you never tried would pass every row. Passing tests rule out the bugs your rows can see.

> A passing test is evidence about the inputs you tried, nothing more. Good tests are chosen to expose the bugs most likely to be hiding, and the next lessons show how to choose them.
```

## Recap

- A test runs your code on chosen inputs and checks the answers. Even a proved-correct method can fail on inputs at the edge of a type, such as `int` overflow in `(low + high) / 2`.
- A JUnit test is a method marked `@Test`. It calls the code and uses assertions. Green means no assertion failed; a test with no assertion cannot fail.
- `assertEquals(expected, actual)` takes the spec's answer first. Doubles need a third argument, `delta`.
- `assertThrows(SomeException.class, () -> call())` passes only if the code throws that type. Unlike a `try` / `catch` with an empty `catch`, it fails when nothing is thrown.
- A passing test only says the code works for that input. It is not proof for all inputs.
