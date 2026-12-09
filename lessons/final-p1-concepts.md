# Practice questions: Part 1

New practice questions in the style of Quiz 1: comparing specs against implementations, tracing `try` / `catch` / `finally`, spotting what compiles, and choosing tests. Three short `code` tasks sit in the middle of the questions. Nothing is taught here, so if a question feels new, do the matching unit lesson first. The official questions are on the Official questions: Part 1 page.

## Specifications

Three specifications and three implementations of a method that finds the last even number in an int array. The three implementations differ only in the line that runs when the array has no even number at all.

**Specification 1**

```java
/**
 * requires: a contains at least one even number
 * @return the last even number in a
 */
static int lastEven(int[] a)
```

**Specification 2**

```java
/**
 * @return the last even number in a, or -1 if a contains no even number
 */
static int lastEven(int[] a)
```

**Specification 3**

```java
/**
 * @return the last even number in a
 * @throws NoSuchElementException if a contains no even number
 *         (NoSuchElementException is unchecked)
 */
static int lastEven(int[] a)
```

All three implementations look like this, and differ only in the line marked `NONE`:

```java
static int lastEven(int[] a) {
    for (int i = a.length - 1; i >= 0; i--) {
        if (a[i] % 2 == 0) {
            return a[i];
        }
    }
    NONE
}
```

- **Implementation A:** `NONE` is `return -1;`
- **Implementation B:** `NONE` is `throw new NoSuchElementException();`
- **Implementation C:** `NONE` is `return a[0];`

```quiz
Which implementations satisfy Specification 1? Select all.

- [x] A
- [x] B
- [x] C

> All three. Specification 1 has a precondition: `a` contains an even number. When the precondition holds, the loop always finds one and returns the last even number, so the line `NONE` never runs. When the precondition is broken, the spec promises nothing, so whatever `NONE` does is allowed.
```

```quiz
Which implementations satisfy Specification 3? Select all.

- [ ] A :: A returns `-1` when there is no even number. Specification 3 demands an exception there, and returning a value is not one.
- [x] B
- [ ] C :: C returns `a[0]` when there is no even number. Specification 3 demands an exception there.

> Specification 3 has no precondition, so it covers every array, including those with no even number. For those arrays the postcondition is the exception, and only B throws it. A and C are right on every array that has an even number, and wrong on the others.
```

```quiz
Which statements are true? Select all.

- [x] Specification 1 is weaker than Specification 2.
- [x] Specification 1 is weaker than Specification 3.
- [ ] Specification 2 is stronger than Specification 3. :: On an array with no even number, Specification 2 says `-1` and Specification 3 says exception. Neither promise covers the other.
- [ ] Specification 1 is stronger than Specification 2. :: A stronger spec accepts at least the inputs of the weaker one. Specification 1 accepts fewer inputs than Specification 2, so it cannot be stronger.
- [x] Specifications 2 and 3 are not comparable.

> A stronger precondition makes a spec weaker, because the method is excused from more inputs. So Specification 1 (the strongest precondition) is weaker than both 2 and 3: on the inputs they share, all three say the same, and 2 and 3 also promise something on arrays with no even number. Specifications 2 and 3 disagree about exactly those arrays (`-1` against an exception), so neither can replace the other.
```

Now a second method, `indexOf`, that looks for a word in an array of strings.

**Specification 1**

```java
/**
 * requires: words contains w
 * @return some index i such that words[i].equals(w)
 */
static int indexOf(String[] words, String w)
```

**Specification 2**

```java
/**
 * requires: words contains w
 * @return the smallest index i such that words[i].equals(w)
 */
static int indexOf(String[] words, String w)
```

**Specification 3**

```java
/**
 * @return some index i such that words[i].equals(w),
 *         or -1 if words does not contain w
 */
static int indexOf(String[] words, String w)
```

