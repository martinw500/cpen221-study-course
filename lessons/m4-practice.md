# Module 4 practice

Mixed questions on everything in Module 4: threads, fork-join, shared memory and network programming. They are new questions in the shape of the quiz ones. For interleaving questions, list the possible orders on paper before you choose.

At the end there is a programming question: a class that many threads use at once, where one missing lock loses data.

## Threads

```quiz
Thread T1 prints `A` then `B`. Thread T2 prints `C`. Main starts both, then joins both. Which outputs are possible? Select all.
- [x] `ABC`
- [x] `ACB`
- [x] `CAB`
- [ ] `BAC`
- [ ] `CBA`
> Each thread's own steps stay in order, so `A` always comes before `B`. `C` can go anywhere relative to them: before `A`, between `A` and `B`, or after `B`. Any output with `B` before `A` is impossible.
```

```quiz
`t` prints `t`. Main runs `t.start(); System.out.print("main"); t.join();`. What can be printed? Select all.
- [x] `tmain`
- [x] `maint`
- [ ] only `maint`, because main started first
> After `start()`, the new thread and main run at the same time, and either can print first. `join` only makes main wait at the end; it does not order the prints before it. With `t.run()` instead of `t.start()`, only `tmain` would be possible.
```

```quiz
`SumThread` computes `ans` in `run()`. Main runs `s.start();` and then immediately reads `s.ans`. What can main see?
- [ ] Always the full sum
- [x] Possibly 0, a partial sum, or the full sum
- [ ] It does not compile without `join`
> Without `join`, main may read `ans` before the helper has finished, or even before it has started. And with no happens-before edge, main is not even guaranteed to see the helper's writes. `s.join()` before reading fixes both problems.
```

## Fork-join

```quiz
A fork-join sum on an array of 8000 elements does the work sequentially when `hi - lo <= 1000`, and otherwise splits in half with `left.start(); right.run(); left.join();`. How many times is `start()` called? (The first call is `run()`, not `start()`.)
= 7
> Splits happen at size 8000 (1 split), 4000 (2 splits) and 2000 (4 splits). At 1000 the work is sequential. That is 7 splits, and each split calls `start()` once (on `left`). With `left.start(); right.start();` it would be 14.
```

```quiz
A student writes `left.start(); left.join(); right.run();`. What is wrong?
- [ ] Nothing. It computes the right answer.
- [x] It computes the right answer, but nothing runs in parallel.
- [ ] It deadlocks.
> `join` makes this thread wait until `left` is completely done, and only then does it start on `right`. The two halves never overlap, so it is a slow sequential sum with extra thread overhead. The right order is `left.start(); right.run(); left.join();`.
```

## Shared memory

```quiz
Two threads each run `count++` 1000 times on a shared, unsynchronized `int count` that starts at 0. Which statements are true? Select all.
- [x] The final count can be less than 2000
- [ ] The final count can be more than 2000
- [ ] The final count is always 2000, because `++` is one operation
- [x] The result can be different every time you run it
> `count++` is read, add 1, write. When the threads interleave, an increment can be overwritten and lost, so the count can come out low. It can never come out higher than the number of increments. Because it depends on timing, it can change from run to run, and a test can pass many times and still be wrong.
```

```quiz
`withdraw` is a `synchronized` method of `BankAccount`. Thread 1 withdraws from account `a` while thread 2 withdraws from a different account `b`. What happens?
- [x] They run at the same time. They lock different objects, and they do not share any data, so that is fine.
- [ ] Thread 2 waits for thread 1, because `withdraw` is synchronized.
- [ ] It deadlocks.
> A `synchronized` method locks `this`, the object it is called on. `a` and `b` are different objects with different locks, so the threads do not wait for each other. That is what you want: they touch different balances.
```

```quiz
Which of these make sure each key is computed only once, when several threads run it for the same missing key? `cache` is a `ConcurrentHashMap`. Select all.
- [ ] `if (!cache.containsKey(k)) cache.put(k, compute(k));`
- [x] `cache.computeIfAbsent(k, key -> compute(key));`
- [x] the `if`/`put` version inside a `synchronized (cache) { ... }` block, used by every thread that touches the cache
- [ ] the `if`/`put` version, with `cache` declared `volatile`
> The plain `if`/`put` is a check-then-act: two threads can both see "missing". `computeIfAbsent` is one atomic operation. A shared lock around the whole check-then-act also works, as long as every thread uses it. `volatile` only affects visibility of the variable `cache` itself, not atomicity.
```

```quiz
A field is declared `volatile int hits;` and many threads run `hits++`. Is that safe?
- [ ] Yes, `volatile` makes every operation on the field atomic
- [x] No, `volatile` makes writes visible, but `hits++` is still read, add, write
> `volatile` guarantees that every thread sees the latest written value. It does not glue the three steps of `++` together, so updates can still be lost. Use `synchronized` or an `AtomicInteger`.
```

## Network programming

```quiz
A client writes a request with a `PrintWriter` and then waits on `readLine()` for the answer, but the program hangs forever. The server is fine. What is the most likely bug?
- [x] The client never called `flush()`, so the request is still sitting in its buffer
- [ ] `readLine()` cannot read from a socket
- [ ] The server must call `accept()` again for every line
> `PrintWriter` collects output in a buffer and sends it when the buffer is full or when you call `flush()`. A short request stays in the buffer, the server never gets it, and both sides wait forever. One `accept()` gives a socket for the whole conversation, not per line.
```

```quiz
A fresh `LineBuffer` gets three reads: `"ab"`, then `"c\nd"`, then `"e\n"`. What does the third push return?
= [de]
= de
> The first read has no newline, so `ab` waits. The second completes `abc` and leaves `d` waiting. The third adds `e` and a newline, completing `de`. One read is never one message; the newlines decide.
```

```quiz
A request got no reply because the connection dropped. Which requests are safe to simply send again? Select all.
- [x] "What is my balance?"
- [x] "Set my email address to sam@example.com"
- [ ] "Add $20 to my balance"
- [ ] "Place a new order for one book"
> Reading changes nothing, so repeating it is harmless. Setting a field to a fixed value gives the same result twice (it is **idempotent**). Adding money or placing an order would happen twice if the first request did go through. Those need a unique request ID that the server remembers, so a repeat is recognised.
```

```quiz
Three clients arrive at the same moment. Serving one client takes 2 seconds, mostly waiting on a database. When is the **last** client finished, on a blocking server and on a server with one thread per client? Type them as `blocking, threaded`.
= 6, 2
= 6,2
> The blocking server serves them one after another: 2, 4, 6 seconds. With one thread per client, the waits overlap, and all three finish after about 2 seconds, even on a single core, because most of the time is waiting rather than computing.
```

## Programming question

A store's inventory, used by many checkout threads at once. The single-thread version is easy. The grading tests then run 8 threads at the same time, 20 times over, and check that no reservation or restock is ever lost and that stock never goes negative. Think about which steps of `reserve` must happen together.

```exercise
title: A thread-safe inventory
file: src/main/java/practice/threads/Inventory.java
smoke: practice.threads.InventorySmokeTest
grade: practice.threads.InventoryGradeTest
solution: solutions/Inventory.java
```
