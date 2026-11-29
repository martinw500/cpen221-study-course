# Choosing a representation

By the end of this lesson you can pick fields for an ADT, compare two choices, and explain why a client must never depend on the choice you made.

## Step 1: The rep is the fields, and there are many to pick from

The last lesson said an ADT is its operations and promises, and that the **rep** is the fields that store the value. When you write the class, you must pick that rep. The same ADT can have many.

Take a `CharSet`: a mutable set of characters. A client sees a creator and four other operations:

```java
// A CharSet is a mutable set of characters. It never holds a character twice.
CharSet()                         // creates an empty set
void insert(Character c)          // adds c (nothing changes if c is already there)
void delete(Character c)          // removes c (nothing changes if c is not there)
boolean member(Character c)       // is c in the set?
int size()                        // how many characters are in the set?
```

You could store it as a `List<Character>` that holds each member once, as a `String` of the members, or as a `boolean[]` with one slot per possible character. All three are fine. A rep must keep enough to answer every observer: `member` and `size`. A single `int` field is not enough, because it cannot say *which* characters are in.

Here is one rep, a list:

```java
class CharSet {
    private final List<Character> elts = new ArrayList<>();   // the rep

    void insert(Character c) {
        if (!elts.contains(c)) elts.add(c);   // never store a character twice
    }
    boolean member(Character c) { return elts.contains(c); }
}
```

```quiz
Which of these could be the rep of a `CharSet`? Select all.

- [x] A `List<Character>` holding each member once
- [x] A `boolean[]` where slot `i` says whether the character with number `i` is in the set
- [ ] A single `int` field called `size` :: It records how many members there are but not which ones, so `member('a')` could never be answered.
- [x] A `String` that holds each member once

> Any rep that can answer `member` and `size` for every set is a valid choice. The `int` alone loses the information about which characters are in the set.
```

```code
title: CharSet with a list
mode: class
hint: Keep a `private final List<Character> elts = new ArrayList<>();` field.
hint: `insert` must not add a character that is already in the list. Check with `contains` first.
hint: `delete` is `elts.remove(c)`. Because `c` is a `Character` (an object), this removes the element equal to `c`. `size()` returns `elts.size()`.
Write `CharSet` with a `List<Character>` rep. Inserting a character twice must leave it in the set once.

~~~starter
import java.util.ArrayList;
import java.util.List;

class CharSet {
    CharSet() { }

    void insert(Character c) { }

    void delete(Character c) { }

    boolean member(Character c) {
        return false;
    }

    int size() {
        return 0;
    }
}
~~~
~~~check
CharSet s = new CharSet();
Check.check("member('a') in an empty set", false, () -> s.member('a'));
s.insert('a');
s.insert('b');
s.insert('a');
Check.check("size() after inserting a, b, a", 2, () -> s.size());
Check.check("member('a')", true, () -> s.member('a'));
s.delete('a');
Check.check("member('a') after delete('a')", false, () -> s.member('a'));
Check.check("size() after delete('a')", 1, () -> s.size());
~~~
~~~solution
import java.util.ArrayList;
import java.util.List;

class CharSet {
    private final List<Character> elts = new ArrayList<>();

    CharSet() { }

    void insert(Character c) {
        if (!elts.contains(c)) elts.add(c);
    }

    void delete(Character c) {
        elts.remove(c);
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return elts.size();
    }
}
~~~
```

## Step 2: Comparing reps

Two reps of the same ADT give the client the same answers, but they cost different amounts of work and memory, and some are easier to get right.

Take the `boolean[]` rep for a set of lowercase letters only. Slot `0` is `'a'`, slot `1` is `'b'`, and so on up to slot `25` for `'z'`:

```java
class LetterSet {
    private final boolean[] on = new boolean[26];   // on[i] is true if letter i is in the set

    void insert(char c) { on[c - 'a'] = true; }      // 'a' - 'a' = 0, 'c' - 'a' = 2
    boolean member(char c) { return on[c - 'a']; }
}
```

`insert` and `member` jump straight to one slot. The list rep from Step 1 has to scan the list for `member`. But the array has no ready-made `size()`: you count the `true` slots. Each rep makes some operations easy and others harder:

| Rep | `member` | `size()` | Memory |
| --- | --- | --- | --- |
| `List<Character>` | scan the list | `elts.size()` | one entry per member |
| `boolean[26]` | one slot | count the `true` slots | 26 slots, always |

