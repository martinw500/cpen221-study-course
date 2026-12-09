# Practice questions: Part 5

Part 5 is on the final exam only. Its topic list is our reading of the syllabus: PR4 already covers streams, threads and fork-join, so Part 5 is the rest of Module 4 (shared memory, locks, thread-safety arguments and networking).

New practice questions for Part 5, with three short `code` tasks among them. No quiz came before the final for this part, so the questions copy the shapes of Quizzes 1 to 4: "which results are possible" with select-all options, "what happens next", "which argument is right". Trace each one on paper: write the steps of each thread in two columns and try different orders.

Words used all through the page:

- A **race condition** is a bug where the result depends on how the threads' steps interleave (which thread runs its next step when).
- A **lock** lets only one thread at a time run the code it guards. In Java every object is a lock: `synchronized (obj) { ... }` takes `obj`'s lock at the `{` (waiting if another thread holds it) and releases it at the `}`, even if the block is left by `return` or a throw. A `synchronized` method locks `this` for its whole body.
- **Atomic** means other threads see the steps as one: all done or none done, never half.
- **Visibility** is whether one thread sees another thread's write at all.

## Races

```quiz
`count` is a shared `int` that starts at `0`. Two threads each run this twice, with no lock:

~~~java
count = count + 1;
~~~

Each `count = count + 1` is three steps: read `count`, add 1, write `count`. When both threads are done, which values can `count` have? Select all.

- [ ] 0 :: Every write stores some value that was read plus 1, so the first write is at least 1, and nothing ever writes 0 again.
- [ ] 1 :: Look at the last write. It is some thread's second increment, and that thread's second read came after its own first write (at least 1). So the last write is at least 2.
- [x] 2
- [x] 3
- [x] 4
- [ ] 5 :: Four increments can add at most 4.

> 4 happens when the increments do not overlap. Every overlap where two threads read the same value loses one increment, so 3 and 2 are possible too. The smallest is 2, not 1: the final write is some thread's second increment, and that thread read `count` after its own first write had made it at least 1. So it writes at least 2.
```

```code
title: Replay two different updates
hint: Each thread has two steps. Keep where each thread is (`next[t]`: 0 means "read next", 1 means "write next") and what it read (`tmp[t]`). Use `t = 0` for A and `t = 1` for B.
hint: Step 0 for either thread: `tmp[t] = x;`. Step 1: thread A writes `x = tmp[0] + 1;` and thread B writes `x = tmp[1] * 2;`.
hint: After doing the step, `next[t]++`. Each letter does exactly one step of its thread.
A shared `int x` starts at `1`. Thread A runs `x = x + 1` and thread B runs `x = x * 2`. Each takes two steps: **read** `x` into its own temporary, then **write** the new value computed from that temporary. A schedule such as `"ABBA"` says which thread takes each next step. Write `static int replay(String schedule)` that returns `x` at the end. Every schedule has two `A`s and two `B`s.

For example, `replay("AABB")` is `4`: A reads 1 and writes 2, then B reads 2 and writes 4. And `replay("ABAB")` is `2`: both read 1, A writes 2, then B writes 1 * 2 = 2, so A's update is lost.

~~~starter
static int replay(String schedule) {
    int x = 1;
    int[] tmp = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        // TODO: one step of thread c
    }
    return x;
}
~~~
~~~check
Check.check("replay(\"AABB\")", 4, () -> replay("AABB"));
Check.check("replay(\"BBAA\")", 3, () -> replay("BBAA"));
Check.check("replay(\"ABAB\")", 2, () -> replay("ABAB"));
Check.check("replay(\"ABBA\")", 2, () -> replay("ABBA"));
Check.check("replay(\"BAAB\")", 2, () -> replay("BAAB"));
Check.check("replay(\"BABA\")", 2, () -> replay("BABA"));
~~~
~~~solution
static int replay(String schedule) {
    int x = 1;
    int[] tmp = new int[2];
    int[] next = new int[2];
    for (char c : schedule.toCharArray()) {
        int t = (c == 'A') ? 0 : 1;
        if (next[t] == 0) {
            tmp[t] = x;
        } else if (t == 0) {
            x = tmp[0] + 1;
        } else {
            x = tmp[1] * 2;
        }
        next[t]++;
    }
    return x;
}
~~~
```

