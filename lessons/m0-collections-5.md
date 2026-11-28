# Looping over a collection, and removing safely

```video
G3uNYHtn83c | Iterators · Alex Lee · 7 min
```

By the end of this lesson you can loop over lists, sets and maps, explain why removing inside a for-each loop crashes, and remove safely with an `Iterator` or by building a new collection.

## Step 1: for-each works on collections

You already loop over arrays with for-each. The same loop works on any list or set, and on the three views of a map from lesson 2 of this unit, Maps, Step 3:

```java
import java.util.*;

List<String> names = List.of("Ada", "Alan");
for (String n : names) { ... }                       // each element of a list

Set<Integer> ids = Set.of(7, 8, 9);
for (int id : ids) { ... }                           // each element of a set

Map<String, Integer> ages = new HashMap<>();
for (String k : ages.keySet()) { ... }               // each key
for (int v : ages.values()) { ... }                  // each value
for (Map.Entry<String, Integer> e : ages.entrySet()) { ... }   // each pair
```

A map itself is not looped over directly. You loop over one of its three views. A set has no positions, so for-each is the usual way to visit its elements, and the order is whatever the set gives (sorted for a `TreeSet`, not promised for a `HashSet`).

```code
title: Count the long words
hint: A set has no `get(i)`, so use a for-each loop.
hint: Keep a counter. Add 1 when `w.length() > n`.
hint: Return the counter after the loop.
Write `static int countLong(Set<String> words, int n)` that returns how many words in the set are longer than `n` characters. A set has no indexes, so use a for-each loop.

For example, `countLong(Set.of("a", "abc", "abcd"), 2)` is `2`.

~~~starter
import java.util.*;

static int countLong(Set<String> words, int n) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("countLong({a, abc, abcd}, 2)", 2, () -> countLong(Set.of("a", "abc", "abcd"), 2));
Check.check("countLong({}, 1)", 0, () -> countLong(Set.of(), 1));
Check.check("countLong({ab, cd}, 2)", 0, () -> countLong(Set.of("ab", "cd"), 2));
Check.check("countLong({hello, world, hi}, 1)", 3, () -> countLong(Set.of("hello", "world", "hi"), 1));
~~~
~~~solution
import java.util.*;

static int countLong(Set<String> words, int n) {
    int count = 0;
    for (String w : words) {
        if (w.length() > n) {
            count++;
        }
    }
    return count;
}
~~~
```

```quiz
Which of these can be the thing after the colon in a for-each loop? Select all.

- [x] an array, such as `int[] a`
- [x] a `List<String>`
- [x] `map.keySet()` for a `Map<String, Integer>`
- [ ] a `Map<String, Integer>` itself :: A map holds pairs, so it has no single "element" to hand out. Loop over its `keySet()`, `values()` or `entrySet()`.

> for-each needs something that hands out one element at a time. Arrays, lists, sets and the three views of a map do. A map as a whole does not, because it is made of pairs.
```

## Step 2: Removing inside a for-each loop crashes

It is tempting to remove elements while you loop. Do not do it with for-each:

```java
List<String> words = new ArrayList<>(List.of("", "a", "b"));
for (String w : words) {
    if (w.isEmpty()) {
        words.remove(w);      // the loop's next step throws ConcurrentModificationException
    }
}
```

Behind the scenes, a for-each loop over a collection uses a helper object, an **iterator** (Step 3), that remembers its place and how big the collection was. Each time the loop asks for the next element, the iterator first checks that nobody else changed the collection. If something did, it throws `ConcurrentModificationException`. The name means "the collection was modified while something else was using it".

Java does not always notice. The check happens only when the loop asks for another element. If you remove the second-to-last element, the list is now one shorter, so the loop thinks it has reached the end and stops quietly: no error, and the last element is never looked at. So a program with this bug can pass a test and still be wrong. The rule is simple: **never add to or remove from a collection while a for-each loop is running over it.**

This is the one time you should write the broken code on purpose, so you can see the error for yourself.

