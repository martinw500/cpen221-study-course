# throw, catch and finally

```video
1XAfapkBQjk | Exception Handling in Java Tutorial · Coding with John · 13 min
```

By the end of this lesson you can throw an exception from your own method, catch it, and say which lines of a program run when something fails, including the lines in a `finally` block.

## Step 1: Why not just return -1?

Sometimes a method cannot do its job. The text is not a number, the list is empty, the file is missing. What should the method hand back?

A common first idea is a **special value** (also called a sentinel): a fake answer such as `-1` that means "I failed". Here is a method that turns text like `"12"` into a number of minutes. `Integer.parseInt(text)` is a built-in method that turns text into an `int`. For text that is not a number, such as `"soon"`, it stops with an error, so the method catches that error (the `try` and `catch` lines are explained in Step 3) and returns `-1` instead:

```java
// returns the minutes in text, or -1 if text is not a number
static int parseMinutes(String text) {
    try {
        return Integer.parseInt(text);
    } catch (NumberFormatException e) {
        return -1;
    }
}
```

Now a bus app adds up the minutes from a feed of three lines, `"12"`, `"soon"`, `"7"`:

```java
int total = 0;
for (String line : lines) {
    total += parseMinutes(line);
}
```

The total is `12 + (-1) + 7 = 18`. The right answer is `19`, because `"soon"` should not count. Nothing crashed and nothing was printed. The programmer forgot to check for `-1`, and Java had no way to remind them.

There is a second problem. Sometimes **every** value is a real answer, so no value is left over to mean "failed". An `int` method that returns the smallest number in an array cannot use `-1` or `0` for "the array is empty", because those can be the smallest number too.

```quiz
For which of these methods is returning a special value a poor way to say "failed"? Select all.

- [x] `static int smallest(int[] a)`, which returns the smallest number in `a`, with `-1` meaning "`a` is empty".
- [ ] `static int indexOf(String s, char c)`, which returns where `c` first appears in `s`, with `-1` meaning "not found". :: This one is fine, which is why Java's own `indexOf` does it. An index is never negative, so `-1` can never be a real answer, and the spec says what it means.
- [x] `static double averageTemperature(double[] readings)`, with `-1.0` meaning "no readings".
- [ ] `static int countWords(String s)`, which never fails. :: Nothing can go wrong here, so there is nothing to report. An empty string simply has `0` words.

> A special value works only when it can never be a real answer **and** every client remembers to check it. `-1` is safe as a "not found" index, but not as a smallest number or a temperature. An exception avoids both problems: it does not travel through the normal `return` path, so it cannot be added to a total by mistake.
```

## Step 2: Throwing an exception

An **exception** is an object that describes a failure. When a method **throws** one, the method stops right there. Java skips the rest of the method and the failure travels back to whoever called it. It cannot be added to a total by accident, because it never comes back as a return value.

You make an exception with `new`, like any object, and throw it with `throw`:

```java
static int daysIn(int month) {
    if (month < 1 || month > 12) {
        throw new IllegalArgumentException("month must be 1 to 12: " + month);
    }
    int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    return days[month - 1];
}
```

`IllegalArgumentException` is a built-in class that means "you called me with a bad argument". Its constructor takes a **message**, a sentence that says what went wrong. A good message includes the bad value (`: " + month`), so whoever reads it can see exactly what was wrong.

If nobody handles the exception, the program stops and prints a **stack trace**: the failure's message and the list of methods it passed through.

```text
Exception in thread "main" java.lang.IllegalArgumentException: month must be 1 to 12: 13
    at Main.daysIn(Main.java:3)
    at Main.main(Main.java:11)
```

Remember that a spec says what a call promises. A method that throws for a bad argument can keep a clear promise ("a bad month gives an `IllegalArgumentException`") instead of silently doing something random.

```quiz
Which lines print when `report(13)` runs, using `daysIn` above?

~~~java
static void report(int month) {
    System.out.println("start");
    int d = daysIn(month);
    System.out.println("days: " + d);
}
~~~

- [ ] `start` and `days: 13` :: `13` is the month, not the number of days. And `daysIn(13)` never returns a value, so `d` is never set.
- [ ] `start` and `days: 0` :: A method that throws does not return `0`, or anything else. There is no value for `d`.
- [x] `start` only, and then the program stops with a stack trace
- [ ] Nothing :: `println("start")` runs before `daysIn` is called, so it prints.

> `daysIn(13)` throws, so the line `int d = daysIn(month);` never finishes and the line after it never runs. With nothing to catch the exception, the program stops and prints the stack trace.
```

