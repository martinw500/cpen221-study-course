# Practice questions: Part 4

New questions for Part 4 of the final, in the formats Quiz 4 uses: what a pipeline returns, which pipeline does the job, which main printed an output, and which code fills a MISSING part of a fork-join class. There are three short coding tasks too. Work each one on paper first: run the pipeline one stage at a time, or list the steps of each thread.

## Streams

Every stream question in this section uses this record and list. A **record** is a short way to write an immutable class: `Trip` has the fields `rider`, `city` and `km`, a constructor, and the getters `rider()`, `city()` and `km()`.

```java
record Trip(String rider, String city, int km) { }

List<Trip> trips = List.of(
    new Trip("Kim", "Burnaby", 12),
    new Trip("Raj", "Surrey", 5),
    new Trip("Kim", "Surrey", 8),
    new Trip("Lea", "Burnaby", 5),
    new Trip("Raj", "Burnaby", 20),
    new Trip("Ola", "Richmond", 8));
```

```quiz
What does this print? Type exactly what appears, with the space.

~~~java
Map<String, Long> perRider = trips.stream()
        .collect(Collectors.groupingBy(Trip::rider, Collectors.counting()));
System.out.println(perRider.get("Raj") + " " + perRider.get("Ann"));
~~~

= 2 null
hint: `groupingBy` makes one key per rider that appears in the list, and `counting()` counts that rider's trips. How many trips does Raj have?
hint: Raj has 2 trips. Ann has none, so she is not a key at all. What does `get` return for a key that is not in a map?

> `groupingBy(Trip::rider, counting())` builds `{Kim=2, Raj=2, Lea=1, Ola=1}`. It only makes keys for groups that exist, so there is no `"Ann"` key, and `Map.get` returns `null` for a missing key, not `0`. String concatenation prints that as `null`. If you need `0`, use `perRider.getOrDefault("Ann", 0L)`.
```

```quiz
What does this return? Type the names in order, separated by commas.

~~~java
trips.stream()
     .sorted(Comparator.comparingInt(Trip::km).thenComparing(Trip::rider))
     .map(Trip::rider)
     .collect(Collectors.toList())
~~~

= Lea,Raj,Kim,Ola,Kim,Raj
= [Lea,Raj,Kim,Ola,Kim,Raj]
hint: Sort by `km` first, smallest first. Only trips with the same `km` look at `rider`.
hint: The lengths are 5, 5, 8, 8, 12, 20. The two 5 km trips are Raj and Lea: which comes first alphabetically? The two 8 km trips are Kim and Ola.

> `comparingInt(Trip::km)` sorts by length: the 5s, the 8s, then 12 and 20. `thenComparing(Trip::rider)` only breaks ties: among the 5 km trips Lea comes before Raj, and among the 8 km trips Kim comes before Ola. Then `map` keeps just the names: `Lea, Raj, Kim, Ola, Kim, Raj`.
```

```quiz
Now `.reversed()` is added at the end of the same comparator. What does it return?

~~~java
trips.stream()
     .sorted(Comparator.comparingInt(Trip::km).thenComparing(Trip::rider).reversed())
     .map(Trip::rider)
     .collect(Collectors.toList())
~~~

- [x] `Raj, Kim, Ola, Kim, Raj, Lea`
- [ ] `Raj, Kim, Kim, Ola, Lea, Raj` :: That sorts by `km` from longest, but keeps the names A to Z inside a length. `reversed()` comes after `thenComparing`, so it flips the whole comparator, the tie-break included.
- [ ] `Lea, Raj, Kim, Ola, Kim, Raj` :: That is the order without `reversed()`, from the question before.
- [ ] `Ola, Raj, Lea, Kim, Raj, Kim` :: That is the list read backwards. `reversed()` flips the comparator, not the list: the result is still sorted, just in the other direction.

> `reversed()` applies to everything built before it: longest first, and on a tie, Z to A. So 20 (Raj), 12 (Kim), then the 8s as Ola, Kim, then the 5s as Raj, Lea. To reverse only the length, reverse that part on its own: `Comparator.comparingInt(Trip::km).reversed().thenComparing(Trip::rider)`.
```

