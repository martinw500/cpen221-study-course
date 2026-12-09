# Programming questions: Part 5

Part 5 is on the final exam only. Its topic list is our reading of the syllabus: PR4 already covers streams, threads and fork-join, so Part 5 is the rest of Module 4 (shared memory, locks, thread-safety arguments and networking).

Three programming questions in the workspace format of Quizzes 1 to 4: a class with its specs written, methods for you to finish, **quick tests** you run yourself (like `Tests.java` on PrairieLearn), and **full tests** like the hidden grading tests. Every rule the full tests check is written in the class's javadoc and below each question, so read those first.

Concurrency bugs often hide: a racy program can pass a test many times. So the full tests here do not just run threads and hope. They also hold a lock themselves and check that your method **waits** for it, and they use helper objects that make the bad interleaving happen on purpose. If your design follows the rules, the tests pass every time; if it breaks one, they fail every time.

We do not know how the final will grade these. On Quiz 1 you had 10 grading attempts; on Quizzes 2 and 3 you saw no grading results at all (you saved, and it was graded after the quiz). So debug with the quick tests and your own reasoning, and run the full tests last, as a check.

## Question 1: Bank accounts with transfer

An `Account` has an id that never changes and a balance that many teller threads change at once. The fields, the constructor and `id()` are provided. The rep invariant is `balance >= 0`.

**The rule for locks (the monitor pattern).** The account object itself, `this`, is the lock for its balance. Every method that reads or writes `balance` holds that lock. Then any other code can write `synchronized (account) { ... }` to make several calls on one account a single step, and every teller waits for it. This is the idiom from Lecture 20 ("more idiomatic is to synchronize on `this`"). A private lock object (`private final Object lock`) would be correct on its own, but other classes could not join in, so this question **requires** `this`, and the full tests check it by holding `synchronized (account)` themselves.

**Your task.** Complete the four TODOs in `Account.java`. Do not change any signature.

1. `int balance()`: the balance, read while holding the account's lock.
2. `void deposit(int amount)`: adds `amount`. Throws `IllegalArgumentException` if `amount <= 0`.
3. `boolean withdraw(int amount)`: if the balance is at least `amount`, takes it out and returns `true`; otherwise changes nothing and returns `false`. Throws `IllegalArgumentException` if `amount <= 0`. The check and the update happen under one lock.
4. `static boolean transfer(Account from, Account to, int amount)`: if `from` has at least `amount`, moves it to `to` and returns `true`; otherwise changes nothing and returns `false`. Throws `IllegalArgumentException` if either account is `null`, if `from` and `to` are the same account, or if `amount <= 0`. It holds the locks of **both** accounts while it checks and moves the money, and it always takes the lock of the account with the **lower id first**, whichever way the money goes.

For example:

```java
Account a = new Account(3, 100);
Account b = new Account(9, 50);
Account.transfer(b, a, 20);   // true: locks a (id 3) first, then b (id 9)
a.balance();                  // 120
b.balance();                  // 30
Account.transfer(b, a, 31);   // false: b has only 30, nothing changes
```

Why lower id first: if one thread runs `transfer(a, b, ...)` and another runs `transfer(b, a, ...)`, and each locks its `from` first, the first can hold `a` and wait for `b` while the second holds `b` and waits for `a`. Neither can go on: a **deadlock**. If every transfer takes the two locks in the same global order, no such cycle can form: a thread that holds a higher-id lock never waits for a lower-id one, so every wait points upward in id, and a chain of waits that only goes up can never come back to where it started. (Deadlock as a cycle is in the course; lock ordering, the standard fix, is not on the slides, so it is explained here.)

The full tests check, with these exact rules:

- `deposit`, `withdraw` and `balance` wait while another thread holds `synchronized (account)`.
- `transfer` waits while another thread holds the lock of `from`, and while another holds the lock of `to`.
- With the lower-id account's lock held by the test, a `transfer` in either direction waits there **holding nothing**: the higher-id account is still free, and its balance has not changed yet.
- 8 threads × 2,000 `withdraw(1)` calls on 10,000 succeed exactly 10,000 times.
- `transfer(a, b, 1)` and `transfer(b, a, 1)` 50,000 times each on two threads finish within 5 seconds.
- 8 threads making 20,000 random transfers each among 6 accounts finish, keep the total, never go negative, and a thread that holds every lock (in id order) always sees the full total, never money half-way between two accounts.
- The argument checks, and that a failed transfer or withdrawal changes nothing.

```exercise
title: Account: balance, deposit, withdraw, transfer
file: src/main/java/practice/exam/Account.java
smoke: practice.exam.AccountSmokeTest
grade: practice.exam.AccountGradeTest
solution: solutions/exam/Account.java
```

