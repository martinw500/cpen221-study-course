# Cram 3: races, locks and visibility

This is Part 5 (final only): what goes wrong when threads share data, and the tools that fix it. You learn it by answering questions: a few lines of idea, then small questions that build up to exam questions. Get one wrong? Read the explanation and keep going.

## Step 1: Shared data and lost updates

In Cram 2 each thread worked on its own half of the array. Now threads touch the **same** data, like one bank balance or one counter. **Shared mutable state** means data that more than one thread can reach **and** that can change.

`count++` looks like one step, but the computer does it as three:

```java
int tmp = count;   // 1. read
tmp = tmp + 1;     // 2. add
count = tmp;       // 3. write
```

Another thread can run between any two of these steps. Two threads, `count` starts at 0: A reads 0, B reads 0, A writes 1, B writes 1. Two increments, but `count` is 1. One increment was lost: a **lost update**.

A **race condition** is any bug like this: the result depends on how the threads' steps happen to interleave.

```quiz
How many separate steps is `count++`?
= 3
hint: What has to happen to the old value before the new one can be stored?
> Read the old value, add 1, write the new value. Another thread can run between any two of them.
```

```quiz
`count` starts at 5. Threads A and B each run `count++` once, in this order: A reads, B reads, B adds and writes, A adds and writes. What is `count` at the end?
= 6
hint: What value did A read? What does A write?
> Both read 5. B writes 6, then A writes 5 + 1 = 6 too. B's increment is lost.
```

```quiz
`count` starts at 0. Two threads each run `for (int i = 0; i < 1000; i++) count++;` with no lock, then main joins both and prints `count`. Which values are possible? Select all.
- [x] 2000
- [x] Something less than 2000, like 1356
- [ ] Something more than 2000 :: Each `count++` adds at most 1, and there are only 2000 of them. Lost updates can only lose increments.
> Each lost update throws away one increment, so anything up to 2000 can print. 2000 happens when no updates collide.
```

```quiz
Which of these have a race? Select all.
- [x] Two threads both run `total++` on the same `static int total`.
- [ ] Each thread has its own local `int sum` and runs `sum++` on it. :: A local variable belongs to one thread. Nothing is shared, so nothing can race.
- [ ] Two threads both read the same `final String name`. :: It never changes. Reading something that can't change can't race.
- [x] One thread sets `balance = 50` while another reads `balance`, with no lock.
> A race needs shared data that changes. Locals are not shared, and a final `String` never changes.
```

```quiz
A racy program passed 100 test runs in a row. Does that show it is correct?
- [ ] Yes :: The bad interleaving may be rare: it can show up on run 101, or only on another machine.
- [x] No
> Races depend on timing. Passing runs prove nothing; you need an argument that every access is protected (Step 6).
```

## Step 2: Check-then-act

The same thing happens with an `if`. This is a bank `withdraw`:

```java
void withdraw(int amt) {
    if (balance >= amt) {      // check
        balance -= amt;        // act
    }
}
```

Two threads call `withdraw(100)` with `balance = 100`. Both can do the check (both see 100), then both act. **Check-then-act** means checking something, then acting on it while another thread can change it in between.

```quiz
`balance` is 100. Two threads each call `withdraw(100)` once (the code above, no lock). What can `balance` end up as? Select all.
- [x] `0`
- [x] `-100`
- [ ] `100` :: The first thread to check sees 100 and passes, so at least one withdrawal happens.
> Normal: one passes, one fails: 0. Both pass the check, then both subtract: -100. (Both can also pass and both read 100 while subtracting, giving 0 with 200 paid out.)
```

```quiz
A student "fixes" `withdraw` by checking `balance >= amt` a second time right before subtracting. Does that fix the race?
- [ ] Yes :: The other thread can still run between the second check and the subtract. The gap is smaller, but it's still there.
- [x] No
> Re-checking, re-ordering lines, or a home-made `boolean busy` flag only narrows the gap. Only a lock (Step 3) or a single atomic call (Steps 4 and 5) closes it.
```

