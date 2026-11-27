# Locks and synchronized

By the end of this lesson you can protect shared data with `synchronized`, and explain why re-checking a value or keeping your own "busy" flag does not fix a race.

## Step 1: Fixes that do not work

Last lesson, two threads both read the balance 150 before either wrote, and a withdrawal was lost. It is tempting to patch the code by reading again:

```java
void withdraw(int amount) {
    if (amount > getBalance()) throw new WithdrawTooLargeException();
    // maybe the balance changed, so read it again
    setBalance(getBalance() - amount);
}
```

This fixes nothing. The other thread can still run between the check and the set. Now it is even worse. Both threads can pass the check while the balance is still 150. Then the first one subtracts 100 (150 becomes 50), and the second one subtracts 100 from that **fresh** 50 (50 becomes -50). The account goes negative, which the check was meant to stop.

Moving or repeating lines only makes the gap smaller. Fixing a bad interleaving by rearranging or repeating operations is tempting, and almost always wrong.

For this model, treat each line as one step per thread: **check** (is `amount > balance`? If so, the thread throws and is finished) and **set** (`balance = balance - amount`, using the balance at that moment).

```code
title: Replay the re-check "fix"
hint: Each thread has only two steps now: 0 is check, 1 is set. Keep `next[t]` as in the last lesson, and skip a letter once `next[t]` is 2 or more.
hint: Check: if `amount > balance`, set `next[t] = 2` (finished) and `continue`. Otherwise just move to the next step.
hint: Set uses the balance right now: `balance = balance - amount;`.
Write `static int recheck(int balance, int amount, String schedule)`. Two threads, `A` and `B`, each call the re-check `withdraw(amount)` above, as the two steps check and set. Return the final balance.

For example, `recheck(150, 100, "AABB")` is `50` (B's check fails), but `recheck(150, 100, "ABAB")` is `-50`.

~~~starter
static int recheck(int balance, int amount, String schedule) {
    int[] next = new int[2];    // 0 check, 1 set, 2 or more: finished
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
    }
    return balance;
}
~~~
~~~check
Check.check("recheck(150, 100, \"AABB\")", 50, () -> recheck(150, 100, "AABB"));
Check.check("recheck(150, 100, \"ABAB\")", -50, () -> recheck(150, 100, "ABAB"));
Check.check("recheck(150, 100, \"ABBA\")", -50, () -> recheck(150, 100, "ABBA"));
Check.check("recheck(150, 100, \"BBAA\")", 50, () -> recheck(150, 100, "BBAA"));
Check.check("recheck(250, 100, \"ABAB\")", 50, () -> recheck(250, 100, "ABAB"));
~~~
~~~solution
static int recheck(int balance, int amount, String schedule) {
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 2) {
            continue;
        }
        if (next[t] == 0) {
            if (amount > balance) {
                next[t] = 2;
                continue;
            }
        } else {
            balance = balance - amount;
        }
        next[t]++;
    }
    return balance;
}
~~~
```

A second tempting fix is a home-made "busy" flag:

```java
private boolean busy = false;

void withdraw(int amount) {
    while (busy) { }          // wait until nobody else is withdrawing
    busy = true;
    int b = getBalance();
    if (amount > b) throw new WithdrawTooLargeException();
    setBalance(b - amount);
    busy = false;
}
```

```quiz
From Lecture 20: "Never, ever implement your own mutual-exclusion protocol! Why not?" Two threads call this `withdraw` on the same account while `busy` is `false`. What can go wrong?

- [x] Both threads can see `busy == false` and leave the loop before either sets `busy = true`, so both are inside at once.
- [ ] Nothing: the `while` loop makes the second thread wait. :: It waits only if it sees `busy == true`. Between one thread's check and its `busy = true`, the other thread can check too.
- [ ] The first thread waits for itself forever. :: The first thread sees `false` and goes in. Nothing makes it wait for itself.
- [ ] `busy = true` throws an exception when two threads run it. :: Writing a field never throws. Two threads can both write `true` without any error.

> The flag has the same problem as the balance: checking it and setting it are two separate steps, and another thread can run in between. The race just moved from the balance to the flag. Fixing it needs a check-and-take that happens in one step, which plain Java code cannot do. The language has to provide it.
```

## Step 2: A lock

What we want is **mutual exclusion**: while one thread is withdrawing from an account, any other thread that wants to touch that account must wait. The code that must not interleave with itself is called a **critical section**. The compiler cannot guess which code that is. You mark it.

The tool is a **lock**, an ADT with these operations:

- **new:** make a lock. It starts "not held".
- **acquire:** if the lock is held, wait. Once it is not held, make it held. The check and the take happen **all at once**, so two threads can never both take it.
- **release:** make the lock not held. If threads are waiting, exactly one of them gets it.

A withdraw in pseudocode (not real Java yet):

```text
lk.acquire();     // only one thread gets past here at a time
b = balance;
if (amount > b) throw ...;
balance = b - amount;
lk.release();
```

With a lock, a thread's steps can still be paused, but no other thread can enter the critical section in between. So the only interleavings left are the safe ones where one thread finishes before the other starts.

```quiz
Why does `acquire` fix the problem that the `busy` flag had?

- [ ] It runs faster than a `while` loop. :: Speed is not the issue. The flag failed because two threads could both see "free".
- [x] Its check ("is it free?") and take ("now it's mine") happen as one step, so two threads can never both get it.
- [ ] It makes the other thread stop for good. :: The other thread only waits. When the lock is released, it gets its turn.
- [ ] It stops the operating system from pausing the thread. :: The thread can still be paused inside the critical section. The point is that no other thread can enter while it holds the lock.

> The busy flag's check and set were separate, and a thread could slip in between them. A lock's acquire checks and takes in one indivisible step. That is the one thing you cannot build from ordinary reads and writes, which is why the language gives it to you.
```

```code
title: Replay with a lock
hint: Steps 1 to 3 (read, add, write) are the same as `replay` from the last lesson. Steps 0 and 4 are the new ones.
hint: Acquire (step 0): if `holder == -1`, set `holder = t` and move on (`next[t]++`). If the other thread holds it, do nothing at all: this letter is a wait, and the thread tries again on its next letter.
hint: Release (step 4): set `holder = -1`, then `next[t]++`. In the acquire case where the lock is busy, use `continue` so `next[t]` does not go up.
Write `static int replayWithLock(String schedule)`. Two threads each run `n = n + 1` inside a lock, as five steps: acquire, read, add, write, release. `n` starts at 0. `holder` is the thread that holds the lock (`0` for A, `1` for B, `-1` for nobody). A letter for a thread that is waiting to acquire does nothing. Letters for a finished thread are skipped. Return `n`.

For example, `replayWithLock("ABABABABABBBBB")` is `2`: B keeps trying to acquire while A holds the lock, and gets it only after A releases.

~~~starter
static int replayWithLock(String schedule) {
    int n = 0;
    int holder = -1;            // -1: nobody holds the lock
    int[] tmp = new int[2];
    int[] next = new int[2];    // 0 acquire, 1 read, 2 add, 3 write, 4 release, 5: finished
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 5) continue;
        if (next[t] == 1) tmp[t] = n;
        else if (next[t] == 2) tmp[t]++;
        else if (next[t] == 3) n = tmp[t];
        next[t]++;
    }
    return n;
}
~~~
~~~check
Check.check("replayWithLock(\"AAAAABBBBB\")", 2, () -> replayWithLock("AAAAABBBBB"));
Check.check("replayWithLock(\"ABABABABABBBBB\")", 2, () -> replayWithLock("ABABABABABBBBB"));
Check.check("replayWithLock(\"BABABABABAAAAA\")", 2, () -> replayWithLock("BABABABABAAAAA"));
Check.check("replayWithLock(\"ABBBBBAAAA\") (B waits the whole time)", 1, () -> replayWithLock("ABBBBBAAAA"));
~~~
~~~solution
static int replayWithLock(String schedule) {
    int n = 0;
    int holder = -1;
    int[] tmp = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 5) continue;
        if (next[t] == 0) {
            if (holder != -1) continue;     // the other thread holds it: wait
            holder = t;
        } else if (next[t] == 1) tmp[t] = n;
        else if (next[t] == 2) tmp[t]++;
        else if (next[t] == 3) n = tmp[t];
        else holder = -1;                   // release
        next[t]++;
    }
    return n;
}
~~~
```

## Step 3: synchronized blocks

In Java you rarely call acquire and release by hand. Instead, **every object can be used as a lock**, and you write:

```java
synchronized (someObject) {
    // statements
}
```

- At the `{`, the thread acquires the lock of `someObject`, waiting if another thread holds it. If you get past the `{`, you have the lock.
- At the matching `}`, the lock is released. This happens **even if the code leaves the block early** with `return` or by throwing an exception. You cannot forget to release.

The key point: two blocks exclude each other only if they lock the **same object**. A common choice is a field made just for this:

```java
private final Object lock = new Object();

void withdraw(int amount) {
    synchronized (lock) {
        int b = balance;
        if (amount > b) throw new WithdrawTooLargeException();
        balance = b - amount;
    }   // released here, or when the throw leaves the block
}
```

