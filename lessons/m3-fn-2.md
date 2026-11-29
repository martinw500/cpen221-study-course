# Comparators and method references

```video
lwwIZuwYmNI | Java 8 Lambda Basics 21 - Method References · Java Brains · 10 min
ZA2oNhtNk3w | Comparator vs Comparable in Java · Telusko · 16 min
```

By the end of this lesson you can build a sort order with a tie-break, either by hand or with `Comparator.comparing(...).thenComparing(...)`, and shorten a lambda that only calls one method into a method reference like `String::length`.

## Step 1: A comparator with a tie-break

Recall from the last lesson that a `Comparator<T>` has one method, `compare(a, b)`. It returns a negative number when `a` goes first, 0 for a tie, and a positive number when `b` goes first.

Often one rule is not enough, because two items can tie. Sorting words only by length leaves `"cat"` and `"dog"` in whatever order they started in. A **tie-break** is a second rule used only when the first one says "tie". In a lambda with braces, it looks like this:

```java
// shorter words first; when the lengths are equal, alphabetical
Comparator<String> c = (a, b) -> {
    int gap = a.length() - b.length();   // rule 1
    if (gap != 0) {
        return gap;                       // the words differ in length: rule 1 decides
    }
    return a.compareTo(b);                // tie: rule 2 decides
};
```

`a.compareTo(b)` is the built-in alphabetical comparison for strings. It is negative when `a` comes first. The key lines are `if (gap != 0) return gap;` (rule 1 settles it) and the last `return` (rule 1 tied, so rule 2 settles it).

Which way round you subtract matters. `a - b` puts the smaller first. `b - a` puts the bigger first.

```code
title: Last letter, then alphabetical
mode: method
hint: Start like the example: `int gap = ...;` for the first rule, then `if (gap != 0) { return gap; }`.
hint: The first rule compares the last characters: `a.charAt(a.length() - 1) - b.charAt(b.length() - 1)`.
hint: After the `if`, `return a.compareTo(b);` is the tie-break.
Write `static Comparator<String> lastLetterThenAlpha()`. It orders strings by their last character. When two strings end in the same character, it puts them in alphabetical order.

For example, `["zb", "ax", "ab"]` sorts to `["ab", "zb", "ax"]`: `ab` and `zb` both end in `b`, so they go alphabetically, and `ax` ends in `x`, which is later.

~~~starter
import java.util.*;

static Comparator<String> lastLetterThenAlpha() {
    return (a, b) -> a.charAt(a.length() - 1) - b.charAt(b.length() - 1);
}
~~~
~~~check
import java.util.*;
Check.check("sorting [zb, ax, ab]", List.of("ab", "zb", "ax"), () -> { List<String> n = new ArrayList<>(List.of("zb", "ax", "ab")); n.sort(lastLetterThenAlpha()); return n; });
Check.check("sorting [tea, sea, pet, at]", List.of("sea", "tea", "at", "pet"), () -> { List<String> n = new ArrayList<>(List.of("tea", "sea", "pet", "at")); n.sort(lastLetterThenAlpha()); return n; });
Check.check("compare(\"b\", \"b\")", 0, () -> lastLetterThenAlpha().compare("b", "b"));
~~~
~~~solution
import java.util.*;

static Comparator<String> lastLetterThenAlpha() {
    return (a, b) -> {
        int gap = a.charAt(a.length() - 1) - b.charAt(b.length() - 1);
        if (gap != 0) {
            return gap;
        }
        return a.compareTo(b);
    };
}
~~~
```