```quiz
Same two threads: A runs `x = x + 1` and B runs `x = x * 2`, with `x` starting at `1`. Now each thread puts its line inside `synchronized (lock) { ... }`, on the same `lock` object. Which final values of `x` are possible now? Select all.

- [ ] 2 :: 2 needs both threads to read 1, so one thread's read falls between the other's read and write. The lock stops exactly that.
- [x] 3
- [x] 4
- [ ] Only one value: a lock makes the program deterministic. :: The lock decides that the two updates do not overlap. It does not decide which thread goes first.

> With the lock, each update runs as one step, so the only schedules left are AABB (A first: 1 + 1 = 2, then 2 * 2 = 4) and BBAA (B first: 1 * 2 = 2, then 2 + 1 = 3). The lost update (2) is gone, but the result still depends on which thread gets the lock first. A lock removes bad interleavings; it does not choose an order.
```

```quiz
A theatre sells its last seat. `left` is `1`, and two threads call `buy()` on the same `Show` at the same time. There is no lock.

~~~java
class Show {
    private int left = 1;
    boolean buy() {
        if (left > 0) {
            left = left - 1;
            return true;
        }
        return false;
    }
}
~~~

Which outcomes can happen? Each is (what the two calls return, `left` at the end). Select all.

- [x] (`true` and `false`, 0)
- [x] (`true` and `true`, 0)
- [x] (`true` and `true`, -1)
- [ ] (`false` and `false`, 1) :: Whichever thread checks first sees `left == 1`, so at least one call returns `true`.

> If one thread runs all of `buy` before the other checks, the second sees 0: the correct (`true`, `false`, 0). If both check while `left` is still 1, both sell. Then `left = left - 1` is itself read, subtract, write: if both read 1 before either writes, both write 0 (one sale is lost from the count); if the second reads after the first wrote 0, it writes -1. The check and the update must be one atomic step: make `buy` `synchronized`.
```

```quiz
A worker thread runs `while (!job.isDone()) { }` and then prints the result. Later, the main thread calls `job.finish()`. Nothing else touches `done`.

~~~java
class Job {
    private boolean done = false;
    synchronized void finish() { done = true; }
    boolean isDone() { return done; }
}
~~~

What can happen?

- [x] The worker may loop forever: it never takes the lock, so nothing guarantees it ever sees the write that `finish` made.
- [ ] It always works: `finish` is `synchronized`, so its write is safe. :: A lock only connects threads that both use it. The write is released with the lock, but the reader never acquires it.
- [ ] It always works: writing a `boolean` is a single step, so it is atomic. :: Atomic means "not seen half-done". The problem here is visibility: the reader may keep using an old value of `done` (for example, one kept in a register) and never look again.
- [ ] The worker throws an exception when the two threads touch `done` at once. :: Reading and writing a field never throws. The bug is silent.

> Visibility needs a **happens-before** link between the write and the read. Releasing a lock and then acquiring the **same** lock is one such link, so `isDone` must be `synchronized` too (or `done` must be `volatile`). This is why getters of shared state need the lock even though they only read.
```

```quiz
`hits` is declared `private volatile int hits;`, and `hit()` does `hits++`. Two threads each call `hit()` 1000 times, then both are joined. What can `hits` be?

- [ ] Always exactly 2000: `volatile` makes the field safe for threads. :: `volatile` makes each write visible to later reads. `hits++` is still read, add, write, and two threads can read the same value.
- [x] Any value from 2 up to 2000.
- [ ] Always less than 2000. :: If the threads never overlap, no update is lost.
- [ ] It does not compile: `++` is not allowed on a `volatile` field. :: It compiles. It just is not atomic.

> `volatile` gives visibility, not atomicity. Lost updates happen exactly as with a plain `int`. Use an `AtomicInteger` (`incrementAndGet()` is one atomic step) or `synchronized` for a counter. Like the two-thread count at the top of this page, the smallest possible result is 2.
```

