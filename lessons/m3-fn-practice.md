# Course practice: lambdas

Mixed practice on lambdas, functional interfaces, capturing and comparators. Streams come in the next unit, so none are used here.

## From Lecture 15, Class Activity 1

This is the lecture's activity (slide 13). The method wrapper and the checks are new.

```code
title: Longest first, ties A to Z
mode: method
hint: The slide's own hint: `String.length()` and `String.compareTo()`.
hint: Build the comparator in the method, then call `names.sort(thatComparator)`. `sort` changes the list itself.
hint: In the lambda, `int gap = s2.length() - s1.length();` puts the longer string first. If `gap != 0`, return it. Otherwise return `s1.compareTo(s2)`.
Write a `Comparator<String>` as a lambda that orders strings by length, longest first, breaking ties lexicographically (A before Z). Then sort a `List<String>` with it.

Write `static List<String> sortLongestFirst(List<String> names)`. It sorts `names` with your comparator and returns `names`.

~~~starter
import java.util.*;

static List<String> sortLongestFirst(List<String> names) {
    return names;
}
~~~
~~~check
import java.util.*;
Check.check("Charlie, Alice, Bob, David", List.of("Charlie", "Alice", "David", "Bob"), () -> sortLongestFirst(new ArrayList<>(List.of("Charlie", "Alice", "Bob", "David"))));
Check.check("empty list", List.of(), () -> sortLongestFirst(new ArrayList<>()));
Check.check("same length, reverse alphabet in", List.of("ant", "bee", "cat"), () -> sortLongestFirst(new ArrayList<>(List.of("cat", "bee", "ant"))));
~~~
~~~solution
import java.util.*;

static List<String> sortLongestFirst(List<String> names) {
    Comparator<String> byLengthDesc = (s1, s2) -> {
        int gap = s2.length() - s1.length();
        if (gap != 0) {
            return gap;
        }
        return s1.compareTo(s2);
    };
    names.sort(byLengthDesc);
    return names;
}
~~~
```

## Which interface?

```quiz
Which of these pairings are right? Select all that are.

- [x] `s -> s.isEmpty()`, with `s` a `String`, is a `Predicate<String>`.
- [ ] `s -> s.length()`, with `s` a `String`, is a `Predicate<String>`. :: `length()` gives an `int`, not true or false. One value in and a different value out is a `Function<String, Integer>`.
- [x] `() -> "hello"` is a `Supplier<String>`.
- [ ] `x -> System.out.println(x)` is a `Function<String, String>`. :: `println` gives nothing back, so there is no `String` to return. One value in and nothing out is a `Consumer<String>`.
- [ ] `(a, b) -> a + b`, adding two `Integer`s, is a `Function<Integer, Integer>`. :: A `Function` takes one value. Two values in and one out is a `BiFunction<Integer, Integer, Integer>`.
- [x] `(a, b) -> a.length() - b.length()`, with `a` and `b` `String`s, is a `Comparator<String>`.

> Ask what goes in and what comes out. One in, `boolean` out: `Predicate`. One in, a value out: `Function`. Nothing in: `Supplier`. Nothing out: `Consumer`. Two in, one out: `BiFunction`. Two in, an `int` that says which goes first: `Comparator`.
```

## Effectively final

```quiz
This method does not compile. The error is "local variables referenced from a lambda expression must be final or effectively final", reported on line 3. Which changes would fix it? Select all that do.

~~~java
1  int min = 2;
2  List<String> words = new ArrayList<>();
3  Predicate<String> ok = s -> s.length() >= min;
4  Consumer<String> keep = s -> words.add(s);
5  min = 3;
~~~

- [x] Delete line 5.
- [x] Write `s.length() >= 2` on line 3, so the lambda no longer uses `min`.
- [ ] Write `final int min = 2;` on line 1. :: Then line 5 is the error instead: a `final` variable can never be given a new value.
- [ ] Move line 5 above line 3. :: `min` would then be set twice (`int min = 2`, then `min = 3`), so it is still not effectively final.
- [ ] Change line 4 to `Consumer<String> keep = s -> { words.add(s); };` :: Line 4 was never the problem. Adding to `words` does not reassign the variable `words`.

> A captured variable must never be reassigned after it is set, anywhere in the method, even after the lambda. Line 5 reassigns `min`, so removing it, or not capturing `min`, fixes the error. Reordering still leaves two assignments. Line 4 is fine, because it only changes the list that `words` points to.
```

## Comparator with two tie-breaks

