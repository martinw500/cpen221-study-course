# Spec conventions: null, mutation and what to leave out

By the end of this lesson you can apply the course's two default rules (no `null`, no changing inputs) and write specs that say what a method does without saying how.

## Step 1: No null unless the spec says so

If every spec had to say "and `s` is not `null`" a hundred times, specs would be full of noise. So the course uses a **convention**, a rule everyone follows unless a spec says otherwise:

> **Null convention.** A parameter may not be `null`, and a method does not return `null`, unless its spec says so.

A **parameter that may not be `null`** is a precondition you did not have to write. If a client passes `null` anyway, the client broke the contract, and the method may do anything, including throw `NullPointerException`.

```java
// requires: s is not null              <- implied, so usually left out
// effects:  returns the number of characters in s
static int length(String s)
```

When `null` is allowed or returned, the spec must say so, and the method must handle it:

```java
// s may be null
// effects: returns the number of characters in s, or 0 if s is null
static int lengthOrZero(String s) {
    if (s == null) return 0;
    return s.length();
}
```

The same goes for results. If a method has nothing to give back, the spec should say what it returns instead, such as an empty string or an empty list. A `null` that nobody warned you about is the cause of many `NullPointerException`s.

```quiz
Spec: `effects: returns the first word of sentence`. A client calls it with `null` and gets a `NullPointerException`. Whose bug is it?

- [x] The client's. The spec does not say `null` is allowed, so by the convention it is not.
- [ ] The implementer's. Every method must check its arguments for `null` first. :: The convention puts that on the client. A method may check, but it does not have to.
- [ ] Nobody's. A `NullPointerException` is always a Java bug. :: Java is working as designed. It reported that the program followed a `null` reference.

> With no mention of `null`, the precondition "not `null`" is implied. A client who breaks it gets no promise.
```

```code
title: A spec that allows null
hint: Test for `null` before you call any method on the string.
hint: `if (s == null) return 0;` goes at the top.
hint: Then `return s.length();`.
Write `static int lengthOrZero(String s)`. Its spec says `s` may be `null`. It returns the number of characters in `s`, or `0` if `s` is `null`.

~~~starter
static int lengthOrZero(String s) {
    return s.length();
}
~~~
~~~check
Check.check("lengthOrZero(\"hello\")", 5, () -> lengthOrZero("hello"));
Check.check("lengthOrZero(\"\")", 0, () -> lengthOrZero(""));
Check.check("lengthOrZero(null)", 0, () -> lengthOrZero(null));
~~~
~~~solution
static int lengthOrZero(String s) {
    if (s == null) return 0;
    return s.length();
}
~~~
```

```code
title: Do not return null
hint: Run the checks. When no name is long enough, the method gives `null`, which the spec does not allow.
hint: After the loop, return an empty string instead of `null`.
hint: `return "";`
Here is the spec. The method breaks it by returning `null`. Fix it.

~~~text
requires: names is not null
effects:  returns the first element of names whose length is greater than n,
          or "" if there is none
~~~

~~~starter
import java.util.*;

static String firstLonger(List<String> names, int n) {
    for (String s : names) {
        if (s.length() > n) return s;
    }
    return null;
}
~~~
~~~check
import java.util.*;
Check.check("firstLonger([a, bbb], 2)", "bbb", () -> firstLonger(List.of("a", "bbb"), 2));
Check.check("firstLonger([a], 2) is the empty string", "", () -> firstLonger(List.of("a"), 2));
Check.check("firstLonger([], 0) is the empty string", "", () -> firstLonger(List.of(), 0));
~~~
~~~solution
import java.util.*;

static String firstLonger(List<String> names, int n) {
    for (String s : names) {
        if (s.length() > n) return s;
    }
    return "";
}
~~~
```

## Step 2: No changing inputs unless the spec says so

The second convention is about mutation. In Module 0 you saw that a method gets a copy of the **arrow** to an object, so changes made through it show up for the caller.

> **Mutation convention.** A method does not change its arguments unless its spec says so, in `modifies` (or `effects`).

That is the same as the lesson before: no `modifies` line means nothing is changed. A client who passes in an array expects it to be unchanged afterward.

Compare two methods that both double every element:

```java
// effects: returns a new array with each element of a doubled; a is unchanged
static int[] doubled(int[] a) {
    int[] result = new int[a.length];
    for (int i = 0; i < a.length; i++) result[i] = a[i] * 2;
    return result;
}

// modifies: a
// effects:  doubles every element of a
static void doubleInPlace(int[] a) {
    for (int i = 0; i < a.length; i++) a[i] = a[i] * 2;
}
```