## Locks and deadlock

A **deadlock** is a cycle of threads that each hold a lock and wait for a lock the next one holds, so none can ever go on. For example, thread 1 holds lock `a` and waits for `b`, while thread 2 holds `b` and waits for `a`. The standard fix is **lock ordering**: pick one global order for all locks (for example, by a unique id) and make every thread that needs two locks take them in that order. The slides show deadlock as a cycle but do not cover lock ordering, so the last questions in this section practise it.

```quiz
Many client threads share one `Scoreboard`. Which methods must hold the scoreboard's lock? Select all.

~~~java
class Scoreboard {
    private final String title;
    private final Map<String, Integer> scores = new HashMap<>();

    Scoreboard(String title) { this.title = title; }

    void add(String player, int points) { scores.merge(player, points, Integer::sum); }
    int score(String player)           { return scores.getOrDefault(player, 0); }
    void reset()                       { scores.clear(); }
    String title()                     { return title; }
    static boolean validName(String s) { return !s.isBlank(); }
}
~~~

- [x] `add`
- [x] `score`
- [x] `reset`
- [ ] `title` :: `title` is `final` and a `String` is immutable, so it never changes after the constructor. Nothing can race on it.
- [ ] `validName` :: It uses only its parameter. Each thread's parameters and local variables are its own (confined), so there is nothing shared to protect.

> Every method that reads or writes `scores` needs the same lock, `this`: a `HashMap` can break inside if two threads change it at once, and a read without the lock can see it half-changed or miss a write. `score` only reads, but it still needs the lock. Immutable fields and purely local work need no lock.
```

```quiz
Two methods change the same field. Does this class lose updates when one thread calls `inc()` and another calls `dec()` at the same time?

~~~java
class Gauge {
    private final Object lock = new Object();
    private int level = 0;

    void inc() { synchronized (this) { level = level + 1; } }
    void dec() { synchronized (lock) { level = level - 1; } }
}
~~~

- [x] Yes: `inc` and `dec` lock different objects, so they do not wait for each other and can interleave on `level`.
- [ ] No: both methods are synchronized. :: Each block locks *something*, but two blocks only exclude each other when they lock the **same** object.
- [ ] No: two `inc` calls already exclude each other, and that is enough. :: Two `inc`s do exclude each other, and so do two `dec`s. An `inc` and a `dec` do not.
- [ ] It deadlocks. :: Each method takes one lock and needs no other, so nobody waits forever.

> The rule is one lock per piece of shared data, used by every access. Here `level` is guarded by two different locks, which is the same as no lock between `inc` and `dec`. Use `this` in both, or `lock` in both.
```

```quiz
`Acct` has a `balance` field. This `transfer` locks both accounts:

~~~java
static void transfer(Acct from, Acct to, int amount) {
    synchronized (from) {
        synchronized (to) {
            from.balance -= amount;
            to.balance += amount;
        }
    }
}
~~~

Thread 1 calls `transfer(a, b, 10)` and thread 2 calls `transfer(b, a, 5)` at the same time. What can happen?

- [x] Thread 1 holds `a` and waits for `b`, while thread 2 holds `b` and waits for `a`: neither can ever go on.
- [ ] Java's locks are re-entrant, so both go on. :: Re-entrant means a thread can take again a lock **it already holds**. Thread 1 does not hold `b`.
- [ ] One thread gets an exception and lets go of its lock. :: Java does not detect this for `synchronized`. Both threads just wait forever.
- [ ] Some money is lost, but both calls return. :: Both locks are held while the balances change, so no update is lost. The problem is that the calls may never return.

> This is a **deadlock**: a cycle of threads, each holding a lock the next one needs. It does not happen on every run, only when both threads take their first lock before either takes its second, which makes it easy to miss in testing.
```

