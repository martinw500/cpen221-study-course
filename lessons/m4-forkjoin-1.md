# Divide and conquer with threads

By the end of this lesson you can write the standard fork-join sum: split the range in half, run the two halves at the same time with `left.start(); right.run(); left.join();`, and add the answers.

## Step 1: Faster, not just at the same time

In the Threads unit you split an array into a few chunks and gave each chunk its own thread: for example, 4 threads that each sum a quarter of the array, then add the 4 answers. It works. This lesson shows why it is a weak design and what to do instead.

First, two words that people mix up:

- **Parallelism**: use extra cores to finish **one** job **faster**. Summing a huge array on 8 cores is parallelism.
- **Concurrency**: several tasks are in progress at the same time and **share** something, like a bank account or a list, and you must manage that sharing correctly. Unit 3 is about this.

Fork-join is parallelism.

```quiz
Which of these are **parallelism** (using more cores to finish one job faster)? Select all.

- [x] Splitting a 10-million-element array sum across 8 cores.
- [ ] Two bank tellers (threads) updating the same account balance, without losing a deposit. :: That is concurrency: the hard part is sharing one balance safely, not speed.
- [x] Checking which of a million numbers are prime, a block of numbers per core.
- [ ] A web server that keeps a shared count of visitors while many clients connect. :: Many tasks share one counter. Getting the count right is a concurrency problem.

> Parallelism is about speed: split one big computation so several cores work on it. Concurrency is about correctly sharing something between tasks that run at the same time. Fork-join is parallelism: each thread works on its own part of the array, so there is almost nothing to share.
```

Now, what is wrong with "4 threads, one quarter each"?

1. **You don't know how many cores are free.** Other programs use cores too. Say the whole job takes 12 seconds on one core, and 3 cores are free. Cut it into 3 pieces of 4 seconds: the 3 cores run them side by side, and the job is done at 4 seconds. Cut it into 4 pieces of 3 seconds instead: only 3 pieces can run at once, so the 4th waits until a core is free at 3 seconds, and the job ends at 6 seconds. One extra piece made it 1.5 times slower.
2. **Pieces can be uneven.** If one quarter happens to be slow (say its numbers are expensive to check), the other 3 threads finish early and sit idle.

The fix is **many small pieces**. Cut the same job into 12 pieces of 1 second: each core takes a new piece as soon as it is free, and all 12 are done at 4 seconds. Small pieces fit whatever number of cores is free.

The next task turns the core-count example into code. Work is split into equal pieces, and a core takes the next piece as soon as it is free. So the pieces run in **rounds**: in each round, up to `cores` pieces run side by side.

```java
// 12 seconds of work, 4 pieces of 3 s each, 3 cores:
// round 1: pieces 1, 2, 3   (0 s to 3 s)
// round 2: piece 4          (3 s to 6 s)   -> finishes at 6
```

```code
title: When does it finish?
hint: Each piece takes `work / pieces` seconds.
hint: The number of rounds is `pieces / cores`, rounded **up**: 4 pieces on 3 cores is 2 rounds. A loop works (`while` pieces are left, take away `cores` and count a round), or use `(pieces + cores - 1) / cores`.
hint: Return `rounds * (work / pieces)`.
Write `static int finishTime(int work, int pieces, int cores)`. The work is split into `pieces` equal pieces (you can assume `work` divides evenly), and `cores` cores run them in rounds as above. Return the time the last piece finishes.

For example, `finishTime(12, 3, 3)` is `4` and `finishTime(12, 4, 3)` is `6`.

~~~starter
static int finishTime(int work, int pieces, int cores) {
    return work / cores;
}
~~~
~~~check
Check.check("finishTime(12, 3, 3)", 4, () -> finishTime(12, 3, 3));
Check.check("finishTime(12, 4, 3)", 6, () -> finishTime(12, 4, 3));
Check.check("finishTime(12, 2, 3) (only 2 pieces, so a core sits idle)", 6, () -> finishTime(12, 2, 3));
Check.check("finishTime(12, 12, 3)", 4, () -> finishTime(12, 12, 3));
Check.check("finishTime(1000, 100, 3)", 340, () -> finishTime(1000, 100, 3));
~~~
~~~solution
static int finishTime(int work, int pieces, int cores) {
    int rounds = (pieces + cores - 1) / cores;
    return rounds * (work / pieces);
}
~~~
```

