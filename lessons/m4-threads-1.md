# Starting a thread

```video
r_MbozD32eo | Multithreading in 10 minutes · Coding with John · 10 min
```

By the end of this lesson you can hand a job to a new thread, start it, and explain why `start()` returns before the job is done while `run()` makes no new thread at all.

## Step 1: Why programs need threads

Every program you have written so far does one thing at a time. For about 50 years, that was fine. The number of tiny switches (transistors) on a chip doubled about every two years. This is called **Moore's law**. Chip makers used them to make each processor faster, so old programs sped up for free.

Around 2004 that stopped. A **core** is the part of a processor that runs one stream of instructions, one after another. Making one core faster hit walls:

- **Heat:** a faster core needs more power, and chips got too hot to cool.
- **Distance:** a signal could no longer cross the whole chip fast enough.
- **Little to overlap:** most instructions need the result of the one before, so a core can't do many at once.

So chips got more cores instead of faster ones. A laptop today has 4 to 16. But a core only helps if your program gives it work. A program that does one thing at a time uses one core and leaves the rest idle.

A **thread** is how a program does several things at once. This lesson shows you how to start one.

```quiz
Maya's program does one thing at a time. It takes 8 seconds on her old laptop, which has 2 cores. Her new laptop has 8 cores, each about as fast as the old ones. About how long does the program take on the new laptop?

- [ ] About 2 seconds :: That is 8 seconds divided by 4, as if the program spread its work over all the new cores. A program that does one thing at a time uses one core, however many there are.
- [ ] About 1 second :: 8 cores only help a program that has 8 things to do at once. This one has one thing, so 7 cores sit idle.
- [x] About 8 seconds
- [ ] About 4 seconds :: Nothing here doubles the speed. Each core is as fast as before, and the program still uses only one of them.

> The program uses one core, and each core is about as fast as before, so it still takes about 8 seconds. Since about 2004 this is the normal case: new chips add cores, not speed. To get faster, a program has to split its work into threads that the cores can run at the same time.
```

```quiz
Each laptop below has 8 cores, each as fast as an old single core. Which programs finish sooner on it than on a 1-core laptop?

- [x] A photo app that cuts an image into 4 parts and gives each part its own thread.
- [ ] A program that adds up a long list one number at a time, all on the main thread. :: It does one thing at a time, so it uses one core. The other 7 sit idle, and it takes as long as before.
- [x] A program that checks 1000 passwords by giving 125 of them to each of 8 threads.
- [ ] A program that runs one long loop, but on a laptop with 16 cores instead of 8. :: One loop is one thing at a time. More cores only help work that has been split into threads.

> Extra cores only help a program that hands them work. The photo app and the password checker split their work into threads, so several cores run at once. The two single-thread programs use one core no matter how many the laptop has.
```

## Step 2: A thread and its job

A **thread** is one line of work inside a running program. Each thread has its own **call stack**: its own list of method calls in progress, the same stack of frames you met in the Recursion lesson. So two threads can each be in the middle of a different method at the same moment. All the threads of one program share the same objects: if one thread adds to a list, the others see that same list.

Every Java program starts with one thread, the **main thread**. It is the thread that runs `main`. Everything you have written so far ran on it.

A new thread needs a job to do. In Java, a job is a `Runnable`. `Runnable` is a functional interface (an interface with exactly one abstract method, from the Lambdas lesson). Its one method is `void run()`: it takes nothing and returns nothing. It is built into Java, so it needs no import. Any lambda of the shape `() -> { ... }` can be a `Runnable`.

The key point: **making a `Runnable` does not do the job.** It only describes it. The job happens each time someone calls `run()`.

```java
List<String> log = new ArrayList<>();
Runnable job = () -> { log.add("done"); };   // describes the job; nothing happens yet
System.out.println(log);                // []
job.run();                              // now the job runs, right here
System.out.println(log);                // [done]
```

```quiz
What does this print?

~~~java
List<String> log = new ArrayList<>();
Runnable job = () -> { log.add("hi"); };
job.run();
job.run();
Runnable other = () -> { log.add("bye"); };
System.out.println(log);
~~~

- [ ] `[hi]` :: A `Runnable` is not used up. Each call to `run()` does the job again, and `job.run()` is called twice.
- [x] `[hi, hi]`
- [ ] `[hi, hi, bye]` :: Making `other` only describes a job. Nobody calls `other.run()`, so `"bye"` is never added.
- [ ] `[]` :: Making a `Runnable` does nothing, but here `job.run()` is called, and each call adds `"hi"`.

> The job runs once per `run()` call: twice for `job`, so two `"hi"`s. `other` is made but never run, so `"bye"` never happens. A `Runnable` is a description of work; only `run()` does it.
```