```quiz
How do you fix the deadlock in that `transfer`, while still letting transfers between unrelated accounts run at the same time? Every `Acct` has a unique `int id`.

- [x] Lock the account with the lower `id` first and the other second, whichever is `from`.
- [ ] Swap the nesting: lock `to` first, then `from`. :: That is still an order by role (from or to), not one global order of the locks. Now thread 1 holds `b` and waits for `a`, and thread 2 holds `a` and waits for `b`: the same cycle, the other way round.
- [ ] Lock `from`, release it, then lock `to`. :: No deadlock, but between the two blocks the money is in neither account, and another thread can see or move it then. The transfer is no longer atomic.
- [ ] Put `Thread.sleep(10)` between the two `synchronized` lines. :: That only changes the timing. The cycle can still form.

> A cycle needs one thread to take `a` then `b` and another to take `b` then `a`. If every thread takes locks in one global order (here: by id), no thread ever holds a higher-id lock while waiting for a lower-id one. So every wait points upward in id, and a chain of waits that only goes up can never loop back: no cycle, no deadlock. Each transfer still locks only its own two accounts, so transfers between other accounts run at the same time. (One single lock for all transfers would also remove the deadlock, but then every transfer waits for every other.)
```

```code
title: Transfer without deadlock
hint: Run the check. The first check holds account 3's lock and starts `transfer(account 9, account 3)`. Your transfer takes account 9 first, then waits for 3 while holding 9.
hint: Pick one order that every transfer uses, whatever the direction: lock the account with the lower `id` first.
hint: `Acct first = from.id < to.id ? from : to;` and `Acct second = (first == from) ? to : from;`, then `synchronized (first) { synchronized (second) { ... } }` around the same body.
Fix `transfer` so it can never deadlock. It must still hold **both** accounts' locks while it checks and moves the money, so no other thread sees the money half-way. Ids are unique.

~~~starter
static class Acct {
    final int id;
    int balance;
    Acct(int id, int balance) { this.id = id; this.balance = balance; }
}

static boolean transfer(Acct from, Acct to, int amount) {
    synchronized (from) {
        synchronized (to) {
            if (from.balance < amount) return false;
            from.balance -= amount;
            to.balance += amount;
            return true;
        }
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
    // Holds low's lock, starts the transfer, and reports whether high is still free while it waits.
    static String highWhileWaiting(Acct low, Acct high, boolean highToLow) {
        Thread w = new Thread(() -> { if (highToLow) transfer(high, low, 10); else transfer(low, high, 10); });
        w.setDaemon(true);
        Thread probe = new Thread(() -> { synchronized (high) { } });
        probe.setDaemon(true);
        synchronized (low) {
            w.start();
            String s = watch(w, low);
            if (!s.equals("waits")) return "transfer " + s + " for account 3's lock";
            probe.start();
            return watch(probe, high).equals("waits") ? "held by the waiting transfer" : "free";
        }
    }
}
Check.check("transfer(account 9, account 3) waits for account 3: account 9 is then", "free", () -> LockWatch.highWhileWaiting(new Acct(3, 100), new Acct(9, 100), true));
Check.check("transfer(account 3, account 9) waits for account 3: account 9 is then", "free", () -> LockWatch.highWhileWaiting(new Acct(3, 100), new Acct(9, 100), false));
Check.check("transfer(a, b, 30) with 100 and 5, then balances", java.util.List.of(true, 70, 35), () -> {
    Acct p = new Acct(1, 100), q = new Acct(2, 5);
    boolean ok = transfer(p, q, 30);
    return java.util.List.of(ok, p.balance, q.balance);
});
Check.check("transfer(b, a, 40) when b has 5 changes nothing", java.util.List.of(false, 100, 5), () -> {
    Acct p = new Acct(1, 100), q = new Acct(2, 5);
    boolean ok = transfer(q, p, 40);
    return java.util.List.of(ok, p.balance, q.balance);
});
Check.check("transfer(a, b, 1) and transfer(b, a, 1), 20000 times each on two threads, finish with the total kept", true, () -> {
    Acct p = new Acct(1, 1000), q = new Acct(2, 1000);
    Thread t1 = new Thread(() -> { for (int i = 0; i < 20000; i++) transfer(p, q, 1); });
    Thread t2 = new Thread(() -> { for (int i = 0; i < 20000; i++) transfer(q, p, 1); });
    t1.setDaemon(true); t2.setDaemon(true);
    t1.start(); t2.start();
    try { t1.join(1000); t2.join(1000); } catch (InterruptedException e) { return false; }
    if (t1.isAlive() || t2.isAlive()) return false;
    synchronized (p) { synchronized (q) { return p.balance + q.balance == 2000; } }
});
~~~
~~~solution
static class Acct {
    final int id;
    int balance;
    Acct(int id, int balance) { this.id = id; this.balance = balance; }
}

static boolean transfer(Acct from, Acct to, int amount) {
    Acct first = from.id < to.id ? from : to;
    Acct second = (first == from) ? to : from;
    synchronized (first) {
        synchronized (second) {
            if (from.balance < amount) return false;
            from.balance -= amount;
            to.balance += amount;
            return true;
        }
    }
}
~~~
```

