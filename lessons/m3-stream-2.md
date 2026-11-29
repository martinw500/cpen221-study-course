# Numbers and absence

```video
vKVzRbsMnTQ | Optionals In Java - Simple Tutorial · Coding with John · 16 min
```

By the end of this lesson you can add up and average numbers from a stream, and handle a pipeline result that might be missing by using an `Optional`.

## Step 1: Turn objects into numbers with mapToInt

Last lesson's pipelines ended with a list. Often you want a **number** instead: the total pages on a shelf, or the sum of a list. Try it the obvious way:

```java
int total = nums.stream().sum();     // does not compile
```

A `Stream<Integer>` has no `sum()`. Streams are general: they hold strings, books, anything, so only a stream known to hold numbers can add. The fix is `mapToInt`. It works like `map`, but the lambda must return an `int`, and the result is an **`IntStream`**: a stream of plain `int`s that has `sum()`.

```java
record Book(String title, String genre, int pages) { }

int total = books.stream()
                 .mapToInt(b -> b.pages())    // Stream<Book> -> IntStream
                 .sum();                      // an int
```

`sum()` of an empty stream is `0`, which is a sensible answer, so it returns a plain `int`.

You can also write `mapToInt(Book::pages)`, a method reference (from the Lambdas unit). It means the same as the lambda.

```quiz
`nums` is a `List<Integer>` and `books` is a `List<Book>`. Which one does **not** compile?

- [ ] `int a = nums.stream().mapToInt(n -> n).sum();` :: `mapToInt` turns the numbers into an `IntStream`, and an `IntStream` has `sum()`. This compiles.
- [x] `int b = nums.stream().sum();`
- [ ] `int c = books.stream().mapToInt(Book::pages).sum();` :: Each book becomes its page count, then `sum()` adds them. This compiles.
- [ ] `int d = books.stream().filter(x -> x.pages() > 100).mapToInt(x -> x.pages()).sum();` :: `filter` keeps a `Stream<Book>`, then `mapToInt` switches to numbers. This compiles.

> A plain `Stream<Integer>` has no `sum()`. First switch to an `IntStream` with `mapToInt`, as the other three lines do. `mapToInt(n -> n)` is the usual way to say "these are already numbers".
```

```code
title: Pages of one genre
hint: Three steps in order: keep the books of that genre, turn each book into its page count, add them up.
hint: `filter(b -> b.genre().equals(genre))`, then `mapToInt(b -> b.pages())`, then `sum()`.
hint: `return books.stream().filter(b -> b.genre().equals(genre)).mapToInt(b -> b.pages()).sum();`
Write `static int pagesIn(List<Book> books, String genre)`. It returns the total number of pages of the books in that genre, and `0` if there are none. The `Book` record is already written for you.

~~~starter
import java.util.*;

record Book(String title, String genre, int pages) { }

static int pagesIn(List<Book> books, String genre) {
    return -1;
}
~~~
~~~check
import java.util.*;
List<Book> shelf = List.of(new Book("Dune", "scifi", 600), new Book("Zine", "art", 40), new Book("Emma", "novel", 90), new Book("Ulysses", "novel", 700));
Check.check("pagesIn(shelf, \"novel\")", 790, () -> pagesIn(shelf, "novel"));
Check.check("pagesIn(shelf, \"poetry\")", 0, () -> pagesIn(shelf, "poetry"));
Check.check("pagesIn([], \"art\")", 0, () -> pagesIn(List.of(), "art"));
~~~
~~~solution
import java.util.*;

record Book(String title, String genre, int pages) { }

static int pagesIn(List<Book> books, String genre) {
    return books.stream()
                .filter(b -> b.genre().equals(genre))
                .mapToInt(b -> b.pages())
                .sum();
}
~~~
```

## Step 2: Some answers may not exist

Some questions may have no answer. "The first word longer than 10 letters" has no answer if no word is that long. "The thickest book" has no answer on an empty shelf. A method that returned `null` for "no answer" would crash the caller later with a `NullPointerException`.

