# Race conditions

```video
7eV4nib3Cm8 | Race conditions and synchronized · Telusko · 13 min
```

By the end of this lesson you can explain what a race condition is and trace, step by step, how two threads that share one variable or one bank account lose an update.

## Step 1: Why threads share memory

In fork-join, every thread had its own piece of the array. The parent handed a range to a thread and did not touch that range again until after `join`. Nobody shared anything, so nothing could go wrong.

Many real programs cannot work that way. Several threads need the **same** object:

- several threads handle deposits and withdrawals on the **same bank account**;
- several threads use one **shared cache** (a map of recent results);
- one thread puts jobs in a **queue** and another takes them out.

Speed is not the only reason to use threads, either:

- **Responsiveness:** one thread answers button clicks while another does a slow calculation.
- **Hiding waiting:** while one thread waits for the disk or the network, another does useful work.
- **Failure isolation:** an exception in one task does not stop the others.

In those programs the threads do different jobs but touch the same data. **Concurrency** means managing that shared data correctly when several threads may use it at the same time. It is hard because the operating system decides when each thread runs, so the same program can run differently every time. A bug may show up once in a thousand runs.

```quiz
Which of these programs have several threads using the **same** data, so they need the care this unit teaches? Select all.

- [x] A banking server where many client threads can deposit into one account.
- [x] A photo app where a background thread fills a map of thumbnails while the screen thread reads from it.
- [ ] A fork-join sum where each thread adds up its own range of the array and writes only its own answer field. :: Each thread reads only its own range and writes only its own field. The parent reads the answer after `join`. Nothing is used by two threads at once.
- [x] A web server where every client thread adds 1 to one shared visit counter.

> Trouble needs two things: data that more than one thread can reach, and at least one thread changing it. The bank account, the thumbnail map and the visit counter all have that. Fork-join keeps each thread's data separate, which is why it was safe.
```

```quiz
A music app plays songs on one thread and downloads new songs on another. Neither thread is trying to make a calculation finish faster. Why use two threads?

- [ ] To use more cores and finish one calculation sooner. :: That is parallelism. Here nothing is being computed faster; the app just must not freeze.
- [x] So the music keeps playing while the download waits on the network.
- [ ] Because Java needs one thread per file. :: Java has no such rule. One thread can read many files.
- [ ] It makes no difference; one thread would behave the same. :: With one thread, playback would stop every time the download waited for the network.

> This is "hiding waiting" and "responsiveness": the download spends most of its time waiting for data, and a second thread lets the music keep going meanwhile. Threads like these do different jobs, and when they share data (say, the list of songs), that data needs care.
```

## Step 2: n = n + 1 is three steps

Two threads share an `int n` that starts at 0. Each thread runs `n = n + 1` once. You would expect `n` to end at 2. It may end at 1.

The reason: `n = n + 1` looks like one step, but the computer does it in three.

1. **read:** copy `n` into the thread's own temporary value, `tmp = n`
2. **add:** `tmp = tmp + 1`
3. **write:** `n = tmp`

Each thread has its own `tmp` (on its own call stack), but `n` is shared. The threads can **interleave**: one thread can be paused between any two steps while the other runs. Here is one interleaving, written as a **schedule**: a string where each letter means "that thread does its next step".

```text
schedule "ABABAB"
A read   tmpA = 0
B read   tmpB = 0
A add    tmpA = 1
B add    tmpB = 1
A write  n = 1
B write  n = 1        // B overwrites A's 1 with its own 1
```

Both threads read 0 before either wrote, so the second write does not add to the first. One update is lost. A bug like this, where the result depends on how the threads happen to interleave, is a **race condition**. Losing a write this way is a **lost update**.

```quiz
Each thread does read, add, write in that order. What is `n` after the schedule `"AABBBA"`? (`n` starts at 0.)

= 1
hint: Write out the six steps. The first two letters are A's read and A's add. Then B does all three of its steps.
hint: A read 0 before B wrote. What does A write at the end?

> A reads 0 and adds (its `tmp` is 1). B then reads 0, adds and writes 1. Finally A writes its own `tmp`, which is also 1. B's update is lost, so `n` is 1. Only a schedule where one thread writes before the other reads, like `"AAABBB"`, gives 2.
```

