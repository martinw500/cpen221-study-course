# Partitions and unit tests

You cannot try every possible input to a method: an `int` alone has four billion. So testing is really about **choosing** a small set of inputs that is most likely to expose a bug. This lesson gives you a method for choosing them, and shows you how to write them as JUnit tests.

**By the end of this lesson you can:**

- write a JUnit test with `@Test`, `assertEquals` and `assertThrows`
- split a method's inputs into partitions and pick boundary values
- tell a valid test from an invalid one, using only the spec
- explain statement, branch and path coverage
- explain why all-green tests do not prove a method is correct

```video
uydAyjqTSiw | Equivalence partitioning and boundary values, with an example · Software and Testing Training · 10 min
vZm0lHciFsQ | Unit testing with JUnit · Coding with John · 22 min
```

## 1. What a unit test is

A **unit test** is a small method that calls your code with one input and checks the answer. In Java we use a library called **JUnit**. A test looks like this:

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class MathTest {
    @Test                                 // marks this method as a test
    void twoPlusTwo() {
        int result = Math.addExact(2, 2); // call the code
        assertEquals(4, result);          // check: expected first, then actual
    }
}
```

When you run the tests, JUnit calls every `@Test` method. If every assertion holds, the test is **green** (passed). If one fails, it is **red**, and JUnit tells you what it expected and what it got.

The assertions you will use most:

| Assertion | Passes when |
| --- | --- |
| `assertEquals(expected, actual)` | the two are equal |
| `assertEquals(2.333, mean, 1e-3)` | two doubles are within `0.001` of each other |
| `assertTrue(cond)` / `assertFalse(cond)` | `cond` is true / false |
| `assertThrows(SomeException.class, () -> call())` | `call()` throws that exception |

A test with no assertion checks nothing, even though it runs the code and shows green.

## 2. Two green tests and a bug

Spec: `canVote(age)` returns true when `age` is 18 or more.

```java
static boolean canVote(int age) {
    return age > 18;
}

@Test
void adultCanVote() {
    assertTrue(canVote(30));
}

@Test
void childCannotVote() {
    assertFalse(canVote(5));
}
```

Both tests pass. The method is wrong: `canVote(18)` returns false. Two tests, both green, and the one input most likely to be wrong was never tried.

The lesson: picking inputs at random, or whatever comes to mind, misses the inputs that matter. You must choose them on purpose. The rest of this lesson is how.

## 3. Partition the inputs, then test the edges

**Partitioning** splits every possible input into groups that the spec treats the same way. If the method is right for one input in a group, it is probably right for the others. So pick one input from each group.

Then test the **boundaries**: the values on each side of every edge between groups. Bugs live at edges, because that is where `<` and `<=` differ.

Worked example. Spec:

```java
/**
 * Ticket price in dollars.
 *   0 to 4:     0
 *   5 to 17:    8
 *   18 to 64:   12
 *   65 and up:  9
 * @throws IllegalArgumentException if age < 0
 */
static int ticketPrice(int age)
```

| Partition | One value inside | Boundary values |
| --- | --- | --- |
| age < 0 (throws) | -10 | -1 |
| 0 to 4 | 2 | 0, 4 |
| 5 to 17 | 10 | 5, 17 |
| 18 to 64 | 40 | 18, 64 |
| 65 and up | 80 | 65, `Integer.MAX_VALUE` |

The throws clause is a partition too. Forgetting it is the most common gap.

Now the tests. Each one follows **arrange, act, assert**, and its name says which partition or edge it checks:

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class TicketPriceTest {
    @Test
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> ticketPrice(-1));
    }

    @Test
    void newbornIsFree() {
        assertEquals(0, ticketPrice(0));     // expected first, actual second
    }

    @Test
    void fourIsTheLastFreeAge() {
        assertEquals(0, ticketPrice(4));
    }

    @Test
    void fiveStartsTheChildPrice() {
        assertEquals(8, ticketPrice(5));
    }

    @Test
    void eighteenStartsTheAdultPrice() {
        assertEquals(12, ticketPrice(18));
    }

    @Test
    void sixtyFiveStartsTheSeniorPrice() {
        assertEquals(9, ticketPrice(65));
    }
    // ... and 17, 64, MAX_VALUE
}
```

When there are two inputs, partition on how they relate, too. For `max(a, b)`: `a < b`, `a == b`, `a > b`, plus extremes like `Integer.MIN_VALUE`. You do not need every combination of every partition (that quickly becomes dozens of tests). Make sure each partition is covered at least once.

