# Course practice: RIs and AFs

This page collects official course questions about rep invariants and abstraction functions, in the course's own words (lightly trimmed), with an explanation for each. Each one is labelled with where it comes from. Questions marked **new** are written for this page. Use it after the four lessons of this unit.

## Does each operation keep the RI?

### From PR2.5 (Part 2)

This is the `Leaderboard` from the last unit's practice page, where Part 1 classified its operations.

```java
/** A mutable leaderboard of distinct players, highest score first. */
public class Leaderboard {
    private final List<String> names = new ArrayList<>();
    private final List<Integer> scores = new ArrayList<>();
    // Rep invariant:
    //   names.size() == scores.size()
    //   no name appears twice in names
    //   scores is sorted from highest to lowest
    // (scores.get(i) is the score of names.get(i))

    public Leaderboard() { }

    /** requires: name is not on this leaderboard */
    public void add(String name, int score) {
        int i = 0;
        while (i < scores.size() && scores.get(i) >= score) i++;
        names.add(i, name);
        scores.add(i, score);
    }

    /** requires: this leaderboard is not empty */
    public String leader() { return names.get(0); }

    /** requires: name is on this leaderboard, points > 0 */
    public void addPoints(String name, int points) {
        int i = names.indexOf(name);
        scores.set(i, scores.get(i) + points);
    }

    /** requires: this leaderboard is not empty.
     *  Removes the last-placed player and returns their name. */
    public String dropLast() {
        return names.remove(names.size() - 1);
    }

    /** requires: 0 <= k <= number of players.
     *  Returns a new leaderboard holding the top k players. */
    public Leaderboard top(int k) {
        Leaderboard result = new Leaderboard();
        for (int i = 0; i < k; i++) result.add(names.get(i), scores.get(i));
        return result;
    }
}
```

Part 2. For each operation, assume the rep invariant holds and the preconditions are met when it starts. Does the operation preserve the rep invariant, or can it violate it — leave this leaderboard, or a leaderboard it returns, with the rep invariant false? For the constructor, the question is whether it establishes the rep invariant.

```quiz
Which operations can violate the rep invariant (for the constructor: fail to establish it)? Select all.

- [ ] `Leaderboard()` :: Two new empty lists have the same size, no names, and nothing out of order. It establishes the RI.
- [ ] `add` :: The loop stops at the first score below `score`, so everything before `i` is at least `score` and everything from `i` on is below it. Inserting at `i` keeps the order, both lists grow at the same `i`, and the precondition says the name is new.
- [ ] `leader` :: An observer. It changes nothing.
- [x] `addPoints`
- [x] `dropLast`
- [ ] `top` :: It builds the new leaderboard with `add`, which keeps the RI, from names that are already distinct. It doesn't touch this leaderboard.

> `addPoints` raises one score in place, so it can pass the score above it: Ann 10, Bob 5, then `addPoints("Bob", 6)` gives scores `[10, 11]`, which is not sorted. `dropLast` removes the last name but not the last score, so the lists no longer have the same size. Every other operation keeps (or makes) the RI true.
```

A **new** task on PR2.5's class: write its `checkRep`. To let the checks hand it illegal reps, this version has a test-only constructor that builds a rep from two lists without checking it, and `checkRep` is left without `private` so the checks can call it. (In your own classes, make it `private`.)

