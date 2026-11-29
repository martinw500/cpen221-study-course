# Too many calls, and halving the problem

```video
cum3OrpURzc | Fibonacci Series In Java With Recursion - Full Tutorial (FAST Algorithm) · Coding with John · 15 min
```

This lesson is about one question: how many calls does a recursive method make? By the end you can explain why two recursive calls per step can make a method very slow, cut the calls down by remembering answers (memoization), and cut a problem in half each call so that very few calls are needed.

## Step 1: Fibonacci and the call explosion

The **Fibonacci numbers** start `0, 1, 1, 2, 3, 5, 8, 13, ...`. Each one is the sum of the two before it: `F(0) = 0`, `F(1) = 1`, and `F(n) = F(n-1) + F(n-2)`. That formula is already a recursive method:

```java
static long fib(int n) {
    if (n <= 1) return n;                 // base cases: fib(0) = 0, fib(1) = 1
    return fib(n - 1) + fib(n - 2);       // two recursive calls
}
```

It is correct, but each call makes **two** more calls, and many of them repeat work. Here is every call that `fib(5)` makes:

```text
                         fib(5)
                   /              \
             fib(4)                fib(3)
            /      \              /      \
        fib(3)    fib(2)       fib(2)    fib(1)
        /   \     /   \        /   \
    fib(2) fib(1) fib(1) fib(0) fib(1) fib(0)
    /   \
fib(1) fib(0)
```

`fib(3)` is worked out twice, `fib(2)` three times, and so on. Going from `fib(5)` to `fib(6)` almost doubles the calls. The number of calls grows **exponentially** (it multiplies by about the same amount each time `n` goes up by 1): `fib(50)` makes about 40 billion calls, and `fib(60)` would take hours.

```quiz
In the call tree above for `fib(5)`, how many times is `fib(2)` called?

= 3
hint: Look along every row of the tree, not only the bottom one. `fib(2)` appears at more than one depth.

> `fib(2)` appears three times: as the right child of `fib(4)`, as the left child of the `fib(3)` under `fib(4)`, and as the left child of the `fib(3)` under `fib(5)`. Each time it works out the same answer, 1.
```

```code
title: Count the calls
hint: Every call counts as 1 itself. For `n <= 1` there are no more calls, so the answer is `1`.
hint: For larger `n`, the calls are this one, plus all the calls made by `fib(n - 1)`, plus all made by `fib(n - 2)`.
hint: `return 1 + calls(n - 1) + calls(n - 2);`
Write `static int calls(int n)` that returns how many calls (including the first one) the slow `fib(n)` above makes.

For example, `calls(1)` is `1` and `calls(2)` is `3`: `fib(2)`, `fib(1)` and `fib(0)`.

~~~starter
static int calls(int n) {
    return 0;
}
~~~
~~~check
Check.check("calls(0)", 1, () -> calls(0));
Check.check("calls(2)", 3, () -> calls(2));
Check.check("calls(5)", 15, () -> calls(5));
Check.check("calls(20)", 21891, () -> calls(20));
~~~
~~~solution
static int calls(int n) {
    if (n <= 1) return 1;
    return 1 + calls(n - 1) + calls(n - 2);
}
~~~
```

## Step 2: Memoization

The fix is to stop repeating work. **Memoization** means saving each answer the first time you compute it, and looking it up whenever the same input comes again. A `Map<Integer, Long>` fits: the key is `n`, the value is `fib(n)`.

```java
static long fib(int n) {
    return fib(n, new HashMap<>());       // start with an empty memo
}

static long fib(int n, Map<Integer, Long> memo) {
    if (n <= 1) return n;
    if (memo.containsKey(n)) return memo.get(n);        // already known: no calls
    long answer = fib(n - 1, memo) + fib(n - 2, memo);
    memo.put(n, answer);                                // remember it
    return answer;
}
```

The same `memo` goes into every call. The first time, `fib(3)` is worked out and stored. The second time, the line with `containsKey` returns the stored answer at once. Each `n` is worked out once, so only about `2n` calls are made instead of billions. The second method is a **helper**: it takes an extra parameter, the memo, that the caller of `fib(n)` does not need to know about.

