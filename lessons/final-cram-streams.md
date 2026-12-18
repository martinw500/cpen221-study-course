# Cram 1: lambdas and streams

You learn this page by answering questions. Each section is a few lines of idea, then small questions that start easy and get closer to real Quiz 4 questions. If you get one wrong, read its explanation, then keep going: the next question checks the same idea again.

The examples use this `Player` type:

```java
record Player(String name, String team, int goals) {}
```

A **record** is a short way to write a class whose fields never change. That one line is the same as writing this out:

```java
final class Player {
    private final String name;
    private final String team;
    private final int goals;
    Player(String name, String team, int goals) { this.name = name; this.team = team; this.goals = goals; }
    String name() { return name; }     // getters are named after the field, no "get"
    String team() { return team; }
    int goals() { return goals; }
}
```

So `p.goals()` gives a player's goals. (Quiz 4 writes classes out in full with `getGoals()`; it works the same way.)

## Step 1: A lambda is a method with no name

A normal method has a name, parameters and a body:

```java
static int twice(int x) { return x * 2; }
```

A **lambda** is the same thing without the name and the types: parameters, an arrow `->`, then what it gives back.

```java
x -> x * 2                 // same as twice
(a, b) -> a + b            // two parameters need ( )
() -> "hi"                 // no parameters: empty ( )
x -> { int y = x * 2; return y; }   // a body in { } needs return
```

A lambda is a value: you can store it in a variable and call it later. The variable's type says how to call it; here, `Function` is called with `apply`:

```java
Function<Integer, Integer> f = x -> x * 2;
int r = f.apply(5);        // runs the lambda with x = 5, so r is 10
```

```quiz
What is `r`?

~~~java
Function<Integer, Integer> f = x -> x + 100;
int r = f.apply(7);
~~~
= 107
hint: apply(7) runs the lambda with x = 7.
> `apply(7)` runs the lambda body with `x = 7`: `7 + 100 = 107`.
```

```quiz
What is `r`?

~~~java
BiFunction<Integer, Integer, Integer> g = (a, b) -> a - b;
int r = g.apply(10, 3);
~~~
= 7
hint: The first value goes to a, the second to b.
> `a = 10`, `b = 3`, so `a - b = 7`. `BiFunction` is a function with two inputs.
```

```quiz
Which lambdas compile? Select all.
- [x] `x -> x * 2`
- [x] `x -> { return x * 2; }`
- [ ] `x -> { x * 2 }` :: With `{ }` you write statements, so you need `return x * 2;` (and the `;`).
- [ ] `x -> return x * 2` :: Without `{ }` you write only the value. `return` is only allowed inside braces.
> Two forms: `x -> value` (no braces, no return) or `x -> { statements; return value; }`.
```

```quiz
What does this print?

~~~java
Runnable r = () -> System.out.print("A");
System.out.print("B");
r.run();
r.run();
~~~
= BAA
hint: Making a lambda does not run it. The body runs each time run() is called.
> Line 1 only stores the code. `B` prints first, then each `r.run()` runs the body once: `BAA`.
```

## Step 2: The lambda's type: a functional interface

Every lambda is stored in a **functional interface**: an interface with exactly one method to fill in. The lambda becomes that method's body. These are the ones Quiz 4 uses; learn the "takes → gives" column:

| Interface | Call it with | Takes → gives | Example |
|---|---|---|---|
| `Predicate<T>` | `test` | one T → `boolean` | `p -> p.goals() > 3` |
| `Function<T, R>` | `apply` | one T → an R | `p -> p.name()` |
| `BiFunction<T, U, R>` | `apply` | T and U → an R | `(a, b) -> a + b` |
| `Consumer<T>` | `accept` | one T → nothing | `s -> System.out.println(s)` |
| `Supplier<T>` | `get` | nothing → a T | `() -> new ArrayList<>()` |
| `Runnable` | `run` | nothing → nothing | `() -> System.out.println("hi")` |
| `Comparator<T>` | `compare` | two T's → `int` | `(a, b) -> a.goals() - b.goals()` |

