# Thread-safety arguments

By the end of this lesson you can write a short thread-safety argument for a class: name its shared mutable state and say which strategy protects each part, and spot an argument that leaves part of the representation uncovered.

## Step 1: Four ways to be safe

A class is **thread-safe** if it keeps its spec and its rep invariant when several threads use it at once, in any interleaving. Writing "thread safe" in a comment proves nothing. A **thread-safety argument** says why. It answers two questions:

1. What state could two threads both reach, where at least one changes it? That is the **shared mutable state**.
2. For each piece of it, which strategy keeps it safe?

There are four strategies:

| Strategy | Idea | Tiny example |
| --- | --- | --- |
| **Confinement** | Only one thread ever uses the data. | A local variable inside a method. |
| **Immutability** | The data never changes after it is made. | A `String`, or a `List.copyOf(...)`. |
| **Thread-safe type** | The data lives in a type whose operations are already atomic. | An `AtomicInteger`, a `ConcurrentHashMap` with one call per action. |
| **Lock** | Every access holds the same lock. | `synchronized` methods. |

The first two are the easiest: nothing shared, or nothing that changes, means nothing to coordinate. The last two are for state that really is shared and changing. Remember last lesson's warning about the third: a thread-safe type only covers actions that are a single call.

```quiz
Which strategy keeps each piece of data safe? Pick the matching list.

1. `int count = 0;` declared inside a method that each thread calls on its own.
2. `private final String name;` set in the constructor.
3. `private final AtomicInteger visits;`, updated only with `incrementAndGet()`.
4. `private final List<String> names = new ArrayList<>();`, used only inside `synchronized` methods.

- [x] 1 confinement, 2 immutability, 3 thread-safe type, 4 lock
- [ ] 1 lock, 2 immutability, 3 thread-safe type, 4 confinement :: A local variable needs no lock: each call has its own copy on its own thread's stack. The list is shared by all threads; the lock is what protects it.
- [ ] 1 confinement, 2 lock, 3 immutability, 4 lock :: A `String` cannot change, so no lock is needed. `visits` does change; it is safe because each update is one atomic call.
- [ ] 1 confinement, 2 immutability, 3 lock, 4 thread-safe type :: `AtomicInteger` uses no lock you write. `ArrayList` is not a thread-safe type; the `synchronized` methods make it safe.

> Each piece of state gets exactly one strategy, and the argument names it. Locals are confined to one thread. A `String` is immutable. An `AtomicInteger` with one call per update is a thread-safe type. A plain list behind `synchronized` methods is protected by a lock.
```

```code
mode: class
title: Strategy 3: a thread-safe type
hint: A `HashMap` is not safe for several threads at all. Swap it for a `ConcurrentHashMap`.
hint: `record` is a read-then-put. With a concurrent map, one call does it: `merge`.
hint: The field becomes `new ConcurrentHashMap<>()`, and the body of `record` becomes `visits.merge(page, 1, Integer::sum);`.
Many server threads call `record(page)` on one `Visits`. Make it safe with a thread-safe type (no `synchronized`).

~~~starter
import java.util.*;
import java.util.concurrent.*;

class Visits {
    private final Map<String, Integer> visits = new HashMap<>();

    void record(String page) {
        int old = visits.getOrDefault(page, 0);
        Thread.yield();
        visits.put(page, old + 1);
    }

    int get(String page) {
        return visits.getOrDefault(page, 0);
    }
}
~~~
~~~check
Check.check("Visits uses no synchronized methods", false, () -> {
    for (java.lang.reflect.Method m : Visits.class.getDeclaredMethods())
        if (java.lang.reflect.Modifier.isSynchronized(m.getModifiers())) return true;
    return false;
});
Check.repeat("4 threads record \"/home\" 500 times each: 2000 visits", 10, () -> {
    Visits v = new Visits();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) { ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) { v.record("/home"); Thread.yield(); } }); ts[i].start(); }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return v.get("/home") == 2000;
}, "visits were lost. Is record one atomic call on a ConcurrentHashMap?");
~~~
~~~solution
import java.util.*;
import java.util.concurrent.*;

class Visits {
    private final Map<String, Integer> visits = new ConcurrentHashMap<>();

    void record(String page) {
        visits.merge(page, 1, Integer::sum);
    }

    int get(String page) {
        return visits.getOrDefault(page, 0);
    }
}
~~~
```

## Step 2: Nothing shared, or nothing that changes

The first two strategies need no coordination at all.

**Confinement** means only one thread ever uses the data, so there is nothing to protect. Local variables are always confined: each call of a method gets its own, on its own thread's stack. An object is confined if only one thread ever has a reference to it. Fork-join used this idea: each thread computed its own answer, and the parent combined them after `join`.

