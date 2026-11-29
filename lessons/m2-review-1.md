# Review: mutability, ADTs, RIs and AFs

By the end of this lesson you can count the tests a method needs, spot and fix a rep exposure, choose a representation for a reason, and write a rep invariant check and an abstraction-function `toString` for a new class.

The steps are mixed on purpose. In real work nobody tells you which idea a problem needs. If something feels rusty, the hints and the explanations after each question repeat the key point. Every question here is new, except where it says it comes from the course.

## Step 1: A spaced look back at Module 1

Module 1 was about specs and tests. One idea from it that is easy to forget: a test is a choice of inputs, and **coverage** counts what those inputs reach.

- **Statement coverage**: every statement runs in at least one test.
- **Branch coverage**: every `if` goes both ways (true and false) in at least one test.
- **Path coverage**: every *feasible* path runs. A path is one route through the method, fixing which way each `if` goes. A path is **feasible** if some valid input can take it.

This method has two `ifs`. Look at which ways they can go together.

```java
/**
 * @param weight package weight in kg, weight >= 1
 * @return the shipping cost in dollars
 */
int shippingCost(int weight) {
    int cost = 5;
    if (weight > 10) {    // call this if A
        cost = cost + 10;
    }
    if (weight < 5) {     // call this if B
        cost = cost - 2;
    }
    return cost;
}
```

```quiz
From PR2.1 (on PrairieLearn you type three numbers; here you pick the row). "Part 1. What is the minimum number of tests needed to achieve each kind of coverage?"

Each option lists statement coverage, branch coverage, path coverage, in that order.

- [ ] statement 1, branch 2, path 3 :: One test cannot run both `if` bodies. `weight > 10` and `weight < 5` can never be true together, so statement coverage needs at least two tests.
- [x] statement 2, branch 2, path 3
- [ ] statement 2, branch 2, path 4 :: The path where both `ifs` are true is not feasible: no weight is both above 10 and below 5. Only three paths can be taken.
- [ ] statement 2, branch 4, path 4 :: Branch coverage counts outcomes, not tests. A test with `weight = 11` makes A true and B false. A test with `weight = 1` makes A false and B true. Two tests give all four outcomes.

> Two tests cover everything (`weight = 11` and `weight = 1`), but there are three feasible paths: A only, B only, and neither. The "neither" path needs a weight from 5 to 10. Path coverage is the strictest of the three, and infeasible paths never count.
```

Now do the second half of that question as code: choose the tests.

```code
title: Tests for path coverage (From PR2.1, Part 2)
mode: method
hint: Make a table with one row for each feasible path. Write what `weight > 10` and `weight < 5` are on that row.
hint: One weight above 10, one below 5, and one from 5 to 10. Those are the only ways the two `if`s can come out together.
hint: `return new int[]{11, 1, 7};` is one answer.
From PR2.1, Part 2: "Write a set of tests that achieves path coverage using as few tests as possible." On PrairieLearn "a test whose input breaks the precondition counts as an unnecessary test."

Write `static int[] pathTests()` that returns one `weight` for each test. Every weight must follow the precondition (`weight >= 1`).

~~~starter
static int[] pathTests() {
    return new int[]{1};
}
~~~
~~~check
Check.check("number of tests", 3, () -> pathTests().length);
Check.check("every weight is allowed (at least 1)", true, () -> {
    for (int w : pathTests()) {
        if (w < 1) return false;
    }
    return true;
});
Check.check("number of different paths reached", 3, () -> {
    java.util.Set<String> paths = new java.util.HashSet<>();
    for (int w : pathTests()) {
        paths.add((w > 10) + "," + (w < 5));
    }
    return paths.size();
});
~~~
~~~solution
static int[] pathTests() {
    return new int[]{11, 1, 7};
}
~~~
```

## Step 2: Who else holds the arrow?

Recall from the mutability unit: a variable holds an arrow to an object. If two variables hold arrows to the same **mutable** object, a change through one shows up through the other. A **rep exposure** is when a client gets an arrow to something inside the rep, either because the class kept the client's object or because it handed out its own.