```quiz
What is `b`?

~~~java
Predicate<String> longWord = s -> s.length() > 3;
boolean b = longWord.test("cat");
~~~
- [ ] `true` :: `"cat"` has length 3, and `3 > 3` is false.
- [x] `false`
> `test("cat")` runs the body with `s = "cat"`: `3 > 3` is `false`.
```

```quiz
`() -> "hello"` takes nothing and gives a `String`. Which type can hold it?
- [x] `Supplier<String>`
- [ ] `Consumer<String>` :: A Consumer takes a value and gives nothing back. This lambda takes nothing.
- [ ] `Predicate<String>` :: A Predicate takes a value and gives a boolean.
- [ ] `Function<String, String>` :: A Function takes one value. This lambda has no parameters.
> Takes nothing, gives a value: `Supplier`. You get the value with `get()`.
```

```quiz
`s -> System.out.println(s)` takes a `String` and gives nothing back. Which type can hold it?
- [x] `Consumer<String>`
- [ ] `Supplier<String>` :: A Supplier takes nothing. This lambda takes `s`.
- [ ] `Function<String, String>` :: A Function must give a value back; `println` gives nothing.
> Takes a value, gives nothing: `Consumer`, called with `accept`.
```

## Step 3: Outside variables must be effectively final

A lambda may use a local variable from outside it only if that variable is **effectively final**: it is never reassigned anywhere (no `x = ...` after its first value, no `x++`). Changing the **object** a variable points to is fine, because the variable itself still points to the same object.

```quiz
Which of these compile? Select all.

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

```quiz
Does this compile?

~~~java
String who = "Kim";
who = "Lee";
Supplier<String> s = () -> who;
~~~
- [ ] Yes, the lambda only reads `who` :: Reading is not enough: `who` must never be reassigned anywhere, and line 2 reassigns it.
- [x] No
> `who` is reassigned on line 2, so it is not effectively final, even though the lambda only reads it and the reassignment comes before the lambda.
```

## Step 4: Method references

A **method reference** is a shorter way to write a lambda that only calls one method. `Class::method` or `object::method`:

| Method reference | Same lambda |
|---|---|
| `Player::name` | `p -> p.name()` |
| `String::length` | `s -> s.length()` |
| `Integer::max` | `(a, b) -> Integer.max(a, b)` |
| `System.out::println` | `x -> System.out.println(x)` |

```quiz
Which lambda is the same as `String::toUpperCase`?
- [x] `s -> s.toUpperCase()`
- [ ] `() -> String.toUpperCase()` :: `toUpperCase` needs a string to work on, so the lambda takes one parameter, `s`.
- [ ] `s -> String.toUpperCase(s)` :: `toUpperCase` is called on the string (`s.toUpperCase()`), not given the string as an argument.
> `Type::method` where `method` is called on the object becomes `x -> x.method()`.
```

## Step 5: Comparators: who goes first

A **comparator** decides the order for sorting. `compare(a, b)` returns a negative number if `a` goes first, a positive number if `b` goes first, and `0` for a tie.

- `(a, b) -> a - b`: small first.
- `(a, b) -> b - a`: big first.
- `Comparator.comparing(Player::goals)`: fewest goals first. `.reversed()` flips it. `.thenComparing(Player::name)` breaks ties by name, A to Z.

```quiz
What does this print?

~~~java
List<Integer> nums = new ArrayList<>(List.of(3, 1, 2));
nums.sort((a, b) -> b - a);
System.out.println(nums);
~~~
= [3, 2, 1]
= 3, 2, 1
hint: b - a puts the bigger number first.
> `b - a` is positive when `b` is bigger, which puts `b` first: big first, `[3, 2, 1]`.
```

```quiz
In what order are the names after the sort?

