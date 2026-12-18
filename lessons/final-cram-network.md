# Cram 4: networking

This is the rest of Part 5 (final only): how programs talk over a network, servers with one thread per client, how messages are split, and what to do when a reply never comes. A few lines of idea, then small questions. Get one wrong? Read the explanation and keep going.

## Step 1: Client, server, socket

A **server** is a program that waits for requests. A **client** connects to it and sends them; the server sends back responses. Client and server are separate **processes** (separate running programs, often on different computers), so unlike threads they share **no** memory. They only talk by sending bytes through a **socket**: one end of a network connection. A **port** is a number that says which program on the computer the connection is for.

```java
// server
ServerSocket server = new ServerSocket(4949);   // listen on port 4949
while (true) {
    // waits for a client; returns a NEW socket just for that client
    Socket s = server.accept();
    var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
    PrintWriter out = new PrintWriter(s.getOutputStream());
    // readLine() gives null when the client hung up
    for (String line = in.readLine(); line != null; line = in.readLine()) {
        out.println(handle(line));
        out.flush();                              // send it now
    }
    s.close();
}

// client
Socket s = new Socket("localhost", 4949);
PrintWriter out = new PrintWriter(s.getOutputStream());
var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
out.println("hello");
out.flush();
String reply = in.readLine();       // waits until a line arrives
```

- `accept()` and `readLine()` **block**: they wait until something happens. `readLine()` waits for a whole line, ending in `'\n'`.
- Always `flush()` after writing. `PrintWriter` keeps what you write in a buffer; `flush()` actually sends it.
- `readLine()` returns `null` when the other side closed the connection.

```quiz
A client and a server are both Java programs. The server has a field `int hits`. Can the client read `hits` directly?
- [ ] Yes, like threads share objects :: Threads of one process share memory. Client and server are separate processes with separate memory.
- [x] No
> The only way the client learns `hits` is by sending a request and reading the server's reply.
```

```quiz
What does `server.accept()` give back?
- [x] A new `Socket` for the one client that just connected
- [ ] The next line the client sent :: That's `readLine()`. `accept()` is about connections, not messages.
- [ ] A new thread for the client :: `accept()` makes no threads. A threaded server starts one itself (Step 2).
> One `accept()` per client connection. Each returned socket talks to exactly one client.
```

```quiz
The server is in `in.readLine()` and gets `null`. What does that mean?
- [x] The client closed the connection.
- [ ] The client sent an empty line. :: An empty line gives `""`, not `null`.
- [ ] No data has arrived yet. :: Then `readLine()` keeps waiting; it doesn't return.
> `null` means the stream ended: the other side hung up. That's why the loop stops at `null`.
```

```quiz
A client calls `out.println("GET x")` and then `in.readLine()`, and the program hangs forever. The server code is correct. What is the most likely bug?
- [x] The client never called `out.flush()`, so the request is still in its buffer.
- [ ] `readLine()` should be called before `println`. :: Then the client waits for a reply to a request it hasn't sent: it hangs too.
- [ ] The server must call `accept()` again for each line. :: `accept()` is once per client connection, not once per message.
> Until `flush()`, nothing is sent, so the server waits for a request and the client waits for a reply.
```

```quiz
A client does `out.print("GET a"); out.flush();` (`print`, not `println`), then waits for a reply. The server is in `readLine()`. What happens?
- [x] Both wait forever: the server never sees a `'\n'`, so `readLine()` never returns.
- [ ] The server reads `GET a` and replies. :: `readLine()` returns only when a whole line, ending in `'\n'`, has arrived.
> `print` sends no newline. The server is still waiting for the end of the line.
```

## Step 2: One thread per client

The server above is **blocking**: it serves one client completely before it calls `accept()` for the next. Everyone else waits in line.

- If each request takes 50 ms, it can answer at most 1000 / 50 = **20 requests per second**.
- Two clients needing 5 s each: the first finishes at 5 s, the second at 10 s.

The fix: after each `accept()`, hand the socket to a new thread and go straight back to `accept()`:

```java
while (true) {
    Socket s = server.accept();
    // start, not run: run() would serve this client on the accept thread
    new Thread(() -> serve(s)).start();
}
```