```code
title: See the crash
hint: Do not try to fix the loop: this check passes when your method throws. Copy the shape of the example above.
hint: Use a for-each loop over `words`. Inside it, when `w.isEmpty()`, call `words.remove(w)`.
hint: If the check says "no exception", your loop did not remove anything inside the for-each. If it names another exception, compare your loop with the example line by line.
Write `static void removeEmpties(List<String> words)` that tries to remove every empty string `""` from `words` with a for-each loop and `words.remove(w)`, exactly as the example does. Do not fix it: the point is to watch it fail. The check runs your method on `["", "a", "b"]`, catches the exception, and passes when its name is `ConcurrentModificationException`.

~~~starter
import java.util.*;

static void removeEmpties(List<String> words) {
}
~~~
~~~check
import java.util.*;
Check.check("name of the exception from removeEmpties([\"\", \"a\", \"b\"])", "ConcurrentModificationException", () -> {
    try {
        removeEmpties(new ArrayList<>(List.of("", "a", "b")));
        return "no exception";
    } catch (RuntimeException e) {
        return e.getClass().getSimpleName();
    }
});
~~~
~~~solution
import java.util.*;

static void removeEmpties(List<String> words) {
    for (String w : words) {
        if (w.isEmpty()) {
            words.remove(w);
        }
    }
}
~~~
```

```quiz
`words` is `["", "a", "b", "c"]`. Which loops throw `ConcurrentModificationException`? Select all.

- [x] `for (String w : words) { if (w.isEmpty()) words.remove(w); }`
- [ ] `for (String w : words) { if (w.equals("b")) words.remove(w); }` :: `"b"` is the second-to-last element. After removing it the list has 3 elements and the loop has already handed out 3, so it thinks it is done and stops without asking again. No exception, and `"c"` is never looked at.
- [ ] `for (String w : words) { System.out.println(w.length()); }` :: This loop only reads. Nothing changes the list while it runs.
- [ ] `for (int i = 0; i < words.size(); i++) { if (words.get(i).isEmpty()) words.remove(i); }` :: This is not a for-each, so there is no loop object to complain. It runs without an error, but Step 4 shows it can skip elements.

> The exception comes from a for-each loop noticing, when it asks for the next element, that its collection changed. The first loop removes `""` at the start, then asks again and throws. The second removes the second-to-last element, so it never asks again: the bug is silent. The third never changes the list. The fourth has no hidden iterator to throw, but it can still go wrong, as Step 4 shows.
```

## Step 3: Remove safely with an `Iterator`

An **iterator** is the object a for-each loop uses behind the scenes. You can use one yourself, and unlike for-each, it can remove the element it just gave you. It has three methods:

- `hasNext()`: are there more elements?
- `next()`: give me the next element.
- `remove()`: remove the element that `next()` gave last.

```java
Iterator<String> it = words.iterator();
while (it.hasNext()) {
    String w = it.next();          // the next element
    if (w.isEmpty()) {
        it.remove();               // removes w from words, and the iterator knows
    }
}
```

`it.remove()` removes the element and also updates the iterator's own record of where it is and how big the list is, so its next check finds nothing wrong. Call `next()` first, and call `remove()` at most once after each `next()`. Notice that `Iterator<String>` is a type, like `List<String>`: the `<String>` says what it hands out.

```code
title: Remove the negatives
hint: Make an iterator with `nums.iterator()`, and loop `while (it.hasNext())`.
hint: `int x = it.next();` gives the next number. If `x < 0`, call `it.remove();`.
hint: Do not call `nums.remove(...)` inside the loop. Only the iterator's own `remove`.
Write `static void removeNegatives(List<Integer> nums)` that removes every negative number from `nums`, changing the list itself, using an iterator.

For example, `[3, -1, -2, 5]` becomes `[3, 5]`.

~~~starter
import java.util.*;

static void removeNegatives(List<Integer> nums) {
}
~~~
~~~check
import java.util.*;
Check.check("removeNegatives([3, -1, -2, 5])", List.of(3, 5), () -> { List<Integer> l = new ArrayList<>(List.of(3, -1, -2, 5)); removeNegatives(l); return l; });
Check.check("removeNegatives([-4, -5, -6])", List.of(), () -> { List<Integer> l = new ArrayList<>(List.of(-4, -5, -6)); removeNegatives(l); return l; });
Check.check("removeNegatives([1, 2, 3])", List.of(1, 2, 3), () -> { List<Integer> l = new ArrayList<>(List.of(1, 2, 3)); removeNegatives(l); return l; });
Check.check("removeNegatives([0, -1])", List.of(0), () -> { List<Integer> l = new ArrayList<>(List.of(0, -1)); removeNegatives(l); return l; });
~~~
~~~solution
import java.util.*;

static void removeNegatives(List<Integer> nums) {
    Iterator<Integer> it = nums.iterator();
    while (it.hasNext()) {
        int x = it.next();
        if (x < 0) {
            it.remove();
        }
    }
}
~~~
```

