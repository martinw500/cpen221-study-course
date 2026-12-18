# Cram 2: threads and fork-join

You learn this page by answering questions. Each section is a few lines of idea, then small questions that start easy and build up to real Quiz 4 questions. Get one wrong? Read the explanation and keep going: the next question checks the same idea again.

## Step 1: A thread is a second line of work

So far every program you wrote does one thing at a time: one line, then the next. That single line of work is the **main thread**. A **thread** is another line of work that runs **at the same time** as main. Each thread has its own local variables and method calls; all threads share the same objects.

Making a thread takes three pieces:

```java
// 1. the job: a lambda. Nothing runs yet.
Runnable job = () -> System.out.print("hi");
// 2. a thread that will do the job. Still nothing runs.
Thread t = new Thread(job);
// 3. now a NEW thread runs the job.
t.start();
```

`Runnable` is the functional interface for "takes nothing, gives nothing" (Cram 1, Step 2). Its method is `run()`, and the lambda is its body.

```quiz
What does this print?

~~~java
Thread t = new Thread(() -> System.out.print("X"));
System.out.print("A");
~~~
= A
hint: Making a Thread object does not run anything. Which line would run the job?
> `t` is never started, so its job never runs. Only `A` prints.
```

```quiz
Which line makes a **new** thread run the job?
- [x] `t.start();`
- [ ] `t.run();` :: `run()` is a normal method call: the **current** thread runs the job itself. No new thread.
- [ ] `new Thread(job);` :: That only builds the thread object. Nothing runs until `start()`.
> Only `start()` makes a new thread. `run()` is an ordinary call.
```

## Step 2: start() doesn't wait; join() does

`t.start()` returns **right away**, usually before the job has even begun. Main keeps going at the same time as `t`.

`t.join()` makes the current thread **wait** until `t` has finished. After `join()` returns, everything `t` did is done and visible, so it is safe to read its results.

```quiz
What can this print? Select all.

~~~java
class Box { int v; }

Box b = new Box();                       // b.v starts at 0
Thread t = new Thread(() -> b.v = 5);
t.start();
System.out.println(b.v);
~~~
- [x] `0`
- [x] `5`
> `start()` doesn't wait. Main may print before `t` sets `v` (0) or after (5). It depends on timing.
```

```quiz
Same code, but with `t.join();` added right before the `println`. What does it print?

~~~java
class Box { int v; }

Box b = new Box();
Thread t = new Thread(() -> b.v = 5);
t.start();
t.join();
System.out.println(b.v);
~~~
= 5
hint: join() waits until t has finished its job.
> `join()` waits for `t` to finish, so `v` is already 5 when main prints it.
```

```quiz
Does this method compile?

~~~java
static void go() {
    Thread t = new Thread(() -> System.out.print("hi"));
    t.start();
    t.join();
}
~~~
- [ ] Yes :: `join()` can throw `InterruptedException`, a checked exception, and `go` neither catches it nor declares it.
- [x] No
> `join()` throws `InterruptedException`. Write `static void go() throws InterruptedException`, or wrap the `join()` in `try { ... } catch (InterruptedException e) { ... }`.
```

```quiz
`SumThread` adds up part of an array when it runs:

~~~java
class SumThread extends Thread {
    int[] arr; int lo, hi; long ans;
    SumThread(int[] arr, int lo, int hi) { this.arr = arr; this.lo = lo; this.hi = hi; }
    public void run() { for (int i = lo; i < hi; i++) ans += arr[i]; }
}

SumThread a = new SumThread(arr, 0, 500);
SumThread b = new SumThread(arr, 500, 1000);
a.start();
b.start();
System.out.println(a.ans + b.ans);
a.join();
b.join();
~~~

What is wrong?
- [x] It reads `a.ans` and `b.ans` before joining, so it may print a half-finished or zero total.
- [ ] Starting two threads before joining either one is wrong. :: Start all, then join all is exactly right. That part is fine.
- [ ] It should call `a.run()` and `b.run()` instead. :: `run()` makes no thread, so the halves would not run at the same time.
> Results are only safe to read after `join()`. Move the `println` below both joins.
```

