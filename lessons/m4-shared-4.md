# Atomicity and visibility

```video
yg_UPwSD3-U | The volatile keyword · Coding with John · 11 min
```

By the end of this lesson you can tell an atomicity bug from a visibility bug, and pick the tool that fixes each: `volatile`, `AtomicInteger` or `synchronized`.

## Step 1: A write another thread never sees

So far every bug was about **atomicity**. An action is **atomic** if other threads see it as one indivisible step: either not started or completely done, never half-way. `n = n + 1` is not atomic (read, add, write), and that is how updates got lost.

There is a second, stranger kind of bug. Here one thread loops until another thread sets a flag:

```java
class Worker {
    private boolean stop = false;
    void requestStop() { stop = true; }          // called by main
    void work() { while (!stop) { /* work */ } }  // runs on a worker thread
}
```

Main calls `requestStop()`. You would expect the loop to end. It may **never** end. This is a **visibility** bug: without synchronization, Java does not promise that one thread ever sees another thread's write. The worker is allowed to keep using the value it read first. In practice, the compiler may notice that nothing inside the loop changes `stop`, read it just once, and turn the loop into "loop forever". Whether that happens depends on the computer and the Java version, so the same program can stop on one machine and hang on another.

Nothing here is half-done, so it is not an atomicity problem. The write happened; the other thread just is not guaranteed to look.

`synchronized` fixes visibility too: everything a thread wrote before it released a lock is seen by the next thread that takes that same lock.

```quiz
Main calls `w.requestStop()` while a worker thread is inside `w.work()` from the class above. What can happen?

- [ ] The loop always ends at once. :: Only if the worker is guaranteed to see the write. Without synchronization it is not.
- [x] The loop may keep running forever, because the worker may never see `stop` become `true`.
- [ ] `stop` is set to `true` only half-way. :: A `boolean` write is a single step. It cannot be half-done. The problem is whether the other thread sees it.
- [ ] Java throws an exception, because two threads use `stop`. :: Java never checks this for you. The program just behaves wrongly.

> This is a visibility bug. The write to `stop` happens, but nothing forces the worker thread to see it, so the compiler is allowed to read `stop` once and loop forever. Atomicity is about steps being split; visibility is about whether a write reaches the other thread at all.
```

```code
mode: class
title: Make the stop visible with a lock
hint: The worker reads `stop` inside `isStopped()`, and main writes it inside `requestStop()`. Both methods need the same lock.
hint: Put `synchronized` on both `requestStop()` and `isStopped()`. Releasing the lock in `requestStop` and then taking it in `isStopped` makes the write visible.
hint: Leave `work()` alone: it calls `isStopped()` on every pass, and that call now takes the lock each time.
Main starts a thread running `work()`, waits a moment, then calls `requestStop()` and waits up to one second for the thread to finish. Make sure the worker sees the stop by making `requestStop()` and `isStopped()` lock the `Worker` itself (`synchronized`).

Because a missing lock does not always hang, the first two checks test the lock directly: they hold the `Worker`'s lock themselves and see whether each method waits for it.

~~~starter
class Worker {
    private boolean stop = false;

    void requestStop() {
        stop = true;
    }

    boolean isStopped() {
        return stop;
    }

    long work() {
        long n = 0;
        while (!isStopped()) n++;
        return n;
    }
}
~~~
~~~check
class LockWatch {
    // Watches thread t until it is stuck waiting for lock's monitor ("waits") or has finished ("does not wait").
    static String watch(Thread t, Object lock) {
        java.lang.management.ThreadMXBean mx = java.lang.management.ManagementFactory.getThreadMXBean();
        long end = System.nanoTime() + 1_500_000_000L;
        while (System.nanoTime() < end) {
            if (t.getState() == Thread.State.TERMINATED) return "does not wait";
            java.lang.management.ThreadInfo i = mx.getThreadInfo(t.threadId());
            if (i != null && i.getThreadState() == Thread.State.BLOCKED && i.getLockInfo() != null
                    && i.getLockInfo().getIdentityHashCode() == System.identityHashCode(lock)) return "waits";
            Thread.onSpinWait();
        }
        return "still running after 1.5 seconds";
    }
}
Check.check("isStopped() waits while another thread holds the Worker's lock", "waits", () -> {
    Worker w = new Worker();
    Thread r = new Thread(() -> w.isStopped());
    r.setDaemon(true);
    synchronized (w) {
        r.start();
        return LockWatch.watch(r, w);
    }
});
Check.check("requestStop() waits while another thread holds the Worker's lock", "waits", () -> {
    Worker w = new Worker();
    Thread r = new Thread(() -> w.requestStop());
    r.setDaemon(true);
    synchronized (w) {
        r.start();
        return LockWatch.watch(r, w);
    }
});
Check.check("the worker stops within 1 second of requestStop()", true, () -> {
    Worker w = new Worker();
    Thread t = new Thread(w::work);
    t.setDaemon(true);
    t.start();
    try { Thread.sleep(150); w.requestStop(); t.join(1000); } catch (InterruptedException e) { }
    return !t.isAlive();
});
Check.check("isStopped() after requestStop() on one thread", true, () -> { Worker w = new Worker(); w.requestStop(); return w.isStopped(); });
~~~
~~~solution
class Worker {
    private boolean stop = false;

    synchronized void requestStop() {
        stop = true;
    }

    synchronized boolean isStopped() {
        return stop;
    }

    long work() {
        long n = 0;
        while (!isStopped()) n++;
        return n;
    }
}
~~~
```