```code
title: Replay a schedule
hint: Look at `next[t]` to know which step thread `t` does now: 0 is read, 1 is add, 2 is write. After doing it, add 1 to `next[t]`.
hint: Read is `tmp[t] = n;`, add is `tmp[t] = tmp[t] + 1;`, write is `n = tmp[t];`. An `if` / `else if` chain on `next[t]` works.
hint: Inside the loop: `if (next[t] == 0) tmp[t] = n; else if (next[t] == 1) tmp[t]++; else n = tmp[t];` then `next[t]++;`.
Write `static int replay(String schedule)`. Two threads, `A` and `B`, each run `n = n + 1` once as the three steps read, add, write. `n` starts at 0. Each letter of `schedule` is the next step of that thread. Return `n` at the end.

For example, `replay("ABABAB")` is `1` and `replay("AAABBB")` is `2`. Each schedule has exactly three `A`s and three `B`s.

The starter sets up the threads' own values for you: `tmp[0]` and `next[0]` belong to A, `tmp[1]` and `next[1]` to B.

~~~starter
static int replay(String schedule) {
    int n = 0;                  // shared by both threads
    int[] tmp = new int[2];     // each thread's own temporary value
    int[] next = new int[2];    // each thread's next step: 0 read, 1 add, 2 write
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        // do thread t's next step
    }
    return n;
}
~~~
~~~check
Check.check("replay(\"AAABBB\")", 2, () -> replay("AAABBB"));
Check.check("replay(\"ABABAB\")", 1, () -> replay("ABABAB"));
Check.check("replay(\"AABBBA\")", 1, () -> replay("AABBBA"));
Check.check("replay(\"BBBAAA\")", 2, () -> replay("BBBAAA"));
Check.check("replay(\"ABBBAA\")", 1, () -> replay("ABBBAA"));
~~~
~~~solution
static int replay(String schedule) {
    int n = 0;
    int[] tmp = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] == 0) {
            tmp[t] = n;
        } else if (next[t] == 1) {
            tmp[t] = tmp[t] + 1;
        } else {
            n = tmp[t];
        }
        next[t]++;
    }
    return n;
}
~~~
```

## Step 3: See it happen with real threads

Now run the race for real. Two threads each add 1 to a shared counter many times. The counter is one slot of an array, `count[0]`, so both lambdas can use it.

A real race can be rare: the gap between one thread's read and its write is tiny, so on some machines the bug almost never shows. To see it every time, the job below writes the three steps out and puts `Thread.yield()` between the read and the write. `Thread.yield()` means "let another thread run now, if one is ready". It does not change what the code means. It only makes the bad interleaving from Step 2 happen often.

```java
int[] count = new int[1];      // the shared counter, count[0]
int times = 2000;              // how many times each thread adds 1
Runnable job = () -> {
    for (int i = 0; i < times; i++) {
        int v = count[0];      // read
        Thread.yield();        // let the other thread run here
        count[0] = v + 1;      // add and write
    }
};
```

```quiz
Two threads each run that job with `times` = 2000. `count[0]` starts at 0, and main joins both threads before it reads `count[0]`. Which statements are true? Select all.

- [x] The final count can be less than 4000.
- [ ] The final count can be more than 4000. :: Each write stores some earlier value plus 1. A lost update throws an increment away; nothing ever adds extra.
- [ ] The final count is always 4000, because main joins both threads. :: `join` makes main wait until the threads are done. It does not stop the threads from overwriting each other while they run.
- [x] Two runs of the same program can give different counts.

> Each increment is read, then write. When both threads read the same value, one write overwrites the other and an increment is lost, so the count comes out low. How many are lost depends on timing, so it changes from run to run. That is what makes races hard to test: one passing run proves nothing.
```