This helps even on one core, because a client thread spends most of its time waiting on the network. But now the client threads **share the server's objects**, so shared data (a hit counter, a map of users) needs Cram 3's tools: one lock, or a thread-safe type.

```quiz
A blocking server takes 100 ms per request. At most how many requests can it answer per second?
= 10
hint: One request at a time, back to back: how many 100 ms slots fit in 1000 ms?
> 1000 / 100 = 10.
```

```quiz
A blocking server takes 40 ms per request. At most how many requests per second?
= 25
hint: 1000 ms divided by the time for one request.
> 1000 / 40 = 25. A threaded server can overlap requests, so it isn't limited this way.
```

```quiz
A blocking server gets two clients at the same moment; each needs 5 s of work. When does the **second** one finish, in seconds?
= 10
hint: The second waits for the whole first one.
> First 0 to 5 s, second 5 to 10 s. A threaded server finishes both at 5 s.
```

```quiz
A threaded server (the loop above) has 3 clients connected right now. How many threads does it have?
= 4
hint: One per client, plus the one running the accept loop.
> 3 client threads + the main thread looping on `accept()` = 4.
```

```quiz
A student writes `new Thread(() -> serve(s)).run();` in the accept loop. What happens?
- [x] It serves one client at a time, just like the blocking server.
- [ ] It works the same as `start()`. :: `run()` makes no thread: the accept loop itself runs `serve(s)` and only calls `accept()` again when that client is done.
> Same trap as Cram 2: `run()` is an ordinary call. Use `start()`.
```

```quiz
Each client thread runs `hits++` on the server's `int hits` field. Is that safe?
- [ ] Yes, each client has its own thread :: The threads are separate, but `hits` is one field they all share. `hits++` is read, add, write.
- [x] No
> Shared data across client threads needs a lock or an `AtomicInteger`, exactly like Cram 3.
```

## Step 3: Messages and boundaries

TCP (the protocol sockets use) delivers a stream of bytes, in order, with **no message boundaries**. One read can return half a message, exactly one, or several stuck together. So the two sides must agree where a message ends. A **line protocol** ends each message with `'\n'`:

- Text after the last `'\n'` is not a full message yet: keep it as **leftover** and add the next read to it.
- Each connection needs its own leftover.
- An empty line is still a message. `String.split("\n")` drops empty strings at the end, so use `indexOf('\n')` in a loop instead.

```quiz
Using a line protocol, one read returns `"ADD 3\nADD 4\nGE"`. How many complete messages can be handled now?
= 2
hint: A message is complete only when its '\n' has arrived.
> `ADD 3` and `ADD 4` are complete. `GE` has no newline yet, so keep it; the next read brings the rest.
```

```quiz
Read 1 returns `"HEL"`. Read 2 returns `"LO\nBY"`. After read 2, what text is left over, waiting for its `'\n'`?
= BY
hint: Join the reads: HELLO\nBY. Which part has its newline?
> `HELLO` is complete. `BY` is the leftover, kept for the next read.
```

```quiz
How many messages are in `"A\n\nB\n"`?
= 3
hint: Count the newlines: each one ends a message, even if the message is empty.
> `A`, an empty message, and `B`.
```

```quiz
What is `"A\n\n".split("\n").length`?
= 1
hint: split removes empty strings at the end.
> `split` gives `["A"]`: the empty message at the end is dropped. That's why the course splits with `indexOf('\n')` instead.
```

```quiz
A threaded server keeps **one** static leftover string shared by all client threads. What goes wrong?
- [x] One client's partial message can be glued onto another client's data.
- [ ] Nothing: leftovers are just text. :: Client A's `GE` and client B's `T\n` would become `GET` for the wrong client. Each connection needs its own.
> Each connection's bytes are a separate stream, so each needs its own leftover (a local variable in its thread works).
```

