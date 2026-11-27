# Which outputs are possible?

By the end of this lesson you can look at a small program with threads and list every output it might print.

## Step 1: One thread keeps its own order

When two threads run at once, the output can change from run to run. To reason about it, we use three rules. Rule 1 comes first.

**Rule 1: the statements of one thread happen in the order they are written.**

In this lesson we assume each `System.out.print` is one indivisible step. It prints all of its text and nothing else slips into the middle of it. We write each print as one letter.

```java
Thread t = new Thread(() -> { System.out.print("A"); System.out.print("B"); });
```

If `t` runs, `A` always comes out before `B`. Other threads may print between them, but `B` can never come before `A`.

So here is a test for any output: take one thread's letters, find them in the output, and check that they appear in the thread's order. Other letters may sit between them.

```quiz
A thread prints `P`, then `Q`, then `R`, in that order. Another thread prints `x`, once. Select every output that is **impossible**.

- [ ] `xPQR` :: Possible. The thread prints P, Q, R in order, and `x` came first.
- [x] `PxRQ` :: Impossible. R appears before Q, but the thread prints Q before R.
- [ ] `PQxR` :: Possible. P, Q, R still appear in order, with `x` in between Q and R.
- [x] `RQPx` :: Impossible. The thread's letters come out backwards.

> Rule 1 only cares about the order of one thread's own letters. Where `x` goes does not matter. `PxRQ` and `RQPx` both break the order P, Q, R.
```

```code
title: Does this output keep the order?
hint: Walk through `out` one character at a time. Keep a counter `j` for how many letters of `steps` you have already seen, in order.
hint: When the current character equals `steps.charAt(j)`, add 1 to `j`. Check `j < steps.length()` first.
hint: At the end, return `j == steps.length()`.
Write `static boolean isInOrder(String out, String steps)`. It returns `true` if the letters of `steps` appear in `out` in that order. Other letters may be between them.

For example, `isInOrder("AxB", "AB")` is `true` and `isInOrder("BA", "AB")` is `false`. Every letter is different.

~~~starter
static boolean isInOrder(String out, String steps) {
    return true;
}
~~~
~~~check
Check.check("isInOrder(\"AxB\", \"AB\")", true, () -> isInOrder("AxB", "AB"));
Check.check("isInOrder(\"BA\", \"AB\")", false, () -> isInOrder("BA", "AB"));
Check.check("isInOrder(\"PxRQ\", \"PQR\")", false, () -> isInOrder("PxRQ", "PQR"));
Check.check("isInOrder(\"xPQR\", \"PQR\")", true, () -> isInOrder("xPQR", "PQR"));
Check.check("isInOrder(\"AB\", \"ABC\")", false, () -> isInOrder("AB", "ABC"));
~~~
~~~solution
static boolean isInOrder(String out, String steps) {
    int j = 0;
    for (int i = 0; i < out.length(); i++) {
        if (j < steps.length() && out.charAt(i) == steps.charAt(j)) {
            j++;
        }
    }
    return j == steps.length();
}
~~~
```

## Step 2: Between threads, any mix is allowed

**Rule 2: steps of different threads can mix in any way, as long as each thread keeps its own order.**

A **merge** of two strings keeps every letter, and keeps the order of the letters that came from the same string. Other letters may sit between them.

`"AB"` and `"C"` have three merges:

```text
CAB    ACB    ABC
```

Each keeps `A` before `B`. `BAC` is not a merge: `B` comes before `A`, which breaks Rule 1.

To list the merges by hand, ask which string gives the next letter. Take the first letter of `"AB"`, or the first letter of `"C"`. Write that letter down, then do the same with whatever is left. That is the same recursive shape you used in the Recursion lesson. Here it is worked out for `"AB"` and `"C"`:

```text
A first:  "A" + every merge of "B" and "C"   ->  "A" + {BC, CB}  ->  ABC, ACB
C first:  "C" + every merge of "AB" and ""   ->  "C" + {AB}      ->  CAB
```

