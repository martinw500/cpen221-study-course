# Course practice: abstract data types

This page collects official course questions about ADTs, in the course's own words (lightly trimmed), with an explanation for each. Every question is labelled with where it comes from. It ends with the ProbableGroup exercise, a full ADT to write. Use it after the three lessons of this unit.

## Classifying operations

### From PR2.5 (Part 1)

Here is a `Leaderboard` class. Its rep invariant (a rule about its fields) is used in Part 2, which comes in the next unit. For now, skip it and do Part 1.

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

Part 1. Classify each operation. An operation that modifies the object is a mutator, whatever it returns.

```quiz
Which operations of `Leaderboard` are mutators? Select all.

- [x] `add`
- [ ] `leader` :: It only reads the first name. Nothing changes, so it is an observer.
- [x] `addPoints`
- [x] `dropLast`
- [ ] `top` :: It builds a new leaderboard and leaves this one as it was. That makes it a producer.
- [ ] `Leaderboard()` :: It makes a new, empty leaderboard from nothing. That is a creator.

> `add`, `addPoints` and `dropLast` all change the object they are called on. `dropLast` also returns a name, but a change makes it a mutator whatever it returns.
```

```quiz
What kind of operation is `top(int k)`?

= producer
hint: It takes a `Leaderboard` and gives back a different, new `Leaderboard`.
> `top` takes this leaderboard (and a number) and returns a new `Leaderboard`. It does not change the original. A producer makes a new object of the type from an old one.
```

## From LB5.2.1: the JobManager ADT

A `JobManager` manages jobs numbered `1` to `n` and a pool of robots that do them. Its operations, trimmed from the lab:

| Operation | What it does |
| --- | --- |
| `JobManager(int n)` | Creates a manager with `n` unassigned jobs. |
| `addRobot(Robot robot)` | Adds a robot to the pool. |
| `removeRobot(Robot robot)` | Removes a robot from the pool. Its jobs become unassigned. |
| `assignJobs(Robot robot, int jobId)` | Assigns every unassigned job with ID at most `jobId` to `robot`. |
| `getRobot(int jobId)` | Returns the robot responsible for that job. |
| `sameAs(JobManager o)` | Says whether two managers are observationally identical. |

Based on the description of the JobManager ADT, and a general understanding of ADTs, answer the following questions.

```quiz
Which of the operations in the JobManager ADT are mutators? Select all.

- [ ] `getRobot` :: It looks up which robot has a job and changes nothing.
- [ ] `sameAs` :: It compares two managers and answers true or false. Nothing changes.
- [x] `assignJobs`
- [x] `removeRobot`

> `assignJobs` and `removeRobot` change which jobs belong to which robot. `getRobot` and `sameAs` only report.
```

```quiz
Which of the operations in the JobManager ADT are observers? Select all.

- [ ] `JobManager` (the constructor) :: It takes no manager and makes one. That is a creator.
- [x] `getRobot`
- [ ] `assignJobs` :: It changes the manager, so it is a mutator.
- [x] `sameAs`

> An observer takes the manager and returns information (a robot, a `boolean`) without changing it.
```

A **copy constructor** is a constructor that takes an object of the same class and builds a new object with the same value, such as `new JobManager(other)`.

```quiz
A copy constructor, like in C++, is a ...

- [ ] observer :: It does not just report on `other`: it gives back a whole new object of the type.
- [ ] mutator :: It leaves `other` as it was. Nothing existing is changed.
- [ ] creator :: Lecture 8 says a creator may take arguments, "but not of the same type being created". A copy constructor takes exactly that.
- [x] producer

> A producer makes a new object of the type from an existing one. A copy constructor takes a `JobManager` and returns a new `JobManager`, so it is a producer, even though Java writes it as a constructor. What matters is what it takes and gives back, not its syntax.
```

### From LB5.2.1: the ComplexNumber