## Step 3: Locks with `synchronized`

A **lock** lets only one thread at a time into a block of code. That's **mutual exclusion**, and the block is the **critical section**. In Java any object can be the lock:

```java
// wait until no other thread holds lockObj, then take it
synchronized (lockObj) {
    count++;                // only one thread at a time in here
}                           // release it (also on return or exception)
```

A `synchronized` method is the same as locking `this` around the whole body. These two are the same:

```java
public synchronized void inc() { n++; }

public void inc() { synchronized (this) { n++; } }
```

Two rules the exam tests:

- Two blocks exclude each other **only if they lock the same object**.
- **Every** access to the shared data needs that same lock, **reads included**.

```quiz
`Counter` has `public synchronized void inc() { n++; }`. Two threads each call `c.inc()` 1000 times on the **same** counter `c`, then main joins both. What is `n`?
= 2000
hint: Both threads lock the same object, c.
> Both lock `c`, so the increments happen one at a time: no update is lost.
```

```quiz
Thread A calls `c1.inc()` and thread B calls `c2.inc()` at the same time, on two **different** `Counter` objects (same class as above). Does B wait for A?
- [ ] Yes :: A synchronized method locks `this`. `c1` and `c2` are different objects, so they are different locks.
- [x] No
> Different objects, different locks. They run at the same time, which is fine: they share no data.
```

```quiz
Is `count` protected?

~~~java
class Stats {
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();
    private int count;
    void a() { synchronized (lock1) { count++; } }
    void b() { synchronized (lock2) { count++; } }
}
~~~
- [ ] Yes :: `a` and `b` lock different objects, so one thread can be in `a` while another is in `b`, both changing `count`.
- [x] No
> One piece of data needs **one** lock, used by every method that touches it.
```

```quiz
`Counter` has `public synchronized void inc() { n++; }` and `public int get() { return n; }`. Two threads call `inc()` on the same counter while a third calls `get()`. Which are true? Select all.
- [x] Two `inc()` calls can never lose an update.
- [x] `get()` is not protected: it reads without the lock, so it may not see the newest value.
- [ ] Making only `inc` synchronized is enough, since `get` doesn't change anything. :: Reads need the lock too, or they can see a stale or half-finished value.
> Make `get` `synchronized` too. Every access, reads included.
```

```quiz
Inside one `Account` object, `synchronized void transferIn()` calls `synchronized void deposit()`. The thread already holds the lock on `this`. What happens?
- [x] It continues: Java locks are re-entrant, so the thread can take a lock it already holds.
- [ ] It deadlocks waiting for itself. :: Java's locks are re-entrant: the holder can take the same lock again (a count goes up, and down on each release).
> Re-entrant locks let synchronized methods call each other on the same object.
```

```quiz
`Account` protects its balance with a private lock object, `private final Object lk = new Object();`, used in every method. A client writes this to make two calls one step:

~~~java
synchronized (acct) {
    if (acct.getBalance() >= 100) acct.withdraw(100);
}
~~~
Does the client's block stop other threads from changing the balance in between?
- [ ] Yes :: The client locks `acct`, but the methods lock `lk`. Different objects, so other threads still get in.
- [x] No
> That's why the lecture prefers locking `this` (`synchronized` methods): then a client can lock the same object to make several calls one step. With a private lock, the client's block excludes nothing.
```

Finer locks: a hash table can use **one lock per bucket**. Operations on different buckets run at the same time; operations on the same bucket wait for each other.

```quiz
A hash table has one lock per bucket. Thread A puts a key into bucket 3 while thread B puts a key into bucket 7. Do they wait for each other?
- [ ] Yes :: Each bucket has its own lock, and 3 and 7 are different buckets.
- [x] No
> Different buckets, different locks: they run at the same time. That's the point of finer-grained locks. Same bucket: one waits.
```

