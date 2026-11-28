# Designing a good spec

By the end of this lesson you can choose between candidate specs for a method, by weighing what the client needs, what the implementer must do, and what tests can check.

## Step 1: What should fibonacci promise?

The Fibonacci numbers start 1, 1, and each next one is the sum of the two before: 1, 1, 2, 3, 5, 8, 13, ... This code is from Lecture 7:

```java
public static long fibonacci(int n) {
    if (n == 1 || n == 2) {
        return 1;
    }
    return fibonacci(n - 1) + fibonacci(n - 2);
}
```

Assume the code is the way we want it. What should its spec say? Two inputs cause trouble.

**`fibonacci(0)`** matches neither base case, so it calls `fibonacci(-1)` and `fibonacci(-2)`, which call `fibonacci(-2)`, `fibonacci(-3)`, and so on. The calls never reach 1 or 2. The call stack fills up and Java throws `StackOverflowError`.

**Big `n`.** A `long` holds numbers up to `Long.MAX_VALUE`, about 9.2 × 10^18. Fibonacci numbers grow fast, and at some `n` the true answer no longer fits. Then `+` silently wraps around to a negative number. No error, just a wrong answer.

To find where that happens, use `Math.addExact(a, b)`. It adds two `long`s like `+`, but throws `ArithmeticException` when the true sum does not fit:

```java
long big = Long.MAX_VALUE;
long wrapped = big + 1;            // Long.MIN_VALUE: wrong, and no error
long safe = Math.addExact(big, 1); // throws ArithmeticException
```

```code
title: Where does long run out?
hint: Don't call the recursive `fibonacci`: for big `n` it makes billions of calls. Walk up the sequence with a loop, keeping the last two numbers.
hint: Start with `long a = 1, b = 1;` (fibonacci(1) and fibonacci(2)) and `n = 2`. Each pass, compute the next number with `Math.addExact(a, b)`, shift `a` and `b`, and add 1 to `n`.
hint: Put the loop inside `try { ... } catch (ArithmeticException e) { return n + 1; }`: when `addExact` throws, the number you were computing, fibonacci(n + 1), is the first one that does not fit.
Write `static int firstTooBig()`. It returns the smallest `n` such that `fibonacci(n)` does not fit in a `long`.

~~~starter
static int firstTooBig() {
    return 0;
}
~~~
~~~check
Check.check("firstTooBig()", 93, () -> firstTooBig());
~~~
~~~solution
static int firstTooBig() {
    long a = 1, b = 1;
    int n = 2;
    try {
        while (true) {
            long next = Math.addExact(a, b);
            a = b;
            b = next;
            n++;
        }
    } catch (ArithmeticException e) {
        return n + 1;
    }
}
~~~
```

```quiz
From Lecture 7. What should the precondition of `fibonacci` be? Select every precondition that fits the code above.

- [ ] `n >= 0` :: `fibonacci(0)` never reaches a base case and ends in `StackOverflowError`. The precondition must keep 0 out.
- [ ] `0 < n` :: Right at the bottom, but `fibonacci(93)` and above quietly return a wrong, wrapped-around number. The precondition has to cap `n` too.
- [x] `0 < n < 93`
- [x] `0 < n`, and `n` is small enough for `fibonacci(n)` to fit in a `long`

> Both correct answers say the same thing; the lecture calls the first one clearer. Two lessons from the lecture: `0 < n` is a choice about what the method defines (many people define `fibonacci(0)` as 0), and the cap at 93 comes from the types: the input is an `int`, but the answer must fit in a `long`.
```

## Step 2: Precondition or exception?

Lecture 7 offers two specs for the same code:

```java
/** Option A
 * Returns the n-th Fibonacci number, where fibonacci(1) = fibonacci(2) = 1.
 * requires: 0 < n < 93   (fibonacci(93) does not fit in a long)
 * @param n index into the Fibonacci sequence
 * @return the n-th Fibonacci number
 */

/** Option B
 * Returns the n-th Fibonacci number, where fibonacci(1) = fibonacci(2) = 1.
 * @param n index into the Fibonacci sequence
 * @return the n-th Fibonacci number
 * @throws IllegalArgumentException if n <= 0
 * @throws ArithmeticException if n >= 93 (the result does not fit in a long)
 */
```