## Thread-safety arguments

A class is **thread-safe** if it keeps its spec and its rep invariant when many threads use it at once, in any interleaving. A **thread-safety argument** names every piece of shared mutable state and says which of four strategies protects it: **confinement** (only one thread ever uses it), **immutability** (it never changes after construction), a **thread-safe type** (its single calls are atomic, like `AtomicInteger` or `ConcurrentHashMap`), or a **lock** (every access holds the same lock).

```quiz
Is `Route` thread-safe, and which argument shows it?

~~~java
public final class Route {
    private final String name;
    private final List<String> stops;

    public Route(String name, List<String> stops) {
        this.name = name;
        this.stops = List.copyOf(stops);
    }
    public String name()        { return name; }
    public List<String> stops() { return stops; }
}
~~~

- [x] Thread-safe by **immutability**: both fields are `final`, `String`s never change, `List.copyOf` makes an unmodifiable copy, so nothing reachable from a `Route` ever changes.
- [ ] Not thread-safe: `stops()` returns the rep, so a caller can change it. :: The list is the unmodifiable copy made by `List.copyOf`. A caller who tries `add` gets an exception, so returning it is safe.
- [ ] Thread-safe by **confinement**: each thread makes its own `Route`. :: Nothing in the class stops two threads from sharing one `Route`. The argument must hold even then.
- [ ] Thread-safe by a **lock**: `final` fields are locked automatically. :: `final` only stops the field being reassigned. There are no locks here, and none are needed.

> Immutable objects can be shared freely: there is nothing to race on, because nobody writes. The argument has to cover what the fields point to as well. Had the constructor kept the caller's `ArrayList` (`this.stops = stops;`), the caller could still change it, and the class would be neither immutable nor thread-safe.
```

```quiz
A shared `Visits` object counts page visits. Its author writes: "Thread safety: `counts` is a `ConcurrentHashMap`, a thread-safe type, so this class is thread-safe." Is the argument right?

~~~java
class Visits {
    private final Map<String, Integer> counts = new ConcurrentHashMap<>();

    void visit(String page) {
        counts.put(page, counts.getOrDefault(page, 0) + 1);
    }
    int count(String page) { return counts.getOrDefault(page, 0); }
}
~~~

- [x] No: `visit` is two calls (read, then put). Two threads can both read 4 and both put 5, so a visit is lost. Use one atomic call: `counts.merge(page, 1, Integer::sum)`.
- [ ] Yes: every call on a `ConcurrentHashMap` is atomic. :: Each call is atomic on its own. Between the `getOrDefault` and the `put`, another thread can run both of its calls.
- [ ] No: `count` must be `synchronized` because it reads. :: Reads on a `ConcurrentHashMap` are already safe and see completed writes. The bug is in `visit`.
- [ ] No: a `ConcurrentHashMap` cannot store `Integer` values. :: It can store any object type.

> A thread-safe type makes each **single** call atomic, not a sequence of calls. A read-then-write is a compound action and needs one call that does the whole thing (`merge`, `compute`, `putIfAbsent`, `computeIfAbsent`), or one lock around both calls and around every other access.
```

