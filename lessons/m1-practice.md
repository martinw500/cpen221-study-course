# Module 1 practice

Mixed questions on everything in Module 1: types, specs, exceptions and testing. They are shaped like the quiz questions you will see, but they are new, so you cannot have memorised them. Try each one before you look at the answer. If you miss one, the explanation tells you which lesson to go back to.

At the end there is a programming question like the one on the quiz: one class, a spec for every method, and grading tests.

## Types and arithmetic

```quiz
What is `r`?

~~~java
double r = (1 + 2) / 2 * 2.0;
~~~
= 2.0
= 2
> Work left to right with the types. `(1 + 2)` is the int `3`. `3 / 2` is int division: `1`. Only then does `1 * 2.0` become a double: `2.0`. The `2.0` at the end comes too late to save the fraction. (Lesson: Static types and specifications, section 3.)
```

```quiz
What is `big`?

~~~java
long big = Integer.MAX_VALUE * 2;
~~~
= -2
> `Integer.MAX_VALUE * 2` is `int * int`, so it is computed as an int and overflows before it is stored. 2147483647 × 2 = 4294967294, which wraps around to `-2`. Storing it in a `long` afterwards does not help. `Integer.MAX_VALUE * 2L` would give 4294967294. (Same rule as `int / int`: the right-hand side is computed first, using its own types.)
```

```quiz
For each line, when is the mistake caught? Which lines are caught **only while the program runs** (dynamic)? Select all.
- [ ] `String s = 'a';`
- [x] `String s = null; int n = s.length();`
- [x] `Object o = "hi"; Integer i = (Integer) o;`
- [ ] `int avg = (3 + 4) / 2;   // meant 3.5`
- [ ] `return;` in a method declared to return `int`
- [x] `int[] a = new int[0]; int first = a[0];`
> Calling a method on `null`, a bad cast and an index past the end all depend on actual values, so they throw when they run. `'a'` is a `char`, not a `String`, and a bare `return` in an `int` method are both static errors. The average is never caught at all: `7 / 2` is `3`, a perfectly legal int.
```

## Specs

```quiz
`// requires: ?` What is the least restrictive precondition so the postcondition always holds?

~~~java
int q = n / 3;
int r = q * 3;
// postcondition: r == n
~~~
- [ ] `n >= 0`
- [x] `n % 3 == 0`
- [ ] `n > 0 && n % 3 == 0`
- [ ] none needed
> `r == n` only when dividing by 3 loses nothing, that is, when `n` is a multiple of 3. Negative multiples work too: `-6 / 3` is `-2` and `-2 * 3` is `-6`. So `n > 0` would forbid inputs that work, which is more restrictive than needed. `n >= 0` is not enough: `n = 4` gives `r = 3`.
```

```quiz
Spec: `requires: a is not null`. `effects: returns an index i such that a[i] == x, or -1 if x does not occur in a`. Which implementations satisfy it? Select all.

~~~java
// I1: loop i from 0 up; return i when a[i] == x. After the loop: return -1;
// I2: loop i from a.length - 1 down; return i when a[i] == x. After the loop: return -1;
// I3: loop i from 0 up; return i when a[i] == x. After the loop: return a.length;
// I4: if (a.length == 0) throw new IllegalArgumentException(); then the same as I1
~~~
- [x] I1
- [x] I2
- [ ] I3
- [ ] I4
> The spec allows any matching index, so searching from either end is fine (it is underdetermined). I3 returns `a.length` instead of `-1` when `x` is missing. I4 throws on an empty array, but an empty array is allowed (only `null` is excluded) and the right answer there is `-1`.
```

```quiz
Spec: `requires: xs is not null`. `effects: returns a list in which every element is even and also occurs in xs`. Which implementations satisfy it? Select all.
- [x] `return new ArrayList<>();`
- [x] `return xs.stream().filter(x -> x % 2 == 0).toList();`
- [ ] `return xs;`
- [ ] `return List.of(0);`
> An empty list has no elements, so "every element is even and occurs in xs" is true of it. That satisfies the spec, which shows the spec is too weak: it should also say the result contains **every** even element of xs, in order. `return xs` fails when xs has an odd number. `List.of(0)` fails when 0 is not in xs.
```

```quiz
Which statements are true? Select all.

~~~text
S1  requires: n >= 0
    effects:  returns r such that r*r <= n < (r+1)*(r+1)

S2  requires: n >= 0
    effects:  returns r such that r*r <= n

S3  effects:  same as S1 if n >= 0
    throws:   IllegalArgumentException if n < 0
~~~
- [x] S1 is stronger than S2
- [x] S2 is underdetermined
- [x] S3 is stronger than S1
- [ ] S2 is stronger than S3
> S1 and S2 have the same precondition, and S1's answer also satisfies S2's condition, so S1 promises more. S2 allows several answers (returning 0 always satisfies it), so it is underdetermined. S3 accepts every int and, on S1's inputs, promises the same thing, so S3 is stronger than S1, and therefore also stronger than S2. (Lesson: Stronger and weaker specs.)
```

## Exceptions

```quiz
What does `f()` return?