```quiz
This comparator is used to sort `["pear", "fig", "plum", "kiwi"]`. What is the order afterwards? Type the list like `[a, b, c, d]`.

~~~java
Comparator<String> c = (a, b) -> {
    int gap = b.length() - a.length();
    if (gap != 0) {
        return gap;
    }
    return a.compareTo(b);
};
~~~

= [kiwi, pear, plum, fig]
= kiwi, pear, plum, fig
hint: Look at which way round the first rule subtracts: `b.length() - a.length()`. Is the longer word first or last?
hint: The lengths are 4, 3, 4, 4. The three 4-letter words come before `fig`. Order those three alphabetically.

> `b.length() - a.length()` is positive when `b` is longer, which puts `b` first, so longer words come first. `kiwi`, `pear` and `plum` all have 4 letters, so the tie-break sorts them alphabetically, and `fig` (3 letters) is last.
```

## Step 2: Method references

Look at these two lambdas. In each, the whole body is one method call on the parameter.

```java
Function<String, Integer> a = s -> s.length();
Function<String, Integer> b = String::length;       // the same thing
```

`String::length` is a **method reference**. It is a shorter way to write a lambda that only calls one method. It has the same type and does the same thing. Read `String::length` as "the `length` method of `String`".

There are four forms. Here is each one next to its lambda:

| Method reference | Same as the lambda | What it means |
| --- | --- | --- |
| `String::toUpperCase` | `s -> s.toUpperCase()` | call a method on the parameter |
| `Integer::max` | `(a, b) -> Integer.max(a, b)` | call a static method with the parameters |
| `System.out::println` | `x -> System.out.println(x)` | call a method on one fixed object, passing the parameter |
| `ArrayList::new` | `() -> new ArrayList<>()` | call a constructor |

You write only the name, with no parentheses and no arguments after `::`. Java works out the parameters from the interface the reference is assigned to.

A lambda can **not** be a method reference when it does more than call one method. `s -> s.length() > 3` also compares the result, so there is no method called "length greater than 3" to point at. That one stays a lambda.

```quiz
Which lambda can be written as a method reference?

- [ ] `s -> s.length() > 3` :: It calls `length` and then compares the answer with 3. A method reference can only name one method, with nothing added.
- [x] `s -> s.trim()`
- [ ] `s -> s + "!"` :: This is not a method call at all; it is the `+` operator.
- [ ] `(a, b) -> a.length() - b.length()` :: This calls `length` twice and subtracts. No single method does that.

> `s -> s.trim()` only calls one method on its parameter, so it is `String::trim`. The others add an operator or a second step on top of a call.
```

```code
title: Pick the method to point at
mode: method
hint: Each answer is a single `return` with `::` in it, and no `->`. First ask: which existing method already does the job?
hint: `String` has a method that gives the lower-case version of a string: `toLowerCase()`. `Integer` has a static method for the smaller of two numbers, the partner of `Integer.max`.
hint: `return String::toLowerCase;` and `return Integer::min;`
Each method below returns a lambda that does the wrong thing. Replace each lambda with a **method reference** that does what the comment says. Write `::`, not `->`: the checks only test what the function does, so a lambda would also pass, but the point here is to pick the one method to name.

~~~starter
import java.util.function.*;

// the string in lower case: "HeLLo" gives "hello"
static Function<String, String> lower() {
    return s -> s;
}

// the smaller of the two numbers
static BiFunction<Integer, Integer, Integer> smaller() {
    return (a, b) -> a;
}
~~~
~~~check
import java.util.function.*;
Check.check("lower().apply(\"HeLLo\")", "hello", () -> lower().apply("HeLLo"));
Check.check("smaller().apply(7, 3)", 3, () -> smaller().apply(7, 3));
Check.check("smaller().apply(2, 9)", 2, () -> smaller().apply(2, 9));
~~~
~~~solution
import java.util.function.*;

// the string in lower case: "HeLLo" gives "hello"
static Function<String, String> lower() {
    return String::toLowerCase;
}

// the smaller of the two numbers
static BiFunction<Integer, Integer, Integer> smaller() {
    return Integer::min;
}
~~~
```

## Step 3: Comparators built from pieces

Writing `if (gap != 0)` by hand works, but `Comparator` has ready-made building blocks, and they use method references.

