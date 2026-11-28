# Maps

```video
H62Jfv1DJlU | Map and HashMap · Coding with John · 10 min
```

By the end of this lesson you can store key-to-value pairs in a `HashMap`, count things with it, loop over it, group values into lists, and pick the map type that gives the order you want.

## Step 1: Look up a value by its key

A list finds things by position: "the element at index 3". Often you want to find a value by something meaningful instead, such as a student's grade by their ID. A **map** stores **key-value pairs**: you give it a key and it gives back the value stored for that key. Each key appears at most once.

```java
import java.util.*;

Map<String, Integer> ages = new HashMap<>();   // keys are Strings, values are Integers
ages.put("Ada", 36);        // {Ada=36}
ages.put("Alan", 41);       // {Ada=36, Alan=41}
ages.put("Ada", 37);        // {Ada=37, Alan=41}   same key: the old value is replaced
ages.get("Ada")             // 37
ages.get("Zed")             // null: no such key
ages.getOrDefault("Zed", 0) // 0: the fallback you give, when the key is missing
ages.containsKey("Alan")    // true
ages.size()                 // 2   the number of keys
ages.remove("Alan");        // {Ada=37}
```

`Map<String, Integer>` has two types: the key type, then the value type. As with lists, write `Map` on the left and `HashMap` on the right. Both must be objects, so `Integer` and not `int`. `null` means "no object at all" (Unit 2, lesson "References, null and equality", Step 3). `get` returns `null` when the key is missing, and printing it shows the word `null`. `getOrDefault` lets you choose a safer answer.

A map prints as `{key=value, ...}`. The checks build the map they expect with `Map.of("a", 5, "b", 1)`, which works like `List.of`: a fixed map written in one line, keys and values taking turns. Two maps are `equals` when they hold the same pairs. Order does not matter.

```code
title: Add only if new
hint: `containsKey` tells you whether the key is already in the map.
hint: If the key is there, return `false` and do not touch the map.
hint: Otherwise `put` the pair and return `true`.
Write `static boolean addIfNew(Map<String, Integer> m, String key, int value)`. If `key` is not in `m`, put the pair in and return `true`. If `key` is already there, leave the map alone and return `false`.

For example, adding `"a"` with `5` to an empty map returns `true`; adding `"a"` with `9` afterwards returns `false` and the value stays `5`. Adding `"b"` with `1` to `{a=5}` returns `true`, and the map becomes `{a=5, b=1}`.

~~~starter
import java.util.*;

static boolean addIfNew(Map<String, Integer> m, String key, int value) {
    return false;
}
~~~
~~~check
import java.util.*;
Check.check("addIfNew(empty, a, 5)", true, () -> addIfNew(new HashMap<>(), "a", 5));
Check.check("map after addIfNew(empty, a, 5)", Map.of("a", 5), () -> { Map<String, Integer> m = new HashMap<>(); addIfNew(m, "a", 5); return m; });
Check.check("addIfNew({a=5}, a, 9)", false, () -> addIfNew(new HashMap<>(Map.of("a", 5)), "a", 9));
Check.check("map after addIfNew({a=5}, a, 9)", Map.of("a", 5), () -> { Map<String, Integer> m = new HashMap<>(Map.of("a", 5)); addIfNew(m, "a", 9); return m; });
Check.check("map after addIfNew({a=5}, b, 1)", Map.of("a", 5, "b", 1), () -> { Map<String, Integer> m = new HashMap<>(Map.of("a", 5)); addIfNew(m, "b", 1); return m; });
~~~
~~~solution
import java.util.*;

static boolean addIfNew(Map<String, Integer> m, String key, int value) {
    if (m.containsKey(key)) {
        return false;
    }
    m.put(key, value);
    return true;
}
~~~
```

```quiz
What does the last line print?

~~~java
Map<String, Integer> m = new HashMap<>();
m.put("a", 1);
m.put("b", 2);
m.put("a", 3);
System.out.println(m.get("a") + " " + m.get("c") + " " + m.getOrDefault("c", 0) + " " + m.size());
~~~

= 3 null 0 2
hint: The second `put("a", ...)` replaces the first value, and the map has only two keys, `a` and `b`.
hint: `get("c")` gives `null` because `c` was never put. `getOrDefault("c", 0)` gives the fallback `0`.

> `put("a", 3)` replaced the `1`, so `get("a")` is `3`. `c` is not a key, so `get("c")` is `null` (printed as `null`) while `getOrDefault("c", 0)` is `0`. The keys are `a` and `b`, so `size()` is `2`, not 3.
```

