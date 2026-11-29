# reduce

```video
IWUM5-XEwFU | Java Stream Reduce - Java Stream Tutorial · Shane Crouch - The Coding Zoo · 8 min
```

By the end of this lesson you can combine all the elements of a stream into one value with `reduce`, in both of its forms, and use it to pick a winner such as the longest word or the top scorer.

## Step 1: Fold a stream into one value

`filter` and `map` give you another stream. `reduce` gives you **one value**: a sum, a product, a winner. It combines the elements two at a time, with a function you write. Here it adds:

```java
int sum = nums.stream().reduce(0, (a, b) -> a + b);
```

The two arguments are:

- the **identity** `0`: the starting value. It is also the answer for an empty stream.
- the **accumulator** `(a, b) -> a + b`: a lambda with two parameters. `a` is the result so far, and `b` is the next element.

Here is the trace for `nums = [4, 1, 3, 2]`. Each row is one call of the lambda:

```text
start        result = 0                 (the identity)
element 4    a = 0,  b = 4  ->  0 + 4 = 4
element 1    a = 4,  b = 1  ->  4 + 1 = 5
element 3    a = 5,  b = 3  ->  5 + 3 = 8
element 2    a = 8,  b = 2  ->  8 + 2 = 10      the answer
```

It is the loop `int total = 0; for (int x : nums) total = total + x;` written as one expression. The identity must not change the answer. For `+` that is `0`. For `*` it would be `1`, since multiplying by 1 changes nothing.

```quiz
The lambda below is called three times, once per element. What is `a` on the **third** call? (Just type the number.)

~~~java
List.of(2, 5, 3).stream().reduce(1, (a, b) -> a * b)
~~~

= 10
hint: On the first call, `a` is the identity, 1, and `b` is the first element, 2. What does that call return?
hint: The first call returns 1 * 2 = 2. On the second call `a` = 2 and `b` = 5. Its result is the `a` of the third call.
> The calls are `a = 1, b = 2 -> 2`, then `a = 2, b = 5 -> 10`, then `a = 10, b = 3 -> 30`. So `a` is 10 on the third call, and the final answer is 30. `a` is always the result so far and `b` is always the next element.
```

```code
title: Product of a list
hint: This is the sum example with two changes. Which operator combines `a` and `b` now?
hint: The identity must be neutral for multiplication. `0` would turn every product into 0. Use `1`.
hint: `return nums.stream().reduce(1, (a, b) -> a * b);`
Write `static int product(List<Integer> nums)`. It returns all the numbers multiplied together. The product of an empty list is `1`.

~~~starter
import java.util.*;

static int product(List<Integer> nums) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("product([2, 3, 4])", 24, () -> product(List.of(2, 3, 4)));
Check.check("product([7])", 7, () -> product(List.of(7)));
Check.check("product([])", 1, () -> product(List.of()));
Check.check("product([5, 0, 9])", 0, () -> product(List.of(5, 0, 9)));
~~~
~~~solution
import java.util.*;

static int product(List<Integer> nums) {
    return nums.stream().reduce(1, (a, b) -> a * b);
}
~~~
```

## Step 2: Two forms of reduce

`reduce` comes in two forms. They look alike but return different types, and mixing them up is a common compile error.

```java
int total = stream.reduce(0, (a, b) -> a + b);                  // with identity: returns the value
Optional<Integer> maybe = stream.reduce((a, b) -> a + b);        // no identity: returns an Optional
```

With an identity, an empty stream has an answer: the identity. Without one, an empty stream has no answer, so the result is an `Optional` (from the last lesson). It is `Optional.empty` for an empty stream, and `Optional[value]` otherwise. Use the form without an identity when no starting value makes sense, for example "the biggest number": no identity can be safely smaller than all numbers.

One more rule. The accumulator should be **associative**: `(a op b) op c` must give the same answer as `a op (b op c)`. Addition is. Subtraction is not: `(10 - 3) - 2` is `5`, but `10 - (3 - 2)` is `9`. A stream may combine its pieces in a different grouping, as it does when it runs on several threads, so a non-associative function can give different answers.

```quiz
Does this compile?

~~~java
int longest = words.stream()
                   .map(w -> w.length())
                   .reduce((a, b) -> Math.max(a, b));
~~~

- [ ] Yes :: `reduce` with only a lambda (no identity) returns an `Optional<Integer>`, and you cannot store that in an `int`.
- [x] No

> The one-argument `reduce` returns an `Optional<Integer>`, because an empty `words` has no longest length. To get an `int`, either add an identity, `reduce(0, ...)`, or finish with `.orElse(0)`.
```

