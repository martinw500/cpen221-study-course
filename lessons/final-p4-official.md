# Official questions: Part 4

Part 4 of the final repeats Quiz 4: lambdas and streams, threads, and fork-join. Quiz 4 mixes conceptual questions (what does this pipeline return, which code fills the MISSING part, which main printed this) with one workspace programming question, where every method must be a stream pipeline. The practice set for it (PR4) and the Lab 8 questions are all on this page, in their original wording, each labelled with its source.

How the programming questions work here:

- Each editor opens one file of the question. **Quick tests** are like the `Tests.java` smoke tests in the PrairieLearn workspace: the examples from the question. **Full tests** are like the hidden grading tests: empty lists, ties, boundaries, and a check that reads your file for loops.
- On the quiz you have a limited number of Save & Grade attempts, so debug with the quick tests and your own small examples first, and grade last.
- A compiler error inside a lambda makes the tests of every method fail, not only the method with the error. If you are stuck on a method, leave it returning a dummy value that compiles and move on.

Under each programming question, **Solution ideas** gives the pipeline for every method in a sentence or two. Try the question first.

## PR4.1: what does it return?

*From PR4.1.* A team app stores players:

```java
/** An immutable player. */
public class Player {
    private final String name;
    private final String team;
    private final int goals;   // >= 0
    public Player(String name, String team, int goals) { ... }
    public String getName() { return name; }
    public String getTeam() { return team; }
    public int getGoals() { return goals; }
}
```

Every snippet below runs on this list:

```java
List<Player> players = List.of(
    new Player("Ana", "Reds", 3),
    new Player("Ben", "Blues", 5),
    new Player("Caz", "Reds", 5),
    new Player("Dev", "Greens", 0),
    new Player("Eli", "Blues", 2),
    new Player("Fay", "Reds", 4));
```

Type what each pipeline returns. For a list, type its elements in order, separated by commas, for example `Ana,Ben`. For an Optional, type the value inside it. Type `empty` for an empty list or an empty Optional.

```quiz
*From PR4.1, Part 1, question 1.* What does this return?

~~~java
players.stream()
   .filter(p -> p.getTeam().equals("Reds"))
   .map(Player::getName)
   .limit(2)
   .collect(Collectors.toList())
~~~

= Ana,Caz
= [Ana,Caz]
hint: Run the stages in order. After `filter`, which players are left?
hint: The Reds are Ana, Caz and Fay. `map` turns them into names, then `limit(2)` keeps the first two.
> `filter` keeps Ana, Caz and Fay. `map` turns them into their names. `limit(2)` keeps the first two names in order: Ana and Caz.
```

```quiz
*From PR4.1, Part 1, question 2.* What does this return?

~~~java
players.stream()
   .limit(2)
   .filter(p -> p.getTeam().equals("Reds"))
   .map(Player::getName)
   .collect(Collectors.toList())
~~~

= Ana
= [Ana]
hint: `limit(2)` comes first this time. Which players are left after it?
hint: After `limit(2)` only Ana and Ben remain. Which of them are on the Reds?
> `limit(2)` keeps Ana and Ben before anything else happens. Only Ana is on the Reds, so the result is `Ana`. Compare question 1: the same stages in a different order give a different answer.
```

```quiz
*From PR4.1, Part 1, question 3.* What does this return?

~~~java
players.stream()
   .map(Player::getGoals)
   .filter(g -> g > 2)
   .reduce(0, (a, b) -> a + b)
~~~

= 17
hint: After `map` the stream holds the goals: 3, 5, 5, 0, 2, 4. Which are greater than 2?
hint: The goals above 2 are 3, 5, 5 and 4. `reduce` adds them, starting at 0.
> `map` gives 3, 5, 5, 0, 2, 4. `filter` keeps 3, 5, 5 and 4. `reduce(0, ...)` adds them: 3 + 5 + 5 + 4 = 17. With an identity, the result is a plain number.
```

```quiz
*From PR4.1, Part 1, question 4.* What does this return?

~~~java
players.stream()
   .filter(p -> p.getGoals() >= 4)
   .map(Player::getTeam)
   .distinct()
   .collect(Collectors.toList())
~~~

= Blues,Reds
= [Blues,Reds]
hint: Which players have 4 or more goals? Write down their teams, in order.
hint: Ben (Blues), Caz (Reds) and Fay (Reds) have 4 or more goals. `distinct` removes the repeat.
> The players with at least 4 goals are Ben, Caz and Fay. Their teams are Blues, Reds, Reds. `distinct` keeps the first copy of each: `Blues,Reds`.
```

