# Checked and unchecked exceptions

```video
bCPClyGsVhc | Checked vs unchecked exceptions · Coding with John · 10 min
OIozDnGYqIU | Custom exceptions · Coding with John · 14 min
```

By the end of this lesson you can tell checked exceptions from unchecked ones, make code compile when it calls a method that throws a checked exception, write your own exception class, choose which kind to use, and close a resource safely with try-with-resources.

## Step 1: Two kinds of exceptions

Every exception is an object whose class descends from `Throwable`. The family tree matters, because it decides how strictly the compiler treats an exception.

```text
Throwable
├── Error                       the Java system itself is in trouble (OutOfMemoryError). Do not catch these.
└── Exception
    ├── IOException             problems reading or writing files (for example FileNotFoundException)
    ├── (your own class that extends Exception)
    └── RuntimeException
        ├── NullPointerException
        ├── IndexOutOfBoundsException
        └── IllegalArgumentException
            └── NumberFormatException
```

The rule is short:

- **Unchecked** exceptions are `RuntimeException`, `Error`, and everything below them. The compiler does not check how you handle them.
- **Checked** exceptions are every other `Throwable`, in practice anything under `Exception` that is not under `RuntimeException`. The compiler forces every caller to deal with them (next step).

`IllegalArgumentException`, which you threw in the last lesson, is unchecked. That is why those methods needed no extra words.

A surprise to remember: `NumberFormatException` feels like an "expected input problem", but it sits under `IllegalArgumentException`, which sits under `RuntimeException`. So it is unchecked, and that is why `Integer.parseInt` compiles without a `try`.

```quiz
Which of these are checked exceptions? Select all.

- [x] `IOException`
- [x] `FileNotFoundException`
- [ ] `NullPointerException` :: It sits under `RuntimeException`, so it is unchecked.
- [ ] `NumberFormatException` :: It extends `IllegalArgumentException`, which extends `RuntimeException`. Unchecked.
- [ ] `StackOverflowError` :: An `Error`, so unchecked (and not something to catch).

> Checked means under `Exception` but not under `RuntimeException`. `FileNotFoundException` extends `IOException`, so it is checked too: a subclass of a checked exception is checked.
```

```code
title: Checked or unchecked?
hint: Test the exception with `instanceof`, as in Module 0. Two classes make a throwable unchecked.
hint: `t instanceof RuntimeException` and `t instanceof Error` are the two unchecked families. Everything else is checked.
hint: `if (t instanceof RuntimeException || t instanceof Error) { return "unchecked"; } return "checked";`
Write `static String kind(Throwable t)`. It returns `"unchecked"` if `t` is a `RuntimeException` or an `Error` (or a subclass of either), and `"checked"` otherwise.

~~~starter
static String kind(Throwable t) {
    return "checked";
}
~~~
~~~check
Check.check("kind(new java.io.IOException())", "checked", () -> kind(new java.io.IOException()));
Check.check("kind(new Exception())", "checked", () -> kind(new Exception()));
Check.check("kind(new IllegalStateException())", "unchecked", () -> kind(new IllegalStateException()));
Check.check("kind(new NumberFormatException())", "unchecked", () -> kind(new NumberFormatException()));
Check.check("kind(new StackOverflowError())", "unchecked", () -> kind(new StackOverflowError()));
Check.check("kind(new java.io.FileNotFoundException())", "checked", () -> kind(new java.io.FileNotFoundException()));
~~~
~~~solution
static String kind(Throwable t) {
    if (t instanceof RuntimeException || t instanceof Error) {
        return "unchecked";
    }
    return "checked";
}
~~~
```

## Step 2: Catch or declare

If a method might throw a checked exception, the compiler insists that every call to it is **caught or declared**. For example, the built-in `Files.readAllLines(p)` reads every line of the file at path `p` into a list. A file can be missing, so it can throw the checked `IOException`. Without catching or declaring, the code does not compile:

```java
static String firstLine(Path p) {
    return Files.readAllLines(p).get(0);
}
// error: unreported exception IOException; must be caught or declared to be thrown
```

You have two ways out.

**Declare it** with a `throws` clause after the parameter list. This says "my callers must deal with it":