```code
title: A countdown job
hint: `countdown` itself should contain only one statement: `return () -> { ... };`. The loop goes inside the braces, so it waits until someone calls `run()`.
hint: If you see "local variables referenced from a lambda expression must be final or effectively final", you changed `n` inside the lambda. Leave `n` alone and count with a new loop variable.
hint: Inside the braces, write a `for` loop whose variable starts at `n` and goes down to `1`, calling `out.add(...)` on each pass.
Write `static Runnable countdown(List<Integer> out, int n)`. It returns a job. When the job runs, it adds `n`, `n - 1`, ..., `1` to `out`.

`countdown` itself must not add anything. Only the job does, and only when someone calls its `run()`:

~~~java
List<Integer> out = new ArrayList<>();
Runnable job = countdown(out, 3);   // out is still []
job.run();                          // out is now [3, 2, 1]
~~~

The `import` line at the top of the editor gives you `List` and `ArrayList`. Keep it.

~~~starter
import java.util.*;

static Runnable countdown(List<Integer> out, int n) {
    return () -> { };
}
~~~
~~~check
import java.util.*;
List<Integer> out = new ArrayList<>();
Runnable[] job = new Runnable[1];
Check.check("out after countdown(out, 3), before run()", List.of(), () -> { job[0] = countdown(out, 3); return new ArrayList<>(out); });
Check.check("out after job.run()", List.of(3, 2, 1), () -> { job[0].run(); return new ArrayList<>(out); });
Check.check("countdown(out, 5), then run()", List.of(5, 4, 3, 2, 1), () -> { List<Integer> o = new ArrayList<>(); countdown(o, 5).run(); return o; });
~~~
~~~solution
import java.util.*;

static Runnable countdown(List<Integer> out, int n) {
    return () -> {
        for (int i = n; i >= 1; i--) {
            out.add(i);
        }
    };
}
~~~
```

## Step 3: start() hands the job to a new thread

To run a job on a new thread, you take two steps:

```java
Thread t = new Thread(job);   // 1. a Thread object that holds the job; nothing runs yet
t.start();                    // 2. Java makes a new thread, and that thread runs the job
```

The key line is `t.start()`. It does **not** wait for the job. It asks for the new thread and returns right away, often before the job has even begun. The main thread goes on to its next line while the new thread works on the job. Now two things really happen at once.

To see which thread runs a line, call `Thread.currentThread()`. It returns the `Thread` that is running that line. Its `getName()` is `"main"` for the main thread, and `"Thread-0"`, `"Thread-1"`, and so on for threads you make.

```java
Runnable job = () -> System.out.println("job on " + Thread.currentThread().getName());
Thread t = new Thread(job);
t.start();
System.out.println("main on " + Thread.currentThread().getName());
```

One run printed:

```text
main on main
job on Thread-0
```

Run it again and the two lines may swap. Both threads are running, and nothing decides which one prints first. (Working out every possible order is lesson 3 of this unit.)

```quiz
What can this print?

~~~java
Thread t = new Thread(() -> System.out.print("A"));
t.start();
System.out.print("B");
~~~

- [ ] Only `AB` :: That would need `start()` to wait for the job. It doesn't: it returns right away, so main may print `B` before the new thread gets to `A`.
- [ ] Only `BA` :: `B` often does come first, because `start()` returns right away. But the new thread can also get going first. Nothing fixes the order.
- [x] `AB` or `BA`
- [ ] Only `B` :: The new thread was started, so its job does run and print `A`. It just might be before or after `B`.

> `start()` hands the job to a new thread and returns right away. Now two threads are running: main is about to print `B`, and the new thread is about to print `A`. Nothing decides which goes first, so either order can show up, and a second run may give the other one.
```

