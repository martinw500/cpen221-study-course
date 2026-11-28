# Review: specs and exceptions

By the end of this lesson you can sort mistakes by when Java finds them, write a method to a Javadoc spec that has `@throws` lines, say where a thrown exception goes, and finish a whole class built from such a spec.

The steps are mixed on purpose. In real work nobody tells you which idea a problem needs. If something feels rusty, the hints and the explanations after each question repeat the key point.

## Step 1: Mistakes, and what a spec promises

Three things from Units 1 and 2:

- A mistake is found **before the program runs** (the compiler rejects it), **while it runs** (an exception), or **never** (the code runs and gives a wrong answer).
- A spec is a promise in two parts. The client meets the **requires** part (the precondition). The method then keeps its **effects** part (the postcondition).
- In Javadoc, `@return` and `@throws` lines are the effects. A `@throws` line promises both *when* an exception comes and *which kind*.

```quiz
Look at these lines. The program meant to compute the percentage `part / whole * 100` as a whole number.

~~~java
String name = "Ada";
int n = name.length;                 // line 1
int[] a = new int[3];
a[3] = 1;                            // line 2
int percent = 3 / 4 * 100;           // line 3: the author wanted 75
~~~

Which statements are true? Select all.

- [x] Line 1 is rejected before the program runs. :: It is true. `length` without brackets is not a field of `String`, so the compiler stops.
- [x] Line 2 fails while the program runs. :: It is true. The array has indexes 0, 1 and 2, and Java finds that out only when line 2 runs.
- [ ] Line 2 is rejected before the program runs, because 3 is clearly too big. :: Java does not follow the sizes of arrays while compiling. It only sees an `int` index into an `int[]`, which is fine, so the problem shows up while running.
- [x] Line 3 is never reported by Java. :: It is true. `3 / 4` is `0` in integer division, so `percent` is `0`. This is a legal calculation with the wrong meaning, so only a test or a careful reader finds it.

> Types catch the first kind of mistake (the wrong kind of value). Arrays and `null` give the second kind. A calculation that is legal but not what you meant is never caught by Java. That third group is why we write specs and tests.
```

```quiz
This method has the Javadoc spec below. The spec says nothing else about `null`.

~~~java
/**
 * @param name a user name
 * @return the name in upper case
 * @throws IllegalArgumentException if name is empty
 */
static String shout(String name)
~~~

For `shout("")`, which behaviours satisfy the spec? Select all.

- [x] It throws `new IllegalArgumentException("empty")`.
- [x] It throws `new NumberFormatException("empty")`. :: `NumberFormatException` is a subclass of `IllegalArgumentException`, so the thrown object is an `IllegalArgumentException`. The spec is kept.
- [ ] It throws `new IllegalStateException("empty")`. :: `IllegalStateException` is a different class. It is not an `IllegalArgumentException`, so a client that catches the promised type would miss it.
- [ ] It returns `""`, which is the upper case of the empty string. :: The spec says what must happen for an empty name: it throws. Returning a value is a different behaviour from the one promised.

> The `@throws` line fixes the exact condition (empty name) and the type of exception. A subclass of that type is fine, because it still is one. A different type, or a normal return, breaks the promise.
```

Now write one. The spec is the only thing you may rely on.

