# Review: collections and inheritance

By the end of this lesson you can mix what you learned in Units 3 and 4: pick the right collection for a job, remove from one safely, write a generic method, predict which overload and which override runs, and use classes that share an abstract parent.

Every step names the lesson to reread if you get stuck. As before, short code leaves out the `main` around it.

## Step 1: Choose a collection, then count with a map

*Stuck? Unit 3, lessons "Maps" and "Stacks, queues and choosing a collection".*

Quick recall: pick the collection from the question you ask. A `List` keeps order and repeats. A `Set` keeps each value once. A `Map<K, V>` looks up a value by key. To count, a map holds one number per key: `counts.put(x, counts.getOrDefault(x, 0) + 1)`.

```java
Map<String, Integer> counts = new HashMap<>();
for (String w : words) {
    counts.put(w, counts.getOrDefault(w, 0) + 1);   // 0 the first time we see w
}
```

```quiz
A program reads a long list of words. At the end it must answer "how many times did this word appear?" for any word you type. Which collection should it build?

- [ ] `List<String>`, with every word added in order :: Answering would mean scanning the whole list and counting each time. It works, but it is slow and the list holds no count at all.
- [ ] `Set<String>` :: A set keeps each word once, so it throws the counts away.
- [x] `Map<String, Integer>`, from each word to its count
- [ ] `Queue<String>` :: A queue only serves values in the order they arrived. It cannot look up a word.

> The question is a lookup from a word to a number, which is exactly what a map is. Counting is "get the old count (or `0`), add 1, put it back". A list or set loses information, and a queue cannot look anything up.
```

```code
title: Most common word
hint: Count first: make a `Map<String, Integer>` and fill it with `getOrDefault` as in the example.
hint: Then loop over `counts.keySet()`. Keep the word with the biggest count so far, and update it when a count is bigger.
hint: Start `best` at `words.get(0)`, and compare `counts.get(w) > counts.get(best)`.
Write `static String mostCommon(List<String> words)` that returns the word that appears the most times.

Assume `words` is not empty and exactly one word wins. For example, `["x", "y", "y", "z", "y", "x"]` gives `"y"`.

~~~starter
import java.util.*;

static String mostCommon(List<String> words) {
    return "";
}
~~~
~~~check
import java.util.*;
Check.check("mostCommon([a, b, a])", "a", () -> mostCommon(List.of("a", "b", "a")));
Check.check("mostCommon([x, y, y, z, y, x])", "y", () -> mostCommon(List.of("x", "y", "y", "z", "y", "x")));
Check.check("mostCommon([q])", "q", () -> mostCommon(List.of("q")));
Check.check("mostCommon([b, a, a, c])", "a", () -> mostCommon(List.of("b", "a", "a", "c")));
~~~
~~~solution
import java.util.*;

static String mostCommon(List<String> words) {
    Map<String, Integer> counts = new HashMap<>();
    for (String w : words) {
        counts.put(w, counts.getOrDefault(w, 0) + 1);
    }
    String best = words.get(0);
    for (String w : counts.keySet()) {
        if (counts.get(w) > counts.get(best)) {
            best = w;
        }
    }
    return best;
}
~~~
```

## Step 2: Sets of records

*Stuck? Unit 3, lesson "Sets" (step "Sets of your own objects"); Unit 2, lesson "References, null and equality" (step "Records").*

Quick recall: `set.add(x)` returns `true` if `x` was new and `false` if the set already had it. A set decides "the same" with `equals` (a `HashSet` also uses `hashCode`). A record writes both for you, and its `equals` compares all its fields, so a set of records drops repeats by value. A record's accessors are named after its fields: for `record Point(int x, int y)`, `p.x()` and `p.y()`.

```java
record Point(int x, int y) { }

Set<Point> seen = new HashSet<>();
seen.add(new Point(0, 0));   // true
seen.add(new Point(0, 0));   // false: an equal point is already there
```

