# Clients, servers and sockets

```video
D26sUZ6DHNQ | What sockets actually are · The Coding Gopher · 12 min
```

By the end of this lesson you can write a Java client that sends lines to a server and reads the replies, write the loop a server uses to answer one client, and explain why the two programs can only talk by sending messages.

## Step 1: Clients and servers

When you open `ubc.ca` in a browser, two programs on two computers talk. The **client** (your browser) asks for something. The **server** (a program on a remote computer) answers. Here is what happens:

1. The browser asks a **DNS** server, a kind of phone book: "where is `ubc.ca`?" The answer is an **IP address**, the number that names a computer on the network, like `52.223.56.149`.
2. The browser connects to that address and sends a **request**: the text `GET /`, which means "give me the home page".
3. The server sends back a **response**: the page.

One page is not one request. After the page comes back, the browser finds that it needs stylesheets, scripts, fonts and images, and it sends a request for each one, some to other servers. Loading `www.ubc.ca` takes 25 requests.

A request is only text. Here are the requests for a page that needs one stylesheet and one image:

```text
GET /
GET /style.css
GET /logo.png
```

```code
title: One page, many requests
hint: Start a list with the request for the page itself: `"GET " + page`.
hint: Then loop over `resources` and add `"GET " + resource` for each one, in order.
hint: Return the list. With no resources, the list holds just the page's request.
Write `static List<String> requestsFor(String page, List<String> resources)`. It returns the request for `page` first, then one request for each resource, in order. A request is `"GET "` followed by the path.

For example, `requestsFor("/", List.of("/style.css", "/logo.png"))` is `["GET /", "GET /style.css", "GET /logo.png"]`.

~~~starter
import java.util.*;

static List<String> requestsFor(String page, List<String> resources) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("requestsFor(\"/\", [/style.css, /logo.png])", List.of("GET /", "GET /style.css", "GET /logo.png"), () -> requestsFor("/", List.of("/style.css", "/logo.png")));
Check.check("requestsFor(\"/about\", [])", List.of("GET /about"), () -> requestsFor("/about", List.of()));
Check.check("requestsFor(\"/\", [/a.js])", List.of("GET /", "GET /a.js"), () -> requestsFor("/", List.of("/a.js")));
~~~
~~~solution
import java.util.*;

static List<String> requestsFor(String page, List<String> resources) {
    List<String> out = new ArrayList<>();
    out.add("GET " + page);
    for (String r : resources) {
        out.add("GET " + r);
    }
    return out;
}
~~~
```

```quiz
Put what happens when you open a website in the right order. Which list is correct?

- [ ] Browser sends `GET /`, then asks DNS for the address, then the server responds. :: The browser needs the address before it can connect to anything, so the DNS question comes first.
- [x] Browser asks DNS for the address, sends `GET /` to that address, then the server responds.
- [ ] Server responds, browser asks DNS for the address, then sends `GET /`. :: A server only responds to a request. The client speaks first.

> The client always speaks first. It finds the server's address (DNS), sends a request, and the server answers with a response. Then the browser may send many more requests for the page's other files.
```

## Step 2: Two programs, two memories

The client and the server are two separate **processes**. A process is a running program. The operating system gives each process its own memory, and one process cannot see another's variables.

So how do the two cooperate? By sending **messages**: bytes sent through a **socket**, which is one end of a network connection. (A **byte** is the smallest piece of data a computer sends: a number from 0 to 255. Text travels as bytes, about one per character.) The client writes bytes into its socket. They travel across the network and come out of the server's socket.

Compare that to **threads**, from the last units. A thread is one line of work inside a process. All the threads of one process share its memory: if one thread adds to a list, the other threads see that same list. Two processes have no such shared list. If the client wants the server to know a number, it must send it.

| | Process | Thread |
| --- | --- | --- |
| What it is | a running program | one line of work in a program |
| Memory | its own; others cannot see it | shared with the program's other threads |
| How two of them cooperate | send messages (sockets, files) | read and write the same objects |

```quiz
A client program has a field `int total = 5`. The server program, on another computer, has its own field `int total`. The server runs `total = 99`. What is the client's `total` now?

- [x] `5`
- [ ] `99` :: That would need the two programs to share memory. Separate processes have separate memory, so the server changed only its own `total`.
- [ ] `0` :: The client's variable keeps its value. Nothing the server does reaches into it.

> They are two processes, so they have two separate `total` variables. For the client to learn the server's number, the server must send it as a message.
```