```code
title: checkRep for the Leaderboard (new)
mode: class
hint: Check the sizes first. If they differ, throw, before you loop over both lists.
hint: For "no name twice", use the `indexOf` trick: `names.indexOf(names.get(i)) != i` means an earlier copy.
hint: For "highest to lowest", each score must be at most the one before it: throw if `i > 0 && scores.get(i - 1) < scores.get(i)`. Equal scores are allowed.
Write `checkRep()` so it throws `IllegalStateException` when any of the three parts of the RI is false, and does nothing when the rep is legal.

~~~starter
import java.util.*;

class Leaderboard {
    private final List<String> names;
    private final List<Integer> scores;
    // Rep invariant:
    //   names.size() == scores.size()
    //   no name appears twice in names
    //   scores is sorted from highest to lowest
    // (scores.get(i) is the score of names.get(i))

    public Leaderboard() {
        names = new ArrayList<>();
        scores = new ArrayList<>();
    }

    /** For the checks only: builds a rep from two lists without checking it. */
    Leaderboard(List<String> names, List<Integer> scores) {
        this.names = new ArrayList<>(names);
        this.scores = new ArrayList<>(scores);
    }

    /** Throws IllegalStateException if the rep invariant is false. */
    void checkRep() {
    }
}
~~~
~~~check
import java.util.*;
Object[][] reps = {
    {List.of("Ann", "Bob"), List.of(10, 5), "no exception"},
    {List.of("Ann", "Bob"), List.of(10, 10), "no exception"},
    {List.of(), List.of(), "no exception"},
    {List.of("Ann", "Bob"), List.of(10), "IllegalStateException"},
    {List.of("Ann"), List.of(3, 2), "IllegalStateException"},
    {List.of("Ann", "Ann"), List.of(10, 5), "IllegalStateException"},
    {List.of("Ann", "Bob", "Cy"), List.of(10, 5, 7), "IllegalStateException"},
};
for (Object[] r : reps) {
    @SuppressWarnings("unchecked") List<String> n = (List<String>) r[0];
    @SuppressWarnings("unchecked") List<Integer> s = (List<Integer>) r[1];
    Check.check("checkRep() on names " + n + ", scores " + s, r[2], () -> {
        try { new Leaderboard(n, s).checkRep(); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
    });
}
~~~
~~~solution
import java.util.*;

class Leaderboard {
    private final List<String> names;
    private final List<Integer> scores;
    // Rep invariant:
    //   names.size() == scores.size()
    //   no name appears twice in names
    //   scores is sorted from highest to lowest
    // (scores.get(i) is the score of names.get(i))

    public Leaderboard() {
        names = new ArrayList<>();
        scores = new ArrayList<>();
    }

    /** For the checks only: builds a rep from two lists without checking it. */
    Leaderboard(List<String> names, List<Integer> scores) {
        this.names = new ArrayList<>(names);
        this.scores = new ArrayList<>(scores);
    }

    /** Throws IllegalStateException if the rep invariant is false. */
    void checkRep() {
        if (names.size() != scores.size()) {
            throw new IllegalStateException("names and scores differ in size");
        }
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) {
                throw new IllegalStateException("duplicate name " + names.get(i));
            }
            if (i > 0 && scores.get(i - 1) < scores.get(i)) {
                throw new IllegalStateException("scores out of order at position " + i);
            }
        }
    }
}
~~~
```

## A sorted-list rep

### From Lecture 9: Class Activity: Sorted-list rep

"Same CharSet ADT, same specifications. Suppose we keep the elements in a list, but always in increasing order:"

```java
private List<Character> elts;             // kept sorted
```

"A. Write the rep invariant for this representation. B. Implement insert and delete so that they preserve it. C. Prove that your insert and delete preserve every clause of the invariant. D. When would you prefer this rep to the unsorted list? To the BitSet?"

This page does parts A to C.

```quiz
A. Which clauses belong in the rep invariant for this rep? Select all.

- [x] `elts` has no nulls
- [x] `elts` has no duplicates
- [x] `elts` is sorted in increasing order
- [ ] The set is sorted in increasing order. :: A set has no order. Being sorted is a rule about the list (the rep), so the RI must say it about `elts`.
- [ ] `elts` has at most 26 elements. :: Nothing in the ADT limits the set to letters, and no method needs this. An RI should only say what the code really relies on.

> The first two clauses are the unsorted list's RI. The new rep adds one more: `elts` is sorted. That third clause is what lets `member` use binary search.
```

B. Here is the start of the class. `delete` is already right, and `member` uses `Collections.binarySearch`, which only works on a sorted list. Write `insert`.

