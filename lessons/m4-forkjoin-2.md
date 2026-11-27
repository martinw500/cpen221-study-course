# Same shape, other problems, and the traps

By the end of this lesson you can adapt the fork-join shape to yes/no questions like "is any element negative?" or "is every element positive?", and spot the small mistakes that break it.

## Step 1: A search only changes its answer on a hit

Last lesson's `SumThread` adds up a range. Many other problems have the same shape: the answer for a range comes from the answers for its two halves. Only two parts change: the **base case** (what one thread does with a small range) and the **combine** (how two halves' answers become one).

Take "is any element negative?". The answer is a `boolean ans`, which starts as `false`. In the base case, the thread loops over its range and looks for a negative number.

There is a trap here. This looks right, but it is wrong:

```java
for (int i = lo; i < hi; i++) ans = (arr[i] < 0);    // WRONG
```

It sets `ans` on every pass, so the **last** element decides. For `{-1, 5}`, the first pass sets `ans = true`, then the second sets it back to `false`. A later miss overwrote an earlier hit.

The fix: only change `ans` when you find a hit.

```java
for (int i = lo; i < hi; i++) {
    if (arr[i] < 0) ans = true;                        // right: a miss leaves ans alone
}
```

The other classic base-case slip is `i <= hi`. The range `[lo, hi)` stops **before** `hi`, so `<=` reads one element too many. At the end of the array that is `arr[arr.length]`, which throws `ArrayIndexOutOfBoundsException` (Java's error for an index past the end of an array). In the middle of the array it quietly reads the first element of the next range.

```code
title: Fix the base case
hint: Press Check and read the first failure. Which part of the loop lets `i` reach an index outside the range?
hint: The loop test should be `i < hi`, because the range stops before `hi`. Check again: the line inside the loop is the second trap.
hint: Inside the loop, only set `ans` when you find a negative: `if (a[i] < 0) ans = true;`.
This is the base case of "is any element of `a[lo]` to `a[hi - 1]` negative?", written as a plain method. It has both traps from above. Fix it.

~~~starter
static boolean anyNegativeIn(int[] a, int lo, int hi) {
    boolean ans = false;
    for (int i = lo; i <= hi; i++) ans = (a[i] < 0);
    return ans;
}
~~~
~~~check
Check.check("anyNegativeIn({-1, 5}, 0, 2)", true, () -> anyNegativeIn(new int[]{-1, 5}, 0, 2));
Check.check("anyNegativeIn({3, 4}, 0, 2)", false, () -> anyNegativeIn(new int[]{3, 4}, 0, 2));
Check.check("anyNegativeIn({7, -2, 8, 9}, 0, 4)", true, () -> anyNegativeIn(new int[]{7, -2, 8, 9}, 0, 4));
Check.check("anyNegativeIn({-1, 2, 3, -4}, 1, 3) (only 2 and 3 are in range)", false, () -> anyNegativeIn(new int[]{-1, 2, 3, -4}, 1, 3));
~~~
~~~solution
static boolean anyNegativeIn(int[] a, int lo, int hi) {
    boolean ans = false;
    for (int i = lo; i < hi; i++) {
        if (a[i] < 0) ans = true;
    }
    return ans;
}
~~~
```

The same idea works the other way round. For "is **every** element even?", `ans` starts as `true` and only a counterexample changes it.

```quiz
`ans` starts as `true` and means "every element of `arr[lo]` to `arr[hi - 1]` is even". Which base case is right?

- [ ] `for (int i = lo; i < hi; i++) ans = (arr[i] % 2 == 0);` :: The last element decides. For `{3, 4}`, `ans` becomes `false` and then `true` again, but 3 is odd.
- [x] `for (int i = lo; i < hi; i++) if (arr[i] % 2 != 0) ans = false;`
- [ ] `for (int i = lo; i <= hi; i++) if (arr[i] % 2 != 0) ans = false;` :: `<=` reads `arr[hi]`, which is outside the range.
- [ ] `for (int i = lo; i < hi; i++) if (arr[i] % 2 == 0) ans = true;` :: `ans` is already `true`, so this never changes anything. It answers `true` even for `{3, 5}`.

> For "every element is even", one odd element is enough to make the answer `false`, and nothing can make it `true` again. So start at `true` and only set `false` when you find an odd one. This is the same rule as the search: only change `ans` when you find what settles it.
```

## Step 2: The combine: || or &&

Once both halves are done (after the join), the split case combines their answers.

- **Any** ("is some element negative?"): the whole range has a negative if the left half has one **or** the right half has one. `ans = left.ans || right.ans;`
- **All** ("is every element even?"): every element is even only if every element in the left half is **and** every element in the right half is. `ans = left.ans && right.ans;`

A sum combines with `+`. A count combines with `+` too.

Here is "is every element even?" as plain recursion, with no threads yet. It splits exactly like the fork-join version, so you can get the base case and the combine right first:

```java
static final int CUTOFF = 3;

static boolean allEven(int[] a, int lo, int hi) {
    if (hi - lo < CUTOFF) {
        boolean ans = true;
        for (int i = lo; i < hi; i++) {
            if (a[i] % 2 != 0) ans = false;
        }
        return ans;
    }
    int mid = (lo + hi) / 2;
    return allEven(a, lo, mid) && allEven(a, mid, hi);   // the combine
}
```

```quiz
A `NegThread` answers "is any element of my range negative?". After `left.join()`, what should the split case set `ans` to? Type the expression.

= left.ans || right.ans
= right.ans || left.ans
= left.ans || right.ans;
= ans = left.ans || right.ans
= ans = left.ans || right.ans;
hint: Use the `ans` fields of the two helpers, `left` and `right`.
hint: The range has a negative if either half has one. Which operator means "either"?

> One negative anywhere in the range is enough, and it is in the left half or the right half, so the halves combine with `||`. For "every element is ..." questions it is `&&`. Mixing them up gives wrong answers that still look reasonable.
```

```code
title: Is everything positive?
hint: Copy the shape of `allEven`. Only the test in the base case changes.
hint: The base case starts with `boolean ans = true;` and sets it to `false` when it finds an element that is `<= 0`. The split case calls `allPositive` on `[lo, mid)` and on `[mid, hi)`.
hint: Combine the two answers with `&&`: every element is positive only if both halves are all positive.
Write `static boolean allPositive(int[] a, int lo, int hi)`: is every element of `a[lo]` to `a[hi - 1]` greater than 0? Use the same recursion as `allEven` with the `CUTOFF` given. An empty range counts as all positive.

~~~starter
static final int CUTOFF = 3;

static boolean allPositive(int[] a, int lo, int hi) {
    return false;
}
~~~
~~~check
Check.check("allPositive({1, 2, 3, 4, 5, 6, 7, 8}, 0, 8)", true, () -> allPositive(new int[]{1, 2, 3, 4, 5, 6, 7, 8}, 0, 8));
Check.check("allPositive({1, 2, 3, 4, 5, 6, 7, 0}, 0, 8)", false, () -> allPositive(new int[]{1, 2, 3, 4, 5, 6, 7, 0}, 0, 8));
Check.check("allPositive({-5, 2, 3, 4, 5, 6, 7, 8}, 0, 8)", false, () -> allPositive(new int[]{-5, 2, 3, 4, 5, 6, 7, 8}, 0, 8));
Check.check("allPositive({1, 2, 3, -4, 5, 6, 7, 8}, 0, 8)", false, () -> allPositive(new int[]{1, 2, 3, -4, 5, 6, 7, 8}, 0, 8));
Check.check("allPositive({0, 2, 3, 0}, 1, 3)", true, () -> allPositive(new int[]{0, 2, 3, 0}, 1, 3));
Check.check("allPositive({}, 0, 0)", true, () -> allPositive(new int[]{}, 0, 0));
~~~
~~~solution
static final int CUTOFF = 3;

static boolean allPositive(int[] a, int lo, int hi) {
    if (hi - lo < CUTOFF) {
        boolean ans = true;
        for (int i = lo; i < hi; i++) {
            if (a[i] <= 0) ans = false;
        }
        return ans;
    }
    int mid = (lo + hi) / 2;
    return allPositive(a, lo, mid) && allPositive(a, mid, hi);
}
~~~
```

## Step 3: A split must cover every index once and always shrink

The split does not have to be in the exact middle. It has to do two things:

1. **Cover every index exactly once.** The halves must be `[lo, mid)` and `[mid, hi)`, sharing the boundary `mid`. Writing the right half as `[mid + 1, hi)` skips index `mid`. Writing it as `[mid - 1, hi)` counts `mid - 1` twice.
2. **Always shrink.** Both halves must be smaller than the range, so the recursion reaches the base case. `mid` must be strictly between `lo` and `hi`.

An uneven split like `mid = lo + (hi - lo) / 3` is fine: one third and two thirds. Neither part is empty as long as the range has at least 3 elements, and with a cutoff of 3 or more, only ranges that long ever split.

The common wrong split is `mid = hi / 2`. It works for the root, where `lo` is `0`. But for the range `[20, 30)` it gives `mid = 15`, which is not even inside the range. The "left half" `[20, 15)` is empty, and the "right half" `[15, 30)` is **bigger** than the range. That right half splits at `30 / 2 = 15` again, giving `[15, 30)` again, forever. In plain recursion that ends in a `StackOverflowError`, the error from the Recursion lesson for calls that never reach a base case. With threads, it keeps making threads.

The fix is to measure from `lo`: `mid = (lo + hi) / 2`, or the same value written as `lo + (hi - lo) / 2`.

```code
title: Fix the split
hint: Press Check. A `StackOverflowError` means some call never reached the base case. Try `[20, 30)` by hand: is `mid` inside the range?
hint: `hi / 2` ignores `lo`. Use `(lo + hi) / 2`.
hint: There is a second bug: the right half must start at `mid`, not `mid + 1`, or index `mid` is never added.
This recursive sum of `a[lo]` to `a[hi - 1]` has two bugs in its split. Fix them.

~~~starter
static final int CUTOFF = 3;

static long sum(int[] a, int lo, int hi) {
    if (hi - lo < CUTOFF) {
        long s = 0;
        for (int i = lo; i < hi; i++) s += a[i];
        return s;
    }
    int mid = hi / 2;
    return sum(a, lo, mid) + sum(a, mid + 1, hi);
}
~~~
~~~check
int[] ten = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
Check.check("sum of {1, ..., 10} over [0, 10)", 55L, () -> sum(ten, 0, 10));
Check.check("sum of {1, ..., 10} over [4, 9)", 35L, () -> sum(ten, 4, 9));
Check.check("sum of 1 to 100", 5050L, () -> {
    int[] h = new int[100];
    for (int i = 0; i < 100; i++) h[i] = i + 1;
    return sum(h, 0, 100);
});
~~~
~~~solution
static final int CUTOFF = 3;

static long sum(int[] a, int lo, int hi) {
    if (hi - lo < CUTOFF) {
        long s = 0;
        for (int i = lo; i < hi; i++) s += a[i];
        return s;
    }
    int mid = (lo + hi) / 2;
    return sum(a, lo, mid) + sum(a, mid, hi);
}
~~~
```

```quiz
`CUTOFF = 1000`, so a range that splits has at least 1000 elements. Which splits make the fork-join sum correct? Select all.

- [x] `mid = lo + (hi - lo) / 2`, halves `[lo, mid)` and `[mid, hi)`
- [x] `mid = (lo + hi + 1) / 2`, halves `[lo, mid)` and `[mid, hi)`
- [ ] `mid = (hi - lo) / 2`, halves `[lo, mid)` and `[mid, hi)` :: This is half the **length**, not a position in the range. For `[2000, 4000)` it gives 1000, outside the range, so the halves are wrong.
- [ ] `mid = (lo + hi) / 2`, halves `[lo, mid)` and `[mid - 1, hi)` :: The halves overlap: index `mid - 1` is in both, so it is added twice.
- [x] `mid = lo + (hi - lo) / 4`, halves `[lo, mid)` and `[mid, hi)`

> A split is correct when `mid` is strictly inside the range and the halves meet at `mid`. The first is the usual middle written another way. The second rounds up instead of down. The last is uneven (a quarter and three quarters), which is still correct. Only the boundaries matter for correctness; even halves are better for speed.
```

## Step 4: The order of start, run and join

The three lines are `left.start(); right.run(); left.join();`. What if they are in another order? Two wrong orders still give the **right answer**, but no speedup:

```java
left.start(); left.join(); right.run();   // waits for all of left, then does right
right.run(); left.start(); left.join();   // does all of right, then starts left and waits
```

In both, the halves never overlap. The program is correct but runs one half after the other, plus the cost of a thread. A test that only checks the answer will not catch this. You catch it by reading the order.

One order gives a **wrong answer**: reading `left.ans` before `left.join()`. Then the left half may not be finished:

```java
left.start(); right.run();
ans = left.ans + right.ans;   // WRONG: left may still be working
left.join();
```

So to judge an order, ask two questions. Is every `left.ans` read after `left.join()`? If not, the answer can be wrong. Does `right.run()` come between `left.start()` and `left.join()`? If not, the halves never overlap, so it is slow.

To see the cost, picture a clock. Say the left half takes 5 seconds and the right takes 3. In the right order, left starts at 0, this thread finishes right at 3, then waits at the join until left finishes at 5. Total: 5. In `start, join, run`, the join waits until 5, then right runs until 8. Total: 8.

```code
title: Time the three lines
hint: Keep two numbers: `clock` (what time it is for this thread, starting at 0) and `leftStart` (when left was started). Loop over `order`.
hint: For `"start"`, remember `leftStart = clock`. For `"run"`, this thread does the right half: `clock += rightTime`.
hint: For `"join"`, this thread waits until left is done, if it is not done yet: `clock = Math.max(clock, leftStart + leftTime)` (`Math.max(a, b)` gives the larger of the two). Return `clock` at the end.
Write `static int elapsed(String[] order, int leftTime, int rightTime)`. `order` holds the three lines `"start"`, `"run"` and `"join"` in some order, with `"start"` always before `"join"`. Return the time at which this thread is done with all three, as in the clock example.

For example, `elapsed(new String[]{"start", "run", "join"}, 5, 3)` is `5`, and `elapsed(new String[]{"start", "join", "run"}, 5, 3)` is `8`.

~~~starter
static int elapsed(String[] order, int leftTime, int rightTime) {
    return leftTime + rightTime;
}
~~~
~~~check
Check.check("start, run, join with left 5, right 3", 5, () -> elapsed(new String[]{"start", "run", "join"}, 5, 3));
Check.check("start, join, run with left 5, right 3", 8, () -> elapsed(new String[]{"start", "join", "run"}, 5, 3));
Check.check("run, start, join with left 5, right 3", 8, () -> elapsed(new String[]{"run", "start", "join"}, 5, 3));
Check.check("start, run, join with left 2, right 6", 6, () -> elapsed(new String[]{"start", "run", "join"}, 2, 6));
Check.check("start, run, join with left 4, right 4", 4, () -> elapsed(new String[]{"start", "run", "join"}, 4, 4));
~~~
~~~solution
static int elapsed(String[] order, int leftTime, int rightTime) {
    int clock = 0;
    int leftStart = 0;
    for (String line : order) {
        if (line.equals("start")) {
            leftStart = clock;
        } else if (line.equals("run")) {
            clock += rightTime;
        } else {
            clock = Math.max(clock, leftStart + leftTime);
        }
    }
    return clock;
}
~~~
```

```quiz
Each version below is the split case of a `SumThread` (try/catch left out). Which always give the right sum? Select all.

~~~java
// A
left.start(); right.run(); left.join();
ans = left.ans + right.ans;

// B
left.start(); left.join(); right.run();
ans = left.ans + right.ans;

// C
left.start(); right.run();
ans = left.ans + right.ans;
left.join();

// D
right.run(); left.start(); left.join();
ans = left.ans + right.ans;
~~~

- [x] A
- [x] B
- [ ] C :: `left.ans` is read before the join, so the left half may still be working. The sum can come out too small.
- [x] D

> A, B and D all join before reading `left.ans`, so they are correct. Only A is also fast: B and D run the halves one after the other. C is the real bug: it reads a helper's answer before waiting for it.
```

## Step 5: Put it together: a fork-join "all positive"

Now write the threaded version of `allPositive` as a class, the way you wrote `SumThread`.

```code
mode: class
title: AllPositiveThread
hint: Take the shape of `SumThread.run()` from lesson 1, and the base case and combine of `allPositive` from Step 2.
hint: Base case (`hi - lo < CUTOFF`): loop `i` from `lo` while `i < hi`, and set `ans = false` when `arr[i] <= 0` (`ans` already starts as `true`). Split case: new `AllPositiveThread`s for `[lo, mid)` and `[mid, hi)`, then `left.start(); right.run();` and `left.join()` in a try/catch that restores the flag and returns.
hint: After the join, combine with `ans = left.ans && right.ans;`.
Write `run()` so that afterwards `ans` says whether every element of `arr[lo]` to `arr[hi - 1]` is greater than 0. Use fork-join with the cutoff given, split at `mid = (lo + hi) / 2`, and `left.start(); right.run(); left.join();`.

~~~starter
class AllPositiveThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;
    boolean ans = true;

    AllPositiveThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
    }
}
~~~
~~~check
import java.lang.management.*;
ThreadMXBean mx = ManagementFactory.getThreadMXBean();
int[] data = new int[50000];
java.util.Arrays.fill(data, 7);
java.util.function.IntFunction<Boolean> withZeroAt = k -> {
    int[] b = data.clone();
    if (k >= 0) b[k] = 0;
    AllPositiveThread t = new AllPositiveThread(b, 0, b.length);
    t.run();
    return t.ans;
};
Check.check("50,000 sevens", true, () -> withZeroAt.apply(-1));
Check.check("50,000 sevens with a 0 at index 0", false, () -> withZeroAt.apply(0));
Check.check("50,000 sevens with a 0 at index 31,234", false, () -> withZeroAt.apply(31234));
Check.check("50,000 sevens with a 0 at the last index", false, () -> withZeroAt.apply(49999));
Check.check("{5, -1, 6} over [0, 1)", true, () -> { AllPositiveThread t = new AllPositiveThread(new int[]{5, -1, 6}, 0, 1); t.run(); return t.ans; });
Check.check("threads started for 50,000 elements", 63L, () -> {
    long before = mx.getTotalStartedThreadCount();
    AllPositiveThread t = new AllPositiveThread(data, 0, data.length);
    t.run();
    return mx.getTotalStartedThreadCount() - before;
});
~~~
~~~solution
class AllPositiveThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;
    boolean ans = true;

    AllPositiveThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] <= 0) ans = false;
            }
        } else {
            int mid = (lo + hi) / 2;
            AllPositiveThread left = new AllPositiveThread(arr, lo, mid);
            AllPositiveThread right = new AllPositiveThread(arr, mid, hi);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans && right.ans;
        }
    }
}
~~~
```

Last, a bug hunt. This class counts the zeros in its range. It has three of the traps from this lesson.

```code
mode: class
title: Find the three bugs
hint: Two bugs are in the base case and one is in the split case. Each is a trap from Steps 1 to 3.
hint: Base case: the loop must stop before `hi`, and each zero must add one to the count (`ans = 1` never counts past 1).
hint: Split case: the halves must meet at `mid`, so the right half starts at `mid`, not `mid + 1`.
Fix `CountZerosThread` so `ans` is the number of zeros in `arr[lo]` to `arr[hi - 1]`. Keep the fork-join shape.

~~~starter
class CountZerosThread extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi;
    int ans;

    CountZerosThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i <= hi; i++) {
                if (arr[i] == 0) ans = 1;
            }
        } else {
            int mid = (lo + hi) / 2;
            CountZerosThread left = new CountZerosThread(arr, lo, mid);
            CountZerosThread right = new CountZerosThread(arr, mid + 1, hi);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans + right.ans;
        }
    }
}
~~~
~~~check
java.util.function.Function<int[], Integer> zeros = b -> { CountZerosThread t = new CountZerosThread(b, 0, b.length); t.run(); return t.ans; };
Check.check("zeros in {0, 0, 1}", 2, () -> zeros.apply(new int[]{0, 0, 1}));
Check.check("zeros in {1, 0, 2, 0, 0, 3, 4, 0}", 4, () -> zeros.apply(new int[]{1, 0, 2, 0, 0, 3, 4, 0}));
Check.check("zeros in 100 elements, every 5th is 0", 20, () -> {
    int[] b = new int[100];
    for (int i = 0; i < 100; i++) b[i] = (i % 5 == 0) ? 0 : 1;
    return zeros.apply(b);
});
~~~
~~~solution
class CountZerosThread extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi;
    int ans;

    CountZerosThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] == 0) ans++;
            }
        } else {
            int mid = (lo + hi) / 2;
            CountZerosThread left = new CountZerosThread(arr, lo, mid);
            CountZerosThread right = new CountZerosThread(arr, mid, hi);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans + right.ans;
        }
    }
}
~~~
```

## Recap

- The fork-join shape stays the same. Only the base case and the combine change.
- A search's base case changes `ans` only when it finds what settles it: `if (hit) ans = true;` for "any", `if (counterexample) ans = false;` for "all". Never `ans = (test)` on every pass.
- Combine "any" with `||`, "all" with `&&`, sums and counts with `+`. Loop with `i < hi`, never `i <= hi`.
- A split must have `lo < mid < hi` and halves `[lo, mid)` and `[mid, hi)`. Uneven is fine. `mid = hi / 2` and `mid + 1` are not.
- Only `left.start(); right.run(); left.join();` overlaps the halves. Other orders that join before reading are correct but slow. Reading `left.ans` before the join is a bug.
