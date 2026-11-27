# Waiting for a thread's result

```video
b3C3ODumC24 | join() and isAlive() · Telusko · 4 min
```

By the end of this lesson you can start a thread, wait for it with `join()`, and read the answer it left behind.

## Step 1: Reading a result too early

In the last lesson, `start()` returned right away while the new thread worked. That causes a problem when the thread's job is to **compute something**. A `Runnable` returns nothing, so the thread has to leave its answer somewhere both threads can see, such as a slot in an array. Then the main thread reads it.

```java
int[] box = new int[1];                      // box[0] starts as 0
Thread t = new Thread(() -> { box[0] = 42; });
t.start();
System.out.println(box[0]);                  // 0 or 42?
```

This can print `0`. The main thread reaches the `println` right after `start()` returns, and the new thread may not have written `42` yet. It can print `42` if the new thread was quick. If the job were a loop adding up numbers, you could even read a total that is only half done. The point: **without waiting, you do not know what you will read.** A bug like this may work on your laptop a hundred times and then fail once.

```quiz
What can the last line print?

~~~java
int[] box = new int[1];
Thread t = new Thread(() -> { box[0] = 7; });
t.start();
System.out.println(box[0]);
~~~

- [ ] Only `7` :: That would need `start()` to wait for the job. It does not: it returns right away, so the new thread may not have written yet.
- [ ] Only `0` :: Often it does print `0`, because `start()` returns quickly. But the new thread can finish first, and then `7` shows up.
- [x] `0` or `7`
- [ ] It will not compile. :: It compiles. The lambda only uses `box`, which is never reassigned, so that is fine.

> The main thread and the new thread run at the same time. If the new thread writes first, main reads `7`; if main reads first, it reads `0`. Nothing makes one happen before the other.
```

First, the thread side. Write the method that starts a thread that leaves an answer in the box. The check will wait for your thread by itself.

```code
title: Leave an answer in the box
hint: Make a `Thread` from a lambda: `new Thread(() -> { ... })`.
hint: Inside the braces write `box[0] = x * x;`.
hint: Call `t.start()` and then `return t;`. Do not try to read `box[0]` here.
Write `static Thread startSquare(int[] box, int x)`. It starts a new thread that stores `x * x` in `box[0]`, and returns that thread. It does not wait for the answer.

~~~starter
static Thread startSquare(int[] box, int x) {
    return null;
}
~~~
~~~check
int[] box = new int[1];
Check.check("startSquare returned a thread that was started (start(), not run())", true, () -> {
    Thread t = startSquare(new int[1], 2);
    return t != null && t.getState() != Thread.State.NEW;
});
Check.check("box[0] after startSquare(box, 7), once the thread is done", 49, () -> {
    Thread t = startSquare(box, 7);
    if (t != null) try { t.join(); } catch (InterruptedException e) { }
    return box[0];
});
int[] box2 = new int[1];
Check.check("box[0] after startSquare(box, -3), once the thread is done", 9, () -> {
    Thread t = startSquare(box2, -3);
    if (t != null) try { t.join(); } catch (InterruptedException e) { }
    return box2[0];
});
~~~
~~~solution
static Thread startSquare(int[] box, int x) {
    Thread t = new Thread(() -> { box[0] = x * x; });
    t.start();
    return t;
}
~~~
```

## Step 2: join() waits for the thread

`t.join()` makes the **current thread wait until `t` has finished its job** (until its `run` has returned). Then it carries on. Once `join` returns, everything `t` did is done and its results are safe to read.

```java
int[] box = new int[1];
Thread t = new Thread(() -> { box[0] = 42; });
t.start();
t.join();                         // wait here until t is finished
System.out.println(box[0]);       // always 42
```

The key line is `t.join()`, and its place matters. It must come after `start()` (joining a thread that has not started does not wait for anything) and before you read the answer.

Do not call `join` straight after each `start` when you have several threads. That runs them one at a time again:

```java
a.start(); a.join();   // waits for a before b even starts
b.start(); b.join();
```

Start them all first, then join them all:

```java
a.start();
b.start();
a.join();
b.join();
```

(`join` can throw a checked exception. The next step covers that. For now, leave `throws InterruptedException` on the method, the way the starter below already writes it. You do not need a try/catch yet.)