```quiz
What does the last line print?

~~~java
List<Integer> list = new ArrayList<>(List.of(2, 7, 4, 9));
Iterator<Integer> it = list.iterator();
while (it.hasNext()) {
    int x = it.next();
    if (x % 2 == 0) {
        it.remove();
    }
}
System.out.println(list);
~~~

Type exactly what Java prints, brackets included.

= [7, 9]
hint: The loop looks at 2, 7, 4 and 9 in turn. `x % 2 == 0` is true for an even number.
hint: The even numbers `2` and `4` are removed. The odd ones stay in their order.

> The iterator visits every element once. `2` and `4` are even, so `it.remove()` takes them out, and `7` and `9` stay: `[7, 9]`.
```

## Step 4: The index loop that skips

You can also remove inside an ordinary index loop. It does not throw, but a forward loop has a quiet bug. Removing the element at `i` makes everything after it slide one place to the left. So the element that is now at `i` is the one you have not looked at yet, and the loop's `i++` moves past it.

```text
words = ["x", "", "", "y"]      i = 0: "x", keep
i = 1: "" at index 1, remove -> ["x", "", "y"]
i = 2: "y"   <- the second "" slid into index 1 and was skipped
result ["x", "", "y"]           one empty string is left behind
```

Two fixes work. Loop backwards, from the last index to `0`, so removing at `i` only moves elements you have already passed. Or, loop forwards but do `i--` after each removal so you look at the same index again. (`i--` takes 1 from `i`, like the `n--` in Unit 1, lesson 3 "Decisions and loops", Step 3.)

```java
for (int i = words.size() - 1; i >= 0; i--) {     // backwards
    if (words.get(i).isEmpty()) {
        words.remove(i);
    }
}
```

```code
title: Squash repeats in a row
hint: Compare `words.get(i)` with the element just before it, `words.get(i - 1)`. So the lowest `i` you need is `1`.
hint: A forward loop skips the element after each removal. Loop backwards, from `words.size() - 1` down to `1`.
hint: When the two are equal, remove the later one, at `i`. The elements before `i` do not move, so on the next turn `i - 1` is still the right neighbour.
Write `static void squash(List<String> words)` that removes every element equal to the one just before it, so each run of equal neighbours shrinks to one. Use an index loop, changing the list itself.

For example, `["a", "a", "b", "b", "b", "a"]` becomes `["a", "b", "a"]`. The last `"a"` stays, because its neighbour is a `"b"`.

~~~starter
import java.util.*;

static void squash(List<String> words) {
}
~~~
~~~check
import java.util.*;
Check.check("squash([a, a, b, b, b, a])", List.of("a", "b", "a"), () -> { List<String> l = new ArrayList<>(List.of("a", "a", "b", "b", "b", "a")); squash(l); return l; });
Check.check("squash([x, x, x])", List.of("x"), () -> { List<String> l = new ArrayList<>(List.of("x", "x", "x")); squash(l); return l; });
Check.check("squash([a, b, c])", List.of("a", "b", "c"), () -> { List<String> l = new ArrayList<>(List.of("a", "b", "c")); squash(l); return l; });
Check.check("squash([])", List.of(), () -> { List<String> l = new ArrayList<>(); squash(l); return l; });
~~~
~~~solution
import java.util.*;

static void squash(List<String> words) {
    for (int i = words.size() - 1; i >= 1; i--) {
        if (words.get(i).equals(words.get(i - 1))) {
            words.remove(i);
        }
    }
}
~~~
```

