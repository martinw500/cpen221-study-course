# When the server goes silent

By the end of this lesson you can explain why a missing reply does not tell a client whether its request was done, say which requests are safe to send again, and write a server handler that ignores a repeated request.

## Step 1: Silence is neither yes nor no

A client sends `add 10` to a bank server and waits. No reply comes back. What happened? There are three possibilities:

- **The request never arrived.** The network lost it. The server never saw it, so nothing was added.
- **The server crashed before doing the work.** Nothing was added.
- **The server did the work and then the reply was lost** (or the server crashed after adding). The 10 was added, and the client cannot see it.

From the client's side all three look the same: silence. That is a **partial failure**: part of the system (the network or the server) failed, while the rest kept going, and the client cannot tell which part. A missing reply is not a "no", and it is not a "yes".

So a client should keep three answers apart: a reply that says yes, a reply that says no, and no reply at all. Only the first two are real answers.

```code
title: What does the client know?
hint: Run Check. Which input does the starter get wrong?
hint: `null` means no reply came. The starter treats that as "not done", but the server may have done the work before the reply was lost.
hint: Test `reply == null` first and return `"unknown"`. Keep the other two cases as they are.
Write `static String outcome(String reply)`. `reply` is the line the server sent back, or `null` if no reply came. Return `"done"` for a reply that starts with `"OK"`, `"not done"` for a reply that starts with `"ERR"` (the server answered and refused), and `"unknown"` when there was no reply.

The starter treats silence as a no. Fix it.

~~~starter
static String outcome(String reply) {
    if (reply == null || reply.startsWith("ERR")) {
        return "not done";
    }
    return "done";
}
~~~
~~~check
Check.check("outcome(\"OK 110\")", "done", () -> outcome("OK 110"));
Check.check("outcome(\"ERR no such account\")", "not done", () -> outcome("ERR no such account"));
Check.check("outcome(null): no reply came", "unknown", () -> outcome(null));
~~~
~~~solution
static String outcome(String reply) {
    if (reply == null) {
        return "unknown";
    }
    if (reply.startsWith("ERR")) {
        return "not done";
    }
    return "done";
}
~~~
```

```quiz
A client sent `add 10` and got no reply. What can it conclude? Select all that are true.

- [x] The request may never have reached the server.
- [x] The server may have added 10 and the reply was lost.
- [ ] The server did not add 10, because no reply came. :: A missing reply says nothing about the work. The server may have done it and failed afterwards.
- [ ] The server did add 10, because servers always do what they receive. :: The request may never have arrived, or the server may have crashed before doing anything.

> The client sees the same silence in every case. It cannot tell "not done" from "done, but I was not told". Deciding what to do next needs something besides the silence.
```

## Step 2: Read-only requests are safe to send again

What should the client do after silence? The simplest answer is to **retry**: send the same request again. Whether that is safe depends on what the request does.

A **read-only** request only looks at data and changes nothing. "What is my balance?" is read-only. If the first one was done, the retry just looks again. If it was not done, the retry is the one that works. Either way the client ends up with an answer, and no harm is done.