**From the lecture.** How would you test `abs(int a)`, which "returns the absolute value of a"? Partitions: positive, negative, zero. Boundaries: `0`, `Integer.MAX_VALUE`, `Integer.MIN_VALUE`. That last one is where it gets interesting:

```quiz
What does `Math.abs(Integer.MIN_VALUE)` return in Java?
- [ ] `2147483648`
- [x] `-2147483648`
- [ ] `0`
- [ ] It throws `ArithmeticException`
> An `int` goes from -2147483648 to 2147483647. The positive version of MIN_VALUE, 2147483648, does not fit, so it wraps back around to -2147483648. The absolute value comes out negative, with no error. This is exactly why the boundary values of the type itself (MIN_VALUE, MAX_VALUE) belong in your partition table.
```

```quiz
Spec: `shippingDays(int km)` returns 1 for 0 to 50 km, 2 for 51 to 300 km, 4 for more than 300 km, and throws `IllegalArgumentException` if `km < 0`. How many partitions does the spec define for `km`?
= 4
> Three ranges that return a value, plus the range that throws. If you said 3, you left out the throws clause. A test plan without `assertThrows` misses a whole promise of the spec.
```

```quiz
Spec: `discount(int items)` returns 0 for 1 to 9 items, 10 for 10 to 49, and 15 for 50 or more. A broken version checks `items > 10` where it should check `items >= 10`. Which test sets catch it? Select all.
- [ ] `{5, 20, 100}`
- [x] `{9, 10}`
- [x] `{10}`
- [ ] `{1, 49, 50}`
> The broken version is wrong only at `10`: it returns 0 instead of 10. Any set containing 10 catches it. `{5, 20, 100}` has one value in every partition and still misses it, because no value sits on the edge. `{1, 49, 50}` tests the other edges well, but not this one.
```

## 4. Only test what the spec promises

A test is a client. It may check every promise the spec makes, and nothing else.

- If the precondition forbids an input, do not test it. There is no promised result to assert.
- If the spec allows several answers, accept any of them.
- If the spec says nothing about something (the exact exception message, the order of a set), do not assert it.

A test that breaks these rules is called **invalid**: it could fail on a perfectly correct implementation. Exam questions ask you to spot them.

```quiz
Spec: `requires: n >= 0`. `effects: returns the largest int r such that r * r <= n`. Which tests are valid? Select all.
- [x] `assertEquals(3, isqrt(15));`
- [x] `assertEquals(4, isqrt(16));`
- [x] `assertEquals(0, isqrt(0));`
- [ ] `assertThrows(IllegalArgumentException.class, () -> isqrt(-1));`
- [ ] `assertEquals(3.87, isqrt(15), 0.01);`
> 15 gives 3 because 4 * 4 = 16 is too big. 16 is a boundary where r * r equals n exactly. 0 is the smallest legal input. `-1` breaks the precondition, so the spec promises no exception, and an implementation that returns 0 is still correct. `3.87` is the real square root, but the spec asks for the largest int.
```

## 5. Black-box and glass-box

A **black-box** test picks inputs from the spec alone. Everything above is black-box. It works for any correct implementation.

A **glass-box** (white-box) test also uses the code to pick inputs. Imagine a Fibonacci method with a strange line hidden inside: `if (n == 42) return 42;`. No spec-based plan would think to try 42. Reading the code would.

Glass-box changes which inputs you choose. It does not change what you assert: the expected value still comes from the spec.

**Coverage** measures how much code your tests ran:

- **statement coverage**: every line ran at least once;
- **branch coverage**: every `if` went both ways (true and false) at least once;
- **path coverage**: every route through the method ran.

```java
static int fee(int balance, boolean student) {
    int fee = 5;
    if (student) fee = 0;
    if (balance < 1000) fee = fee + 2;
    return fee;
}
```

One test, `fee(500, true)`, runs every line: 100% statement coverage. But both `if`s were only true. Branch coverage needs them false too.

```quiz
What is the smallest number of tests that gives `fee` 100% branch coverage?
= 2
> `fee(500, true)` makes both conditions true, and `fee(2000, false)` makes both false. Every branch has now gone both ways. Path coverage is stricter: the two `if`s give 4 routes (true-true, true-false, false-true, false-false), so it needs 4 tests. Statement coverage needs only 1.
```