```quiz
Which version runs the two halves **at the same time**?
- [x] `a.start(); b.start(); a.join(); b.join();`
- [ ] `a.start(); a.join(); b.start(); b.join();` :: `a.join()` waits for `a` to finish before `b` even starts, so they take turns. Correct but no faster than one thread.
- [ ] `a.run(); b.run();` :: No new threads: main does `a`'s job, then `b`'s.
> Start them all, then join them all.
```

```quiz
`extends Thread` (like `SumThread` above) works. Why does the course prefer `implements Runnable`, as in `new Thread(new Job()).start()`?
- [x] A class can extend only one class. Implementing `Runnable` keeps that one choice free.
- [ ] A `Runnable` runs faster. :: Both run the same way on a thread.
- [ ] `extends Thread` can't be started with `start()`. :: It can: `new SumThread(...).start()`.
> Java allows one superclass. Using it up on `Thread` means the job class can't extend anything else.
```

## Step 3: Which outputs are possible?

Quiz 4 shows threads that print and asks which outputs can happen. Three rules:

1. One thread's own steps happen in the order written.
2. Steps of **different** threads can mix in any order that keeps rule 1 for each thread.
3. What main does before `t.start()` comes before t's job. What main does after `t.join()` comes after t's job is done.

```quiz
Which outputs are possible? Select all.

~~~java
Thread a = new Thread(() -> System.out.print("A"));
Thread b = new Thread(() -> System.out.print("B"));
a.start();
b.start();
a.join();
b.join();
~~~
- [x] `AB`
- [x] `BA`
> Starting `a` first does not mean it prints first. Both are running, and either can get there first.
```

This is the example for the next questions:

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

`1` is first (before `start`). `3` is last (after `join`). In the middle, main's `2` mixes with t's `A`, `B` (A before B).

```quiz
Using the code just above: which outputs are possible? Select all.
- [x] `12AB3`
- [x] `1A2B3`
- [x] `1AB23`
- [ ] `1BA23` :: `A` comes before `B` inside thread `t`, so `B` can never print before `A`.
- [ ] `A12B3` :: `t` is started after `1` is printed, so nothing of `t` can come before `1`.
- [ ] `12A3B` :: `3` comes after `t.join()`, so all of `t` (A and B) is done before it.
> `1` first, `3` last. `2` can slot in before `A`, between `A` and `B`, or after `B`.
```

```quiz
Change the code above to call `t.run()` instead of `t.start()` (keep the `join()`). What does it print?
= 1AB23
hint: run() makes no thread: main runs the job itself, right there, and finishes it before going on.
> `run()` is an ordinary method call on main, so `A` and `B` print right there, then `2`, then `3`. Only one output is possible. (`join()` on a thread that was never started returns at once.)
```

```quiz
How many different outputs can this print?

~~~java
Thread t = new Thread(() -> {
    System.out.print("A");
    System.out.print("B");
});
t.start();
System.out.print("1");
System.out.print("2");
t.join();
~~~
= 6
hint: Mix A, B with 1, 2, keeping A before B and 1 before 2. List them: start with AB12, A1B2, ...
> AB12, A1B2, A12B, 1AB2, 1A2B, 12AB: 6. (Choose which 2 of the 4 slots hold `A` and `B`: 4·3/2 = 6.)
```

```quiz
How many different outputs can this print?

~~~java
Thread t = new Thread(() -> {
    System.out.print("A");
    System.out.print("B");
});
t.start();
t.join();
System.out.print("1");
System.out.print("2");
~~~
= 1
hint: Where is the join this time?
> Main waits for `t` to finish before printing anything, so only `AB12` is possible.
```

## Step 4: Fork-join: split in half, again and again

**Parallelism** means using more cores (the processor's parallel workers) to finish one job faster. **Fork-join** is the course's way to do that: split the work in half by recursion (**divide and conquer**), do the halves at the same time, then combine the two answers.

A piece of the array is written `[lo, hi)`: from index `lo` up to, **not including**, `hi`. Its length is `hi - lo`. To split, take `mid = (lo + hi) / 2`; the halves are `[lo, mid)` and `[mid, hi)`. When a piece is small enough, `hi - lo < CUTOFF`, stop splitting and just loop: that's the **base case**. (Making a thread costs far more than adding a few numbers, so tiny pieces aren't worth a thread.)

