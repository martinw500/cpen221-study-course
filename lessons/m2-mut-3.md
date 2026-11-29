# Copies, views and immutable classes

```video
i5eZHUDbMiA | How to Create Immutable Class in Java · Java Guides · 14 min
```

By the end of this lesson you can pick between a copy, a read-only view and a read-only snapshot of a list, say when a copy is only shallow, and write a small class whose objects never change.

## Step 1: Copy, view or snapshot

Last lesson you saw one way to get your own list: `new ArrayList<>(xs)`. Java has three ways to hand out a list, and they behave differently when the original list changes later.

```java
List<String> xs = new ArrayList<>(List.of("R4"));

List<String> copy     = new ArrayList<>(xs);                 // 1. a copy you can change
List<String> view     = Collections.unmodifiableList(xs);    // 2. a read-only window
List<String> snapshot = List.copyOf(xs);                     // 3. a read-only copy

xs.add("99");
// copy     is [R4]       its own list, separate from xs
// view     is [R4, 99]   it is a window onto xs, so it shows later changes
// snapshot is [R4]       a copy, so later changes to xs do not reach it
```

- A **copy** is a new list you may change. It is not connected to the original.
- A **view** is not a new list. It is a read-only window onto the original. You cannot add through it, but whoever holds the original can, and you will see it.
- A **snapshot** is a copy that is also read-only. It shows the list as it was at one moment and never changes.

Trying to `add` to a view or a snapshot throws `UnsupportedOperationException`.

```quiz
`feed` is an `ArrayList` holding `[R4]`. After the lines below, which variables contain `"99"`? Select all.

~~~java
List<String> a = feed;
List<String> b = List.copyOf(feed);
List<String> c = Collections.unmodifiableList(feed);
List<String> d = new ArrayList<>(feed);
feed.add("99");
~~~

- [x] `a` :: `a` is an alias of `feed`: the very same list.
- [ ] `b` :: `List.copyOf` made a separate snapshot before the `add`, so it does not change.
- [x] `c` :: A view is a window onto `feed`, so it shows the new element.
- [ ] `d` :: `new ArrayList<>(feed)` made a separate list before the `add`.

> `a` is the same list and `c` is a window onto it, so both see `99`. `b` and `d` are separate lists made before the `add`.
```

```code
title: Hand out a window, or a snapshot
mode: method
hint: One method should return a view of `xs`, the other a snapshot. They differ in whether a later `xs.add` shows through.
hint: `Collections.unmodifiableList(xs)` is the view. `List.copyOf(xs)` is the snapshot.
hint: `return Collections.unmodifiableList(xs);` and `return List.copyOf(xs);`
Write two methods.

- `static List<String> viewOf(List<String> xs)` returns a read-only **view**: if `xs` changes later, the result shows it.
- `static List<String> snapshotOf(List<String> xs)` returns a read-only **snapshot**: later changes to `xs` do not reach it.

Neither result may be changeable by the caller. The starters return `xs` itself.

~~~starter
import java.util.*;

static List<String> viewOf(List<String> xs) {
    return xs;
}

static List<String> snapshotOf(List<String> xs) {
    return xs;
}
~~~
~~~check
import java.util.*;
Check.check("viewOf shows a later add", List.of("a", "b"), () -> { List<String> src = new ArrayList<>(List.of("a")); List<String> v = viewOf(src); src.add("b"); return new ArrayList<>(v); });
Check.check("snapshotOf does not show a later add", List.of("a"), () -> { List<String> src = new ArrayList<>(List.of("a")); List<String> s = snapshotOf(src); src.add("b"); return new ArrayList<>(s); });
Check.check("adding to the view", "UnsupportedOperationException", () -> { try { viewOf(new ArrayList<>(List.of("a"))).add("z"); return "no exception"; } catch (UnsupportedOperationException e) { return "UnsupportedOperationException"; } });
Check.check("adding to the snapshot", "UnsupportedOperationException", () -> { try { snapshotOf(new ArrayList<>(List.of("a"))).add("z"); return "no exception"; } catch (UnsupportedOperationException e) { return "UnsupportedOperationException"; } });
~~~
~~~solution
import java.util.*;

static List<String> viewOf(List<String> xs) {
    return Collections.unmodifiableList(xs);
}

static List<String> snapshotOf(List<String> xs) {
    return List.copyOf(xs);
}
~~~
```

## Step 2: Shallow and deep copies

All three ways above copy the **list**. They do not copy the **elements** inside it. Each element is an arrow, and the arrow is copied, so the old and new list point at the same element objects. This is a **shallow copy**.

If the elements are immutable (strings, numbers), that is fine. If the elements are mutable, there is still an alias:

```java
List<StringBuilder> xs = new ArrayList<>();
xs.add(new StringBuilder("ab"));

List<StringBuilder> shallow = new ArrayList<>(xs);
xs.get(0).append("!");
System.out.println(shallow);     // [ab!]  the shared builder changed
```

```text
xs      ---> [ * ]
                |
                +--->  StringBuilder "ab!"
                |
shallow ---> [ * ]
```

Two lists, one builder. A **deep copy** copies the elements too, so nothing is shared. For a `StringBuilder`, `new StringBuilder(sb.toString())` makes an independent one.

```quiz
`xs` is a `List<StringBuilder>` holding one builder with the text `"x"`. Then:

~~~java
List<StringBuilder> ys = List.copyOf(xs);
xs.get(0).append("y");
~~~

What does `ys.get(0)` show? And can the caller do `ys.add(...)`?

- [ ] `x`, and `add` throws :: `List.copyOf` copies only the list. The builder inside is shared, so it shows the `append`.
- [x] `xy`, and `add` throws
- [ ] `xy`, and `add` works :: `List.copyOf` always makes a read-only list, so `add` throws.
- [ ] `x`, and `add` works :: Both parts are wrong: the builder is shared, and `List.copyOf` is read-only.

> `List.copyOf` is read-only, so `add` throws. But it is a shallow copy: the builder inside is the same object, and `append` changes it. A read-only list does not make its elements read-only.
```

```code
title: Copy the builders too
mode: method
hint: `new ArrayList<>(xs)` shares the builders. You need a new builder for every element.
hint: Make an empty result list, loop over `xs`, and add a new `StringBuilder` made from each element's text.
hint: `result.add(new StringBuilder(sb.toString()));` inside `for (StringBuilder sb : xs)`.
Write `static List<StringBuilder> deepCopy(List<StringBuilder> xs)` that returns a new list holding new builders with the same text. Changing a builder in the original must not change the copy.

~~~starter
import java.util.*;

static List<StringBuilder> deepCopy(List<StringBuilder> xs) {
    return new ArrayList<>(xs);
}
~~~
~~~check
import java.util.*;
Check.check("deepCopy([ab, cd]) text", "[ab, cd]", () -> { List<StringBuilder> xs = new ArrayList<>(List.of(new StringBuilder("ab"), new StringBuilder("cd"))); return deepCopy(xs).toString(); });
Check.check("copy after the original's builder is changed", "[ab, cd]", () -> { List<StringBuilder> xs = new ArrayList<>(List.of(new StringBuilder("ab"), new StringBuilder("cd"))); List<StringBuilder> c = deepCopy(xs); xs.get(0).append("!"); return c.toString(); });
Check.check("it is a different list", false, () -> { List<StringBuilder> xs = new ArrayList<>(); return deepCopy(xs) == xs; });
~~~
~~~solution
import java.util.*;

static List<StringBuilder> deepCopy(List<StringBuilder> xs) {
    List<StringBuilder> result = new ArrayList<>();
    for (StringBuilder sb : xs) {
        result.add(new StringBuilder(sb.toString()));
    }
    return result;
}
~~~
```

## Step 3: The recipe for an immutable class

You can write your own immutable class. Objects of it can never change, so they can be shared freely. The recipe has four rules:

1. Make the class `final` (so no subclass can add methods that change it) and every field `private final`.
2. Give it no **mutators**: no method that changes a field.
3. If a constructor takes a mutable argument (such as a list), keep a **copy** of it, not the caller's object.
4. Never return a mutable field. Return an immutable object, a snapshot, or a copy.

Rule 3 is "copy on the way in", rule 4 is "copy on the way out". Here is a class that follows all four:

```java
public final class Tags {
    private final List<String> items;

    public Tags(List<String> items) {
        this.items = List.copyOf(items);     // copy in: the caller's list is not ours
    }

    public List<String> items() {
        return items;                        // safe: a read-only snapshot
    }
}
```

Returning `items` here is safe because `List.copyOf` made a read-only list. If the field were an `ArrayList`, the getter would have to copy it.

```quiz
Which of these break the promise that a `Playlist` never changes? Select all.

- [x] `public List<String> songs;` as a field :: Anyone can write `playlist.songs.add("x")` or even `playlist.songs = other`.
- [x] A constructor that does `this.songs = songs;` for a `private final List<String> songs` :: The caller still holds that list, and can change it later.
- [ ] A getter `List<String> songs() { return List.copyOf(songs); }` :: This hands out a read-only copy. Neither the caller nor the playlist can be changed through it.
- [x] A method `void addSong(String s) { songs.add(s); }` :: That is a mutator. An immutable class has none.

> Three of these let something change the playlist after it was made: a public field, a stored caller's list, and a mutator. The getter that returns a read-only copy is the safe one.
```

