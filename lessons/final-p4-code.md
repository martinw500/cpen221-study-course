# Programming questions: Part 4

Three new programming questions for Part 4. The first is in the exact format of the Quiz 4 workspace question (PR4.4): six methods, each a single stream pipeline, no loops. The other two practise the coding side of threads and fork-join, which the quiz asks about in its conceptual questions: a `RecursiveTask`, and a job split across a fixed number of `Thread`s.

How to work each question, as on the quiz:

- Read the javadoc of every method in the stub: each sentence is something the full tests check, including the edge cases (empty input, ties, boundaries).
- Run the **quick tests** (like `Tests.java` on PrairieLearn) as you go, then the **full tests** (like the hidden grading tests).
- On the quiz: a limited number of Save & Grade attempts, so debug with the quick tests and your own small examples first, and grade last.
- Keep every method compiling. A compiler error inside a lambda fails the tests of every method, not just that one.

**Solution ideas** under each question give the plan for every method, if you get stuck.

## Question 1: Orders (streams only)

A shop stores orders. This record is provided and immutable; `total()` is the cost of the whole order:

```java
public record Order(String id, String customer, String item, int quantity, int unitPrice) {
    public int total() { return quantity * unitPrice; }
}
```

**Your task.** Complete the six methods in `Orders.java`. Solve every method with lambdas and streams only: no loops and no local variables. Each method can be a single `return` statement, which you may break across lines. Do not change anything outside the six method bodies. One full test reads `Orders.java` and fails if it finds `for`, `while`, `do` or `forEach` outside comments.