Look at the last check: 100 small pieces on 3 cores take 340, only 2% more than the perfect 333.

```quiz
A program sums an array with exactly 4 threads, one quarter each. On a machine with 4 free cores, which part could make it barely faster than one thread?

- [ ] Nothing: 4 threads on 4 cores always give a 4x speedup. :: Only if all 4 quarters take the same time. If one is slow, the others finish and wait.
- [x] One quarter takes much longer than the others, so 3 cores sit idle while the slow one finishes.
- [ ] The threads are started with `start()`. :: `start()` is what makes them run at the same time. That is not the problem.
- [ ] The answers are added together at the end. :: Adding 4 numbers takes no time at all compared with summing millions.

> This is called **load imbalance**: the job is only done when the slowest piece is done. With 4 big pieces, one slow piece holds everyone up. With many small pieces, a core that finishes early just takes another piece.
```

## Step 2: Many small pieces, by recursion

How do you make many small pieces without writing a loop that creates thousands of threads by hand? Use **divide and conquer**, the recursion you know from Module 3: split the range in half, handle each half the same way, and stop splitting when a range is small enough.

A range is written `[lo, hi)`: it includes `lo` and stops just before `hi`, as in your `SumThread`. Its length is `hi - lo`. The split point is `mid = (lo + hi) / 2`, which gives the two halves `[lo, mid)` and `[mid, hi)`. Together they cover every index exactly once.

When do you stop? Making a thread costs far more than adding a few numbers. So below a size called the **sequential cutoff**, the range is not split; one thread just loops over it. That is the **base case**. Cutoffs of about 500 to 1000 are typical, and the best value is found by measuring. Small examples use tiny cutoffs so you can follow the splits by hand.

In code, the cutoff is a constant at the top of the class: `static final int CUTOFF = 1000;`. `static` means the whole class shares one copy, and `final` means it never changes. Code in the class just writes `CUTOFF`.

Here is the tree of ranges for `[0, 10)` with `CUTOFF = 4`. A range splits when its length is **not** below 4:

```text
[0, 10)  length 10: split at 5
  [0, 5)   length 5: split at 2
    [0, 2)   base case
    [2, 5)   base case
  [5, 10)  length 5: split at 7
    [5, 7)   base case
    [7, 10)  base case
```

The key line is the test `hi - lo < cutoff`. A range of length exactly 4 still splits.

```code
title: List the base cases
hint: Start with the test from the example: `if (hi - lo < cutoff)`. In that case add the range as text and stop.
hint: The text is `"[" + lo + ", " + hi + ")"`, the same shape as in the tree.
hint: Otherwise compute `int mid = (lo + hi) / 2;` and call `leaves` on `[lo, mid)` and then on `[mid, hi)`, passing the same `cutoff` and `out`.
Write `static void leaves(int lo, int hi, int cutoff, List<String> out)`. It adds every base-case range of the tree for `[lo, hi)` to `out`, from left to right, as text like `"[0, 2)"`.

For example, `leaves(0, 10, 4, out)` leaves `out` as `[[0, 2), [2, 5), [5, 7), [7, 10)]`.

~~~starter
import java.util.*;

static void leaves(int lo, int hi, int cutoff, List<String> out) {
    out.add("[" + lo + ", " + hi + ")");
}
~~~
~~~check
import java.util.*;
Check.check("leaves(0, 10, 4)", List.of("[0, 2)", "[2, 5)", "[5, 7)", "[7, 10)"), () -> { List<String> o = new ArrayList<>(); leaves(0, 10, 4, o); return o; });
Check.check("leaves(0, 3, 4)", List.of("[0, 3)"), () -> { List<String> o = new ArrayList<>(); leaves(0, 3, 4, o); return o; });
Check.check("leaves(0, 8, 4) (length 4 still splits)", List.of("[0, 2)", "[2, 4)", "[4, 6)", "[6, 8)"), () -> { List<String> o = new ArrayList<>(); leaves(0, 8, 4, o); return o; });
Check.check("leaves(20, 30, 4)", List.of("[20, 22)", "[22, 25)", "[25, 27)", "[27, 30)"), () -> { List<String> o = new ArrayList<>(); leaves(20, 30, 4, o); return o; });
~~~
~~~solution
import java.util.*;

static void leaves(int lo, int hi, int cutoff, List<String> out) {
    if (hi - lo < cutoff) {
        out.add("[" + lo + ", " + hi + ")");
    } else {
        int mid = (lo + hi) / 2;
        leaves(lo, mid, cutoff, out);
        leaves(mid, hi, cutoff, out);
    }
}
~~~
```