```java
/* This class represents a complex number
   whose value is this.real() + i * this.imaginary() */
public class ComplexNumber {
  public double realComponent;
  public double imaginaryComponent;
  private double magnitude;

  public ComplexNumber(double realComponent, double imaginaryComponent) {
    this.realComponent = realComponent;
    this.imaginaryComponent = imaginaryComponent;
    this.computeMagnitude();
  }
  private void computeMagnitude() {
    magnitude = Math.sqrt(realComponent * realComponent + imaginaryComponent * imaginaryComponent);
  }
  public double getMagnitude() { return magnitude; }
  // and other methods
}
```

```quiz
Which of the following statements are true? Select all.

- [x] The representation of ComplexNumber uses three doubles, one for the realPart, one for the imaginary part, and one for the magnitude.
- [x] This implementation has representation exposure.
- [ ] The best way to represent a ComplexNumber is to use a double for the real component and a double for the imaginary component. :: There is no single best rep. A magnitude and an angle would make multiplying two complex numbers cheaper, for example. The choice depends on which operations clients use most, and clients never see it.
- [ ] The representation of ComplexNumber uses two doubles, one for the realPart and one for the imaginary part. :: The rep is all the fields. `magnitude` is a field too, so the rep has three doubles, even though the abstract value needs only two.

> The rep is the list of fields: `realComponent`, `imaginaryComponent` and `magnitude`. The first two are `public`, so a client can write `c.realComponent = 5` and leave `magnitude` out of date. That is rep exposure. Which rep is "best" depends on how the type is used, as Lecture 8's "Choosing a Rep" activity shows next.
```

## From Lecture 8: choosing a rep

The lecture's class activity asks: "For the CharSet ADT, what are some of the possible representations you can choose? What're their pros and cons w.r.p. to the operations they support?" Its answer names two: a `List<Character>`, or a `BitSet` where a 1 in position `i` means character `i` is present.

```quiz
A new question on that activity: for a `CharSet` of `Character`s, which statements about the two lecture reps are true? Select all.

- [x] A `List<Character>` is simple, but `member` has to scan the list.
- [x] A `BitSet` (one on/off bit per possible character number) makes `member`, `insert` and `delete` one step each.
- [ ] A client of a `BitSet` rep must know that bit `i` stands for character number `i`. :: That is the rep's business. The client sees only `insert`, `delete`, `member` and `size`.
- [ ] With a `List` rep, `size()` must scan the list. :: `size()` returns `elts.size()`, which is one step.

> The two reps give the same abstract behaviour. They differ in cost: the list scans, the bit set jumps straight to one bit. Which is better depends on how the set is used. The client never sees the difference.
```

The lecture's `BitSet` rep, rebuilt as a task. A `BitSet` is a long row of on/off bits, numbered from `0`. These methods help:

- `bits.set(i)` turns bit `i` on, and `bits.clear(i)` turns it off.
- `bits.get(i)` says whether bit `i` is on.
- `bits.cardinality()` counts the bits that are on.

```code
title: CharSet with a BitSet
mode: class
hint: The rep is `private final BitSet bits = new BitSet();`. A character's bit number is the character itself used as a number.
hint: `bits.set(c)` works when `c` is a `Character`: Java turns it into its number.
hint: `insert` is `bits.set(c)`, `delete` is `bits.clear(c)`, `member` is `bits.get(c)`, and `size()` is `bits.cardinality()`.
Write `CharSet` using a `BitSet` as the rep. (From Lecture 8.)

~~~starter
import java.util.BitSet;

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
s.insert('a');
s.insert('z');
s.insert('a');
Check.check("size() after inserting a, z, a", 2, () -> s.size());
Check.check("member('z')", true, () -> s.member('z'));
Check.check("member('b')", false, () -> s.member('b'));
s.delete('a');
Check.check("member('a') after delete", false, () -> s.member('a'));
Check.check("size() after delete", 1, () -> s.size());
~~~
~~~solution
import java.util.BitSet;

class CharSet {
    private final BitSet bits = new BitSet();

    CharSet() { }

    void insert(Character c) {
        bits.set(c);
    }

    void delete(Character c) {
        bits.clear(c);
    }

    boolean member(Character c) {
        return bits.get(c);
    }

    int size() {
        return bits.cardinality();
    }
}
~~~
```

