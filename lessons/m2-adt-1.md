# What an abstract data type is

```video
8OdOs6oyKRw | Introduction to Abstract Data Types (ADTs) and the List ADT · Gina Sprint · 12 min
```

By the end of this lesson you can describe a type by the operations it offers instead of the fields it stores, and sort any operation into one of four kinds: creator, producer, observer or mutator.

## Step 1: A type is what you can do with it

You use `ArrayList` every day, but you have never needed to know how it stores its elements. It could use an array, a chain of nodes, or something cleverer. You only call `add`, `get` and `size`.

That is an **abstract data type** (ADT): a type that is described by its **operations** (the methods a client can call) and what each one promises, not by its fields. A **client** is any code that uses the type.

Two words matter here:

- The **abstract value** is what the object means to a client. For a list, it is "a sequence of elements". For a counter, it is "a number".
- The **representation**, or **rep**, is the fields the class actually uses to store that value.

Many different reps can stand for the same abstract value. A counter could store one `int`, or a list with one entry per tick. A client who only calls `increment()` and `value()` cannot tell which one you chose.

```java
class Counter {
    private int count;                      // the rep: one int

    Counter() { count = 0; }
    void increment() { count++; }
    int value() { return count; }
}
```

The client's view is only "it starts at 0, `increment` adds one, `value` tells me the number".

```quiz
A `Fraction` class stores two `int` fields, `top` and `bottom`. The object `new Fraction(1, 2)` holds `top = 1, bottom = 2`. The object `new Fraction(2, 4)` holds `top = 2, bottom = 4`. Which statement is true?

- [x] They have different reps but the same abstract value: one half.
- [ ] They have different abstract values, because their fields differ. :: The fields are the rep. A client who thinks about numbers sees both as the number one half.
- [ ] They have the same rep and the same abstract value. :: The fields hold different numbers, so the reps are different.
- [ ] They have the same rep but different abstract values. :: It is the other way around: the fields differ, but the meaning is the same.

> The abstract value is what a client thinks the object is: the number one half. The rep is just how this class chose to store it. Two different reps can mean the same thing, which is why a client must not depend on the fields.
```

```code
title: Your own counter
mode: class
hint: A counter needs somewhere to remember its number. Add one `int` field.
hint: `increment()` should change that field, and `value()` should return it.
hint: Fields start at `0` by default, so `private int count;` with `count++;` and `return count;` is enough.
Write `Counter`. A new counter has value `0`. Each call to `increment()` adds `1`. `value()` returns the current number.

You choose the rep. The checks only call the three operations.

~~~starter
class Counter {
    Counter() { }

    void increment() { }

    int value() {
        return 0;
    }
}
~~~
~~~check
Counter c = new Counter();
Check.check("value() of a new counter", 0, () -> c.value());
c.increment();
c.increment();
c.increment();
Check.check("value() after 3 increments", 3, () -> c.value());
~~~
~~~solution
class Counter {
    private int count;

    Counter() { }

    void increment() {
        count++;
    }

    int value() {
        return count;
    }
}
~~~
```

## Step 2: Four kinds of operation

Every operation of an ADT `T` is one of four kinds. Ask two questions: does it take a `T`, and does it give back a `T`?

| Kind | What it does | Examples |
| --- | --- | --- |
| **Creator** | Makes a `T` from things that are not a `T`. | `new ArrayList<>()`, `List.of(1, 2)`, the literal `"hi"` |
| **Producer** | Takes a `T` and makes a **new** `T`. The old one is not changed. | `s.concat("!")`, `s.toUpperCase()`, `List.copyOf(list)` |
| **Observer** | Takes a `T` and returns something else (a number, a boolean, an element). | `s.length()`, `list.size()`, `list.get(0)`, `list.contains(x)` |
| **Mutator** | Changes the object it is called on. | `list.add(x)`, `list.remove(0)`, `Collections.sort(list)` |

One rule settles the hard cases: **if an operation changes the object, it is a mutator, whatever it returns.** `list.remove(0)` returns the removed element, but it also shrinks the list, so it is a mutator.

Here is a producer and a mutator side by side:

```java
List<String> a = new ArrayList<>(List.of("x"));
List<String> b = List.copyOf(a);   // producer: a new list; a is untouched
a.add("y");                        // mutator: a itself changes
```