```code
title: Reject a bad mark
hint: Press Check and look at the second case. A bad mark must not get a letter.
hint: Before the letter ladder, add an `if` for marks below 0 or above 100, and `throw` inside it.
hint: `if (mark < 0 || mark > 100) { throw new IllegalArgumentException("mark must be 0 to 100: " + mark); }`
Here is `letter(int mark)`. It gives `"A"` for 90 and up, `"B"` for 80 and up, and `"C"` for anything else. Add a check at the top so that a mark below 0 or above 100 throws an `IllegalArgumentException` whose message is exactly `mark must be 0 to 100: ` followed by the mark.

~~~starter
static String letter(int mark) {
    if (mark >= 90) {
        return "A";
    }
    if (mark >= 80) {
        return "B";
    }
    return "C";
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName() + ": " + e.getMessage(); } };
Check.check("letter(95)", "returns A", () -> attempt.apply(() -> letter(95)));
Check.check("letter(105)", "throws IllegalArgumentException: mark must be 0 to 100: 105", () -> attempt.apply(() -> letter(105)));
Check.check("letter(-3)", "throws IllegalArgumentException: mark must be 0 to 100: -3", () -> attempt.apply(() -> letter(-3)));
Check.check("letter(100) and letter(0) are fine", "returns A / returns C", () -> attempt.apply(() -> letter(100)) + " / " + attempt.apply(() -> letter(0)));
~~~
~~~solution
static String letter(int mark) {
    if (mark < 0 || mark > 100) {
        throw new IllegalArgumentException("mark must be 0 to 100: " + mark);
    }
    if (mark >= 90) {
        return "A";
    }
    if (mark >= 80) {
        return "B";
    }
    return "C";
}
~~~
```

## Step 3: try and catch

To handle an exception instead of letting it stop the program, put the risky code in a `try` block and say what to do in a `catch` block:

```java
try {
    int n = Integer.parseInt(text);              // throws if text is "soon"
    System.out.println("got " + n);
} catch (NumberFormatException e) {
    System.out.println("bad number: " + e.getMessage());
}
System.out.println("done");
```

For `text = "12"`, the output is `got 12` and `done`. For `"soon"`, `parseInt` throws, the rest of the `try` block is skipped (`got` never prints), and the `catch` block runs: `bad number: For input string: "soon"`, then `done`. In `catch (NumberFormatException e)`, `e` is the exception object, and `e.getMessage()` is its message.

A `catch` matches the type you name **and every subclass of it** (a class that `extends` it). `NumberFormatException` is a subclass of `IllegalArgumentException`, so `catch (IllegalArgumentException e)` catches both kinds.

You can write several `catch` blocks. Java tries them from the top, and runs only the first one that matches. So put the **specific** type first. If the general one comes first, the specific one can never run, and Java refuses to compile the code:

```java
try { ... }
catch (NumberFormatException e) { ... }       // specific first: OK
catch (IllegalArgumentException e) { ... }    // then the general one
```

```quiz
`NumberFormatException` is a subclass of `IllegalArgumentException`. Which of these compile? Select all.

~~~java
// A
try { work(); }
catch (NumberFormatException e) { }
catch (IllegalArgumentException e) { }

// B
try { work(); }
catch (IllegalArgumentException e) { }
catch (NumberFormatException e) { }

// C
try { work(); }
catch (IllegalArgumentException e) { }
catch (ArithmeticException e) { }
~~~

- [x] A
- [ ] B :: The first `catch` already catches every `IllegalArgumentException`, including every `NumberFormatException`. The second block could never run, so Java rejects it.
- [x] C

> A catch block is unreachable when an earlier one already matches everything it would match. That happens when the earlier type is the same or a **superclass** of the later one. Put the most specific type first. This is also Lecture 4's second class activity, which you can try in the practice lesson.
```