```quiz
A chat server program keeps a field `List<String> messages`. Clients run on other laptops. Which of these can get a new message into that list? Select all.

- [x] A thread inside the server program calls `messages.add("hi")`.
- [ ] A client program calls `messages.add("hi")` on the server's list. :: The client is a separate process with its own memory. It has no way to reach the server's list, so this code could not even refer to it.
- [x] A client sends the line `hi` through its socket, and the server's code reads it and calls `messages.add`.
- [ ] A client changes its own copy of a `messages` list, and the server's list changes to match. :: Two processes never share a variable. The client's list and the server's list are two different objects in two different memories.

> Only code inside the server process can touch the server's list, and any of its threads can. A client can only send bytes; the server's own code decides to add them. That is message passing, and it is why this unit is about sockets while the last units were about locks.
```

## Step 3: The client

In Java the client is three moves: connect, send a line, read a line. The code from the lecture:

```java
Socket socket = new Socket(hostname, 4949);   // 1. connect (fails if no server is listening)

BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));

out.print("7\n");                              // 2. send the line "7"
out.flush();                                   //    push it out now
String reply = in.readLine();                  // 3. wait for one line back
```

A socket carries bytes. `socket.getInputStream()` gives the bytes coming in and `getOutputStream()` the bytes going out. You want lines of text, so you wrap each stream in two layers, like the lecture's picture:

```text
reading:  bytes in    ->  InputStreamReader (bytes to characters)   ->  BufferedReader (readLine())
writing:  PrintWriter (print, flush)  ->  OutputStreamWriter (characters to bytes)  ->  bytes out
```

`readLine()` waits for one whole line and returns it without the `\n`. You do not need to know more about the layers than this: the two wrapping lines are the same in every program, so copy them.

Socket and stream methods can throw `IOException`, a checked exception (from the Exceptions lesson). So the methods in this lesson say `throws IOException`.

The key line is `flush()`. A `PrintWriter` keeps what you print in a **buffer** (a waiting area in memory) and sends it later. Without `flush()` the line may sit in the buffer and never leave.

You do not need a network to practice the wrapping. A `ByteArrayInputStream` is an input stream that holds bytes you give it, and a `ByteArrayOutputStream` collects the bytes written to it. They stand in for the socket's two streams. (`"42\n".getBytes()` turns a string into its bytes.)

```java
InputStream in = new ByteArrayInputStream("42\n".getBytes());   // the "server" says 42
ByteArrayOutputStream out = new ByteArrayOutputStream();        // collects what we send
```

```code
title: Send one line, read one line
hint: Wrap the streams exactly as in the example: `BufferedReader` around an `InputStreamReader` around `in`, and `PrintWriter` around an `OutputStreamWriter` around `out`.
hint: Send `request + "\n"` with `print` (not `println`: its line ending changes between computers), then call `flush()`.
hint: Return `reader.readLine()`. Use the names `in` and `out` for the method's parameters, so name your wrappers something else.
Write `static String askOnce(InputStream in, OutputStream out, String request) throws IOException`. It sends `request` followed by `"\n"`, flushes, then reads one line from `in` and returns it.

For example, if `in` holds `"42\n"` and `request` is `"7"`, it writes `"7\n"` to `out` and returns `"42"`.

~~~starter
import java.io.*;

static String askOnce(InputStream in, OutputStream out, String request) throws IOException {
    return null;
}
~~~
~~~check
import java.io.*;
ByteArrayOutputStream sent = new ByteArrayOutputStream();
Check.check("returned line", "42", () -> {
    try { return askOnce(new ByteArrayInputStream("42\n".getBytes()), sent, "7"); }
    catch (IOException e) { return "IOException: " + e.getMessage(); }
});
Check.check("bytes sent (text after flush)", "7\n", () -> sent.toString());
Check.check("askOnce with a second reply waiting: only the first line", "a", () -> {
    try { return askOnce(new ByteArrayInputStream("a\nb\n".getBytes()), new ByteArrayOutputStream(), "x"); }
    catch (IOException e) { return "IOException: " + e.getMessage(); }
});
~~~
~~~solution
import java.io.*;

static String askOnce(InputStream in, OutputStream out, String request) throws IOException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
    PrintWriter writer = new PrintWriter(new OutputStreamWriter(out));
    writer.print(request + "\n");
    writer.flush();
    return reader.readLine();
}
~~~
```