```quiz
What does this return? Type the string without quotes.

~~~java
trips.stream()
     .map(Trip::rider)
     .distinct()
     .reduce("", (a, b) -> b + a)
~~~

= OlaLeaRajKim
hint: After `distinct()`, which names are left, in which order?
hint: The names are Kim, Raj, Lea, Ola. In `reduce`, `a` is the result so far and `b` is the next name. `b + a` puts the next name in **front**.

> `distinct()` keeps the first copy of each name: Kim, Raj, Lea, Ola. `reduce` starts from the identity `""` and adds one name at a time, putting the new name `b` in front of the result so far `a`: `"Kim"`, then `"RajKim"`, then `"LeaRajKim"`, then `"OlaLeaRajKim"`. With `a + b` it would be `"KimRajLeaOla"`. With an identity, `reduce` returns a plain `String`, not an `Optional`.
```

```quiz
What does this return?

~~~java
trips.stream()
     .filter(t -> t.km() > 5)
     .map(Trip::city)
     .distinct()
     .count()
~~~

= 3
hint: Which trips are longer than 5 km? Write down their cities.
hint: The trips longer than 5 km are Kim (Burnaby), Kim (Surrey), Raj (Burnaby) and Ola (Richmond). How many different cities is that?

> `filter` keeps the trips with more than 5 km: 12, 8, 20 and 8 (the two 5 km trips are dropped, since 5 is not more than 5). Their cities are Burnaby, Surrey, Burnaby, Richmond. `distinct()` removes the second Burnaby, and `count()` gives `3` (as a `long`).
```

```quiz
What does this print? Type the printed text (spaces do not matter).

~~~java
Optional<String> r = trips.stream()
        .filter(t -> {
            System.out.print(t.rider() + " ");
            return t.city().equals("Surrey");
        })
        .map(t -> {
            System.out.print("map ");
            return t.rider();
        })
        .findFirst();
~~~

= Kim Raj map
hint: A stream does not run `filter` on every element first and then `map` on the survivors. Each element goes through all the stages before the next element starts.
hint: Kim is checked first and is not in Surrey. Raj is checked next and is in Surrey, so Raj goes on to `map`. Does `findFirst` need any more elements after that?

> Streams are lazy: elements are pulled through the whole pipeline one at a time, and only as many as the terminal operation needs. Kim fails the filter (prints `Kim `). Raj passes (prints `Raj `), goes through `map` (prints `map `), and reaches `findFirst`, which now has its answer and stops the stream. The other four trips are never looked at. Without a terminal operation (no `findFirst()`), the pipeline would print nothing at all.
```

```quiz
You want the names of the riders who have at least one trip **longer than 10 km**, each name once, in alphabetical order. The pipeline must work for every list of trips, not just this one. Which pipelines do the job? Select all.

A.

~~~java
trips.stream().filter(t -> t.km() > 10).map(Trip::rider).distinct().sorted().collect(Collectors.toList())
~~~

B.

~~~java
trips.stream().map(Trip::rider).filter(r -> r.km() > 10).distinct().sorted().collect(Collectors.toList())
~~~

C.

~~~java
trips.stream().filter(t -> t.km() > 10).map(Trip::rider).sorted().collect(Collectors.toList())
~~~

D.

~~~java
trips.stream().sorted(Comparator.comparing(Trip::rider)).filter(t -> t.km() > 10).map(Trip::rider).distinct().collect(Collectors.toList())
~~~

E.

~~~java
trips.stream().filter(t -> t.km() >= 10).map(Trip::rider).distinct().sorted().collect(Collectors.toList())
~~~

- [x] A
- [ ] B :: It does not compile. After `map(Trip::rider)` the stream holds `String`s, and a `String` has no `km()`. Filter the trips first, then map.
- [ ] C :: There is no `distinct()`. A rider with two long trips would appear twice. On this list nobody does, but the pipeline must work on every list.
- [x] D
- [ ] E :: `>= 10` also keeps a trip of exactly 10 km, which is not longer than 10 km.

> A filters, keeps the names, removes repeats and sorts. D sorts the trips by name first: `filter`, `map` and `distinct` all keep the order they are given, so the names come out sorted. Both give `[Kim, Raj]` here and the right answer on every list. The order of stages matters only when a stage needs something an earlier stage threw away (B) or a stage is missing (C).
```