## Step 4: Visibility, `volatile` and atomics

There are two separate problems:

- **Atomicity**: a group of steps that others must see as one, all or nothing (`count++`, check-then-act). Steps 1 to 3 were about this.
- **Visibility**: whether a thread sees another thread's write **at all**. Without a guarantee, a thread may keep using an old copy of a value forever.

The guarantee is called **happens-before**: if write W happens-before read R, R sees W. You get it from:

- releasing a lock, then another thread taking the **same** lock;
- everything main did before `t.start()`: thread `t` sees it;
- everything thread `t` did: main sees it after `t.join()` returns;
- writing a `volatile` field: later reads of that field see it.

| Tool | Visibility | Atomic `++` | Use for |
|---|---|---|---|
| `volatile boolean stop;` | yes | **no** | a flag one thread sets and others read |
| `AtomicInteger` (`incrementAndGet()`) | yes | yes, for one value | counters |
| `synchronized` | yes | yes, any group of steps | several values that change together |

```quiz
`stop` is a plain `boolean` field (not volatile). A worker thread runs `while (!stop) { }`. Later main sets `stop = true`, with no lock. Can the worker loop forever?
- [x] Yes
- [ ] No, it stops the next time it checks :: With no happens-before link, the worker may keep reading its own stale copy of `stop` and never see `true`.
> This is a visibility bug. Make `stop` `volatile` and the worker is guaranteed to see the write.
```

```quiz
Which changes make the worker above stop reliably? Select all.
- [x] Declare it `volatile boolean stop;`
- [x] Use an `AtomicBoolean stop` with `stop.set(true)` and `stop.get()`
- [ ] Declare it `final boolean stop;` :: A `final` field can't be set to `true` later at all.
> `volatile` and the atomic classes both give visibility. For a simple flag, `volatile` is the usual choice.
```

```quiz
A field is `volatile int hits;` and many threads run `hits++`. Is that thread-safe?
- [ ] Yes, `volatile` makes it safe :: `volatile` gives visibility only. `hits++` is still read, add, write.
- [x] No
> Two threads can still read the same value and lose an update. Use `AtomicInteger.incrementAndGet()` or a lock.
```

```quiz
`AtomicInteger count = new AtomicInteger(0);` Two threads each call `count.incrementAndGet()` 1000 times, then main joins both. What is `count.get()`?
= 2000
hint: incrementAndGet does read, add, write as one atomic step.
> Each `incrementAndGet()` is atomic, so no update is lost.
```

```quiz
Main sets `x = 5;` then calls `t.start()`. Thread `t` reads `x`. Is `t` guaranteed to see 5?
- [x] Yes
- [ ] No, `x` must be volatile :: Everything main does before `start()` happens-before the started thread's code.
> `start()` is a happens-before link. So is `join()`, the other way.
```

```quiz
Two `volatile` fields must always agree: `version` and `data`. A writer sets `data`, then `version`. Is that safe for readers?
- [ ] Yes, both are volatile :: Each field is visible, but a reader can look between the two writes and see the new `data` with the old `version`.
- [x] No
> `volatile` (or `Atomic`) makes each field safe on its own, not the pair. Guard both with one lock, or put both in one immutable object behind a single `volatile` field.
```

## Step 5: Thread-safe collections

`ConcurrentHashMap` (a thread-safe `HashMap`) makes **each single call** atomic. It does **not** make two calls in a row atomic.

```java
// do this: one atomic call
map.merge(word, 1, Integer::sum);                  // add 1, or put 1 if missing
map.computeIfAbsent(key, k -> new ArrayList<>());  // make it once
map.putIfAbsent(key, value);                       // put only if missing

// not this: check-then-act, races even on a ConcurrentHashMap
if (!map.containsKey(word)) map.put(word, 1);
else map.put(word, map.get(word) + 1);
```