```quiz
*From PR4.1, Part 1, question 5.* What does this return? (Type the value inside the Optional.)

~~~java
players.stream()
   .filter(p -> !p.getTeam().equals("Greens"))
   .reduce((a, b) -> b.getGoals() >= a.getGoals() ? b : a)
   .map(Player::getName)
~~~

= Caz
= Optional[Caz]
hint: `filter` drops Dev. Then `a` is the best so far and `b` is the next player. Is the winner the earlier or the later one when goals are equal?
hint: With `>=`, a tie goes to `b`, the later player. Ben and Caz both have 5 goals.
> `filter` leaves Ana (3), Ben (5), Caz (5), Eli (2), Fay (4). The best so far goes Ana, Ben, then Caz (5 >= 5, a tie goes to the later player), and nobody beats 5 after that. `map` turns the winning `Optional<Player>` into an `Optional` of its name, so the answer is `Caz`. With `>` it would have been Ben.
```

```quiz
*From PR4.1, Part 1, question 6.* What does this return?

~~~java
players.stream()
   .filter(p -> p.getTeam().equals("Golds"))
   .map(Player::getGoals)
   .reduce((a, b) -> a > b ? a : b)
~~~

= empty
= Optional.empty
hint: Is there a player on a team called "Golds"?
hint: No one is, so `filter` leaves an empty stream. What does `reduce` with no identity return for an empty stream?
> No player is on the Golds, so the stream is empty. `reduce` without an identity returns an `Optional`, and for an empty stream that is `Optional.empty`. It is not `0` and it does not throw.
```

## PR4.1: does it compile?

*From PR4.1.* For each statement, choose whether it compiles. They use the same `Player` list.

```quiz
*From PR4.1, Part 2, question 1.* Does this compile?

~~~java
List<String> r = players.stream()
                      .map(Player::getName)
                      .filter(p -> p.getGoals() > 2)
                      .collect(Collectors.toList());
~~~

- [ ] Yes :: After `map(Player::getName)` the stream holds strings, so `p` in the `filter` is a `String`. A `String` has no `getGoals()`.
- [x] No

> After `map(Player::getName)` the stream is a `Stream<String>`, so the lambda's `p` is a `String`, and `String` has no `getGoals()`. Filter the players first, then map to names, and it compiles.
```

```quiz
*From PR4.1, Part 2, question 2.* Does this compile?

~~~java
Optional<Player> r = players.stream()
                         .reduce((a, b) -> a.getGoals() > b.getGoals() ? a : b);
~~~

- [x] Yes
- [ ] No :: `reduce` with one lambda returns an `Optional` of the element type, and the lambda returns a `Player` (`a` or `b`). `Optional<Player>` is exactly the right type.

> The lambda picks one of two `Player`s, so the stream stays a stream of players. With no identity, `reduce` returns an `Optional<Player>`, which is the type of `r`.
```

```quiz
*From PR4.1, Part 2, question 3.* Does this compile?

~~~java
int r = players.stream()
                .map(Player::getGoals)
                .reduce((a, b) -> a + b);
~~~

- [ ] Yes :: `reduce` with one lambda returns an `Optional<Integer>`, not an `int`.
- [x] No

> `reduce((a, b) -> a + b)` has no identity, so it returns `Optional<Integer>` (an empty stream has no sum). You cannot assign that to an `int`. `reduce(0, (a, b) -> a + b)` or `mapToInt(...).sum()` would compile.
```

```quiz
*From PR4.1, Part 2, question 4.* Does this compile?

~~~java
List<Integer> r = players.stream()
                       .map(Player::getGoals)
                       .collect(Collectors.toList());
~~~

- [x] Yes
- [ ] No :: `getGoals()` returns an `int`, but `map` boxes it into an `Integer` automatically, so the stream is a `Stream<Integer>`.

> `map` makes a `Stream<Integer>` (the `int` goals are boxed), and `collect(Collectors.toList())` ends it with a `List<Integer>`. That is exactly the type of `r`.
```

## PR4.2: does x appear in the array?

From PR4.2 (the Quiz 4 practice set), in its original wording:

The class below checks whether a number x appears in an array, with divide and conquer. Two parts are missing, marked MISSING. Exception handling for join() is omitted.

```java
class ContainsThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo; int hi; int x;  // arguments
    boolean ans = false;               // result: whether x appears in arr[lo..hi)

    ContainsThread(int[] a, int l, int h, int t) { arr = a; lo = l; hi = h; x = t; }

    public void run() {
        if (hi - lo < CUTOFF) {
            // MISSING (A): the base case
        } else {
            // MISSING (B): create left and right
            left.start();
            right.run();
            left.join();
            ans = left.ans || right.ans;
        }
    }
}
// a client calls: ContainsThread t = new ContainsThread(arr, 0, arr.length, x); t.run(); return t.ans;
```

