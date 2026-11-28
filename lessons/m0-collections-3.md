# Sets

```video
QvHBHuuddYk | Set and HashSet · Coding with John · 21 min
```

By the end of this lesson you can keep each value only once with a `HashSet` or `TreeSet`, use what `add` returns, combine sets, and see why your own objects need `equals` to work in a set. The video is long (21 minutes), so treat it as optional.

## Step 1: A set keeps each value once

A **set** is a collection that holds each value at most once. Adding a value that is already there does nothing. A set is the right tool when the question is "which different values are there?" and not "how many times, or in what order?". For example: which different words appear in a document?

```java
import java.util.*;

Set<String> seen = new HashSet<>();
seen.add("red");          // returns true: it was new, so it was added
seen.add("blue");         // true
seen.add("red");          // returns false: already there, the set is unchanged
seen.size()               // 2
seen.contains("red")      // true
seen.remove("blue");      // {red}
```

As with `List` and `Map`, write `Set` on the left and the real kind (`HashSet`) on the right. `add` returns a `boolean`: `true` if the value was new, `false` if the set already had it. A set has no `get(i)`, because it has no positions. To start a set from a list, pass the list to the constructor: `new HashSet<>(list)` holds each different value of `list` once. Java prints a set in square brackets, like a list: `[red]`. The comments and prompts in this lesson write sets the maths way, in curly brackets like `{red}`, as a reminder that a set has no positions. Two sets are `equals` when they hold the same values; order does not matter. The checks use `Set.of(...)`, a fixed set written in one line.

```code
title: How many different words?
hint: A set drops repeats on its own. How could you get the words into a set?
hint: The constructor takes a list: `new HashSet<>(words)` holds each different word once.
hint: The number of different words is the size of that set.
Write `static int distinctCount(List<String> words)` that returns how many different words are in `words`.

For example, `distinctCount(List.of("a", "b", "a"))` is `2`.

~~~starter
import java.util.*;

static int distinctCount(List<String> words) {
    return words.size();
}
~~~
~~~check
import java.util.*;
Check.check("distinctCount([a, b, a])", 2, () -> distinctCount(List.of("a", "b", "a")));
Check.check("distinctCount([])", 0, () -> distinctCount(List.of()));
Check.check("distinctCount([x, x, x, x])", 1, () -> distinctCount(List.of("x", "x", "x", "x")));
Check.check("distinctCount([p, q, r])", 3, () -> distinctCount(List.of("p", "q", "r")));
~~~
~~~solution
import java.util.*;

static int distinctCount(List<String> words) {
    return new HashSet<>(words).size();
}
~~~
```

```quiz
What does the last line print?

~~~java
Set<Integer> s = new HashSet<>();
boolean r1 = s.add(4);
boolean r2 = s.add(4);
boolean r3 = s.add(5);
System.out.println(r1 + " " + r2 + " " + r3 + " " + s.size());
~~~

= true false true 2
hint: `add` returns `true` only when the value was not in the set yet.
hint: The second `add(4)` finds the 4 already there, so it returns `false` and the size does not change.

> The first `add(4)` is new: `true`. The second finds the 4 already there: `false`, and nothing changes. `add(5)` is new: `true`. The set holds 4 and 5, so its size is `2`.
```

## Step 2: `HashSet` or `TreeSet`, and using `add`'s answer

Java has two common sets. A `HashSet` has no promised order and is very fast at `contains`. A `TreeSet` keeps its values sorted (alphabetical for Strings, smallest first for numbers). Like the map types in the previous lesson, you pick one with the type on the right:

```java
Set<String> a = new HashSet<>(List.of("pear", "apple", "pear", "fig"));  // no promised order
Set<String> b = new TreeSet<>(List.of("pear", "apple", "pear", "fig"));  // [apple, fig, pear]
```

Because `add` tells you whether the value was new, a set can answer "have I seen this before?" in one step, without a separate `contains`:

```java
Set<Integer> seen = new HashSet<>();
for (int x : nums) {
    if (!seen.add(x)) {      // add returned false: x was already there
        System.out.println("repeat: " + x);
    }
}
```

`!seen.add(x)` does two jobs at once: it records `x`, and it tells you whether `x` was a repeat.