- **Implementation A:** scans from the front and returns the first match. If there is none, it throws `IllegalArgumentException`.
- **Implementation B:** scans from the back and returns the last match. If there is none, it returns `-1`.
- **Implementation C:** scans from the front and returns the first match. If there is none, it returns `-1`.

```quiz
Which implementations satisfy Specification 2? Select all.

- [x] A
- [ ] B :: B returns the last match. For `{"x", "y", "x"}` and `"x"` it returns `2`, but Specification 2 requires `0`.
- [x] C

> Specification 2 is deterministic: there is exactly one right answer for every legal input, the smallest index. A and C scan from the front, so they return it. B scans from the back, so it is wrong whenever the word appears twice. What A and C do when the word is missing does not matter, because the precondition excludes that case.
```

```quiz
Specification 1 says "some index". Which of these is true about it?

- [ ] It is deterministic, because the answer is always an index of `w`. :: Deterministic means one allowed answer per input. On `{"x", "y", "x"}`, both `0` and `2` are allowed.
- [x] It is underdetermined: for some inputs more than one answer is allowed.
- [ ] It is invalid, because a spec must name exactly one index. :: Specs are allowed to leave choices open. That gives the implementer freedom, which is a good thing.

> An underdetermined spec allows several results for some inputs and lets the implementation pick. Implementations A, B and C all satisfy Specification 1, even though A and B can return different numbers for the same input. A client may only rely on "some index of `w`", not on which one.
```

```quiz
A program calls an implementation that satisfies Specification 1 (`indexOf`, "requires: words contains w, returns some index"). Can it be safely replaced by one that satisfies Specification 3?

- [x] Yes
- [ ] No, because Specification 3 allows `-1`. :: The program only ever calls it with a `w` that is in `words`. On those inputs Specification 3 promises "some index of `w`", the same as Specification 1. The `-1` case never happens.

> Compare on the inputs of the stricter precondition. Every call the program makes meets Specification 1's precondition, and on those calls Specification 3 promises exactly what Specification 1 promised. Specification 3 also accepts more inputs. So Specification 3 is stronger, and replacing a weaker spec by a stronger one is safe.
```

```code
title: Write the exception version
hint: Loop from the end of the array with `for (int i = a.length - 1; i >= 0; i--)`.
hint: Even means `a[i] % 2 == 0`. Negative evens work too: `-4 % 2` is `0`.
hint: After the loop, `throw new NoSuchElementException();`.
Write `static int lastEven(int[] a)` to Specification 3 above: return the last even number in `a`, and throw `NoSuchElementException` if there is none. For example `lastEven(new int[]{3, 8, 5, 6, 7})` is `6`.

~~~starter
import java.util.NoSuchElementException;

static int lastEven(int[] a) {
    return -1;
}
~~~
~~~check
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("lastEven({3, 8, 5, 6, 7})", "returns 6", () -> attempt.apply(() -> lastEven(new int[]{3, 8, 5, 6, 7})));
Check.check("lastEven({-4, 3})", "returns -4", () -> attempt.apply(() -> lastEven(new int[]{-4, 3})));
Check.check("lastEven({0})", "returns 0", () -> attempt.apply(() -> lastEven(new int[]{0})));
Check.check("lastEven({1, 3, 5})", "throws NoSuchElementException", () -> attempt.apply(() -> lastEven(new int[]{1, 3, 5})));
Check.check("lastEven({})", "throws NoSuchElementException", () -> attempt.apply(() -> lastEven(new int[]{})));
Check.check("lastEven({-1})", "throws NoSuchElementException", () -> attempt.apply(() -> lastEven(new int[]{-1})));
~~~
~~~solution
import java.util.NoSuchElementException;

static int lastEven(int[] a) {
    for (int i = a.length - 1; i >= 0; i--) {
        if (a[i] % 2 == 0) {
            return a[i];
        }
    }
    throw new NoSuchElementException();
}
~~~
```

## Exceptions

