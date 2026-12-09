# Lecture and textbook questions: Part 5

Part 5 is on the final exam only. Its topic list is our reading of the syllabus: PR4 already covers streams, threads and fork-join, so Part 5 is the rest of Module 4 (shared memory, locks, thread-safety arguments and networking).

No PrairieLearn practice set covers Part 5, so this page uses the course's own material: the Lecture 18 (Network Programming) and Lecture 20 (Shared Memory) slides, and the practice exercises at the end of two textbook chapters, *Systems Model and Network Protocols* (11.9) and *Thread Safety, Integration, and Reliability* (13.11). Some questions are asked on a slide or in the book; the rest are written on what a slide says. Each is labelled with the slide or exercise it comes from, and the source's own words are in quotes. Where the source asks an open question ("What's wrong?", "Why not?"), it is written here as a quiz with reasons, or as code you write and run. Nothing is taught here: it is drill. Do the sections in any order.

## Lecture 20: the bank account

Most of Lecture 20's questions use this class. `withdraw` reads the balance, checks it, and writes the new balance: three separate steps, and another thread can run between any two of them.

~~~java
class BankAccount {
    private int balance = 0;
    int getBalance()       { return balance; }
    void setBalance(int x) { balance = x; }
    void withdraw(int amount) {
        int b = getBalance();
        if (amount > b)
            throw new WithdrawTooLargeException();
        setBalance(b - amount);
    }
    // other operations like deposit, etc.
}
~~~

```quiz
From Lecture 20, slide 6: "What happens when you have multiple threads execute this code?" The balance is 150, and two threads both call `withdraw(100)` on the same account. Select every result that can happen, written as (final balance, money paid out).

- [x] (50, 100): one withdrawal succeeds and the other is refused.
- [x] (50, 200): both succeed, but the balance drops only once.
- [ ] (-50, 200): the balance goes negative. :: Each thread writes `b - amount` using its own read. The reads are 150 or 50, and a thread that read 50 is refused, so the only value ever written is 50.
- [ ] (150, 0): both are refused. :: Whichever thread reads first reads 150, which is enough, so at least one succeeds.

> If one thread's write comes before the other's read, the second reads 50 and is refused: (50, 100), the correct result. If both read 150 before either writes, both pass the check and both write 50: the "lost withdraw", (50, 200). The bank paid 200 but recorded 100.
```

```quiz
From Lecture 20, slide 9: "It is tempting and almost always wrong to fix a bad interleaving by rearranging or repeating operations." Someone changes `withdraw` to re-read the balance just before setting it: `if (amount > getBalance()) throw ...; setBalance(getBalance() - amount);`. The balance is 150, and two threads call `withdraw(100)`. Why is this worse than before?

- [x] Both threads can pass the check while the balance is 150, and then each subtracts 100 from the fresh balance, leaving -50.
- [ ] It is not worse: re-reading always gets the latest balance, so no update is lost. :: The re-read happens after the check. By then the check's answer may be out of date.
- [ ] The second `getBalance()` call deadlocks. :: There is no lock here at all, so nothing can wait forever.
- [ ] It is fully fixed, because the check and the set are now one line apart. :: A smaller gap is still a gap. Another thread can run between any two steps.

> The re-read narrows the gap but does not close it. Two threads can still both pass the check, and now each subtracts from the current balance: 150, then 50, then -50. The account goes negative, which the check was meant to prevent. Only mutual exclusion closes the gap.
```

The lecture's next "fix" is a home-made busy flag:

```java
class BankAccount {
    private int balance = 0;
    private boolean busy = false;
    void withdraw(int amount) {
        while (busy) { /* "spin-wait" */ }
        busy = true;
        int b = getBalance();
        if (amount > b)
            throw new WithdrawTooLargeException();
        setBalance(b - amount);
        busy = false;
    }
    // deposit would spin on same boolean
}
```

```quiz
From Lecture 20, slide 11: "Never, ever implement your own mutual-exclusion protocol! Why not?" Two threads call this `withdraw` on the same account while `busy` is `false`. What can go wrong?

- [x] Both threads can see `busy == false` and leave the loop before either sets `busy = true`, so both are inside at once.
- [ ] Nothing: the `while` loop makes the second thread wait. :: It waits only if it sees `busy == true`. Between one thread's check and its `busy = true`, the other thread can check too.
- [ ] The first thread waits for itself forever. :: The first thread sees `false` and goes in. Nothing makes it wait for itself.
- [ ] `busy = true` throws an exception when two threads run it. :: Writing a field never throws. Two threads can both write `true` without any error.

> The flag has the same problem as the balance: checking it and setting it are two separate steps, and another thread can run in between. The race just moved from the balance to the flag. Fixing it needs a check-and-take that happens in one step, which plain Java code cannot do. The language has to provide it.
```

```quiz
From Lecture 20, slide 12: "volatile busy would not help: the gap between the check and busy = true is still there." A `volatile` field makes every write to it visible to every later read by another thread. Why does declaring `private volatile boolean busy` still not fix the busy-flag `withdraw`?

- [x] Both threads can still read `busy == false` before either writes `true`; `volatile` makes the write visible sooner, but the check and the set are still two separate steps.
- [ ] It does fix it: with `volatile`, the second thread always sees `busy == true`. :: It sees `true` only if the first thread's write happened before its read. Two reads can both come first.
- [ ] `volatile` cannot be used on a `boolean`. :: It can; `volatile boolean` is the usual stop flag.
- [ ] It makes the problem worse, because `volatile` reads are slower. :: Speed is not the issue. The race is exactly as before.

> `volatile` gives **visibility** (a write is seen by later reads), not **atomicity** (several steps seen as one). The flag needs "check it is free and take it" as one indivisible step, which is what a lock's `acquire` provides.
```

## Lecture 20: locks

Lecture 20, slide 13 defines a **lock** as an ADT with three operations: **new** (make a lock, initially not held), **acquire** (block while the lock is held; once it is not held, make it held, "all at once!") and **release** (make it not held; if threads are blocked on it, exactly one of them acquires it). Java's built-in form, from slide 19, is `synchronized (obj) { ... }`: it acquires `obj`'s lock at the `{` and releases it at the matching `}`, even when a `return` or a throw leaves the block.

```quiz
From Lecture 20, slide 13 ("[all at once!]"). Why does `acquire` fix the problem that the `busy` flag had?

- [ ] It runs faster than a `while` loop. :: Speed is not the issue. The flag failed because two threads could both see "free".
- [x] Its check ("is it free?") and take ("now it's mine") happen as one step, so two threads can never both get it.
- [ ] It makes the other thread stop for good. :: The other thread only waits. When the lock is released, it gets its turn.
- [ ] It stops the operating system from pausing the thread. :: The thread can still be paused inside the critical section. The point is that no other thread can enter while it holds the lock.

> The busy flag's check and set were separate, and a thread could slip in between them. A lock's acquire checks and takes in one indivisible step. That is the one thing you cannot build from ordinary reads and writes, which is why the language gives it to you.
```