```code
title: Initials, with the failures in the spec
mode: method
hint: Check the failures first. `first` and `last` can each be `null` or empty, and both cases throw.
hint: `if (first == null || first.isEmpty() || last == null || last.isEmpty()) throw new IllegalArgumentException("name missing");` Put the `null` test before `isEmpty()` on each name.
hint: After the checks: `return "" + Character.toUpperCase(first.charAt(0)) + Character.toUpperCase(last.charAt(0));`
Write `static String initials(String first, String last)` to this spec:

~~~text
/**
 * @param first a person's first name
 * @param last a person's last name
 * @return the first letter of first, then the first letter of last, both in upper case
 * @throws IllegalArgumentException if first or last is null or empty
 */
~~~

For example, `initials("ada", "lovelace")` is `"AL"`.

~~~starter
static String initials(String first, String last) {
    return "";
}
~~~
~~~check
Check.check("initials(\"ada\", \"lovelace\")", "AL", () -> initials("ada", "lovelace"));
Check.check("initials(\"X\", \"y\")", "XY", () -> initials("X", "y"));
Check.check("initials(\"\", \"lovelace\")", "IllegalArgumentException", () -> {
    try { initials("", "lovelace"); return "no exception"; }
    catch (IllegalArgumentException e) { return "IllegalArgumentException"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("initials(\"ada\", null)", "IllegalArgumentException", () -> {
    try { initials("ada", null); return "no exception"; }
    catch (IllegalArgumentException e) { return "IllegalArgumentException"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("initials(null, \"x\")", "IllegalArgumentException", () -> {
    try { initials(null, "x"); return "no exception"; }
    catch (IllegalArgumentException e) { return "IllegalArgumentException"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
static String initials(String first, String last) {
    if (first == null || first.isEmpty() || last == null || last.isEmpty()) {
        throw new IllegalArgumentException("name missing");
    }
    return "" + Character.toUpperCase(first.charAt(0)) + Character.toUpperCase(last.charAt(0));
}
~~~
```

## Step 2: Where an exception goes

When a method throws, Java stops that method at once. The exception goes to the caller. If the caller has no matching `catch`, it goes on to the caller's caller, and so on. On the way out, every `finally` block runs. A `catch` matches only if the thrown object is that type or a subclass of it.

```java
try {
    work();                          // throws IllegalStateException
} catch (IllegalArgumentException e) {
    // does not match: IllegalStateException is not an IllegalArgumentException
} finally {
    System.out.println("cleanup");   // still runs, then the exception moves on
}
```

```quiz
Here are three methods. Call `a(2)`.

~~~java
static void c(int n) {
    System.out.println("c" + n);
    if (n > 1) throw new IllegalStateException("big");
}

static void b(int n) {
    try {
        System.out.println("b1");
        c(n);
        System.out.println("b2");
    } catch (IllegalArgumentException e) {
        System.out.println("b3");
    } finally {
        System.out.println("b4");
    }
}

static void a(int n) {
    try {
        b(n);
        System.out.println("a1");
    } catch (RuntimeException e) {
        System.out.println("a2");
    }
    System.out.println("a3");
}
~~~

Which labels are printed? Select all.

- [x] `b1`
- [x] `c2`
- [ ] `b2` :: `c(2)` throws before it returns, so the line after it in `b` never runs.
- [ ] `b3` :: `b` catches only `IllegalArgumentException`. The thrown `IllegalStateException` is a different class, so this `catch` is skipped.
- [x] `b4` :: Right: `finally` runs even though the exception is passing through.
- [ ] `a1` :: `b(n)` ends by throwing, so `a` leaves the `try` before it reaches this line.
- [x] `a2` :: Right: `RuntimeException` is a parent of `IllegalStateException`, so `a` catches it.
- [x] `a3` :: Right: the exception was caught, so `a` carries on after the `try`.

> The trace is `b1`, `c2`, then the throw. `b` has no matching `catch`, so only its `finally` runs (`b4`) and the exception moves up. `a1` is skipped because `b(n)` ended by throwing. `a` catches it, since `RuntimeException` is a parent of `IllegalStateException` (`a2`), and then carries on after the `try` with `a3`.
```

```code
title: Catch one kind, let the other through
mode: method
hint: Two different exceptions can come out of the helpers. The spec of `score` handles only one of them.
hint: Put `Integer.parseInt(text)` in a `try` that catches only `NumberFormatException`. Do not catch `RuntimeException` or `Exception`.
hint: `int n; try { n = Integer.parseInt(text); } catch (NumberFormatException e) { return "not a number"; } return "ok:" + validate(n);`
`validate` and `score` work on text that should hold a points total. `validate` is written for you: it returns its argument, or throws `IllegalStateException` if the number is above 100.

Write `static String score(String text)` to this spec:

~~~text
effects: if text is a whole number, returns "ok:" followed by validate of that number
         if text is not a whole number, returns "not a number"
throws:  IllegalStateException if the number is above 100 (it comes from validate; do not catch it)
~~~

For example, `score("40")` is `"ok:40"` and `score("many")` is `"not a number"`. `score("500")` must throw.

~~~starter
static int validate(int n) {
    if (n > 100) throw new IllegalStateException("too many points: " + n);
    return n;
}

static String score(String text) {
    return "not a number";
}
~~~
~~~check
Check.check("score(\"40\")", "ok:40", () -> score("40"));
Check.check("score(\"many\")", "not a number", () -> score("many"));
Check.check("score(\"100\")", "ok:100", () -> score("100"));
Check.check("score(\"500\") throws", "IllegalStateException", () -> {
    try { return score("500"); }
    catch (IllegalStateException e) { return "IllegalStateException"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
static int validate(int n) {
    if (n > 100) throw new IllegalStateException("too many points: " + n);
    return n;
}

static String score(String text) {
    int n;
    try {
        n = Integer.parseInt(text);
    } catch (NumberFormatException e) {
        return "not a number";
    }
    return "ok:" + validate(n);
}
~~~
```

