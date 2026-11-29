# Documenting an ADT, and the two obligations

By the end of this lesson you can write the three comments every ADT class carries (rep invariant, abstraction function, safety from rep exposure), and check that each operation does its two jobs: it keeps the RI true, and it does what its spec says through the AF.

## Step 1: Two jobs for every operation

Lecture 10 gives every operation two obligations:

1. **Keep the RI.** If the RI is true when the method starts, it is true when it ends.
2. **Meet the spec, through the AF.** The abstract value after the call is what the spec promises. For `insert(c)` on a `CharSet` that means `AF(after) = AF(before) ∪ {c}`: the set from before, plus `c`. An observer must return what its spec says about `AF(r)`: `member(c)` returns whether `c` is in `AF(r)`.

`checkRep` only tests job 1. An `insert` that does nothing passes it every time and fails job 2.

Lecture 10 has a sneakier example. The person who wrote `insert` decided to store every character **encrypted**: here, shifted one letter on, so `'a'` is stored as `'b'`. That changes the AF:

```java
// Rep invariant: elts has no nulls and no duplicates
// Abstraction function: AF(r) = { decrypt(d) | d is in r.elts }
//   (each character is stored encrypted: 'a' as 'b', 'b' as 'c', ...)

void insert(Character c) {
    Character cc = encrypt(c);
    if (!elts.contains(cc)) elts.add(cc);
}
boolean member(Character c) {
    return elts.contains(c);      // BUG
}
```

`member` changes nothing, so it keeps the RI. But it answers about the stored characters, not about `AF(r)`. After `insert('a')` the list is `['b']`, so `member('a')` says `false`. The AF comment is how the writer of `insert` tells the writer of `member` what the list means.

```quiz
Each method below is in the plain list `CharSet` (RI: `elts` has no nulls and no duplicates; AF: the set of characters in `elts`). Which ones keep the RI true but still break their spec? Select all.

- [x] `void insert(Character c) { }`
- [ ] `void insert(Character c) { elts.add(c); }` :: This one breaks the RI itself: inserting a character twice leaves a duplicate. That fails job 1, not just job 2.
- [x] `void delete(Character c) { elts.clear(); }`
- [x] `int size() { return elts.size() + 1; }`
- [ ] `void delete(Character c) { elts.remove(c); }` :: This is correct. The RI says there is at most one copy, so removing the first one removes `c` from the set.

> An empty `insert` leaves a legal list, but `c` is not in `AF(after)`. Clearing the list leaves a legal (empty) list, but removes other characters the spec says should stay. The `size` observer changes nothing, so the RI is safe, but its answer is not the size of `AF(r)`. `checkRep` would pass in all three cases.
```

```code
title: Answer through the AF
mode: class
hint: The list holds encrypted characters. To ask "is `c` in the set?", look for the stored form of `c`.
hint: The stored form of `c` is `encrypt(c)`. `delete` has the same problem as `member`.
hint: `return elts.contains(encrypt(c));` and `elts.remove(encrypt(c));`
`insert` is correct for this AF. Fix `member` and `delete` so they follow the AF too.

~~~starter
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    // Abstraction function: AF(r) = { decrypt(d) | d is in r.elts }
    //   (each character is stored encrypted: 'a' as 'b', 'b' as 'c', ...)
    private final List<Character> elts = new ArrayList<>();

    private static Character encrypt(Character c) {
        return (char) (c + 1);
    }

    private static Character decrypt(Character d) {
        return (char) (d - 1);
    }

    /** requires: c is not null */
    void insert(Character c) {
        Character cc = encrypt(c);
        if (!elts.contains(cc)) elts.add(cc);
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
~~~check
CharSet s = new CharSet();
s.insert('a');
s.insert('b');
Check.check("member('a') after insert a, b", true, () -> s.member('a'));
Check.check("member('c') after insert a, b", false, () -> s.member('c'));
Check.check("member('a') after delete('a')", false, () -> { s.delete('a'); return s.member('a'); });
Check.check("size() after delete('a')", 1, () -> s.size());
Check.check("member('b') after delete('a')", true, () -> s.member('b'));
~~~
~~~solution
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    // Abstraction function: AF(r) = { decrypt(d) | d is in r.elts }
    //   (each character is stored encrypted: 'a' as 'b', 'b' as 'c', ...)
    private final List<Character> elts = new ArrayList<>();

    private static Character encrypt(Character c) {
        return (char) (c + 1);
    }

    private static Character decrypt(Character d) {
        return (char) (d - 1);
    }

    /** requires: c is not null */
    void insert(Character c) {
        Character cc = encrypt(c);
        if (!elts.contains(cc)) elts.add(cc);
    }

    void delete(Character c) {
        elts.remove(encrypt(c));
    }

    boolean member(Character c) {
        return elts.contains(encrypt(c));
    }

    int size() {
        return elts.size();
    }
}
~~~
```