```quiz
From PR4.2, Part A. Which code is correct for MISSING (A)?

- [x] `for (int i = lo; i < hi; i++)    if (arr[i] == x) ans = true;`
- [ ] `for (int i = lo; i <= hi; i++)    if (arr[i] == x) ans = true;` :: `i <= hi` reads `arr[hi]`, which is not in the range `[lo, hi)`. For the last range it is past the end of the array, and in the middle it looks at the next range's first element.
- [ ] `for (int i = lo; i < hi; i++)    ans = (arr[i] == x);` :: This sets `ans` on every pass, so only the last element counts. If `x` is at `arr[lo]` but not at `arr[hi - 1]`, the answer ends up `false`.
- [ ] `for (int i = lo; i <= hi; i++)    ans = (arr[i] == x);` :: Both mistakes at once: it reads one past the range, and a later miss overwrites an earlier hit.

> The loop must stop before `hi`, and a search must only change `ans` when it finds `x`. `ans` starts as `false`, so once a hit sets it to `true`, nothing later should turn it back.
```

```quiz
From PR4.2, Part B. Select every version of MISSING (B) that makes the class correct.

- [x] `int mid = (lo + hi) / 2;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid, hi, x);`
- [ ] `int mid = (lo + hi) / 2;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid + 1, hi, x);` :: The right half starts at `mid + 1`, so index `mid` is in neither half. If `x` is only at `arr[mid]`, the answer is `false`.
- [x] `int mid = lo + (hi - lo) / 3;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid, hi, x);`
- [ ] `int mid = hi / 2;` `ContainsThread left = new ContainsThread(arr, lo, mid, x);` `ContainsThread right = new ContainsThread(arr, mid, hi, x);` :: `hi / 2` ignores `lo`. For a range like `[3000, 6000)` it gives 3000, so the left half is empty and the right half is the same range again. It never shrinks, so it keeps making threads forever.

> A split is correct when the halves are `[lo, mid)` and `[mid, hi)` with `mid` strictly inside the range. The split need not be even: a third and two thirds is fine, because a range that splits has at least 1000 elements, so both parts are non-empty. `mid + 1` skips an index, and `hi / 2` is only inside the range when `lo` is 0.
```

Part C: Assume both missing parts are filled in correctly, with the split at `mid = (lo + hi) / 2`. A client calls `run()` on an array of 6000 elements.

```quiz
From PR4.2, Part C. How many times is `start()` called in total?

= 7
hint: Halve 6000 until the length is below 1000. Which lengths split?
hint: 6000, 3000 and 1500 split; 750 is a base case. Each split calls `start()` once. The root is run by the client.

> Lengths 6000 (1 range), 3000 (2) and 1500 (4) split, so there are 1 + 2 + 4 = 7 splits. Each split starts only `left`, and the root is never started: 7.
```

```quiz
From PR4.2, Part C. How many times does the base case run?

= 8
hint: Count the leaves: the ranges of length 750.

> Each of the 4 ranges of length 1500 splits into two ranges of 750, and 750 is below the cutoff. That gives 8 leaves. As always, leaves = splits + 1.
```

Now the combine step is changed to `left.start(); right.start(); left.join(); right.join(); ans = left.ans || right.ans;` and the client calls `run()` on 6000 elements again.

```quiz
From PR4.2, Part C. How many times is `start()` called in total now?

= 14
hint: The tree is the same as before. Only the starts per split changed.

> The same 7 ranges split, and each now starts both children: 7 × 2 = 14. The root is still run, not started. Of those 14 threads, the 6 whose ranges split (the two of length 3000 and the four of length 1500) only start two more threads and wait. Only the 8 leaves do any searching. That waste is why the course uses `right.run()`.
```

Now write the whole class. The checks call `run()` on a root as the client does, and look for `x` in many places in a large array.

The question above left out the try/catch around `join()` to keep the code short. Real Java needs it to compile, so the starter below already has it.

