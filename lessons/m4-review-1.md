# Review: threads and fork-join

By the end of this lesson you can tell which idea a threads or fork-join problem needs (starting and joining, working out the possible outputs, the fork-join shape, counting its threads, or a `RecursiveTask`) and write the code for it.

The steps are mixed on purpose. In a real problem nobody tells you which idea to use. If a step feels rusty, the hints and the explanations after each question repeat the key point.

## Step 1: Start, run and join

Three facts from the Threads unit:

- `t.start()` hands the job to a new thread and returns at once. `t.run()` makes no thread: the current thread does the job itself.
- `t.join()` makes the current thread wait until `t` is finished. It can throw `InterruptedException`.
- To get overlap, **start all the threads first, then join them all**.

```java
Thread a = new Thread(jobA);
Thread b = new Thread(jobB);
a.start();       // both threads are running now
b.start();
a.join();        // only now do we wait
b.join();
```

```quiz
Job A and job B each take 2 seconds. Main runs this:

~~~java
Thread a = new Thread(jobA);
Thread b = new Thread(jobB);
a.run();
b.start();
b.join();
~~~

About how long does it take, and why?

- [ ] About 2 seconds: `a` and `b` run at the same time. :: `a.run()` makes no new thread. Main does job A itself, and it only reaches `b.start()` when job A is done.
- [x] About 4 seconds: main does job A itself in `a.run()`, and only then starts `b` and waits for it.
- [ ] About 2 seconds: nobody waits for `a`, because `a` is never joined. :: `run()` is an ordinary method call. Main does all of job A before it goes on to the next line, so it does wait, just in a different way.
- [ ] About 4 seconds: `b.join()` waits for both `a` and `b`. :: `join()` waits only for the thread it is called on. The first 2 seconds come from main doing job A itself.

> `run()` is a plain method call on the current thread, so job A uses 2 seconds of main's time before `b` is even started. Then `b` runs for 2 seconds while main waits in `join()`. Nothing overlaps. With `a.start(); b.start();` first and both joins after, it would take about 2 seconds.
```

```code
title: Run them all and wait
hint: Make an array `Thread[] threads` the same length as `jobs`, and fill it in a first loop with `new Thread(jobs[i])`, calling `start()` on each.
hint: Do the joining in a second loop, after every thread is started.
hint: `join()` throws `InterruptedException`. Put each `join()` in a try/catch that restores the flag with `Thread.currentThread().interrupt();`.
Write `static void runAndWait(Runnable[] jobs)`. It runs every job on its own new thread, all at the same time, and returns only after every job has finished.

The check gives you three jobs that each wait up to 300 ms for the other two to start. They only pass if all the jobs are running at once.

~~~starter
static void runAndWait(Runnable[] jobs) {
    for (Runnable job : jobs) {
        job.run();
    }
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.*;
int n = 3;
Thread[] ran = new Thread[n];
boolean[] sawOthers = new boolean[n];
boolean[] finished = new boolean[n];
CountDownLatch allIn = new CountDownLatch(n);
Runnable[] jobs = new Runnable[n];
for (int i = 0; i < n; i++) {
    int k = i;
    jobs[k] = () -> {
        ran[k] = Thread.currentThread();
        allIn.countDown();
        try { sawOthers[k] = allIn.await(300, TimeUnit.MILLISECONDS); Thread.sleep(50); } catch (InterruptedException e) { }
        finished[k] = true;
    };
}
boolean[] doneAtReturn = new boolean[1];
Check.check("number of jobs that ran on a new thread", 3, () -> {
    Thread caller = Thread.currentThread();
    runAndWait(jobs);
    doneAtReturn[0] = finished[0] && finished[1] && finished[2];
    int c = 0;
    for (Thread t : ran) if (t != null && t != caller) c++;
    return c;
});
Check.check("the three jobs were running at the same time", true, () -> sawOthers[0] && sawOthers[1] && sawOthers[2]);
Check.check("all three jobs had finished when runAndWait returned", true, () -> doneAtReturn[0]);
Check.check("runAndWait with no jobs", "returned", () -> { runAndWait(new Runnable[0]); return "returned"; });
~~~
~~~solution
static void runAndWait(Runnable[] jobs) {
    Thread[] threads = new Thread[jobs.length];
    for (int i = 0; i < jobs.length; i++) {
        threads[i] = new Thread(jobs[i]);
        threads[i].start();
    }
    for (Thread t : threads) {
        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
~~~
```

