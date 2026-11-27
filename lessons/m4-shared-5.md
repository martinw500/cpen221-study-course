# Thread-safe parts, unsafe whole

By the end of this lesson you can explain why using a thread-safe collection does not make "check, then act" code safe, and fix it with one atomic operation or one lock around the whole action.

## Step 1: Check-then-act on a ConcurrentHashMap

Java's `ConcurrentHashMap` (in `java.util.concurrent`) is a `Map` that many threads can use at the same time. Each single method call (`get`, `put`, `containsKey`, ...) is atomic: the map never ends up broken inside, and no call sees another half-done. It uses finer-grained locking inside, like the bucket table in the lesson before last.

The trap is code that makes **two** calls and needs them to go together. Here is a cache that remembers bus stop times so it only fetches each stop from the network once:

```java
ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

String lookup(String stop) {
    if (!cache.containsKey(stop)) {          // check
        cache.put(stop, fetch(stop));        // act
    }
    return cache.get(stop);
}
```

This shape is called **check-then-act**: look at the state, then do something based on what you saw. Between the check and the act, another thread can run. Two threads can both see "not there", and both fetch. The map is fine afterwards, but the slow network fetch happened twice. If `fetch` charged money or sent a message, that happened twice too.

Each part is thread-safe. The whole, two calls in a row, is not.

```quiz
`cache` is a `ConcurrentHashMap`. Two threads run `lookup("49th")` at the same moment, and `"49th"` is not in the cache yet. What can happen?

- [ ] Nothing bad: `ConcurrentHashMap` makes every sequence of calls atomic. :: It makes each single call atomic. Nothing joins `containsKey` and `put` into one step.
- [x] Both threads can see "not there", so both call `fetch` and both `put`.
- [ ] The second `put` throws `ConcurrentModificationException`. :: `put` on a key that is already there just replaces the value. It does not throw.
- [ ] The map's insides get corrupted. :: Each single operation is safe, so the map stays well-formed. The problem is the doubled work, not a broken map.

> A thread-safe map makes each call safe on its own. Between one thread's `containsKey` and its `put`, the other thread can run its own `containsKey`, and both see the key missing. The map survives; the work happens twice.
```

```code
title: Replay a check-then-act
hint: Each thread has two steps. Step 0 is the check: `seen[t] = map.contains(stop)`, which here means `seen[t] = inMap;`. Step 1 is the act.
hint: The act: if `seen[t]` is `false`, the thread fetches (`fetches++`) and puts (`inMap = true`). If it saw the key, it does nothing.
hint: Use `next[t]` as in the earlier replays: do the step for `next[t]`, then `next[t]++`. Skip letters once `next[t]` is 2.
Write `static int fetches(String schedule)`. Two threads, `A` and `B`, each run `lookup` on the same missing key, as two steps: check, then act. Return how many times `fetch` was called.

For example, `fetches("AABB")` is `1` (B's check sees the key A put), and `fetches("ABAB")` is `2`.

~~~starter
static int fetches(String schedule) {
    boolean inMap = false;          // is the key in the cache yet?
    boolean[] seen = new boolean[2];
    int[] next = new int[2];        // 0 check, 1 act, 2: finished
    int fetches = 0;
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
    }
    return fetches;
}
~~~
~~~check
Check.check("fetches(\"AABB\")", 1, () -> fetches("AABB"));
Check.check("fetches(\"ABAB\")", 2, () -> fetches("ABAB"));
Check.check("fetches(\"ABBA\")", 2, () -> fetches("ABBA"));
Check.check("fetches(\"BBAA\")", 1, () -> fetches("BBAA"));
~~~
~~~solution
static int fetches(String schedule) {
    boolean inMap = false;
    boolean[] seen = new boolean[2];
    int[] next = new int[2];
    int fetches = 0;
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] >= 2) continue;
        if (next[t] == 0) {
            seen[t] = inMap;
        } else if (!seen[t]) {
            fetches++;
            inMap = true;
        }
        next[t]++;
    }
    return fetches;
}
~~~
```

## Step 2: One call that does the whole thing

The map has methods that do a whole check-then-act as **one** atomic operation:

- `map.computeIfAbsent(key, k -> make(k))`: if `key` is missing, call the function, store its result, and return it. If `key` is there, return the stored value. For one key, only one thread runs the function; others wanting that key wait for its result.
- `map.putIfAbsent(key, value)`: put only if `key` is missing. Returns `null` if it put, or the old value if the key was already there.
- `map.merge(key, value, Integer::sum)`: from the Collections lesson. If `key` is missing, store `value`; otherwise store `old + value`. On a `ConcurrentHashMap` this whole read-combine-write is atomic.

The cache becomes one line:

```java
String lookup(String stop) {
    return cache.computeIfAbsent(stop, s -> fetch(s));
}
```

While the function runs, other threads that want the same key wait for it. So keep the function short, and do not make it change the same map.

```code
mode: class
title: A cache that fetches once
hint: The `if` with `containsKey` and `put` is the check-then-act. Replace the whole body of `get` with one call.
hint: `map.computeIfAbsent(key, k -> fetch(k))` checks, fetches and stores as one step.
hint: Write `return map.computeIfAbsent(key, k -> fetch(k));` (or `this::fetch`).
Eight threads call `get("49th")` at the same moment. `fetch` counts how often it runs, and pretends to be a slow network call with `Thread.sleep(20)` (it pauses for 20 milliseconds). Make sure it runs only once per key.

~~~starter
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

class Cache {
    private final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
    final AtomicInteger fetchCount = new AtomicInteger();

    String fetch(String key) {
        fetchCount.incrementAndGet();
        try { Thread.sleep(20); } catch (InterruptedException e) { }
        return key.toUpperCase();
    }

    String get(String key) {
        if (!map.containsKey(key)) {
            map.put(key, fetch(key));
        }
        return map.get(key);
    }
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.*;
Check.repeat("8 threads get(\"49th\") at once: fetch runs exactly once, everyone gets \"49TH\"", 8, () -> {
    Cache c = new Cache();
    CountDownLatch go = new CountDownLatch(1);
    String[] got = new String[8];
    Thread[] ts = new Thread[8];
    for (int i = 0; i < 8; i++) {
        int me = i;
        ts[i] = new Thread(() -> { try { go.await(); } catch (InterruptedException e) { } got[me] = c.get("49th"); });
        ts[i].start();
    }
    go.countDown();
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    for (String g : got) if (!"49TH".equals(g)) return false;
    return c.fetchCount.get() == 1;
}, "fetch ran more than once for one key (or a thread got the wrong value). Is the check-then-put one atomic call?");
Check.check("get(\"a\"), get(\"b\"), get(\"a\") on one thread: fetch count", 2, () -> { Cache c = new Cache(); c.get("a"); c.get("b"); c.get("a"); return c.fetchCount.get(); });
~~~
~~~solution
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

class Cache {
    private final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
    final AtomicInteger fetchCount = new AtomicInteger();

    String fetch(String key) {
        fetchCount.incrementAndGet();
        try { Thread.sleep(20); } catch (InterruptedException e) { }
        return key.toUpperCase();
    }

    String get(String key) {
        return map.computeIfAbsent(key, k -> fetch(k));
    }
}
~~~
```

The same trap hides in counting. `getOrDefault` then `put` is check-then-act too (read, then write based on it).

```code
mode: class
title: Count words with merge
hint: `getOrDefault` and `put` are two calls, so two threads can read the same old count. Replace both with one call.
hint: `counts.merge(w, 1, Integer::sum)` adds 1 atomically, or stores 1 if the word is new.
hint: The body of `add` becomes that one line. Delete the yield along with the two old calls.
Several threads call `add(word)` on one `WordCount`. Make the counts exact.

~~~starter
import java.util.concurrent.*;

class WordCount {
    private final ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

    void add(String w) {
        int old = counts.getOrDefault(w, 0);
        Thread.yield();
        counts.put(w, old + 1);
    }

    int count(String w) {
        return counts.getOrDefault(w, 0);
    }
}
~~~
~~~check
import java.util.*;
Check.repeat("4 threads each add \"yes\" and \"no\" 500 times: both counts are 2000", 10, () -> {
    WordCount wc = new WordCount();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) { wc.add("yes"); wc.add("no"); Thread.yield(); } }); ts[i].start(); }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return wc.count("yes") == 2000 && wc.count("no") == 2000;
}, "some adds were lost. Is add one atomic map call?");
Check.check("one thread: add(\"a\") twice, add(\"b\") once, then [count(a), count(b), count(c)]", List.of(2, 1, 0), () -> {
    WordCount wc = new WordCount(); wc.add("a"); wc.add("a"); wc.add("b");
    return List.of(wc.count("a"), wc.count("b"), wc.count("c"));
});
~~~
~~~solution
import java.util.concurrent.*;

class WordCount {
    private final ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

    void add(String w) {
        counts.merge(w, 1, Integer::sum);
    }

    int count(String w) {
        return counts.getOrDefault(w, 0);
    }
}
~~~
```