```code
mode: class
title: ContainsThread
hint: Your answers to Part A and Part B above are the two missing parts.
hint: MISSING (A): loop with `i < hi` and set `ans = true` only on a hit.
hint: MISSING (B): `int mid = (lo + hi) / 2;` then `ContainsThread left = new ContainsThread(arr, lo, mid, x);` and the same for `right` on `[mid, hi)`.
Fill in both MISSING parts of the `ContainsThread` above. The two lines that make `left` and `right` in the starter are placeholders (both cover an empty range); replace them. If the check crashes with a `StackOverflowError` or runs out of time, your split does not shrink every range.

~~~starter
class ContainsThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo; int hi; int x;
    boolean ans = false;

    ContainsThread(int[] a, int l, int h, int t) { arr = a; lo = l; hi = h; x = t; }

    public void run() {
        if (hi - lo < CUTOFF) {
            // MISSING (A): the base case
        } else {
            // MISSING (B): create left and right
            ContainsThread left = new ContainsThread(arr, lo, lo, x);
            ContainsThread right = new ContainsThread(arr, lo, lo, x);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans || right.ans;
        }
    }
}
~~~
~~~check
int[] data = new int[6000];
for (int i = 0; i < data.length; i++) data[i] = 2 * i;
java.util.function.IntFunction<Boolean> has = x -> { ContainsThread t = new ContainsThread(data, 0, data.length, x); t.run(); return t.ans; };
Check.check("contains 0 (the first element)", true, () -> has.apply(0));
Check.check("contains 11998 (the last element)", true, () -> has.apply(11998));
Check.check("contains 6000 (index 3000, a split point)", true, () -> has.apply(6000));
Check.check("contains 4498 (index 2249, just before a split point)", true, () -> has.apply(4498));
Check.check("contains 7 (odd, so nowhere)", false, () -> has.apply(7));
Check.check("contains 12000 (just past the end)", false, () -> has.apply(12000));
~~~
~~~solution
class ContainsThread extends Thread {
    static final int CUTOFF = 1000;
    int[] arr; int lo; int hi; int x;
    boolean ans = false;

    ContainsThread(int[] a, int l, int h, int t) { arr = a; lo = l; hi = h; x = t; }

    public void run() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] == x) ans = true;
            }
        } else {
            int mid = (lo + hi) / 2;
            ContainsThread left = new ContainsThread(arr, lo, mid, x);
            ContainsThread right = new ContainsThread(arr, mid, hi, x);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            ans = left.ans || right.ans;
        }
    }
}
~~~
```

## PR4.3: which main printed this?

From PR4.3 (the Quiz 4 practice set), in its original wording:

Each main method below starts with these two lines:

~~~java
Thread ab = new Thread(() -> { System.out.print("A"); System.out.print("B"); });
Thread c  = new Thread(() -> System.out.print("C"));
~~~

Each call to `System.out.print` prints its argument at once, without being interrupted. Apart from that, a thread can be paused at any point and resumed later, so the threads' steps can interleave in any order. A thread that has been started may not run until much later. Exception handling for `join()` is omitted.

(In other words: each `print` is one step that cannot be split, and steps of different threads can mix in any order.)

Which main printed this?

~~~java
// main 1
ab.start();
c.start();
ab.join();
System.out.print("x");
c.join();

// main 2
ab.start();
ab.join();
c.start();
System.out.print("x");
c.join();

// main 3
c.start();
ab.run();
System.out.print("x");
c.join();

// main 4
ab.start();
c.run();
System.out.print("x");
ab.join();
~~~

```quiz
From PR4.3. Output 1: `ABxC`. Select every main method that could print exactly that output.

- [x] main 1 :: `x` waits for `ab.join()`, so `A`, `B` come before `x`. `C` is from a thread joined after `x`, so it can come last.
- [x] main 2 :: `ab` finishes before `c` starts. Then `C` and `x` can come in either order, so `xC` after `AB` is fine.
- [x] main 3 :: Main prints `AB` itself with `ab.run()`, then `x`. `C` is another thread joined only at the end, so it can come last.
- [ ] main 4 :: `c.run()` makes main print `C` straight away, before `x`. So `C` is always before `x`, and `ABxC` has it after.

> `ABxC` needs `AB` and `x` in that order, and `C` last. Mains 1, 2 and 3 all allow that. In main 4, `C` is printed by main with `c.run()` before main reaches `x`, so `C` can never come after `x`.
```

```quiz
From PR4.3. Output 2: `CxAB`. Select every main method that could print exactly that output.

- [ ] main 1 :: `x` comes after `ab.join()`, so `AB` is finished before `x`.
- [ ] main 2 :: `ab.join()` comes before `x` and before `c.start()`. `AB` is printed first.
- [ ] main 3 :: `ab.run()` makes main print `AB` before it prints `x`.
- [x] main 4 :: `c.run()` prints `C` on main, then main prints `x`. The started thread `ab` can run later, after both, and print `AB`.

> `CxAB` has `AB` last, after `x`. In mains 1 to 3, main waits for `ab` or runs it itself before printing `x`. Only main 4 lets `ab` be late, because it joins `ab` after `x`.
```

```quiz
From PR4.3. Output 3: `ACBx`. Select every main method that could print exactly that output.

- [x] main 1 :: Both threads are started and main joins `ab` before `x`. `C` can land between `A` and `B`.
- [ ] main 2 :: `ab` is finished (joined) before `c` is even started, so `C` cannot come between `A` and `B`.
- [x] main 3 :: `c` is started first. Main then runs `ab`, and `C` can be printed by the other thread between `A` and `B`.
- [x] main 4 :: `ab` runs on its own thread. Main prints `C` with `c.run()`, then the thread prints `B`, then main prints `x`.

> For `ACBx`, `C` must land between `A` and `B`, and `x` must be last. That needs `AB` to be running while another thread (or main) prints `C`, and `AB` must be done before `x`. Main 2 finishes `ab` first. Mains 1 and 3 and 4 all let `C` slip in.
```

