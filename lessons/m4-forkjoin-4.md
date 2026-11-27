# The ForkJoin framework

```video
5wgZYyvIVJk | How ForkJoinPool works · Defog Tech · 13 min
```

By the end of this lesson you can rewrite a fork-join computation with Java's ForkJoin framework: a `RecursiveTask<V>` whose `compute()` uses `fork()`, `compute()` and `join()`, started with `ForkJoinPool.commonPool().invoke(...)`.

## Step 1: Threads are too heavy; use a pool

Your `SumThread` starts one Java thread per split. That is a lot of threads. With a cutoff of 1000, summing an array of 20 million elements starts 32,767 of them (your `countStarts` from lesson 3 gives that number). Each Java thread is expensive: it gets its own call stack in memory, and the operating system has to set it up and tear it down. Creating tens of thousands of Java threads is just a bad idea. Timed on a laptop, the thread version of the sum was far **slower** than a plain loop.

The fix is to keep two ideas apart:

- A **task** is a piece of work with a result, like "sum `[0, 5000)`". Tasks are cheap, ordinary objects.
- A **thread** is what actually runs instructions.

Java's **ForkJoin framework** (in `java.util.concurrent`) keeps a **pool**: a small, fixed set of worker threads, about one per core. You create as many tasks as you like. Each worker takes a task, runs it, and takes the next one as soon as it is free. A task that splits hands one half to the pool, where an idle worker can grab it. Thousands of tasks, but only a handful of threads.

```quiz
Why does the ForkJoin framework run thousands of small tasks on only a few threads, instead of one thread per task?

- [ ] Java does not allow more threads than cores. :: It does: a `SumThread` sum of 20 million elements starts 32,767 threads. It is just slow.
- [x] Each thread costs memory and setup time, and more threads than cores cannot run at once anyway. A few workers that each run many cheap tasks get the same parallel work done.
- [ ] Tasks run faster than threads because they skip the base case. :: A task does the same work as a thread. The saving is in not creating a thread for each piece.
- [ ] With few threads, the halves no longer need to be joined. :: You still wait for a forked task before using its result. The next steps show how.

> A core runs one thread at a time, so 32,767 threads on 8 cores mostly wait, and each one still had to be created. A pool keeps about one worker per core busy, and tasks are cheap objects. That keeps the many-small-pieces benefit from lesson 1 without the cost of many threads.
```

You can simulate a pool. Workers take tasks in order. Each task goes to whichever worker is free **earliest** (the lowest-numbered one if several tie). The work is done when the last worker finishes.

```java
// tasks {3, 3, 3, 3}, 3 workers:
// worker 0: task 0 (0 to 3), then task 3 (3 to 6)
// worker 1: task 1 (0 to 3)
// worker 2: task 2 (0 to 3)          -> all done at 6
```

```code
title: Simulate a pool
hint: For each worker, keep track of the time it becomes free. Each new task goes to the worker that is free earliest.
hint: Use an array `int[] free = new int[workers];` (all 0 at the start). For each task in order, find the index `w` with the smallest `free[w]` (the first one if several tie), then do `free[w] += task`.
hint: After all the tasks, return the largest value in `free`. A loop with `Math.max` finds it.
Write `static int finishTime(int[] tasks, int workers)`. `tasks[i]` is how long task `i` takes. Hand out the tasks in order as described above and return the time the last one finishes.

~~~starter
static int finishTime(int[] tasks, int workers) {
    int total = 0;
    for (int t : tasks) total += t;
    return total / workers;
}
~~~
~~~check
Check.check("finishTime({3, 3, 3, 3}, 3)", 6, () -> finishTime(new int[]{3, 3, 3, 3}, 3));
Check.check("finishTime(twelve 1s, 3)", 4, () -> finishTime(new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, 3));
Check.check("finishTime({9, 1, 1, 1}, 2)", 9, () -> finishTime(new int[]{9, 1, 1, 1}, 2));
Check.check("finishTime({2, 4, 1, 1, 2}, 2)", 6, () -> finishTime(new int[]{2, 4, 1, 1, 2}, 2));
Check.check("finishTime({5}, 4)", 5, () -> finishTime(new int[]{5}, 4));
~~~
~~~solution
static int finishTime(int[] tasks, int workers) {
    int[] free = new int[workers];
    for (int task : tasks) {
        int w = 0;
        for (int i = 1; i < workers; i++) {
            if (free[i] < free[w]) w = i;
        }
        free[w] += task;
    }
    int last = 0;
    for (int f : free) last = Math.max(last, f);
    return last;
}
~~~
```

