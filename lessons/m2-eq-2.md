# hashCode, and why mutable keys go wrong

```video
L6Lv3H4JSMc | Hashcode and Equals Method of Object Class in Java · The Caffeinated Programmer · 4 min
```

By the end of this lesson you can write a `hashCode` that agrees with `equals`, explain why a `HashSet` or `HashMap` loses an object whose fields change while it is stored, and say how an ordering differs from `equals`.

## Step 1: Why a HashSet needs hashCode

In Module 0 you saw that a `HashSet` of a record keeps one copy of equal values, and that a plain class does not. The last lesson gave your class an `equals`. That is still not enough, and here is why.

A `HashSet` (and a `HashMap`, which works the same way) does not compare a new element with every element it already has. That would be slow. It keeps a row of **buckets**, like pigeonholes. Each object has a **hash code**: an `int` from its `hashCode()` method. The set uses the hash code to pick one bucket, and looks only in that bucket.

```text
add(x):   x.hashCode() = 4217   -->   bucket 9
                                      [ bucket 8: ...            ]
                                      [ bucket 9: a, x?  <- look here only, with equals ]
                                      [ bucket 10: ...           ]
```

Inside the bucket, it uses `equals` to find a match. So both methods matter, and they must agree. The rule (the `hashCode` contract):

> If `a.equals(b)`, then `a.hashCode() == b.hashCode()`.

The other way is not required. Two unequal objects may share a hash code (a "collision"). That is only slower, never wrong.

Every object already has a `hashCode`, inherited from `Object`, and the free one gives a different number to every object. So if you write `equals` but not `hashCode`, two equal objects get different numbers, land in different buckets, and are never compared:

```java
final class Tag {
    private final String name;
    Tag(String name) { this.name = name; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Tag t && name.equals(t.name);
    }
    // no hashCode written
}

Set<Tag> tags = new HashSet<>();
tags.add(new Tag("beach"));
tags.add(new Tag("beach"));
System.out.println(tags.size());
```

```quiz
What does the last line print, in practice?

- [ ] `1` :: That is what you would want, because the two tags are equal. But the free `hashCode` gives each `Tag` object its own number, so they go to different buckets, and `equals` is never asked.
- [x] `2`
- [ ] It does not compile, because `Tag` has `equals` without `hashCode`. :: Java does not check that you wrote both. The program compiles and runs, and gives the wrong answer silently. This is why the rule is worth learning.
- [ ] It throws an exception. :: Nothing throws. `add` simply files each tag in its own bucket.

> `2`. The Java rules do not promise it (with bad luck two numbers could match), but in practice the free hash codes differ, so equal tags are kept twice. The set looks correct and silently has duplicates. The fix is a `hashCode` that gives equal objects the same number.
```

```code
mode: class
title: The simplest legal hashCode
hint: Add a method `@Override public int hashCode()` to `Tag`.
hint: The contract only says equal tags need the same number. Which number is certain to be the same for every tag?
hint: `return 0;` is legal for every object. It is slow for big sets (everything goes to one bucket), and the next step writes a better one.
`Tag` has `equals` but no `hashCode`. Add the simplest `hashCode` that follows the contract, so that a `HashSet` keeps one copy of equal tags.

~~~starter
final class Tag {
    private final String name;

    Tag(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Tag t && name.equals(t.name);
    }
}
~~~
~~~check
import java.util.*;
Check.check("a HashSet after adding Tag(beach) twice, size", 1, () -> {
    Set<Tag> s = new HashSet<>();
    s.add(new Tag("beach"));
    s.add(new Tag("beach"));
    return s.size();
});
Check.check("HashSet of beach and sun, size", 2, () -> {
    Set<Tag> s = new HashSet<>();
    s.add(new Tag("beach"));
    s.add(new Tag("sun"));
    return s.size();
});
Check.check("equal tags have equal hash codes", true, () -> new Tag("beach").hashCode() == new Tag("beach").hashCode());
~~~
~~~solution
final class Tag {
    private final String name;

    Tag(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Tag t && name.equals(t.name);
    }

    @Override
    public int hashCode() {
        return 0;
    }
}
~~~
```

## Step 2: Writing a good hashCode

A constant works but wastes the buckets. A better one mixes in the same parts that `equals` compares. Java has a helper for it: `Objects.hash(a, b, c)` returns one `int` made from all its arguments (it needs `import java.util.Objects;`). The same arguments always give the same `int`.

```java
@Override
public int hashCode() {
    return Objects.hash(rank, suit);     // the two parts equals compares
}
```

Two rules for choosing what goes in:

1. **Only parts that `equals` compares.** If you hash a part `equals` ignores, two equal objects can differ in it, get different hash codes, and break the contract.
2. **In the same form.** If `equals` treats `"Beach"` and `"beach"` as the same, `hashCode` must hash a form where they are the same.

That second rule is the one people miss. Say `Handle` compares names with `equalsIgnoreCase`:

```java
public boolean equals(Object o) {
    return o instanceof Handle h && name.equalsIgnoreCase(h.name);
}
// hashCode must give "Beach" and "beach" the same number
```

`Objects.hash(name)` is wrong here: `"Beach"` and `"beach"` are different strings with different hash codes, even though `equals` says they are the same handle.

```code
mode: class
title: Hash a case-insensitive handle
hint: Run the check first. `Objects.hash(name)` gives `"Beach"` and `"beach"` different numbers.
hint: Make both names the same before you hash them: `name.toLowerCase()`.
hint: `return Objects.hash(name.toLowerCase());`
`Handle.equals` ignores case. Fix `hashCode` so that handles that are `equals` have the same hash code.

~~~starter
import java.util.Objects;

final class Handle {
    private final String name;

    Handle(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Handle h && name.equalsIgnoreCase(h.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
~~~
~~~check
import java.util.*;
Check.check("Handle(Beach) and Handle(beach) are equal", true, () -> new Handle("Beach").equals(new Handle("beach")));
Check.check("Handle(Beach) and Handle(beach) have the same hash code", true, () -> new Handle("Beach").hashCode() == new Handle("beach").hashCode());
Check.check("Handle(BEACH) and Handle(beach) have the same hash code", true, () -> new Handle("BEACH").hashCode() == new Handle("beach").hashCode());
Check.check("HashSet of Beach, beach and Sun, size", 2, () -> {
    Set<Handle> s = new HashSet<>();
    s.add(new Handle("Beach"));
    s.add(new Handle("beach"));
    s.add(new Handle("Sun"));
    return s.size();
});
Check.check("HashMap lookup of Beach after storing beach", 7, () -> {
    Map<Handle, Integer> m = new HashMap<>();
    m.put(new Handle("beach"), 7);
    return m.get(new Handle("Beach"));
});
~~~
~~~solution
import java.util.Objects;

final class Handle {
    private final String name;

    Handle(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Handle h && name.equalsIgnoreCase(h.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }
}
~~~
```

```quiz
`Point` has `int x`, `int y` and `String color`. Its `equals` compares only `x` and `y`. Which `hashCode` bodies follow the contract? Select all.

- [x] `return 7;`
- [x] `return Objects.hash(x, y);`
- [x] `return Objects.hash(x);` :: This is legal: equal points have the same `x`. Points that share an `x` but differ in `y` land in the same bucket, which is slower but never wrong.
- [ ] `return Objects.hash(x, y, color);` :: `equals` ignores `color`, so two equal points of different colors would get different hash codes. That breaks the contract.
- [ ] `return System.identityHashCode(this);` :: That is the free hash code: a different number for each object, even for equal points.

> The contract is only "equal objects give the same number". Anything computed from parts that `equals` compares passes. A hash that uses a part `equals` ignores (`color`) does not. Hashing fewer parts is legal but slower; more parts than `equals` uses is a bug.
```

## Step 3: Mutable keys get lost

Hash codes are computed when an object is added. The set files it in a bucket and never recomputes. So if an object's fields change after it is stored, and those fields are part of `equals` and `hashCode`, the object is in the wrong bucket for its new hash code.

```java
class Point {                      // a MUTABLE point: x and y can change
    int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }
    // equals and hashCode both use x and y
}

Set<Point> set = new HashSet<>();
Point p = new Point(1, 2);
set.add(p);          // filed in the bucket for hash code of (1, 2)
p.x = 5;             // now p's hash code is that of (5, 2): a different bucket
```

Now `set.contains(p)` looks in the bucket for `(5, 2)`. It is empty, so the answer is `false`, though `p` is in the set. And `set.contains(new Point(1, 2))` looks in the right old bucket, but there `equals` compares `(1, 2)` with `p`, which is now `(5, 2)`, so that is `false` too. The object is stuck in the set where nothing can find it, and `size()` still counts it. The `Map` documentation calls this behaviour unspecified.

```quiz
Using the `Point` and `set` above (after `p.x = 5`), what does this print? Type three words separated by spaces.

~~~java
System.out.println(set.contains(p) + " " + set.contains(new Point(1, 2)) + " " + set.size());
~~~

= false false 1
hint: Both lookups fail, for different reasons. `size()` just counts what is stored.
> `contains(p)` looks in the bucket for `p`'s new hash code and finds nothing. `contains(new Point(1, 2))` finds the right old bucket, but `equals` compares it with `p`, which is now `(5, 2)`. `size()` still counts the one element. Nothing was removed; it is just lost.
```

