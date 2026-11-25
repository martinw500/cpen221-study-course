# Collections and generics

Almost every exercise in this course stores data in a list, a map or a set. This lesson covers the ones you will use constantly, how to choose between them, and the generics (`List<String>`, `Map<String, Integer>`) that make them type-safe.

**By the end of this lesson you can:**

- choose between an array, an `ArrayList`, a `LinkedList`, a `HashMap`, a `HashSet` and a `TreeSet`
- use the common methods of `List`, `Map` and `Set`
- count things with a map, and remove duplicates with a set
- remove elements safely while looping
- write a generic method, and read generic types
- define a small value type with a `record`

```video
NbYgm0r7u6o | Array vs ArrayList · Coding with John · 18 min
5dscMs2hnDI | LinkedList vs ArrayList · Coding with John · 12 min
H62Jfv1DJlU | Map and HashMap · Coding with John · 10 min
QvHBHuuddYk | Set and HashSet · Coding with John · 21 min
K1iu1kXkVoA | Generics · Coding with John · 18 min
G3uNYHtn83c | Iterators · Alex Lee · 7 min
gJ9DYC-jswo | Records · Coding with John · 14 min
```

## 1. Lists

An array has a fixed length. A **list** grows and shrinks:

```java
List<String> names = new ArrayList<>();   // <String>: this list holds Strings
names.add("Ada");                         // [Ada]
names.add("Linus");                       // [Ada, Linus]
names.add(0, "Grace");                    // [Grace, Ada, Linus]: insert at index 0
names.get(1)                              // "Ada"
names.set(1, "Alan");                     // [Grace, Alan, Linus]
names.remove("Linus");                    // [Grace, Alan]
names.size()                              // 2
names.contains("Alan")                    // true
names.indexOf("Zed")                      // -1: not found
```

Lists hold **objects**, not primitives. Use `List<Integer>`, not `List<int>`. Java converts between `int` and `Integer` automatically ("boxing").

**A trap with `remove`:** on a `List<Integer>`, `list.remove(1)` removes the element at **index 1**, not the value 1. To remove the value, write `list.remove(Integer.valueOf(1))`.

```quiz
`List<Integer> nums = new ArrayList<>(List.of(5, 1, 7, 1));` then `nums.remove(1);`. What is `nums`?
= [5, 7, 1]
= 5, 7, 1
> `remove(1)` with an `int` argument means "remove the element at index 1", which is the first `1`, leaving `[5, 7, 1]`. To remove the value 1 you need `remove(Integer.valueOf(1))`.
```

**Fixed lists.** `List.of("a", "b")` makes a list that can **never** change: `add`, `remove` and `set` throw `UnsupportedOperationException`. `new ArrayList<>(List.of("a", "b"))` makes a changeable copy.

**ArrayList or LinkedList?** Both implement `List`. `ArrayList` stores elements in an array: `get(i)` is instant, but inserting at the front shifts everything. `LinkedList` chains nodes: inserting at the front is instant, but `get(i)` walks from the start. In practice, use `ArrayList` unless you have a specific reason not to.

## 2. Maps

A **map** stores key → value pairs. Each key appears at most once:

```java
Map<String, Integer> ages = new HashMap<>();
ages.put("Ada", 36);
ages.put("Alan", 41);
ages.put("Ada", 37);              // replaces the old value for "Ada"
ages.get("Ada")                   // 37
ages.get("Zed")                   // null: no such key
ages.getOrDefault("Zed", 0)       // 0
ages.containsKey("Alan")          // true
ages.size()                       // 2

for (Map.Entry<String, Integer> e : ages.entrySet()) {
    System.out.println(e.getKey() + " is " + e.getValue());
}
```

**Counting** is the most common map job. Two ways to write it:

```java
Map<String, Integer> counts = new HashMap<>();
for (String w : words) {
    counts.put(w, counts.getOrDefault(w, 0) + 1);
}
// or the same thing in one call:
for (String w : words) {
    counts.merge(w, 1, Integer::sum);   // if absent, put 1; otherwise add 1 to the old value
}
```

`HashMap` keeps keys in no particular order. `TreeMap` keeps them sorted. `LinkedHashMap` keeps the order you inserted them.

```quiz
After this code, what is `counts.get("b")`?

~~~java
Map<String, Integer> counts = new HashMap<>();
for (String w : List.of("a", "b", "a", "b", "b", "c")) {
    counts.put(w, counts.getOrDefault(w, 0) + 1);
}
~~~
= 3
> Each time "b" is seen, its count goes up by one: 1, 2, 3. "a" ends at 2 and "c" at 1.
```

## 3. Sets

A **set** holds each value at most once. Adding a value that is already there does nothing:

```java
Set<String> seen = new HashSet<>();
seen.add("red");        // true: it was added
seen.add("red");        // false: already there, nothing changes
seen.contains("red")    // true, and very fast even for huge sets
seen.size()             // 1

Set<String> unique = new HashSet<>(listWithRepeats);   // a quick way to drop duplicates
Set<String> sorted = new TreeSet<>(listWithRepeats);   // drops duplicates AND sorts
```