<details><summary>Solution ideas</summary>

- **`balance`, `deposit`, `withdraw`**: make each one a `synchronized` method. That is exactly "hold the lock of `this` for the whole body". Check the argument, then do the work; the check-and-update in `withdraw` is then one critical section. The argument check may sit inside or outside the lock: it only reads the parameter.
- **`transfer`**: check the arguments first. Then pick the order: `Account first = from.id() < to.id() ? from : to;` and `Account second = (first == from) ? to : from;`. Nest two blocks, `synchronized (first) { synchronized (second) { ... } }`, and inside them check `from.balance >= amount`, then subtract and add. Inside the class you may use the fields of both accounts directly; calling `from.withdraw(...)` inside the blocks also works, because Java's locks are re-entrant (a thread may take a lock it already holds).
- **What fails and why.** `if (from.withdraw(amount)) to.deposit(amount);` with no outer blocks takes one lock at a time, so for a moment the money is in neither account. `synchronized (from) { synchronized (to) { ... } }` deadlocks when two transfers go opposite ways. A `private final Object lock` per account is correct on its own, but breaks this class's stated rule that the account itself is the lock.

</details>

## Question 2: A page cache

A web server keeps a cache of pages that every client thread shares. Loading a page is slow, so each page should be loaded **once**. The class gets a `loader` (a `Function<String, String>` from url to page) in its constructor; the `loader` field and the first line of the constructor are provided. You choose the rest of the representation.

**Your task.** Complete the TODOs in `PageCache.java`, including the rep. Do not change any signature.

1. `String get(String url)`: the page for `url`, from the cache if it is there; otherwise call the loader, keep its result in the cache and return it. The loader is called **at most once per url** (until that url is evicted), however many threads ask at the same time. If the loader throws a `RuntimeException`, `get` throws it too and nothing is cached.
2. `String peek(String url)`: the cached page, or `null` if `url` is not cached. Never calls the loader.
3. `boolean evict(String url)`: removes `url` from the cache; returns whether it was there.
4. `int size()`: how many pages are cached.

`get`, `peek` and `evict` throw `IllegalArgumentException` if `url` is `null`. For example, with `new PageCache(url -> "page:" + url)`: `get("/home")` calls the loader and returns `"page:/home"`; a second `get("/home")` returns the same page without calling it; `peek("/about")` is `null`; `evict("/home")` is `true`, and then `size()` is `0`.

`get` is a **check-then-act**: "if it is not cached, load it and put it". Two threads can both see "not cached" and both load. The full tests check:

- A thread calls `get("/home")`, and the test holds its loader in the middle of the load. A second thread then calls `get("/home")`: it must **wait** (not call the loader), and after the load ends it must return the same page. The loader must have run once.
- 8 threads each ask for the same 50 urls in different orders, 5 times over: exactly 50 loads, every thread gets the right page, and `size()` is 50.
- A loader that throws the first time: `get` throws the same exception, `peek` is `null`, `size()` is `0`, and the next `get` loads again.
- `peek` and `evict` never call the loader; after `evict`, `get` loads again; the three `null` checks.

```exercise
title: PageCache: get once per url, peek, evict, size
file: src/main/java/practice/exam/PageCache.java
smoke: practice.exam.PageCacheSmokeTest
grade: practice.exam.PageCacheGradeTest
solution: solutions/exam/PageCache.java
```

<details><summary>Solution ideas</summary>

- **One atomic call.** Store the pages in a `ConcurrentHashMap<String, String>` and write `get` as `return pages.computeIfAbsent(url, loader);`. `computeIfAbsent` does the whole check-then-act as one atomic step: if `url` is missing, it calls the loader and stores the result, and another thread asking for the same url waits until that is done. If the loader throws, nothing is stored and the exception reaches the caller. `peek` is `pages.get(url)`, `evict` is `pages.remove(url) != null` (one call that both removes and tells you whether the key was there), and `size` is `pages.size()`.
- **Or one lock.** A plain `HashMap` and four `synchronized` methods also pass: inside `get`, check with `pages.get(url)`, and if it is `null`, load and `put`. Then the lock is held during the slow load, so every other `get` waits for it, even for other urls. That is slower but correct.
- **What fails.** A `ConcurrentHashMap` with `get` and then `put` is two atomic calls, not one: two threads can both see `null` and both load. Splitting a `synchronized` method into "check under the lock, load outside it, put under the lock" (to avoid holding the lock during slow work) has the same race.
- **The thread-safety argument**, as a comment next to the rep: `pages` is the only mutable state; it is a thread-safe map and every method makes exactly one call on it; the check-then-load-then-put is a single `computeIfAbsent`; `pages` is private and never returned; `loader` is final.

