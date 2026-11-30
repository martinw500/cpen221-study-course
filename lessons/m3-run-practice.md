# Course practice: how a Java program runs

This page turns the five "Try the Model" problems at the end of the textbook chapter *How a Java Program Runs* into checks, then adds two new checks. The textbook asks each problem in its own words, quoted at the top of each section. The checks under the quotes are new, since the book's problems ask you to draw or explain, and a page can't mark that. Use this page after [Frames, objects and stack traces](#/m3-run-1).

## Based on the textbook: draw the stack

The textbook asks: "Draw the active frames immediately after `g(1)` begins ... Then show the order in which the frames complete."

```quiz
~~~java
static int f(int x) {
    return g(x + 1);
}

static int g(int y) {
    return 3 * y;
}

public static void main(String[] args) {
    System.out.println(f(0));
}
~~~

Right after `g(1)` begins, which methods have a frame on the stack? List them from the top down, separated by commas, like `a, b, c`.

= g, f, main
= g f main
hint: The method that is running right now is on top.
hint: `main` called `f(0)`, and `f` called `g(1)`. Each one is still waiting for the call it made.

> `main` waits on `f(0)`, and `f` waits on `g(1)`, so the stack is `g` on top, then `f`, then `main` (with `y = 1` in `g` and `x = 0` in `f`). They finish in the same order, top first: `g` returns `3`, then `f` returns that `3`, then `main` prints `3` and ends.
```

## Based on the textbook: find the alias

The textbook asks: "Explain why this method changes the caller's list even though `items` is a local variable ... Rewrite the method to return a new list without changing the input."

```java
static void addDefault(List<String> items) {
    List<String> working = items;
    working.add("default");
}
```

```quiz
Why does the caller's list get `"default"` added?

- [ ] Because `items` is a parameter, and Java passes parameters by reference. :: Java copies the value of every parameter. Here the value is an arrow to the list, so the copy points at the same list. The variable itself is still a copy: setting `items = new ArrayList<>()` would not change the caller's variable.
- [x] Because `items` and `working` hold arrows to the caller's list. `working = items` copies the arrow, not the list, so `add` changes the one list everyone shares.
- [ ] Because `working` is not declared `final`. :: `final` only stops the arrow from being moved. The list it points at can still change.
- [ ] Because the frame for `addDefault` stays on the stack after it returns. :: The frame is gone once the method returns. The list lives on, because the caller still points at it.

> Frames keep variables apart, but not the objects they point to. `working` is a new variable with the same arrow, so there is still only one list. To leave the input alone, make a new list.
```

```code
title: Return a new list instead
hint: `new ArrayList<>(items)` makes a new list holding the same strings.
hint: Add `"default"` to the new list, not to `items`.
hint: `List<String> out = new ArrayList<>(items); out.add("default"); return out;`
Write `static List<String> addDefault(List<String> items)`. It returns a new list with everything in `items` followed by `"default"`, and does not change `items`. It must also work when `items` cannot be changed, as with `List.of(...)`.

~~~starter
import java.util.*;

static List<String> addDefault(List<String> items) {
    List<String> working = items;
    working.add("default");
    return working;
}
~~~
~~~check
import java.util.*;
Check.check("addDefault([a, b])", List.of("a", "b", "default"), () -> addDefault(new ArrayList<>(List.of("a", "b"))));
Check.check("the caller's list [a, b] is unchanged afterwards", List.of("a", "b"), () -> { List<String> in = new ArrayList<>(List.of("a", "b")); addDefault(in); return in; });
Check.check("addDefault(List.of()), a list that cannot change", List.of("default"), () -> addDefault(List.of()));
~~~
~~~solution
import java.util.*;

static List<String> addDefault(List<String> items) {
    List<String> out = new ArrayList<>(items);
    out.add("default");
    return out;
}
~~~
```

## Based on the textbook: diagnose the recursion

The textbook asks: "State the intended base case, progress measure, and failure mode."

```java
static int sum(int[] values, int index) {
    if (index == values.length - 1) {
        return values[index];
    }
    return values[index] + sum(values, index);
}
```

```quiz
What happens when you call `sum(new int[]{4, 5, 6}, 0)`?

- [ ] It returns `15`. :: The recursive call passes `index` again, not `index + 1`, so it never moves toward the last position.
- [ ] It returns `4`. :: It never returns at all. Each call makes the same call again.
- [x] It throws `StackOverflowError`, because `index` never changes, so the base case is never reached.
- [ ] It throws `ArrayIndexOutOfBoundsException`. :: `index` stays at `0`, which is a fine index for this array. The calls pile up instead.

> The intended base case is "at the last element", and the progress measure should be "elements left after `index`", which should shrink by one each call. But `sum(values, index)` passes the same `index`, so the measure never shrinks and the frames pile up until the stack is full. There is a second bug, too: for an empty array, `values.length - 1` is `-1`, so the base case can never match.
```

```code
title: Fix sum
hint: The call must move forward: `sum(values, index + 1)`.
hint: For the empty array to work, use "no elements left" as the base case: `index == values.length`.
hint: `if (index == values.length) return 0;` then `return values[index] + sum(values, index + 1);`
Fix `sum(values, index)` so it returns the sum of `values[index]` through the end of the array. It must also give `0` for `sum(new int[0], 0)`.

~~~starter
static int sum(int[] values, int index) {
    if (index == values.length - 1) {
        return values[index];
    }
    return values[index] + sum(values, index);
}
~~~
~~~check
Check.check("sum({4, 5, 6}, 0)", 15, () -> sum(new int[]{4, 5, 6}, 0));
Check.check("sum({4, 5, 6}, 1)", 11, () -> sum(new int[]{4, 5, 6}, 1));
Check.check("sum({7}, 0)", 7, () -> sum(new int[]{7}, 0));
Check.check("sum({}, 0)", 0, () -> sum(new int[0], 0));
~~~
~~~solution
static int sum(int[] values, int index) {
    if (index == values.length) {
        return 0;
    }
    return values[index] + sum(values, index + 1);
}
~~~
```

## Based on the textbook: read a trace

The textbook asks: "Given a trace whose first application frame is `TransitFeed.parseTime`, but whose caller is `TransitFeed.loadTrip`, decide what evidence you would inspect before changing either method."

```quiz
Before changing either method, what should you look at? Select all.

- [x] The exception's type and message on the first line of the trace.
- [x] The value `parseTime` was given, and what its spec says it requires.
- [x] The line in `loadTrip` that calls `parseTime`, and where that argument came from.
- [ ] Nothing more: `parseTime` is the first frame in our code, so the bug must be there. :: That frame shows where the failure became visible. If `parseTime` was given a value its spec does not allow, the bug is in `loadTrip` or earlier.
- [ ] The library frames above `parseTime`, line by line, first. :: Library frames show how Java noticed the problem. Start at the first frame in your own code.

> First learn what failed (type and message). Then check `parseTime` against its spec: was the input allowed? If yes, the bug is in `parseTime`. If no, move down to `loadTrip` and find where the bad value came from. Then turn the failing input into a test before you change anything.
```

## Based on the textbook: compare failures

The textbook asks: "Explain the difference between: `StackOverflowError`; `ArrayIndexOutOfBoundsException`; a native stack buffer overflow."

```quiz
Which one can change memory that does not belong to the array, with no error at the moment it happens?

- [ ] `StackOverflowError` :: This is too many frames. Java sees that the stack is full and throws at once. Nothing is overwritten.
- [ ] `ArrayIndexOutOfBoundsException` :: This is Java's bounds check working. It throws at the bad index instead of writing there.
- [x] A native stack buffer overflow

> In a language without bounds checks, such as C, writing past the end of an array just writes into whatever is next to it, which can include data that controls where the program goes next. Java's two failures are the opposite: each one stops the program at the exact bad step, with a name and a trace.
```

## New: a trace from a recursive method

```quiz
~~~java
static long fact(int n) {
    if (n < 0) throw new IllegalArgumentException("n must not be negative: " + n);
    if (n == 0) return 1;
    return n * fact(n - 2);
}
~~~

Running it printed this trace:

~~~text
Exception in thread "main" java.lang.IllegalArgumentException: n must not be negative: -1
	at Main.fact(Main.java:3)
	at Main.fact(Main.java:5)
	at Main.fact(Main.java:5)
	at Main.fact(Main.java:5)
	at Main.main(Main.java:9)
~~~

What number did `main` pass to `fact`? Type it.

= 5
hint: There are four `fact` frames. The top one has `n = -1`, from the message.
hint: Each frame below has an `n` that is 2 bigger than the one above it, because each call passes `n - 2`.

> The four `fact` frames hold, from the top: `-1`, `1`, `3`, `5`. Each was called with `n - 2` by the one below it, and the bottom one was called by `main`, so `main` passed `5`. The bug: stepping by 2 from an odd number jumps over the base case `0`. The `n < 0` check made it fail with a clear message instead of a `StackOverflowError`.
```

```code
title: Fix fact
hint: The trace shows `n` going 5, 3, 1, -1. Which line makes it jump by 2?
hint: The factorial of `n` is `n` times the factorial of `n - 1`.
hint: `return n * fact(n - 1);`
`fact(n)` is meant to return the factorial of `n`: `fact(5)` is `5 * 4 * 3 * 2 * 1 = 120`, and `fact(0)` is `1`. Use the trace above to find the bug and fix it. Keep the check that throws for a negative `n`.

~~~starter
static long fact(int n) {
    if (n < 0) throw new IllegalArgumentException("n must not be negative: " + n);
    if (n == 0) return 1;
    return n * fact(n - 2);
}
~~~
~~~check
Check.check("fact(0)", 1L, () -> fact(0));
Check.check("fact(1)", 1L, () -> fact(1));
Check.check("fact(5)", 120L, () -> fact(5));
Check.check("fact(6)", 720L, () -> fact(6));
Check.check("fact(-1) still throws", "IllegalArgumentException", () -> { try { return "returns " + fact(-1); } catch (Exception e) { return e.getClass().getSimpleName(); } });
~~~
~~~solution
static long fact(int n) {
    if (n < 0) throw new IllegalArgumentException("n must not be negative: " + n);
    if (n == 0) return 1;
    return n * fact(n - 1);
}
~~~
```