```code
title: insert for the sorted list (From Lecture 9)
mode: class
hint: Walk along the list while the element is smaller than `c`: `elts.get(i).compareTo(c) < 0`. Stop at the first position `i` where it is not.
hint: At that position, `c` is either already there (do nothing) or belongs right there. `elts.add(i, c)` inserts at position `i` and shifts the rest along.
hint: `if (c == null) return; int i = 0; while (i < elts.size() && elts.get(i).compareTo(c) < 0) i++; if (i == elts.size() || !elts.get(i).equals(c)) elts.add(i, c);` Then call `checkRep()`.
Write `insert` so it keeps all three clauses of the RI. `checkRep()` runs at the end of each mutator. Inserting `null` does nothing.

~~~starter
import java.util.*;

class SortedCharSet {
    // Rep invariant: elts has no nulls, no duplicates, and is sorted in increasing order
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) {
        elts.add(c);
        checkRep();
    }

    void delete(Character c) {
        elts.remove(c);
        checkRep();
    }

    boolean member(Character c) {
        return Collections.binarySearch(elts, c) >= 0;
    }

    /** returns: the members, in increasing order */
    List<Character> inOrder() {
        return new ArrayList<>(elts);
    }

    private void checkRep() {
        for (int i = 0; i < elts.size(); i++) {
            Character c = elts.get(i);
            if (c == null) throw new IllegalStateException("null in elts");
            if (elts.indexOf(c) != i) throw new IllegalStateException("duplicate " + c);
            if (i > 0 && elts.get(i - 1).compareTo(c) >= 0) throw new IllegalStateException("not sorted at " + i);
        }
    }
}
~~~
~~~check
import java.util.*;
SortedCharSet s = new SortedCharSet();
Check.check("inOrder() after insert c, a, b, a", List.of('a', 'b', 'c'), () -> { s.insert('c'); s.insert('a'); s.insert('b'); s.insert('a'); return s.inOrder(); });
Check.check("member('b')", true, () -> s.member('b'));
Check.check("member('d')", false, () -> s.member('d'));
Check.check("inOrder() after delete('b')", List.of('a', 'c'), () -> { s.delete('b'); return s.inOrder(); });
Check.check("inOrder() after insert z, A, null", List.of('A', 'a', 'c', 'z'), () -> { s.insert('z'); s.insert('A'); s.insert(null); return s.inOrder(); });
~~~
~~~solution
import java.util.*;

class SortedCharSet {
    // Rep invariant: elts has no nulls, no duplicates, and is sorted in increasing order
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) {
        if (c == null) return;
        int i = 0;
        while (i < elts.size() && elts.get(i).compareTo(c) < 0) {
            i++;
        }
        if (i == elts.size() || !elts.get(i).equals(c)) {
            elts.add(i, c);
        }
        checkRep();
    }

    void delete(Character c) {
        elts.remove(c);
        checkRep();
    }

    boolean member(Character c) {
        return Collections.binarySearch(elts, c) >= 0;
    }

    /** returns: the members, in increasing order */
    List<Character> inOrder() {
        return new ArrayList<>(elts);
    }

    private void checkRep() {
        for (int i = 0; i < elts.size(); i++) {
            Character c = elts.get(i);
            if (c == null) throw new IllegalStateException("null in elts");
            if (elts.indexOf(c) != i) throw new IllegalStateException("duplicate " + c);
            if (i > 0 && elts.get(i - 1).compareTo(c) >= 0) throw new IllegalStateException("not sorted at " + i);
        }
    }
}
~~~
```

```quiz
C. The lecture's proof for `insert` starts: "Assume all three clauses hold on entry. When the loop ends, every element before i is < c, and elts[i] — if it exists — is ≥ c." Why can't `c` already be somewhere else in the list when `elts[i]` is not `c`?

- [x] Everything before `i` is less than `c`, and since the list is sorted with no duplicates, everything after `i` is greater than `elts[i]`, which is greater than `c`. So `c` could only have been at `i`.
- [ ] Because `insert` checked `elts.contains(c)` first. :: This `insert` never calls `contains`. The proof uses the sorted order instead, which is why it doesn't need to scan the whole list.
- [ ] Because the RI says there are no duplicates, so `c` can't be in the list. :: "No duplicates" says `c` appears at most once, not that it isn't there. Inserting an element that is already present would create the duplicate.
- [ ] It can be; the proof only covers the case where `c` is new. :: The proof covers every case. The sorted order is what rules out `c` being anywhere but `i`.

> The proof never looks at the whole list. It uses the RI it assumed on entry (sorted, no duplicates) to know where `c` must be if it is there at all. That is the payoff of assuming the RI: each method can rely on it.
```

## Writing and reading AFs

### From Lecture 10: Class Activity: CharSet ADT

"Write the abstraction function for the CharSet ADT implemented using 1. a List<Character> 2. a BitSet 3. a sorted List<Character> — the rep from last lecture's activity". The `BitSet` field is called `charPresence`.

```quiz
Which is the abstraction function for the `BitSet` rep?

- [x] `AF(s) = { (char) i | 0 <= i < s.charPresence.size() && s.charPresence.get(i) }`
- [ ] `AF(s) = s.charPresence` :: That is the rep itself, a row of bits. The abstract value is a set of characters.
- [ ] `AF(set) = the BitSet with bit i on for each character i in set` :: That goes from the abstract value to a rep, the wrong way. A creator builds such a rep, but the AF maps reps to values.
- [ ] `s.charPresence` is not null :: That is the BitSet rep's RI: which reps are legal, not what they mean.

> The AF reads the bits and gives the set: character `i` is in the set exactly when bit `i` is on. Like every AF, it starts from the rep.
```