```quiz
This class stores one `StringBuilder` (a mutable piece of text).

~~~java
class Tag {
    private final StringBuilder text;
    Tag(StringBuilder text) { this.text = text; }                 // line 1
    String asString() { return text.toString(); }                 // line 2
    StringBuilder builder() { return text; }                      // line 3
    int length() { return text.length(); }                        // line 4
    Tag copy() { return new Tag(new StringBuilder(text)); }       // line 5
}
~~~

Which lines let a client change a `Tag`'s text without calling a `Tag` method? Select all.

- [x] line 1 :: The constructor keeps the client's own builder. If the client later calls `append` on it, the `Tag` changes.
- [ ] line 2 :: `toString()` makes a new `String`, and a `String` can never change. The client gets a snapshot, not an arrow into the rep.
- [x] line 3 :: This hands out the arrow to the builder inside the `Tag`. Any `append` on the result changes the `Tag`.
- [ ] line 4 :: An `int` is a plain value. Nothing inside the rep is shared.
- [ ] line 5 :: `new StringBuilder(text)` copies the characters into a new builder, so the new `Tag` has its own text.

> Look at both doors: what comes in (lines that store an argument) and what goes out (lines that return a field). A `String` or an `int` is safe to share. A mutable object is not.
```

Now fix one.

```code
title: Stock that keeps its own map
mode: class
hint: Two lines are the problem: the constructor keeps the caller's map, and `items()` returns the stored map.
hint: In the constructor, store a copy: `new HashMap<>(initial)`.
hint: In `items()`, return `new HashMap<>(items)` or `Collections.unmodifiableMap(items)`.
This `Stock` leaks its rep in two places. Fix both, so a client holding the map it passed in, or the map it got back, cannot change the stock. Do not change `count`.

~~~starter
import java.util.*;

class Stock {
    // Rep invariant: items is not null
    // Abstraction function: AF(s) = a shop's stock: the number of units for each item name in s.items
    private final Map<String, Integer> items;

    Stock(Map<String, Integer> initial) {
        this.items = initial;
    }

    Map<String, Integer> items() {
        return items;
    }

    int count(String name) {
        return items.getOrDefault(name, 0);
    }
}
~~~
~~~check
Check.check("change the map you passed in", 5, () -> {
    Map<String, Integer> m = new HashMap<>();
    m.put("pen", 5);
    Stock s = new Stock(m);
    m.put("pen", 99);
    return s.count("pen");
});
Check.check("add to the map you passed in", 0, () -> {
    Map<String, Integer> m = new HashMap<>();
    m.put("pen", 5);
    Stock s = new Stock(m);
    m.put("ink", 7);
    return s.count("ink");
});
Check.check("change the map items() gives back", 0, () -> {
    Map<String, Integer> m = new HashMap<>();
    m.put("pen", 5);
    Stock s = new Stock(m);
    try { s.items().put("ink", 7); } catch (UnsupportedOperationException e) { }
    return s.count("ink");
});
Check.check("items() still shows the pens", 5, () -> {
    Map<String, Integer> m = new HashMap<>();
    m.put("pen", 5);
    Stock s = new Stock(m);
    try { s.items().remove("pen"); } catch (UnsupportedOperationException e) { }
    return s.count("pen");
});
~~~
~~~solution
import java.util.*;

class Stock {
    // Rep invariant: items is not null
    // Abstraction function: AF(s) = a shop's stock: the number of units for each item name in s.items
    private final Map<String, Integer> items;

    Stock(Map<String, Integer> initial) {
        this.items = new HashMap<>(initial);
    }

    Map<String, Integer> items() {
        return new HashMap<>(items);
    }

    int count(String name) {
        return items.getOrDefault(name, 0);
    }
}
~~~
```

## Step 3: Choosing a rep, and what an RI is for

Three reps of the same `CharSet` ADT appeared in lectures. Here is the comparison, with *k* meaning how many characters are in the set:

| Rep | `member` | `insert` | memory | RI |
| --- | --- | --- | --- | --- |
| unsorted list | about k steps (look at each element) | about k steps (it must check for a duplicate) | about k | 2 clauses |
| sorted list | about log k steps (binary search) | about k steps (later items shift along) | about k | 3 clauses |
| `BitSet` (one bit for each possible `char`) | one step | one step | 8 KB, always | almost nothing (not null) |

```quiz
From Lecture 9, Class Activity part D (slides 22 and 26). The sorted list is "this rep": "D. When would you prefer this rep to the unsorted list? To the BitSet?" The lecture says: "No one “correct” answer here." So here are claims to judge. Select every good reason.

- [x] Prefer the sorted list to the unsorted list when the program asks `member` many times and changes the set rarely. :: Binary search makes each `member` fast. The elements also come out in order for free.
- [ ] Prefer the sorted list to the unsorted list when the program inserts all the time and almost never asks `member`. :: `insert` costs about k steps in both reps, so the sorted list gains nothing and still has a third clause in its RI to keep true.
- [x] Prefer the `BitSet` to the sorted list when the characters come from a small, dense range and speed matters most. :: Every operation takes one step, and the fixed 8 KB is a fair price.
- [x] Prefer the sorted list to the `BitSet` when most sets are tiny. :: A set of three characters would still take 8 KB as a `BitSet`. A sorted list takes space for three.
- [ ] Prefer the `BitSet` when the elements are arbitrary `String`s. :: A `BitSet` needs each element to be a small whole number to use as an index. It only suits a small, dense domain.

> There is no winner. Each rep trades speed, memory and how much the RI must say. The right pick depends on how the clients will use the set.
```

Now the abstraction function and the RI. A class has a map rep with two parallel lists:

~~~java
// Abstraction function: AF(keys, values) = { keys[i] -> values[i] | 0 <= i < keys.size() }
private final List<String> keys;
private final List<Integer> values;
~~~

```quiz
New question, built on the map rep from Tutorial 6. The rep is `keys = ["a", "a"]` and `values = [1, 2]`. Which statement is true?

- [ ] The AF gives the map `{a -> 2}`, because the later entry wins. :: The AF above says nothing about "later wins". It lists one arrow for each position, so it describes two arrows that start at `"a"`.
- [ ] The AF gives a map with two entries, `a -> 1` and `a -> 2`. :: A map has at most one value for a key. Two arrows from `"a"` is not a map, so there is no such value.
- [x] The AF is not defined for this rep. The RI should rule it out: `keys` has no duplicates, and `keys` and `values` have the same size.
- [ ] The AF is fine, and `get("a")` may return either value. :: An AF must say one abstract value for each legal rep. "Either" would make the ADT's behaviour depend on luck.

> The RI is the answer to "what must be true of the rep so that the AF makes sense?" Without "no duplicate keys", this AF would have to give two values for one key.
```

```quiz
New question (the idea is the textbook's: the RI is not a private precondition). A teammate wants to add this line to the Javadoc of `Stars.add`, a method of a class whose rep is a sorted list `ratings`:

~~~java
// requires: this.ratings is sorted from smallest to largest
~~~

What is wrong with it?

- [ ] Nothing. A precondition is how a method says what it needs. :: A precondition is something the *client* can meet. This one is about a private field that the client cannot see or touch.
- [x] The client cannot see `ratings`, so it cannot be asked to keep it sorted. The class must make the RI true itself, in every operation.
- [ ] It should be a `@throws IllegalStateException`, so the client is told when `ratings` is unsorted. :: The client did nothing wrong, and cannot fix a bad rep. A broken RI is a bug in the class, which is why `checkRep` throws an exception for the implementer to see.
- [ ] It should be moved into the abstraction function. :: The AF says what the rep *means*. What must be true of the rep belongs in the RI, and the RI is the class's own job, not part of the public spec.

> A public precondition gives the client a job. The RI gives the class a job. Each operation may assume the RI is true when it starts, because every earlier operation made it true. It must leave it true when it ends.
```

