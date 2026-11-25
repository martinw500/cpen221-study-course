# reduce, Optional and flatMap

The last three stream tools. `reduce` combines a whole stream into one value (a sum, a max, a longest word). `Optional` is how Java says "there might be no answer". `flatMap` handles elements that each contain a list. After this lesson you can answer any stream question on the quiz.

**By the end of this lesson you can:**

- use both forms of `reduce`, and know which one returns an `Optional`
- explain why the `reduce` function must be associative
- use `reduce` or `max` with a comparator to pick a winner
- flatten lists inside elements with `flatMap`
- predict the output of mixed pipelines

```video
CwvlS3ViGFQ | map() vs flatMap() · Java Techie · 16 min
vKVzRbsMnTQ | Optionals · Coding with John · 16 min
```

## 1. reduce folds the stream into one value

`reduce` combines elements two at a time with a function you give it.

```java
int sum = nums.stream().reduce(0, (a, b) -> a + b);
```

For `nums = [1, 2, 3]` it computes `((0 + 1) + 2) + 3`. The `0` is the **identity**: the starting value, and the answer when the stream is empty.

The function must be **associative**: `(a + b) + c == a + (b + c)`. On a parallel stream the pieces are combined in an order you do not control. That is a precondition of `reduce`, not a style tip.

## 2. The two forms of reduce

Mixing these two up is the most common compile error in stream questions.

```java
int total = stream.reduce(0, (a, b) -> a + b);                 // with identity: returns T
Optional<Integer> maybeTotal = stream.reduce((a, b) -> a + b);  // no identity: returns Optional<T>
```

With no identity, an empty stream has no answer, so you get `Optional.empty()`. Assigning that to an `int` does not compile.

```quiz
Does this compile?

~~~java
int r = books.stream()
        .map(Book::getPages)
        .reduce((a, b) -> a + b);
~~~
- [ ] Yes
- [x] No
> `reduce` with no identity returns `Optional<Integer>`, and that is not an `int`. Use `reduce(0, (a, b) -> a + b)` or `mapToInt(Book::getPages).sum()`.
```

## 3. reduce can pick a winner

`reduce` does not have to add. It can keep one of the two elements:

```java
Optional<Book> longest = books.stream()
        .reduce((a, b) -> b.getPages() >= a.getPages() ? b : a);
```

`a` is the best so far, `b` is the next element. With `>=`, a tie goes to `b`, the later element. With `>`, a tie keeps `a`, the earlier one. Read the spec for which one wins.

Then use `map` on the `Optional` to get a field out without unwrapping it:

```java
Optional<String> title = longest.map(Book::getTitle);   // empty stays empty
```

### Another way to pick a winner: max with a Comparator

Streams have `max` and `min`, but on a `Stream<T>` they need a `Comparator` telling them how to compare. Both return `Optional<T>`.

```java
Optional<Book> mostPages = books.stream().max(Comparator.comparingInt(Book::getPages));
Optional<String> last  = words.stream().max(Comparator.naturalOrder());   // alphabetical
```

`.max()` with no argument does not compile on a `Stream<Book>`. On a tie, `max` makes no promise about which element wins, so when the spec says "the later one wins", use the `>=` reduce.

```quiz
`books` in order: Dune 5 stars, Emma 4, Neuromancer 5, Kindred 2. What does this return?

~~~java
books.stream()
    .reduce((a, b) -> b.getRating() >= a.getRating() ? b : a)
    .map(Book::getTitle)
~~~
- [ ] `Optional[Dune]`
- [x] `Optional[Neuromancer]`
- [ ] `Neuromancer`
- [ ] `Optional.empty`
> Dune and Neuromancer tie at 5. With `>=`, the later one (Neuromancer) replaces Dune. The result is still wrapped in an `Optional`.
```