## Step 2: Counting with a map

The most common job for a map is counting. The key is the thing you count, and the value is how many times you have seen it. For each item: read its count so far (`0` if it is new), add 1, and put the new count back.

```java
List<String> words = List.of("to", "be", "or", "to", "be", "to");
Map<String, Integer> counts = new HashMap<>();
for (String w : words) {
    counts.put(w, counts.getOrDefault(w, 0) + 1);
}
// {to=3, be=2, or=1}   (the printed order of a HashMap can differ: see Step 5)
```

`getOrDefault(w, 0)` is what makes the first sighting work: a missing word counts as `0`, and `0 + 1` is stored. Nothing else is needed.

A key can also be a single character. The type for one `char` as an object is `Character`, so a map of letter counts is `Map<Character, Integer>`. Java boxes a `char` into a `Character` for you, just as it boxes an `int` into an `Integer`:

```java
char c = 'a';
Map<Character, Integer> m = new HashMap<>();
m.put(c, 1);           // boxed automatically
m.get('a')             // 1
```

```code
title: Count the letters
hint: The map type is `Map<Character, Integer>`. Make an empty `HashMap`.
hint: Loop over the positions of `s` and take each character with `s.charAt(i)`. For each character, do what the word-count loop did for each word.
hint: `counts.put(c, counts.getOrDefault(c, 0) + 1);`
Write `static Map<Character, Integer> letterCounts(String s)` that returns how many times each character appears in `s`. Every character counts, spaces included. For the empty string, return an empty map.

For example, `letterCounts("banana")` is `{b=1, a=3, n=2}`.

~~~starter
import java.util.*;

static Map<Character, Integer> letterCounts(String s) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
Check.check("letterCounts(\"banana\")", Map.of('b', 1, 'a', 3, 'n', 2), () -> letterCounts("banana"));
Check.check("letterCounts(\"\")", Map.of(), () -> letterCounts(""));
Check.check("letterCounts(\"aab\")", Map.of('a', 2, 'b', 1), () -> letterCounts("aab"));
Check.check("letterCounts(\"a a\")", Map.of('a', 2, ' ', 1), () -> letterCounts("a a"));
~~~
~~~solution
import java.util.*;

static Map<Character, Integer> letterCounts(String s) {
    Map<Character, Integer> counts = new HashMap<>();
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        counts.put(c, counts.getOrDefault(c, 0) + 1);
    }
    return counts;
}
~~~
```

```quiz
After this code, what is `counts.get("b")`?

~~~java
Map<String, Integer> counts = new HashMap<>();
for (String w : List.of("a", "b", "a", "b", "b", "c")) {
    counts.put(w, counts.getOrDefault(w, 0) + 1);
}
~~~

= 3
hint: Follow only the `"b"` words. Its count starts missing, so it counts as 0.
hint: `"b"` appears at positions 2, 4 and 5 of the list: 1, then 2, then 3.

> Each time `"b"` comes up, its count goes up by one: 1, then 2, then 3. `"a"` ends at 2 and `"c"` at 1.
```

## Step 3: Looping over a map

A map is not a list, so you cannot loop over it directly. It gives you three views you can loop over:

- `keySet()`: all the keys.
- `values()`: all the values.
- `entrySet()`: all the pairs. Each pair is a `Map.Entry`, and you read it with `getKey()` and `getValue()`.

```java
Map<String, Integer> ages = new HashMap<>();
ages.put("Ada", 36);
ages.put("Alan", 41);

for (String name : ages.keySet()) {            // every key
    System.out.println(name);
}
int total = 0;
for (int age : ages.values()) {                // every value
    total += age;
}
for (Map.Entry<String, Integer> e : ages.entrySet()) {   // key and value together
    System.out.println(e.getKey() + " is " + e.getValue());
}
```

To find the best pair, keep "the best so far" as in Unit 1, lesson 3 "Decisions and loops", Step 5, but keep the whole entry, so you have both its key and its value:

```java
Map.Entry<String, Integer> best = null;
for (Map.Entry<String, Integer> e : ages.entrySet()) {
    if (best == null || e.getValue() > best.getValue()) {
        best = e;
    }
}
// best.getKey() is "Alan"
```