## Step 4: Write checkRep and an AF-based toString

Here is a new class. `Stars` collects star ratings from 1 to 5.

~~~java
// Rep invariant: ratings has no nulls, every element is from 1 to 5, and ratings is sorted from smallest to largest
// Abstraction function: AF(r) = the collection of star ratings in r.ratings, one rating for each element
private final List<Integer> ratings;
~~~

Because of the AF, `toString` does not print the rep as is. It prints the ratings it stands for: numbers from smallest to largest, separated by commas, such as `1,4,4`, and `""` for no ratings. `checkRep` throws `IllegalStateException` when the RI is false. (The lecture also shows `assert` for this. An `assert` is skipped unless the program runs with assertions switched on, so an exception is the safer choice for something you want to see every time.)

This `Stars` already calls `checkRep()` after each change. Its `add` has a bug. Do not fix it yet: write `checkRep` and `toString`, and `checkRep` will be what catches the bug.

```code
title: checkRep and toString for Stars
mode: class
hint: Loop over the positions of `ratings`. At each position, read the element first.
hint: Throw `new IllegalStateException("bad rating")` if it is `null`, below 1 or above 5. If `i > 0`, also throw if it is less than `ratings.get(i - 1)`.
hint: For `toString`, use a `StringBuilder`. Put a `","` before every element except the first, then `append` the element. Return `sb.toString()`.
Fill in `checkRep()` from the RI, and `toString()` from the AF.

~~~starter
import java.util.*;

class Stars {
    // Rep invariant: ratings has no nulls, every element is from 1 to 5, and ratings is sorted from smallest to largest
    // Abstraction function: AF(r) = the collection of star ratings in r.ratings, one rating for each element
    // Safety from rep exposure: ratings is private and final, and is never passed in or returned
    private final List<Integer> ratings = new ArrayList<>();

    Stars() {
        checkRep();
    }

    // requires: 1 <= stars <= 5
    void add(int stars) {
        ratings.add(stars);
        checkRep();
    }

    int count() {
        return ratings.size();
    }

    private void checkRep() {
    }

    @Override
    public String toString() {
        return "";
    }
}
~~~
~~~check
Check.check("add(1), add(4), add(4): no exception", "no exception", () -> {
    try { Stars s = new Stars(); s.add(1); s.add(4); s.add(4); return "no exception"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("toString after add(1), add(4), add(4)", "1,4,4", () -> {
    Stars s = new Stars();
    s.add(1); s.add(4); s.add(4);
    return s.toString();
});
Check.check("toString of an empty Stars", "", () -> new Stars().toString());
Check.check("add(4) then add(2): out of order", "IllegalStateException", () -> {
    try { Stars s = new Stars(); s.add(4); s.add(2); return "no exception"; }
    catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
import java.util.*;

class Stars {
    // Rep invariant: ratings has no nulls, every element is from 1 to 5, and ratings is sorted from smallest to largest
    // Abstraction function: AF(r) = the collection of star ratings in r.ratings, one rating for each element
    // Safety from rep exposure: ratings is private and final, and is never passed in or returned
    private final List<Integer> ratings = new ArrayList<>();

    Stars() {
        checkRep();
    }

    // requires: 1 <= stars <= 5
    void add(int stars) {
        ratings.add(stars);
        checkRep();
    }

    int count() {
        return ratings.size();
    }

    private void checkRep() {
        for (int i = 0; i < ratings.size(); i++) {
            Integer r = ratings.get(i);
            if (r == null || r < 1 || r > 5) {
                throw new IllegalStateException("bad rating at " + i);
            }
            if (i > 0 && r < ratings.get(i - 1)) {
                throw new IllegalStateException("not sorted at " + i);
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ratings.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(ratings.get(i));
        }
        return sb.toString();
    }
}
~~~
```