```quiz
No book has genre "Mystery". What does this return?

~~~java
books.stream()
    .filter(b -> b.getGenre().equals("Mystery"))
    .map(Book::getPages)
    .reduce((a, b) -> a > b ? a : b)
~~~
- [ ] `0`
- [x] `Optional.empty`
- [ ] It throws `NoSuchElementException`
> The stream is empty and there is no identity, so `reduce` returns an empty `Optional`. Nothing throws until someone calls `.get()` on it.
```

## 4. Lecture example: the youngest author in a range

Find the minimum age of all female authors aged 25 to 50 (inclusive) in a library of books:

```java
Optional<Integer> minAge = library.stream()
        .map(Book::getAuthor)
        .filter(a -> a.getGender() == Gender.FEMALE)
        .map(Author::getAge)
        .filter(age -> age >= 25)
        .filter(age -> age <= 50)
        .reduce(Integer::min);
```

```quiz
Why does the lecture's `minAge` pipeline return an `Optional<Integer>` instead of an `int`?
- [x] Because there might be no female author aged 25 to 50, and then there is no minimum
- [ ] Because `Integer::min` returns an `Optional`
- [ ] Because `filter` always returns an `Optional`
> `reduce` without a starting value has nothing to return when the stream is empty, so it returns `Optional.empty()`. A sentinel like `Integer.MAX_VALUE` would look like a real age. `Integer::min` just returns an `int`, and `filter` returns a stream.
```

## 5. flatMap: lists inside elements

Say each track has a list of featured artists. `map` would give you a stream of lists, `Stream<List<String>>`. `flatMap` turns each element into a stream and joins those streams into one:

```java
tracks.stream()
      .flatMap(t -> t.getFeatures().stream())   // Stream<String>, in order
      .distinct()
      .toList();
```

```quiz
`a.getFeatures()` is `[Bea]`, `b.getFeatures()` is `[Ada, Cy]`, `c.getFeatures()` is `[Bea]`. What does `List.of(a, b, c).stream().flatMap(t -> t.getFeatures().stream()).distinct().toList()` return?
= Bea,Ada,Cy
> `flatMap` gives Bea, Ada, Cy, Bea in order. `distinct` keeps the first Bea.
```

## Review from earlier lessons

```quiz
Does this compile?

~~~java
List<String> r = tracks.stream()
        .map(Track::getTitle)
        .filter(t -> t.getPlays() > 0)
        .toList();
~~~
- [ ] Yes
- [x] No
> After `map(Track::getTitle)` the stream holds strings, so `t` is a `String`, which has no `getPlays()` (lesson: filter, map, sum, findFirst). Filter first, then map.
```

## 6. Warm-up: predict seven pipelines

In `Predict.java`, type what each pipeline returns as a string. Don't compute it with a stream; the test checks that you didn't. A failing test shows the real answer as `expected`. Before you copy it, re-read the pipeline and find the stage you got wrong.

```exercise
title: Predict seven pipelines
file: src/main/java/practice/streams/Predict.java
smoke: practice.streams.PredictSmokeTest
solution: solutions/Predict.java
```

## Recap

- `reduce(identity, op)` returns a plain value; the identity is the answer for an empty stream. `reduce(op)` returns an `Optional`.
- `op` must be associative: `(a op b) op c == a op (b op c)`.
- To pick a winner, use `reduce((a, b) -> better(a, b) ? a : b)`, or `max(comparator)`. Both return `Optional`.
- `Optional` means "maybe no answer". Use `orElse`, `isPresent`, `ifPresent`, `map`.
- `flatMap` turns each element into a stream and joins them all into one stream.

## Your turn: the quiz-shaped question

This one has the same rules as the real quiz: **no loops and no local variables**, one `return` per method. The `Track` class is given in `Track.java`; don't change it.

Two hints people need: `mostPlayedTitle` is the "pick a winner" `reduce` above, then `map`. `featuredInGenre` needs `flatMap`.

```exercise
title: Six track methods, quiz rules
file: src/main/java/practice/streams/Tracks.java
smoke: practice.streams.TracksSmokeTest
grade: practice.streams.TracksGradeTest
solution: solutions/Tracks.java
```

After this one passes, test yourself on the **Module 3 practice** page.
