# Course practice: networking

Practice for the Networking unit: how fast a server can answer, why one thread per client helps, how to cut a stream into messages, and what a client may do after silence. Questions come from the Lecture 18 slides and the textbook's chapter on networks, plus new ones; each is labelled with where it comes from, and everything you need is on this page. Rules to keep in mind: always `flush()`, a read is not a message, an unanswered request may or may not have been done.

## From Lecture 18, slide 5: how fast can the server go?

```quiz
From Lecture 18. A web server handles requests one at a time. `checkForRequest()` takes no time, and `handleRequest(rq)` takes 50 ms on average. What is the maximum number of requests per second it can serve? Type a number.

= 20
hint: How many 50 ms fit in 1000 ms?

> One request takes 50 ms, so 1000 / 50 = 20 fit in a second. Because the server is blocking, a second request arriving at 25 ms waits until 50 ms.
```

## From Lecture 18, slide 13: two clients, blocking and threaded

```quiz
From Lecture 18. Serving all 100 requests of one client takes about 5 seconds. Two clients arrive at the same moment. How long until the second client is completely served on the blocking server, and on the one-thread-per-client server? Type them as `blocking, threaded`.

= 10, 5
= 10,5
hint: On the blocking server, the second client waits for the first one and then needs its own 5 seconds.
hint: With one thread per client, both are served at the same time.

> Blocking: B waits 5 s for A, then takes 5 s, so 10 s. Threaded: the two waits overlap and both finish at about 5 s.
```

## From Lecture 18, slide 26: two ways to make a thread

```quiz
From Lecture 18. Java lets you make a thread by extending `Thread` or by implementing `Runnable`. Which is preferred, and why?

- [ ] Extending `Thread`, because then the class can still extend another class as well. :: It is the other way round. A Java class extends only one class, so `extends Thread` uses up that one choice.
- [x] Implementing `Runnable`, because then the class can still extend another class as well.
- [ ] Implementing `Runnable`, because a `Runnable` does not need `start()`. :: You still put the `Runnable` in a `Thread` and call `start()` on that. Calling `run()` yourself makes no new thread.
- [ ] Either one: Java treats the two the same, so neither is preferred. :: Both make threads, but they are not the same for your class: one uses up its only superclass.

> A Java class can extend only one class (single inheritance), but it can implement many interfaces. A class that implements `Runnable` keeps its one superclass free. Either way, you call `start()`, never `run()`.
```

```code
title: From extends Thread to Runnable
hint: Change `extends Thread` to `implements Runnable`. The `run()` method stays as it is.
hint: A `Greeter` is no longer a thread, so `g.start()` will not compile. Make a thread that holds it: `Thread t = new Thread(g);`.
hint: Call `t.start()` (not `run()`), then return `t`.
From Lecture 18, slide 26, as code. Change `Greeter` so it implements `Runnable` instead of extending `Thread`. Then fix `startGreeter` so the greeting still happens on a new thread. `startGreeter` returns that thread without waiting for it.

~~~starter
import java.util.*;

static class Greeter extends Thread {
    private final List<String> out;
    private final String name;

    Greeter(List<String> out, String name) {
        this.out = out;
        this.name = name;
    }

    public void run() {
        out.add("hello " + name);
    }
}

static Thread startGreeter(List<String> out, String name) {
    Greeter g = new Greeter(out, name);
    g.start();
    return g;
}
~~~
~~~check
import java.util.*;
Check.check("Greeter is a Runnable and not a Thread", true, () -> Runnable.class.isAssignableFrom(Greeter.class) && !Thread.class.isAssignableFrom(Greeter.class));
Thread[] adder = new Thread[1];
List<String> out = new ArrayList<String>() {
    public synchronized boolean add(String s) { adder[0] = Thread.currentThread(); return super.add(s); }
};
Thread[] got = new Thread[1];
Check.check("out once the returned thread is done", List.of("hello sam"), () -> {
    got[0] = startGreeter(out, "sam");
    if (got[0] != null) try { got[0].join(1000); } catch (InterruptedException e) { }
    synchronized (out) { return new ArrayList<>(out); }
});
Check.check("the greeting ran on the returned thread, not the caller", true, () -> got[0] != null && adder[0] == got[0] && got[0] != Thread.currentThread());
~~~
~~~solution
import java.util.*;

static class Greeter implements Runnable {
    private final List<String> out;
    private final String name;

    Greeter(List<String> out, String name) {
        this.out = out;
        this.name = name;
    }

    public void run() {
        out.add("hello " + name);
    }
}

static Thread startGreeter(List<String> out, String name) {
    Thread t = new Thread(new Greeter(out, name));
    t.start();
    return t;
}
~~~
```