```code
title: LetterSet with an array
mode: class
hint: The rep is `private final boolean[] on = new boolean[26];`. The slot for a letter `c` is `c - 'a'`.
hint: `insert` sets the slot to `true`, `delete` sets it to `false`, and `member` returns the slot.
hint: For `size()`, loop over `on` and count the slots that are `true`.
Write `LetterSet` for the letters `'a'` to `'z'` with a `boolean[26]` rep. It has the same four operations as `CharSet`.

~~~starter
class LetterSet {
    LetterSet() { }

    void insert(char c) { }

    void delete(char c) { }

    boolean member(char c) {
        return false;
    }

    int size() {
        return 0;
    }
}
~~~
~~~check
LetterSet s = new LetterSet();
s.insert('c');
s.insert('a');
s.insert('c');
Check.check("size() after inserting c, a, c", 2, () -> s.size());
Check.check("member('c')", true, () -> s.member('c'));
Check.check("member('b')", false, () -> s.member('b'));
s.delete('c');
Check.check("member('c') after delete('c')", false, () -> s.member('c'));
Check.check("size() after delete('c')", 1, () -> s.size());
~~~
~~~solution
class LetterSet {
    private final boolean[] on = new boolean[26];

    LetterSet() { }

    void insert(char c) {
        on[c - 'a'] = true;
    }

    void delete(char c) {
        on[c - 'a'] = false;
    }

    boolean member(char c) {
        return on[c - 'a'];
    }

    int size() {
        int n = 0;
        for (boolean b : on) {
            if (b) n++;
        }
        return n;
    }
}
~~~
```

```quiz
A `CharSet` will hold at most 3 characters, chosen from all 65,536 possible `char` values. Which rep uses the least memory?

- [x] A `List<Character>` of the members
- [ ] A `boolean[65536]`, one slot per possible character :: This always uses 65,536 slots, even when only 3 characters are in the set.
- [ ] Both use the same memory. :: The list grows with the number of members (3). The array's size is fixed by the number of possible characters.

> A list grows with the number of members, so 3 members take 3 entries. A `boolean[65536]` always takes 65,536 slots. If the set were big and dense, the array's fast `member` could win. The right choice depends on how the ADT will be used, and the client's code does not change either way.
```

## Step 3: Representation independence

Suppose a client uses a set only through `insert` and `member`. If you swap the list rep for the array rep, the client still works. That property is **representation independence**: a client's code keeps working when the implementer changes the rep.

It only holds if the client uses **only the operations**. If a client reads a public field such as `s.elts`, it depends on the list. Switch to an array, and that line stops compiling. A client that depends on a rep has tied the implementer's hands.

So the rule has two halves:

- The **implementer** hides the rep and specifies every operation in terms of the abstract value ("`member` is true if `c` is in the set"), never in terms of fields ("`member` scans `elts`").
- The **client** calls only the operations.

To write a client that works for every rep, program against an **interface**: a type that lists the operations and nothing else.

```java
interface CharSet {
    void insert(Character c);
    boolean member(Character c);
}

// works with any rep, because it can only call the two operations
static boolean hasBoth(CharSet s, char x, char y) {
    return s.member(x) && s.member(y);
}
```

```quiz
Which of these would break if the implementer changed the rep of `CharSet`? Select all.

- [x] A client reads a `public List<Character> elts` field of the set.
- [x] A client calls `getList()`, which returns the private list, and removes elements from it.
- [ ] A client calls `member(c)` in a loop over a string. :: `member` is an operation. Clients are supposed to use operations, and they keep working whatever the rep is.
- [x] The spec for `member` says "true if `c` is found in `elts`".
- [ ] A client calls `size()` and compares it with `0`. :: `size()` is an operation, so this client never sees the rep.

> Reading `elts` stops compiling once the field is gone. Removing from the list `getList()` hands out only works because it is the set's own list: with an array rep, `getList()` would have to build a new list, and the removals would no longer reach the set. A spec that names `elts` makes the field part of the promise, so the rep can never change. Calling operations is exactly what clients should do.
```

```code
title: A client that works with any rep
mode: class
hint: Loop over the characters of `text`: `for (char ch : text.toCharArray())`.
hint: For each one, ask `s.member(ch)`. Count the times it is true.
hint: `int n = 0; for (char ch : text.toCharArray()) { if (s.member(ch)) n++; } return n;`
The checks run your method on two different `CharSet` implementations, one with a list rep and one with an array rep, which you can't see. Your method must work on both, so it may only call `member`.

Write `static int countMembers(CharSet s, String text)`. It returns how many characters of `text` are in `s`. Repeats count each time: if `s` is `{a, e}` then `"banana"` gives `3`.

~~~starter
interface CharSet {
    void insert(Character c);
    boolean member(Character c);
}

class Client {
    static int countMembers(CharSet s, String text) {
        return 0;
    }
}
~~~
~~~check
class ListSet implements CharSet {
    private final java.util.List<Character> elts = new java.util.ArrayList<>();
    public void insert(Character c) { if (!elts.contains(c)) elts.add(c); }
    public boolean member(Character c) { return elts.contains(c); }
}
class ArraySet implements CharSet {
    private final boolean[] on = new boolean[128];
    public void insert(Character c) { on[c] = true; }
    public boolean member(Character c) { return on[c]; }
}
CharSet[] sets = { new ListSet(), new ArraySet() };
String[] names = { "list rep", "array rep" };
for (int i = 0; i < sets.length; i++) {
    CharSet s = sets[i];
    s.insert('a');
    s.insert('e');
    Check.check(names[i] + ": countMembers({a,e}, \"banana\")", 3, () -> Client.countMembers(s, "banana"));
    Check.check(names[i] + ": countMembers({a,e}, \"eagle\")", 3, () -> Client.countMembers(s, "eagle"));
    Check.check(names[i] + ": countMembers({a,e}, \"xyz\")", 0, () -> Client.countMembers(s, "xyz"));
    Check.check(names[i] + ": countMembers({a,e}, \"\")", 0, () -> Client.countMembers(s, ""));
}
~~~
~~~solution
interface CharSet {
    void insert(Character c);
    boolean member(Character c);
}

class Client {
    static int countMembers(CharSet s, String text) {
        int n = 0;
        for (char ch : text.toCharArray()) {
            if (s.member(ch)) n++;
        }
        return n;
    }
}
~~~
```

