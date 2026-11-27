# Counting threads in a fork-join tree

By the end of this lesson you can draw the tree of ranges for a fork-join call and count how many times `start()` is called and how many times the base case runs, for both `left.start(); right.run()` and `left.start(); right.start()`.

## Step 1: Draw the tree

Every call to `run()` on a fork-join thread handles one range. If the range is long enough, it splits and makes two helpers, one per half. So the calls form a **tree**: the whole array at the top (the **root**), each split node with two **children** below it, and the base cases at the bottom (the **leaves**). This is the same kind of tree as the call trees and binary trees in the Recursion lesson.

Here is the tree for an array of length 30 with `CUTOFF = 10`, split at `mid = (lo + hi) / 2`. A range splits when `hi - lo < CUTOFF` is **false**:

```text
[0, 30)    length 30: split
  [0, 15)    length 15: split
    [0, 7)     length 7: base
    [7, 15)    length 8: base
  [15, 30)   length 15: split
    [15, 22)   length 7: base
    [22, 30)   length 8: base
```

To draw it, write the root, then the whole left subtree, then the whole right subtree. That is the order the code below uses too.

Watch the boundary. With `CUTOFF = 10`, a range of length exactly 10 is **not** below the cutoff, so it splits.

```code
title: Write out the tree
hint: This is your `leaves` method from lesson 1 with one change: a range that splits is written down too, before its halves.
hint: If `hi - lo < cutoff`, add the range with `" base"` and stop. Otherwise, add it with `" split"` first, and only then visit the two halves.
hint: The halves are `ranges(lo, mid, cutoff, out)` and then `ranges(mid, hi, cutoff, out)`, with `int mid = (lo + hi) / 2;`.
Write `static void ranges(int lo, int hi, int cutoff, List<String> out)`. It adds every range in the tree for `[lo, hi)` to `out`, in the order of the drawing above: the range itself, then its left subtree, then its right subtree. Each entry is the range followed by `" split"` or `" base"`, like `"[0, 30) split"` and `"[0, 7) base"`.

~~~starter
import java.util.*;

static void ranges(int lo, int hi, int cutoff, List<String> out) {
    out.add("[" + lo + ", " + hi + ") base");
}
~~~
~~~check
import java.util.*;
Check.check("ranges(0, 30, 10)", List.of("[0, 30) split", "[0, 15) split", "[0, 7) base", "[7, 15) base", "[15, 30) split", "[15, 22) base", "[22, 30) base"), () -> { List<String> o = new ArrayList<>(); ranges(0, 30, 10, o); return o; });
Check.check("ranges(0, 5, 10)", List.of("[0, 5) base"), () -> { List<String> o = new ArrayList<>(); ranges(0, 5, 10, o); return o; });
Check.check("ranges(0, 20, 10) (length 10 still splits)", List.of("[0, 20) split", "[0, 10) split", "[0, 5) base", "[5, 10) base", "[10, 20) split", "[10, 15) base", "[15, 20) base"), () -> { List<String> o = new ArrayList<>(); ranges(0, 20, 10, o); return o; });
~~~
~~~solution
import java.util.*;

static void ranges(int lo, int hi, int cutoff, List<String> out) {
    if (hi - lo < cutoff) {
        out.add("[" + lo + ", " + hi + ") base");
    } else {
        out.add("[" + lo + ", " + hi + ") split");
        int mid = (lo + hi) / 2;
        ranges(lo, mid, cutoff, out);
        ranges(mid, hi, cutoff, out);
    }
}
~~~
```

```quiz
Draw the tree for an array of length 24 with `CUTOFF = 5`, split in half. How long is each base-case range?

= 3
hint: Halve the length until it is below 5: 24, then 12, then ...
hint: A range of length 6 is not below 5, so it still splits.

> 24 splits into 12 and 12, each 12 into 6 and 6, and each 6 into 3 and 3. Length 6 is not below 5, so it splits once more. Every leaf has length 3, and there are 8 of them.
```