</details>

## Question 3: A key-value server's client handler

A small server stores text values under keys. For each client, the server accepts the connection and starts a new thread that calls `KvHandler.serve(in, out, store)` with that client's streams and the one `store` map that **every** client thread shares. You write `serve`. The class javadoc has the protocol as a table:

```text
request          reply
PUT key value    OK                stores value under key (replacing any old value)
GET key          VALUE value       if key is stored
                 ERR NOT_FOUND     if it is not
DEL key          OK                if key was stored (it is now removed)
                 ERR NOT_FOUND     if it was not
SIZE             SIZE n            how many keys are stored
QUIT             BYE               then serve returns without reading any more
anything else    ERR BAD_REQUEST   and serve goes on to the next line
```

Each request is one line and gets exactly one reply line. Words are separated by single spaces. A key is one non-empty word. In `PUT`, the value is everything after the second space, so `PUT city Vancouver BC` stores `Vancouver BC`, but it may not be empty. Commands are exact and upper case, so `get a`, `GET`, `GET a b`, `GET  a` (two spaces), `PUT a`, `SIZE 3`, `QUIT now` and the empty line are all bad requests. A session:

```text
client: PUT city Vancouver BC     server: OK
client: GET city                  server: VALUE Vancouver BC
client: DEL city                  server: OK
client: DEL city                  server: ERR NOT_FOUND
client: hello                     server: ERR BAD_REQUEST
client: SIZE                      server: SIZE 0
client: QUIT                      server: BYE
```

**Your task.** Write `serve` in `KvHandler.java`; you may add private helper methods. The full tests check:

- Every reply in the table, in order, and many bad requests followed by good ones.
- **Flush after every reply.** The tests hand `serve` one request at a time and check that the reply to each request had been flushed before `serve` asked for the next. One test talks to `serve` over a real socket on `localhost`, waiting 2 seconds at most for each reply.
- When the client hangs up, `readLine()` returns `null`, and `serve` returns with no reply. The last line may end without a newline.
- After `QUIT`, `serve` reads nothing more: the next line is still waiting in `in`.
- Two clients share the store: what one `PUT`s, the other can `GET`. Use the `store` you are given, not a field of your own.
- **Each request is one call on the store.** When two clients send `DEL k` at the same time, exactly one gets `OK` and the other `ERR NOT_FOUND`. The test's store makes `get` and `containsKey` wait for each other, so "check, then remove" always shows its race.

```exercise
title: KvHandler: serve one client
file: src/main/java/practice/exam/KvHandler.java
smoke: practice.exam.KvHandlerSmokeTest
grade: practice.exam.KvHandlerGradeTest
solution: solutions/exam/KvHandler.java
```

<details><summary>Solution ideas</summary>

- **The loop** is the server loop from the lectures: `for (String line = in.readLine(); line != null; line = in.readLine()) { ... }`. For each line, work out the reply, then `out.print(reply + "\n");` and `out.flush();` right away. If the line was `QUIT`, `return` after sending `BYE`.
- **Parsing.** `line.split(" ", -1)` splits on every single space and keeps empty pieces, so `GET  a` gives `["GET", "", "a"]` (3 pieces, bad) and `GET a ` gives `["GET", "a", ""]` (bad). Without the `-1`, Java drops trailing empty pieces and `GET a ` would wrongly pass. `GET` and `DEL` need exactly 2 pieces with a non-empty key; `SIZE` and `QUIT` must be the whole line. For `PUT`, use `line.split(" ", 3)`: at most 3 pieces, so the third holds the rest of the line, spaces included. It needs 3 pieces, and a non-empty key and value.
- **One call per request.** `GET`: `String v = store.get(key);` then `null` means not found. `DEL`: `store.remove(key)` returns the old value or `null`, so one call both removes and tells you whether it was there. Writing `if (store.containsKey(key)) { store.remove(key); ... }` is check-then-act: two clients can both see the key and both reply `OK`. A `ConcurrentHashMap` makes each call atomic, not a pair of calls.

</details>

## Recap

- The monitor pattern: the object is its own lock, and every method that touches the state holds it, reads included.
- Two locks: always take them in one global order (lower id first), and hold both while the money moves.
- A check-then-act on shared data must be one atomic step: one `synchronized` block, or one call such as `computeIfAbsent` or `remove`.
- A line protocol server: read until `null`, one reply per line, `flush()` after every reply, stop reading after `QUIT`.