Use the rule from the last lesson: compare preconditions first, then postconditions on the stricter spec's inputs.

```quiz
From Lecture 7. The lecture asks "Which is better?", and starts by asking which is stronger. Which is stronger, Option A or Option B?

- [ ] Option A :: A demands more of the client (n must be in range) and promises nothing extra on those inputs. Asking more makes a spec weaker.
- [x] Option B
- [ ] They are equally strong :: B accepts inputs A refuses, such as `n = 0`. Their funnels have different tops.
- [ ] Not comparable :: The two specs disagree only on inputs outside A's precondition. On A's inputs, both return the same number.

> A's precondition is stronger (it refuses `n <= 0` and `n >= 93`), and on A's inputs the postconditions are equal. So any implementation of A can be replaced by an implementation of B: B is stronger. Both exceptions are unchecked, so clients of A need no changes.
```

Stronger is not automatically **better**. Each choice puts work on someone:

- **A stronger spec is more work for the implementer.** More inputs to handle, more promises to keep. And every promise is one clients may rely on forever, so it can never be taken back.
- **A weaker spec is more work for the client.** Under A, every caller must keep `n` in range. A caller who forgets gets no error, just garbage.
- **Underdetermined or deterministic?** "Returns an index of the largest value" leaves the implementer free to search from either end. "Returns the smallest index" is easier for clients and tests to rely on. Pick determinism when clients need it and it costs little.

A good spec promises what clients need and leaves everything else open. "Always returns the very same list object" would be a stronger spec for most methods, and a harmful one: it locks the implementer in for no client's benefit.

```code
title: Implement Option B
hint: Two changes. First, check the bottom of the range before the loop. Second, make the addition fail loudly instead of wrapping.
hint: `if (n <= 0) throw new IllegalArgumentException("n must be positive: " + n);` goes first.
hint: Replace `a + b` with `Math.addExact(a, b)`. For `n >= 93` it throws `ArithmeticException` on its own, exactly as Option B promises.
The starter is a fast loop version of `fibonacci`, but it satisfies neither option: `fibonacci(0)` returns 1, and `fibonacci(93)` wraps around. Make it satisfy **Option B**.

~~~starter
static long fibonacci(int n) {
    long a = 1, b = 1;          // fibonacci(1), fibonacci(2)
    for (int i = 3; i <= n; i++) {
        long next = a + b;
        a = b;
        b = next;
    }
    return b;
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("fibonacci(1)", "returns 1", () -> attempt.apply(() -> fibonacci(1)));
Check.check("fibonacci(10)", "returns 55", () -> attempt.apply(() -> fibonacci(10)));
Check.check("fibonacci(92)", "returns 7540113804746346429", () -> attempt.apply(() -> fibonacci(92)));
Check.check("fibonacci(0)", "throws IllegalArgumentException", () -> attempt.apply(() -> fibonacci(0)));
Check.check("fibonacci(-3)", "throws IllegalArgumentException", () -> attempt.apply(() -> fibonacci(-3)));
Check.check("fibonacci(93)", "throws ArithmeticException", () -> attempt.apply(() -> fibonacci(93)));
Check.check("fibonacci(200)", "throws ArithmeticException", () -> attempt.apply(() -> fibonacci(200)));
~~~
~~~solution
static long fibonacci(int n) {
    if (n <= 0) {
        throw new IllegalArgumentException("n must be positive: " + n);
    }
    long a = 1, b = 1;
    for (int i = 3; i <= n; i++) {
        long next = Math.addExact(a, b);
        a = b;
        b = next;
    }
    return b;
}
~~~
```

## Step 3: The spec decides the tests

A test is a client too. It may check only what the spec promises. So the spec you choose decides which tests can exist.