```quiz
With memoization, `fib(10)` is computed. How many times does the line `memo.put(n, answer)` run?

= 9
hint: `memo.put` runs once each time an answer is worked out for the first time. Which values of `n` never reach that line?
hint: `n = 0` and `n = 1` return at the base case. Count the values from 2 to 10.

> A put happens once for each `n` from 2 to 10, because `n <= 1` returns before reaching it, and each `n` is only worked out once. That is 9 values: 2, 3, ..., 10.
```

```code
title: Memoize the tribonacci numbers
hint: Look at how `fib(n, memo)` above checks the memo before doing any work.
hint: First `if (memo.containsKey(n)) return memo.get(n);`. After you compute the answer, `memo.put(n, answer);` and return it.
hint: Compute `long answer = trib(n - 1, memo) + trib(n - 2, memo) + trib(n - 3, memo);`, store it, and return it.
The **tribonacci** numbers add the previous **three**: `T(0) = 0`, `T(1) = 0`, `T(2) = 1`, and `T(n) = T(n-1) + T(n-2) + T(n-3)`. So the sequence is `0, 0, 1, 1, 2, 4, 7, 13, ...`.

The method below is correct but makes three calls per step, so it is far too slow for `trib(60)`. Add the memo.

~~~starter
import java.util.*;

static long trib(int n) {
    return trib(n, new HashMap<>());
}

static long trib(int n, Map<Integer, Long> memo) {
    if (n <= 1) return 0;
    if (n == 2) return 1;
    return trib(n - 1, memo) + trib(n - 2, memo) + trib(n - 3, memo);
}
~~~
~~~check
Check.check("trib(2)", 1L, () -> trib(2));
Check.check("trib(7)", 13L, () -> trib(7));
Check.check("trib(10)", 81L, () -> trib(10));
Check.check("trib(60)", 1383410902447554L, () -> trib(60));
~~~
~~~solution
import java.util.*;

static long trib(int n) {
    return trib(n, new HashMap<>());
}

static long trib(int n, Map<Integer, Long> memo) {
    if (n <= 1) return 0;
    if (n == 2) return 1;
    if (memo.containsKey(n)) return memo.get(n);
    long answer = trib(n - 1, memo) + trib(n - 2, memo) + trib(n - 3, memo);
    memo.put(n, answer);
    return answer;
}
~~~
```

## Step 3: Turning recursion into a loop

Look again at what the memoized `fib` really needs: `fib(n)` only uses the two answers just before it. So you can compute each number from the pair before it, sliding the pair along `n` times. That is a loop, with no recursion and no memo:

```java
static long fib(int n) {
    long a = 0;                  // fib(0)
    long b = 1;                  // fib(1)
    for (int i = 0; i < n; i++) {
        long next = a + b;       // the next number
        a = b;                   // slide the pair along by one
        b = next;
    }
    return a;
}
```

Any recursive method can be rewritten as a loop. Sometimes the loop is just as clear, and it never overflows the stack. For trees and nested folders, recursion is usually much clearer, which is why you keep both tools.

```code
title: Tribonacci with a loop
hint: Keep three variables: the last three numbers. Start them at `T(0) = 0`, `T(1) = 0`, `T(2) = 1`.
hint: Each time round, the new number is `a + b + c`. Then slide the three along: `a` takes `b`, `b` takes `c`, `c` takes the new number.
hint: `for (int i = 0; i < n; i++) { long next = a + b + c; a = b; b = c; c = next; }` then `return a;`
Write `static long tribLoop(int n)` that returns the tribonacci number `T(n)` with a loop and no recursion. Recall `T(0) = 0`, `T(1) = 0`, `T(2) = 1`, and `T(n) = T(n-1) + T(n-2) + T(n-3)`.

For example, `tribLoop(7)` is `13`.

~~~starter
static long tribLoop(int n) {
    return 0;
}
~~~
~~~check
Check.check("tribLoop(0)", 0L, () -> tribLoop(0));
Check.check("tribLoop(2)", 1L, () -> tribLoop(2));
Check.check("tribLoop(7)", 13L, () -> tribLoop(7));
Check.check("tribLoop(60)", 1383410902447554L, () -> tribLoop(60));
~~~
~~~solution
static long tribLoop(int n) {
    long a = 0;
    long b = 0;
    long c = 1;
    for (int i = 0; i < n; i++) {
        long next = a + b + c;
        a = b;
        b = c;
        c = next;
    }
    return a;
}
~~~
```