- `Comparator.comparing(f)` sorts by the value that the function `f` gives for each item. `Comparator.comparing(String::length)` sorts strings by length. For a key that is an `int`, use `Comparator.comparingInt(...)`.
- `.reversed()` flips a comparator.
- `.thenComparing(other)` adds a tie-break: use `other` only when the first comparator says tie.
- `Comparator.naturalOrder()` is the built-in order of the type itself: alphabetical for strings, smallest first for numbers.

```java
// shorter first, ties alphabetical: the same as the lambda in Step 1
Comparator<String> c = Comparator.comparingInt(String::length)
                                 .thenComparing(Comparator.naturalOrder());

// longer first, ties alphabetical
Comparator<String> d = Comparator.comparingInt(String::length).reversed()
                                 .thenComparing(Comparator.naturalOrder());
```

Read the chain in order: first by length, then flip it, and when lengths tie, alphabetical. `reversed()` only flips what came before it, so it goes before `thenComparing`. If it went last, it would flip the alphabetical tie-break too.

```quiz
Which comparator sorts strings with the **longest first**, and then alphabetically?

- [ ] `Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())` :: This sorts by length from short to long.
- [ ] `Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()).reversed()` :: `reversed()` at the end flips the whole chain, so ties would come out in reverse alphabetical order (`Z` before `A`).
- [x] `Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder())`
- [ ] `Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()).reversed()` :: The last `reversed()` flips the whole chain again: shortest first, and ties from `Z` to `A`.

> The first rule is length, flipped so long comes first. Only then comes the tie-break, left as it is, so ties stay alphabetical. The order you write the pieces is the order the rules are tried.
```

```code
title: Build it from pieces
mode: method
hint: The first rule is the number of characters, so start with `Comparator.comparingInt(String::length)`.
hint: Flip it with `.reversed()` so the longest word comes first, then add `.thenComparing(Comparator.naturalOrder())`.
hint: `return Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder());`
Write `static Comparator<String> longestFirst()` using `Comparator.comparingInt`, `reversed` and `thenComparing`, with no `if` and no `compareTo`. It orders strings longest first, ties alphabetical.

~~~starter
import java.util.*;

static Comparator<String> longestFirst() {
    return Comparator.naturalOrder();
}
~~~
~~~check
import java.util.*;
Check.check("sorting [kiwi, fig, pear, plum]", List.of("kiwi", "pear", "plum", "fig"), () -> { List<String> n = new ArrayList<>(List.of("kiwi", "fig", "pear", "plum")); n.sort(longestFirst()); return n; });
Check.check("sorting [b, a, ccc]", List.of("ccc", "a", "b"), () -> { List<String> n = new ArrayList<>(List.of("b", "a", "ccc")); n.sort(longestFirst()); return n; });
~~~
~~~solution
import java.util.*;

static Comparator<String> longestFirst() {
    return Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder());
}
~~~
```

## Step 4: Put it together

In the exercise you return five functions as values: a comparator with a tie-break, a predicate and a function that capture a parameter, a constructor reference and a method reference. Each method is one `return` statement. Open the file, replace each `null`, and run the quick tests. The comments in the file say what each method should do.

```exercise
title: Write five functions as values
file: src/main/java/practice/streams/Lambdas.java
smoke: practice.streams.LambdasSmokeTest
grade: practice.streams.LambdasGradeTest
solution: solutions/Lambdas.java
```

## Recap

- A comparator with a tie-break: compute the first rule's gap, return it if it is not 0, otherwise return the second rule. `b - a` puts bigger first, `a - b` puts smaller first.
- A method reference is a short lambda that only calls one method: `String::length`, `Integer::max`, `System.out::println`, `ArrayList::new`. A lambda that does more than one thing stays a lambda.
- `Comparator.comparing(...)` or `comparingInt(...)` starts a comparator, `reversed()` flips what came before it, and `thenComparing(...)` adds a tie-break.