```quiz
From Lecture 20, slide 14: "Example pseudocode: What's wrong?" Here the lock is acquired and released by hand.

~~~java
void withdraw(int amount) {
    lk.acquire();   // may block
    int b = getBalance();
    if (amount > b)
        throw new WithdrawTooLargeException();
    setBalance(b - amount);
    lk.release();
}
~~~

- [ ] Nothing: it is a correct critical section. :: Follow the path where `amount > b`. Which line is skipped?
- [x] If the withdrawal is too large, the exception leaves the method before `lk.release()`, so the lock stays held and every later caller waits forever.
- [ ] `getBalance` must be called before `acquire`. :: Then the read would be outside the critical section, and two threads could read the same old balance again.
- [ ] A thread cannot throw while it holds a lock. :: It can, and that is exactly the problem here.

> The throw jumps out of `withdraw` and skips `lk.release()`. The lock is never released, so every other thread that calls `withdraw` blocks forever. Java's `synchronized` block avoids this: the lock is released at the `}` however the block is left.
```

Java has a real lock with acquire and release by hand: `ReentrantLock` (in `java.util.concurrent.locks`). `lk.lock()` is acquire: it waits until no other thread holds `lk`, then takes it. `lk.unlock()` is release. Nothing releases it for you: if a method leaves between the two calls, the lock stays held.

```code
mode: class
title: The lock that is never released
hint: Follow a `withdraw` that is too large: the `throw` leaves the method before `lk.unlock()`, so the lock stays held forever.
hint: A `synchronized` block releases its lock at the `}` however the block is left, including by a throw. Use it instead of `lock()` and `unlock()`.
hint: Make `withdraw` a `synchronized` method (and `getBalance` and `deposit` too), and delete `lk` and its two calls.
From Lecture 20, slide 14 ("Example pseudocode: What's wrong?"), written in real Java. After one too-large withdrawal, every later call on the account hangs. Fix it so the lock is always released.

~~~starter
import java.util.concurrent.locks.*;

class BankAccount {
    private int balance = 0;
    private final ReentrantLock lk = new ReentrantLock();

    void deposit(int x) {
        lk.lock();
        balance = balance + x;
        lk.unlock();
    }

    void withdraw(int amount) {
        lk.lock();
        int b = balance;
        if (amount > b)
            throw new IllegalArgumentException("withdraw too large");
        balance = b - amount;
        lk.unlock();
    }

    int getBalance() {
        lk.lock();
        int b = balance;
        lk.unlock();
        return b;
    }
}
~~~
~~~check
Check.check("after a too-large withdrawal on one thread, withdraw(10) on another thread finishes", true, () -> {
    BankAccount acct = new BankAccount();
    acct.deposit(50);
    Thread t1 = new Thread(() -> { try { acct.withdraw(500); } catch (IllegalArgumentException e) { } });
    t1.start();
    try { t1.join(); } catch (InterruptedException e) { }
    Thread t2 = new Thread(() -> acct.withdraw(10));
    t2.setDaemon(true);
    t2.start();
    try { t2.join(2000); } catch (InterruptedException e) { }
    return !t2.isAlive();
});
Check.check("deposit(50), withdraw(10), balance", 40, () -> { BankAccount acct = new BankAccount(); acct.deposit(50); acct.withdraw(10); return acct.getBalance(); });
Check.check("withdraw(100) with balance 0 throws IllegalArgumentException", true, () -> {
    try { new BankAccount().withdraw(100); return false; } catch (IllegalArgumentException e) { return true; }
});
~~~
~~~solution
class BankAccount {
    private int balance = 0;

    synchronized void deposit(int x) {
        balance = balance + x;
    }

    synchronized void withdraw(int amount) {
        int b = balance;
        if (amount > b)
            throw new IllegalArgumentException("withdraw too large");
        balance = b - amount;
    }

    synchronized int getBalance() {
        return balance;
    }
}
~~~
```

```quiz
From Lecture 20, slide 15: "But what about `getBalance` and `setBalance`?" Assume they are public, and `withdraw` holds the lock `lk` while it calls `setBalance`. Select every true statement.

- [x] If `setBalance` does not acquire `lk`, another thread calling `setBalance` directly can race with a `withdraw`.
- [x] If `setBalance` acquires `lk` and `lk` is not re-entrant, `withdraw` blocks forever when it calls `setBalance`.
- [ ] If `setBalance` acquires `lk`, the lock is released twice and becomes unsafe. :: With a re-entrant lock the count goes up on the inner acquire and down on the inner release; the lock stays held until `withdraw` releases it.
- [x] With a re-entrant lock, `setBalance` can acquire `lk` and both problems go away, which is what Java does.

> Without the lock, outside callers race. With a simple lock, `withdraw` waits for a lock it holds itself. A re-entrant lock remembers its holder and counts acquires, so the holder can take it again. Java's `synchronized` locks are re-entrant.
```

Slide 17 defines a **re-entrant lock** (also called a recursive lock). It remembers the thread that holds it (if any) and a count. When the lock goes from not held to held, the count is set to 0. If the current holder calls acquire, it does not block; the count goes up by 1. On release, if the count is more than 0 it goes down by 1; if the count is 0, the lock becomes not held.

```code
mode: class
title: A re-entrant lock's bookkeeping
hint: Right now a second `acquire` by the holder returns `false`, as a simple lock would. Slide 17 says the holder does not block: it adds 1 to `count` and returns `true`.
hint: In `acquire`: if `holder == null`, set `holder = thread`, `count = 0` and return `true`; else if `holder.equals(thread)`, do `count++` and return `true`; otherwise return `false`.
hint: In `release`: if `count > 0`, do `count--`; otherwise set `holder = null`.
From Lecture 20, slides 16 to 18, as code. `ReLock` records what a re-entrant lock remembers, without real threads: each thread is just a name. `acquire(thread)` returns `true` if that thread now holds the lock, or `false` if it would have to wait because another thread holds it (then nothing changes). `release(thread)` is only called by the holder. `holder()` is the name of the holding thread, or `null` if the lock is not held. Follow slide 17's rules.

For example, after `acquire("A")`, `acquire("A")` and `release("A")`, A still holds the lock; one more `release("A")` frees it.

~~~starter
class ReLock {
    private String holder = null;
    private int count = 0;

    boolean acquire(String thread) {
        if (holder == null) {
            holder = thread;
            return true;
        }
        return false;
    }

    void release(String thread) {
        holder = null;
    }

    String holder() {
        return holder;
    }
}
~~~
~~~check
Check.check("acquire(A), then holder()", "A", () -> { ReLock l = new ReLock(); l.acquire("A"); return l.holder(); });
Check.check("acquire(A), then acquire(B)", false, () -> { ReLock l = new ReLock(); l.acquire("A"); return l.acquire("B"); });
Check.check("acquire(A), then acquire(A) again", true, () -> { ReLock l = new ReLock(); l.acquire("A"); return l.acquire("A"); });
Check.check("acquire(A) twice, release(A) once, then holder()", "A", () -> { ReLock l = new ReLock(); l.acquire("A"); l.acquire("A"); l.release("A"); return l.holder(); });
Check.check("acquire(A) twice, release(A) twice, then holder()", null, () -> { ReLock l = new ReLock(); l.acquire("A"); l.acquire("A"); l.release("A"); l.release("A"); return l.holder(); });
Check.check("acquire(A) 3 times, release(A) 3 times, then acquire(B)", true, () -> {
    ReLock l = new ReLock();
    for (int i = 0; i < 3; i++) l.acquire("A");
    for (int i = 0; i < 3; i++) l.release("A");
    return l.acquire("B");
});
Check.check("acquire(A), release(A), acquire(B), acquire(B), release(B), then holder()", "B", () -> {
    ReLock l = new ReLock();
    l.acquire("A"); l.release("A");
    l.acquire("B"); l.acquire("B"); l.release("B");
    return l.holder();
});
~~~
~~~solution
class ReLock {
    private String holder = null;
    private int count = 0;

    boolean acquire(String thread) {
        if (holder == null) {
            holder = thread;
            count = 0;
            return true;
        }
        if (holder.equals(thread)) {
            count++;
            return true;
        }
        return false;
    }

    void release(String thread) {
        if (count > 0) {
            count--;
        } else {
            holder = null;
        }
    }

    String holder() {
        return holder;
    }
}
~~~
```