```code
title: Describe a number or a failure
hint: Put the `parseInt` call inside a `try` block, and return the success text from inside it.
hint: After the `try` block, add `catch (NumberFormatException e)` and return the failure text from inside it.
hint: `try { int n = Integer.parseInt(text); return "number " + n; } catch (NumberFormatException e) { return "not a number: " + text; }`
Write `static String describe(String text)`. If `text` is a whole number, return `"number "` followed by the number. Otherwise return `"not a number: "` followed by the text. Use `Integer.parseInt` and catch the exception. For example, `describe("12")` is `"number 12"`, and `describe("soon")` is `"not a number: soon"`.

~~~starter
static String describe(String text) {
    int n = Integer.parseInt(text);
    return "number " + n;
}
~~~
~~~check
Check.check("describe(\"12\")", "number 12", () -> describe("12"));
Check.check("describe(\"-40\")", "number -40", () -> describe("-40"));
Check.check("describe(\"soon\")", "not a number: soon", () -> describe("soon"));
Check.check("describe(\"\")", "not a number: ", () -> describe(""));
~~~
~~~solution
static String describe(String text) {
    try {
        int n = Integer.parseInt(text);
        return "number " + n;
    } catch (NumberFormatException e) {
        return "not a number: " + text;
    }
}
~~~
```

## Step 4: The exception travels up the call stack

A method that is running was **called** by another method, which was called by another, and so on up to `main`. This chain is the **call stack**. When a method throws and does not catch, the exception does not stop the program yet. It goes to the caller. If the caller has no matching `catch`, it goes to the caller's caller, and so on, until some `catch` matches. Each method it leaves is abandoned: its remaining lines never run.

```java
static void c() {
    System.out.println("c start");
    throw new IllegalArgumentException("boom");
}

static void b() {
    System.out.println("b start");
    c();
    System.out.println("b end");           // never runs: c() threw
}

static void a() {
    try {
        System.out.println("a start");
        b();
        System.out.println("a end");       // never runs: b() was abandoned
    } catch (IllegalArgumentException e) {
        System.out.println("a caught " + e.getMessage());
    }
    System.out.println("a after");
}
```

Calling `a()` prints `a start`, `b start`, `c start`, `a caught boom`, `a after`. The exception left `c`, passed through `b` (which had no `catch`), and was caught in `a`. After a `catch` finishes, the program carries on normally, here with `a after`.

If **no** method catches it, it reaches `main`, and the program stops with the stack trace from Step 2. A `catch` for a different type does not count: `catch (ArithmeticException e)` lets an `IllegalArgumentException` pass straight through.

```quiz
Use `a`, `b` and `c` above, but now `b` is changed to catch the exception itself:

~~~java
static void b() {
    try {
        System.out.println("b start");
        c();
        System.out.println("b end");
    } catch (IllegalArgumentException e) {
        System.out.println("b caught");
    }
    System.out.println("b after");
}
~~~

What does `a()` print?

- [ ] `a start`, `b start`, `c start`, `a caught boom`, `a after` :: That was the answer before the change. Now `b` catches the exception, so it never reaches `a`.
- [ ] `a start`, `b start`, `c start`, `b caught`, `a caught boom`, `a after` :: A caught exception is finished. It is not thrown again, so `a`'s `catch` never runs.
- [x] `a start`, `b start`, `c start`, `b caught`, `b after`, `a end`, `a after`
- [ ] `a start`, `b start`, `c start`, `b caught`, `b after` :: After `b` returns normally, `a` carries on with the next line, `a end`.

> The exception goes to the **nearest** matching `catch` on the way up the stack. That is now in `b`. `b` handles it, finishes normally (`b after`), and returns to `a`, which never knew anything went wrong, so `a end` and `a after` both print.
```

```code
title: Catch it one level up
hint: `quarter` calls `half` twice, and `half` throws. You do not need to change those two methods: catch in `tryQuarter`, the method that calls `quarter`.
hint: Put `quarter(n)` inside a `try` block. Catch `IllegalArgumentException` and return the failure text from the `catch` block.
hint: `try { return "quarter=" + quarter(n); } catch (IllegalArgumentException e) { return "failed: " + e.getMessage(); }`
`half` and `quarter` are written for you. `half` throws for odd numbers, and `quarter` calls it twice. Write `tryQuarter(int n)`. It returns `"quarter="` followed by `quarter(n)` when that works. When an exception comes out of `quarter`, it returns `"failed: "` followed by the exception's message.

For example, `tryQuarter(8)` is `"quarter=2"`. `tryQuarter(6)` is `"failed: odd: 3"`: `half(6)` gives `3`, then `half(3)` throws.

~~~starter
static int half(int n) {
    if (n % 2 != 0) {
        throw new IllegalArgumentException("odd: " + n);
    }
    return n / 2;
}

static int quarter(int n) {
    return half(half(n));
}

static String tryQuarter(int n) {
    return "quarter=" + quarter(n);
}
~~~
~~~check
Check.check("tryQuarter(8)", "quarter=2", () -> tryQuarter(8));
Check.check("tryQuarter(6)", "failed: odd: 3", () -> tryQuarter(6));
Check.check("tryQuarter(5)", "failed: odd: 5", () -> tryQuarter(5));
Check.check("tryQuarter(0)", "quarter=0", () -> tryQuarter(0));
~~~
~~~solution
static int half(int n) {
    if (n % 2 != 0) {
        throw new IllegalArgumentException("odd: " + n);
    }
    return n / 2;
}

static int quarter(int n) {
    return half(half(n));
}

static String tryQuarter(int n) {
    try {
        return "quarter=" + quarter(n);
    } catch (IllegalArgumentException e) {
        return "failed: " + e.getMessage();
    }
}
~~~
```