```quiz
`m` is a `ConcurrentHashMap<String, Integer>`. Many threads count words with this line. Is it safe?

~~~java
m.put(w, m.getOrDefault(w, 0) + 1);
~~~
- [ ] Yes, `ConcurrentHashMap` is thread-safe :: Each call is atomic, but this is two calls: `getOrDefault`, then `put`. Two threads can both read 3 and both write 4.
- [x] No
> Two calls in a row is a check-then-act. Use the single call `m.merge(w, 1, Integer::sum)`.
```

```quiz
`ConcurrentHashMap<String, Integer> m`. Two threads both run `if (m.get(k) == null) m.put(k, 0); m.put(k, m.get(k) + 1);` once, with `k` missing at the start. What can `m.get(k)` end up as? Select all.
- [x] 2
- [x] 1
- [ ] 0 :: Each thread's last write is `put(k, m.get(k) + 1)`, and by then `k` holds at least 0, so the last write anyone makes is at least 1.
> Each `get` and `put` is atomic, but the gap between them is not protected. Both threads can read 0 and both write 1 (a lost update). Fix: `m.merge(k, 1, Integer::sum)`.
```

```quiz
`ConcurrentHashMap<String, List<Integer>> m` maps each key to a plain `ArrayList`. Two threads both run `m.get("a").add(7)` at the same time. Is that safe?
- [ ] Yes :: The map protects its own calls (`get`), not the objects stored in it. `add` is a plain `ArrayList` call.
- [x] No
> A thread-safe container protects only its own operations. The list inside needs its own protection (a lock, or a thread-safe list).
```

```quiz
A plain `HashMap` is shared by several threads with no lock. What can happen? Select all.
- [x] Some `put`s are lost.
- [x] It throws an exception from inside its own methods.
- [ ] Nothing, as long as each thread uses different keys. :: Different keys can still land in the same bucket, and a resize touches the whole table.
> Plain collections are not built for threads. Use a lock or a concurrent collection.
```

## Step 6: Thread-safety arguments

A **thread-safety argument** is a short comment that lists every piece of shared mutable state and says how it is protected. There are four strategies:

1. **Confinement**: only one thread ever uses it (for example a local variable that never escapes the method).
2. **Immutability**: it never changes, including what its fields point to.
3. **Thread-safe type**: like `ConcurrentHashMap` or `AtomicInteger`, used only with single atomic calls.
4. **Synchronization**: every access holds the same lock.

```quiz
Inside a method, `int sum = 0;` is used by a loop and returned. It is never stored anywhere else. Which strategy keeps it safe?
- [x] Confinement
- [ ] Immutability :: `sum` changes in the loop.
- [ ] Synchronization :: No lock is needed: only the thread running the method can see this local variable.
> Each thread calling the method has its own `sum`. Nothing is shared.
```

```quiz
`private int balance;` is read and changed only inside `synchronized` methods of the class. Which strategy is that?
- [x] Synchronization
- [ ] Thread-safe type :: `int` is not a thread-safe type; the methods' lock is what protects it.
- [ ] Confinement :: Many threads can call the methods, so it is shared.
> Every access holds the same lock (`this`).
```

```quiz
Is this class immutable?

~~~java
class Team {
    private final List<String> names = new ArrayList<>();
    public List<String> getNames() { return names; }
}
~~~
- [ ] Yes, the field is `final` :: `final` only means the field always points to the same list. The list itself can change, and `getNames()` hands it to anyone.
- [x] No
> Immutability means nothing reachable can change. A `final` field pointing to a mutable list that escapes is not immutable.
```

## Step 7: Deadlock

**Deadlock**: two threads each hold one lock and wait forever for the lock the other one holds.

```java
void transfer(Account from, Account to, int amt) {
    synchronized (from) {
        synchronized (to) {
            from.balance -= amt;
            to.balance += amt;
        }
    }
}
```

