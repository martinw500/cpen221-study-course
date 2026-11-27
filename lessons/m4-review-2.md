# Review: shared memory and networking

By the end of this lesson you can spot which problem a shared-data or networking question is about (a race, a wrong lock, a compound action, a split message, a retry) and write the fix.

The steps are mixed on purpose. In a real server one class can have several of these problems at once. The last step puts them together in one class that many client threads share.

## Step 1: Races and the same lock

Three facts from the Shared memory unit:

- A **race condition** is a bug where the result depends on how threads interleave. `n = n + 1` is three steps (read, add, write), and a check followed by an action (`if (x < max) x = x + 1`) is also a race.
- A lock gives **mutual exclusion**: only one thread at a time runs the code it guards. `synchronized` locks an object.
- Two blocks exclude each other only if they lock the **same object**. Every method that touches a piece of shared data, reads included, must use that one lock.

```quiz
A server makes a new `Handler` object for each client. Each client thread calls `done()` on its **own** handler. (Recall: a `static` field has one copy for the whole class.)

~~~java
class Handler {
    static int served = 0;

    synchronized void done() {
        served = served + 1;
    }
}
~~~

Two clients are connected, and each client thread calls `done()` 1000 times at the same time. Can `served` end up below 2000?

- [ ] No: `done()` is `synchronized`, so only one thread at a time can run it. :: A `synchronized` method locks `this`, the object it is called on. Each thread calls it on its own handler, so the two threads hold two different locks and never wait for each other.
- [x] Yes: the threads lock two different objects (their own handlers), but they change the same `served`, so an update can be lost.
- [ ] No: each handler is a different object, so the threads never touch the same data. :: `served` is `static`, so there is only one `served`, shared by every handler.
- [ ] Yes, but only because `served` is not `volatile`. :: `volatile` would not help. `served = served + 1` is still read, add, write, and both threads can read the same value.

> A lock protects data only if every thread that touches the data takes the **same** lock. A `synchronized` method locks `this`, and here `this` is a different handler in each thread. The data, though, is one `static` field. The fix is one lock that every handler shares, such as one `static final Object` that `done()` locks, or an `AtomicInteger`.
```

```code
mode: class
title: Never sell more than the limit
hint: The race is a check (`sold < limit`) followed by an action (`sold = s + 1`). Both must happen with no other thread in between.
hint: Make `sell` a `synchronized` method.
hint: `sold()` reads the same field, so it needs the same lock: make it `synchronized` too.
`Tickets` sells tickets up to a limit. Several threads call `sell` at the same time, and it sometimes sells too many, or counts wrongly. Make the class thread-safe.

The `Thread.yield()` is there to make the race show up on every run. Leave it in.

~~~starter
class Tickets {
    private int sold = 0;

    boolean sell(int limit) {
        if (sold < limit) {
            int s = sold;
            Thread.yield();
            sold = s + 1;
            return true;
        }
        return false;
    }

    int sold() {
        return sold;
    }
}
~~~
~~~check
Check.check("one thread: sell(2) three times", java.util.List.of(true, true, false), () -> {
    Tickets t = new Tickets();
    return java.util.List.of(t.sell(2), t.sell(2), t.sell(2));
});
Check.repeat("4 threads each try sell(150) 100 times: exactly 150 sold, and sell returned true 150 times", 10, () -> {
    Tickets t = new Tickets();
    int[] ok = new int[4];
    java.util.concurrent.CountDownLatch gate = new java.util.concurrent.CountDownLatch(1);
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) {
        int me = i;
        ts[i] = new Thread(() -> {
            try { gate.await(); } catch (InterruptedException e) { return; }
            for (int k = 0; k < 100; k++) if (t.sell(150)) ok[me]++;
        });
        ts[i].start();
    }
    gate.countDown();
    for (Thread th : ts) try { th.join(); } catch (InterruptedException e) { return false; }
    return t.sold() == 150 && ok[0] + ok[1] + ok[2] + ok[3] == 150;
}, "the count is wrong: more tickets sold than the limit, or sold() disagrees with the true replies. Do sell and sold use the same lock?");
~~~
~~~solution
class Tickets {
    private int sold = 0;

    synchronized boolean sell(int limit) {
        if (sold < limit) {
            int s = sold;
            Thread.yield();
            sold = s + 1;
            return true;
        }
        return false;
    }

    synchronized int sold() {
        return sold;
    }
}
~~~
```