Confinement breaks the moment a reference escapes: stored in a `static` field, put in a shared object, or handed to another thread. A common mistake is "reusing" one helper object to save memory:

```java
static StringBuilder sb = new StringBuilder();     // shared by every thread!

static String label(int n) {
    sb.setLength(0);       // thread A clears it...
    sb.append("#");        // ...thread B clears it and appends too...
    sb.append(n);
    return sb.toString();  // ...and A returns B's text
}
```

Making `sb` a local variable inside `label` fixes it, with no lock.

```code
title: Confine the builder
hint: The `static` field is the problem: every thread uses the same `StringBuilder`.
hint: Make a new `StringBuilder` inside `label`, as a local variable. Each call then has its own.
hint: Write `StringBuilder sb = new StringBuilder();` as the first line of `label`, and delete the `static` field.
Several threads call `label(n)` at the same time. Make every call return `"#"` followed by its own `n`, with no lock. Keep the `Thread.yield()`.

~~~starter
static StringBuilder sb = new StringBuilder();

static String label(int n) {
    sb.setLength(0);
    sb.append("#");
    Thread.yield();
    sb.append(n);
    return sb.toString();
}
~~~
~~~check
Check.repeat("4 threads call label(n) 500 times each: every result is \"#\" + n", 10, () -> {
    boolean[] ok = {true, true, true, true};
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) {
        int me = i;
        ts[i] = new Thread(() -> { for (int k = 0; k < 500; k++) { int n = me * 1000 + k; if (!("#" + n).equals(label(n))) ok[me] = false; } });
        ts[i].start();
    }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return ok[0] && ok[1] && ok[2] && ok[3];
}, "some call returned another thread's text. Is the StringBuilder still shared?");
Check.check("label(7)", "#7", () -> label(7));
~~~
~~~solution
static String label(int n) {
    StringBuilder sb = new StringBuilder();
    sb.append("#");
    Thread.yield();
    sb.append(n);
    return sb.toString();
}
~~~
```

**Immutability** means the data never changes after it is made. An immutable object can be shared by any number of threads with no lock, because there are no writes to race with. But it must be **really** immutable, including everything it points to. Recall from the Mutability lesson: `final` stops the field being reassigned, not the object it points to from changing.

```java
final class Menu {
    private final Map<String, Integer> prices;
    Menu(Map<String, Integer> prices) { this.prices = prices; }   // keeps the caller's map!
    Map<String, Integer> prices() { return prices; }               // hands it out!
}
```

This `Menu` is not immutable. Whoever made it still holds the map and can change it, and anyone who calls `prices()` can change it too, from any thread, while others read. The fix is the one from the Mutability lesson: copy on the way in with `Map.copyOf(prices)` (the `Map` version of `List.copyOf`, which makes an unmodifiable copy). An unmodifiable map can then be handed out safely.

```code
mode: class
title: Make the menu immutable
hint: Two leaks: the constructor keeps the caller's map, and the getter hands out the menu's own map.
hint: In the constructor, write `this.prices = Map.copyOf(prices);`. That copy belongs to the menu alone and cannot be changed.
hint: The getter can now return `prices` as it is: anyone who tries to `put` into it gets an `UnsupportedOperationException`.
Make `Menu` truly immutable, so threads can share it with no lock.

~~~starter
import java.util.*;

final class Menu {
    private final Map<String, Integer> prices;

    Menu(Map<String, Integer> prices) {
        this.prices = prices;
    }

    int price(String item) {
        return prices.getOrDefault(item, -1);
    }

    Map<String, Integer> prices() {
        return prices;
    }
}
~~~
~~~check
import java.util.*;
Check.check("price of tea after the caller changes its own map", 3, () -> {
    Map<String, Integer> m = new HashMap<>(Map.of("tea", 3));
    Menu menu = new Menu(m);
    m.put("tea", 99);
    return menu.price("tea");
});
Check.check("price of tea after someone tries to change menu.prices()", 3, () -> {
    Menu menu = new Menu(new HashMap<>(Map.of("tea", 3)));
    try { menu.prices().put("tea", 99); } catch (UnsupportedOperationException e) { }
    return menu.price("tea");
});
Check.check("price(\"cake\") for a missing item", -1, () -> new Menu(Map.of("tea", 3)).price("cake"));
~~~
~~~solution
import java.util.*;

final class Menu {
    private final Map<String, Integer> prices;

    Menu(Map<String, Integer> prices) {
        this.prices = Map.copyOf(prices);
    }

    int price(String item) {
        return prices.getOrDefault(item, -1);
    }

    Map<String, Integer> prices() {
        return prices;
    }
}
~~~
```

## Step 3: Writing the argument

Write the argument as a comment next to the rep invariant, from the Rep invariants lesson. The RI says which field values are legal; the thread-safety argument says why no interleaving can break it. For a signup sheet:

```java
// Rep invariant: names is not null, contains no nulls and no duplicates.
// Thread safety:
//   - names is the only mutable state, and it points to a mutable ArrayList.
//   - every access to names is inside a synchronized method, so all use the lock of this.
//   - sign's check (contains) and add happen inside one synchronized method,
//     so no other thread can add the same name in between.
//   - names is private and never returned, so no other code can reach the list.
```

A good argument names **every** piece of mutable state, the rule each access follows, and the compound actions that must happen as one. If someone later adds a field (say, a `lastSigned` string set outside the lock), the argument no longer covers the whole representation, and that tells you the class is no longer proven safe.

Two cautions about locks:

- **Do not hold a lock while waiting on slow work** (a network request, a disk read). Every other thread that needs the lock waits too. Copy what you need under the lock, do the slow work outside it, then take the lock again to store the result.
- **Deadlock.** If thread A holds lock 1 and waits for lock 2, while thread B holds lock 2 and waits for lock 1, neither can ever go on. A wait that no thread can break, a cycle, is a **deadlock**.

```quiz
`Inventory` has `private final Map<String, Integer> stock` (a `HashMap`) and every method is `synchronized`. A teammate adds `private int reserveCalls;` and increments it in a new, unsynchronized `logCall()` method. The old argument said "stock is the only mutable state; all access holds the lock of this." What is true now?

- [x] The argument no longer covers the whole rep: `reserveCalls` is new shared mutable state, and `logCall` touches it without the lock.
- [ ] Still safe: `stock` is still fully protected, and that is what matters. :: Thread safety covers every piece of shared mutable state. `reserveCalls++` can now lose updates.
- [ ] Still safe: an `int` field is atomic. :: Reading or writing an `int` once is a single step, but `++` is read, add, write.
- [ ] Still safe, because the class's other methods are `synchronized`. :: A lock only stops code that asks for it. `logCall` does not.

> An argument is a claim about all the state. A new field means a new line in it: either `logCall` takes the same lock, or `reserveCalls` becomes an `AtomicInteger`. Rereading the argument after a change is how you catch this.
```

```quiz
Thread A runs `synchronized (x) { synchronized (y) { ... } }`. At the same time thread B runs `synchronized (y) { synchronized (x) { ... } }`. A has taken `x` and B has taken `y`. What happens next?

- [x] Deadlock: A waits for `y`, which B holds, and B waits for `x`, which A holds. Neither can ever go on.
- [ ] Java's locks are re-entrant, so both go on. :: Re-entrancy only lets a thread re-take a lock **it** holds. A does not hold `y`.
- [ ] One of them throws an exception and lets go. :: Java does not detect this for `synchronized`; both just wait forever.
- [ ] It is slow but finishes: each waits until the other is done. :: Neither can be done: each one is stuck waiting inside its first block.

> Each thread holds the lock the other one needs, and waits for the other's: a cycle. No release ever comes, so both wait forever. Waiting for a lock is normal; a cycle of waits is the bug.
```

```code
mode: class
title: Do the slow part outside the lock
hint: `slowFetch` takes half a second, and `refresh` calls it while holding the board's lock. Every `get` waits for it.
hint: Call `slowFetch(stop)` first, before taking the lock, and keep the result in a local variable.
hint: Then store it under the lock: `synchronized (this) { minutes.put(stop, m); }`. Take `synchronized` off the method's first line.
Some threads call `refresh(stop)` to fetch a new arrival time; many others call `get(stop)` to show it. Make sure `get` never has to wait for a fetch. `minutes` must still be used only under the lock.

`slowFetch` stands in for a slow network call: `Thread.sleep(500)` pauses it for half a second. Leave `slowFetch` as it is. The first check swaps in its own `slowFetch` that waits for a signal, so it can call `get` in the middle of a fetch.

~~~starter
import java.util.*;

class Board {
    private final Map<String, Integer> minutes = new HashMap<>();

    int slowFetch(String stop) {
        try { Thread.sleep(500); } catch (InterruptedException e) { }
        return stop.length();
    }

    synchronized void refresh(String stop) {
        minutes.put(stop, slowFetch(stop));
    }

    synchronized int get(String stop) {
        return minutes.getOrDefault(stop, -1);
    }
}
~~~
~~~check
import java.util.concurrent.*;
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
Check.check("get(\"x\") while refresh(\"main\") is in the middle of its fetch", "does not wait", () -> {
    CountDownLatch inFetch = new CountDownLatch(1), go = new CountDownLatch(1);
    Board b = new Board() {
        int slowFetch(String stop) {
            inFetch.countDown();
            try { go.await(2, TimeUnit.SECONDS); } catch (InterruptedException e) { }
            return stop.length();
        }
    };
    Thread r = new Thread(() -> b.refresh("main"));
    r.setDaemon(true);
    r.start();
    try { if (!inFetch.await(1, TimeUnit.SECONDS)) return "refresh never called slowFetch"; } catch (InterruptedException e) { }
    Thread g = new Thread(() -> b.get("x"));
    g.setDaemon(true);
    g.start();
    String s = LockWatch.watch(g, b);
    go.countDown();
    return s;
});
Check.check("refresh(\"oak\") stores its result under the board's lock", "waits", () -> {
    Board b = new Board() {
        int slowFetch(String stop) { return stop.length(); }
    };
    Thread r = new Thread(() -> b.refresh("oak"));
    r.setDaemon(true);
    synchronized (b) {
        r.start();
        return LockWatch.watch(r, b);
    }
});
Check.check("after two refreshes at once, get(\"main\") and get(\"oak\")", java.util.List.of(4, 3), () -> {
    Board b = new Board();
    Thread r1 = new Thread(() -> b.refresh("main")), r2 = new Thread(() -> b.refresh("oak"));
    r1.start(); r2.start();
    try { r1.join(); r2.join(); } catch (InterruptedException e) { }
    return java.util.List.of(b.get("main"), b.get("oak"));
});
Check.check("get(\"main\") before any refresh", -1, () -> new Board().get("main"));
~~~
~~~solution
import java.util.*;

class Board {
    private final Map<String, Integer> minutes = new HashMap<>();

    int slowFetch(String stop) {
        try { Thread.sleep(500); } catch (InterruptedException e) { }
        return stop.length();
    }

    void refresh(String stop) {
        int m = slowFetch(stop);
        synchronized (this) {
            minutes.put(stop, m);
        }
    }

    synchronized int get(String stop) {
        return minutes.getOrDefault(stop, -1);
    }
}
~~~
```