`best` starts as `null` ("no entry yet"), so the first entry always wins. `e.getValue() > best.getValue()` compares two `Integer`s with `>`, which is safe: it unboxes both (lesson 1 of this unit, Step 4).

```code
title: Add up the values
hint: You only need the numbers, not the keys. Which of the three views gives just the values?
hint: Loop `for (int v : m.values())` and add each `v` to a running total.
hint: Start `int total = 0;` and return `total` after the loop.
Write `static int totalOf(Map<String, Integer> m)` that returns the sum of all the values in `m`. An empty map gives `0`.

For example, `{a=3, b=4}` gives `7`.

~~~starter
import java.util.*;

static int totalOf(Map<String, Integer> m) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("totalOf({a=3, b=4})", 7, () -> totalOf(Map.of("a", 3, "b", 4)));
Check.check("totalOf({})", 0, () -> totalOf(Map.of()));
Check.check("totalOf({x=-2, y=5, z=5})", 8, () -> totalOf(Map.of("x", -2, "y", 5, "z", 5)));
~~~
~~~solution
import java.util.*;

static int totalOf(Map<String, Integer> m) {
    int total = 0;
    for (int v : m.values()) {
        total += v;
    }
    return total;
}
~~~
```

```code
title: The key with the biggest value
hint: You need both the key and the value, so loop over `entrySet()`.
hint: Keep the best entry so far, starting at `null` as in the example. Do not start a best value at `0`: the values can all be negative.
hint: After the loop, `best` is still `null` only if the map was empty. Return `""` in that case, and `best.getKey()` otherwise.
Write `static String topKey(Map<String, Integer> m)` that returns the key with the largest value. The values can be negative. No two keys share the largest value. For an empty map, return `""`.

For example, `{a=3, b=9, c=4}` gives `"b"`, and `{x=-5, y=-2}` gives `"y"`.

~~~starter
import java.util.*;

static String topKey(Map<String, Integer> m) {
    return "";
}
~~~
~~~check
import java.util.*;
Check.check("topKey({a=3, b=9, c=4})", "b", () -> topKey(Map.of("a", 3, "b", 9, "c", 4)));
Check.check("topKey({solo=1})", "solo", () -> topKey(Map.of("solo", 1)));
Check.check("topKey({x=-5, y=-2, z=-9})", "y", () -> topKey(Map.of("x", -5, "y", -2, "z", -9)));
Check.check("topKey({p=7, q=1, r=2})", "p", () -> topKey(Map.of("p", 7, "q", 1, "r", 2)));
Check.check("topKey({})", "", () -> topKey(Map.of()));
~~~
~~~solution
import java.util.*;

static String topKey(Map<String, Integer> m) {
    Map.Entry<String, Integer> best = null;
    for (Map.Entry<String, Integer> e : m.entrySet()) {
        if (best == null || e.getValue() > best.getValue()) {
            best = e;
        }
    }
    if (best == null) {
        return "";
    }
    return best.getKey();
}
~~~
```

## Step 4: A map of lists

A value can be any object, including a list. That lets one key hold many values. For example, group words by their first letter: the key is a letter, and the value is the list of words that start with it.

```java
Map<Character, List<String>> groups = new HashMap<>();
for (String w : List.of("ant", "bee", "apple")) {
    char first = w.charAt(0);
    if (!groups.containsKey(first)) {
        groups.put(first, new ArrayList<>());   // first word for this letter: make its list
    }
    groups.get(first).add(w);                    // then add to the list that is in the map
}
// {a=[ant, apple], b=[bee]}
```

The pattern is "if the key is missing, put a new empty list; then add". The last line works because `groups.get(first)` hands back the **same** list object that is stored in the map (two names for one object, as in Unit 2, lesson "References, null and equality", Step 1), so `add` changes the list inside the map.

The same choice comes up with student grades. One grade per student ID is `Map<Integer, Integer>`. Several grades per ID is `Map<Integer, List<Integer>>`.