```quiz
You want the name of the rider of the **longest** trip, as an `Optional<String>`. If several trips tie for longest, the one that comes **first** in the list wins. For an empty list, `Optional.empty`. Which pipelines do the job? Select all.

A.

~~~java
trips.stream().reduce((a, b) -> b.km() > a.km() ? b : a).map(Trip::rider)
~~~

B.

~~~java
trips.stream().reduce((a, b) -> b.km() >= a.km() ? b : a).map(Trip::rider)
~~~

C.

~~~java
trips.stream().sorted(Comparator.comparingInt(Trip::km).reversed()).findFirst().map(Trip::rider)
~~~

D.

~~~java
trips.stream().map(Trip::km).reduce(0, (a, b) -> a > b ? a : b)
~~~

E.

~~~java
trips.stream().sorted(Comparator.comparingInt(Trip::km)).findFirst().map(Trip::rider)
~~~

- [x] A
- [ ] B :: With `>=`, a later trip of the same length replaces the winner, so a tie goes to the **last** trip, not the first.
- [x] C
- [ ] D :: This finds the longest length (a number), not who rode it. It also returns an `Integer`, not an `Optional<String>`.
- [ ] E :: Without `reversed()` the shortest trip comes first.

> In the `reduce` winner pattern, `a` is the best so far (it came earlier) and `b` is the next trip. A replaces `a` only when `b` is strictly longer, so on a tie the earlier trip stays. C sorts longest first and takes the first. Java's `sorted` is **stable**: trips that compare equal keep their list order, so the earliest of the longest trips comes first. Both return `Optional.empty` for an empty list, because `reduce` without an identity and `findFirst` both return an `Optional`.
```

```code
title: Three one-pipeline methods
hint: Each method is one `return trips.stream()...;`. Choose the last operation from the return type: a list, an `int`, a map.
hint: `citiesOf`: `filter` on the rider, `map(Trip::city)`, `distinct()`, `sorted()`, `toList()`. `longestKm`: `mapToInt(Trip::km).max()` gives an `OptionalInt`; finish with `.orElse(0)`.
hint: `kmPerRider`: `collect(Collectors.groupingBy(Trip::rider, Collectors.summingInt(Trip::km)))`. `counting()` would count trips, not add kilometres.
Write each method as a single `return` statement with a stream: no loops and no local variables, as on the quiz.

- `static List<String> citiesOf(List<Trip> trips, String rider)`: the cities where `rider` took a trip, each once, in alphabetical order. `citiesOf(trips, "Kim")` is `[Burnaby, Surrey]`.
- `static int longestKm(List<Trip> trips)`: the length of the longest trip, or `0` if there are no trips. For the list above, `20`.
- `static Map<String, Integer> kmPerRider(List<Trip> trips)`: for each rider, the total km of their trips. For the list above, `{Kim=20, Raj=25, Lea=5, Ola=8}` (in any order).

~~~starter
import java.util.*;
import java.util.stream.*;

record Trip(String rider, String city, int km) { }

static List<String> citiesOf(List<Trip> trips, String rider) {
    return List.of();
}

static int longestKm(List<Trip> trips) {
    return -1;
}

static Map<String, Integer> kmPerRider(List<Trip> trips) {
    return Map.of();
}
~~~
~~~check
import java.util.*;
List<Trip> trips = List.of(new Trip("Kim", "Burnaby", 12), new Trip("Raj", "Surrey", 5), new Trip("Kim", "Surrey", 8),
        new Trip("Lea", "Burnaby", 5), new Trip("Raj", "Burnaby", 20), new Trip("Ola", "Richmond", 8));
List<Trip> more = List.of(new Trip("Ana", "Surrey", 3), new Trip("Ana", "Burnaby", 4), new Trip("Ana", "Surrey", 9), new Trip("Ana", "Abbotsford", 1));
Check.check("citiesOf(trips, \"Kim\")", List.of("Burnaby", "Surrey"), () -> citiesOf(trips, "Kim"));
Check.check("citiesOf(more, \"Ana\") (Surrey twice)", List.of("Abbotsford", "Burnaby", "Surrey"), () -> citiesOf(more, "Ana"));
Check.check("citiesOf(trips, \"Zed\")", List.of(), () -> citiesOf(trips, "Zed"));
Check.check("longestKm(trips)", 20, () -> longestKm(trips));
Check.check("longestKm([])", 0, () -> longestKm(List.of()));
Check.check("kmPerRider(trips)", Map.of("Kim", 20, "Raj", 25, "Lea", 5, "Ola", 8), () -> kmPerRider(trips));
Check.check("kmPerRider([])", Map.of(), () -> kmPerRider(List.of()));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Trip(String rider, String city, int km) { }

static List<String> citiesOf(List<Trip> trips, String rider) {
    return trips.stream()
            .filter(t -> t.rider().equals(rider))
            .map(Trip::city)
            .distinct()
            .sorted()
            .toList();
}

static int longestKm(List<Trip> trips) {
    return trips.stream().mapToInt(Trip::km).max().orElse(0);
}

static Map<String, Integer> kmPerRider(List<Trip> trips) {
    return trips.stream()
            .collect(Collectors.groupingBy(Trip::rider, Collectors.summingInt(Trip::km)));
}
~~~
```

