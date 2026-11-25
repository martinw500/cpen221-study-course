# filter, map, sum, findFirst

Now that you know how a pipeline runs, here are the operations you will use most. Most quiz stream questions are these four shapes, or two of them glued together.

**By the end of this lesson you can:**

- keep elements with `filter` and change them with `map`
- add up numbers with `mapToInt(...).sum()`, and know when you need `mapToInt`
- use `findFirst`, and handle the case where nothing is found
- write a map-filter pipeline for a question in words

```video
FH-FmcjEKnc | map, filter, reduce, sorted · Telusko · 9 min
```

```java
nums.stream().filter(n -> n % 2 == 0).toList();      // keep some
nums.stream().map(n -> n * 2).toList();              // change each
nums.stream().mapToInt(n -> n).sum();                // add them up
nums.stream().filter(n -> n > limit).findFirst();    // first match, maybe none
```


## 1. filter keeps, map changes

`filter` takes a `Predicate`: it keeps the elements where the lambda returns `true`. The type of the stream does not change.

`map` takes a `Function`: it turns each element into exactly one new element. The type of the stream can change.

```java
Stream<Book>    s1 = books.stream();
Stream<String>  s2 = s1.map(Book::getTitle);     // now strings
Stream<String>  s3 = s2.filter(t -> t.length() > 4);
```

After `map(Book::getTitle)` there are no books left in the stream, only strings. A later `b -> b.getPages()` does not compile. **A lambda's parameter is whatever the previous stage produced.**

```quiz
Does this compile?

~~~java
List<String> r = books.stream()
        .map(Book::getTitle)
        .filter(b -> b.getPages() > 100)
        .toList();
~~~
- [ ] Yes
- [x] No
> After `map(Book::getTitle)` the stream is `Stream<String>`, so `b` is a `String`. `String` has no `getPages()`. Swap the two stages and it compiles.
```

## 2. Numbers need mapToInt

`Stream<Integer>` has no `sum()`. Switch to an `IntStream` with `mapToInt`, which has `sum()`, `average()`, `max()` and `min()`.

```java
int total = books.stream().mapToInt(Book::getPages).sum();          // empty stream: 0
OptionalDouble avg = books.stream().mapToInt(Book::getPages).average(); // empty: OptionalDouble.empty()
```

`sum()` of nothing is 0, which makes sense. `average()` of nothing has no answer, so it returns an `OptionalDouble`.

```quiz
`nums = [4, 7, 10]`. What does `nums.stream().filter(n -> n > 5).mapToInt(n -> n).sum()` return?
= 17
> Keep 7 and 10, then add them.
```

## 3. findFirst can come back empty

`findFirst()` returns an `Optional<T>`: a box that holds one value or nothing. It stops at the first match, so it never looks at the rest of the stream.

```java
Optional<Integer> first = nums.stream().filter(n -> n > 100).findFirst();
first.isPresent();     // false if nothing matched
first.orElse(-1);      // the value, or -1 if empty
```

`findFirst` respects the list order. `findAny` is allowed to return any match, which can differ on a parallel stream.

```quiz
`nums = [3, 8, 1, 9]`. What does `nums.stream().filter(n -> n > 5).findFirst()` return?
- [ ] `9`
- [x] `Optional[8]`
- [ ] `8`
- [ ] `Optional[9]`
> `findFirst` returns an `Optional`, not a bare number. The first element over 5 in list order is 8.
```

## Review from earlier lessons

```quiz
Does this compile?

~~~java
int limit = 5;
limit = limit + 1;
List<Integer> big = nums.stream().filter(n -> n > limit).toList();
~~~
- [ ] Yes
- [x] No
> `limit` is reassigned on line 2, so it is not effectively final, and the lambda cannot use it (lesson: Lambdas). Without line 2 it compiles.
```

## Recap

- `filter(predicate)` keeps the elements where the lambda is true. The element type stays the same.
- `map(function)` turns each element into one new element. The type can change.
- To add up numbers, go to an `IntStream` with `mapToInt`, then `sum()`. `Stream<Integer>` has no `sum()`.
- `findFirst()` returns an `Optional`, because there may be no match. Use `orElse`, `isPresent`, or `map` on it; do not call `get()` blindly.

## Your turn

Write all four methods with one `return` each and no loops. The full grading tests check empty lists, negatives, and that `firstOver` is strictly greater than.

```exercise
title: The four shapes
file: src/main/java/practice/streams/Numbers.java
smoke: practice.streams.NumbersSmokeTest
grade: practice.streams.NumbersGradeTest
solution: solutions/Numbers.java
```