```quiz
From Lecture 2, Problem 3: "You want to gather data about student grades in a course. You need to keep track of student IDs and grades. How would you organize this data?"

Here each ID is a whole number, and each student has one final grade, also a whole number. Which type fits best?

- [ ] `List<Integer>` :: A list finds a grade by position, not by student ID. You would have to search for the ID.
- [x] `Map<Integer, Integer>`
- [ ] `Map<Integer, List<Integer>>` :: That holds many grades per student. Here each student has exactly one.
- [ ] `Map<int, int>` :: A map's types must be objects, not primitives. Write `Integer`.

> You look grades up by student ID, so the ID is the key and the grade is the value: `Map<Integer, Integer>`. If a student could have several grades, the value would become a list.
```

```code
title: Group words by their first letter
hint: The map type is `Map<Character, List<String>>`.
hint: For each word, take its first letter with `charAt(0)`. If the map has no list for it yet, `put` a new `ArrayList` first.
hint: `groups.get(first).add(w);` adds to the list that is already inside the map. Do not `put` a new list every time, or you lose the earlier words.
Write `static Map<Character, List<String>> byFirstLetter(List<String> words)`. Each key is a first letter, and its value is the list of words starting with that letter, in the order they appear. Assume every word has at least one character.

For example, `byFirstLetter(List.of("ant", "bee", "apple"))` is `{a=[ant, apple], b=[bee]}`.

~~~starter
import java.util.*;

static Map<Character, List<String>> byFirstLetter(List<String> words) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
Check.check("byFirstLetter([ant, bee, apple])", Map.of('a', List.of("ant", "apple"), 'b', List.of("bee")), () -> byFirstLetter(List.of("ant", "bee", "apple")));
Check.check("byFirstLetter([])", Map.of(), () -> byFirstLetter(List.of()));
Check.check("byFirstLetter([x, xy, xyz])", Map.of('x', List.of("x", "xy", "xyz")), () -> byFirstLetter(List.of("x", "xy", "xyz")));
Check.check("byFirstLetter([b, a, b])", Map.of('a', List.of("a"), 'b', List.of("b", "b")), () -> byFirstLetter(List.of("b", "a", "b")));
~~~
~~~solution
import java.util.*;

static Map<Character, List<String>> byFirstLetter(List<String> words) {
    Map<Character, List<String>> groups = new HashMap<>();
    for (String w : words) {
        char first = w.charAt(0);
        if (!groups.containsKey(first)) {
            groups.put(first, new ArrayList<>());
        }
        groups.get(first).add(w);
    }
    return groups;
}
~~~
```

## Step 5: The order of a map

Print a `HashMap` and the pairs come out in an order you did not choose. It is fixed by the way the map stores things, and you must not rely on it. Java has two other maps that promise an order:

| Map | Order when you loop over it |
|---|---|
| `HashMap` | no promised order, but fast |
| `TreeMap` | sorted by key (alphabetical for Strings, smallest first for numbers) |
| `LinkedHashMap` | the order the keys were first put in |

They all do `put`, `get` and the rest in the same way. You choose by the type on the right: `new TreeMap<>()` or `new LinkedHashMap<>()`. A new map can also start as a copy of another: `new TreeMap<>(other)` holds the same pairs, in sorted order. In the same way, `new ArrayList<>(m.keySet())` makes a list of the keys, in the order the map hands them out.

```java
Map<String, Integer> m = new HashMap<>();
m.put("pear", 1);
m.put("apple", 2);
m.put("fig", 3);
new ArrayList<>(m.keySet())                 // some unpredictable order
new ArrayList<>(new TreeMap<>(m).keySet())  // [apple, fig, pear]
```

```code
title: Count in order of first sight
hint: You need a map that remembers the order keys were first put in. Which of the three is it?
hint: Count the way Step 2 did: `put(w, getOrDefault(w, 0) + 1)` for each word.
hint: A repeated word only changes its value. The insertion-order map keeps the word in the place of its first `put`.
Write `static Map<String, Integer> countInOrder(List<String> words)` that returns how many times each word appears. Looping over the result must give the words in the order they first appear in `words`.

For example, `countInOrder(List.of("pear", "fig", "pear"))` is `{pear=2, fig=1}`, and looping over it gives `pear` first, then `fig`.

~~~starter
import java.util.*;

static Map<String, Integer> countInOrder(List<String> words) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
Check.check("countInOrder([pear, fig, pear])", Map.of("pear", 2, "fig", 1), () -> countInOrder(List.of("pear", "fig", "pear")));
Check.check("order of keys of countInOrder([pear, apple, fig, kiwi, banana])", List.of("pear", "apple", "fig", "kiwi", "banana"), () -> new ArrayList<>(countInOrder(List.of("pear", "apple", "fig", "kiwi", "banana")).keySet()));
Check.check("order with repeats: countInOrder([kiwi, fig, kiwi, apple, fig])", List.of("kiwi", "fig", "apple"), () -> new ArrayList<>(countInOrder(List.of("kiwi", "fig", "kiwi", "apple", "fig")).keySet()));
Check.check("countInOrder([])", Map.of(), () -> countInOrder(List.of()));
~~~
~~~solution
import java.util.*;

static Map<String, Integer> countInOrder(List<String> words) {
    Map<String, Integer> counts = new LinkedHashMap<>();
    for (String w : words) {
        counts.put(w, counts.getOrDefault(w, 0) + 1);
    }
    return counts;
}
~~~
```

