# Keeping the RI true

By the end of this lesson you can argue that a class's rep invariant is always true: check that each creator makes it true and each mutator and producer keeps it true. You will also see why rep exposure breaks that argument.

## Step 1: An argument instead of every test

`checkRep` only checks the reps your tests happen to build. A client could call the operations in billions of different orders, and you can't test them all. You can **argue** instead, one operation at a time:

1. **Every creator makes the RI true.** A new object starts out legal.
2. **Every mutator and producer keeps the RI true.** Assume the RI is true when the method starts, and that the caller met its precondition. Show the RI is true when the method ends. (For a producer, the RI must hold for the new object it returns.)
3. **Observers need nothing.** They don't change the rep, so they can't break the RI.

If all three hold, every object any client can ever reach is legal. It started legal, and no step can make it illegal. Inside a method the RI may be false for a moment. Only the start and the end count.

Here is the argument for Lecture 9's fixed `CharSet` (RI: `elts` has no nulls and no duplicates):

| Operation | Why the RI holds at the end |
| --- | --- |
| `CharSet()` | `elts` is a new empty list: no nulls, no duplicates. |
| `insert(c)` | It adds `c` only if `c` is not null and not already in `elts`, so it adds no null and no copy. |
| `delete(c)` | Removing an element can't create a null or a duplicate. |
| `member(c)`, `size()` | Observers. They change nothing. |

```quiz
You want to show that `CharSet`'s RI is always true. Which steps belong in the argument? Select all.

- [x] The constructor makes a rep where the RI is true.
- [x] If the RI is true when `insert` starts, it is true when `insert` ends.
- [ ] `member(c)` returns `true` exactly when `c` is in the set. :: That is `member` meeting its spec, a different job (lesson 4 of this unit). This argument only asks whether the rep stays legal, and `member` only reads `elts`, so there is nothing to show for it.
- [ ] A test runs 1000 random calls and `checkRep` never fails. :: Tests are useful evidence, but they only try some orders of calls. The argument covers every order at once.
- [ ] The RI is true on every line inside `insert`. :: Only the start and the end of a method count. In the middle of a method, the RI may be false for a moment.

> The argument has one case per creator, mutator and producer. Observers like `member` need no case. Each case only looks at one method: the RI was true at the start, so it must be true at the end. Put the cases together and every object stays legal forever, however the calls are ordered.
```

Now write a new mutator and make its case of the argument true.

```code
title: A mutator that keeps the RI
mode: class
hint: For each character of `chars`, add it only if it is not in `elts` yet.
hint: Check each character on its own, inside the loop. `"banana"` has three `'a'`s, and only the first may be added.
hint: `for (char ch : chars.toCharArray()) { if (!elts.contains(ch)) elts.add(ch); }`
Write `void addAll(String chars)`: it adds every character of `chars` to the set. It already calls `checkRep()` at the end, so if your loop adds a copy, the check shows an `IllegalStateException`.

~~~starter
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();

    void addAll(String chars) {
        checkRep();
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return elts.size();
    }

    private void checkRep() {
        for (int i = 0; i < elts.size(); i++) {
            Character c = elts.get(i);
            if (c == null) throw new IllegalStateException("null in elts");
            if (elts.indexOf(c) != i) throw new IllegalStateException("duplicate " + c);
        }
    }
}
~~~
~~~check
CharSet s = new CharSet();
Check.check("size() after addAll(\"banana\")", 3, () -> { s.addAll("banana"); return s.size(); });
Check.check("member('n')", true, () -> s.member('n'));
Check.check("size() after addAll(\"nab\") too", 3, () -> { s.addAll("nab"); return s.size(); });
Check.check("size() after addAll(\"kiwi\") too", 6, () -> { s.addAll("kiwi"); return s.size(); });
~~~
~~~solution
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();

    void addAll(String chars) {
        for (char ch : chars.toCharArray()) {
            if (!elts.contains(ch)) elts.add(ch);
        }
        checkRep();
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return elts.size();
    }

    private void checkRep() {
        for (int i = 0; i < elts.size(); i++) {
            Character c = elts.get(i);
            if (c == null) throw new IllegalStateException("null in elts");
            if (elts.indexOf(c) != i) throw new IllegalStateException("duplicate " + c);
        }
    }
}
~~~
```

## Step 2: The rep decides how much work the argument is