```code
title: A route that never changes
mode: class
hint: The starter stores and returns the caller's list directly. Both lines need to change.
hint: Copy on the way in with `List.copyOf(stops)`. Once the field holds a read-only list, the getter can return it as is.
hint: `this.stops = List.copyOf(stops);` in the constructor. `stops()` can keep `return stops;`.
Finish the class `Route`. After it is built, nobody may change its stops: not the caller who passed the list in, and not a caller who got `stops()` back.

~~~starter
import java.util.*;

final class Route {
    private final List<String> stops;

    Route(List<String> stops) {
        this.stops = stops;
    }

    List<String> stops() {
        return stops;
    }
}
~~~
~~~check
import java.util.*;
Check.check("stops() of Route([a, b])", List.of("a", "b"), () -> new Route(List.of("a", "b")).stops());
Check.check("stops() after the caller changes the list it passed in", List.of("a"), () -> { List<String> l = new ArrayList<>(List.of("a")); Route r = new Route(l); l.add("c"); return new ArrayList<>(r.stops()); });
Check.check("adding to stops()", "UnsupportedOperationException", () -> { Route r = new Route(new ArrayList<>(List.of("a"))); try { r.stops().add("z"); return "no exception, stops() is now " + r.stops(); } catch (UnsupportedOperationException e) { return "UnsupportedOperationException"; } });
~~~
~~~solution
import java.util.*;

final class Route {
    private final List<String> stops;

    Route(List<String> stops) {
        this.stops = List.copyOf(stops);
    }

    List<String> stops() {
        return stops;
    }
}
~~~
```

## Step 4: Put it together: BorrowLog

`BorrowLog` is an immutable class. It holds the titles that were borrowed, in order. It has a **producer**, `plus`, which does not change the log but returns a new log with one more title. You know the tools: copy in, hand out something read-only, and build a new object instead of changing this one.

```java
public BorrowLog plus(String title) {
    List<String> longer = new ArrayList<>(titles);   // a modifiable copy
    longer.add(title);                               // change the copy only
    return new BorrowLog(longer);                    // a new log; this one is unchanged
}
```

```code
title: A producer for lists
mode: method
hint: The starter changes `xs`, which the caller still uses. Change a copy instead.
hint: Make `new ArrayList<>(xs)`, add `t` to it, and return it.
hint: `List<String> longer = new ArrayList<>(xs); longer.add(t); return longer;`
Write `static List<String> with(List<String> xs, String t)`. It returns a new list: the elements of `xs`, then `t`. The list `xs` must not change.

~~~starter
import java.util.*;

static List<String> with(List<String> xs, String t) {
    xs.add(t);
    return xs;
}
~~~
~~~check
import java.util.*;
Check.check("with([a], \"b\")", List.of("a", "b"), () -> with(new ArrayList<>(List.of("a")), "b"));
Check.check("the original after with([a], \"b\")", List.of("a"), () -> { List<String> xs = new ArrayList<>(List.of("a")); with(xs, "b"); return xs; });
Check.check("a new list, not the original", false, () -> { List<String> xs = new ArrayList<>(); return with(xs, "b") == xs; });
~~~
~~~solution
import java.util.*;

static List<String> with(List<String> xs, String t) {
    List<String> longer = new ArrayList<>(xs);
    longer.add(t);
    return longer;
}
~~~
```

```quiz
`BorrowLog` stores its titles in `List.copyOf(...)`. Which `plus` is correct?

- [ ] `titles.add(t); return this;` :: The stored list is read-only, so `add` throws. And even if it worked, it would change this log.
- [x] `List<String> n = new ArrayList<>(titles); n.add(t); return new BorrowLog(n);`
- [ ] `titles.add(t); return new BorrowLog(titles);` :: This still tries to change the log's own list. An immutable class must leave its own fields alone.

> A producer builds a new object from a modified copy. The old log is never touched, which is what makes it safe to share.
```

Now write the class itself. The stub below has the constructor and two methods to fill in.

```exercise
title: A log that does not share its list
file: src/main/java/practice/adts/BorrowLog.java
smoke: practice.adts.BorrowLogSmokeTest
grade: practice.adts.BorrowLogGradeTest
solution: solutions/BorrowLog.java
```

## Recap

- `new ArrayList<>(xs)` is a copy you can change. `Collections.unmodifiableList(xs)` is a read-only view that shows later changes. `List.copyOf(xs)` is a read-only snapshot.
- These copy the list, not the elements. If the elements are mutable, they are still shared (a shallow copy).
- An immutable class has `private final` fields, no mutators, copies mutable inputs on the way in, and never hands out a mutable field.
- A **producer** such as `plus` builds a new object and leaves the old one alone.
