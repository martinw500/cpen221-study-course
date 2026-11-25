# Lambdas and method references

Until now, methods were things you **call**. A **lambda** lets you treat a piece of behaviour as a value: store it in a variable, pass it to another method, and let that method call it later. That is how you sort with a custom order, and it is what makes streams (the next three lessons) possible.

**By the end of this lesson you can:**

- write lambdas in their short and long forms
- say which functional interface a lambda matches (`Predicate`, `Function`, `Consumer`, `Supplier`, `Comparator`)
- write a comparator with a tie-break
- explain which outside variables a lambda may use, and why
- turn a lambda into a method reference like `String::length`

```video
DwtPWZn6T1A | Anonymous inner classes (what a lambda replaces) · Coding with John · 6 min
tj5sLSFjVj4 | Lambda expressions · Coding with John · 13 min
TiAFIIgba98 | Comparators explained · Nico is LOST · 3 min
```

A lambda is a method with no name. You write the parameters, an arrow, and the body:

```java
(int x, int y) -> { return x + y; }   // full form
(x, y) -> x + y                       // types inferred, one expression, no braces
x -> x * x                            // one parameter: no parentheses needed
() -> 42                              // no parameters
```

Without braces, the body must be a single expression, and its value is returned. With braces, you write statements, and you need `return` to give back a value.


## 1. Where does a lambda get its type?

Java has no "function type". A lambda has to be assigned to a **functional interface**: an interface with exactly one abstract method. The lambda becomes the body of that method.

```java
Comparator<String> byLength = (a, b) -> a.length() - b.length();
// Comparator's one method is: int compare(String a, String b)
byLength.compare("hi", "hello");   // -3
```

Before Java 8, the same thing took an anonymous class. Everything except the body was fixed by `Comparator<String>`:

```java
Comparator<String> byLength = new Comparator<String>() {
    public int compare(String a, String b) { return a.length() - b.length(); }
};
```

The four functional interfaces you will see most, all in `java.util.function`:

| Interface | Its method | Shape | Used by |
| --- | --- | --- | --- |
| `Predicate<T>` | `boolean test(T t)` | T to true/false | `filter` |
| `Function<T, R>` | `R apply(T t)` | T to R | `map` |
| `Consumer<T>` | `void accept(T t)` | T to nothing | `forEach` |
| `Supplier<T>` | `T get()` | nothing to T | factories |

`BiFunction<T, U, R>` is `R apply(T t, U u)`. `Comparator<T>` is `int compare(T a, T b)`: negative means a comes first, 0 means tie, positive means b comes first.

### Worked example: a comparator with a tie-break

Sort by length, and when two strings have the same length, alphabetically. The `? :` operator picks between two values: `condition ? valueIfTrue : valueIfFalse`.

```java
Comparator<String> c = (a, b) ->
        a.length() != b.length()
            ? a.length() - b.length()   // different lengths: shorter first
            : a.compareTo(b);           // same length: alphabetical
```

`a.compareTo(b)` is the built-in alphabetical comparison for strings: negative if `a` comes first. You will need exactly this shape in the exercise.

**From the lecture.** Longest first, ties alphabetical:

```java
Comparator<String> byLengthDesc = (s1, s2) -> {
    int gap = s2.length() - s1.length();      // s2 first: longest first
    return (gap != 0) ? gap : s1.compareTo(s2);
};
List<String> names = Arrays.asList("Charlie", "Alice", "Bob", "David");
names.sort(byLengthDesc);
```

```quiz
What is `names` after the sort above? Type it like `[A, B, C, D]`.
= [Charlie, Alice, David, Bob]
= Charlie, Alice, David, Bob
> Lengths: Charlie 7, Alice 5, David 5, Bob 3. Longest first gives Charlie, then the two 5s, then Bob. Alice and David tie on length, so alphabetical order puts Alice first. (This works with `Arrays.asList`, which can be sorted in place. `List.of` would throw on `sort`, because it is unmodifiable.)
```

