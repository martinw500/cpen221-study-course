# Cram 2: threads and fork-join

The short version of Module 4's Threads and Fork-join units: what Quiz 4 tests, and its traps. About 25 minutes.

## Threads in 3 minutes

A **thread** is one line of work with its own call stack (its own local variables and method calls). Every program starts with one, the **main thread**. All threads share the program's objects.

```java
// a job: just code, nothing runs yet
Runnable job = () -> System.out.println("hi");
// a thread that will run the job: still nothing runs
Thread t = new Thread(job);
// do this: a NEW thread runs job.run(); start() returns right away
t.start();
// the current thread waits here until t has finished
t.join();
```

- `start()` returns immediately, usually before the job has run. Reading the thread's result right after `start()` is a bug: you might see `0`.
- `join()` waits for the thread to finish. After it returns you can safely read what the thread wrote. `join()` throws `InterruptedException`, so the method needs `throws InterruptedException` (or a `try`/`catch`).
- Not this: `t.run()`. That makes **no** new thread; the current thread just calls the method itself, like any method call.
- To use several threads: start them **all**, then join them **all**. Start one, join it, start the next is no faster than one thread.
- Two ways to give a thread its job: `class Job implements Runnable` then `new Thread(new Job()).start()` (**do this**, preferred: a class can extend only one class, so implementing `Runnable` keeps that one choice free), or `class Job extends Thread` then `new Job().start()`. Either way you call `start()`.

```quiz
`SumThread` adds up `arr[lo..hi)` into its field `ans` when it runs. What is wrong with this?

~~~java
SumThread a = new SumThread(arr, 0, 500);
SumThread b = new SumThread(arr, 500, 1000);
a.start();
b.start();
System.out.println(a.ans + b.ans);
a.join();
b.join();
~~~
- [x] It reads `a.ans` and `b.ans` before joining, so it may print a half-finished or zero total.
- [ ] Starting two threads before joining either one is wrong. :: Start all, then join all is exactly right. That part is fine.
- [ ] It should call `a.run()` and `b.run()` instead. :: `run()` makes no thread, so the work would not run at the same time.
> `start()` returns at once. The answers are only safe to read after `join()` returns, so the `println` must come after both joins.
```

## Which outputs are possible?

The quiz shows threads printing and asks which outputs can happen. Three rules:

1. One thread's own steps happen in the order written.
2. Steps of **different** threads can mix in any order that keeps rule 1 for each thread.
3. What main does before `t.start()` happens before t's job. What main does after `t.join()` happens after t's job is done.

```java
Thread t = new Thread(() -> {
    System.out.print("A");
    System.out.print("B");
});
System.out.print("1");
t.start();
System.out.print("2");
t.join();
System.out.print("3");
```

`1` is first (before `start`). `3` is last (after `join`). In the middle, main's `2` mixes with t's `A B` (A before B): `2AB`, `A2B`, `AB2`. So the possible outputs are `12AB3`, `1A2B3`, `1AB23`.

```quiz
Using the code just above, is `1A3B2` possible?
- [ ] Yes
- [x] No
> No: `3` is printed after `t.join()`, so all of t's job (A and B) is done before it. `2` also comes before `3` in main's own order.
```

```quiz
Change the code above to call `t.run()` instead of `t.start()` (keep the `join()`). What does it print?
= 1AB23
hint: run() makes no thread: main calls the job itself, right there, and finishes it before going on.
> `run()` is an ordinary method call on the main thread, so `A` and `B` print right there, then `2`, then `3`. Only one output is possible. (`join()` on a thread that was never started returns at once.)
```

## Fork-join: the shape to memorize

**Parallelism** = using more cores to finish one job faster. Fork-join is parallelism: split the job in half again and again by recursion (**divide and conquer**), run halves at the same time, combine the answers.

```java
class SumTask extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo, hi; long ans;          // works on arr[lo, hi)
    SumTask(int[] arr, int lo, int hi) {
        this.arr = arr; this.lo = lo; this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {        // base case: small, just loop
            for (int i = lo; i < hi; i++) ans += arr[i];
        } else {
            int mid = (lo + hi) / 2;
            SumTask left = new SumTask(arr, lo, mid);
            SumTask right = new SumTask(arr, mid, hi);
            left.start();                     // left half on a new thread
            right.run();                      // right half on THIS thread
            try {
                left.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            ans = left.ans + right.ans;       // combine, only after the join
        }
    }
}
// client:
SumTask root = new SumTask(arr, 0, arr.length);
root.run();          // then read root.ans
```

