# Exceptions

Sometimes a method cannot do its job: the file is missing, the text is not a number, the index is past the end. This lesson is about how a method says "I failed" in a way the caller cannot miss, and how the caller deals with it.

**By the end of this lesson you can:**

- explain why returning `-1` or `null` for "failed" causes silent bugs
- throw, catch and pass on exceptions, and predict exactly which lines run
- tell checked from unchecked exceptions, and choose the right one
- write an exception into a method's spec, and catch it in the right place
- close files safely with try-with-resources

```video
bCPClyGsVhc | Checked vs unchecked exceptions · Coding with John · 10 min
OIozDnGYqIU | Custom exceptions · Coding with John · 14 min
```

## 1. Why not just return -1?

A bus app reads lines like `"12"` (minutes until the next bus) and adds them up. Here is the parser:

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

And a client:

```java
int total = 0;
for (String line : lines) {
    total += parseMinutes(line);
}
```

The feed sends `"12"`, `"soon"`, `"7"`. The total is `18`. Nothing crashed, nothing printed, and the answer is wrong. The client forgot to check for `-1`, and Java had no way to remind it.

An **exception** fixes this. Instead of returning a fake number, the method stops and hands back an error object. That error does not travel through the normal `return` path, so it can never be added to a total by mistake. The caller either handles it, or it keeps travelling up until something does (or the program stops and shows you exactly where it went wrong).

## 2. throw, try, catch, finally

An exception is just an object. You create it with `new`, like any object, and **throw** it:

```java
static int parseMinutes(String text) {
    if (text == null) {
        throw new IllegalArgumentException("text is null");
    }
    return Integer.parseInt(text);   // this one throws NumberFormatException by itself on "soon"
}
```

`throw` stops the method right there. Java skips the rest of the method and walks back up the chain of callers (the **call stack**), one caller at a time, looking for a `catch` that matches. If none matches, the program crashes and prints the **stack trace**: the list of methods it walked through, which tells you exactly where the problem started.

To handle an exception, put the risky code in a `try` block and say what to do in a `catch` block:

```java
try {
    // code that might throw
} catch (NumberFormatException e) {
    // runs only if a NumberFormatException was thrown in the try
} finally {
    // runs no matter how the try was left: normally, by exception, or by return
}
```

Rules worth knowing:

- Once something throws, the rest of the `try` block is skipped.
- Catch blocks are tried top to bottom. Put the specific one first. `catch (Exception e)` before `catch (IOException e)` does not compile, because the second can never run.
- `try { } finally { }` with no catch is legal.
- `finally` is for cleanup: closing a file, releasing a lock.

```quiz
This is a lecture class activity. Which of these compile? Select all.

~~~java
// A
try { work(); } finally { cleanup(); }

// B
try { work(); }
catch (Exception e) { }
catch (ArithmeticException a) { }
~~~
- [x] A
- [ ] B
> A is legal: a `try` needs a `catch` or a `finally`, not both. B does not compile. `ArithmeticException` is a kind of `Exception`, so the first catch already grabs every `ArithmeticException`, and the second block can never run. Java rejects unreachable catch blocks. Always put the most specific exception first.
```

```quiz
What does `f("x")` print?

~~~java
static int f(String s) {
    try {
        System.out.print("A");
        int n = Integer.parseInt(s);
        System.out.print("B");
        return n;
    } catch (NumberFormatException e) {
        System.out.print("C");
        return -1;
    } finally {
        System.out.print("D");
    }
}
~~~
= ACD
> `A` prints, then `parseInt("x")` throws, so `B` and the first `return` are skipped. The catch prints `C` and decides to return `-1`, but `finally` runs before the method actually returns, so `D` prints last. `f("5")` prints `ABD`: `finally` runs even after a normal `return`. If you left out `D`, you thought `return` skips `finally`. It never does.
```

## 3. Checked and unchecked

Every exception is an object whose class extends `Throwable`. The family tree decides how the compiler treats it.

```text
Throwable
├── Error                      unchecked. The JVM is in trouble (OutOfMemoryError). Do not catch.
└── Exception                  checked
    ├── IOException            checked
    │   └── FileNotFoundException
    ├── (your class extends Exception)   checked
    └── RuntimeException       unchecked
        ├── NullPointerException
        ├── IndexOutOfBoundsException
        └── IllegalArgumentException
            └── NumberFormatException
```

**Checked** means the compiler forces every caller to deal with it. Either catch it, or declare it with `throws` and pass it on:

```java
static String firstLine(Path p) {
    return Files.readAllLines(p).get(0);
}
// error: unreported exception IOException; must be caught or declared to be thrown

static String firstLine(Path p) throws IOException {   // declare: my caller deals with it
    return Files.readAllLines(p).get(0);
}
```

**From the lecture.** This method does not compile. Why, and what is the smallest fix?