```quiz
What does this program print?

~~~java
static int g(int x) {
    try {
        if (x < 0) throw new IllegalArgumentException("neg");
        if (x == 0) return 0;
        return 10 / x;
    } catch (IllegalArgumentException e) {
        return -1;
    } finally {
        System.out.print("F");
    }
}

public static void main(String[] args) {
    System.out.print(g(-5));
    System.out.print(g(0));
    System.out.print(g(5));
}
~~~

Type the output with no spaces.

= F-1F0F2
hint: `finally` runs before the method really returns, so its `F` is printed before the caller prints the returned number.
hint: For `g(-5)` the order is: throw, catch returns `-1` (the value is saved), `finally` prints `F`, then the caller prints `-1`.

> `g` prints `F` every time, on its way out, and the caller prints the returned value after that. So `g(-5)` gives `F-1`, `g(0)` gives `F0`, and `g(5)` gives `F2`. All together: `F-1F0F2`.
```

```quiz
`h` is called from `main`. What is printed?

~~~java
static void h() {
    try {
        System.out.print("A");
        String s = null;
        s.length();
        System.out.print("B");
    } catch (IllegalArgumentException e) {
        System.out.print("C");
    } finally {
        System.out.print("D");
    }
    System.out.print("E");
}

public static void main(String[] args) {
    try {
        h();
    } catch (RuntimeException e) {
        System.out.print("G");
    }
    System.out.print("H");
}
~~~

Type the output with no spaces.

= ADGH
hint: `s.length()` on `null` throws `NullPointerException`. Is that an `IllegalArgumentException`?
hint: A `catch` runs only if its type matches. If none matches, the `finally` still runs and then the exception keeps going up.

> `A` prints, then the `NullPointerException` skips `B`. The only `catch` in `h` is for `IllegalArgumentException`, and a `NullPointerException` is not one, so `C` is skipped. The `finally` still runs: `D`. The exception leaves `h`, so `E` is skipped, and `main`'s `catch (RuntimeException e)` catches it: `G`. Then the program carries on: `H`.
```

```quiz
What does `k()` return?

~~~java
static int k() {
    try {
        throw new IllegalStateException("x");
    } catch (IllegalStateException e) {
        return 1;
    } finally {
        return 2;
    }
}
~~~

- [ ] `1` :: The `catch` does start returning `1`, but the `finally` block runs before the method leaves, and its own `return` replaces the pending one.
- [x] `2`
- [ ] It throws `IllegalStateException`. :: The `catch` matches the exception, so it is handled there. It does not escape.
- [ ] It does not compile. :: Java accepts a `return` inside `finally` (compilers warn about it, but it compiles).

> A `finally` block always runs on the way out. If it executes `return`, that return wins over the value the `try` or `catch` was about to return. This is why you should not put a `return` in `finally`: it silently hides what the `try` did.
```

```quiz
`ParseException` is declared as `class ParseException extends Exception`. This method does not compile:

~~~java
static int parse(String s) throws ParseException {
    // body not shown
}

static int total(List<String> xs) {
    int t = 0;
    for (String s : xs) {
        t += parse(s);
    }
    return t;
}
~~~

Which changes make it compile? Select all.

- [x] Add `throws ParseException` to `total`.
- [x] Wrap the call to `parse` in `try { ... } catch (ParseException e) { ... }`.
- [x] Declare `class ParseException extends RuntimeException` instead.
- [ ] Add `throws RuntimeException` to `total`. :: The exception being thrown is a `ParseException`, which is not a `RuntimeException`. The call is still unhandled.
- [ ] Wrap the call in `try { ... } catch (IllegalArgumentException e) { ... }`. :: Catching an unrelated type does not handle a `ParseException`.

> `ParseException` is checked, because it extends `Exception` but not `RuntimeException`. A checked exception that can come out of a call must be caught or declared by the caller. Making it unchecked (extending `RuntimeException`) removes the rule, though that changes the design: callers are no longer forced to think about it.
```