## Step 2: The comment block

Every ADT class carries three comments next to its fields, in the lecture's style:

```java
class TicketLine {
    private final List<String> people = new ArrayList<>();
    private int head = 0;

    // Rep invariant: people is not null, no name in people is null,
    //   and 0 <= head <= people.size()
    // Abstraction function: AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1],
    //   front first
    // Safety from rep exposure: both fields are private. people is final, and it never
    //   leaves the class: join stores only Strings, which are immutable, and no method
    //   returns people. head is an int, so it can only be copied out, never shared.
```

The third comment is new. It is an **argument**: a short reason why no client can reach the rep. Go through the fields one at a time and ask:

- Is it `private`? Is it `final`?
- Is its type mutable?
- Does any method take it from a client, or hand it to one? If so, is there a copy, or a read-only view?

All three comments are for the implementer, not the client. Lecture 10 says it plainly: neither the RI nor the AF is part of the ADT. A client reads only the specs. If you change the rep, these comments change, and the specs stay the same.

```quiz
A teammate adds this method to `TicketLine`:

~~~java
/** returns: everyone who has ever joined, served or not */
List<String> everyone() { return people; }
~~~

Which sentence of the safety argument is now false?

- [ ] "both fields are private" :: Still true. `private` hides the name `people`. It does not stop a method from handing out the list itself.
- [x] "it never leaves the class"
- [ ] "head is an int, so it can only be copied out" :: Still true. `everyone()` doesn't touch `head`.
- [ ] "Strings, which are immutable" :: Still true. The names can't change, but the list that holds them can.

> `everyone()` gives the client an arrow to `people`. The client could add a `null`, which breaks the RI, or remove names so that `head` points past the end. The argument was true before, and one new method made it false. Return `new ArrayList<>(people)` and the argument holds again.
```

A safety argument is only worth something if the code really does what it says. This one makes a promise the constructor doesn't keep.

```code
title: Make the safety argument true
mode: class
hint: Read the safety comment, then read the constructor. Which promise does the constructor break?
hint: The comment says the constructor copies the caller's list. Right now it stores the caller's list itself.
hint: `this.songs = new ArrayList<>(list);`
A `Setlist` is the songs for a concert, in order, with no song twice. Change the code (not the comment) so the safety argument is true.

~~~starter
import java.util.*;

class Setlist {
    // Rep invariant: songs has no nulls and no duplicates
    // Abstraction function: AF(r) = the songs in r.songs, in playing order
    // Safety from rep exposure: songs is private and final. The constructor copies
    //   the caller's list, so the caller holds no arrow to ours. songs() returns a
    //   read-only view. Strings are immutable.
    private final List<String> songs;

    /** requires: list has no nulls and no duplicates */
    Setlist(List<String> list) {
        this.songs = list;
        checkRep();
    }

    /** effects: adds song at the end, unless it is already in the setlist */
    void add(String song) {
        if (!songs.contains(song)) songs.add(song);
        checkRep();
    }

    List<String> songs() {
        return Collections.unmodifiableList(songs);
    }

    private void checkRep() {
        for (int i = 0; i < songs.size(); i++) {
            String s = songs.get(i);
            if (s == null) throw new IllegalStateException("null song");
            if (songs.indexOf(s) != i) throw new IllegalStateException("duplicate " + s);
        }
    }
}
~~~
~~~check
import java.util.*;
List<String> in = new ArrayList<>(List.of("Intro", "Hit"));
Setlist s = new Setlist(in);
in.add("Intro");
Check.check("the caller adds \"Intro\" to its own list, then the setlist's add(\"Encore\")", "no exception", () -> {
    try { s.add("Encore"); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("songs()", List.of("Intro", "Hit", "Encore"), () -> new ArrayList<>(s.songs()));
Check.check("songs() after the caller clears its own list", List.of("Intro", "Hit", "Encore"), () -> { in.clear(); return new ArrayList<>(s.songs()); });
~~~
~~~solution
import java.util.*;

class Setlist {
    // Rep invariant: songs has no nulls and no duplicates
    // Abstraction function: AF(r) = the songs in r.songs, in playing order
    // Safety from rep exposure: songs is private and final. The constructor copies
    //   the caller's list, so the caller holds no arrow to ours. songs() returns a
    //   read-only view. Strings are immutable.
    private final List<String> songs;

    /** requires: list has no nulls and no duplicates */
    Setlist(List<String> list) {
        this.songs = new ArrayList<>(list);
        checkRep();
    }

    /** effects: adds song at the end, unless it is already in the setlist */
    void add(String song) {
        if (!songs.contains(song)) songs.add(song);
        checkRep();
    }

    List<String> songs() {
        return Collections.unmodifiableList(songs);
    }

    private void checkRep() {
        for (int i = 0; i < songs.size(); i++) {
            String s = songs.get(i);
            if (s == null) throw new IllegalStateException("null song");
            if (songs.indexOf(s) != i) throw new IllegalStateException("duplicate " + s);
        }
    }
}
~~~
```