```java
public static void cat(File file) {
    RandomAccessFile input = null;
    String line = null;
    try {
        input = new RandomAccessFile(file, "r");
        while ((line = input.readLine()) != null) {
            System.out.println(line);
        }
        return;
    } finally {
        if (input != null) {
            input.close();
        }
    }
}
```

`new RandomAccessFile(...)`, `readLine()` and `close()` can all throw `IOException`, which is checked, and nothing catches it (`finally` is not a catch). Smallest fix: declare it, `public static void cat(File file) throws IOException`.

Declaring spreads: now every caller of `firstLine` must catch or declare too. `throws` is part of the method's spec, and it is the only part of the spec the compiler enforces.

**Unchecked** (`RuntimeException`, `Error` and their subclasses) has no such rule. You may still catch it. You should still document it with `@throws`, but do not put it in a `throws` clause.

When to use which:

- **Checked**: an expected failure the client cannot prevent. The file might not exist. A line from the network might be malformed. The client must plan for it.
- **Unchecked**: a bug the client could have avoided. Passing `null`. An index past the end. Breaking a documented rule.

This is a design choice, not a law. Pick based on what the client can actually do about the failure.

```quiz
Which of these are checked exceptions? Select all.
- [x] `IOException`
- [x] `FileNotFoundException`
- [ ] `NullPointerException`
- [ ] `NumberFormatException`
- [x] `class LateBusException extends Exception`
- [ ] `class LateBusException extends RuntimeException`
> Checked means: under `Exception` but not under `RuntimeException`. `FileNotFoundException` extends `IOException`, so it is checked too. `NumberFormatException` surprises people: it feels like an expected input problem, but it extends `IllegalArgumentException`, which extends `RuntimeException`, so it is unchecked. That is why `Integer.parseInt` compiles without a try. Your own class is checked or unchecked depending only on what it extends.
```

```quiz
Which of these compile? Select all.

~~~java
// A
static List<String> load(Path p) {
    return Files.readAllLines(p);           // throws IOException
}

// B
static List<String> load(Path p) throws IOException {
    return Files.readAllLines(p);
}

// C
static void check(int n) {
    if (n < 0) throw new IllegalArgumentException("n < 0: " + n);
}

// D
static void read(Path p) {
    try {
        Files.readAllLines(p);
    } catch (Exception e) {
        System.out.println("failed");
    } catch (IOException e) {
        System.out.println("io failed");
    }
}
~~~
- [ ] A
- [x] B
- [x] C
- [ ] D
> A calls a method that throws a checked `IOException` and neither catches nor declares it. B declares it, which passes the job to the caller. C throws an unchecked exception, and those need no declaration. D fails with "exception IOException has already been caught": `catch (Exception e)` already matches every `IOException`, so the second block could never run. Swap the two blocks and D compiles.
```

## 4. The exception is part of the spec

Compare two specs for the same method:

```java
// Spec 1
// requires: 1 <= month <= 12
// effects:  returns the number of days in that month (February is 28)
int daysIn(int month)

// Spec 2
// effects:  returns the number of days in that month (February is 28)
// throws:   IllegalArgumentException if month is not in 1..12
int daysIn(int month)
```

Under Spec 1, `daysIn(13)` is the client's bug. The method may return 30, return garbage, or throw. Nothing is promised, so a test must not call it.

Under Spec 2, `daysIn(13)` is a legal call with a promised result: the exception. The error moved from the precondition into the postcondition. A test may and should check it with `assertThrows`.

One implementation that checks the range and throws satisfies both specs. One that skips the check satisfies only Spec 1.

```quiz
Same two specs for `daysIn`. Which statements are true? Select all.
- [x] Under Spec 1, `daysIn(13)` may return anything, loop forever, or throw.
- [ ] Under Spec 1, the implementer must check `month` and throw on 13.
- [ ] Under Spec 1, a good test calls `daysIn(13)` and asserts that it throws.
- [x] Under Spec 2, a good test calls `daysIn(13)` and asserts that it throws.
- [x] An implementation that throws `IllegalArgumentException` for 13 satisfies both specs.
> Spec 1 promises nothing for 13, so any behaviour is allowed and there is nothing to assert. The implementer is not obliged to check. It may check anyway, and then it happens to satisfy Spec 2 as well. Spec 2 promises the exception, so testing it is testing a real promise.
```

## 5. Throw, or return a special value?

Returning a special value like `-1` is fine when two things hold: the value can never be a real answer, and the spec says what it means. `String.indexOf` returning `-1` is the standard example.

It goes wrong when:

- the client forgets to check, and the special value flows into arithmetic (the bus total above);
- the special value can be a real answer. A parser for temperatures cannot use `-1` for "bad input";
- `null` is the special value, and the client calls a method on it later, far from the cause.

An exception cannot be added to a total by mistake. A checked one cannot even be ignored without the compiler noticing.