## Step 3: When no single call fits, one lock around it all

Sometimes the action touches **two** keys, or two different objects, and no single map method does it. Moving points from one player to another is two updates:

```java
scores.merge(from, -n, Integer::sum);   // atomic on its own
scores.merge(to, n, Integer::sum);      // atomic on its own
```

Each line is atomic, but a reader that adds up all the scores between the two lines sees `n` points missing. The fix is the tool from the Locks lessons: one lock around the whole compound action, **and the same lock on every access** that must see it whole, including reads. Once everything goes through one lock, a plain `HashMap` is enough; the concurrent map adds nothing.

```java
synchronized void move(String from, String to, int n) { ... both updates ... }
synchronized int total() { ... add up the values ... }
```

```code
mode: class
title: Move points safely
hint: `move` makes two updates, and `total` must never see only one of them. One atomic map call cannot cover two keys.
hint: Make `move` and `total` both `synchronized`, so they lock the same `Scores` object.
hint: You may keep the `ConcurrentHashMap` or switch to a `HashMap`. Keep the `Thread.yield()` in `move`.
One thread moves points between two players over and over. Another thread keeps checking `total()`, which must always be 100.

~~~starter
import java.util.concurrent.*;

class Scores {
    private final ConcurrentHashMap<String, Integer> scores = new ConcurrentHashMap<>();

    Scores() {
        scores.put("ann", 50);
        scores.put("bo", 50);
    }

    void move(String from, String to, int n) {
        scores.merge(from, -n, Integer::sum);
        Thread.yield();
        scores.merge(to, n, Integer::sum);
    }

    int total() {
        int t = 0;
        for (int v : scores.values()) t += v;
        return t;
    }
}
~~~
~~~check
Check.repeat("total() is always 100 while another thread moves points", 5, () -> {
    Scores s = new Scores();
    Thread mover = new Thread(() -> { for (int k = 0; k < 1000; k++) { s.move("ann", "bo", 1); s.move("bo", "ann", 1); } });
    mover.start();
    boolean ok = true;
    for (int k = 0; k < 20000 && mover.isAlive(); k++) {
        if (s.total() != 100) ok = false;
        Thread.yield();
    }
    try { mover.join(); } catch (InterruptedException e) { return false; }
    return ok && s.total() == 100;
}, "total() saw a move half-done. Do move and total use one lock?");
Check.check("one thread: move(\"ann\", \"bo\", 10), then total()", 100, () -> { Scores s = new Scores(); s.move("ann", "bo", 10); return s.total(); });
~~~
~~~solution
import java.util.concurrent.*;

class Scores {
    private final ConcurrentHashMap<String, Integer> scores = new ConcurrentHashMap<>();

    Scores() {
        scores.put("ann", 50);
        scores.put("bo", 50);
    }

    synchronized void move(String from, String to, int n) {
        scores.merge(from, -n, Integer::sum);
        Thread.yield();
        scores.merge(to, n, Integer::sum);
    }

    synchronized int total() {
        int t = 0;
        for (int v : scores.values()) t += v;
        return t;
    }
}
~~~
```