## Step 4: Put it together: a thread-safe inventory

The last task is a store's inventory used by many checkout threads. `reserve(item, n)` is a check-then-act: "if at least `n` are available, take `n`". It must never sell stock that is not there.

```quiz
Which thread-safety argument fits a correct `Inventory` that keeps `private final Map<String, Integer> stock = new HashMap<>();`?

- [x] `stock` is the only mutable state; it is private and never returned; every method that reads or writes it is `synchronized`, so all use the lock of `this`; `reserve`'s check and update happen inside one synchronized method.
- [ ] `stock` is `final`, so it cannot change, so the class is immutable. :: `final` fixes which map `stock` points to. The map's contents change on every restock and reserve.
- [ ] `reserve` is `synchronized`, so the class is thread-safe. :: `restock` and `available` touch `stock` too. If they skip the lock, they can run in the middle of a `reserve`.
- [ ] Each `HashMap` call is atomic, so no lock is needed. :: A `HashMap` makes no promises at all for several threads, and `reserve` makes several calls that must act as one.

> A complete argument names all the mutable state (`stock`), the one rule every access follows (the lock of `this`), and the compound action that must be one step (`reserve`'s check and update). It also notes that no reference escapes, so no code outside the class can touch the map without the lock.
```

Write `Inventory` in the editor below. The stub has a constructor and three methods, and the tests call exactly these:

- `public Inventory()`: makes an empty inventory, where every item has 0 available.
- `public void restock(String item, int n)`: adds `n` units of `item`. Throws `IllegalArgumentException` if `item` is `null` or `n <= 0`.
- `public boolean reserve(String item, int n)`: if at least `n` units of `item` are available, removes `n` of them and returns `true`. Otherwise it changes nothing and returns `false`. Throws `IllegalArgumentException` if `item` is `null` or `n <= 0`.
- `public int available(String item)`: returns how many units of `item` are available, and `0` for an item that was never restocked.

You choose the fields; a `HashMap<String, Integer>` from item name to count is natural. Add a comment above the field with its rep invariant and your thread-safety argument, in the shape of Step 3. The grading tests run 8 threads at the same time, 20 times over, and check that no reservation or restock is lost and stock never goes below 0.

```exercise
title: A thread-safe inventory
file: src/main/java/practice/threads/Inventory.java
smoke: practice.threads.InventorySmokeTest
grade: practice.threads.InventoryGradeTest
solution: solutions/Inventory.java
```

## Recap

- A **thread-safety argument** names every piece of shared mutable state and the strategy that protects it.
- Four strategies: **confinement** (only one thread uses it), **immutability** (it never changes, including what it points to), a **thread-safe type** (single atomic calls), and a **lock** (every access holds the same one).
- Confinement breaks when a reference escapes to a shared place. Immutability breaks when a `final` field points to something mutable that others can reach.
- Write the argument next to the rep invariant, and update it whenever a field is added.
- Do not hold a lock during slow work. Two threads that each hold one lock and wait for the other's are **deadlocked**.
