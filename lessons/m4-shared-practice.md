# Course practice: shared memory

Practice for the Shared memory unit: races, locks, atomicity and visibility, compound actions, and thread-safety arguments. The questions come from Lecture 20 and from the textbook's practice exercises (*Thread Safety, Integration, and Reliability* 13.11, "Practice by Constructing Interleavings"), each labelled with its source, plus a few new ones. Everything you need to answer them is on this page.

Keep these rules in mind: `n = n + 1` is read, add, write; two blocks exclude each other only if they lock the same object; `volatile` gives visibility but not atomicity; a thread-safe collection makes single calls atomic, not sequences of calls.

## From Lecture 20: the bank account

All the lecture questions use this class:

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

## From Lecture 20: "What's wrong?" in real code

The Locks lesson showed a lock whose `acquire` and `release` you call by hand. Java has a real one: `ReentrantLock` (in `java.util.concurrent.locks`). `lk.lock()` is acquire: it waits until no other thread holds `lk`, then takes it. `lk.unlock()` is release. Nothing releases it for you: if a method leaves between the two calls, the lock stays held. Like `synchronized`, it is re-entrant (that is the "Reentrant" in its name).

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

```quiz
From Lecture 20, slide 23: "Version #2 is slightly poor style because..." Version #2 wraps every method body in `synchronized (this) { ... }`. Finish the sentence.

- [x] ...there is a shorter way to say the same thing: put `synchronized` on the method.
- [ ] ...it locks a different object from version #3. :: Version #3's synchronized methods lock `this` too. They mean exactly the same thing.
- [ ] ...`this` can never be used as a lock. :: Every object can be a lock, including `this`. Version #2 is correct.
- [ ] ...it does not release the lock on an exception. :: A `synchronized` block always releases at its `}`, on a throw too.

> A `synchronized` method is shorthand for wrapping the whole body in `synchronized (this)`. Version #2 and version #3 behave identically; #3 is just shorter, so it is the idiomatic one.
```

## From the textbook: constructing interleavings

These are from *Thread Safety, Integration, and Reliability* 13.11, "Practice by Constructing Interleavings". For each, the textbook asks for one interleaving that breaks the intended property, and then a coordination policy.

```code
title: A schedule that gives 1
hint: Each thread does read, add, write. For the result to be 1, both threads must read 0, before either writes.
hint: Put both reads (one `A`, one `B`) before either thread's third letter.
hint: Start the schedule with `AB`, so both threads read 0. After that, any order of the remaining two `A`s and two `B`s works.
From the textbook, 13.11, exercise 1: "Two threads execute `counter = counter + 1` on a shared `int`. Break the expression into reads, arithmetic, and writes and produce a final value of one."

`replay` from the Race conditions lesson is given. Write `static String badSchedule()` that returns a schedule (three `A`s and three `B`s) whose replay ends with the counter at 1.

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
From the textbook, 13.11, exercise 2: "A board stores `version` and `predictions` in separate volatile fields. Show how a reader can observe values from different updates, then redesign the state." An update writes `version = 2;` then `predictions = newList;`. Which interleaving shows the problem, and what is a good redesign?

- [x] The reader reads `version` (2) just after the first write, then reads `predictions` before the second write (the old list). Redesign: put both in one immutable object and publish it through a single volatile field, or guard both with one lock.
- [ ] No interleaving breaks it, because both fields are volatile. :: `volatile` makes each write visible, but the two writes are separate steps and a reader can look between them.
- [ ] The reader sees half of `newList`'s reference. :: Writing a reference is a single step. The problem is two fields from two different updates.
- [ ] Redesign: make each field an `AtomicReference`. :: Two atomics are still two separate updates; a reader can still see one new and one old.

> Each volatile field is seen whole, but the pair is not. Values that must agree have to change in one step. The textbook's design keeps them together in one immutable snapshot, so swapping the single reference to it swaps both at once. One lock around the writes and the reads also works.
```

```quiz
From the textbook, 13.11, exercise 3: "A `ConcurrentHashMap` stores mutable lists of arrivals. Identify which accesses the map protects and which require another policy." The map is `ConcurrentHashMap<String, ArrayList<Integer>> arrivals`. Select every access that the map alone keeps safe.

- [x] `arrivals.get("49th")` from many threads at once.
- [x] `arrivals.computeIfAbsent("49th", k -> new ArrayList<>())`, so each stop gets exactly one list.
- [ ] `arrivals.get("49th").add(7)` from two threads at once. :: The map only guards its own entries. Once `get` returns the list, `add` is a plain `ArrayList` call that two threads can run at the same time.
- [ ] Looping over `arrivals.get("49th")` while another thread adds to that list. :: The list is not thread-safe; reading it while it changes can miss items or throw.

> A thread-safe container protects its own operations, not the objects stored inside it. The lists need their own policy: lock each list (`synchronized (list) { ... }` on every access), store immutable lists and replace them with `compute`, or use a thread-safe list type.
```

