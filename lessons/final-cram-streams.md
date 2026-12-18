# Cram 1: lambdas and streams

This page is the short version of Module 3's Lambdas and Streams units: just what Quiz 4 tests, and the traps it uses. About 25 minutes. Read a section, do its check, move on.

## Lambdas in 2 minutes

A **lambda** is a method with no name that you can pass around like a value.

```java
x -> x * 2                       // one parameter, gives back x * 2
(a, b) -> a + b                  // two parameters
s -> { int n = s.length(); return n * n; }  // braces need return
```

Its type is a **functional interface**: an interface with exactly one abstract method. The ones the quiz uses:

| Interface | Method | Takes → gives | Example |
|---|---|---|---|
| `Predicate<T>` | `test` | T → boolean | `p -> p.getGoals() > 3` |
| `Function<T, R>` | `apply` | T → R | `p -> p.getName()` |
| `Consumer<T>` | `accept` | T → nothing | `s -> System.out.println(s)` |
| `Supplier<T>` | `get` | nothing → T | `() -> new ArrayList<>()` |
| `Comparator<T>` | `compare` | T, T → int | `(a, b) -> a.getGoals() - b.getGoals()` |

Two rules that show up on quizzes:

- A lambda can use a local variable from outside only if that variable is never reassigned (**effectively final**). Changing the object it points to is allowed.
- A **method reference** is a short lambda that only calls one method: `Player::getName` is `p -> p.getName()`; `System.out::println` is `x -> System.out.println(x)`.

Comparators: `a - b` sorts small first, `b - a` big first. `Comparator.comparing(Player::getGoals).reversed().thenComparing(Player::getName)` means most goals first, ties by name A to Z.

```quiz
Which of these compile?

~~~java
int limit = 3;
List<String> names = new ArrayList<>();
Predicate<Integer> big = x -> x > limit;          // A
Runnable add = () -> names.add("x");              // B
int count = 0;
Runnable inc = () -> count++;                      // C
~~~
- [x] A
- [x] B
- [ ] C :: `count++` reassigns `count`, so `count` is not effectively final. Lambdas can't reassign outside locals.
> A only reads `limit`. B changes the list object but never reassigns the variable `names`, which is allowed. C reassigns `count`, so it does not compile.
```

## A pipeline: source, middle steps, one end

```java
List<String> top = players.stream()  // source
    .filter(p -> p.getGoals() >= 3)   // intermediate: keep some
    .map(Player::getName)             // intermediate: each -> its name
    .sorted()                         // intermediate
    .toList();                        // terminal: ends it
```

- **Intermediate** operations (`filter`, `map`, `sorted`, `distinct`, `limit`, `flatMap`) each return a new stream.
- The **terminal** operation (`toList`, `collect`, `count`, `forEach`, `reduce`, `sum`, `max`, `findFirst`, `anyMatch`) ends the pipeline. A stream can be used once; after the terminal operation you need a new `.stream()`.
- Each lambda gets whatever the step before it produced. After `.map(Player::getName)` the elements are `String`s, so a later `p.getGoals()` does not compile.
- **Lazy:** nothing runs until the terminal operation. Each element goes through all steps before the next element starts, and `findFirst` / `limit` can stop early. The exception is `sorted`: it has to collect every element before it can pass the smallest one on.
- Order matters: `.filter(f).limit(2)` (first 2 that pass) is not `.limit(2).filter(f)` (of the first 2, the ones that pass).

```quiz
How many times does this print `checking`?

~~~java
List<Integer> nums = List.of(5, 8, 12, 3, 20);
Optional<Integer> r = nums.stream()
    .filter(n -> { System.out.println("checking"); return n > 10; })
    .findFirst();
~~~
= 3
hint: Streams are lazy: elements go one at a time, and findFirst stops as soon as it has an answer.
> Elements go through one at a time. 5 fails, 8 fails, 12 passes, and `findFirst` has its answer, so 3 and 20 are never checked.
```

## Numbers, Optional, reduce

- A `Stream<Integer>` has no `sum()`. Use `mapToInt(Player::getGoals).sum()`. The sum of nothing is `0`.
- `max(comparator)`, `min`, `findFirst`, and `reduce(f)` without a start value return an **`Optional`**: a box holding one value or nothing (for an empty stream). Open it with `orElse(fallback)`. A bare `get()` on an empty one throws. So `int r = nums.stream().reduce((a, b) -> a + b);` does **not** compile: it gives an `Optional<Integer>`, not an `int`.
- `IntStream.average()` returns `OptionalDouble`, `IntStream.max()` returns `OptionalInt`.
- `reduce(identity, (a, b) -> ...)`: `a` is the result so far, `b` is the next element, `identity` is the start and the answer for an empty stream (`0` for `+`, `1` for `*`). The function should be associative (grouping does not matter): `+`, `*`, `max` yes; `-` and `/` no.
- Ties: `max(cmp)` keeps the **first** of the tied elements. With `reduce((a, b) -> b.getGoals() >= a.getGoals() ? b : a)`, `>=` keeps the **last** tied one (it switches to `b` on a tie); `>` would keep the first.