```code
title: Run the race
hint: Make two `Thread`s from the same `job`, start both, then join both. This is the start-all-then-join-all shape from the Threads unit.
hint: Call `start()`, not `run()`. With `run()` the jobs go one after the other on this thread, and nothing races.
hint: After both joins, `return count[0];`.
Write `static int race(int times) throws InterruptedException`. It starts two threads that both run `job`, waits for both, and returns `count[0]`. The job is written for you.

The checks run `race(2000)` 20 times. A correct experiment never goes above 4000, never ends at 0, and loses updates in at least one of the runs.

~~~starter
static int race(int times) throws InterruptedException {
    int[] count = new int[1];
    Runnable job = () -> {
        for (int i = 0; i < times; i++) {
            int v = count[0];
            Thread.yield();
            count[0] = v + 1;
        }
    };
    return count[0];
}
~~~
~~~check
Check.repeat("race(2000) is between 1 and 4000", 20, () -> {
    try { int r = race(2000); return r >= 1 && r <= 4000; } catch (InterruptedException e) { return false; }
}, "race(2000) gave a result outside 1 to 4000. Did both threads start, and did you join them before reading?");
Check.check("at least one of 20 runs of race(2000) lost updates (ended below 4000)", true, () -> {
    for (int k = 0; k < 20; k++) {
        try { if (race(2000) < 4000) return true; } catch (InterruptedException e) { return false; }
    }
    return false;
});
~~~
~~~solution
static int race(int times) throws InterruptedException {
    int[] count = new int[1];
    Runnable job = () -> {
        for (int i = 0; i < times; i++) {
            int v = count[0];
            Thread.yield();
            count[0] = v + 1;
        }
    };
    Thread a = new Thread(job);
    Thread b = new Thread(job);
    a.start();
    b.start();
    a.join();
    b.join();
    return count[0];
}
~~~
```

## Step 4: The lost withdrawal

Here is a small bank account class:

```java
class BankAccount {
    private int balance = 0;
    int getBalance()       { return balance; }
    void setBalance(int x) { balance = x; }

    void withdraw(int amount) {
        int b = getBalance();
        if (amount > b) throw new WithdrawTooLargeException();
        setBalance(b - amount);
    }
}
```

`WithdrawTooLargeException` is an exception class made up for this example. Throwing it ends the `withdraw` call without changing the balance.

If two threads withdraw from two **different** accounts, nothing goes wrong: each has its own `balance`. ("You cook in your kitchen while I cook in mine.") The trouble starts when both use the **same** account. The balance is 150, and two threads each call `withdraw(100)`:

```text
Thread 1                          Thread 2
b = getBalance();      // 150
                                  b = getBalance();      // 150
                                  if (100 > 150) ...     // no
                                  setBalance(150 - 100); // 50
if (100 > 150) ...     // no
setBalance(150 - 100); // 50
```

The key lines are the two reads at the top. Both threads read 150 before either one wrote. Each then checks its own stale copy, so both withdrawals go ahead, and the last write wins. The bank paid out 200, but the balance went down only 100. Worse, the second withdrawal should have been refused.

```quiz
In that interleaving, how much money was paid out in total, and what is the final balance? Type them as `paid, balance`.

= 200, 50
= 200,50
hint: Did each thread's check pass? If so, each paid out 100.
hint: The final balance is whatever the last `setBalance` stored.

> Both checks passed because each thread compared 100 with its own copy, 150. So 200 was paid out. Thread 1's `setBalance(50)` came last and overwrote Thread 2's 50 with another 50. Money left the bank that the balance never recorded.
```