- **A precondition removes tests.** Under Option A, `fibonacci(0)` and `fibonacci(93)` promise nothing, so no valid test may call them. You test inside the range, and especially at its edges: 1, 2 and 92.
- **An exception adds tests.** Under Option B, "`fibonacci(0)` throws `IllegalArgumentException`" is a promise, so it can and should be tested.
- **An underdetermined spec limits what a test may demand.** If the spec allows several answers, the test must accept all of them. A test that demands one of them is too strong.

| Input | Valid test under Option A? | Valid test under Option B? |
| --- | --- | --- |
| `fibonacci(10)` | yes: expect 55 | yes: expect 55 |
| `fibonacci(0)` | no: outside the precondition | yes: expect `IllegalArgumentException` |
| `fibonacci(93)` | no: outside the precondition | yes: expect `ArithmeticException` |

```quiz
Use the splitString options from the last lesson. A: `delim` not empty, returns pieces that glue back into `text`. C: also requires `text` contains `delim`, and no piece contains `delim`. D: no piece contains `delim`, and throws `NoSplitsException` if and only if `text` does not contain `delim`. Which tests are valid? Select all.

- [x] For Option C: `splitString("a,b", ",")` returns `["a", "b"]`.
- [ ] For Option C: `splitString("abc", ",")` throws `NoSplitsException`. :: `"abc"` has no comma, so this input breaks C's precondition. C promises nothing for it, and a test cannot demand anything.
- [x] For Option D: `splitString("abc", ",")` throws `NoSplitsException`.
- [x] For Option D: `splitString("a,,b", ",")` returns `["a", "", "b"]`.
- [ ] For Option A: `splitString("a,b", ",")` returns `["a", "b"]`. :: A also allows `["a,b"]`, which glues back too. A is underdetermined here, so a test that demands one answer is too strong.

> C's precondition removes the no-comma test. D turns that same input into a promise, so the test becomes valid. For `"a,,b"`, no piece may contain a comma, so the pieces must be `"a"`, `""` and `"b"`: D allows exactly one answer. A allows more than one answer for `"a,b"`, so the test would wrongly fail a correct implementation.
```

```code
title: Test rows for Option A
hint: The broken versions are each wrong for only a few values of `n`. A row in the middle, like `{10, 55}`, catches none of them. Think about the edges of the precondition.
hint: Under Option A the edges are 1 and 92 (not 0 or 93: those break the precondition and make a row invalid). One bug also goes wrong somewhere in the middle, once the numbers get too big for an `int`.
hint: Rows like `{1, 1}`, `{50, 12586269025L}` and `{92, 7540113804746346429L}` catch all three.
Write test rows for **Option A**. Each row is `{n, expected}`: the test calls `fibonacci(n)` and expects `expected`. Return them from `static long[][] tests()`.

The check runs your rows against a correct `fibonacci` and against three broken versions. Every broken version is right for most `n`, and wrong for only some `n` between 1 and 92. A row is **invalid** if its `n` breaks Option A's precondition or its expected value is wrong. Invalid rows count for nothing.

Some values you may need. Write big numbers with an `L` at the end, such as `12586269025L`, so Java reads them as `long`:

| n | 1 | 2 | 10 | 46 | 47 | 50 | 91 | 92 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| fibonacci(n) | 1 | 1 | 55 | 1836311903 | 2971215073 | 12586269025 | 4660046610375530309 | 7540113804746346429 |

~~~starter
static long[][] tests() {
    return new long[][] {
        {10, 55},
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.IntToLongFunction;
IntToLongFunction good = n -> { long f1 = 1, f2 = 1; for (int i = 3; i <= n; i++) { long t = f1 + f2; f1 = f2; f2 = t; } return f2; };
IntToLongFunction bug1 = n -> n == 1 ? 0 : good.applyAsLong(n);
IntToLongFunction bug2 = n -> { int f1 = 1, f2 = 1; for (int i = 3; i <= n; i++) { int t = f1 + f2; f1 = f2; f2 = t; } return f2; };
IntToLongFunction bug3 = n -> { if (n >= 92) throw new ArithmeticException("too big"); return good.applyAsLong(n); };
long[][] rows = tests();
List<String> outside = new ArrayList<>(), wrong = new ArrayList<>();
List<long[]> valid = new ArrayList<>();
if (rows != null) for (long[] r : rows) {
    if (r == null || r.length != 2) { wrong.add(Arrays.toString(r) + ": a row must be {n, expected}"); continue; }
    String show = "{" + r[0] + ", " + r[1] + "}";
    if (r[0] < 1 || r[0] > 92) { outside.add(show); continue; }
    long truth = good.applyAsLong((int) r[0]);
    if (truth != r[1]) { wrong.add(show + ": fibonacci(" + r[0] + ") is " + truth); continue; }
    valid.add(r);
}
List<String> caught = new ArrayList<>();
IntToLongFunction[] bugs = {bug1, bug2, bug3};
for (int k = 0; k < bugs.length; k++) {
    for (long[] r : valid) {
        boolean fails;
        try { fails = bugs[k].applyAsLong((int) r[0]) != r[1]; } catch (RuntimeException e) { fails = true; }
        if (fails) { caught.add("bug " + (k + 1)); break; }
    }
}
Check.check("rows whose n breaks the precondition 0 < n < 93", List.of(), () -> outside);
Check.check("rows whose expected value is wrong", List.of(), () -> wrong);
Check.check("broken versions your valid rows catch", List.of("bug 1", "bug 2", "bug 3"), () -> caught);
~~~
~~~solution
static long[][] tests() {
    return new long[][] {
        {1, 1},
        {2, 1},
        {10, 55},
        {50, 12586269025L},
        {92, 7540113804746346429L},
    };
}
~~~
```