```code
title: Biggest number, maybe none
hint: The return type is `Optional<Integer>`, so use the form of `reduce` that returns an `Optional`: just the lambda, no identity.
hint: The lambda gets the biggest so far (`a`) and the next number (`b`). `Math.max(a, b)` returns the bigger.
hint: `return nums.stream().reduce((a, b) -> Math.max(a, b));`
Write `static Optional<Integer> biggest(List<Integer> nums)`. It returns the biggest number, or an empty `Optional` for an empty list. Use `reduce` with no identity.

~~~starter
import java.util.*;

static Optional<Integer> biggest(List<Integer> nums) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
Check.check("biggest([3, 9, 4])", Optional.of(9), () -> biggest(List.of(3, 9, 4)));
Check.check("biggest([-5, -2])", Optional.of(-2), () -> biggest(List.of(-5, -2)));
Check.check("biggest([])", Optional.empty(), () -> biggest(List.of()));
~~~
~~~solution
import java.util.*;

static Optional<Integer> biggest(List<Integer> nums) {
    return nums.stream().reduce((a, b) -> Math.max(a, b));
}
~~~
```

```quiz
Which accumulators are safe to use with `reduce`, because they are associative? Select all.

- [x] `(a, b) -> a + b`
- [x] `(a, b) -> a * b`
- [x] `(a, b) -> Math.max(a, b)`
- [ ] `(a, b) -> a - b` :: `(10 - 3) - 2 = 5` but `10 - (3 - 2) = 9`. Regrouping changes the answer.
- [ ] `(a, b) -> a / b` :: `(8 / 4) / 2 = 1` but `8 / (4 / 2) = 4`. Regrouping changes the answer.

> Sum, product and max give the same answer however you group the pairs. Subtraction and division do not. Use associative functions in `reduce`, so a stream is free to group its work however it likes.
```

## Step 3: A short side trip: the ? : operator

To pick a winner, you need to choose between two values. Java has a small operator for that: **`condition ? x : y`**. It is an expression with a value. If the condition is `true` the value is `x`, otherwise `y`.

```java
int bigger = a > b ? a : b;
```

This does the same as:

```java
int bigger;
if (a > b) {
    bigger = a;
} else {
    bigger = b;
}
```

Read it aloud as "if `a > b`, then `a`, otherwise `b`". It can go anywhere a value can: after `return`, inside a lambda, or as an argument to a method. Use it only when both sides are short. The next step uses it inside a `reduce`.

```code
title: The longer word
hint: The condition compares the two lengths. `a.length() >= b.length()`.
hint: Put the condition first, then `?`, then the value if it is true, then `:`, then the value if it is false.
hint: `return a.length() >= b.length() ? a : b;`
Write `static String longer(String a, String b)`. It returns the longer of the two words. If they have the same length, return `a`. Use the `? :` operator.

~~~starter
static String longer(String a, String b) {
    return "";
}
~~~
~~~check
Check.check("longer(\"tree\", \"ox\")", "tree", () -> longer("tree", "ox"));
Check.check("longer(\"ox\", \"tree\")", "tree", () -> longer("ox", "tree"));
Check.check("longer(\"cat\", \"dog\")", "cat", () -> longer("cat", "dog"));
~~~
~~~solution
static String longer(String a, String b) {
    return a.length() >= b.length() ? a : b;
}
~~~
```

```quiz
What does this print?

~~~java
int score = 3;
String label = score > 3 ? "high" : "low";
System.out.println(label);
~~~

= low
hint: Is `score > 3` true when `score` is 3?
> `3 > 3` is false, so the operator picks the value after the colon: `"low"`. Only a score of 4 or more gives `"high"`.
```

## Step 4: Picking a winner with reduce

`reduce` does not have to add. The lambda can keep one of its two inputs, so the whole stream shrinks to one winner. Here `a` is the best element so far and `b` is the next one:

```java
record Song(String title, int plays) { }

Optional<Song> top = songs.stream()
        .reduce((a, b) -> b.plays() > a.plays() ? b : a);
```

Read the lambda as "if the next song has more plays, it becomes the best; otherwise keep the best". There is no identity because "the song with the most plays" has no sensible starting value, so the result is an `Optional<Song>`.

**Ties.** What if two songs have the same plays? With `>`, `b` does not beat `a`, so the **earlier** song stays. With `>=`, a tie makes `b` the winner, so the **later** song wins. The specification of your method says which one you want, so read it.