```code
title: The lost withdrawal, by hand
hint: Use two local variables, `b1` for thread 1 and `b2` for thread 2, plus `balance` for the shared field.
hint: Follow the timeline: both reads first, then thread 2's check and set, then thread 1's check and set.
hint: A refused withdrawal throws, so it does not set the balance. Write each check as `if (amount <= b) balance = b - amount;`.
Write `static int afterBadInterleaving(int start, int amount1, int amount2)`. The balance starts at `start`. Thread 1 calls `withdraw(amount1)` and thread 2 calls `withdraw(amount2)`, in exactly the order of the timeline above: thread 1 reads, thread 2 reads, thread 2 checks and sets, thread 1 checks and sets. A thread whose check fails throws and sets nothing. Return the final balance.

For example, `afterBadInterleaving(150, 100, 100)` is `50`. The starter returns what you would get with no race at all.

~~~starter
static int afterBadInterleaving(int start, int amount1, int amount2) {
    return start - amount1 - amount2;
}
~~~
~~~check
Check.check("afterBadInterleaving(150, 100, 100)", 50, () -> afterBadInterleaving(150, 100, 100));
Check.check("afterBadInterleaving(150, 100, 30)", 50, () -> afterBadInterleaving(150, 100, 30));
Check.check("afterBadInterleaving(150, 30, 100)", 120, () -> afterBadInterleaving(150, 30, 100));
Check.check("afterBadInterleaving(100, 150, 50) (thread 1 is refused)", 50, () -> afterBadInterleaving(100, 150, 50));
~~~
~~~solution
static int afterBadInterleaving(int start, int amount1, int amount2) {
    int balance = start;
    int b1 = balance;               // thread 1 reads
    int b2 = balance;               // thread 2 reads
    if (amount2 <= b2) {            // thread 2 checks and sets
        balance = b2 - amount2;
    }
    if (amount1 <= b1) {            // thread 1 checks and sets
        balance = b1 - amount1;
    }
    return balance;
}
~~~
```

## Step 5: Put it together: replay any withdrawal schedule

Now combine Step 2 and Step 4. Each of two threads calls `withdraw(amount)` on one shared account, as three steps:

1. **read:** `b = balance`
2. **check:** if `amount > b`, the thread throws. It is finished and does nothing more.
3. **write:** `balance = b - amount`. That withdrawal succeeded, so `amount` was paid out.

A schedule names the next step of each thread, like in Step 2. Once a thread has thrown, any letters left for it are skipped.

```code
title: Replay withdrawals
hint: Keep `b[t]` and `next[t]` for each thread, like `tmp` and `next` in Step 2. Skip a letter when `next[t]` is already 3 or more (that thread is finished).
hint: Step 1 sets `b[t] = balance`. Step 2: if `amount > b[t]`, set `next[t] = 3` so the thread is finished, and move on (`continue`).
hint: Step 3 sets `balance = b[t] - amount;` and adds `amount` to `paid`. Return `new int[]{balance, paid}`.
Write `static int[] replayWithdraw(int balance, int amount, String schedule)`. Return `{final balance, total paid out}`.

For example, with balance 150 and amount 100, `"ABABAB"` gives `{50, 200}` (the lost withdrawal), and `"AAABBB"` gives `{50, 100}` (B reads 50 and is refused).

~~~starter
static int[] replayWithdraw(int balance, int amount, String schedule) {
    int paid = 0;
    int[] b = new int[2];       // each thread's copy of the balance
    int[] next = new int[2];    // 0 read, 1 check, 2 write, 3 or more: finished
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
    }
    return new int[]{balance, paid};
}
~~~
~~~check
Check.check("replayWithdraw(150, 100, \"ABABAB\")", new int[]{50, 200}, () -> replayWithdraw(150, 100, "ABABAB"));
Check.check("replayWithdraw(150, 100, \"AAABBB\")", new int[]{50, 100}, () -> replayWithdraw(150, 100, "AAABBB"));
Check.check("replayWithdraw(150, 100, \"ABBBAA\")", new int[]{50, 200}, () -> replayWithdraw(150, 100, "ABBBAA"));
Check.check("replayWithdraw(300, 100, \"AABABB\")", new int[]{200, 200}, () -> replayWithdraw(300, 100, "AABABB"));
Check.check("replayWithdraw(300, 100, \"BBBAAA\")", new int[]{100, 200}, () -> replayWithdraw(300, 100, "BBBAAA"));
~~~
~~~solution
static int[] replayWithdraw(int balance, int amount, String schedule) {
    int paid = 0;
    int[] b = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 3) {
            continue;
        }
        if (next[t] == 0) {
            b[t] = balance;
        } else if (next[t] == 1) {
            if (amount > b[t]) {
                next[t] = 3;
                continue;
            }
        } else {
            balance = b[t] - amount;
            paid += amount;
        }
        next[t]++;
    }
    return new int[]{balance, paid};
}
~~~
```