```quiz
A cache keeps two counters, and its spec promises `hits <= lookups` at every moment a client can see.

~~~java
class Stats {
    private final AtomicInteger lookups = new AtomicInteger();
    private final AtomicInteger hits = new AtomicInteger();

    void record(boolean hit) {
        lookups.incrementAndGet();
        if (hit) hits.incrementAndGet();
    }
    double hitRate() {
        int l = lookups.get();
        int h = hits.get();
        return l == 0 ? 0 : (double) h / l;
    }
}
~~~

Many threads call `record` while another calls `hitRate`. Select every true statement.

- [x] `hitRate` can return more than 1: after it reads `lookups`, other threads can record several hits before it reads `hits`.
- [x] Making `record` and `hitRate` both `synchronized` (on the same object) fixes it.
- [ ] No count is ever lost, so the class meets its spec. :: True that no count is lost, but the spec is about the pair. Two atomic counters can still be read at different moments.
- [ ] Making only `record` `synchronized` fixes it. :: `hitRate` does not take the lock, so it can still read `lookups`, let several `record` calls finish, and then read `hits`. Both sides of a compound action need the same lock.

> Thread-safe parts do not make a thread-safe whole. Each `AtomicInteger` is fine on its own, but the invariant ties the two together, so updating them and reading them must each be one atomic step: one lock for both.
```

```quiz
A method makes a list and hands it to another thread:

~~~java
List<String> found = new ArrayList<>();
Thread helper = new Thread(() -> found.add("from helper"));
helper.start();
found.add("from main");
helper.join();
~~~

The author argues: "`found` is a local variable, so it is confined to one thread." Is that right?

- [ ] Yes: local variables always belong to one thread. :: The *variable* `found` is local, but the `ArrayList` it points to is an object, and the lambda gives the helper thread a reference to it.
- [x] No: the list escapes to the helper thread, and both threads call `add` at the same time, so it is shared mutable state with no protection.
- [ ] Yes, because `join()` comes before anyone reads the list. :: `join` orders the reads after the helper's work, but the two `add` calls can still run at the same time, before the `join`.
- [ ] No, because local variables cannot be used inside a lambda. :: A lambda can use a local variable that is never reassigned, like `found`.

> Confinement holds only while no other thread can reach the object. Passing a reference into a new thread, storing it in a shared field, or returning it to a shared caller lets it escape. Here the two `add` calls race on a plain `ArrayList`; make the main thread add only after `join`, or give each thread its own list.
```

## Networking

```quiz
A server runs `String line = in.readLine();` on a client's socket. The client has sent the characters `GET a` with no newline, flushed, and then does nothing. What does the server's `readLine()` do?

- [ ] Returns `"GET a"` at once. :: `readLine` returns only a complete line. Without a `'\n'`, more characters of the same line may still be on the way.
- [ ] Returns `null`. :: `null` means the client closed the connection (end of stream). It has not.
- [x] Waits (blocks) until a newline arrives or the client closes the connection.
- [ ] Throws an exception because the line is incomplete. :: An incomplete line is normal on a stream; the reader just waits for more.

> `readLine` blocks until it has a whole line. If the client then closes the connection, `readLine` returns the leftover `"GET a"`, and the call after that returns `null`. This is why a line protocol says every message ends with `'\n'`, and why a client must send it.
```