## Threads

The next three questions are in the PR4.3 format. Each main method below starts with these three lines:

~~~java
Thread a = new Thread(() -> { System.out.print("A"); System.out.print("B"); });
Thread c = new Thread(() -> System.out.print("C"));
Thread d = new Thread(() -> System.out.print("D"));
~~~

Each call to `System.out.print` is one step that cannot be split. Apart from that, a thread can be paused at any point and resumed later, so the steps of different threads can mix in any order, and a started thread may not run until much later. Exception handling for `join()` is omitted. Every main prints `A`, `B`, `C`, `D` and `x` once each.

~~~java
// main 1
a.start();
c.start();
a.join();
d.start();
System.out.print("x");
c.join();
d.join();

// main 2
c.start();
d.run();
a.start();
c.join();
System.out.print("x");
a.join();

// main 3
a.start();
c.run();
a.join();
d.start();
d.join();
System.out.print("x");

// main 4
d.start();
a.run();
c.start();
System.out.print("x");
c.join();
d.join();
~~~

Three rules decide every answer. One thread keeps its own order (`A` before `B`). `t.run()` is an ordinary method call: main itself prints, right there, in main's order. `t.join()` makes main wait until `t` is finished, so everything `t` prints comes before main's next step.

```quiz
Output 1: `ABCDx`. Select every main method that could print exactly that output.

- [x] main 1 :: `a` is joined before `d` starts, so `AB` first; `C` can come any time; `D` and `x` can come in either order.
- [ ] main 2 :: Main runs `d.run()` before it even starts `a`, so `D` is printed before `A`.
- [x] main 3 :: `C` is printed by main (`c.run()`); it can land after `AB` if thread `a` is quick. Then `D` (joined), then `x`.
- [x] main 4 :: Thread `d` may be slow to start. Main prints `AB` itself, then `c` is started and can print `C`, then `d` prints `D`, and main prints `x`.

> Work through each main and ask: what must come before what? Main 1 forces `AB` before `D` (join, then start). Main 3 forces `x` last. Main 4 forces `AB` before `C` and before `x`. `ABCDx` keeps all of those. Main 2 is the only one where `D` must come first: `d.run()` is main printing `D` before any other thread has a chance to print `A`.
```

```quiz
Output 2: `ABxDC`. Select every main method that could print exactly that output.

- [x] main 1 :: `AB`, then main passes `a.join()`, starts `d` and prints `x`. Threads `d` and `c` can both still be waiting, and then print `D` and `C`.
- [ ] main 2 :: Main prints `D` with `d.run()` before it starts `a`, so `D` comes before `A`.
- [ ] main 3 :: Main's last step is `x`, after joining `a` and `d` and after printing `C` itself. `x` is always last.
- [x] main 4 :: Main prints `AB` with `a.run()`, starts `c`, prints `x`. Threads `d` and `c` are still free to print after that.

> `ABxDC` needs `x` before both `C` and `D`. In main 1, `c` and `d` are only joined after `x`, so both can be late. In main 4 the same is true. Main 3 joins `a` and `d` and prints `C` itself before `x`. Main 2 prints `D` first.
```

