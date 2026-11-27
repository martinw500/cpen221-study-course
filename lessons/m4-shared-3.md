# Which lock? One lock per piece of shared data

By the end of this lesson you can make every access to a piece of shared data use the same lock, explain why Java lets a thread take a lock it already holds, and judge when one lock per part of a structure is safe.

## Step 1: The same object, every time

Last lesson's rule, made sharper: **two pieces of code exclude each other only if they lock the same object.** A lock has no idea which data it is "for". It only stops other threads that ask for that same lock.

Here is an account that looks protected but is not. `deposit` locks the account itself (`this`), but `withdraw` locks a separate object called `lock`:

```java
class Account {
    private final Object lock = new Object();
    private int balance = 0;

    synchronized void deposit(int x) {     // locks this
        balance = balance + x;
    }

    void withdraw(int x) {
        synchronized (lock) {              // locks lock: a different object
            balance = balance - x;
        }
    }
}
```

A thread in `deposit` holds the account's lock. A thread in `withdraw` holds `lock`. Neither waits for the other, so their reads and writes of `balance` can interleave and an update is lost.

The rule covers **reads** too. A method that only reads can still see the data half-way through another thread's change, if it does not wait for the lock. So: pick one lock for each piece of shared data, and use it in every method that reads or writes that data.

```quiz
In the `Account` above, two threads call `deposit(5)` and `withdraw(5)` on the same account at the same time. Are they protected from each other?

- [ ] Yes: both methods use `synchronized`. :: Using `synchronized` is not enough. They must lock the same object, and here one locks `this` and the other locks `lock`.
- [x] No: they lock two different objects, so both can run at once and one update to `balance` can be lost.
- [ ] Only `withdraw` is protected, because it uses a private lock. :: `withdraw` excludes other `withdraw` calls, but nothing stops a `deposit` from running in the middle of it.
- [ ] It deadlocks. :: Each thread takes one lock and needs no other, so nobody waits forever.

> Mutual exclusion only happens between code that locks the same object. `deposit` locks the account and `withdraw` locks `lock`, so they never wait for each other. Both read and write `balance`, so they need the same lock.
```

```code
mode: class
title: One lock for the balance
hint: Run the check first and read the failure: deposits and charges are both changing `balance`, but under different locks.
hint: Choose one lock for `balance`. The simplest choice is the account itself: make `charge` a `synchronized` method too.
hint: Replace `synchronized (lock) { ... }` with `synchronized (this) { ... }`, or delete the block and put `synchronized` on the method. Keep the `Thread.yield()` calls.
Two threads deposit and two threads charge the same `Account` at once. Make `deposit` and `charge` exclude each other.

~~~starter
class Account {
    private final Object lock = new Object();
    private int balance = 0;

    synchronized void deposit(int x) {
        int b = balance;
        Thread.yield();
        balance = b + x;
    }

    void charge(int x) {
        synchronized (lock) {
            int b = balance;
            Thread.yield();
            balance = b - x;
        }
    }

    synchronized int getBalance() {
        return balance;
    }
}
~~~
~~~check
Check.repeat("2 threads deposit(1) x 500 and 2 threads charge(1) x 500: balance ends at 0", 10, () -> {
    Account acct = new Account();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 2; i++) ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) acct.deposit(1); });
    for (int i = 2; i < 4; i++) ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) acct.charge(1); });
    for (Thread t : ts) t.start();
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return acct.getBalance() == 0;
}, "the balance did not end at 0, so some updates were lost. Do deposit and charge lock the same object?");
Check.check("one thread: deposit(10), charge(3)", 7, () -> { Account x = new Account(); x.deposit(10); x.charge(3); return x.getBalance(); });
~~~
~~~solution
class Account {
    private int balance = 0;

    synchronized void deposit(int x) {
        int b = balance;
        Thread.yield();
        balance = b + x;
    }

    synchronized void charge(int x) {
        int b = balance;
        Thread.yield();
        balance = b - x;
    }

    synchronized int getBalance() {
        return balance;
    }
}
~~~
```

Now a read that skips the lock. `Pair` keeps two numbers whose sum must always be 100. `move` takes 1 from `a` and gives it to `b` under the lock. But `total` reads without the lock, so it can run in the middle of a `move`.