```quiz
A client runs this against a server that answers each line with one line:

~~~java
PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
out.print("GET a\n");
String reply = in.readLine();
~~~

What happens?

- [x] Both sides wait forever: the request sits in the `PrintWriter`'s buffer, so the server's `readLine` waits for it while the client's `readLine` waits for the reply.
- [ ] It works: `print` sends the text over the network at once. :: The writer collects text in memory and sends it when the buffer fills or when you call `flush()`.
- [ ] `readLine` returns `null` because nothing was sent. :: `null` only comes when the server closes the connection. The server is still waiting, not closed.
- [ ] It throws an `IOException` because the request was not flushed. :: Nothing detects a missing flush. Both sides just wait.

> Always `out.flush()` after a request (and after every reply on the server). A missing flush gives no error, just a program that hangs.
```

```quiz
A server has **one** thread. It accepts a client, answers that client's lines until it hangs up, and only then calls `accept()` again. Client A connects and leaves its connection open, sending nothing. Then client B connects and sends `GET a`, flushed. What happens to B?

- [ ] B's `new Socket(...)` fails with "connection refused". :: The operating system completes B's connection and queues it until the server calls `accept()`. B's socket is made without error.
- [x] B's request is not read: the one server thread is stuck in A's `readLine()`, so B waits with no reply until A hangs up.
- [ ] The server answers B between A's requests, since A is idle. :: An idle A means the thread is blocked inside `readLine()` on A's socket. It cannot do anything else until that returns.
- [ ] B's line is delivered to A's handler, because both connected to the same server port. :: Each connection has its own `Socket` and its own streams; data never crosses between connections.

> One slow or idle client blocks everyone behind it. The fix is one thread per client: after each `accept()`, start a new thread to handle that socket and go straight back to `accept()`. Then A's thread waits on A, and B's thread serves B.
```

```quiz
A server starts one thread per client. Three clients are connected, and the main thread is waiting in `accept()` for a fourth. How many threads does the server program have? Count the main thread.

= 4
hint: One thread for each connected client, plus the thread running the accept loop.

> The main thread runs the `accept()` loop, and each of the 3 clients has its own handler thread: 4 threads. They share the server's objects and fields, but each has its own local variables, such as its own `socket`, `in` and `out`.
```

```quiz
A thread-per-client server shares one `ArrayList<String> log` (no lock), and every client handler calls `log.add(line)` for each line it reads. Two clients send lines at the same time. Which can happen? Select all.

- [x] Some lines never appear in `log`.
- [x] An `add` throws an exception from inside `ArrayList`, such as `ArrayIndexOutOfBoundsException`.
- [x] A's and B's lines are mixed in `log`, in an order that changes from run to run.
- [ ] Each client's lines are always stored together, A's then B's. :: The two handler threads run at the same time, so their `add` calls interleave.

> `ArrayList.add` reads the size, stores the element, and writes the size back. Two threads doing that at once can overwrite each other's slot (a lost line) or run past the end of the array during a resize (an exception). The mixed order is **not** a bug: it is how two concurrent clients are. With a lock around every access (or a thread-safe list), each `add` is atomic, and the lines are still interleaved, but none are lost.
```