```quiz
What does this print? Type the four values with one space between.

~~~java
record Point(int x, int y) { }

Set<Point> seen = new HashSet<>();
boolean a = seen.add(new Point(1, 2));
boolean b = seen.add(new Point(1, 2));
boolean c = seen.add(new Point(2, 1));
System.out.println(a + " " + b + " " + c + " " + seen.size());
~~~

= true false true 2
hint: Are `new Point(1, 2)` and `new Point(1, 2)` equal as far as a record is concerned?
hint: `Point(2, 1)` has the same numbers as `Point(1, 2)` but in the other order. Is it the same point?

> The second `add` is an equal point (same `x` and `y`), so it returns `false` and nothing is added. `Point(2, 1)` has different field values, so it is new. The set ends with two points.
```

```code
title: Cells visited
hint: Keep the current position in a `Point at`, starting at `new Point(0, 0)`, and add it to a set before the loop too.
hint: Loop over the indexes of `moves`. For `'R'` make `new Point(at.x() + 1, at.y())`, and similarly for the other letters. Then add `at` to the set.
hint: Return the size of the set. A cell you walk back onto is already in the set, so it counts once.
A walker starts at `(0, 0)` and follows a string of moves: `'U'` goes up (`y` plus 1), `'D'` down (`y` minus 1), `'L'` left (`x` minus 1) and `'R'` right (`x` plus 1). The record `Point` is given.

Write `static int cellsVisited(String moves)` that returns how many different cells the walker stands on, counting the start. A cell visited twice counts once.

For example, `"RL"` goes to `(1, 0)` and back to `(0, 0)`, so `cellsVisited("RL")` is `2`.

~~~starter
import java.util.*;

record Point(int x, int y) { }

static int cellsVisited(String moves) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("cellsVisited(\"\")", 1, () -> cellsVisited(""));
Check.check("cellsVisited(\"RL\")", 2, () -> cellsVisited("RL"));
Check.check("cellsVisited(\"RULD\")", 4, () -> cellsVisited("RULD"));
Check.check("cellsVisited(\"RRUL\")", 5, () -> cellsVisited("RRUL"));
Check.check("cellsVisited(\"RRRR\")", 5, () -> cellsVisited("RRRR"));
Check.check("cellsVisited(\"UDUD\")", 2, () -> cellsVisited("UDUD"));
~~~
~~~solution
import java.util.*;

record Point(int x, int y) { }

static int cellsVisited(String moves) {
    Point at = new Point(0, 0);
    Set<Point> seen = new HashSet<>();
    seen.add(at);
    for (int i = 0; i < moves.length(); i++) {
        char c = moves.charAt(i);
        if (c == 'U') {
            at = new Point(at.x(), at.y() + 1);
        } else if (c == 'D') {
            at = new Point(at.x(), at.y() - 1);
        } else if (c == 'L') {
            at = new Point(at.x() - 1, at.y());
        } else if (c == 'R') {
            at = new Point(at.x() + 1, at.y());
        }
        seen.add(at);
    }
    return seen.size();
}
~~~
```

## Step 3: Stacks and queues

*Stuck? Unit 3, lesson "Stacks, queues and choosing a collection".*

Quick recall: a stack is last in, first out: `Deque<String> s = new ArrayDeque<>();` with `push`, `pop` and `peek`. `pop` on an empty stack throws, so check `isEmpty()` first. A queue is first in, first out: `Queue<String> q = new ArrayDeque<>();` with `offer`, `poll` (takes the front off) and `peek` (looks at the front and leaves it).

```quiz
What does this print? Type the three pieces with no spaces.

~~~java
Queue<String> q = new ArrayDeque<>();
q.offer("a");
q.offer("b");
q.poll();
q.offer("c");
String x = q.poll();
String y = q.peek();
System.out.println(x + y + q.size());
~~~

= bc1
hint: Write the queue after each line, front first. Start: `[a]`, then `[a, b]`.
hint: `poll` removes the front. `peek` only looks at the front.

> After the first `poll` removes `a` the queue is `[b]`; `offer("c")` makes it `[b, c]`. The second `poll` returns `b` and leaves `[c]`. `peek` returns `c` without removing it, so `size()` is `1`. The text is `b`, `c`, `1`.
```