```quiz
What is `mid` for the range `[4, 10)`?
= 7
hint: mid = (lo + hi) / 2.
> (4 + 10) / 2 = 7, so the halves are `[4, 7)` and `[7, 10)`.
```

```quiz
`CUTOFF` is 1000 and the base case test is `if (hi - lo < CUTOFF)`. Does a range of length exactly 1000 split?
- [x] Yes
- [ ] No :: `1000 < 1000` is false, so it is not a base case: it splits.
> Only ranges **shorter** than `CUTOFF` stop. Length exactly `CUTOFF` still splits. This matters when counting threads (Step 8).
```

## Step 5: The shape to memorize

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

The line to memorize: **`left.start(); right.run(); left.join();`** then combine. The current thread does the right half itself while the new thread does the left, so each split makes only **one** new thread.

```quiz
Which order of the three lines makes the two halves run **at the same time**?
- [x] `left.start(); right.run(); left.join();`
- [ ] `left.start(); left.join(); right.run();` :: `join` waits for the left half to finish before the right one starts. Correct answer, but no overlap.
- [ ] `right.run(); left.start(); left.join();` :: The right half is finished before the left one is even started. No overlap.
- [ ] `left.run(); right.run();` :: No new thread at all: the current thread does both halves one after the other.
> Start the left, do the right yourself while the left runs, then wait for the left.
```

```quiz
With `left.start(); right.run(); left.join();`, how many **new** threads does one split start?
= 1
hint: Which of the two halves runs on a new thread?
> Only `left` is started. `right` runs on the thread that was already there.
```

```quiz
Which choices of `mid` give a correct sum? Select all. (The halves are always `[lo, mid)` and `[mid, hi)`.)
- [x] `mid = (lo + hi) / 2`
- [x] `mid = lo + (hi - lo) / 3`
- [ ] `mid = hi / 2` :: For `[3000, 6000)` it gives 3000 = `lo`. Then `right` is the whole range again and the recursion never ends.
> Any `mid` strictly between `lo` and `hi` is correct; uneven halves are fine. `hi / 2` ignores `lo`.
```

```quiz
A student writes the halves as `[lo, mid)` and `[mid + 1, hi)`. What happens?
- [x] `arr[mid]` is never added, so the sum is wrong.
- [ ] Nothing: the answer is the same. :: `[mid + 1, hi)` starts after `mid`, and `[lo, mid)` stops before it, so nobody adds `arr[mid]`.
- [ ] `arr[mid]` is added twice. :: Neither half includes `mid`.
> `[lo, mid)` and `[mid, hi)` together cover every index exactly once.
```

## Step 6: Same shape, other problems

Only two parts change: the **base case** (what the loop does) and the **combine** (how two answers become one).

| Problem | Base case loop body | Combine |
|---|---|---|
| sum | `ans += arr[i];` | `left.ans + right.ans` |
| count matches | `if (test) ans++;` | `+` |
| does any element match? | `if (test) ans = true;` | `left.ans \|\| right.ans` |
| do all elements match? | `if (!test) ans = false;` (`ans` starts `true`) | `&&` |
| max | `ans = Math.max(ans, arr[i]);` | `Math.max(left.ans, right.ans)` |

```quiz
Base case for "does `x` appear in `arr[lo, hi)`?". `ans` starts `false`. Which loop body is right?
- [x] `if (arr[i] == x) ans = true;`
- [ ] `ans = (arr[i] == x);` :: This overwrites `ans` on every pass, so a hit early in the range is erased by a later miss. Only the last element counts.
- [ ] `ans = ans && (arr[i] == x);` :: `ans` starts false, so this stays false forever.
> Set `ans` only when you find the hit. Never overwrite it on every pass.
```

```quiz
Fork-join for "are **all** elements positive?". What should the combine be?
- [x] `ans = left.ans && right.ans;`
- [ ] `ans = left.ans || right.ans;` :: That is "is any half all positive?". Every half must be all positive.
- [ ] `ans = left.ans + right.ans;` :: These are booleans, not counts.
> All positive means both halves are all positive: `&&`.
```

