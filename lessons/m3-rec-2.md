# Does it stop, and is it right?

By the end of this lesson you can show that a recursive method stops by naming a number that shrinks every call, argue that it gives the right answer by assuming the smaller call is right, and find the faulty part of a broken recursive method.

## Step 1: A base case is not enough

In the last lesson every method had a base case. That is necessary, but it is not enough. Every recursive call also has to get **closer** to the base case. If a call can skip past it, or never moves toward it, the calls never stop.

```java
static int half(int n) {
    if (n == 0) return 0;
    return 1 + half(n - 2);    // from 3: 1, -1, -3, ... never lands on 0
}
```

`half(4)` works: 4, 2, 0. But `half(3)` goes 3, 1, -1, -3 and never meets `n == 0`. Each call adds a frame to the call stack, so the stack fills up and Java throws a `StackOverflowError`. Having a base case does not guarantee the method stops.

```quiz
Which of these calls finish? (Pick all that do.)

~~~java
static int a(int n) { if (n == 0) return 0; return 1 + a(n - 1); }   // requires n >= 0
static int b(int n) { if (n == 0) return 0; return 1 + b(n - 2); }
static int c(int n) { if (n <= 1) return 0; return 1 + c(n / 2); }
static int d(int n) { if (n == 0) return 0; return 1 + d(n); }
~~~

- [x] `a(5)`
- [ ] `b(5)` :: 5, 3, 1, -1, ... skips over 0 and keeps going down.
- [x] `c(5)`
- [ ] `d(5)` :: `d(5)` calls `d(5)` again with the same input. Nothing gets smaller.

> `a(5)` counts 5, 4, 3, 2, 1, 0. `c(5)` goes 5, 2, 1, and `n <= 1` stops it. `b` jumps over its base case when `n` is odd, and `d` never changes `n`.
```

```code
title: Fix the skipped base case
hint: Try `steps(3)` by hand on the starter: the values are 3, 1, -1, ... and `n == 0` never happens.
hint: Keep the `- 2`. Make the base case catch every `n` that is `0` or less, so a call that jumps past 0 still stops.
hint: Change `n == 0` to `n <= 0`.
This method should return how many times you can subtract 2 from `n` before reaching 0 or less, counting the last subtraction too. For example, `steps(4)` is `2` (4, 2, then 0), and `steps(5)` is `3` (5, 3, 1, then -1).

It never stops for odd `n`. Fix it. The method is allowed to keep subtracting `2`.

~~~starter
static int steps(int n) {   // requires n >= 0
    if (n == 0) return 0;
    return 1 + steps(n - 2);
}
~~~
~~~check
Check.check("steps(0)", 0, () -> steps(0));
Check.check("steps(4)", 2, () -> steps(4));
Check.check("steps(5)", 3, () -> steps(5));
Check.check("steps(1)", 1, () -> steps(1));
~~~
~~~solution
static int steps(int n) {
    if (n <= 0) return 0;
    return 1 + steps(n - 2);
}
~~~
```

## Step 2: The number that gets smaller

To argue that a method stops, name a **measure**: a whole number that

1. is never below some lowest value (usually 0) when the method is called, and
2. gets strictly smaller on every recursive call.

A whole number cannot shrink forever without hitting its lowest value, so the calls must stop. For `sumTo(n)` from the last lesson, the measure is `n` itself: it starts at `0` or more and drops by 1 each call, so it reaches the base case `n == 0`.

The measure is not always a parameter. For `length(s)` on a string, it is `s.length()`, and `substring(1)` makes it one smaller. If a method has two parameters, look at how they relate:

```java
static int sumRange(int lo, int hi) {      // adds lo + (lo+1) + ... + hi
    if (lo > hi) return 0;                 // base case: the range is empty
    return lo + sumRange(lo + 1, hi);
}
```

Here `lo` goes **up**, but the measure `hi - lo + 1` (how many numbers are left) goes down by 1 each call, and the base case is reached when it hits 0.

```quiz
This method counts how many numbers are between `a` and `b`, if `a <= b`:

~~~java
static int between(int a, int b) {
    if (a == b) return 0;
    return 1 + between(a + 1, b);
}
~~~

Which expression is the measure: it never goes below 0 and drops by 1 on every call?

= b - a
hint: Neither `a` nor `b` alone works: `a` goes up, and `b` never changes. Look at the gap between them.
hint: Write it as a subtraction of the two parameters, the bigger one first.

> `a` goes up by 1 each call and `b` stays, so the gap `b - a` goes down by 1 each call. It starts at 0 or more (because `a <= b`) and the base case `a == b` is exactly when it hits 0. Neither `a` nor `b` alone works as the measure: `a` grows and `b` never changes.
```