```quiz
Output 3: `DABCx`. Select every main method that could print exactly that output.

- [ ] main 1 :: `d` is started only after `a.join()`, so `D` comes after `B`.
- [x] main 2 :: Main prints `D` itself (`d.run()`), then starts `a`, which prints `A` and `B`. Thread `c` prints `C`. Main joins `c`, then prints `x`.
- [ ] main 3 :: `d` is started only after `a.join()` and after main prints `C` itself, so `D` comes after `A`, `B` and `C`.
- [x] main 4 :: `d` is the first thread started, so it can print `D` before main does anything else. Then main prints `A` and `B` itself, starts `c`, which prints `C`, and main prints `x`.

> `DABCx` starts with `D`. In main 2, main prints `D` itself with `d.run()` before it starts `a`, and thread `c` can wait until later. In main 4, `d` is started first, and a started thread may run straight away, before main prints anything. In mains 1 and 3, `d` is only started after `a.join()`, so `D` must come after `B`.
```

```quiz
How many times is `start()` called in total when main calls `new Ping(4).run()`? Exception handling for `join()` is omitted.

~~~java
class Ping extends Thread {
    int n;
    Ping(int n) { this.n = n; }

    public void run() {
        if (n <= 1) return;
        Ping a = new Ping(n - 1);
        Ping b = new Ping(n - 2);
        a.start();
        b.run();
        a.join();
    }
}
~~~

= 4
hint: Each `run()` with `n >= 2` calls `start()` once (on `a`) and does `b`'s work itself. `Ping(0)` and `Ping(1)` start nothing.
hint: Let S(n) be the starts made by `Ping(n).run()`. S(0) = S(1) = 0, and S(n) = 1 + S(n - 1) + S(n - 2): one start for `a`, plus everything `a` and `b` start in turn.

> Count with S(n) = 1 + S(n - 1) + S(n - 2) and S(0) = S(1) = 0: S(2) = 1, S(3) = 1 + 1 + 0 = 2, S(4) = 1 + 2 + 1 = 4. `b.run()` adds no start of its own: it is an ordinary call on the current thread. And the root is run by main, not started. If main called `new Ping(4).start()` instead, the answer would be 5.
```

```quiz
Does this compile?

~~~java
long[] out = new long[4];
Thread[] ts = new Thread[4];
for (int i = 0; i < 4; i++) {
    ts[i] = new Thread(() -> out[i] = (long) i * i);
    ts[i].start();
}
~~~

- [ ] Yes :: A lambda may only use a local variable that never changes after it is set. The loop changes `i` with `i++`.
- [x] No

> A lambda may use a local variable from outside only if that variable is **effectively final**: it is never changed after it gets its value. `i` changes on every pass, so `out[i]` inside the lambda does not compile. The fix is a fresh copy each pass: `int k = i;` and use `k` inside the lambda. `out` itself is fine: the variable `out` never changes, only the array's slots do.
```

```code
title: Every possible output of two threads
hint: Think recursively about the **first** character printed. It is either the first character of `a` or the first character of `b`.
hint: Base cases: if `a` is empty, the only output is `b`; if `b` is empty, the only output is `a`. Otherwise, for each output of `interleavings(a.substring(1), b)`, put `a.charAt(0)` in front; do the same with `b`.
hint: `Set<String> out = new TreeSet<>(); for (String rest : interleavings(a.substring(1), b)) out.add(a.charAt(0) + rest);` then the same loop for `b`, then `return out;`.
One thread prints the characters of `a`, one at a time and in order. Another thread prints the characters of `b` the same way. Each `print` of one character is one step that cannot be split. Write `static Set<String> interleavings(String a, String b)` that returns every output the two threads together can produce.

For example, `interleavings("AB", "C")` is `{ABC, ACB, CAB}`: `C` can come before `A`, between `A` and `B`, or after `B`, and `A` always comes before `B`. When `a` and `b` share characters, the same output can arise in two ways; the set keeps it once.

~~~starter
import java.util.*;

static Set<String> interleavings(String a, String b) {
    return new TreeSet<>();
}
~~~
~~~check
import java.util.*;
Check.check("interleavings(\"AB\", \"C\")", Set.of("ABC", "ACB", "CAB"), () -> interleavings("AB", "C"));
Check.check("interleavings(\"\", \"XY\")", Set.of("XY"), () -> interleavings("", "XY"));
Check.check("interleavings(\"AB\", \"CD\")", Set.of("ABCD", "ACBD", "ACDB", "CABD", "CADB", "CDAB"), () -> interleavings("AB", "CD"));
Check.check("interleavings(\"ABC\", \"DE\").size()", 10, () -> interleavings("ABC", "DE").size());
Check.check("interleavings(\"A\", \"A\")", Set.of("AA"), () -> interleavings("A", "A"));
~~~
~~~solution
import java.util.*;

static Set<String> interleavings(String a, String b) {
    Set<String> out = new TreeSet<>();
    if (a.isEmpty()) {
        out.add(b);
        return out;
    }
    if (b.isEmpty()) {
        out.add(a);
        return out;
    }
    for (String rest : interleavings(a.substring(1), b)) {
        out.add(a.charAt(0) + rest);
    }
    for (String rest : interleavings(a, b.substring(1))) {
        out.add(b.charAt(0) + rest);
    }
    return out;
}
~~~
```