The same goes for a key in a `HashMap`, and for a `record` whose field is a mutable list: the record is not changed, but the list inside it is, and the list's hash code changes with it.

The safe habit: **use immutable objects as keys and set elements.** If a "change" is needed, make a new object and put that in. This is what a **producer** does (the lesson "What an ADT is", `m2-adt-1`): it returns a new value and leaves the old one alone.

```code
mode: class
title: Move without changing the key
hint: A producer must not change `this`. Make a new `Cell`.
hint: `x` and `y` are `final`, so you could not change them anyway. `right()` has to build a different `Cell`.
hint: `return new Cell(x + 1, y);`
`Cell` is an immutable key. Write `right()`, which returns the cell one step to the right (`x + 1`, same `y`). It must not change this cell.

~~~starter
import java.util.Objects;

final class Cell {
    final int x;
    final int y;

    Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    Cell right() {
        return this;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Cell c && x == c.x && y == c.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
~~~
~~~check
import java.util.*;
Cell start = new Cell(1, 2);
Set<Cell> visited = new HashSet<>();
visited.add(start);
Cell next = start.right();
Check.check("next is Cell(2, 2)", true, () -> next.equals(new Cell(2, 2)));
Check.check("start is still Cell(1, 2)", true, () -> start.equals(new Cell(1, 2)));
Check.check("visited still contains start after right()", true, () -> visited.contains(start));
Check.check("visited does not contain next", false, () -> visited.contains(next));
~~~
~~~solution
import java.util.Objects;

final class Cell {
    final int x;
    final int y;

    Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    Cell right() {
        return new Cell(x + 1, y);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Cell c && x == c.x && y == c.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
~~~
```

## Step 4: Equality is not ordering

Some collections do not use `equals` or `hashCode` at all. A `TreeSet` keeps its elements sorted, and it decides "is this one already here?" with the **ordering**: if comparing two elements says "neither comes first" (the `compareTo` or comparator result is `0`), they count as the same element.

Recall from Module 0 that a `Comparator` is an object that orders two things from outside the class. `String.CASE_INSENSITIVE_ORDER` is a ready-made one that ignores case. Pass it to the `TreeSet` when you make it:

```java
Set<String> a = new HashSet<>(List.of("Beach", "beach"));
Set<String> b = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
b.add("Beach");
b.add("beach");
System.out.println(a.size() + " " + b.size());     // 2 1
```

The `HashSet` uses `equals`, and `"Beach"` is not `equals` to `"beach"`, so it holds both. The `TreeSet` uses the ordering, which says they tie, so it holds one. Both are correct for what they were told. The trouble comes when your class's `equals` and its ordering disagree: the same two objects are "the same" to one collection and "different" to another. The rule: **make `compareTo` return `0` exactly when `equals` is `true`**, or write in the Javadoc that it does not.

```code
title: Count distinct, ignoring case
hint: Make a `TreeSet<String>` with `new TreeSet<>(String.CASE_INSENSITIVE_ORDER)`.
hint: Add every word with `set.add(w)` in a loop, or `set.addAll(words)`.
hint: Return `set.size()`.
Write `static int distinctIgnoringCase(List<String> words)`. It returns how many different words there are when `"Beach"` and `"beach"` count as the same word.

~~~starter
import java.util.*;

static int distinctIgnoringCase(List<String> words) {
    return new HashSet<>(words).size();
}
~~~
~~~check
import java.util.*;
Check.check("distinctIgnoringCase([Beach, beach, SUN])", 2, () -> distinctIgnoringCase(List.of("Beach", "beach", "SUN")));
Check.check("distinctIgnoringCase([a, A, b, B])", 2, () -> distinctIgnoringCase(List.of("a", "A", "b", "B")));
Check.check("distinctIgnoringCase([])", 0, () -> distinctIgnoringCase(List.of()));
Check.check("distinctIgnoringCase([x, y, z])", 3, () -> distinctIgnoringCase(List.of("x", "y", "z")));
~~~
~~~solution
import java.util.*;

static int distinctIgnoringCase(List<String> words) {
    Set<String> seen = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    for (String w : words) {
        seen.add(w);
    }
    return seen.size();
}
~~~
```

Java's own library has one such case. `BigDecimal` is an exact decimal number. Its `equals` also compares how many digits come after the point (the **scale**), so `4.0` and `4.00` are not `equals`. Its `compareTo` compares only the size of the number, and returns `0` when neither is smaller.