```quiz
A client sends a request with `out.print("7\n")` but never calls `flush()`, then calls `in.readLine()`. The server is waiting for a line before it replies. What happens?

- [ ] The server gets `7` and replies; `readLine()` returns the reply. :: Only if the text left the buffer. The `PrintWriter` is holding it, so the server has not received anything.
- [ ] `readLine()` throws an exception because nothing was sent. :: Nothing is broken. Both sides are simply waiting, which does not throw.
- [x] Both programs wait forever: the client for a reply, the server for a request still stuck in the buffer.

> `print` only puts the text in a buffer. The server never sees it, so it never replies, so `readLine()` never returns. A program that hangs at `readLine()` is often one missing `flush()`.
```

## Step 4: The server

The server has the same streams, plus one new object. A **`ServerSocket`** listens on a **port**, a number that tells the computer which program a connection is meant for. It does not talk to clients itself. It only waits for them.

```java
ServerSocket serverSocket = new ServerSocket(4949);     // 1. listen on port 4949
Socket socket = serverSocket.accept();                  // 2. wait for a client
// 3. wrap socket's streams, as in the client
for (String line = in.readLine(); line != null; line = in.readLine()) {   // 4. read until null
    out.print(reply(line) + "\n");
    out.flush();
}
socket.close();                                         // 5. done with this client
```

The key lines are two. `accept()` waits until a client connects and then returns a **new `Socket`** for that client, so each client gets its own. And `readLine()` returns `null` when the client hangs up (closes its end). `null` is how the loop knows there is nothing more to read. An empty string `""` is different: it is a real, empty line the client sent.

The loop `for (String line = in.readLine(); line != null; line = in.readLine())` reads a line, stops on `null`, and reads the next. It works on any `BufferedReader`, so you can practice it on text in memory: `new BufferedReader(new StringReader("a\nb\n"))`. A `StringReader` reads the characters of a string you give it, the way `InputStreamReader` reads characters from a socket.

```code
title: Read until the client hangs up
hint: Use the loop from the example: `for (String line = in.readLine(); line != null; line = in.readLine())`.
hint: Keep a counter `n = 0` and add 1 inside the loop body.
hint: Return `n` after the loop. An empty line is still a line, so count it.
Write `static int countLines(BufferedReader in) throws IOException`. It reads lines until `readLine()` returns `null` and returns how many lines it read.

For example, a reader over `"a\n\nb\n"` has 3 lines: `a`, an empty line, and `b`.

~~~starter
import java.io.*;

static int countLines(BufferedReader in) throws IOException {
    return 0;
}
~~~
~~~check
import java.io.*;
Check.check("countLines of \"a\\n\\nb\\n\"", 3, () -> { try { return countLines(new BufferedReader(new StringReader("a\n\nb\n"))); } catch (IOException e) { return -1; } });
Check.check("countLines of \"\"", 0, () -> { try { return countLines(new BufferedReader(new StringReader(""))); } catch (IOException e) { return -1; } });
Check.check("countLines of \"x\\n\"", 1, () -> { try { return countLines(new BufferedReader(new StringReader("x\n"))); } catch (IOException e) { return -1; } });
~~~
~~~solution
import java.io.*;

static int countLines(BufferedReader in) throws IOException {
    int n = 0;
    for (String line = in.readLine(); line != null; line = in.readLine()) {
        n++;
    }
    return n;
}
~~~
```