## From the textbook, Systems Model and Network Protocols 11.9, exercise 2: a limit on line length

```code
title: A line-length limit
mode: class
hint: Two places need a test: each complete line inside the loop, and the leftover after the loop.
hint: In the loop, the line runs from `start` up to `nl`, so its length is `nl - start`. If that is more than `max`, `throw new IllegalStateException("line too long");`.
hint: After the loop, if `pending.length()` is more than `max`, throw the same exception. That text has no newline yet and is already too long, so waiting for more would only grow the buffer.
From the textbook, exercise 2: "Set a maximum response line length of 128 bytes. Explain how the parser rejects a longer unterminated message without retaining an unbounded buffer." A server that keeps buffering text with no newline can run out of memory.

The starter is a working `LineBuffer`: `push` adds `chunk` to the waiting text and returns the complete lines. Add the limit. No line may be longer than `max` characters. If a complete line is longer than `max`, or the text still waiting for its newline is longer than `max`, throw an `IllegalStateException`. (The textbook counts 128 bytes. Here `max` is a parameter counted in characters, which is the same number for plain English text, and the checks use a small `max` of 5.)

For example, with `max` 5, `push("abc")` returns `[]`, and then `push("def")` throws (the waiting `abcdef` is 6 characters).

~~~starter
import java.util.*;

class BoundedBuffer {
    private final int max;
    private String pending = "";

    BoundedBuffer(int max) {
        this.max = max;
    }

    List<String> push(String chunk) {
        pending = pending + chunk;
        List<String> out = new ArrayList<>();
        int start = 0;
        for (int nl = pending.indexOf('\n', start); nl != -1; nl = pending.indexOf('\n', start)) {
            out.add(pending.substring(start, nl));
            start = nl + 1;
        }
        pending = pending.substring(start);
        return out;
    }
}
~~~
~~~check
import java.util.*;
BoundedBuffer b = new BoundedBuffer(5);
Check.check("push(\"ab\\ncd\") returns the complete line", List.of("ab"), () -> b.push("ab\ncd"));
Check.check("push(\"e\\n\") finishes cde", List.of("cde"), () -> b.push("e\n"));
Check.check("a line of exactly 5 characters is allowed", List.of("abcde"), () -> b.push("abcde\n"));
Check.check("waiting text of 6 characters with no newline throws", "threw", () -> {
    BoundedBuffer x = new BoundedBuffer(5);
    x.push("abc");
    try { x.push("def"); return "returned"; } catch (IllegalStateException e) { return "threw"; }
});
Check.check("a complete line of 6 characters throws", "threw", () -> {
    try { new BoundedBuffer(5).push("abcdef\n"); return "returned"; } catch (IllegalStateException e) { return "threw"; }
});
~~~
~~~solution
import java.util.*;

class BoundedBuffer {
    private final int max;
    private String pending = "";

    BoundedBuffer(int max) {
        this.max = max;
    }

    List<String> push(String chunk) {
        pending = pending + chunk;
        List<String> out = new ArrayList<>();
        int start = 0;
        for (int nl = pending.indexOf('\n', start); nl != -1; nl = pending.indexOf('\n', start)) {
            if (nl - start > max) {
                throw new IllegalStateException("line too long");
            }
            out.add(pending.substring(start, nl));
            start = nl + 1;
        }
        pending = pending.substring(start);
        if (pending.length() > max) {
            throw new IllegalStateException("line too long");
        }
        return out;
    }
}
~~~
```

## From the textbook, 11.9, exercise 3: the server closes before replying

```quiz
From the textbook, exercise 3. A server receives a valid request and closes the connection before sending any response. In terms of `readLine()`, what does the client see, and what does it know about whether the request was processed?

- [ ] `readLine()` returns `""`, and the request was not processed. :: An empty string would be an empty line sent by the server. A closed connection gives `null`. And either way the client cannot tell if the work was done.
- [x] `readLine()` returns `null`, and the client cannot tell whether the request was processed.
- [ ] `readLine()` returns `null`, and the request was certainly processed. :: The server may have closed before doing anything. Closing says nothing about the work.
- [ ] `readLine()` throws an `EOFException`, and the request was not processed. :: `readLine()` returns `null` at the end of the stream. And the request may have been processed.

> A closed connection means end of stream, so `readLine()` returns `null`. The client does not know whether the server did the work before it closed. That is a partial failure.
```