## Step 4: A checked exception is not a free upgrade

In the last lesson, splitString D beat C only "if `NoSplitsException` is unchecked". Here is why.

```java
// Spec P   requires: id is a known user
//          effects:  returns that user's name
// Spec Q   effects:  returns that user's name
//          throws:   UnknownUserException if id is not a known user
```

By the rule, Q is stronger: it accepts every id, and for known ids it returns the same name. But suppose `UnknownUserException` is **checked**. Then Q's method must be declared `static String nameOf(int id) throws UnknownUserException`, and every caller must catch it or declare it. An old client of P does neither:

```java
static String greet(int id) {
    return "Hi, " + Users.nameOf(id);   // compile error under Q: unreported UnknownUserException
}
```

The old client sends only known ids, so the exception would never happen to it. It still does not compile. The strength rule compares **behaviour**. A checked exception also changes **the signature**, so it is not a drop-in replacement. With an unchecked exception, `greet` compiles unchanged.

The same goes for what a method does outside its precondition. Any behaviour is allowed there, but only behaviour that fits the method's signature.

```quiz
Spec for `List<Integer> top(List<Integer> grades, int k)`: `requires: 0 < k <= grades.size()` / `effects: returns the k highest grades, highest first`. Four implementations each add one rule for large `k`, and are correct everywhere else. Which ones satisfy the spec? Select all.

- [x] It throws `IllegalArgumentException` when `k > grades.size()`.
- [x] It returns all the grades, highest first, when `k > grades.size()`.
- [ ] It is declared `throws TooManyException`, a checked exception, and throws it when `k > grades.size()`. :: The behaviour is allowed, since `k > grades.size()` breaks the precondition. But the `throws` clause changes the signature: every client that calls `top` without a `try` stops compiling.
- [ ] It returns an empty list whenever `k >= grades.size()`. :: `k == grades.size()` is allowed by the precondition, and the spec promises all `k` grades there. Watch the edge of the precondition.

> Outside the precondition, an implementation may do anything that fits the signature: throwing an unchecked exception or returning something are both fine. A checked exception is different, because it changes the signature for every caller, even callers that never break the precondition. And `k == grades.size()` is inside the precondition, so the method must keep its promise there.
```