The lecture's `List` rep has a deliberate bug. Predict what it does.

```java
public class CharSet {
    private List<Character> elts = new ArrayList<>();
    public void insert(Character c) { elts.add(c); }   // deliberately incorrect
    public void delete(Character c) { elts.remove(c); }
    public boolean member(Character c) { return elts.contains(c); }
    public int size() { return elts.size(); }
}
```

```quiz
What does this print?

~~~java
CharSet s = new CharSet();
s.insert('a');
s.insert('a');
s.delete('a');
System.out.println(s.member('a') + " " + s.size());
~~~

= true 1
hint: How many times is `'a'` in the list after two inserts? How many does `remove` take out?
> `insert` adds `'a'` twice, so the list is `['a', 'a']`. `remove(c)` takes out only the first match, so one `'a'` is left: `member` is `true` and `size` is `1`. For a set, one `delete` should remove `'a'` completely. The fix is to add only when `!elts.contains(c)`, as you did in the lessons. A rule like "no duplicates in `elts`" is a rep invariant, which comes in the next unit.
```

## From Tutorial 5: abstract values

The tutorial's map ADT is called `IntegerToStringMap`, though it really maps `String` keys to `Integer` values (the tutorial itself asks "Does this really map Integers to Strings?"). It has `put(String key, Integer value)` and `get(String key)`. The tutorial defines **abstract values** as "the observationally distinguishable states of the ADT that are reachable by composing ADT operations": two objects have the same abstract value when no sequence of observer calls can tell them apart.

```text
// Sequence 1
m1 = IntegerToStringMap(); m1.put("a", 1); m1.put("b", 2);
// Sequence 2
m2 = IntegerToStringMap(); m2.put("b", 2); m2.put("a", 1);
// Sequence 3
m3 = IntegerToStringMap(); m3.put("b", 2); m3.put("a", 1); m3.put("b", 2); m3.put("b", 2);
                           m3.put("b", 2); m3.put("a", 1); m3.put("b", 2); m3.put("b", 2);
```

At the end of sequences 1 and 2, `m1` and `m2` have the same abstract value: the puts came in a different order, but `get("a")` is `1` and `get("b")` is `2` for both.

```quiz
What can we say about the abstract value of `m3` with respect to `m1` and `m2`?

- [x] It is the same as theirs.
- [ ] It is different, because `m3` had more `put` calls. :: The abstract value is what observers can see, not the history. Every `get` on `m3` gives the same answer as on `m1`.
- [ ] It is the same as `m2` only, because both start with `put("b", 2)`. :: The order of the calls is not visible to a client. `m1` and `m2` already have the same abstract value.
- [ ] We cannot tell without seeing the fields. :: The abstract value is defined by what clients observe, and `get` gives the same answer for every key.

> Putting the same pair again changes nothing a client can see. All three maps end as `{a ↦ 1, b ↦ 2}`, so they have the same abstract value, even if their fields look different inside.
```

Now the other direction. Here is a concrete implementation, with two list fields:

```java
public class IntegerToStringMap {
    private List<String> keys;
    private List<Integer> values;
    // method implementations
}
```

