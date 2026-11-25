# start, run and join

Every program so far did one thing at a time. A **thread** lets part of your program run at the same time as the rest. This lesson covers why that matters now, the three methods you use to control a thread, and how to reason about every order in which two threads' steps can interleave.

**By the end of this lesson you can:**

- explain why computers got more cores instead of faster ones, and what that means for your code
- create a thread and use `start`, `run` and `join` correctly
- list every possible output of a small two-thread program
- explain why `join` is needed before reading a thread's result

```video
r_MbozD32eo | Multithreading in 10 minutes · Coding with John · 10 min
b3C3ODumC24 | join() and isAlive() · Telusko · 4 min
```

A thread is a separate line of execution with its own call stack. Your program starts with one, the main thread. You make another by giving a `Thread` some work:

```java
Thread t = new Thread(() -> System.out.print("hi"));   // a Runnable lambda
t.start();
```

`Runnable` is a functional interface with one method, `void run()`. You can also subclass `Thread` and override `run()`, which is what the fork-join lecture does.

### Why this matters: the end of the free lunch

For about 50 years, the number of transistors on a chip doubled roughly every two years (**Moore's law**), and each new chip ran your old programs faster, for free. Around 2004 that stopped. Making one core faster ran into four walls:

- **power**: running faster needs more voltage, and the heat grows with voltage squared
- **wires**: signals can no longer cross the chip in one clock tick
- **complexity**: twice the design effort gives only about 1.4× the speed
- **instruction-level parallelism**: one program only has so many independent instructions to run at once

So the extra transistors became **more cores** instead. Four cores at half speed can do the same work as one big fast core with a quarter of the power, but only if the program actually uses all four. Since then, **programs only get faster if they use several threads**.

## 1. The three methods

| Call | What happens | Does the next line wait? |
| --- | --- | --- |
| `t.start()` | Creates a new thread, which will call `run()` | No. It returns right away. |
| `t.run()` | An ordinary method call on the **current** thread | Yes, until `run()` returns |
| `t.join()` | The current thread waits until `t` has finished | Yes, until `t` is done |

`start()` returning does not mean the new thread has done anything yet. It might not have printed a single character.

`join()` also guarantees you can see what the other thread wrote. If you read `left.ans` without joining first, you might get 0. It might look right on your laptop and still fail on the quiz.

`join()` can throw `InterruptedException`, a checked exception. A method like `main` can declare it with `throws InterruptedException`. But `run()` cannot: it overrides `Runnable.run()`, which declares no exceptions, so adding `throws` there does not compile. Inside `run()`, catch it:

```java
try {
    left.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();   // put the "interrupted" flag back
    return;                               // and stop
}
```

```quiz
What can this print?

~~~java
Thread t = new Thread(() -> System.out.print("A"));
t.run();
System.out.print("B");
~~~
- [x] Only `AB`
- [ ] `AB` or `BA`
- [ ] Only `BA`
> `run()` is a normal method call on the main thread. No new thread is created, so "A" is printed completely before the next line runs.
```

```quiz
What can this print?

~~~java
Thread t = new Thread(() -> System.out.print("A"));
t.start();
System.out.print("B");
~~~
- [ ] Only `AB`
- [x] `AB` or `BA`
- [ ] Only `BA`
> `start()` returns immediately, and both threads race. Either print can come first.
```

## 2. Reasoning about interleavings

Rules for "which outputs are possible":

1. Inside one thread, statements happen in order. `print("P"); print("Q");` in one thread can never come out as Q before P.
2. Between threads, anything can interleave, unless a `join` or a plain `run()` forces an order.
3. After `x.join()` returns, everything `x` printed has already happened.

Use these two threads for the next three questions. `P` then `Q` is one thread. `R` is another. `"."` is printed by main.

```java
Thread p = new Thread(() -> { System.out.print("P"); System.out.print("Q"); });
Thread r = new Thread(() -> System.out.print("R"));
```

```text
A: p.start(); r.start(); p.join(); print("."); r.join();
B: p.start(); p.join(); r.start(); print("."); r.join();
C: r.start(); p.run();  print("."); r.join();
D: p.start(); r.run();  print("."); p.join();
```

In D the join comes *after* the dot, so P and Q are free to happen after it.

```quiz
Which mains can print `PQ.R`?
- [x] A
- [x] B
- [x] C
- [ ] D
> A: `p.join()` comes before the dot, so P and Q are done; R was started but nothing waits for it before the dot, so it can come last. B: same, and R is not even started until after P and Q. C: `p.run()` prints P and Q on main before the dot; R runs on its own thread and can be late. D cannot: R runs on main with `r.run()`, so R is always before the dot.
```

```quiz
Which mains can print `R.PQ`?
- [ ] A
- [ ] B
- [ ] C
- [x] D
> In A, B and C, P and Q are finished before the dot (a join or a plain `run()` forces it), so the dot can never come before P. In D, main runs R itself, prints the dot, and only then joins `p`, so P and Q may come after the dot.
```

```quiz
Which mains can print `PRQ.`?
- [x] A
- [ ] B
- [x] C
- [x] D
> R has to land between P and Q, and the dot has to come last. A: both threads run together. C: R's thread runs while main does `p.run()`. D: `p`'s thread can print P, then main runs R, then `p` prints Q, and the dot can wait until after Q. B cannot: R starts only after `p.join()`, when P and Q are both done.
```

## Recap

- Single cores stopped getting much faster around 2004. Programs now speed up only by using several cores, through threads.
- A thread runs code with its own call stack. Give it a `Runnable` (often a lambda), or subclass `Thread` and override `run()`.
- `start()` creates the new thread and returns immediately. `run()` is just a normal method call on the current thread. `join()` waits until that thread has finished.
- Without `join`, you may read a thread's result before it is written, and you may not see its writes at all.
- To find every possible output, list every interleaving that keeps each thread's own steps in order.

## Your turn

Sum an array with two threads you create yourself: one per half. Start both, join both, then add. The grading tests run it 50 times on big arrays, because a missing `join` often looks fine once and fails later.

```exercise
title: Two threads, two halves
file: src/main/java/practice/threads/TwoThreads.java
smoke: practice.threads.TwoThreadsSmokeTest
grade: practice.threads.TwoThreadsGradeTest
solution: solutions/TwoThreads.java
```