Another way is `max(comparator)` from the last lesson. It is shorter, but it does not promise which element wins a tie. When the spec says "the later one wins" or "the earlier one wins", use `reduce`.

```quiz
`songs` in order: Echo 50 plays, Fade 80, Glow 80, Halo 20. Which song does this return?

~~~java
songs.stream().reduce((a, b) -> b.plays() >= a.plays() ? b : a)
~~~

- [ ] `Echo` :: Echo starts as the best, but Fade has more plays, so Echo loses.
- [ ] `Fade` :: Fade is the best after the second song. Then Glow arrives with the same plays, and with `>=` a tie goes to the later song.
- [x] `Glow`
- [ ] `Halo` :: Halo has the fewest plays, so it never becomes the best.

> The best so far goes Echo, then Fade (80 > 50), then Glow (80 >= 80, a tie goes to `b`), then stays Glow because 20 < 80. With `>` instead of `>=`, Fade would win.
```

```code
title: The most-played song, earliest wins
hint: This is the `reduce` from the example, with a one-argument lambda that picks between `a` and `b`.
hint: A tie must keep `a`, the earlier song. So `b` only wins when it has strictly more plays: use `>`.
hint: `return songs.stream().reduce((a, b) -> b.plays() > a.plays() ? b : a);`
Write `static Optional<Song> mostPlayed(List<Song> songs)`. It returns the song with the most plays, or an empty `Optional` for an empty list. If two songs tie for the most, return the one that comes first in the list.

~~~starter
import java.util.*;

record Song(String title, int plays) { }

static Optional<Song> mostPlayed(List<Song> songs) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
Song echo = new Song("Echo", 50), fade = new Song("Fade", 80), glow = new Song("Glow", 80), halo = new Song("Halo", 20);
Check.check("mostPlayed([echo, fade, glow, halo])", Optional.of(fade), () -> mostPlayed(List.of(echo, fade, glow, halo)));
Check.check("mostPlayed([halo, echo])", Optional.of(echo), () -> mostPlayed(List.of(halo, echo)));
Check.check("mostPlayed([halo])", Optional.of(halo), () -> mostPlayed(List.of(halo)));
Check.check("mostPlayed([])", Optional.empty(), () -> mostPlayed(List.of()));
~~~
~~~solution
import java.util.*;

record Song(String title, int plays) { }

static Optional<Song> mostPlayed(List<Song> songs) {
    return songs.stream().reduce((a, b) -> b.plays() > a.plays() ? b : a);
}
~~~
```

```code
title: The last of the longest words
hint: Start from the same shape as `mostPlayed`, but compare the lengths of two strings.
hint: A tie must go to the later word, `b`. Use `>=` on the lengths.
hint: `return words.stream().reduce((a, b) -> b.length() >= a.length() ? b : a);`
Write `static Optional<String> lastLongest(List<String> words)`. It returns the longest word, or an empty `Optional` for an empty list. If several words tie for longest, return the one that comes **last** in the list.

~~~starter
import java.util.*;

static Optional<String> lastLongest(List<String> words) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
Check.check("lastLongest([tea, coffee, juice, cocoa])", Optional.of("coffee"), () -> lastLongest(List.of("tea", "coffee", "juice", "cocoa")));
Check.check("lastLongest([cat, dog, owl])", Optional.of("owl"), () -> lastLongest(List.of("cat", "dog", "owl")));
Check.check("lastLongest([ox])", Optional.of("ox"), () -> lastLongest(List.of("ox")));
Check.check("lastLongest([])", Optional.empty(), () -> lastLongest(List.of()));
~~~
~~~solution
import java.util.*;

static Optional<String> lastLongest(List<String> words) {
    return words.stream().reduce((a, b) -> b.length() >= a.length() ? b : a);
}
~~~
```

## Step 5: Put it together: map, filter, reduce

A pipeline reads best as a list of small steps, each saying **what** happens, not how. This lecture example finds the last names of all authors aged 50 or over, in capitals:

```java
library.stream()
       .map(book -> book.getAuthor())           // books -> authors
       .filter(author -> author.getAge() >= 50) // keep the older authors
       .map(Author::getLastname)                // authors -> last names
       .map(String::toUpperCase)                // last names -> capitals
       .collect(Collectors.toList());
```

*(From Lecture 15.)* Adding `.distinct().limit(15)` before `collect` asks for 15 different names. Because streams run lazily (the next lesson), the pipeline can stop once it has 15.

The last step of such a pipeline is often a `reduce`. The lecture's second class activity is exactly that.