## PR4.4: Flights

From PR4.4 (the Quiz 4 practice set). The rules and the task, in their original wording:

> **Rules for this question**
>
> Do not use loops or local variables: solve every method with lambdas and streams only (see "Your task"). This practice question does not check the rule. In the quiz, an automatic checker flags possible violations after the quiz, and we check every flagged method by hand; a method that breaks the rule scores 0, even if it passes the tests.
>
> The editor does not check your code as you type. Save & Grade compiles your code, runs the grading tests, and shows the compiler messages and which tests passed. Tests are named by method: a failing test named Method 3 (1 of 3) means method 3 needs work.
>
> In the quiz, you will have a limited number of Save & Grade attempts.
>
> Fix every compiler error before you finish. A compiler error inside a lambda makes the tests of every method fail, not only the method with the error.
>
> The Java API documentation is available.
>
> **Flights**
>
> A travel app stores flights. This class is provided; it is immutable.
>
> ```java
> /** An immutable flight. */
> public class Flight {
>     private final String code;
>     private final String from;   // the city the flight leaves from
>     private final String to;     // the city the flight flies to
>     private final int minutes;   // how long the flight takes; > 0
>     private final int price;     // in dollars; > 0
>
>     public Flight(String code, String from, String to, int minutes, int price) { ... }
>
>     public String getCode() { return code; }
>     public String getFrom() { return from; }
>     public String getTo() { return to; }
>     public int getMinutes() { return minutes; }
>     public int getPrice() { return price; }
> }
> ```
>
> **Your task**
>
> Complete the six TODO lines in Flights.java below, one per method, so that each method meets its specification. Do not change anything outside the six method bodies.
>
> Solve every method with lambdas and streams only: no loops and no local variables. Each method can be written as a single return statement, which you may break across lines.

The saved copy of PR4.4 has the rules, the `Flight` class and the task above, but not `Flights.java`, so the six official method specifications are missing. **The six methods below are new ones written for this page**, not the official ones: one for each pipeline shape the quiz uses, in the same style. Every example uses this list:

```java
List<Flight> flights = List.of(
    new Flight("AC101", "Vancouver", "Toronto", 290, 420),
    new Flight("WS202", "Vancouver", "Calgary", 85, 160),
    new Flight("AC303", "Vancouver", "Toronto", 285, 420),
    new Flight("WS404", "Calgary", "Toronto", 220, 300),
    new Flight("AC505", "Toronto", "Montreal", 75, 160),
    new Flight("PD606", "Vancouver", "Toronto", 300, 390));
```

1. `List<String> codesFrom(List<Flight> flights, String city)`: the codes of the flights that leave from `city`, in list order. `codesFrom(flights, "Vancouver")` is `[AC101, WS202, AC303, PD606]`.
2. `int minutesTo(List<Flight> flights, String city)`: the total minutes of the flights that fly to `city`; `0` if none. `minutesTo(flights, "Toronto")` is `1095`.
3. `List<String> destinationsUnder(List<Flight> flights, int maxPrice)`: the cities that some flight costing **at most** `maxPrice` flies to, each once, alphabetical. `destinationsUnder(flights, 300)` is `[Calgary, Montreal, Toronto]`.
4. `Optional<String> cheapest(List<Flight> flights, String from, String to)`: the code of the cheapest flight from `from` to `to`; on a tie, the earlier flight in the list; empty if there is none. `cheapest(flights, "Vancouver", "Toronto")` is `Optional[PD606]`.
5. `Map<String, Long> departuresPerCity(List<Flight> flights)`: for each city that a flight leaves from, how many flights leave from it. Here `{Vancouver=4, Calgary=1, Toronto=1}`.
6. `List<String> byDuration(List<Flight> flights)`: all the codes, shortest flight first; same length, cheaper first; same length and price, list order. Here `[AC505, WS202, WS404, AC303, AC101, PD606]`.

Unlike the practice question, the full tests here **do** check the loop rule: one test reads `Flights.java` and fails if it finds `for`, `while`, `do` or `forEach` outside comments. Local variables are not checked automatically (on the quiz they are checked by hand), so keep each method to one `return`. The other full tests try empty lists, a city with no flights, the price boundary in method 3, ties in methods 4 and 6, and that `flights` is not changed.

```exercise
title: PR4.4 Flights: six one-pipeline methods
file: src/main/java/practice/exam/flights/Flights.java
smoke: practice.exam.flights.FlightsSmokeTest
grade: practice.exam.flights.FlightsGradeTest
solution: solutions/exam/flights/Flights.java
```

<details><summary>Solution ideas</summary>