```code
title: Fix the "any" base case
This is the base case of "does `x` appear in `a[lo]` to `a[hi - 1]`?", written as a plain method. It has the overwrite trap and one more. Fix it.
~~~starter
static boolean contains(int[] a, int lo, int hi, int x) {
    boolean ans = false;
    for (int i = lo; i <= hi; i++) ans = (a[i] == x);
    return ans;
}
~~~
~~~check
Check.check("contains({7, 5}, 0, 2, 7) (hit is first)", true, () -> contains(new int[]{7, 5}, 0, 2, 7));
Check.check("contains({3, 4}, 0, 2, 9)", false, () -> contains(new int[]{3, 4}, 0, 2, 9));
Check.check("contains({1, 2, 3, 4}, 1, 3, 4) (4 is outside the range)", false, () -> contains(new int[]{1, 2, 3, 4}, 1, 3, 4));
~~~
~~~solution
static boolean contains(int[] a, int lo, int hi, int x) {
    boolean ans = false;
    for (int i = lo; i < hi; i++) {
        if (a[i] == x) ans = true;
    }
    return ans;
}
~~~
hint: The range [lo, hi) stops before hi. What should the loop test be?
hint: Inside the loop, only set ans when you find x: if (a[i] == x) ans = true;
```

```code
mode: class
title: Fork-join count
Finish `run()` so `ans` is how many elements of `arr[lo]` to `arr[hi - 1]` are even, using fork-join: split at `mid = (lo + hi) / 2` with `left.start(); right.run(); left.join();`. The base case is done.
~~~starter
class CountEven extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi;
    int ans;

    CountEven(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) if (arr[i] % 2 == 0) ans++;
        } else {
        }
    }
}
~~~
~~~check
import java.lang.management.*;
ThreadMXBean mx = ManagementFactory.getThreadMXBean();
Check.check("{1, 2, 4} (base case only)", 2, () -> { CountEven t = new CountEven(new int[]{1, 2, 4}, 0, 3); t.run(); return t.ans; });
Check.check("1 to 16", 8, () -> {
    int[] nums = new int[16];
    for (int i = 0; i < 16; i++) nums[i] = i + 1;
    CountEven t = new CountEven(nums, 0, 16); t.run(); return t.ans;
});
Check.check("1000 zeros", 1000, () -> { CountEven t = new CountEven(new int[1000], 0, 1000); t.run(); return t.ans; });
Check.check("threads started for 16 elements (one per split)", 7L, () -> {
    long before = mx.getTotalStartedThreadCount();
    CountEven t = new CountEven(new int[16], 0, 16); t.run();
    return mx.getTotalStartedThreadCount() - before;
});
~~~
~~~solution
class CountEven extends Thread {
    static final int CUTOFF = 4;
    int[] arr;
    int lo, hi;
    int ans;

    CountEven(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) if (arr[i] % 2 == 0) ans++;
        } else {
            int mid = (lo + hi) / 2;
            CountEven left = new CountEven(arr, lo, mid);
            CountEven right = new CountEven(arr, mid, hi);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            ans = left.ans + right.ans;
        }
    }
}
~~~
hint: Make left for [lo, mid) and right for [mid, hi), both new CountEven over the same arr.
hint: Then left.start(); right.run(); and left.join() inside a try/catch.
hint: After the join, ans = left.ans + right.ans;
```

## Step 7: The library version: RecursiveTask

Real Java threads are expensive, so the library's **ForkJoinPool** runs many cheap **tasks** on a few threads. Same shape, new names:

```java
// <Long>: compute() returns a Long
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
        long r = right.compute();     // like run(), returns the answer
        long l = left.join();         // returns left's answer, no try
        return l + r;
    }
}
// client:
long total = ForkJoinPool.commonPool()
                .invoke(new SumTask(arr, 0, arr.length));
```

| Thread version | RecursiveTask version |
|---|---|
| `extends Thread`, `void run()`, answer in a field | `extends RecursiveTask<V>`, `V compute()` returns it |
| `left.start()` | `left.fork()` |
| `right.run()` | `right.compute()` |
| `left.join()` in try/catch, then read `left.ans` | `left.join()` returns the answer |
| client: `root.run()` | client: `ForkJoinPool.commonPool().invoke(root)` |