## Step 2: Which outputs are possible?

Three rules from the last lesson of that unit:

1. One thread's steps happen in the order written.
2. Steps of different threads can mix in any way that keeps each thread's own order.
3. What main does before `start()` comes before that thread. What main does after `join()` comes after it. Main's own steps between `start()` and `join()` can mix with the thread's steps.

To list the outputs, take the **merges** of the threads' letters (each thread's letters stay in order), then put the fixed parts before and after.

```quiz
Select every output this program can print.

~~~java
Thread t = new Thread(() -> { System.out.print("A"); System.out.print("B"); });
Thread u = new Thread(() -> System.out.print("D"));
t.start();
System.out.print("C");
u.start();
t.join();
System.out.print("E");
u.join();
~~~

- [x] `ABCDE`
- [x] `CADBE`
- [x] `CDABE`
- [x] `ACBED`
- [ ] `DCABE` :: Main starts `u` only after it prints `C`. So `D` cannot come before `C` (Rule 3).
- [ ] `ACEBD` :: `E` comes after `t.join()`, and `t` prints `B`. So `B` must come before `E` (Rule 3).
- [ ] `BACDE` :: Thread `t` prints `A` before `B`. This output has `B` first, which breaks Rule 1.

> Three threads here: `t` prints `A` then `B`, `u` prints `D`, and main prints `C` and `E`. Three facts fix the order. `A` comes before `B` (one thread's order). `C` comes before `D` (main prints `C` before it starts `u`). `A` and `B` come before `E` (main joins `t` before it prints `E`). Nothing orders `D` and `E`: main prints `E` before it joins `u`, so `u` may still be about to print. That is why `D` can even come last.
```

```quiz
How many different outputs can this program print? Type a number.

~~~java
Thread t = new Thread(() -> {
    System.out.print("A");
    System.out.print("B");
    System.out.print("C");
});
System.out.print("x");
t.start();
System.out.print("D");
t.join();
System.out.print("y");
~~~

= 4
hint: `x` is printed before `start()`, so it is always first. `y` is printed after `join()`, so it is always last. Only the middle can change.
hint: In the middle, `t` prints `A`, `B`, `C` and main prints `D`. `D` can go in front of `A`, between two of the letters, or after `C`.

> `x` and `y` are fixed, so they add no new outputs. The middle is a merge of `ABC` with main's `D`, and `D` has four places to go: `xDABCy`, `xADBCy`, `xABDCy` and `xABCDy`.
```

Instead of listing outputs, you can write code that **checks** one. An output is possible only if you can split it into two sequences of letters, one for each thread. Walk along the output, and give each letter to whichever thread is waiting for exactly that letter next. Assume every letter is different.