~~~java
record Player(String name, String team, int goals) {}
List<Player> ps = new ArrayList<>(List.of(
    new Player("Bo", "red", 5), new Player("Cy", "blue", 9), new Player("Al", "red", 5)));
ps.sort(Comparator.comparing(Player::goals).reversed().thenComparing(Player::name));
~~~
- [x] Cy, Al, Bo
- [ ] Cy, Bo, Al :: Bo and Al tie on 5 goals, and the tie-break `thenComparing(Player::name)` puts them A to Z: Al before Bo.
- [ ] Al, Bo, Cy :: That is by name only. The first rule is goals, reversed: most goals first.
- [ ] Bo, Al, Cy :: That is fewest goals first. `.reversed()` makes it most goals first.
> Most goals first (`reversed`), so Cy (9) leads. Al and Bo tie on 5, and the name tie-break puts Al first.
```

## Step 6: A stream pipeline

A **stream** is a way to run steps over every element of a list without writing a loop. A **pipeline** has three parts:

```java
List<String> top = players.stream()   // 1. source: the elements, one at a time
    .filter(p -> p.goals() >= 3)      // 2. intermediate step: keep the ones where this is true
    .map(Player::name)                // 2. intermediate step: turn each one into something else
    .toList();                        // 3. terminal step: ends it and gives the result
```

- **Intermediate** steps give back another stream: `filter` (keep some), `map` (change each), `sorted`, `distinct` (drop repeats), `limit(n)` (only the first n), `flatMap`.
- The **terminal** step ends the pipeline and gives a result: `toList`, `count`, `sum`, `max`, `min`, `findFirst`, `anyMatch`, `allMatch`, `reduce`, `collect`, `forEach`.

```quiz
What does this give?

~~~java
List.of(1, 2, 3, 4, 5).stream().filter(x -> x % 2 == 1).toList()
~~~
= [1, 3, 5]
= 1, 3, 5
hint: filter keeps the elements where the lambda gives true. x % 2 == 1 means x is odd.
> `filter` keeps the odd ones: `[1, 3, 5]`.
```

```quiz
What does this give?

~~~java
List.of(1, 2, 3).stream().map(x -> x * 10).toList()
~~~
= [10, 20, 30]
= 10, 20, 30
hint: map replaces each element with what the lambda gives back.
> `map` turns each `x` into `x * 10`.
```

```quiz
What does this give?

~~~java
List.of(1, 2, 3, 4).stream().filter(x -> x > 2).map(x -> x * x).toList()
~~~
= [9, 16]
= 9, 16
hint: First filter keeps 3 and 4. Then map squares what is left.
> `filter` keeps `3, 4`; `map` squares them: `[9, 16]`.
```

```quiz
What does this give?

~~~java
List.of("hi", "hello", "yo").stream().map(String::length).toList()
~~~
= [2, 5, 2]
= 2, 5, 2
hint: String::length is s -> s.length(). The type changes from String to Integer, and that is fine.
> Each string becomes its length. `map` can change the element type.
```

```quiz
What does this give?

~~~java
List.of(3, 1, 3, 2).stream().distinct().sorted().toList()
~~~
= [1, 2, 3]
= 1, 2, 3
hint: distinct drops repeats; sorted puts them small to large.
> `distinct` leaves `3, 1, 2`; `sorted` gives `[1, 2, 3]`.
```

```quiz
`nums` is `List.of(1, 3, 5)`. What are `a` and `b`?

