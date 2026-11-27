# One thread per client

```video
gchR3DpY-8Q | Socket programming: client-server messenger · WittCode · 16 min
```

By the end of this lesson you can explain why a server that handles one client at a time makes clients wait, work out how long they wait, and change a server's accept loop so that every client gets its own thread.

## Step 1: A server that does one thing at a time

The server from the last lesson handles one client completely, then calls `accept()` again. While it is busy with client A, client B waits. We call a server like that **blocking**: it holds everyone else up until it is done.

Suppose answering one request takes the server 50 ms (milliseconds; 1000 ms is one second). Where does the time go? Usually the server is not computing. It is waiting for a slow database or a disk. A blocking server just sits there while it waits.

How many requests can it answer in one second? One request takes 50 ms, so in 1000 ms it answers `1000 / 50 = 20`. That is the most it can ever do, no matter how fast clients arrive. If 25 requests arrive in one second, only 20 can be answered in that second; the other 5 spill into the next one.

If requests arrive together, they also wait in a line. With a blocking server, the request that is 3rd in line waits for two others first.

```code
title: How many requests per second?
hint: There are 1000 ms in a second.
hint: Divide: `1000 / msPerRequest`. Integer division rounds down, which is what you want: half a request is not an answer.
Write `static int maxRequestsPerSecond(int msPerRequest)`. It returns how many requests a blocking server can answer in one second if each takes `msPerRequest` milliseconds. Round down.

For example, `maxRequestsPerSecond(50)` is `20`.

~~~starter
static int maxRequestsPerSecond(int msPerRequest) {
    return 0;
}
~~~
~~~check
Check.check("maxRequestsPerSecond(50)", 20, () -> maxRequestsPerSecond(50));
Check.check("maxRequestsPerSecond(25)", 40, () -> maxRequestsPerSecond(25));
Check.check("maxRequestsPerSecond(200)", 5, () -> maxRequestsPerSecond(200));
Check.check("maxRequestsPerSecond(30), rounded down", 33, () -> maxRequestsPerSecond(30));
~~~
~~~solution
static int maxRequestsPerSecond(int msPerRequest) {
    return 1000 / msPerRequest;
}
~~~
```

```code
title: The last one in line
hint: Each request takes `msPerRequest` milliseconds and they go one after another, so the whole line takes `requests * msPerRequest` milliseconds.
hint: Convert to seconds by dividing by `1000.0`. Use `1000.0`, not `1000`: with `1000`, Java would round down to a whole number.
Write `static double secondsToFinish(int requests, int msPerRequest)`. `requests` arrive at the same moment at a blocking server. Return how many seconds pass until the last one has been answered.

For example, 100 requests at 50 ms each take `5.0` seconds.

~~~starter
static double secondsToFinish(int requests, int msPerRequest) {
    return 0;
}
~~~
~~~check
Check.check("secondsToFinish(100, 50)", 5.0, () -> secondsToFinish(100, 50));
Check.check("secondsToFinish(10, 200)", 2.0, () -> secondsToFinish(10, 200));
Check.check("secondsToFinish(3, 500)", 1.5, () -> secondsToFinish(3, 500));
~~~
~~~solution
static double secondsToFinish(int requests, int msPerRequest) {
    return requests * msPerRequest / 1000.0;
}
~~~
```

```quiz
A blocking server takes 100 ms per request, and about 95 ms of that is waiting for a database. What does that tell you?

- [ ] The server needs a faster processor. :: The processor is busy for only about 5 ms of each request. Making it faster saves almost nothing.
- [x] Most of the time the server is idle, so another request could be worked on during the wait.
- [ ] The server can never answer more than 1 request per second. :: 100 ms per request is 10 per second.

> A blocking server wastes its waiting time. If the waiting of one request could overlap with the work or waiting of another, the server would get through many more. That is what threads give you.
```

## Step 2: How long does each client wait?

Take two clients that arrive together. Serving all of one client's requests takes 5 seconds.

On a blocking server, client A is served first and finishes at 5 s. Client B waits 5 s for A, then takes 5 s itself, so B finishes at 10 s. The average of 5 and 10 is 7.5 s.

If the server gave each client its own thread, the waiting would overlap. Both clients are served at the same time and both finish at 5 s. The average is 5 s.