```quiz
How does the AF for the sorted list compare with the AF for the unsorted list, `AF(s) = { s.elts.get(i) | 0 <= i < s.elts.size() }`?

- [x] It is exactly the same function.
- [ ] It must also say that the list is sorted. :: Being sorted is a rule about which reps are legal. That belongs in the RI, not in the AF.
- [ ] It is the reverse: it turns a set into the sorted list. :: The AF always goes from rep to abstract value. Order changes which lists are legal, not which way the AF goes.

> Lecture 10's answer: "exactly the same function as (1)". Both reps mean "the set of the list's elements". The only difference is which lists are legal, and that is the RI's job.
```

### From Lecture 10: are these injective?

```quiz
Which of the three `CharSet` reps have an injective AF (each set has exactly one legal rep)? Select all.

- [ ] The unsorted list :: `['a','b']` and `['b','a']` are two legal reps of the set `{a, b}`.
- [x] The sorted list
- [x] The `BitSet`

> Lecture 10's solution: the unsorted list is not injective, the sorted list is (the invariant leaves exactly one rep per set), and the `BitSet` is (one bit pattern per set). It adds that many-to-one is useful, because the client can't tell which rep you hold, and that the AF is a partial function, defined only on reps that satisfy the RI.
```

### From Lecture 10: PlayingCard

The rep is `int suit` (0 to 3, or 4 for the Joker) and `int rank` (1 to 13), with RI: `0 <= suit <= 4`, and when `0 <= suit <= 3`, `1 <= rank <= 13`. The AF: the card of rank `rank` in suit `suit`, or the Joker when `suit == JOKER`.

```quiz
From Lecture 10: What is the range (codomain) for the abstraction function for PlayingCard?

*The range is the set of values the AF gives back.*

- [x] All playing cards in a regular deck of cards, including Jokers
- [ ] ([0 .. 3] x [1 .. 13]) U ([4] x [Integer.MIN_VALUE .. Integer.MAX_VALUE]) :: That is a set of pairs of ints: the legal reps. They are where the AF starts (its domain), not what it gives back.
- [ ] All pairs of ints :: Pairs of ints are reps, and most of them are illegal. The AF gives cards.

> The AF goes from legal reps to abstract values. Its inputs are pairs of ints that satisfy the RI. Its outputs are cards. Mixing up those two sets is mixing up the direction of the AF.
```

### New: pick the AF

```quiz
A `Poly` stands for a polynomial such as 3 + 2x². Its rep is `List<Integer> coeffs`, where `coeffs.get(i)` is the number in front of xⁱ. So `[3, 0, 2]` stands for 3 + 2x². Which is the abstraction function?

- [x] `AF(r) = r.coeffs.get(0) + r.coeffs.get(1)·x + ... + r.coeffs.get(n-1)·xⁿ⁻¹`, where `n = r.coeffs.size()`
- [ ] `AF(r) = r.coeffs` :: That is a list of numbers, not a polynomial. `[3, 0, 2]` and `[3, 0, 2, 0]` are different lists, but the same polynomial.
- [ ] `AF(p) = the list of p's coefficients` :: That starts from the polynomial and gives a rep, the wrong way. Without more rules, a polynomial has many such lists (add zeros at the end).
- [ ] The last number in `coeffs` is not `0`. :: That is a possible RI clause (it would make the AF one-to-one). It says which reps are legal, not what they mean.

> The AF reads each slot as "this number times x to the power of its position" and adds them up. It is many-to-one unless the RI forbids zeros at the end.
```

## The map stored in two lists

### From Tutorial 6

Tutorial 6's map ADT (`IntegerToStringMap`, which maps `String` keys to `Integer` values) is stored in two lists, `keys` and `values`. The tutorial gives:

```text
The "intuitive" AF for the IntegerToStringMap:
    AF(keys, values) = { keys[i] ↦ values[i] | i ∈ [0, keys.size()-1] }

RI:
    this.keys.size() == this.values.size()
    new HashSet<>(this.keys).size() == this.keys.size()
    (There are other conditions too! - Can you think of more?)
```

"RI answers the question: What needs to be true of my concrete values so that my abstraction function is well-defined?"

```quiz
"There are other conditions too! - Can you think of more?" Which condition should you add?