```code
title: Three rules in a row
mode: method
hint: Work through the rules in order. Each one that finds a difference returns right away; if it finds none, go on to the next rule.
hint: Rule 1: `int gap = b.length() - a.length();` then `if (gap != 0) return gap;`. Rule 2: do the same with the last characters, `a.charAt(a.length() - 1) - b.charAt(b.length() - 1)`.
hint: After both `if`s, the last line is `return a.compareTo(b);`.
Write `static Comparator<String> ranked()`. It orders non-empty strings by three rules, in this order:

1. longer strings first;
2. when the lengths are equal, the smaller last character first;
3. when the last characters are also equal, alphabetical order.

For example, `["dog", "bad", "cod", "zebra", "pa"]` sorts to `["zebra", "bad", "cod", "dog", "pa"]`. `zebra` is longest. Next come the three 3-letter words: `bad` and `cod` both end in `d`, so they come first, in alphabetical order, then `dog`, which ends in `g`. `pa` is last.

~~~starter
import java.util.*;

static Comparator<String> ranked() {
    return (a, b) -> b.length() - a.length();
}
~~~
~~~check
import java.util.*;
Check.check("the example list", List.of("zebra", "bad", "cod", "dog", "pa"), () -> { List<String> n = new ArrayList<>(List.of("dog", "bad", "cod", "zebra", "pa")); n.sort(ranked()); return n; });
Check.check("last letter breaks a length tie", List.of("ca", "ab", "xz"), () -> { List<String> n = new ArrayList<>(List.of("xz", "ca", "ab")); n.sort(ranked()); return n; });
Check.check("alphabetical breaks a last-letter tie", List.of("ab", "cb", "zb"), () -> { List<String> n = new ArrayList<>(List.of("zb", "ab", "cb")); n.sort(ranked()); return n; });
~~~
~~~solution
import java.util.*;

static Comparator<String> ranked() {
    return (a, b) -> {
        int gap = b.length() - a.length();
        if (gap != 0) {
            return gap;
        }
        gap = a.charAt(a.length() - 1) - b.charAt(b.length() - 1);
        if (gap != 0) {
            return gap;
        }
        return a.compareTo(b);
    };
}
~~~
```

## Functions in, functions out

```code
title: Count what passes a test
mode: method
hint: The `test` parameter is a `Predicate<String>`. You call it with `test.test(word)`.
hint: Loop over `words`, keep a counter, and add 1 whenever `test.test(word)` is true.
hint: `int count = 0; for (String w : words) { if (test.test(w)) count++; } return count;`
Write `static int countMatching(List<String> words, Predicate<String> test)`. It returns how many words make `test` true.

For example, `countMatching(List.of("a", "bb", "cc"), s -> s.length() == 2)` is `2`.

~~~starter
import java.util.*;
import java.util.function.*;

static int countMatching(List<String> words, Predicate<String> test) {
    return 0;
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
Check.check("length 2 in [a, bb, cc]", 2, () -> countMatching(List.of("a", "bb", "cc"), s -> s.length() == 2));
Check.check("starts with b in [bob, ann, bea]", 2, () -> countMatching(List.of("bob", "ann", "bea"), s -> s.startsWith("b")));
Check.check("empty list", 0, () -> countMatching(List.of(), s -> true));
~~~
~~~solution
import java.util.*;
import java.util.function.*;

static int countMatching(List<String> words, Predicate<String> test) {
    int count = 0;
    for (String w : words) {
        if (test.test(w)) {
            count++;
        }
    }
    return count;
}
~~~
```

```code
title: A function that makes a new function
mode: method
hint: The method returns a `Function<Integer, Integer>`, so the return statement is a lambda: `return x -> ...;`.
hint: Inside the lambda, apply `f` to `x`, and apply `f` again to the result.
hint: `return x -> f.apply(f.apply(x));`. `f` is a parameter that never changes, so the lambda may use it.
Write `static Function<Integer, Integer> twice(Function<Integer, Integer> f)`. It returns a new function that applies `f` two times.

For example, `twice(n -> n + 3).apply(10)` is `16`.

~~~starter
import java.util.function.*;

static Function<Integer, Integer> twice(Function<Integer, Integer> f) {
    return x -> x;
}
~~~
~~~check
import java.util.function.*;
Check.check("twice(n -> n + 3).apply(10)", 16, () -> twice(n -> n + 3).apply(10));
Check.check("twice(n -> n * n).apply(3)", 81, () -> twice(n -> n * n).apply(3));
Check.check("twice is reusable", true, () -> { Function<Integer, Integer> g = twice(n -> n + 1); return g.apply(0) == 2 && g.apply(10) == 12; });
~~~
~~~solution
import java.util.function.*;

static Function<Integer, Integer> twice(Function<Integer, Integer> f) {
    return x -> f.apply(f.apply(x));
}
~~~
```

## Method references

```quiz
`Book` has a method `String getAuthor()`. `Book::getAuthor` can stand in for which lambda?

- [ ] `() -> Book.getAuthor()` :: `getAuthor` is an instance method, so it needs a book to be called on. A reference with no parameter has no book.
- [x] `b -> b.getAuthor()`
- [ ] `(b, a) -> b.getAuthor(a)` :: `getAuthor` takes no arguments, so only the book is passed in, and the lambda has one parameter.

> `Book::getAuthor` names an instance method. The parameter becomes the object the method is called on, which gives `b -> b.getAuthor()`, a `Function<Book, String>`.
```