## Step 2: RecursiveTask and compute()

In the framework, a fork-join job is a class that extends **`RecursiveTask<V>`**, where `V` is the type of the answer (`Integer`, `Long`, `Boolean`, ...). It is generic, like `List<V>`. Almost everything maps onto the `SumThread` you know:

| `SumThread` (plain threads) | ForkJoin framework |
| --- | --- |
| `extends Thread` | `extends RecursiveTask<V>` |
| override `public void run()` | override `protected V compute()` |
| store the answer in an `ans` field | **return** the answer from `compute()` |
| `left.start()` | `left.fork()` |
| `left.join()`, then read `left.ans` | `left.join()`, which **returns** the answer |
| `right.run()` on this thread | `right.compute()` on this thread |
| client calls `root.run()` | client calls `ForkJoinPool.commonPool().invoke(root)` |

`ForkJoinPool.commonPool()` is a pool that Java sets up for you, shared by the whole program. `invoke(task)` runs the task in the pool, waits for it, and returns its answer.

The smallest possible task does not split at all:

```java
import java.util.concurrent.*;

class SquareTask extends RecursiveTask<Integer> {
    int x;
    SquareTask(int x) { this.x = x; }

    protected Integer compute() {     // returns the answer: no ans field
        return x * x;
    }
}

int nine = ForkJoinPool.commonPool().invoke(new SquareTask(3));   // 9
```

The key line is `protected Integer compute()`. It must match `RecursiveTask<Integer>`: the type in the angle brackets is the return type.

```code
mode: class
title: Your first task
hint: Follow `SquareTask`: which class does it extend, and which method does it add?
hint: Change the class header to `class SumToTask extends RecursiveTask<Long>`, and add `protected Long compute() { ... }`. The return type must match the `<Long>`.
hint: Inside `compute()`, add up `1` to `n` in a `long` with a loop and return it.
Make `SumToTask` a `RecursiveTask<Long>` whose `compute()` returns `1 + 2 + ... + n` (and `0` when `n` is `0`). It does not need to split. Keep the `import` line.

~~~starter
import java.util.concurrent.*;

class SumToTask {
    int n;
    SumToTask(int n) { this.n = n; }
}
~~~
~~~check
import java.util.concurrent.*;
Check.check("invoke(new SumToTask(10))", 55L, () -> ForkJoinPool.commonPool().invoke(new SumToTask(10)));
Check.check("invoke(new SumToTask(0))", 0L, () -> ForkJoinPool.commonPool().invoke(new SumToTask(0)));
Check.check("invoke(new SumToTask(100000))", 5000050000L, () -> ForkJoinPool.commonPool().invoke(new SumToTask(100000)));
~~~
~~~solution
import java.util.concurrent.*;

class SumToTask extends RecursiveTask<Long> {
    int n;
    SumToTask(int n) { this.n = n; }

    protected Long compute() {
        long total = 0;
        for (int i = 1; i <= n; i++) total += i;
        return total;
    }
}
~~~
```

```quiz
You are turning a `SumThread` into a `SumTask extends RecursiveTask<Long>`. Which changes are right? Select all.

- [x] `public void run()` becomes `protected Long compute()`.
- [x] `ans = left.ans + right.ans;` becomes `return leftAns + rightAns;`, where the two answers come from the halves.
- [ ] `left.start()` stays `left.start()`. :: A task is not a `Thread`, so it has no `start()`. The framework's version is `left.fork()`.
- [x] The client's `root.run(); return root.ans;` becomes `return ForkJoinPool.commonPool().invoke(root);`.
- [ ] Keep a `long ans` field and set it at the end of `compute()`. :: `compute()` returns the answer, so the field is not needed. `join()` and `invoke()` hand you that return value.

> Every row of the table is a rename with the same meaning, except one real change: answers travel by **return value** instead of a field. `compute()` returns it, `join()` gives back a forked task's answer, and `invoke()` gives back the root's.
```

## Step 3: fork, compute, join

Here is the fork-join sum as a task. Compare it line by line with `SumThread`:

```java
class SumArray extends RecursiveTask<Integer> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;
    SumArray(int[] arr, int lo, int hi) { this.arr = arr; this.lo = lo; this.hi = hi; }

    protected Integer compute() {
        if (hi - lo < CUTOFF) {
            int ans = 0;
            for (int i = lo; i < hi; i++) ans += arr[i];
            return ans;
        }
        int mid = (lo + hi) / 2;
        SumArray left = new SumArray(arr, lo, mid);
        SumArray right = new SumArray(arr, mid, hi);
        left.fork();                       // like left.start(): an idle worker can pick it up
        int rightAns = right.compute();    // like right.run(): this worker does the right half
        int leftAns = left.join();         // wait for left, and get its answer
        return leftAns + rightAns;
    }
}
```