- [x] `keys` and `values` are not null.
- [ ] `keys` is sorted. :: Nothing in the AF or the methods needs the keys in order. An RI should be no stronger than the code needs, or every `put` has extra work to do.
- [ ] Every value is greater than 0. :: The ADT lets a client `put` any `Integer`. The RI must allow every abstract value the ADT allows, so it can't forbid negative values.

> The first two clauses call `size()` on both lists, which only works if neither is null. Order and positive values would rule out reps (or values) the ADT needs, without helping the AF or the methods.
```

## From the textbook

The textbook's `TransitNetwork` is a set of stops and one-way connections between them, stored as a map from each stop to the set of stops it connects to:

```text
RI(r) is true exactly when:
1. r.outgoing is non-null;
2. every key, destination set, and destination is non-null;
3. every destination is also a key in r.outgoing; and
4. no key occurs in its own destination set.

AF(r) is the directed graph (V, E) where
V = r.outgoing.keySet(), and
E = { (from, to) | to is in r.outgoing.get(from) }.
```

### From the textbook: Evaluate candidate maps

"For each map, decide whether it satisfies the adjacency-map RI. For valid maps, state the graph produced by the AF."

```quiz
Which maps satisfy the RI? Select all.

- [x] `{ UBC -> {}, WESBROOK -> {} }`
- [ ] `{ UBC -> {WESBROOK} }` :: Clause 3: `WESBROOK` is a destination but not a key. The AF would have an edge to a stop that is not in the network.
- [ ] `{ UBC -> {UBC} }` :: Clause 4: `UBC` is in its own destination set. That is a connection from a stop to itself.
- [x] `{ UBC -> {WESBROOK}, WESBROOK -> {} }`

> The textbook asks you to "name the exact violated clause rather than saying only 'invalid.'" The first valid map is two stops with no connections. The last is two stops and one edge, from UBC to Wesbrook.
```

### From the textbook: Separate RI from postcondition

"A creator receives `{UBC, WESBROOK}` and returns the representation `{UBC -> {}, WESBROOK -> {}}`. Does the rep satisfy the RI? Does the result satisfy the creator's postcondition? Now answer both questions if it returns `{}`." (The postcondition says the result contains exactly the requested stops, with no connections.)

```quiz
Which statements are true? Select all.

- [x] `{UBC -> {}, WESBROOK -> {}}` satisfies the RI and the postcondition.
- [x] `{}` satisfies the RI.
- [ ] `{}` satisfies the postcondition. :: The AF of `{}` is the empty network, but the creator was asked for two stops.
- [ ] `{}` breaks the RI, because a network can't be empty. :: Nothing in the RI rules out an empty map. All four clauses are true of it.

> The empty map is a legal rep with the wrong abstract value. `checkRep` would pass, and the creator would still be wrong. That is the textbook's point: checking the RI says the rep is well formed, not that the operation produced the right value. Only a test of the result catches this.
```

### New, on the textbook's 6.8: Develop an RI systematically

The textbook's advice: an RI should make the AF meaningful, support the algorithms, coordinate fields that must agree, and rule out states that would make operations fail. And: "Do not include how the object arrived there", and an RI should be "strong enough for the implementation and no stronger than necessary".

```quiz
Which of these should **not** go in the network's RI? Select all.

- [x] Connections were added in feed order.
- [x] Every stop has at least one outgoing connection.
- [ ] Every destination is also a key. :: This makes the AF meaningful: without it, an edge could point at a stop that isn't in the network.
- [ ] A cached count of connections equals the number of stored connections. :: If the rep had such a cache, its fields would have to agree. Coordinating fields is one of the RI's jobs.

> "Added in feed order" is history, which the current rep can't check. "Every stop has an outgoing connection" is too strong: the textbook notes it "would make an isolated terminal stop impossible to represent", and the RI must permit every value the ADT allows.
```

### From the textbook: Place the checker

"Suppose a mutable network adds `removeStop`. During the method, it first removes the key and then removes incoming edges. The RI is temporarily false between those steps. Where should `checkRep` run? What must happen if an exception can escape from the middle?"

```quiz
Select every true statement.

- [x] `checkRep` runs at the end of `removeStop` (and, while debugging, at the start), not between the two steps.
- [x] If an exception can escape between the two steps, the method must not leave the object with the RI false: it should do anything that can fail before it changes the rep, or put the rep back before the exception leaves.
- [ ] `checkRep` should run between the two steps, to catch the bug early. :: The RI is false there by design. A check in the middle would fail on correct code.
- [ ] `removeStop` needs no `checkRep`, because it only removes things. :: It is a mutator. Removing the key without the incoming edges is exactly the kind of change that breaks clause 3.