```quiz
What is the abstract value corresponding to this concrete value? (Another phrasing: what do all possible observers return?)

~~~text
keys   = ["a", "b", "c"]
values = [1, 2, 3]
~~~

- [ ] `{a ↦ 1, b ↦ 2, c ↦ 3}` :: That is the obvious reading, but nothing in the fields says so. The tutorial's own implementation gives a different answer.
- [ ] `{a ↦ 3, b ↦ 2, c ↦ 1}` :: Nothing in the fields says the lists are read in opposite orders either.
- [x] We cannot tell from the fields alone. It depends on how the class's methods read them.

> In the tutorial, the methods pair `keys[i]` with the next slot of `values`, wrapping round, so the answer is `get("a") → 2`, `get("b") → 3`, `get("c") → 1`. You cannot know the mapping from concrete values to abstract values just by inspecting the rep. You need the **abstraction function** (AF), the rule that says how to read the fields. The next unit is about writing it down.
```

## From the textbook: misconceptions and the abstraction boundary

### From the textbook (5.9)

```quiz
"An ADT is a class with private fields." Which statement is the best correction?

- [ ] It is correct, because private fields hide the rep. :: Hiding field names is not enough. A class can keep every field private and still return a mutable alias to one.
- [x] Private fields help enforce the boundary, but the ADT is defined by its abstract values and its specified operations.
- [ ] An ADT must have no fields at all. :: ADTs have reps. The point is that clients do not see them.

> Access control is a tool, not the definition. A class with private fields can still expose its rep through an argument or a result, and can leave its behaviour unspecified.
```

### From the textbook: try the abstraction boundary

The textbook asks: "Classify each operation on Java's immutable `String` ADT as creator, producer, or observer: `String.valueOf(42)`, `text.substring(1)`, `text.length()`, and `text.charAt(0)`."

```quiz
Which of these `String` operations are observers? Select all.

- [ ] `String.valueOf(42)` :: It takes an `int`, not a `String`, and makes a `String`. That is a creator.
- [ ] `text.substring(1)` :: It returns a new `String` made from this one. That is a producer.
- [x] `text.length()`
- [x] `text.charAt(0)`

> `length` returns an `int` and `charAt` returns a `char`. Neither returns a `String`, and neither changes anything. They report on the string.
```

The textbook's `TransitNetwork` ADT is an immutable network of stops and the connections between them. "Suppose `TransitNetwork` adds this method:"

```java
HashMap<StopId, HashSet<StopId>> getOutgoingMap()
```

```quiz
The textbook asks you to "identify three dependencies a client could acquire". Which of these can a client acquire? Select all.

- [x] A client can add or remove entries in the returned map, and so change the network without calling any operation.
- [x] Client code can start to depend on the network being stored as a map of sets of stops, so the implementer can no longer change the rep.
- [x] Client code can start to depend on `HashMap` and `HashSet` details, such as the order of iteration.
- [ ] None, because a getter is an observer, and observers cannot leak. :: An observer that returns an object from the rep hands that object to the client. Renaming `getOutgoingMap` would not help either.

> Returning the rep, or a type shaped like the rep, ties clients to it. Better operations ask for what clients need ("which stops can I reach from here?") without promising the map-of-sets rep.
```

```quiz
"Trace this code without running it." `withConnection` is a producer: it returns a network that also has the given connection, and leaves the old network unchanged.

~~~java
TransitNetwork a = TransitNetwork.empty(Set.of(UBC, WESBROOK));
TransitNetwork b = a.withConnection(UBC, WESBROOK);
TransitNetwork c = b.withConnection(UBC, WESBROOK);
~~~

"What must be true of the three abstract values? Which object-identity relationships are permitted but not required?" Select every statement that must be true.

- [x] `b` and `c` have the same abstract value.
- [x] `a` and `b` have different abstract values.
- [ ] `c == b` is `true`. :: The spec talks about abstract values, not objects. Returning `b` itself is allowed, but so is a new object with the same connections.
- [ ] `a` now has the connection too. :: A producer does not change the network it is called on.

> `c` adds a connection `b` already has, so the connections do not change. `b` has a connection that `a` lacks. Whether `c` is the same object as `b` is the implementer's choice, so a test must not demand it.
```

## From PR2.2: a constructor that keeps a list