```java
static String firstLine(Path p) throws IOException {
    return Files.readAllLines(p).get(0);
}
```

**Catch it** with `try` and `catch`, and deal with it right there:

```java
static String firstLineOrEmpty(Path p) {
    try {
        return Files.readAllLines(p).get(0);
    } catch (IOException e) {
        return "";
    }
}
```

Declaring spreads: now every caller of `firstLine` must also catch or declare. `throws` is part of a method's spec, and it is the only part of the spec that the compiler enforces. A method can list several, separated by commas: `throws IOException, BadTimeException`.

An unchecked exception has no such rule. You may still document it, but you do not put it in a `throws` clause.

```quiz
`readNote` can throw the checked `IOException`. Which of these compile? Select all.

~~~java
// A
static int size() {
    return readNote().length();
}

// B
static int size() throws IOException {
    return readNote().length();
}

// C
static int size() {
    try {
        return readNote().length();
    } catch (IOException e) {
        return 0;
    }
}

// D
static int size() throws IllegalArgumentException {
    return readNote().length();
}
~~~

- [ ] A :: `readNote()` can throw a checked exception, and `size` neither catches nor declares it.
- [x] B
- [x] C
- [ ] D :: Declaring `IllegalArgumentException` does not help. The compiler needs `IOException` to be caught or declared.

> The compiler checks the exact exception type: it must be caught, or declared by the method (or by a superclass, such as `throws Exception`). B passes the job to the caller. C handles it on the spot. A and D leave it unhandled.
```

```code
mode: class
title: Compile it two ways
hint: Press Check and read the error. It names the exception that is not handled.
hint: `sizeOf` can pass the problem on: add `throws IOException` after its parameter list. `sizeOrZero` must handle it itself with `try` and `catch`.
hint: `static int sizeOf(String name) throws IOException { ... }`, and in `sizeOrZero`: `try { return load(name).length(); } catch (IOException e) { return 0; }`
`Notes.load(name)` is written for you. It throws a checked `IOException` when `name` is empty (a stand-in for "file not found"). Neither method below compiles yet. Fix both of them, in different ways:

- `sizeOf(name)`: declare the exception, so its callers must handle it.
- `sizeOrZero(name)`: catch the exception and return `0`.

~~~starter
import java.io.IOException;

class Notes {
    static String load(String name) throws IOException {
        if (name.isEmpty()) {
            throw new IOException("no file name");
        }
        return "notes from " + name;
    }

    static int sizeOf(String name) {
        return load(name).length();
    }

    static int sizeOrZero(String name) {
        return load(name).length();
    }
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("sizeOf(\"a\")", "returns 12", () -> attempt.apply(() -> Notes.sizeOf("a")));
Check.check("sizeOf(\"\") passes the exception on", "throws IOException", () -> attempt.apply(() -> Notes.sizeOf("")));
Check.check("sizeOrZero(\"a\")", 12, () -> Notes.sizeOrZero("a"));
Check.check("sizeOrZero(\"\")", 0, () -> Notes.sizeOrZero(""));
~~~
~~~solution
import java.io.IOException;

class Notes {
    static String load(String name) throws IOException {
        if (name.isEmpty()) {
            throw new IOException("no file name");
        }
        return "notes from " + name;
    }

    static int sizeOf(String name) throws IOException {
        return load(name).length();
    }

    static int sizeOrZero(String name) {
        try {
            return load(name).length();
        } catch (IOException e) {
            return 0;
        }
    }
}
~~~
```

## Step 3: Your own exception class

The built-in exceptions do not cover everything. You can write your own as a normal class that **extends** an exception class. The parent you extend decides whether yours is checked:

```java
class BadTimeException extends Exception {          // checked
    BadTimeException(String message) {
        super(message);                              // hands the message to Exception
    }
}
```

`super(message)` passes the message up to the parent class, so `e.getMessage()` works. You throw it like any other, and now it is part of the method's `throws` clause:

```java
static int hours(String text) throws BadTimeException {
    if (!text.contains(":")) {
        throw new BadTimeException("no colon in time: " + text);
    }
    return Integer.parseInt(text.substring(0, text.indexOf(':')));
}
```

