# Exceptions are part of the spec

By the end of this lesson you can write `@throws` into a spec, choose between a precondition, a special value and an exception, catch an exception only where you can do something useful about it, and turn a low-level exception into one that fits your own spec.

## Step 1: `@throws` is a promise

Earlier in this module, a spec had a **precondition** (what the client, the caller, must make true) and a **postcondition** (what the method promises when the precondition holds). Here are three specs for the same method, which averages an array with integer division:

```java
// Version A: precondition
/**
 * requires: a is not empty
 * @param a the numbers to average
 * @return the sum of a divided by a.length, using integer division
 */

// Version B: special value
/**
 * @param a the numbers to average
 * @return the sum of a divided by a.length, using integer division,
 *         or 0 if a is empty
 */

// Version C: exception
/**
 * @param a the numbers to average
 * @return the sum of a divided by a.length, using integer division
 * @throws IllegalArgumentException if a is empty
 */
static int average(int[] a)
```

The difference is what an empty array means.

- **A:** an empty array breaks the precondition. It is the caller's fault, and the method may do anything: return garbage, throw anything, loop forever. A test must not call it.
- **B:** an empty array is allowed, and the promise is `0`.
- **C:** an empty array is allowed, and the promise is the exception. `@throws X if ...` is part of the **postcondition**: when the condition holds, the method promises to throw exactly that. The error has moved from the precondition into the postcondition, so it can be tested.

```quiz
Three implementations of `average`:

~~~java
// I1
static int average(int[] a) {
    if (a.length == 0) throw new IllegalArgumentException("a is empty");
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;
}

// I2: no check
static int average(int[] a) {
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;      // a.length == 0 throws ArithmeticException
}

// I3
static int average(int[] a) {
    if (a.length == 0) return 0;
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;
}
~~~

Which implementations satisfy **Version C**? Select all.

- [x] I1
- [ ] I2 :: On an empty array it throws `ArithmeticException`, not the `IllegalArgumentException` that the spec promises. (It does satisfy Version A, where an empty array is never passed.)
- [ ] I3 :: On an empty array it returns `0`, but Version C promises an exception. (It satisfies Versions A and B.)

> Version C promises one exact behaviour for an empty array: throw `IllegalArgumentException`. Only I1 does that. I2 satisfies only A: on an empty array it throws `ArithmeticException`, which neither B nor C allows. I3 satisfies A and B. All three satisfy A, because A promises nothing for an empty array.
```

```quiz
A test calls `average(new int[0])`. For which versions of the spec is that a fair test? Select all.

- [ ] Version A (precondition) :: The precondition rules out an empty array, so the spec promises nothing for it. A test cannot fail a method for something the spec does not promise.
- [x] Version B (returns 0)
- [x] Version C (throws)

> A test may only check what the spec promises. Version B promises `0` for an empty array, and Version C promises the exception, so those are testable. Under A the call is the caller's mistake, and an implementation may do anything.
```

## Step 2: Throw, or return a special value?

You now have three ways to deal with a case that cannot give a normal answer: a precondition (Version A), a special value (Version B), and an exception (Version C). The rules for choosing:

- A **special value** is fine only if it can **never** be a real answer, and the spec says what it means. You met this in the first exceptions lesson: `indexOf` can return `-1` for "not found" because an index is never negative.
- If every value of the return type could be a real answer, use an **exception**.
- A **precondition** is right when the caller can easily make it true, and when checking it inside the method would cost too much. Then it is the caller's job.

An exception can't be added to a total by mistake, and a checked one cannot even be ignored without the compiler noticing.