```quiz
Which of these operations are observers? Select all.

- [x] `s.length()` on a `String`
- [ ] `s.toUpperCase()` on a `String` :: It returns a new `String`, not a number or flag. A `String` in, a `String` out is a producer.
- [ ] `list.add("x")` on a `List<String>` :: It changes the list. A change makes it a mutator, even though `add` also returns a `boolean`.
- [x] `list.get(0)` on a `List<String>`
- [ ] `new ArrayList<String>()` :: It takes no list and makes one. That is a creator.
- [x] `list.contains("x")` on a `List<String>`

> An observer takes the object and reports something about it, without changing it and without making a new one of the same type. `length`, `get` and `contains` all do that.
```

```code
title: A mutator and a producer
mode: class
hint: A mutator changes the shelf it is called on, so `count()` should see the change. Here you only write `count()` and `copy()`.
hint: `copy()` must build a brand new `Shelf`. Loop over `books` and call `add` on the new shelf.
hint: `Shelf s = new Shelf(); for (String b : books) s.add(b); return s;`
`Shelf` is partly written for you. `add` is a mutator and is done. Write the other two:

- `int count()`, an observer: how many books are on the shelf.
- `Shelf copy()`, a producer: a new shelf with the same books. Adding to the copy must not change the original.

~~~starter
import java.util.ArrayList;
import java.util.List;

class Shelf {
    private final List<String> books = new ArrayList<>();

    void add(String book) {
        books.add(book);
    }

    int count() {
        return 0;
    }

    Shelf copy() {
        return this;
    }
}
~~~
~~~check
Shelf s = new Shelf();
s.add("Dune");
s.add("Emma");
Check.check("count() with 2 books", 2, () -> s.count());
Shelf t = s.copy();
Check.check("copy().count()", 2, () -> t.count());
t.add("Ulysses");
Check.check("original count after adding to the copy", 2, () -> s.count());
Check.check("copy count after adding to it", 3, () -> t.count());
~~~
~~~solution
import java.util.ArrayList;
import java.util.List;

class Shelf {
    private final List<String> books = new ArrayList<>();

    void add(String book) {
        books.add(book);
    }

    int count() {
        return books.size();
    }

    Shelf copy() {
        Shelf s = new Shelf();
        for (String b : books) s.add(b);
        return s;
    }
}
~~~
```

## Step 3: Mutable and immutable ADTs

A **mutable** ADT has mutators: you change the object in place. `ArrayList` and `StringBuilder` are mutable. An **immutable** ADT has no mutators, so its abstract value never changes after it is created. `String` is immutable.

An immutable ADT still needs a way to "change" things. It uses producers instead: you get a new object with the new value. Compare these two, which both build `"hello!"`:

```java
String s = "hello";
String t = s.concat("!");        // producer: t is "hello!", s is still "hello"

StringBuilder sb = new StringBuilder("hello");
sb.append("!");                  // mutator: sb itself is now "hello!"
```

Look at the return value. `sb.append("!")` returns the same `StringBuilder` (so calls can be chained), but it also changed it. By the mutator rule, it is a mutator.

```quiz
`StringBuilder.append(String)` returns a `StringBuilder`. Which kind of operation is it?

- [ ] Producer :: A producer leaves the original alone and makes a new object. `append` changes the one you call it on.
- [ ] Observer :: An observer does not change anything. `append` changes the builder's contents.
- [x] Mutator
- [ ] Creator :: A creator takes no object of the type. `append` is called on a `StringBuilder`.

> `append` changes the builder it is called on, and the returned value is that same object. A change always makes it a mutator, whatever it returns.
```

```code
title: An immutable score
mode: class
hint: Fields are `private final`, and `plus` must not change them.
hint: `plus` should return a new `Score`: `new Score(...)` with the new total.
hint: `return new Score(points + extra);`
`Score` is an immutable ADT: its value never changes. Write it with:

- a creator: `Score(int points)`
- an observer: `int points()`
- a producer: `Score plus(int extra)`, which returns a **new** `Score` with `extra` more points and leaves this one alone

~~~starter
class Score {
    Score(int points) { }

    int points() {
        return 0;
    }

    Score plus(int extra) {
        return this;
    }
}
~~~
~~~check
Score first = new Score(10);
Check.check("points() of Score(10)", 10, () -> first.points());
Score second = first.plus(5);
Check.check("plus(5).points()", 15, () -> second.points());
Check.check("original points after plus(5)", 10, () -> first.points());
Check.check("plus returns a different object", true, () -> first != second);
~~~
~~~solution
class Score {
    private final int points;

    Score(int points) {
        this.points = points;
    }

    int points() {
        return points;
    }

    Score plus(int extra) {
        return new Score(points + extra);
    }
}
~~~
```