Change one word, `extends Exception` to `extends RuntimeException`, and the exception becomes unchecked. Then `hours` needs no `throws`, and callers need no `try`. The class itself looks the same. What changes is what the **compiler demands from every caller**.

```code
mode: class
title: A checked exception of your own
hint: The exception class needs two things: `extends Exception` after its name, and a constructor that passes the message up with `super(message)`.
hint: Then `withdraw` needs `throws OverdrawnException` after its parameter list, and an `if` that throws when `amount > balance`.
hint: `throw new OverdrawnException("cannot withdraw " + amount + " from " + balance);`
`OverdrawnException` is empty so far. Make it a **checked** exception with a constructor that takes a message. Then change `withdraw(balance, amount)` so that when `amount` is more than `balance`, it throws an `OverdrawnException` with the message `cannot withdraw ` followed by the amount, then ` from ` and the balance. Otherwise it returns the new balance. Declare the exception in `withdraw`.

~~~starter
class OverdrawnException {
}

class Wallet {
    static int withdraw(int balance, int amount) {
        return balance - amount;
    }
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName() + ": " + e.getMessage(); } };
Check.check("OverdrawnException is a checked exception", true, () -> Exception.class.isAssignableFrom(OverdrawnException.class) && !RuntimeException.class.isAssignableFrom(OverdrawnException.class));
Check.check("withdraw(10, 3)", "returns 7", () -> attempt.apply(() -> Wallet.withdraw(10, 3)));
Check.check("withdraw(5, 5)", "returns 0", () -> attempt.apply(() -> Wallet.withdraw(5, 5)));
Check.check("withdraw(5, 8)", "throws OverdrawnException: cannot withdraw 8 from 5", () -> attempt.apply(() -> Wallet.withdraw(5, 8)));
~~~
~~~solution
class OverdrawnException extends Exception {
    OverdrawnException(String message) {
        super(message);
    }
}

class Wallet {
    static int withdraw(int balance, int amount) throws OverdrawnException {
        if (amount > balance) {
            throw new OverdrawnException("cannot withdraw " + amount + " from " + balance);
        }
        return balance - amount;
    }
}
~~~
```

```quiz
`OverdrawnException` is rewritten as `class OverdrawnException extends RuntimeException`. Here is a caller that has no `try` and no `throws`:

~~~java
static int afterFee(int balance) {
    return Wallet.withdraw(balance, 2);
}
~~~

Which is true?

- [ ] It does not compile: the caller must catch or declare `OverdrawnException`. :: That was true when `OverdrawnException extends Exception`. Now the exception is unchecked, so the compiler no longer demands anything from the caller.
- [x] It compiles. If `balance` is less than 2, the exception still happens at run time, and it travels up the call stack.
- [ ] It compiles, and an exception can never happen because `withdraw` no longer throws. :: `withdraw` still throws it. Only the compiler's rule changed, not the behaviour.

> Checked or unchecked decides what the **compiler** forces on callers, not whether the exception can happen. An unchecked exception can still be thrown at run time. It is just not forced into the caller's code.
```

## Step 4: Which kind to use?

Java has two kinds because failures differ. The course rule of thumb:

- **Checked** for a failure the caller could reasonably expect and recover from, and cannot always prevent. A file might not exist. A line from the network might be malformed. The compiler makes every caller plan for it. The cost is that every caller on the way up must also catch or declare it.
- **Unchecked** for a bug: the caller broke a rule and should have prevented it. Passing `null`, or an index past the end. Nobody should write code to recover from "I passed a bad argument"; they should fix the call. This is also what you throw when a precondition is violated and the spec says so.

This is a design choice, not a law. Ask: can the caller know in advance that this will fail? If not, make it checked. If yes (they simply have to follow the rule), unchecked.

```quiz
Which of these failures suits a **checked** exception best?

- [ ] A method was called with `null`, although its spec says the argument is never `null`. :: A broken precondition is the caller's bug. Forcing every caller to catch it would clutter code that should simply be fixed.
- [x] The stop id the user typed is not in the timetable.
- [ ] A loop has a mistake, so `a[a.length]` reads past the end of an array. :: That is a bug in the code, not a failure anyone can plan for. It is a job for an unchecked exception, and for a fix.
- [ ] A method needs a non-negative number, its precondition says so, and a caller passes `-4`. :: The caller broke the precondition. That is a bug the caller could have prevented, so unchecked.

> Checked exceptions are for failures the caller can expect but not prevent: a missing stop, a file that is not there, a dropped connection. The program cannot know what a user will type. Unchecked ones are for bugs the caller could have prevented.
```

