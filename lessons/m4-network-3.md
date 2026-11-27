# A read is not a message

By the end of this lesson you can cut a stream of bytes into newline-ended messages, keeping any half-arrived message for the next read.

## Step 1: A stream has no boundaries

In the last lesson the client sent lines and the server read lines, so it is easy to think "one send is one read". It is not. Sockets send their bytes using **TCP** (Transmission Control Protocol), a set of rules that makes sure every byte arrives, in the order it was sent. But TCP delivers one long stream of bytes. Nothing marks where one `print` ended and the next began.

So when a program reads the raw stream, one read might return half a line, or two lines, or the end of one line and the start of the next. Which one you get depends on the network, not on how the sender wrote. `readLine()` hides this: it keeps collecting bytes until it sees a newline. Code that reads straight from `socket.getInputStream()`, with no `BufferedReader`, gets the raw pieces. This lesson shows the work `readLine()` does for you, so you can do it yourself.

Here a client prints `"hello\n"` and then `"world\n"`. Different runs could give these reads:

```text
read 1: "hello\nworld\n"           (everything at once)
read 1: "hello\nwor"   read 2: "ld\n"   (split in the middle of a word)
read 1: "hel"   read 2: "lo\nworld\n"
```

Same bytes, different cuts. To practice, write a method that cuts text into reads of a given size. Reads can end anywhere, so a read can end in the middle of a message.

```code
title: Cut a stream into reads
hint: Walk through the text in steps of `size`: `for (int i = 0; i < data.length(); i += size)`.
hint: Each read is `data.substring(i, end)`, where `end` is `i + size`, but no more than `data.length()` (the last piece may be shorter).
hint: `Math.min(a, b)` gives the smaller of two numbers, so `Math.min(i + size, data.length())` is the right `end`.
Write `static List<String> chunks(String data, int size)`. It returns `data` cut into pieces of `size` characters, in order. The last piece may be shorter. An empty string gives an empty list.

For example, `chunks("hello\nworld\n", 5)` is `["hello", "\nworl", "d\n"]`.

~~~starter
import java.util.*;

static List<String> chunks(String data, int size) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("chunks(\"hello\\nworld\\n\", 5)", List.of("hello", "\nworl", "d\n"), () -> chunks("hello\nworld\n", 5));
Check.check("chunks(\"abcd\", 2)", List.of("ab", "cd"), () -> chunks("abcd", 2));
Check.check("chunks(\"\", 3)", List.of(), () -> chunks("", 3));
Check.check("chunks(\"abc\", 10)", List.of("abc"), () -> chunks("abc", 10));
~~~
~~~solution
import java.util.*;

static List<String> chunks(String data, int size) {
    List<String> out = new ArrayList<>();
    for (int i = 0; i < data.length(); i += size) {
        out.add(data.substring(i, Math.min(i + size, data.length())));
    }
    return out;
}
~~~
```

```quiz
A client runs `out.print("a\n"); out.flush(); out.print("b\n"); out.flush();`. The server then does one raw read of whatever has arrived. Which results are possible? Select all.

- [x] `"a\nb\n"` :: Both lines may arrive together: one read can hold two messages.
- [x] `"a\n"` :: The first line may arrive alone, with the second still on its way.
- [x] `"a"` :: A read can even stop before the newline arrives.
- [ ] `"b\n"` :: A stream is in order. The read starts at the beginning, so `a` cannot be skipped.

> A read can end anywhere, so it can hold part of a message, one message or several. But the bytes always come in the order they were sent, and each read continues where the last one stopped.
```

## Step 2: A line protocol

If reads do not mark messages, the messages must mark themselves. The simplest rule is a **line protocol**: a message is a line, and it ends at `'\n'`. This is called **framing**. Text after the last `'\n'` is not a message yet: it is the start of one whose end has not arrived.

Take the text `"ping\npo"`. The complete messages are `ping`. The `po` waits for more bytes: the next read might make it `pong`.