## Step 4: Put it together: a Playlist

Design the ADT first, then pick the fields. Here is a mutable `Playlist` of song titles, written the way a client would see it. Notice that the specs talk only about the playlist, never about fields.

| Operation | Spec |
| --- | --- |
| `Playlist()` | Makes an empty playlist. |
| `void add(String title)` | Adds `title` at the end. |
| `int size()` | Returns how many titles are in the playlist. |
| `String titleAt(int i)` | Returns the `i`th title (the first is `0`). Requires `0 <= i < size()`. |
| `Playlist reversed()` | Returns a new playlist with the same titles in the opposite order. This playlist is not changed. |

```quiz
Match the kinds to the `Playlist` operations. Which statement is true?

- [ ] `reversed()` is a mutator, because it changes the order. :: It leaves this playlist alone and returns a new one. The order change is in the new object.
- [ ] `size()` is a producer, because it returns a new value. :: A producer returns a new `Playlist`. `size()` returns an `int`, so it is an observer.
- [x] `Playlist()` is a creator, `add` is a mutator, `size` and `titleAt` are observers, and `reversed` is a producer.
- [ ] `add` is a producer, because it adds a new title. :: `add` changes the playlist it is called on and returns nothing, so it is a mutator.

> Ask what it takes and what it gives back. `reversed` takes a `Playlist` and gives a new `Playlist`: producer. `add` changes the object: mutator. `size` and `titleAt` report something and change nothing: observers. The constructor takes no playlist: creator.
```

```code
title: Build the Playlist
mode: class
hint: The rep is your choice. A `List<String>` field is the easiest: the abstract value is a sequence, and a list stores a sequence.
hint: `reversed()` should build a new `Playlist` and call `add` on it for each title, from the last to the first.
hint: `for (int i = titles.size() - 1; i >= 0; i--) { r.add(titles.get(i)); }`
Write `Playlist` from the table above. Pick your own fields.

~~~starter
class Playlist {
    Playlist() { }

    void add(String title) { }

    int size() {
        return 0;
    }

    String titleAt(int i) {
        return null;
    }

    Playlist reversed() {
        return this;
    }
}
~~~
~~~check
Playlist p = new Playlist();
Check.check("size() of a new playlist", 0, () -> p.size());
p.add("Intro");
p.add("Verse");
p.add("Outro");
Check.check("size() after 3 adds", 3, () -> p.size());
Check.check("titleAt(0)", "Intro", () -> p.titleAt(0));
Check.check("titleAt(2)", "Outro", () -> p.titleAt(2));
Playlist r = p.reversed();
Check.check("reversed().titleAt(0)", "Outro", () -> r.titleAt(0));
Check.check("reversed().titleAt(2)", "Intro", () -> r.titleAt(2));
Check.check("original titleAt(0) after reversed()", "Intro", () -> p.titleAt(0));
r.add("Extra");
Check.check("original size after adding to the reversed copy", 3, () -> p.size());
~~~
~~~solution
import java.util.ArrayList;
import java.util.List;

class Playlist {
    private final List<String> titles = new ArrayList<>();

    Playlist() { }

    void add(String title) {
        titles.add(title);
    }

    int size() {
        return titles.size();
    }

    String titleAt(int i) {
        return titles.get(i);
    }

    Playlist reversed() {
        Playlist r = new Playlist();
        for (int i = titles.size() - 1; i >= 0; i--) {
            r.add(titles.get(i));
        }
        return r;
    }
}
~~~
```

## Recap

- An **ADT** is a type described by its operations and what they promise, not by its fields.
- The **abstract value** is what a client thinks the object is. The **rep** is the fields that store it, and many reps can mean the same value.
- Operations are **creators** (make a `T` from no `T`), **producers** (new `T` from a `T`), **observers** (report something) and **mutators** (change the object).
- If an operation changes the object, it is a mutator, whatever it returns.
- A mutable ADT changes with mutators. An immutable ADT has producers instead, and its value never changes.
