# Course practice: threads

Practice for the Threads unit: which outputs a program can print, and the bugs people write when they start and wait for threads. Rules to keep in mind: one thread keeps its own order, different threads mix freely, `join` waits for a thread, and `t.run()` is an ordinary call on the current thread.

## From PR4.3: which main printed this?

Each main method below starts with these two lines:

~~~java
Thread ab = new Thread(() -> { System.out.print("A"); System.out.print("B"); });
Thread c  = new Thread(() -> System.out.print("C"));
~~~

Each call to `System.out.print` prints its argument at once, without being interrupted. Apart from that, a thread can be paused at any point and resumed later, so the threads' steps can interleave in any order. A thread that has been started may not run until much later. Exception handling for `join()` is omitted.

(In the lesson's words: each `print` is one step that cannot be split, and steps of different threads can mix in any order.)

Which main printed this?

~~~java
// main 1
ab.start();
c.start();
ab.join();
System.out.print("x");
c.join();

// main 2
ab.start();
ab.join();
c.start();
System.out.print("x");
c.join();

// main 3
c.start();
ab.run();
System.out.print("x");
c.join();

// main 4
ab.start();
c.run();
System.out.print("x");
ab.join();
~~~

```quiz
From PR4.3. Output 1: `ABxC`. Select every main method that could print exactly that output.

- [x] main 1 :: `x` waits for `ab.join()`, so `A`, `B` come before `x`. `C` is from a thread joined after `x`, so it can come last.
- [x] main 2 :: `ab` finishes before `c` starts. Then `C` and `x` can come in either order, so `xC` after `AB` is fine.
- [x] main 3 :: Main prints `AB` itself with `ab.run()`, then `x`. `C` is another thread joined only at the end, so it can come last.
- [ ] main 4 :: `c.run()` makes main print `C` straight away, before `x`. So `C` is always before `x`, and `ABxC` has it after.

> `ABxC` needs `AB` and `x` in that order, and `C` last. Mains 1, 2 and 3 all allow that. In main 4, `C` is printed by main with `c.run()` before main reaches `x`, so `C` can never come after `x`.
```

```quiz
From PR4.3. Output 2: `CxAB`. Select every main method that could print exactly that output.

- [ ] main 1 :: `x` comes after `ab.join()`, so `AB` is finished before `x`.
- [ ] main 2 :: `ab.join()` comes before `x` and before `c.start()`. `AB` is printed first.
- [ ] main 3 :: `ab.run()` makes main print `AB` before it prints `x`.
- [x] main 4 :: `c.run()` prints `C` on main, then main prints `x`. The started thread `ab` can run later, after both, and print `AB`.

> `CxAB` has `AB` last, after `x`. In mains 1 to 3, main waits for `ab` or runs it itself before printing `x`. Only main 4 lets `ab` be late, because it joins `ab` after `x`.
```

```quiz
From PR4.3. Output 3: `ACBx`. Select every main method that could print exactly that output.

- [x] main 1 :: Both threads are started and main joins `ab` before `x`. `C` can land between `A` and `B`.
- [ ] main 2 :: `ab` is finished (joined) before `c` is even started, so `C` cannot come between `A` and `B`.
- [x] main 3 :: `c` is started first. Main then runs `ab`, and `C` can be printed by the other thread between `A` and `B`.
- [x] main 4 :: `ab` runs on its own thread. Main prints `C` with `c.run()`, then the thread prints `B`, then main prints `x`.

> For `ACBx`, `C` must land between `A` and `B`, and `x` must be last. That needs `AB` to be running while another thread (or main) prints `C`, and `AB` must be done before `x`. Main 2 finishes `ab` first. Mains 1 and 3 and 4 all let `C` slip in.
```

## From Lecture 19: what is wrong with this sum?

The next three questions use this class. `run` adds `arr[lo]` through `arr[hi - 1]` into `ans`. A new `SumThread` starts with `ans` equal to `0`. Making the object does not run that loop. Nothing runs until `start()`.

```java
class SumThread extends Thread {
    int[] arr;
    int lo, hi;
    int ans;

    SumThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        for (int i = lo; i < hi; i++) ans += arr[i];
    }
}
```

```quiz
From Lecture 19, attempt 1. This method should sum `arr` using 4 threads. What does it return, and why?

~~~java
int sum(int[] arr) {
    int len = arr.length;
    int ans = 0;
    SumThread[] ts = new SumThread[4];
    for (int i = 0; i < 4; i++) {
        ts[i] = new SumThread(arr, i * len / 4, (i + 1) * len / 4);
    }
    for (int i = 0; i < 4; i++) {
        ans += ts[i].ans;
    }
    return ans;
}
~~~

- [x] Always `0`, because no thread is ever started. :: Correct. Making a `Thread` does nothing until `start()` is called.
- [ ] The right sum, because the threads are made. :: Making a thread object only describes the job. Nothing runs without `start()`.
- [ ] It may be wrong, because there is no `join`. :: True that there is no `join`, but the bigger problem is that no thread ran. The answer is always `0`.
- [ ] It does not compile. :: It compiles. `ans` is a plain field and the method has no `join` call.

> A `SumThread` that is made but not started never runs `run()`, so every `ans` stays `0`. The fix is `ts[i].start()` in the first loop.
```

```quiz
From Lecture 19, attempt 2. The first loop now also calls `ts[i].start()`. The second loop is still `ans += ts[i].ans;` with no `join`. What can the method return?

- [ ] Always the right sum. :: The threads have started, but main may read `ans` before a thread has finished adding.
- [ ] Always `0`. :: Threads do run now, so some of them may finish first and leave their answer.
- [x] The right sum, a smaller number or `0`, depending on timing.
- [ ] It does not compile. :: It compiles. A missing `join` is not a compile error, only a bug.

> Without `join`, main reads each `ans` at an uncertain moment. A thread may be finished, part-way through its loop, or not have added anything yet. The result changes from run to run. The fix is `ts[i].join()` before reading `ts[i].ans`.
```

```quiz
Based on Lecture 19, attempt 3. The lecture's third attempt is correct: its second loop calls `ts[i].join()` before it reads `ts[i].ans`. Now someone moves the `join` into the first loop, right after each `start`:

~~~java
for (int i = 0; i < 4; i++) {
    ts[i] = new SumThread(arr, i * len / 4, (i + 1) * len / 4);
    ts[i].start();
    ts[i].join();
}
~~~

Which is true?

- [ ] The sum is now sometimes wrong. :: The sum is still right: every thread is finished before its `ans` is read.
- [x] The sum is right, but the 4 threads never work at the same time.
- [ ] The sum is right and the code is faster, because `join` is sooner. :: Joining sooner makes it slower. Thread `i + 1` is not even started until thread `i` is finished.
- [ ] It does not compile. :: It compiles (with `throws InterruptedException` on the method).

> Joining right after `start` makes the program wait for each thread before starting the next. It is correct but works like a plain loop. Start all, then join all.
```

## New: more outputs

Same rule as the PR4.3 questions: each `print` call is one step. Nothing else can land in the middle of its text.

```quiz
Thread `t1` prints `1` then `2`. Thread `t2` prints `a`. Main starts both, prints `M`, then joins both. Select every listed output that is possible. Other mixes exist. Judge only these five.

~~~java
t1.start();
t2.start();
System.out.print("M");
t1.join();
t2.join();
~~~

- [x] `12aM` :: All three threads are running and main only has to finish before the joins return. Main's `M` can be last.
- [x] `M1a2` :: `M` can be first, and `a` can land between `1` and `2`.
- [ ] `21aM` :: `t1` prints `1` before `2`.
- [x] `a1M2`
- [ ] `1a2` :: The output is missing `M`. Main always prints it.

> Three sequences mix freely: `12`, `a` and `M`. Only the order `1` before `2` is fixed. The joins come after all three could be done, so they add no limit.
```

```quiz
How many different outputs can this program print?

~~~java
Thread a = new Thread(() -> System.out.print("A"));
Thread b = new Thread(() -> System.out.print("B"));
a.start();
a.join();
b.start();
System.out.print("m");
b.join();
~~~

= 2
hint: `a` is joined before `b` starts. What does that say about `A`?
hint: After `A`, two things happen at once: `B` on thread `b`, and `m` on main.

> `A` is always first, because `a.join()` waits for it before `b` even starts. After that `B` and `m` mix freely: `ABm` or `AmB`. That is 2 outputs.
```

```quiz
Main starts `a` (prints `A` then `B`) and `c` (prints `C`), joins both, then prints `x`. Which outputs are possible?

~~~java
a.start();
c.start();
a.join();
c.join();
System.out.print("x");
~~~

- [x] `ABCx`
- [x] `ACBx`
- [x] `CABx`
- [ ] `ABxC` :: `x` comes after both joins, so `C` is finished before it.
- [ ] `xABC` :: `x` waits for both joins. It is always last.

> Both joins come before `x`, so `x` is last. The three letters `A`, `B`, `C` mix with `AB` kept in order: `ABC`, `ACB`, `CAB`.
```

## New: start, join, combine

```code
title: Squares on n threads
hint: Make an array `out` of length `n`, and a `Thread[]` of the same length.
hint: A lambda cannot use the loop variable `i`, because `i` changes on every pass (Starting a thread, Step 5). Copy it first: `int k = i;`. Inside the lambda, use only `k`.
hint: In that same loop, `ts[k] = new Thread(() -> { out[k] = (long) k * k; });` then `start()` it. Join in a second loop, then add up `out` and return the total.
Write `static long sumOfSquares(int n) throws InterruptedException`. It starts one thread for each `i` from `0` to `n - 1`. Thread `i` stores `i * i` in slot `i` of a shared array. Wait for all threads, then return the sum of the array.

For example, `sumOfSquares(4)` is `0 + 1 + 4 + 9 = 14`.

~~~starter
static long sumOfSquares(int n) throws InterruptedException {
    return 0;
}
~~~
~~~check
Check.check("sumOfSquares(4)", 14L, () -> { try { return sumOfSquares(4); } catch (InterruptedException e) { return -1L; } });
Check.check("sumOfSquares(1)", 0L, () -> { try { return sumOfSquares(1); } catch (InterruptedException e) { return -1L; } });
Check.check("sumOfSquares(100)", 328350L, () -> { try { return sumOfSquares(100); } catch (InterruptedException e) { return -1L; } });
~~~
~~~solution
static long sumOfSquares(int n) throws InterruptedException {
    long[] out = new long[n];
    Thread[] ts = new Thread[n];
    for (int i = 0; i < n; i++) {
        int k = i;
        ts[k] = new Thread(() -> { out[k] = (long) k * k; });
        ts[k].start();
    }
    long total = 0;
    for (int i = 0; i < n; i++) {
        ts[i].join();
        total += out[i];
    }
    return total;
}
~~~
```