```code
mode: class
title: Reads need the lock too
hint: The check never saw a lost update. It saw `total()` return 99: a reader looked between `a = a - 1` and `b = b + 1`.
hint: `move` holds the lock of `this` for the whole move. A reader that also asks for that lock has to wait until the move is complete.
hint: Add `synchronized` to `total()`.
One thread calls `move()` over and over while another calls `total()`. Make sure `total()` always returns 100.

~~~starter
class Pair {
    private int a = 100;
    private int b = 0;

    synchronized void move() {
        a = a - 1;
        Thread.yield();
        b = b + 1;
    }

    int total() {
        return a + b;
    }
}
~~~
~~~check
Check.repeat("total() is always 100 while another thread moves", 5, () -> {
    Pair p = new Pair();
    Thread mover = new Thread(() -> { for (int k = 0; k < 2000; k++) p.move(); });
    mover.start();
    boolean ok = true;
    for (int k = 0; k < 20000 && mover.isAlive(); k++) {
        if (p.total() != 100) ok = false;
        Thread.yield();
    }
    try { mover.join(); } catch (InterruptedException e) { return false; }
    return ok && p.total() == 100;
}, "total() saw a half-finished move (a sum other than 100). Does total() take the same lock as move()?");
Check.check("new Pair(), 3 moves on one thread, then total()", 100, () -> { Pair p = new Pair(); p.move(); p.move(); p.move(); return p.total(); });
~~~
~~~solution
class Pair {
    private int a = 100;
    private int b = 0;

    synchronized void move() {
        a = a - 1;
        Thread.yield();
        b = b + 1;
    }

    synchronized int total() {
        return a + b;
    }
}
~~~
```

## Step 2: Taking a lock you already hold

In the bank account from the Race conditions lesson, `withdraw` calls `getBalance` and `setBalance`. Those are public too, so other code may call them directly, and then they need the lock. That raises a puzzle:

- If `getBalance` and `setBalance` do **not** take the lock, a direct `setBalance` call can race with a `withdraw`.
- If they **do** take the lock, then `withdraw`, which already holds it, calls `setBalance`, which tries to acquire it again. A simple lock would make the thread wait for itself, forever.

The way out is a **re-entrant lock**. It remembers **which thread** holds it and **how many times**. If the holder acquires again, it does not wait: the count goes up. Each release takes the count down, and the lock is free only when the count is back to 0. Other threads still wait the whole time.

**Java's locks are re-entrant.** So this works:

```java
synchronized void withdraw(int amount) {
    int b = getBalance();          // also synchronized: count goes 1 -> 2 -> 1
    if (amount > b) throw new WithdrawTooLargeException();
    setBalance(b - amount);        // count 1 -> 2 -> 1
}                                  // count 1 -> 0: free
```

```code
mode: class
title: Make the lock re-entrant
hint: Right now `tryAcquire` fails whenever the lock is held, even by the thread asking. The holder should be let in again, with `count` going up.
hint: In `tryAcquire`: if `holder == null`, set `holder = t` and `count = 1`. Else if `holder.equals(t)`, add 1 to `count`. Otherwise return `false`. Return `true` in the first two cases.
hint: In `release`: take 1 from `count`. Only when `count` reaches 0, set `holder = null`.
This class models a lock in one thread, so you can see how it works. A thread is just a name like `"A"`. `tryAcquire(t)` returns `true` if thread `t` now holds the lock and `false` if `t` would have to wait. `release(t)` is called only by the holder. Change it so it is re-entrant.

~~~starter
class ReLock {
    String holder = null;   // who holds it, or null
    int count = 0;          // how many times the holder has acquired it

    boolean tryAcquire(String t) {
        if (holder != null) return false;
        holder = t;
        count = 1;
        return true;
    }

    void release(String t) {
        holder = null;
        count = 0;
    }
}
~~~
~~~check
import java.util.*;
Check.check("A acquires, B tries, A acquires again", List.of(true, false, true), () -> {
    ReLock k = new ReLock();
    return List.of(k.tryAcquire("A"), k.tryAcquire("B"), k.tryAcquire("A"));
});
Check.check("A acquires twice, releases once, then B tries", false, () -> {
    ReLock k = new ReLock();
    k.tryAcquire("A"); k.tryAcquire("A"); k.release("A");
    return k.tryAcquire("B");
});
Check.check("A acquires twice, releases twice, then B tries", true, () -> {
    ReLock k = new ReLock();
    k.tryAcquire("A"); k.tryAcquire("A"); k.release("A"); k.release("A");
    return k.tryAcquire("B");
});
Check.check("count after A acquires 3 times", 3, () -> {
    ReLock k = new ReLock();
    k.tryAcquire("A"); k.tryAcquire("A"); k.tryAcquire("A");
    return k.count;
});
~~~
~~~solution
class ReLock {
    String holder = null;
    int count = 0;

    boolean tryAcquire(String t) {
        if (holder == null) {
            holder = t;
            count = 1;
            return true;
        }
        if (holder.equals(t)) {
            count++;
            return true;
        }
        return false;
    }

    void release(String t) {
        count--;
        if (count == 0) {
            holder = null;
        }
    }
}
~~~
```

