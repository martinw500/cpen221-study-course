# Counting and choosing

```video
c3gP4YlQkdk | 0/1 Knapsack Problem Visually Explained · Hello Byte · 10 min
```

By the end of this lesson you can solve a counting problem or a choosing problem by splitting on the first decision, and write the recursive method that comes out of it.

## Step 1: Words made of blocks

The **AABBB language** is a made-up language from Lecture 13. Every word is built by gluing together blocks, and each block is either `AA` or `BBB`, in any order. So `AA`, `BBB`, `AAAA` and `AABBBAA` are words. `AAA` is not: `AA` and then a lone `A`. `ABBB` is not either.

The key idea for the whole lesson: **look at how a word starts.** A word starting with a block `AA` is that block, then a shorter word. A word starting with `BBB` is that block, then a shorter word. That gives a recursive method on strings:

```java
static boolean isBlocks(String s) {
    if (s.isEmpty()) return true;                              // no blocks left: done
    if (s.startsWith("AA")) return isBlocks(s.substring(2));   // cut off an AA block
    if (s.startsWith("BBB")) return isBlocks(s.substring(3));  // cut off a BBB block
    return false;                                              // starts with neither block
}
```

`s.startsWith("AA")` is `true` when `s` begins with those characters. For `"AABBBAA"`, the calls peel `AA`, then `BBB`, then `AA`, and reach `""`, so the answer is `true`.

```quiz
Which of these strings can be built from `AA` and `BBB` blocks? (Pick all.)

- [x] `BBBBBB`
- [x] `AABBBAA`
- [ ] `AAA` :: `AA` takes the first two letters, and a single `A` is left over. It is not a block.
- [ ] `BBAA` :: It starts with `BB`, which is neither `AA` nor `BBB`.

> `BBBBBB` is two `BBB` blocks, and `AABBBAA` is `AA`, `BBB`, `AA`. `AAA` leaves a lone `A`, and `BBAA` starts with `BB`.
```

```code
title: Blocks of three and five
hint: Follow the pattern of `isBlocks`: an empty string is fine, and otherwise the string must start with a block.
hint: Check `s.startsWith("CCC")` first, then `s.startsWith("DDDDD")`. Cut off the block with `substring`.
hint: `if (s.startsWith("CCC")) return isChunks(s.substring(3));`
A different language is made of the blocks `CCC` and `DDDDD`. Write `static boolean isChunks(String s)` that returns `true` when `s` can be cut into those blocks. The empty string counts as `true`.

For example, `isChunks("CCCDDDDD")` is `true` and `isChunks("CCDDDDD")` is `false`.

~~~starter
static boolean isChunks(String s) {
    return false;
}
~~~
~~~check
Check.check("isChunks(\"\")", true, () -> isChunks(""));
Check.check("isChunks(\"CCC\")", true, () -> isChunks("CCC"));
Check.check("isChunks(\"CCCDDDDD\")", true, () -> isChunks("CCCDDDDD"));
Check.check("isChunks(\"DDDDDCCCCCC\")", true, () -> isChunks("DDDDDCCCCCC"));
Check.check("isChunks(\"CCDDDDD\")", false, () -> isChunks("CCDDDDD"));
Check.check("isChunks(\"DDDD\")", false, () -> isChunks("DDDD"));
~~~
~~~solution
static boolean isChunks(String s) {
    if (s.isEmpty()) return true;
    if (s.startsWith("CCC")) return isChunks(s.substring(3));
    if (s.startsWith("DDDDD")) return isChunks(s.substring(5));
    return false;
}
~~~
```

## Step 2: Counting the words of length n

Now count instead: how many words have length `n`? The lecture's rules say there are no words of length 0 or 1, so `count(0) = count(1) = 0`. The first words are `AA` and `BBB`, so `count(2) = count(3) = 1`.

For bigger `n`, split on the first block. Every word of length `n` starts with `AA` or with `BBB`, and these are different words, so we can add the counts:

- Words starting with `AA`: what follows is any word of length `n - 2`. There are `count(n - 2)` of them.
- Words starting with `BBB`: what follows is any word of length `n - 3`. There are `count(n - 3)` of them.

```java
static long count(int n) {
    if (n < 2) return 0;                      // lengths 0 and 1: no words
    if (n < 4) return 1;                      // lengths 2 and 3: AA, BBB
    return count(n - 2) + count(n - 3);       // starts with AA, or starts with BBB
}
```

*From Lecture 13, slides 34 and 36 (the base cases and the recurrence).* Why do we need four base cases? `count(4)` calls `count(2)` and `count(1)`, and `count(5)` calls `count(3)` and `count(2)`. A call can reach any of `0`, `1`, `2` or `3`, so each needs an answer.

Why is `count(0)` zero, when `isBlocks("")` said `true`? The lecture does not count the empty string as a word. `isBlocks` still needs `""` to be `true`, because `""` is what is left after the last block is cut off.