Thread 1 runs `transfer(x, y, 10)`: it takes `x`, then wants `y`. Thread 2 runs `transfer(y, x, 10)`: it takes `y`, then wants `x`. Each waits for the other forever.

Fix: always take the locks in **one global order**, for example the account with the smaller id first. Also, don't hold a lock during slow work (network, disk): everyone waiting for that lock is stuck.

```quiz
Thread 1 runs `transfer(x, y, 10)` while thread 2 runs `transfer(y, x, 10)`, using the code above. What can happen?
- [x] Deadlock: each thread holds one account's lock and waits for the other.
- [ ] A lost update, since the locks are nested. :: Both balances are changed only while holding both locks, so no update is lost. The danger is waiting forever.
- [ ] Nothing bad: `synchronized` locks are re-entrant. :: Re-entrant means one thread can re-take a lock it already holds. It doesn't help two threads that each hold a different lock.
> The two threads take the same two locks in opposite orders.
```

```quiz
Thread 1 runs `transfer(x, y, 10)` while thread 2 runs `transfer(x, z, 10)`. Can they deadlock?
- [ ] Yes :: Both take `x` first. Whoever gets `x` goes on; the other waits without holding anything, so no cycle.
- [x] No
> Deadlock needs a cycle: each holding what the other wants. Both start with the same lock, so one simply waits.
```

```quiz
Which version of `transfer` can't deadlock?
- [x] Lock the account with the smaller `id` first, then the other.
- [ ] Lock `to` first, then `from`. :: `transfer(x, y)` and `transfer(y, x)` still take the locks in opposite orders.
- [ ] Lock `from`, release it, then lock `to`. :: No deadlock, but the transfer is no longer one step: another thread can see the money missing from both accounts.
> With one global order, every thread takes `x` and `y` in the same order, so no cycle can form.
```

```code
mode: class
title: Make the counter thread-safe
Make `Counter` thread-safe with `synchronized`, so no `inc()` is lost and `get()` always sees the newest value.
~~~starter
class Counter {
    private int n;

    public void inc() {
        n++;
    }

    public int get() {
        return n;
    }
}
~~~
~~~check
import java.lang.reflect.Modifier;
Check.check("inc() is synchronized", true, () -> { try { return Modifier.isSynchronized(Counter.class.getMethod("inc").getModifiers()); } catch (NoSuchMethodException e) { return false; } });
Check.check("get() is synchronized (reads need the lock too)", true, () -> { try { return Modifier.isSynchronized(Counter.class.getMethod("get").getModifiers()); } catch (NoSuchMethodException e) { return false; } });
Check.check("4 threads x 10000 inc()", 40000, () -> {
    Counter c = new Counter();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int j = 0; j < 10000; j++) c.inc(); }); ts[i].start(); }
    try { for (Thread t : ts) t.join(); } catch (InterruptedException e) { throw new RuntimeException(e); }
    return c.get();
});
~~~
~~~solution
class Counter {
    private int n;

    public synchronized void inc() {
        n++;
    }

    public synchronized int get() {
        return n;
    }
}
~~~
hint: Add the synchronized keyword to inc, so the increments happen one at a time.
hint: get needs it too: reads must use the same lock to see the newest value.
```

## Recap

- `count++` is read, add, write; check-then-act has a gap. Without protection, updates get lost. Passing tests prove nothing.
- `synchronized` excludes only on the **same** object, and every access, reads too, must use it. Locks are re-entrant.
- `volatile` = visibility only. `AtomicInteger` = one atomic value. `synchronized` = atomic group + visibility. Happens-before: same lock, `start()`, `join()`, `volatile`.
- `ConcurrentHashMap`: each call is atomic, two calls in a row are not. Use `merge`, `computeIfAbsent`, `putIfAbsent`. It doesn't protect what's stored in it.
- Thread-safety argument: confinement, immutability, thread-safe type, or one lock. Deadlock: opposite lock order; fix with one global order.