## Step 4: Put it together: one ADT, two reps, one set of checks

The textbook's way to prove two implementations are interchangeable is a **contract test**: one test written against the interface (the spec), and run on every implementation. If both pass, a client can use either.

Here is a `Tally` ADT: it counts how many times each word has been added.

```java
interface Tally {
    void add(String word);       // records one more sighting of word
    int count(String word);      // how many times add(word) has been called (0 if never)
}
```

Two reps fit it. A `ListTally` keeps a list of every word ever added, and `count` scans the list to count matches. A `MapTally` keeps a `Map<String, Integer>` from word to count. The code differs, but a client holding a `Tally` cannot tell which it has.

```quiz
A client only has a variable `Tally t` and calls `t.add(...)` and `t.count(...)`. The implementer switches from `ListTally` to `MapTally`. What must change in the client's code?

- [ ] Every call to `t.count(...)`, because the map stores counts differently. :: How `count` works inside is the rep's business. The call looks the same.
- [ ] The client must be told which words were added earlier. :: The new object starts with the words added through the operations. The client's calls are the whole story.
- [x] Nothing, except the line that creates the object with `new`.

> The client calls `add` and `count`, which both reps promise to implement. Only the code that picks the implementation (`new ListTally()` or `new MapTally()`) sees the difference.
```

```code
title: Two reps, one contract
mode: class
hint: `ListTally` can keep `private final List<String> words = new ArrayList<>();`. `add` appends. `count` loops over the list and counts the matches with `equals`.
hint: `MapTally` can keep a `Map<String, Integer>`. For `add`, put the old count plus one back in the map. `getOrDefault(word, 0)` gives `0` for a word never seen.
hint: `counts.put(word, counts.getOrDefault(word, 0) + 1);` and `return counts.getOrDefault(word, 0);`
Implement `ListTally` and `MapTally`. The checks run the same steps on both. Neither class may let the client see its rep.

~~~starter
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

interface Tally {
    void add(String word);
    int count(String word);
}

class ListTally implements Tally {
    public void add(String word) { }

    public int count(String word) {
        return 0;
    }
}

class MapTally implements Tally {
    public void add(String word) { }

    public int count(String word) {
        return 0;
    }
}
~~~
~~~check
Tally[] all = { new ListTally(), new MapTally() };
String[] names = { "ListTally", "MapTally" };
for (int i = 0; i < all.length; i++) {
    Tally t = all[i];
    Check.check(names[i] + ": count(\"pear\") on a new tally", 0, () -> t.count("pear"));
    t.add("fig");
    t.add("fig");
    t.add("kiwi");
    Check.check(names[i] + ": count(\"fig\") after 2 adds", 2, () -> t.count("fig"));
    Check.check(names[i] + ": count(\"kiwi\") after 1 add", 1, () -> t.count("kiwi"));
    Check.check(names[i] + ": count(\"pear\") never added", 0, () -> t.count("pear"));
}
~~~
~~~solution
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

interface Tally {
    void add(String word);
    int count(String word);
}

class ListTally implements Tally {
    private final List<String> words = new ArrayList<>();

    public void add(String word) {
        words.add(word);
    }

    public int count(String word) {
        int n = 0;
        for (String w : words) {
            if (w.equals(word)) n++;
        }
        return n;
    }
}

class MapTally implements Tally {
    private final Map<String, Integer> counts = new HashMap<>();

    public void add(String word) {
        counts.put(word, counts.getOrDefault(word, 0) + 1);
    }

    public int count(String word) {
        return counts.getOrDefault(word, 0);
    }
}
~~~
```

## Recap

- The **rep** is the fields you pick. The same ADT can have many valid reps, as long as the rep can answer every observer.
- Reps differ in cost (speed, memory) and in how easy they are to get right. The client's promise stays the same.
- **Representation independence**: a client keeps working when the rep changes, as long as it only calls operations.
- A public field, or a spec that names a field, ties clients to one rep.
- A **contract test** runs the same checks on every implementation of an interface.
