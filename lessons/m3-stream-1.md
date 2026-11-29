# From loops to pipelines

```video
FH-FmcjEKnc | Map Filter Reduce Sorted in Java · Telusko · 9 min
```

By the end of this lesson you can read and write a stream pipeline that keeps some elements, changes each one, and gives back a list, and you know why a stream can be used only once.

## Step 1: A loop says how, a pipeline says what

You have used loops to go through a list. Behind a for-each loop sits an **iterator**: an object that remembers where you are in the list. Each call to `next()` hands you the next element and moves the position forward. That remembered position is its state, and you never see it.

A **stream** hides all of that. It is a pipeline that elements flow through. You do not write the loop, the counter or the empty result list. You only say what you want. Here is the same job both ways. It keeps the words longer than 4 letters:

```java
// as a loop
List<String> longWords = new ArrayList<>();
for (String w : words) {
    if (w.length() > 4) {
        longWords.add(w);
    }
}

// as a pipeline
List<String> longWords = words.stream()
                              .filter(w -> w.length() > 4)
                              .toList();
```

A pipeline has three parts:

- the **source**, `words.stream()`, which starts the flow;
- **intermediate operations** such as `filter`, which return another stream;
- one **terminal operation** such as `toList()`, which ends the pipeline and returns a result that is not a stream.

`filter` takes a `Predicate` (a lambda that returns `true` or `false`). It keeps the elements where the lambda returns `true` and drops the rest. The elements themselves do not change.

```quiz
Which part of this pipeline is the terminal operation?

~~~java
scores.stream()
      .filter(s -> s >= 50)
      .toList();
~~~

- [ ] `scores.stream()` :: That is the source. It starts the flow but returns a stream, not a result.
- [ ] `filter(s -> s >= 50)` :: `filter` is intermediate: it returns another stream, so more operations can follow it.
- [x] `toList()`

> `toList()` ends the pipeline and returns a plain `List`. `stream()` is the source and `filter` is an intermediate step. A pipeline needs exactly one terminal operation, and it comes last.
```

```code
title: Keep the big ones
hint: Start from `nums.stream()`, then add one `filter` step.
hint: The lambda gets one number. It should return `true` when that number is greater than `limit`.
hint: `return nums.stream().filter(n -> n > limit).toList();`
Write `static List<Integer> over(List<Integer> nums, int limit)`. It returns the numbers that are greater than `limit`, in the same order. Use a pipeline, not a loop.

For example, `over(List.of(4, 9, 2, 7), 5)` is `[9, 7]`.

~~~starter
import java.util.*;

static List<Integer> over(List<Integer> nums, int limit) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("over([4, 9, 2, 7], 5)", List.of(9, 7), () -> over(List.of(4, 9, 2, 7), 5));
Check.check("over([1, 2], 5)", List.of(), () -> over(List.of(1, 2), 5));
Check.check("over([5, 6, 5], 5)", List.of(6), () -> over(List.of(5, 6, 5), 5));
~~~
~~~solution
import java.util.*;

static List<Integer> over(List<Integer> nums, int limit) {
    return nums.stream().filter(n -> n > limit).toList();
}
~~~
```

## Step 2: map changes each element

`filter` decides which elements stay. `map` changes every element. It takes a `Function`: a lambda that takes one element and returns one new element. The stream has exactly as many elements after `map` as before.

```java
List<Integer> lengths = words.stream()
                             .map(w -> w.length())
                             .toList();
```

For `words = ["tea", "coffee"]` this gives `[3, 6]`.

The **type** of the stream can change. `words.stream()` is a `Stream<String>`. After `map(w -> w.length())` it is a `Stream<Integer>`. This matters for the next step: **a lambda's parameter is whatever the previous stage produced.** After this `map`, the elements are numbers, so a later lambda gets an `Integer`, not a `String`.

```code
title: Lengths of words
hint: Use `map` here, not `filter`. `filter` keeps or drops; `map` changes each element.
hint: The lambda gets a `String`. Return its `length()`.
hint: `return words.stream().map(w -> w.length()).toList();`
Write `static List<Integer> lengths(List<String> words)`. It returns the length of each word, in the same order.

For example, `lengths(List.of("tea", "coffee"))` is `[3, 6]`.

~~~starter
import java.util.*;

static List<Integer> lengths(List<String> words) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("lengths([tea, coffee])", List.of(3, 6), () -> lengths(List.of("tea", "coffee")));
Check.check("lengths([])", List.of(), () -> lengths(List.of()));
Check.check("lengths([a, bb, a])", List.of(1, 2, 1), () -> lengths(List.of("a", "bb", "a")));
~~~
~~~solution
import java.util.*;

static List<Integer> lengths(List<String> words) {
    return words.stream().map(w -> w.length()).toList();
}
~~~
```