## Lecture 20: synchronized in Java

Slide 19: Java's `synchronized (expression) { statements }` evaluates the expression to an object ("every object (but not primitive types) 'is a lock' in Java"), acquires that object's lock ("if you get past the {, you have the lock"), and releases it at the matching `}`, "even if control leaves due to throw, return, etc." Java's locks are re-entrant. The lecture then shows three versions of the account:

```java
// Version #1: a private lock object
private Object lk = new Object();
int getBalance() { synchronized (lk) { return balance; } }
void withdraw(int amount) { synchronized (lk) { ... } }

// Version #2: lock this
int getBalance() { synchronized (this) { return balance; } }
void withdraw(int amount) { synchronized (this) { ... } }

// Version #3 (final version): synchronized methods
synchronized int getBalance() { return balance; }
synchronized void withdraw(int amount) { ... }
```

```quiz
From Lecture 20, slide 21: "As written, the lock is private. Might seem like a good idea. But also prevents code in other classes from writing operations that synchronize with the account operations. More idiomatic is to synchronize on `this`." A teller wants to empty account `a` as one step that no other thread can get between. With which versions of the account does this block do that?

~~~java
synchronized (a) {
    int all = a.getBalance();
    a.withdraw(all);
}
~~~

- [x] Versions #2 and #3 only: their methods lock the account itself, the same lock this block holds, so no deposit or withdraw can run between the two calls. Version #1's methods lock the private `lk`, so this block excludes none of them.
- [ ] All three versions: every method is synchronized. :: Version #1 locks `lk`, a different object from the account `a`. Two blocks exclude each other only if they lock the same object.
- [ ] None: with versions #2 and #3 the block deadlocks, because `withdraw` tries to take a lock the thread already holds. :: Java's locks are re-entrant: the thread holding `a`'s lock can enter `a`'s synchronized methods.
- [ ] None: `a` is a bank account, not a lock object, so it does not compile. :: Every object can be used as a lock in Java.

> Locking `this` lets clients join in: they can lock the account to make several calls one atomic step. A private lock object hides the lock, which stops outside code from interfering, but also from cooperating. Both are correct if used consistently; the lecture calls `this` the idiomatic choice.
```

```quiz
From Lecture 20, slide 23: "Version #2 is slightly poor style because..." Version #2 wraps every method body in `synchronized (this) { ... }`. Finish the sentence.

- [x] ...there is a shorter way to say the same thing: put `synchronized` on the method.
- [ ] ...it locks a different object from version #3. :: Version #3's synchronized methods lock `this` too. They mean exactly the same thing.
- [ ] ...`this` can never be used as a lock. :: Every object can be a lock, including `this`. Version #2 is correct.
- [ ] ...it does not release the lock on an exception. :: A `synchronized` block always releases at its `}`, on a throw too.

> A `synchronized` method is shorthand for wrapping the whole body in `synchronized (this)`. Version #2 and version #3 behave identically; #3 is just shorter, so it is the idiomatic one.
```

## Lecture 20: why share memory, and the class activity

```quiz
From Lecture 20, slide 3: "Requires coordination, particularly synchronization to avoid incorrect simultaneous access: make somebody block. `join` is not what we want." Why is `join` not the right way to coordinate two threads that both use one bank account?

- [x] `join` waits until the other thread is completely done executing; here a thread should only wait until the other is done using the account.
- [ ] `join` does not compile when two threads share an object. :: `join` is an ordinary method call; it compiles anywhere.
- [ ] `join` makes the two threads run at the same time. :: It does the opposite: the caller stops until the other thread has finished.
- [ ] `join` can only be called from the main thread. :: Any thread can join any other thread.

> Fork-join programs share safely by never touching the same memory until the `join`. Threads that do independent, long-running jobs on shared resources need to wait only for a short critical section, not for the whole other thread. That is what locks give.
```

```quiz
From Lecture 20, slide 5: "Why threads? Unlike parallelism, not about implementing algorithms faster." Which reasons does the lecture give for using threads anyway? Select all.

- [x] Responsiveness: respond to GUI events in one thread while another thread performs an expensive computation.
- [x] Processor utilization: if one thread "goes to disk" (waits for I/O), have something else to do.
- [x] Failure isolation: an exception in one task does not stop the others.
- [ ] Threads remove the need to think about shared data. :: The rest of the lecture is about exactly that need: threads that share memory must coordinate.

> Concurrency is about managing access to shared resources by several possibly simultaneous clients, not about speed. Threads help a program stay responsive, overlap waiting with work, and keep one failure from stopping everything, and in return they bring races to manage.
```

```quiz
From Lecture 20, slide 4. Each example has several threads sharing one thing. Which of the lecture's questions describe a real risk without synchronization? Select all.

- [x] Bank account operations: "What if 2 threads change the same account at the same time?" A withdrawal or deposit can be lost.
- [x] A shared cache of recent files (a hash table): "What if 2 threads insert the same file at the same time?" Both can load and insert it, and an unsynchronized hash table can be left broken inside.
- [x] A pipeline with a queue between threads: "What if enqueuer and dequeuer adjust a circular array queue at the same time?" Both change the queue's indexes and size, so an item can be lost or read twice.
- [ ] Two threads that each sum their own half of an array into their own field. :: Each thread touches only memory that is its own until the `join`. This is the fork-join pattern, and it needs no lock.

> Trouble needs shared memory that at least one thread changes. Bank accounts, caches and queues are all shared and changing, so every one needs coordination. Memory that each thread owns alone needs none.
```

Slides 25 and 26 (class activity): "Consider a simple hashtable class in Java, in which all the methods are synchronized to have a single, global lock (i.e., only one thread can read, add or remove objects from the hash table at any time). How will you rewrite it so that each bucket/entry in the hash table has its own lock, and hence multiple threads can add/remove to the hash table as long as they don't use the same bucket? HINT: Think fine-grained locks." The solution: a `Bucket` class with synchronized `get`, `put` and `remove`, and the table stores a bucket in each entry, with no global lock. "In practice use Java's ConcurrentHashMap." And the closing question: "What happens if the table resizes?"