When one string is empty, the only merge is the other string. That is the base case.

```quiz
Thread 1 prints `A` then `B`. Thread 2 prints `C` then `D`. How many different outputs can the two threads produce together?

= 6
hint: Write them out. `ABCD` and `CDAB` are two. `ACBD` is another. Keep every string that has A before B and C before D.
hint: Sort them by first letter. List every one that starts with `A`, then every one that starts with `C`, and count both groups.

> The six are `ABCD`, `ACBD`, `ACDB`, `CABD`, `CADB` and `CDAB`. Each keeps A before B and C before D. The count grows fast: with more letters there are many more outputs.
```

```code
title: All the merges
hint: If `a` is empty, the only merge is `b`. If `b` is empty, it is `a`.
hint: Otherwise there are two cases. Put `a.charAt(0)` first, then merge `a.substring(1)` with `b`. Or put `b.charAt(0)` first, then merge `a` with `b.substring(1)`.
hint: Make a `TreeSet<String>` called `result`. One recursive call merges the rest of `a` (everything after its first letter) with all of `b`. For each string `rest` it returns, add `a`'s first letter in front: `a.charAt(0) + rest`. Do the same starting with `b`'s first letter. Return `result`.
Write `static Set<String> interleavings(String a, String b)`. It returns every merge of `a` and `b` that keeps the letters of `a` in order and the letters of `b` in order. Every letter is different.

For example, `interleavings("AB", "C")` is the set `{"ABC", "ACB", "CAB"}`.

The `import` line at the top gives you `Set` and `TreeSet`. Keep it.

~~~starter
import java.util.*;

static Set<String> interleavings(String a, String b) {
    return new TreeSet<>();
}
~~~
~~~check
import java.util.*;
Check.check("interleavings(\"AB\", \"C\")", new TreeSet<>(List.of("ABC", "ACB", "CAB")), () -> new TreeSet<>(interleavings("AB", "C")));
Check.check("interleavings(\"A\", \"B\")", new TreeSet<>(List.of("AB", "BA")), () -> new TreeSet<>(interleavings("A", "B")));
Check.check("interleavings(\"\", \"XY\")", new TreeSet<>(List.of("XY")), () -> new TreeSet<>(interleavings("", "XY")));
Check.check("interleavings(\"AB\", \"CD\")", new TreeSet<>(List.of("ABCD", "ACBD", "ACDB", "CABD", "CADB", "CDAB")), () -> new TreeSet<>(interleavings("AB", "CD")));
~~~
~~~solution
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}
~~~
```

## Step 3: join and run() fix the order

Rule 2 says anything goes. Three things take some of that freedom away.

**Rule 3: `start`, `join` and `run()` fix the order.**

- **`start()`:** the new thread cannot do anything before `t.start()` is called. Everything main printed before `start` comes before the thread's letters. What main prints after `start` can mix freely with the thread.
- **`join()`:** `t.join()` waits until `t` is finished. So all of `t`'s letters come before anything main prints after the join.
- **`run()`:** `t.run()` makes no new thread. The current thread does the job right there, so its letters are just ordinary steps of that thread, in order.

Example:

```java
Thread t = new Thread(() -> System.out.print("T"));
System.out.print("1");
t.start();
System.out.print("2");
t.join();
System.out.print("3");
```

`1` is before `start`, so it comes first. `3` is after `join`, so it comes last. `T` and `2` mix freely between them: `1T23` or `12T3`.

```quiz
What can this print?

~~~java
Thread t = new Thread(() -> System.out.print("T"));
System.out.print("1");
t.start();
t.join();
System.out.print("2");
~~~

- [x] Only `1T2`
- [ ] `T12` or `1T2` :: `1` is printed before `start()`, so `T` cannot come before it.
- [ ] `1T2` or `12T` :: `2` is after `join()`, and `join()` waits for `T`. So `T` is always before `2`.
- [ ] Any order of the three letters. :: `start` pins `1` before `T`, and `join` pins `T` before `2`. Nothing is left to mix.

> `1` comes before `start()`, and `2` comes after `join()`. `T` is squeezed between them, and nothing else can mix with it. The output is always `1T2`.
```