```quiz
From Lecture 20, "Example pseudocode: What's wrong?" Here the lock is acquired and released by hand.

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

```code
title: Lock the race
hint: The three lines inside the `for` loop are the critical section. Wrap them in a block that locks one object both threads share.
hint: `lock` is made once, before the job, so both threads see the same object. Write `synchronized (lock) { ... }` around the read, yield and write.
hint: Leave the `Thread.yield()` inside the block. It still lets the other thread run, but that thread now waits at the `{` until the lock is released.
This is the race from the last lesson, now with the threads started and joined for you. Make `safeRace(times)` always return `2 * times` by putting the read and the write in a `synchronized` block. Keep the `Thread.yield()`.

~~~starter
static int safeRace(int times) throws InterruptedException {
    int[] count = new int[1];
    Object lock = new Object();
    Runnable job = () -> {
        for (int i = 0; i < times; i++) {
            int v = count[0];
            Thread.yield();
            count[0] = v + 1;
        }
    };
    Thread a = new Thread(job), b = new Thread(job);
    a.start(); b.start();
    a.join(); b.join();
    return count[0];
}
~~~
~~~check
Check.repeat("safeRace(2000) is exactly 4000", 15, () -> {
    try { return safeRace(2000) == 4000; } catch (InterruptedException e) { return false; }
}, "safeRace(2000) lost updates. Is the whole read-yield-write inside one synchronized block on the shared lock?");
Check.check("safeRace(1)", 2, () -> { try { return safeRace(1); } catch (InterruptedException e) { return -1; } });
~~~
~~~solution
static int safeRace(int times) throws InterruptedException {
    int[] count = new int[1];
    Object lock = new Object();
    Runnable job = () -> {
        for (int i = 0; i < times; i++) {
            synchronized (lock) {
                int v = count[0];
                Thread.yield();
                count[0] = v + 1;
            }
        }
    };
    Thread a = new Thread(job), b = new Thread(job);
    a.start(); b.start();
    a.join(); b.join();
    return count[0];
}
~~~
```

## Step 4: synchronized methods

Most of the time the lock you want is the object itself, `this`. Putting `synchronized` in front of a method is a short way of wrapping its whole body in `synchronized (this) { ... }`. These two mean exactly the same:

```java
void deposit(int x) {
    synchronized (this) {
        balance = balance + x;
    }
}

synchronized void deposit(int x) {    // same thing, shorter
    balance = balance + x;
}
```

So all the `synchronized` methods of one object share one lock: while one thread is in any of them, no other thread can enter any of them **on that object**. A different object has its own lock, so calls on two different accounts do not wait for each other.

```quiz
`withdraw` is a `synchronized` method of `BankAccount`. Thread 1 calls `a.withdraw(10)` while thread 2 calls `b.withdraw(10)`, where `a` and `b` are two different accounts. What happens?

- [x] They can run at the same time. Each call locks its own account, and the two accounts share no data.
- [ ] Thread 2 waits for thread 1, because `withdraw` is synchronized. :: A synchronized method locks `this`, the object it is called on. `a` and `b` are different objects with different locks.
- [ ] It deadlocks. :: Each thread holds one lock and needs nothing else, so nobody waits forever.
- [ ] It is a race on `balance`. :: Each account has its own `balance` field. The two threads never touch the same one.

> `synchronized` on a method means `synchronized (this)`. `a.withdraw` locks `a` and `b.withdraw` locks `b`. Different locks, different data, so they run side by side. That is what you want: you only wait when you would really share something.
```

```code
mode: class
title: A synchronized counter
hint: Which method has the read and the write that can interleave? That one needs the lock.
hint: Write `synchronized` in the first line of `inc()`, just before `void`.
hint: Make `get()` synchronized too, so every access to `n` uses the same lock (`this`).
Many threads call `inc()` on one `Counter`. Make it safe with synchronized methods. Keep the `Thread.yield()`.

~~~starter
class Counter {
    private int n = 0;

    void inc() {
        int v = n;
        Thread.yield();
        n = v + 1;
    }

    int get() {
        return n;
    }
}
~~~
~~~check
Check.repeat("4 threads x 500 inc() gives 2000", 15, () -> {
    Counter c = new Counter();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) c.inc(); }); ts[i].start(); }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return c.get() == 2000;
}, "some increments were lost. Is inc() synchronized?");
Check.check("new Counter() then 3 inc() on one thread", 3, () -> { Counter c = new Counter(); c.inc(); c.inc(); c.inc(); return c.get(); });
~~~
~~~solution
class Counter {
    private int n = 0;

    synchronized void inc() {
        int v = n;
        Thread.yield();
        n = v + 1;
    }