How common is the bad case? Use `interleavings` from the Threads unit to list every schedule of A's three steps and B's three steps (there are 20; the method works fine with repeated letters, because A's letters and B's letters are still different). In a correct run, no money appears or disappears: final balance + total paid = starting balance.

```code
title: Count the broken schedules
hint: Loop over every schedule `s` in `interleavings("AAA", "BBB")`.
hint: For each, call `replayWithdraw(balance, amount, s)` and look at `r[0] + r[1]`.
hint: Count the schedules where `r[0] + r[1] != balance`, and return the count.
Write `static int countBroken(int balance, int amount)`. It returns how many of the 20 schedules end with final balance + total paid **not** equal to `balance`.

The editor already holds a finished `interleavings` (from the Threads unit) and a finished `replayWithdraw` (the one you just wrote). You only fill in `countBroken`, at the bottom. For example, `replayWithdraw(150, 100, "ABABAB")` returns `{50, 200}`, and 50 + 200 = 250 is not 150, so `"ABABAB"` counts as broken.

~~~starter
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) { result.add(b); return result; }
    if (b.isEmpty()) { result.add(a); return result; }
    for (String rest : interleavings(a.substring(1), b)) result.add(a.charAt(0) + rest);
    for (String rest : interleavings(a, b.substring(1))) result.add(b.charAt(0) + rest);
    return result;
}

static int[] replayWithdraw(int balance, int amount, String schedule) {
    int paid = 0;
    int[] b = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 3) continue;
        if (next[t] == 0) b[t] = balance;
        else if (next[t] == 1) { if (amount > b[t]) { next[t] = 3; continue; } }
        else { balance = b[t] - amount; paid += amount; }
        next[t]++;
    }
    return new int[]{balance, paid};
}

static int countBroken(int balance, int amount) {
    return 0;
}
~~~
~~~check
Check.check("number of schedules", 20, () -> interleavings("AAA", "BBB").size());
Check.check("countBroken(150, 100)", 18, () -> countBroken(150, 100));
Check.check("countBroken(300, 100)", 18, () -> countBroken(300, 100));
Check.check("countBroken(150, 200) (every withdrawal is refused)", 0, () -> countBroken(150, 200));
~~~
~~~solution
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> result = new TreeSet<>();
    if (a.isEmpty()) { result.add(b); return result; }
    if (b.isEmpty()) { result.add(a); return result; }
    for (String rest : interleavings(a.substring(1), b)) result.add(a.charAt(0) + rest);
    for (String rest : interleavings(a, b.substring(1))) result.add(b.charAt(0) + rest);
    return result;
}

static int[] replayWithdraw(int balance, int amount, String schedule) {
    int paid = 0;
    int[] b = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 3) continue;
        if (next[t] == 0) b[t] = balance;
        else if (next[t] == 1) { if (amount > b[t]) { next[t] = 3; continue; } }
        else { balance = b[t] - amount; paid += amount; }
        next[t]++;
    }
    return new int[]{balance, paid};
}

static int countBroken(int balance, int amount) {
    int count = 0;
    for (String s : interleavings("AAA", "BBB")) {
        int[] r = replayWithdraw(balance, amount, s);
        if (r[0] + r[1] != balance) {
            count++;
        }
    }
    return count;
}
~~~
```

18 of the 20 schedules break the account. Only the two where one thread finishes before the other starts (`AAABBB` and `BBBAAA`) are safe. The next lesson shows how to allow only those.

## Recap

- Threads that do different jobs often share the same objects (an account, a cache, a queue). Concurrency is managing that shared data correctly.
- `n = n + 1` is three steps: read, add, write. Another thread can run between any two of them.
- A **race condition** is a bug where the result depends on how the threads interleave. When two threads read the same value and both write, one write is a **lost update**.
- In `withdraw`, two threads can both read the old balance, both pass the check, and both pay out, while the balance drops only once.
- Races are timing-dependent: a program can pass many runs and still be wrong. `Thread.yield()` between the read and the write makes the bad interleaving show up almost every time.
