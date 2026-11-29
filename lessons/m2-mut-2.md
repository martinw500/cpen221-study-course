# Aliasing: two names, one object

```video
uFxWg3cVMRs | How to Make an Object Immutable in Java · blondiebytes · 5 min
```

By the end of this lesson you can spot two variables that share one changeable object, predict the bug that causes, and fix it by working on a copy.

## Step 1: Two names, one list

Last lesson you saw that `b = a` copies an arrow, not the object. Two variables that point at the same object are called **aliases**.

```java
List<String> mine = new ArrayList<>();
mine.add("R4");
List<String> yours = mine;
yours.add("99");
System.out.println(mine);     // [R4, 99]
```

```text
mine  ---+
         +--->  [ "R4", "99" ]
yours ---+
```

Nobody wrote `mine.add("99")`, yet `mine` has `99`. That is why aliasing causes bugs: code can change an object without the code that owns it knowing.

Java's `==` on two object variables asks "do these arrows point at the **same** object?". That is exactly the alias test. `.equals` asks something else: "do these objects hold the same contents?".

```java
List<String> a = new ArrayList<>(List.of("x"));
List<String> b = new ArrayList<>(List.of("x"));
List<String> c = a;
a == b        // false: two separate lists
a.equals(b)   // true: same contents
a == c        // true: one list, two names
```

```quiz
What does this print? Type the printed text.

~~~java
List<Integer> p = new ArrayList<>();
List<Integer> q = p;
p.add(1);
q.add(2);
System.out.println(p);
~~~

= [1, 2]
= [1,2]
hint: How many lists are there?
hint: Both `add` calls go to the same list.

> There is only one list, with two names. `p.add(1)` and `q.add(2)` both change it, so `p` shows `[1, 2]`.
```

```code
title: Are they aliases?
mode: method
hint: `a.equals(b)` compares contents. Two separate lists can have equal contents.
hint: Which operator asks whether two variables point at the very same object?
hint: `return a == b;`
Write `static boolean areAliases(List<String> a, List<String> b)` that returns `true` exactly when `a` and `b` are the same list object. The starter uses `equals`, which gives the wrong answer for two separate lists with the same contents.

~~~starter
import java.util.*;

static boolean areAliases(List<String> a, List<String> b) {
    return a.equals(b);
}
~~~
~~~check
import java.util.*;
Check.check("a list and itself", true, () -> { List<String> one = new ArrayList<>(List.of("x")); return areAliases(one, one); });
Check.check("two separate lists with the same contents", false, () -> areAliases(new ArrayList<>(List.of("x")), new ArrayList<>(List.of("x"))));
Check.check("two empty lists", false, () -> areAliases(new ArrayList<>(), new ArrayList<>()));
~~~
~~~solution
import java.util.*;

static boolean areAliases(List<String> a, List<String> b) {
    return a == b;
}
~~~
```

## Step 2: Aliases you do not see

In the last step the alias was easy to spot: `q = p`. Most aliases are hidden. A name is created every time an arrow is copied:

- **A method call.** The parameter is a new name for the caller's object.
- **A field that stores what it was given.** If a constructor does `this.items = items`, the object and the caller now share one list.
- **A collection that holds the object.** A `Map<String, List<String>>` stores arrows to lists. `map.get(key)` hands you a copy of the arrow, not a copy of the list.

```java
Map<String, List<String>> groups = new HashMap<>();
groups.put("lab", new ArrayList<>());

List<String> lab = groups.get("lab");   // same list the map holds
lab.add("Ana");
System.out.println(groups);             // {lab=[Ana]}: no put was needed
```

The map did not change, in the sense that no one called a map method. The list inside it did.

```quiz
`Roster` stores the list it is given, and `main` keeps using that list:

~~~java
class Roster {
    private final List<String> names;
    Roster(List<String> names) { this.names = names; }
    int size() { return names.size(); }
}

List<String> mine = new ArrayList<>(List.of("Ana"));
Roster r = new Roster(mine);
mine.add("Bo");
~~~

What does `r.size()` return?

- [ ] `1` :: The constructor does not copy the list. It stores the arrow `mine` is holding.
- [x] `2`
- [ ] Still `1`, because `names` is `private`. :: `private` stops other code from using the field's name. It does not stop another variable from pointing at the same list.

> `this.names = names` copies the arrow, so `r` and `mine` share one list. `mine.add("Bo")` changes it, and the roster sees `Bo`. (Unit 2 shows how classes defend against this.)
```