```code
title: When the server hangs up
hint: Write a client as in `fetchAll`: connect with `new Socket("localhost", port)`, wrap the two streams, `print(request + "\n")`, `flush()`, then `readLine()`.
hint: `readLine()` returns `null` when the server closes the connection without sending a line.
hint: If the reply is `null`, return `"unknown"`; otherwise return the reply. Close the socket before you return.
From the textbook, exercise 3, as code. Write `static String ask(int port, String request) throws IOException`. It connects to `localhost` at `port`, sends `request` as one line, and reads one reply line. It returns the reply, or `"unknown"` if the server closed the connection without replying, since then the client cannot know whether the request was processed.

The check runs two servers: one replies `pong`, and one reads your line and hangs up without a word.

~~~starter
import java.io.*;
import java.net.*;

static String ask(int port, String request) throws IOException {
    return null;
}
~~~
~~~check
import java.io.*;
import java.net.*;
String[] received = {null};
Check.check("ask(port, \"ping\") to a server that replies", "pong", () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        Thread t = new Thread(() -> {
            try (Socket s = server.accept()) {
                s.setSoTimeout(1000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()));
                if (in.readLine() != null) { out.print("pong\n"); out.flush(); }
            } catch (IOException e) { }
        });
        t.setDaemon(true);
        t.start();
        return ask(server.getLocalPort(), "ping");
    } catch (IOException e) { return "IOException: " + e.getMessage(); }
});
Check.check("ask(port, \"BUY 1\") to a server that hangs up", "unknown", () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        Thread t = new Thread(() -> {
            try (Socket s = server.accept()) {
                s.setSoTimeout(1000);
                received[0] = new BufferedReader(new InputStreamReader(s.getInputStream())).readLine();
            } catch (IOException e) { }
        });
        t.setDaemon(true);
        t.start();
        String r = ask(server.getLocalPort(), "BUY 1");
        t.join(1000);
        return r;
    } catch (Exception e) { return "error: " + e; }
});
Check.check("the line that server received (did you flush?)", "BUY 1", () -> received[0]);
~~~
~~~solution
import java.io.*;
import java.net.*;

static String ask(int port, String request) throws IOException {
    Socket socket = new Socket("localhost", port);
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
    out.print(request + "\n");
    out.flush();
    String reply = in.readLine();
    socket.close();
    if (reply == null) {
        return "unknown";
    }
    return reply;
}
~~~
```

## From the textbook, 11.9, exercise 5: a client that retries every POST

```code
title: Which retries are safe?
hint: `GET` and `HEAD` are read-only, and `PUT` and `DELETE` are idempotent, so all four may be retried.
hint: `POST` is the one that can repeat an effect. It is safe only if the request carries an idempotency key.
hint: Compare the method with `method.equals("POST")`; return `hasKey` for POST and `true` for the others.
From the textbook, exercise 5. A generated client retries every request after a timeout. Write `static boolean mayRetry(String method, boolean hasKey)`. It returns whether the client may retry a request with this method after silence. `GET`, `HEAD`, `PUT` and `DELETE` may always be retried. `POST` may be retried only when `hasKey` is true (the request carries an idempotency key the server remembers).

~~~starter
static boolean mayRetry(String method, boolean hasKey) {
    return true;
}
~~~
~~~check
Check.check("mayRetry(\"GET\", false)", true, () -> mayRetry("GET", false));
Check.check("mayRetry(\"PUT\", false)", true, () -> mayRetry("PUT", false));
Check.check("mayRetry(\"DELETE\", false)", true, () -> mayRetry("DELETE", false));
Check.check("mayRetry(\"POST\", false)", false, () -> mayRetry("POST", false));
Check.check("mayRetry(\"POST\", true)", true, () -> mayRetry("POST", true));
~~~
~~~solution
static boolean mayRetry(String method, boolean hasKey) {
    if (method.equals("POST")) {
        return hasKey;
    }
    return true;
}
~~~
```

## From the textbook, 11.9, exercise 6: sockets and their ends

```quiz
From the textbook, exercise 6. A server program has one `ServerSocket` listening on port 4949. Two clients, each in its own program, connect to it, and the server calls `accept()` for each. How many `Socket` objects exist in total, counting both the server's and the clients' programs? Type a number.

= 4
hint: Count each program on its own. How many `Socket`s does one client program make?
hint: Each client program has one `Socket`. The server has one `Socket` for each `accept()`. The `ServerSocket` is not a `Socket`.

> Each client has 1 `Socket`: 2 in all. The server has 2 more, one returned by each `accept()`. Each connection is a pair of sockets, one at each end, so 4 `Socket`s, and the `ServerSocket` only listens.
```