```code
title: Count the AABBB words
hint: Start with the base cases from the lecture: `0` and `1` give `0`, and `2` and `3` give `1`.
hint: For `n >= 4`, add the words that start with `AA` and the words that start with `BBB`.
hint: `return count(n - 2) + count(n - 3);`
Write `static long count(int n)` that returns the number of AABBB words of length `n`. The words of length 5 are `AABBB` and `BBBAA`, so `count(5)` is `2`.

~~~starter
static long count(int n) {   // requires n >= 0
    return 0;
}
~~~
~~~check
Check.check("count(0)", 0L, () -> count(0));
Check.check("count(2)", 1L, () -> count(2));
Check.check("count(5)", 2L, () -> count(5));
Check.check("count(9)", 5L, () -> count(9));
Check.check("count(10)", 7L, () -> count(10));
~~~
~~~solution
static long count(int n) {
    if (n < 2) return 0;
    if (n < 4) return 1;
    return count(n - 2) + count(n - 3);
}
~~~
```

```quiz
Use the plain `count` you just wrote, with no memo. How many calls to `count` happen in total (including the first) when you run `count(8)`?

= 9
hint: Draw the call tree: `count(8)` calls `count(6)` and `count(5)`. Keep going until every branch reaches a number below 4.
hint: Some calls appear twice, such as `count(3)`. Count each time it appears.

> `count(8)` calls `count(6)` and `count(5)`. `count(6)` calls `count(4)` and `count(3)`. `count(5)` calls `count(3)` and `count(2)`. `count(4)` calls `count(2)` and `count(1)`. Calls for `n < 4` stop at once. Total: `count(8)`, `count(6)`, `count(5)`, `count(4)`, `count(3)` (twice), `count(2)` (twice), and `count(1)`, which is 9 calls. `count(3)` and `count(2)` repeat, which is exactly what memoization removes.
```

So this method has the same problem as Fibonacci: two calls per step, many of them repeated. The lecture fixes it with memoization, saving each `count(n)` in an array the first time. You know how to do that from the last lesson. Try it:

```code
title: Memoize the count
hint: Make `count(n)` call a helper `count(n, memo)` with a `new HashMap<>()`, like `fib` in the last lesson.
hint: Keep the four base cases. For `n >= 4`, look in the memo first, then compute, store and return.
hint: `long answer = count(n - 2, memo) + count(n - 3, memo); memo.put(n, answer); return answer;`
Rewrite `count` so it makes only about `n` calls. The checks include `count(90)`, which the plain version would take far too long to finish.

~~~starter
import java.util.*;

static long count(int n) {
    return count(n, new HashMap<>());
}

static long count(int n, Map<Integer, Long> memo) {
    if (n < 2) return 0;
    if (n < 4) return 1;
    return count(n - 2, memo) + count(n - 3, memo);
}
~~~
~~~check
Check.check("count(10)", 7L, () -> count(10));
Check.check("count(40)", 31572L, () -> count(40));
Check.check("count(90)", 40315615410L, () -> count(90));
~~~
~~~solution
import java.util.*;

static long count(int n) {
    return count(n, new HashMap<>());
}

static long count(int n, Map<Integer, Long> memo) {
    if (n < 2) return 0;
    if (n < 4) return 1;
    if (memo.containsKey(n)) return memo.get(n);
    long answer = count(n - 2, memo) + count(n - 3, memo);
    memo.put(n, answer);
    return answer;
}
~~~
```

## Step 3: Pick it or skip it

Some problems ask for the **best** choice, not a count. Lecture 14's example is the **0/1 knapsack**: you have a bag that holds weight `W`, and items, each with a value and a weight. Each item is taken whole or left behind. Which items give the most total value without going over `W`?

The greedy idea (take the best value for the weight first) fails. *From Lecture 14, slide 6:* with `W = 10` and items `A (value 7, weight 6)`, `B (5, 5)`, `C (5, 5)`, taking by best ratio takes `A` and then nothing fits, for a value of 7. But `B` and `C` together weigh 10 and are worth 10.

The recursive way is the same trick as before: **split on the first decision.** Look at item `i`. Either you skip it, or you take it:

- Skip it: the best value is whatever the best is using the remaining items, with the same room.
- Take it (only if it fits): you gain its value, and the remaining items have less room.

The answer is the larger of the two. *This method is Lecture 14's (slide 8), with the arrays passed in as parameters.*

```java
// best value using items i, i+1, ..., with room left in the bag
static int best(int[] w, int[] v, int i, int room) {
    if (i == w.length) return 0;                         // no items left
    int skip = best(w, v, i + 1, room);
    if (w[i] > room) return skip;                        // item i does not fit
    int take = v[i] + best(w, v, i + 1, room - w[i]);
    return Math.max(skip, take);
}
```

Here is the tree of calls `best(i, room)` for room 3 and two items with weights `[2, 1]`. A branch to the left takes the item, a branch to the right skips it. The leaves are the base case `i == 2`, no items left:

```text
                   best(0,3)
          take 0 /           \ skip 0
        best(1,1)             best(1,3)
     take 1 /   \ skip 1   take 1 /   \ skip 1
   best(2,0)  best(2,1)   best(2,2)  best(2,3)
```

