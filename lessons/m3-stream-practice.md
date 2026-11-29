# Course practice: streams

This page is practice for the Streams unit: what a pipeline returns, whether it compiles, which pipeline does a job, and a few jobs to write. Most questions come from the course's own practice sets. Each one says where it is from. A question marked *new* was written for this page.

## Part 1: PR4.1, what does it return?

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

## Part 2: PR4.1, does it compile?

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

## Part 3: Lab 8, which pipeline does the job?

Lab 8 builds reports on TikTok videos. These two questions give several pipelines and ask which ones do the job, and more than one may be right. A video has these getters: `getVideoId()`, `getUploader()`, `getLikes()`, `getShares()`, `getComments()`, `getViews()` and `getUploadTime()`.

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
- [ ] C :: It does not compile. In `Comparator.comparingInt(v -> ...).reversed()` the compiler has no target type to learn from, so `v` is an `Object`, and `Object` has no `getLikes()`. Even with that fixed, it changes the identity list inside `reduce`, which breaks the rule that lambdas must not change outside state.
- [x] D
- [ ] E :: It sorts by likes first, and uses shares and comments only to break ties. That is not engagement: a video with 5 likes and 100 shares would rank below one with 6 likes and no shares, although its likes + shares + comments is far larger.

> Engagement is the **sum** likes + shares + comments, and a ranking puts the highest first. Only D does both: it compares by the sum, breaks ties by views, and `reversed()` flips the whole order so the top video comes first. A uses the sum but has no `reversed()`, so it lists the least engaging video first. B and E compare other things. C fails to compile: with no declared type for `v`, a lambda followed by `.reversed()` cannot see that `v` is a `TikTokVideo` (writing `(TikTokVideo v) -> ...`, as D does, fixes that part).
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

> Count the videos per uploader with `groupingBy(..., counting())`, then pick the entry with the biggest count. C sorts the entries from biggest to smallest value (`reverseOrder()`) and takes the first. D is the `reduce` winner pattern from this unit: keep the entry with the larger count. E uses `Collectors.maxBy`, the collector form of `max`. A answers a different question (most likes), and B picks the smallest count.
```

## Part 4: From the textbook, explain a pipeline

*From the textbook (Functions, Streams, and Data Transformations, 10.10, exercises 1 and 3).* The text after *Exercise 1.* and *Exercise 3.* is quoted from the textbook. The `ArrivalObservation` record and the `forEach` code come from the same chapter's examples (10.1 and 10.4). Added for this page: the method names, the test data, and the decision about incomplete routes (it matches the chapter's own `meanDelayByRoute` contract). Each observation records a route, a delay in minutes, and whether it is complete:

```java
record ArrivalObservation(String route, int delayMinutes, boolean complete) { }
```

```code
title: Late routes
hint: Throw away the incomplete observations first. Then group by route and average the delays.
hint: `filter(o -> o.complete())`, then `collect(Collectors.groupingBy(o -> o.route(), Collectors.averagingInt(o -> o.delayMinutes())))`.
hint: Then stream the entries: `.entrySet().stream().filter(e -> e.getValue() > 5).map(e -> e.getKey()).sorted().toList()`.
*Exercise 1.* Produce the identifiers of routes whose mean delay exceeds five minutes, sorted alphabetically. Decide whether a route with only incomplete observations appears.

Decision for this page: incomplete observations are ignored, so a route that has only incomplete observations does not appear. Write it as `static List<String> lateRoutes(List<ArrivalObservation> observations)`. "Exceeds five" means strictly more than 5.

~~~starter
import java.util.*;
import java.util.stream.*;

record ArrivalObservation(String route, int delayMinutes, boolean complete) { }

static List<String> lateRoutes(List<ArrivalObservation> observations) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<ArrivalObservation> obs = List.of(
    new ArrivalObservation("R4", 3, true), new ArrivalObservation("R9", 8, true), new ArrivalObservation("A2", 6, true),
    new ArrivalObservation("R4", 5, true), new ArrivalObservation("B7", 50, false), new ArrivalObservation("A2", 7, true),
    new ArrivalObservation("R9", 99, false), new ArrivalObservation("C5", 5, true));