```code
mode: class
title: Make the upgrade drop-in
hint: Press Check and read the compile error. The old client in the check calls `priceOf` without a `try`, and the compiler refuses.
hint: Do not add a `try` anywhere: old clients cannot be changed. Change the exception so that the compiler stops forcing callers to handle it.
hint: Make `UnknownItemException` unchecked: `class UnknownItemException extends RuntimeException`. The `throws` clause on `priceOf` can stay or go.
The old spec of `priceOf` was `requires: item is "apple", "pear" or "plum"`. The new version drops that precondition and throws `UnknownItemException` for any other item. By the rule, the new spec is stronger. But the check contains an old client, which calls `priceOf("apple")` with no `try` and no `throws`, and it no longer compiles. Press Check once to see the error. It points at the old client's line, with a negative line number, because that line is in the check and not in your code.

Fix the new version so that the old client compiles unchanged, and `priceOf` still throws `UnknownItemException` for an unknown item.

~~~starter
class UnknownItemException extends Exception {
    UnknownItemException(String message) {
        super(message);
    }
}

class Prices {
    /**
     * @param item the name of an item
     * @return the price of item, in dollars
     * @throws UnknownItemException if item is not "apple", "pear" or "plum"
     */
    static int priceOf(String item) throws UnknownItemException {
        if (item.equals("apple")) return 2;
        if (item.equals("pear")) return 3;
        if (item.equals("plum")) return 4;
        throw new UnknownItemException("unknown item: " + item);
    }
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
int oldClientPrice = Prices.priceOf("apple");   // an old client: no try, no throws
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("old client: priceOf(\"apple\")", 2, () -> oldClientPrice);
Check.check("priceOf(\"plum\")", "returns 4", () -> attempt.apply(() -> Prices.priceOf("plum")));
Check.check("priceOf(\"kiwi\")", "throws UnknownItemException", () -> attempt.apply(() -> Prices.priceOf("kiwi")));
~~~
~~~solution
class UnknownItemException extends RuntimeException {
    UnknownItemException(String message) {
        super(message);
    }
}

class Prices {
    /**
     * @param item the name of an item
     * @return the price of item, in dollars
     * @throws UnknownItemException if item is not "apple", "pear" or "plum"
     */
    static int priceOf(String item) {
        if (item.equals("apple")) return 2;
        if (item.equals("pear")) return 3;
        if (item.equals("plum")) return 4;
        throw new UnknownItemException("unknown item: " + item);
    }
}
~~~
```

## Step 5: Put it together: the IndexSpecs exercise

`IndexSpecs.java` gives three specs for one signature, `int find(int[] a, int x)`:

```text
Spec A   requires: a is not null, and x occurs in a
         effects:  returns some i such that a[i] == x

Spec B   requires: a is not null, and x occurs in a
         effects:  returns the largest i such that a[i] == x

Spec C   requires: a is not null
         effects:  returns the smallest i such that a[i] == x
         throws:   NoSuchElementException if x does not occur in a
```

You write three methods: one that satisfies B, one that satisfies C, and one that satisfies A but **neither** B nor C.

Before you code, compare the specs with this unit's tools. Which pairs are comparable? Can any method satisfy both B and C? (Try `{7, 7}` with `x = 7`.) For the third method, remember what Spec A leaves open: it allows several answers, and it says nothing at all about a missing `x`.

```exercise
title: Satisfy one spec, break another
file: src/main/java/practice/specs/IndexSpecs.java
smoke: practice.specs.IndexSpecsSmokeTest
grade: practice.specs.IndexSpecsGradeTest
solution: solutions/IndexSpecs.java
```

## Recap

- A spec must say which inputs are allowed. `fibonacci` needs `0 < n < 93`, either as a precondition or as exceptions.
- Turning a precondition into exceptions makes a spec stronger. Stronger is not automatically better: it is more work for the implementer, and every promise is permanent. A weaker spec is more work for the client.
- Choose determinism when clients need a fixed answer and it is cheap; otherwise leave the implementer free.
- Tests may check only what the spec promises. A precondition removes tests, an exception adds them, and an underdetermined spec limits what a test may demand.
- A checked exception changes the signature, so even a stronger spec with one is not a drop-in replacement.