```quiz
A program reads a file of words and must print a word-count table with the words listed alphabetically. Which map should hold the counts?

- [ ] `HashMap` :: Its loop order is not promised, so the table could come out in any order.
- [x] `TreeMap`
- [ ] `LinkedHashMap` :: That lists the words in the order they were first read, which is not alphabetical unless the file is already sorted.

> `TreeMap` keeps its keys sorted, so looping over it lists the words alphabetically with no extra work. `LinkedHashMap` would be the answer if the table had to follow the order the words first appeared.
```

## Step 6: Put it together: group words by length

Combine the pattern from Step 4 with the sorted order of Step 5. Words are grouped by how long they are, and the groups must come out shortest first.

Here the key is a number, `w.length()`, and it is boxed into an `Integer` for you. Make the map with `new TreeMap<>()`: that object keeps its keys sorted, so the lengths come out in increasing order. The return type `TreeMap<Integer, List<String>>` tells the caller they get a sorted map.

```code
title: Group words by length
hint: The shape is the same as `byFirstLetter`: if the key has no list yet, `put` a new `ArrayList`, then `get(key).add(word)`.
hint: The key is `w.length()`. The starter already returns a `new TreeMap<>()`: build your groups in one like it, so the keys stay sorted.
hint: Loop over `words` in order, so each list keeps the input order. Return the map you filled.
Write `static TreeMap<Integer, List<String>> groupByLength(List<String> words)`. Each key is a word length, and its value is the list of words with that length, in the order they appear. Looping over the map must give the lengths from shortest to longest.

For example, `groupByLength(List.of("to", "be", "or", "not"))` is `{2=[to, be, or], 3=[not]}`.

~~~starter
import java.util.*;

static TreeMap<Integer, List<String>> groupByLength(List<String> words) {
    return new TreeMap<>();
}
~~~
~~~check
import java.util.*;
Check.check("groupByLength([to, be, or, not])", Map.of(2, List.of("to", "be", "or"), 3, List.of("not")), () -> groupByLength(List.of("to", "be", "or", "not")));
Check.check("groupByLength([])", Map.of(), () -> groupByLength(List.of()));
Check.check("groupByLength([hello, a, world, hi, b])", Map.of(1, List.of("a", "b"), 2, List.of("hi"), 5, List.of("hello", "world")), () -> groupByLength(List.of("hello", "a", "world", "hi", "b")));
Check.check("keys of groupByLength([ccc, a, bb]) in order", List.of(1, 2, 3), () -> new ArrayList<>(groupByLength(List.of("ccc", "a", "bb")).keySet()));
~~~
~~~solution
import java.util.*;

static TreeMap<Integer, List<String>> groupByLength(List<String> words) {
    TreeMap<Integer, List<String>> groups = new TreeMap<>();
    for (String w : words) {
        int len = w.length();
        if (!groups.containsKey(len)) {
            groups.put(len, new ArrayList<>());
        }
        groups.get(len).add(w);
    }
    return groups;
}
~~~
```

## Recap

- A `Map<K, V>` stores key-to-value pairs. `put` replaces an existing key's value; `get` gives `null` for a missing key; `getOrDefault(key, fallback)` gives your own answer; `containsKey` asks.
- Count with `counts.put(x, counts.getOrDefault(x, 0) + 1)`.
- Loop with `keySet()`, `values()` or `entrySet()`. An entry has `getKey()` and `getValue()`.
- For many values per key, use a map of lists: "if the key is missing, put a new list; then add".
- `HashMap` has no promised order, `TreeMap` is sorted by key, `LinkedHashMap` keeps insertion order.