```code
title: No value is safe: throw
hint: Look at the spec: no `int` can be used for "there is no negative number", because any `int` might be a real answer.
hint: Loop through the array and return the first element below 0. After the loop, nothing was found: throw.
hint: `throw new NoSuchElementException("no negative number");` after the loop. `NoSuchElementException` is in `java.util`, and the `import` line is already there.
Implement this spec. Any `int` could be the first negative number, so no `int` is left over to mean "none": the spec throws instead. `NoSuchElementException` is a built-in unchecked exception for "there is nothing to give you".

~~~java
/**
 * @param a the numbers to search
 * @return the first element of a that is less than 0
 * @throws NoSuchElementException if a has no element less than 0
 */
static int firstNegative(int[] a)
~~~

~~~starter
import java.util.*;

static int firstNegative(int[] a) {
    return 0;
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("firstNegative([3, -2, -5])", "returns -2", () -> attempt.apply(() -> firstNegative(new int[]{3, -2, -5})));
Check.check("firstNegative([-1])", "returns -1", () -> attempt.apply(() -> firstNegative(new int[]{-1})));
Check.check("firstNegative([4, 0, 9])", "throws NoSuchElementException", () -> attempt.apply(() -> firstNegative(new int[]{4, 0, 9})));
Check.check("firstNegative([])", "throws NoSuchElementException", () -> attempt.apply(() -> firstNegative(new int[]{})));
~~~
~~~solution
import java.util.*;

static int firstNegative(int[] a) {
    for (int x : a) {
        if (x < 0) {
            return x;
        }
    }
    throw new NoSuchElementException("no negative number");
}
~~~
```

## Step 3: Catch only where you can act