**From the lecture.** A full coverage exercise:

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
`normalizeDistance` above. Which statements are true? Select all.
- [x] Two tests, like (1, 2) and (3, 0), run every line but do not give full branch coverage.
- [x] Adding a test with x = 0, like (0, 5), completes branch coverage.
- [x] The test (0, 5) throws `ArithmeticException`, and the bug is in the code, not the test.
- [ ] Full branch coverage always finds a divide-by-zero bug.
> Every line runs with (1, 2) and (3, 0), but the outer `if` was never false. (0, 5) takes that missing branch: `distance` and `steps` both stay 0, and `0 / 0` throws. The comment promises a result "for any x and y", so x = 0 is allowed and the code is wrong. Fix the code (return 0 when steps is 0) or change the spec (requires x != 0). Here coverage happened to find it, but only because the bug was on the missing branch. A bug that needs one specific value on a branch you already covered can slip past 100% coverage.
```

## 6. Green does not mean correct

Coverage says what ran, not whether you checked the result. This test gives full coverage of the happy path and checks nothing:

```java
@Test
void runsTheParser() {
    parse("UBC_EXCHANGE|4");     // no assert
}
```

And even good assertions only sample inputs. Code like `y = z / x` can have 100% branch coverage and still crash when `x` is `0`, because the bug needs one specific value, not a specific branch.

A good check of your own tests: break the code on purpose, say `<` to `<=`, and see if a test fails. If none fails, your tests do not protect that edge. This exercise does that for you five times.

**Good tests are simple.** The lectures list some rules: tests should be fast, simple, readable and deterministic (same result every run), should not copy the code's own logic, and should not depend on implementation details.

```quiz
Which good-testing rules does this test break? Select all.

~~~java
public String[] getHeaderParts(String header) {
    if (header.contains(",")) return header.split(",");
    else return null;
}

@Test
public void testGetHeaderParts() {
    for (String header : List.of("line", "", "one,two")) {
        String[] parts = getHeaderParts(header);
        if (header.contains(",")) assertNull(parts);
        else assertEquals(header.split(","), parts.length);
    }
}
~~~
- [x] Tests should be simple
- [x] Tests should not duplicate the implementation's logic
- [x] Tests should be readable
- [ ] Tests should be deterministic
> The test has a loop and an `if`, so it is a little program of its own that could have bugs (it does: the `if` is backwards, and the second assert compares an array to a number). It recomputes the answer with `split`, the same logic as the code, so if the logic is wrong, the test agrees with it. Better: three tiny tests, one per input, each with a fixed expected value. It is deterministic, though: it gives the same result every run.
```

```quiz
All 12 tests pass, and the tool reports 100% branch coverage. Which claims can you make? Select all.
- [x] These 12 inputs produced the outputs the tests expected.
- [x] Every `if` in the method went both ways at least once.
- [ ] The method has no bugs.
- [ ] Every path through the method ran.
- [ ] Every input gives the right answer.
> Passing tests are evidence about the inputs you tried, nothing more. Branch coverage is weaker than path coverage, so some paths may never have run. And even if every path ran, a value-dependent bug, like dividing by zero only when `x == 0`, can hide on a path you already covered.
```

## Recap

- A JUnit test calls the code and asserts the result. `assertEquals(expected, actual)`, `assertThrows(...)`. No assert means no check.
- **Partition** the inputs into groups the spec treats the same, and test one value from each. The `throws` clause is a partition too.
- Test the **boundaries** on both sides of every edge. That is where `<` vs `<=` bugs live.
- Only test what the spec promises. Never test inputs the precondition forbids.
- **Black-box** picks inputs from the spec; **glass-box** also reads the code. Expected values always come from the spec.
- Coverage: statement (every line) < branch (every `if` both ways) < path (every route).
- Green tests are evidence about the inputs you tried, not proof of correctness.

## Your turn: you write the tests

This is a common exam question shape, done as JUnit. The spec for `Postage.cost(grams)` is in `Postage.java`. You do not see an implementation. You write tests in `PostageTest.java`. The grader runs your tests against the correct version and five broken ones.

- A test that fails on the correct version is invalid and ignored. The first test in the file is invalid on purpose. Fix it first: run the quick tests and read the message.
- Each broken version must fail at least one of your valid tests.

Start with the partition table: write it as a comment at the top of the file. Then add a test for each partition, then each boundary. Read the phrase "or part of 50 g" slowly, and do not assume the spec's two examples are a good test plan.

The grading file contains the broken versions. Do not open it until you pass.

```exercise
title: Catch five broken postage machines
file: src/test/java/practice/specs/PostageTest.java
smoke: practice.specs.PostageSmokeTest
grade: practice.specs.PostageGradeTest
solution: solutions/PostageTest.java
```