## Step 2: Happens-before

Java decides what one thread must see of another's writes with a rule called **happens-before**. If action X happens-before action Y, then Y is guaranteed to see everything X (and everything before X in its thread) wrote. If there is no happens-before link, there is no promise at all: Y might see the new value, or an old one.

The links you need in this course:

- **Lock:** releasing a lock happens-before a later acquire of the **same** lock.
- **Start:** everything a thread did before `t.start()` happens-before everything `t` does.
- **Join:** everything thread `t` did happens-before `t.join()` returns in the thread that joined it.
- **volatile:** a write to a `volatile` field happens-before every later read of that field (next step).

(`Thread.sleep(ms)`, used in the quiz below, pauses the current thread for `ms` milliseconds. Like `join`, it can throw `InterruptedException`.)

That is why every earlier lesson was safe: the Threads unit only read a thread's answer **after** `join`, and fork-join's parent read each child's answer after `join`. The join is the link.

```quiz
`box` is a shared `int[1]`, starting at 0. A thread `t` runs `box[0] = 42;`. In which cases is main **guaranteed** to read 42? Select all.

- [x] Main calls `t.join()`, then reads `box[0]`.
- [ ] Main reads `box[0]` after `Thread.sleep(1000)`. :: Waiting a long time usually works, but sleeping creates no happens-before link, so nothing is promised.
- [x] `t` writes inside `synchronized (box) { ... }`, and main reads inside `synchronized (box) { ... }`, after `t` has left its block.
- [ ] `t` writes inside `synchronized (box)`, and main reads inside `synchronized (other)`, where `other` is a different object. :: Two different locks. The release-then-acquire link only joins the same lock.

> A guarantee needs a happens-before link: a `join`, or a release and later acquire of the same lock. Time alone is not a link. Sleeping often hides the bug, which is what makes visibility bugs nasty: they pass tests and then fail on another machine.
```

```quiz
Main sets `config[0] = 7;` and then calls `t.start()`. The new thread `t` reads `config[0]`. Is it guaranteed to see 7?

- [x] Yes: everything main did before `start()` happens-before everything `t` does.
- [ ] No: the two threads share no lock. :: A lock is one way to get a happens-before link, but `start()` is another.
- [ ] Only if `config` is `volatile`. :: Not needed here. The `start()` link already covers writes made before it.
- [ ] Only if `t` calls `join()` first. :: A thread cannot usefully join itself, and `join` is the link for the other direction (from `t` back to the joiner).

> `start()` is a happens-before link from the starting thread to the new one. So data you set up before starting a thread is safe to read in it. That is why handing a thread its input in a constructor or a captured variable works.
```

## Step 3: volatile fixes the flag, not the counter

A lock is a heavy tool for one flag. The lighter one is **`volatile`**: put it on a field, and every write to that field is seen by every later read of it.

```java
private volatile boolean stop = false;
```

Now the worker re-reads `stop` on each pass and sees the write. No lock needed.

But `volatile` gives **visibility only**. It does not make several steps into one:

```java
private volatile int hits = 0;
void hit() { hits++; }      // still read, add, write: updates can be lost
```