```quiz
`players` is empty. What does each line give?

~~~java
int a = players.stream().mapToInt(Player::getGoals).sum();
Optional<Player> b = players.stream().max(Comparator.comparing(Player::getGoals));
int c = players.stream().map(Player::getGoals).reduce(0, (x, y) -> x + y);
~~~
- [x] `a` is 0, `b` is `Optional.empty`, `c` is 0
- [ ] `a` is 0, `b` is `null`, `c` is 0 :: `max` never returns null; an empty stream gives an empty Optional.
- [ ] `a` throws, `b` is `Optional.empty`, `c` is 0 :: The sum of no numbers is 0; it does not throw.
- [ ] `a` is 0, `b` throws `NoSuchElementException`, `c` is 0 :: Only calling `get()` on the empty Optional throws. `max` itself returns the empty box.
> `sum()` of nothing is 0. `max` returns an `Optional`, empty here. `reduce` with identity 0 returns the identity for an empty stream.
```

## Grouping and flatMap

```java
// team -> its players
Map<String, List<Player>> byTeam = players.stream()
    .collect(Collectors.groupingBy(Player::getTeam));

// team -> how many players (a Long)
Map<String, Long> countByTeam = players.stream()
    .collect(Collectors.groupingBy(Player::getTeam,
                                   Collectors.counting()));

// team -> total goals
Map<String, Integer> goalsByTeam = players.stream()
    .collect(Collectors.groupingBy(Player::getTeam,
                                   Collectors.summingInt(Player::getGoals)));
```

- The second argument says what to do with each group: `counting()` (gives `Long`), `summingInt(f)` (`Integer`), `averagingInt(f)` (`Double`), `maxBy(cmp)` (`Optional`).
- Biggest group: `countByTeam.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey)`.
- `flatMap`: when each element holds a list and you want one stream of all their items. `teams.stream().flatMap(t -> t.getPlayers().stream())` gives a stream of players; `map` would give a stream of lists.

```quiz
Each `Order` has `List<String> getItems()`. Which gives every item from every order, as one list?
- [x] `orders.stream().flatMap(o -> o.getItems().stream()).toList()`
- [ ] `orders.stream().map(o -> o.getItems()).toList()` :: That is a `List<List<String>>`: one list per order, not joined.
- [ ] `orders.stream().flatMap(o -> o.getItems()).toList()` :: `flatMap`'s lambda must return a stream, and `getItems()` is a list. Add `.stream()`.
> `flatMap`'s lambda returns a stream for each element, and `flatMap` joins those streams into one.
```

## The quiz's programming question

Quiz 4 has one workspace question where **every method must be a single stream pipeline**: no loops and no local variables, just one `return` statement per method. A checker flags rule breaks after the quiz and they are checked by hand, and you get a limited number of Save & Grade attempts. Recipe for each method:

1. What comes out? A list → end with `.toList()`. A number → `mapToInt(...).sum()` / `count()`. A "best one" → `max(cmp)` then `orElse`/`map`. A map → `collect(groupingBy(...))`. Yes/no → `anyMatch` / `allMatch`.
2. Work backwards: which `filter` and `map` steps get the elements into that shape?
3. If a compile error appears inside a lambda, every test fails. Get it compiling with a dummy return first, then fix one method at a time.

```code
title: Total goals of one team
Return the total goals of the players on team `team`, as one stream pipeline (no loops).
~~~starter
import java.util.*;

record Player(String name, String team, int goals) {}

static int teamGoals(List<Player> players, String team) {
    return 0;
}
~~~
~~~check
var ps = List.of(new Player("a", "red", 3), new Player("b", "blue", 5), new Player("c", "red", 4));
Check.check("teamGoals(ps, \"red\")", 7, () -> teamGoals(ps, "red"));
Check.check("teamGoals(ps, \"blue\")", 5, () -> teamGoals(ps, "blue"));
Check.check("teamGoals(ps, \"green\") (no such team)", 0, () -> teamGoals(ps, "green"));
~~~
~~~solution
import java.util.*;

record Player(String name, String team, int goals) {}

static int teamGoals(List<Player> players, String team) {
    return players.stream()
        .filter(p -> p.team().equals(team))
        .mapToInt(Player::goals)
        .sum();
}
~~~
hint: Keep only that team's players with filter, then turn each into its goals.
hint: A Stream<Integer> has no sum(); mapToInt gives an IntStream, which does.
```

## Recap

- Lambda = nameless method; its type is a one-method interface. Outside locals must be effectively final.
- Pipeline = source, intermediate steps, one terminal step. Lazy, one element at a time, single use.
- `mapToInt(...).sum()` for numbers; `max`/`min`/`findFirst`/`reduce(f)` give an `Optional`.
- `groupingBy(key)` gives a map of lists; add `counting()` or `summingInt(f)` for totals. `flatMap` joins inner lists.