```quiz
Here is a program, with each letter printed by one `print` call:

~~~java
Thread p = new Thread(() -> { System.out.print("P"); System.out.print("Q"); });
Thread r = new Thread(() -> System.out.print("R"));
r.start();
p.run();
System.out.print("z");
r.join();
~~~

Select every output it could print.

- [x] `RPQz`
- [x] `PRQz`
- [x] `PQRz`
- [x] `PQzR`
- [ ] `PzQR` :: `p.run()` finishes before main prints `z`, and `Q` is part of that `run()`, so `Q` comes before `z`.
- [ ] `QPzR` :: `p.run()` prints `P` and then `Q`, on main, before anything else main does. `Q` cannot come first.

> `p.run()` is plain code on main, so `P`, then `Q`, then `z` stay in that order. `R` belongs to another thread that has already been started, so it can sit in any gap among those three letters: before `P`, between `P` and `Q`, between `Q` and `z`, or after `z` but before `join` returns. Those four outputs are `RPQz`, `PRQz`, `PQRz` and `PQzR`. Nothing is printed after `r.join()`, so here the join adds no limit.
```

Now a code step. A program with this shape prints `before` on main, starts a thread that prints `t`, prints `after` on main, joins, then prints `end`. The outputs are `before`, then any merge of `t` and `after`, then `end`.

`interleavings` from Step 2 is already in the editor. Do not rewrite it. Your method only glues the three parts together.

```code
title: Outputs of a start and join
hint: The output is three parts glued together: `before`, one merge, and `end`.
hint: The merges come from `interleavings(t, after)`. Loop over them.
hint: For each `m`, add `before + m + end` to the result set.
Write `static Set<String> withJoin(String before, String t, String after, String end)`. The program prints `before` on main, starts a thread that prints `t`, prints `after` on main, joins the thread, and prints `end` on main. Return the set of all outputs it might print.

For example, `withJoin("1", "T", "2", "3")` is `{"1T23", "12T3"}`.

~~~starter
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}

static Set<String> withJoin(String before, String t, String after, String end) {
    return new TreeSet<>();
}
~~~
~~~check
import java.util.*;
Check.check("withJoin(\"1\", \"T\", \"2\", \"3\")", new TreeSet<>(List.of("1T23", "12T3")), () -> new TreeSet<>(withJoin("1", "T", "2", "3")));
Check.check("withJoin(\"1\", \"T\", \"\", \"2\")", new TreeSet<>(List.of("1T2")), () -> new TreeSet<>(withJoin("1", "T", "", "2")));
Check.check("withJoin(\"\", \"AB\", \"x\", \"y\")", new TreeSet<>(List.of("ABxy", "AxBy", "xABy")), () -> new TreeSet<>(withJoin("", "AB", "x", "y")));
~~~
~~~solution
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}

static Set<String> withJoin(String before, String t, String after, String end) {
    Set<String> result = new TreeSet<>();
    for (String m : interleavings(t, after)) {
        result.add(before + m + end);
    }
    return result;
}
~~~
```

Now take the `join` away. Main prints `before`, starts the thread that prints `t`, and then prints `after`, with no join. Nothing makes the thread finish before main's last print, so `t` and `after` just mix.