Your `checkRep` caught the bug: `add(4)` followed by `add(2)` leaves the list unsorted. (The fix is to insert each rating in its sorted place, the same job as `insert` for the sorted `CharSet` in the RI Course practice.)

Now a second rep for the same ADT. Recall representation independence: clients see only the operations, so a new rep must give exactly the same answers. This rep keeps a count for each number of stars:

~~~java
// Rep invariant: counts.length == 6, counts[0] == 0, and every counts[s] >= 0
// Abstraction function: AF(r) = the collection of star ratings that has r.counts[s] ratings of s stars, for s from 1 to 5
private final int[] counts = new int[6];
~~~

For example, `counts = [0, 1, 0, 0, 2, 0]` stands for one 1-star rating and two 4-star ratings, the same value as the list `[1, 4, 4]`. So its `toString` must still print `1,4,4`.

```code
title: Same Stars, a new rep
mode: class
hint: `count()` is the total of all the counts. Add up `counts[1]` to `counts[5]`.
hint: For `toString`, the AF tells you the order: go through `s` from 1 to 5, and write `s` once for each of its `counts[s]` ratings. That needs a loop inside a loop.
hint: `for (int s = 1; s <= 5; s++) { for (int k = 0; k < counts[s]; k++) { if (sb.length() > 0) sb.append(","); sb.append(s); } }`
`add` is done. Write `count()` and `toString()` from the AF, so this `Stars` gives the same answers as the list version.

~~~starter
class Stars {
    // Rep invariant: counts.length == 6, counts[0] == 0, and every counts[s] >= 0
    // Abstraction function: AF(r) = the collection of star ratings that has r.counts[s] ratings of s stars, for s from 1 to 5
    private final int[] counts = new int[6];

    // requires: 1 <= stars <= 5
    void add(int stars) {
        counts[stars]++;
    }

    int count() {
        return 0;
    }

    @Override
    public String toString() {
        return "";
    }
}
~~~
~~~check
Check.check("add(4), add(1), add(4): toString", "1,4,4", () -> {
    Stars s = new Stars();
    s.add(4); s.add(1); s.add(4);
    return s.toString();
});
Check.check("add(5), add(3), add(5), add(1): toString", "1,3,5,5", () -> {
    Stars s = new Stars();
    s.add(5); s.add(3); s.add(5); s.add(1);
    return s.toString();
});
Check.check("toString of an empty Stars", "", () -> new Stars().toString());
Check.check("count after add(2), add(2), add(1)", 3, () -> {
    Stars s = new Stars();
    s.add(2); s.add(2); s.add(1);
    return s.count();
});
~~~
~~~solution
class Stars {
    // Rep invariant: counts.length == 6, counts[0] == 0, and every counts[s] >= 0
    // Abstraction function: AF(r) = the collection of star ratings that has r.counts[s] ratings of s stars, for s from 1 to 5
    private final int[] counts = new int[6];

    // requires: 1 <= stars <= 5
    void add(int stars) {
        counts[stars]++;
    }

    int count() {
        int total = 0;
        for (int s = 1; s <= 5; s++) {
            total += counts[s];
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int s = 1; s <= 5; s++) {
            for (int k = 0; k < counts[s]; k++) {
                if (sb.length() > 0) sb.append(",");
                sb.append(s);
            }
        }
        return sb.toString();
    }
}
~~~
```

## Recap

- Statement, branch and path coverage ask for more and more tests. Paths that no valid input can take do not count (PR2.1).
- A rep exposure has two doors: a constructor or mutator that keeps a client's mutable object, and an observer that returns the rep. Copy at both.
- Choosing a rep is a trade between speed, memory and how much the RI must say. For three `CharSet` reps there is no winner for every client.
- The RI says what must be true of the rep so the AF makes sense (no duplicate keys in a map rep). It is the class's job, not a precondition for the client.
- `checkRep` turns the RI into code that throws `IllegalStateException`. `toString` follows the AF, so it prints the abstract value and not the rep, and a new rep with a new AF must print the same thing.