Every example uses this list (the order's total is on the right):

```java
List<Order> orders = List.of(
    new Order("o1", "Mia", "pen", 10, 2),     // 20
    new Order("o2", "Sam", "book", 1, 30),    // 30
    new Order("o3", "Mia", "book", 2, 30),    // 60
    new Order("o4", "Ava", "pen", 5, 2),      // 10
    new Order("o5", "Sam", "mug", 3, 10),     // 30
    new Order("o6", "Ava", "book", 1, 30));   // 30
```

1. `List<String> idsFor(List<Order> orders, String customer)`: the ids of `customer`'s orders, in list order. `idsFor(orders, "Mia")` is `[o1, o3]`.
2. `int revenue(List<Order> orders, String item)`: the sum of `total()` over the orders for `item`; `0` if none. `revenue(orders, "book")` is `120`.
3. `List<String> customersOf(List<Order> orders, String item)`: who ordered `item`, each name once, alphabetical. `customersOf(orders, "book")` is `[Ava, Mia, Sam]`.
4. `Optional<String> largestOrder(List<Order> orders)`: the id of the order with the largest total; a tie goes to the earlier order; empty if there are no orders. Here `Optional[o3]`.
5. `Map<String, Integer> unitsPerItem(List<Order> orders)`: for each item, the sum of the quantities ordered. Here `{pen=15, book=4, mug=3}`.
6. `List<String> topCustomers(List<Order> orders, int n)`: the `n` customers who spent the most in total, biggest first; equal totals in alphabetical order; all of them if there are fewer than `n`. Mia spent 80, Sam 60 and Ava 40, so `topCustomers(orders, 2)` is `[Mia, Sam]`.

The full tests also try empty lists, an item or customer with no orders, an order whose total is largest although its quantity and its price are not, ties in methods 4 and 6, `n` of 0 and `n` larger than the number of customers, and that `orders` is not changed.

```exercise
title: Orders: six one-pipeline methods
file: src/main/java/practice/exam/orders/Orders.java
smoke: practice.exam.orders.OrdersSmokeTest
grade: practice.exam.orders.OrdersGradeTest
solution: solutions/exam/orders/Orders.java
```

<details><summary>Solution ideas</summary>

- **1. `idsFor`**: `filter(o -> o.customer().equals(customer))`, `map(Order::id)`, `collect(Collectors.toList())`.
- **2. `revenue`**: `filter` on the item, then `mapToInt(Order::total).sum()`. `sum()` of an empty `IntStream` is `0`.
- **3. `customersOf`**: `filter` on the item, `map(Order::customer)`, `distinct()`, `sorted()`, collect.
- **4. `largestOrder`**: the `reduce` winner, `reduce((a, b) -> b.total() > a.total() ? b : a)`, then `.map(Order::id)`. `b` is the later order, so with `>` it replaces the winner only when it is strictly bigger, and a tie keeps the earlier one.
- **5. `unitsPerItem`**: `collect(Collectors.groupingBy(Order::item, Collectors.summingInt(Order::quantity)))`. `counting()` would count orders, not units, and gives `Long` values.
- **6. `topCustomers`**: first total per customer with `groupingBy(Order::customer, Collectors.summingInt(Order::total))`. Then `.entrySet().stream()` to work on the (name, total) pairs. For the two sort rules, sort twice: `sorted(Map.Entry.comparingByKey())` puts the names A to Z, then `sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))` puts the biggest totals first, and because `sorted` is stable, equal totals stay A to Z. Then `limit(n)`, `map(Map.Entry::getKey)`, collect. `limit(n)` with `n` bigger than the stream just keeps everything.

</details>

## Question 2: FirstIndexTask (fork-join)

`FirstIndexTask` is a `RecursiveTask<Integer>`: it finds the **first** place where `x` appears in the range `[lo, hi)` of an array, with divide and conquer in the ForkJoin framework. The class header, the fields, `CUTOFF = 1000` and the constructor are provided.

**Your task.** Write two methods in `FirstIndexTask.java`, without changing any signature:

1. `protected Integer compute()`: the smallest index `i` with `lo <= i < hi` and `arr[i] == x`, or `-1` if there is none. Indexes are into the whole array, not counted from `lo`. A range shorter than `CUTOFF` is the base case: search it with a loop. A longer range splits into `[lo, mid)` and `[mid, hi)` with `mid = (lo + hi) / 2`: fork the left task, compute the right task on this worker, then join the left task.
2. `public static int firstIndex(int[] arr, int x)`: the client. Runs one task for the whole array in `ForkJoinPool.commonPool()` and returns its answer.

Example: for `arr = {4, 7, 1, 7, 9}` and `x = 7`, the task for `[0, 5)` answers `1`, the task for `[2, 5)` answers `3`, the task for `[4, 5)` answers `-1`, and `firstIndex(arr, 7)` is `1`.

The full tests check small arrays (base case only), an empty array, ranges that do not start at 0, a range of exactly `CUTOFF` elements, and arrays of a million elements with `x` at the first and last index, at and next to the split points, only in the right half, in both halves, and nowhere. One test reads `FirstIndexTask.java` and checks that it calls `fork()` and `join()`.

```exercise
title: FirstIndexTask: compute and the client
file: src/main/java/practice/exam/FirstIndexTask.java
smoke: practice.exam.FirstIndexTaskSmokeTest
grade: practice.exam.FirstIndexTaskGradeTest
solution: solutions/exam/FirstIndexTask.java
```

<details><summary>Solution ideas</summary>

- **Base case**: `for (int i = lo; i < hi; i++) if (arr[i] == x) return i;` and after the loop `return -1;`. Returning as soon as you find `x` gives the smallest index, because the loop goes left to right. Stop at `i < hi`: `arr[hi]` belongs to the next range.
- **Split**: `left = new FirstIndexTask(arr, lo, mid, x)` and `right = new FirstIndexTask(arr, mid, hi, x)`. Then `left.fork(); int r = right.compute(); int l = left.join();`. Join before compute would run the halves one after the other.
- **Combine** is the twist. Every index in the left half is smaller than every index in the right half, so if the left half found `x`, its answer wins: `return l != -1 ? l : r;`. `Math.min(l, r)` is wrong: `-1` means "not found", and it would beat every real index.
- **Client**: `return ForkJoinPool.commonPool().invoke(new FirstIndexTask(arr, 0, arr.length, x));`. For an empty array the range `[0, 0)` is a base case whose loop runs zero times, so the answer is `-1` with no special code.

</details>

## Question 3: ChunkWork (threads)

`ChunkWork` splits a job on an array across a fixed number of threads, one chunk each, like the classic four-thread array sum. Chunk `i` of `n` chunks is the range `[chunkStart(length, n, i), chunkStart(length, n, i + 1))`; for example, 10 elements in 3 chunks are `[0, 3)`, `[3, 6)` and `[6, 10)`.

**Your task.** Write the three methods in `ChunkWork.java`, without changing any signature.

1. `static int chunkStart(int length, int n, int i)`: `i * length / n`, rounded down, for `0 <= i <= n`. `i * length` can be bigger than the largest `int`, so compute it as a `long` and convert back. `chunkStart(10, 3, 1)` is `3`, and `chunkStart(2_000_000_000, 4, 3)` is `1_500_000_000`.
2. `static int countMatching(int[] arr, IntPredicate test, int nThreads)`: how many elements `v` have `test.test(v)` true. `IntPredicate` is a `Predicate` for `int`s. For `{1, 4, 6, 7, 10}`, `v -> v % 2 == 0` and 2 threads, the answer is `3`.
3. `static long sum(int[] arr, int nThreads)`: the sum of the elements as a `long`; `0` for an empty array. `sum({1, 2, 3, 4, 5}, 2)` is `15`.

Rules for methods 2 and 3. The full tests check the first and third rules on `countMatching` by recording which thread tests each element:

- Create exactly `nThreads` new `Thread`s. Thread `i` works on chunk `i` and nothing else. The calling thread does not work on any chunk. `test.test` is called exactly once per element.
- Each thread stores its result in its own slot of an array, `results[i]`. No shared counter: two threads adding to the same variable can lose updates.
- Start every thread before you join any of them, so that they all run at the same time. Then join them all, and only after that add up the slots on the calling thread. One test makes each thread wait for the others on its first element, so threads run one after the other fail it.
- A lambda may only use local variables that never change, so copy the loop variable first (`int k = i;`) and use `k` inside the lambda.

The full tests also use 8 threads on 4,000,000 elements (a shared counter would lose some), more threads than elements, empty arrays, and sums too big for an `int`.

```exercise
title: ChunkWork: chunkStart, countMatching, sum
file: src/main/java/practice/exam/ChunkWork.java
smoke: practice.exam.ChunkWorkSmokeTest
grade: practice.exam.ChunkWorkGradeTest
solution: solutions/exam/ChunkWork.java
```

<details><summary>Solution ideas</summary>

- **`chunkStart`**: `return (int) ((long) i * length / n);`. The cast on `i` makes the multiplication happen in `long`; the result is at most `length`, so it fits back in an `int`.
- **`countMatching`**, part 1: make `int[] results = new int[nThreads]` and `Thread[] threads = new Thread[nThreads]`. In a loop over `i`: `int k = i;`, compute `lo = chunkStart(arr.length, nThreads, k)` and `hi = chunkStart(arr.length, nThreads, k + 1)`, then `threads[k] = new Thread(() -> { ... })`, where the lambda counts the matches in `[lo, hi)` in its own local `count` and ends with `results[k] = count;`. Call `threads[k].start()` in the same loop.
- **`countMatching`**, part 2: in a **second** loop, `threads[i].join()` and then `total += results[i]`. Joining inside the first loop would make each thread finish before the next starts. Reading `results[i]` before joining thread `i` could read a slot that is not written yet.
- **`sum`**: the same shape with `long[] results` and a `long` total. Each thread's own sum must be a `long` too, or a chunk of large values overflows before it is stored.
- **More threads than elements**: `chunkStart` then gives some empty chunks, `[3, 3)` for example. Their threads run a loop zero times and store `0`, so no special case is needed.

</details>

## Recap

- A streams-only method is one `return` pipeline: choose the terminal operation from the return type, and use `reduce`, `sorted` (stable) and `limit` for winners, rankings and "top n".
- `groupingBy` with `summingInt` adds up per group; `counting()` counts and gives `Long`.
- Fork-join: base case below the cutoff, halves `[lo, mid)` and `[mid, hi)`, then fork, compute, join. The combine step must respect what each half's answer means (`-1` is "not found", not a small index).
- Plain threads: copy the loop variable, start all, join all, then combine one result slot per thread. Never a shared counter.
