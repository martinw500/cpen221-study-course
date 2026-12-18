# Cram 3: races, locks and visibility

The short version of Module 4's Shared memory and locks unit (Part 5, final only): races, `synchronized`, `volatile`, atomics, thread-safe collections, thread-safety arguments and deadlock. About 25 minutes.

## Races: why `count++` breaks

**Shared mutable state** = an object that more than one thread can reach and that can change. When two threads use it at once, you can get a **race condition**: a bug where the result depends on how the threads' steps happen to interleave.

`count++` looks like one step but is three:

```java
int tmp = count;   // 1. read
tmp = tmp + 1;     // 2. add
count = tmp;       // 3. write
```

Two threads, `count` starts at 0. A reads 0, B reads 0, A writes 1, B writes 1. Two increments, final value 1: a **lost update**.

The same thing in a bank account: both threads check `balance >= 100`, both pass, both withdraw. That shape, check something and then act on it while another thread can change it in between, is called **check-then-act**.

Races depend on timing, so a racy program can pass hundreds of runs. "It worked when I ran it" proves nothing.

```quiz
`count` starts at 0. Two threads each run `for (int i = 0; i < 1000; i++) count++;` with no lock, then main joins both and prints `count`. Which values are possible?
- [x] 2000
- [x] Something less than 2000, like 1356
- [ ] Something more than 2000 :: Each `count++` adds at most 1, and there are only 2000 of them. Lost updates can only lose increments.
> Each lost update throws away one increment, so anything up to 2000 can print (in theory as low as 2). 2000 happens when no updates collide.
```

## Locks: `synchronized`

A **lock** lets only one thread at a time into a block of code (that is **mutual exclusion**; the block is the **critical section**). In Java any object can be a lock:

```java
// wait until no other thread holds lockObj, then take it
synchronized (lockObj) {
    count++;                // only one thread at a time in here
}                           // release it (also on return or exception)
```

A `synchronized` method is short for locking `this` around the whole body. These two are the same:

```java
public synchronized void deposit(int x) { balance += x; }

public void deposit(int x) { synchronized (this) { balance += x; } }
```

The rules the quiz tests:

- Two blocks exclude each other **only if they lock the same object**. Two different `Account` objects with synchronized methods do not block each other (fine, they have different data).
- **Every** access to the shared data needs the same lock, **reads included**. A synchronized `deposit` with an unsynchronized `getBalance` can still read a value halfway through a change.
- Locks are **re-entrant**: a thread holding a lock can take it again, so one synchronized method can call another on the same object.
- Re-checking the value, reordering lines, or a home-made `boolean busy` flag does **not** fix a race. Only a lock (or an atomic call) does.
- Lock `this` (what `synchronized` methods do) or a private `final Object lk = new Object();`? Both are correct if every access uses it. Locking `this` is the lecture's idiomatic choice: a client can write `synchronized (acct) { ... }` around two calls and they become one step. With a private lock, that client block excludes nothing.
- A hash table can use **one lock per bucket**: operations on different buckets run at the same time; operations on the same bucket wait for each other.

```quiz
`Counter` has `public synchronized void inc() { n++; }` and `public int get() { return n; }`. Two threads call `inc()` on the same counter while a third calls `get()`. Which statements are true?
- [x] Two `inc()` calls can never lose an update.
- [x] `get()` is not protected: it can read without the lock, so it may not see the newest value.
- [ ] Two threads calling `inc()` on two different `Counter` objects wait for each other. :: Different objects are different locks; they run at the same time, which is fine since they share no data.
> `inc` locks `this`, so increments on one counter are one at a time. `get` takes no lock, so it has no guarantee about what it sees. Make it `synchronized` too.
```

## Visibility, `volatile`, atomics

Two separate problems:

- **Atomicity**: a group of steps others must see as one, all-or-nothing (`count++`, check-then-act).
- **Visibility**: whether a thread sees another thread's write **at all**. Without a guaranteed ordering, a thread can keep using a stale value forever. The classic bug: `while (!stop) { }` never ends even after another thread sets `stop = true`.

**Happens-before** is the rule that guarantees one thread sees another's writes. You get it from:

- releasing a lock, then another thread taking the **same** lock;
- everything main did before `t.start()` → the thread sees it;
- everything a thread did → main sees it after `t.join()` returns;
- writing a `volatile` field → later reads of that field.

| Tool | Visibility | Atomic `++` | Use for |
|---|---|---|---|
| `volatile boolean stop` | yes | **no** | a flag one thread sets, others read |
| `AtomicInteger` (`incrementAndGet()`) | yes | yes, for one value | counters |
| `synchronized` | yes | yes, any group of steps | several values that change together |