To pull complete lines out of a `String`, use `indexOf('\n', from)`. It returns the position of the next `'\n'` at or after `from`, or `-1` if there is none. `text.substring(start, end)` gives the characters from `start` up to, but not including, `end`.

```java
String text = "ab\ncd\nef";
int nl = text.indexOf('\n');            // 2
String first = text.substring(0, nl);   // "ab"
int nl2 = text.indexOf('\n', nl + 1);   // 5
String second = text.substring(nl + 1, nl2);   // "cd"; "ef" has no '\n', so it waits
```

The pattern is a loop: find a newline, cut the line before it, move `start` to just after it, and look for the next one. Stop when `indexOf` gives `-1`.

```code
title: Pull out the complete lines
hint: Keep `start = 0` (where the current line begins). The loop condition is that `indexOf('\n', start)` is not `-1`.
hint: Inside the loop: `int nl = text.indexOf('\n', start);` then add `text.substring(start, nl)` to the list, then set `start = nl + 1`.
hint: Leave anything after the last newline alone: when `indexOf` returns `-1`, stop and return the list.
Write `static List<String> completeLines(String text)`. It returns every complete line in `text` (each one ended by `'\n'`), in order, without the `'\n'`. Text after the last `'\n'` is not a complete line, so leave it out.

For example, `completeLines("ab\ncd\nef")` is `["ab", "cd"]`.

~~~starter
import java.util.*;

static List<String> completeLines(String text) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("completeLines(\"ab\\ncd\\nef\")", List.of("ab", "cd"), () -> completeLines("ab\ncd\nef"));
Check.check("completeLines(\"a\\nb\\n\")", List.of("a", "b"), () -> completeLines("a\nb\n"));
Check.check("completeLines(\"abc\")", List.of(), () -> completeLines("abc"));
Check.check("completeLines(\"\")", List.of(), () -> completeLines(""));
Check.check("completeLines(\"x\\n\")", List.of("x"), () -> completeLines("x\n"));
~~~
~~~solution
import java.util.*;

static List<String> completeLines(String text) {
    List<String> out = new ArrayList<>();
    int start = 0;
    for (int nl = text.indexOf('\n', start); nl != -1; nl = text.indexOf('\n', start)) {
        out.add(text.substring(start, nl));
        start = nl + 1;
    }
    return out;
}
~~~
```

```quiz
A server has received the text `"ping\npo"` so far. Which describes it correctly?

- [ ] Two messages: `ping` and `po`. :: `po` has no newline after it. It is not finished: more bytes may follow, such as `ng\n`.
- [x] One complete message, `ping`, and the start of another that is still arriving.
- [ ] No messages yet, because the text does not end with a newline. :: `ping` is already followed by a newline, so it is complete. Only the end of the text is unfinished.

> A newline ends a message. Everything before the last newline is complete. What comes after it is a partial message that waits for the next read.
```

## Step 3: Empty lines, and what is left over

Two details trip people up.

**An empty line is a message.** In `"a\n\n"` there are two newlines, so there are two lines: `a`, and an empty line (a line with no characters). Your loop from Step 2 already handles this, because it cuts the characters between two newlines, and that can be nothing.

Be careful with `String.split("\n")`, which looks like an easy way to do all of this. It drops empty strings at the *end* of its result, so `"a\n\n".split("\n")` is just `["a"]`. The empty line is lost. And `"a\nb".split("\n")` gives `["a", "b"]`, with the unfinished `b` looking like a message. Use `indexOf`.

**The leftover must be kept.** The text after the last newline is the start of the next message. You must hold onto it and put the next read after it. `lastIndexOf('\n')` finds the last newline (or `-1` if there is none), and `substring(last + 1)` is everything after it. If there is no newline, `last + 1` is `0`, so you get the whole text, which is right: all of it is still waiting.