## Fork-join

The next two questions use this class. It finds the largest value in `arr[lo]` to `arr[hi - 1]` with the ForkJoin framework. The client calls `ForkJoinPool.commonPool().invoke(new MaxTask(arr, 0, arr.length))` on an array with **at least one element**. Two parts are missing.

```java
class MaxTask extends RecursiveTask<Integer> {
    static final int CUTOFF = 500;
    int[] arr; int lo; int hi;

    MaxTask(int[] arr, int lo, int hi) { this.arr = arr; this.lo = lo; this.hi = hi; }

    protected Integer compute() {
        if (hi - lo < CUTOFF) {
            // MISSING (A): the base case
        }
        int mid = (lo + hi) / 2;
        MaxTask left = new MaxTask(arr, lo, mid);
        MaxTask right = new MaxTask(arr, mid, hi);
        // MISSING (B): run the halves and combine
    }
}
```

```quiz
Select every version of MISSING (A) that makes the base case correct.

- [x] `int m = Integer.MIN_VALUE; for (int i = lo; i < hi; i++) m = Math.max(m, arr[i]); return m;`
- [ ] `int m = 0; for (int i = lo; i < hi; i++) m = Math.max(m, arr[i]); return m;` :: If every number in the range is negative, the fake starting value `0` wins and is returned, but `0` is not in the array.
- [x] `int m = arr[lo]; for (int i = lo + 1; i < hi; i++) if (arr[i] > m) m = arr[i]; return m;`
- [ ] `int m = arr[0]; for (int i = lo; i < hi; i++) m = Math.max(m, arr[i]); return m;` :: `arr[0]` is outside the range for every task except the leftmost one. If `arr[0]` is the largest value in the whole array, every task returns it.
- [ ] `for (int i = lo; i < hi; i++) if (arr[i] > arr[lo]) return arr[i]; return arr[lo];` :: This returns the first value that beats `arr[lo]`, not the largest one. For `{1, 5, 9}` it returns `5`.

> The base case must look at exactly `[lo, hi)` and start from a value that cannot wrongly win. `Integer.MIN_VALUE` is never larger than a real element. Starting from `arr[lo]` also works here, because every range that reaches the base case has at least one element: the client's array is not empty, and a range that splits has at least 500 elements, so both halves have at least 250.
```

```quiz
Every version below returns the right maximum. Which one is the version for MISSING (B) that lets the two halves run **at the same time** and keeps this worker busy instead of only waiting?

- [x] `left.fork(); int r = right.compute(); int l = left.join(); return Math.max(l, r);`
- [ ] `left.fork(); int l = left.join(); int r = right.compute(); return Math.max(l, r);` :: `join` waits until the left half is done before the right half even begins. The halves run one after the other.
- [ ] `int r = right.compute(); left.fork(); int l = left.join(); return Math.max(l, r);` :: The right half is finished before the left half is handed to the pool, so again nothing overlaps.
- [ ] `return Math.max(left.compute(), right.compute());` :: Both halves run on this worker, one after the other. Nothing is ever forked, so no other worker helps.
- [ ] `left.fork(); right.fork(); return Math.max(left.join(), right.join());` :: The halves can overlap, but this worker gives both of them away and then only waits. The course's version does the right half itself.

> The order is **fork, compute, join**. `left.fork()` hands the left half to the pool, where an idle worker can take it. `right.compute()` does the right half on this worker in the meantime. Only then does `left.join()` wait for the left answer. It is the same order as `left.start(); right.run(); left.join();` with threads.
```