```code
title: Is this output possible?
hint: Keep two counters, `i` for how many letters of `a` are used and `j` for how many of `b`.
hint: For each letter `c` of `out`: if `i < a.length()` and `a.charAt(i) == c`, add 1 to `i`. Otherwise, if `j < b.length()` and `b.charAt(j) == c`, add 1 to `j`. Otherwise this output cannot happen, so return `false`.
hint: After the loop, both strings must be used up: return `i == a.length() && j == b.length()`.
Write `static boolean possible(String a, String b, String out)`. Thread 1 prints the letters of `a` in order and thread 2 prints the letters of `b` in order. It returns `true` if `out` is one way the two threads' output can mix, and `false` otherwise. Every letter is different.

For example, `possible("AB", "C", "ACB")` is `true`, and `possible("AB", "C", "BAC")` is `false`.

~~~starter
static boolean possible(String a, String b, String out) {
    return false;
}
~~~
~~~check
Check.check("possible(\"AB\", \"C\", \"ACB\")", true, () -> possible("AB", "C", "ACB"));
Check.check("possible(\"AB\", \"C\", \"BAC\") (B before A)", false, () -> possible("AB", "C", "BAC"));
Check.check("possible(\"AB\", \"CD\", \"CABD\")", true, () -> possible("AB", "CD", "CABD"));
Check.check("possible(\"AB\", \"CD\", \"ABC\") (D is missing)", false, () -> possible("AB", "CD", "ABC"));
Check.check("possible(\"AB\", \"CD\", \"ABCDE\") (E is extra)", false, () -> possible("AB", "CD", "ABCDE"));
Check.check("possible(\"\", \"XY\", \"XY\")", true, () -> possible("", "XY", "XY"));
Check.check("possible(\"XY\", \"\", \"YX\")", false, () -> possible("XY", "", "YX"));
~~~
~~~solution
static boolean possible(String a, String b, String out) {
    int i = 0;
    int j = 0;
    for (int k = 0; k < out.length(); k++) {
        char c = out.charAt(k);
        if (i < a.length() && a.charAt(i) == c) {
            i++;
        } else if (j < b.length() && b.charAt(j) == c) {
            j++;
        } else {
            return false;
        }
    }
    return i == a.length() && j == b.length();
}
~~~
```

## Step 3: The fork-join shape

A fork-join job splits an array range `[lo, hi)` into halves until a piece is small (below the cutoff). Then it loops over the piece. The shape never changes:

```java
public void run() {
    if (hi - lo < CUTOFF) {
        // base case: loop over [lo, hi), update ans
    } else {
        int mid = (lo + hi) / 2;
        // make left on [lo, mid) and right on [mid, hi)
        left.start();
        right.run();
        // left.join() in a try/catch
        ans = left.ans + right.ans;     // combine: + for counts, || for any, && for all
    }
}
```

Only the base case and the combine change from one problem to the next. For a count, the base case adds 1 to `ans` for each element that qualifies, and the combine is `+`.

```code
mode: class
title: MultiplesThread
hint: In the base case, loop `i` from `lo` while `i < hi`, and add 1 to `ans` when `arr[i] % d == 0`.
hint: In the `else`, find `mid`, then make `left` over `[lo, mid)` and `right` over `[mid, hi)`. Pass `d` to both constructors.
hint: Use `left.start(); right.run();`, then `left.join()` in a try/catch that restores the interrupt flag and returns. After the join, `ans = left.ans + right.ans;`.
Write the `else` branch of `run()` in `MultiplesThread`. When it finishes, `ans` is how many of `arr[lo]` to `arr[hi - 1]` are multiples of `d` (they leave remainder 0 when divided by `d`). The base case is already written. Split at `mid = (lo + hi) / 2` and use `left.start(); right.run(); left.join();`.

The checks call `run()` on a root over the whole array and also count how many threads you start.

~~~starter
class MultiplesThread extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi, d;
    int ans;

    MultiplesThread(int[] arr, int lo, int hi, int d) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.d = d;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] % d == 0) ans++;
            }
        } else {
        }
    }
}
~~~
~~~check
import java.lang.management.*;
ThreadMXBean mx = ManagementFactory.getThreadMXBean();
Check.check("multiples of 3 in {3, 4, 6} (base case only)", 2, () -> { MultiplesThread t = new MultiplesThread(new int[]{3, 4, 6}, 0, 3, 3); t.run(); return t.ans; });
Check.check("multiples of 5 among 1 to 16", 3, () -> {
    int[] nums = new int[16];
    for (int i = 0; i < 16; i++) nums[i] = i + 1;
    MultiplesThread t = new MultiplesThread(nums, 0, 16, 5); t.run(); return t.ans;
});
Check.check("multiples of 7 among 0 to 998 (an odd length)", 143, () -> {
    int[] nums = new int[999];
    for (int i = 0; i < 999; i++) nums[i] = i;
    MultiplesThread t = new MultiplesThread(nums, 0, 999, 7); t.run(); return t.ans;
});
Check.check("threads started while counting 16 elements", 7L, () -> {
    long before = mx.getTotalStartedThreadCount();
    MultiplesThread t = new MultiplesThread(new int[16], 0, 16, 2); t.run();
    return mx.getTotalStartedThreadCount() - before;
});
~~~
~~~solution
class MultiplesThread extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi, d;
    int ans;

    MultiplesThread(int[] arr, int lo, int hi, int d) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.d = d;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] % d == 0) ans++;
            }
        } else {
            int mid = (lo + hi) / 2;
            MultiplesThread left = new MultiplesThread(arr, lo, mid, d);
            MultiplesThread right = new MultiplesThread(arr, mid, hi, d);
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

```quiz
A student starts both halves on new threads, but joins only one of them:

~~~java
left.start();
right.start();
try { left.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
ans = left.ans + right.ans;
~~~

What goes wrong?

- [ ] Nothing: both halves were started before the join, so both are done by the combine. :: Starting a thread does not mean it has finished. Only `join()` waits, and nothing waits for `right`.
- [x] `right.ans` may be read before the right thread has finished, so `ans` can be too small.
- [ ] It only wastes a thread; the answer is always right. :: It does start one thread more than needed, but that is not the worst part. Nothing waits for `right`, so its answer may not be ready yet.
- [ ] `left.join()` waits for both threads, because they were started together. :: `join()` waits only for the thread it is called on, here `left`.

> `join()` waits for one thread: the one it is called on. Every answer you read must come from a thread you joined, or from a `run()` the current thread did itself. That is why the shape is `left.start(); right.run(); left.join();`: when `right.run()` returns, the right half is already done, so one join is enough.
```

## Step 4: Count the threads

The calls of a fork-join form a tree. A range splits when `hi - lo < CUTOFF` is **false**, so a range of length exactly `CUTOFF` still splits. A split of length `n` makes halves of length `n / 2` and `n - n / 2`. At an odd length the second half is one longer.

- With `left.start(); right.run();`, `start()` is called once per split.
- With `left.start(); right.start();`, it is called twice per split.
- The root is never started: the client calls `run()` on it.

A worked example, length 25, `CUTOFF = 10`: 25 splits into 12 and 13. Both are at least 10, so both split, into 6 and 6, and 6 and 7. All of those are below 10. Splits: 1 + 2 = 3, so `start()` is called 3 times.

```quiz
Length 50, `CUTOFF = 7`, split in half, using `left.start(); right.run(); left.join();`. How many times is `start()` called in total? Type a number.

= 9
hint: Halve with `n / 2` and `n - n / 2`: 50 gives 25 and 25. Then 25 gives 12 and 13. Which of those are still at least 7?
hint: 12 and 13 split into 6 and 6, and 6 and 7. Does the 7 split again? Its length is not below the cutoff.
hint: Splits: 50 (1), 25 and 25 (2), 12, 12, 13, 13 (4), then the two 7s that come from the 13s (2). 1 + 2 + 4 + 2 = 9.

> The 7s are the tricky ones: 7 is not below 7, so they split too, into 3 and 4. The splits are 50, two 25s, two 12s, two 13s and two 7s: 9 in all. Each split starts one thread, and the root is not started.
```

```quiz
Same array of 50 and `CUTOFF = 7`, but the split now says `left.start(); right.start();` and both are joined. How many times is `start()` called in total? Type a number.

= 18
hint: The tree is the same as before, so there are still 9 splits.
hint: Now each split calls `start()` twice, once per child.

> The tree does not change: it still has 9 splits. But every split now starts both of its children, so `start()` is called 2 times per split: 18 times. (With `right.run()` it is one per split.)
```

Now let the code do the walking. The size of the **biggest base-case piece** tells you how much work one thread does in the worst case. It comes from the same recursion on `n / 2` and `n - n / 2`.

```code
title: The biggest piece
hint: The base case: if `n < cutoff`, this range is a leaf, so its length is `n`. Return `n`.
hint: Otherwise the range splits into lengths `n / 2` and `n - n / 2`. Find the biggest piece in each with a recursive call.
hint: Return the larger of the two recursive answers: `Math.max(biggestPiece(n / 2, cutoff), biggestPiece(n - n / 2, cutoff))`.
Write `static int biggestPiece(int n, int cutoff)`. It returns the length of the longest base-case range in the fork-join tree for a range of length `n`. A range splits into `n / 2` and `n - n / 2` when `n` is not below `cutoff`. Assume `cutoff` is at least 2.

For example, `biggestPiece(9, 10)` is `9` (no split), and `biggestPiece(10, 10)` is `5` (it splits into 5 and 5).

~~~starter
static int biggestPiece(int n, int cutoff) {
    return 0;
}
~~~
~~~check
Check.check("biggestPiece(9, 10)", 9, () -> biggestPiece(9, 10));
Check.check("biggestPiece(10, 10)", 5, () -> biggestPiece(10, 10));
Check.check("biggestPiece(64, 16)", 8, () -> biggestPiece(64, 16));
Check.check("biggestPiece(50, 7)", 6, () -> biggestPiece(50, 7));
Check.check("biggestPiece(100, 10)", 7, () -> biggestPiece(100, 10));
Check.check("biggestPiece(5, 100)", 5, () -> biggestPiece(5, 100));
~~~
~~~solution
static int biggestPiece(int n, int cutoff) {
    if (n < cutoff) {
        return n;
    }
    return Math.max(biggestPiece(n / 2, cutoff), biggestPiece(n - n / 2, cutoff));
}
~~~
```

## Step 5: From threads to a RecursiveTask

In the ForkJoin framework, the same job is a `RecursiveTask<V>`. The translation table:

| Plain threads | ForkJoin framework |
| --- | --- |
| `extends Thread` | `extends RecursiveTask<V>` |
| `public void run()` | `protected V compute()` |
| answer in an `ans` field | the method **returns** the answer |
| `left.start()` | `left.fork()` |
| `left.join()`, then read `left.ans` | `left.join()`, which **returns** the answer |
| `right.run()` | `right.compute()` |

The client runs the root with `ForkJoinPool.commonPool().invoke(root)`. The order stays `fork`, then `compute`, then `join`. Parallel streams (`list.parallelStream()`) run on the same common pool.

Here is a thread job, shortened. It counts the negative numbers in a range:

```java
public void run() {
    if (hi - lo < CUTOFF) {
        for (int i = lo; i < hi; i++) if (arr[i] < 0) ans++;
    } else {
        // left on [lo, mid), right on [mid, hi)
        left.start(); right.run(); /* left.join() in a try/catch */
        ans = left.ans + right.ans;
    }
}
```

```code
mode: class
title: NegativesTask
hint: Use the table: `extends RecursiveTask<Integer>` and `protected Integer compute()`. There is no `ans` field to write to.
hint: Base case: `int count = 0;`, loop over `[lo, hi)`, add 1 for each `arr[i] < 0`, and `return count;`.
hint: Split case: `left.fork(); int r = right.compute(); int l = left.join(); return l + r;`.
Write `NegativesTask`, the ForkJoin version of the job above. `compute()` returns how many of `arr[lo]` to `arr[hi - 1]` are negative. Use the cutoff given, split at `mid = (lo + hi) / 2`, and use `fork`, `compute` and `join` in that order.

~~~starter
import java.util.concurrent.*;

class NegativesTask extends RecursiveTask<Integer> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    NegativesTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Integer compute() {
        return 0;
    }
}
~~~
~~~check
import java.util.concurrent.*;
int[] big = new int[50001];
for (int i = 0; i < big.length; i++) big[i] = (i % 3 == 0) ? -i - 1 : i;
Check.check("negatives in {-1, 2, -3}", 2, () -> ForkJoinPool.commonPool().invoke(new NegativesTask(new int[]{-1, 2, -3}, 0, 3)));
Check.check("negatives in an empty range", 0, () -> ForkJoinPool.commonPool().invoke(new NegativesTask(new int[0], 0, 0)));
Check.check("negatives in 50,001 numbers (every third is negative)", 16667, () -> ForkJoinPool.commonPool().invoke(new NegativesTask(big, 0, big.length)));
Check.check("negatives in 5,000 zeros", 0, () -> ForkJoinPool.commonPool().invoke(new NegativesTask(new int[5000], 0, 5000)));
~~~
~~~solution
import java.util.concurrent.*;