```code
title: Answer every request
hint: Wrap `in` and `out` as in Step 3. Then use the `for` loop from the countLines task over the reader.
hint: Inside the loop, turn the line into a number with `Integer.parseInt(line)` and reply with its square.
hint: Send the reply with `writer.print(square + "\n")`, then `writer.flush()`, once per line, inside the loop.
Write `static void serveSquares(InputStream in, OutputStream out) throws IOException`. For every line the client sends (a whole number), it sends back one line holding that number squared. It stops when the client hangs up. Flush after each reply.

For example, if `in` holds `"3\n10\n"`, then `out` receives `"9\n100\n"`.

~~~starter
import java.io.*;

static void serveSquares(InputStream in, OutputStream out) throws IOException {
}
~~~
~~~check
import java.io.*;
ByteArrayOutputStream out = new ByteArrayOutputStream();
Check.check("text sent for requests 3, 10", "9\n100\n", () -> {
    try { serveSquares(new ByteArrayInputStream("3\n10\n".getBytes()), out); }
    catch (IOException e) { return "IOException: " + e.getMessage(); }
    return out.toString();
});
Check.check("no requests means nothing sent", "", () -> {
    ByteArrayOutputStream o = new ByteArrayOutputStream();
    try { serveSquares(new ByteArrayInputStream(new byte[0]), o); }
    catch (IOException e) { return "IOException: " + e.getMessage(); }
    return o.toString();
});
Check.check("one request, -4", "16\n", () -> {
    ByteArrayOutputStream o = new ByteArrayOutputStream();
    try { serveSquares(new ByteArrayInputStream("-4\n".getBytes()), o); }
    catch (IOException e) { return "IOException: " + e.getMessage(); }
    return o.toString();
});
~~~
~~~solution
import java.io.*;

static void serveSquares(InputStream in, OutputStream out) throws IOException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
    PrintWriter writer = new PrintWriter(new OutputStreamWriter(out));
    for (String line = reader.readLine(); line != null; line = reader.readLine()) {
        int x = Integer.parseInt(line);
        writer.print((x * x) + "\n");
        writer.flush();
    }
}
~~~
```

```quiz
A server runs `Socket a = serverSocket.accept();` and talks to client 1. Later it runs `Socket b = serverSocket.accept();` for client 2. Which is true?

- [ ] `a` and `b` are the same object: the `ServerSocket` has one connection that all clients share. :: Each `accept()` returns a new `Socket`. Two clients never share one.
- [x] `a` and `b` are different `Socket`s. The `ServerSocket` only waits for new clients.
- [ ] The server reads clients' lines with `serverSocket.getInputStream()`. :: A `ServerSocket` has no streams. You read from the `Socket` that `accept()` returned.

> The `ServerSocket` only listens. Each `accept()` hands back a fresh `Socket` for one client, and its streams are the ones you read and write.
```

## Step 5: Put it together

Now both halves, on a real network connection. In real life the client and the server are separate programs, often on separate computers. To keep the checks simple, each check runs the other half as a thread inside the same program. It still talks to your code only through the socket, exactly as a program on another computer would.

The checks use your own computer, which has the address `localhost`. Port number `0` means "pick any free port"; `getLocalPort()` tells you which. Nothing leaves your machine, so the checks are fast.

A real `Socket` gives you `getInputStream()` and `getOutputStream()`, the same two streams you used in memory, so everything from Steps 3 and 4 carries over. Here is the shape of a client:

```java
Socket socket = new Socket("localhost", port);   // connect
// wrap socket.getInputStream() and socket.getOutputStream()
// print + flush, then readLine
socket.close();                                  // hang up: the server's readLine() then returns null
```