- The line to memorize: **`left.start(); right.run(); left.join();`** then combine. The current thread does the right half itself, so each split makes only one new thread.
- `left.start(); left.join(); right.run();` is correct but slow (no overlap). Reading `left.ans` before `left.join()` is a bug.
- The halves are `[lo, mid)` and `[mid, hi)`; loop with `i < hi`, never `i <= hi`. Any `mid` strictly between `lo` and `hi` is correct, even `lo + (hi - lo) / 3` (uneven, still right). Not this: `mid = hi / 2` (when `lo > 0` it can land at or below `lo`: for `[3000, 6000)` it gives `mid = 3000`, so `right` is the same range again and the recursion never ends) or `right` starting at `mid + 1` (skips `arr[mid]`).
- Other problems, same shape: change only the base case and the combine. "Any element matches": base does `if (arr[i] == x) ans = true;`, combine with `||`. Not this: `ans = (arr[i] == x);` in the loop, which overwrites earlier hits, so only the last element counts. "All match": combine with `&&`. Count: `+`. Max: `Math.max`.

The real library version (`ForkJoinPool`) runs many cheap **tasks** on a few threads:

```java
class SumTask extends RecursiveTask<Long> {
    // same fields and constructor as above, minus ans:
    // compute() returns the answer instead
    protected Long compute() {
        if (hi - lo < CUTOFF) {
            long s = 0;
            for (int i = lo; i < hi; i++) s += arr[i];
            return s;
        }
        int mid = (lo + hi) / 2;
        SumTask left = new SumTask(arr, lo, mid);
        SumTask right = new SumTask(arr, mid, hi);
        left.fork();                  // like start()
        long r = right.compute();     // like run(), but returns the answer
        long l = left.join();         // returns left's answer, no try
        return l + r;
    }
}
// client:
long total = ForkJoinPool.commonPool()
                .invoke(new SumTask(arr, 0, arr.length));
```

```quiz
In the `RecursiveTask` version, which order of the three lines in `compute()` keeps the halves running at the same time?
- [x] `left.fork(); long r = right.compute(); long l = left.join();`
- [ ] `long r = right.compute(); left.fork(); long l = left.join();` :: The right half finishes before the left one is even forked, so nothing overlaps.
- [ ] `left.fork(); long l = left.join(); long r = right.compute();` :: `join` waits for the left half to finish before the right one starts: no overlap.
> Fork the left, do the right yourself while the left runs, then join. Same as `left.start(); right.run(); left.join();`.
```

## Counting threads in a fork-join

The quiz asks "how many threads are created" for an array size and cutoff. Draw the split tree:

- A range splits when `hi - lo < CUTOFF` is **false**, so a range of exactly `CUTOFF` still splits.
- With `left.start(); right.run();`: new threads = number of splits. (Root is run by the caller, not started.)
- With `left.start(); right.start();`: new threads = 2 × splits.
- Leaves (base cases) = splits + 1.

Example: length 8, `CUTOFF = 2`. 8 splits into 4+4, each 4 splits into 2+2, each 2 splits into 1+1 (2 is not `< 2`). Splits: 1 + 2 + 4 = 7. Leaves: 8.

```quiz
Array length 16, `CUTOFF = 4`, split with `left.start(); right.run(); left.join();`. How many new threads are started (not counting main)?
= 7
hint: 16 splits into 8 and 8. Does a range of length 4 split? Check `hi - lo < CUTOFF`: 4 < 4 is false.
hint: Splits: 16 → 8+8 (1 split), each 8 → 4+4 (2 splits), each 4 → 2+2 (4 splits). Ranges of 2 stop.
> Ranges of length 16, 8 and 4 all split (4 < 4 is false), ranges of 2 do not. That is 1 + 2 + 4 = 7 splits, and each split starts exactly one thread (the left). 8 leaves.
```

## Recap

- `start()` runs on a new thread and returns at once; `run()` makes no thread; read results only after `join()`.
- Possible outputs: each thread keeps its own order; before `start` is before, after `join` is after; the rest mixes freely.
- Fork-join: `left.start(); right.run(); left.join();` then combine. Change only base case and combine for new problems.
- `RecursiveTask`: `fork`, `compute`, `join` (returns the answer); client calls `ForkJoinPool.commonPool().invoke(root)`.
- Thread count: splits (one-start version); a range of exactly `CUTOFF` still splits.