```quiz
Which of these are checked exceptions? Select all.

- [x] `java.io.IOException`
- [ ] `IllegalArgumentException` :: It extends `RuntimeException`, so it is unchecked.
- [ ] `NullPointerException` :: It extends `RuntimeException`, so it is unchecked.
- [x] `class AppException extends Exception { }`
- [ ] `class Oops extends RuntimeException { }` :: Anything under `RuntimeException` is unchecked, including your own classes.
- [ ] `ArrayIndexOutOfBoundsException` :: It is a `RuntimeException`, so it is unchecked.

> A checked exception is a `Throwable` that is not a `RuntimeException` (or `Error`). The compiler forces callers to catch or declare those. An exception you write yourself is checked only if it extends `Exception` (or another checked type) rather than `RuntimeException`.
```

```quiz
Does this compile?

~~~java
try {
    reader.readLine();       // throws IOException
} catch (Exception e) {
    System.out.println("any problem");
} catch (IOException e) {
    System.out.println("io problem");
}
~~~

- [ ] Yes, `IOException` is handled by the second `catch`. :: The first `catch` already takes every `Exception`, including an `IOException`, so the second can never run.
- [x] No: the second `catch` is unreachable, because the first one already catches every `Exception`.
- [ ] No: `readLine` must be declared with `throws`. :: A `catch` for `Exception` is a handler, so the call is handled. The error is the order of the two catches.

> Catch blocks are tried from top to bottom, and the first that matches wins. A more general type above a more specific one makes the specific block dead code, and the compiler refuses it. Put the most specific type first: `catch (IOException e)` then `catch (Exception e)`.
```

```code
title: Throw the right exception
hint: Check `null` before you call anything on `text`.
hint: A legal port is 1 to 5 characters, each between '0' and '9'. Check that before you convert, because `Integer.parseInt("+80")` quietly accepts the `+`.
hint: After the checks, `int n = Integer.parseInt(text);`, then `if (n < 1 || n > 65535) throw new IllegalArgumentException(...)`.
Write `static int parsePort(String text)` that converts a port number written in decimal. The spec:

~~~java
/**
 * @param text the port, 1 to 5 characters, each one of '0' to '9'
 * @return the port as an int
 * @throws IllegalArgumentException if text is null, is not 1 to 5 characters of
 *         digits only, or is not in the range 1 to 65535
 */
static int parsePort(String text)
~~~

For example, `parsePort("8080")` is `8080`, and `parsePort("+80")`, `parsePort("0")` and `parsePort("70000")` all throw.

~~~starter
static int parsePort(String text) {
    return Integer.parseInt(text);
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (IllegalArgumentException e) { return "throws IllegalArgumentException"; } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("parsePort(\"8080\")", "returns 8080", () -> attempt.apply(() -> parsePort("8080")));
Check.check("parsePort(\"1\")", "returns 1", () -> attempt.apply(() -> parsePort("1")));
Check.check("parsePort(\"65535\")", "returns 65535", () -> attempt.apply(() -> parsePort("65535")));
Check.check("parsePort(\"00080\")", "returns 80", () -> attempt.apply(() -> parsePort("00080")));
Check.check("parsePort(null)", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort(null)));
Check.check("parsePort(\"\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("")));
Check.check("parsePort(\"0\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("0")));
Check.check("parsePort(\"65536\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("65536")));
Check.check("parsePort(\"+80\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("+80")));
Check.check("parsePort(\"-5\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("-5")));
Check.check("parsePort(\"123456\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("123456")));
Check.check("parsePort(\"80a\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parsePort("80a")));
~~~
~~~solution
static int parsePort(String text) {
    if (text == null || text.length() < 1 || text.length() > 5) {
        throw new IllegalArgumentException("not 1 to 5 characters: " + text);
    }
    for (int i = 0; i < text.length(); i++) {
        char c = text.charAt(i);
        if (c < '0' || c > '9') {
            throw new IllegalArgumentException("not a digit: " + c);
        }
    }
    int n = Integer.parseInt(text);
    if (n < 1 || n > 65535) {
        throw new IllegalArgumentException("port out of range: " + n);
    }
    return n;
}
~~~
```