```code
title: Undo
hint: Make a `Deque<String> stack = new ArrayDeque<>();` and loop over the actions.
hint: For `"undo"`, only call `stack.pop()` when `!stack.isEmpty()`. Any other action is `push`ed.
hint: At the end, make a result list and `pop` into it until the stack is empty. The last action pushed comes out first.
A text editor keeps its actions on a stack. Write `static List<String> afterUndo(List<String> actions)`. Go through `actions` in order. The action `"undo"` removes the most recent action still kept (if there is none, it does nothing). Any other action is kept.

Return the actions that are left, **most recent first**. For example, `["a", "b", "undo", "c"]` gives `["c", "a"]`.

~~~starter
import java.util.*;

static List<String> afterUndo(List<String> actions) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("afterUndo([a, b, c])", List.of("c", "b", "a"), () -> afterUndo(List.of("a", "b", "c")));
Check.check("afterUndo([a, b, undo, c])", List.of("c", "a"), () -> afterUndo(List.of("a", "b", "undo", "c")));
Check.check("afterUndo([undo, a])", List.of("a"), () -> afterUndo(List.of("undo", "a")));
Check.check("afterUndo([a, undo, undo, undo])", List.of(), () -> afterUndo(List.of("a", "undo", "undo", "undo")));
~~~
~~~solution
import java.util.*;

static List<String> afterUndo(List<String> actions) {
    Deque<String> stack = new ArrayDeque<>();
    for (String a : actions) {
        if (a.equals("undo")) {
            if (!stack.isEmpty()) {
                stack.pop();
            }
        } else {
            stack.push(a);
        }
    }
    List<String> result = new ArrayList<>();
    while (!stack.isEmpty()) {
        result.add(stack.pop());
    }
    return result;
}
~~~
```

## Step 4: Removing safely

*Stuck? Unit 3, lesson "Looping over a collection, and removing safely".*

Quick recall: calling `list.remove(...)` inside a for-each loop over that list throws `ConcurrentModificationException`. A forward index loop that removes skips the element that slides into the gap. Two safe ways are an `Iterator` (`it.hasNext()`, `it.next()`, `it.remove()`) or an index loop that runs backwards. A third is to build a new list of what you keep.

```java
Iterator<Integer> it = nums.iterator();
while (it.hasNext()) {
    int x = it.next();
    if (x % 2 == 0) {
        it.remove();     // removes the x that next() just gave
    }
}
```

```code
title: Drop the short words
hint: Do not call `words.remove(...)` inside a for-each loop. That is the crash from the lesson.
hint: Make `Iterator<String> it = words.iterator();`, loop `while (it.hasNext())`, and call `it.remove()` when the word from `it.next()` is too short.
hint: A word is too short when `word.length() < min`.
Write `static void dropShort(List<String> words, int min)` that removes, from `words` itself, every word shorter than `min` characters. Keep the other words in their original order.

For example, `["a", "b", "ccc", "d"]` with `min` `2` becomes `["ccc"]`. The words in a row matter: the check has several short words side by side.

~~~starter
import java.util.*;

static void dropShort(List<String> words, int min) {
}
~~~
~~~check
import java.util.*;
Check.check("dropShort([a, b, ccc, d], 2)", List.of("ccc"), () -> { List<String> l = new ArrayList<>(List.of("a", "b", "ccc", "d")); dropShort(l, 2); return l; });
Check.check("dropShort([aa, b, cc], 2)", List.of("aa", "cc"), () -> { List<String> l = new ArrayList<>(List.of("aa", "b", "cc")); dropShort(l, 2); return l; });
Check.check("dropShort([x], 1)", List.of("x"), () -> { List<String> l = new ArrayList<>(List.of("x")); dropShort(l, 1); return l; });
Check.check("dropShort([], 3)", List.of(), () -> { List<String> l = new ArrayList<>(); dropShort(l, 3); return l; });
~~~
~~~solution
import java.util.*;

static void dropShort(List<String> words, int min) {
    Iterator<String> it = words.iterator();
    while (it.hasNext()) {
        String w = it.next();
        if (w.length() < min) {
            it.remove();
        }
    }
}
~~~
```