## Step 2: Count the starts and the leaves

Now count from the tree. Two facts do all the work:

1. **Each split calls `start()` once**, on its `left` child. The right child is `run()` by the same thread, so it is not started.
2. **The root is never started.** The client calls `root.run()`.

So the number of `start()` calls is the number of **split** nodes. The number of base-case runs is the number of **leaves**.

For the length-30 tree: three ranges split (`[0, 30)`, `[0, 15)`, `[15, 30)`), so `start()` is called 3 times. There are 4 leaves, so the base case runs 4 times.

When the tree is too big to draw, count level by level. Halve the length until it drops below the cutoff. Each level that splits doubles the number of splits: 1, then 2, then 4, and so on.

Example: length 16, `CUTOFF = 4`, the `SumThread` from lesson 1 (its check counted 7 started threads). Lengths 16, 8, 4 all split (4 is not below 4). Length 2 is a leaf. Splits: 1 + 2 + 4 = 7, so 7 starts. Leaves: 8.

Notice that leaves = splits + 1. Each split turns one range into two, so it adds one range to the bottom row.

```quiz
Length 40, `CUTOFF = 10`, split in half, `left.start(); right.run(); left.join();`. The client calls `run()` on the root. How many times is `start()` called in total?

= 7
hint: Halve: 40, 20, 10, 5. Which of these lengths are not below 10?
hint: Lengths 40, 20 and 10 all split. Count the ranges at those levels.

> The ranges of length 40 (1 of them), 20 (2) and 10 (4) all split, because 10 is not below 10. That is 1 + 2 + 4 = 7 splits, and each split starts its left child once. The root is run by the client, not started.
```

```quiz
Same array of length 40, but now `CUTOFF = 11`. How many times does the base case run?

= 4
hint: Halve: 40, 20, 10. Is 10 below 11 now?

> Now length 10 is below the cutoff, so the ranges of length 10 are leaves. 40 splits into two 20s, and each 20 into two 10s: 4 leaves. Moving the cutoff by one halved the number of base cases, because of the `<` boundary.
```

## Step 3: Count with recursion

Drawing works for small trees. For any length, let the code walk the tree for you. The count for a range comes from the counts for its two halves, the same shape as the fork-join itself.

The counts depend only on the **length** `n = hi - lo`, not on where the range starts. With `mid = (lo + hi) / 2`, the left half has length `n / 2` and the right half has the rest, `n - n / 2`. For length 15: left 7, right 8, as in the tree above.

```java
// how many ranges are in the tree for length n?
static int countRanges(int n, int cutoff) {
    if (n < cutoff) return 1;                               // a leaf: just itself
    return 1 + countRanges(n / 2, cutoff) + countRanges(n - n / 2, cutoff);   // itself + both subtrees
}
```

`countRanges(30, 10)` is 7: the 3 splits plus the 4 leaves.

The recursion also handles trees that level-by-level counting gets wrong. With length 1999 and `CUTOFF = 1000`, the halves are 999 and 1000. The 999 is already a leaf, but the 1000 is not below 1000, so it splits once more. One side of the tree is deeper than the other, so "every level doubles" no longer holds. The recursion just follows each half.

```code
title: Count the starts
hint: Copy the shape of `countRanges`. The difference is what a leaf and a split each add.
hint: A leaf starts nothing, so it adds 0. A split starts its left child once, so it adds 1, on top of the starts inside its two subtrees.
hint: `if (n < cutoff) return 0;`. Otherwise return 1 plus `countStarts` of the two half lengths, `n / 2` and `n - n / 2`.
Write `static int countStarts(int n, int cutoff)`: how many times `start()` is called when a client runs a fork-join with `left.start(); right.run();` on an array of length `n`. You can assume `cutoff` is at least 2.

~~~starter
static int countStarts(int n, int cutoff) {
    return n / cutoff;
}
~~~
~~~check
Check.check("countStarts(30, 10)", 3, () -> countStarts(30, 10));
Check.check("countStarts(40, 10)", 7, () -> countStarts(40, 10));
Check.check("countStarts(9, 10)", 0, () -> countStarts(9, 10));
Check.check("countStarts(7000, 1000)", 7, () -> countStarts(7000, 1000));
Check.check("countStarts(1999, 1000) (halves of 999 and 1000)", 2, () -> countStarts(1999, 1000));
~~~
~~~solution
static int countStarts(int n, int cutoff) {
    if (n < cutoff) return 0;
    return 1 + countStarts(n / 2, cutoff) + countStarts(n - n / 2, cutoff);
}
~~~
```