```code
title: Sum a range
hint: The base case is an empty range: `lo > hi`.
hint: Otherwise `lo` is the first number. The rest of the range starts at `lo + 1` and still ends at `hi`.
hint: `return lo + sumRange(lo + 1, hi);`
Write `static int sumRange(int lo, int hi)` that returns `lo + (lo + 1) + ... + hi`. If `lo > hi` the range is empty and the sum is `0`.

For example, `sumRange(3, 5)` is `12`.

~~~starter
static int sumRange(int lo, int hi) {
    return 0;
}
~~~
~~~check
Check.check("sumRange(3, 5)", 12, () -> sumRange(3, 5));
Check.check("sumRange(1, 1)", 1, () -> sumRange(1, 1));
Check.check("sumRange(5, 4)", 0, () -> sumRange(5, 4));
Check.check("sumRange(1, 100)", 5050, () -> sumRange(1, 100));
~~~
~~~solution
static int sumRange(int lo, int hi) {
    if (lo > hi) return 0;
    return lo + sumRange(lo + 1, hi);
}
~~~
```

## Step 3: Is the answer right? Trust, then check one step

Stopping is not the same as being right. A method that always returns `0` stops, and it is wrong. To argue that a recursive method is right, use **induction**. It has two parts, in the same shape as the method:

1. **Base case:** check that the base case returns the right answer.
2. **Step:** **assume** the recursive call returns the right answer for the smaller input (this assumption is called the *induction hypothesis*, and it is the leap of faith from the last lesson). Then show that the method builds the right answer for the bigger input from it.

For `sumTo`: the claim is "`sumTo(n)` returns `1 + 2 + ... + n`".

- Base: `sumTo(0)` returns `0`, the sum of no numbers. Right.
- Step: assume `sumTo(n - 1)` returns `1 + ... + (n - 1)`. The method returns `n + sumTo(n - 1)`, which is `n + 1 + ... + (n - 1)`, which is `1 + ... + n`. Right.

You never trace the whole chain. The step covers every `n` at once, because it only uses "the smaller call is right".

```quiz
Here is a method and a claim.

~~~java
static int f(int n) {      // requires n >= 0
    if (n == 0) return 1;
    return 2 * f(n - 1);
}
~~~

Claim: `f(n)` returns 2 to the power `n`. Which sentence is the **step** of the argument?

- [ ] `f(0)` returns 1, and 2 to the power 0 is 1. :: That checks the base case, not the step.
- [ ] `f(3)` is 8, `f(4)` is 16, and so on, so it works. :: Checking some examples is testing. It does not cover every `n`.
- [x] Assume `f(n - 1)` returns 2 to the power `n - 1`. Then `f(n)` returns `2 * f(n - 1)`, which is 2 to the power `n`.
- [ ] `f` stops for every `n >= 0`, because `n` goes down. :: That is the termination argument. The step must show the answer is right, not only that the method stops.

> The step assumes the smaller call is right and shows one call builds the right answer from it: `2 * 2^(n-1) = 2^n`. Together with the base case, this proves the claim for every `n`.
```

```code
title: Write it from the leap of faith
hint: The base case is `n == 0`: the sum of no squares is `0`.
hint: Assume `sumSquares(n - 1)` is `1*1 + ... + (n-1)*(n-1)`. What one thing is missing to get to `n`?
hint: `return n * n + sumSquares(n - 1);`
Write `static int sumSquares(int n)` that returns `1*1 + 2*2 + ... + n*n`. Assume the call for `n - 1` is right, then add what is missing.

For example, `sumSquares(3)` is `14`.

~~~starter
static int sumSquares(int n) {   // requires n >= 0
    return 0;
}
~~~
~~~check
Check.check("sumSquares(0)", 0, () -> sumSquares(0));
Check.check("sumSquares(1)", 1, () -> sumSquares(1));
Check.check("sumSquares(3)", 14, () -> sumSquares(3));
Check.check("sumSquares(10)", 385, () -> sumSquares(10));
~~~
~~~solution
static int sumSquares(int n) {
    if (n == 0) return 0;
    return n * n + sumSquares(n - 1);
}
~~~
```

## Step 4: Finding the broken part

When a recursive method gives wrong answers, the induction argument tells you where to look. If the **base case** is wrong, every answer is built on a wrong foundation. If the **step** is wrong, then even with a correct smaller answer, the combining is wrong. Test the smallest inputs first: a wrong base case shows up at `n = 0` or `n = 1`.

Example. This method should return 3 to the power `n`, but `power3(2)` gives `0`:

```java
static int power3(int n) {
    if (n == 0) return 0;          // wrong: 3 to the power 0 is 1
    return 3 * power3(n - 1);
}
```

The step is fine (`3 * 3^(n-1) = 3^n`) but the base case is wrong, so every answer is `0`. Change it to `return 1;`.