```quiz
Thread `a` stores `40` in `box[0]`, and thread `b` stores `9` in `box[1]`. Which version always prints the answer `49`, and still lets both threads work at the same time?

~~~java
// Version 1
a.start(); b.start();
System.out.println(box[0] + box[1]);
a.join();  b.join();

// Version 2
a.start(); a.join();
b.start(); b.join();
System.out.println(box[0] + box[1]);

// Version 3
a.start(); b.start();
a.join();  b.join();
System.out.println(box[0] + box[1]);
~~~

- [ ] Version 1 :: It reads the boxes before waiting. The threads may not be finished, so it can print something smaller than 49.
- [ ] Version 2 :: It always prints 49, but each thread is finished before the next one starts, so the two never work at the same time.
- [x] Version 3
- [ ] All three :: Version 1 reads before it joins, so it is not safe.

> Version 3 starts both threads, so they overlap, and joins both before reading, so the answer is ready. Version 2 is also correct but runs the threads one after the other. Version 1 reads too early.
```

```code
title: Square it and wait
hint: Make a new `Thread`. Its lambda sets `box[0]` to `x * x`. Call `start()` on that thread.
hint: After `t.start()`, call `t.join()`, then read the box.
hint: Return `box[0]` only after the join. The method already says `throws InterruptedException`, so you need no try/catch.
Write `static int square(int x) throws InterruptedException`. It makes a one-slot array `box`, starts a thread that stores `x * x` in it, waits for the thread, and returns the answer.

~~~starter
static int square(int x) throws InterruptedException {
    int[] box = new int[1];
    return box[0];
}
~~~
~~~check
Check.check("square(7)", 49, () -> { try { return square(7); } catch (InterruptedException e) { return -1; } });
Check.check("square(12)", 144, () -> { try { return square(12); } catch (InterruptedException e) { return -1; } });
Check.check("square(0)", 0, () -> { try { return square(0); } catch (InterruptedException e) { return -1; } });
~~~
~~~solution
static int square(int x) throws InterruptedException {
    int[] box = new int[1];
    Thread t = new Thread(() -> { box[0] = x * x; });
    t.start();
    t.join();
    return box[0];
}
~~~
```

## Step 3: InterruptedException

`join()` can throw `InterruptedException`. It is a **checked exception**, so Java refuses to compile code that calls `join()` unless you deal with it. It is thrown when another thread has asked the waiting thread to stop waiting. That request is called an **interrupt**.

You have two ways to deal with it.

1. **Pass it on.** Add `throws InterruptedException` to your method, as you did in Step 2. That works for `main` and for any method whose caller can handle it.
2. **Catch it.** `run()` is not allowed to say `throws`. A lambda used as a `Runnable` has the same limit, so inside that lambda you catch the exception. You cannot add `throws` there. You can also catch it in any method that you do not want to say `throws`, like the one you write below.

When you catch it, do not ignore it. Each thread has an **interrupt flag**: a yes/no note that means "someone asked me to stop". Throwing `InterruptedException` turns that flag off. Put it back, then stop waiting, so later code can still see the request.

`Thread.currentThread()` (from the last lesson) is the thread running this line. Calling `.interrupt()` on it turns the flag back on.

The usual catch looks like this. It puts the flag back, then stops waiting:

```java
try {
    t.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();   // put the flag back
    return;                               // and stop waiting
}
```

```quiz
A method has no `throws` clause and calls `t.join()` inside a try block. What should the catch block do?

- [ ] Nothing: an empty `catch` is fine. :: That hides the request to stop. The flag is cleared, and nobody up the stack can tell the thread was interrupted.
- [x] Call `Thread.currentThread().interrupt()`, then stop waiting.
- [ ] Call `t.start()` again. :: A thread can be started only once. Starting it again throws an exception, and it has nothing to do with the interrupt.
- [ ] Call `t.join()` again. :: That just waits again and ignores the request to stop.

> The interrupt flag was cleared when the exception was thrown. `Thread.currentThread().interrupt()` sets it again, so the rest of the program can still notice.
```

