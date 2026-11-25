# Rep invariants and abstraction functions

An ADT hides its fields behind operations. But when you **implement** one, you need two rules written down, or bugs have nowhere to be blamed:

- **Which field values are legal?** That is the **rep invariant** (RI).
- **What do legal field values mean to the client?** That is the **abstraction function** (AF).

Together they let you check each method on its own, find exactly which method is wrong, and prove the class does what its spec says. Quiz questions on this topic usually give you a class and ask you to write, check or use its RI and AF.

**By the end of this lesson you can:**

- write the RI for a class, and use it to decide which method has the bug
- write a `checkRep` method
- argue that every operation preserves the RI
- write the AF for a class, and explain why it only goes from rep to abstract value
- explain the two things every operation must do: keep the RI, and meet its spec through the AF

```video
mEtR4YGMRPY | Representation invariants (Cornell CS 3110; code is OCaml, the idea is the same; few views because the topic is niche) · Michael Clarkson · 4 min
ZYYa66804Q4 | Abstraction functions (Cornell CS 3110; OCaml) · Michael Clarkson · 8 min
```

## 1. Which method is wrong?

Here is the `CharSet` ADT from the previous lesson (a set of characters), implemented with a list. The lecture uses this exact example.

```java
class CharSet {
    private List<Character> elts = new ArrayList<>();

    public void insert(Character c)  { elts.add(c); }
    public void delete(Character c)  { elts.remove(c); }    // removes the FIRST match only
    public boolean member(Character c) { return elts.contains(c); }
    public int size() { return elts.size(); }
}
```

A client does this:

```java
CharSet s = new CharSet();
s.insert('a');
s.insert('a');
s.delete('a');
s.member('a');   // true. Wrong: 'a' was deleted.
```

The list was `['a', 'a']`, and `delete` removed only one. So which method is buggy?

- Maybe `delete` is wrong: it should remove every copy.
- Maybe `insert` is wrong: it should never add a character that is already there.

Both fixes would make this example work. Without a written rule, there is no right answer, and two teammates might "fix" different methods and break each other's code. The rule we are missing is the rep invariant.

## 2. The rep invariant

The **rep invariant** is a condition on the fields that must be true for every object, before and after every public method. It says which field values are **legal** (well-formed). Write it as a comment right next to the fields:

```java
class CharSet {
    // Rep invariant: elts is not null, contains no nulls, and contains no duplicates
    private List<Character> elts;
```

Now the question has an answer. The RI says the list never has duplicates. `insert('a')` twice produced `['a', 'a']`, which breaks the RI. So **`insert` is the bug**. Fix:

```java
public void insert(Character c) {
    if (c != null && !elts.contains(c)) elts.add(c);
}
```

And now `delete` is already correct: `remove` drops the first match, and the RI guarantees there is at most one.

Every method may **assume** the RI is true when it starts, and must **make it true again** before it returns. `delete` relies on that assumption.

```quiz
Rep invariant: `elts` has no nulls and no duplicates. Which list values are legal? Select all.
- [x] `[]`
- [x] `['b', 'a']`
- [ ] `['a', 'b', 'a']`
- [ ] `['a', null]`
> The empty list breaks nothing. `['b', 'a']` has no nulls and no duplicates; order is not part of this RI. `['a', 'b', 'a']` repeats `'a'`, and `['a', null]` contains a null.
```

## 3. Checking the RI in code: checkRep

You can turn the RI into a method that checks it, called `checkRep`. Call it at the end of every method that changes the fields (in debugging, also at the start).

```java
/** Throws if the rep invariant is false. */
private void checkRep() {
    if (elts == null) throw new IllegalStateException("elts is null");
    for (int i = 0; i < elts.size(); i++) {
        if (elts.get(i) == null) throw new IllegalStateException("null element");
        if (elts.indexOf(elts.get(i)) != i) throw new IllegalStateException("duplicate");
    }
}
```

`elts.indexOf(x) != i` is a short way to find duplicates: if the first place `x` appears is not `i`, then `x` also appears earlier.

The lectures write `checkRep` with `assert`. Java **ignores** `assert` unless the program is started with the `-ea` flag, so in this course's exercises `checkRep` throws `IllegalStateException` instead, which always works.

**Check null first.** If a field might be null, test that before calling methods on it. Otherwise `checkRep` crashes with a `NullPointerException` that hides what actually broke.