```quiz
A fork-join search on plain threads has `CUTOFF = 1000`, splits at `mid = (lo + hi) / 2`, and **every** split does `left.start(); right.start(); left.join(); right.join();`. The client calls `run()` on the root, for an array of **2999** elements. How many times is `start()` called in total?

= 6
hint: A range splits when its length is **not** below 1000. A range of length n splits into n / 2 and n - n / 2 (integer division). Start with 2999 → 1499 and 1500.
hint: 1499 → 749 and 750 (both below 1000). 1500 → 750 and 750. So how many ranges split, and how many threads does each split start?

> Draw the tree. 2999 splits into 1499 and 1500. Both are 1000 or more, so both split again, into 749 + 750 and 750 + 750; those four are leaves. That is 3 splits. Each split here starts **both** halves, so 3 × 2 = 6 starts. The root is run by the client, not started. With the course's `left.start(); right.run();` it would be 3.
```

```code
mode: class
title: SumTask
hint: The header is `class SumTask extends RecursiveTask<Long>`, and the method is `protected Long compute()`. The type in the angle brackets is the return type.
hint: Base case (`hi - lo < CUTOFF`): add up `arr[lo]` to `arr[hi - 1]` in a `long` and return it. Otherwise make `left` on `[lo, mid)` and `right` on `[mid, hi)` with `mid = (lo + hi) / 2`.
hint: Split case: `left.fork(); long r = right.compute(); long l = left.join(); return l + r;`.
Write `SumTask` with the ForkJoin framework: `compute()` returns the sum of `arr[lo]` to `arr[hi - 1]` as a `long` (the sum of many `int`s can be too big for an `int`). Use the cutoff given, split at `mid = (lo + hi) / 2`, and fork, compute, join in that order. The starter is a plain class with the fields and constructor: make it extend `RecursiveTask<Long>` and add `compute()`. Keep the `import` line.

The checks call it as a client would: `ForkJoinPool.commonPool().invoke(new SumTask(arr, lo, hi))`.

~~~starter
import java.util.concurrent.*;

class SumTask {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    SumTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }
}
~~~
~~~check
import java.util.concurrent.*;
int[] small = {4, -1, 7};
int[] big = new int[200_000];
for (int i = 0; i < big.length; i++) big[i] = i;
int[] huge = new int[100_000];
java.util.Arrays.fill(huge, Integer.MAX_VALUE);
Check.check("sum of {4, -1, 7}", 10L, () -> ForkJoinPool.commonPool().invoke(new SumTask(small, 0, 3)));
Check.check("sum of an empty range", 0L, () -> ForkJoinPool.commonPool().invoke(new SumTask(small, 2, 2)));
Check.check("sum of 0 + 1 + ... + 199999", 19_999_900_000L, () -> ForkJoinPool.commonPool().invoke(new SumTask(big, 0, big.length)));
Check.check("sum of big[1000 .. 150000)", 11_249_425_500L, () -> ForkJoinPool.commonPool().invoke(new SumTask(big, 1000, 150_000)));
Check.check("sum of 100,000 copies of Integer.MAX_VALUE", 214_748_364_700_000L, () -> ForkJoinPool.commonPool().invoke(new SumTask(huge, 0, huge.length)));
~~~
~~~solution
import java.util.concurrent.*;

class SumTask extends RecursiveTask<Long> {
    static final int CUTOFF = 1000;
    int[] arr;
    int lo, hi;

    SumTask(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    protected Long compute() {
        if (hi - lo < CUTOFF) {
            long total = 0;
            for (int i = lo; i < hi; i++) total += arr[i];
            return total;
        }
        int mid = (lo + hi) / 2;
        SumTask left = new SumTask(arr, lo, mid);
        SumTask right = new SumTask(arr, mid, hi);
        left.fork();
        long r = right.compute();
        long l = left.join();
        return l + r;
    }
}
~~~
```

## Recap

- Run a pipeline one stage at a time; each element goes through every stage before the next one starts, and `findFirst` and `limit` stop early.
- `reversed()` flips the whole comparator built before it. `sorted` is stable, and in a `reduce` winner, `>` keeps the earlier element on a tie.
- `groupingBy` makes keys only for groups that exist: a missing key gives `null`.
- `t.run()` is main itself printing; `t.join()` puts everything `t` prints before main's next step; one thread keeps its own order.
- Count fork-join starts by drawing the tree: count the splits, then the starts per split. The root is run, not started.