```quiz
The pipeline for Class Activity 2 ends with `.reduce(Integer::min)` (the same as `(a, b) -> Math.min(a, b)`) and returns an `Optional<Integer>`, not an `int`. Why not an `int`?

- [x] If no author matches the filters, there is no minimum, and a plain `int` could not say so.
- [ ] Because `Integer::min` always returns an `Optional`. :: `Integer::min` returns an `int`. The `Optional` comes from `reduce` having no identity.
- [ ] Because `filter` turns every number into an `Optional`. :: `filter` only keeps or drops elements. The element type does not change.
- [ ] Because ages are stored as `Integer`, not `int`. :: Boxing has nothing to do with it. The reason is an empty stream.

> With no identity, `reduce` has nothing to return for an empty stream, so it returns `Optional.empty`. A made-up answer such as `Integer.MAX_VALUE` would look like a real age. The `Optional` makes the "nobody matches" case part of the type.
```

```code
title: Class Activity 2: the youngest in range
hint: Think in stages: books to authors, keep the female ones, authors to ages, keep ages in range, then reduce to the smallest.
hint: `map(Book::author)`, `filter(a -> a.gender() == Gender.FEMALE)`, `map(Author::age)`, then `filter(age -> age >= 25 && age <= 50)`.
hint: End with `.reduce((a, b) -> Math.min(a, b))`, which returns an `Optional<Integer>`.
*From Lecture 15, Class Activity 2.* Write the code using map-filter-reduce to compute the minimum of ages of all authors whose gender is FEMALE and between the ages of 25 and 50 (inclusive).

Write it as `static Optional<Integer> minAge(List<Book> library)`. The records and the `Gender` type are written for you (the lecture uses getter methods; records name them `book.author()`, `author.age()` and `author.gender()`).

~~~starter
import java.util.*;

enum Gender { FEMALE, MALE, OTHER }
record Author(String lastname, int age, Gender gender) { }
record Book(String title, Author author) { }

static Optional<Integer> minAge(List<Book> library) {
    return Optional.empty();
}
~~~
~~~check
import java.util.*;
Author a1 = new Author("Ng", 30, Gender.FEMALE), a2 = new Author("Roy", 26, Gender.FEMALE), a3 = new Author("Lee", 22, Gender.FEMALE),
       a4 = new Author("Kim", 24, Gender.MALE), a5 = new Author("Ito", 55, Gender.FEMALE), a6 = new Author("Fox", 25, Gender.FEMALE),
       a7 = new Author("Haas", 50, Gender.FEMALE), a8 = new Author("Tam", 28, Gender.OTHER);
List<Book> library = List.of(new Book("A", a1), new Book("B", a2), new Book("C", a3), new Book("D", a4), new Book("E", a5), new Book("F", a7));
Check.check("minAge(library)", Optional.of(26), () -> minAge(library));
Check.check("minAge(an author aged exactly 25 is included)", Optional.of(25), () -> minAge(List.of(new Book("A", a6), new Book("B", a1))));
Check.check("minAge(an author aged exactly 50 is included)", Optional.of(50), () -> minAge(List.of(new Book("A", a7), new Book("B", a5))));
Check.check("minAge(nobody matches)", Optional.empty(), () -> minAge(List.of(new Book("C", a3), new Book("D", a4), new Book("E", a5), new Book("G", a8))));
~~~
~~~solution
import java.util.*;

enum Gender { FEMALE, MALE, OTHER }
record Author(String lastname, int age, Gender gender) { }
record Book(String title, Author author) { }

static Optional<Integer> minAge(List<Book> library) {
    return library.stream()
                  .map(Book::author)
                  .filter(a -> a.gender() == Gender.FEMALE)
                  .map(Author::age)
                  .filter(age -> age >= 25)
                  .filter(age -> age <= 50)
                  .reduce(Integer::min);
}
~~~
```

## Recap

- `reduce(identity, f)` folds a stream into one value. `a` is the result so far, `b` is the next element, and the identity is the starting value and the answer for an empty stream (`0` for `+`, `1` for `*`).
- `reduce(f)` has no identity and returns an `Optional`, which is empty for an empty stream. Assigning it to an `int` does not compile.
- The accumulator should be associative, so grouping does not change the answer. Sum, product and max are. Subtraction and division are not.
- `condition ? x : y` picks one of two values. `reduce((a, b) -> b.plays() > a.plays() ? b : a)` picks a winner: `>` keeps the earlier element on a tie, `>=` takes the later one.
- Map, filter and reduce each say what happens at one stage. The pipeline stays short, and nothing in it is a loop counter.