```quiz
`parseOffset("UTC-1")` returns `-1`, the time zone offset in hours. `parseOffset("garbage")` also returns `-1`. Which change lets a client tell the two apart, and also cannot be ignored by accident?
- [ ] Return `0` for garbage.
- [ ] Return `-99` for garbage, and document it.
- [ ] Print "bad offset" and return `-1`.
- [x] Throw a documented `BadOffsetException` for garbage.
> `0` is a real offset (UTC), so that is the same problem again. `-99` can be told apart, but a client that forgets the check adds `-99` to a time and keeps going. Printing does not tell the calling code anything, and ties a reusable method to a console. Only the exception forces a separate path that the client must handle or pass on.
```

## 6. Catch only where you can do something

A `catch` should do a real job: recover, translate, or report at the right level. An empty `catch` hides a failure and keeps going as if nothing happened. That is worse than crashing.

**Translate and chain.** Turn a low-level exception into one that matches your method's spec, and pass the original along as the **cause** so nothing is lost:

```java
/**
 * Converts a score like "17/20" to a whole percent.
 * @throws BadScoreException if text is not two ints separated by one '/',
 *         or the second one is not positive. When a side is not an int,
 *         the cause is the NumberFormatException.
 */
static int percent(String text) throws BadScoreException {
    String[] parts = text.split("/", -1);         // -1 keeps an empty last part
    if (parts.length != 2) {
        throw new BadScoreException("expected a/b: " + text);
    }
    int got, outOf;
    try {
        got = Integer.parseInt(parts[0]);
        outOf = Integer.parseInt(parts[1]);
    } catch (NumberFormatException e) {
        throw new BadScoreException("not a number: " + text, e);   // e is the cause
    }
    if (outOf <= 0) {
        throw new BadScoreException("out of must be positive: " + text);
    }
    return got * 100 / outOf;
}
```

`BadScoreException extends Exception`, so it is checked and callers must handle it. The message says what went wrong and includes the input, so whoever reads the stack trace can see the exact bad value.

**Recover.** If the spec says to skip bad lines, the catch goes inside the loop, so one bad line skips one line:

```java
for (String line : lines) {
    try {
        total += percent(line);
    } catch (BadScoreException e) {
        skipped++;     // recover: the spec says skip it
    }
}
```

```quiz
The spec says: "returns the total of the valid times in `lines`. Lines that are not valid times are skipped." What is wrong with this code?

~~~java
int total = 0;
try {
    for (String line : lines) {
        total += toMinutes(line);   // throws BadTimeException
    }
} catch (BadTimeException e) {
    // skip it
}
return total;
~~~
- [ ] Nothing. The bad line is skipped.
- [x] The first bad line ends the whole loop, so later good lines are never added.
- [ ] It does not compile, because `BadTimeException` is checked and must be declared.
- [ ] It should catch `Exception` instead, so that every failure is skipped.
> The exception jumps out of the `try`, and the `for` loop is inside the `try`, so the loop is over. Move the `try` inside the loop. It does compile: catching a checked exception is one of the two legal ways to handle it. Catching `Exception` would also swallow a `NullPointerException` from a real bug, which the spec never asked you to skip.
```

## 7. try-with-resources

A file, a network connection or a reader must be closed, even when something throws halfway. Doing it by hand needs a `finally`. Java has a shorter form that closes for you:

```java
try (BufferedReader in = Files.newBufferedReader(path)) {
    return in.readLine();
}   // in.close() runs here, whether the block returned or threw
```

Anything that implements `AutoCloseable` works. If the reader was given to you as a parameter, you can write `try (in) { ... }`. There is no `catch` here, so an `IOException` still goes to the caller. It is just closed first.

## Recap

- An exception is an object you `throw`. It skips the rest of the method and travels up the callers until a matching `catch` handles it.
- `finally` always runs, even after a `return`.
- **Checked** (extends `Exception` but not `RuntimeException`): callers must catch it or declare `throws`. Use it for failures the client cannot prevent.
- **Unchecked** (extends `RuntimeException`): no declaration needed. Use it for client bugs like `null` or a bad index.
- A precondition says "do not call it this way". A `throws` clause says "if you call it this way, you get this exception". Only the second can be tested.
- Catch only where you can do something useful. Put the `try` inside the loop if one bad item should only skip that item.
- `try (Resource r = ...) { }` closes `r` for you.

## Your turn

Three methods about times like `"9:05"`. Each spec says exactly which exception to throw and when. Work in this order:

1. `toMinutes`: follow the `percent` example above. Note that `null` gets a different exception from bad text. Read the `@throws` lines carefully.
2. `earliest`: it calls `toMinutes`, so the compiler will make you handle `BadTimeException`. Think about where the `try` goes.
3. `countValidLines`: it must close the reader even when reading fails.

```exercise
title: Times, with every failure in the spec
file: src/main/java/practice/specs/Times.java
smoke: practice.specs.TimesSmokeTest
grade: practice.specs.TimesGradeTest
solution: solutions/Times.java
```