```quiz
A loop version of `fib` only needs two variables, while the memoized recursive version stores `n` answers in a map. Why can the loop get away with two?

- [ ] Because loops are faster than recursion. :: Speed is not the reason. The loop can forget old answers because of what `fib(n)` needs.
- [x] Because `fib(n)` only uses the two answers just before it, so older answers are never needed again.
- [ ] Because the loop stores its answers on the call stack. :: A loop makes no calls, so it has no extra frames.
- [ ] Because the loop skips `fib(0)` and `fib(1)`. :: It needs them as its starting values.

> Each step only needs `fib(n-1)` and `fib(n-2)`. Once `fib(n)` is computed, `fib(n-2)` is never used again, so the loop overwrites it. The memoized version keeps everything because it does not know which answers will be asked for again.
```

## Step 4: Halving the problem

Some problems shrink by **half** instead of by one. Then about `log2(n)` calls are enough: 1,000,000 needs only about 20 halvings. Two classic examples:

**Fast power.** To compute `x` to the power `n`: if `n` is even, `x^n = (x^(n/2))^2`. If `n` is odd, it is one more `x` on top. Compute `power(x, n / 2)` **once**, save it, and square it. Calling it twice would make two calls per level and lose the whole benefit.

```java
static double power(double x, int n) {          // requires n >= 0
    if (n == 0) return 1;
    double half = power(x, n / 2);               // one call: half the size
    if (n % 2 == 0) return half * half;
    return half * half * x;
}
```

**Binary search** looks at the middle of a sorted array and then searches only the half that could hold the target, so it too halves the range each call.

```quiz
`power(x, 16)` is computed with the fast method above (base case `n == 0`). How many calls to `power` are made in total, counting the first one?

= 6
hint: Write down the `n` of each call: 16, then 8, and so on. Do not forget the base case call.

> The values of `n` are 16, 8, 4, 2, 1, 0. That is 6 calls, because each call makes one call on `n / 2` and the last one is the base case. Doubling `n` to 32 adds only one more call.
```

Here is a guessing game that halves. You think of a secret number from `lo` to `hi`. The guesser always guesses the middle, `(lo + hi) / 2`. If the guess is too high, the secret is in the lower half. If it is too low, it is in the upper half.

```code
title: Count the guesses
hint: The middle guess is `mid = (lo + hi) / 2`. If `mid == secret`, that took 1 guess.
hint: If `secret < mid`, search `lo .. mid - 1`. Otherwise search `mid + 1 .. hi`. Add this guess (1) to the answer from the smaller range.
hint: `return 1 + guesses(lo, mid - 1, secret);` for the lower half, and `return 1 + guesses(mid + 1, hi, secret);` for the upper half.
Write `static int guesses(int lo, int hi, int secret)` that returns how many guesses the middle-guessing player needs. The secret is always between `lo` and `hi`.

For example, `guesses(1, 100, 50)` is `1`, because the first guess is `(1 + 100) / 2 = 50`.

~~~starter
static int guesses(int lo, int hi, int secret) {   // requires lo <= secret <= hi
    return 0;
}
~~~
~~~check
Check.check("guesses(1, 100, 50)", 1, () -> guesses(1, 100, 50));
Check.check("guesses(1, 1, 1)", 1, () -> guesses(1, 1, 1));
Check.check("guesses(1, 100, 37)", 3, () -> guesses(1, 100, 37));
Check.check("guesses(1, 100, 1)", 6, () -> guesses(1, 100, 1));
Check.check("guesses(1, 1000, 1000)", 10, () -> guesses(1, 1000, 1000));
~~~
~~~solution
static int guesses(int lo, int hi, int secret) {
    int mid = (lo + hi) / 2;
    if (mid == secret) return 1;
    if (secret < mid) return 1 + guesses(lo, mid - 1, secret);
    return 1 + guesses(mid + 1, hi, secret);
}
~~~
```