```quiz
`nums` is a `List<Integer>` holding `[-1, -2, 5, -3]`. Which loops remove all the negatives? Select all.

- [ ] `for (int i = 0; i < nums.size(); i++) { if (nums.get(i) < 0) nums.remove(i); }` :: After removing `-1` at index 0, the `-2` slides into index 0 and the loop moves on to index 1, so `-2` is skipped and stays.
- [x] `for (int i = nums.size() - 1; i >= 0; i--) { if (nums.get(i) < 0) nums.remove(i); }`
- [x] `for (int i = 0; i < nums.size(); i++) { if (nums.get(i) < 0) { nums.remove(i); i--; } }`
- [ ] `for (int n : nums) { if (n < 0) nums.remove(Integer.valueOf(n)); }` :: A for-each loop must not change the list it is looping over. After removing `-1` it asks for the next element and throws `ConcurrentModificationException`.

> The plain forward loop skips the element that slides into the removed place. Going backwards avoids it, and so does `i--` after a removal, which looks at the same index again. The for-each loop throws here: it removes `-1` first, then asks for the next element and notices the change.
```

## Step 5: Or build a new list

Often the simplest way is not to remove at all. Make a new list, and add to it only the elements you want to keep. The loop never changes the list it is reading, so nothing can go wrong, and the original is left as it was.

```java
List<Integer> kept = new ArrayList<>();
for (int x : nums) {
    if (x >= 0) {
        kept.add(x);
    }
}
```

This also works when the input is a fixed list from `List.of(...)`, which cannot be removed from at all. (Module 3 adds a one-line method, `removeIf`, for the cases where you do want to change the list itself.)

```code
title: Drop every k-th item
hint: You need each element's position, so use an index loop over `items`, not for-each.
hint: Index `i` holds the `(i + 1)`-th element. It is a k-th one when `(i + 1) % k == 0`.
hint: Add `items.get(i)` to the new list only when it is not a k-th one. Never call `remove` on `items`.
Write `static List<String> dropEveryKth(List<String> items, int k)` that returns a new list without the k-th, 2k-th, 3k-th... elements (counting from 1), keeping the rest in order. Do not change `items`; it may be a fixed list. Assume `k >= 1`.

For example, `dropEveryKth(List.of("a", "b", "c", "d", "e", "f", "g"), 3)` is `[a, b, d, e, g]`: the 3rd (`c`) and 6th (`f`) are dropped.

~~~starter
import java.util.*;

static List<String> dropEveryKth(List<String> items, int k) {
    return items;
}
~~~
~~~check
import java.util.*;
Check.check("dropEveryKth([a, b, c, d, e, f, g], 3)", List.of("a", "b", "d", "e", "g"), () -> dropEveryKth(List.of("a", "b", "c", "d", "e", "f", "g"), 3));
Check.check("dropEveryKth([a, b, c], 1)", List.of(), () -> dropEveryKth(List.of("a", "b", "c"), 1));
Check.check("dropEveryKth([a, b], 5)", List.of("a", "b"), () -> dropEveryKth(List.of("a", "b"), 5));
Check.check("dropEveryKth([a, b, c, d], 2)", List.of("a", "c"), () -> dropEveryKth(List.of("a", "b", "c", "d"), 2));
Check.check("input unchanged after dropEveryKth", List.of("a", "bb", "ccc"), () -> { List<String> in = new ArrayList<>(List.of("a", "bb", "ccc")); dropEveryKth(in, 2); return in; });
~~~
~~~solution
import java.util.*;

static List<String> dropEveryKth(List<String> items, int k) {
    List<String> out = new ArrayList<>();
    for (int i = 0; i < items.size(); i++) {
        if ((i + 1) % k != 0) {
            out.add(items.get(i));
        }
    }
    return out;
}
~~~
```