```quiz
Sam writes a fork-join sum of 1,000,000 numbers with `CUTOFF = 2`, so the ranges split all the way down to single elements. Each split makes one new thread. What happens?

- [ ] The sum comes out wrong. :: Every element is still in exactly one range, so the sum is still right.
- [x] The sum is right, but slow: it makes about a million threads, and making a thread costs far more than adding one number.
- [ ] It stops with an error, because Java allows at most 1000 threads. :: There is no such rule. The problem is cost: every thread takes time and memory to make.
- [ ] It is faster than with `CUTOFF = 1000`, because there are more pieces to share between the cores. :: More pieces help only while each piece is worth a thread. Here each piece is one addition, so making its thread costs far more than the work it does.

> With `CUTOFF = 2` almost every element gets its own range, and almost every range costs a new thread. Most of the time goes into making threads, not adding. A cutoff of about 1000 turns the bottom levels of the tree into plain loops on one thread: far fewer threads, and still plenty of pieces for the cores.
```

## Step 3: start the left, run the right, join the left

Now give the halves to threads. A range that splits makes two helpers, `left` and `right`. You could start both and then join both. But then the current thread does nothing but wait. A better shape uses the current thread for one half:

```java
left.start();   // 1. the left half begins on a new thread
right.run();    // 2. meanwhile, THIS thread does the right half itself
left.join();    // 3. then wait for the left half to finish
```

You met this idea in the first Threads lesson: start the other threads first, then do your own job with `run()`. Here it halves the number of threads, because each split starts one thread instead of two.

The order of the three lines matters:

- `start` must come before `run`, so the left half is already going while this thread works.
- `join` must come after `run`. Joining first would make this thread wait for the left half before it even begins the right half.
- `join` must come before you read the left's answer.

`join()` can throw `InterruptedException`. As in the Threads unit, `run()` can't say `throws`, so catch it, put the flag back with `Thread.currentThread().interrupt()`, and stop.

```quiz
In a split, why does the current thread call `right.run()` instead of `right.start()`?

- [ ] `right.start()` would give the wrong answer. :: Starting both and joining both also gives the right answer. It just makes more threads than it needs.
- [x] Otherwise this thread would only sit and wait at the joins, so it might as well do the right half itself, and each split makes one new thread instead of two.
- [ ] `right.run()` makes the right half run on a new thread. :: `run()` never makes a thread. It is an ordinary call on the current thread, which is exactly the point.
- [ ] A thread object can only be started once, and `right` was already started. :: `right` was never started. Nobody calls `start()` on it.

> The current thread has to wait for the left half anyway. Doing the right half itself in the meantime gives the same overlap as starting a second thread, without the cost of making one. Across the whole tree that halves the number of threads created.
```

```code
title: The three lines
hint: Right now both halves run on the current thread, one after the other. Which half should get its own thread, and which call makes one?
hint: `left.start();` first, then `right.run();`, then wait for `left`.
hint: Put `left.join();` inside `try { ... } catch (InterruptedException e) { Thread.currentThread().interrupt(); }`.
Write `static void forkJoin(Thread left, Runnable right)`. It runs `left` on its own thread and `right` on the current thread, so the two overlap, and returns only after `left` has finished. If the wait is interrupted, restore the interrupt flag.

The check gives you two halves that notice whether the other one is running at the same time.

~~~starter
static void forkJoin(Thread left, Runnable right) {
    left.run();
    right.run();
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.*;
CountDownLatch leftIn = new CountDownLatch(1), rightIn = new CountDownLatch(1);
Thread[] who = new Thread[2], caller = new Thread[1];
boolean[] saw = new boolean[2], leftDoneAtReturn = new boolean[1];
boolean[] leftDone = {false};
Thread left = new Thread(() -> {
    who[0] = Thread.currentThread();
    leftIn.countDown();
    try { saw[0] = rightIn.await(1, TimeUnit.SECONDS); Thread.sleep(300); } catch (InterruptedException e) { }
    leftDone[0] = true;
});
Runnable right = () -> {
    who[1] = Thread.currentThread();
    rightIn.countDown();
    try { saw[1] = leftIn.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
};
Check.check("where the halves ran (left, right)", List.of("a new thread", "the caller"), () -> {
    caller[0] = Thread.currentThread();
    forkJoin(left, right);
    leftDoneAtReturn[0] = leftDone[0];
    List<String> where = new ArrayList<>();
    for (Thread t : who) where.add(t == null ? "never ran" : t == caller[0] ? "the caller" : "a new thread");
    return where;
});
Check.check("the two halves ran at the same time", true, () -> saw[0] && saw[1]);
Check.check("left had finished when forkJoin returned", true, () -> leftDoneAtReturn[0]);
~~~
~~~solution
static void forkJoin(Thread left, Runnable right) {
    left.start();
    right.run();
    try {
        left.join();
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
}
~~~
```