The key lines are the three in the middle. The order rule from lesson 2 is the same: `fork` first, then `compute` the right half, then `join`. Joining before computing would again run the halves one after the other.

Two nice differences. `join()` here does not throw `InterruptedException`, so there is no try/catch. And `fork()` does not create a thread. It only puts the task where an idle worker can take it.

```quiz
In `SumArray.compute()`, what goes wrong if `int rightAns = right.compute();` is replaced by `right.fork(); int rightAns = right.join();`?

- [ ] The sum is wrong. :: Both halves are still computed and joined before use, so the answer is right.
- [x] The answer is right, but this worker hands away both halves and then only waits, like `right.start()` in lesson 3.
- [ ] It does not compile, because `right` was never forked. :: It compiles. A task can be forked and joined like `left`.
- [ ] It deadlocks. :: Nothing waits for itself, so it finishes. It just does useless extra work.

> It is the framework version of starting both halves. The current worker gives both halves away and then sits at the joins. Calling `right.compute()` keeps the current worker busy on half the work, which is the same reason you wrote `right.run()` before.
```

```code
mode: class
title: The sum as a task
hint: Follow `SumArray` above line by line. The only difference is the answer type: `long` and `Long` instead of `int` and `Integer`.
hint: After the base case, compute `mid` and make `left` and `right` as new `SumTask`s for `[lo, mid)` and `[mid, hi)`. Then `left.fork();`, then `long rightAns = right.compute();`.
hint: Then `long leftAns = left.join();` and return `leftAns + rightAns`. No try/catch is needed.
Finish `compute()` so `SumTask` sums `arr[lo]` to `arr[hi - 1]` with `fork`, `compute` and `join`, split at `mid = (lo + hi) / 2`. The base case is written.

~~~starter
import java.util.concurrent.*;

class SumTask extends RecursiveTask<Long> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    SumTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Long compute() {
        if (hi - lo < CUTOFF) {
            long ans = 0;
            for (int i = lo; i < hi; i++) ans += arr[i];
            return ans;
        }
        return 0L;
    }
}
~~~
~~~check
import java.util.concurrent.*;
Check.check("sum of {4, 5, 6}", 15L, () -> ForkJoinPool.commonPool().invoke(new SumTask(new int[]{4, 5, 6}, 0, 3)));
Check.check("sum of 1 to 100,000", 5000050000L, () -> {
    int[] nums = new int[100000];
    for (int i = 0; i < nums.length; i++) nums[i] = i + 1;
    return ForkJoinPool.commonPool().invoke(new SumTask(nums, 0, nums.length));
});
Check.check("sum of 1 to 100,000 over [50,000, 100,000)", 3750025000L, () -> {
    int[] nums = new int[100000];
    for (int i = 0; i < nums.length; i++) nums[i] = i + 1;
    return ForkJoinPool.commonPool().invoke(new SumTask(nums, 50000, 100000));
});
~~~
~~~solution
import java.util.concurrent.*;

class SumTask extends RecursiveTask<Long> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    SumTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Long compute() {
        if (hi - lo < CUTOFF) {
            long ans = 0;
            for (int i = lo; i < hi; i++) ans += arr[i];
            return ans;
        }
        int mid = (lo + hi) / 2;
        SumTask left = new SumTask(arr, lo, mid);
        SumTask right = new SumTask(arr, mid, hi);
        left.fork();
        long rightAns = right.compute();
        long leftAns = left.join();
        return leftAns + rightAns;
    }
}
~~~
```

## Step 4: In practice, and parallel streams

Tips for getting a real speedup:

- **Cutoff.** The library's documentation suggests about **100 to 5000 basic operations** per piece. Much smaller, and the cost of managing tasks eats the gain. Much bigger, and there are too few pieces to share out.
- **Warm-up.** The first runs are slow, because the Java virtual machine improves its own code while the program runs. To time something fairly, run it many times in a loop and look at the later runs.
- **Cores.** The gain depends on how many cores the machine has. On a few cores the overhead may cancel the gain.

You have used this pool before without knowing it. In Module 3, `parallelStream()` split a stream across threads. Those threads are the workers of the same `ForkJoinPool.commonPool()`. The stream library splits the data into tasks, much like your `SumTask` splits the array. That is why `reduce` needs an associative function (from the `reduce` lesson): the pieces are combined in an order you do not control.

