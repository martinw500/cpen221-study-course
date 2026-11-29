# Course practice: recursion

This page collects questions from the course about recursion, then a few new ones. Each label says exactly what comes from the course and what is new. Use it after the four lessons of this unit.

## Based on Lecture 13: height of a binary tree

A **binary tree** is a connected set of nodes with no cycles, where each node has at most two children. *Height in edges* is the number of edges on the longest path from the root down to a leaf. A tree with one node has height 0. You will build these trees in the next unit.

```quiz
Based on Lecture 13, slide 26. The question is the lecture's: "Q: How can we calculate this (using recursion)? Base case(s)? Recursive step(s)?" The right option is the lecture's answer in its own words; the wrong options are new. Which method `H(node)` is right for the height in edges?

- [ ] If the node has no children, return 1. Otherwise return `H(child1) + H(child2)`. :: A leaf has no edges below it, so its height is 0, not 1. Adding the two children's heights mixes two paths together, but height follows only the longest one.
- [x] If the node has no children, return 0. If it has one child, return `1 + H(child)`. If it has two children, return `1 + max(H(child1), H(child2))`.
- [ ] If the node has no children, return 0. Otherwise return `1 + H(child1) + H(child2)`. :: The base case is right, but the step adds the heights of both children, which counts every node, not the longest path. Use the larger of the two.
- [ ] If the node has two children, return `max(H(child1), H(child2))`, with no `1 +`. :: Each step down is one edge. Without `1 +`, the heights of all the levels would be lost, and the answer would always be 0.

> A leaf is the base case, height 0. Every other node is one edge above its tallest child, so it returns `1 +` the larger child height. Only the longer path matters, which is why the answer uses `max`, not a sum.
```

## Based on Lecture 13: counting AABBB words, the smarter way

Slide 37, "Counting words Iteratively in a Smarter Way", says: "We can use the same idea of re-using smaller answers to have an efficient iterative implementation." Its loop fills an array from the smallest length up. It works because each answer only needs two earlier answers, `count(i - 2)` and `count(i - 3)`. The two tasks below are new wording for the slide's code and its last line.

```code
title: Count AABBB words with a loop
hint: Make a `long[]` of length `n + 1` and fill in the four base cases first: `0, 0, 1, 1`.
hint: Then loop `i` from `4` up to `n`: `words[i] = words[i - 2] + words[i - 3]`.
hint: Return `words[n]`. Handle `n < 4` first, because the array would be too short for the base cases.
Write `static long countWords(int n)` that returns the number of AABBB words of length `n` (made of `AA` and `BBB` blocks), using a loop and an array, not recursion. The slide's code starts with `// assume n > 3`; yours must also work for `0`, `1`, `2` and `3`, which have `0`, `0`, `1` and `1` words. Slide 28 gives two more answers to check against: `12` words of length 12, and `128801` of length 45.

~~~starter
static long countWords(int n) {
    return 0;
}
~~~
~~~check
Check.check("countWords(0)", 0L, () -> countWords(0));
Check.check("countWords(3)", 1L, () -> countWords(3));
Check.check("countWords(7)", 3L, () -> countWords(7));
Check.check("countWords(10)", 7L, () -> countWords(10));
Check.check("countWords(12)", 12L, () -> countWords(12));
Check.check("countWords(45)", 128801L, () -> countWords(45));
Check.check("countWords(90)", 40315615410L, () -> countWords(90));
~~~
~~~solution
static long countWords(int n) {
    if (n < 2) return 0;
    if (n < 4) return 1;
    long[] words = new long[n + 1];
    words[2] = 1;
    words[3] = 1;
    for (int i = 4; i <= n; i++) {
        words[i] = words[i - 2] + words[i - 3];
    }
    return words[n];
}
~~~
```

The slide ends: "You don't even need an array of length n+1 (think of the iterative implementation of Fibonacci)." Each step only looks back three places, so three variables are enough, like `tribLoop` in the lesson on too many calls.

```code
title: Count AABBB words with three variables
hint: Handle `n < 4` first, as before. Then start three variables at the answers for lengths 1, 2 and 3: `0`, `1`, `1`.
hint: If `a`, `b`, `c` hold the answers for lengths `i - 3`, `i - 2`, `i - 1`, then the answer for length `i` is `a + b`. Then slide them along: `a = b; b = c; c = next;`
hint: `long a = 0; long b = 1; long c = 1;` then `for (int i = 4; i <= n; i++) { long next = a + b; a = b; b = c; c = next; }` and `return c;`
Write `static long countWords(int n)` again, with a loop and no array: keep only the last three answers.