```code
title: Count down on a new thread
hint: Three moves: make the countdown job (a lambda with the loop inside, as in Step 2; you can paste your `countdown` method above this one and call it), put it in a new `Thread`, and start that thread.
hint: Use `start()`, not `run()`. Calling `run()` would do the countdown on the thread that called `startCountdown`, and it would not return until the countdown was done.
hint: You can write the lambda straight into the constructor: `Thread t = new Thread(() -> { /* the loop */ });`. Return `t` after starting it.
Write `static Thread startCountdown(List<Integer> out, int n)`. It starts a new thread that adds `n`, `n - 1`, ..., `1` to `out`, and returns that thread. It must not wait for the countdown to finish: it should return while the new thread is still counting.

The check gives you a list that notes which thread adds each number, and that adds slowly.

~~~starter
import java.util.*;

static Thread startCountdown(List<Integer> out, int n) {
    return null;
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.*;
Thread[] caller = new Thread[1], got = new Thread[1];
boolean[] early = {false};
List<Thread> adders = new CopyOnWriteArrayList<>();
CountDownLatch release = new CountDownLatch(1), addsDone = new CountDownLatch(3);
List<Integer> out = new ArrayList<Integer>() {
    public boolean add(Integer x) {
        adders.add(Thread.currentThread());
        if (adders.size() == 1) try { release.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
        boolean r = super.add(x);
        addsDone.countDown();
        return r;
    }
};
Check.check("thread that added the numbers", "a new thread", () -> {
    caller[0] = Thread.currentThread();
    got[0] = startCountdown(out, 3);
    early[0] = addsDone.getCount() == 3;
    release.countDown();
    try { addsDone.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
    return adders.isEmpty() ? "nothing (no number was added)" : adders.contains(caller[0]) ? "the thread that called startCountdown" : "a new thread";
});
Check.check("startCountdown returned before the countdown finished", true, () -> early[0] && !adders.isEmpty());
Check.check("out once the countdown is done", List.of(3, 2, 1), () -> new ArrayList<>(out));
Check.check("startCountdown returned the thread that did the counting", true, () -> got[0] != null && !adders.isEmpty() && adders.stream().allMatch(t -> t == got[0]));
~~~
~~~solution
import java.util.*;

static Thread startCountdown(List<Integer> out, int n) {
    Thread t = new Thread(() -> {
        for (int i = n; i >= 1; i--) {
            out.add(i);
        }
    });
    t.start();
    return t;
}
~~~
```

## Step 4: run() makes no new thread

`Thread` also has a method called `run()`, and it is easy to call it by mistake instead of `start()`. `t.run()` does not make a thread. It is an ordinary method call: the current thread runs the job itself, right there, and goes on only when the job is done.

Here is the Step 3 example with `run()` in place of `start()`:

```java
Thread t = new Thread(job);
t.run();      // no new thread: main runs the job itself
System.out.println("main on " + Thread.currentThread().getName());
```

It always prints:

```text
job on main
main on main
```

No error, no warning. The program just never does two things at once. That is why the course rule is: give a thread a `Runnable`, then call `start()`, never `run()`.

Calling a job's `run()` yourself does have one honest use: the current thread can do one job itself while new threads do the others. Start the other threads **first**, then do your own job. If you do your own job first, nothing overlaps. The fork-join lessons later in this module use this shape:

```java
Thread helper = new Thread(jobA);
helper.start();   // jobA begins on a new thread...
jobB.run();       // ...while this thread does jobB
```

```quiz
What can this print, and which thread prints `A`?

~~~java
Runnable job = () -> System.out.print("A");
Thread t = new Thread(job);
t.run();
System.out.print("B");
~~~

- [x] Only `AB`, and the main thread prints `A`.
- [ ] `AB` or `BA`, and a new thread prints `A`. :: That is what `start()` would do. `run()` is a plain method call, so no new thread is made and nothing races.
- [ ] Only `AB`, and a new thread prints `A`. :: The order is right, but `run()` never makes a thread. The main thread calls the job, prints `A`, and only then moves on to print `B`.
- [ ] Nothing: the thread was never started. :: `run()` still runs the job. It just runs it on the current thread instead of a new one.

> `t.run()` is an ordinary call on the main thread. The main thread prints `A`, returns from `run()`, then prints `B`, so the output is always `AB`. Only `start()` makes a new thread, and only then could `B` come first.
```