## Step 2: Atomicity and visibility

Two different things can go wrong with shared data:

- **Atomicity:** a group of steps that other threads must see as one step. `n++` and check-then-act are not atomic.
- **Visibility:** whether one thread ever sees another thread's write. Without a happens-before link (a lock release then acquire, `start()`, `join()`, or a `volatile` write then read) a thread may keep reading an old value forever.

Each tool fixes some of this:

- `volatile` fixes visibility only. It suits a flag that one thread sets and another reads.
- `AtomicInteger` makes one value's read-add-write atomic, with no lock.
- `synchronized` fixes both, and can cover several fields at once.

```quiz
A chat server has these fields. Every client thread uses them, and there are no locks anywhere. Which fields are safe as they are? Select all.

~~~java
// An admin thread sets it to true once. Every client thread checks it in its loop.
private volatile boolean closing = false;

// Each client thread runs online++ when it connects.
private volatile int online = 0;

// Each client thread runs sent.incrementAndGet() for every message.
private final AtomicInteger sent = new AtomicInteger(0);

// Main sets it once, before it starts any client thread. Nobody changes it after that.
private String welcome;

// Each client thread runs: if (mine > best) best = mine;   (mine is its own local count)
private int best = 0;
~~~

- [x] `closing`
- [ ] `online` :: `volatile` makes every read see the latest value, but `online++` is still read, add, write. Two threads can read the same value, and one update is lost.
- [x] `sent`
- [x] `welcome`
- [ ] `best` :: This is check-then-act. Two threads can both pass the check, and the slower one can then write a smaller number over a bigger one. Nothing makes `best` visible to other threads either.

> `closing` is a flag that one thread sets: `volatile` is enough. `sent` changes only through one atomic call. `welcome` is written before `start()`, and `start()` is a happens-before link, so every client thread sees it, and nobody changes it later. `online++` and the check on `best` are groups of steps that must happen as one, and `volatile` cannot do that.
```

```code
mode: class
title: Hand out unique request ids
hint: Replace the `int` field with `private final AtomicInteger last = new AtomicInteger(0);`.
hint: `incrementAndGet()` adds 1 and gives back the new value, all in one atomic step.
hint: `nextId()` is just `return last.incrementAndGet();`. Do not add 1 and then call `get()` as two steps: another thread can slip in between.
A server gives every request a unique id: 1, 2, 3, and so on. Many client threads call `nextId()` on one `IdMaker` at the same time, and at the moment two of them can get the same id. Fix it with an `AtomicInteger`, and do not use `synchronized`.

~~~starter
import java.util.concurrent.atomic.AtomicInteger;

class IdMaker {
    private int last = 0;

    int nextId() {
        int id = last + 1;
        Thread.yield();
        last = id;
        return id;
    }
}
~~~
~~~check
import java.util.*;
Check.check("IdMaker keeps its count in an AtomicInteger, with no synchronized methods", true, () -> {
    boolean atomic = false;
    for (java.lang.reflect.Field f : IdMaker.class.getDeclaredFields())
        if (f.getType() == java.util.concurrent.atomic.AtomicInteger.class) atomic = true;
    for (java.lang.reflect.Method m : IdMaker.class.getDeclaredMethods())
        if (java.lang.reflect.Modifier.isSynchronized(m.getModifiers())) return false;
    return atomic;
});
Check.check("one thread: nextId() three times", List.of(1, 2, 3), () -> {
    IdMaker m = new IdMaker();
    return List.of(m.nextId(), m.nextId(), m.nextId());
});
Check.repeat("4 threads each take 500 ids: all 2000 ids are different, from 1 to 2000", 10, () -> {
    IdMaker m = new IdMaker();
    int[][] got = new int[4][500];
    java.util.concurrent.CountDownLatch gate = new java.util.concurrent.CountDownLatch(1);
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) {
        int me = i;
        ts[i] = new Thread(() -> {
            try { gate.await(); } catch (InterruptedException e) { return; }
            for (int k = 0; k < 500; k++) got[me][k] = m.nextId();
        });
        ts[i].start();
    }
    gate.countDown();
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    Set<Integer> ids = new HashSet<>();
    for (int[] row : got) for (int id : row) if (id >= 1 && id <= 2000) ids.add(id);
    return ids.size() == 2000;
}, "two threads got the same id. Is nextId one atomic call that both adds 1 and returns the new value?");
~~~
~~~solution
import java.util.concurrent.atomic.AtomicInteger;

class IdMaker {
    private final AtomicInteger last = new AtomicInteger(0);

    int nextId() {
        return last.incrementAndGet();
    }
}
~~~
```