```quiz
A teammate makes `move` `synchronized` but leaves `total` without the lock, saying "the map is a `ConcurrentHashMap`, so reading it is safe." Can `total` still return 99?

- [x] Yes: `total` does not ask for the lock, so it can run between `move`'s two updates and see one without the other.
- [ ] No: `move` holds the lock, so nothing else can touch the map. :: A lock only stops code that asks for the same lock. `total` never asks, so it walks right in.
- [ ] No: `ConcurrentHashMap` never shows a half-done update. :: It never shows a half-done single call. Here the two calls are separate, and the reader can look between them.
- [ ] Only if two threads call `move` at once. :: One mover and one reader are enough, as in the check above.

> The map keeps each `merge` whole, but the invariant "the total is 100" spans two calls. Only the lock around `move` keeps them together, and only code that takes that lock is kept out. Every access that must see the action whole needs the same lock.
```

## Step 4: A plain ArrayList is worse

With `ConcurrentHashMap` at least each single call is safe. A plain `ArrayList` or `HashMap` promises nothing when several threads change it at once. `list.add(x)` is itself several steps inside: store the element at index `size`, then add 1 to `size`, and sometimes copy everything to a bigger array. Two threads adding at the same time can:

- both store into the same slot, so one element is lost;
- see the list half-way through growing, and throw `ArrayIndexOutOfBoundsException` from inside `add`.

Fix it the usual way: one lock around every access to the list. A `synchronized` method that does the `add`, and the same lock on every read.

```quiz
Four threads each call `list.add(i)` 1000 times on one shared `ArrayList` with no lock, and then main joins them and prints `list.size()`. Which can happen? Select all.

- [x] It prints less than 4000.
- [x] One of the threads dies with an `ArrayIndexOutOfBoundsException`.
- [ ] It prints more than 4000. :: Each successful `add` adds one element at most. Lost adds make the list shorter, never longer.
- [x] It prints exactly 4000 this time.

> An unsynchronized `ArrayList` can lose adds when two threads write the same slot, and can even throw from inside `add` while the array is growing. It may also get lucky and print 4000, which is why one passing run tells you nothing.
```

```code
mode: class
title: A shared log
hint: Both methods touch the same `ArrayList`. Each needs the same lock.
hint: Put `synchronized` on `add` and on `size`, so both lock the `Log` object.
hint: That is the whole fix. Every access to `items` now goes through the one lock.
Several threads write to one `Log` at the same time. Make sure no entry is lost and nothing throws, using `synchronized` methods.

A race inside `ArrayList` does not show up on every run, so the first two checks test the lock directly: they hold the `Log`'s lock themselves and see whether `add` and `size` wait for it.

~~~starter
import java.util.*;

class Log {
    private final List<String> items = new ArrayList<>();

    void add(String s) {
        items.add(s);
    }

    int size() {
        return items.size();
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
Check.check("add(\"x\") waits while another thread holds the Log's lock", "waits", () -> {
    Log log = new Log();
    Thread r = new Thread(() -> log.add("x"));
    r.setDaemon(true);
    synchronized (log) {
        r.start();
        return LockWatch.watch(r, log);
    }
});
Check.check("size() waits while another thread holds the Log's lock", "waits", () -> {
    Log log = new Log();
    Thread r = new Thread(() -> log.size());
    r.setDaemon(true);
    synchronized (log) {
        r.start();
        return LockWatch.watch(r, log);
    }
});
Check.repeat("4 threads x 5000 add(): size is 20000", 10, () -> {
    Log log = new Log();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 5000; k++) log.add("x"); }); ts[i].start(); }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return log.size() == 20000;
}, "entries were lost (or an add threw). Do add and size share one lock?");
Check.check("one thread: add 3 entries, then size()", 3, () -> { Log log = new Log(); log.add("a"); log.add("b"); log.add("c"); return log.size(); });
~~~
~~~solution
import java.util.*;

class Log {
    private final List<String> items = new ArrayList<>();

    synchronized void add(String s) {
        items.add(s);
    }

    synchronized int size() {
        return items.size();
    }
}
~~~
```

## Step 5: Put it together: a tally of first sightings

A bird-watching app has many threads reporting birds. `Tally.report(bird)` counts one sighting and returns `true` only for the **very first** report of that bird, from any thread. Exactly one report per bird may return `true`.