~~~java
boolean a = nums.stream().allMatch(x -> x % 2 == 1);
boolean b = nums.stream().anyMatch(x -> x > 4);
~~~
- [x] `a` is true, `b` is true
- [ ] `a` is true, `b` is false :: `anyMatch` needs just one element to pass, and 5 > 4.
- [ ] `a` is false, `b` is true :: `allMatch` checks every element is odd: 1, 3 and 5 all are.
> `allMatch`: every element passes (all odd: yes). `anyMatch`: at least one passes (5 > 4: yes).
```

```quiz
Which are **terminal** steps (they end the pipeline)? Select all.
- [x] `toList()`
- [x] `count()`
- [x] `anyMatch(...)`
- [ ] `filter(...)` :: `filter` gives back another stream, so it is intermediate.
- [ ] `sorted()` :: `sorted` gives back another stream, so it is intermediate.
- [ ] `map(...)` :: `map` gives back another stream, so it is intermediate.
> Terminal steps give a result that is not a stream (a list, a number, a boolean). After one, the pipeline is over.
```

## Step 7: Each step sees what the step before made

Each lambda gets whatever the previous step produced. After `.map(Player::name)` the elements are `String`s, not `Player`s. And a stream is used up by its terminal step: to run another pipeline, call `.stream()` again.

```quiz
Does this compile?

~~~java
record Player(String name, String team, int goals) {}
List<String> r = players.stream()
    .map(Player::name)
    .filter(p -> p.goals() > 3)
    .toList();
~~~
- [ ] Yes :: After `.map(Player::name)` each element is a `String`, and a `String` has no `goals()`.
- [x] No
> Swap the steps: `filter` on the players first, then `map` to names.
```

```quiz
What happens?

~~~java
Stream<Integer> s = List.of(1, 2, 3).stream();
long n = s.count();
List<Integer> l = s.toList();
~~~
- [x] It compiles, then throws `IllegalStateException` on line 3.
- [ ] `l` is `[1, 2, 3]` :: A stream can be used once. `count()` used it up.
- [ ] It does not compile. :: The compiler does not track whether a stream was used; it fails when it runs.
> A stream is single use. The terminal `count()` closed it, so `toList()` throws. Call `List.of(1, 2, 3).stream()` again for a second pipeline.
```

## Step 8: Lazy, one element at a time

A pipeline is **lazy**: nothing runs until the terminal step asks for elements. Then each element goes through all the steps before the next element starts, and `findFirst` / `limit` can stop early. The exception is `sorted`, which has to see every element before it can pass the smallest one on.

```quiz
How many lines does this print?

~~~java
List.of(1, 2, 3).stream().map(x -> { System.out.println(x); return x; });
~~~
= 0
hint: Is there a terminal step?
> No terminal step, so nothing ever asks for elements and the lambda never runs.
```

```quiz
What does this print?

~~~java
List.of(1, 2).stream()
    .map(x -> { System.out.print("m" + x + " "); return x; })
    .filter(x -> { System.out.print("f" + x + " "); return true; })
    .toList();
~~~
= m1 f1 m2 f2
hint: Element 1 goes through map and filter before element 2 starts.
> One element at a time through all the steps: `m1 f1 m2 f2`, not `m1 m2 f1 f2`.
```

```quiz
How many times does this print `checking`?

~~~java
List<Integer> nums = List.of(5, 8, 12, 3, 20);
Optional<Integer> r = nums.stream()
    .filter(n -> { System.out.println("checking"); return n > 10; })
    .findFirst();
~~~
= 3
hint: Elements go one at a time, and findFirst stops as soon as it has an answer.
> 5 fails, 8 fails, 12 passes, and `findFirst` has its answer, so 3 and 20 are never checked.
```

```quiz
What do `a` and `b` give?