```quiz
What is `t` printed as?

~~~java
Set<String> t = new TreeSet<>(List.of("pear", "apple", "pear", "fig"));
System.out.println(t);
~~~

Type exactly what Java prints. Every set prints in square brackets, like a list.

= [apple, fig, pear]
hint: A set drops the repeated `"pear"`. A `TreeSet` also sorts what is left.
hint: Alphabetical order puts `apple` first, then `fig`, then `pear`.

> The second `"pear"` is dropped, leaving three values, and the `TreeSet` lists them in alphabetical order. A `HashSet` would hold the same three values but in no promised order.
```

```code
title: The first repeat
hint: Walk through the words in order, keeping a set of the words seen so far.
hint: `seen.add(w)` returns `false` when `w` was already there. That is the first repeat, so return `w` straight away.
hint: If the loop ends with no repeat, return `""`.
Write `static String firstRepeat(List<String> words)`. Read the list from left to right and stop at the first word you have already seen earlier in the list; return that word. If no word repeats, return `""`. Assume no word is `""`.

For example, `firstRepeat(List.of("a", "b", "a", "b"))` is `"a"`: the second `a`, at index 2, is the first repeat you reach. In `[x, y, y, x]` the answer is `"y"`, because the second `y` (index 2) comes before the second `x` (index 3). `firstRepeat(List.of("a", "b", "c"))` is `""`.

~~~starter
import java.util.*;

static String firstRepeat(List<String> words) {
    return "";
}
~~~
~~~check
import java.util.*;
Check.check("firstRepeat([a, b, a, b])", "a", () -> firstRepeat(List.of("a", "b", "a", "b")));
Check.check("firstRepeat([a, b, c])", "", () -> firstRepeat(List.of("a", "b", "c")));
Check.check("firstRepeat([x, y, y, x])", "y", () -> firstRepeat(List.of("x", "y", "y", "x")));
Check.check("firstRepeat([])", "", () -> firstRepeat(List.of()));
Check.check("firstRepeat([p, q, q, p, p])", "q", () -> firstRepeat(List.of("p", "q", "q", "p", "p")));
~~~
~~~solution
import java.util.*;

static String firstRepeat(List<String> words) {
    Set<String> seen = new HashSet<>();
    for (String w : words) {
        if (!seen.add(w)) {
            return w;
        }
    }
    return "";
}
~~~
```

## Step 3: Combining sets

Sets are the maths idea of a group, so you can combine them. Three methods do it, and each one **changes the set you call it on**:

| Method | The set you call it on becomes... |
|---|---|
| `a.addAll(b)` | everything in `a` or `b` (union) |
| `a.retainAll(b)` | only what is in both `a` and `b` (intersection) |
| `a.removeAll(b)` | what is in `a` but not in `b` (difference) |

A fourth, `a.containsAll(b)`, only asks: it returns `true` if `a` has every value of `b`, and changes nothing.

Because they change `a`, copy first if you still need the original. A copy is a new set built from the old one:

```java
Set<Integer> a = Set.of(1, 2, 3);          // like List.of: fixed, cannot change
Set<Integer> b = Set.of(3, 4);

Set<Integer> union = new HashSet<>(a);     // a copy of a
union.addAll(b);                           // {1, 2, 3, 4}

Set<Integer> both = new HashSet<>(a);
both.retainAll(b);                         // {3}
```

`a` and `b` are untouched, so they can still be used afterwards. `Set.of(...)` makes a fixed set, just as `List.of(...)` made a fixed list, so calling `addAll` on `a` itself would throw `UnsupportedOperationException`.

```quiz
What does the last line print?

~~~java
Set<Integer> x = new TreeSet<>(List.of(1, 2, 3, 4));
Set<Integer> y = new TreeSet<>(List.of(3, 4, 5));
x.removeAll(y);
x.addAll(Set.of(9));
System.out.println(x);
~~~

Type exactly what Java prints, brackets included.

= [1, 2, 9]
hint: `x.removeAll(y)` takes every value of `y` out of `x`. Which values of `x` are in `y`?
hint: `3` and `4` are in `y`, so they leave `x`: `[1, 2]`. Then `addAll` puts the `9` in.

> `x.removeAll(y)` takes out every value of `y` from `x`, so `3` and `4` leave: `{1, 2}`. (The `5` is not in `x`, so it does nothing.) Then `addAll` puts the `9` in. A `TreeSet` prints in sorted order: `[1, 2, 9]`.
```

