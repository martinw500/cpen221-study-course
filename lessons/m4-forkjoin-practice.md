# Course practice: fork-join

Practice for the Fork-join unit: base cases, splits, counting `start()` calls, and the ForkJoin framework. Rules to keep in mind: the range is `[lo, hi)`, a search changes `ans` only on a hit, the halves are `[lo, mid)` and `[mid, hi)`, and a split does `left.start(); right.run(); left.join();`. The root is run, not started.

## From PR4.2: does x appear in the array?

The class below checks whether a number x appears in an array, with divide and conquer. Two parts are missing, marked MISSING. Exception handling for join() is omitted.

```java
class ContainsThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo; int hi; int x;  // arguments
    boolean ans = false;               // result: whether x appears in arr[lo..hi)

    ContainsThread(int[] a, int l, int h, int t) { arr = a; lo = l; hi = h; x = t; }

    public void run() {
        if (hi - lo < CUTOFF) {
            // MISSING (A): the base case
        } else {
            // MISSING (B): create left and right
            left.start();
            right.run();
            left.join();
            ans = left.ans || right.ans;
        }
    }
}
// a client calls: ContainsThread t = new ContainsThread(arr, 0, arr.length, x); t.run(); return t.ans;
```

```quiz
From PR4.2, Part A. Which code is correct for MISSING (A)?

- [x] `for (int i = lo; i < hi; i++)    if (arr[i] == x) ans = true;`
- [ ] `for (int i = lo; i <= hi; i++)    if (arr[i] == x) ans = true;` :: `i <= hi` reads `arr[hi]`, which is not in the range `[lo, hi)`. For the last range it is past the end of the array, and in the middle it looks at the next range's first element.
- [ ] `for (int i = lo; i < hi; i++)    ans = (arr[i] == x);` :: This sets `ans` on every pass, so only the last element counts. If `x` is at `arr[lo]` but not at `arr[hi - 1]`, the answer ends up `false`.
- [ ] `for (int i = lo; i <= hi; i++)    ans = (arr[i] == x);` :: Both mistakes at once: it reads one past the range, and a later miss overwrites an earlier hit.

> The loop must stop before `hi`, and a search must only change `ans` when it finds `x`. `ans` starts as `false`, so once a hit sets it to `true`, nothing later should turn it back.
```

```quiz
From PR4.2, Part B. Select every version of MISSING (B) that makes the class correct.

- [x] `int mid = (lo + hi) / 2;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid, hi, x);`
- [ ] `int mid = (lo + hi) / 2;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid + 1, hi, x);` :: The right half starts at `mid + 1`, so index `mid` is in neither half. If `x` is only at `arr[mid]`, the answer is `false`.
- [x] `int mid = lo + (hi - lo) / 3;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid, hi, x);`
- [ ] `int mid = hi / 2;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid, hi, x);` :: `hi / 2` ignores `lo`. For a range like `[3000, 6000)` it gives 3000, so the left half is empty and the right half is the same range again. It never shrinks, so it keeps making threads forever.

> A split is correct when the halves are `[lo, mid)` and `[mid, hi)` with `mid` strictly inside the range. The split need not be even: a third and two thirds is fine, because a range that splits has at least 1000 elements, so both parts are non-empty. `mid + 1` skips an index, and `hi / 2` is only inside the range when `lo` is 0.
```

Part C: Assume both missing parts are filled in correctly, with the split at `mid = (lo + hi) / 2`. A client calls `run()` on an array of 6000 elements.

```quiz
From PR4.2, Part C. How many times is `start()` called in total?

= 7
hint: Halve 6000 until the length is below 1000. Which lengths split?
hint: 6000, 3000 and 1500 split; 750 is a base case. Each split calls `start()` once. The root is run by the client.

> Lengths 6000 (1 range), 3000 (2) and 1500 (4) split, so there are 1 + 2 + 4 = 7 splits. Each split starts only `left`, and the root is never started: 7.
```

```quiz
From PR4.2, Part C. How many times does the base case run?

= 8
hint: Count the leaves: the ranges of length 750.

> Each of the 4 ranges of length 1500 splits into two ranges of 750, and 750 is below the cutoff. That gives 8 leaves. As always, leaves = splits + 1.
```