~~~java
List<Integer> nums = List.of(1, 2, 3, 4, 5, 6);
List<Integer> a = nums.stream().filter(x -> x % 2 == 0).limit(2).toList();
List<Integer> b = nums.stream().limit(2).filter(x -> x % 2 == 0).toList();
~~~
- [x] `a` is `[2, 4]`, `b` is `[2]`
- [ ] both are `[2, 4]` :: In `b`, `limit(2)` comes first and keeps only `1, 2`; then `filter` keeps `2`.
- [ ] `a` is `[2]`, `b` is `[2, 4]` :: Read the steps in order: `a` filters first, then takes 2 of the evens.
> Order matters. `a`: the first 2 even numbers. `b`: of the first 2 numbers, the even ones.
```

## Step 9: Numbers and Optional

- A `Stream<Integer>` has no `sum()`. `mapToInt(...)` turns it into an `IntStream`, which has `sum()`, `max()`, `average()`. The sum of nothing is `0`.
- `max`, `min`, `findFirst` give an **`Optional`**: a box that holds one value, or nothing if the stream was empty. It prints as `Optional[9]` or `Optional.empty`. Get the value out with `orElse(fallback)`. A bare `get()` on an empty box throws.

```quiz
`nums` is a `List<Integer>`. Which give the total as an `int`? Select all.
- [x] `int t = nums.stream().mapToInt(x -> x).sum();`
- [ ] `int t = nums.stream().sum();` :: A `Stream<Integer>` has no `sum()`. Only `IntStream` does.
- [x] `int t = nums.stream().reduce(0, (a, b) -> a + b);`
- [ ] `int t = nums.stream().reduce((a, b) -> a + b);` :: Without a start value, `reduce` gives an `Optional<Integer>`, which can't go into an `int`.
> `mapToInt(...).sum()` or `reduce` with a start value. Step 10 explains `reduce`.
```

```quiz
What does this print?

~~~java
System.out.println(List.of(4, 9, 2).stream().max(Comparator.naturalOrder()));
~~~
= Optional[9]
hint: max gives an Optional, and an Optional prints with its value inside [ ].
> `max` gives `Optional[9]`, a box with 9 in it. `.orElse(...)` would give the plain `9`.
```

```quiz
What is `m`?

~~~java
List<Integer> none = List.of();
int m = none.stream().max(Comparator.naturalOrder()).orElse(-1);
~~~
= -1
hint: An empty stream has no max, so the Optional is empty. What does orElse do then?
> The box is empty, so `orElse(-1)` gives the fallback, `-1`.
```

## Step 10: reduce

`reduce(start, (a, b) -> ...)` folds the whole stream into one value. `a` is the result so far (it begins as `start`), `b` is the next element. It is this loop written as a stream:

```java
int a = start;
for (int b : list) a = (lambda body using a and b);
```

`start` is also the answer for an empty stream. Use `0` for `+` and `1` for `*`. `reduce` without a start value gives an `Optional`, empty for an empty stream.

```quiz
What is `r`?

~~~java
int r = List.of(1, 2, 3, 4).stream().reduce(1, (a, b) -> a * b);
~~~
= 24
hint: Start at a = 1, then a = a * b for b = 1, 2, 3, 4.
> 1·1 = 1, 1·2 = 2, 2·3 = 6, 6·4 = 24.
```

```quiz
What is `r`?

~~~java
int r = List.of(1, 2, 3).stream().reduce(10, (a, b) -> a + b);
~~~
= 16
hint: The start value is where a begins, so it is added in too.
> Start at 10, then add 1, 2, 3: `16`. That's why the start for `+` must be 0.
```

```quiz
`players` is empty. What does each line give?

~~~java
record Player(String name, String team, int goals) {}
int a = players.stream().mapToInt(Player::goals).sum();
Optional<Player> b = players.stream().max(Comparator.comparing(Player::goals));
int c = players.stream().map(Player::goals).reduce(0, (x, y) -> x + y);
~~~
- [x] `a` is 0, `b` is `Optional.empty`, `c` is 0
- [ ] `a` is 0, `b` is `null`, `c` is 0 :: `max` never returns null; an empty stream gives an empty Optional.
- [ ] `a` throws, `b` is `Optional.empty`, `c` is 0 :: The sum of no numbers is 0; it does not throw.
- [ ] `a` is 0, `b` throws `NoSuchElementException`, `c` is 0 :: Only calling `get()` on the empty Optional throws. `max` itself returns the empty box.
> `sum()` of nothing is 0. `max` gives an `Optional`, empty here. `reduce` with start 0 gives the start for an empty stream.
```

```quiz
Al and Bo both have 5 goals, and Al comes first in the list. Who do `x` and `y` give?