## Step 4: The whole fork-join sum

Put Steps 2 and 3 together in a `SumThread`, the same class shape as in the Threads unit: fields `arr`, `lo`, `hi` and `ans`, plus the constant `CUTOFF`. In the base case it loops. Otherwise it makes two new `SumThread`s for the halves, uses the three lines, and adds their answers:

```java
public void run() {
    if (hi - lo < CUTOFF) {                       // base case: just loop
        for (int i = lo; i < hi; i++) ans += arr[i];
    } else {
        int mid = (lo + hi) / 2;
        SumThread left = new SumThread(arr, lo, mid);
        SumThread right = new SumThread(arr, mid, hi);
        left.start();
        right.run();
        try {
            left.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        ans = left.ans + right.ans;               // combine, after the join
    }
}
```

Each helper's `run()` does the same thing on its smaller range, so the splitting repeats until every range is below the cutoff.

How does a client start it all? It makes one `SumThread` for the whole array and calls **`run()`** on it, not `start()`:

```java
SumThread root = new SumThread(arr, 0, arr.length);
root.run();          // the client's own thread does the root
return root.ans;
```

At the root there is nothing yet to run beside it. `root.start(); root.join();` would make an extra thread only to wait for it.

```quiz
A client writes this to sum `arr`. What is wrong?

~~~java
SumThread root = new SumThread(arr, 0, arr.length);
root.start();
return root.ans;
~~~

- [ ] Nothing: it returns the sum. :: `start()` returns right away, so `root.ans` is read while the root thread may still be working.
- [x] It reads `root.ans` before the root has finished, so it can return 0 or a partial sum.
- [ ] It does not compile. :: It compiles. The bug only shows when it runs.
- [ ] It sums only the left half. :: The root covers the whole array. The problem is reading its answer too early.

> `start()` does not wait, so the answer is read too early. Adding `root.join()` would fix that but make a thread just to wait for it. The usual client calls `root.run()`, which does the root on the current thread and returns only when the whole sum is done.
```