Both are fine. They are two different contracts. A client must know which one they have, which is what the spec is for. Returning a new object is the safer default.

```quiz
Spec: `effects: returns a list of the even numbers in xs`, no `modifies` line. This implementation removes the odd numbers from `xs` itself and returns `xs`. What is wrong?

- [ ] Nothing. It returns the right numbers. :: The returned list is right, but the caller's list has lost its odd numbers. The client never agreed to that.
- [x] It changes `xs`, which the spec does not allow, so the client's list is damaged.
- [ ] It returns the same list it was given, which is not allowed in Java. :: Returning the same object is legal Java. The problem is what happened to that object on the way.

> With no `modifies` line, the method may not change `xs`. Returning the right values is not enough: the client's own list lost items.
```

```code
title: Return a new array
hint: Run the checks. The original array was changed, and the spec does not allow that.
hint: Make a new array with `new int[a.length]`, fill it, and return it.
hint: `result[i] = a[i] * 2;` for each `i`, then `return result;`.
Fix `doubled` so that it satisfies its spec: it returns a new array with each element doubled, and `a` is not changed.

~~~starter
static int[] doubled(int[] a) {
    for (int i = 0; i < a.length; i++) a[i] = a[i] * 2;
    return a;
}
~~~
~~~check
int[] orig = {1, 2, 3};
Check.check("doubled({1,2,3})", new int[]{2, 4, 6}, () -> doubled(orig));
Check.check("orig is unchanged", new int[]{1, 2, 3}, () -> orig);
Check.check("doubled({})", new int[]{}, () -> doubled(new int[]{}));
~~~
~~~solution
static int[] doubled(int[] a) {
    int[] result = new int[a.length];
    for (int i = 0; i < a.length; i++) result[i] = a[i] * 2;
    return result;
}
~~~
```

```code
title: When mutation is the point
hint: This time the spec says `modifies: a`, so changing `a` is the job.
hint: Loop over the indexes of `a` and write back into `a[i]`.
hint: `a[i] = a[i] * 2;` inside a `for` loop.
Write `static void doubleInPlace(int[] a)` to this spec: `modifies: a`, `effects: doubles every element of a`.

~~~starter
static void doubleInPlace(int[] a) {
}
~~~
~~~check
int[] arr = {1, 2, 3};
Check.check("a after doubleInPlace({1,2,3})", new int[]{2, 4, 6}, () -> { doubleInPlace(arr); return arr; });
int[] empty = {};
Check.check("a after doubleInPlace({})", new int[]{}, () -> { doubleInPlace(empty); return empty; });
~~~
~~~solution
static void doubleInPlace(int[] a) {
    for (int i = 0; i < a.length; i++) a[i] = a[i] * 2;
}
~~~
```

## Step 3: Say what, not how

A good spec says **what** is true of the result. It does not say **how** to compute it.

- A **declarative** spec describes a property of the result.
- An **operational** spec describes the steps: loops, counters, a named algorithm.

```text
declarative:  returns the smallest index i such that a[i] is the largest value in a
operational:  sets best to 0, loops i from 1, sets best = i when a[i] > a[best], returns best
```

The operational spec has two problems. First, it forces one algorithm forever, even if a faster one turns up. Second, it mentions `best`, a local variable. The client cannot see locals, so mentioning them tells the client nothing they need, and the implementer cannot change them.

The course word is **declarative**. Prefer it. A short way to test a spec: could two quite different implementations both satisfy it? If the spec names the loop, only one can.

```quiz
Which is the best spec for a method that adds up the squares of the elements of `a`?

- [x] `effects: returns the sum, over every element x of a, of x * x`
- [ ] `effects: sets total to 0, then adds x * x to total for each x in a, and returns total` :: This is operational and mentions `total`, a local variable the client cannot see.
- [ ] `effects: uses a for loop over a and accumulates the result` :: It describes the method's steps and never says what the result is.
- [ ] `effects: returns total` :: `total` is not defined for the client, so this says nothing.

> A declarative spec says what the result is and leaves the how to the implementer. The client can use it without seeing the code, and the implementer can change the body freely.
```