Two `volatile` (or two `Atomic`) fields that must agree, like `version` and `predictions`, are **not** safe: a reader can look between the two writes and see one new, one old. Guard both with one lock, or put both in one immutable object behind a single `volatile` field.

```quiz
A field is `volatile int hits;` and many threads run `hits++`. Is that thread-safe?
- [ ] Yes, `volatile` makes it safe
- [x] No
> `volatile` gives visibility only. `hits++` is still read, add, write, so two threads can read the same value and lose an update. Use `AtomicInteger.incrementAndGet()` or a lock.
```

## Thread-safe collections and check-then-act

`ConcurrentHashMap` makes **each single call** atomic. It does **not** make two calls in a row atomic.

```java
// do this: one atomic call
map.merge(word, 1, Integer::sum);         // add 1, or put 1 if missing
map.computeIfAbsent(key, k -> new ArrayList<>());  // make once
map.putIfAbsent(key, value);              // put only if missing

// not this: check-then-act, races even on a ConcurrentHashMap
if (!map.containsKey(word)) map.put(word, 1);
else map.put(word, map.get(word) + 1);
```

A plain `HashMap` or `ArrayList` shared between threads with no lock can lose elements or even throw from inside its own methods.

A thread-safe container protects only its own operations, not the objects stored in it. With `ConcurrentHashMap<String, ArrayList<Integer>> m`, two threads running `m.get(k).add(7)` race: the `get` is safe, but `add` is a plain `ArrayList` call.

```quiz
`ConcurrentHashMap<String, Integer> m`. Two threads both run `if (m.get(k) == null) m.put(k, 0); m.put(k, m.get(k) + 1);` once, with `k` missing at the start. What can `m.get(k)` end up as?
- [x] 2
- [x] 1
- [ ] 0 :: Each thread's last write is `put(k, m.get(k) + 1)`, and by then `k` holds at least 0, so the last write anyone makes is at least 1.
> The thread-safe map makes each `get` and `put` atomic, but the gap between them is not protected. Both threads can read 0 and both write 1 (a lost update). Fix: `m.merge(k, 1, Integer::sum)`.
```

## Thread-safety arguments and deadlock

A **thread-safety argument** lists every piece of shared mutable state and says how it is protected, using one of four strategies:

1. **Confinement**: only one thread ever uses it (a local variable that never escapes).
2. **Immutability**: it never changes, including what its fields point to. A `final` field pointing to a mutable `ArrayList` that others can reach is **not** immutable.
3. **Thread-safe type**: e.g. `ConcurrentHashMap`, `AtomicInteger`, and only single atomic calls are used.
4. **Synchronization**: every access holds the same lock.

**Deadlock**: two threads each hold one lock and wait forever for the other's.

```java
// thread 1: transfer(a, b)            // thread 2: transfer(b, a)
synchronized (a) {                     synchronized (b) {
    synchronized (b) { ... }               synchronized (a) { ... }
}                                      }
```

Thread 1 holds `a` and waits for `b`; thread 2 holds `b` and waits for `a`. Fix: always take locks in **one global order** (for example by account id, smaller first), or use one coarser lock. Also: don't hold a lock during slow work (network, disk).

```quiz
`transfer(from, to)` locks `from`, then `to`. Thread 1 runs `transfer(x, y)` while thread 2 runs `transfer(y, x)`. What can happen?
- [x] Deadlock: each thread holds one account's lock and waits for the other.
- [ ] A lost update, since the locks are nested. :: Both balances are changed only while holding both locks, so no update is lost. The danger is waiting forever.
- [ ] Nothing bad: `synchronized` locks are re-entrant. :: Re-entrant means one thread can re-take a lock it already holds. It does not help two threads that each hold a different lock.
> The two threads take the same two locks in opposite orders. Lock in a fixed order (say, the lower account id first) and the cycle can't form.
```

## Recap

- `count++` and check-then-act are several steps; without a lock, updates get lost. Passing tests prove nothing.
- `synchronized` excludes only on the **same** object, and every access, reads too, must use it.
- `volatile` = visibility only. `AtomicInteger` = one atomic value. `synchronized` = atomic group + visibility.
- Concurrent collections: each call is atomic, two calls in a row are not. Use `merge`, `computeIfAbsent`, `putIfAbsent`.
- Thread-safety argument: confinement, immutability, thread-safe type, or one lock. Deadlock: opposite lock order; fix with one global order.