```quiz
In Java, `withdraw` is `synchronized` and calls `getBalance`, which is also `synchronized` on the same account. One thread calls `withdraw`. What happens?

- [x] It works: the thread already holds the account's lock, so it enters `getBalance` and the count goes up.
- [ ] It deadlocks: the thread waits forever for a lock it holds itself. :: That would happen with a simple lock. Java's locks are re-entrant, so the holder can acquire again.
- [ ] `getBalance` skips the lock, because the thread is already synchronized. :: It does acquire the lock again; it just does not have to wait. The count records it.
- [ ] Java throws an exception for taking the same lock twice. :: Taking a lock you already hold is normal in Java.

> Java's locks are re-entrant: the lock remembers the thread that holds it and counts how many times. The holder acquiring again just adds 1, and the lock is free only after the outer method releases it too. That is what lets synchronized methods call each other.
```

## Step 3: Lock `this`, or a private object?

Here are three correct versions of the same account:

1. **A private lock object:** `private final Object lk = new Object();` and every method uses `synchronized (lk) { ... }`.
2. **`synchronized (this) { ... }`** around each method body.
3. **`synchronized` methods.** These mean exactly the same as version 2. They are just shorter to write, so version 3 is the one to use. Version 2 is not wrong, only longer than it needs to be.

Why prefer `this` over a private object? With a private lock, code in other classes cannot join in. With `this`, any code holding the account can lock it and do several calls as one step, and the account's own synchronized methods will wait for it:

```java
synchronized (acct) {            // same lock as acct's synchronized methods
    int b = acct.getBalance();   // re-entrant: fine
    acct.setBalance(b * 2);
}
```

A private lock has its own upside: no outside code can hold your lock by accident. Both are correct, as long as every access uses the same one. The course's usual choice is `this`.

```quiz
`BankAccount` uses version 3 (synchronized methods). Code in another class wants "read the balance, then set it to 2 times that" to happen as one step, with no deposit in between. Which is right?

- [x] Wrap the two calls in `synchronized (acct) { ... }`.
- [ ] Wrap them in `synchronized (this) { ... }` inside the other class. :: There `this` is the other class's object. Locking it does not stop the account's own methods, which lock the account.
- [ ] Nothing is needed: `getBalance` and `setBalance` are already synchronized. :: Each call is safe alone, but a deposit can run between them. The pair needs one lock around it.
- [ ] Use a new `Object` made just before the block. :: Nobody else locks that brand-new object, so it excludes nothing.

> The account's synchronized methods lock the account object. To make them wait while you do two calls, you must hold that same object's lock: `synchronized (acct)`. Re-entrancy lets the calls inside take it again. This works only because the account locks `this`; with a private lock object, outside code could not do it.
```

```code
title: Join in from outside
hint: `addSlowly` reads with `getBalance()` and writes with `setBalance()`. A `deposit` can run in between. Hold the account's own lock around both calls.
hint: Put the three lines inside `synchronized (acct) { ... }`. Re-entrancy lets the synchronized `getBalance` and `setBalance` take the same lock again.
hint: `synchronized (this)` would be wrong here: inside a `static` method there is no `this`, and the lock you need is the account's.
`BankAccount` (given, version 3) has synchronized `getBalance`, `setBalance` and `deposit`. `addSlowly` lives outside the class and adds `x` by reading and setting. The check runs two threads calling `addSlowly(acct, 1)` and two calling `acct.deposit(1)` at the same time. Make `addSlowly` safe without changing `BankAccount`. (`BankAccount` says `static class` only so it can sit inside the checker's own class. Treat it as the same `BankAccount`.)

~~~starter
static class BankAccount {
    private int balance = 0;
    synchronized int getBalance() { return balance; }
    synchronized void setBalance(int x) { balance = x; }
    synchronized void deposit(int x) { int b = balance; Thread.yield(); balance = b + x; }
}

static void addSlowly(BankAccount acct, int x) {
    int b = acct.getBalance();
    Thread.yield();
    acct.setBalance(b + x);
}
~~~
~~~check
Check.repeat("2 threads addSlowly(acct, 1) x 500 and 2 threads deposit(1) x 500: balance 2000", 10, () -> {
    BankAccount acct = new BankAccount();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 2; i++) ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) addSlowly(acct, 1); });
    for (int i = 2; i < 4; i++) ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) acct.deposit(1); });
    for (Thread t : ts) t.start();
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return acct.getBalance() == 2000;
}, "some additions were lost. Does addSlowly hold the account's lock around both the get and the set?");
Check.check("one thread: addSlowly(acct, 5) twice", 10, () -> { BankAccount acct = new BankAccount(); addSlowly(acct, 5); addSlowly(acct, 5); return acct.getBalance(); });
~~~
~~~solution
static class BankAccount {
    private int balance = 0;
    synchronized int getBalance() { return balance; }
    synchronized void setBalance(int x) { balance = x; }
    synchronized void deposit(int x) { int b = balance; Thread.yield(); balance = b + x; }
}

static void addSlowly(BankAccount acct, int x) {
    synchronized (acct) {
        int b = acct.getBalance();
        Thread.yield();
        acct.setBalance(b + x);
    }
}
~~~
```