```code
title: Join without throws
hint: Wrap the `t.join()` call in `try { ... } catch (InterruptedException e) { ... }`.
hint: In the catch block, put the flag back with `Thread.currentThread().interrupt();`.
hint: Then return `false`. Return `true` after the `try` if the join finished normally.
Write `static boolean waitFor(Thread t)`. It waits for `t` to finish and returns `true`. If the wait is interrupted, it restores the interrupt flag and returns `false`. The method has no `throws` clause.

~~~starter
static boolean waitFor(Thread t) {
    return true;
}
~~~
~~~check
import java.util.concurrent.*;
Check.check("waitFor(a thread that has already finished)", true, () -> {
    Thread done = new Thread(() -> { });
    done.start();
    try { done.join(); } catch (InterruptedException e) { }
    return waitFor(done);
});
Check.check("[result, flag still set] when the waiting thread is interrupted", java.util.List.of(false, true), () -> {
    CountDownLatch hold = new CountDownLatch(1);
    Thread slow = new Thread(() -> { try { hold.await(); } catch (InterruptedException e) { } });
    slow.start();
    Thread.currentThread().interrupt();
    boolean r = waitFor(slow);
    boolean flag = Thread.interrupted();
    hold.countDown();
    try { slow.join(); } catch (InterruptedException e) { }
    return java.util.List.of(r, flag);
});
~~~
~~~solution
static boolean waitFor(Thread t) {
    try {
        t.join();
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return false;
    }
    return true;
}
~~~
```

## Step 4: A Thread with its own fields

So far a thread's job was a lambda that wrote into a shared array. There is a second way: write a class that **extends `Thread`** and overrides `run()`. The class can have fields: the job's inputs (set in the constructor) and a field for the answer. Each thread object carries its own answer, so no shared array is needed.

```java
class SquareThread extends Thread {
    int x;          // input
    int ans;        // result
    SquareThread(int x) { this.x = x; }
    public void run() { ans = x * x; }
}
```

Using it:

```java
SquareThread s = new SquareThread(7);
s.start();
s.join();
System.out.println(s.ans);    // 49
```

The key line is `s.ans` after `s.join()`. The same rule as before: join first, then read.

For a small class that only holds one job and its answer, extending `Thread` is fine, and that is what you will write next. In larger code, prefer a `Runnable` passed to `new Thread(...)`. A class can extend only one other class, and extending `Thread` uses that one slot. A `Runnable` is only the job, so the class stays free to extend something else.

```quiz
Why do most programmers prefer `new Thread(runnable)` over `class MyJob extends Thread`?

- [x] A class can extend only one class, and a `Runnable` leaves that one slot free.
- [ ] A `Runnable` runs faster than a `Thread` subclass. :: Speed is the same. Both end up as a thread running `run()`.
- [ ] A `Thread` subclass cannot have fields. :: It can; the example above has `x` and `ans`.
- [ ] A `Thread` subclass cannot be started with `start()`. :: It starts the same way: `s.start()`.

> A Java class can extend only one other class. If `MyJob` extends `Thread`, it cannot extend anything else. A `Runnable` is just an interface, so the class stays free to extend something else.
```

```code
mode: class
title: A thread that sums a range
hint: The fields are already listed, and the class already says `extends Thread`. In the constructor, save each argument: `this.arr = arr;`, `this.lo = lo;`, `this.hi = hi;`.
hint: `run()` is still empty. Loop `i` from `lo` up to but not including `hi`.
hint: Inside that loop, add `arr[i]` to `ans`.
Write the body of `class SumThread`. The fields and the constructor header are already there, in the same shape as `SquareThread`. When the thread runs, add up `arr[lo]` through `arr[hi - 1]` (not `arr[hi]`) into `ans`.

For example, a `SumThread` over `{5, 1, 2, 3}` with `lo` 1 and `hi` 4 gets `ans` 6.

~~~starter
class SumThread extends Thread {
    int[] arr;
    int lo, hi;
    long ans;

    SumThread(int[] arr, int lo, int hi) {
    }

    public void run() {
    }
}
~~~
~~~check
Check.check("ans of SumThread({5,1,2,3}, 1, 4) after join", 6L, () -> {
    SumThread s = new SumThread(new int[]{5, 1, 2, 3}, 1, 4);
    s.start();
    try { s.join(); } catch (InterruptedException e) { }
    return s.ans;
});
Check.check("ans of SumThread({5,1,2,3}, 0, 2) after join", 6L, () -> {
    SumThread s = new SumThread(new int[]{5, 1, 2, 3}, 0, 2);
    s.start();
    try { s.join(); } catch (InterruptedException e) { }
    return s.ans;
});
Check.check("ans of an empty range (2, 2)", 0L, () -> {
    SumThread s = new SumThread(new int[]{5, 1, 2, 3}, 2, 2);
    s.start();
    try { s.join(); } catch (InterruptedException e) { }
    return s.ans;
});
~~~
~~~solution
class SumThread extends Thread {
    int[] arr;
    int lo, hi;
    long ans;

    SumThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        for (int i = lo; i < hi; i++) {
            ans += arr[i];
        }
    }
}
~~~
```