```code
title: Implement a declarative spec
hint: "Two different indices" means a pair `i` and `j` with `i != j`.
hint: Use two nested loops, and compare `a[i]` with `a[j]` for `j > i`.
hint: `for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) if (a[i] == a[j]) return true;` then `return false;`
Write `static boolean hasDuplicate(int[] a)` to this spec, which says what and not how:

~~~text
requires: a is not null
effects:  returns true exactly when there are two different indices i and j
          with a[i] == a[j]
~~~

~~~starter
static boolean hasDuplicate(int[] a) {
    return false;
}
~~~
~~~check
Check.check("hasDuplicate({1,2,1})", true, () -> hasDuplicate(new int[]{1, 2, 1}));
Check.check("hasDuplicate({1,2,3})", false, () -> hasDuplicate(new int[]{1, 2, 3}));
Check.check("hasDuplicate({})", false, () -> hasDuplicate(new int[]{}));
Check.check("hasDuplicate({5})", false, () -> hasDuplicate(new int[]{5}));
Check.check("hasDuplicate({2,2})", true, () -> hasDuplicate(new int[]{2, 2}));
~~~
~~~solution
static boolean hasDuplicate(int[] a) {
    for (int i = 0; i < a.length; i++) {
        for (int j = i + 1; j < a.length; j++) {
            if (a[i] == a[j]) return true;
        }
    }
    return false;
}
~~~
```

## Step 4: Why people check specs

You might ask: could a tool read the spec and check every method automatically? For some simple rules, yes, and you saw them in the first lesson: the compiler checks types. But **Rice's theorem**, a result from computer science, says that no program can decide every interesting question about what another program does. For example, no tool can look at any method and always say "this method satisfies its spec".

There are partial answers. A program can check a precondition **while it runs**, but that costs time on every call. Research tools can prove some programs correct, but they are not part of this course. So in practice, people write the specs, read the code against them, and write tests. That is what the rest of this module is about.

A precondition you can write as code is useful for exactly that. The next block does it for a spec like `requires: a is not empty and sorted`.

```quiz
Which is the best reading of Rice's theorem for a programmer?

- [ ] No program can have a spec. :: Specs are fine. The theorem is about tools checking them automatically.
- [x] No tool can automatically check that every method satisfies every spec, so people must write specs, read code against them, and test.
- [ ] A compiler can check every spec if you give it enough time. :: The theorem says this cannot be done for all programs, however long you wait.

> Rice's theorem does not stop us from writing specs. It says that checking behaviour cannot be fully handed to a tool, which is why careful specs and tests matter.
```

```code
title: Check a precondition in code
hint: A "not empty" test is `a.length > 0`. The sorted test needs a loop.
hint: Loop `i` from `0` to `a.length - 2`, and return `false` if `a[i] > a[i + 1]`.
hint: `if (a.length == 0) return false;` then the loop, then `return true;`
Write `static boolean meetsPrecondition(int[] a)` that returns `true` exactly when `a` is not empty and sorted in ascending order (each element is at most the one after it). Assume `a` is not `null`.

~~~starter
static boolean meetsPrecondition(int[] a) {
    return true;
}
~~~
~~~check
Check.check("meetsPrecondition({})", false, () -> meetsPrecondition(new int[]{}));
Check.check("meetsPrecondition({1,2,2,5})", true, () -> meetsPrecondition(new int[]{1, 2, 2, 5}));
Check.check("meetsPrecondition({3,1})", false, () -> meetsPrecondition(new int[]{3, 1}));
Check.check("meetsPrecondition({4})", true, () -> meetsPrecondition(new int[]{4}));
~~~
~~~solution
static boolean meetsPrecondition(int[] a) {
    if (a.length == 0) return false;
    for (int i = 0; i + 1 < a.length; i++) {
        if (a[i] > a[i + 1]) return false;
    }
    return true;
}
~~~
```

## Step 5: Put it together: four specs and their traps

Now a bigger exercise. A sensor records one `int` reading per hour. Four methods each have a precise spec. Between them they hide traps from this module: `int / int`, overflow, a starting value that assumes positive numbers, a tie, and an edge that is included on one side and not the other. Read each spec word by word before you write the loop.

The tests never call a method with an input its precondition forbids. By the conventions in this lesson, no method changes `readings`, and none of them may be `null`.

Three things in the file look new. Each method body is `throw new UnsupportedOperationException("TODO");`, which just means "not written yet" (Unit 2 explains `throw`); replace that line with your code. In the comments, `&lt;` is how Javadoc writes `<`, and `{@code readings}` just means `readings` shown as code.

```exercise
title: Four specs and their traps
file: src/main/java/practice/specs/Readings.java
smoke: practice.specs.ReadingsSmokeTest
grade: practice.specs.ReadingsGradeTest
solution: solutions/Readings.java
```

## Recap

- **Null convention:** a parameter is not `null` and a result is not `null`, unless the spec says so.
- **Mutation convention:** a method does not change its arguments unless `modifies` or `effects` says so. Returning a new object is the safer default.
- A **declarative** spec says what is true of the result. An **operational** spec says how to compute it, and should be avoided. A spec never mentions local variables.
- **Rice's theorem:** no tool can check every spec automatically, so people write specs, read code against them, and test.