## 4. Proving the RI always holds

You do not need to test every possible sequence of calls. You need two steps:

1. **Every creator (constructor) establishes the RI.** `elts = new ArrayList<>()` is empty: no nulls, no duplicates. Done.
2. **Every creator, producer and mutator preserves it.** Assume the RI holds on entry, and show it still holds on exit.

**Observers need no proof.** They do not change the fields, so they cannot break the RI.

For the fixed `CharSet`: `insert` only adds `c` when `c` is not null and not already present, so no null and no duplicate can appear. `delete` only removes, and removing can never create a null or a duplicate.

**Lecture activity: a sorted list.** Same ADT, but we keep `elts` sorted, so `member` can use fast binary search:

```java
// Rep invariant: elts has no nulls, no duplicates, and is sorted in increasing order
private List<Character> elts;

public void insert(Character c) {
    if (c == null) return;
    int i = 0;                                      // find the first position where elts[i] >= c
    while (i < elts.size() && elts.get(i).compareTo(c) < 0) i++;
    if (i == elts.size() || !elts.get(i).equals(c)) {
        elts.add(i, c);                             // only if c is not already there
    }
}

public boolean member(Character c) {
    return Collections.binarySearch(elts, c) >= 0;  // only valid BECAUSE elts is sorted
}
```

Why `insert` keeps every clause: everything before position `i` is smaller than `c` and everything from `i` on is bigger, so inserting `c` at `i` keeps the list sorted. `c` is only added if `elts[i]` is not `c`, and since the list is sorted, `c` cannot be anywhere else either: no duplicates. `c` is not null because of the guard.

```quiz
With the sorted-list RI, which of these `delete` implementations preserve the RI? Select all.
- [x] `elts.remove(c);`
- [x] `while (elts.remove(c)) { }`
- [ ] `elts.remove(c); elts.add(c);`
- [ ] `elts.remove(c); Collections.reverse(elts);`
> Removing elements from a sorted list without duplicates leaves it sorted and duplicate-free, so both of the first two are fine (the loop just runs once, because there is at most one copy). Adding `c` at the end can put it out of order. Reversing makes it decreasing.
```

| Rep | `member` | `insert` | RI |
| --- | --- | --- | --- |
| unsorted list | slow (scan all) | slow (scan to check duplicate) | 2 clauses |
| sorted list | fast (binary search) | slow (shift elements) | 3 clauses |
| `BitSet` | instant | instant | just "not null" |

The rep you pick decides how much work the RI does. The client cannot tell the difference.

## 5. Rep exposure breaks the RI

Suppose we add a getter:

```java
// returns: a list of the members of this set
public List<Character> getElts() { return elts; }   // hands out the rep itself
```

Then a client can break the RI without calling any `CharSet` method:

```java
CharSet s = new CharSet();
s.insert('a');
s.getElts().add('a');   // elts is now ['a', 'a']: RI broken from outside
s.delete('a');
s.member('a');          // true again
```

No `checkRep` inside the class can stop this, because the damage happens outside it. Return a copy: `return new ArrayList<>(elts);`.

```quiz
`checkRep` is called at the end of every public method of `CharSet`. A client breaks the RI through `getElts()` as above. When does `checkRep` first notice?
- [ ] Immediately, when the client calls `add` on the returned list
- [x] Only at the end of the next `CharSet` method that calls `checkRep`
- [ ] Never, because `checkRep` only checks the methods that changed `elts`
> `add` is a method of `ArrayList`, not `CharSet`, so no `checkRep` runs. The broken list sits there until the next `CharSet` method runs `checkRep`, far from the line that caused it. That is why exposure must be prevented, not detected.
```

## 6. The abstraction function

The RI says which reps are legal. It says nothing about what they **mean**. That is the job of the **abstraction function**:

```text
AF : legal rep  →  abstract value
```

For the list `CharSet`:

```text
AF(s) = the set of the characters in s.elts
      = { s.elts.get(i) | 0 <= i < s.elts.size() }
```

So `['b', 'a']` means `{a, b}`, and `['a', 'b']` also means `{a, b}`.

**Why it only goes one way (rep → abstract).** Many reps can mean the same abstract value (`['a','b']` and `['b','a']`), so going the other way would not give a single answer. In maths words: the AF is usually **not injective** (many to one). That is a good thing: it is exactly why a client cannot tell which rep you are using.