```code
title: Only in the first set
hint: `removeAll` changes the set it is called on. Do not call it on `a` itself, which may be a fixed set.
hint: Work on a copy of `a`, made the way the example made `union`.
hint: Call `removeAll(b)` on the copy, not on `a`, and return the copy.
Write `static Set<Integer> onlyInFirst(Set<Integer> a, Set<Integer> b)` that returns a new set with the values that are in `a` but not in `b`. Do not change `a` or `b`; they may be fixed sets.

For example, `onlyInFirst(Set.of(1, 2, 3), Set.of(3, 4))` is `{1, 2}`.

~~~starter
import java.util.*;

static Set<Integer> onlyInFirst(Set<Integer> a, Set<Integer> b) {
    return new HashSet<>();
}
~~~
~~~check
import java.util.*;
Check.check("onlyInFirst({1, 2, 3}, {3, 4})", Set.of(1, 2), () -> onlyInFirst(Set.of(1, 2, 3), Set.of(3, 4)));
Check.check("onlyInFirst({}, {1})", Set.of(), () -> onlyInFirst(Set.of(), Set.of(1)));
Check.check("onlyInFirst({5, 6}, {})", Set.of(5, 6), () -> onlyInFirst(Set.of(5, 6), Set.of()));
Check.check("onlyInFirst({7, 8}, {7, 8})", Set.of(), () -> onlyInFirst(Set.of(7, 8), Set.of(7, 8)));
Check.check("a unchanged after onlyInFirst", Set.of(1, 2, 3), () -> { Set<Integer> orig = new HashSet<>(Set.of(1, 2, 3)); onlyInFirst(orig, new HashSet<>(Set.of(3))); return orig; });
~~~
~~~solution
import java.util.*;

static Set<Integer> onlyInFirst(Set<Integer> a, Set<Integer> b) {
    Set<Integer> out = new HashSet<>(a);
    out.removeAll(b);
    return out;
}
~~~
```

## Step 4: Sets of your own objects

A set decides whether two values are "the same" with the `equals` method of the value. For `String` and `Integer`, that means same text or same number. But what about a value you made yourself?

A **record** (Unit 2, lesson "References, null and equality", Step 5) writes an `equals` for you that says "equal when every field is equal". A plain class gets no such `equals` unless you write one. Without it, two objects are equal only if they are the very same object, as with `==`.

A `HashSet` uses one more method, `hashCode`, which turns a value into a number so the set can find it fast without looking at every element. Equal values must give the same number. A record writes `hashCode` for you too. Module 2 shows how to write both for your own class; here, just see the result.

```java
record Pt(int x, int y) { }                  // a record: equals compares x and y

class Dot {                                  // a plain class: no equals written
    int x;
    int y;
    Dot(int x, int y) { this.x = x; this.y = y; }
}
```

```quiz
What does the last line print?

~~~java
Set<Pt> a = new HashSet<>();
a.add(new Pt(1, 2));
a.add(new Pt(1, 2));

Set<Dot> b = new HashSet<>();
b.add(new Dot(1, 2));
b.add(new Dot(1, 2));

System.out.println(a.size() + " " + b.size());
~~~

= 1 2
hint: Are the two `Pt(1, 2)` equal? Are the two `Dot(1, 2)` equal, with no `equals` written?
hint: The record compares fields, so the set sees one `Pt`. The plain class compares by object, so the set sees two different `Dot`s.

> The two `Pt(1, 2)` objects are equal, because a record's `equals` compares the fields, so the set keeps one. The two `Dot(1, 2)` objects are two separate objects with no `equals` to say otherwise, so the set keeps both: `1 2`. If you want a set of your own class to work, the class needs `equals` and `hashCode`. Module 2 teaches how.
```