```code
title: Shout
hint: `String` has a method `toUpperCase()` that returns a new string in capitals.
hint: Use `map`, and in the lambda return `w.toUpperCase()`.
hint: `return words.stream().map(w -> w.toUpperCase()).toList();`
Write `static List<String> shout(List<String> words)`. It returns every word in capital letters, in the same order.

For example, `shout(List.of("hi", "yo"))` is `[HI, YO]`.

~~~starter
import java.util.*;

static List<String> shout(List<String> words) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("shout([hi, yo])", List.of("HI", "YO"), () -> shout(List.of("hi", "yo")));
Check.check("shout([])", List.of(), () -> shout(List.of()));
Check.check("shout([Ok, ok])", List.of("OK", "OK"), () -> shout(List.of("Ok", "ok")));
~~~
~~~solution
import java.util.*;

static List<String> shout(List<String> words) {
    return words.stream().map(w -> w.toUpperCase()).toList();
}
~~~
```

```quiz
`words` is a `List<String>`. Which statement is true about `words.stream().map(w -> w.length() * 2).toList()`?

- [ ] It keeps only the words whose length is doubled. :: That is what `filter` does with a condition. `map` never drops elements.
- [ ] The result has fewer elements if some words are short. :: `map` turns each element into exactly one new element, so the count never changes.
- [x] It returns a `List<Integer>` with one number per word.
- [ ] It returns a `List<String>` because `words` holds strings. :: The lambda returns an `int`, so the stream after `map` holds numbers, not strings.

> `map` makes one new element for every old one, and the new elements can have a different type. Here each `String` becomes an `Integer`, so you get a `List<Integer>` as long as `words`.
```

## Step 3: Chain the steps

Pipelines get their power when you chain steps. Each step feeds the next. Here is a shop's list of books:

```java
record Book(String title, String genre, int pages) { }
```

A record gives you accessor methods named after its fields: `b.title()`, `b.genre()`, `b.pages()`. To get the titles of the books with at least 300 pages, **filter first** (while the elements are still books), then **map** to titles:

```java
List<String> longTitles = books.stream()
        .filter(b -> b.pages() >= 300)     // Stream<Book>   -> Stream<Book>
        .map(b -> b.title())               // Stream<Book>   -> Stream<String>
        .toList();
```

Swap the two and it does not compile. After `map(b -> b.title())` the elements are strings, and a `String` has no `pages()`. Read a pipeline top to bottom and ask at each step: what is flowing through now?

```code
title: Titles of thin books
hint: Two steps in order: first keep the thin books, then turn the books into titles.
hint: `filter(b -> b.pages() < 100)` first. Put `map(b -> b.title())` after it, because only a `Book` has `pages()`.
hint: `return books.stream().filter(b -> b.pages() < 100).map(b -> b.title()).toList();`
Write `static List<String> thinTitles(List<Book> books)`. It returns the titles of the books with fewer than 100 pages, in the same order. The `Book` record is already written for you.

~~~starter
import java.util.*;

record Book(String title, String genre, int pages) { }

static List<String> thinTitles(List<Book> books) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<Book> shelf = List.of(new Book("Dune", "scifi", 600), new Book("Zine", "art", 40), new Book("Emma", "novel", 90), new Book("Ulysses", "novel", 700));
Check.check("thinTitles(shelf)", List.of("Zine", "Emma"), () -> thinTitles(shelf));
Check.check("thinTitles([])", List.of(), () -> thinTitles(List.of()));
Check.check("thinTitles with a book of exactly 100 pages", List.of(), () -> thinTitles(List.of(new Book("Edge", "x", 100))));
~~~
~~~solution
import java.util.*;

record Book(String title, String genre, int pages) { }

static List<String> thinTitles(List<Book> books) {
    return books.stream()
                .filter(b -> b.pages() < 100)
                .map(b -> b.title())
                .toList();
}
~~~
```

```quiz
Use `nums = [3, 8, 5, 10]`. What does this return? Write the elements with commas and no spaces.

~~~java
nums.stream().filter(n -> n > 4).map(n -> n * 10).toList()
~~~

= 80,50,100
hint: First `filter` keeps the numbers greater than 4. Which of 3, 8, 5, 10 are they?
hint: After the filter you have 8, 5, 10. Now multiply each by 10.
> `filter` keeps 8, 5 and 10 (3 is dropped), in their original order. `map` then multiplies each by 10. The order of the steps matters: if `map` ran first, the filter would compare 30, 80, 50 and 100 against 4, and keep all four.
```