> The RI only has to hold between calls, so the check goes at the ends of the method. An exception that escapes from the middle would hand the client an object with a broken rep, and every later call would start from a false RI.
```

## From LB6.2: SequenceToDnaMap

`DNA` is the class from Labs 2 and 3. It is **mutable**: `mutateCodon` changes a DNA object's sequence.

Consider the following code for a class called SequenceToDnaMap, which maps String representations of DNA sequences to objects of the DNA class from Labs 2 & 3.

```java
public class SequenceToDnaMap {

    private final List<String> keys = new ArrayList<>();
    private final List<DNA> values = new ArrayList<>();

    public SequenceToDnaMap() {

    }

    public void put(DNA dna) {
        if (!keys.contains(dna.sequence())) {
            this.keys.add(dna.sequence());
            this.values.add(dna);
        }
    }

    public Set<String> getSequenceSet() {
        return new HashSet<>(this.keys);
    }

    public Set<DNA> getDNASet() {
        return new HashSet<>(this.values);
    }

}
```

```quiz
Which of the following statements are true for SequenceToDnaMap? Select all possible options that apply.

- [x] The SequenceToDnaMap class is mutable.
- [ ] It is not possible to mutate the object referred to by this.values from outside the class by accessing only the object at the reference returned by getDNASet(). :: The new `HashSet` holds the same `DNA` objects as `values`. A client can call `mutateCodon` on one of them, and the rep changes: the `DNA` in `values` no longer has the sequence stored next to it in `keys`.
- [x] This SequenceToDnaMap class implementation has rep exposure.
- [ ] Since this.keys is final and Strings which are immutable, its reference can never change and the underlying object is immutable. :: `final` fixes the arrow, not the list. `put` adds to the list, so the list object is mutable even though its `String`s are not.
- [x] Since the this.keys field is final, its reference can never change.
- [x] It is not possible to mutate the object referred to by this.keys from outside the class by accessing only the object at the reference returned by getSequenceSet().

> `put` is a mutator, so the class is mutable. `getSequenceSet` copies the keys into a new set, and `String`s can't change, so `keys` is safe. `getDNASet` copies the set, but not the `DNA` objects inside it, and those are mutable: that is rep exposure. (The same is true of `put`, which keeps the caller's `DNA` object.) The class needs a rep invariant that ties the two lists together, such as `keys.get(i)` equals `values.get(i).sequence()`, and a client who mutates a `DNA` breaks it from outside.
```

Now, consider an updated version called SequenceToDnaMapV2.

```java
public class SequenceToDnaMapV2 {

    private final List<String> keys = new ArrayList<>();
    private final List<DNA> values = new ArrayList<>();

    public SequenceToDnaMapV2() {

    }

    public void put(DNA dna) {
        if (!keys.contains(dna.sequence())) {
            this.keys.add(dna.sequence());
            this.values.add(dna);
        }
    }

    public Set<String> getSequenceSet() {
        Set<String> retSet = new HashSet<>();
        for (String s: this.keys) {
            retSet.add(new String(s));
        }
        return retSet;
    }

    public Set<DNA> getDNASet() {
        Set<DNA> retSet = new HashSet<>();
        for (DNA d: this.values) {
            retSet.add(new DNA(d.sequence()));
        }
        return retSet;
    }

}
```

```quiz
Which of the following statements are true for SequenceToDnaMapV2? Select all possible options that apply.

- [x] It is not possible to mutate the object referred to by this.values from outside the class by accessing only the object at the reference returned by getDNASet().
- [x] It is not possible to mutate the object referred to by this.keys from outside the class by accessing only the object at the reference returned by getSequenceSet().
- [x] The SequenceToDnaMapV2 class is mutable.
- [x] This SequenceToDnaMapV2 class implementation has rep exposure.

> `getDNASet` now returns new `DNA` objects, so mutating them can't reach `values`. `getSequenceSet` was already safe (copying each `String` with `new String(s)` is harmless but unneeded, since strings are immutable). `put` still makes the class mutable. And `put` still stores the caller's own `DNA` object: the caller keeps an arrow to it, can call `mutateCodon` later, and so changes `values` from outside. The getters are fixed, but the way in is not. The fix is `this.values.add(new DNA(dna.sequence()));`.
```