~~~java
record Player(String name, String team, int goals) {}
List<Player> ps = List.of(new Player("Al", "red", 5), new Player("Bo", "red", 5));
Player x = ps.stream().max(Comparator.comparing(Player::goals)).get();
Player y = ps.stream().reduce((a, b) -> b.goals() >= a.goals() ? b : a).get();
~~~
- [x] `x` is Al, `y` is Bo
- [ ] both are Al :: In `y`, `>=` is true on a tie, so it switches to `b`, the later one.
- [ ] both are Bo :: `max` keeps the first of tied elements.
> `max` keeps the first on a tie. In the `reduce`, `cond ? b : a` picks `b` when `cond` is true, and `>=` is true on a tie, so the later one wins. With `>` it would keep the first.
```

## Step 11: Grouping and flatMap

`collect(Collectors.groupingBy(f))` sorts the elements into a **map**: `f` gives each element's key, and each key maps to the list of elements with that key. A second argument says what to keep for each group instead of the list:

```java
players.stream().collect(Collectors.groupingBy(Player::team));
// {red=[...red players...], blue=[...]}             Map<String, List<Player>>
players.stream().collect(Collectors.groupingBy(Player::team, Collectors.counting()));
// {red=2, blue=1}                                    Map<String, Long>   (counting gives Long)
players.stream().collect(Collectors.groupingBy(Player::team, Collectors.summingInt(Player::goals)));
// {red=7, blue=5}                                    Map<String, Integer>
```

`flatMap` is for when each element holds a list and you want one stream of all the items inside. Its lambda gives a **stream** for each element, and `flatMap` joins them.

```quiz
What map does this make (the order of the keys doesn't matter)?

~~~java
List.of("hi", "yo", "hey").stream().collect(Collectors.groupingBy(String::length))
~~~
- [x] `{2=[hi, yo], 3=[hey]}`
- [ ] `{2=2, 3=1}` :: That would be with `Collectors.counting()` as a second argument. Without it, each key maps to the list of elements.
- [ ] `{hi=2, yo=2, hey=3}` :: The key is what the lambda gives (the length), not the element.
> The key is the length. Each key maps to the list of strings with that length.
```

```quiz
`ps` holds red with 3 goals, blue with 5, red with 4. What is `m.get("red")`?

~~~java
record Player(String name, String team, int goals) {}
Map<String, Integer> m = ps.stream()
    .collect(Collectors.groupingBy(Player::team, Collectors.summingInt(Player::goals)));
~~~
= 7
hint: summingInt adds up the goals within each group.
> Red's goals are 3 and 4, so `7`. With `counting()` instead it would be `2` (two red players).
```

```quiz
Which declaration compiles?

~~~java
??? m = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
~~~
- [x] `Map<Integer, Long>`
- [ ] `Map<Integer, Integer>` :: `counting()` gives a `Long`, not an `Integer`.
- [ ] `Map<String, Long>` :: The key is what `String::length` gives: an `Integer`.
> Key type = what the key lambda gives (`Integer`), value type = what `counting()` gives (`Long`).
```

```quiz
What is `n`?

~~~java
List<List<Integer>> lists = List.of(List.of(1, 2), List.of(3));
long n = lists.stream().flatMap(l -> l.stream()).count();
~~~
= 3
hint: flatMap joins the inner lists into one stream: 1, 2, 3.
> `flatMap` gives one stream `1, 2, 3`, so 3. With `map(l -> l)` instead you would count the 2 inner lists.
```

```quiz
Each `Order` has `List<String> getItems()`. Which gives every item from every order, as one list?
- [x] `orders.stream().flatMap(o -> o.getItems().stream()).toList()`
- [ ] `orders.stream().map(o -> o.getItems()).toList()` :: That is a `List<List<String>>`: one list per order, not joined.
- [ ] `orders.stream().flatMap(o -> o.getItems()).toList()` :: `flatMap`'s lambda must give a stream, and `getItems()` is a list. Add `.stream()`.
> `flatMap`'s lambda gives a stream for each element, and `flatMap` joins those streams into one.
```

## Step 12: The quiz's programming question

Quiz 4 has one workspace question where **every method must be a single stream pipeline**: no loops and no local variables, just one `return` statement per method. A checker flags rule breaks after the quiz and they are checked by hand, and you get a limited number of Save & Grade attempts. Recipe for each method:

1. What comes out? A list → end with `.toList()`. A number → `mapToInt(...).sum()` or `count()`. A "best one" → `max(cmp)` then `orElse`. A map → `collect(groupingBy(...))`. Yes/no → `anyMatch` / `allMatch`.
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

```code
title: Names of the top scorers
Return the names of the players with at least `min` goals, in alphabetical order, as one stream pipeline.
~~~starter
import java.util.*;

record Player(String name, String team, int goals) {}

static List<String> scorers(List<Player> players, int min) {
    return List.of();
}
~~~
~~~check
var ps = List.of(new Player("Kim", "red", 3), new Player("Ana", "blue", 5), new Player("Lee", "red", 1));
Check.check("scorers(ps, 3)", List.of("Ana", "Kim"), () -> scorers(ps, 3));
Check.check("scorers(ps, 0)", List.of("Ana", "Kim", "Lee"), () -> scorers(ps, 0));
Check.check("scorers(ps, 9)", List.of(), () -> scorers(ps, 9));
~~~
~~~solution
import java.util.*;

record Player(String name, String team, int goals) {}

static List<String> scorers(List<Player> players, int min) {
    return players.stream()
        .filter(p -> p.goals() >= min)
        .map(Player::name)
        .sorted()
        .toList();
}
~~~
hint: filter on goals first, while the elements are still players.
hint: Then map to the name, sort, and end with toList().
```

```code
title: Players per team
Return a map from each team to how many players it has, as one stream pipeline.
~~~starter
import java.util.*;
import java.util.stream.*;

record Player(String name, String team, int goals) {}

static Map<String, Long> teamSizes(List<Player> players) {
    return Map.of();
}
~~~
~~~check
var ps = List.of(new Player("Kim", "red", 3), new Player("Ana", "blue", 5), new Player("Lee", "red", 1));
Check.check("teamSizes(ps)", Map.of("red", 2L, "blue", 1L), () -> teamSizes(ps));
Check.check("teamSizes([])", Map.of(), () -> teamSizes(List.of()));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record Player(String name, String team, int goals) {}

static Map<String, Long> teamSizes(List<Player> players) {
    return players.stream()
        .collect(Collectors.groupingBy(Player::team, Collectors.counting()));
}
~~~
hint: groupingBy with the team as the key.
hint: Add Collectors.counting() as the second argument to get a Long count per team.
```

## Recap

- Lambda = method with no name: `x -> value` or `x -> { ...; return value; }`. It runs only when called.
- Its type is a one-method interface: `Predicate` (to boolean), `Function` (to a value), `Consumer` (to nothing), `Supplier` (from nothing), `Comparator` (two to an int). Outside locals must be effectively final.
- Pipeline = source, intermediate steps (`filter`, `map`, `sorted`, `distinct`, `limit`), one terminal step. Lazy, one element at a time, single use.
- `mapToInt(...).sum()` for totals; `max`/`min`/`findFirst`/`reduce(f)` give an `Optional`; `reduce(start, f)` starts at `start`.
- `groupingBy(key)` gives a map of lists; add `counting()` (a `Long`) or `summingInt(f)`. `flatMap` joins inner lists.