```quiz
From Lecture 20, slides 25 and 26. A hash table has one lock per bucket. Which pairs of operations can safely run at the same time? Select all.

- [x] `put("a", 1)` and `put("z", 2)`, where `"a"` and `"z"` are in different buckets.
- [ ] `put("a", 1)` and `get("a")`. :: The same key is always in the same bucket, so these two lock the same object and take turns. That is what keeps the `get` from seeing a half-done `put`.
- [ ] `put("a", 1)` and a resize of the whole table. :: A resize moves entries between buckets and replaces the array. A single bucket's lock cannot protect that.
- [x] `get("a")` and `get("z")`, where they are in different buckets.

> Different buckets have different locks, so operations on them never wait for each other. The same key means the same bucket and the same lock, so they take turns. A resize changes every bucket at once and needs something bigger than one bucket's lock.
```

```code
mode: class
title: Move the lock into the bucket
hint: Right now `Table.get` and `Table.put` are synchronized, so they lock the whole table. Take `synchronized` off both of them.
hint: Put `synchronized` on `Bucket.get` and `Bucket.put` instead. Each `Bucket` is its own object, so each has its own lock.
hint: `Table` keeps choosing the bucket with `bucketFor(k)` and calling its method. The checks hold one bucket's lock themselves to see who waits.
From Lecture 20, slides 25 and 26, as code. Change `Table` so each bucket has its own lock instead of one lock for the whole table. Key `k` goes in bucket `k % 4` (for keys 0 and up).

~~~starter
import java.util.*;

class Bucket {
    private final Map<Integer, Integer> map = new HashMap<>();
    Integer get(int k) { return map.get(k); }
    void put(int k, int v) { map.put(k, v); }
}

class Table {
    private final Bucket[] buckets = new Bucket[4];

    Table() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = new Bucket();
    }

    Bucket bucketFor(int k) {
        return buckets[k % buckets.length];
    }

    synchronized Integer get(int k) { return bucketFor(k).get(k); }
    synchronized void put(int k, int v) { bucketFor(k).put(k, v); }
}
~~~
~~~check
import java.util.*;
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
Check.check("put(1, 10) while another thread holds bucket 1's lock", "waits", () -> {
    Table t = new Table();
    Thread w = new Thread(() -> t.put(1, 10));
    w.setDaemon(true);
    synchronized (t.bucketFor(1)) {
        w.start();
        return LockWatch.watch(w, t.bucketFor(1));
    }
});
Check.check("put(2, 10) while another thread holds the whole table's lock", "does not wait", () -> {
    Table t = new Table();
    Thread w = new Thread(() -> t.put(2, 10));
    w.setDaemon(true);
    synchronized (t) {
        w.start();
        return LockWatch.watch(w, t);
    }
});
Check.check("put(5, 50), put(9, 90), get(5), get(9), get(1)", Arrays.asList(50, 90, null), () -> {
    Table t = new Table();
    t.put(5, 50); t.put(9, 90);
    return Arrays.asList(t.get(5), t.get(9), t.get(1));
});
Check.repeat("4 threads each put 500 keys at once: all 2000 are there", 5, () -> {
    Table t = new Table();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { int me = i; ts[i] = new Thread(() -> { for (int j = 0; j < 500; j++) t.put(me * 10000 + j, j); }); ts[i].start(); }
    for (Thread th : ts) try { th.join(); } catch (InterruptedException e) { return false; }
    for (int i = 0; i < 4; i++) for (int j = 0; j < 500; j++) if (!Integer.valueOf(j).equals(t.get(i * 10000 + j))) return false;
    return true;
}, "a key went missing. Are Bucket.get and Bucket.put synchronized?");
~~~
~~~solution
import java.util.*;

class Bucket {
    private final Map<Integer, Integer> map = new HashMap<>();
    synchronized Integer get(int k) { return map.get(k); }
    synchronized void put(int k, int v) { map.put(k, v); }
}

class Table {
    private final Bucket[] buckets = new Bucket[4];

    Table() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = new Bucket();
    }

    Bucket bucketFor(int k) {
        return buckets[k % buckets.length];
    }

    Integer get(int k) { return bucketFor(k).get(k); }
    void put(int k, int v) { bucketFor(k).put(k, v); }
}
~~~
```

## Lecture 18: servers and threads

```quiz
From Lecture 18, slides 5 to 7. A web server handles requests one at a time. `checkForRequest()` takes no time, and `handleRequest(rq)` takes 50 ms on average. What is the maximum number of requests per second it can serve? Type a number.

= 20
hint: How many 50 ms fit in 1000 ms?

> One request takes 50 ms, so 1000 / 50 = 20 fit in a second. Because the server is blocking, a second request arriving at 25 ms waits until 50 ms.
```

```quiz
From Lecture 18, slides 13 and 17. Serving all 100 requests of one client takes about 5 seconds. Two clients arrive at the same moment. How long until the second client is completely served on the blocking server, and on the one-thread-per-client server? Type them as `blocking, threaded`.

= 10, 5
= 10,5
hint: On the blocking server, the second client waits for the first one and then needs its own 5 seconds.
hint: With one thread per client, both are served at the same time.

> Blocking: B waits 5 s for A, then takes 5 s, so 10 s. Threaded: the two waits overlap and both finish at about 5 s.
```

Slide 11 shows the core of `FibonacciServer`: listen with `new ServerSocket(4949)`; `accept()` waits for a client and returns a new `Socket` for it; wrap its streams; then "read a line, reply with a line, flush(). readLine() returns null when the client hangs up." Then it closes the socket and goes back to `accept()`.

```code
title: The Fibonacci server's loop
hint: The starter answers one request and stops. A server keeps reading until `readLine()` returns `null`, which means the client hung up.
hint: `for (String line = in.readLine(); line != null; line = in.readLine()) { ... }`, and inside it `out.print(fibonacci(Integer.parseInt(line)) + "\n");`.
hint: Text stays in the writer's buffer until `out.flush()`. Call it after every reply, inside the loop, so the client gets each answer before it sends the next request.
From Lecture 18, slide 11, as code. Write `static void serve(BufferedReader in, PrintWriter out)`: read numbers, one per line, until the client hangs up, and answer each with `fibonacci(n)` on its own line, flushed right away. `fibonacci` is given.

~~~starter
import java.io.*;

static long fibonacci(int n) {
    long a = 0, b = 1;
    for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }
    return a;
}

static void serve(BufferedReader in, PrintWriter out) throws IOException {
    String line = in.readLine();
    out.print(fibonacci(Integer.parseInt(line)) + "\n");
}
~~~
~~~check
import java.io.*;
import java.util.*;
class Run {
    // Runs serve on the given input; returns the lines that reached the bytes (only flushed text gets there).
    static List<String> of(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            serve(new BufferedReader(new StringReader(input)), new PrintWriter(new OutputStreamWriter(bytes)));
        } catch (IOException e) { return List.of("IOException"); }
        return bytes.toString().lines().toList();
    }
}
Check.check("requests 1, 2, 10, then hang up: replies", List.of("1", "1", "55"), () -> Run.of("1\n2\n10\n"));
Check.check("request 50: reply", List.of("12586269025"), () -> Run.of("50\n"));
Check.check("client hangs up at once: replies", List.of(), () -> Run.of(""));
class Paced extends Reader {
    // Hands serve one line per read, and notes which replies had arrived before each line.
    final String[] lines; final ByteArrayOutputStream sent; final List<String> before = new ArrayList<>(); int next = 0;
    Paced(String[] lines, ByteArrayOutputStream sent) { this.lines = lines; this.sent = sent; }
    public int read(char[] buf, int off, int len) {
        if (next == lines.length) return -1;
        before.add(sent.toString().lines().toList().toString());
        String s = lines[next++] + "\n";
        s.getChars(0, s.length(), buf, off);
        return s.length();
    }
    public void close() { }
}
Check.check("replies the client had when it sent its third request (1, 2, 10)", "[1, 1]", () -> {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    Paced client = new Paced(new String[]{"1", "2", "10"}, bytes);
    try { serve(new BufferedReader(client), new PrintWriter(new OutputStreamWriter(bytes))); } catch (IOException e) { return "IOException"; }
    return client.before.size() < 3 ? "serve stopped early" : client.before.get(2);
});
~~~
~~~solution
import java.io.*;

static long fibonacci(int n) {
    long a = 0, b = 1;
    for (int i = 0; i < n; i++) { long t = a + b; a = b; b = t; }
    return a;
}

static void serve(BufferedReader in, PrintWriter out) throws IOException {
    for (String line = in.readLine(); line != null; line = in.readLine()) {
        out.print(fibonacci(Integer.parseInt(line)) + "\n");
        out.flush();
    }
}
~~~
```