A `catch` block must do a real job. There are three good jobs: **recover** (the spec says what to do instead), **translate** (turn it into an exception that fits this method's spec, next step), or **report** it at the right level. Two bad habits are common.

**Swallowing**: an empty `catch` hides the failure, and the program carries on as if nothing happened. That is worse than crashing.

```java
try {
    total += toMinutes(line);
} catch (BadTimeException e) {
    // BAD: the failure is gone and nobody knows
}
```

**Returning a wrong value**: a `catch` that returns a made-up answer hides the failure inside a result that looks right.

```java
static int loadScore(String text) {
    try {
        return parseScore(text);
    } catch (BadScoreException e) {
        return 0;            // BAD: the caller now thinks the score really was 0
    }
}
```

"Catch everything so the program never crashes" is a misconception. A program that keeps running with wrong data is less safe than one that stops. Catch narrowly where you can recover, and otherwise let the exception travel up (declaring it with `throws` if it is checked).

Where the `try` goes also matters. If the spec says "skip bad lines", the `try` must be **inside** the loop. If it wraps the whole loop, the first failure ends the loop.

```quiz
`loadScore` above returns `0` when `parseScore` throws. What is wrong with it?

- [ ] Nothing. Returning a default stops the program from crashing. :: Not crashing is not the goal. A caller that gets `0` cannot tell a failed parse from a real score of 0, and may store or average the wrong number.
- [x] A failed parse looks exactly like a real score of 0, and the caller can no longer tell the difference.
- [ ] It does not compile, because `BadScoreException` is checked and `loadScore` has no `throws`. :: It compiles: catching a checked exception is one of the two legal ways to handle it.
- [ ] It should catch `Exception` instead, so that it handles every failure. :: That would also swallow bugs like `NullPointerException`, and the wrong-value problem remains.

> A `catch` should recover or report, not hide. Unless the spec says "a bad score counts as 0", the method should let `BadScoreException` pass on by declaring it, so the caller must decide.
```

```code
mode: class
title: Skip the bad line, keep the rest
hint: Press Check. With the `try` around the whole loop, the first bad line ends everything.
hint: Move the `try` and `catch` **inside** the `for` loop, so that one bad line skips only itself.
hint: `for (String line : lines) { try { total += minutes(line); } catch (BadLineException e) { } }` and the empty `catch` is fine here, because the spec says to skip. Better: put a comment in it saying why.
`totalValid(lines)` should add up the lines that are whole numbers and **skip** the lines that are not. (Here, skipping is the spec, so it is a real recovery, not swallowing.) `minutes` is written for you and throws a checked `BadLineException` for a bad line. The code below has the `try` in the wrong place. Fix it.

~~~starter
import java.util.List;

class BadLineException extends Exception {
    BadLineException(String message) {
        super(message);
    }
}

class Totals {
    static int minutes(String line) throws BadLineException {
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            throw new BadLineException("bad line: " + line);
        }
    }

    static int totalValid(List<String> lines) {
        int total = 0;
        try {
            for (String line : lines) {
                total += minutes(line);
            }
        } catch (BadLineException e) {
            // skip
        }
        return total;
    }
}
~~~
~~~check
import java.util.List;
Check.check("totalValid([10, 20, 5])", 35, () -> Totals.totalValid(List.of("10", "20", "5")));
Check.check("totalValid([10, soon, 5])", 15, () -> Totals.totalValid(List.of("10", "soon", "5")));
Check.check("totalValid([x, 3, y, 4])", 7, () -> Totals.totalValid(List.of("x", "3", "y", "4")));
Check.check("totalValid([])", 0, () -> Totals.totalValid(List.of()));
~~~
~~~solution
import java.util.List;

class BadLineException extends Exception {
    BadLineException(String message) {
        super(message);
    }
}

class Totals {
    static int minutes(String line) throws BadLineException {
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            throw new BadLineException("bad line: " + line);
        }
    }

    static int totalValid(List<String> lines) {
        int total = 0;
        for (String line : lines) {
            try {
                total += minutes(line);
            } catch (BadLineException e) {
                // spec: bad lines are skipped
            }
        }
        return total;
    }
}
~~~
```

## Step 4: Translate and chain

Sometimes a low-level failure is not the one your spec talks about. `Integer.parseInt` throws `NumberFormatException`, but a method that reads ages should report "bad age", in its own exception type, so callers do not depend on how you parse. You **translate**: catch the low-level one and throw yours. Pass the original along as the **cause**, so nothing is lost. For that, your exception class needs a second constructor, which gives the cause to `super`:

```java
class BadScoreException extends Exception {
    BadScoreException(String message) {
        super(message);
    }

    BadScoreException(String message, Throwable cause) {
        super(message, cause);       // keeps the original exception inside this one
    }
}

/**
 * @param text a score such as "17" in digits
 * @return the score as an int
 * @throws BadScoreException if text is not a whole number (the cause is then
 *         the NumberFormatException), or if the number is negative
 */
static int parseScore(String text) throws BadScoreException {
    int score;
    try {
        score = Integer.parseInt(text);
    } catch (NumberFormatException e) {
        throw new BadScoreException("not a number: " + text, e);   // e is the cause
    }
    if (score < 0) {
        throw new BadScoreException("score is negative: " + score);
    }
    return score;
}
```

`e.getCause()` gives the cause back, or `null` if there is none. The message says what went wrong and includes the bad input, and the spec says what the cause is, so a caller can rely on it.

```code
mode: class
title: Translate to BadAgeException
hint: Two parts. First add the second constructor to the exception class, as `BadScoreException` has above.
hint: In `ageOf`, put `Integer.parseInt(text)` in a `try`. In the `catch (NumberFormatException e)`, throw a `BadAgeException` with the message and `e` as the cause. Remember `throws BadAgeException`.
hint: `catch (NumberFormatException e) { throw new BadAgeException("not a number: " + text, e); }`, and for a negative age: `throw new BadAgeException("age is negative: " + age);`
Write `static int ageOf(String text) throws BadAgeException`. It returns the age as an `int`. If `text` is not a whole number, it throws a `BadAgeException` with the message `not a number: ` followed by the text, and with the `NumberFormatException` as the cause. If the number is negative, it throws a `BadAgeException` with the message `age is negative: ` followed by the number (no cause). Add the missing constructor to `BadAgeException`.

~~~starter
class BadAgeException extends Exception {
    BadAgeException(String message) {
        super(message);
    }
}

class Ages {
    static int ageOf(String text) {
        return Integer.parseInt(text);
    }
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName() + ": " + e.getMessage() + (e.getCause() == null ? ", no cause" : ", cause " + e.getCause().getClass().getSimpleName()); } };
Check.check("ageOf(\"34\")", "returns 34", () -> attempt.apply(() -> Ages.ageOf("34")));
Check.check("ageOf(\"abc\")", "throws BadAgeException: not a number: abc, cause NumberFormatException", () -> attempt.apply(() -> Ages.ageOf("abc")));
Check.check("ageOf(\"-5\")", "throws BadAgeException: age is negative: -5, no cause", () -> attempt.apply(() -> Ages.ageOf("-5")));
~~~
~~~solution
class BadAgeException extends Exception {
    BadAgeException(String message) {
        super(message);
    }

    BadAgeException(String message, Throwable cause) {
        super(message, cause);
    }
}

class Ages {
    static int ageOf(String text) throws BadAgeException {
        int age;
        try {
            age = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new BadAgeException("not a number: " + text, e);
        }
        if (age < 0) {
            throw new BadAgeException("age is negative: " + age);
        }
        return age;
    }
}
~~~
```

## Step 5: Assertions are not argument checks

Java has an `assert` statement: `assert n >= 0 : "n is negative";`. When it is **switched on**, a false condition throws an `AssertionError`. But assertions are switched **off** by default. They run only if Java is started with the `-ea` option ("enable assertions"), and anyone can run your code either way. So an `assert` can never be the thing that enforces your spec.

- Use `throw` for anything the spec promises, such as rejecting a bad argument. It always runs.
- Use `assert` only for a belief about your own code that must already be true if the code is correct, such as "the loop ended, so `i == a.length`".

JUnit's `assertEquals` and `assertThrows`, which you meet in the testing lessons, are different: they are ordinary methods of the testing library and always run.

```code
title: Replace the assert with a check
hint: Press Check and read the failed case. `sqrtFloor(-4)` returns `0`: with assertions off, the `assert` line is skipped and the loop never runs.
hint: Delete the `assert` line and write an `if` that throws an `IllegalArgumentException` when `n` is below 0.
hint: `if (n < 0) { throw new IllegalArgumentException("n must be 0 or more: " + n); }`
`sqrtFloor(n)` returns the largest whole number `r` with `r * r <= n`. Its spec says `@throws IllegalArgumentException if n is negative`, but the writer only used an `assert`.

The checks on this page run Java the normal way, with assertions off, so right now the `assert` line does nothing. (With `-ea` it would throw `AssertionError`, which is still not the exception the spec promises.) Make the method keep its promise either way.

~~~starter
static int sqrtFloor(int n) {
    assert n >= 0 : "n must be 0 or more";
    int r = 0;
    while ((long) (r + 1) * (r + 1) <= n) {
        r++;
    }
    return r;
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("sqrtFloor(10)", "returns 3", () -> attempt.apply(() -> sqrtFloor(10)));
Check.check("sqrtFloor(0)", "returns 0", () -> attempt.apply(() -> sqrtFloor(0)));
Check.check("sqrtFloor(-4)", "throws IllegalArgumentException", () -> attempt.apply(() -> sqrtFloor(-4)));
~~~
~~~solution
static int sqrtFloor(int n) {
    if (n < 0) {
        throw new IllegalArgumentException("n must be 0 or more: " + n);
    }
    int r = 0;
    while ((long) (r + 1) * (r + 1) <= n) {
        r++;
    }
    return r;
}
~~~
```

```quiz
Which of these should be an `if` with a `throw`, not an `assert`? Select all.

- [x] A method whose spec says `@throws IllegalArgumentException if name is empty`, checking `name`.
- [ ] After a loop that walks the whole array, a note that `i == a.length` must be true. :: This is a belief about the method's own code. It must hold if the code is right, and it is not part of the promise to callers, so an `assert` is the right tool.
- [x] A method that reads a number a user typed, and must reject a negative one.

> Anything the spec promises to callers, including rejecting bad input, must work whether or not assertions are on, so it needs a real `throw`. Assertions only document facts that the code itself should already guarantee.
```

## Step 6: Put it together: the Times exercise

Three methods about times like `"9:05"`. Each spec says exactly which exception to throw and when. Work in this order:

1. `toMinutes`: translate and chain, as in `ageOf`. Note that `null` gets a different exception from bad text. Read the `@throws` lines carefully.
2. `earliest`: it calls `toMinutes`, so the compiler makes you handle `BadTimeException`. Think about where the `try` goes.
3. `countValidLines`: it must close the reader even when reading fails, which is try-with-resources from the last lesson.

```exercise
title: Times, with every failure in the spec
file: src/main/java/practice/specs/Times.java
smoke: practice.specs.TimesSmokeTest
grade: practice.specs.TimesGradeTest
solution: solutions/Times.java
```

## Recap

- `@throws X if ...` is part of the **postcondition**: it is a promise that can be tested. A precondition is different: the spec promises nothing when it is broken.
- Use an exception when every value could be a real answer or when a forgotten check would quietly corrupt the result. A special value is safe only if it can never be a real answer and the spec says what it means.
- A `catch` should recover, translate or report. Never swallow, and never return a made-up value. Put the `try` inside a loop when one bad item should only skip that item.
- To translate, catch the low-level exception and throw your own with the original as the **cause** (`super(message, cause)`).
- `assert` is off by default, so only `throw` can enforce what a spec promises.