```code
title: Complete messages
Return the complete messages in `data`, in order, using a line protocol: each message ends with `'\n'` (the `'\n'` is not part of the message). Text after the last `'\n'` is not complete; leave it out. Empty messages count.
~~~starter
import java.util.*;

static List<String> complete(String data) {
    return new ArrayList<>(List.of(data.split("\n")));
}
~~~
~~~check
Check.check("complete(\"ADD 3\\nADD 4\\nGE\")", List.of("ADD 3", "ADD 4"), () -> complete("ADD 3\nADD 4\nGE"));
Check.check("complete(\"A\\n\\nB\\n\") (empty message in the middle)", List.of("A", "", "B"), () -> complete("A\n\nB\n"));
Check.check("complete(\"A\\n\\n\") (empty message at the end)", List.of("A", ""), () -> complete("A\n\n"));
Check.check("complete(\"no newline\")", List.of(), () -> complete("no newline"));
Check.check("complete(\"\")", List.of(), () -> complete(""));
~~~
~~~solution
import java.util.*;

static List<String> complete(String data) {
    List<String> msgs = new ArrayList<>();
    int start = 0;
    int nl = data.indexOf('\n', start);
    while (nl != -1) {
        msgs.add(data.substring(start, nl));
        start = nl + 1;
        nl = data.indexOf('\n', start);
    }
    return msgs;
}
~~~
hint: data.indexOf('\n', start) finds the next newline at or after start, or -1 if there is none.
hint: Loop: the message is data.substring(start, nl); then start = nl + 1 and look for the next newline. Stop at -1.
```

## Step 4: Failures and retries

When a reply never comes, the client **cannot tell** what happened: the request was lost on the way, the server crashed before doing it, or the server did it and the reply was lost. This is **partial failure**.

- Read-only requests (like `GET`) can be retried freely.
- An **idempotent** operation gives the same result when done twice as once. "Set balance to 50" is idempotent; "add 10" is not (a retry could add 20).
- For non-idempotent operations, the client makes a **unique request id** (an **idempotency key**) **once** and sends the same one on every retry. The server remembers the ids it has handled and answers a repeat without doing the work again.
- On the web: `GET` and `HEAD` only read; `PUT` (store this value here) and `DELETE` are idempotent. All four may be retried. `POST` is not idempotent; it needs an idempotency key.

```quiz
A client sends `DEPOSIT 10` and no reply ever comes. Which could have happened? Select all.
- [x] The request was lost before it reached the server.
- [x] The server crashed before doing the deposit.
- [x] The server did the deposit, and the reply was lost.
> All three look the same to the client: no reply. That's partial failure.
```

```quiz
Which operations are idempotent (same result if done twice)? Select all.
- [x] Set the balance to 50
- [ ] Add 10 to the balance :: Twice adds 20.
- [x] Delete item 7 (deleting it again does nothing)
- [x] Read the balance
- [ ] Append "hi" to the log :: Twice appends it twice.
> "Set to X", "delete X" and reads repeat safely. "Add" and "append" pile up.
```

```quiz
Which requests are safe to simply retry after a timeout? Select all.
- [x] `GET /balance`
- [x] `SET name = "Kim"`
- [ ] `DEPOSIT 10` :: If the first one was done and only the reply was lost, retrying deposits 20. Give it a request id.
- [x] `DELETE item 7`
> Reads, "set to X" and "delete X" give the same result when repeated. "Deposit 10" piles up.
```

```quiz
A client makes a **new** random request id on every retry of `DEPOSIT 10`. What goes wrong?
- [x] The server sees a new id each time, so it may do the deposit more than once.
- [ ] Nothing: any unique id works. :: The server recognizes a repeat only by seeing the **same** id again.
> Make the id once per request and reuse it on every retry of that request.
```

```quiz
Which web requests may be retried without an idempotency key? Select all.
- [x] `GET`
- [x] `PUT`
- [x] `DELETE`
- [ ] `POST` :: `POST` is not idempotent (it can create a new thing each time), so a retry needs an idempotency key.
> `GET` and `HEAD` only read; `PUT` and `DELETE` are idempotent.
```

## Recap

- Client and server are separate processes; they talk only through sockets. `accept()` gives one socket per client.
- `readLine()` and `accept()` block; always `flush()`; `readLine()` waits for `'\n'`; `null` = hung up.
- Blocking server: one client at a time (40 ms each → 25 per second). Threaded: `new Thread(...).start()` after each `accept()`; clients + 1 threads; shared server data needs a lock.
- TCP has no message boundaries: end messages with `'\n'`, keep leftovers per connection, split with `indexOf`.
- Partial failure: retry reads and idempotent requests (`GET`, `HEAD`, `PUT`, `DELETE`); reuse one request id for the rest.