```java
List<Integer> nums = List.of(1, 2, 3, 4);
int total = nums.parallelStream().reduce(0, (a, b) -> a + b);   // 10, computed on the common pool
```

```quiz
Which statements are true? Select all.

- [x] A fork-join sum with `CUTOFF = 2` is likely slower than one with `CUTOFF = 1000`.
- [ ] The first time you time a fork-join sum is the most accurate measurement. :: The first runs are slow while the JVM warms up. Time it in a loop and use the later runs.
- [x] `list.parallelStream()` runs its work on the common ForkJoin pool.
- [ ] `nums.parallelStream().reduce(0, (a, b) -> a - b)` gives the same answer as the plain stream version. :: Subtraction is not associative. When the pieces are combined in a different grouping, the answer changes.
- [x] On a machine with more cores, the same fork-join code can speed up more without any change.

> Small pieces cost more to manage than they save, so a cutoff around 1000 beats 2. Measure after warm-up. Parallel streams are built on the same common pool, so they need the same thing fork-join needs: a combine step that works in any grouping. And because the code splits into many pieces, more cores can take more of them.
```

```code
title: Sum of squares in parallel
hint: Write it as an ordinary stream pipeline first: square each element, then add them up. Only the first call is different.
hint: Start with `nums.parallelStream()` instead of `nums.stream()`, then square each element with `map(x -> x * x)`.
hint: Finish with `reduce(0, (a, b) -> a + b)` and return it. (`mapToInt(x -> x * x).sum()` also works.)
Write `static int sumOfSquares(List<Integer> nums)`. It returns the sum of the squares of the elements, using a **parallel** stream made with `parallelStream()`. For `[1, 2, 3]` it is `14`.

~~~starter
import java.util.*;

static int sumOfSquares(List<Integer> nums) {
    return 0;
}
~~~
~~~check
import java.util.*;
import java.util.stream.*;
boolean[] usedParallel = {false};
List<Integer> big = new ArrayList<Integer>() {
    public Stream<Integer> parallelStream() { usedParallel[0] = true; return super.parallelStream(); }
};
for (int i = 1; i <= 1000; i++) big.add(i);
Check.check("sumOfSquares([1, 2, 3])", 14, () -> sumOfSquares(List.of(1, 2, 3)));
Check.check("sumOfSquares([])", 0, () -> sumOfSquares(List.of()));
Check.check("sumOfSquares(1 to 1000)", 333833500, () -> sumOfSquares(big));
Check.check("used parallelStream()", true, () -> usedParallel[0]);
~~~
~~~solution
import java.util.*;

static int sumOfSquares(List<Integer> nums) {
    return nums.parallelStream().map(x -> x * x).reduce(0, (a, b) -> a + b);
}
~~~
```

## Step 5: Put it together: tasks for other problems

First, translate a class you already wrote. Here is the `AllPositiveThread` from lesson 2, shortened:

```java
public void run() {
    if (hi - lo < CUTOFF) {
        for (int i = lo; i < hi; i++) if (arr[i] <= 0) ans = false;
    } else {
        // left and right on [lo, mid) and [mid, hi)
        left.start(); right.run(); /* left.join() in a try/catch */
        ans = left.ans && right.ans;
    }
}
```

```code
mode: class
title: AllPositiveTask
hint: The header and `compute()` are already there. Take the split from your `SumTask`, and the test and the `&&` from `AllPositiveThread`.
hint: Base case: loop over `[lo, hi)` and `return false` as soon as you find `arr[i] <= 0`. After the loop, `return true`. There is no `ans` field.
hint: Split case: make `left` and `right`, then `left.fork(); boolean r = right.compute(); boolean l = left.join();` and return `l && r`.
Write `AllPositiveTask`, the ForkJoin version of `AllPositiveThread`: `compute()` returns whether every element of `arr[lo]` to `arr[hi - 1]` is greater than 0. Use the cutoff given, split at `mid = (lo + hi) / 2`, and `fork`, `compute`, `join`.

~~~starter
import java.util.concurrent.*;

class AllPositiveTask extends RecursiveTask<Boolean> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    AllPositiveTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Boolean compute() {
        return true;
    }
}
~~~
~~~check
import java.util.concurrent.*;
int[] sevens = new int[50000];
java.util.Arrays.fill(sevens, 7);
java.util.function.IntFunction<Boolean> withZeroAt = k -> {
    int[] b = sevens.clone();
    if (k >= 0) b[k] = 0;
    return ForkJoinPool.commonPool().invoke(new AllPositiveTask(b, 0, b.length));
};
Check.check("50,000 sevens", true, () -> withZeroAt.apply(-1));
Check.check("50,000 sevens with a 0 at index 0", false, () -> withZeroAt.apply(0));
Check.check("50,000 sevens with a 0 at index 27,182", false, () -> withZeroAt.apply(27182));
Check.check("50,000 sevens with a 0 at the last index", false, () -> withZeroAt.apply(49999));
~~~
~~~solution
import java.util.concurrent.*;

class AllPositiveTask extends RecursiveTask<Boolean> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    AllPositiveTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Boolean compute() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] <= 0) return false;
            }
            return true;
        }
        int mid = (lo + hi) / 2;
        AllPositiveTask left = new AllPositiveTask(arr, lo, mid);
        AllPositiveTask right = new AllPositiveTask(arr, mid, hi);
        left.fork();
        boolean r = right.compute();
        boolean l = left.join();
        return l && r;
    }
}
~~~
```