Each thread now sees the latest `hits` when it reads it, but two threads can still both read 7 and both write 8. `volatile` is right for a single field that one thread writes and others read, like a stop flag. It is wrong for anything that reads, then writes based on what it read.

```code
mode: class
title: A volatile stop flag
hint: Only one word is missing, on the field.
hint: Change the field to `private volatile boolean stop = false;`.
hint: Keep the methods as they are: with `volatile`, the plain read in `work()` sees the write from `requestStop()`.
Fix this `Worker` with `volatile` (not `synchronized`).

~~~starter
class Worker {
    private boolean stop = false;

    void requestStop() {
        stop = true;
    }

    long work() {
        long n = 0;
        while (!stop) n++;
        return n;
    }
}
~~~
~~~check
Check.check("the field stop is volatile", true, () -> {
    try { return java.lang.reflect.Modifier.isVolatile(Worker.class.getDeclaredField("stop").getModifiers()); }
    catch (NoSuchFieldException e) { return false; }
});
Check.check("the worker stops within 1 second of requestStop()", true, () -> {
    Worker w = new Worker();
    Thread t = new Thread(w::work);
    t.setDaemon(true);
    t.start();
    try { Thread.sleep(150); w.requestStop(); t.join(1000); } catch (InterruptedException e) { }
    return !t.isAlive();
});
~~~
~~~solution
class Worker {
    private volatile boolean stop = false;

    void requestStop() {
        stop = true;
    }

    long work() {
        long n = 0;
        while (!stop) n++;
        return n;
    }
}
~~~
```

```quiz
A field is declared `volatile int hits;` and many threads run `hits++`. Is that safe?

- [ ] Yes: `volatile` makes every operation on the field atomic. :: `volatile` affects what each read sees. `hits++` is still three steps, and two threads can do them at the same time.
- [x] No: every thread sees the latest value, but `hits++` is still read, add, write, so updates can be lost.
- [ ] Yes, as long as there are only two threads. :: Two threads are enough to lose an update, as in the first lesson of this unit.
- [ ] No: `volatile` cannot be used on an `int`. :: It can be used on any field.

> `volatile` fixes visibility, not atomicity. Each read gets the latest value, but between one thread's read and its write another thread can do the same, and one write is lost. For a counter you need `synchronized` or the next step's `AtomicInteger`.
```

## Step 4: AtomicInteger

For one shared counter, Java has a class that makes the whole read-add-write a single atomic step: `AtomicInteger` (in `java.util.concurrent.atomic`).

```java
import java.util.concurrent.atomic.AtomicInteger;

AtomicInteger hits = new AtomicInteger(0);
hits.incrementAndGet();    // adds 1 atomically and returns the new value
hits.addAndGet(5);         // adds 5 atomically
hits.get();                // reads the current value (always visible)
```

The key line is `incrementAndGet()`. No other thread can slip in between its read and its write, and every thread sees the result. No lock is needed.

How does it work without a lock? Roughly: it reads the value, computes the new one, and then asks the processor to "set it to the new value only if it still holds what I read". If another thread changed it in between, it tries again. This is called a **compare-and-set** loop.