```code
title: Read a prediction reply
hint: Split with `reply.split(" ", -1)`. A well-formed reply has exactly two pieces: the word and the argument.
hint: `ERR` with a non-empty code: `throw new NoSuchElementException(code);`. `OK` with an argument made only of digits (`arg.matches("[0-9]+")`): `return Integer.parseInt(arg);`.
hint: Everything else, including `null`, throws `IllegalArgumentException`. `Integer.parseInt` alone is not enough: it accepts `"-2"` and `"+7"`. A number too big for an `int` makes it throw `NumberFormatException`, which is a kind of `IllegalArgumentException`, so that case is already right.
A small transit protocol: the client sends `GET <stop>` and the server replies with one line. The protocol says the reply is either `OK <minutes>`, where minutes is a base-ten number made of digits only (so `0` or more), or `ERR <code>`, where the code is one non-empty word. Words are separated by one space.

Write `static int minutes(String reply)` for the client:

- `OK <minutes>`: return the minutes. `minutes("OK 7")` is `7`.
- `ERR <code>`: the server understood the request but has no answer (a **domain error**, like an unknown stop). Throw `NoSuchElementException`.
- Anything else breaks the protocol: throw `IllegalArgumentException`. That includes `null`, `"OK -2"`, `"OK +7"`, `"OK"`, `"OK 7 8"`, `"ok 7"`, `"ERR"` and `"OK 7 "`.

~~~starter
import java.util.*;

static int minutes(String reply) {
    return Integer.parseInt(reply.substring(3));
}
~~~
~~~check
import java.util.*;
class Outcome {
    static String of(String reply) {
        try { return "returned " + minutes(reply); }
        catch (NoSuchElementException e) { return "NoSuchElementException"; }
        catch (IllegalArgumentException e) { return "IllegalArgumentException"; }
        catch (RuntimeException e) { return e.getClass().getSimpleName(); }
    }
}
Check.check("minutes(\"OK 7\")", "returned 7", () -> Outcome.of("OK 7"));
Check.check("minutes(\"OK 0\")", "returned 0", () -> Outcome.of("OK 0"));
Check.check("minutes(\"OK 120\")", "returned 120", () -> Outcome.of("OK 120"));
Check.check("minutes(\"ERR UNKNOWN_STOP\")", "NoSuchElementException", () -> Outcome.of("ERR UNKNOWN_STOP"));
Check.check("minutes(\"ERR BUSY\")", "NoSuchElementException", () -> Outcome.of("ERR BUSY"));
Check.check("minutes(\"OK -2\")", "IllegalArgumentException", () -> Outcome.of("OK -2"));
Check.check("minutes(\"OK +7\")", "IllegalArgumentException", () -> Outcome.of("OK +7"));
Check.check("minutes(\"OK\")", "IllegalArgumentException", () -> Outcome.of("OK"));
Check.check("minutes(\"OK 7 8\")", "IllegalArgumentException", () -> Outcome.of("OK 7 8"));
Check.check("minutes(\"ok 7\")", "IllegalArgumentException", () -> Outcome.of("ok 7"));
Check.check("minutes(\"ERR\")", "IllegalArgumentException", () -> Outcome.of("ERR"));
Check.check("minutes(\"OK 7 \")", "IllegalArgumentException", () -> Outcome.of("OK 7 "));
Check.check("minutes(\"OK 99999999999\")", "IllegalArgumentException", () -> Outcome.of("OK 99999999999"));
Check.check("minutes(null)", "IllegalArgumentException", () -> Outcome.of(null));
~~~
~~~solution
import java.util.*;

static int minutes(String reply) {
    if (reply == null) {
        throw new IllegalArgumentException("no reply");
    }
    String[] w = reply.split(" ", -1);
    if (w.length == 2 && w[0].equals("ERR") && !w[1].isEmpty()) {
        throw new NoSuchElementException(w[1]);
    }
    if (w.length != 2 || !w[0].equals("OK") || !w[1].matches("[0-9]+")) {
        throw new IllegalArgumentException("not a valid reply: " + reply);
    }
    return Integer.parseInt(w[1]);
}
~~~
```

## Recap

- `n = n + 1` is read, add, write; any two threads' steps can interleave. Two threads incrementing twice each can end anywhere from 2 to 4.
- A lock removes bad interleavings but does not fix the order of the good ones.
- Every access to shared mutable state, reads included, holds the **same** lock. Reads need it for visibility; `volatile` gives visibility but not atomicity.
- Deadlock is a cycle of threads waiting for each other's locks. Take locks in one global order (for example by id).
- A thread-safety argument names every piece of shared mutable state and its strategy: confinement, immutability, a thread-safe type (single calls only), or a lock. Thread-safe parts do not make a thread-safe whole.
- `readLine` blocks until a whole line arrives or the connection closes (`null`). Flush every message. One server thread per client, or one idle client blocks the rest.