**The AF is only defined where the RI holds.** `['a', 'a']` is not a legal `CharSet` rep, so the AF says nothing about it. It is not "the set `{a}`"; it is not a `CharSet` value at all.

**Lecture activity.** The AF for each `CharSet` rep:

```text
unsorted list:  AF(s) = { s.elts.get(i) | 0 <= i < s.elts.size() }
sorted list:    the same formula
BitSet:         AF(s) = { (char) i | bit i of s.bits is on }
```

The sorted list and the `BitSet` are **injective**: each set has exactly one legal rep (the RI forces the order). The unsorted list is not.

```quiz
Which `CharSet` reps have an injective AF (exactly one legal rep for each abstract set)? Select all.
- [ ] unsorted list, RI: no nulls, no duplicates
- [x] sorted list, RI: no nulls, no duplicates, sorted
- [x] `BitSet`
> The set `{a, b}` can be stored as `['a','b']` or `['b','a']` in the unsorted list: two reps, one value. The sorted RI allows only `['a','b']`. A `BitSet` has exactly one bit pattern per set.
```

**You cannot read the meaning off the fields.** This example is from the tutorial. A map from strings to ints is stored in two lists:

```text
keys   = ["a", "b", "c"]
values = [ 1,   2,   3 ]
```

What does `get("a")` return? You would guess 1. But the implementer's AF might be "`keys[i]` maps to `values[(i + 1) % size]`", in which case `a ↦ 2`, `b ↦ 3`, `c ↦ 1`. Both are valid designs. **Only the written AF tells you which one the code uses**, and every method has to agree with it.

```quiz
With that AF (`keys[i]` maps to `values[(i + 1) % size]`), what does `get("c")` return?
= 1
> `"c"` is at index 2. `(2 + 1) % 3` is 0, and `values[0]` is 1. The point is not that this design is sensible, but that you could not have known the answer from the fields alone.
```

## 7. Two jobs for every operation

Every method that changes the rep must do **two** things:

1. **Keep the RI**: if the RI held before, it holds after.
2. **Meet its spec, through the AF**: the abstract value after the call is what the spec promises. For `insert(c)`: `AF(after) = AF(before) ∪ {c}`.

The first alone is not enough. An `insert` that does nothing at all keeps the RI perfectly, and is still wrong, because `AF(after)` does not contain `c`.

The lecture shows a sneakier case. The implementer decides to store every character encrypted, so the AF is "the set of `decrypt(d)` for every `d` in `elts`":

```java
public void insert(Character c) {
    Character cc = encrypt(c);
    if (cc != null && !elts.contains(cc)) elts.add(cc);
}
public boolean member(Character c) {
    return elts.contains(c);      // BUG
}
```

`insert` is fine. `member` checks for `c`, but the list holds `encrypt(c)`. It keeps the RI (it changes nothing), and is still wrong, because it does not answer according to the AF. The AF is how the person writing `insert` tells the person writing `member` what the list means.

```quiz
In the encrypted `CharSet`, what should `member` be?
- [ ] `return elts.contains(decrypt(c));`
- [x] `return elts.contains(encrypt(c));`
- [ ] `return elts.contains(c);`
> The list stores encrypted characters, so to ask "is `c` in the set?" you look for `encrypt(c)` in the list. Decrypting `c` would look for the wrong thing.
```

## 8. Lecture example: PlayingCard

```java
/** A card in a standard deck, including jokers. */
public class PlayingCard {
    private int suit;      // CLUBS = 0, DIAMONDS = 1, HEARTS = 2, SPADES = 3, JOKER = 4
    private int rank;      // ACE = 1, 2 to 10, JACK = 11, QUEEN = 12, KING = 13

    public PlayingCard() { this.suit = JOKER; }
    public PlayingCard(int suit, int rank) { this.suit = suit; this.rank = rank; }
    ...
}
```

```text
RI: 0 <= suit <= 4, and when suit is 0 to 3, 1 <= rank <= 13
AF: the card of rank `rank` in suit `suit`, or the Joker when suit == JOKER
```

Notice the RI says nothing about `rank` for a joker: any rank is fine, because the AF ignores it.