## Testing

The next two questions use this spec.

```java
/**
 * @param items how many items are in the order
 * @return "small" for 1 to 9 items, "medium" for 10 to 99 items,
 *         "large" for 100 to 1000 items
 * @throws IllegalArgumentException if items < 1 or items > 1000
 */
static String sizeOf(int items)
```

```quiz
Splitting the input into partitions, where the method behaves differently, how many partitions does `sizeOf` have?

= 5
hint: Count the three sizes, then count what else the spec says about inputs.
hint: Below 1 and above 1000 are two more partitions: they throw.

> The partitions are: below 1 (throws), 1 to 9, 10 to 99, 100 to 1000, and above 1000 (throws). That is 5. A test suite should have at least one test in every partition.
```

```quiz
Boundary values are the values on each side of every edge between partitions. How many different boundary values does `sizeOf` have, counting both sides of every edge?

= 8
hint: An edge is a place where the answer changes between two neighbouring values, such as from "small" at 9 to "medium" at 10. Find all of them, including where it starts and stops throwing.
hint: There are 4 edges: 0|1, 9|10, 99|100 and 1000|1001. Each has two sides. Check that no value repeats.

> The values are `0, 1, 9, 10, 99, 100, 1000, 1001`: eight. Bugs hide at edges because they come from `<` written where `<=` was meant, and these values are the ones that tell the two apart.
```

```quiz
A tester writes each test below. Which ones are black-box tests, written from the spec alone? Select all.

- [x] A test for `sizeOf(0)`, because the spec says items below 1 throw.
- [ ] A test for `sizeOf(50)`, because the code has an `if (items < 100)` on line 14. :: This one was chosen by reading the code. Black-box tests come only from what the spec promises.
- [x] A test for `sizeOf(1000)`, because it is the top edge of "large".
- [ ] A test that makes the `for` loop in the implementation run zero times. :: Choosing a test to cover a loop in the code is glass-box testing: it needs the implementation.
- [x] A test for `sizeOf(10)`, because it is the first value of "medium".

> Black-box tests use only the spec: the partitions and the boundaries. Glass-box tests use the code: they aim at a particular branch or loop. A good suite starts black-box, then adds glass-box tests for any code path the black-box tests did not reach.
```

```quiz
A leap-year method is meant to follow the real rule: a year is a leap year if it is divisible by 4, except years divisible by 100 are not, except years divisible by 400 are. The implementation has one bug:

~~~java
static boolean isLeap(int year) {
    return year % 4 == 0 && year % 100 != 0;
}
~~~

Which one test input shows the bug?

- [ ] `2024` :: 2024 is a leap year and the buggy code says `true` too. It agrees with the right answer.
- [ ] `2023` :: Not divisible by 4, so both the right rule and the bug say `false`.
- [ ] `1900` :: Divisible by 100 but not by 400, so the right answer is `false`, and the bug also says `false`.
- [x] `2000`

> The bug drops the "unless divisible by 400" exception. It only shows on a year divisible by 400: `2000` should be `true`, but the code returns `false`. That is the idea behind partitions: the years are not just "leap" and "not leap", there is a partition for each branch of the rule. A suite with only `2024`, `2023` and `1900` passes this buggy code.
```