```code
title: The list inside the map
mode: method
hint: The map already holds a list under `group`. You do not need to put anything in the map.
hint: `groups.get(group)` gives you that list's arrow. Call a method on the list.
hint: `groups.get(group).add(name);`
Write `static void addMember(Map<String, List<String>> groups, String group, String name)`. The map already has a list under the key `group`. Add `name` to that list. Do not call `put`.

~~~starter
import java.util.*;

static void addMember(Map<String, List<String>> groups, String group, String name) {
}
~~~
~~~check
import java.util.*;
Check.check("groups after addMember(groups, \"lab\", \"Ana\")", Map.of("lab", List.of("Ana")), () -> { Map<String, List<String>> g = new HashMap<>(); g.put("lab", new ArrayList<>()); addMember(g, "lab", "Ana"); return g; });
Check.check("second name goes after the first", List.of("Ana", "Bo"), () -> { Map<String, List<String>> g = new HashMap<>(); g.put("lab", new ArrayList<>(List.of("Ana"))); addMember(g, "lab", "Bo"); return g.get("lab"); });
Check.check("another group is untouched", List.of(), () -> { Map<String, List<String>> g = new HashMap<>(); g.put("lab", new ArrayList<>()); g.put("lec", new ArrayList<>()); addMember(g, "lab", "Ana"); return g.get("lec"); });
~~~
~~~solution
import java.util.*;

static void addMember(Map<String, List<String>> groups, String group, String name) {
    groups.get(group).add(name);
}
~~~
```

## Step 3: Aliasing an immutable object is harmless

Aliases are only dangerous when someone can change the shared object. If the object is immutable, nobody can, so sharing it is safe.

```java
String a = "route R4";
String b = a;               // alias
b = b + " late";            // makes a NEW string; a does not move
System.out.println(a);      // route R4
```

`b + " late"` does not change the string `a` points at. It builds a new string, and only `b` moves. The same holds for a `record` of plain values: you cannot change one, so you cannot hurt anyone who shares it. To get a different value you make a new object.

```java
record Point(int x, int y) { }

Point p = new Point(1, 2);
Point q = p;                    // alias, but harmless
Point r = new Point(2, 2);     // the "moved" point is a new object
```

```quiz
A method receives a `String s` that its caller is still using. Inside, it runs `s = s.trim();` and `s = s + "!";`. What happens to the caller's string?

- [x] Nothing. The method built new strings and only moved its own `s`.
- [ ] It now ends in `!`. :: A `String` object cannot be changed, so the caller's string still has its old contents. Only the method's own arrow moved.
- [ ] It is trimmed, but does not end in `!`. :: `trim()` also returns a new string. Neither line changes the caller's object.

> No `String` method changes the string it is called on. They return new strings. Since the caller's object cannot change, it is safe that the method and the caller shared it.
```

```code
title: A new point, not a changed one
mode: class
hint: A record's parts are `final`, so there is no way to change `p`. Build a different `Point`.
hint: The new point has `p.x() + 1` as its `x` and the same `y`.
hint: `return new Point(p.x() + 1, p.y());`
`Point` is an immutable record. Write `static Point moveRight(Point p)` in class `Moves`. It returns a point one step to the right of `p` (its `x` is one larger, its `y` is the same). `p` itself cannot change.

~~~starter
record Point(int x, int y) { }

class Moves {
    static Point moveRight(Point p) {
        return p;
    }
}
~~~
~~~check
Check.check("moveRight(Point(1, 2))", new Point(2, 2), () -> Moves.moveRight(new Point(1, 2)));
Check.check("moveRight(Point(-1, 5))", new Point(0, 5), () -> Moves.moveRight(new Point(-1, 5)));
Check.check("the argument is still the same", new Point(1, 2), () -> { Point p = new Point(1, 2); Moves.moveRight(p); return p; });
~~~
~~~solution
record Point(int x, int y) { }

class Moves {
    static Point moveRight(Point p) {
        return new Point(p.x() + 1, p.y());
    }
}
~~~
```

## Step 4: A classic alias bug

Here is a bug that is easy to write. The method `total` is meant to add up the list. It also empties the list "to save memory":

```java
static int total(List<Integer> xs) {
    int sum = 0;
    for (int x : xs) {
        sum += x;
    }
    xs.clear();         // line A
    return sum;         // line B
}

List<Integer> scores = new ArrayList<>(List.of(3, 4));
int t = total(scores);
System.out.println(scores.size());     // 0 !
```

The parameter `xs` is an alias of `scores`. Line A mutates the shared list, so the caller's list is empty. The method returned the right sum, but it broke code far from itself.

A good rule: **a method should not change an object it was given, unless its spec says it does.** Reading the list is fine; changing it is the surprise.