```code
title: Write the client
hint: Connect with `new Socket("localhost", port)`, then wrap `getInputStream()` and `getOutputStream()` as in Step 3.
hint: Send every request line (`print(r + "\n")`) and `flush()` once after the loop, then read one reply per request with `readLine()` and add each to a list.
hint: Close the socket at the end, with `socket.close()`, so the server knows you are done. If the check says you got `null` replies, the server never saw your lines: check that you call `flush()` before the first `readLine()`.
Write `static List<String> fetchAll(int port, List<String> requests) throws IOException`. It connects to the server on `localhost` at `port`, sends each request as one line, then reads one reply line for each request and returns the replies in order. Close the socket when done.

The check's server replies to each line with that line in capital letters.

~~~starter
import java.io.*;
import java.net.*;
import java.util.*;

static List<String> fetchAll(int port, List<String> requests) throws IOException {
    return new ArrayList<>();
}
~~~
~~~check
import java.io.*;
import java.net.*;
import java.util.*;
Check.check("fetchAll(port, [hello, bye])", List.of("HELLO", "BYE"), () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        Thread t = new Thread(() -> {
            try (Socket s = server.accept()) {
                s.setSoTimeout(1000);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()));
                for (String line = in.readLine(); line != null; line = in.readLine()) {
                    out.print(line.toUpperCase() + "\n");
                    out.flush();
                }
            } catch (IOException e) { }
        });
        t.setDaemon(true);
        t.start();
        List<String> got = fetchAll(server.getLocalPort(), List.of("hello", "bye"));
        if (got != null && got.stream().anyMatch(Objects::isNull)) return "a null reply: the server never got your lines, gave up and hung up (did you flush?)";
        return got;
    } catch (IOException e) { return "IOException: " + e.getMessage(); }
});
Check.check("fetchAll(port, []) sends nothing and returns an empty list", List.of(), () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        Thread t = new Thread(() -> { try (Socket s = server.accept()) { s.getInputStream().read(); } catch (IOException e) { } });
        t.setDaemon(true);
        t.start();
        return fetchAll(server.getLocalPort(), List.of());
    } catch (IOException e) { return "IOException: " + e.getMessage(); }
});
~~~
~~~solution
import java.io.*;
import java.net.*;
import java.util.*;

static List<String> fetchAll(int port, List<String> requests) throws IOException {
    Socket socket = new Socket("localhost", port);
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
    for (String r : requests) {
        out.print(r + "\n");
    }
    out.flush();
    List<String> replies = new ArrayList<>();
    for (int i = 0; i < requests.size(); i++) {
        replies.add(in.readLine());
    }
    socket.close();
    return replies;
}
~~~
```

Now the other half. This server answers one client, then stops. Real servers wrap this in a loop that calls `accept()` again.

```code
title: Write the server
hint: `Socket socket = server.accept();` waits for the client and gives you its socket. Wrap its streams as before.
hint: Loop until `readLine()` is `null`. For each line, send `"echo: " + line + "\n"` and `flush()`.
hint: After the loop, call `socket.close()` and return. Do not call `accept()` again.
Write `static void serveOne(ServerSocket server) throws IOException`. It waits for one client with `accept()`. For each line the client sends, it replies with one line: `"echo: "` followed by that line. When the client hangs up, it closes the client's socket and returns.

~~~starter
import java.io.*;
import java.net.*;

static void serveOne(ServerSocket server) throws IOException {
}
~~~
~~~check
import java.io.*;
import java.net.*;
import java.util.*;
Object[] replies = new Object[1];
Thread[] serverThread = new Thread[1];
Check.check("replies to the lines a, b", List.of("echo: a", "echo: b"), () -> {
    try (ServerSocket server = new ServerSocket(0)) {
        serverThread[0] = new Thread(() -> { try { serveOne(server); } catch (IOException e) { } });
        serverThread[0].setDaemon(true);
        serverThread[0].start();
        try (Socket s = new Socket("localhost", server.getLocalPort())) {
            s.setSoTimeout(1000);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()));
            out.print("a\n"); out.flush();
            String r1 = in.readLine();
            out.print("b\n"); out.flush();
            String r2 = in.readLine();
            return List.of(r1, r2);
        } catch (SocketTimeoutException e) { return "no reply came back (did you flush?)"; }
    } catch (IOException e) { return "IOException: " + e.getMessage(); }
});
Check.check("serveOne returned after the client hung up", true, () -> {
    try { serverThread[0].join(1000); } catch (InterruptedException e) { }
    return !serverThread[0].isAlive();
});
~~~
~~~solution
import java.io.*;
import java.net.*;

static void serveOne(ServerSocket server) throws IOException {
    Socket socket = server.accept();
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()));
    for (String line = in.readLine(); line != null; line = in.readLine()) {
        out.print("echo: " + line + "\n");
        out.flush();
    }
    socket.close();
}
~~~
```

## Recap

- A client connects to a server and sends requests; the server sends responses. One web page load is many requests.
- Client and server are separate processes with separate memory. They cooperate only by sending messages through sockets. Threads of one process share memory; processes do not.
- Client: `new Socket(host, port)`, wrap `getInputStream()` and `getOutputStream()`, `print` then `flush()`, then `readLine()`.
- Server: `new ServerSocket(port)`, then `accept()` returns a new `Socket` for each client. Read until `readLine()` returns `null`, which means the client hung up.
- Always `flush()`. Without it a line can stay in the buffer and both sides wait forever.