```code
title: Outputs without a join
hint: Without a join, nothing comes after the mix. The output is `before` followed by one merge.
hint: Loop over `interleavings(t, after)`.
hint: For each merge `m`, add `before + m` to the result set.
Write `static Set<String> noJoin(String before, String t, String after)`. Main prints `before`, starts a thread that prints `t`, then prints `after`. Return every output it might print. `interleavings` is given to you.

For example, `noJoin("1", "T", "2")` is `{"1T2", "12T"}`.

~~~starter
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}

static Set<String> noJoin(String before, String t, String after) {
    return new TreeSet<>();
}
~~~
~~~check
import java.util.*;
Check.check("noJoin(\"1\", \"T\", \"2\")", new TreeSet<>(List.of("1T2", "12T")), () -> new TreeSet<>(noJoin("1", "T", "2")));
Check.check("noJoin(\"\", \"AB\", \"x\")", new TreeSet<>(List.of("ABx", "AxB", "xAB")), () -> new TreeSet<>(noJoin("", "AB", "x")));
~~~
~~~solution
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}

static Set<String> noJoin(String before, String t, String after) {
    Set<String> result = new TreeSet<>();
    for (String m : interleavings(t, after)) {
        result.add(before + m);
    }
    return result;
}
~~~
```

## Step 4: Put it together: three threads

You can now handle a main with more than two threads. Merging three sequences works in two rounds: merge the first two, then merge each result with the third.

```java
Thread ab = new Thread(() -> { System.out.print("A"); System.out.print("B"); });
Thread c  = new Thread(() -> System.out.print("C"));
ab.start();
c.start();
System.out.print("x");     // main
ab.join();
c.join();
System.out.print("y");
```

`ab`, `c` and main's `x` all run at once, so they mix freely, and `y` is last because both joins come before it.

```code
title: Every output of the main above
hint: First merge `"AB"` and `"C"`. Then merge each of those results with `"x"`.
hint: Use two loops: `for (String m : interleavings("AB", "C"))` and, inside it, `for (String n : interleavings(m, "x"))`.
hint: Add `n + "y"` to the result for each one. There should be 12 outputs.
Write `static Set<String> outputs()` that returns every output the main above could print. `interleavings` is given to you.

~~~starter
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}

static Set<String> outputs() {
    return new TreeSet<>();
}
~~~
~~~check
import java.util.*;
Set<String> expected = new TreeSet<>();
String letters = "ABCx";
for (int i = 0; i < 4; i++)
    for (int j = 0; j < 4; j++)
        for (int k = 0; k < 4; k++)
            for (int l = 0; l < 4; l++) {
                if (i == j || i == k || i == l || j == k || j == l || k == l) continue;
                String s = "" + letters.charAt(i) + letters.charAt(j) + letters.charAt(k) + letters.charAt(l);
                if (s.indexOf('A') < s.indexOf('B')) expected.add(s + "y");
            }
Check.check("number of outputs", 12, () -> outputs().size());
Check.check("the set of outputs", expected, () -> new TreeSet<>(outputs()));
~~~
~~~solution
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) {
        result.add(b);
        return result;
    }
    if (b.isEmpty()) {
        result.add(a);
        return result;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        result.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        result.add(b.charAt(0) + rest);
    }
    return result;
}

static Set<String> outputs() {
    Set<String> result = new TreeSet<>();
    for (String m : interleavings("AB", "C")) {
        for (String n : interleavings(m, "x")) {
            result.add(n + "y");
        }
    }
    return result;
}
~~~
```

```quiz
Select every output this program could print.

~~~java
Thread p = new Thread(() -> { System.out.print("P"); System.out.print("Q"); });
p.start();
System.out.print("1");
p.join();
System.out.print("2");
~~~

- [x] `1PQ2`
- [x] `P1Q2`
- [ ] `PQ21` :: `1` is printed before the join, and `2` after it, so `1` comes before `2`.
- [ ] `12PQ` :: `join` waits for `P` and `Q`, so both come before `2`.
- [x] `PQ12`

> `P` then `Q` is one thread's order. `1` can mix with them anywhere, since `p` has started and main has not joined yet. `2` comes after `join`, so it is last.

```

## Recap

- Rule 1: one thread's steps happen in the order written.
- Rule 2: steps of different threads can mix in any way that keeps each thread's own order.
- Rule 3: what main does before `start()` comes before the thread; what main does after `join()` comes after it; `run()` is just a step of the calling thread.
- To list all outputs, merge the threads' letters (`interleavings`), then put the fixed parts before and after.