The same ADT with a different rep has a different RI, and so a different argument. Lecture 9 shows a rep where the argument is almost free. A `BitSet` is a row of on/off bits, and bit `i` is on when the character with number `i` is in the set:

```java
// Rep invariant: bits is not null
private final BitSet bits = new BitSet();
```

That is the whole RI. Any pattern of bits is a legal set, so no `insert` or `delete` can make a bad one. And since `bits` is `final` and starts as a new `BitSet`, nothing can ever make it null. There is nothing left to argue.

| Rep | RI | What each mutator must be careful about |
| --- | --- | --- |
| `List<Character>` | no nulls, no duplicates | never add a null or a copy |
| `String s` | not null, no character twice | never add a character that is already in `s` |
| `BitSet bits` | not null | nothing |

A small RI means less to get wrong. A bigger RI sometimes buys speed: the practice page has a list that is kept sorted so `member` can search it fast, at the cost of a third rule.

```quiz
The `LetterSet` from the last unit stores `private final boolean[] on = new boolean[26];`, with RI: `on` is not null and has length 26. Its methods only set slots: `on[c - 'a'] = true` and `on[c - 'a'] = false`. Which methods need care to keep the RI true?

- [ ] `insert`, because it changes a slot :: Setting a slot changes what is in the set, not whether `on` is null or how long it is. Every true/false pattern is legal.
- [ ] `delete`, because it changes a slot :: Same as `insert`: a slot set to `false` is still a slot in a 26-slot array.
- [ ] `size`, because it loops over the array :: An observer never changes the rep.
- [x] None of them: `on` is `final`, and an array's length never changes.

> The RI only talks about `on` being there and being 26 slots long. `final` means `on` can never point at another array (or `null`), and no array can change its length. So no method can break this RI, and the argument is done before it starts.
```

```code
title: Keep the String rep legal
mode: class
hint: `s.indexOf(c)` is `-1` when `c` is not in `s`. Only then may `insert` add `c` to the end.
hint: For `delete`, find where `c` is. If it is there (position `i >= 0`), build a new string from the part before `i` and the part after it.
hint: `s = s.substring(0, i) + s.substring(i + 1);`
This `CharSet` stores its members in a `String`. `insert` can break the RI, and `delete` does nothing yet. Fix `insert` and write `delete`, so each keeps the RI true. `checkRep()` runs at the end of both.

~~~starter
class CharSet {
    // Rep invariant: s is not null, and no character appears twice in s
    private String s = "";

    void insert(char c) {
        s = s + c;
        checkRep();
    }

    void delete(char c) {
        checkRep();
    }

    boolean member(char c) {
        return s.indexOf(c) >= 0;
    }

    int size() {
        return s.length();
    }

    private void checkRep() {
        if (s == null) throw new IllegalStateException("s is null");
        for (int i = 0; i < s.length(); i++) {
            if (s.indexOf(s.charAt(i)) != i) throw new IllegalStateException("repeated " + s.charAt(i));
        }
    }
}
~~~
~~~check
CharSet t = new CharSet();
Check.check("size() after insert a, b, a", 2, () -> { t.insert('a'); t.insert('b'); t.insert('a'); return t.size(); });
Check.check("member('a') after delete('a')", false, () -> { t.delete('a'); return t.member('a'); });
Check.check("member('b') after delete('a')", true, () -> t.member('b'));
Check.check("size() after delete('z'), which is not there", 1, () -> { t.delete('z'); return t.size(); });
Check.check("size() after insert c, d, then delete('c')", 2, () -> { t.insert('c'); t.insert('d'); t.delete('c'); return t.size(); });
~~~
~~~solution
class CharSet {
    // Rep invariant: s is not null, and no character appears twice in s
    private String s = "";

    void insert(char c) {
        if (s.indexOf(c) < 0) s = s + c;
        checkRep();
    }

    void delete(char c) {
        int i = s.indexOf(c);
        if (i >= 0) s = s.substring(0, i) + s.substring(i + 1);
        checkRep();
    }

    boolean member(char c) {
        return s.indexOf(c) >= 0;
    }

    int size() {
        return s.length();
    }

    private void checkRep() {
        if (s == null) throw new IllegalStateException("s is null");
        for (int i = 0; i < s.length(); i++) {
            if (s.indexOf(s.charAt(i)) != i) throw new IllegalStateException("repeated " + s.charAt(i));
        }
    }
}
~~~
```