Now the combine step is changed to `left.start(); right.start(); left.join(); right.join(); ans = left.ans || right.ans;` and the client calls `run()` on 6000 elements again.

```quiz
From PR4.2, Part C. How many times is `start()` called in total now?

= 14
hint: The tree is the same as before. Only the starts per split changed.

> The same 7 ranges split, and each now starts both children: 7 × 2 = 14. The root is still run, not started. Of those 14 threads, the 6 whose ranges split (the two of length 3000 and the four of length 1500) only start two more threads and wait. Only the 8 leaves do any searching. That waste is why the course uses `right.run()`.
```

Now write the whole class. The checks call `run()` on a root as the client does, and look for `x` in many places in a large array.

The question above left out the try/catch around `join()` to keep the code short. Real Java needs it to compile, so the starter below already has it.

```code
mode: class
title: ContainsThread
hint: Your answers to Part A and Part B above are the two missing parts.
hint: MISSING (A): loop with `i < hi` and set `ans = true` only on a hit.
hint: MISSING (B): `int mid = (lo + hi) / 2;` then `ContainsThread left = new ContainsThread(arr, lo, mid, x);` and the same for `right` on `[mid, hi)`.
Fill in both MISSING parts of the `ContainsThread` above. The two lines that make `left` and `right` in the starter are placeholders (both cover an empty range); replace them. If the check runs out of time and is stopped, your split does not shrink every range.

~~~starter
class ContainsThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo; int hi; int x;
    boolean ans = false;

    ContainsThread(int[] a, int l, int h, int t) { arr = a; lo = l; hi = h; x = t; }

    public void run() {
        if (hi - lo < CUTOFF) {
            // MISSING (A): the base case
        } else {
            // MISSING (B): create left and right
            ContainsThread left = new ContainsThread(arr, lo, lo, x);
            ContainsThread right = new ContainsThread(arr, lo, lo, x);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans || right.ans;
        }
    }
}
~~~
~~~check
int[] data = new int[6000];
for (int i = 0; i < data.length; i++) data[i] = 2 * i;
java.util.function.IntFunction<Boolean> has = x -> { ContainsThread t = new ContainsThread(data, 0, data.length, x); t.run(); return t.ans; };
Check.check("contains 0 (the first element)", true, () -> has.apply(0));
Check.check("contains 11998 (the last element)", true, () -> has.apply(11998));
Check.check("contains 6000 (index 3000, a split point)", true, () -> has.apply(6000));
Check.check("contains 4498 (index 2249, just before a split point)", true, () -> has.apply(4498));
Check.check("contains 7 (odd, so nowhere)", false, () -> has.apply(7));
Check.check("contains 12000 (just past the end)", false, () -> has.apply(12000));
~~~
~~~solution
class ContainsThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo; int hi; int x;
    boolean ans = false;

    ContainsThread(int[] a, int l, int h, int t) { arr = a; lo = l; hi = h; x = t; }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] == x) ans = true;
            }
        } else {
            int mid = (lo + hi) / 2;
            ContainsThread left = new ContainsThread(arr, lo, mid, x);
            ContainsThread right = new ContainsThread(arr, mid, hi, x);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans || right.ans;
        }
    }
}
~~~
```

## From Lecture 19: what is weak about four threads?

This method sums an array with 4 threads, one quarter each. It always returns the right sum:

```java
int sum(int[] arr) {
    int len = arr.length;
    int ans = 0;
    SumThread[] ts = new SumThread[4];
    for (int i = 0; i < 4; i++) {           // do parallel computations
        ts[i] = new SumThread(arr, i * len / 4, (i + 1) * len / 4);
        ts[i].start();
    }
    for (int i = 0; i < 4; i++) {           // combine results
        ts[i].join();                       // wait for helper to finish (try/catch left out)
        ans += ts[i].ans;
    }
    return ans;
}
```

```quiz
From Lecture 19, "functionally correct for most part. But is it optimal?" Which are real weaknesses of this design? Select all.

- [x] If only 3 cores are free, the 4th quarter has to wait for a core, so the sum takes about 1.5 times as long as 3 equal pieces would.
- [x] If one quarter is much slower than the others, 3 threads finish early and sit idle until it is done.
- [ ] It reads `ts[i].ans` before the thread has finished. :: The second loop joins each thread before reading its `ans`, so every answer is complete.
- [ ] It has a race on `ans`, because all four threads add to it. :: Each thread writes only its own `ts[i].ans`. Only the main thread touches the local `ans`, after the joins.
- [x] A machine with 64 cores still uses only 4 of them.

> The code is correct but not portable or balanced. The number 4 is fixed, so it ignores how many cores are free, it cannot use more cores when they exist, and one slow piece holds up the whole sum (load imbalance). The fix is many small pieces made by divide and conquer, which is what this unit built.
```