## Step 3: Thread-safe parts, unsafe whole

A `ConcurrentHashMap` makes each **single call** atomic. It does not make two calls in a row atomic. `if (!map.containsKey(k)) map.put(k, v)` is **check-then-act**: two threads can both see "missing", and both act.

Use one atomic call for the whole action:

- `map.putIfAbsent(k, v)`: put only if the key is missing. It returns the old value, or `null` if it put the new one.
- `map.merge(k, 1, Integer::sum)`: if the key is missing, store `1`; otherwise store the old value plus `1`.
- `map.computeIfAbsent(k, f)`: make the value with `f` only if the key is missing.

```quiz
A server keeps a `ConcurrentHashMap<String, Integer> visits`. Two threads handle the same user at the same moment. Which code can lose a visit?

- [ ] `visits.merge(user, 1, Integer::sum);` :: `merge` does the read and the write in one atomic call, so no visit is lost.
- [x] `visits.put(user, visits.getOrDefault(user, 0) + 1);`
- [ ] `visits.putIfAbsent(user, 0);` :: This only puts a starting value if there is none. Two threads doing it at once are harmless: one puts `0`, the other sees it and does nothing.
- [ ] `visits.get(user);` :: A single read cannot lose anything. It may see an older count, but it changes nothing.

> `ConcurrentHashMap` makes `getOrDefault` and `put` safe one at a time. In the second line, both threads can read the same old count, and then both put the same new count, so one visit is lost. `merge` does it in one call.
```

The same problem shows up when a thread must be the **only one** to do something, such as claiming a seat. Here the answer of the single call matters: `putIfAbsent` returns `null` only to the thread that actually put the value.

```code
mode: class
title: Claim a seat exactly once
hint: The check (`containsKey`) and the action (`put`) are two calls, so two threads can both pass the check.
hint: Use one call, `taken.putIfAbsent(seat, true)`. It returns `null` only if this call put the value.
hint: So `claim` is just `return taken.putIfAbsent(seat, true) == null;`.
`claim(seat)` must return `true` to exactly one caller for each seat, and `false` to everyone who comes later. At the moment, two threads can both get `true` for the same seat. Fix it without a lock.

~~~starter
import java.util.*;
import java.util.concurrent.*;

class Seats {
    private final Map<Integer, Boolean> taken = new ConcurrentHashMap<>();

    boolean claim(int seat) {
        if (taken.containsKey(seat)) {
            return false;
        }
        Thread.yield();
        taken.put(seat, true);
        return true;
    }
}
~~~
~~~check
Check.check("one thread: claim(5), claim(5), claim(6)", java.util.List.of(true, false, true), () -> {
    Seats s = new Seats();
    return java.util.List.of(s.claim(5), s.claim(5), s.claim(6));
});
Check.repeat("4 threads each claim seats 0 to 1999: exactly 2000 claims return true", 10, () -> {
    Seats s = new Seats();
    java.util.concurrent.CountDownLatch gate = new java.util.concurrent.CountDownLatch(1);
    int[] won = new int[4];
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) {
        int me = i;
        ts[i] = new Thread(() -> {
            try { gate.await(); } catch (InterruptedException e) { return; }
            for (int k = 0; k < 2000; k++) if (s.claim(k)) won[me]++;
        });
        ts[i].start();
    }
    gate.countDown();
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    return won[0] + won[1] + won[2] + won[3] == 2000;
}, "a seat was claimed by two threads, or by none. Is the check and the put one atomic call?");
~~~
~~~solution
import java.util.*;
import java.util.concurrent.*;

class Seats {
    private final Map<Integer, Boolean> taken = new ConcurrentHashMap<>();

    boolean claim(int seat) {
        return taken.putIfAbsent(seat, true) == null;
    }
}
~~~
```

## Step 4: Messages and retries

Two ideas from the Networking unit.

**A read is not a message.** TCP gives an ordered stream of bytes with no boundaries. One read can hold half a message, one message, or several. A line protocol ends each message with `'\n'`. Text after the last newline is not a message yet: keep it for the next read. An empty line is a message.