## Step 5: finally always runs

Sometimes code must run **whatever happens**: closing a file, releasing a lock. Put it in a `finally` block after the `try` and `catch` blocks. It runs when the `try` finishes normally, when the `catch` ran, when the `try` ended in a `return`, and even when an exception is on its way up and nothing here caught it.

```java
static int g(int n) {
    try {
        System.out.print("A");
        if (n < 0) throw new IllegalArgumentException("negative");
        System.out.print("B");
        return n;
    } catch (IllegalArgumentException e) {
        System.out.print("C");
        return 0;
    } finally {
        System.out.print("D");
    }
}
```

`g(5)` prints `ABD` and returns `5`. `g(-1)` prints `ACD` and returns `0`. In both, `D` prints **after** the `return` statement is reached but **before** the method really returns. A `return` never skips a `finally`. A `try` may have a `finally` and no `catch` at all.

```quiz
What does this program print? Type the letters and digits in order, with no spaces.

~~~java
static void k() {
    try {
        System.out.print("1");
        throw new IllegalArgumentException("x");
    } catch (ArithmeticException e) {
        System.out.print("2");
    } finally {
        System.out.print("3");
    }
    System.out.print("4");
}

public static void main(String[] args) {
    try {
        k();
    } catch (IllegalArgumentException e) {
        System.out.print("5");
    }
}
~~~

= 135
hint: Which `catch` can handle an `IllegalArgumentException`: the one in `k`, or the one in `main`?
hint: `finally` runs even when the exception is not caught in `k`.
> `1` prints, then the exception is thrown. The `catch` in `k` is for `ArithmeticException`, a different type, so it does not match and `2` is skipped. But `k` is being left, so its `finally` still runs: `3`. The exception then continues to `main`, whose `catch` matches: `5`. The `4` is on a line `k` never reaches, since the exception left `k`.
```

```code
title: Log every attempt
hint: The log must say `done` last in both cases, which is the job of `finally`.
hint: Add `"start"` first. In the `try`, after `parseInt`, add `"ok"`. In the `catch`, add `"bad"`. Put `log.add("done")` in a `finally` block.
hint: `log.add("start"); try { Integer.parseInt(text); log.add("ok"); return true; } catch (NumberFormatException e) { log.add("bad"); return false; } finally { log.add("done"); }`
Write `static boolean tryParse(String text, List<String> log)`. It returns `true` if `text` is a whole number and `false` if not. It also adds notes to `log`, in this order: `"start"`, then `"ok"` (a number) or `"bad"` (not a number), then `"done"` (always, from a `finally` block).

For example, for `"12"` the log ends up as `[start, ok, done]`, and for `"soon"` it is `[start, bad, done]`.

~~~starter
import java.util.*;

static boolean tryParse(String text, List<String> log) {
    return false;
}
~~~
~~~check
import java.util.*;
List<String> good = new ArrayList<>();
List<String> bad = new ArrayList<>();
Check.check("tryParse(\"12\", log) returns", true, () -> tryParse("12", good));
Check.check("log after tryParse(\"12\", log)", List.of("start", "ok", "done"), () -> good);
Check.check("tryParse(\"soon\", log) returns", false, () -> tryParse("soon", bad));
Check.check("log after tryParse(\"soon\", log)", List.of("start", "bad", "done"), () -> bad);
~~~
~~~solution
import java.util.*;

static boolean tryParse(String text, List<String> log) {
    log.add("start");
    try {
        Integer.parseInt(text);
        log.add("ok");
        return true;
    } catch (NumberFormatException e) {
        log.add("bad");
        return false;
    } finally {
        log.add("done");
    }
}
~~~
```

## Step 6: Put it together: a parser and its caller

First, a method that throws. Its spec is in the Javadoc style from the specs lessons, where `@param` and `@return` say what goes in and what comes out. The new line is `@throws`: it names the exception and says when the method throws it.