Java's answer is **`Optional<T>`**: a box that holds either one value or nothing. Three stream operations return one:

- `findFirst()`: the first element left in the stream. It stops looking at the first one it finds.
- `max(comparator)` and `min(comparator)`: the biggest or smallest element. The comparator says how to compare (from the Lambdas unit: `Comparator.comparingInt(Book::pages)`).

```java
Optional<String> first = words.stream().filter(w -> w.length() > 10).findFirst();
Optional<Book> thickest = books.stream().max(Comparator.comparingInt(Book::pages));
```

An `Optional` prints as `Optional[value]` when it holds something and `Optional.empty` when it does not. The box is part of the type: `Optional<String>` is not a `String`.

```quiz
`nums = [3, 8, 1, 9]`. What does `nums.stream().filter(n -> n > 5).findFirst()` return?

- [ ] `8` :: `findFirst` never returns a bare value. It always puts the answer in an `Optional`, because there might not be one.
- [x] `Optional[8]`
- [ ] `Optional[9]` :: `findFirst` takes the first element in list order, and 8 comes before 9.
- [ ] `Optional[8, 9]` :: An `Optional` holds one value or nothing, never several.

> `filter` keeps 8 and 9. `findFirst` gives the first of them, 8, wrapped in an `Optional`. With `n -> n > 20` nothing would be left, and the result would be `Optional.empty`.
```

```code
title: The first word longer than n
hint: You need a filter, then an operation that returns the first element that is left.
hint: `findFirst()` returns an `Optional<String>`. That is exactly the return type you want, so do not unwrap it.
hint: `return words.stream().filter(w -> w.length() > n).findFirst();`
Write `static Optional<String> firstLongerThan(List<String> words, int n)`. It returns the first word with more than `n` letters, or an empty `Optional` if there is none.

~~~starter
import java.util.*;

static Optional<String> firstLongerThan(List<String> words, int n) {
    return Optional.of("");
}
~~~
~~~check
import java.util.*;
Check.check("firstLongerThan([cat, horse, tiger], 3)", Optional.of("horse"), () -> firstLongerThan(List.of("cat", "horse", "tiger"), 3));
Check.check("firstLongerThan([cat, ox], 3)", Optional.empty(), () -> firstLongerThan(List.of("cat", "ox"), 3));
Check.check("firstLongerThan([], 0)", Optional.empty(), () -> firstLongerThan(List.of(), 0));
~~~
~~~solution
import java.util.*;

static Optional<String> firstLongerThan(List<String> words, int n) {
    return words.stream().filter(w -> w.length() > n).findFirst();
}
~~~
```

```code
title: The thickest book
hint: `max` needs a `Comparator`. A comparator that compares books by page count is `Comparator.comparingInt(...)`.
hint: `Comparator.comparingInt(b -> b.pages())`, or `Comparator.comparingInt(Book::pages)`, goes inside `max(...)`.
hint: `return books.stream().max(Comparator.comparingInt(Book::pages));`
Write `static Optional<Book> thickest(List<Book> books)`. It returns the book with the most pages, or an empty `Optional` if the list is empty. You can assume no two books have the same number of pages.

~~~starter
import java.util.*;

record Book(String title, String genre, int pages) { }

static Optional<Book> thickest(List<Book> books) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
Book dune = new Book("Dune", "scifi", 600), zine = new Book("Zine", "art", 40), emma = new Book("Emma", "novel", 90);
Check.check("thickest([dune, zine, emma])", Optional.of(dune), () -> thickest(List.of(dune, zine, emma)));
Check.check("thickest([zine])", Optional.of(zine), () -> thickest(List.of(zine)));
Check.check("thickest([])", Optional.empty(), () -> thickest(List.of()));
~~~
~~~solution
import java.util.*;

record Book(String title, String genre, int pages) { }

static Optional<Book> thickest(List<Book> books) {
    return books.stream().max(Comparator.comparingInt(Book::pages));
}
~~~
```

## Step 3: Using what is inside an Optional