```quiz
From the textbook, 13.11, exercise 5: "A router holds a lock while making an HTTP request. Identify effects on latency, cancellation, and deadlock risk." Select every true statement.

- [x] Every other thread that needs the router's lock waits for the whole network request, even for unrelated work.
- [x] If the request hangs, the lock stays held, so other threads cannot get on with their work until it times out.
- [x] If the code handling the response tries to take another lock that some waiting thread holds, the threads can end up waiting on each other in a cycle: a deadlock.
- [ ] Holding the lock makes the HTTP request itself faster. :: The lock does nothing for the network. It only makes others wait.

> Slow work under a lock spreads the slowness to every thread that needs the lock, and a stuck request blocks them all. The usual fix: copy what you need under the lock, release it, make the request, then take the lock again to store the result, if the invariant allows that split.
```

```quiz
From the textbook, 13.11, exercise 6: "Design a deterministic test for two concurrent snapshot updates. State why joining both threads creates the observation point for the final assertion." The test starts two threads that each call `incrementAndGet()` 1000 times on one shared `AtomicInteger`, so no update is ever lost. Then it joins both threads and asserts the counter is 2000. Why must the assertion come after both joins?

- [x] Everything a thread did happens-before `join` on it returns, so after both joins the test is guaranteed to see all their updates, and no more updates can come.
- [ ] `join` makes the two threads' updates atomic. :: The `AtomicInteger` already makes each update atomic. `join` only waits; it does not change how the updates happen.
- [ ] Without `join` the test does not compile. :: It compiles, but it may read the counter while the threads are still working.
- [ ] `join` resets the counter to a known value. :: `join` changes nothing; it waits for the thread to finish.

> Before the joins, the threads may still be running, so the counter can still be below 2000. After both joins, the threads are done, so no more updates can come, and the join's happens-before link guarantees the test sees every update. That fixed final value is what the assertion checks.
```

## New: make a two-field class thread-safe

```code
mode: class
title: A thread-safe Stats
hint: `count` and `sum` must always agree, so updating them is one compound action, and reading them together is too.
hint: One lock for both fields: make `add` and `snapshot` `synchronized`.
hint: Two `AtomicInteger`s would not do it: a reader could still see `count` updated and `sum` not yet.
Several threads call `add(2)` on one `Stats`, while another thread calls `snapshot()`, which returns `{count, sum}`. Since every value added is 2, `sum` must always be exactly `2 * count`, and no add may be lost. Keep the `Thread.yield()`.

~~~starter
class Stats {
    private long count = 0;
    private long sum = 0;

    void add(int x) {
        long c = count;
        Thread.yield();
        count = c + 1;
        sum = sum + x;
    }

    long[] snapshot() {
        return new long[]{count, sum};
    }
}
~~~
~~~check
Check.repeat("3 threads add(2) x 500 while a reader checks sum == 2 * count; final count 1500", 8, () -> {
    Stats s = new Stats();
    Thread[] ts = new Thread[3];
    for (int i = 0; i < 3; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) s.add(2); }); ts[i].start(); }
    boolean ok = true;
    for (int k = 0; k < 20000 && (ts[0].isAlive() || ts[1].isAlive() || ts[2].isAlive()); k++) {
        long[] snap = s.snapshot();
        if (snap[1] != 2 * snap[0]) ok = false;
        Thread.yield();
    }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    long[] end = s.snapshot();
    return ok && end[0] == 1500 && end[1] == 3000;
}, "a snapshot had sum != 2 * count, or adds were lost. Do add and snapshot share one lock?");
Check.check("one thread: add(3), add(4), snapshot()", new long[]{2, 7}, () -> { Stats s = new Stats(); s.add(3); s.add(4); return s.snapshot(); });
~~~
~~~solution
class Stats {
    private long count = 0;
    private long sum = 0;

    synchronized void add(int x) {
        long c = count;
        Thread.yield();
        count = c + 1;
        sum = sum + x;
    }

    synchronized long[] snapshot() {
        return new long[]{count, sum};
    }
}
~~~
```