```code
title: parseAge throws on bad input
hint: `Integer.parseInt` already throws for text that is not a whole number. That exception is an `IllegalArgumentException`, so you can let it through.
hint: Only the range check is yours: after `parseInt`, if the age is below 0 or above 150, `throw new IllegalArgumentException(...)` with a message that includes the age.
hint: `int age = Integer.parseInt(text); if (age < 0 || age > 150) { throw new IllegalArgumentException("age must be 0 to 150: " + age); } return age;`
Implement this spec:

~~~java
/**
 * @param text a person's age written in digits
 * @return the age as an int
 * @throws IllegalArgumentException if text is not a whole number,
 *         or the number is not from 0 to 150
 */
static int parseAge(String text)
~~~

`NumberFormatException` is a kind of `IllegalArgumentException`, so the checks accept it for text that is not a number. For a number outside 0 to 150, the message must contain the bad number.

~~~starter
static int parseAge(String text) {
    return Integer.parseInt(text);
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (IllegalArgumentException e) { return "throws IllegalArgumentException"; } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("parseAge(\"34\")", "returns 34", () -> attempt.apply(() -> parseAge("34")));
Check.check("parseAge(\"0\") and parseAge(\"150\")", "returns 0 / returns 150", () -> attempt.apply(() -> parseAge("0")) + " / " + attempt.apply(() -> parseAge("150")));
Check.check("parseAge(\"abc\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parseAge("abc")));
Check.check("parseAge(\"-3\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parseAge("-3")));
Check.check("parseAge(\"151\")", "throws IllegalArgumentException", () -> attempt.apply(() -> parseAge("151")));
Check.check("the message for \"151\" contains 151", true, () -> { try { parseAge("151"); return false; } catch (IllegalArgumentException e) { return e.getMessage() != null && e.getMessage().contains("151"); } });
~~~
~~~solution
static int parseAge(String text) {
    int age = Integer.parseInt(text);
    if (age < 0 || age > 150) {
        throw new IllegalArgumentException("age must be 0 to 150: " + age);
    }
    return age;
}
~~~
```

Now the caller. It uses `parseAge`, which is written for you, and it recovers from a bad age with a default.

```code
title: ageOr: catch and use a default
hint: `parseAge` can throw, so the call goes inside a `try` block.
hint: Catch `IllegalArgumentException`, and return `fallback` from the `catch` block.
hint: `try { return parseAge(text); } catch (IllegalArgumentException e) { return fallback; }`
Write `static int ageOr(String text, int fallback)`. It returns `parseAge(text)`, but when `parseAge` throws an `IllegalArgumentException`, it returns `fallback` instead. For example, `ageOr("34", 18)` is `34`, and `ageOr("abc", 18)` is `18`.

~~~starter
static int parseAge(String text) {
    int age = Integer.parseInt(text);
    if (age < 0 || age > 150) {
        throw new IllegalArgumentException("age must be 0 to 150: " + age);
    }
    return age;
}

static int ageOr(String text, int fallback) {
    return parseAge(text);
}
~~~
~~~check
Check.check("ageOr(\"34\", 18)", 34, () -> ageOr("34", 18));
Check.check("ageOr(\"abc\", 18)", 18, () -> ageOr("abc", 18));
Check.check("ageOr(\"200\", 18)", 18, () -> ageOr("200", 18));
Check.check("ageOr(\"-1\", 7)", 7, () -> ageOr("-1", 7));
~~~
~~~solution
static int parseAge(String text) {
    int age = Integer.parseInt(text);
    if (age < 0 || age > 150) {
        throw new IllegalArgumentException("age must be 0 to 150: " + age);
    }
    return age;
}

static int ageOr(String text, int fallback) {
    try {
        return parseAge(text);
    } catch (IllegalArgumentException e) {
        return fallback;
    }
}
~~~
```

## Recap

- Returning a special value like `-1` for failure is easy to ignore, and it fails when every value could be a real answer. An exception cannot be ignored by accident.
- `throw new IllegalArgumentException("message with the bad value")` stops the method and hands the failure to the caller.
- `try { ... } catch (Type e) { ... }` handles it. A `catch` matches the type and all its subclasses, and with several `catch` blocks the specific one goes first.
- An uncaught exception leaves each method on the way up and skips its remaining lines, until the nearest matching `catch`. If none matches, the program stops with a stack trace.
- `finally` runs on every way out of the `try`: normal finish, a `catch`, a `return`, or an exception still on its way up.