Here is the pattern with 3 clients at 2 seconds each:

| | blocking | threaded |
| --- | --- | --- |
| A finishes at | 2 s | 2 s |
| B finishes at | 4 s | 2 s |
| C finishes at | 6 s | 2 s |
| average | 4 s | 2 s |

Blocking: the clients finish at `2, 4, 6` seconds (one after another). Threaded: all at `2`.

This works even on a computer with **one** core. One core can only run one thing at a time, but here the threads spend nearly all their time waiting for the database or the network, not using the core. While one thread waits, the core runs another.

```code
title: Average finishing time
hint: Threaded: every client finishes after `secondsEach`, so the average is just `secondsEach`.
hint: Blocking: client number `k` (counting from 1) finishes at `k * secondsEach`. Add those up in a loop over `k`, then divide by `clients`.
hint: Divide a `double` by an `int` and you get a `double`, so `total / clients` is fine if `total` is a `double`.
Write `static double averageFinish(int clients, double secondsEach, boolean threaded)`. All `clients` arrive together and each needs `secondsEach` seconds of service. Return the average time at which a client is finished: one after another if `threaded` is `false`, all at once if `true`.

For example, `averageFinish(2, 5.0, false)` is `7.5` and `averageFinish(2, 5.0, true)` is `5.0`.

~~~starter
static double averageFinish(int clients, double secondsEach, boolean threaded) {
    return 0;
}
~~~
~~~check
Check.check("averageFinish(2, 5.0, false)", 7.5, () -> averageFinish(2, 5.0, false));
Check.check("averageFinish(2, 5.0, true)", 5.0, () -> averageFinish(2, 5.0, true));
Check.check("averageFinish(3, 2.0, false)", 4.0, () -> averageFinish(3, 2.0, false));
Check.check("averageFinish(3, 2.0, true)", 2.0, () -> averageFinish(3, 2.0, true));
Check.check("averageFinish(4, 3.0, false)", 7.5, () -> averageFinish(4, 3.0, false));
~~~
~~~solution
static double averageFinish(int clients, double secondsEach, boolean threaded) {
    if (threaded) {
        return secondsEach;
    }
    double total = 0;
    for (int k = 1; k <= clients; k++) {
        total += k * secondsEach;
    }
    return total / clients;
}
~~~
```

```quiz
A server runs on a computer with a single core. Each request is 5 ms of computing, then 95 ms of waiting for a database. Would one thread per client still help?

- [x] Yes: while one thread waits for the database, the core can compute for another thread.
- [ ] No: one core can only run one thread, so extra threads change nothing. :: A thread that is waiting does not use the core. The core only runs one thread at a time, but it has plenty of idle time to give out.
- [ ] No: threads only help if each client's work is computing. :: It is the other way round. Computing-heavy work needs more cores. Waiting-heavy work gains from threads even on one core.

> The core is needed for only 5 ms of every 100 ms. In the other 95 ms it can run other clients' threads. Threads let waits overlap, so they help even on one core.
```

## Step 3: The threaded accept loop

Here is the blocking server's loop next to the threaded one. The only change is who calls `handle`:

```java
// blocking: the server calls handle itself, then goes back to accept
while (true) {
    Socket socket = serverSocket.accept();
    handle(socket);
}

// threaded: a new thread calls handle, and the loop goes straight back to accept
while (true) {
    Socket socket = serverSocket.accept();
    Thread handler = new Thread(() -> handle(socket));
    handler.start();
}
```

The key line is `handler.start()`. It returns at once, so the loop reaches `accept()` again while the new thread is still busy with client A. If you wrote `handler.run()` by mistake, it would not make a thread at all: the loop would sit in `handle` until A is done, and you would have the blocking server back.

Notice `socket` is declared inside the loop, so each pass has its own variable and the lambda can use it, like the `k` copy in the Threads unit.

A note for later: since Java 21 there are also cheap **virtual threads**, made with `Thread.startVirtualThread(job)`. They are meant for exactly this: one thread per request, even with thousands of clients. The pattern is the same, so this course sticks to normal threads.