```quiz
Which statements about `PlayingCard` are true? Select all.
- [x] `new PlayingCard(7, 99)` creates an object that breaks the RI.
- [x] The constructor should check its arguments and throw `IllegalArgumentException`.
- [x] Two jokers with different `rank` fields mean the same card.
- [ ] The AF is defined for every pair of ints.
> Nothing in the constructor stops suit 7, so the RI can be broken from day one: a creator must establish the RI. A joker's rank is ignored by the AF, so the AF is many-to-one there. The AF is only defined on pairs that satisfy the RI, not on every pair of ints.
```

## 9. Putting it together: the Pantry

A pantry stores two lists:

```text
names: eggs, milk
qty:   1,    4
```

The client thinks "eggs: 1, milk: 4". Writing both rules down:

```text
RI: names and qty are not null and the same length; no name is null;
    names are in strictly increasing order; every qty is > 0.
AF: names.get(i) maps to qty.get(i), for every i. (Only defined where the RI holds.)
```

`[milk, eggs]` with `[4, 1]` would mean the same map, but it is still illegal: the RI requires increasing order, because `count` is allowed to assume that and stop early.

The `checkRep` for it:

```java
public void checkRep() {
    if (names == null || qty == null || names.size() != qty.size()) {
        throw new IllegalStateException("parallel lists");
    }
    String previous = null;
    for (int i = 0; i < names.size(); i++) {
        String name = names.get(i);
        int count = qty.get(i);
        if (name == null || count <= 0) {
            throw new IllegalStateException("name or qty");
        }
        if (previous != null && name.compareTo(previous) <= 0) {
            throw new IllegalStateException("not strictly increasing");
        }
        previous = name;
    }
}
```

The empty pantry (two empty lists) establishes the RI. `add` either increases an existing count, or inserts a new name in the right place. It never stores 0: a missing item is simply not in the lists, and `count` returns 0 for it.

```quiz
Which reps satisfy the Pantry RI? Select all.
- [x] `names` empty, `qty` empty
- [x] `names = [eggs, milk]`, `qty = [1, 4]`
- [ ] `names = [milk, eggs]`, `qty = [4, 1]`
- [ ] `names = [eggs, eggs]`, `qty = [1, 2]`
- [ ] `names = [eggs]`, `qty = [0]`
> The empty pair is the empty pantry, and `[eggs, milk]` is in order with positive counts. `[milk, eggs]` is the same map but out of order, so the RI rejects it. A duplicate name means two counts for one item. A stored 0 is not a positive count.
```

```quiz
The AF is "name i maps to qty i". Which statement is right?
- [ ] `[milk, eggs]` with `[4, 1]` means milk has 4, so the AF accepts it even though the RI does not.
- [x] The AF says nothing about that rep, because the AF is only defined where the RI holds.
- [ ] The AF and the RI are two names for the same condition.
> An illegal rep is not a pantry value, so it has no abstract meaning. The RI picks out the legal reps. The AF says what a legal rep means. They are different things.
```

```quiz
`add("eggs", 1)` runs on a legal pantry that already has eggs with count 2. Which updates leave the RI true? Select all.
- [x] Change that row's qty from 2 to 3
- [ ] Append a second `"eggs"` with qty 1
- [ ] Set that row's qty to 0
> Merging into the existing row keeps one name and a positive count. A second `"eggs"` breaks "strictly increasing". A 0 is not a positive count. (The spec of `add` requires `n > 0`, so the tests never pass 0 or less.)
```

## Recap

- The **RI** says which field values are legal. Write it next to the fields. Every method may assume it on entry and must restore it on exit.
- The RI tells you **which method is the bug**: the one that produced an illegal rep.
- `checkRep` checks the RI in code. Check for null first. In this course it throws `IllegalStateException`.
- To prove the RI: constructors establish it, and creators, producers and mutators preserve it. Observers need nothing.
- Rep exposure lets clients break the RI from outside, where `checkRep` cannot see.
- The **AF** maps each legal rep to the abstract value it means. It only goes rep → abstract, it is often many-to-one, and it is only defined where the RI holds.
- Every operation has two jobs: keep the RI, and give the result the spec promises **through the AF**.

## Your turn

`checkRep` distinguishes the legal reps above. `add` inserts or merges and leaves the RI true. `count` reads the map and returns 0 for a missing name.

```exercise
title: A pantry with a written RI
file: src/main/java/practice/adts/Pantry.java
smoke: practice.adts.PantrySmokeTest
grade: practice.adts.PantryGradeTest
solution: solutions/Pantry.java
```