## Step 3: Rep exposure breaks the argument

The argument in Step 1 hides one more assumption: **between calls, only the class's own methods touch the rep.** That is what lets each method assume the RI at its start. Rep exposure (from the last unit) breaks that assumption.

Here is a `Roster` of students and their marks, stored in two lists that must line up:

```java
class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    void add(String name, int mark) { names.add(name); marks.add(mark); checkRep(); }
    int markOf(String name) { return marks.get(names.indexOf(name)); }
    List<String> names() { return names; }      // hands out the rep
}
```

`add` keeps the RI. `markOf` is an observer. The argument looks finished. But `names()` gives the client an arrow to the real list, and the client can change it between two calls. Then the next method starts with the RI false, and its "assume the RI at the start" is a lie.

`checkRep` can't stop this. The damage happens inside `ArrayList.add`, which is not a `Roster` method, so no `checkRep` runs. The next `Roster` mutator's `checkRep` fails, far from the line that really caused it.

You are the client now. Break the RI.

```code
title: Break the RI from outside
mode: class
hint: You may only use `Roster`'s methods. Which one gives you something you can change?
hint: `r.names()` returns the roster's own list. Anything you do to that list happens to the roster.
hint: `r.names().add("Zoe");` makes `names` one longer than `marks`.
Write `Client.attack(Roster r)` so that the roster's RI is false afterwards. Use only `r.names()`. Don't change the `Roster` class.

~~~starter
import java.util.*;

class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    /** requires: name is not in the roster, and 0 <= mark <= 100 */
    void add(String name, int mark) {
        names.add(name);
        marks.add(mark);
        checkRep();
    }

    /** requires: name is in the roster */
    int markOf(String name) {
        return marks.get(names.indexOf(name));
    }

    /** returns the names in the roster */
    List<String> names() {
        return names;
    }

    private void checkRep() {
        if (names.size() != marks.size()) throw new IllegalStateException("names and marks differ in size");
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) throw new IllegalStateException("duplicate name " + names.get(i));
            int m = marks.get(i);
            if (m < 0 || m > 100) throw new IllegalStateException("mark out of range: " + m);
        }
    }
}

class Client {
    static void attack(Roster r) {
    }
}
~~~
~~~check
Roster r = new Roster();
r.add("Amy", 80);
Check.check("Client.attack(r) runs", "no exception", () -> {
    try { Client.attack(r); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("the roster's next add(\"Ben\", 70) runs checkRep and finds", "IllegalStateException", () -> {
    try { r.add("Ben", 70); return "no exception (the RI was still true)"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
import java.util.*;

class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    /** requires: name is not in the roster, and 0 <= mark <= 100 */
    void add(String name, int mark) {
        names.add(name);
        marks.add(mark);
        checkRep();
    }

    /** requires: name is in the roster */
    int markOf(String name) {
        return marks.get(names.indexOf(name));
    }

    /** returns the names in the roster */
    List<String> names() {
        return names;
    }

    private void checkRep() {
        if (names.size() != marks.size()) throw new IllegalStateException("names and marks differ in size");
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) throw new IllegalStateException("duplicate name " + names.get(i));
            int m = marks.get(i);
            if (m < 0 || m > 100) throw new IllegalStateException("mark out of range: " + m);
        }
    }
}

class Client {
    static void attack(Roster r) {
        r.names().add("Zoe");
    }
}
~~~
```

```quiz
After your attack, `r.add("Ben", 70)` throws `IllegalStateException` from `checkRep`. Where is the bug that must be fixed?

- [ ] In `add`, because that is where the exception came from :: `add` did its job: it added one name and one mark. The rep was already broken when `add` started.
- [ ] In `checkRep`, because it threw :: `checkRep` told the truth. The two lists really did have different sizes.
- [ ] In the client, because it changed the list :: The client only called a public method and used what it got back. A class must not let any client break it that way.
- [x] In `names()`, because it hands out the roster's own list

> The exception shows up in `add`, but the real cause is `names()`, which let a client hold an arrow to the rep. That is why rep exposure has to be prevented, not detected: by the time `checkRep` notices, the code that did the damage is long gone.
```