~~~starter
static long countWords(int n) {
    return 0;
}
~~~
~~~check
Check.check("countWords(1)", 0L, () -> countWords(1));
Check.check("countWords(3)", 1L, () -> countWords(3));
Check.check("countWords(4)", 1L, () -> countWords(4));
Check.check("countWords(12)", 12L, () -> countWords(12));
Check.check("countWords(45)", 128801L, () -> countWords(45));
Check.check("countWords(90)", 40315615410L, () -> countWords(90));
~~~
~~~solution
static long countWords(int n) {
    if (n < 2) return 0;
    if (n < 4) return 1;
    long a = 0;   // length i - 3
    long b = 1;   // length i - 2
    long c = 1;   // length i - 1
    for (int i = 4; i <= n; i++) {
        long next = a + b;
        a = b;
        b = c;
        c = next;
    }
    return c;
}
~~~
```

## From the textbook: what counts as a termination argument

The textbook's practice section on recursion ends with a rule for reviewing recursive code: "Check all cases against the datatype declaration, identify the exact measure used for termination, and test the smallest value in every case. Reject an explanation that only says the method 'eventually reaches the base case.'"

Here is that rule applied to a new method (the method and question are new, not from the textbook):

```quiz
Here is a method.

~~~java
static int depth(int n) {   // requires n >= 0
    if (n <= 2) return 0;
    return 1 + depth(n / 3);
}
~~~

Which explanation of why it stops would the textbook accept?

- [ ] It has a base case, `n <= 2`, so it eventually reaches it. :: This is the explanation the textbook says to reject. It does not say why the calls reach the base case.
- [ ] `n` keeps getting smaller, so it will stop at some point. :: This is close to a measure but too loose: it does not say what stops the shrinking. "Smaller" needs a lowest value.
- [x] The measure is `n`. It is never below 0, and for `n >= 3`, `n / 3` is strictly less than `n`, so `n` falls until `n <= 2`, which is the base case.
- [ ] It returns a number for every `n`, so it stops. :: Returning a number is the goal, not a reason. A method that never stops never returns anything.

> A good argument names the exact measure (`n`), its lowest value (0, because of `requires n >= 0`), and shows it strictly decreases on every recursive call (`n / 3 < n` once `n >= 3`).
```

## New: loops, stopping and counting

```code
title: Recursion into a loop
hint: `n % 2` is the last binary digit and `n / 2` drops it, just as in the recursive version. A loop can do the same two things.
hint: The recursive version puts each digit **after** the answer for `n / 2`. In a loop you find the last digit first, so put each new digit at the **front**: `s = (n % 2) + s;`
hint: `if (n == 0) return "0"; String s = ""; while (n > 0) { s = (n % 2) + s; n = n / 2; } return s;`
New question. A number in **binary** is written with only the digits 0 and 1: 1, 10, 11, 100 count one, two, three, four. `n % 2` is the last binary digit of `n`, and `n / 2` drops that digit. This recursive method writes `n` in binary:

~~~java
static String binary(int n) {     // requires n >= 0
    if (n < 2) return "" + n;     // 0 or 1: one digit
    return binary(n / 2) + n % 2;
}
~~~

For example, `binary(6)` is `"110"`. Write `static String binaryLoop(int n)` that returns the same answers using a loop and no recursion.

~~~starter
static String binaryLoop(int n) {   // requires n >= 0
    return "";
}
~~~
~~~check
Check.check("binaryLoop(0)", "0", () -> binaryLoop(0));
Check.check("binaryLoop(1)", "1", () -> binaryLoop(1));
Check.check("binaryLoop(6)", "110", () -> binaryLoop(6));
Check.check("binaryLoop(37)", "100101", () -> binaryLoop(37));
Check.check("binaryLoop(1024)", "10000000000", () -> binaryLoop(1024));
~~~
~~~solution
static String binaryLoop(int n) {
    if (n == 0) return "0";
    String s = "";
    while (n > 0) {
        s = (n % 2) + s;
        n = n / 2;
    }
    return s;
}
~~~
```

```quiz
New question. Each method has a base case. Which of these calls never stop? (Pick all that never stop.)

~~~java
static int up(int n)      { if (n >= 100) return 0;  return 1 + up(n + 1); }
static int down(int n)    { if (n == 0) return 0;    return 1 + down(n - 1); }
static int len(String s)  { if (s.isEmpty()) return 0; return 1 + len(s.substring(0)); }
static int third(int n)   { if (n <= 0) return 0;    return 1 + third(n - 3); }
~~~

- [ ] `up(5)` :: `n` goes up, but the base case is at the top: 5, 6, ..., 100. The measure is `100 - n`, which falls by 1 each call.
- [x] `down(-5)`
- [x] `len("abc")`
- [ ] `third(10)` :: 10, 7, 4, 1, -2. It jumps past 0, but `n <= 0` catches `-2`.