```code
mode: class
title: Fork-join sum
hint: The base case is done. In the `else`, first find `mid` and make `left` for `[lo, mid)` and `right` for `[mid, hi)`, both new `SumThread`s over the same `arr`.
hint: Then the three lines: `left.start();`, `right.run();`, and `left.join();` inside a try/catch that restores the flag and returns.
hint: Last, after the join: `ans = left.ans + right.ans;`.
Finish `run()` so it sums `arr[lo]` to `arr[hi - 1]` with fork-join, split at `mid = (lo + hi) / 2`, using `left.start(); right.run(); left.join();`. The base case is already written.

The checks call `run()` on a root over the whole array, as a client would. The last check counts how many threads your code starts for 16 elements. It should be 7, one per split (lesson 3 shows how to get that number by hand). 14 means you started both halves. 0 means you called `left.run()` where `left.start()` belongs.

~~~starter
class SumThread extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi;
    long ans;

    SumThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) ans += arr[i];
        } else {
        }
    }
}
~~~
~~~check
import java.lang.management.*;
ThreadMXBean mx = ManagementFactory.getThreadMXBean();
Check.check("sum of {1, 2, 3} (base case only)", 6L, () -> { SumThread t = new SumThread(new int[]{1, 2, 3}, 0, 3); t.run(); return t.ans; });
Check.check("sum of 1 to 16", 136L, () -> {
    int[] nums = new int[16];
    for (int i = 0; i < 16; i++) nums[i] = i + 1;
    SumThread t = new SumThread(nums, 0, 16); t.run(); return t.ans;
});
Check.check("sum of 1000 numbers, some negative", -1000L, () -> {
    int[] nums = new int[1000];
    for (int i = 0; i < 1000; i++) nums[i] = (i % 2 == 0) ? i : -i - 1;
    SumThread t = new SumThread(nums, 0, 1000); t.run(); return t.ans;
});
Check.check("threads started while summing 16 elements", 7L, () -> {
    long before = mx.getTotalStartedThreadCount();
    SumThread t = new SumThread(new int[16], 0, 16); t.run();
    return mx.getTotalStartedThreadCount() - before;
});
~~~
~~~solution
class SumThread extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi;
    long ans;

    SumThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) ans += arr[i];
        } else {
            int mid = (lo + hi) / 2;
            SumThread left = new SumThread(arr, lo, mid);
            SumThread right = new SumThread(arr, mid, hi);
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

## Step 5: Put it together: count with fork-join

The same shape solves any problem where the answer for a range comes from the answers for its two halves. Counting is one: the count for `[lo, hi)` is the count for the left half plus the count for the right half. Write it from scratch this time.

```code
mode: class
title: Count the big numbers
hint: Copy the shape of `SumThread.run()`. Only the base case and the helpers' constructor calls change.
hint: In the base case, loop `i` from `lo` while `i < hi`, and add 1 to `ans` when `arr[i] > x`. In the `else`, make `left` and `right` as new `CountThread`s over `[lo, mid)` and `[mid, hi)`, passing `x` along too.
hint: Use `left.start(); right.run();`, then `left.join()` in a try/catch, then `ans = left.ans + right.ans;`.
Write `run()` for `CountThread`. When it finishes, `ans` is how many of `arr[lo]` to `arr[hi - 1]` are greater than `x`. Use fork-join with the cutoff given, split at `mid = (lo + hi) / 2`, and `left.start(); right.run(); left.join();`.

~~~starter
class CountThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi, x;
    int ans;

    CountThread(int[] arr, int lo, int hi, int x) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.x = x;
    }

    public void run() {
    }
}
~~~
~~~check
import java.lang.management.*;
ThreadMXBean mx = ManagementFactory.getThreadMXBean();
int[] data = new int[10000];
for (int i = 0; i < data.length; i++) data[i] = i % 100;
Check.check("count of {5, 9, 2} greater than 4", 2, () -> { CountThread t = new CountThread(new int[]{5, 9, 2}, 0, 3, 4); t.run(); return t.ans; });
Check.check("count greater than 89 among 10,000 numbers 0..99 repeating", 1000, () -> { CountThread t = new CountThread(data, 0, data.length, 89); t.run(); return t.ans; });
Check.check("count greater than 98 in the range [50, 9950)", 99, () -> { CountThread t = new CountThread(data, 50, 9950, 98); t.run(); return t.ans; });
Check.check("threads started while counting 10,000 elements", 15L, () -> {
    long before = mx.getTotalStartedThreadCount();
    CountThread t = new CountThread(data, 0, data.length, 50); t.run();
    return mx.getTotalStartedThreadCount() - before;
});
~~~
~~~solution
class CountThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi, x;
    int ans;

    CountThread(int[] arr, int lo, int hi, int x) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.x = x;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] > x) ans++;
            }
        } else {
            int mid = (lo + hi) / 2;
            CountThread left = new CountThread(arr, lo, mid, x);
            CountThread right = new CountThread(arr, mid, hi, x);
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

Now do the sum once more in the course's Gradle project. The file's top comment restates the rules. The grading tests check that `run` really starts, runs and joins, that negatives and the cutoff boundary work, and that the answer matches a plain loop on a large array.

```exercise
title: Fork-join array sum
file: src/main/java/practice/threads/ArraySum.java
smoke: practice.threads.ArraySumSmokeTest
grade: practice.threads.ArraySumGradeTest
solution: solutions/ArraySum.java
```

## Recap

- Parallelism uses more cores to finish one job faster. Concurrency is about tasks sharing things safely. Fork-join is parallelism.
- A fixed number of big pieces is fragile: it ignores how many cores are free, and one slow piece leaves the others idle. Use many small pieces.
- Divide and conquer makes the pieces: split `[lo, hi)` at `mid = (lo + hi) / 2` into `[lo, mid)` and `[mid, hi)`. Below the sequential cutoff, just loop.
- In a split: `left.start(); right.run(); left.join();`, then combine. The current thread does the right half, so each split starts one thread.
- The client makes a root for the whole array and calls `run()` on it, then reads its answer.