```quiz
Which order of the three lines in `compute()` keeps the halves running at the same time?
- [x] `left.fork(); long r = right.compute(); long l = left.join();`
- [ ] `long r = right.compute(); left.fork(); long l = left.join();` :: The right half finishes before the left one is even forked, so nothing overlaps.
- [ ] `left.fork(); long l = left.join(); long r = right.compute();` :: `join` waits for the left half to finish before the right one starts: no overlap.
> Fork the left, compute the right yourself while the left runs, then join. Same as `left.start(); right.run(); left.join();`.
```

```quiz
In the `RecursiveTask` version, what does `left.join()` give back?
- [x] The left half's answer (a `Long` here)
- [ ] Nothing; read `left.ans` after it :: That's the `Thread` version. A `RecursiveTask` has no `ans` field: `compute()` returns the answer, and `join()` hands it to you.
- [ ] A new thread :: `join()` waits; it doesn't create anything.
> In the task version the answer comes back from `join()`, and no try/catch is needed.
```

```quiz
How does the client run a `RecursiveTask` over the whole array?
- [x] `ForkJoinPool.commonPool().invoke(new SumTask(arr, 0, arr.length))`
- [ ] `new SumTask(arr, 0, arr.length).start()` :: A `RecursiveTask` is not a `Thread`; it has no `start()`.
- [ ] `new Thread(new SumTask(arr, 0, arr.length)).start()` :: A `RecursiveTask` is not a `Runnable`. It runs inside the pool.
> The pool runs the root task and returns its answer.
```

## Step 8: Counting threads

Quiz 4 asks "how many threads are created" for a given array length and cutoff. Draw the split tree: the whole range at the top, each split making two children, base cases at the bottom.

- A range splits when `hi - lo < CUTOFF` is **false**, so a range of exactly `CUTOFF` still splits.
- With `left.start(); right.run();`: new threads = number of splits. (The root is run by the client, not started.)
- With `left.start(); right.start();`: new threads = 2 × splits.
- Base cases (leaves) = splits + 1.

Example: length 8, `CUTOFF = 2`. 8 splits into 4+4 (1 split). Each 4 splits into 2+2 (2 splits). Each 2 splits into 1+1, because 2 < 2 is false (4 splits). Total splits: 1 + 2 + 4 = 7. Leaves: 8.

```quiz
Length 12, `CUTOFF = 4`, with `left.start(); right.run(); left.join();`. How many new threads are started?
= 3
hint: 12 splits into 6+6. Does 6 split? 6 < 4 is false, so yes, into 3+3. Does 3 split?
> 12 → 6+6 (1 split), each 6 → 3+3 (2 splits), 3 < 4 stops. 3 splits, so 3 threads.
```

```quiz
Length 16, `CUTOFF = 4`, with `left.start(); right.run(); left.join();`. How many new threads are started?
= 7
hint: Does a range of length 4 split? 4 < 4 is false.
hint: 16 → 8+8 (1 split), each 8 → 4+4 (2 splits), each 4 → 2+2 (4 splits). Ranges of 2 stop.
> 1 + 2 + 4 = 7 splits, one started thread each. 8 leaves.
```

```quiz
Same as the last question (length 16, `CUTOFF = 4`), but the code does `left.start(); right.start(); left.join(); right.join();`. How many new threads?
= 14
hint: Same 7 splits, but now each split starts two threads.
> 7 splits × 2 = 14. That's why the course uses `right.run()`: otherwise the current thread just sits waiting.
```

```quiz
Length 16, `CUTOFF = 4`: how many times does the base case run (leaves of the tree)?
= 8
hint: Leaves = splits + 1.
> 7 splits + 1 = 8 leaves, each a range of length 2.
```

## Recap

- `new Thread(job)` builds it; `start()` runs it on a new thread and returns at once; `run()` makes no thread; read results only after `join()`, which throws `InterruptedException`.
- Possible outputs: each thread keeps its own order; before `start` comes first, after `join` comes last; the rest mixes freely.
- Fork-join: `[lo, mid)` and `[mid, hi)`, base case when `hi - lo < CUTOFF`, then `left.start(); right.run(); left.join();` and combine. Change only base case and combine for other problems.
- `RecursiveTask`: `fork`, `compute`, `join` (returns the answer); client calls `ForkJoinPool.commonPool().invoke(root)`.
- Thread count = splits (one-start version), × 2 if both halves are started; a range of exactly `CUTOFF` still splits.