## Step 5: Put it together: sum with many threads

Now use everything: split an array into chunks, give each chunk its own thread, start all of them, join all of them, then add up the answers.

Splitting into `n` chunks of nearly equal size: chunk `i` covers indexes from `i * len / n` up to (not including) `(i + 1) * len / n`. The chunks line up without gaps, and the integer division handles lengths that do not divide evenly.

The editor already includes the `SumThread` class from Step 4, filled in. It says `static class` only so it can sit inside the checker's own class. Treat it as the same `SumThread`. You write `sumChunks`.

```code
title: Sum with n threads
hint: Make an array of `n` threads (or a list). In one loop, create each thread for its chunk and start it right away.
hint: Do the joins in a second loop, after every thread has been started. Do not join inside the first loop.
hint: Chunk `i` is `arr[i * len / n]` up to `(i + 1) * len / n`. Use the `ans` field of each thread after you join it, and add them up in a `long`.
Write `static long sumChunks(int[] arr, int n) throws InterruptedException`. It splits `arr` into `n` chunks as described above, sums each chunk on its own `SumThread`, and returns the total. Start every thread before you join any of them.

~~~starter
static class SumThread extends Thread {
    int[] arr;
    int lo, hi;
    long ans;

    SumThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        for (int i = lo; i < hi; i++) {
            ans += arr[i];
        }
    }
}

static long sumChunks(int[] arr, int n) throws InterruptedException {
    return 0;
}
~~~
~~~check
Check.check("sumChunks({1,2,3,4,5,6}, 2)", 21L, () -> { try { return sumChunks(new int[]{1, 2, 3, 4, 5, 6}, 2); } catch (InterruptedException e) { return -1L; } });
Check.check("sumChunks({1,2,3,4,5,6,7}, 3)", 28L, () -> { try { return sumChunks(new int[]{1, 2, 3, 4, 5, 6, 7}, 3); } catch (InterruptedException e) { return -1L; } });
Check.check("sumChunks({4}, 1)", 4L, () -> { try { return sumChunks(new int[]{4}, 1); } catch (InterruptedException e) { return -1L; } });
Check.check("sumChunks of 1000 ones, 8 threads", 1000L, () -> {
    int[] ones = new int[1000];
    java.util.Arrays.fill(ones, 1);
    try { return sumChunks(ones, 8); } catch (InterruptedException e) { return -1L; }
});
~~~
~~~solution
static class SumThread extends Thread {
    int[] arr;
    int lo, hi;
    long ans;

    SumThread(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public void run() {
        for (int i = lo; i < hi; i++) {
            ans += arr[i];
        }
    }
}

static long sumChunks(int[] arr, int n) throws InterruptedException {
    int len = arr.length;
    SumThread[] ts = new SumThread[n];
    for (int i = 0; i < n; i++) {
        ts[i] = new SumThread(arr, i * len / n, (i + 1) * len / n);
        ts[i].start();
    }
    long total = 0;
    for (int i = 0; i < n; i++) {
        ts[i].join();
        total += ts[i].ans;
    }
    return total;
}
~~~
```

The last task uses the same idea with just two threads, one for each half. It runs in a full project with unit tests.

```exercise
title: Sum an array with two threads
file: src/main/java/practice/threads/TwoThreads.java
smoke: practice.threads.TwoThreadsSmokeTest
grade: practice.threads.TwoThreadsGradeTest
solution: solutions/TwoThreads.java
```

## Recap

- `start()` returns at once, so reading a thread's result right after it is a bug: you may see `0` or a half-finished value.
- `t.join()` makes the current thread wait until `t` has finished. Start all the threads first, then join them all.
- `join()` throws `InterruptedException`. Pass it on with `throws`, or catch it, restore the flag with `Thread.currentThread().interrupt()`, and stop waiting.
- A thread can leave its answer in a field of a `Thread` subclass or in a shared array. Read it only after `join()`.
- Prefer a `Runnable`: a class can extend only one class.