## Step 3: A worked example: PlayingCard

Lecture 10 documents a playing card, jokers included. Here is its rep (the full class also has a `toString`):

```java
/** A card in a standard deck of playing cards, including jokers. */
class PlayingCard {
    private int suit;     // CLUBS = 0, DIAMONDS = 1, HEARTS = 2, SPADES = 3, JOKER = 4
    private int rank;     // ACE = 1, 2 to 10, JACK = 11, QUEEN = 12, KING = 13

    /** Creates a Joker */
    public PlayingCard() { this.suit = JOKER; }

    public PlayingCard(int suit, int rank) { this.suit = suit; this.rank = rank; }
}
```

The lecture's RI and AF:

```java
// Rep invariant: 0 <= suit <= 4, and when 0 <= suit <= 3, then 1 <= rank <= 13
// Abstraction function: AF(c) = the card of rank c.rank in suit c.suit,
//   or the Joker when c.suit == JOKER
```

Three things to notice:

- The RI says **nothing** about `rank` for a Joker. The first constructor leaves `rank` at its default, `0`, and that is fine, because the AF ignores a Joker's rank.
- Nothing in the second constructor stops `new PlayingCard(7, 99)`, so the creator doesn't make the RI true. The lecture's fix is to check the arguments and throw `IllegalArgumentException`.
- That is a different exception from `checkRep`'s. `IllegalArgumentException` means "the **client** passed a bad argument". `IllegalStateException` from `checkRep` means "**my own code** built a bad rep".

```code
title: A creator that makes the RI true
mode: class
hint: Two things can be wrong: the suit is outside `0` to `4`, or the card is not a Joker and its rank is outside `1` to `13`.
hint: Throw before you set any field: `throw new IllegalArgumentException("...")`.
hint: `if (suit < CLUBS || suit > JOKER) throw ...;` then `if (suit != JOKER && (rank < ACE || rank > KING)) throw ...;`
Make the two-argument constructor throw `IllegalArgumentException` for any `(suit, rank)` that would break the RI. A `suit` of `JOKER` makes the Joker, whatever the rank, because the RI says nothing about a Joker's rank.

~~~starter
class PlayingCard {
    private static final int CLUBS = 0, DIAMONDS = 1, HEARTS = 2, SPADES = 3, JOKER = 4;
    private static final int ACE = 1, JACK = 11, QUEEN = 12, KING = 13;

    // Rep invariant: 0 <= suit <= 4, and when 0 <= suit <= 3, then 1 <= rank <= 13
    // Abstraction function: AF(c) = the card of rank c.rank in suit c.suit,
    //   or the Joker when c.suit == JOKER
    private int suit;
    private int rank;

    /** Creates a Joker */
    public PlayingCard() {
        this.suit = JOKER;
    }

    /** Creates the card of the given rank in the given suit.
     *  @throws IllegalArgumentException if (suit, rank) would break the rep invariant */
    public PlayingCard(int suit, int rank) {
        this.suit = suit;
        this.rank = rank;
    }
}
~~~
~~~check
String[] cases = {"2,12", "0,1", "3,13", "4,99", "7,99", "-1,5", "3,0", "3,14", "1,-4"};
String[] want = {"no exception", "no exception", "no exception", "no exception",
                 "IllegalArgumentException", "IllegalArgumentException", "IllegalArgumentException",
                 "IllegalArgumentException", "IllegalArgumentException"};
for (int k = 0; k < cases.length; k++) {
    String[] p = cases[k].split(",");
    int su = Integer.parseInt(p[0]), ra = Integer.parseInt(p[1]);
    Check.check("new PlayingCard(" + su + ", " + ra + ")", want[k], () -> {
        try { new PlayingCard(su, ra); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
    });
}
~~~
~~~solution
class PlayingCard {
    private static final int CLUBS = 0, DIAMONDS = 1, HEARTS = 2, SPADES = 3, JOKER = 4;
    private static final int ACE = 1, JACK = 11, QUEEN = 12, KING = 13;

    // Rep invariant: 0 <= suit <= 4, and when 0 <= suit <= 3, then 1 <= rank <= 13
    // Abstraction function: AF(c) = the card of rank c.rank in suit c.suit,
    //   or the Joker when c.suit == JOKER
    private int suit;
    private int rank;

    /** Creates a Joker */
    public PlayingCard() {
        this.suit = JOKER;
    }

    /** Creates the card of the given rank in the given suit.
     *  @throws IllegalArgumentException if (suit, rank) would break the rep invariant */
    public PlayingCard(int suit, int rank) {
        if (suit < CLUBS || suit > JOKER) {
            throw new IllegalArgumentException("no such suit: " + suit);
        }
        if (suit != JOKER && (rank < ACE || rank > KING)) {
            throw new IllegalArgumentException("no such rank: " + rank);
        }
        this.suit = suit;
        this.rank = rank;
    }
}
~~~
```