Look at the starter: it is a check (`containsKey`) followed by a read and a write. Pick the single atomic call that does all of it. (Hint for the design: `merge` returns the **new** value it stored.)

```code
mode: class
title: Count sightings, spot the first
hint: `report` is check-then-act twice over: the `containsKey` check and the read-then-put. Two threads can both see "new", and both can read the same old count.
hint: `counts.merge(bird, 1, Integer::sum)` adds 1 atomically and returns the new count.
hint: The first sighting is the one where that new count is 1: `return counts.merge(bird, 1, Integer::sum) == 1;`.
Four threads each report the same 200 birds at the same time. Afterwards every bird must have a count of 4, and exactly 200 reports in total must have returned `true`.

~~~starter
import java.util.concurrent.*;

class Tally {
    private final ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

    boolean report(String bird) {
        boolean first = !counts.containsKey(bird);
        int old = counts.getOrDefault(bird, 0);
        Thread.yield();
        counts.put(bird, old + 1);
        return first;
    }

    int count(String bird) {
        return counts.getOrDefault(bird, 0);
    }
}
~~~
~~~check
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
Check.repeat("4 threads report 200 birds each: every count is 4 and exactly 200 reports were first", 10, () -> {
    Tally t = new Tally();
    AtomicInteger firsts = new AtomicInteger();
    CountDownLatch go = new CountDownLatch(1);
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) {
        ts[i] = new Thread(() -> {
            try { go.await(); } catch (InterruptedException e) { }
            for (int b = 0; b < 200; b++) if (t.report("bird" + b)) firsts.incrementAndGet();
        });
        ts[i].start();
    }
    go.countDown();
    for (Thread th : ts) try { th.join(); } catch (InterruptedException e) { return false; }
    for (int b = 0; b < 200; b++) if (t.count("bird" + b) != 4) return false;
    return firsts.get() == 200;
}, "a count was wrong, or a bird had zero or several first reports. Is report one atomic call?");
Check.check("one thread: report(\"owl\") twice, report(\"jay\") once", List.of(true, false, true, 2, 1), () -> {
    Tally t = new Tally();
    boolean r1 = t.report("owl"), r2 = t.report("owl"), r3 = t.report("jay");
    return List.of(r1, r2, r3, t.count("owl"), t.count("jay"));
});
~~~
~~~solution
import java.util.concurrent.*;

class Tally {
    private final ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();

    boolean report(String bird) {
        return counts.merge(bird, 1, Integer::sum) == 1;
    }

    int count(String bird) {
        return counts.getOrDefault(bird, 0);
    }
}
~~~
```

```quiz
A code review says: "`Tally` uses `ConcurrentHashMap`, so it was thread-safe all along; the starter was fine." What is the best reply?

- [x] Each map call was safe, but `report` made several calls in a row and needed them to act as one. Thread safety is about the whole operation the class promises, not the parts.
- [ ] The reviewer is right: a class built from thread-safe parts is thread-safe. :: The starter lost counts and gave several "first" reports for one bird, all with a `ConcurrentHashMap`.
- [ ] The fix was to switch to a `HashMap`, which is faster. :: A `HashMap` is not safe for several threads at all. The fix was one atomic call.
- [ ] The starter was only wrong because of the `Thread.yield()`. :: The yield only made the gap wider. Without it the same interleaving can still happen, just less often.

> A thread-safe collection protects its own single operations. Your class promises more ("exactly one first report per bird"), and that promise spans a check and an update. Either do it in one atomic call (`merge`, `computeIfAbsent`, `putIfAbsent`) or hold one lock around the whole action.
```

## Recap

- A `ConcurrentHashMap` makes each single call atomic. It does not make two calls in a row atomic.
- **Check-then-act** (check the state, then act on it) races even when each call is thread-safe: two threads can both see "missing".
- Use one atomic call for the whole action: `computeIfAbsent` (make once), `putIfAbsent` (put once), `merge` (combine with the old value).
- When the action spans several keys or objects, hold one lock around all of it, and take the same lock on every access, reads included.
- A plain `ArrayList` or `HashMap` shared without a lock can lose elements or throw from inside its own methods.