```quiz
What does this print? Type the two answers with a space between.

~~~java
BigDecimal a = new BigDecimal("4.0");
BigDecimal b = new BigDecimal("4.00");
System.out.println(a.equals(b) + " " + a.compareTo(b));
~~~

= false 0
hint: `equals` also looks at the number of digits after the point. `compareTo` only looks at the size.
> `equals` is `false` because the scales differ (one digit after the point against two). `compareTo` is `0` because the two are the same size. So a `HashSet<BigDecimal>` keeps both `4.0` and `4.00`, and a `TreeSet<BigDecimal>` keeps one. The `BigDecimal` documentation warns about this exact mismatch.
```

## Step 5: Put it together: TagSet

`TagSet` is an immutable set of tags, like the labels on a photo. Tags ignore case and spaces at the ends, so `"Beach"`, `"beach"` and `" BEACH "` are the same tag. Two `TagSet`s are equal when they have the same tags, in any order. Your tools from this module all appear in one class: a rep you choose, the rep invariant and abstraction function in comments, `checkRep`, copying on the way in and out, and now `equals` and `hashCode`.

Whatever rep you choose, `equals` follows the abstract value ("the set of tags"), and `hashCode` has to give two equal sets the same number even if their fields look different inside.

```code
mode: class
title: Hash a list-backed set
hint: Run the check. A `List`'s hash code depends on the order of its elements.
hint: What kind of collection has a hash code that does not depend on order? Build one from `tags`.
hint: `return new HashSet<>(tags).hashCode();`
`Tags` keeps its tags in a `List<String>` named `tags` (no repeats), in the order they were added. Two `Tags` are equal when they have the same tags in any order, so `["a", "b"]` and `["b", "a"]` are equal, and `equals` is already written. Fix `hashCode` so that equal `Tags` have the same hash code.

~~~starter
import java.util.*;

final class Tags {
    private final List<String> tags;

    Tags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Tags t && new HashSet<>(tags).equals(new HashSet<>(t.tags));
    }

    @Override
    public int hashCode() {
        return tags.hashCode();
    }
}
~~~
~~~check
import java.util.*;
Check.check("Tags([a, b]) equals Tags([b, a])", true, () -> new Tags(List.of("a", "b")).equals(new Tags(List.of("b", "a"))));
Check.check("Tags([a, b]) and Tags([b, a]) have the same hash code", true, () -> new Tags(List.of("a", "b")).hashCode() == new Tags(List.of("b", "a")).hashCode());
Check.check("three tags in two orders have the same hash code", true, () -> new Tags(List.of("x", "y", "z")).hashCode() == new Tags(List.of("z", "x", "y")).hashCode());
Check.check("a HashSet keeps one of Tags([a, b]) and Tags([b, a])", 1, () -> {
    Set<Tags> s = new HashSet<>();
    s.add(new Tags(List.of("a", "b")));
    s.add(new Tags(List.of("b", "a")));
    return s.size();
});
~~~
~~~solution
import java.util.*;

final class Tags {
    private final List<String> tags;

    Tags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Tags t && new HashSet<>(tags).equals(new HashSet<>(t.tags));
    }

    @Override
    public int hashCode() {
        return new HashSet<>(tags).hashCode();
    }
}
~~~
```

A set's hash code does not depend on order, so it matches the abstract value ("a set of tags") and not the rep (a list in some order). Returning `tags.size()` would also be legal but weak: every set of the same size lands in one bucket. A rep that is already a sorted `TreeSet` makes both `equals` and `hashCode` free, because `TreeSet` has them.

```exercise
title: An immutable tag set
file: src/main/java/practice/adts/TagSet.java
smoke: practice.adts.TagSetSmokeTest
grade: practice.adts.TagSetGradeTest
solution: solutions/TagSet.java
```

## Recap

- A `HashSet` or `HashMap` picks a bucket from `hashCode()` and then uses `equals` inside the bucket. Equal objects must have equal hash codes, or they are never compared.
- Always write `hashCode` when you write `equals`. Use `Objects.hash(...)` over the same parts `equals` compares, in the same form (lowercase if `equals` ignores case). Unequal objects may share a hash code; it only costs speed.
- A hash code is worked out when an object is added. If the fields that `equals` uses change while the object is stored, the object is lost. Use immutable objects as keys, and make a new one instead of changing one.
- `TreeSet` uses the ordering, not `equals`. Keep `compareTo` consistent with `equals`, or document that it is not (`BigDecimal` `4.0` and `4.00`).