Web requests show this in their first word. `GET` asks for data and `HEAD` asks only for its headers. Both are defined to be read-only (the web's rules call them **safe** methods). `POST` is used to make something happen, such as charging a card, so it is not.

```text
GET /balance        read-only: retry freely
HEAD /ping          read-only: retry freely
POST /charge        has an effect: a retry might do it twice
```

```code
title: Which requests can we retry freely?
hint: Each request is a String like `"GET /balance"`. The method is the text before the first space.
hint: `request.startsWith("GET ")` is true for a GET request. Check `HEAD ` the same way.
hint: Make a new list, loop over `requests`, and add each request that starts with `"GET "` or `"HEAD "`, keeping the order.
Write `static List<String> readOnly(List<String> requests)`. It returns the requests that are read-only, meaning they start with `"GET "` or `"HEAD "`, in their original order.

For example, `readOnly(List.of("GET /a", "POST /b", "HEAD /c"))` is `["GET /a", "HEAD /c"]`.

~~~starter
import java.util.*;

static List<String> readOnly(List<String> requests) {
    return new ArrayList<>(requests);
}
~~~
~~~check
import java.util.*;
Check.check("readOnly([GET /a, POST /b, HEAD /c])", List.of("GET /a", "HEAD /c"), () -> readOnly(List.of("GET /a", "POST /b", "HEAD /c")));
Check.check("readOnly([POST /charge])", List.of(), () -> readOnly(List.of("POST /charge")));
Check.check("readOnly([])", List.of(), () -> readOnly(List.of()));
~~~
~~~solution
import java.util.*;

static List<String> readOnly(List<String> requests) {
    List<String> out = new ArrayList<>();
    for (String r : requests) {
        if (r.startsWith("GET ") || r.startsWith("HEAD ")) {
            out.add(r);
        }
    }
    return out;
}
~~~
```

```quiz
After 2 seconds of silence, a client wants to retry. For which request is a plain retry always harmless?

- [x] `GET /balance`
- [ ] `POST /transfer?to=sam&amount=50` :: If the first one went through, the retry sends another 50.
- [ ] `POST /order?item=book` :: A retry could place a second order.

> A read-only request changes nothing, so doing it twice is the same as doing it once. Requests with an effect need more thought, which is the next step.
```

## Step 3: Idempotent: same result when repeated

Many requests change something. Some of them are still safe to repeat. An operation is **idempotent** if doing it twice leaves things the same as doing it once.

- `set balance to 50` is idempotent. After one run the balance is 50. After two runs it is still 50.
- `add 10 to balance` is **not**. After one run the balance is 110. After two it is 120.

The difference: "set" says what the final state should be, and "add" says how to change the current one. Repeating a "set" lands on the same state. Repeating an "add" moves further each time.

Idempotent is about the state, not the reply. Delete a file twice: the first delete removes it, and the second finds nothing and may reply "not found". The replies differ, but the file is gone either way, so delete is idempotent.

Web requests have idempotent methods too. `PUT` means "store this value here" (a "set"), and `DELETE` means "remove this". Both are defined to be idempotent. `POST` is not.

So after silence, a client may retry an idempotent request. But a request like `add 10` is not safe to just send again: if the first one did happen, the retry adds 10 again.

```code
title: Do it again
hint: Start with `int result = balance;` and loop `times` times, applying the operation each time.
hint: For `"set"`, each pass does `result = amount;`. For `"add"`, each pass does `result = result + amount;`.
hint: With `times` equal to `0` the loop never runs, so the balance is unchanged.
Write `static int apply(int balance, String op, int amount, int times)`. It applies the operation `times` times in a row and returns the final balance. `op` is `"set"` (the balance becomes `amount`) or `"add"` (`amount` is added to the balance).

For example, `apply(100, "set", 50, 2)` is `50` and `apply(100, "add", 10, 2)` is `120`.

~~~starter
static int apply(int balance, String op, int amount, int times) {
    return balance;
}
~~~
~~~check
Check.check("apply(100, \"set\", 50, 2)", 50, () -> apply(100, "set", 50, 2));
Check.check("apply(100, \"add\", 10, 2)", 120, () -> apply(100, "add", 10, 2));
Check.check("apply(100, \"add\", 10, 0)", 100, () -> apply(100, "add", 10, 0));
Check.check("apply(100, \"set\", 50, 1)", 50, () -> apply(100, "set", 50, 1));
~~~
~~~solution
static int apply(int balance, String op, int amount, int times) {
    int result = balance;
    for (int i = 0; i < times; i++) {
        if (op.equals("set")) {
            result = amount;
        } else {
            result = result + amount;
        }
    }
    return result;
}
~~~
```

```quiz
Which operations are idempotent? Select all.

- [x] Set the user's email to `a@b.com`. :: Doing it again leaves the same email.
- [x] Cancel order #12. (A second cancel replies "already cancelled".)
- [ ] Append a line to a log file. :: Each repeat adds another line.
- [ ] Add one to a counter. :: Each repeat raises the count again.

> Idempotent means the same state after one run or many. "Set to X" is like that, and so is cancelling: after the first cancel the order is cancelled, and a second one leaves it cancelled. Its reply differs, but the state does not. "Append" and "add to" are not idempotent: their effect piles up.
```

## Step 4: Idempotency keys

Some effects cannot be made idempotent. Charging a card or adding money is a "do it" request. The fix is an **idempotency key**: the client gives each request a unique **id**, and the server remembers the ids it has already handled. If an id comes in again, the server does not do the work a second time. It just answers.

For this to work the client must choose the id once, before the first try, and **reuse the same id** on every retry of that request. A new request gets a new id.

```text
client: add id=r1 amount=10   -> (silence)
client: add id=r1 amount=10   -> (retry, same id)
server: r1 seen before? Then do not add again.
```

On the server, a `Set<String>` (a collection with no duplicates) holds the ids seen so far. `seen.contains(id)` asks if an id is in it; `seen.add(id)` puts it in.

```code
title: Ignore a repeated id
mode: class
hint: The account has to remember every id it has handled, from one call to the next. Local variables are gone when `handle` returns, so it needs a field: `private final Set<String> seen = new HashSet<>();`.
hint: In `handle`, first ask `if (!seen.contains(id))`. Only then change the balance.
hint: Put the id in `seen` in the same branch, `seen.add(id)`. Return `balance` at the end whether or not the request was new.
Write `handle(String id, int amount)` in `Account`. The first time it sees an `id`, it adds `amount` to the balance. If it has seen the same `id` before, it adds nothing. Either way it returns the current balance. The `import` line gives you `Set` and `HashSet`.

~~~starter
import java.util.*;

class Account {
    private int balance = 0;

    int handle(String id, int amount) {
        balance += amount;
        return balance;
    }
}
~~~
~~~check
Account acct = new Account();
Check.check("handle(\"r1\", 10)", 10, () -> acct.handle("r1", 10));
Check.check("the same request again: handle(\"r1\", 10)", 10, () -> acct.handle("r1", 10));
Check.check("a new id: handle(\"r2\", 5)", 15, () -> acct.handle("r2", 5));
Check.check("an old id again, after other requests: handle(\"r1\", 10)", 15, () -> acct.handle("r1", 10));
~~~
~~~solution
import java.util.*;

class Account {
    private int balance = 0;
    private final Set<String> seen = new HashSet<>();

    int handle(String id, int amount) {
        if (!seen.contains(id)) {
            seen.add(id);
            balance += amount;
        }
        return balance;
    }
}
~~~
```

```quiz
A client retries `add 10` after silence, but its code makes a fresh random id for every send. What happens if the first request had worked and only the reply was lost?

- [ ] The server sees a repeated request and ignores the retry. :: The ids differ, so the server cannot tell it is a repeat.
- [x] The server adds 10 twice, because it sees two different ids.
- [ ] The server crashes because it receives two requests. :: It does not crash. It just treats them as two separate requests.

> The server can only spot a repeat by the id. The client must make the id once per request and send it again on every retry.
```

## Step 5: Put it together

A real server answers a retry with the **same reply** the first one got. Then the client cannot tell the difference between a first try and a retry. Your handler reads one request line at a time:

- `ADD <id> <amount>`: add the amount, unless this id was seen. Reply `OK <balance>`, where `<balance>` is the balance right after the first time it was handled.
- `BALANCE`: reply `OK <balance>` with the current balance.
- anything else: reply `ERR`. That includes an `ADD` without both an id and an amount, such as `ADD r9`.

Store each id's reply in a `Map<String, String>` (id to reply). `replies.get(id)` gives the stored reply or `null` if there is none, and `replies.put(id, reply)` saves one. `line.split(" ")` cuts a line into its words.

```code
title: A server handler that survives retries
mode: class
hint: The `Set` from Step 4 remembered only that an id was seen. Now you also need the reply it got, so use a field `private final Map<String, String> replies = new HashMap<>();` (id to reply).
hint: For `ADD`, first check `replies.get(p[1])`. If it is not `null`, return that stored reply and do nothing else. Otherwise add the amount (`Integer.parseInt(p[2])`), build `"OK " + balance`, save it with `replies.put(p[1], reply)`, and return it.
hint: `ADD r9` splits into only 2 words, so `p[2]` does not exist and throws. Handle `ADD` only when `p.length == 3`; any other line falls through to `ERR`.
Write `String handle(String line)` in `Ledger`, following the rules above. A repeated `ADD` returns exactly the reply it got the first time, even if other requests changed the balance since. The starter already splits the line into words and answers `BALANCE`; you write the `ADD` part.

~~~starter
import java.util.*;

class Ledger {
    private int balance = 0;

    String handle(String line) {
        String[] p = line.split(" ");   // "ADD r1 10" -> ["ADD", "r1", "10"]
        if (p[0].equals("BALANCE")) {
            return "OK " + balance;
        }
        // ADD goes here
        return "ERR";
    }
}
~~~
~~~check
Ledger l = new Ledger();
Check.check("ADD r1 10", "OK 10", () -> l.handle("ADD r1 10"));
Check.check("ADD r1 10 again (a retry)", "OK 10", () -> l.handle("ADD r1 10"));
Check.check("BALANCE after the retry", "OK 10", () -> l.handle("BALANCE"));
Check.check("ADD r2 5", "OK 15", () -> l.handle("ADD r2 5"));
Check.check("ADD r1 10 once more: the first reply, balance unchanged", "OK 10", () -> l.handle("ADD r1 10"));
Check.check("BALANCE", "OK 15", () -> l.handle("BALANCE"));
Check.check("an unknown command", "ERR", () -> l.handle("SUBTRACT r3 1"));
Check.check("ADD with no amount: ADD r9", "ERR", () -> l.handle("ADD r9"));
Check.check("BALANCE after the bad ADD", "OK 15", () -> l.handle("BALANCE"));
~~~
~~~solution
import java.util.*;

class Ledger {
    private int balance = 0;
    private final Map<String, String> replies = new HashMap<>();

    String handle(String line) {
        String[] p = line.split(" ");
        if (p[0].equals("BALANCE")) {
            return "OK " + balance;
        }
        if (p[0].equals("ADD") && p.length == 3) {
            String old = replies.get(p[1]);
            if (old != null) {
                return old;
            }
            balance += Integer.parseInt(p[2]);
            String reply = "OK " + balance;
            replies.put(p[1], reply);
            return reply;
        }
        return "ERR";
    }
}
~~~
```

```quiz
Which requests need an idempotency key before it is safe to retry them after silence?

- [ ] `GET /balance` :: It is read-only. A retry changes nothing.
- [ ] `PUT /user/7/email` with the new email :: "Set to X" is idempotent. A repeat leaves the same state.
- [x] `POST /transfer` that moves 50 from one account to another
- [x] `POST /charge` that bills a card 20

> Read-only and idempotent requests can simply be retried. Effects that pile up, like a transfer or a charge, need a key the server can recognise, so that a retry after silence is not done twice.
```

## Recap

- When a reply is missing, the client cannot tell whether the request was lost, never started, or done with the reply lost. This is a partial failure.
- Read-only requests (like `GET`) can be retried freely.
- An idempotent operation gives the same result when repeated: "set to X" is, "add 10" is not.
- For effects that pile up, the client makes a unique id once per request and reuses it on retries. The server remembers the ids it has handled and answers a repeat without doing the work again.