```quiz
`total` returns the right answer. Which line is the bug for the caller?

- [ ] `int sum = 0;` :: This is a local variable. Nothing the caller owns is touched.
- [ ] `sum += x;` :: This changes only the local `sum`.
- [x] `xs.clear();`
- [ ] `return sum;` :: Returning an `int` hands the caller a plain number, not a reference to anything they own.

> `xs` and `scores` are one list. `xs.clear()` empties the caller's list, so every later use of `scores` sees an empty list. The other lines touch only the method's own local variable.
```

```code
title: Total without the side effect
mode: method
hint: Only one line of the starter changes the caller's list.
hint: You can delete that line. The method does not need to empty anything to return the sum.
hint: Remove `xs.clear();`
Fix `static int total(List<Integer> xs)`. It must return the sum and leave the caller's list as it was.

~~~starter
import java.util.*;

static int total(List<Integer> xs) {
    int sum = 0;
    for (int x : xs) {
        sum += x;
    }
    xs.clear();
    return sum;
}
~~~
~~~check
import java.util.*;
Check.check("total([3, 4])", 7, () -> total(new ArrayList<>(List.of(3, 4))));
Check.check("total([])", 0, () -> total(new ArrayList<>()));
Check.check("the caller's list after total([3, 4])", List.of(3, 4), () -> { List<Integer> xs = new ArrayList<>(List.of(3, 4)); total(xs); return xs; });
~~~
~~~solution
import java.util.*;

static int total(List<Integer> xs) {
    int sum = 0;
    for (int x : xs) {
        sum += x;
    }
    return sum;
}
~~~
```

## Step 5: Put it together: work on your own copy

Sometimes a method really does need to change a list while working, for example to sort it. It must not do that to the caller's list. The fix is to make its own copy first.

```java
List<Integer> copy = new ArrayList<>(xs);   // a NEW list with the same elements
copy.add(99);                               // changes only the copy
```

`new ArrayList<>(xs)` builds a separate list and puts into it the elements that `xs` holds. After that, the copy and `xs` are two different lists.

`Collections.sort(list)` sorts a list **in place** (it mutates it). Combined with the copy:

```java
List<Integer> copy = new ArrayList<>(xs);
Collections.sort(copy);        // xs keeps its order
```

```quiz
Which line gives `ys` its **own** list, so sorting `ys` leaves `xs` alone?

- [ ] `List<Integer> ys = xs;` :: This copies the arrow. `ys` and `xs` are aliases of one list.
- [x] `List<Integer> ys = new ArrayList<>(xs);`
- [ ] `final List<Integer> ys = xs;` :: `final` locks `ys`'s arrow, but it still points at the same list.
- [ ] `List<Integer> ys = xs.subList(0, xs.size());` :: This is a window onto `xs`, not an independent list. Sorting it would still reach `xs`.

> Only `new` builds a second list. `=` between variables never does, and `final` does not change that.
```

```code
title: Second largest, without sorting the caller's list
mode: method
hint: The starter sorts the caller's list, which changes its order.
hint: Make a copy first with `new ArrayList<>(xs)`, then sort the copy.
hint: `List<Integer> copy = new ArrayList<>(xs); Collections.sort(copy); return copy.get(copy.size() - 2);`
Write `static int secondLargest(List<Integer> xs)`. It returns the second largest element, counting repeats (for `[5, 9, 9]` the answer is `9`). Assume `xs` has at least two elements.

The caller's list must come back unchanged, in its original order.

~~~starter
import java.util.*;

static int secondLargest(List<Integer> xs) {
    Collections.sort(xs);
    return xs.get(xs.size() - 2);
}
~~~
~~~check
import java.util.*;
Check.check("secondLargest([5, 1, 9, 3])", 5, () -> secondLargest(new ArrayList<>(List.of(5, 1, 9, 3))));
Check.check("secondLargest([5, 9, 9])", 9, () -> secondLargest(new ArrayList<>(List.of(5, 9, 9))));
Check.check("the caller's list afterwards", List.of(5, 1, 9, 3), () -> { List<Integer> xs = new ArrayList<>(List.of(5, 1, 9, 3)); secondLargest(xs); return xs; });
~~~
~~~solution
import java.util.*;

static int secondLargest(List<Integer> xs) {
    List<Integer> copy = new ArrayList<>(xs);
    Collections.sort(copy);
    return copy.get(copy.size() - 2);
}
~~~
```

## Recap

- **Aliases** are two variables pointing at the same object. `==` tests for it; `.equals` tests for equal contents.
- Aliases hide in parameters, in fields that store what they are given, and in collections.
- Sharing an immutable object (`String`, a record of plain values) is harmless. Sharing a mutable one is where bugs start.
- A method should not change an object it was given unless its spec says so.
- When a method must change a list to do its work, it works on its own copy: `new ArrayList<>(xs)`.
