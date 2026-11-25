# Recursion

A **recursive** method solves a problem by calling itself on a smaller version of the same problem. Some problems that are messy with loops (trees, nested folders, searching by halves) become a few clear lines with recursion. It is also the foundation for recursive datatypes in the next lesson, and the quiz always has recursion questions.

**By the end of this lesson you can:**

- write a recursive method with a base case and a recursive step
- trace a recursive call by hand, frame by frame
- spot recursion that never stops, and fix it
- explain why naive Fibonacci is slow, and fix it with memoization
- use helper methods and "halve the problem" recursion (binary search, fast power)

```video
k-7jJP7QFEM | Recursion: writing recursive methods · Coding with John · 11 min
cum3OrpURzc | Fibonacci with recursion, and the fast version · Coding with John · 15 min
```

Start with an example. Here is a method that adds up a linked list of numbers (each `Node` has an `int value` and a `Node next`, and the last node's `next` is `null`). There is no loop:

```java
int sumNodes(Node node) {
    if (node == null) return 0;                  // nothing left
    return node.value + sumNodes(node.next);     // this value + the sum of the rest
}
```

It works because of one trick: **pretend the recursive call already works.** If `sumNodes(node.next)` correctly sums the rest of the list, then adding `node.value` gives the sum of the whole list. You only have to get one step and the stopping point right.

This is the same idea as **mathematical induction**: show it works for the smallest case, and show that if it works for a smaller case, it works for the next one.

## 1. The two parts of every recursive method

1. **Base case**: an input small enough to answer directly, with no recursive call.
2. **Recursive step**: make the problem smaller, call yourself on the smaller problem, then combine.

```java
int sumDigits(int n) {               // requires n >= 0
    if (n < 10) return n;            // base case: one digit
    return n % 10 + sumDigits(n / 10);   // last digit + digits of the rest
}
```

`n % 10` is the last digit. `n / 10` drops the last digit. Each call has fewer digits, so it must reach one digit eventually.

## 2. What the computer actually does

Every call gets its own **frame** on the call stack, holding its own copy of `n`. A call waits until the call it made returns.

```text
sumDigits(907)  waits for  sumDigits(90)        n = 907
  sumDigits(90)  waits for  sumDigits(9)        n = 90
    sumDigits(9)  returns 9                     base case
  sumDigits(90)  returns 0 + 9 = 9
sumDigits(907)  returns 7 + 9 = 16
```

The work happens on the way back up. That is why the base case's answer matters: everything is built on top of it.

```quiz
What does `f(4)` return?

~~~java
int f(int n) {
    if (n == 0) return 1;
    return 2 * f(n - 1);
}
~~~
= 16
> f(0) = 1, f(1) = 2, f(2) = 4, f(3) = 8, f(4) = 16. It computes 2 to the n. Trace from the base case up.
```

```quiz
What does `g(3)` print?

~~~java
void g(int n) {
    if (n == 0) return;
    g(n - 1);
    System.out.print(n);
}
~~~
= 123
> The print comes *after* the recursive call, so it runs on the way back up. g(3) first calls g(2), which calls g(1), which calls g(0) and returns. Then g(1) prints 1, g(2) prints 2, g(3) prints 3. Move the print above the call and you get 321.
```

## 3. Having a base case is not enough

Every call has to get *closer* to the base case. This has a base case and still never stops for odd `n`:

```java
int half(int n) {
    if (n == 0) return 0;
    return 1 + half(n - 2);     // 3, 1, -1, -3, ... skips 0 forever
}
```

Each call adds a frame. With no end, the stack runs out and Java throws `StackOverflowError`. A common misconception is "if there is a base case, it terminates". It only terminates if every call is guaranteed to reach the base case.

```quiz
Which call never finishes?

~~~java
int count(int n) {
    if (n == 1) return 1;
    return 1 + count(n / 2);
}
~~~
- [x] `count(0)`
- [ ] `count(1)`
- [ ] `count(7)`
- [ ] `count(1024)`
> For n >= 1, halving with `/` always lands on 1 eventually (7, 3, 1). But 0 / 2 is 0, so `count(0)` calls `count(0)` forever and overflows the stack. The fix is to make the base case `n <= 1`, or to state `requires n >= 1` in the spec.
```

## 4. Too many calls: Fibonacci

```java
long fib(int n) {
    if (n <= 1) return n;
    return fib(n - 1) + fib(n - 2);
}
```

This is correct but slow. `fib(5)` calls `fib(4)` and `fib(3)`, and `fib(4)` calls `fib(3)` *again*. The calls form a tree that roughly doubles at every level. `fib(50)` makes billions of calls.

The fix is **memoization**: save each answer the first time and look it up after that.

```java
private static final Map<Integer, Long> memo = new HashMap<>();

long fib(int n) {
    if (n <= 1) return n;
    if (memo.containsKey(n)) return memo.get(n);   // already know it
    long answer = fib(n - 1) + fib(n - 2);
    memo.put(n, answer);
    return answer;
}
```

Now each `n` is computed once.

### Lecture example: the AABBB language

In the AABBB language, every word is made of the blocks `AA` and `BBB`, in any order. How many words have length `n`?

| n | words | count |
| --- | --- | --- |
| 2 | AA | 1 |
| 3 | BBB | 1 |
| 4 | AAAA | 1 |
| 5 | AABBB, BBBAA | 2 |
| 7 | AABBBAA, BBBAAAA, AAAABBB | 3 |

The recursive step: every word starts with either `AA` (then any word of length `n - 2` follows) or `BBB` (then any word of length `n - 3` follows). So `count(n) = count(n - 2) + count(n - 3)`. The lecture's spec says there are **no** words of length 0 or 1, so the base cases are `count(0) = count(1) = 0` and `count(2) = count(3) = 1`.

```quiz
Using `count(n) = count(n - 2) + count(n - 3)` with `count(0) = count(1) = 0`, `count(2) = count(3) = 1`, what is `count(10)`?
= 7
> count(4) = count(2) + count(1) = 1. count(5) = count(3) + count(2) = 2. count(6) = count(4) + count(3) = 2. count(7) = count(5) + count(4) = 3. count(8) = count(6) + count(5) = 4. count(10) = count(8) + count(7) = 4 + 3 = 7. Check by hand: AAAAAAAAAA (five AAs) plus the 6 ways to order two AAs and two BBBs.
```

Watch the base cases when you reuse an example. The tilings exercise below has the same shape of recursive step, but its spec says the empty strip has exactly **one** tiling, `tilings(0) = 1`. Same recursive step, different base case, because the spec is different. Always read the spec.

### Recursion on a string

Make the string shorter by one character each call. `s.substring(1)` is everything after the first character; `s.charAt(0)` is the first character.

```java
String reverse(String s) {
    if (s.isEmpty()) return "";                       // base case
    return reverse(s.substring(1)) + s.charAt(0);     // reverse the rest, put the first char last
}
```

`s.substring(1, s.length() - 1)` drops both the first and the last character, which is the move you need for palindromes.

```quiz
Without memoization, how many times is `fib(1)` called while computing `fib(4)`?
= 3
> fib(4) = fib(3) + fib(2). fib(3) = fib(2) + fib(1). Each fib(2) = fib(1) + fib(0). So fib(1) appears once directly under fib(3) and once under each of the two fib(2) calls: 3 times. Draw the call tree; that is the reliable way to count.
```

## 5. Making the problem half as big

Some problems shrink by half instead of by one. That gives about log2(n) calls instead of n.

**Binary search** on a sorted array looks at the middle, then searches only the half that could contain `x`. It needs a helper with the range as extra parameters:

```java
int indexOf(int[] a, int x) { return indexOf(a, x, 0, a.length); }   // public: what the client calls

int indexOf(int[] a, int x, int lo, int hi) {   // search a[lo .. hi)
    if (lo >= hi) return -1;                    // empty range
    int mid = (lo + hi) / 2;
    if (a[mid] == x) return mid;
    if (x < a[mid]) return indexOf(a, x, lo, mid);
    return indexOf(a, x, mid + 1, hi);
}
```

Adding parameters in a helper is the standard move whenever the recursion needs more information than the original method's parameters give you.

**Fast power**: x^n = (x^(n/2))^2, times one more x if n is odd. Compute `x^(n/2)` **once** and square it. Calling `power(x, n/2) * power(x, n/2)` makes two calls per level, which adds up to about 2n calls: slower than a plain loop.

```quiz
How many calls does binary search make, at most, on a sorted array of 1,000,000 elements?
- [ ] About 1,000,000
- [ ] About 500,000
- [x] About 20
- [ ] About 1,000
> Each call halves the range. 2^20 is about a million, so about 20 halvings reach an empty range. A recursion that only shrinks by one would need a million frames and overflow the stack.
```

## 6. Lecture example: the height of a binary tree

A binary tree is a set of nodes where each node has at most two children. Its **height** (counted in edges) is the length of the longest path from the root down to a leaf. Recursion fits trees perfectly, because each child is the root of a smaller tree:

```java
int height(TreeNode node) {                       // requires node != null
    if (node.left == null && node.right == null) return 0;   // a leaf: no edges below
    if (node.left == null) return 1 + height(node.right);
    if (node.right == null) return 1 + height(node.left);
    return 1 + Math.max(height(node.left), height(node.right));
}
```

You will see much more of this in the next lesson.

```quiz
A tree has root R. R's children are A and B. A has one child, C. B has no children. What is `height(R)`?
= 2
> height(C) = 0 (leaf), height(A) = 1 + 0 = 1, height(B) = 0 (leaf), height(R) = 1 + max(1, 0) = 2. The longest path is R → A → C, which has 2 edges.
```

## Recap

- Every recursive method has a **base case** (answer directly) and a **recursive step** (shrink the problem, call yourself, combine).
- Trust the recursive call: assume it works on the smaller input, and check that your step builds the right answer from it.
- Each call has its own frame. Work done after the recursive call happens on the way back up.
- A base case is not enough: every call must get closer to it, or you get `StackOverflowError`.
- Two recursive calls per step (naive Fibonacci) can blow up exponentially. **Memoization** stores answers so each input is computed once.
- Use a **helper** with extra parameters when you need more information (like a range `lo, hi`).
- Halving the problem (binary search, fast power) needs only about log₂(n) calls. Make the half-size call **once**.

## Your turn

These are new problems, not the examples above, but each one uses an example's idea: `countDigit` is like `sumDigits`, `lowerBound` is binary search with a twist (duplicates are allowed and you want the *first* position), `isPalindrome` uses `substring`.

No loops allowed in this file; the grading tests check. They also run `lowerBound` on a million elements, `power` with n = 2,147,483,647 under 0.2 seconds, and `tilings(120)`, so you need binary search, the halving trick with a single call, and memoization.

For `tilings`: the first tile is either a 2 or a 3. That gives you the recursive step. Think carefully about what to return when exactly 0 is left, and when you go below 0.

```exercise
title: Five recursive methods
file: src/main/java/practice/recursion/Recur.java
smoke: practice.recursion.RecurSmokeTest
grade: practice.recursion.RecurGradeTest
solution: solutions/Recur.java
```