```quiz
From Lecture 10: What is the domain for the abstraction function for PlayingCard?

*The domain is the set of inputs the AF accepts.*

- [ ] All pairs of ints :: That includes `(7, 99)`, which is not any card. The AF says nothing about reps that break the RI.
- [x] All pairs of ints that satisfy the rep invariant
- [ ] [0 .. 4] x [1 .. 13] :: That leaves out legal Jokers such as `(4, 0)`, which is what `new PlayingCard()` makes. A Joker may have any rank.

> The AF is only defined where the RI holds, so its inputs are exactly the legal reps. Those are the pairs with suit 0 to 3 and rank 1 to 13, plus every pair with suit 4, whatever its rank.
```

## Step 4: A second rep for the same card

The rep is the implementer's choice, so here is another one (it is new, not from the lecture). Number the 52 normal cards `0` to `51`, clubs first, and use `52` for the Joker. One `int` does the whole job:

```java
// Rep invariant: 0 <= code <= 52
// Abstraction function: AF(c) = the Joker if c.code == 52; otherwise the card
//   in suit c.code / 13 with rank c.code % 13 + 1
private final int code;
```

| `code` | `code / 13` | `code % 13 + 1` | Card |
| --- | --- | --- | --- |
| `0` | 0 (clubs) | 1 | Ace of clubs |
| `12` | 0 (clubs) | 13 | King of clubs |
| `13` | 1 (diamonds) | 1 | Ace of diamonds |
| `51` | 3 (spades) | 13 | King of spades |
| `52` | | | Joker |

The ADT and its specs don't change, so clients don't change either. Only the RI and the AF do.

One more thing. The constructor gets a card (a suit and a rank) and must pick a rep for it. That is **not** the AF running backwards. A creator just builds one legal rep whose AF is the card it was asked for. Lecture 10 says this is why nobody needs a function going back: the operations build the objects.

```quiz
Compare the two reps: Lecture 10's `(suit, rank)` and the new `code`. Which statements are true? Select all.

- [x] The `(suit, rank)` rep is many-to-one: `(4, 0)` and `(4, 7)` are both the Joker.
- [x] The `code` rep is one-to-one: each card has exactly one legal code.
- [ ] `code = 60` is the Joker, since every code past the last card means the Joker. :: `60` breaks the RI (`code <= 52`), so the AF says nothing about it. It is not any card.
- [ ] Clients have to change their code when the class switches to the `code` rep. :: Clients only call the operations, and their specs are the same. That is representation independence.

> Lecture 10 asks whether the PlayingCard AF is *bijective* (a perfect one-to-one match between legal reps and cards), and answers false: every `(JOKER, r)` is the same Joker. The `code` rep has exactly one Joker, `52`, so it is one-to-one. Either way, only legal reps have a meaning.
```