```quiz
Which version of fast power is **not** fast?

- [ ] `double half = power(x, n / 2); return half * half;` :: One call on half the size per level, so about `log2(n)` calls.
- [x] `return power(x, n / 2) * power(x, n / 2);`
- [ ] `double half = power(x, n / 2); if (n % 2 == 0) return half * half; return half * half * x;` :: Still one call on half the size per level, so about `log2(n)` calls.

> Two calls on `n / 2` per level means the number of calls doubles while `n` halves. After `log2(n)` levels that is about `n` calls, no better than a loop. Saving the half in a variable makes it one call per level.
```

## Step 5: Put it together

Write the fast Fibonacci yourself. You are free to choose the helper's shape. The checks include `fib(60)` and `fib(90)`: the plain recursive version would need trillions of calls and time out.

```code
title: A fast Fibonacci
hint: Make a helper `fib(int n, Map<Integer, Long> memo)` like the one in Step 2, and let `fib(n)` call it with `new HashMap<>()`.
hint: In the helper, the base case is `n <= 1` returning `n`, then look in the memo, then compute and store.
hint: `if (memo.containsKey(n)) return memo.get(n);` then `long answer = fib(n - 1, memo) + fib(n - 2, memo);` `memo.put(n, answer);` `return answer;`
Write `static long fib(int n)` that returns the n-th Fibonacci number (`fib(0)` is `0`, `fib(1)` is `1`) using recursion and memoization.

~~~starter
import java.util.*;

static long fib(int n) {
    if (n <= 1) return n;
    return fib(n - 1) + fib(n - 2);
}
~~~
~~~check
Check.check("fib(0)", 0L, () -> fib(0));
Check.check("fib(1)", 1L, () -> fib(1));
Check.check("fib(10)", 55L, () -> fib(10));
Check.check("fib(60)", 1548008755920L, () -> fib(60));
Check.check("fib(90)", 2880067194370816120L, () -> fib(90));
~~~
~~~solution
import java.util.*;

static long fib(int n) {
    return fib(n, new HashMap<>());
}

static long fib(int n, Map<Integer, Long> memo) {
    if (n <= 1) return n;
    if (memo.containsKey(n)) return memo.get(n);
    long answer = fib(n - 1, memo) + fib(n - 2, memo);
    memo.put(n, answer);
    return answer;
}
~~~
```

The same pattern works for any recurrence. Try one more: the **Lucas numbers** start from different values.

```code
title: Memoize the Lucas numbers
hint: Copy the shape of your fast `fib`: a helper with a `Map<Integer, Long>`.
hint: The base cases are `lucas(0) = 2` and `lucas(1) = 1`. Everything else is the sum of the previous two.
hint: Look in the memo first, then compute `lucas(n - 1, memo) + lucas(n - 2, memo)`, store it and return it.
Write `static long lucas(int n)`. `lucas(0)` is `2`, `lucas(1)` is `1`, and `lucas(n)` is `lucas(n - 1) + lucas(n - 2)`. It must be fast: `lucas(80)` needs a memo.

~~~starter
import java.util.*;

static long lucas(int n) {
    if (n == 0) return 2;
    if (n == 1) return 1;
    return lucas(n - 1) + lucas(n - 2);
}
~~~
~~~check
Check.check("lucas(0)", 2L, () -> lucas(0));
Check.check("lucas(5)", 11L, () -> lucas(5));
Check.check("lucas(50)", 28143753123L, () -> lucas(50));
Check.check("lucas(80)", 52361396397820127L, () -> lucas(80));
~~~
~~~solution
import java.util.*;

static long lucas(int n) {
    return lucas(n, new HashMap<>());
}

static long lucas(int n, Map<Integer, Long> memo) {
    if (n == 0) return 2;
    if (n == 1) return 1;
    if (memo.containsKey(n)) return memo.get(n);
    long answer = lucas(n - 1, memo) + lucas(n - 2, memo);
    memo.put(n, answer);
    return answer;
}
~~~
```

## Recap

- Two recursive calls per step can make the number of calls grow exponentially, because the same smaller calls are repeated.
- **Memoization** saves each answer in a map and looks it up first, so each input is worked out once.
- A recursive method can be rewritten as a loop. When the answer only needs the last few values, the loop needs only a few variables.
- Halving the problem each call, with a **single** recursive call, needs only about `log2(n)` calls (fast power, binary search).
