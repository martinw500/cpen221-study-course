# Shared memory and races

In fork-join, each thread had its own piece of the array, and nobody touched anyone else's piece. Real programs are not that tidy: several threads update the same bank account, the same cache, the same list. When two threads change shared data at the same time, updates can silently disappear. This lesson is about why that happens, and how to stop it with locks.

**By the end of this lesson you can:**

- explain what a race condition is, and trace a bad interleaving step by step
- explain why "re-check" fixes and home-made busy flags do not work
- use `synchronized` blocks and methods correctly, and explain re-entrant locks
- tell atomicity bugs from visibility bugs
- explain why a thread-safe collection does not make your check-then-act code safe

```video
7eV4nib3Cm8 | Race conditions and synchronized · Telusko · 13 min
yg_UPwSD3-U | The volatile keyword · Coding with John · 11 min
```

## 1. Why threads share memory

Fork-join kept threads apart on purpose: each one got its own range of the array, and the parent did not look at that range again until after `join`. That avoids every problem in this lesson. But it does not fit many real programs:

- several threads process operations on the **same bank account**
- several threads use a **shared cache** of recent files
- one thread puts work in a **queue**, and another takes it out

Threads are also useful when you are not trying to compute faster:

- **responsiveness**: one thread handles button clicks while another does a slow calculation
- **hiding waiting**: while one thread waits for the disk or network, another does useful work
- **failure isolation**: an exception in one task does not stop the others

**Concurrency** means correctly managing access to shared resources from several threads that may run at the same time. Even a correct concurrent program usually runs differently every time, because the operating system decides when each thread runs. That makes bugs hard to reproduce and hard to test.

## 2. A race condition

Two threads share an `int n`, starting at 0. Each runs `n = n + 1`. That line is really three steps: read `n`, add 1, write `n`. The threads can **interleave** (take turns mid-way):

```text
A reads n and sees 0
B reads n and sees 0
A writes 1
B writes 1
```

```quiz
In the interleaving above, what is `n` at the end?
= 1
> Both threads read 0, so both write 1. The second write does not add to the first. You would get 2 only if one increment finished before the other started. 0 would mean neither write happened.
```

A **race condition** is a bug where the result depends on how the threads happen to interleave. It can pass a thousand test runs and fail on the next one.

## 3. Lecture example: the bank account

```java
class BankAccount {
    private int balance = 0;
    int getBalance() { return balance; }
    void setBalance(int x) { balance = x; }

    void withdraw(int amount) {
        int b = getBalance();
        if (amount > b) throw new WithdrawTooLargeException();
        setBalance(b - amount);
    }
}
```

If two threads withdraw from **different** accounts, there is no problem ("you cook in your kitchen, I cook in mine"). If they withdraw from the **same** account, here is a bad interleaving. The balance starts at 150, and both threads call `withdraw(100)`:

```text
Thread 1                         Thread 2
b = getBalance();   // 150
                                 b = getBalance();   // 150
                                 if (100 > 150) ...  // no
                                 setBalance(150 - 100);  // 50
if (100 > 150) ...  // no
setBalance(150 - 100);  // 50
```

```quiz
In the bank interleaving above, how much money was withdrawn in total, and what is the final balance? Type them as `withdrawn, balance`.
= 200, 50
= 200,50
> Both withdrawals succeeded, so 200 left the account, but the balance only went from 150 to 50. One withdrawal was lost. Worse, the second one should have been refused: there was never 200 in the account.
```

**Tempting fixes that do not work.** Re-checking the balance:

```java
void withdraw(int amount) {
    if (amount > getBalance()) throw new WithdrawTooLargeException();
    setBalance(getBalance() - amount);   // "re-read it, in case it changed"
}
```

This only makes the window smaller. Another thread can still slip in between the check and the set. Worse, the balance can now go **negative**: both threads pass the check while the balance is 150, then each subtracts 100 from the fresh value: 150 → 50 → -50.

A home-made "busy" flag:

```java
private boolean busy = false;
void withdraw(int amount) {
    while (busy) { }      // wait until nobody else is in here
    busy = true;
    ... // withdraw
    busy = false;
}
```