```code
title: Wrong base case
hint: Check the smallest input: what should `pow3(0)` return?
hint: The step `3 * pow3(n - 1)` is right if `pow3(n - 1)` is right, so the base case must be the problem.
hint: Anything to the power 0 is `1`, so the base case should return `1`.
`pow3(n)` should return 3 to the power `n`, so `pow3(3)` is `27`. It returns the wrong answers. Fix it.

~~~starter
static int pow3(int n) {   // requires n >= 0
    if (n == 0) return 0;
    return 3 * pow3(n - 1);
}
~~~
~~~check
Check.check("pow3(0)", 1, () -> pow3(0));
Check.check("pow3(1)", 3, () -> pow3(1));
Check.check("pow3(3)", 27, () -> pow3(3));
~~~
~~~solution
static int pow3(int n) {
    if (n == 0) return 1;
    return 3 * pow3(n - 1);
}
~~~
```

```code
title: Wrong step
hint: Try `maxDigit(29)` by hand. The base case handles `2` and `9` correctly, so look at how they are combined.
hint: The method adds the last digit to the biggest of the rest. You want the bigger of the two digits instead.
hint: Use `Math.max(n % 10, maxDigit(n / 10))`.
`maxDigit(n)` should return the largest digit of `n`, so `maxDigit(2917)` is `9`. Its base case is right, but the step combines the answers wrongly. Fix the step.

~~~starter
static int maxDigit(int n) {   // requires n >= 0
    if (n < 10) return n;      // one digit: it is the biggest
    return n % 10 + maxDigit(n / 10);
}
~~~
~~~check
Check.check("maxDigit(7)", 7, () -> maxDigit(7));
Check.check("maxDigit(29)", 9, () -> maxDigit(29));
Check.check("maxDigit(2917)", 9, () -> maxDigit(2917));
Check.check("maxDigit(5000)", 5, () -> maxDigit(5000));
~~~
~~~solution
static int maxDigit(int n) {
    if (n < 10) return n;
    return Math.max(n % 10, maxDigit(n / 10));
}
~~~
```

## Step 5: Put it together

Here is a method to write from a spec. The recursive call halves the number each time (`n / 2` throws away the remainder, so `7 / 2` is `3`). Then you explain why it stops.

```code
title: Count the halvings
hint: Check the base case first: `log2(1)` is `0`, because `1` needs no halving.
hint: For a bigger `n`, one halving gives `n / 2`, and you add 1 for the halving you just did.
hint: `return 1 + log2(n / 2);`
Write `static int log2(int n)`. It returns how many times you can halve `n` (with `n / 2`) before it reaches `1`.

For example, `log2(8)` is `3` (8, 4, 2, 1), and `log2(10)` is `3` (10, 5, 2, 1).

~~~starter
static int log2(int n) {   // requires n >= 1
    return 0;
}
~~~
~~~check
Check.check("log2(1)", 0, () -> log2(1));
Check.check("log2(2)", 1, () -> log2(2));
Check.check("log2(8)", 3, () -> log2(8));
Check.check("log2(10)", 3, () -> log2(10));
Check.check("log2(1000000)", 19, () -> log2(1000000));
~~~
~~~solution
static int log2(int n) {
    if (n == 1) return 0;
    return 1 + log2(n / 2);
}
~~~
```

```quiz
Why does `log2` stop, for every `n >= 1`?

- [ ] Because it has a base case, `n == 1`. :: That is the misconception from Step 1. A base case only helps if every call gets closer to it.
- [ ] Because `n / 2` is smaller than `n`, so `n` eventually reaches 0. :: `n` does not go down to 0. It stops at 1, because `n / 2` is never below 1 when `n >= 2`, and the call with `n == 1` is the base case.
- [x] Because `n` is at least 1 on every call and `n / 2` is smaller than `n` whenever `n >= 2`, so `n` must reach 1.
- [ ] Because 1 + `log2(n / 2)` is a bigger number than `log2(n / 2)`. :: That describes the return value, not the input. Termination is about the input getting smaller.

> The measure is `n`. It stays at 1 or more (halving `n >= 2` gives at least 1), and it gets strictly smaller when `n >= 2`. So it must reach the base case `n == 1`. If `n` could be 0, `0 / 2` would stay `0` and the calls would never stop, which is why the spec says `requires n >= 1`.
```

## Recap

- A base case is not enough. Every recursive call must also get closer to it, or you get a `StackOverflowError`.
- To show a method stops, name a **measure**: a whole number that never goes below its lowest value and gets smaller on every call.
- To show it is right, use **induction**: check the base case, then assume the smaller call is right and check that one step builds the right answer.
- When a recursive method gives wrong answers, test the smallest inputs. A wrong base case ruins everything; a wrong step combines good smaller answers badly.