Check.check("lateRoutes(obs)", List.of("A2", "R9"), () -> lateRoutes(obs));
Check.check("lateRoutes([])", List.of(), () -> lateRoutes(List.of()));
Check.check("lateRoutes(only incomplete observations)", List.of(), () -> lateRoutes(List.of(new ArrivalObservation("B7", 50, false))));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record ArrivalObservation(String route, int delayMinutes, boolean complete) { }

static List<String> lateRoutes(List<ArrivalObservation> observations) {
    return observations.stream()
            .filter(o -> o.complete())
            .collect(Collectors.groupingBy(o -> o.route(), Collectors.averagingInt(o -> o.delayMinutes())))
            .entrySet().stream()
            .filter(e -> e.getValue() > 5)
            .map(e -> e.getKey())
            .sorted()
            .toList();
}
~~~
```

*Exercise 3.* Replace an external mutable list used by `forEach` with a collector. State whether the returned list is mutable.

The textbook's example collects the route names of the complete observations this way:

```java
List<String> routes = new ArrayList<>();
observations.stream()
        .filter(ArrivalObservation::complete)
        .forEach(observation -> routes.add(observation.route()));
```

```code
title: Replace the forEach
hint: The pipeline already has a `filter`. What does the `forEach` do that a `map` and a collector would do?
hint: `map(o -> o.route())` gives the names. End the pipeline with `toList()`, so there is no `routes` list.
hint: `return observations.stream().filter(o -> o.complete()).map(o -> o.route()).toList();`
Write `static List<String> completeRoutes(List<ArrivalObservation> observations)`. It returns the route of each complete observation, in order, using a pipeline that does not change any outside list.

~~~starter
import java.util.*;
import java.util.stream.*;

record ArrivalObservation(String route, int delayMinutes, boolean complete) { }

static List<String> completeRoutes(List<ArrivalObservation> observations) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<ArrivalObservation> obs = List.of(new ArrivalObservation("R4", 3, true), new ArrivalObservation("B7", 50, false), new ArrivalObservation("A2", 6, true), new ArrivalObservation("R4", 5, true));
Check.check("completeRoutes(obs)", List.of("R4", "A2", "R4"), () -> completeRoutes(obs));
Check.check("completeRoutes([])", List.of(), () -> completeRoutes(List.of()));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

record ArrivalObservation(String route, int delayMinutes, boolean complete) { }

static List<String> completeRoutes(List<ArrivalObservation> observations) {
    return observations.stream().filter(o -> o.complete()).map(o -> o.route()).toList();
}
~~~
```

```quiz
*From the textbook, exercise 3 (the second half).* "State whether the returned list is mutable." Is the list returned by `completeRoutes` mutable (can it be changed) when the pipeline ends with `toList()`?

- [ ] Yes, you can call `add` on it as on any `ArrayList`. :: `toList()` returns an unmodifiable list, so `add` throws `UnsupportedOperationException`.
- [x] No, it is unmodifiable, and `add` throws `UnsupportedOperationException`.
- [ ] It depends on the list that `observations` came from. :: The result is a new list built by the pipeline. It does not share its type or its rules with the source.

> `Stream.toList()` returns an unmodifiable list. If a caller needs one it can change, the method must say so and build one on purpose, for example with `Collectors.toCollection(ArrayList::new)`. The collector version also removes the shared `routes` list that was a problem under `parallel()`.
```

## Part 5: One more

```quiz
*New.* Does this compile?

~~~java
Map<String, Integer> perTeam = players.stream()
        .collect(Collectors.groupingBy(Player::getTeam, Collectors.counting()));
~~~

- [ ] Yes :: `counting()` produces a `Long` for each group, not an `Integer`, so the map must have `Long` values.
- [x] No

> `Collectors.counting()` counts into a `Long`. The declared type must be `Map<String, Long>`. For `Integer` values you would use `summingInt(p -> 1)`, or declare `Map<String, Long>`.
```