```java
class Team {
    private final List<String> members;

    public Team(List<String> members) { this.members = members; }
    public int size() { return members.size(); }
}
```

A client runs:

```java
List<String> names = new ArrayList<>();
names.add("Alice");
Team t = new Team(names);
names.add("Bob");
```

```quiz
What is true at the end of the client code? (`t.members` means the list stored in `t`'s private field.)

- [ ] The code does not compile. :: Nothing here is a compile error. The field is private, but the client never writes its name.
- [ ] The code compiles, but throws an exception when it runs. :: Adding to an `ArrayList` is fine. No exception happens.
- [ ] The code runs, and at the end `t.members` is `[Alice]`. :: That would need a copy made in the constructor. This constructor stores the list itself.
- [x] The code runs, and at the end `t.members` is `[Alice, Bob]`.

> `names` and `t.members` are two arrows to one list. `names.add("Bob")` changes that list, so the team gained a member without any `Team` operation running. The fix is `this.members = new ArrayList<>(members);`.
```

## From PR2.6: the ProbableGroup exercise

PR2.6 is a coding question in the quiz workspace. Here it runs in this site's editor instead, and its task text is below in the original wording. (The question says it "uses the ProbableGroup datatype from Lab 4" but "is not exactly Lab 4: there are fewer methods, and the constructor checks its inputs and throws IllegalArgumentException instead of assuming them.")

This question has two classes:

- `Pair<E>` (in `Pair.java`) is provided. Do not change it. A `Pair` holds two elements in order, and cannot be changed after it is created.
- `ProbableGroup` (in `ProbableGroup.java`) is yours to complete. A `ProbableGroup` is an immutable set of elements together with an operation table: for every two elements `a` and `b`, the table gives the result of `a * b`, stored under the key `new Pair<>(a, b)`.

For example, with elements `{x1, x2, x3}`:

| `*` | x1 | x2 | x3 |
| --- | --- | --- | --- |
| **x1** | x2 | x3 | x1 |
| **x2** | x3 | x1 | x2 |
| **x3** | x1 | x2 | x3 |

The row is the left operand, so `x1 * x2` is `x3`, and the table maps `new Pair<>("x1", "x2")` to `"x3"`.

**Your task.** Choose the fields of `ProbableGroup`, and complete the TODOs in `ProbableGroup.java`. Do not change any method signature.

1. **The constructor.** `public ProbableGroup(Set<String> elements, Map<Pair<String>, String> opTable)`

   Throws `IllegalArgumentException` if:
   - `elements` or `opTable` is null;
   - `elements` is empty, or contains `null` or `""`; or
   - for some two elements `a` and `b` (possibly the same), `opTable` has no entry for `new Pair<>(a, b)`, or maps it to `null`.

   A result that is not one of the elements is allowed.
2. **The getters.** `public Set<String> getElements()` and `public Map<Pair<String>, String> getOpTable()`

   Return the elements and the operation table.
3. **The product.** `public String product(String a, String b)`

   Returns `a * b`. You may assume that `a` and `b` are elements. In the example, `product("x1", "x2")` is `"x3"`.
4. **The identity.** `public String getIdentity()`

   Returns the element `e` such that `a * e = a` and `e * a = a` for every element `a`, or `""` if there is no such element. In the example, the identity is `x3`.
5. **Commutativity.** `public boolean isCommutative()`

   Returns `true` if `a * b = b * a` for every two elements `a` and `b`, and `false` otherwise. The example is commutative.

"Immutable" is the part that ties this to the unit. Both constructor inputs and both getter results are mutable collections, so every leak from the last lesson applies: the grading tests change the set and map they passed in, and try to change the ones the getters return, then check the group did not change.

```exercise
title: ProbableGroup (From PR2.6)
file: src/main/java/practice/adts/ProbableGroup.java
smoke: practice.adts.ProbableGroupSmokeTest
grade: practice.adts.ProbableGroupGradeTest
solution: solutions/ProbableGroup.java
```