```code
title: Cells a robot visits
hint: Keep `int x = 0, y = 0;` and a `Set<Point>` that already holds `new Point(0, 0)`, the start.
hint: For each character of `moves`, change `x` or `y` (`R` is `x++`, `L` is `x--`, `U` is `y++`, `D` is `y--`), then add `new Point(x, y)` to the set.
hint: A new `Point` with the same `x` and `y` as an earlier one is equal to it, so the set does not grow. The answer is the size of the set.
A robot starts at `(0, 0)` on a grid. `moves` is a string of the letters `R`, `L`, `U` and `D`: right adds 1 to `x`, left takes 1 from `x`, up adds 1 to `y`, down takes 1 from `y`. Write `static int cellsVisited(String moves)` that returns how many different cells the robot is ever on, counting the start. The `record Point` line is given to you.

For example, `cellsVisited("RL")` is `2`: the robot goes `(0, 0)`, `(1, 0)`, then back to `(0, 0)`.

~~~starter
import java.util.*;

record Point(int x, int y) { }

static int cellsVisited(String moves) {
    return moves.length() + 1;
}
~~~
~~~check
import java.util.*;
Check.check("cellsVisited(\"RL\")", 2, () -> cellsVisited("RL"));
Check.check("cellsVisited(\"\")", 1, () -> cellsVisited(""));
Check.check("cellsVisited(\"RRU\")", 4, () -> cellsVisited("RRU"));
Check.check("cellsVisited(\"RULD\")", 4, () -> cellsVisited("RULD"));
Check.check("cellsVisited(\"UDUD\")", 2, () -> cellsVisited("UDUD"));
~~~
~~~solution
import java.util.*;

record Point(int x, int y) { }

static int cellsVisited(String moves) {
    int x = 0;
    int y = 0;
    Set<Point> seen = new HashSet<>();
    seen.add(new Point(0, 0));
    for (int i = 0; i < moves.length(); i++) {
        char c = moves.charAt(i);
        if (c == 'R') {
            x++;
        } else if (c == 'L') {
            x--;
        } else if (c == 'U') {
            y++;
        } else if (c == 'D') {
            y--;
        }
        seen.add(new Point(x, y));
    }
    return seen.size();
}
~~~
```

## Step 5: Use the library