`AtomicInteger` covers **one** value. If two fields must change together (like `a` and `b` in last lesson's `Pair`), two separate atomics are not enough: a reader can still look between the two updates. That needs a lock.

```code
mode: class
title: Count hits with AtomicInteger
hint: Replace the `int` field with `private final AtomicInteger hits = new AtomicInteger(0);`.
hint: `hit()` becomes one call: `hits.incrementAndGet();`. Delete the read, the yield and the write.
hint: `get()` returns `hits.get()`.
Many threads call `hit()` on one `HitCounter`. Make it correct with an `AtomicInteger`, without `synchronized`.

~~~starter
import java.util.concurrent.atomic.AtomicInteger;

class HitCounter {
    private int hits = 0;

    void hit() {
        int h = hits;
        Thread.yield();
        hits = h + 1;
    }

    int get() {
        return hits;
    }
}
~~~
~~~check
Check.check("HitCounter uses no synchronized methods", false, () -> {
    for (java.lang.reflect.Method m : HitCounter.class.getDeclaredMethods())
        if (java.lang.reflect.Modifier.isSynchronized(m.getModifiers())) return true;
    return false;
});
Check.repeat("4 threads x 1000 hit() gives 4000", 10, () -> {
    HitCounter c = new HitCounter();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 1000; k++) { c.hit(); Thread.yield(); } }); ts[i].start(); }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return c.get() == 4000;
}, "some hits were lost. Does hit() use incrementAndGet on an AtomicInteger?");
~~~
~~~solution
import java.util.concurrent.atomic.AtomicInteger;

class HitCounter {
    private final AtomicInteger hits = new AtomicInteger(0);

    void hit() {
        hits.incrementAndGet();
    }

    int get() {
        return hits.get();
    }
}
~~~
```

```quiz
Which tool fits each job best? Pick the matching list (flag, counter, two fields).

1. A `stop` flag that main sets once and a worker reads in a loop.
2. A shared count of visits that many threads add 1 to.
3. A `lo` and a `hi` that must always move together, so `hi - lo` never changes.

- [x] 1 `volatile`, 2 `AtomicInteger`, 3 `synchronized`
- [ ] 1 `AtomicInteger`, 2 `volatile`, 3 `synchronized` :: A `volatile` counter still loses updates: `++` is read, add, write.
- [ ] 1 `volatile`, 2 `AtomicInteger`, 3 two `AtomicInteger`s :: Each atomic is safe alone, but a reader can look between the update to `lo` and the update to `hi`.
- [ ] 1 `synchronized`, 2 `volatile`, 3 `volatile` :: `volatile` gives no atomicity, so the counter loses hits and the two fields can be seen half-moved.

> A flag needs only visibility: `volatile`. A single counter needs an atomic read-add-write: `AtomicInteger`. Two fields that must change together need one lock around both, which gives both atomicity and visibility: `synchronized`. (`synchronized` would also work for the first two; it is just heavier.)
```

## Step 5: Put it together: three bugs, three tools

Each class below has one bug. Decide whether it is a visibility bug, a single-value atomicity bug, or a two-field atomicity bug, and fix it with the tool that fits. Keep any `Thread.yield()` calls.

```code
mode: class
title: Bug 1: the download that will not cancel
hint: One thread writes `cancelled` and another only reads it in a loop. Nothing is read-then-written. Which kind of bug is that?
hint: It is a visibility bug. A single flag needs only visibility.
hint: Make the field `private volatile boolean cancelled = false;`.
A download thread runs `download()` until someone calls `cancel()`.

As in Step 1, a missing fix does not always hang, so the first check looks at the fix itself: it passes if `cancelled` is `volatile`, or if `download()` waits for the `Download`'s lock to read it.

~~~starter
class Download {
    private boolean cancelled = false;

    void cancel() {
        cancelled = true;
    }

    long download() {
        long chunks = 0;
        while (!cancelled) chunks++;
        return chunks;
    }
}
~~~
~~~check
class LockWatch {
    // Watches thread t until it is stuck waiting for lock's monitor ("waits") or has finished ("does not wait").
    static String watch(Thread t, Object lock) {
        java.lang.management.ThreadMXBean mx = java.lang.management.ManagementFactory.getThreadMXBean();
        long end = System.nanoTime() + 1_500_000_000L;
        while (System.nanoTime() < end) {
            if (t.getState() == Thread.State.TERMINATED) return "does not wait";
            java.lang.management.ThreadInfo i = mx.getThreadInfo(t.threadId());
            if (i != null && i.getThreadState() == Thread.State.BLOCKED && i.getLockInfo() != null
                    && i.getLockInfo().getIdentityHashCode() == System.identityHashCode(lock)) return "waits";
            Thread.onSpinWait();
        }
        return "still running after 1.5 seconds";
    }
}
Check.check("cancelled is volatile, or download() waits for the Download's lock", true, () -> {
    try {
        if (java.lang.reflect.Modifier.isVolatile(Download.class.getDeclaredField("cancelled").getModifiers())) return true;
    } catch (NoSuchFieldException e) { }
    Download d = new Download();
    Thread r = new Thread(() -> d.download());
    r.setDaemon(true);
    synchronized (d) {
        r.start();
        return LockWatch.watch(r, d).equals("waits");
    }
});
Check.check("download() stops within 1 second of cancel()", true, () -> {
    Download d = new Download();
    Thread t = new Thread(d::download);
    t.setDaemon(true);
    t.start();
    try { Thread.sleep(150); d.cancel(); t.join(1000); } catch (InterruptedException e) { }
    return !t.isAlive();
});
Check.check("cancel() before download(): download() returns 0 chunks", 0L, () -> { Download d = new Download(); d.cancel(); return d.download(); });
~~~
~~~solution
class Download {
    private volatile boolean cancelled = false;

    void cancel() {
        cancelled = true;
    }

    long download() {
        long chunks = 0;
        while (!cancelled) chunks++;
        return chunks;
    }
}
~~~
```

```code
mode: class
title: Bug 2: the lost likes
hint: `like()` reads `likes` and then writes a value based on what it read. With many threads, that is a lost-update bug on one value.
hint: One value, updated by many threads: use an `AtomicInteger` field.
hint: `like()` becomes `likes.incrementAndGet();` and `count()` returns `likes.get()`. Keep the import line.
Many threads call `like()` on one `Post`.

~~~starter
import java.util.concurrent.atomic.AtomicInteger;

class Post {
    private int likes = 0;

    void like() {
        int n = likes;
        Thread.yield();
        likes = n + 1;
    }

    int count() {
        return likes;
    }
}
~~~
~~~check
Check.repeat("4 threads x 1000 like() gives 4000", 10, () -> {
    Post p = new Post();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 1000; k++) { p.like(); Thread.yield(); } }); ts[i].start(); }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return p.count() == 4000;
}, "some likes were lost. Is like() a single atomic step?");
Check.check("one thread: like() 3 times", 3, () -> { Post p = new Post(); p.like(); p.like(); p.like(); return p.count(); });
~~~
~~~solution
import java.util.concurrent.atomic.AtomicInteger;

class Post {
    private final AtomicInteger likes = new AtomicInteger(0);

    void like() {
        likes.incrementAndGet();
    }

    int count() {
        return likes.get();
    }
}
~~~
```

```code
mode: class
title: Bug 3: the window that changes size
hint: `slide` changes two fields, and `width()` must never see one changed without the other. Is one atomic value enough?
hint: Two fields that must move together need one lock around both updates, and the same lock on the read.
hint: Make `slide` and `width` both `synchronized`.
A `Window` covers the numbers from `lo` to `hi`. One thread slides it forward over and over; other threads ask for its width, which must always be 10.

~~~starter
class Window {
    private int lo = 0;
    private int hi = 10;

    void slide() {
        lo = lo + 1;
        Thread.yield();
        hi = hi + 1;
    }

    int width() {
        return hi - lo;
    }
}
~~~
~~~check
Check.repeat("width() is always 10 while another thread slides", 5, () -> {
    Window w = new Window();
    Thread slider = new Thread(() -> { for (int k = 0; k < 2000; k++) w.slide(); });
    slider.start();
    boolean ok = true;
    for (int k = 0; k < 20000 && slider.isAlive(); k++) {
        if (w.width() != 10) ok = false;
        Thread.yield();
    }
    try { slider.join(); } catch (InterruptedException e) { return false; }
    return ok && w.width() == 10;
}, "width() saw the window half-way through a slide. Do slide and width share one lock?");
Check.repeat("2 threads x 500 slides at once, then width() is 10", 5, () -> {
    Window w = new Window();
    Thread s1 = new Thread(() -> { for (int k = 0; k < 500; k++) w.slide(); });
    Thread s2 = new Thread(() -> { for (int k = 0; k < 500; k++) w.slide(); });
    s1.start(); s2.start();
    try { s1.join(); s2.join(); } catch (InterruptedException e) { return false; }
    return w.width() == 10;
}, "two slides at once broke the window. Is slide synchronized?");
~~~
~~~solution
class Window {
    private int lo = 0;
    private int hi = 10;

    synchronized void slide() {
        lo = lo + 1;
        Thread.yield();
        hi = hi + 1;
    }

    synchronized int width() {
        return hi - lo;
    }
}
~~~
```

## Recap

- **Atomicity:** a group of steps that other threads must see as one (all or nothing). `n++` and check-then-act are not atomic.
- **Visibility:** whether one thread sees another thread's write at all. Without a happens-before link, it may never see it (the stop flag that never stops).
- **Happens-before** links: lock release, then a later acquire of the same lock; everything before `start()`; everything a thread did, before `join()` returns; a `volatile` write, before later reads.
- `volatile` gives visibility only. Good for a flag; not for `++`.
- `AtomicInteger.incrementAndGet()` makes one value's read-add-write atomic, without a lock. Two values that must change together need `synchronized`, which gives both atomicity and visibility.