class NegativesTask extends RecursiveTask<Integer> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    NegativesTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Integer compute() {
        if (hi - lo < CUTOFF) {
            int count = 0;
            for (int i = lo; i < hi; i++) {
                if (arr[i] < 0) count++;
            }
            return count;
        }
        int mid = (lo + hi) / 2;
        NegativesTask left = new NegativesTask(arr, lo, mid);
        NegativesTask right = new NegativesTask(arr, mid, hi);
        left.fork();
        int r = right.compute();
        int l = left.join();
        return l + r;
    }
}
~~~
```

You do not always have to write the task yourself. A parallel stream does the splitting for you, on the same pool.

```code
title: Count the long words in parallel
hint: Start from `words.parallelStream()`, not `words.stream()`.
hint: Keep only the long words with `filter(w -> w.length() > 3)`.
hint: End the pipeline with `count()`. It returns a `long`, so cast it: `(int) words.parallelStream().filter(...).count()`.
Write `static int countLong(List<String> words)`. It returns how many words have more than 3 letters, using a **parallel** stream (`words.parallelStream()`). For `["tree", "a", "forks", "to"]` it is `2`.

~~~starter
import java.util.*;

static int countLong(List<String> words) {
    return 0;
}
~~~
~~~check
import java.util.*;
import java.util.stream.*;
boolean[] usedParallel = {false};
List<String> many = new ArrayList<String>() {
    public Stream<String> parallelStream() { usedParallel[0] = true; return super.parallelStream(); }
};
for (int i = 0; i < 1000; i++) many.add(i % 4 == 0 ? "tall" : "up");
Check.check("countLong([tree, a, forks, to])", 2, () -> countLong(List.of("tree", "a", "forks", "to")));
Check.check("countLong([])", 0, () -> countLong(List.of()));
Check.check("countLong of 1000 words, a quarter of them long", 250, () -> countLong(many));
Check.check("used parallelStream()", true, () -> usedParallel[0]);
~~~
~~~solution
import java.util.*;

static int countLong(List<String> words) {
    return (int) words.parallelStream().filter(w -> w.length() > 3).count();
}
~~~
```

## Recap

- `start()` returns at once, `run()` makes no thread, and `join()` waits. Start every thread first and join them after, or the jobs run one after another.
- Possible outputs: each thread keeps its own order, different threads mix freely, and what main does before `start()` and after `join()` is fixed.
- Fork-join: the shape stays the same (`left.start(); right.run(); left.join();`, then combine). Only the base case and the combine change. Read an answer only after the join.
- Count threads from the tree: a range of exactly `CUTOFF` still splits; the halves are `n / 2` and `n - n / 2`; `start()` calls are the splits, or twice that if both children are started.
- A `RecursiveTask<V>` returns its answer from `compute()`, using `fork`, `compute`, `join`. A parallel stream runs on the same pool.