```quiz
Which of these is a valid `Predicate<String>`?
- [ ] `s -> s.length()`
- [x] `s -> s.isEmpty()`
- [ ] `(s, t) -> s.equals(t)`
- [ ] `() -> true`
> `Predicate<String>` takes one `String` and returns `boolean`. `s.length()` returns an `int`, so that is a `Function<String, Integer>`. Two parameters would be a `BiPredicate`. No parameters would be a `Supplier<Boolean>`.
```

## 2. Capturing variables

A lambda can use local variables from the method around it, as long as they are **effectively final**: never reassigned after they are set.

```java
int limit = 3;
Predicate<String> isLong = s -> s.length() > limit;   // fine: limit is never reassigned
limit = 4;                                             // now the line above does not compile
```

The rule is about reassigning the variable, not about mutating the object it points to. This compiles, and it is a classic bug:

```java
List<Integer> seen = new ArrayList<>();
nums.parallelStream().map(e -> { seen.add(e); return e * 2; }).toList();
// seen is never reassigned, so it compiles. But several threads add to one ArrayList
// at once, which can lose elements or throw. Lambdas in map and filter should not
// touch anything outside themselves.
```

```quiz
Does this compile?

~~~java
int count = 0;
List.of("a", "b").forEach(s -> count++);
~~~
- [ ] Yes, and `count` becomes 2
- [x] No
> `count++` reassigns `count`, so `count` is not effectively final and the lambda cannot capture it. The error is "local variables referenced from a lambda expression must be final or effectively final". To count with streams, use `.count()` instead of a counter.
```

## 3. Method references

When a lambda's whole body is one method call, you can write a method reference instead. Same type, same behaviour.

| Lambda | Method reference | Kind |
| --- | --- | --- |
| `s -> s.toUpperCase()` | `String::toUpperCase` | method on the parameter |
| `b -> b.getTitle()` | `Book::getTitle` | getter on the parameter |
| `(a, b) -> Integer.max(a, b)` | `Integer::max` | static method |
| `x -> System.out.println(x)` | `System.out::println` | method on a fixed object |
| `() -> new ArrayList<>()` | `ArrayList::new` | constructor |

```quiz
`Book` has a method `int getPages()`. Which is the same as `Book::getPages`?
- [ ] `() -> Book.getPages()`
- [x] `b -> b.getPages()`
- [ ] `(b, p) -> b.getPages(p)`
> `Book::getPages` names an instance method, so the parameter becomes the object the method is called on: `b -> b.getPages()`. Its type is `Function<Book, Integer>`.
```

```quiz
What does this print?

~~~java
Comparator<String> c = (a, b) -> b.length() - a.length();
List<String> names = new ArrayList<>(List.of("Bob", "Alice", "Charlie"));
names.sort(c);
System.out.println(names.get(0));
~~~
= Charlie
> `b.length() - a.length()` is positive when `b` is longer, which puts `b` first. So this sorts longest first, and Charlie (7 letters) is first.
```

## Recap

- A lambda is a method with no name: `(params) -> expression` or `(params) -> { statements; }`.
- A lambda's type is a **functional interface**: an interface with exactly one abstract method. `Predicate` (to boolean), `Function` (to a value), `Consumer` (to nothing), `Supplier` (from nothing), `Comparator` (compare two).
- A comparator returns negative (a first), 0 (tie) or positive (b first). Use `? :` for a tie-break.
- A lambda may use outside local variables only if they are never reassigned (effectively final). Mutating the object they point to still compiles, and is still a bug waiting to happen.
- `x -> x.length()` can be written `String::length`.

## Your turn

Open the file, replace each `null` with a lambda or method reference, and run the quick tests. The comments in the file tell you what each method should return.

```exercise
title: Write five functions as values
file: src/main/java/practice/streams/Lambdas.java
smoke: practice.streams.LambdasSmokeTest
grade: practice.streams.LambdasGradeTest
solution: solutions/Lambdas.java
```