Lecture 2 asks "Which one is cleaner?" about two ways to keep a set of unique words. One uses the library: `Set<String> uniqueWords = new HashSet<>();`. The other writes its own class, `MySet`, on top of an `ArrayList`. Here is the heart of it (the lecture's version also has `remove`, `size`, `clear` and `toString`, and works for any type, which lesson 6 of this unit shows how to do):

```java
class MySet {
    private ArrayList<String> elements = new ArrayList<>();

    boolean add(String x) {
        if (!elements.contains(x)) {    // look through the list first
            elements.add(x);
            return true;                // it was new
        }
        return false;                   // already there
    }

    boolean contains(String x) {
        return elements.contains(x);
    }
}
```

It works, but the lecture lists what the library one gives you: development speed (time is money), readability (less to think about), and maintainability (less code, fewer places to put bugs). There is also speed when running: `contains` on a list looks at the elements one after another, while a `HashSet` uses `hashCode` (Step 4) to jump close to the value. Unless you are asked to build a data type, use the one the library gives you.

A common case: you want a list, because order matters, but you also need a fast "already there?" test. Keep a set next to the list.

```code
title: Add the new ones
hint: Before the loop, make `Set<String> seen = new HashSet<>(list);`, the words already in `list`.
hint: For each word of `more`, `seen.add(w)` returns `true` only when `w` is new. That is when it also goes on the end of `list`, and the count goes up.
hint: Because `seen` grows as you go, a word that repeats inside `more` is new only the first time. Return the count after the loop.
Write `static int addNew(List<String> list, List<String> more)`. It adds to the end of `list` each word of `more` that `list` does not already have, in the order they come, and returns how many words it added. A word repeated inside `more` is added only once. Use a `HashSet` for the "already there?" test, not `list.contains`.

For example, with `list = [a]` and `more = [b, a, b, c]`, `list` becomes `[a, b, c]` and the method returns `2`.

~~~starter
import java.util.*;

static int addNew(List<String> list, List<String> more) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("addNew([a], [b, a, b, c]) returns", 2, () -> addNew(new ArrayList<>(List.of("a")), List.of("b", "a", "b", "c")));
Check.check("list after addNew([a], [b, a, b, c])", List.of("a", "b", "c"), () -> { List<String> l = new ArrayList<>(List.of("a")); addNew(l, List.of("b", "a", "b", "c")); return l; });
Check.check("addNew([x, y], [y, x]) returns", 0, () -> addNew(new ArrayList<>(List.of("x", "y")), List.of("y", "x")));
Check.check("list after addNew([], [q, q])", List.of("q"), () -> { List<String> l = new ArrayList<>(); addNew(l, List.of("q", "q")); return l; });
~~~
~~~solution
import java.util.*;

static int addNew(List<String> list, List<String> more) {
    Set<String> seen = new HashSet<>(list);
    int added = 0;
    for (String w : more) {
        if (seen.add(w)) {
            list.add(w);
            added++;
        }
    }
    return added;
}
~~~
```

```quiz
Which are good reasons to use `HashSet` instead of writing your own `MySet` on top of an `ArrayList`? Select all.

- [x] Less code to write, read and keep bug-free.
- [x] `contains` stays fast even when the set is huge.
- [ ] A `MySet` cannot hold `String`s. :: It can: the `MySet` above holds `String`s, and the lecture's version holds any type. The reasons to prefer `HashSet` are less code, easier reading, fewer bugs and speed, not what it can hold.
- [ ] A `HashSet` keeps its values in the order they were added. :: It promises no order at all. A `LinkedHashSet` keeps insertion order, and a `TreeSet` keeps sorted order.

> The library set means less code to write and read, it is already tested, and it is fast at `contains`. It does not promise any order, and a hand-made set can hold any type just as well. Write your own only when the task is to build a data type.
```

## Step 6: Put it together: tags every item has

You are given a list of sets of tags, one set per photo. You want the tags that every photo has. Start from the first set, then keep only what is also in each of the others. Each `retainAll` shrinks the result.

```text
tags = [ {a, b, c}, {b, c, d}, {c, b} ]
start      result = {a, b, c}
after #2   result = {b, c}      (a is not in the second set)
after #3   result = {b, c}
```

If the list is empty, no photo has any tag, so return an empty set. The input sets may be fixed (`Set.of`), and the caller may still need them, so never call `retainAll` on one of them, not even the first: start `result` as a copy.

```code
title: Tags every photo has
hint: Handle the empty list first: return an empty `HashSet`.
hint: Start `result` as a copy of the first set: `new HashSet<>(photos.get(0))`.
hint: Loop over every set in the list and call `result.retainAll(s)`. It is fine to include the first set again.
Write `static Set<String> commonTags(List<Set<String>> photos)` that returns the set of tags that appear in every set of `photos`. An empty list gives an empty set. Do not change any input set, including the first one.

For example, `commonTags` of `[{a, b, c}, {b, c, d}, {c, b}]` is `{b, c}`.

~~~starter
import java.util.*;

static Set<String> commonTags(List<Set<String>> photos) {
    return new HashSet<>();
}
~~~
~~~check
import java.util.*;
Check.check("commonTags([{a,b,c}, {b,c,d}, {c,b}])", Set.of("b", "c"), () -> commonTags(List.of(Set.of("a", "b", "c"), Set.of("b", "c", "d"), Set.of("c", "b"))));
Check.check("commonTags([])", Set.of(), () -> commonTags(List.of()));
Check.check("commonTags([{x, y}])", Set.of("x", "y"), () -> commonTags(List.of(Set.of("x", "y"))));
Check.check("commonTags([{a}, {b}])", Set.of(), () -> commonTags(List.of(Set.of("a"), Set.of("b"))));
Check.check("first set unchanged", Set.of("a", "b"), () -> { Set<String> first = new HashSet<>(Set.of("a", "b")); commonTags(List.of(first, Set.of("a"))); return first; });
~~~
~~~solution
import java.util.*;

static Set<String> commonTags(List<Set<String>> photos) {
    if (photos.isEmpty()) {
        return new HashSet<>();
    }
    Set<String> result = new HashSet<>(photos.get(0));
    for (Set<String> s : photos) {
        result.retainAll(s);
    }
    return result;
}
~~~
```

## Recap

- A `Set` holds each value at most once. `add` returns `true` if the value was new and `false` if it was already there.
- `HashSet`: no promised order, fast `contains`. `TreeSet`: kept sorted. `new HashSet<>(list)` drops a list's repeats.
- `addAll` is union, `retainAll` is intersection, `removeAll` is difference, `containsAll` asks "is every one there?". They change the set they are called on, so copy first.
- A set decides "the same" with `equals`. Records have it; a plain class needs `equals` and `hashCode` (Module 2).
- Prefer the library's `HashSet` to a set you write yourself.