The accept loop below takes the handler as a `Consumer<Socket>`, the functional interface from the Lambdas lesson: a function that takes a socket and returns nothing. You call it with `handler.accept(socket)`. (This `accept` is not `ServerSocket`'s `accept`; it is just the method name `Consumer` has.)

```code
title: Write the accept loop
hint: Inside the `for` loop, `server.accept()` gives you the next client's socket.
hint: Build the job as a lambda that calls `handler.accept(socket)`, wrap it in `new Thread(...)` and call `start()`.
hint: Do not call `handler.accept(socket)` directly on this thread. Then the second client would have to wait for the first.
Write `static void acceptLoop(ServerSocket server, int clients, Consumer<Socket> handler) throws IOException`. It accepts `clients` connections, one after another. For each one, it starts a new thread that calls `handler.accept(socket)`. It must not wait for the handlers to finish.

The check connects two clients whose handlers wait until the check says go.

~~~starter
import java.io.*;
import java.net.*;
import java.util.function.*;

static void acceptLoop(ServerSocket server, int clients, Consumer<Socket> handler) throws IOException {
    for (int i = 0; i < clients; i++) {
        Socket socket = server.accept();
        handler.accept(socket);
    }
}
~~~
~~~check
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
boolean[] bothAtOnce = {false}, returnedEarly = {false};
Set<Thread> handlerThreads = ConcurrentHashMap.newKeySet();
Thread[] loopThread = new Thread[1];
Check.check("both handlers were running at the same time", true, () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        CountDownLatch began = new CountDownLatch(2), release = new CountDownLatch(1);
        java.util.function.Consumer<Socket> handler = s -> {
            handlerThreads.add(Thread.currentThread());
            began.countDown();
            try { release.await(1, TimeUnit.SECONDS); } catch (InterruptedException e) { }
        };
        Socket c1 = new Socket("localhost", server.getLocalPort());
        Socket c2 = new Socket("localhost", server.getLocalPort());
        loopThread[0] = new Thread(() -> { try { acceptLoop(server, 2, handler); } catch (IOException e) { } });
        loopThread[0].setDaemon(true);
        loopThread[0].start();
        bothAtOnce[0] = began.await(500, TimeUnit.MILLISECONDS);
        loopThread[0].join(300);
        returnedEarly[0] = !loopThread[0].isAlive();
        release.countDown();
        c1.close();
        c2.close();
        return bothAtOnce[0];
    } catch (Exception e) { return "error: " + e; }
});
Check.check("acceptLoop returned while the handlers were still busy", true, () -> returnedEarly[0]);
Check.check("handlers ran on new threads (not the accept thread)", true, () -> handlerThreads.size() == 2 && !handlerThreads.contains(loopThread[0]));
~~~
~~~solution
import java.io.*;
import java.net.*;
import java.util.function.*;

static void acceptLoop(ServerSocket server, int clients, Consumer<Socket> handler) throws IOException {
    for (int i = 0; i < clients; i++) {
        Socket socket = server.accept();
        new Thread(() -> handler.accept(socket)).start();
    }
}
~~~
```

```quiz
A server's loop is `Socket s = serverSocket.accept(); new Thread(() -> handle(s)).run();`. Client A needs 5 s of service. When can client B start being served?

- [ ] At once: a new thread was made for A. :: `run()` makes no thread. It is an ordinary call that returns only when `handle(s)` is done.
- [x] After about 5 s, when A is done: `run()` makes no new thread, so the loop is blocked in `handle`.
- [ ] Never: the program has crashed. :: It does not crash. It is correct but slow: it is the blocking server in disguise.

> `run()` runs the job on the current thread and waits, so the loop cannot get back to `accept()` until A is done. Only `start()` frees the loop.
```

## Step 4: Threads share the server's objects

Each client thread has its own local variables, but the threads of one server all share its objects and fields. Say the server counts hits:

```java
class HitCounter {
    private int hits = 0;
    void hit() { hits = hits + 1; }
    int hits() { return hits; }
}
```

The server makes one `HitCounter`, and every client thread calls `hit()` on that same object. This is the race from the Shared memory unit: `hits = hits + 1` is a read, an add and a write. Two threads can both read 7 and both write 8, and one hit is lost (a **lost update**). The fix is the one you learned there: make the code that touches shared data **synchronized**, so one thread at a time runs it. A `synchronized` method locks the object it is called on (`this`):

```java
synchronized void hit() { hits = hits + 1; }
```

A `synchronized` block does the same with any object you name: `synchronized (counter) { ... }` locks `counter`. Either way, two threads exclude each other only when they lock the **same** object. So every piece of code that touches `hits` should use the same lock, and that includes the code that reads it.

This version of `HitCounter` has a `Thread.yield()` between the read and the write. That does not change what the code means, but it makes a lost update happen almost every time, so you can see the bug. Fix it.

```code
title: A hit counter that does not lose hits
mode: class
hint: Two threads can both read the same `hits` value before either writes. You need to make one thread at a time run `hit()`.
hint: Put the keyword `synchronized` in the first line of `hit()`, just before `void`.
hint: Also make `hits()` synchronized. Then every access to `hits` takes the same lock (`this`).
Fix `HitCounter` so that no hit is lost when many threads call `hit()` at the same time. Do not remove the `Thread.yield()`.

~~~starter
class HitCounter {
    private int hits = 0;

    void hit() {
        int h = hits;
        Thread.yield();
        hits = h + 1;
    }

    int hits() {
        return hits;
    }
}
~~~
~~~check
Check.repeat("4 threads call hit() 200 times each", 5, () -> {
    HitCounter c = new HitCounter();
    Thread[] ts = new Thread[4];
    for (int i = 0; i < 4; i++) {
        ts[i] = new Thread(() -> { for (int j = 0; j < 200; j++) c.hit(); });
        ts[i].start();
    }
    for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { }
    return c.hits() == 800;
}, "some hits were lost: the count was less than 800");
~~~
~~~solution
class HitCounter {
    private int hits = 0;

    synchronized void hit() {
        int h = hits;
        Thread.yield();
        hits = h + 1;
    }

    synchronized int hits() {
        return hits;
    }
}
~~~
```

```quiz
A threaded server runs this for each client, one thread per client. Which of these are shared by all the client threads, so they might need a lock? Select all.

~~~java
static HitCounter counter = new HitCounter();

static void handle(Socket socket) {
    int answered = 0;
    BufferedReader in = ...;
    for (String line = in.readLine(); line != null; line = in.readLine()) {
        counter.hit();
        answered++;
    }
}
~~~

- [x] `counter` :: Every thread calls `hit()` on this one object, so it is shared.
- [ ] `answered` :: It is a local variable inside `handle`. Each thread's call has its own, on its own stack.
- [ ] `in` :: Each call to `handle` makes its own reader for its own client's socket.
- [ ] `line` :: It is a local variable, so each thread has its own.

> Local variables live on each thread's own stack, so they are not shared. Objects reachable from a static field (like `counter`) are the same object for every thread. Locks are for those.
```

## Step 5: Put it together

Here is a small server that counts how many lines clients send and replies `ok` to each. This task is Step 3 and Step 4 together: the accept loop needs a thread per client, and the shared count needs a lock. As written it has two problems: it handles clients one at a time, and its counter is unprotected. The check runs 3 clients at once, and the clients wait for each other: each sends one line, then waits until all three have got a reply before sending more. A blocking server cannot pass that.

The counter is a `List<Integer>` holding one number, `hits.get(0)`. It is a list, not an `int`, so that the check can hand you a list that pauses briefly after each `get`. That pause makes a missing lock lose hits almost every time, the way `Thread.yield()` did in Step 4. Update the count with `hits.set(0, hits.get(0) + 1)`, as the code does.

```code
title: Threaded server with a shared counter
hint: Check 1 is about threads: in `runServer`, hand `handleClient(socket, hits)` to a new thread and `start()` it. Copy the call into a lambda: `new Thread(() -> handleClient(socket, hits)).start();`.
hint: Check 2 is about the lock: the line `hits.set(0, hits.get(0) + 1);` is a read, an add and a write. Wrap it in a `synchronized` block. Every client thread must lock the same object, one that all of them share.
hint: All the client threads share the `hits` list, so wrap the line in `synchronized (hits) { ... }`.
Fix `runServer` so every client is handled on its own thread (and the method returns without waiting for them), and fix `handleClient` so that no hit is lost. `runServer` accepts `clients` clients. Keep replying `"ok"` to every line.

~~~starter
import java.io.*;
import java.net.*;
import java.util.*;

static void handleClient(Socket socket, List<Integer> hits) {
    try {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
        for (String line = in.readLine(); line != null; line = in.readLine()) {
            hits.set(0, hits.get(0) + 1);
            out.print("ok\n");
            out.flush();
        }
        socket.close();
    } catch (IOException e) { }
}

static void runServer(ServerSocket server, int clients, List<Integer> hits) throws IOException {
    for (int i = 0; i < clients; i++) {
        Socket socket = server.accept();
        handleClient(socket, hits);
    }
}
~~~
~~~check
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
int clients = 3, lines = 40;
List<Integer> hits = new ArrayList<Integer>(List.of(0)) {
    public Integer get(int i) { Integer v = super.get(i); Thread.yield(); return v; }
};
String[] firstReply = {null};
CountDownLatch together = new CountDownLatch(clients), finished = new CountDownLatch(clients);
Check.check("all 3 clients got a reply while the others were still connected", true, () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        int port = server.getLocalPort();
        Thread serverThread = new Thread(() -> { try { runServer(server, clients, hits); } catch (IOException e) { } });
        serverThread.setDaemon(true);
        serverThread.start();
        Runnable client = () -> {
            try (Socket s = new Socket("localhost", port)) {
                s.setSoTimeout(1000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()));
                out.print("x\n"); out.flush();
                String r = in.readLine();
                if (r == null) return;
                synchronized (firstReply) { if (firstReply[0] == null) firstReply[0] = r; }
                together.countDown();
                if (!together.await(800, TimeUnit.MILLISECONDS)) return;
                for (int i = 1; i < lines; i++) { out.print("x\n"); out.flush(); in.readLine(); }
                finished.countDown();
            } catch (Exception e) { }
        };
        for (int i = 0; i < clients; i++) { Thread t = new Thread(client); t.setDaemon(true); t.start(); }
        finished.await(2, TimeUnit.SECONDS);
        return together.getCount() == 0;
    } catch (Exception e) { return "error: " + e; }
});
Check.check("hits counted after 3 clients sent 40 lines each", 120, () -> {
    synchronized (hits) { return hits.get(0); }
});
Check.check("the reply to a line", "ok", () -> firstReply[0]);
~~~
~~~solution
import java.io.*;
import java.net.*;
import java.util.*;

static void handleClient(Socket socket, List<Integer> hits) {
    try {
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
        for (String line = in.readLine(); line != null; line = in.readLine()) {
            synchronized (hits) {
                hits.set(0, hits.get(0) + 1);
            }
            out.print("ok\n");
            out.flush();
        }
        socket.close();
    } catch (IOException e) { }
}

static void runServer(ServerSocket server, int clients, List<Integer> hits) throws IOException {
    for (int i = 0; i < clients; i++) {
        Socket socket = server.accept();
        new Thread(() -> handleClient(socket, hits)).start();
    }
}
~~~
```

```quiz
A student fixes the counter in `handleClient` with `synchronized (socket) { hits.set(0, hits.get(0) + 1); }`. Why does it still lose hits?

- [ ] `synchronized` does not work on `Socket` objects. :: It works on any object. The problem is which object is chosen.
- [x] Each client has its own `socket`, so the threads lock different objects and do not exclude each other.
- [ ] A lock must be released with `unlock()` first. :: A `synchronized` block releases its lock automatically at the closing brace.

> Two threads only exclude each other when they lock the **same** object. Every client thread has its own `Socket`, so each locks a different one. Lock an object all the threads share, like `hits`.
```

## Recap

- A blocking server finishes one client before it accepts the next. If a request takes 50 ms, it can answer at most 1000 / 50 = 20 per second, and later clients wait for earlier ones.
- With two clients at 5 s each, blocking finishes them at 5 s and 10 s (average 7.5 s); threaded finishes both at 5 s.
- One thread per client works even on one core, because most of the time is spent waiting. Each `accept()` is followed by `new Thread(...).start()`, then back to `accept()`. `start`, not `run`.
- Client threads each have their own local variables but share the server's objects. Shared data such as a hit counter needs one lock that all the threads use.