```quiz
From Lecture 18, slides 20 to 22 (processes and threads). `FibonacciClient` and `FibonacciServerMulti` run as two programs, and the server has one thread per client. Select every true statement.

- [x] The client and the server are two processes; each has its own memory, and they cooperate only by sending messages through sockets.
- [x] Two client-handler threads in the server can both reach the same server object, for example a shared counter field.
- [x] Each handler thread has its own local variables, such as its own `socket`, `in` and `out`.
- [ ] A handler thread can read a variable in the client's memory directly, because they are connected. :: A socket carries bytes between processes. Neither process can see the other's memory.

> A process is a running program with its own memory, given by the operating system. A thread is one line of work inside a process, and the threads of one process share its memory (objects and fields), while local variables belong to one thread. So shared server objects need locks; messages between processes do not.
```

```quiz
From Lecture 18, slide 26. Java lets you make a thread by extending `Thread` or by implementing `Runnable`. Which is preferred, and why?

- [ ] Extending `Thread`, because then the class can still extend another class as well. :: It is the other way round. A Java class extends only one class, so `extends Thread` uses up that one choice.
- [x] Implementing `Runnable`, because then the class can still extend another class as well.
- [ ] Implementing `Runnable`, because a `Runnable` does not need `start()`. :: You still put the `Runnable` in a `Thread` and call `start()` on that. Calling `run()` yourself makes no new thread.
- [ ] Either one: Java treats the two the same, so neither is preferred. :: Both make threads, but they are not the same for your class: one uses up its only superclass.

> A Java class can extend only one class (single inheritance), but it can implement many interfaces. A class that implements `Runnable` keeps its one superclass free. Either way, you call `start()`, never `run()`.
```

```code
title: From extends Thread to Runnable
hint: Change `extends Thread` to `implements Runnable`. The `run()` method stays as it is.
hint: A `Greeter` is no longer a thread, so `g.start()` will not compile. Make a thread that holds it: `Thread t = new Thread(g);`.
hint: Call `t.start()` (not `run()`), then return `t`.
From Lecture 18, slide 26, as code. Change `Greeter` so it implements `Runnable` instead of extending `Thread`. Then fix `startGreeter` so the greeting still happens on a new thread. `startGreeter` returns that thread without waiting for it.

~~~starter
import java.util.*;

static class Greeter extends Thread {
    private final List<String> out;
    private final String name;

    Greeter(List<String> out, String name) {
        this.out = out;
        this.name = name;
    }

    public void run() {
        out.add("hello " + name);
    }
}

static Thread startGreeter(List<String> out, String name) {
    Greeter g = new Greeter(out, name);
    g.start();
    return g;
}
~~~
~~~check
import java.util.*;
Check.check("Greeter is a Runnable and not a Thread", true, () -> Runnable.class.isAssignableFrom(Greeter.class) && !Thread.class.isAssignableFrom(Greeter.class));
Thread[] adder = new Thread[1];
List<String> out = new ArrayList<String>() {
    public synchronized boolean add(String s) { adder[0] = Thread.currentThread(); return super.add(s); }
};
Thread[] got = new Thread[1];
Check.check("out once the returned thread is done", List.of("hello sam"), () -> {
    got[0] = startGreeter(out, "sam");
    if (got[0] != null) try { got[0].join(1000); } catch (InterruptedException e) { }
    synchronized (out) { return new ArrayList<>(out); }
});
Check.check("the greeting ran on the returned thread, not the caller", true, () -> got[0] != null && adder[0] == got[0] && got[0] != Thread.currentThread());
~~~
~~~solution
import java.util.*;

static class Greeter implements Runnable {
    private final List<String> out;
    private final String name;

    Greeter(List<String> out, String name) {
        this.out = out;
        this.name = name;
    }

    public void run() {
        out.add("hello " + name);
    }
}

static Thread startGreeter(List<String> out, String name) {
    Thread t = new Thread(new Greeter(out, name));
    t.start();
    return t;
}
~~~
```

## Textbook: Thread Safety, Integration, and Reliability (13.11)

From *Thread Safety, Integration, and Reliability* 13.11, "Practice by Constructing Interleavings": "For each exercise, write one interleaving that violates the intended property, then propose a coordination policy."

```code
title: A schedule that gives 1
hint: Each thread does read, add, write. For the result to be 1, both threads must read 0, before either writes.
hint: Put both reads (one `A`, one `B`) before either thread's third letter.
hint: Start the schedule with `AB`, so both threads read 0. After that, any order of the remaining two `A`s and two `B`s works.
From the textbook, Thread Safety, Integration, and Reliability 13.11, exercise 1: "Two threads execute `counter = counter + 1` on a shared `int`. Break the expression into reads, arithmetic, and writes and produce a final value of one."

`replay(schedule)` is given. It replays a schedule of `A`s and `B`s, where each letter is the next step of that thread, and each thread's `counter = counter + 1` is three steps: read the counter into its own temporary, add 1 to the temporary, write the temporary back. It returns the counter at the end, which starts at 0. Write `static String badSchedule()` that returns a schedule (three `A`s and three `B`s) whose replay ends with the counter at 1.

~~~starter
static int replay(String schedule) {
    int n = 0;
    int[] tmp = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] == 0) tmp[t] = n;
        else if (next[t] == 1) tmp[t] = tmp[t] + 1;
        else n = tmp[t];
        next[t]++;
    }
    return n;
}

static String badSchedule() {
    return "AAABBB";
}
~~~
~~~check
Check.check("badSchedule() has three A's and three B's", true, () -> {
    String s = badSchedule();
    return s != null && s.length() == 6 && s.chars().filter(ch -> ch == 'A').count() == 3 && s.chars().filter(ch -> ch == 'B').count() == 3;
});
Check.check("replay(badSchedule())", 1, () -> replay(badSchedule()));
~~~
~~~solution
static int replay(String schedule) {
    int n = 0;
    int[] tmp = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] == 0) tmp[t] = n;
        else if (next[t] == 1) tmp[t] = tmp[t] + 1;
        else n = tmp[t];
        next[t]++;
    }
    return n;
}

static String badSchedule() {
    return "ABABAB";
}
~~~
```