## Step 4: Getting a list out

The terminal operation `toList()` is the newer way to end a pipeline. Lecture slides and many examples use an older one that needs an import:

```java
import java.util.stream.Collectors;

List<String> a = words.stream().map(w -> w.toUpperCase()).toList();
List<String> b = words.stream().map(w -> w.toUpperCase()).collect(Collectors.toList());
```

Both give a list with the same elements in the same order. Read them as the same thing. Two differences matter:

- `toList()` returns a list you cannot change. Calling `add` on it throws `UnsupportedOperationException`.
- `collect(Collectors.toList())` is the form older code and many quiz questions use. Its list happens to allow changes today, but Java does not promise that, so do not count on it.

A stream is not a list, so you cannot print or index it. Without a terminal operation you do not have a result yet.

```quiz
`nums` is a `List<Integer>`. What happens in the last line?

~~~java
List<Integer> doubled = nums.stream().map(n -> n * 2).toList();
doubled.add(100);
~~~

- [ ] `100` is added to the end of `doubled`. :: `toList()` returns a list that cannot be changed.
- [ ] `nums` changes too, because they share elements. :: The pipeline never touches `nums`. It builds a separate result.
- [x] It throws `UnsupportedOperationException`.
- [ ] It does not compile because `doubled` is not a stream. :: `toList()` is the terminal operation. After it, `doubled` is an ordinary `List`, and the code compiles.

> `toList()` gives an unmodifiable list. Trying to change it fails when the program runs, not when it compiles. If you need a list you can change, copy it: `new ArrayList<>(list)`.
```

```code
title: The older way to collect
hint: The pipeline is the same as before. Only its last step changes.
hint: Replace `toList()` with `collect(Collectors.toList())`. The `import java.util.stream.*;` line already gives you `Collectors`.
hint: `return words.stream().filter(w -> w.length() > 3).collect(Collectors.toList());`
Write `static List<String> longWords(List<String> words)` with the **older** terminal operation, `collect(Collectors.toList())`. It returns the words with more than 3 letters, in the same order.

~~~starter
import java.util.*;
import java.util.stream.*;

static List<String> longWords(List<String> words) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("longWords([cat, horse, owl, tiger])", List.of("horse", "tiger"), () -> longWords(List.of("cat", "horse", "owl", "tiger")));
Check.check("longWords([ox])", List.of(), () -> longWords(List.of("ox")));
Check.check("longWords([four, five])", List.of("four", "five"), () -> longWords(List.of("four", "five")));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

static List<String> longWords(List<String> words) {
    return words.stream().filter(w -> w.length() > 3).collect(Collectors.toList());
}
~~~
```

## Step 5: A stream is used once

A stream is not a collection. It holds no elements of its own: it is a pipeline over a source. A terminal operation **consumes** it, and a consumed stream cannot be used again. A stream has two states, not yet used and used up, and no way back.

```java
Stream<String> s = words.stream();
long n = s.count();      // consumes s
long m = s.count();      // throws IllegalStateException:
                         // stream has already been operated upon or closed
```

In fact, any second use of the same stream throws, even an intermediate one such as `filter`. Once a stream has been passed along to the next step, the variable that held it is finished.

The fix is to ask the source for a **new** stream each time you need one. The list is still there; only the pipeline was used up.

```java
long n = words.stream().count();
long m = words.stream().count();     // a fresh stream: fine
```

```quiz
`words` is a `List<String>`. Which line throws an exception when the program runs?

~~~java
Stream<String> s = words.stream();   // line 1
long n = s.count();                  // line 2
List<String> all = s.toList();       // line 3
~~~

- [ ] Line 1 :: Line 1 only builds a stream from the list. Nothing can go wrong yet.
- [ ] Line 2 :: `count()` is the first terminal operation on `s`. That is allowed once.
- [x] Line 3
- [ ] None of them :: `count()` already used `s` up, so a second terminal operation cannot run.

> `s.count()` on line 2 consumes `s`. Line 3 tries to use it again and throws `IllegalStateException`. Calling `words.stream()` again on line 3 would have worked.
```