**Silence is not an answer.** When a reply never arrives, the client cannot tell whether the request was lost, never started, or done with the reply lost. Read-only requests (`GET`) and idempotent ones (`SET x = 5`: the same result if repeated) can simply be sent again. An effect that piles up (`ADD 10`) needs a unique id: the client makes it once and sends the same id on every retry, and the server remembers the ids it has handled.

```quiz
A server uses a line protocol and keeps one buffer for this connection. After a few reads, the buffer holds `"PUT x 5\nGET x\nGE"`. What should the server do now? Select all.

- [x] Handle `PUT x 5`, then `GET x`, in that order.
- [x] Keep `GE` in the buffer, and put the next read after it.
- [ ] Reply "unknown command" to `GE`. :: `GE` is not a message yet, because no `'\n'` follows it. The next read may start with `T x\n`, which makes it `GET x`.
- [ ] Throw `GE` away, because the next read starts a new message. :: The stream has no boundaries between reads. The next read carries on from exactly where this one stopped.
- [ ] Wait to handle `PUT x 5` until the whole buffer ends with a newline. :: A message is complete as soon as its own `'\n'` arrives. On a busy connection the buffer may never end with a newline, so the server would never answer.

> Each `'\n'` ends one message, so two are complete and can be handled now, in the order they came. The text after the last newline is the start of the next message. Keep it and add the next read after it: `"GE"` followed by `"T x\n"` is `"GET x\n"`, one more complete message.
```

```code
title: The last complete message
hint: The reads belong to one stream, so first join them all into one `String` (a `StringBuilder`, then `toString()`).
hint: `int end = all.lastIndexOf('\n');` is where the last complete message ends. If it is `-1`, no message is complete, so return `null`.
hint: Cut off that last newline and everything after it: `String before = all.substring(0, end);`. The message is what comes after the last newline in `before`: `before.substring(before.lastIndexOf('\n') + 1)`. If `before` has no newline, that is `-1 + 1 = 0`, so you get all of `before`, which is right.
Write `static String lastMessage(List<String> reads)`. The reads are the pieces of one connection's stream, in order. Return the most recent complete message (the text between the last two newlines, or from the start up to the first newline), without its newline. Return `null` if no message is complete yet. An empty line counts as a message, and `""` is not `null`.

For example, `["ab\ncd", "e\nf"]` gives `"cde"`, because `f` is still waiting for its newline.

~~~starter
import java.util.*;

static String lastMessage(List<String> reads) {
    return null;
}
~~~
~~~check
import java.util.*;
Check.check("lastMessage([\"ab\\ncd\", \"e\\nf\"])", "cde", () -> lastMessage(List.of("ab\ncd", "e\nf")));
Check.check("lastMessage([\"he\", \"llo\"]) (no newline yet)", null, () -> lastMessage(List.of("he", "llo")));
Check.check("lastMessage([\"x\\n\", \"\\n\"]) (an empty line)", "", () -> lastMessage(List.of("x\n", "\n")));
Check.check("lastMessage([\"a\\nb\", \"\\n\"])", "b", () -> lastMessage(List.of("a\nb", "\n")));
Check.check("lastMessage([\"hi\\n\"])", "hi", () -> lastMessage(List.of("hi\n")));
Check.check("lastMessage([])", null, () -> lastMessage(List.of()));
~~~
~~~solution
import java.util.*;

static String lastMessage(List<String> reads) {
    StringBuilder sb = new StringBuilder();
    for (String r : reads) {
        sb.append(r);
    }
    String all = sb.toString();
    int end = all.lastIndexOf('\n');
    if (end == -1) {
        return null;
    }
    String before = all.substring(0, end);
    return before.substring(before.lastIndexOf('\n') + 1);
}
~~~
```

```quiz
A phone app controls a smart speaker over the network. After silence, which requests can the app simply send again, with no id, and no harm? Select all.

- [x] `GET volume` (ask what the volume is)
- [x] `SET volume 7` (make the volume 7)
- [x] `MUTE` (turn the sound off)
- [ ] `VOLUME UP` (add 1 to the volume) :: If the first one was done and only its reply was lost, a retry adds 1 again, so the volume goes up by 2.
- [ ] `TOGGLE light` (on becomes off, off becomes on) :: Twice is not the same as once: the second toggle undoes the first. If the first one was done, a retry leaves the light where it started.
- [ ] `NEXT song` (skip ahead one song) :: A retry after a lost reply skips two songs.

> `GET` changes nothing. `SET volume 7` and `MUTE` are idempotent: they say what the final state is, so once or twice ends the same. `VOLUME UP` and `NEXT` pile up, and `TOGGLE` flips back. All three change the state again on a repeat. For those, the app sends a unique id with the request, and the same id on every retry, so the speaker can spot a repeat.
```