- **The pattern.** Every method is `return flights.stream()` then a few stages then one terminal operation. Pick the terminal operation from the return type first: a `List` ends with `collect(Collectors.toList())`, an `int` total with `mapToInt(...).sum()`, an `Optional` with `reduce` or `findFirst`, a `Map` with `collect(Collectors.groupingBy(...))`.
- **1. `codesFrom`**: `filter(f -> f.getFrom().equals(city))`, then `map(Flight::getCode)`, then collect. Filter first: after the `map` you only have strings, which have no `getFrom()`. Compare strings with `equals`, never `==`.
- **2. `minutesTo`**: `filter` on `getTo()`, then `mapToInt(Flight::getMinutes).sum()`. A plain `Stream<Integer>` has no `sum()`; `mapToInt` gives an `IntStream`, whose `sum()` is `0` for an empty stream, which is what the spec asks for.
- **3. `destinationsUnder`**: `filter(f -> f.getPrice() <= maxPrice)` ("at most" includes `maxPrice`), `map(Flight::getTo)`, `distinct()`, `sorted()`, collect. Strings sort alphabetically on their own.
- **4. `cheapest`**: filter on both cities, then the `reduce` winner: `reduce((a, b) -> b.getPrice() < a.getPrice() ? b : a)` keeps the earlier flight on a tie, because `b` (the later one) wins only when it is strictly cheaper. With `<=` the later flight would win a tie. Then `.map(Flight::getCode)` turns the `Optional<Flight>` into an `Optional<String>`; an empty stream stays empty all the way through.
- **5. `departuresPerCity`**: `collect(Collectors.groupingBy(Flight::getFrom, Collectors.counting()))`. `counting()` counts into a `Long`, which is why the map's values are `Long`. A city appears as a key only if some flight leaves from it.
- **6. `byDuration`**: `sorted(Comparator.comparingInt(Flight::getMinutes).thenComparingInt(Flight::getPrice))`, then map to codes. `thenComparing...` breaks ties only; `sorted` keeps list order for flights that are still equal (the sort is stable), so you need nothing for the last rule.

</details>

## Lab 8: Using Lambdas (LB8.1)

From Lab 8 (LB8.1). The lab handout explains streams, `Optional` and lambdas with TikTok data. Its programming question, in its original wording:

> You should read the lab writeup first. Then consider the implementation of the TikTok analysis use-case, as follows.
>
> [The `TikTokVideo` class: a video id, an uploader, likes, shares, comments, views and an upload time, with a getter for each.]
>
> Your goal now is to implement the methods in TikTokHelper.java to ensure that the following tests all pass. You will implement methods that return functions, and writing your code using lambdas will make your work concise.

The tests are the lab's `LambdaTester`. They call three methods: `filterVideosByLikes(100)`, `filterVideosByUser("user1")` and `filterVideosByEngagement(100)`. Each returns a `Predicate<TikTokVideo>`: a function from a video to `true` or `false`, which the tester passes to `filter`. One test joins two of them with `and`. Four videos are used:

| video | uploader | likes | shares | comments | views | engagement |
| --- | --- | --- | --- | --- | --- | --- |
| vid1 | user1 | 150 | 50 | 30 | 5000 | 230 |
| vid2 | user2 | 90 | 20 | 10 | 3000 | 120 |
| vid3 | user1 | 200 | 70 | 50 | 10000 | 320 |
| vid4 | user3 | 50 | 5 | 3 | 1000 | 58 |

**Engagement** is likes + shares + comments, as in the handout; views do not count.

The lab's tests never use a video that is exactly at the threshold, so they do not say whether, for example, exactly 100 likes passes `filterVideosByLikes(100)`. **This page chose "at least" (`>=`)**, and its full tests check that boundary.

The lab itself is methods 1 to 3 of `TikTokHelper.java`. **Methods 4 to 6 are added for this page**: they turn three of the handout's own examples into methods, so you also practise the analysis the conceptual questions below ask about:

4. `List<TikTokVideo> rankByEngagement(List<TikTokVideo> videos)`: highest engagement first; equal engagement keeps list order. Here `[vid3, vid1, vid2, vid4]`.
5. `int totalEngagement(List<TikTokVideo> videos)`: the sum of all the engagements; `0` if empty. Here `728`.
6. `Optional<String> mostActiveUploader(List<TikTokVideo> videos)`: the uploader with the most videos; a tie goes to the name that comes first in `String` order (`compareTo`, so `"user10"` comes before `"user9"`); empty if there are no videos. Here `Optional[user1]`.

`TikTokVideo.java` is provided and must not change. The quick tests are the lab's four `LambdaTester` tests plus one example each for methods 4 to 6. The full tests also check the `>=` boundaries, that views never count, that ranking uses the sum (not likes, not views), ties, empty lists, and the no-loops rule.