```code
mode: class
title: One checked, one unchecked
hint: Two different failures, two different kinds. Which one can the caller not know in advance, and which one is their bug?
hint: Write `class UnknownStopException extends Exception` with a message constructor. For `null`, throw the built-in unchecked `IllegalArgumentException`.
hint: `if (stop == null) { throw new IllegalArgumentException("stop is null"); }`, then `int i = STOPS.indexOf(stop); if (i < 0) { throw new UnknownStopException("unknown stop: " + stop); }`
`Timetable.minutesTo(stop)` should return how many minutes away a stop is: `5` times its position in the list `STOPS`, so `"UBC"` is `0` and `"Joyce"` is `5`. It has two failures to report:

- `stop` is `null`: this is the caller's bug. Throw an `IllegalArgumentException` with the message `stop is null`.
- `stop` is not in `STOPS`: the caller cannot know ahead of time. Throw an `UnknownStopException` with the message `unknown stop: ` followed by the stop. Write that class so it is **checked**, and declare it.

~~~starter
import java.util.List;

class UnknownStopException {
}

class Timetable {
    static final List<String> STOPS = List.of("UBC", "Joyce", "Broadway");

    static int minutesTo(String stop) {
        return 5 * STOPS.indexOf(stop);
    }
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName() + ": " + e.getMessage(); } };
Check.check("UnknownStopException is checked", true, () -> Exception.class.isAssignableFrom(UnknownStopException.class) && !RuntimeException.class.isAssignableFrom(UnknownStopException.class));
Check.check("minutesTo(\"Joyce\")", "returns 5", () -> attempt.apply(() -> Timetable.minutesTo("Joyce")));
Check.check("minutesTo(\"Mars\")", "throws UnknownStopException: unknown stop: Mars", () -> attempt.apply(() -> Timetable.minutesTo("Mars")));
Check.check("minutesTo(null)", "throws IllegalArgumentException: stop is null", () -> attempt.apply(() -> Timetable.minutesTo(null)));
~~~
~~~solution
import java.util.List;

class UnknownStopException extends Exception {
    UnknownStopException(String message) {
        super(message);
    }
}

class Timetable {
    static final List<String> STOPS = List.of("UBC", "Joyce", "Broadway");

    static int minutesTo(String stop) throws UnknownStopException {
        if (stop == null) {
            throw new IllegalArgumentException("stop is null");
        }
        int i = STOPS.indexOf(stop);
        if (i < 0) {
            throw new UnknownStopException("unknown stop: " + stop);
        }
        return 5 * i;
    }
}
~~~
```

## Step 5: try-with-resources

Some objects hold something that must be given back: an open file, a network connection. You **close** them when you are done. A reader of text lines is a `BufferedReader`. Its `readLine()` returns the next line, or `null` at the end of the input, and its `close()` releases the file.

Closing by hand is easy to get wrong, because an exception can skip the `close()` line. Java has a shorter and safer form, **try-with-resources**. Put the resource in round brackets after `try`, and Java closes it for you when the block ends, however it ends:

```java
static String firstLine(BufferedReader in) throws IOException {
    try (in) {                     // in.close() runs when this block ends: normally, by return, or by exception
        return in.readLine();
    }
}
```

You can also create the resource right in the brackets: `try (BufferedReader r = Files.newBufferedReader(path)) { ... }`. Anything that implements `AutoCloseable` (a promise to have a `close()` method) works. There is no `catch` here, so an `IOException` still goes to the caller. It is just closed first.

To read every line, loop until `readLine()` returns `null`. This line assigns and tests in one step:

```java
String line;
while ((line = in.readLine()) != null) {
    System.out.println(line);
}
```