Now one from scratch: the largest element. `Math.max(a, b)` returns the larger of two numbers, so the combine for a maximum is `Math.max(leftAns, rightAns)`. For the base case, start from `Integer.MIN_VALUE`, the smallest possible `int`, so that any element is at least as big. (Starting from `0` would give the wrong answer for an array of all negatives.)

```code
mode: class
title: MaxTask
hint: Same shape as `SumTask`. Only two things change: what the base case starts from and keeps, and how two halves' answers combine.
hint: Base case: `int best = Integer.MIN_VALUE;`, then loop over `[lo, hi)` and keep `best = Math.max(best, arr[i]);`. Return `best`.
hint: Split case: make `left` and `right` `MaxTask`s for `[lo, mid)` and `[mid, hi)`, then `left.fork();`, `int r = right.compute();`, `int l = left.join();`, and return `Math.max(l, r)`.
Write `MaxTask extends RecursiveTask<Integer>`. Its `compute()` returns the largest of `arr[lo]` to `arr[hi - 1]` (or `Integer.MIN_VALUE` for an empty range). Use the cutoff given, split at `mid = (lo + hi) / 2`, and `fork`, `compute`, `join`.

~~~starter
import java.util.concurrent.*;

class MaxTask extends RecursiveTask<Integer> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    MaxTask(int[] arr, int lo, int hi) {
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
int[] wave = new int[60000];
for (int i = 0; i < wave.length; i++) wave[i] = (i * 7919) % 10007 - 5000;
Check.check("max of {3, 9, 2}", 9, () -> ForkJoinPool.commonPool().invoke(new MaxTask(new int[]{3, 9, 2}, 0, 3)));
Check.check("max of 60,000 mixed numbers", 5006, () -> ForkJoinPool.commonPool().invoke(new MaxTask(wave, 0, wave.length)));
Check.check("max of 60,000 numbers, all negative", -1, () -> {
    int[] neg = new int[60000];
    for (int i = 0; i < neg.length; i++) neg[i] = -1 - (i % 500);
    return ForkJoinPool.commonPool().invoke(new MaxTask(neg, 0, neg.length));
});
Check.check("max when the biggest is the last element", 1000000, () -> {
    int[] b = wave.clone();
    b[b.length - 1] = 1000000;
    return ForkJoinPool.commonPool().invoke(new MaxTask(b, 0, b.length));
});
~~~
~~~solution
import java.util.concurrent.*;

class MaxTask extends RecursiveTask<Integer> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    MaxTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Integer compute() {
        if (hi - lo < CUTOFF) {
            int best = Integer.MIN_VALUE;
            for (int i = lo; i < hi; i++) best = Math.max(best, arr[i]);
            return best;
        }
        int mid = (lo + hi) / 2;
        MaxTask left = new MaxTask(arr, lo, mid);
        MaxTask right = new MaxTask(arr, mid, hi);
        left.fork();
        int r = right.compute();
        int l = left.join();
        return Math.max(l, r);
    }
}
~~~
```

## Recap

- Java threads are heavy, so thousands of them are slow. The ForkJoin framework runs many cheap **tasks** on a small **pool** of worker threads.
- A job extends `RecursiveTask<V>` and overrides `protected V compute()`, which **returns** the answer.
- In a split: `left.fork(); V r = right.compute(); V l = left.join();`, then combine. `join()` returns the left's answer and needs no try/catch.
- The client runs it with `ForkJoinPool.commonPool().invoke(root)`.
- Aim for about 100 to 5000 operations per piece, and time after warm-up. `parallelStream()` runs on the same common pool.