This just moves the race. Two threads can both see `busy == false` and both set it to `true`. Making `busy` `volatile` does not help, because the gap between the check and the set is still there. **Never write your own locking.** Use the language's.

## 4. Locks and mutual exclusion

The real fix is **mutual exclusion**: at most one thread may run `withdraw` (or `deposit`, or anything else that touches this account's balance) at a time. The code that must not interleave is a **critical section**. The compiler cannot guess which code that is; you have to mark it.

The tool is a **lock**, an ADT with two operations:

- **acquire**: if nobody holds the lock, take it. If someone does, wait until they release it. (The check and the take happen as one indivisible step, which is exactly what the busy flag could not do.)
- **release**: give the lock up. If threads are waiting, exactly one of them gets it.

One more detail matters. If `withdraw` holds the lock and calls `setBalance`, which also acquires the same lock, a simple lock would wait for itself forever. A **re-entrant** lock remembers which thread holds it and lets that thread acquire it again (it keeps a count, and is only really released when the count goes back to zero). **Java's locks are re-entrant.**

## 5. synchronized in Java

In Java, **every object can be used as a lock**:

```java
synchronized (someObject) {
    // only one thread at a time can be inside a block locked on someObject
}
```

- When a thread reaches the `{`, it acquires the lock on `someObject`, waiting if needed.
- At the matching `}`, it releases the lock, **even if it leaves by `return` or by an exception**. You cannot forget to release.

Putting `synchronized` on a method is shorthand for wrapping its whole body in `synchronized (this) { ... }`. The lecture's final bank account:

```java
class BankAccount {
    private int balance = 0;
    synchronized int getBalance() { return balance; }
    synchronized void setBalance(int x) { balance = x; }
    synchronized void withdraw(int amount) {
        int b = getBalance();                 // re-entrant: this thread already holds the lock
        if (amount > b) throw new WithdrawTooLargeException();
        setBalance(b - amount);
    }
    // deposit would also be synchronized
}
```

```quiz
In that final `BankAccount`, `withdraw` is `synchronized` and calls `getBalance`, which is also `synchronized` on the same object. What happens?
- [x] It works: the thread already holds the lock, and Java's locks are re-entrant
- [ ] It deadlocks: the thread waits forever for a lock it already holds
- [ ] It throws `IllegalMonitorStateException`
> A re-entrant lock lets the thread that holds it acquire it again (it just counts up). With a non-re-entrant lock, this would wait forever. That is why Java chose re-entrant locks.
```

```quiz
`deposit` is `synchronized` (locks `this`), but `withdraw` uses `synchronized (lock) { ... }` with a separate `private final Object lock`. Two threads call `deposit` and `withdraw` on the same account at the same time. Are they protected from each other?
- [ ] Yes, both methods are synchronized
- [x] No, they lock two different objects, so both can run at once
> Mutual exclusion only happens between code that locks the **same** object. One locks the account, the other locks `lock`. They never wait for each other, so their updates to `balance` can interleave.
```

## 6. Three different bugs

**Atomicity.** A sequence of steps that must happen as one. `n = n + 1` is three steps. Check-then-act is the same shape:

```java
if (!names.contains(name)) {
    names.add(name);
}
```

Two threads can both see that `"sam"` is absent and both add it.

**Visibility.** Without synchronization, a thread is not even guaranteed to **see** another thread's write; it may keep using an old value. Java guarantees visibility only along a **happens-before** edge. The two you need: releasing a lock happens-before a later acquire of the **same** lock, and everything a thread did happens-before another thread's successful `join` on it. `synchronized` does both jobs at once: it makes the check-then-add one critical section, and it makes the write visible to the next thread that takes the lock. (`volatile` on a field gives visibility for single reads and writes, but not atomicity for check-then-act.)

**A thread-safe collection is not a thread-safe program.** `ConcurrentHashMap` makes each single operation safe. It does not glue two operations together:

```java
if (!cache.containsKey(stop)) {        // both threads can see "absent"
    cache.put(stop, fetch(stop));      // both threads fetch and put
}
```

The map will not corrupt itself, but the work happens twice. `cache.computeIfAbsent(stop, s -> fetch(s))` is the single operation that makes this compound atomic. A plain `ArrayList` is worse: two unsynchronized `add`s can lose an element, or crash inside the list.

The fix for a signup sheet: one lock around the whole check-then-add, and the same lock around every read.

```java
public synchronized void sign(String name) {
    if (!names.contains(name)) {
        names.add(name);
    }
}
public synchronized int size() {
    return names.size();
}
```

```quiz
`cache` is a `ConcurrentHashMap`. Two threads both run this for the same missing key. What can happen?

~~~java
if (!cache.containsKey(stop)) {
    cache.put(stop, fetch(stop));
}
~~~
- [ ] Nothing bad. `ConcurrentHashMap` makes every sequence of calls atomic.
- [x] Both threads can call `fetch`, and both can `put`.
- [ ] The second `put` throws `ConcurrentModificationException`.
> A thread-safe map makes each single operation safe. It does not glue `containsKey` and `put` into one operation, so both threads can see "absent". `put` on an existing key just replaces the value; it does not throw. `computeIfAbsent` is the call that closes this gap.
```

```quiz
`sign` and `size` are both `synchronized` on the same signup object. Thread A is inside `sign`. Thread B calls `size` and the call returns. What is true?
- [x] B's `size` saw the names from every `sign` call that had already released the lock, including A's if A had finished.
- [ ] B can be inside `size` while A is still inside `sign` on that same object.
- [ ] `synchronized` only stops two `sign` calls. `size` never waits.
> One lock per object: B cannot enter any `synchronized` method of that object until A leaves. So B is not inside `size` during A's `sign`. A's release happens-before B's acquire, which is why B sees A's completed add. `size` takes the same lock, so it does wait.
```

## 7. Lecture activity: finer-grained locks

A hash table where every method is `synchronized` has one lock for the whole table: only one thread can use it at a time, even if they touch completely different keys. The lecture's improvement: give each **bucket** its own lock (a `Bucket` class with `synchronized get`, `put` and `remove`). Then threads only wait for each other when they use the same bucket.

The catch: per-bucket locks protect each bucket's contents, not the table's shape. If the table **resizes** (makes a bigger array and moves everything), that needs to block all buckets at once. In practice, use Java's `ConcurrentHashMap`, which already does fine-grained locking correctly.

```quiz
A hash table uses one lock per bucket. Which pairs of operations can safely run at the same time? Select all.
- [x] `put("a", 1)` and `put("z", 2)` where "a" and "z" land in different buckets
- [ ] `put("a", 1)` and `remove("a")`
- [ ] `put("a", 1)` and a resize of the whole table
> Different buckets have different locks, so those two never interfere. The same key means the same bucket and the same lock, so they take turns. A resize moves entries between buckets and changes the array itself, so it cannot be protected by any single bucket's lock.
```

## Recap

- A **race condition** is when the result depends on how threads interleave. `n = n + 1` and check-then-act are not single steps.
- Re-checking, re-ordering, and home-made busy flags do **not** fix races. They just shrink the window.
- **Mutual exclusion**: lock the critical section. Java: `synchronized (obj) { ... }`, or `synchronized` on a method (locks `this`). The lock is released even on `return` or an exception.
- Java's locks are **re-entrant**: a thread can re-acquire a lock it already holds.
- Only code locking the **same object** is excluded. Every read and write of shared data must use the same lock.
- **Atomicity** (steps that must go together) and **visibility** (seeing other threads' writes) are different problems. `synchronized` fixes both; `volatile` only fixes visibility.
- Thread-safe collections make single operations safe, not sequences. Use `computeIfAbsent`, or your own lock.

## Your turn

`Signups.sign` adds a name at most once, including when two threads sign at the same time. `size` uses the same lock. The grading test runs two threads, 4000 names each, 20 times. An unsynchronized check-then-add fails it: in one run of a broken version, every trial failed, and the first ended with 5881 names instead of 8001.

```exercise
title: A signup sheet with one lock
file: src/main/java/practice/threads/Signups.java
smoke: practice.threads.SignupsSmokeTest
grade: practice.threads.SignupsGradeTest
solution: solutions/Signups.java
```