You hold an `Optional<String>`. You need a `String`. The caller decides what to do when the box is empty, and `Optional` has methods for each choice:

- `orElse(x)` gives the value, or `x` if the box is empty.
- `isPresent()` is `true` if there is a value.
- `map(f)` changes the value inside, if there is one, and leaves an empty box empty. The result is still an `Optional`.

```java
Optional<Book> best = books.stream().max(Comparator.comparingInt(Book::pages));

String title = best.map(b -> b.title()).orElse("no books");
```

Read it left to right: take the book if there is one, turn it into its title, and use `"no books"` if the box was empty.

There is also `get()`, which gives the value. But on an empty `Optional` it throws `NoSuchElementException: No value present`. That brings back the crash that `Optional` was meant to prevent, so use `orElse`, or check `isPresent()` first.

```quiz
`maybe` is an `Optional<Integer>` that is empty. Which line throws an exception?

- [ ] `maybe.orElse(0)` :: `orElse` is made for the empty case. It returns the `0`.
- [ ] `maybe.isPresent()` :: It just returns `false`.
- [ ] `maybe.map(n -> n + 1)` :: Mapping an empty `Optional` does nothing and returns another empty `Optional`.
- [x] `maybe.get()`

> `get()` has nothing to give, so it throws `NoSuchElementException`. The other three methods all handle the empty case. Prefer `orElse` or `isPresent()` over a bare `get()`.
```

```code
title: Title of the thickest book
hint: Start from the Optional you already know how to get: `books.stream().max(...)`.
hint: Then `map(b -> b.title())` to turn the book into its title (still inside an Optional), then `orElse("none")`.
hint: `return books.stream().max(Comparator.comparingInt(Book::pages)).map(b -> b.title()).orElse("none");`
Write `static String thickestTitle(List<Book> books)`. It returns the title of the book with the most pages, or `"none"` if the list is empty. You can assume no two books have the same number of pages.

~~~starter
import java.util.*;

record Book(String title, String genre, int pages) { }

static String thickestTitle(List<Book> books) {
    return "";
}
~~~
~~~check
import java.util.*;
Book dune = new Book("Dune", "scifi", 600), zine = new Book("Zine", "art", 40), emma = new Book("Emma", "novel", 90);
Check.check("thickestTitle([zine, dune, emma])", "Dune", () -> thickestTitle(List.of(zine, dune, emma)));
Check.check("thickestTitle([zine])", "Zine", () -> thickestTitle(List.of(zine)));
Check.check("thickestTitle([])", "none", () -> thickestTitle(List.of()));
~~~
~~~solution
import java.util.*;

record Book(String title, String genre, int pages) { }

static String thickestTitle(List<Book> books) {
    return books.stream()
                .max(Comparator.comparingInt(Book::pages))
                .map(b -> b.title())
                .orElse("none");
}
~~~
```

```code
title: Length of the first long word
hint: The first part is the same as `firstLongerThan`: filter, then `findFirst()`.
hint: Then `map` the word (inside the Optional) to its length, and finish with `orElse(-1)`.
hint: `return words.stream().filter(w -> w.length() > n).findFirst().map(w -> w.length()).orElse(-1);`
Write `static int firstLongLength(List<String> words, int n)`. It returns the length of the first word with more than `n` letters, or `-1` if there is none.

~~~starter
import java.util.*;

static int firstLongLength(List<String> words, int n) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("firstLongLength([cat, horse, tiger], 3)", 5, () -> firstLongLength(List.of("cat", "horse", "tiger"), 3));
Check.check("firstLongLength([cat, tiger, horses], 4)", 5, () -> firstLongLength(List.of("cat", "tiger", "horses"), 4));
Check.check("firstLongLength([cat, ox], 3)", -1, () -> firstLongLength(List.of("cat", "ox"), 3));
~~~
~~~solution
import java.util.*;

static int firstLongLength(List<String> words, int n) {
    return words.stream().filter(w -> w.length() > n).findFirst().map(w -> w.length()).orElse(-1);
}
~~~
```

## Step 4: Averages and the primitive Optionals