```quiz
You must filter a list that came from `List.of(...)` and you must not crash. Which approach works?

- [ ] Loop with an `Iterator` and call `it.remove()` on the ones you do not want. :: `remove` is a change, and a fixed list refuses every change with `UnsupportedOperationException`.
- [ ] Loop backwards and call `list.remove(i)`. :: Same problem: removing from a fixed list throws `UnsupportedOperationException`.
- [x] Build a new `ArrayList` of the elements you want to keep.

> A list from `List.of(...)` cannot be changed at all, so every way of removing from it fails. Reading it is fine, so build a new list from the elements you want.
```

## Step 6: Put it together: remove entries from a map

An iterator also works on a map, through one of its views. Here `keySet().iterator()` hands out the keys, and `it.remove()` removes that key, and its value, from the map:

```java
Iterator<String> it = ages.keySet().iterator();
while (it.hasNext()) {
    String name = it.next();
    if (name.length() > 4) {
        it.remove();            // removes this key and its value from ages
    }
}
```

To decide by the **value**, loop over `entrySet()` instead. Its iterator hands out `Map.Entry<String, Integer>` objects, so its type is `Iterator<Map.Entry<String, Integer>>`. That is long, but it only reads "an iterator that hands out entries". Each entry has `getKey()` and `getValue()`, and `it.remove()` still removes the whole pair.

```code
title: Drop the low scores
hint: The decision uses the values, so the iterator comes from `scores.entrySet()`, and its type is `Iterator<Map.Entry<String, Integer>>`.
hint: The loop has the same shape as the `keySet` example, but `it.next()` now gives a `Map.Entry<String, Integer>`. Compare its `getValue()` with `min`.
hint: Remove only when the value is below `min`, with the iterator's own `remove`. A value equal to `min` stays.
Write `static void removeBelow(Map<String, Integer> scores, int min)` that removes every entry whose value is less than `min`, changing the map itself. Use an iterator over `entrySet()`.

For example, `{ann=50, bob=20, cy=35}` with `min = 35` becomes `{ann=50, cy=35}`.

~~~starter
import java.util.*;

static void removeBelow(Map<String, Integer> scores, int min) {
}
~~~
~~~check
import java.util.*;
Check.check("removeBelow({ann=50, bob=20, cy=35}, 35)", Map.of("ann", 50, "cy", 35), () -> { Map<String, Integer> m = new HashMap<>(Map.of("ann", 50, "bob", 20, "cy", 35)); removeBelow(m, 35); return m; });
Check.check("removeBelow({a=1, b=2}, 0)", Map.of("a", 1, "b", 2), () -> { Map<String, Integer> m = new HashMap<>(Map.of("a", 1, "b", 2)); removeBelow(m, 0); return m; });
Check.check("removeBelow({a=1, b=2}, 10)", Map.of(), () -> { Map<String, Integer> m = new HashMap<>(Map.of("a", 1, "b", 2)); removeBelow(m, 10); return m; });
Check.check("removeBelow({}, 5)", Map.of(), () -> { Map<String, Integer> m = new HashMap<>(); removeBelow(m, 5); return m; });
Check.check("removeBelow({p=3, q=9, r=1, s=8}, 5)", Map.of("q", 9, "s", 8), () -> { Map<String, Integer> m = new HashMap<>(Map.of("p", 3, "q", 9, "r", 1, "s", 8)); removeBelow(m, 5); return m; });
~~~
~~~solution
import java.util.*;

static void removeBelow(Map<String, Integer> scores, int min) {
    Iterator<Map.Entry<String, Integer>> it = scores.entrySet().iterator();
    while (it.hasNext()) {
        Map.Entry<String, Integer> e = it.next();
        if (e.getValue() < min) {
            it.remove();
        }
    }
}
~~~
```

## Recap

- for-each works on arrays, lists, sets, and a map's `keySet()`, `values()` and `entrySet()`.
- Never add to or remove from a collection while a for-each loop runs over it: it throws `ConcurrentModificationException` (and sometimes it silently does not, which is worse).
- An `Iterator` has `hasNext()`, `next()` and `remove()`. `it.remove()` removes what `next()` just gave, and is safe.
- A forward index loop that removes skips the element that slides into the gap. Loop backwards, or do `i--` after a removal.
- Often the simplest fix is a new list holding only what you keep. It also works on fixed lists.