```code
title: Share the work
hint: Right now every job runs on the current thread, one after the other. Every job except the last needs its own new thread.
hint: Loop over every index except the last one (`i < jobs.length - 1`), and start a new `Thread` for `jobs[i]` on each pass. A `Runnable` from the array can go straight into `new Thread(...)`.
hint: After the loop, the current thread does its own share in one line: call `run()` on the last job.
Write `static void runAll(Runnable[] jobs)`. Every job except the last runs on its own new thread. The last job runs on the current thread (the one that called `runAll`). Start all the new threads before you run the last job, so they all overlap. `runAll` does not need to wait for the other threads to finish. You can assume `jobs` has at least one job.

For example, with 3 jobs: `jobs[0]` and `jobs[1]` each get a new thread, then the current thread runs `jobs[2]`.

~~~starter
static void runAll(Runnable[] jobs) {
    for (Runnable job : jobs) {
        job.run();
    }
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.*;
int n = 4;
Thread[] caller = new Thread[1], ran = new Thread[n];
boolean[] othersFirst = {false};
CountDownLatch othersBegan = new CountDownLatch(n - 1), allDone = new CountDownLatch(n);
Runnable[] jobs = new Runnable[n];
for (int i = 0; i < n - 1; i++) {
    int k = i;
    jobs[k] = () -> { ran[k] = Thread.currentThread(); othersBegan.countDown(); allDone.countDown(); };
}
jobs[n - 1] = () -> {
    ran[n - 1] = Thread.currentThread();
    try { othersFirst[0] = othersBegan.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
    allDone.countDown();
};
Check.check("where jobs[0], jobs[1], jobs[2], jobs[3] ran", List.of("a new thread", "a new thread", "a new thread", "the caller"), () -> {
    caller[0] = Thread.currentThread();
    runAll(jobs);
    try { allDone.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
    List<String> where = new ArrayList<>();
    for (Thread t : ran) where.add(t == null ? "never ran" : t == caller[0] ? "the caller" : "a new thread");
    return where;
});
Check.check("new threads used for jobs[0], jobs[1], jobs[2] (one each)", 3, () -> (int) Arrays.stream(ran, 0, n - 1).filter(t -> t != null && t != caller[0]).distinct().count());
Check.check("the other jobs were already started when the last job ran", true, () -> othersFirst[0]);
Check.check("runAll with one job: where it ran", "the caller", () -> {
    Thread me = Thread.currentThread();
    Thread[] who = new Thread[1];
    CountDownLatch done = new CountDownLatch(1);
    runAll(new Runnable[]{ () -> { who[0] = Thread.currentThread(); done.countDown(); } });
    try { done.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
    return who[0] == null ? "never ran" : who[0] == me ? "the caller" : "a new thread";
});
~~~
~~~solution
static void runAll(Runnable[] jobs) {
    for (int i = 0; i < jobs.length - 1; i++) {
        new Thread(jobs[i]).start();
    }
    jobs[jobs.length - 1].run();
}
~~~
```

## Step 5: Put it together: one thread per piece

Real programs split a big job into pieces and give each piece its own thread. A safe way to collect the answers: each thread writes into **its own slot** of a shared array, so no two threads touch the same slot. The method returns the threads so the caller can wait for them. Waiting for a thread is `join()`, the next lesson. For now, the checks wait for every thread you return before they look at the array.

One snag comes from the Lambdas lesson. A lambda can only use a local variable that is **effectively final** (never changed after it is set). A loop counter `i` changes on every `i++`, so a lambda inside the loop cannot use it:

```java
for (int i = 0; i < 3; i++) {
    new Thread(() -> { System.out.println("piece " + i); }).start();   // compile error: i changes
}
```

The fix is to copy it. `int k = i;` makes a fresh variable on each pass, and that variable never changes, so the lambda can use it:

```java
for (int i = 0; i < 3; i++) {
    int k = i;                                                          // fresh copy each pass
    new Thread(() -> { System.out.println("piece " + k); }).start();
}
```

```code
title: Fix the loop variable
hint: Press Check and read the error. It names the variable the lambda is not allowed to use.
hint: Copy `i` into a new variable as the first line of the loop body, like `int k = i;` in the example.
hint: Inside the lambda, use the copy everywhere `i` appears now (there are two places).
This method gives each word its own thread, which stores the word in capitals in the same slot of `out`. It does not compile. Fix it.

~~~starter
static Thread[] startShouts(String[] words, String[] out) {
    Thread[] threads = new Thread[words.length];
    for (int i = 0; i < words.length; i++) {
        threads[i] = new Thread(() -> { out[i] = words[i].toUpperCase(); });
        threads[i].start();
    }
    return threads;
}
~~~
~~~check
String[] out = new String[3];
Check.check("out after startShouts({\"hi\", \"yo\", \"ok\"}), once every thread is done", new String[]{"HI", "YO", "OK"}, () -> {
    Thread[] ts = startShouts(new String[]{"hi", "yo", "ok"}, out);
    if (ts != null) for (Thread t : ts) if (t != null) try { t.join(); } catch (InterruptedException e) { }
    return out;
});
~~~
~~~solution
static Thread[] startShouts(String[] words, String[] out) {
    Thread[] threads = new Thread[words.length];
    for (int i = 0; i < words.length; i++) {
        int k = i;
        threads[k] = new Thread(() -> { out[k] = words[k].toUpperCase(); });
        threads[k].start();
    }
    return threads;
}
~~~
```