```quiz
`Door` prints `close A` from its `close()`, and Java calls `close()` for the `try (...)` resource. What does this print, in order?

~~~java
class Door implements AutoCloseable {
    private final String name;
    Door(String name) { this.name = name; }
    @Override public void close() { System.out.println("close " + name); }
}

try (Door d = new Door("A")) {
    System.out.println("inside");
    throw new IllegalStateException();
} catch (IllegalStateException e) {
    System.out.println("caught");
} finally {
    System.out.println("finally");
}
~~~

- [ ] `inside`, `caught`, `close A`, `finally` :: The resource is closed as soon as the `try` block is left, before any `catch` block runs.
- [x] `inside`, `close A`, `caught`, `finally`
- [ ] `inside`, `caught`, `finally` :: `close()` is called for you in try-with-resources, even when the block throws.
- [ ] `inside`, `close A`, `finally`, `caught` :: `catch` comes before `finally`, as in the last lesson.

> The resource is closed first, as the `try` block is left. After that, the `catch` block runs, then `finally`. That is the whole point: the door closes however the block ends.
```

## Step 6: Put it together: sum the lines

Now use all of it: a checked exception, `throws`, and try-with-resources, in one method. The reader loop from Step 5 reads the lines.

```code
mode: class
title: Sum the lines, close the reader
hint: Wrap the whole body in `try (in) { ... }` so the reader closes even when you throw.
hint: Read with `while ((line = in.readLine()) != null)`. Inside, call `Integer.parseInt(line)` in a `try`, and catch `NumberFormatException` to throw your `BadLineException` instead.
hint: `catch (NumberFormatException e) { throw new BadLineException("bad line: " + line); }`
`BadLineException` is written for you, and it is checked. Write `static int sumLines(BufferedReader in) throws IOException, BadLineException`. It reads every line of `in`; each line should be a whole number. It returns their sum. If a line is not a whole number, it throws a `BadLineException` with the message `bad line: ` followed by that line. In every case, it closes `in`.

For example, the lines `1`, `2`, `3` give `6`, and the lines `1`, `x`, `3` throw `bad line: x`.

~~~starter
import java.io.*;

class BadLineException extends Exception {
    BadLineException(String message) {
        super(message);
    }
}

class Sums {
    static int sumLines(BufferedReader in) throws IOException, BadLineException {
        return 0;
    }
}
~~~
~~~check
import java.io.*;
boolean[] closed = {false};
java.util.function.Function<String, BufferedReader> reader = text -> new BufferedReader(new StringReader(text)) {
    @Override public void close() throws IOException { closed[0] = true; super.close(); }
};
java.util.function.Function<String, String> sum = text -> { try { return "returns " + Sums.sumLines(reader.apply(text)); } catch (Exception e) { return "throws " + e.getClass().getSimpleName() + ": " + e.getMessage(); } };
Check.check("sumLines of 1, 2, 3", "returns 6", () -> sum.apply("1\n2\n3"));
Check.check("the reader was closed", true, () -> closed[0]);
closed[0] = false;
Check.check("sumLines of an empty reader", "returns 0", () -> sum.apply(""));
closed[0] = false;
Check.check("sumLines of 1, x, 3", "throws BadLineException: bad line: x", () -> sum.apply("1\nx\n3"));
Check.check("the reader was closed even though it threw", true, () -> closed[0]);
~~~
~~~solution
import java.io.*;

class BadLineException extends Exception {
    BadLineException(String message) {
        super(message);
    }
}

class Sums {
    static int sumLines(BufferedReader in) throws IOException, BadLineException {
        try (in) {
            int total = 0;
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    total += Integer.parseInt(line);
                } catch (NumberFormatException e) {
                    throw new BadLineException("bad line: " + line);
                }
            }
            return total;
        }
    }
}
~~~
```

## Recap

- Unchecked exceptions are `RuntimeException`, `Error` and their subclasses. Every other exception is checked.
- For a checked exception, every call must be **caught or declared** with `throws`, or the code does not compile. Declaring passes the job to the caller.
- Your own exception is a class that `extends Exception` (checked) or `extends RuntimeException` (unchecked), with a constructor that passes the message to `super`.
- Use checked for failures a caller can expect and recover from but not prevent. Use unchecked for bugs, like a broken precondition.
- `try (resource) { ... }` closes the resource when the block ends, whether it returns, finishes or throws, and before any `catch` runs.
