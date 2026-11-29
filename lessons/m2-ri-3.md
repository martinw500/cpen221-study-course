# The abstraction function

By the end of this lesson you can write an abstraction function (AF): the rule that says which abstract value each legal rep stands for. You will also see that many reps can stand for one value, and that an illegal rep stands for nothing.

## Step 1: From a rep to the value it stands for

The rep invariant says which reps are **legal**. It says nothing about what a legal rep **means**. That is the job of the **abstraction function**.

Picture two collections of things:

- **Reps**: every value the fields could hold. For a `CharSet` stored as a list, that is every `List<Character>`.
- **Abstract values**: every value a client thinks about. For a `CharSet`, that is every set of characters.

The AF takes a legal rep and gives the abstract value it stands for. The arrows go **from reps to abstract values**:

```text
   reps (lists)                 abstract values (sets)

   ['a', 'b']   ---------+
                         +--->  {a, b}
   ['b', 'a']   ---------+

   []           ------------->  { }

   ['a', 'a']      (breaks the RI: no arrow)
```

You write the AF as a comment next to the RI, in terms of the fields. Lecture 10 says it in words: "set of Characters contained in s.elts". As a comment:

```java
// Rep invariant: elts has no nulls and no duplicates
// Abstraction function: AF(r) = the set of characters in r.elts
private final List<Character> elts = new ArrayList<>();
```

Why only one way? From a list you can always say which set it means. From the set `{a, b}` you can't say which list holds it: `['a', 'b']` or `['b', 'a']`? A function must give one answer, so nothing goes back the other way.

Here is a rep where the meaning is less obvious. A `TicketLine` is a line of people waiting. `join(name)` adds someone at the back, and `serve()` takes the person at the front out of the line. To make `serve` fast, the class never deletes anyone. It keeps everyone in a list, plus an index `head`, and `serve` just moves `head` forward. Everyone before `head` has already been served.

```text
people = [Ann, Bo, Cy]     head = 1
          ^^^  ^^^^^^
       served  still in line

AF = the line Bo, Cy (Bo at the front)
```

```quiz
Which sentence describes the abstraction function of a `CharSet` stored as a list?

- [ ] It takes a set and gives the list that stores it. :: That is the wrong direction. The set `{a, b}` is stored by both `['a', 'b']` and `['b', 'a']`, so "the list that stores it" has no single answer.
- [x] It takes a legal list and gives the set of characters it stands for.
- [ ] It takes a list and says whether that list is legal. :: That is the rep invariant: a yes/no question about the rep. The AF answers a different question: what does this legal rep mean?
- [ ] It takes a set and says whether it has duplicates. :: A set never has duplicates. The AF starts from a rep, not from an abstract value.

> The AF goes from the rep to the abstract value: every legal list gives exactly one set. The RI and the AF are both about the rep, but they ask different things. The RI asks "is this rep legal?" and the AF asks "what does this legal rep mean?".
```

The AF is usually a description, not Java code. For practice, you can write one as a method. Here a `List<String>` stands for the abstract line, front first.

```code
title: The TicketLine AF as a method
hint: Only the people from position `head` to the end are still in the line.
hint: Make a new empty list, then loop `i` from `head` up to `people.size() - 1`, adding each `people.get(i)`.
hint: `List<String> line = new ArrayList<>(); for (int i = head; i < people.size(); i++) line.add(people.get(i)); return line;`
Write `static List<String> af(List<String> people, int head)`. It returns the people still in the line, front first. You may assume the rep is legal (`0 <= head <= people.size()`).

For example, `af([Ann, Bo, Cy], 1)` is `[Bo, Cy]`.

~~~starter
import java.util.*;

static List<String> af(List<String> people, int head) {
    return people;
}
~~~
~~~check
import java.util.*;
Check.check("af([Ann, Bo, Cy], 1)", List.of("Bo", "Cy"), () -> af(List.of("Ann", "Bo", "Cy"), 1));
Check.check("af([Bo, Cy], 0)", List.of("Bo", "Cy"), () -> af(List.of("Bo", "Cy"), 0));
Check.check("af([Ann], 1)", List.of(), () -> af(List.of("Ann"), 1));
Check.check("af([], 0)", List.of(), () -> af(List.of(), 0));
~~~
~~~solution
import java.util.*;

static List<String> af(List<String> people, int head) {
    List<String> line = new ArrayList<>();
    for (int i = head; i < people.size(); i++) {
        line.add(people.get(i));
    }
    return line;
}
~~~
```

