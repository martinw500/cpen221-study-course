# Fork-join

Fork-join is how you use many cores to make one computation faster, like summing a huge array. Split the work in half, do both halves at the same time, and combine the results, recursively. This lesson walks through the lecture's version step by step, and the exact mistakes quiz questions test.

**By the end of this lesson you can:**

- tell **parallelism** from **concurrency**
- explain why "4 threads, one quarter each" is a poor design
- write the standard fork-join recursion with a sequential cutoff
- explain why the order of `start`, `run` and `join` matters
- count how many threads a fork-join computation creates

```video
5wgZYyvIVJk | How ForkJoinPool works · Defog Tech · 13 min
```

Two words that are easy to mix up:

- **Parallelism**: use extra cores to solve one problem **faster**.
- **Concurrency**: correctly manage **shared resources** that several threads use at once (the shared-memory lesson).

Fork-join is parallelism. The lecture's first idea for summing an array is 4 threads, each summing a quarter, then `start` all four, `join` all four, and add up their answers. Forgetting `start` (nothing runs in parallel) or forgetting `join` (you read `ans` before the thread wrote it) are the two classic bugs. But even the correct version has problems: it ignores how many cores you actually have, and if one quarter is slow, the other three threads sit idle. The fix is many small pieces made by recursion: **divide and conquer**.


## 1. The one shape

Memorize this. Fork-join questions are almost always variations of it.

```java
class SumThread extends Thread {
    int[] arr; int lo, hi;   // range is [lo, hi): lo included, hi not
    long ans;

    public void run() {
        if (hi - lo < CUTOFF) {                  // base case: small enough
            for (int i = lo; i < hi; i++) ans += arr[i];
        } else {                                 // recursive case: split
            int mid = (lo + hi) / 2;
            SumThread left  = new SumThread(arr, lo, mid);
            SumThread right = new SumThread(arr, mid, hi);
            left.start();                        // left half on a new thread
            right.run();                         // right half on THIS thread
            try {
                left.join();                     // wait for left
            } catch (InterruptedException e) {   // run() cannot declare it, so catch it
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans + right.ans;          // combine
        }
    }
}
```

Why `right.run()` and not `right.start()`? The current thread would otherwise sit idle waiting. Running the right half itself saves creating a thread at every split. The client also calls `run()` on the root, not `start()`.

## 2. Mistakes quizzes test

- `i <= hi` in the base case reads `arr[hi]`, which is outside the range.
- `ans = arr[i]` in the loop keeps only the last element. Combine with `+=`.
- For a search, `ans = (arr[i] == x)` lets a later miss overwrite an earlier hit. Use `if (arr[i] == x) ans = true;`.
- `[mid + 1, hi)` skips index `mid`.
- `mid = hi / 2` is wrong once `lo` is not 0: the left half can be empty and the right half the same range again, forever.
- Reading `left.ans` before `left.join()` is a race.

```quiz
Which base case is right for a sum over `[lo, hi)`?
- [x] `for (int i = lo; i < hi; i++) total += arr[i]; ans = total;`
- [ ] `for (int i = lo; i <= hi; i++) total += arr[i]; ans = total;`
- [ ] `for (int i = lo; i < hi; i++) ans = arr[i];`
> `<=` reads one past the range. `ans = arr[i]` overwrites instead of adding, so it keeps only the last element.
```

```quiz
`CUTOFF = 1000`, and the range is at least that long. Which splits cover every index exactly once and make both halves smaller?
- [x] `mid = (lo + hi) / 2`, then `[lo, mid)` and `[mid, hi)`
- [ ] `mid = (lo + hi) / 2`, then `[lo, mid)` and `[mid + 1, hi)`
- [x] `mid = lo + (hi - lo) / 3`, then `[lo, mid)` and `[mid, hi)`
- [ ] `mid = hi / 2`, then `[lo, mid)` and `[mid, hi)`
> The split does not have to be even, just complete and shrinking. A third works. `mid + 1` skips `mid`. `hi / 2` fails when `lo` is past 0, for example `lo = 20, hi = 30` gives `mid = 15`, which is outside the range.
```