```code
title: Fix the reused stream
hint: Run it and read the message: the stream was already operated upon.
hint: `s` is used twice: by the first `s.filter(...)` and again by the second `s.filter(...)`. A stream can be used only once.
hint: Delete the variable `s`. Start each count from `words.stream()`.
This method counts how many words are short (3 letters or fewer) and how many are long, and returns them as `{short, long}`. It throws an exception, because it uses one stream twice. Fix it so each count uses its own stream.

~~~starter
import java.util.*;
import java.util.stream.*;

static long[] countShortLong(List<String> words) {
    Stream<String> s = words.stream();
    long shortCount = s.filter(w -> w.length() <= 3).count();
    long longCount = s.filter(w -> w.length() > 3).count();
    return new long[]{shortCount, longCount};
}
~~~
~~~check
import java.util.*;
Check.check("countShortLong([a, tree, ox, horse, cat])", new long[]{3, 2}, () -> countShortLong(List.of("a", "tree", "ox", "horse", "cat")));
Check.check("countShortLong([])", new long[]{0, 0}, () -> countShortLong(List.of()));
Check.check("countShortLong([whale])", new long[]{0, 1}, () -> countShortLong(List.of("whale")));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

static long[] countShortLong(List<String> words) {
    long shortCount = words.stream().filter(w -> w.length() <= 3).count();
    long longCount = words.stream().filter(w -> w.length() > 3).count();
    return new long[]{shortCount, longCount};
}
~~~
```

## Step 6: Put it together

Turn each loop into a pipeline. Both methods below are loops today. You write the pipeline version, with no loop and no extra list. Use `Book` from Step 3 again.

```code
title: Loop to pipeline: shouting short words
hint: The loop keeps some words, then changes each one. That is `filter`, then `map`.
hint: The condition from the `if` goes into `filter`. The change goes into `map`.
hint: `return words.stream().filter(w -> w.length() <= 3).map(w -> w.toUpperCase()).toList();`
Rewrite this loop as one pipeline. `shortShouts` returns the words with 3 letters or fewer, in capitals, in the same order.

~~~java
List<String> out = new ArrayList<>();
for (String w : words) {
    if (w.length() <= 3) {
        out.add(w.toUpperCase());
    }
}
return out;
~~~

~~~starter
import java.util.*;

static List<String> shortShouts(List<String> words) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("shortShouts([cat, horse, ox])", List.of("CAT", "OX"), () -> shortShouts(List.of("cat", "horse", "ox")));
Check.check("shortShouts([])", List.of(), () -> shortShouts(List.of()));
Check.check("shortShouts([whale])", List.of(), () -> shortShouts(List.of("whale")));
~~~
~~~solution
import java.util.*;

static List<String> shortShouts(List<String> words) {
    return words.stream().filter(w -> w.length() <= 3).map(w -> w.toUpperCase()).toList();
}
~~~
```

```code
title: Loop to pipeline: genre titles
hint: The `if` keeps some books, and the `add` takes each kept book's title. That is `filter`, then `map`.
hint: The `if` compares `b.genre()` with `genre` using `equals`, because genre is a `String`.
hint: `return books.stream().filter(b -> b.genre().equals(genre)).map(b -> b.title()).toList();`
Rewrite this loop as one pipeline. `titlesIn` returns the titles of the books in the given genre, in the same order.

~~~java
List<String> out = new ArrayList<>();
for (Book b : books) {
    if (b.genre().equals(genre)) {
        out.add(b.title());
    }
}
return out;
~~~

~~~starter
import java.util.*;

record Book(String title, String genre, int pages) { }

static List<String> titlesIn(List<Book> books, String genre) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<Book> shelf = List.of(new Book("Dune", "scifi", 600), new Book("Zine", "art", 40), new Book("Emma", "novel", 90), new Book("Ulysses", "novel", 700));
Check.check("titlesIn(shelf, \"novel\")", List.of("Emma", "Ulysses"), () -> titlesIn(shelf, "novel"));
Check.check("titlesIn(shelf, \"poetry\")", List.of(), () -> titlesIn(shelf, "poetry"));
Check.check("titlesIn(shelf, \"art\")", List.of("Zine"), () -> titlesIn(shelf, "art"));
~~~
~~~solution
import java.util.*;

record Book(String title, String genre, int pages) { }

static List<String> titlesIn(List<Book> books, String genre) {
    return books.stream()
                .filter(b -> b.genre().equals(genre))
                .map(b -> b.title())
                .toList();
}
~~~
```

## Recap

- A stream pipeline has a source (`list.stream()`), intermediate operations that each return another stream, and one terminal operation that ends it and gives a result.
- `filter(predicate)` keeps the elements where the lambda is true. `map(function)` turns each element into one new element, and the type can change.
- Each lambda's parameter is whatever the previous step produced, so the order of the steps decides what compiles.
- `toList()` and `collect(Collectors.toList())` both end a pipeline with a list. `toList()` returns a list you cannot change.
- A stream is consumed by its terminal operation. To count or collect again, ask the source for a new stream.