```code
title: Make the argument true again
mode: class
hint: `names()` must not return the list the roster keeps for itself.
hint: Return a new list with the same names in it, or a read-only view of the list.
hint: `return new ArrayList<>(names);` or `return Collections.unmodifiableList(names);`
Fix `names()` so no client can break the RI through it. The checks run the attack from before.

~~~starter
import java.util.*;

class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    /** requires: name is not in the roster, and 0 <= mark <= 100 */
    void add(String name, int mark) {
        names.add(name);
        marks.add(mark);
        checkRep();
    }

    /** requires: name is in the roster */
    int markOf(String name) {
        return marks.get(names.indexOf(name));
    }

    /** returns the names in the roster */
    List<String> names() {
        return names;
    }

    private void checkRep() {
        if (names.size() != marks.size()) throw new IllegalStateException("names and marks differ in size");
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) throw new IllegalStateException("duplicate name " + names.get(i));
            int m = marks.get(i);
            if (m < 0 || m > 100) throw new IllegalStateException("mark out of range: " + m);
        }
    }
}
~~~
~~~check
import java.util.*;
Roster r = new Roster();
r.add("Amy", 80);
try { r.names().add("Zoe"); } catch (UnsupportedOperationException e) { }
Check.check("add(\"Ben\", 70) after a client calls names().add(\"Zoe\")", "no exception", () -> {
    try { r.add("Ben", 70); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("markOf(\"Ben\")", 70, () -> r.markOf("Ben"));
Check.check("names()", List.of("Amy", "Ben"), () -> new ArrayList<>(r.names()));
~~~
~~~solution
import java.util.*;

class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    /** requires: name is not in the roster, and 0 <= mark <= 100 */
    void add(String name, int mark) {
        names.add(name);
        marks.add(mark);
        checkRep();
    }

    /** requires: name is in the roster */
    int markOf(String name) {
        return marks.get(names.indexOf(name));
    }

    /** returns the names in the roster */
    List<String> names() {
        return new ArrayList<>(names);
    }

    private void checkRep() {
        if (names.size() != marks.size()) throw new IllegalStateException("names and marks differ in size");
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) throw new IllegalStateException("duplicate name " + names.get(i));
            int m = marks.get(i);
            if (m < 0 || m > 100) throw new IllegalStateException("mark out of range: " + m);
        }
    }
}
~~~
```

## Step 4: Put it together: check every operation

The `Roster` gets two new mutators. `names()` now returns a copy, so the argument's hidden assumption holds. Go through the operations one at a time, the way Step 1 did.

```java
/** requires: points >= 0.
 *  effects: adds points to every mark, but a mark never goes above 100 (it stops at 100). */
void bonus(int points) {
    for (int i = 0; i < marks.size(); i++) {
        marks.set(i, marks.get(i) + points);
    }
    checkRep();
}

/** requires: name is in the roster.  effects: removes name and its mark. */
void remove(String name) {
    names.remove(name);
    checkRep();
}
```

```quiz
Assume the RI and each method's precondition hold when it starts. Which `Roster` operations can leave the RI false when they end? Select all.

- [ ] `Roster()` :: Two new empty lists have the same size, no names and no marks. The RI is true.
- [ ] `add(name, mark)` :: The precondition says `name` is new and `mark` is between 0 and 100, and `add` puts one item in each list. All three parts of the RI stay true.
- [x] `bonus(points)`
- [x] `remove(name)`
- [ ] `markOf(name)` :: An observer. It changes nothing.

> `bonus` adds without stopping at 100, so a mark of 95 plus 10 becomes 105. `remove` takes the name out of `names` but leaves its mark in `marks`, so the two lists no longer have the same size. Each case only needs one look at one method, which is the point of arguing by cases.
```

```quiz
The roster holds Amy with 95 and Ben with 40. What is the smallest `points` for which the buggy `bonus(points)` breaks the RI?

= 6
hint: Which student gets over 100 first?
hint: Amy's mark becomes `95 + points`. Find the smallest `points` that makes it more than 100.
> Amy is closest to the top. `95 + 5 = 100` is still allowed, and `95 + 6 = 101` breaks "every mark is between 0 and 100". Finding the smallest input that breaks a rule is a good way to write the test that catches it.
```