```code
title: Count the base cases
hint: Same shape again. What does a leaf add, and what does a split add by itself?
hint: A leaf is one base-case run: return 1. A split runs no base case itself, so it adds nothing beyond its two subtrees.
hint: `if (n < cutoff) return 1;`. Otherwise return the leaves of the left half plus the leaves of the right half, with lengths `n / 2` and `n - n / 2`.
Write `static int countLeaves(int n, int cutoff)`: how many times the base case runs for an array of length `n`. You can assume `cutoff` is at least 2.

~~~starter
static int countLeaves(int n, int cutoff) {
    return 0;
}
~~~
~~~check
Check.check("countLeaves(30, 10)", 4, () -> countLeaves(30, 10));
Check.check("countLeaves(40, 10)", 8, () -> countLeaves(40, 10));
Check.check("countLeaves(9, 10)", 1, () -> countLeaves(9, 10));
Check.check("countLeaves(0, 10) (an empty array still runs the base case once)", 1, () -> countLeaves(0, 10));
Check.check("countLeaves(1999, 1000)", 3, () -> countLeaves(1999, 1000));
~~~
~~~solution
static int countLeaves(int n, int cutoff) {
    if (n < cutoff) return 1;
    return countLeaves(n / 2, cutoff) + countLeaves(n - n / 2, cutoff);
}
~~~
```

## Step 4: Two starts per split

A first version of the recursive sum that many people write starts **both** halves and then joins both:

```java
left.start();
right.start();
left.join();
right.join();
```

The tree is the same: the same ranges split, and the same leaves run the base case. Only the starts change. Now each split calls `start()` **twice**. The root is still not started, because the client still calls `root.run()`.

So for the length-30 tree: 3 splits, 6 starts.

That is twice as many threads, and some of them do no adding at all. In this version, a thread whose range splits starts two helpers and then just waits for them. With `right.run()`, that thread does the right half itself before it waits, so it adds up some numbers too.

```code
title: Count both versions
hint: The tree has not changed, so the splits are the same as in `countStarts`. Only what each split adds is different.
hint: Each split now adds 2 instead of 1. A leaf still adds 0.
hint: `if (n < cutoff) return 0;`. Otherwise return 2 plus `countStartsBoth` of the two half lengths. (Or: twice the `countStarts` answer.)
Write `static int countStartsBoth(int n, int cutoff)`: how many times `start()` is called when every split does `left.start(); right.start();`. The client still calls `run()` on the root. You can assume `cutoff` is at least 2.

~~~starter
static int countStartsBoth(int n, int cutoff) {
    return 0;
}
~~~
~~~check
Check.check("countStartsBoth(30, 10)", 6, () -> countStartsBoth(30, 10));
Check.check("countStartsBoth(40, 10)", 14, () -> countStartsBoth(40, 10));
Check.check("countStartsBoth(9, 10)", 0, () -> countStartsBoth(9, 10));
Check.check("countStartsBoth(1999, 1000)", 4, () -> countStartsBoth(1999, 1000));
~~~
~~~solution
static int countStartsBoth(int n, int cutoff) {
    if (n < cutoff) return 0;
    return 2 + countStartsBoth(n / 2, cutoff) + countStartsBoth(n - n / 2, cutoff);
}
~~~
```