```quiz
From the textbook, Thread Safety, Integration, and Reliability 13.11, exercise 2: "A board stores `version` and `predictions` in separate volatile fields. Show how a reader can observe values from different updates, then redesign the state." An update writes `version = 2;` then `predictions = newList;`. Which interleaving shows the problem, and what is a good redesign?

- [x] The reader reads `version` (2) just after the first write, then reads `predictions` before the second write (the old list). Redesign: put both in one immutable object and publish it through a single volatile field, or guard both with one lock.
- [ ] No interleaving breaks it, because both fields are volatile. :: `volatile` makes each write visible, but the two writes are separate steps and a reader can look between them.
- [ ] The reader sees half of `newList`'s reference. :: Writing a reference is a single step. The problem is two fields from two different updates.
- [ ] Redesign: make each field an `AtomicReference`. :: Two atomics are still two separate updates; a reader can still see one new and one old.

> Each volatile field is seen whole, but the pair is not. Values that must agree have to change in one step. The textbook's design keeps them together in one immutable snapshot, so swapping the single reference to it swaps both at once. One lock around the writes and the reads also works.
```

```quiz
From the textbook, Thread Safety, Integration, and Reliability 13.11, exercise 3: "A `ConcurrentHashMap` stores mutable lists of arrivals. Identify which accesses the map protects and which require another policy." The map is `ConcurrentHashMap<String, ArrayList<Integer>> arrivals`. Select every access that the map alone keeps safe.

- [x] `arrivals.get("49th")` from many threads at once.
- [x] `arrivals.computeIfAbsent("49th", k -> new ArrayList<>())`, so each stop gets exactly one list.
- [ ] `arrivals.get("49th").add(7)` from two threads at once. :: The map only guards its own entries. Once `get` returns the list, `add` is a plain `ArrayList` call that two threads can run at the same time.
- [ ] Looping over `arrivals.get("49th")` while another thread adds to that list. :: The list is not thread-safe; reading it while it changes can miss items or throw.

> A thread-safe container protects its own operations, not the objects stored inside it. The lists need their own policy: lock each list (`synchronized (list) { ... }` on every access), store immutable lists and replace them with `compute`, or use a thread-safe list type.
```

An `AtomicReference<T>` holds one reference that threads can read and replace atomically. `ref.updateAndGet(f)` works as a **compare-and-set loop**: it reads the current value `old`, computes `f(old)`, and stores the result only if no other thread changed the reference in the meantime. If another thread did, it reads the newer value and calls `f` again.

```quiz
From the textbook, Thread Safety, Integration, and Reliability 13.11, exercise 4: "An `AtomicReference.updateAndGet` function writes a log entry. Explain why one successful update can produce multiple entries under contention."

~~~java
board.updateAndGet(old -> {
    log.add("refreshing board");
    return refresh(old);
});
~~~

- [x] When another thread replaces the reference between the read and the compare-and-set, the update retries and runs the function again, so `log.add` runs once per attempt, not once per successful update.
- [ ] `updateAndGet` always calls its function twice: once to compute and once to check. :: Without contention it calls it once. Extra calls happen only when another thread got in first.
- [ ] The log is written twice because `AtomicReference` makes a copy of the function. :: The function is not copied. It is called again on a retry.
- [ ] It cannot happen: `updateAndGet` holds a lock while the function runs, so no retry is needed. :: There is no lock. The atomic part is only the final compare-and-set of the reference.

> The atomic reference protects only its stored reference; it cannot undo what the function did on an attempt that lost. So the update function should be **side-effect free**: compute the new value only, and do the logging (or charging, or sending) outside, after the update succeeds. When an action must happen exactly once, a lock may be the better tool.
```

```quiz
From the textbook, Thread Safety, Integration, and Reliability 13.11, exercise 5: "A router holds a lock while making an HTTP request. Identify effects on latency, cancellation, and deadlock risk." Select every true statement.

- [x] Every other thread that needs the router's lock waits for the whole network request, even for unrelated work.
- [x] If the request hangs, the lock stays held, so other threads cannot get on with their work until it times out.
- [x] If the code handling the response tries to take another lock that some waiting thread holds, the threads can end up waiting on each other in a cycle: a deadlock.
- [ ] Holding the lock makes the HTTP request itself faster. :: The lock does nothing for the network. It only makes others wait.

> Slow work under a lock spreads the slowness to every thread that needs the lock, and a stuck request blocks them all. The usual fix: copy what you need under the lock, release it, make the request, then take the lock again to store the result, if the invariant allows that split.
```

```quiz
From the textbook, Thread Safety, Integration, and Reliability 13.11, exercise 6: "Design a deterministic test for two concurrent snapshot updates. State why joining both threads creates the observation point for the final assertion." The test starts two threads that each call `incrementAndGet()` 1000 times on one shared `AtomicInteger`, so no update is ever lost. Then it joins both threads and asserts the counter is 2000. Why must the assertion come after both joins?

- [x] Everything a thread did happens-before `join` on it returns, so after both joins the test is guaranteed to see all their updates, and no more updates can come.
- [ ] `join` makes the two threads' updates atomic. :: The `AtomicInteger` already makes each update atomic. `join` only waits; it does not change how the updates happen.
- [ ] Without `join` the test does not compile. :: It compiles, but it may read the counter while the threads are still working.
- [ ] `join` resets the counter to a known value. :: `join` changes nothing; it waits for the thread to finish.

> Before the joins, the threads may still be running, so the counter can still be below 2000. After both joins, the threads are done, so no more updates can come, and the join's happens-before link guarantees the test sees every update. That fixed final value is what the assertion checks.
```

## Textbook: Systems Model and Network Protocols (11.9)

From *Systems Model and Network Protocols* 11.9, "Practice by Specifying Failures": "For each exercise, write the protocol rule before the Java control flow." The chapter's small prediction protocol: a request is `GET <stop-id>` and a line feed; a reply is `OK <minutes>` or `ERR <error-code>`, each ended by a line feed. The first version knows one error code, `UNKNOWN_STOP`.

```quiz
From the textbook, Systems Model and Network Protocols 11.9, exercise 1: "Extend the local protocol with `ERR UNKNOWN_STOP` and `ERR BUSY`. Decide which response becomes a domain error and which may be retried." Which is the right decision?

- [x] `ERR UNKNOWN_STOP` is a domain error: the stop does not exist, so asking again gives the same answer, and the client should report it. `ERR BUSY` says the server could not handle the request now, so the client may retry later (with a limit and a delay).
- [ ] Both may be retried, because every `ERR` reply is temporary. :: An unknown stop stays unknown. Retrying only wastes requests.
- [ ] `ERR BUSY` is the domain error and `ERR UNKNOWN_STOP` may be retried. :: The stop not existing is a fact about the domain. Being busy is about the server's state at this moment.
- [ ] Neither may be retried, because the server replied, so the request is finished. :: A reply that says "busy" means the work was not done, so trying again later is safe, and `GET` only reads anyway.

> A **domain error** is a valid answer that the thing asked about is wrong or missing; the protocol worked. A temporary error means "not now". Writing which is which into the protocol lets the client decide without guessing, and since `GET` only reads, retrying it after `ERR BUSY` cannot repeat any effect.
```

