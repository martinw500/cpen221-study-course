# Network programming

When your browser loads a page, two programs on two different computers talk: a **client** (your browser) asks, and a **server** answers. This lesson shows how that works in Java with sockets, why a server that handles one client at a time is slow, how threads fix it, and the one rule about network data that trips up almost everyone: a single read does not give you a single message.

**By the end of this lesson you can:**

- describe what happens when a client talks to a server
- read Java client and server code that uses `Socket`, `ServerSocket` and line streams
- explain why a blocking server is slow, and how one thread per client fixes it
- tell a process from a thread
- split a stream of bytes into messages correctly (framing)
- explain why a missing reply does not tell you whether the server did the work

```video
D26sUZ6DHNQ | What sockets actually are · The Coding Gopher · 12 min
gchR3DpY-8Q | Socket programming: client-server messenger · WittCode · 16 min
```

## 1. Clients and servers

Here is what happens when you open `ubc.ca` (the lecture's example):

1. The browser (client) asks a **DNS** server: where is `ubc.ca`? The answer is an IP address, like `52.223.56.149`.
2. The browser connects to that address and sends a **request**: `GET /`.
3. The web server sends back a **response**: the page.

Loading one page is actually many requests: the page, then its stylesheets, scripts, fonts and images, some from other servers. The lecture's measurement for `www.ubc.ca` was 25 requests.

The client and the server are separate **processes**: separate running programs, each with its own memory. They cannot see each other's variables. They only cooperate by sending messages, here through a **socket** (one end of a network connection).

## 2. Sockets in Java

The lecture builds a Fibonacci server: the client sends numbers 1 to 100, one per line, and the server replies with `fibonacci(n)`, one line each.

**The client:**

```java
Socket socket = new Socket(hostname, 4949);    // connect. Fails if no server is listening.

BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));

for (int x = 1; x <= 100; x++) {
    out.print(x + "\n");
    out.flush();                                // actually send it now
}
for (int x = 1; x <= 100; x++) {
    String reply = in.readLine();               // waits for one line
}
in.close(); out.close(); socket.close();
```

A socket gives you raw **bytes**. The wrappers turn them into text: `InputStreamReader` turns bytes into characters, and `BufferedReader` gives you `readLine()`. On the way out, `PrintWriter` writes text and `OutputStreamWriter` turns it into bytes. `PrintWriter` collects output in a buffer, so **call `flush()`**, or nothing may be sent.

**The server:**

```java
ServerSocket serverSocket = new ServerSocket(4949);   // 1. listen on port 4949
while (true) {
    Socket socket = serverSocket.accept();            // 2. wait for a client; get a NEW socket for it
    BufferedReader in = ...; PrintWriter out = ...;   // 3. wrap its streams, as in the client
    for (String line = in.readLine(); line != null; line = in.readLine()) {   // 4. null = client hung up
        int x = Integer.parseInt(line);
        out.println(fibonacci(x));
        out.flush();
    }
    socket.close();                                   // 5. then go back and accept the next client
}
```

The `ServerSocket` only waits for new clients. Each `accept()` returns a brand new `Socket` for one client, and you talk to that client through it.

```quiz
In the server above, what does `in.readLine()` return when the client closes its end of the connection?
- [ ] An empty string `""`
- [x] `null`
- [ ] It throws `EOFException`
> `readLine()` returns `null` at the end of the stream, which is how the server's loop knows the client has gone. An empty string would mean the client sent an empty line, which is a real message.
```

## 3. One client at a time is slow

That server handles one client completely before calling `accept()` again. It **blocks**: client B waits until A is finished.

Suppose handling one request takes 50 ms (the server is waiting on a slow database, say).

```quiz
The server handles one request at a time, and each request takes 50 ms. What is the most requests per second it can handle?
= 20
> One request every 50 ms is 1000 / 50 = 20 per second. A 21st request in that second has to wait. Most of those 50 ms are spent waiting, not computing, which is exactly the time another thread could use.
```

The fix: **one thread per client**. The main loop only accepts, and hands each client to a new thread:

```java
while (true) {
    Socket socket = serverSocket.accept();
    Thread handler = new Thread(() -> {
        handle(socket);          // the same read-and-reply loop as before
        socket.close();          // (exception handling left out)
    });
    handler.start();             // start, NOT run: the loop goes straight back to accept()
}
```

This helps even on a computer with **one** CPU core, because most of the time is spent waiting. While one thread waits, another can work.

```quiz
Serving all 100 requests of one client takes about 5 seconds. Two clients arrive at the same moment. On the blocking server, how long does the second client wait until it is completely served, in seconds? And on the one-thread-per-client server? Type them as `blocking, threaded`.
= 10, 5
= 10,5
> On the blocking server, B waits 5 s for A to finish and then takes 5 s itself: 10 s (the average over the two clients is 7.5 s). With one thread per client, the waits overlap, and both finish after about 5 s.
```

## 4. Processes and threads

| | Process | Thread |
| --- | --- | --- |
| What | a running program | one line of work inside a process |
| Memory | its own; other processes cannot see it | **shared** with the other threads of the same process |
| Talks to others by | messages: files, sockets | reading and writing the same objects |

Every Java program starts with one thread, `main`. In the threaded server, the main thread and every client thread share the same objects and fields. (Local variables belong to one thread only.) Shared objects are what the next lesson is about.

Two ways to make a thread in Java:

```java
class MyThread extends Thread { public void run() { ... } }
new MyThread().start();

class MyRunnable implements Runnable { public void run() { ... } }
new Thread(new MyRunnable()).start();      // or a lambda: new Thread(() -> ...)
```

`Runnable` is usually better: a Java class can only extend one class, so extending `Thread` uses up your one chance. Either way, call **`start()`**, never `run()`: `run()` is just a normal method call on the current thread.

```quiz
`t` is a `Thread` whose `run` prints `A`. The next line prints `B`. The call is `t.run()`, not `t.start()`. What can be printed?
- [x] Only `AB`
- [ ] `AB` or `BA`
> `run()` is a normal call on the current thread, so `B` cannot print until `A` has been printed and `run` has returned. `start()` is the call that creates a new thread and would make `BA` possible.
```

## 5. A read is not a message

The client above sends lines and reads lines, so it is easy to think "one send = one read". **TCP does not work that way.** It delivers an ordered stream of bytes, with no boundaries. One `read` can return half a line, or two lines, or the end of one line and the start of the next. `readLine()` hides this by collecting bytes until it sees a newline, but if you read raw bytes yourself, you must do that work.

A **line protocol** makes the rule explicit: a message ends at `'\n'`. Bytes after the last newline are not a message yet; they wait for the next read. This is called **framing**:

```java
LineBuffer buffer = new LineBuffer();
buffer.push("hel");      // returns nothing. "hel" is waiting.
buffer.push("lo\nwor");  // returns ["hello"]. "wor" is waiting.
buffer.push("ld\n");     // returns ["world"].
```

`push("a\nb\n")` returns `["a", "b"]` from a single read. `push("a\n\n")` returns `["a", ""]`: the second newline ends an empty line. Each connection has its own buffer; two connections must not share leftovers.

```quiz
A fresh buffer is pushed `"hel"`, then `"lo\nwor"`. What does the second push return?
= [hello]
= hello
> The first push has no newline, so those bytes stay buffered. The second push completes the line `hello` and leaves `wor` waiting. If you returned `lo`, you threw away the bytes from the first read.
```

```quiz
What does one push of `"a\nb\n"` return?
= [a, b]
= a, b
> One read can contain two messages. The newlines are the boundaries, not the read calls. If you returned only `a`, you assumed one read is one message.
```

```quiz
What does one push of `"a\n\n"` return?
= [a, ]
= a,
> The second newline ends a line with no characters. Dropping it loses a message the protocol says is there. The answer is the line `a` and then an empty line, in that order.
```

## 6. When the server goes silent

The server can also crash or close the connection without answering. Then the client **cannot know** whether the request was processed: maybe the server did the work and died before replying, maybe it never started. This is called a **partial failure**.

So whether it is safe to retry depends on the operation:

- a **read-only** request (what is my balance?) can be retried safely
- a request with an **effect** (charge my card $20) might happen twice. It needs something extra, like a unique request ID the server remembers (an **idempotency key**), so that a repeat is recognised and ignored.

```quiz
The server accepted a valid request and closed the socket before sending a response. What does the client know?
- [ ] The server did not process the request, so it is safe to send it again unchanged.
- [ ] The server did process the request, so sending it again would double the effect.
- [x] The client cannot tell whether the server processed the request.
> A missing response is a partial failure. Silence is not a "no", and it is not a "yes". Whether a retry is safe depends on the operation.
```

## Recap

- A client connects to a server and sends requests; the server sends responses. They are separate processes that talk through sockets.
- Client: `new Socket(host, port)`. Server: `new ServerSocket(port)`, then `accept()` returns a new `Socket` per client.
- Wrap socket streams with `BufferedReader`/`InputStreamReader` and `PrintWriter`/`OutputStreamWriter`. Always `flush()`. `readLine()` returns `null` when the other side closes.
- A blocking server handles one client at a time. One thread per client lets the waiting overlap, even on one core.
- Processes have separate memory; threads in one process share it. Prefer `Runnable`, and call `start()`, not `run()`.
- TCP is a byte stream: one read is not one message. Frame messages yourself (for example, by newline), and keep leftovers for the next read.
- No reply does not mean "not done". Only retry operations that are safe to repeat.

## Your turn

`LineBuffer.push` implements the framing rule above. There is no socket in the tests. Each string is one read.

```exercise
title: Frame a byte stream into lines
file: src/main/java/practice/net/LineBuffer.java
smoke: practice.net.LineBufferSmokeTest
grade: practice.net.LineBufferGradeTest
solution: solutions/LineBuffer.java
```