Now write one from scratch, with a bigger job for each thread. It uses a **2D array**: an array whose slots are themselves arrays. `int[][] grid = {{1, 2, 3}, {4, 5}};` has two rows. `grid[0]` is the row `{1, 2, 3}` and `grid[1]` is `{4, 5}`. Rows can have different lengths, and a row can even be empty (`{}`). `grid.length` is the number of rows, and a for-each loop walks one row:

```java
int total = 0;
for (int x : grid[1]) total += x;   // 4 + 5 = 9
```

```code
title: Row sums, one thread per row
hint: Use the same shape as `startShouts`: an array of threads, a loop that makes and starts one thread per row, then return the array.
hint: Copy `i` into `int k = i;` and use only `k` inside the lambda. Call `start()`, not `run()`.
hint: The job needs braces, because it has a loop: add up `grid[k]` inside the lambda (as `countdown`'s loop lived inside its lambda in Step 2), then store the total in `out[k]`.
Write `static Thread[] startRowSums(int[][] grid, int[] out)`. For each row `i` of `grid`, start one thread that adds up the numbers in `grid[i]` and stores the total in `out[i]`. Return all the threads, in row order, without waiting for them.

For example, with `grid = {{1, 2, 3}, {4, 5}}`, the threads fill `out` with `{6, 9}`. An empty row sums to `0`.

~~~starter
static Thread[] startRowSums(int[][] grid, int[] out) {
    Thread[] threads = new Thread[grid.length];
    return threads;
}
~~~
~~~check
int[][] grid = {{1, 2, 3}, {4, 5}, {}, {10, -10, 7}, {100}};
int[] out = new int[grid.length];
Thread[][] held = new Thread[1][];
Check.check("number of threads returned for 5 rows", 5, () -> { held[0] = startRowSums(grid, out); return held[0] == null ? 0 : held[0].length; });
Check.check("every returned thread was started", true, () -> {
    if (held[0] == null || held[0].length == 0) return false;
    for (Thread t : held[0]) if (t == null || t.getState() == Thread.State.NEW) return false;
    return true;
});
Check.check("out once every thread is done", new int[]{6, 9, 0, 7, 100}, () -> {
    if (held[0] != null) for (Thread t : held[0]) if (t != null) try { t.join(); } catch (InterruptedException e) { }
    return out;
});
Check.check("startRowSums({{7}, {1, 1}}), once every thread is done", new int[]{7, 2}, () -> {
    int[] o = new int[2];
    Thread[] ts = startRowSums(new int[][]{{7}, {1, 1}}, o);
    if (ts != null) for (Thread t : ts) if (t != null) try { t.join(); } catch (InterruptedException e) { }
    return o;
});
~~~
~~~solution
static Thread[] startRowSums(int[][] grid, int[] out) {
    Thread[] threads = new Thread[grid.length];
    for (int i = 0; i < grid.length; i++) {
        int k = i;
        threads[k] = new Thread(() -> {
            int s = 0;
            for (int x : grid[k]) s += x;
            out[k] = s;
        });
        threads[k].start();
    }
    return threads;
}
~~~
```

## Recap

- Since about 2004, single cores barely get faster; chips get more cores instead. A program only uses them if it runs several threads.
- A thread is one line of work with its own call stack. Every program starts with the main thread. Threads share the program's objects.
- A thread's job is a `Runnable`, usually a lambda `() -> { ... }`. Making it does nothing; the job happens when `run()` is called.
- `new Thread(job)` then `t.start()` runs the job on a new thread. `start()` returns right away, usually before the job is done.
- `t.run()` makes no thread: the current thread runs the job itself and waits for it. To share work, start the other threads first, then run your own piece.