```code
title: A line-length limit
mode: class
hint: Two places need a test: each complete line inside the loop, and the leftover after the loop.
hint: In the loop, the line runs from `start` up to `nl`, so its length is `nl - start`. If that is more than `max`, `throw new IllegalStateException("line too long");`.
hint: After the loop, if `pending.length()` is more than `max`, throw the same exception. That text has no newline yet and is already too long, so waiting for more would only grow the buffer.
From the textbook, Systems Model and Network Protocols 11.9, exercise 2: "Set a maximum response line length of 128 bytes. Explain how the parser rejects a longer unterminated message without retaining an unbounded buffer." A server that keeps buffering text with no newline can run out of memory.

The starter is a working line buffer: `push` adds `chunk` to the waiting text and returns the complete lines. Add the limit. No line may be longer than `max` characters. If a complete line is longer than `max`, or the text still waiting for its newline is longer than `max`, throw an `IllegalStateException`. (The textbook counts 128 bytes. Here `max` is a parameter counted in characters, which is the same number for plain English text, and the checks use a small `max` of 5.)

For example, with `max` 5, `push("abc")` returns `[]`, and then `push("def")` throws (the waiting `abcdef` is 6 characters).

~~~starter
import java.util.*;

class BoundedBuffer {
    private final int max;
    private String pending = "";

    BoundedBuffer(int max) {
        this.max = max;
    }

    List<String> push(String chunk) {
        pending = pending + chunk;
        List<String> out = new ArrayList<>();
        int start = 0;
        for (int nl = pending.indexOf('\n', start); nl != -1; nl = pending.indexOf('\n', start)) {
            out.add(pending.substring(start, nl));
            start = nl + 1;
        }
        pending = pending.substring(start);
        return out;
    }
}
~~~
~~~check
import java.util.*;
BoundedBuffer b = new BoundedBuffer(5);
Check.check("push(\"ab\\ncd\") returns the complete line", List.of("ab"), () -> b.push("ab\ncd"));
Check.check("push(\"e\\n\") finishes cde", List.of("cde"), () -> b.push("e\n"));
Check.check("a line of exactly 5 characters is allowed", List.of("abcde"), () -> b.push("abcde\n"));
Check.check("waiting text of 6 characters with no newline throws", "threw", () -> {
    BoundedBuffer x = new BoundedBuffer(5);
    x.push("abc");
    try { x.push("def"); return "returned"; } catch (IllegalStateException e) { return "threw"; }
});
Check.check("a complete line of 6 characters throws", "threw", () -> {
    try { new BoundedBuffer(5).push("abcdef\n"); return "returned"; } catch (IllegalStateException e) { return "threw"; }
});
~~~
~~~solution
import java.util.*;

class BoundedBuffer {
    private final int max;
    private String pending = "";

    BoundedBuffer(int max) {
        this.max = max;
    }

    List<String> push(String chunk) {
        pending = pending + chunk;
        List<String> out = new ArrayList<>();
        int start = 0;
        for (int nl = pending.indexOf('\n', start); nl != -1; nl = pending.indexOf('\n', start)) {
            if (nl - start > max) {
                throw new IllegalStateException("line too long");
            }
            out.add(pending.substring(start, nl));
            start = nl + 1;
        }
        pending = pending.substring(start);
        if (pending.length() > max) {
            throw new IllegalStateException("line too long");
        }
        return out;
    }
}
~~~
```

```quiz
From the textbook, Systems Model and Network Protocols 11.9, exercise 3: "The server receives a valid request and closes before responding. State what the client knows about whether the request was processed." In terms of `readLine()`, what does the client see, and what does it know?

- [ ] `readLine()` returns `""`, and the request was not processed. :: An empty string would be an empty line sent by the server. A closed connection gives `null`. And either way the client cannot tell if the work was done.
- [x] `readLine()` returns `null`, and the client cannot tell whether the request was processed.
- [ ] `readLine()` returns `null`, and the request was certainly processed. :: The server may have closed before doing anything. Closing says nothing about the work.
- [ ] `readLine()` throws an `EOFException`, and the request was not processed. :: `readLine()` returns `null` at the end of the stream. And the request may have been processed.

> A closed connection means end of stream, so `readLine()` returns `null`. The client does not know whether the server did the work before it closed. That is a partial failure.
```

```code
title: When the server hangs up
hint: Write a client: connect with `new Socket("localhost", port)`, wrap the two streams, `print(request + "\n")`, `flush()`, then `readLine()`.
hint: `readLine()` returns `null` when the server closes the connection without sending a line.
hint: If the reply is `null`, return `"unknown"`; otherwise return the reply. Close the socket before you return.
From the textbook, Systems Model and Network Protocols 11.9, exercise 3, as code. Write `static String ask(int port, String request) throws IOException`. It connects to `localhost` at `port`, sends `request` as one line, and reads one reply line. It returns the reply, or `"unknown"` if the server closed the connection without replying, since then the client cannot know whether the request was processed.

The check runs two servers: one replies `pong`, and one reads your line and hangs up without a word.

~~~starter
import java.io.*;
import java.net.*;

static String ask(int port, String request) throws IOException {
    return null;
}
~~~
~~~check
import java.io.*;
import java.net.*;
String[] received = {null};
Check.check("ask(port, \"ping\") to a server that replies", "pong", () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        Thread t = new Thread(() -> {
            try (Socket s = server.accept()) {
                s.setSoTimeout(1000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()));
                if (in.readLine() != null) { out.print("pong\n"); out.flush(); }
            } catch (IOException e) { }
        });
        t.setDaemon(true);
        t.start();
        return ask(server.getLocalPort(), "ping");
    } catch (IOException e) { return "IOException: " + e.getMessage(); }
});
Check.check("ask(port, \"BUY 1\") to a server that hangs up", "unknown", () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        Thread t = new Thread(() -> {
            try (Socket s = server.accept()) {
                s.setSoTimeout(1000);
                received[0] = new BufferedReader(new InputStreamReader(s.getInputStream())).readLine();
            } catch (IOException e) { }
        });
        t.setDaemon(true);
        t.start();
        String r = ask(server.getLocalPort(), "BUY 1");
        t.join(1000);
        return r;
    } catch (Exception e) { return "error: " + e; }
});
Check.check("the line that server received (did you flush?)", "BUY 1", () -> received[0]);
~~~
~~~solution
import java.io.*;
import java.net.*;

static String ask(int port, String request) throws IOException {
    Socket socket = new Socket("localhost", port);
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
    out.print(request + "\n");
    out.flush();
    String reply = in.readLine();
    socket.close();
    if (reply == null) {
        return "unknown";
    }
    return reply;
}
~~~
```

```quiz
From the textbook, Systems Model and Network Protocols 11.9, exercise 4: "An HTTP endpoint returns status `503` with a valid JSON error body. Explain why successful JSON parsing does not make the request successful." (`503` means the service is temporarily unavailable; JSON is a text format for data.)

- [x] Parsing only shows that the body is well-formed text. The status `503` says the request was not served, so the client must check the status and treat the body as a description of the error, not as the answer.
- [ ] It does make it successful: if the JSON parses, the server answered. :: The server answered "I could not do it". A well-formed error is still an error.
- [ ] A `503` response never has a body, so the JSON must be invalid. :: An error response can carry a body that explains the error.
- [ ] The client should retry until the JSON parse fails. :: Parsing has nothing to do with whether the request succeeded.

> A reply has layers: it arrived (transport), it is well-formed (syntax), and it means success (status and domain meaning). Successful JSON parsing establishes only the middle layer. The client must check the status, and then check that the content makes sense (a stop that exists, minutes that are not negative).
```