```exercise
title: LB8.1 TikTokHelper: predicates and three analyses
file: src/main/java/practice/exam/tiktok/TikTokHelper.java
smoke: practice.exam.tiktok.TikTokSmokeTest
grade: practice.exam.tiktok.TikTokGradeTest
solution: solutions/exam/tiktok/TikTokHelper.java
```

<details><summary>Solution ideas</summary>

- **1 to 3: return a lambda.** The method does not filter anything itself. It builds the test and hands it back: `return video -> video.getLikes() >= minLikes;`. The lambda can use the parameter `minLikes` because `minLikes` never changes. The same shape gives `video -> video.getUploader().equals(user)` and `video -> video.getLikes() + video.getShares() + video.getComments() >= minEngagement`. `and` is a method every `Predicate` already has, so the composition test needs nothing extra.
- **4. `rankByEngagement`**: the handout's own code: `sorted(Comparator.comparingInt((TikTokVideo v) -> v.getLikes() + v.getShares() + v.getComments()).reversed())`, then collect. Write the type `(TikTokVideo v)` in the lambda: with `.reversed()` after it, Java cannot work out `v`'s type on its own (that is option C's compile error in LB8.2 below). `reversed()` puts the highest first, and a stable sort keeps ties in list order.
- **5. `totalEngagement`**: `mapToInt(v -> v.getLikes() + v.getShares() + v.getComments()).sum()`. The handout's `map(...).reduce(0, Integer::sum)` works too.
- **6. `mostActiveUploader`**: count with `collect(Collectors.groupingBy(TikTokVideo::getUploader, Collectors.counting()))`, then go through the map's entries: `.entrySet().stream()`. For the tie rule, first `sorted(Map.Entry.comparingByKey())` so the names are in alphabetical order, then keep the winner with `reduce((a, b) -> b.getValue() > a.getValue() ? b : a)`: a later name wins only with strictly more videos. Finish with `.map(Map.Entry::getKey)`. The handout's `max(Map.Entry.comparingByValue())` finds a most active uploader too, but says nothing about which one wins a tie.

</details>

## Lab 8: Understanding Streams (LB8.2, LB8.3)

From Lab 8 (LB8.2, LB8.3), the lab's conceptual questions. Each gives several pipelines on the TikTok videos above and asks which ones do the job; more than one may be right. A video has these getters: `getVideoId()`, `getUploader()`, `getLikes()`, `getShares()`, `getComments()`, `getViews()` and `getUploadTime()`.

In the lab's own code, ranking puts the **highest** engagement first. Engagement is likes + shares + comments:

```java
List<TikTokVideo> rankedByEngagement = videos.stream()
    .sorted(Comparator
        .comparingInt((TikTokVideo video) -> video.getLikes() + video.getShares() + video.getComments()).reversed())
    .collect(Collectors.toList());
```

```quiz
*From Lab 8 (LB8.2).* You want to implement an operation that ranks videos by engagement. What follows are options for achieving this operation. You should select all the options that are suitable for this operation. You should consult Java documentation as appropriate so that you can understand operations that you may be unfamiliar with.

A.

~~~java
List<TikTokVideo> rankedByEngagement = videos.stream()
  .sorted(Comparator
      .comparingInt((TikTokVideo video) -> video.getLikes() + video.getShares() + video.getComments()))
  .collect(Collectors.toList());
~~~

B.

~~~java
List<TikTokVideo> rankedByEngagement = videos.stream()
  .sorted(Comparator
      .comparingInt(TikTokVideo::getViews)
      .reversed())
  .collect(Collectors.toList());
~~~

C.

~~~java
List<TikTokVideo> rankedByEngagement = videos.stream()
  .reduce(new ArrayList<TikTokVideo>(), (list, video) -> {
      list.add(video);
      list.sort(Comparator.comparingInt(v -> v.getLikes() + v.getShares() + v.getComments()).reversed());
      return list;
  }, (list1, list2) -> {
      list1.addAll(list2);
      list1.sort(Comparator.comparingInt(v -> v.getLikes() + v.getShares() + v.getComments()).reversed());
      return list1;
  });
~~~

D.

~~~java
List<TikTokVideo> rankedByEngagement = videos.stream()
  .sorted(Comparator
      .comparingInt((TikTokVideo video) -> video.getLikes() + video.getShares() + video.getComments())
      .thenComparing(TikTokVideo::getViews)
      .reversed())
  .collect(Collectors.toList());
~~~

E.

~~~java
List<TikTokVideo> rankedByEngagement = videos.stream()
  .sorted(Comparator
      .comparingInt(TikTokVideo::getLikes)
      .thenComparing(TikTokVideo::getShares)
      .thenComparing(TikTokVideo::getComments)
      .reversed())
  .collect(Collectors.toList());
~~~

Select all possible options that apply.

- [ ] A :: It sorts by the engagement sum, but with no `reversed()`, so the **lowest** engagement comes first. A ranking puts the top video first, as the lab's own code does.
- [ ] B :: This sorts by views, not engagement. Engagement is likes + shares + comments.
- [ ] C :: As printed, it does not compile. When `.reversed()` follows `comparingInt(v -> ...)`, Java cannot tell that `v` is a `TikTokVideo`, so it treats `v` as an `Object`, and `Object` has no `getLikes()`. Even with `(TikTokVideo v)` written in, it misuses `reduce`: every step adds to one shared list instead of combining two values, which gives wrong results on a parallel stream.
- [x] D
- [ ] E :: It sorts by likes first, and uses shares and comments only to break ties. That is not engagement: a video with 5 likes and 100 shares would rank below one with 6 likes and no shares, although its likes + shares + comments is far larger.

> Engagement is the **sum** likes + shares + comments, and a ranking puts the highest first. D does both: it compares by the sum, breaks ties by views, and `reversed()` flips the whole order so the top video comes first. A uses the sum but has no `reversed()`, so it lists the least engaging video first. B and E compare other things.
>
> **About C.** The lab's answer key marks **C and D** as right. We compiled C exactly as printed, and it fails with "cannot find symbol: method getLikes(), location: variable v of type Object": with no declared type for `v`, a lambda followed by `.reversed()` cannot see that `v` is a `TikTokVideo`. Writing `(TikTokVideo v) -> ...`, as D does, fixes that, and then C does produce the right order, which is likely what the key meant. If a question like this appears on the exam, check each option for compile errors first.
```

```quiz
*From Lab 8 (LB8.3).* You want to select the most active uploaders. What follows are options for achieving this operation. You should select all the options that are suitable for this operation. You should consult Java documentation as appropriate so that you can understand operations that you may be unfamiliar with.

A.

~~~java
Optional<Map.Entry<String, Integer>> mostActiveUploader = videos.stream()
.collect(Collectors.groupingBy(TikTokVideo::getUploader,
    Collectors.summingInt(TikTokVideo::getLikes)))
.entrySet().stream()
.max(Map.Entry.comparingByValue());
~~~

B.

~~~java
Optional<Map.Entry<String, Long>> mostActiveUploader = videos.stream()
  .collect(Collectors.groupingBy(TikTokVideo::getUploader,
      Collectors.counting()))
  .entrySet().stream()
  .reduce((entry1, entry2) -> entry1.getValue() < entry2.getValue() ? entry1 : entry2);
~~~

C.

~~~java
Optional<Map.Entry<String, Long>> mostActiveUploader = videos.stream()
  .collect(Collectors.groupingBy(TikTokVideo::getUploader,
  Collectors.counting()))
  .entrySet().stream()
  .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
  .findFirst();
~~~

D.

~~~java
Optional<Map.Entry<String, Long>> mostActiveUploader = videos.stream()
  .collect(Collectors.groupingBy(TikTokVideo::getUploader,
      Collectors.counting()))
  .entrySet().stream()
  .reduce((entry1, entry2) -> entry1.getValue() > entry2.getValue() ? entry1 : entry2);
~~~

E.

~~~java
Optional<Map.Entry<String, Long>> mostActiveUploader = videos.stream()
  .collect(Collectors.groupingBy(TikTokVideo::getUploader,
  Collectors.counting()))
  .entrySet().stream()
  .collect(Collectors.maxBy(Map.Entry.comparingByValue()));
~~~

Select all possible options that apply.

- [ ] A :: It groups by uploader but adds up **likes**, so it finds the uploader with the most likes. "Most active" means the most videos, which is `counting()`.
- [ ] B :: It counts correctly, but the lambda keeps the entry with the **smaller** count (`<`), so it finds the *least* active uploader.
- [x] C
- [x] D
- [x] E

> Count the videos per uploader with `groupingBy(..., counting())`, then pick the entry with the biggest count. C sorts the entries from biggest to smallest value (`reverseOrder()`) and takes the first. D is the `reduce` winner pattern: keep the entry with the larger count. E uses `Collectors.maxBy`, the collector form of `max`. A answers a different question (most likes), and B picks the smallest count.
```

## Recap

- Run a pipeline one stage at a time on the data, in order: `limit` before `filter` is a different question from `filter` before `limit`.
- `reduce` with an identity returns a plain value; without one it returns an `Optional`. In a `reduce` winner, `>` keeps the earlier element on a tie and `>=` the later one.
- In a fork-join split, the halves are `[lo, mid)` and `[mid, hi)`, and the order is `left.start(); right.run(); left.join();` (or `fork`, `compute`, `join`). The root is run, not started.
- One thread keeps its own order; different threads mix freely. `join` waits for a thread, and `t.run()` is an ordinary call on the current thread.
- A ranking puts the highest first (`reversed()`), and "most active" counts videos (`counting()`).