## 3. Searching instead of summing

Same shape, different base case and combine. The trap is overwriting a good answer with a later one.

```quiz
`ans` starts as `true` and means "every element in my range is positive". Which base case is right?
- [x] `for (int i = lo; i < hi; i++) if (arr[i] <= 0) ans = false;`
- [ ] `for (int i = lo; i < hi; i++) ans = (arr[i] > 0);`
- [ ] `for (int i = lo; i <= hi; i++) if (arr[i] <= 0) ans = false;`
> The second one lets the last element decide: [-1, 5] ends with `ans = true` even though -1 is not positive. The third reads `arr[hi]`, which is outside the range. Only change `ans` when you find a counterexample.
```

```quiz
Same task. After joining, how do you combine the two halves? Type the expression for `ans`.
= left.ans && right.ans
= left.ans&&right.ans
= right.ans && left.ans
> Every element is positive only if every element in both halves is. For "does x appear anywhere?" it would be `left.ans || right.ans`.
```

## 4. Does the order of the three lines matter?

```quiz
What happens if `left.join()` is moved above `right.run()`, so the order is `left.start(); left.join(); right.run();`?
- [x] Still the right answer, but the halves run one after the other, so there is no speedup
- [ ] A race: `ans` can be wrong
- [ ] It does not compile
> Joining left before starting the right half makes this thread wait for left to finish, and only then does it do the right half. Nothing runs in parallel. The lecture asks exactly this question. Calling `right.run()` before `left.start()` has the same effect.
```

## 5. Counting start() calls

Draw the tree. Each range that splits calls `start()` once if only the left child is started, or twice if both are. The root is not started, because the client called `run()`.

`CUTOFF = 10`, array length 30:

```text
[0, 30) splits
  [0, 15) splits
    [0, 7) base
    [7, 15) base
  [15, 30) splits
    [15, 22) base
    [22, 30) base
```

```quiz
With that tree, using `left.start(); right.run();`, how many times is `start()` called?
= 3
> Three ranges split, and each split starts one thread.
```

```quiz
Same tree. How many times does the base case run?
= 4
> Count the leaves: [0,7), [7,15), [15,22), [22,30).
```

```quiz
Same tree, but the split now does `left.start(); right.start(); left.join(); right.join();`. How many times is `start()` called?
= 6
> Three splits, two starts each. The root is still never started.
```

```quiz
Length 6000, `CUTOFF = 1000`, split in half, `left.start(); right.run();`. How many times is `start()` called?
= 7
> 6000, then 3000, then 1500, then 750. 750 is below the cutoff, so ranges of 750 are leaves. Splits: 1 + 2 + 4 = 7. Leaves: 8.
```

## Recap

- Parallelism = faster with more cores. Concurrency = safe sharing.
- A fixed number of threads ignores how many cores are free and suffers when one piece is slow. Use many small pieces, made by recursion.
- The shape: below the cutoff, do it sequentially. Otherwise make `left` and `right`, then `left.start(); right.run(); left.join();`, then combine.
- `start` before `run` before `join`. Joining too early, or running `left` instead of starting it, removes all the parallelism.
- The sequential cutoff avoids creating a thread for tiny pieces, where the overhead costs more than it saves.
- Always `join` before reading a helper's result.

## Your turn

Fill in `run()` only. The comment at the top of the file restates the rules. The grading tests check that `run` actually forks and joins, that you handle negatives and the cutoff boundary, and that your answer matches a plain loop on large arrays.

```exercise
title: Fork-join array sum
file: src/main/java/practice/threads/ArraySum.java
smoke: practice.threads.ArraySumSmokeTest
grade: practice.threads.ArraySumGradeTest
solution: solutions/ArraySum.java
```