```code
title: Try again after silence
hint: A loop that runs at most `maxTries` times: `for (int i = 0; i < maxTries; i++)`.
hint: Each time, call `server.apply(request)`. The server gives `null` when it is silent. If you get a reply that is not `null`, return it right away.
hint: Send the same `request` string every time, so the server sees the same id. After the loop, return `"FAILED"`.
Write `static String sendWithRetry(Function<String, String> server, String request, int maxTries)`. Call `server.apply(request)` up to `maxTries` times. `server.apply` returns `null` when the server stays silent. Return the first reply that is not `null`. If every try is silent, return `"FAILED"`. Send the same `request` text on every try, because it holds the request's id.

~~~starter
import java.util.function.Function;

static String sendWithRetry(Function<String, String> server, String request, int maxTries) {
    return null;
}
~~~
~~~check
import java.util.*;
import java.util.function.Function;
List<String> seen = new ArrayList<>();
int[] silent = {2};
Function<String, String> flaky = req -> { seen.add(req); return silent[0]-- > 0 ? null : "OK 10"; };
Check.check("flaky server (silent twice), maxTries 3: reply", "OK 10", () -> sendWithRetry(flaky, "ADD r1 10", 3));
Check.check("the requests the server saw (same id each time)", List.of("ADD r1 10", "ADD r1 10", "ADD r1 10"), () -> seen);
List<String> seen2 = new ArrayList<>();
Check.check("always silent, maxTries 2: reply", "FAILED", () -> sendWithRetry(r -> { seen2.add(r); return null; }, "GET", 2));
Check.check("number of tries when always silent, maxTries 2", 2, () -> seen2.size());
List<String> seen3 = new ArrayList<>();
Check.check("answers at once: reply, and one request only", List.of("OK", "1"), () -> List.of(sendWithRetry(r -> { seen3.add(r); return "OK"; }, "GET", 5), String.valueOf(seen3.size())));
~~~
~~~solution
import java.util.function.Function;

static String sendWithRetry(Function<String, String> server, String request, int maxTries) {
    for (int i = 0; i < maxTries; i++) {
        String reply = server.apply(request);
        if (reply != null) {
            return reply;
        }
    }
    return "FAILED";
}
~~~
```

## Step 5: Put it together: a log shared by every client thread

A threaded server accepts a connection, starts a new thread for that client, and goes back to `accept()`. Each client thread has its **own local variables**, but all the client threads share the server's **fields**. A server that counts requests per client has exactly this shape:

```java
RequestLog log = new RequestLog();          // one object, shared by every client thread
// in the accept loop, for each client:
new Thread(() -> {                          // (try/catch for IOException left out)
    String line;
    while ((line = in.readLine()) != null) {
        log.record(clientName);              // many threads call this at once
    }
}).start();
```

`RequestLog` is a map from client name to request count. It has three methods, and all of them can run at the same time on different threads:

- `record(client)` adds 1 to that client's count.
- `count(client)` returns that client's count (`0` for an unknown client).
- `total()` returns the sum of all the counts.