```code
title: Build the code rep
mode: class
hint: In the constructor, the Joker gets `52`. Any other card gets `suit * 13 + (rank - 1)`.
hint: `suit()` is `JOKER` when `code == 52`, and otherwise `code / 13`. `rank()` is `code % 13 + 1`.
hint: Constructor: `if (suit == JOKER) { code = 52; } else { code = suit * 13 + (rank - 1); }`
Write the constructor so it picks the legal code for the card it is given, and write `suit()` and `rank()` from the AF.

~~~starter
class PlayingCard2 {
    private static final int JOKER = 4;

    // Rep invariant: 0 <= code <= 52
    // Abstraction function: AF(c) = the Joker if c.code == 52; otherwise the card
    //   in suit c.code / 13 with rank c.code % 13 + 1
    private final int code;

    /** requires: 0 <= suit <= 4, and if suit is not JOKER then 1 <= rank <= 13 */
    PlayingCard2(int suit, int rank) {
        code = 0;
    }

    /** returns: the suit, 0 to 3, or JOKER for the Joker */
    int suit() {
        return code;
    }

    /** requires: this card is not the Joker.  returns: the rank, 1 to 13 */
    int rank() {
        return code;
    }
}
~~~
~~~check
int[][] cards = {{0, 1}, {0, 13}, {1, 1}, {2, 12}, {3, 13}};
for (int[] c : cards) {
    Check.check("new PlayingCard2(" + c[0] + ", " + c[1] + "): suit() and rank()", c[0] + " " + c[1], () -> {
        PlayingCard2 p = new PlayingCard2(c[0], c[1]);
        return p.suit() + " " + p.rank();
    });
}
Check.check("new PlayingCard2(4, 0).suit()", 4, () -> new PlayingCard2(4, 0).suit());
Check.check("new PlayingCard2(4, 7).suit()", 4, () -> new PlayingCard2(4, 7).suit());
~~~
~~~solution
class PlayingCard2 {
    private static final int JOKER = 4;

    // Rep invariant: 0 <= code <= 52
    // Abstraction function: AF(c) = the Joker if c.code == 52; otherwise the card
    //   in suit c.code / 13 with rank c.code % 13 + 1
    private final int code;

    /** requires: 0 <= suit <= 4, and if suit is not JOKER then 1 <= rank <= 13 */
    PlayingCard2(int suit, int rank) {
        if (suit == JOKER) {
            code = 52;
        } else {
            code = suit * 13 + (rank - 1);
        }
    }

    /** returns: the suit, 0 to 3, or JOKER for the Joker */
    int suit() {
        if (code == 52) {
            return JOKER;
        }
        return code / 13;
    }

    /** requires: this card is not the Joker.  returns: the rank, 1 to 13 */
    int rank() {
        return code % 13 + 1;
    }
}
~~~
```

## Step 5: Put it together: the Pantry

A `Pantry` counts the food you have: "eggs: 1, milk: 4". It stores two lists that line up, like the `Roster`:

```text
names: [eggs, milk]
qty:   [1,    4   ]
```

Here is its comment block. The stub in the exercise has the same rules in its Javadoc.

```java
// Rep invariant: names and qty are not null and have the same size; no name is null;
//   names are in strictly increasing order (by compareTo); every qty is > 0.
// Abstraction function: AF(r) = the map that sends r.names.get(i) to r.qty.get(i),
//   for every i. A name that is not in names has count 0.
// Safety from rep exposure: both lists are private and final, and no method returns
//   them. Strings and Integers are immutable.
```

"Strictly increasing" means each name comes after the one before it, alphabetically, with no repeats. So `count` may stop looking once it passes where the name would be. A missing item is never stored with count `0`. It is simply not in the lists.

Here are the two jobs for `add(item, n)`:

1. **Keep the RI.** Either add `n` to an existing row, or insert a new row in the right place, in both lists at the same position.
2. **Meet the spec through the AF.** The map after the call is the map from before, with `item`'s count raised by `n`.

Now write the whole class. In the exercise, `checkRep` is `public` and there is a test-only constructor that builds a raw rep without checking it, so the tests can hand your `checkRep` illegal reps. A `null` name must make `checkRep` throw `IllegalStateException`, not crash with a `NullPointerException`.

```exercise
title: A pantry with a written RI
file: src/main/java/practice/adts/Pantry.java
smoke: practice.adts.PantrySmokeTest
grade: practice.adts.PantryGradeTest
solution: solutions/Pantry.java
```

## Recap

- Every operation has two jobs: keep the RI true, and meet its spec through the AF. `checkRep` only tests the first.
- Observers must answer about `AF(r)`. The AF comment is how one implementer tells another what the fields mean.
- Every ADT class carries three comments: the rep invariant, the abstraction function, and the safety-from-rep-exposure argument. They are for implementers, and they change when the rep changes.
- A safety argument goes field by field: private? final? mutable? does it ever come in from, or go out to, a client without a copy?
- One ADT can have many reps, each with its own RI and AF. A creator builds one legal rep for the value it is asked for. That is not the AF running backwards.