```quiz
Length 30, `CUTOFF = 10`, and every split does `left.start(); right.start();` then joins both. That starts 6 threads. How many of those 6 started threads never run the base case, because their range splits and they only start two helpers and wait?

= 2
hint: Which threads get a range that splits? Those only start two helpers and wait.
hint: The root `[0, 30)` is run by the client, not started. Which other ranges split?

> The started threads are the 6 children: `[0, 15)`, `[15, 30)` and the 4 leaves. `[0, 15)` and `[15, 30)` split, so their threads only start two helpers and wait at the joins. That is 2 threads that do no adding. With `right.run()`, a thread whose range splits does its right half itself before it waits at `left.join()`, so every started thread adds up some numbers.
```

## Step 5: Put it together: a fork-join census

Combine everything into one method that reports all three counts for any length.

```code
title: All three counts
hint: Each of the three numbers is something you already computed in this lesson.
hint: Paste `countStarts` and `countLeaves` from above into the editor, below `census`, and call them. Starts with both halves started are twice the starts with `right.run()`.
hint: Return `new int[]{countStarts(n, cutoff), 2 * countStarts(n, cutoff), countLeaves(n, cutoff)}`.
Write `static int[] census(int n, int cutoff)`. It returns three numbers for a fork-join over an array of length `n`, split in half, with the client calling `run()` on the root:

1. `start()` calls with `left.start(); right.run();`
2. `start()` calls with `left.start(); right.start();`
3. base-case runs

For example, `census(30, 10)` is `{3, 6, 4}`. You can assume `cutoff` is at least 2.

~~~starter
static int[] census(int n, int cutoff) {
    return new int[]{0, 0, 1};
}
~~~
~~~check
Check.check("census(30, 10)", new int[]{3, 6, 4}, () -> census(30, 10));
Check.check("census(5, 10)", new int[]{0, 0, 1}, () -> census(5, 10));
Check.check("census(8000, 1000)", new int[]{15, 30, 16}, () -> census(8000, 1000));
Check.check("census(3000, 1000)", new int[]{3, 6, 4}, () -> census(3000, 1000));
Check.check("census(1999, 1000)", new int[]{2, 4, 3}, () -> census(1999, 1000));
~~~
~~~solution
static int[] census(int n, int cutoff) {
    return new int[]{countStarts(n, cutoff), 2 * countStarts(n, cutoff), countLeaves(n, cutoff)};
}

static int countStarts(int n, int cutoff) {
    if (n < cutoff) return 0;
    return 1 + countStarts(n / 2, cutoff) + countStarts(n - n / 2, cutoff);
}

static int countLeaves(int n, int cutoff) {
    if (n < cutoff) return 1;
    return countLeaves(n / 2, cutoff) + countLeaves(n - n / 2, cutoff);
}
~~~
```

Now one by hand, the way a quiz asks it.

```quiz
An array has 12,000 elements, `CUTOFF = 1000`, and the split is in half. Every split does `left.start(); right.start();` and then joins both. The client calls `run()` on the root. How many times is `start()` called in total?

= 30
hint: First halve the length until it is below 1000, and count the splits at each level that splits.
hint: 12000, 6000, 3000, 1500 all split; 750 is a leaf. That is 1 + 2 + 4 + 8 splits. How many starts does each split make?

> Lengths 12,000 (1 range), 6000 (2), 3000 (4) and 1500 (8) split, and the ranges of 750 are leaves. That is 15 splits. Each split starts both children, so 15 × 2 = 30. The root is run, not started. With `right.run()` it would be 15.
```

## Recap

- A fork-join call makes a tree: the whole array at the root, two children for each split, base cases at the leaves.
- A range splits when `hi - lo < CUTOFF` is false, so a range of length exactly `CUTOFF` still splits.
- With `left.start(); right.run();`, `start()` calls = splits. With `left.start(); right.start();`, they are twice the splits. The root is never started.
- Base-case runs = leaves = splits + 1.
- To count for any length, recurse on `n / 2` and `n - n / 2`, mirroring the split.
