# Review: lambdas and streams

By the end of this lesson you can build functions and comparators, put the stages of a pipeline in the right order, pick a winner with `reduce`, group with `groupingBy`, and solve a set of methods using only lambdas and streams. Every question here is new.

Every example uses temperature readings from rooms:

```java
record Reading(String room, int temp) { }
```

## Step 1: Functions as values

A lambda is a function you can store and pass around. A **comparator** says how to order two things, and a **predicate** says yes or no about one thing. Both are built from small pieces ([Functions as values](#/m3-fn-1), [Comparators and method references](#/m3-fn-2)).

```quiz
`readings` holds these four readings in this order: `kitchen` 21, `attic` 18, `hall` 21, `cellar` 18. After this call, what is the order of the rooms? Type the list like `[a, b, c, d]`.

~~~java
readings.sort(Comparator.comparingInt(Reading::temp)
                        .thenComparing(Reading::room)
                        .reversed());
~~~

= [kitchen, hall, cellar, attic]
hint: Without `.reversed()`, the order is lowest temperature first, and rooms A to Z within the same temperature.
hint: `reversed()` at the end flips the whole chain, so both rules go backwards: highest temperature first, and rooms Z to A within a temperature.

> Without `reversed()`, the order is `attic, cellar` (18, A to Z) then `hall, kitchen` (21, A to Z). `reversed()` is the last call, so it turns the whole comparator around: highest first, and Z to A on ties. That gives `kitchen, hall` (21) and then `cellar, attic` (18). To reverse only the temperature, you would write `Comparator.comparingInt(Reading::temp).reversed().thenComparing(Reading::room)`.
```

```code
title: A test built from a number
hint: The method must return a `Predicate<Reading>`: a lambda that takes a `Reading` and gives `true` or `false`.
hint: The lambda uses the parameter `limit` from the outside. That is fine, because `limit` never changes.
hint: `return r -> r.temp() > limit;`
Write `static Predicate<Reading> hotterThan(int limit)`. The predicate it returns is `true` for a reading whose `temp` is **above** `limit`.

For example, `hotterThan(20).test(new Reading("hall", 25))` is `true`, and `hotterThan(20).test(new Reading("hall", 20))` is `false`.

~~~starter
import java.util.function.*;

record Reading(String room, int temp) { }

static Predicate<Reading> hotterThan(int limit) {
    return r -> false;
}
~~~
~~~check
import java.util.function.*;
Check.check("hotterThan(20) on 25", true, () -> hotterThan(20).test(new Reading("hall", 25)));
Check.check("hotterThan(20) on 20", false, () -> hotterThan(20).test(new Reading("hall", 20)));
Check.check("hotterThan(0) on -5", false, () -> hotterThan(0).test(new Reading("attic", -5)));
Check.check("two predicates keep their own limit", true, () -> hotterThan(10).test(new Reading("a", 15)) && !hotterThan(30).test(new Reading("a", 15)));
~~~
~~~solution
import java.util.function.*;

record Reading(String room, int temp) { }

static Predicate<Reading> hotterThan(int limit) {
    return r -> r.temp() > limit;
}
~~~
```

```quiz
This code does not compile. The error is on the lambda `r -> hot++`: "local variables referenced from a lambda expression must be final or effectively final".

~~~java
int hot = 0;
readings.stream().filter(r -> r.temp() > 25).forEach(r -> hot++);
~~~

Which change fixes it the way a stream program should?

- [ ] Write `final int hot = 0;` :: Then `hot++` is an even clearer error, because a `final` variable cannot change at all.
- [ ] Move `int hot = 0;` inside the lambda. :: The lambda runs once per element, so the new `hot` starts at 0 every time and the count is lost.
- [ ] Use an `int[] hot = {0};` and write `hot[0]++`. :: This compiles, but the lambda still changes outside state. That is unsafe if the pipeline ever runs in parallel, and it hides what the code is doing.
- [x] Write `long hot = readings.stream().filter(r -> r.temp() > 25).count();` and drop the `forEach`.

> A lambda can read a local variable only if it never changes after it is set. Counting is what `count()` is for, so the pipeline returns the answer instead of changing a variable on the side. The `int[]` trick compiles, but pipelines are meant to compute with no outside state.
```

## Step 2: The order of the stages

Each stage works on what the stage before it hands over. Putting stages in a different order can change the answer, not just the speed ([The order of the stages matters](#/m3-stream-4)). `sorted` and `limit` are a clear case: `sorted` must see **every** element before it can pass on the first one, and `limit` cuts the stream short.

```code
title: The two hottest rooms
hint: The starter takes the first two readings and sorts only those. Which readings should be sorted?
hint: Sort all of the readings first, then take two. Move `limit(2)` after `sorted(...)`.
hint: `rs.stream().sorted(Comparator.comparingInt(Reading::temp).reversed()).limit(2).map(r -> r.room()).toList()`
Write `static List<String> hottestTwo(List<Reading> rs)`. It returns the rooms of the two readings with the highest `temp`, hottest first. If there are fewer than two readings, return as many as there are.

The starter has the stages in the wrong order. Fix it.

~~~starter
import java.util.*;

record Reading(String room, int temp) { }

static List<String> hottestTwo(List<Reading> rs) {
    return rs.stream()
             .limit(2)
             .sorted(Comparator.comparingInt(Reading::temp).reversed())
             .map(r -> r.room())
             .toList();
}
~~~
~~~check
import java.util.*;
List<Reading> rs = List.of(new Reading("a", 18), new Reading("b", 25), new Reading("c", 30), new Reading("d", 22));
Check.check("hottestTwo(a18, b25, c30, d22)", List.of("c", "b"), () -> hottestTwo(rs));
Check.check("hottestTwo(one reading)", List.of("x"), () -> hottestTwo(List.of(new Reading("x", 5))));
Check.check("hottestTwo([])", List.of(), () -> hottestTwo(List.of()));
Check.check("hottest is last", List.of("z", "y"), () -> hottestTwo(List.of(new Reading("x", 1), new Reading("y", 2), new Reading("z", 3))));
~~~
~~~solution
import java.util.*;

record Reading(String room, int temp) { }

static List<String> hottestTwo(List<Reading> rs) {
    return rs.stream()
             .sorted(Comparator.comparingInt(Reading::temp).reversed())
             .limit(2)
             .map(r -> r.room())
             .toList();
}
~~~
```

```quiz
`readings` is a `List<Reading>`. Select every line that compiles.

- [x] `int a = readings.stream().mapToInt(r -> r.temp()).sum();` :: `mapToInt` gives an `IntStream`, and its `sum()` is a plain `int`.
- [x] `int b = readings.stream().map(r -> r.temp()).reduce(0, Integer::sum);` :: With an identity `0`, `reduce` returns a plain value, an `Integer` that Java unboxes to `int`.
- [ ] `int c = readings.stream().map(r -> r.temp()).reduce(Integer::sum);` :: Without an identity, `reduce` returns an `Optional`, because the stream may be empty. It cannot be assigned to an `int`.
- [ ] `Optional<Integer> d = readings.stream().mapToInt(r -> r.temp()).max();` :: `max()` on an `IntStream` returns an `OptionalInt`, not an `Optional<Integer>`.
- [x] `List<String> e = readings.stream().map(r -> r.room()).toList();` :: `map` makes a stream of `String`s, and `toList()` collects them.

> Read the type at each end. A `reduce` with an identity returns a plain value, and one without returns an `Optional`. The primitive streams (`IntStream`) have their own `OptionalInt`. These types tell you what happens when the stream is empty.
```

## Step 3: Picking a winner, and groups

`reduce` combines the elements two at a time. To pick a winner, the lambda returns whichever of the two it prefers, and `? :` ([The `? :` operator](#/m3-stream-3)) writes that choice in one line. What happens on a tie is decided by which side the `?:` returns.

```quiz
`readings` in order: `attic` 18, `hall` 21, `cellar` 21, `kitchen` 19. Which room does this return? Type the room inside the `Optional`.

~~~java
readings.stream()
        .reduce((a, b) -> a.temp() > b.temp() ? a : b)
        .map(r -> r.room())
~~~

= cellar
hint: `reduce` first compares `attic` and `hall`, then compares that winner with `cellar`, and so on.
hint: When `hall` (21) meets `cellar` (21), the test `21 > 21` is false. The lambda returns `b`.

> `a` is the winner so far and `b` is the next reading. `attic` loses to `hall`. Then `hall` against `cellar`: `21 > 21` is false, so the answer is `b`, `cellar`. `cellar` then beats `kitchen`. With `>`, a tie goes to the later element. With `>=` it would go to the earlier one. Know which one your spec wants.
```

```quiz
`counts` is built from the readings of three rooms: `kitchen`, `attic` and `hall`.

~~~java
Map<String, Long> counts = readings.stream()
        .collect(Collectors.groupingBy(r -> r.room(), Collectors.counting()));
~~~

What does `counts.get("garage")` return? No reading has the room `garage`.

- [ ] `0` :: `groupingBy` only makes a group for a key that some element produced. There is no `garage` group, so there is nothing to hold a count.
- [ ] An empty `Optional` :: `Map.get` does not use `Optional`. It gives the value itself, or `null`.
- [ ] It throws an exception. :: The call itself is fine. The trouble comes later, if you use the `null` as if it were a number.
- [x] `null`

> A group exists only if some element has that key. For any other key, `get` returns `null`. If you then wrote `long n = counts.get("garage");`, Java would throw a `NullPointerException` trying to unbox it. `counts.getOrDefault("garage", 0L)` gives `0` for a missing room.
```

```code
title: Hot readings per room
hint: Which readings should be counted at all? Remove the others before you group.
hint: `filter(r -> r.temp() >= min)`, then `collect(Collectors.groupingBy(r -> r.room(), Collectors.counting()))`.
hint: `return rs.stream().filter(r -> r.temp() >= min).collect(Collectors.groupingBy(r -> r.room(), Collectors.counting()));`
Write `static Map<String, Long> hotCounts(List<Reading> rs, int min)`. For each room it gives the number of readings with `temp` **at least** `min`. A room with no such reading is not in the map.

For example, with `a` 30, `b` 10, `a` 25, `b` 31 and `min` 25, it returns `{a=2, b=1}`.

~~~starter
import java.util.*;
import java.util.stream.*;

record Reading(String room, int temp) { }

static Map<String, Long> hotCounts(List<Reading> rs, int min) {
    return Map.of();
}
~~~
~~~check
import java.util.*;
List<Reading> rs = List.of(new Reading("a", 30), new Reading("b", 10), new Reading("a", 25), new Reading("b", 31));
Check.check("hotCounts(rs, 25)", Map.of("a", 2L, "b", 1L), () -> hotCounts(rs, 25));
Check.check("hotCounts(rs, 31): room a is left out", Map.of("b", 1L), () -> hotCounts(rs, 31));
Check.check("hotCounts(rs, 99)", Map.of(), () -> hotCounts(rs, 99));
Check.check("hotCounts([], 0)", Map.of(), () -> hotCounts(List.of(), 0));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Reading(String room, int temp) { }

static Map<String, Long> hotCounts(List<Reading> rs, int min) {
    return rs.stream()
             .filter(r -> r.temp() >= min)
             .collect(Collectors.groupingBy(r -> r.room(), Collectors.counting()));
}
~~~
```

## Step 4: Put it together: Tracks, with quiz rules

The last task is six methods on a music app's `Track` class. It has the same rules as a question from the course's practice quiz:

> Solve every method with lambdas and streams only: no loops and no local variables. Each method can be written as a single return statement, which you may break across lines.

*From PR4.4.* That question uses a `Flight` class. Here the class is `Track`. The rules mean each method is one pipeline: `return tracks.stream()...;`. If you reach for a `for` loop or a variable such as `int total = 0;`, look for the stage that does the same job: `filter`, `map`, `mapToInt`, `sum`, `reduce`, `distinct`, `flatMap`.

Two pointers. `mostPlayedTitle` picks a winner with `reduce`, then `map`, and a tie goes to the later track. `featuredInGenre` needs `flatMap`, since each track has a list of featured artists.

```exercise
title: Six track methods, quiz rules
file: src/main/java/practice/streams/Tracks.java
smoke: practice.streams.TracksSmokeTest
grade: practice.streams.TracksGradeTest
solution: solutions/Tracks.java
```

## Recap

- `reversed()` at the end of a comparator chain flips every rule before it.
- A lambda may read a local variable only if it never changes. Let the pipeline return the answer (`count()`, `sum()`, `collect`) instead of changing a variable.
- Stage order changes the answer: `sorted` before `limit` finds the top; `limit` before `sorted` sorts only the first few.
- `reduce` with an identity returns a plain value, and without one returns an `Optional`. In a `reduce` winner, `>` and `>=` decide who wins a tie.
- `groupingBy` makes a key only for groups that exist, so a missing key gives `null`.