> `down(-5)` goes -6, -7, ... away from 0, so the distance to the base case grows (this is the textbook's own example in 9.9). `len("abc")` calls itself on `s.substring(0)`, which is the whole string again, so nothing gets smaller. Both run until the stack fills up and Java throws a `StackOverflowError`.
```

```code
title: Climbing stairs
hint: There is one way to climb 0 stairs (do nothing) and one way to climb 1 stair.
hint: To reach stair `n`, your last move was 1 step from `n - 1` or 2 steps from `n - 2`. Add the two counts.
hint: Use a `Map<Integer, Long>` memo like `fib`: `ways(n, memo)`. `return ways(n - 1, memo) + ways(n - 2, memo);` stored under `n`.
New question. You climb a staircase of `n` stairs taking 1 or 2 stairs at a time. Write `static long ways(int n)` that returns the number of different orders of steps that reach the top. For example, `ways(3)` is `3` (1+1+1, 1+2, 2+1) and `ways(0)` is `1`.

It must be fast: the checks include `ways(80)`.

~~~starter
import java.util.*;

static long ways(int n) {   // requires n >= 0
    return 0;
}
~~~
~~~check
Check.check("ways(0)", 1L, () -> ways(0));
Check.check("ways(1)", 1L, () -> ways(1));
Check.check("ways(3)", 3L, () -> ways(3));
Check.check("ways(5)", 8L, () -> ways(5));
Check.check("ways(80)", 37889062373143906L, () -> ways(80));
~~~
~~~solution
import java.util.*;

static long ways(int n) {
    return ways(n, new HashMap<>());
}

static long ways(int n, Map<Integer, Long> memo) {
    if (n <= 1) return 1;
    if (memo.containsKey(n)) return memo.get(n);
    long answer = ways(n - 1, memo) + ways(n - 2, memo);
    memo.put(n, answer);
    return answer;
}
~~~
```

```quiz
New question. Here is a method.

~~~java
static int g(int n) {
    if (n <= 1) return 1;
    return g(n - 1) + g(n - 2) + g(n - 3);
}
~~~

How many calls to `g` happen, including the first, when you run `g(3)`?

= 7
hint: Draw it: `g(3)` makes three calls. Which of them is not a base case?
hint: Only `g(2)` calls further, and it makes three more calls, all base cases. Add them all up, counting `g(3)` itself.

> `g(3)` calls `g(2)`, `g(1)` and `g(0)`. `g(2)` calls `g(1)`, `g(0)` and `g(-1)`, and all three of those are base cases. So the calls are: `g(3)`, `g(2)`, `g(1)`, `g(0)`, then under `g(2)`: `g(1)`, `g(0)`, `g(-1)`. That is 1 + 1 + 1 + 1 + 3 = 7.
```

```code
title: Greatest common divisor
hint: The base case is `b == 0`. Then `a` is the answer, because everything divides 0.
hint: The recursive step swaps and shrinks: the answer for `(a, b)` is the answer for `(b, a % b)`.
hint: `if (b == 0) return a; return gcd(b, a % b);`
New question. The **greatest common divisor** of `a` and `b` is the largest number that divides both. Euclid's method says: `gcd(a, 0)` is `a`, and for `b > 0`, `gcd(a, b)` is `gcd(b, a % b)`.

Write `static int gcd(int a, int b)`. For example, `gcd(12, 18)` is `6`.

~~~starter
static int gcd(int a, int b) {   // requires a >= 0, b >= 0, not both 0
    return 0;
}
~~~
~~~check
Check.check("gcd(12, 18)", 6, () -> gcd(12, 18));
Check.check("gcd(7, 0)", 7, () -> gcd(7, 0));
Check.check("gcd(0, 5)", 5, () -> gcd(0, 5));
Check.check("gcd(17, 5)", 1, () -> gcd(17, 5));
Check.check("gcd(1071, 462)", 21, () -> gcd(1071, 462));
~~~
~~~solution
static int gcd(int a, int b) {
    if (b == 0) return a;
    return gcd(b, a % b);
}
~~~
```

```quiz
New question. Which is the measure that shows `gcd` stops, for `a >= 0` and `b >= 0`?

- [ ] `a`, because `gcd` shrinks `a`. :: `a` is replaced by the old `b`, which can be bigger than `a`. For `gcd(5, 12)` the next call has `a = 12`.
- [x] `b`, because `a % b` is always less than `b`, so the second argument gets strictly smaller and stops at 0.
- [ ] `a + b`, because both numbers get smaller. :: Not on every call: `gcd(5, 12)` becomes `gcd(12, 5)`, and both sums are 17. A measure must get strictly smaller every time.
- [ ] There is no measure, because the arguments are swapped. :: Swapping does not matter. The second argument `a % b` is below `b` every time, and that is a measure.

> The second argument of the new call is `a % b`, which is always below `b`. A number that is never below 0 and strictly falls on every call must reach 0, which is the base case.
```