```code
title: Fix bonus and remove
mode: class
hint: In `bonus`, a mark must stop at 100. `Math.min` picks the smaller of two numbers.
hint: In `remove`, both lists must lose the same position. Find that position first with `names.indexOf(name)`.
hint: `int i = names.indexOf(name); names.remove(i); marks.remove(i);` Since `i` is an `int`, `remove(i)` removes the item at position `i`.
Fix `bonus` and `remove` so each one keeps the RI true and meets its spec.

~~~starter
import java.util.*;

class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    /** requires: name is not in the roster, and 0 <= mark <= 100 */
    void add(String name, int mark) {
        names.add(name);
        marks.add(mark);
        checkRep();
    }

    /** requires: points >= 0.
     *  effects: adds points to every mark, but a mark never goes above 100 (it stops at 100). */
    void bonus(int points) {
        for (int i = 0; i < marks.size(); i++) {
            marks.set(i, marks.get(i) + points);
        }
        checkRep();
    }

    /** requires: name is in the roster.  effects: removes name and its mark. */
    void remove(String name) {
        names.remove(name);
        checkRep();
    }

    /** requires: name is in the roster */
    int markOf(String name) {
        return marks.get(names.indexOf(name));
    }

    /** returns the names in the roster */
    List<String> names() {
        return new ArrayList<>(names);
    }

    private void checkRep() {
        if (names.size() != marks.size()) throw new IllegalStateException("names and marks differ in size");
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) throw new IllegalStateException("duplicate name " + names.get(i));
            int m = marks.get(i);
            if (m < 0 || m > 100) throw new IllegalStateException("mark out of range: " + m);
        }
    }
}
~~~
~~~check
import java.util.*;
Roster r = new Roster();
r.add("Amy", 95);
r.add("Ben", 40);
r.add("Cy", 70);
Check.check("after bonus(10): markOf(\"Amy\")", 100, () -> { r.bonus(10); return r.markOf("Amy"); });
Check.check("after bonus(10): markOf(\"Ben\")", 50, () -> r.markOf("Ben"));
Check.check("after remove(\"Ben\"): markOf(\"Cy\")", 80, () -> { r.remove("Ben"); return r.markOf("Cy"); });
Check.check("names() after remove(\"Ben\")", List.of("Amy", "Cy"), () -> r.names());
Check.check("add(\"Ben\", 60) again, then markOf(\"Ben\")", 60, () -> { r.add("Ben", 60); return r.markOf("Ben"); });
~~~
~~~solution
import java.util.*;

class Roster {
    // Rep invariant: names and marks have the same size, no name appears twice,
    //   and every mark is between 0 and 100. (marks.get(i) is the mark of names.get(i).)
    private final List<String> names = new ArrayList<>();
    private final List<Integer> marks = new ArrayList<>();

    /** requires: name is not in the roster, and 0 <= mark <= 100 */
    void add(String name, int mark) {
        names.add(name);
        marks.add(mark);
        checkRep();
    }

    /** requires: points >= 0.
     *  effects: adds points to every mark, but a mark never goes above 100 (it stops at 100). */
    void bonus(int points) {
        for (int i = 0; i < marks.size(); i++) {
            marks.set(i, Math.min(100, marks.get(i) + points));
        }
        checkRep();
    }

    /** requires: name is in the roster.  effects: removes name and its mark. */
    void remove(String name) {
        int i = names.indexOf(name);
        names.remove(i);
        marks.remove(i);
        checkRep();
    }

    /** requires: name is in the roster */
    int markOf(String name) {
        return marks.get(names.indexOf(name));
    }

    /** returns the names in the roster */
    List<String> names() {
        return new ArrayList<>(names);
    }

    private void checkRep() {
        if (names.size() != marks.size()) throw new IllegalStateException("names and marks differ in size");
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) throw new IllegalStateException("duplicate name " + names.get(i));
            int m = marks.get(i);
            if (m < 0 || m > 100) throw new IllegalStateException("mark out of range: " + m);
        }
    }
}
~~~
```

## Recap

- To show the RI is always true, argue one operation at a time: creators make it true, mutators and producers keep it true (assuming it at the start), and observers change nothing.
- Only the start and end of a method count. The RI may be false for a moment in the middle.
- The rep decides how much there is to argue. A `BitSet` rep has almost nothing to check. A two-list rep has to keep both lists lined up.
- The argument assumes only the class's own methods touch the rep. Rep exposure breaks that, and `checkRep` can only notice later, in the wrong place.
- When a case of the argument fails, find the smallest input that breaks it, then fix that method.