~~~java
static int f() {
    try {
        return 1;
    } finally {
        return 2;
    }
}
~~~
= 2
> `finally` runs after the `try` decides to return 1, and the `return 2` inside `finally` replaces it. The method returns 2. This is legal but a bad idea: a `return` in `finally` also silently throws away any exception from the `try`. Never write it, but be able to read it.
```

```quiz
What is printed before the program stops?

~~~java
static void a() {
    try {
        b();
        System.out.print("1");
    } catch (IllegalStateException e) {
        System.out.print("2");
    }
    System.out.print("3");
}

static void b() {
    try {
        throw new IllegalArgumentException();
    } finally {
        System.out.print("4");
    }
}
~~~
= 4
> `b` throws, its `finally` prints `4`, and the exception goes up to `a`. `a` only catches `IllegalStateException`, and an `IllegalArgumentException` is not one (they are siblings, not parent and child). So nothing catches it: `1`, `2` and `3` are all skipped and the program crashes. Read the exception class names letter by letter.
```

```quiz
Which of these compile? Select all.
- [ ] `void a() { throw new IOException(); }`
- [x] `void b() throws IOException { throw new FileNotFoundException(); }`
- [x] `void c() { throw new IllegalStateException(); }`
- [x] `void d() { try { throw new IOException(); } catch (IOException e) { } }`
- [ ] `void e() throws RuntimeException { new FileReader("x.txt"); }`
> `IOException` is checked, so `a` must catch or declare it. `b` declares `IOException`, and `FileNotFoundException` is a kind of `IOException`, so that covers it. `c` throws an unchecked exception: no declaration needed. `d` catches it. `e` declares the wrong thing: `new FileReader` throws the checked `FileNotFoundException`, and declaring `RuntimeException` does not cover it.
```

```quiz
`lines` is `["5", "x", "7", "y", "2"]`. What is `total` after this code?

~~~java
int total = 0;
try {
    for (String s : lines) {
        total += Integer.parseInt(s);
    }
} catch (NumberFormatException e) {
    // skip bad lines
}
~~~
= 5
> `"5"` is added, then `"x"` throws, and the exception jumps out of the `try`, which ends the whole loop. `7` and `2` are never added. To skip only the bad line, put the `try` inside the loop: then the total is 14. (Lesson: Exceptions, section 6.)
```

## Testing

```quiz
Spec: `fine(daysLate)` returns 0 for 0 days, $1 per day for 1 to 7 days, and $10 for more than 7 days. It throws `IllegalArgumentException` if `daysLate < 0`. Which is the smallest set that tests **every boundary**?
- [ ] `{-5, 0, 3, 20}`
- [x] `{-1, 0, 1, 7, 8}`
- [ ] `{0, 1, 7, 8}`
- [ ] `{-1, 0, 7}`
> The edges are between -1 and 0 (throws / free), 0 and 1 (free / per day), and 7 and 8 (per day / flat $10). You need a value on each side of each edge: -1, 0, 1, 7, 8. `{-5, 0, 3, 20}` hits every partition but no edges. `{0, 1, 7, 8}` forgets the throws partition. `{-1, 0, 7}` misses the other side of two edges.
```

```quiz
Spec: `requires: list is not empty`. `effects: returns an element of list that occurs at least as often as every other element`. Which tests are valid? Select all.
- [x] `assertEquals("a", mode(List.of("a", "a", "b")));`
- [ ] `assertEquals("a", mode(List.of("a", "b")));`
- [x] `assertTrue(Set.of("a", "b").contains(mode(List.of("a", "b"))));`
- [ ] `assertThrows(NoSuchElementException.class, () -> mode(List.of()));`
> In `["a", "a", "b"]`, only "a" is most common, so that test is valid. In `["a", "b"]` both are equally common, and the spec allows either, so asserting "a" could fail a correct implementation. The third test accepts both. An empty list breaks the precondition, so no behaviour is promised and there is nothing to test.
```

```quiz
How many tests do you need for 100% **path** coverage of this method?

~~~java
static String grade(int score) {
    String g = "F";
    if (score >= 50) g = "P";
    if (score >= 80) g = "H";
    return g;
}
~~~
= 3
> Two `if`s give four combinations on paper: true-true, true-false, false-true, false-false. But false-true is impossible: a score that is not `>= 50` can never be `>= 80`. So there are only 3 real paths, for example scores 90, 60 and 10. Statement coverage needs 1 test (90), branch coverage needs 2 (90 and 10).
```

## Programming question

This is the shape of the programming question on the quiz: one class, a precise spec on every method, quick tests to check yourself, and harder grading tests. Every `@throws` line is a promise the grader checks, so read them all before you start.

```exercise
title: A bus route with every failure in the spec
file: src/main/java/practice/specs/Route.java
smoke: practice.specs.RouteSmokeTest
grade: practice.specs.RouteGradeTest
solution: solutions/Route.java
```