The exercise also asks you to label each connection's two ends. Each end of a connection is an address and a port. Here everything runs on one computer, so every address is `localhost` and only the ports differ. `s.getLocalPort()` is the port at this socket's own end, and `s.getPort()` is the port at the other end. The computer gives each client socket a free port of its own, say 50001 for client A. A connects to the server's port 4949, so its other end is 4949. The server's socket for A is the mirror image:

```text
client A's Socket:          local 50001   other end 4949
server's Socket for A:      local 4949    other end 50001
client B's Socket:          local 50002   other end 4949
server's Socket for B:      local 4949    other end 50002
```

```code
title: Which sockets are one connection?
hint: Look at the table. For client A and the server's socket for A, how do the two rows relate?
hint: One socket's local port is the other's "other end" port, and the other way round too. Both must hold.
hint: `return a.getLocalPort() == b.getPort() && a.getPort() == b.getLocalPort();`. Checking only one direction is not enough: the server's socket for B and client A also match one way (4949 and 4949).
From the textbook, exercise 6, as code. Write `static boolean samePair(Socket a, Socket b)`. It returns `true` when `a` and `b` are the two ends of one connection. All the sockets are on one computer, so compare ports only.

~~~starter
import java.net.*;

static boolean samePair(Socket a, Socket b) {
    return false;
}
~~~
~~~check
import java.net.*;
Socket[] s = new Socket[4];
String[] err = {null};
try {
    ServerSocket server = new ServerSocket(0);
    s[0] = new Socket("localhost", server.getLocalPort());
    s[1] = server.accept();
    s[2] = new Socket("localhost", server.getLocalPort());
    s[3] = server.accept();
} catch (java.io.IOException e) { err[0] = e.toString(); }
Check.check("client A and the server's socket for A", true, () -> err[0] == null ? samePair(s[0], s[1]) : err[0]);
Check.check("the server's socket for A and client A (other order)", true, () -> err[0] == null ? samePair(s[1], s[0]) : err[0]);
Check.check("client A and the server's socket for B", false, () -> err[0] == null ? samePair(s[0], s[3]) : err[0]);
Check.check("the server's socket for B and client A", false, () -> err[0] == null ? samePair(s[3], s[0]) : err[0]);
Check.check("client A and client B", false, () -> err[0] == null ? samePair(s[0], s[2]) : err[0]);
~~~
~~~solution
import java.net.*;

static boolean samePair(Socket a, Socket b) {
    return a.getLocalPort() == b.getPort() && a.getPort() == b.getLocalPort();
}
~~~
```

## New: framing and flushing

```quiz
Three reads arrive on one connection: `"x"`, then `"y\nz\n"`, then `"w"`. Which lines has the server delivered after all three reads?

- [ ] `x`, `y`, `z`, `w` :: `x` and `y` belong to one message, `xy`, and `w` has no newline yet.
- [ ] `xy`, `z`, `w` :: `w` is still waiting for its newline.
- [x] `xy`, `z`
- [ ] `y`, `z` :: The first read's `x` was kept. It is the start of `xy`.

> Joined, the text is `xy\nz\nw`. The two newlines end `xy` and `z`. The `w` has no newline after it, so it waits for the next read.
```

```code
title: Fix the hang
hint: Run Check and read what was sent. Why is the sent text empty?
hint: A `PrintWriter` keeps output in a buffer until `flush()`.
hint: Call `writer.flush()` after the `print`, before reading the reply.
This client sends a request and reads one reply. When the check's server replies, the text it received is empty: the request never left the buffer. Fix it.

~~~starter
import java.io.*;

static String ask(InputStream in, OutputStream out, String request) throws IOException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
    PrintWriter writer = new PrintWriter(new OutputStreamWriter(out));
    writer.print(request + "\n");
    return reader.readLine();
}
~~~
~~~check
import java.io.*;
ByteArrayOutputStream sent = new ByteArrayOutputStream();
Check.check("reply", "ok", () -> {
    try { return ask(new ByteArrayInputStream("ok\n".getBytes()), sent, "hi"); }
    catch (IOException e) { return "IOException"; }
});
Check.check("bytes that left the writer", "hi\n", () -> sent.toString());
~~~
~~~solution
import java.io.*;

static String ask(InputStream in, OutputStream out, String request) throws IOException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
    PrintWriter writer = new PrintWriter(new OutputStreamWriter(out));
    writer.print(request + "\n");
    writer.flush();
    return reader.readLine();
}
~~~
```