`HashSet` has no order. `TreeSet` keeps its elements sorted. `HashSet` and `HashMap` rely on the elements' `equals` and `hashCode` methods (you will write those yourself in Module 2).

```quiz
What does `new TreeSet<>(List.of("pear", "apple", "pear", "fig"))` contain, in order?
= [apple, fig, pear]
= apple, fig, pear
> A set drops the second "pear", and a `TreeSet` keeps its elements sorted, in alphabetical order for strings.
```

## 4. Looping and removing safely

The for-each loop works on every list and set, and on `map.keySet()`, `map.values()` and `map.entrySet()`.

**Do not add to or remove from a collection while a for-each loop is running over it.** Java detects this and throws `ConcurrentModificationException`:

```java
for (String w : words) {
    if (w.isEmpty()) words.remove(w);    // throws ConcurrentModificationException
}
```

Use an **iterator** and its own `remove`, or `removeIf`:

```java
Iterator<String> it = words.iterator();
while (it.hasNext()) {
    String w = it.next();
    if (w.isEmpty()) it.remove();        // safe: removes the element next() just returned
}

words.removeIf(w -> w.isEmpty());        // the same thing in one line
```

```quiz
Which of these safely remove every negative number from `List<Integer> nums` (an `ArrayList`)? Select all.
- [ ] `for (Integer n : nums) if (n < 0) nums.remove(n);`
- [x] `nums.removeIf(n -> n < 0);`
- [x] an `Iterator` loop that calls `it.remove()` when `it.next()` is negative
- [ ] `for (int i = 0; i < nums.size(); i++) if (nums.get(i) < 0) nums.remove(i);`
> Removing inside a for-each loop throws `ConcurrentModificationException`. `removeIf` and the iterator's own `remove` are safe. The index loop does not crash, but it **skips** elements: after removing index `i`, the next element slides into position `i` and the loop moves on to `i + 1`. Two negatives in a row would leave one behind.
```

## 5. Generics

The `<...>` part is a **type parameter**. `List<String>` means "a list whose elements are Strings", so the compiler can stop you adding an `Integer`, and `get` returns a `String` with no cast.

You can write your own generic methods and classes:

```java
static <T> T firstOrDefault(List<T> list, T fallback) {   // <T> declares the type parameter
    return list.isEmpty() ? fallback : list.get(0);
}

String s = firstOrDefault(List.of("x", "y"), "none");    // T is String
Integer n = firstOrDefault(List.of(), 0);                // T is Integer

class Box<T> {
    private final T value;
    Box(T value) { this.value = value; }
    T get() { return value; }
}
Box<String> b = new Box<>("hi");     // <> lets Java fill in the type from the left side
```

One surprise you will meet in Module 2: a `List<String>` is **not** a `List<Object>`, even though every `String` is an `Object`.

## 6. Records

A **record** is a short way to write a small immutable class that just holds values:

```java
record Point(int x, int y) { }

Point p = new Point(3, 4);
p.x()                          // 3: accessor methods are generated for you
p.equals(new Point(3, 4))      // true: equals and hashCode compare the fields
p.toString()                   // "Point[x=3, y=4]"
```

Java writes the constructor, the accessors, `equals`, `hashCode` and `toString` for you. Records are great as map keys and set elements, because their `equals` and `hashCode` are always correct. You can add your own methods, and a check in the constructor:

```java
record Point(int x, int y) {
    Point {
        if (x < 0 || y < 0) throw new IllegalArgumentException("negative");
    }
    double distanceToOrigin() { return Math.sqrt(x * x + y * y); }
}
```

```quiz
`Set<Point> s = new HashSet<>();` then `s.add(new Point(1, 2)); s.add(new Point(1, 2));`. What is `s.size()`? (`Point` is a record.)
= 1
> The two `Point` objects are different objects, but records compare by their fields, so they are equal and have the same hash code. The set keeps one. With a plain class that did not override `equals` and `hashCode`, the size would be 2.
```

## Recap

- `ArrayList`: the default list. `get`, `add`, `set`, `remove`, `size`, `contains`. On a `List<Integer>`, `remove(1)` removes index 1.
- `List.of(...)` cannot change. Wrap it in `new ArrayList<>(...)` to get a changeable copy.
- `HashMap`: key → value. `put`, `get` (null if missing), `getOrDefault`, `merge`, `containsKey`, `entrySet`.
- `HashSet`: no duplicates, fast `contains`. `TreeSet` / `TreeMap`: kept sorted.
- Never change a collection inside a for-each loop over it. Use `removeIf` or an iterator's `remove`.
- Generics (`<T>`) make collections and methods type-safe. Collections hold objects (`Integer`, not `int`).
- A `record` is an immutable value class with `equals`, `hashCode` and `toString` written for you.

## Your turn

Five methods on lists of words, using lists, maps, sets, safe removal and one generic method.

```exercise
title: Word statistics with collections
file: src/main/java/practice/basics/WordStats.java
smoke: practice.basics.WordStatsSmokeTest
grade: practice.basics.WordStatsGradeTest
solution: solutions/WordStats.java
```
