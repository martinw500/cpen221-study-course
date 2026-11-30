# Frames, objects and stack traces

```video
450maTzSIvA | Java Stack and Heap - Java Memory Management · Guru99 · 2 min
```

By the end of this lesson you can draw the frames of a running program together with the objects they point to, read a stack trace to find which method holds the bug, and check a value in the method that first receives it, so a failure shows up close to its cause.

You have seen each piece before:

- `javac` turns your code into bytecode, and the **JVM** (Java Virtual Machine) runs it ([From source code to a running program](#/m0-basics-1)). The JVM keeps track of every call while the program runs.
- Every call gets a **frame** on the call stack ([A method that calls itself](#/m3-rec-1)).
- An uncaught exception leaves each method on its way up and ends with a stack trace ([throw, catch and finally](#/m1-exc-1)).
- A parameter holds an arrow to the caller's object, not a copy of it ([Changing an object vs. changing a variable](#/m2-mut-1)).

This lesson puts them into one picture and uses it to debug.

## Step 1: Frames and objects in one picture

A frame holds one call's parameters and local variables. While a method waits for a call it made, its frame stays on the stack, and any local it has not set yet is still empty.

```java
static int twice(int value) { return value * 2; }

static int twicePlusOne(int value) {
    int doubled = twice(value);
    return doubled + 1;
}

// in main:  int answer = twicePlusOne(20);
```

At the moment `twice(20)` is running:

```text
top     | twice           value = 20                  |
        | twicePlusOne    value = 20                  |
        |                 doubled = not assigned yet  |
bottom  | main            answer  = not assigned yet  |
```

Each frame has its **own** `value`. `doubled` gets its value only after `twice` returns `40`. (Module 4 runs several parts of a program at the same time, each called a **thread**, and each thread gets a stack of its own.)

Frames keep variables apart, but not objects. A local variable of an object type holds an arrow to an object. Two variables, in one frame or in two, can point at the same object:

```java
static void shout(StringBuilder builder) {
    StringBuilder alias = builder;
    alias.append("!");
}
```

```text
frame for shout                  object
| builder ---------+---------->  StringBuilder "Hi"
| alias   ---------+
```

`alias.append("!")` changes the caller's object, because there is only one. A new local variable is a new arrow, not a new object. To leave the caller's object alone, make a new one: `StringBuilder copy = new StringBuilder(builder);`.

```quiz
`main` runs `int total = boxArea(2);`.

~~~java
static int area(int w, int h) {
    int a = w * h;
    return a;
}

static int boxArea(int side) {
    int base = area(side, side);
    return base * 6;
}
~~~

Right when `area` starts, before its first line runs, which are true? Select all.

- [x] There are three frames: `area` on top, then `boxArea`, then `main`.
- [x] `total` in `main` has no value yet.
- [ ] `base` in `boxArea` already holds `4`. :: `base` is set only when `area` returns. Right now `boxArea` is still waiting on that call.
- [ ] `w` and `side` are the same variable, so changing `w` would change `side`. :: Each frame has its own variables. `w` got a copy of the number in `side`. An `int` is a plain value, not an arrow.
- [x] `w` and `h` both hold `2`.

> A call adds a frame and waits there until the call it made returns. So `main` waits on `boxArea`, which waits on `area`: three frames. `base` and `total` stay empty until the calls under them return. Each frame has its own copies of its parameters, so `w`, `h` and `side` are three different variables that happen to hold `2`.
```

```code
title: Double without touching the caller's array
hint: `int[] out = a;` makes a second arrow to the **same** array. Changing `out[i]` changes the caller's array.
hint: Make a new array of the same length: `int[] out = new int[a.length];`.
hint: In the loop, write `out[i] = a[i] * 2;` and return `out`.
`doubled(a)` should return a **new** array where each number is twice the one in `a`, and leave `a` as it was. The starter changes the caller's array by mistake. Fix it.

~~~starter
static int[] doubled(int[] a) {
    int[] out = a;
    for (int i = 0; i < a.length; i++) {
        out[i] = out[i] * 2;
    }
    return out;
}
~~~
~~~check
Check.check("doubled({1, 2, 3})", new int[]{2, 4, 6}, () -> doubled(new int[]{1, 2, 3}));
Check.check("the caller's array {1, 2, 3} is unchanged afterwards", new int[]{1, 2, 3}, () -> { int[] arr = {1, 2, 3}; doubled(arr); return arr; });
Check.check("doubled returns a different array from the one passed in", false, () -> { int[] arr = {5}; return doubled(arr) == arr; });
Check.check("doubled({})", new int[0], () -> doubled(new int[0]));
~~~
~~~solution
static int[] doubled(int[] a) {
    int[] out = new int[a.length];
    for (int i = 0; i < a.length; i++) {
        out[i] = a[i] * 2;
    }
    return out;
}
~~~
```

## Step 2: Read a stack trace as evidence

When nothing catches an exception, Java prints a **stack trace**: the exception, then the frames that were on the stack when it was thrown, newest first.

```java
public class Main {
    public static void main(String[] args) {
        printDouble("twenty");
    }

    static void printDouble(String text) {
        int value = parse(text);
        System.out.println(2 * value);
    }

    static int parse(String text) {
        return Integer.parseInt(text);
    }
}
```

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "twenty"
	at java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
	at java.base/java.lang.Integer.parseInt(Integer.java:565)
	at java.base/java.lang.Integer.parseInt(Integer.java:662)
	at Main.parse(Main.java:12)
	at Main.printDouble(Main.java:7)
	at Main.main(Main.java:3)
```

Read it in four moves:

1. **The first line** names the exception and its message: `"twenty"` is not a number.
2. **Skip the library frames** (`java.base/...`). They show how Java noticed, not what your code did.
3. **The first frame in your code** (`Main.parse`, line 12) is where the failure became visible.
4. **Read downward** to see who passed the bad value in: `printDouble` got `"twenty"` from `main`.

The line that crashed is not always the line with the bug. A method that only does its job can crash because its caller broke the method's `requires` clause. Then the bug is in the caller. Also, a method that already **returned** is not in the trace at all, even if it made the bad value.

```quiz
`greeting("")` crashes.

~~~java
// requires: names is not empty
static String first(List<String> names) {
    return names.get(0);
}

static List<String> namesIn(String line) {
    if (line.isBlank()) return List.of();
    return List.of(line.split(","));
}

static String greeting(String line) {
    return "Hello, " + first(namesIn(line));
}
~~~

~~~text
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 0 out of bounds for length 0
	at java.base/java.util.ImmutableCollections$ListN.get(ImmutableCollections.java:725)
	at Main.first(Main.java:6)
	at Main.greeting(Main.java:15)
	at Main.main(Main.java:19)
~~~

Which method should you fix?

- [ ] `first`, because it is the first frame in our code. :: That is where the crash became visible. But `first` requires a non-empty list, and it was given an empty one. It kept its side of the deal.
- [ ] `namesIn`, because it made the empty list. :: `namesIn` is not even in the trace: it had already returned. An empty list for a blank line is the right answer for it to give.
- [x] `greeting`, because it passed an empty list to `first`, which `first` does not allow.
- [ ] The library method `ListN.get`. :: Library frames show how Java noticed the problem. The fix belongs in code you control.

> Start at the first frame in your code, `first`, and check its spec: it requires a non-empty list. The message says the list had length 0, so the precondition was broken. Who broke it? The next frame down, `greeting`, is the caller that passed the list in. `greeting` should handle the empty case before it calls `first`.
```

```code
title: Fix the caller
hint: The crash is in `first`, but the empty list comes from a blank line. Only `greeting` knows that case can happen.
hint: Get the list first: `List<String> names = namesIn(line);`. Then check `names.isEmpty()` before calling `first`.
hint: `if (names.isEmpty()) return "Hello, nobody";` then `return "Hello, " + first(names);`
Change only `greeting`, so that a line with no names gives `"Hello, nobody"`. Leave `first` and `namesIn` as they are.

~~~starter
import java.util.*;

// requires: names is not empty
static String first(List<String> names) {
    return names.get(0);
}

static List<String> namesIn(String line) {
    if (line.isBlank()) return List.of();
    return List.of(line.split(","));
}

static String greeting(String line) {
    return "Hello, " + first(namesIn(line));
}
~~~
~~~check
import java.util.*;
Check.check("greeting(\"Ann,Bo\")", "Hello, Ann", () -> greeting("Ann,Bo"));
Check.check("greeting(\"\")", "Hello, nobody", () -> greeting(""));
Check.check("greeting(\"   \")", "Hello, nobody", () -> greeting("   "));
Check.check("first is unchanged: first(empty list) still throws", "throws", () -> { try { first(List.of()); return "returns"; } catch (RuntimeException e) { return "throws"; } });
~~~
~~~solution
import java.util.*;

// requires: names is not empty
static String first(List<String> names) {
    return names.get(0);
}

static List<String> namesIn(String line) {
    if (line.isBlank()) return List.of();
    return List.of(line.split(","));
}

static String greeting(String line) {
    List<String> names = namesIn(line);
    if (names.isEmpty()) return "Hello, nobody";
    return "Hello, " + first(names);
}
~~~
```

## Step 3: Fail near the cause

Some bad values don't crash at all. They just give a wrong answer that travels on:

```java
static double average(int[] scores) {
    int total = 0;
    for (int s : scores) total += s;
    return total / (double) scores.length;   // empty array: 0 / 0.0 is NaN, "not a number"
}
```

No exception, no trace. Someone sees `NaN` on a report much later and has no idea where it came from. The fix is to check the value **at the door**: in the public method that first receives it from a client, throw an `IllegalArgumentException` right away. Then the trace points straight at the place the bad value came in, and the private helpers behind the door can trust what they get.

```java
public static double safeAverage(int[] scores) {
    if (scores.length == 0) {
        throw new IllegalArgumentException("scores is empty");
    }
    ...
}
```

```quiz
Clients call only `report`. The spec says `scores` must not be empty.

~~~java
public static String report(int[] scores) {
    return "average " + mean(scores);
}

private static double mean(int[] scores) {
    return total(scores) / (double) scores.length;
}

private static int total(int[] scores) {
    int t = 0;
    for (int s : scores) t += s;
    return t;
}
~~~

Where is the best place for the check that throws on an empty array?

- [x] At the start of `report`.
- [ ] At the start of `total`. :: The total of no numbers is `0`, a fine answer. The trouble is the division in `mean`, and the value came in through `report`.
- [ ] At the start of `mean`. :: This works, but the bad value entered through `report`. Checking at the door catches it where it arrived, and every private helper can then assume it is fine.
- [ ] Nowhere: `NaN` is a fine answer for an empty array. :: `NaN` raises no error, so it travels on and shows up far from the cause. A clear exception at the door is much easier to debug.

> `report` is the door: it is the public method that first gets the array from a client. Checking there makes the failure happen next to its cause, with a message that says what was wrong. `mean` and `total` are private, so only your own code calls them, and it has already checked.
```

```code
title: Check at the door
hint: The check goes before the loop: `if (scores.length == 0)`.
hint: Throw with a message: `throw new IllegalArgumentException("scores is empty");`
hint: Leave the rest as it is. For a non-empty array the method already works.
`average` is public. Make it throw an `IllegalArgumentException` when `scores` is empty, instead of returning `NaN`.

~~~starter
public static double average(int[] scores) {
    int total = 0;
    for (int s : scores) total += s;
    return total / (double) scores.length;
}
~~~
~~~check
Check.check("average({2, 4})", 3.0, () -> average(new int[]{2, 4}));
Check.check("average({5})", 5.0, () -> average(new int[]{5}));
Check.check("average({}) throws", "IllegalArgumentException", () -> { try { return "returns " + average(new int[0]); } catch (Exception e) { return e.getClass().getSimpleName(); } });
~~~
~~~solution
public static double average(int[] scores) {
    if (scores.length == 0) {
        throw new IllegalArgumentException("scores is empty");
    }
    int total = 0;
    for (int s : scores) total += s;
    return total / (double) scores.length;
}
~~~
```

## Step 4: Three failures that sound alike

People say "stack overflow" for two different things, and a third failure is easy to mix up with them.

- **`StackOverflowError`**: too many frames, usually recursion that never reaches its base case. Java notices the stack is full and throws.
- **`ArrayIndexOutOfBoundsException`**: Java checks every array index. `data[8]` on an array of length 8 throws right away instead of touching memory past the end.
- **A native stack buffer overflow**: *native* code is compiled straight to the computer's machine code, as C and C++ are. These languages have no such check. Writing past the end of an array can quietly change whatever sits next to it in memory, even data that controls where the program jumps next. Attackers use this.

Java's checks turn a silent memory error into a named exception at the exact bad line. That is the "fail near the cause" idea again, built into the language.

```quiz
Which of these can ordinary Java code cause (no native code)? Select all.

- [x] A `StackOverflowError` from a recursive method that never stops.
- [x] An `ArrayIndexOutOfBoundsException` from `data[data.length]`.
- [ ] Writing past the end of an array, which silently changes a nearby variable. :: Java checks every index, so it throws at the bad index instead of writing there. This is what can happen in C.
- [ ] A deep recursion that writes over another method's frame. :: When the stack is full, Java stops with `StackOverflowError`. It never writes into other frames.

> Both Java failures are caught at the moment they happen and get a name and a trace. Silent memory corruption needs a language without bounds checks, such as C.
```

## Step 5: Put it together

```code
title: Reject a bad page size at the door
hint: Clients call `sheets`. Put the check at its start, before it calls `pages`.
hint: `perPage` must be at least 1: `if (perPage < 1) throw new IllegalArgumentException(...)`.
hint: Put the bad value in the message: `"perPage must be at least 1, got " + perPage`.
`sheets(words, perPage)` gives the number of paper sheets needed to print `words` words, `perPage` words per page, printed on both sides. Clients call only `sheets`.

Right now `perPage = 0` crashes deep inside `ceilDiv` with an `ArithmeticException`, and `perPage = -3` quietly returns a wrong number. Make `sheets` itself throw an `IllegalArgumentException` when `perPage < 1`, with a message that includes the bad value. The check looks at which method threw.

~~~starter
// requires: perPage >= 1
public static int sheets(int words, int perPage) {
    return ceilDiv(pages(words, perPage), 2);
}

private static int pages(int words, int perPage) {
    return ceilDiv(words, perPage);
}

// a / b rounded up, for a >= 0 and b > 0
private static int ceilDiv(int a, int b) {
    return (a + b - 1) / b;
}
~~~
~~~check
Check.check("sheets(10, 3)", 2, () -> sheets(10, 3));
Check.check("sheets(0, 5)", 0, () -> sheets(0, 5));
Check.check("sheets(1, 500)", 1, () -> sheets(1, 500));
Check.check("sheets(10, 0): what was thrown, and by which method", "IllegalArgumentException thrown in sheets", () -> { try { return "returned " + sheets(10, 0); } catch (Exception e) { return e.getClass().getSimpleName() + " thrown in " + e.getStackTrace()[0].getMethodName(); } });
Check.check("sheets(10, -3): what was thrown, and by which method", "IllegalArgumentException thrown in sheets", () -> { try { return "returned " + sheets(10, -3); } catch (Exception e) { return e.getClass().getSimpleName() + " thrown in " + e.getStackTrace()[0].getMethodName(); } });
Check.check("the message for sheets(10, -3) contains -3", true, () -> { try { sheets(10, -3); return "no exception"; } catch (Exception e) { return String.valueOf(e.getMessage()).contains("-3"); } });
~~~
~~~solution
// requires: perPage >= 1
public static int sheets(int words, int perPage) {
    if (perPage < 1) {
        throw new IllegalArgumentException("perPage must be at least 1, got " + perPage);
    }
    return ceilDiv(pages(words, perPage), 2);
}

private static int pages(int words, int perPage) {
    return ceilDiv(words, perPage);
}

// a / b rounded up, for a >= 0 and b > 0
private static int ceilDiv(int a, int b) {
    return (a + b - 1) / b;
}
~~~
```

## Recap

- Each call has a frame with its own variables. A local that holds an object holds an arrow, so two frames can reach the same object.
- In a stack trace, read the first line, skip library frames, start at the first frame in your code, then read down to see who passed the bad value.
- The line that crashed is not always the bug. If a method's `requires` was broken, fix the caller. A method that already returned is not in the trace.
- Check a client's value in the public method that first receives it, and throw `IllegalArgumentException` with a clear message.
- `StackOverflowError` and `ArrayIndexOutOfBoundsException` are Java noticing a problem at once. Silent memory corruption happens in languages without those checks.