```code
title: Which retries are safe?
hint: `GET` and `HEAD` are read-only, and `PUT` and `DELETE` are idempotent, so all four may be retried.
hint: `POST` is the one that can repeat an effect. It is safe only if the request carries an idempotency key.
hint: Compare the method with `method.equals("POST")`; return `hasKey` for POST and `true` for the others.
From the textbook, Systems Model and Network Protocols 11.9, exercise 5: "A generated client retries every `POST` after a timeout. Identify the additional API mechanism, such as an idempotency key, needed to prevent duplicate effects." A request is **idempotent** when sending it twice has the same effect as sending it once. Write `static boolean mayRetry(String method, boolean hasKey)`. It returns whether the client may retry a request with this method after a timeout. `GET` and `HEAD` only read, and `PUT` and `DELETE` are idempotent in HTTP, so they may be retried (with a limit). `POST` may be retried only when `hasKey` is true (the request carries an idempotency key the server remembers).

~~~starter
static boolean mayRetry(String method, boolean hasKey) {
    return true;
}
~~~
~~~check
Check.check("mayRetry(\"GET\", false)", true, () -> mayRetry("GET", false));
Check.check("mayRetry(\"PUT\", false)", true, () -> mayRetry("PUT", false));
Check.check("mayRetry(\"DELETE\", false)", true, () -> mayRetry("DELETE", false));
Check.check("mayRetry(\"POST\", false)", false, () -> mayRetry("POST", false));
Check.check("mayRetry(\"POST\", true)", true, () -> mayRetry("POST", true));
~~~
~~~solution
static boolean mayRetry(String method, boolean hasKey) {
    if (method.equals("POST")) {
        return hasKey;
    }
    return true;
}
~~~
```

```quiz
From the textbook, Systems Model and Network Protocols 11.9, exercise 6. A server program has one `ServerSocket` listening on port 4949. Two clients, each in its own program, connect to it, and the server calls `accept()` for each. How many `Socket` objects exist in total, counting both the server's and the clients' programs? Type a number.

= 4
hint: Count each program on its own. How many `Socket`s does one client program make?
hint: Each client program has one `Socket`. The server has one `Socket` for each `accept()`. The `ServerSocket` is not a `Socket`.

> Each client has 1 `Socket`: 2 in all. The server has 2 more, one returned by each `accept()`. Each connection is a pair of sockets, one at each end, so 4 `Socket`s, and the `ServerSocket` only listens.
```

The exercise also asks you to label each connection's two ends. Each end of a connection is an address and a port. Here everything runs on one computer, so every address is `localhost` and only the ports differ. `s.getLocalPort()` is the port at this socket's own end, and `s.getPort()` is the port at the other end. The computer gives each client socket a free port of its own, say 50001 for client A. A connects to the server's port 4949, so its other end is 4949. The server's socket for A is the mirror image:

```text
client A's Socket:          local 50001   other end 4949
server's Socket for A:      local 4949    other end 50001
client B's Socket:          local 50002   other end 4949
server's Socket for B:      local 4949    other end 50002
```

```code
title: Which sockets are one connection?
hint: Look at the table. For client A and the server's socket for A, how do the two rows relate?
hint: One socket's local port is the other's "other end" port, and the other way round too. Both must hold.
hint: `return a.getLocalPort() == b.getPort() && a.getPort() == b.getLocalPort();`. Checking only one direction is not enough: the server's socket for B and client A also match one way (4949 and 4949).
From the textbook, Systems Model and Network Protocols 11.9, exercise 6, as code. Write `static boolean samePair(Socket a, Socket b)`. It returns `true` when `a` and `b` are the two ends of one connection. All the sockets are on one computer, so compare ports only.

~~~starter
import java.net.*;

static boolean samePair(Socket a, Socket b) {
    return false;
}
~~~
~~~check
import java.net.*;
Socket[] s = new Socket[4];
String[] err = {null};
try {
    ServerSocket server = new ServerSocket(0);
    s[0] = new Socket("localhost", server.getLocalPort());
    s[1] = server.accept();
    s[2] = new Socket("localhost", server.getLocalPort());
    s[3] = server.accept();
} catch (java.io.IOException e) { err[0] = e.toString(); }
Check.check("client A and the server's socket for A", true, () -> err[0] == null ? samePair(s[0], s[1]) : err[0]);
Check.check("the server's socket for A and client A (other order)", true, () -> err[0] == null ? samePair(s[1], s[0]) : err[0]);
Check.check("client A and the server's socket for B", false, () -> err[0] == null ? samePair(s[0], s[3]) : err[0]);
Check.check("the server's socket for B and client A", false, () -> err[0] == null ? samePair(s[3], s[0]) : err[0]);
Check.check("client A and client B", false, () -> err[0] == null ? samePair(s[0], s[2]) : err[0]);
~~~
~~~solution
import java.net.*;

static boolean samePair(Socket a, Socket b) {
    return a.getLocalPort() == b.getPort() && a.getPort() == b.getLocalPort();
}
~~~
```

```quiz
From the textbook, Systems Model and Network Protocols 11.9, after the exercises: "Design one deterministic integration test for a timeout and one for a malformed response. The test server should run locally, choose an available port, and control the exact bytes it sends. State how the test ensures its server task terminates even when the client fails." Which choices belong in such a test? Select all.

- [x] `new ServerSocket(0)`, so the system picks a free port and two test runs never clash on a fixed port number.
- [x] A test server thread that writes exact bytes, such as `"OK -2\n"` for the malformed test, or nothing at all for the timeout test.
- [x] A read timeout on the client socket (`socket.setSoTimeout(...)`), so a missing reply ends the wait with an exception instead of hanging the test.
- [x] Closing the server socket and the connection in `try`-with-resources (or `finally`), and a time limit on joining the server thread, so it ends even if the client code throws.
- [ ] Connecting to the real prediction service, so the test checks real data. :: A real service makes the test depend on the network and on data that changes. A local server that sends exact bytes gives the same result every run.

> A deterministic test controls everything the client can see: the port, the exact bytes and their timing. It never waits without a limit, and it cleans up whatever happens, so one failing test cannot hang or break the ones after it.
```

## Recap

- A race: the check and the update (or the read and the write) are separate steps, and another thread can run between them. Rearranging or repeating the steps does not fix it; mutual exclusion does.
- A lock's acquire checks and takes in one step. Release by hand can be skipped by a throw; `synchronized` releases at the `}` however the block is left. Java's locks are re-entrant: the holder can take them again, and a count tracks how many times.
- Synchronizing on `this` lets clients make several calls one atomic step; one lock per bucket lets threads that use different buckets run at once.
- A blocking server answers one client at a time; one thread per client lets the waits overlap. Processes share nothing; threads of one process share objects and fields.
- Thread-safe parts do not make a thread-safe whole, update functions that may retry must have no side effects, and holding a lock during slow work makes every other thread wait.
- On the network: a closed connection is `null` from `readLine`, silence leaves you not knowing whether the work was done, and only safe or idempotent requests may be retried freely.