## New: a lopsided tree

```quiz
An array has 3999 elements, `CUTOFF = 1000`, split at `mid = (lo + hi) / 2` with `left.start(); right.run(); left.join();`. The client calls `run()` on the root. How many times is `start()` called?

= 6
hint: The halves are not always equal: a range of length n splits into n / 2 and n - n / 2. Start with 3999 → 1999 and 2000.
hint: 1999 → 999 (a leaf) and 1000 (splits again, since 1000 is not below 1000). 2000 → 1000 and 1000, and each of those splits too.

> Splits: 3999, then 1999 and 2000, then the 1000 under 1999 and the two 1000s under 2000. That is 1 + 2 + 3 = 6 splits, so 6 starts. The tree is lopsided because 1999's left half (999) is already below the cutoff. Halving level by level would wrongly give 1 + 2 + 4 = 7. Draw the tree, or recurse on `n / 2` and `n - n / 2`, as in lesson 3.
```

```quiz
Same array of 3999 elements, same cutoff. How many times does the base case run?

= 7
hint: Leaves = splits + 1.

> 6 splits give 7 leaves: the 999, two 500s under the first 1000, and four 500s under the two 1000s below 2000.
```

## New: count with a RecursiveTask

```code
mode: class
title: CountTask
hint: Follow the `SumTask` shape from lesson 4: a class header that extends a `RecursiveTask`, and a `compute()` that returns the answer.
hint: The header is `class CountTask extends RecursiveTask<Integer>`, and the method is `protected Integer compute()`. Base case: count the `i` in `[lo, hi)` with `arr[i] == x`, and return the count.
hint: Split case: make `left` and `right` (pass `x` along), then `left.fork(); int r = right.compute(); int l = left.join();` and return `l + r`.
Write `CountTask` with the ForkJoin framework: `compute()` returns how many of `arr[lo]` to `arr[hi - 1]` equal `x`. The starter is a plain class with fields and a constructor. Make it extend `RecursiveTask<Integer>` and add `compute()`. Use the cutoff given, split at `mid = (lo + hi) / 2`, and `fork`, `compute`, `join`. Keep the `import` line.

~~~starter
import java.util.concurrent.*;

class CountTask {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi, x;

    CountTask(int[] arr, int lo, int hi, int x) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.x = x;
    }
}
~~~
~~~check
import java.util.concurrent.*;
int[] data = new int[30000];
for (int i = 0; i < data.length; i++) data[i] = i % 10;
Check.check("count of 2 in {2, 1, 2}", 2, () -> ForkJoinPool.commonPool().invoke(new CountTask(new int[]{2, 1, 2}, 0, 3, 2)));
Check.check("count of 3 in 30,000 numbers 0..9 repeating", 3000, () -> ForkJoinPool.commonPool().invoke(new CountTask(data, 0, data.length, 3)));
Check.check("count of 9 in [5, 29995)", 2999, () -> ForkJoinPool.commonPool().invoke(new CountTask(data, 5, 29995, 9)));
Check.check("count of 42 (never there)", 0, () -> ForkJoinPool.commonPool().invoke(new CountTask(data, 0, data.length, 42)));
~~~
~~~solution
import java.util.concurrent.*;

class CountTask extends RecursiveTask<Integer> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi, x;

    CountTask(int[] arr, int lo, int hi, int x) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.x = x;
    }

    protected Integer compute() {
        if (hi - lo < CUTOFF) {
            int count = 0;
            for (int i = lo; i < hi; i++) {
                if (arr[i] == x) count++;
            }
            return count;
        }
        int mid = (lo + hi) / 2;
        CountTask left = new CountTask(arr, lo, mid, x);
        CountTask right = new CountTask(arr, mid, hi, x);
        left.fork();
        int r = right.compute();
        int l = left.join();
        return l + r;
    }
}
~~~
```