Two items means 4 leaves, one for each way to take or skip them. With `n` items there are `2^n` leaves, so the tree grows fast.

```quiz
Why does `best` try **both** taking and skipping an item, instead of picking one by a rule?

- [ ] Because skipping is always cheaper. :: Nothing is cheaper here. The method tries both because it cannot tell which one wins.
- [x] Because no simple rule decides: an item that looks good now might block better items later, so both are tried and the larger result wins.
- [ ] Because the bag could hold two copies of the item. :: Each item is used at most once. That is why the next call moves on to `i + 1`.
- [ ] Because the base case needs two answers. :: The base case, `i == w.length`, returns `0`. Both branches are in the recursive step.

> The `A`, `B`, `C` example shows that taking the "best-looking" item first can lose. The method tries both, and `Math.max` keeps the better one. The cost is two calls per item, which is why the call tree grows quickly.
```

```code
title: Best value in the bag
hint: The base case is `i == w.length`: no items left, so the value is `0`.
hint: First compute `skip` by calling `best` with `i + 1` and the same `room`. If `w[i] > room`, return `skip`.
hint: Otherwise `take` is `v[i] + best(w, v, i + 1, room - w[i])`. Return `Math.max(skip, take)`.
Write `static int best(int[] w, int[] v, int i, int room)` that returns the best total value using only items `i`, `i + 1`, ... with `room` left in the bag. `w[k]` is the weight of item `k`, and `v[k]` is its value.

For example, with `W = 10`, weights `{6, 5, 5}`, values `{7, 5, 5}`: `best(w, v, 0, 10)` is `10`.

~~~starter
static int best(int[] w, int[] v, int i, int room) {
    return 0;
}
~~~
~~~check
Check.check("best(no items)", 0, () -> best(new int[]{}, new int[]{}, 0, 10));
Check.check("best(A,B,C; room 10)", 10, () -> best(new int[]{6, 5, 5}, new int[]{7, 5, 5}, 0, 10));
Check.check("best(one item too heavy)", 0, () -> best(new int[]{8}, new int[]{9}, 0, 5));
Check.check("best(weights 2,2,1; room 5)", 12, () -> best(new int[]{2, 2, 1}, new int[]{6, 5, 1}, 0, 5));
Check.check("best(weights 3,4,5; room 7)", 9, () -> best(new int[]{3, 4, 5}, new int[]{4, 5, 6}, 0, 7));
~~~
~~~solution
static int best(int[] w, int[] v, int i, int room) {
    if (i == w.length) return 0;
    int skip = best(w, v, i + 1, room);
    if (w[i] > room) return skip;
    int take = v[i] + best(w, v, i + 1, room - w[i]);
    return Math.max(skip, take);
}
~~~
```

## Step 4: Put it together

Now you have all the moves for the exercise below: peel one piece off (`countDigit`, `isPalindrome`), split on the first choice and remember answers (`tilings`: the first tile is a 2 or a 3), and halve the range (`lowerBound`, `power`).

```quiz
In the exercise, `tilings(n)` counts the ways to cover a strip of length `n` with tiles of length 2 and 3, where order matters. Which idea fits it best?

- [ ] Halve the range each call, like binary search. :: Nothing is sorted and the strip does not split in two equal parts. This is not a halving problem.
- [ ] Take the item or skip it, and keep the larger value. :: There is nothing to maximise. You want to count all the ways, so you add, not take the larger.
- [x] Split on the first tile (2 or 3) and add the counts, then memoize because the calls repeat.
- [ ] Peel off one digit with `n / 10`. :: The strip is not a number written in digits. Its length shrinks by 2 or 3, not by a digit.

> The first tile is 2 or 3, so `tilings(n) = tilings(n - 2) + tilings(n - 3)`, the same shape as the AABBB count. Its spec says the empty strip has exactly one tiling, `tilings(0) = 1`, which is different from the AABBB base cases. Read the spec for the base cases, and memoize so that `tilings(120)` finishes.
```

No loops are allowed in the file, and the grading tests also check speed: `lowerBound` on a million elements, `power` with `n = 2,147,483,647` and `tilings(120)`.

```exercise
title: Five recursive methods
file: src/main/java/practice/recursion/Recur.java
smoke: practice.recursion.RecurSmokeTest
grade: practice.recursion.RecurGradeTest
solution: solutions/Recur.java
```

## Recap

- To count or choose, **split on the first decision** and combine the answers: add when counting, take the larger when choosing the best.
- The AABBB words of length `n` start with `AA` or `BBB`, so `count(n) = count(n - 2) + count(n - 3)`, with base cases `count(0) = count(1) = 0` and `count(2) = count(3) = 1`.
- The 0/1 knapsack tries each item two ways, **take** or **skip**, and keeps the larger value.
- Both methods make two calls per step, so repeated calls pile up. Memoizing fixes it.
- Base cases come from the spec: read it each time, because similar-looking problems can differ.