`sum()` of an empty stream is `0`. But the **average** of nothing is not `0`: there is no average. So an `IntStream`'s `average()` returns an **`OptionalDouble`**: an `Optional` for a `double`. Its `max()` and `min()` return an **`OptionalInt`**, for the same reason. They have the same `orElse` and `isPresent`, and the `get` is spelled `getAsDouble()` or `getAsInt()`.

```java
OptionalDouble avg = books.stream().mapToInt(b -> b.pages()).average();
double a = avg.orElse(0);               // 0 for an empty shelf

int most = books.stream().mapToInt(b -> b.pages()).max().orElse(0);
```

Pick the fallback to match your method's spec. A shelf with no books has no average page count at all. Returning `0.0` for it is a choice, and the spec must say so.

```quiz
`books` is empty. What does `books.stream().mapToInt(b -> b.pages()).average()` return?

- [ ] `0.0` :: The sum of nothing is 0, but the average divides by the count, and there is nothing to divide by. There is no average.
- [ ] `NaN` :: Java does not compute 0 / 0 here. It returns an `OptionalDouble` so the caller must handle the missing answer.
- [x] `OptionalDouble.empty`
- [ ] It throws `ArithmeticException`. :: Nothing is divided. `average()` checks for an empty stream and returns an empty `OptionalDouble`.

> The average of no numbers does not exist, so `average()` returns an empty `OptionalDouble` instead of a made-up number. Calling `.orElse(0)` on it is your decision to treat "no books" as 0.
```

```code
title: Average pages
hint: Turn the books into page counts with `mapToInt`, then ask the `IntStream` for its `average()`.
hint: `average()` returns an `OptionalDouble`. End with `orElse(0)` to get a plain `double`.
hint: `return books.stream().mapToInt(b -> b.pages()).average().orElse(0);`
Write `static double averagePages(List<Book> books)`. It returns the average number of pages, or `0` if the list is empty.

~~~starter
import java.util.*;

record Book(String title, String genre, int pages) { }

static double averagePages(List<Book> books) {
    return -1;
}
~~~
~~~check
import java.util.*;
Check.check("averagePages([600, 40, 90, 700])", 357.5, () -> averagePages(List.of(new Book("a", "x", 600), new Book("b", "x", 40), new Book("c", "x", 90), new Book("d", "x", 700))));
Check.check("averagePages([100, 101])", 100.5, () -> averagePages(List.of(new Book("a", "x", 100), new Book("b", "x", 101))));
Check.check("averagePages([])", 0.0, () -> averagePages(List.of()));
~~~
~~~solution
import java.util.*;

record Book(String title, String genre, int pages) { }

static double averagePages(List<Book> books) {
    return books.stream().mapToInt(b -> b.pages()).average().orElse(0);
}
~~~
```

## Step 5: Put it together

The exercise has four small methods, each one a single pipeline with no loop. Two of them use ideas from the last lesson (`filter`, `map`). One adds numbers with `mapToInt` and `sum`. One returns an `Optional` from `findFirst`. The full grading tests check empty lists and the exact meaning of "greater than".

```exercise
title: The four shapes
file: src/main/java/practice/streams/Numbers.java
smoke: practice.streams.NumbersSmokeTest
grade: practice.streams.NumbersGradeTest
solution: solutions/Numbers.java
```

## Recap

- A `Stream<Integer>` has no `sum()`. `mapToInt(...)` gives an `IntStream`, which has `sum()`, `average()`, `max()` and `min()`. The `sum` of nothing is `0`.
- `findFirst()`, `max(comparator)` and `min(comparator)` return an `Optional<T>`: a box with one value or nothing. It prints as `Optional[x]` or `Optional.empty`.
- Use an `Optional` with `orElse(fallback)`, `isPresent()`, and `map(f)` (which keeps an empty box empty). A bare `get()` on an empty one throws `NoSuchElementException`.
- `average()` returns an `OptionalDouble` and `max()` on an `IntStream` an `OptionalInt`, because an empty stream has no average and no maximum.