## Step 5: Generics

*Stuck? Unit 3, lesson "Generics", and lesson "Lists" (step "Comparing `Integer`s") for why `==` fails on two `Integer`s.*

Quick recall: type arguments go in angle brackets and nest: read them from the outside in. `Map<String, List<Integer>>` is a map from a `String` to a list of `Integer`s. A generic method puts `<T>` before its return type, such as `static <T> T firstOr(List<T> list, T fallback)`, so one method works for lists of any element type. Type arguments are always objects (`Integer`, never `int`). Compare two objects with `equals`: `==` only asks "same object?", and two `Integer`s holding `1000` are usually two separate objects.

```quiz
A library wants to store, for each author's name, the list of titles that author wrote. Which declaration fits?

- [ ] `Map<String, String>` :: That holds one title per author. An author with two books would lose one.
- [x] `Map<String, List<String>>`
- [ ] `List<Map<String, String>>` :: That is a list of maps, with no way to look an author up by name.
- [ ] `Map<List<String>, String>` :: This has the types the wrong way round: the key would be a list of titles, and the value a single name.

> Read it from the outside in: a map whose keys are `String`s (the authors) and whose values are `List<String>`s (their titles). The other choices cannot hold many titles per author, or cannot look an author up by name.
```

```code
title: All the same
hint: The method is generic, so `T` could be `String` or `Integer`. Compare with `equals`, never `==`.
hint: Compare each element to the first one, `items.get(0)`. Return `false` as soon as one differs, and `true` after the loop.
hint: The empty list has no first element. Return `true` for it before you use `get(0)`.
Write `static <T> boolean allSame(List<T> items)` that returns `true` when every element equals the others. The empty list and a one-element list count as `true`.

For example, `["a", "a"]` is `true` and `["a", "b"]` is `false`. It must work for a list of any type.

~~~starter
import java.util.*;

static <T> boolean allSame(List<T> items) {
    return false;
}
~~~
~~~check
import java.util.*;
Check.check("allSame([a, a, a])", true, () -> allSame(List.of("a", "a", "a")));
Check.check("allSame([a, b])", false, () -> allSame(List.of("a", "b")));
Check.check("allSame([1000, 1000])", true, () -> allSame(List.of(1000, 1000)));
Check.check("allSame([1000, 1001])", false, () -> allSame(List.of(1000, 1001)));
Check.check("allSame([])", true, () -> allSame(List.of()));
Check.check("allSame([x])", true, () -> allSame(List.of("x")));
~~~
~~~solution
import java.util.*;

static <T> boolean allSame(List<T> items) {
    if (items.isEmpty()) {
        return true;
    }
    T first = items.get(0);
    for (T x : items) {
        if (!first.equals(x)) {
            return false;
        }
    }
    return true;
}
~~~
```

## Step 6: Overloading, overriding and casts

*Stuck? Unit 4, lessons "Polymorphism: compile-time and run-time types" and "Casting, instanceof, and one-off classes".*

Quick recall. In `Animal pet = new Cat();` the **compile-time type** of `pet` is `Animal` (the type in its declaration), and the **runtime type** of the object is `Cat` (the class after `new`). Two rules follow:

- An **overload** (same name, different parameter types) is picked when the program compiles, from the **compile-time types** of the arguments.
- An **override** (a subclass's version of the same method) is picked when the program runs, from the object's **runtime type**. This is dynamic dispatch.

```java
class Animal { String name() { return "animal"; } }
class Cat extends Animal { @Override String name() { return "cat"; } }

static String kind(Animal a) { return "some animal"; }
static String kind(Cat c)    { return "a cat"; }

Animal pet = new Cat();
kind(pet)      // "some animal": pet's compile-time type is Animal, so kind(Animal) is chosen
pet.name()     // "cat": the object is a Cat, so Cat's override runs
```

A downcast compiles when an object of the variable's compile-time type **could** be that class. Whether it really is gets checked when the line runs, and if not, it throws `ClassCastException`:

```java
Object o = "hi";
Integer n = (Integer) o;   // compiles: an Object might be an Integer.
                           // When it runs: ClassCastException, because this one is a String.
```

```quiz
What does this print? Type the two results as Java prints them, with a space between.

~~~java
class Animal { String name() { return "animal"; } }
class Dog extends Animal { @Override String name() { return "dog"; } }

static String show(Animal a) { return "A:" + a.name(); }
static String show(Dog d)    { return "D:" + d.name(); }

Animal a = new Dog();
System.out.println(show(a) + " " + show(new Dog()));
~~~

= A:dog D:dog
hint: For each call, first decide which `show` the compiler picks. It looks only at the compile-time type of the argument.
hint: Inside the chosen `show`, `name()` is overridden, so ask what the object's runtime type is.

> `show(a)`: the compile-time type of `a` is `Animal`, so the compiler picks `show(Animal)`, giving the `"A:"` part. Inside it, `a.name()` runs the override in `Dog`, because the object's runtime type is `Dog`: `"dog"`. `show(new Dog())` has an argument of compile-time type `Dog`, so `show(Dog)` is picked. The overload is chosen from compile-time types; the override from the runtime type.
```

```quiz
These classes exist: `class Animal { }`, `class Dog extends Animal { }` and `class Cat extends Animal { }`. Every line compiles. Which of these throw a `ClassCastException` when run? Pick all of them.

- [ ] `Animal a = new Dog(); Dog d = (Dog) a;` :: The object really is a `Dog`, so the cast is fine.
- [x] `Animal a = new Cat(); Dog d = (Dog) a;`
- [x] `Animal a = new Animal(); Dog d = (Dog) a;`
- [ ] `Dog d = new Dog(); Animal a = d;` :: Going up to the parent type needs no cast and always works.

> A downcast only works when the object really is that class (or a subclass of it). A `Cat` is not a `Dog`, and a plain `Animal` is not a `Dog` either, so both throw. The first line holds a real `Dog`, and the last line is an upcast, which is always safe.
```

## Step 7: Put it together: a library

*Stuck? Unit 3, lesson "Maps" (step "A map of lists"), and Unit 4, lessons "Interfaces and abstract classes" and "Polymorphism: compile-time and run-time types".*

A library keeps its items on shelves. Each shelf name maps to the list of items on it: a `Map<String, List<Item>>`. An `Item` is an abstract class with an abstract method `kind()`, and `Book` and `Dvd` override it. To count items by kind you do not need `instanceof`: just call `item.kind()` and the object's own class answers.

Remember the map-of-lists pattern: if the key is missing, `put` a new list first; then `add`.

```code
mode: class
title: The library
hint: Keep one field: `private final Map<String, List<Item>> shelves = new HashMap<>();`.
hint: `add` is the map-of-lists pattern: the first time a shelf name comes up, `put` a new empty list for it. After that, `get` the shelf's list and add the item to it.
hint: In `titles`, start with an empty `List<String>` and add each item's `getTitle()`. Only loop if the shelf exists, since `shelves.get(shelf)` is `null` for an unknown shelf.
hint: In `countByKind`, loop over `shelves.values()`, then over each list's items, and count with `counts.put(k, counts.getOrDefault(k, 0) + 1)` where `k` is `item.kind()`.
The classes `Item`, `Book` and `Dvd` are written for you. Fill in the class `Library`:

- `void add(String shelf, Item item)` puts the item on that shelf (making the shelf if it is new).
- `List<String> titles(String shelf)` returns the titles on that shelf (each item's `getTitle()`), in the order they were added. An unknown shelf gives an empty list.
- `Map<String, Integer> countByKind()` counts the items on **all** shelves by their `kind()`, such as `{book=2, dvd=1}`. Use `kind()`, not `instanceof`, so that a new kind of item is counted too: the check makes a third subclass, `Cd`, whose `kind()` is `"cd"`, and your code has never heard of it. A library with nothing in it gives an empty map.

~~~starter
import java.util.*;

abstract class Item {
    private final String title;

    Item(String title) {
        this.title = title;
    }

    String getTitle() {
        return title;
    }

    abstract String kind();
}

class Book extends Item {
    Book(String title) {
        super(title);
    }

    @Override
    String kind() {
        return "book";
    }
}

class Dvd extends Item {
    Dvd(String title) {
        super(title);
    }

    @Override
    String kind() {
        return "dvd";
    }
}

class Library {
    void add(String shelf, Item item) {
    }

    List<String> titles(String shelf) {
        return null;
    }

    Map<String, Integer> countByKind() {
        return null;
    }
}
~~~
~~~check
import java.util.*;
Library make = new Library();
make.add("fiction", new Book("Dune"));
make.add("fiction", new Dvd("Alien"));
make.add("music", new Dvd("Thriller"));
make.add("fiction", new Book("Emma"));
Check.check("titles(\"fiction\")", List.of("Dune", "Alien", "Emma"), () -> make.titles("fiction"));
Check.check("titles(\"music\")", List.of("Thriller"), () -> make.titles("music"));
Check.check("titles of a shelf that does not exist", List.of(), () -> make.titles("poetry"));
Check.check("countByKind() over two shelves", Map.of("book", 2, "dvd", 2), () -> make.countByKind());
Check.check("countByKind() of an empty library", Map.of(), () -> new Library().countByKind());
Check.check("countByKind() counts a kind it has never heard of", Map.of("book", 1, "cd", 2), () -> {
    class Cd extends Item {
        Cd(String t) { super(t); }
        String kind() { return "cd"; }
    }
    Library lib = new Library();
    lib.add("a", new Book("B"));
    lib.add("a", new Cd("C1"));
    lib.add("b", new Cd("C2"));
    return lib.countByKind();
});
~~~
~~~solution
import java.util.*;

abstract class Item {
    private final String title;

    Item(String title) {
        this.title = title;
    }

    String getTitle() {
        return title;
    }

    abstract String kind();
}

class Book extends Item {
    Book(String title) {
        super(title);
    }

    @Override
    String kind() {
        return "book";
    }
}

class Dvd extends Item {
    Dvd(String title) {
        super(title);
    }

    @Override
    String kind() {
        return "dvd";
    }
}

class Library {
    private final Map<String, List<Item>> shelves = new HashMap<>();

    void add(String shelf, Item item) {
        if (!shelves.containsKey(shelf)) {
            shelves.put(shelf, new ArrayList<>());
        }
        shelves.get(shelf).add(item);
    }

    List<String> titles(String shelf) {
        List<String> result = new ArrayList<>();
        if (shelves.containsKey(shelf)) {
            for (Item item : shelves.get(shelf)) {
                result.add(item.getTitle());
            }
        }
        return result;
    }

    Map<String, Integer> countByKind() {
        Map<String, Integer> counts = new HashMap<>();
        for (List<Item> shelf : shelves.values()) {
            for (Item item : shelf) {
                String k = item.kind();
                counts.put(k, counts.getOrDefault(k, 0) + 1);
            }
        }
        return counts;
    }
}
~~~
```

## Recap

- Choose the collection from the question: a `List` for order and repeats, a `Set` for each value once, a `Map` for lookup by key, a stack for last in first out, a queue for first in first out.
- A set of records drops repeats by value, because a record's `equals` compares every field. `add` returns `false` for a repeat.
- To remove while looping, use an `Iterator`'s `remove`, loop backwards, or build a new list. Never call `list.remove` inside a for-each over the same list.
- Compare generic values with `equals`, and write `<T>` before the return type of a generic method.
- The compiler picks an overload from the compile-time types of the arguments; the object's runtime type picks an override. A downcast throws `ClassCastException` when the object is not that class. Calling an overridden method such as `kind()` lets each object answer for itself, with no `instanceof`.
