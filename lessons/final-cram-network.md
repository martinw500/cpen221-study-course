# Cram 4: networking

The short version of Module 4's Networking unit (Part 5, final only): clients and servers, sockets, one thread per client, message boundaries, and retries. About 15 minutes.

## Client, server, socket

A **server** is a program that waits for requests; a **client** connects to it and sends them. They are separate **processes** (separate running programs) with separate memory, so unlike threads they share nothing: they only talk by sending bytes through a **socket** (one end of a network connection).

```java
// server
ServerSocket server = new ServerSocket(4949);          // listen on port 4949
while (true) {
    // waits for a client; returns a NEW socket just for that client
    Socket s = server.accept();
    var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
    PrintWriter out = new PrintWriter(s.getOutputStream());
    // readLine() gives null when the client hung up
    for (String line = in.readLine(); line != null; line = in.readLine()) {
        out.println(handle(line));
        out.flush();                                   // send it now
    }
    s.close();
}

// client
Socket s = new Socket("localhost", 4949);
PrintWriter out = new PrintWriter(s.getOutputStream());
var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
out.println("hello"); out.flush();
String reply = in.readLine();       // waits until a line arrives
```

- `accept()` and `readLine()` **block**: they wait until something happens. `readLine()` waits for a whole line: if the other side sent `GET a` with no `'\n'`, it keeps waiting.
- Always `flush()` after writing. Without it the line can sit in a buffer, and then client and server both wait forever.
- `readLine()` returns `null` when the other side closed the connection.

```quiz
A client calls `out.println("GET x")` and then `in.readLine()`, and the program hangs forever. The server code is correct. What is the most likely bug?
- [x] The client never called `out.flush()`, so the request is still in its buffer.
- [ ] `readLine()` should be called before `println`. :: Then the client waits for a reply to a request it hasn't sent: it hangs too.
- [ ] The server must call `accept()` again for each line. :: `accept()` is once per client connection, not once per message.
> `PrintWriter` buffers output. Until `flush()`, nothing is sent, so the server waits for a request and the client waits for a reply.
```

## One thread per client

The server above is **blocking**: it serves one client completely before `accept()`ing the next. Others wait in line.

- If each request takes 50 ms, it serves at most 1000 / 50 = **20 requests per second**.
- Two clients needing 5 s each: blocking finishes them at 5 s and 10 s (average 7.5 s). Threaded: both at 5 s.

Fix: after each `accept()`, hand the socket to a new thread and go straight back to `accept()`:

```java
while (true) {
    Socket s = server.accept();
    // start, not run: run() would serve this client on the accept thread
    new Thread(() -> serve(s)).start();
}
```

This helps even on one core, because a client thread mostly waits on the network. With 3 clients connected the server has **4** threads: one per client plus the main thread looping on `accept()`. But now the client threads **share the server's objects**, so shared data (a hit counter, a map of users) needs the Part 5 tools: one lock or a thread-safe type.

```quiz
A blocking server takes 40 ms per request. At most how many requests can it answer per second?
= 25
hint: One request at a time, back to back: how many 40 ms slots fit in 1000 ms?
> 1000 ms / 40 ms = 25. A threaded server can overlap requests, so it is not limited this way.
```

## Messages and boundaries

TCP (the protocol sockets use) gives an ordered **stream of bytes with no message boundaries**: one read can return half a message, exactly one, or several stuck together. So a protocol must mark where a message ends. A **line protocol** ends each message with `'\n'`:

- Text after the last `'\n'` is not a full message yet: keep it as leftover for the next read.
- Each connection needs its own leftover buffer.
- An empty line is still a message. `String.split("\n")` drops empty strings at the end, so use `indexOf('\n')` in a loop instead.

```quiz
Using a line protocol, one read returns `"ADD 3\nADD 4\nGE"`. How many complete messages can be handled now?
= 2
hint: A message is complete only when its '\n' has arrived.
> `ADD 3` and `ADD 4` are complete. `GE` has no newline yet, so keep it; the next read will bring the rest (probably `T\n`).
```

## Failures and retries

When a reply never comes, the client **cannot tell** whether the request was lost on the way, the server crashed before doing it, or it was done and the reply was lost. This is **partial failure**.

- Read-only requests (like `GET`) can be retried freely.
- An **idempotent** operation gives the same result when repeated: "set balance to 50" is idempotent, "add 10" is not (retrying could add 20).
- For non-idempotent operations, the client makes a **unique request id** (an **idempotency key**) once and reuses it on every retry; the server remembers ids it has handled and answers a repeat without doing the work again.
- On the web: `GET` and `HEAD` only read, `PUT` (store this value here) and `DELETE` are idempotent, so all four may be retried. `POST` is not; it needs an idempotency key.

```quiz
Which requests are safe to simply retry after a timeout?
- [x] `GET /balance`
- [x] `SET name = "Kim"`
- [ ] `DEPOSIT 10` :: If the first one was done and only the reply was lost, retrying deposits 20. Give it a request id.
- [x] `DELETE item 7` (deleting something already deleted does nothing)
> Reads and "set to X" or "delete X" give the same result when repeated. "Add 10" piles up, so it needs a request id the server can recognize.
```

## Recap

- Client and server are separate processes; they talk only through sockets. `accept()` gives one socket per client.
- `readLine()` and `accept()` block; always `flush()`; `null` from `readLine()` = hung up.
- Blocking server: one client at a time (40 ms each → 25 per second). Threaded: `new Thread(...).start()` after each `accept()`, and shared server data needs a lock.
- TCP has no message boundaries: end messages with `'\n'`, keep leftovers per connection.
- Partial failure: retry reads and idempotent requests; use a request id for the rest.