    synchronized int get() {
        return n;
    }
}
~~~
```

## Step 5: Put it together: a safe bank account

Now protect a whole account. `withdraw` here returns `false` instead of throwing when the balance is too small, so the check can count how many withdrawals succeeded.

```code
mode: class
title: A thread-safe BankAccount
hint: Both `deposit` and `withdraw` read and then write `balance`, so both are critical sections. Each needs the same lock.
hint: Put `synchronized` on `deposit`, `withdraw` and `getBalance`. They then all lock the same account (`this`).
hint: The check-and-subtract in `withdraw` must be inside the lock as a whole, so a synchronized method (not just a synchronized setter) is what you need.
Several threads deposit into and withdraw from one `BankAccount`. Make every method safe. Keep the `Thread.yield()` calls.

The check starts 4 deposit threads (500 deposits of 1 each) and 4 withdraw threads (500 tries of 1 each) at once. Afterwards it checks that no money appeared or vanished: final balance = 2000 deposited - (successful withdrawals), and the balance never went below 0.

~~~starter
class BankAccount {
    private int balance = 0;

    int getBalance() {
        return balance;
    }

    void deposit(int x) {
        int b = balance;
        Thread.yield();
        balance = b + x;
    }

    boolean withdraw(int amount) {
        int b = balance;
        if (amount > b) return false;
        Thread.yield();
        balance = b - amount;
        return true;
    }
}
~~~
~~~check
import java.util.concurrent.atomic.*;
Check.repeat("4 depositors and 4 withdrawers: final balance = 2000 - successful withdrawals, never negative", 10, () -> {
    BankAccount acct = new BankAccount();
    int[] ok = new int[4];
    boolean[] negative = {false};
    Thread[] ts = new Thread[8];
    for (int i = 0; i < 4; i++) ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) acct.deposit(1); });
    for (int i = 0; i < 4; i++) {
        int me = i;
        ts[4 + i] = new Thread(() -> { for (int k = 0; k < 500; k++) { if (acct.withdraw(1)) ok[me]++; if (acct.getBalance() < 0) negative[0] = true; } });
    }
    for (Thread t : ts) t.start();
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    int succeeded = ok[0] + ok[1] + ok[2] + ok[3];
    return !negative[0] && acct.getBalance() == 2000 - succeeded && acct.getBalance() >= 0;
}, "money appeared or vanished. Are deposit, withdraw and getBalance all synchronized on the same account?");
Check.check("one thread: deposit(50), withdraw(30), withdraw(30), then the balance", 20, () -> {
    BankAccount one = new BankAccount();
    one.deposit(50); one.withdraw(30); one.withdraw(30);
    return one.getBalance();
});
~~~
~~~solution
class BankAccount {
    private int balance = 0;

    synchronized int getBalance() {
        return balance;
    }

    synchronized void deposit(int x) {
        int b = balance;
        Thread.yield();
        balance = b + x;
    }

    synchronized boolean withdraw(int amount) {
        int b = balance;
        if (amount > b) return false;
        Thread.yield();
        balance = b - amount;
        return true;
    }
}
~~~
```

```quiz
A student makes only `withdraw` synchronized and leaves `deposit` as it was. Thread 1 is in the middle of `withdraw` on an account when thread 2 calls `deposit` on the same account. What can happen?

- [ ] Thread 2 waits, because the account is locked. :: Only `synchronized` code waits for the lock. A plain method never asks for it, so it walks right in.
- [x] Thread 2 runs `deposit` at the same time, and one of the two updates to `balance` can be lost.
- [ ] Thread 2's `deposit` throws, because the account is locked. :: Java never throws because another thread holds a lock. Unsynchronized code just ignores the lock.
- [ ] Nothing bad: only withdrawals can make the balance wrong. :: Deposit is also read, add, write. If it interleaves with a withdrawal, one write overwrites the other.

> A lock only stops code that also asks for that lock. `deposit` never does, so it can read the old balance while `withdraw` is mid-way, and the later write wipes out the other. Every method that touches `balance` has to lock the same object. The next lesson is about getting that right.
```

## Recap

- Re-checking a value or re-ordering lines does not fix a race; it only narrows the gap (and the re-check let the balance go negative).
- A home-made `busy` flag just moves the race to the flag. Never write your own mutual exclusion.
- A **lock** gives **mutual exclusion**: acquire checks and takes in one step, so only one thread is in the **critical section** at a time.
- `synchronized (obj) { ... }` locks `obj` at the `{` and releases at the `}`, even on `return` or an exception.
- A `synchronized` method is short for `synchronized (this)` around its body. Calls on different objects use different locks and do not wait for each other.