```code
mode: class
title: A thread-safe RequestLog
hint: The map is private and shared by all client threads. Choose one lock for it, for example `this`, and use it in every method that touches the map.
hint: Make `record`, `count` and `total` all `synchronized`. Reads need the lock too: a `HashMap` can break while another thread is changing it.
hint: A `ConcurrentHashMap` with `merge` would also work for `record`, but then `total()` could add up counts while other threads are still changing them. `synchronized` on every method keeps the three methods simple and consistent.
Make `RequestLog` thread-safe. The checks start four client threads that record 300 requests each, split across three clients, while a fifth thread keeps calling `total()`.

~~~starter
import java.util.*;

class RequestLog {
    private final Map<String, Integer> counts = new HashMap<>();

    void record(String client) {
        int old = counts.getOrDefault(client, 0);
        Thread.yield();
        counts.put(client, old + 1);
    }

    int count(String client) {
        return counts.getOrDefault(client, 0);
    }

    int total() {
        int sum = 0;
        for (int c : counts.values()) {
            sum += c;
        }
        return sum;
    }
}
~~~
~~~check
import java.util.*;
Check.check("one thread: record(ann) twice, record(bo), then count(ann), count(bo), count(cy), total()", List.of(2, 1, 0, 3), () -> {
    RequestLog l = new RequestLog();
    l.record("ann"); l.record("ann"); l.record("bo");
    return List.of(l.count("ann"), l.count("bo"), l.count("cy"), l.total());
});
Check.repeat("4 client threads x 300 records: every count and the total are right, and total() never throws or goes down", 10, () -> {
    RequestLog l = new RequestLog();
    String[] names = {"ann", "bo", "cy", "ann"};
    Thread[] ts = new Thread[4];
    boolean[] bad = {false};
    java.util.concurrent.atomic.AtomicBoolean done = new java.util.concurrent.atomic.AtomicBoolean(false);
    Thread reader = new Thread(() -> {
        int last = 0;
        try {
            while (!done.get()) { int t = l.total(); if (t < last) bad[0] = true; last = t; }
        } catch (RuntimeException e) { bad[0] = true; }
    });
    reader.start();
    for (int i = 0; i < 4; i++) {
        String me = names[i];
        ts[i] = new Thread(() -> { for (int k = 0; k < 300; k++) l.record(me); });
        ts[i].start();
    }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { return false; }
    done.set(true);
    try { reader.join(); } catch (InterruptedException e) { return false; }
    return !bad[0] && l.count("ann") == 600 && l.count("bo") == 300 && l.count("cy") == 300 && l.total() == 1200;
}, "a count was lost, or total() went wrong while other threads were recording. Do all three methods use the same lock?");
~~~
~~~solution
import java.util.*;

class RequestLog {
    private final Map<String, Integer> counts = new HashMap<>();

    synchronized void record(String client) {
        int old = counts.getOrDefault(client, 0);
        Thread.yield();
        counts.put(client, old + 1);
    }

    synchronized int count(String client) {
        return counts.getOrDefault(client, 0);
    }

    synchronized int total() {
        int sum = 0;
        for (int c : counts.values()) {
            sum += c;
        }
        return sum;
    }
}
~~~
```

Now explain why your design is safe. A **thread-safety argument** names every piece of shared mutable state and the strategy that protects it. The four strategies are confinement (only one thread uses it), immutability, a thread-safe type, and a lock.

```quiz
Which is a correct thread-safety argument for the `synchronized` `RequestLog` you just wrote?

- [ ] Each client thread has its own local variable `line`, so `counts` is confined to one thread. :: Each `line` is confined, but `log` is one object that every client thread calls. So `counts`, inside it, is shared.
- [ ] `counts` is private, so only one thread can ever use it. :: `private` stops other classes from reaching the field, but all the client threads call the log's methods, so they all reach `counts` through them. That is shared, not confined.
- [x] `counts` is private and never returned or passed out, and every method that reads or writes it is `synchronized` on the same object, `this`, so only one thread is inside the map at a time.
- [ ] Only `record` writes, so only `record` needs `synchronized`; reads are harmless. :: A read can run while another thread is half way through a write, and can see a broken or stale value. Reads need the same lock.

> The argument names the shared state (`counts`) and the strategy (one lock, `this`, held in every method). It also says the map never escapes: if `total()` returned the map itself, a caller could use it with no lock. Write this next to the field, and revisit it whenever you add a method.
```

## Recap

- A race is a result that depends on interleaving. Two blocks exclude each other only if they lock the **same** object, and reads need that lock too.
- Atomicity (steps seen as one) and visibility (seeing a write at all) are different. `volatile` fixes visibility only, `AtomicInteger` one value's update, and `synchronized` both.
- A `ConcurrentHashMap` makes single calls atomic, not two calls in a row. Use `merge`, `putIfAbsent` or `computeIfAbsent` for the whole action.
- A read is not a message: keep the text after the last `'\n'` for the next read, and count an empty line as a message.
- After silence, read-only and idempotent requests can be repeated. Others need an id that the client reuses on every retry.
- Client threads share the server's objects. Argue thread safety by naming the shared state and its protection.