```code
title: What is left waiting
hint: `text.lastIndexOf('\n')` gives the position of the last newline, or `-1`.
hint: Everything after it is `text.substring(last + 1)`.
hint: When there is no newline, `last` is `-1`, and `substring(0)` is the whole text. That case needs no `if`.
Write `static String leftover(String text)`. It returns the part of `text` after the last `'\n'`: the start of a message that has not finished. If there is no `'\n'`, all of `text` is left over.

For example, `leftover("ab\ncd\nef")` is `"ef"`, `leftover("ab\n")` is `""` and `leftover("abc")` is `"abc"`.

~~~starter
static String leftover(String text) {
    return "";
}
~~~
~~~check
Check.check("leftover(\"ab\\ncd\\nef\")", "ef", () -> leftover("ab\ncd\nef"));
Check.check("leftover(\"ab\\n\")", "", () -> leftover("ab\n"));
Check.check("leftover(\"abc\")", "abc", () -> leftover("abc"));
Check.check("leftover(\"\")", "", () -> leftover(""));
~~~
~~~solution
static String leftover(String text) {
    return text.substring(text.lastIndexOf('\n') + 1);
}
~~~
```

```code
title: How many messages did this read finish?
hint: Each `'\n'` ends exactly one message, even an empty one.
hint: Loop over the positions with `for (int i = 0; i < chunk.length(); i++)` and count the ones where `chunk.charAt(i) == '\n'`.
Write `static int messagesFinished(String chunk)`. It returns how many messages end in `chunk`: one for every `'\n'`.

For example, `messagesFinished("a\n\nb")` is `2` (`a`, and an empty line).

~~~starter
static int messagesFinished(String chunk) {
    return 0;
}
~~~
~~~check
Check.check("messagesFinished(\"a\\n\\nb\")", 2, () -> messagesFinished("a\n\nb"));
Check.check("messagesFinished(\"abc\")", 0, () -> messagesFinished("abc"));
Check.check("messagesFinished(\"\\n\")", 1, () -> messagesFinished("\n"));
Check.check("messagesFinished(\"x\\ny\\nz\\n\")", 3, () -> messagesFinished("x\ny\nz\n"));
~~~
~~~solution
static int messagesFinished(String chunk) {
    int n = 0;
    for (int i = 0; i < chunk.length(); i++) {
        if (chunk.charAt(i) == '\n') {
            n++;
        }
    }
    return n;
}
~~~
```

```quiz
A server has received `"x\n\ny\n\n"`. How many messages does it hold, and what does `split("\n")` give for it?

- [x] 4 messages (`x`, an empty line, `y`, an empty line); `split` gives `["x", "", "y"]`.
- [ ] 4 messages; `split` gives `["x", "", "y", ""]`. :: The message count is right. But `split` drops every empty string at the end of its result, so the last empty line is lost too.
- [ ] 2 messages (`x` and `y`); `split` gives `["x", "y"]`. :: An empty line is a message, so count every `\n`. And `split` keeps an empty string in the middle; it only drops the ones at the end.
- [ ] 3 messages; `split` gives `["x", "", "y"]`. :: That is what `split` returns, but there are four `\n`s, so the protocol says four messages. `split` lost one.

> Four newlines end four messages: `x`, empty, `y`, empty. `split("\n")` first gives `["x", "", "y", "", ""]` (the last piece is the nothing after the final newline), then drops the empty strings at the end, leaving `["x", "", "y"]`. It loses a real message, which is why framing code uses `indexOf`.
```

## Step 4: One buffer per connection

Put the pieces together. A **buffer** is a place where the bytes that have arrived but are not yet a message wait. For each read, you add the new text to the end of the buffer, pull out the complete lines, and keep only the leftover in the buffer.

```text
buffer = ""
read "hel"        -> buffer "hel"          lines: none
read "lo\nwor"    -> buffer "hello\nwor"   lines: hello        buffer becomes "wor"
read "ld\n"       -> buffer "world\n"      lines: world        buffer becomes ""
```

The buffer must carry over from one read to the next, so it lives outside the per-read code. And each connection needs **its own** buffer: bytes from two clients must never be mixed.