## Step 4: One lock per bucket

A hash table (like `HashMap`) keeps an array of **buckets**; each key goes into one bucket, chosen from its hash. If every method of the table is `synchronized`, the whole table has one lock, so only one thread can use it at a time, even when two threads touch keys in completely different buckets.

A better design gives each bucket its own lock. Make a `Bucket` class whose `get` and `put` are synchronized, and let the table just pick the bucket and call it. Now threads wait for each other only when they use the **same** bucket. Locks that each cover a small part of the data are called **finer-grained** locks.

Each bucket's lock protects that bucket's contents, and nothing else. An operation that changes the table's shape, like a **resize** (make a bigger array of buckets and move every key), touches every bucket at once, so no single bucket lock can protect it. In practice, use Java's `ConcurrentHashMap`: a `Map` built for many threads at once, which already does fine-grained locking correctly, including resizing. The lesson after next shows how to use it.

```quiz
A hash table has one lock per bucket. Which pairs of operations can safely run at the same time? Select all.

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
Change `Table` so each bucket has its own lock instead of one lock for the whole table. Key `k` goes in bucket `k % 4` (for keys 0 and up).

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

## Step 5: Put it together: a signup sheet

A signup sheet stores each name at most once. `sign(name)` is a check-then-add: "if the name is not on the list, add it". Two threads signing the same name can both see "not there" and both add it, so the check and the add must happen under one lock. `size()` reads the list, so it takes the same lock.

```quiz
`Signups` keeps `private final List<String> names = new ArrayList<>();`. Which design makes it safe for many threads?

- [ ] `sign` is `synchronized`; `size` is not, since it only reads. :: A read without the lock can see the list in the middle of an `add`. Every access to `names` needs the lock.
- [x] `sign` and `size` are both `synchronized` methods, so both lock the sheet.
- [ ] `sign` uses `synchronized (name) { ... }` and `size` is `synchronized`. :: Each call passes its own `name` object, so different names lock different objects, and `size` locks the sheet. They do not exclude each other.
- [ ] `sign` checks `contains` in one `synchronized` block, then adds in a second one. :: Between the two blocks the lock is free, and another thread can add the same name. The check and the add must be inside one block.

> One piece of shared data (`names`), one lock (the sheet, `this`), used by every method that touches it. The check and the add go inside the same critical section so no other thread can slip in between.
```

Write `Signups` in the editor below. Keep the `names` list, and fill in the two methods the tests call:

- `public void sign(String name)`: if `name` is not on the sheet yet, adds it. A name already there is not added again.
- `public int size()`: returns how many names are stored.

The grading test runs two threads that sign 4000 names each at the same time, many times over. It also checks that your file uses `synchronized`.

```exercise
title: A signup sheet with one lock
file: src/main/java/practice/threads/Signups.java
smoke: practice.threads.SignupsSmokeTest
grade: practice.threads.SignupsGradeTest
solution: solutions/Signups.java
```

## Recap

- Two blocks exclude each other only if they lock the **same object**. Use one lock for each piece of shared data, in every method that reads or writes it.
- Reads need the lock too; otherwise they can see a change half-way through.
- Java's locks are **re-entrant**: the holder can acquire again (a count goes up), so synchronized methods can call each other.
- Locking `this` (synchronized methods) lets outside code lock the object to make several calls one step. A private lock object is also correct if used everywhere. `synchronized (this)` around a whole body is the long way of writing a synchronized method.
- **Finer-grained** locks, like one per bucket, let threads using different parts run at once. Each lock protects only its part, so an operation on the whole structure (a resize) needs more. In practice use `ConcurrentHashMap`.