## Step 3: Put it together: the Route class

The exercise below is a whole class built from Javadoc specs. Before you start, three questions about the spec. Read the constructor's `@throws` line in the file as you answer: it lists every case that must throw.

```quiz
A `Route` is made from text like `"Main>Oak>Elm"`. A route needs at least 2 stops, no stop name may be empty after spaces are removed, and two stops next to each other may not have the same name. Which of these must make the constructor throw `IllegalArgumentException`? Select all.

- [x] `"Main"` :: Only 1 stop, and a route needs at least 2.
- [x] `"Main>>Oak"` :: Between the two `>` there is an empty stop name.
- [x] `null`
- [x] `"Oak>Oak"` :: Two stops next to each other have the same name.
- [ ] `" Main > Oak "` :: The spaces at the ends of each name are removed, so this is the valid route `Main>Oak`.
- [ ] `"Main>Oak>Main"` :: A stop may repeat. The only banned repeat is two *neighbours* with the same name, and `Oak` sits between the two `Main`s.

> Read a `@throws` line as a checklist of separate cases and test each one. Here: `null`, an empty name, fewer than 2 stops, and equal neighbours. Anything the list does not mention is allowed.
```

```quiz
The spec of `distinctStops()` says it returns *a new set* holding each distinct stop once, and that changing the returned set must not change the route. Which implementations satisfy it? Select all. (`stops` is the route's private `List<String>`.)

- [x] `return new HashSet<>(stops);`
- [x] `return new TreeSet<>(stops);` :: Right. The spec does not promise an order, so a sorted set is fine. It is a new set.
- [x] `Set<String> s = new HashSet<>(); for (String x : stops) s.add(x); return s;`
- [ ] Build a `Set<String> distinct` once in the constructor and keep returning that same set. :: A client that calls `distinctStops().clear()` would change the set the route holds, so the route would change. The spec forbids that. Return a fresh set every time.

> "A new set" and "changing it must not change the route" are one promise: never hand out your own object. Build a copy on each call.
```

```quiz
On the route `"B>A>C>A>B"`, what does `hops("A", "B")` return? Remember: it counts the stops the bus moves from the **first** visit of `from` to the **first** visit of `to` that comes **after** it.

= 3
hint: Stops are numbered from 0. The first `A` is at index 1.
hint: The first `B` after index 1 is not index 0. Look to the right of the first `A`.
> The first `A` is at index 1. The first `B` after it is at index 4, so the bus moves 4 - 1 = 3 stops. The `B` at index 0 comes before the `A`, so it does not count.
```

This is the shape of the programming question on the quiz: one class, a precise spec on every method, quick tests to check yourself, and harder grading tests. Every `@throws` line is a promise the grader checks, so read them all before you start.

```exercise
title: A bus route with every failure in the spec
file: src/main/java/practice/specs/Route.java
smoke: practice.specs.RouteSmokeTest
grade: practice.specs.RouteGradeTest
solution: solutions/Route.java
```

## Recap

- Java finds a mistake before running (types), while running (exceptions), or never (a legal calculation with the wrong meaning).
- A spec's `@throws` line fixes both the condition and the exception type. A subclass of the promised type is fine; a different type or a normal return is not.
- An exception leaves each method that does not catch it, running `finally` blocks on the way. A `catch` matches only that type or its subclasses, so catch exactly what the spec says you handle and let the rest go.
- For a class with many `@throws` lines, list each case and check it on its own, and never hand out an object you keep inside.