```code
title: Frame a whole conversation
hint: Make `String pending = "";` before the loop over `reads`.
hint: For each read, do `pending = pending + read;`. Then add every complete line of `pending` to your result, and set `pending` to what is left over. Your `completeLines` and `leftover` from Steps 2 and 3 do those two jobs: copy them from their editors into this one, below `frameAll`, and call them.
hint: The order matters: add the new read to `pending` first, then cut lines, then keep only the leftover.
Write `static List<String> frameAll(List<String> reads)`. Each string in `reads` is one read from the same connection, in order. Return every complete line, in order, without the `'\n'`. Text that never gets its newline is not returned. Each editor on the page is separate, so if you want to use `completeLines` and `leftover`, copy them into this editor too.

For example, `frameAll(List.of("hel", "lo\nwor", "ld\n"))` is `["hello", "world"]`.

~~~starter
import java.util.*;

static List<String> frameAll(List<String> reads) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("frameAll([hel, lo\\nwor, ld\\n])", List.of("hello", "world"), () -> frameAll(List.of("hel", "lo\nwor", "ld\n")));
Check.check("frameAll([a\\nb\\n])", List.of("a", "b"), () -> frameAll(List.of("a\nb\n")));
Check.check("frameAll([a, \\n, \\n])", List.of("a", ""), () -> frameAll(List.of("a", "\n", "\n")));
Check.check("frameAll([abc]) has no newline", List.of(), () -> frameAll(List.of("abc")));
~~~
~~~solution
import java.util.*;

static List<String> frameAll(List<String> reads) {
    List<String> out = new ArrayList<>();
    String pending = "";
    for (String read : reads) {
        pending = pending + read;
        int start = 0;
        for (int nl = pending.indexOf('\n', start); nl != -1; nl = pending.indexOf('\n', start)) {
            out.add(pending.substring(start, nl));
            start = nl + 1;
        }
        pending = pending.substring(start);
    }
    return out;
}
~~~
```

```quiz
A server uses one buffer for every client. Client A's read is `"hel"`, then client B's read is `"x\n"`. What comes out for B?

- [ ] `x` :: That is what B sent. But a shared buffer holds A's `hel` in front of it.
- [x] `helx`, a message made of A's and B's bytes mixed together.
- [ ] Nothing, because B's read is too short. :: B's read ends in a newline, so a line completes. The problem is whose bytes are in it.

> A connection's leftover bytes belong to that connection. If two share a buffer, one client's half-message gets glued onto another's. Each connection needs its own buffer.
```

## Step 5: Put it together

Now make it a class, the way a real server would use it. Each connection has its own `LineBuffer`. Each call to `push` is one read: it returns the complete lines that read finished, and holds the leftover for next time. It is the inside of your `frameAll` loop, with one change: `pending` is now a field, so the leftover survives from one `push` call to the next. There is no socket in the tests: each string you push is one read.

```quiz
Three reads arrive on one connection, in order: `"ab"`, then `"c\nd"`, then `"\n\ne"`. After all three, how many complete messages have been delivered? Type a number.

= 3
hint: Join the reads into one text: `"abc\nd\n\ne"`. Count the newlines.
hint: Three newlines end three messages. Text after the last one (`e`) is still waiting.

> The text is `abc\nd\n\ne`: the messages are `abc`, `d` and an empty line. The `e` has no newline after it, so it is not a message yet.
```

```exercise
title: Frame a byte stream into lines
file: src/main/java/practice/net/LineBuffer.java
smoke: practice.net.LineBufferSmokeTest
grade: practice.net.LineBufferGradeTest
solution: solutions/LineBuffer.java
```

## Recap

- TCP gives an ordered stream of bytes with no message boundaries. One read can hold half a message, one message or several.
- A line protocol marks the end of a message with `'\n'`. Text after the last newline is not a message yet.
- An empty line is a message. `String.split` drops it at the end, so use `indexOf`.
- Keep the leftover for the next read, and give each connection its own buffer.