```code
title: Write tests that catch the bugs
hint: Press Check and read which bugs were missed. Each bug name tells you where the edge is.
hint: The marks come in bands: 0 to 49, 50 to 64, 65 to 79, 80 to 100. Test both sides of each edge, and the two values that must throw.
hint: Each bug name points at one value: 80, 50, 101 and 0. Write a row for each with the answer the spec gives (`"A"`, `"C"`, `"IAE"`, `"F"`), then use the spare rows for 79, 49, 100 and -1.
`grade(mark)` converts a mark to a letter. You do not see the implementation. Write tests from the spec alone.

~~~java
/**
 * @param mark a mark from 0 to 100
 * @return "A" for 80 to 100, "B" for 65 to 79, "C" for 50 to 64, "F" for 0 to 49
 * @throws IllegalArgumentException if mark < 0 or mark > 100
 */
static String grade(int mark)
~~~

Your tests run against the correct version and against four broken ones. A test earns nothing unless its expected result is the one the spec requires. There is room for 8 tests.

Write `static Object[][] tests()` that returns one row per test: the mark, then the expected result. For a mark that must throw, write the text `"IAE"` as the expected result. A row looks like `new Object[]{80, "A"}` or `new Object[]{101, "IAE"}`.

~~~starter
static Object[][] tests() {
    return new Object[][]{
        // new Object[]{mark, "A"}
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
Object[][] rows = tests();
Function<Integer, String> truth = m -> m < 0 || m > 100 ? "IAE" : m >= 80 ? "A" : m >= 65 ? "B" : m >= 50 ? "C" : "F";
Function<Integer, String> edge80 = m -> m == 80 ? "B" : truth.apply(m);
Function<Integer, String> edge50 = m -> m == 50 ? "F" : truth.apply(m);
Function<Integer, String> accepts101 = m -> m == 101 ? "A" : truth.apply(m);
Function<Integer, String> rejectsZero = m -> m == 0 ? "IAE" : truth.apply(m);
List<String> bad = new ArrayList<>();
List<Object[]> good = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    Object[] r = rows[i];
    if (r.length != 2 || !(r[0] instanceof Integer) || !(r[1] instanceof String)) {
        bad.add("row " + (i + 1) + " must be new Object[]{ an int, a String }");
        continue;
    }
    String want = truth.apply((Integer) r[0]);
    if (!want.equals(r[1])) bad.add("row " + (i + 1) + " mark " + r[0] + ": the spec says " + want + ", not " + r[1]);
    else good.add(r);
}
Predicate<Function<Integer, String>> caught = f -> good.stream().anyMatch(r -> !f.apply((Integer) r[0]).equals(r[1]));
Check.check("rows in use (at most 8)", "8 or fewer", () -> rows.length <= 8 ? "8 or fewer" : rows.length + " rows");
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("bug 'mark 80 gets a B'", "caught", () -> caught.test(edge80) ? "caught" : "missed");
Check.check("bug 'mark 50 gets an F'", "caught", () -> caught.test(edge50) ? "caught" : "missed");
Check.check("bug 'mark 101 is accepted'", "caught", () -> caught.test(accepts101) ? "caught" : "missed");
Check.check("bug 'mark 0 is rejected'", "caught", () -> caught.test(rejectsZero) ? "caught" : "missed");
~~~
~~~solution
static Object[][] tests() {
    return new Object[][]{
        new Object[]{0, "F"},
        new Object[]{49, "F"},
        new Object[]{50, "C"},
        new Object[]{79, "B"},
        new Object[]{80, "A"},
        new Object[]{100, "A"},
        new Object[]{101, "IAE"},
        new Object[]{-1, "IAE"}
    };
}
~~~
```

## Recap

- To compare specs, check the preconditions (a stronger precondition makes a weaker spec) and then the postconditions on the inputs both accept.
- An implementation satisfies a spec when it behaves right on every input the precondition allows. What it does on other inputs does not matter.
- `finally` always runs; a `return` inside it overrides everything else. A `catch` runs only if its type matches, and more specific types must come first.
- A checked exception must be caught or declared. Unchecked ones extend `RuntimeException`.
- Test every partition and both sides of every boundary. Black-box tests use the spec, glass-box tests use the code.