## Step 2: Many reps, one value

Your `af` gave `[Bo, Cy]` for two different reps: `([Ann, Bo, Cy], head 1)` and `([Bo, Cy], head 0)`. So does `([Zed, Bo, Cy], head 1)`. Many arrows can land on the same abstract value. The AF is **many-to-one**.

That is normal, and it is useful. A client sees only abstract values, through the operations, so it can't tell those reps apart. That is what lets the implementer pick a rep that makes `serve` fast.

When each abstract value has **exactly one** legal rep, the AF is **one-to-one** (the lecture's word is *injective*). Often the RI decides this. If `CharSet`'s RI also said "`elts` is sorted", then `['b', 'a']` would be illegal, and `{a, b}` would have one legal rep, `['a', 'b']`.

Many-to-one has one big consequence. To ask "do these two objects stand for the same value?", compare what the AF gives, **not the fields**. `['a', 'b']` and `['b', 'a']` are different lists but the same set.

```quiz
Which of these reps have a one-to-one AF (each abstract value has exactly one legal rep)? Select all.

- [x] A time of day stored as `hours` and `minutes`, RI: `0 <= hours <= 23` and `0 <= minutes <= 59`
- [x] A time of day stored as one `int minutesSinceMidnight`, RI: `0 <= minutesSinceMidnight <= 1439`
- [ ] A `TicketLine` stored as `people` and `head` :: `([Ann, Bo, Cy], 1)` and `([Bo, Cy], 0)` are both the line Bo, Cy. The served people at the start of the list don't change the value.
- [ ] A `CharSet` stored as a `String`, RI: no character appears twice :: `"ab"` and `"ba"` are both the set `{a, b}`. The RI rules out repeats, but not a different order.

> For the two clocks, 9:05 can only be stored one way: `hours = 9, minutes = 5`, or `545`. The line and the string set both have extra freedom in the rep (served people, order of characters) that the abstract value ignores. Extra freedom in the rep means many-to-one.
```

```code
title: Same set, different strings?
hint: `a.equals(b)` compares the reps. `"ab"` and `"ba"` are different strings but the same set.
hint: Since neither string repeats a character, they hold the same set exactly when they have the same length and every character of `a` is somewhere in `b`.
hint: If the lengths differ, return `false`. Then loop over `a.toCharArray()`: if `b.indexOf(ch) < 0`, return `false`. After the loop, return `true`.
A `CharSet` is stored as a `String` with RI: no character appears twice. Write `static boolean sameSet(String a, String b)`: `true` when the two reps stand for the same set. You may assume both follow the RI.

~~~starter
static boolean sameSet(String a, String b) {
    return a.equals(b);
}
~~~
~~~check
Check.check("sameSet(\"ab\", \"ba\")", true, () -> sameSet("ab", "ba"));
Check.check("sameSet(\"abc\", \"cab\")", true, () -> sameSet("abc", "cab"));
Check.check("sameSet(\"ab\", \"abc\")", false, () -> sameSet("ab", "abc"));
Check.check("sameSet(\"ab\", \"ac\")", false, () -> sameSet("ab", "ac"));
Check.check("sameSet(\"\", \"\")", true, () -> sameSet("", ""));
~~~
~~~solution
static boolean sameSet(String a, String b) {
    if (a.length() != b.length()) {
        return false;
    }
    for (char ch : a.toCharArray()) {
        if (b.indexOf(ch) < 0) {
            return false;
        }
    }
    return true;
}
~~~
```

## Step 3: An illegal rep stands for nothing

The AF is only defined for reps where the RI is true. Lecture 10 calls it a *partial* function: some reps have no arrow at all.

Take `['a', 'a']` for a `CharSet`. It is tempting to say "that's just the set `{a}`". It isn't. It breaks the RI, so it is **not a `CharSet` value at all**. If your object ever holds it, a bug has already happened. The AF doesn't have to say anything about it.

The `TicketLine` makes this clearer. What line does `people = [Ann, Bo, Cy], head = 4` stand for? "The people from position 4 on" makes no sense when the last position is 2. So the RI rules it out:

```java
// Rep invariant: people is not null, no name in people is null,
//   and 0 <= head <= people.size()
// Abstraction function: AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1],
//   front first
```

Notice `head == people.size()` is allowed: everyone has been served, and the line is empty.

The two rules work as a pair. Tutorial 6 says the RI answers this question: "What needs to be true of my concrete values so that my abstraction function is well-defined?" (Concrete values are the fields. Well-defined means the AF gives exactly one abstract value.) The RI keeps out the reps where the AF would be meaningless (and the ones the methods can't handle). The AF then only has to describe the legal ones.

```quiz
A `TicketLine` has `people = [Ann, Bo, Cy]` and `head = 4`. Which abstract value does it stand for?

- [ ] The empty line, since nobody is left after position 4 :: That treats the rep as if it were legal. It is not: `head` can be at most `people.size()`, which is 3.
- [ ] The line with just Cy, since he is the last person :: There is no rule that turns a bad `head` into the last person. Making one up hides the bug.
- [ ] The line Ann, Bo, Cy, since all three are in the list :: The people before `head` are the served ones. The list alone is not the line.
- [x] None: the rep breaks the RI, so the AF says nothing about it.

> `head = 4` is outside `0 <= head <= 3`, so the rep is illegal. The AF is only defined on legal reps, so this rep is not any line. A real `TicketLine` that ends up here has a bug in some method, and `checkRep` should catch it.
```

```code
title: The RI that makes the AF make sense
hint: Check `people == null` first, so you never call a method on `null`.
hint: `people.contains(null)` tells you if some name is `null`.
hint: `head` must satisfy `0 <= head && head <= people.size()`.
Write `static boolean repOk(List<String> people, int head)` for the `TicketLine` RI above. It returns `true` when the rep is legal, so the AF gives a line for it.

~~~starter
import java.util.*;

static boolean repOk(List<String> people, int head) {
    return true;
}
~~~
~~~check
import java.util.*;
List<String> abc = new ArrayList<>(List.of("Ann", "Bo", "Cy"));
Check.check("repOk([Ann, Bo, Cy], 1)", true, () -> repOk(abc, 1));
Check.check("repOk([Ann, Bo, Cy], 3), the empty line", true, () -> repOk(abc, 3));
Check.check("repOk([Ann, Bo, Cy], 4)", false, () -> repOk(abc, 4));
Check.check("repOk([Ann, Bo, Cy], -1)", false, () -> repOk(abc, -1));
Check.check("repOk(null, 0)", false, () -> repOk(null, 0));
Check.check("repOk([Ann, null], 0)", false, () -> repOk(Arrays.asList("Ann", null), 0));
~~~
~~~solution
import java.util.*;

static boolean repOk(List<String> people, int head) {
    if (people == null) {
        return false;
    }
    if (people.contains(null)) {
        return false;
    }
    return 0 <= head && head <= people.size();
}
~~~
```

## Step 4: Writing the AF, and observers that follow it

An AF is written in terms of the fields. The textbook says it "must be precise enough to settle every public observation". In plain words: from the AF alone, you can answer every question a client could ask about the object.

| AF for `TicketLine` | Good enough? |
| --- | --- |
| `AF(r) = r.people` | No. That includes the people already served. |
| `AF(r) = the people in the line` | No. Which people? In what order? Who is at the front? |
| `AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1], front first` | Yes. |

Lecture 10 writes the `CharSet` AF with a formula, `AF(r) = { r.elts.get(i) | 0 <= i < r.elts.size() }`, which reads "the set of every element of `elts`". Words or a formula are both fine, as long as they are exact.

Every observer must answer **about the abstract value**, as the AF defines it. For `TicketLine`, `size()` is the number of people in the line, which is not `people.size()`.

```quiz
A `Wallet` stands for an amount of money. Its rep is `List<Integer> coins`, the value of each coin in cents. Which is the abstraction function?

- [x] `AF(r) = the sum of the numbers in r.coins, in cents`
- [ ] `AF(r) = r.coins` :: That is a list of coins, not an amount. Under it, `[25, 10]` and `[10, 25]` would be different values, but both are 35 cents.
- [ ] `AF(amount) = a list of coins that adds up to amount` :: That runs from the abstract value to a rep, the wrong way. And there are many such lists, so it isn't even one answer.
- [ ] Every number in `r.coins` is greater than 0. :: That is a rule about which reps are legal: part of the RI, not the AF.

> The AF takes the rep and gives the value it stands for: here, the total. It is many-to-one (`[25, 10]` and `[10, 25]` are both 35 cents). The rule about positive coins says which reps are legal, which is the RI's job.
```

```code
title: Observers that follow the AF
mode: class
hint: The line is the people from `head` to the end of the list, not the whole list.
hint: The number of people in the line is the number of positions from `head` up to `people.size() - 1`.
hint: `return people.size() - head;` and `return people.get(head);`
Fix `size()` and `front()` so they answer about the line the AF describes, not about the list.

~~~starter
import java.util.*;

class TicketLine {
    // Rep invariant: people is not null, no name in people is null,
    //   and 0 <= head <= people.size()
    // Abstraction function: AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1],
    //   front first
    private final List<String> people = new ArrayList<>();
    private int head = 0;

    /** requires: name is not null.  effects: name joins the back of the line. */
    void join(String name) {
        people.add(name);
    }

    /** requires: the line is not empty.  effects: the person at the front leaves the line. */
    void serve() {
        head++;
    }

    /** returns: how many people are in the line */
    int size() {
        return people.size();
    }

    /** requires: the line is not empty.  returns: the person at the front of the line */
    String front() {
        return people.get(0);
    }
}
~~~
~~~check
TicketLine t = new TicketLine();
t.join("Ann");
t.join("Bo");
t.join("Cy");
Check.check("size() after join Ann, Bo, Cy", 3, () -> t.size());
Check.check("front() then", "Ann", () -> t.front());
Check.check("size() after serve()", 2, () -> { t.serve(); return t.size(); });
Check.check("front() after serve()", "Bo", () -> t.front());
Check.check("size() after two more serve() calls", 0, () -> { t.serve(); t.serve(); return t.size(); });
~~~
~~~solution
import java.util.*;

class TicketLine {
    // Rep invariant: people is not null, no name in people is null,
    //   and 0 <= head <= people.size()
    // Abstraction function: AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1],
    //   front first
    private final List<String> people = new ArrayList<>();
    private int head = 0;

    /** requires: name is not null.  effects: name joins the back of the line. */
    void join(String name) {
        people.add(name);
    }

    /** requires: the line is not empty.  effects: the person at the front leaves the line. */
    void serve() {
        head++;
    }

    /** returns: how many people are in the line */
    int size() {
        return people.size() - head;
    }

    /** requires: the line is not empty.  returns: the person at the front of the line */
    String front() {
        return people.get(head);
    }
}
~~~
```

## Step 5: Put it together: toString shows the abstract value

Lecture 10 points out that a printed form of the abstract value is a great help when you debug. In Java that is `toString()`, the method `println` calls to turn an object into text.

A good `toString` prints **AF(r)**, not the fields. Then two objects with the same abstract value print the same thing, even when their reps differ:

```text
rep: people = [Ann, Bo, Cy], head = 1

toString that prints the fields:          people=[Ann, Bo, Cy], head=1
toString that prints the abstract value:  [Bo, Cy]
```

The first one shows the served Ann and the index, which a client knows nothing about. Another line holding just `[Bo, Cy]` with `head = 0` would print differently, though it is the same line.

`toString` must be `public`, because it replaces a `public` method every object already has.

```quiz
Line A: `join("Ann"); join("Bo"); join("Cy"); serve();`. Line B: `join("Bo"); join("Cy");`. Which statement is true?

- [ ] They have the same rep. :: A's list still holds Ann, and its `head` is 1. B's list is `[Bo, Cy]` with `head` 0.
- [ ] They have different abstract values, because A's list has three names. :: The AF ignores the people before `head`. Both lines are Bo, Cy.
- [ ] Line A breaks the RI, because Ann is still in the list. :: `head = 1` is between 0 and 3, and no name is null. Served people staying in the list is exactly what this rep allows.
- [x] Different reps, same abstract value, so their `toString()` should print the same thing.

> The AF maps both reps to the line Bo, Cy. A client can't tell them apart with any operation, so `toString`, which shows the abstract value, must not tell them apart either.
```

```code
title: toString prints the line
mode: class
hint: Build the text from the people still in the line, from `head` to the end, not from the fields.
hint: One way: copy those people into a new `ArrayList<String>`, then return that list's own `toString()`, which looks like `[Bo, Cy]`.
hint: `List<String> line = new ArrayList<>(); for (int i = head; i < people.size(); i++) line.add(people.get(i)); return line.toString();`
Write `toString()` so it prints the line the AF gives, front first, like `[Bo, Cy]`. The empty line prints `[]`.

~~~starter
import java.util.*;

class TicketLine {
    // Rep invariant: people is not null, no name in people is null,
    //   and 0 <= head <= people.size()
    // Abstraction function: AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1],
    //   front first
    private final List<String> people = new ArrayList<>();
    private int head = 0;

    /** requires: name is not null.  effects: name joins the back of the line. */
    void join(String name) {
        people.add(name);
    }

    /** requires: the line is not empty.  effects: the person at the front leaves the line. */
    void serve() {
        head++;
    }

    @Override
    public String toString() {
        return "people=" + people + ", head=" + head;
    }
}
~~~
~~~check
TicketLine lineA = new TicketLine();
lineA.join("Ann");
lineA.join("Bo");
lineA.join("Cy");
lineA.serve();
TicketLine lineB = new TicketLine();
lineB.join("Bo");
lineB.join("Cy");
Check.check("line A (joined Ann, Bo, Cy, then served once)", "[Bo, Cy]", () -> lineA.toString());
Check.check("line B (joined Bo, Cy)", "[Bo, Cy]", () -> lineB.toString());
Check.check("A and B print the same", true, () -> lineA.toString().equals(lineB.toString()));
Check.check("a new line", "[]", () -> new TicketLine().toString());
Check.check("line A after two more serve() calls", "[]", () -> { lineA.serve(); lineA.serve(); return lineA.toString(); });
~~~
~~~solution
import java.util.*;

class TicketLine {
    // Rep invariant: people is not null, no name in people is null,
    //   and 0 <= head <= people.size()
    // Abstraction function: AF(r) = the line r.people[r.head], ..., r.people[r.people.size()-1],
    //   front first
    private final List<String> people = new ArrayList<>();
    private int head = 0;

    /** requires: name is not null.  effects: name joins the back of the line. */
    void join(String name) {
        people.add(name);
    }

    /** requires: the line is not empty.  effects: the person at the front leaves the line. */
    void serve() {
        head++;
    }

    @Override
    public String toString() {
        List<String> line = new ArrayList<>();
        for (int i = head; i < people.size(); i++) {
            line.add(people.get(i));
        }
        return line.toString();
    }
}
~~~
```

## Recap

- The **abstraction function** (AF) maps each legal rep to the abstract value it stands for. Write it as a comment next to the RI: `// Abstraction function: AF(r) = ...`.
- It goes one way only, from rep to abstract value. Many reps can stand for the same value, so there is no single way back.
- An AF is **many-to-one** when several reps mean one value, and **one-to-one** when each value has exactly one legal rep. To ask "same value?", compare what the AF gives, never the fields.
- The AF is defined only where the RI holds. An illegal rep is not "almost" some value. It stands for nothing, and it means a bug has happened.
- Observers and `toString()` must answer about AF(r), not about the raw fields.
