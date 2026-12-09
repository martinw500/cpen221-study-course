# Practice questions: Part 2

New practice questions in the style of Quiz 2: counting tests for coverage, saying what is true at the end of a client's code, finding which methods can break a rep invariant, deciding whether one spec can stand in for another, and spotting broken `equals` and `hashCode`. Three short `code` tasks sit among the questions. This page is drill: each section starts with a one-paragraph reminder of the idea, then goes straight to questions.

## Coverage

Count tests like PR2.1. A **path** is one route through the method, fixing which way each `if` goes. A path is **feasible** if some valid input takes it, and path coverage only counts feasible paths.

```java
/**
 * @param items number of items, items >= 0
 * @param member whether the customer is a member
 * @return the delivery fee in dollars
 */
static int deliveryFee(int items, boolean member) {
    int fee = 8;
    if (items >= 10) {      // call this if A
        fee -= 3;
    }
    if (member) {           // call this if B
        fee -= 2;
    }
    return fee;
}
```

```quiz
What is the minimum number of tests needed for statement coverage, branch coverage and path coverage of `deliveryFee`? Type the three numbers in that order, separated by commas.

= 1,2,4
hint: One test can make both `if`s true. Then ask which test makes both of them false.
hint: A and B do not depend on each other, so every combination of true and false can happen.

> One test with `items = 10` and `member = true` runs every statement. For branch coverage each `if` must also go false, and a second test with `items = 0` and `member = false` does that for both at once, so two tests. Paths are the combinations of A and B: true-true, true-false, false-true and false-false. The two conditions use different variables, so all four are feasible and path coverage needs four tests.
```

```java
/**
 * @param score exam mark, 0 <= score <= 100
 * @return a label
 */
static String label(int score) {
    String g = "fail";
    if (score >= 50) {      // call this if A
        g = "pass";
    }
    if (score >= 80) {      // call this if B
        g = "honours";
    }
    if (score < 20) {       // call this if C
        g = "retake";
    }
    return g;
}
```

```quiz
What is the minimum number of tests needed for statement coverage, branch coverage and path coverage of `label`? Type the three numbers in that order, separated by commas.

= 2,2,4
hint: Three `if`s have eight combinations of true and false, but the conditions are all about the same number, so not every combination can happen.
hint: B true forces A true. C true forces A false and B false.

> Statement coverage: a score such as 90 runs the bodies of A and B, and a score such as 10 runs C, so two tests. Branch coverage needs each `if` to go both ways: 90 gives A true, B true, C false and 10 gives A false, B false, C true, so the same two tests cover all six outcomes. Paths: of the eight combinations only four are feasible, which are A, B, C = (F, F, T) for scores under 20, (F, F, F) for 20 to 49, (T, F, F) for 50 to 79 and (T, T, F) for 80 and up. B true with A false, and C true together with A or B true, can never happen. So path coverage needs four tests, not eight.
```

Now write the test set yourself for a method whose paths are less obvious.

```code
title: Tests for path coverage
mode: method
hint: Work out the conditions in order: `age < 13`, then (only if that was false) `age >= 65`, then `rush && age >= 13`. Write down which combinations can happen.
hint: A child cannot take the rush surcharge, because the surcharge needs `age >= 13`. That leaves the child path once. The other two age groups can each be with or without rush.
hint: `return new int[][]{{5, 0}, {30, 0}, {30, 1}, {70, 0}, {70, 1}};` is one answer. Each row is `{age, rush}` with rush as 0 or 1.
For this method, write `static int[][] pathTests()` returning the fewest tests that achieve path coverage. Each test is a row `{age, rush}`, where `rush` is `1` for true and `0` for false. Every age must follow the precondition, and a test that repeats a path counts as unnecessary.

~~~java
/** @param age age in years, age >= 0 */
static int fare(int age, boolean rush) {
    int price = 4;
    if (age < 13) {
        price = 2;
    } else if (age >= 65) {
        price = 3;
    }
    if (rush && age >= 13) {
        price += 1;
    }
    return price;
}
~~~

~~~starter
static int[][] pathTests() {
    return new int[][]{{30, 0}};
}
~~~
~~~check
Check.check("number of tests (the fewest that reach every feasible path)", 5, () -> pathTests().length);
Check.check("every age follows the precondition (age >= 0)", true, () -> {
    for (int[] t : pathTests()) {
        if (t.length != 2 || t[0] < 0) return false;
    }
    return true;
});
Check.check("number of different feasible paths reached", 5, () -> {
    java.util.Set<String> paths = new java.util.HashSet<>();
    for (int[] t : pathTests()) {
        int age = t[0];
        boolean rush = t[1] == 1;
        String first = age < 13 ? "child" : age >= 65 ? "senior" : "adult";
        paths.add(first + "," + (rush && age >= 13));
    }
    return paths.size();
});
~~~
~~~solution
static int[][] pathTests() {
    return new int[][]{{5, 0}, {30, 0}, {30, 1}, {70, 0}, {70, 1}};
}
~~~
```

## Aliasing and mutability

For each client, say what is true at the end. In every question `t.members` means the list stored in `t`'s private field.

```quiz
~~~java
class Club {
    private final List<String> members;

    public Club(List<String> members) { this.members = new ArrayList<>(members); }
    public int size() { return members.size(); }
}
~~~

A client runs:

~~~java
List<String> names = new ArrayList<>();
names.add("Priya");
Club c = new Club(names);
names.add("Tomas");
names.remove("Priya");
~~~

What is true at the end of the client code?

- [ ] The code does not compile. :: Every line is legal. The constructor copies, and the client only calls `List` methods on its own list.
- [ ] The code compiles, but throws an exception when it runs. :: `add` and `remove` on an `ArrayList` are fine.
- [x] The code runs, and at the end `c.members` is `[Priya]`.
- [ ] The code runs, and at the end `c.members` is `[Tomas]`. :: That would need `c` to share the client's list. The constructor made a copy, so the client's later changes do not reach it.
- [ ] The code runs, and at the end `c.members` is `[Priya, Tomas]`. :: That is the list after the `add` alone. The club never sees either change, so it does not show `Tomas`.

> `new ArrayList<>(members)` builds a second list with the same names. After that, `names` and `c.members` are two different lists, and nothing the client does to `names` reaches the club. The club's rep is exactly what it was at the end of the constructor: `[Priya]`.
```

```quiz
~~~java
class Hits {
    private final int[] counts = new int[2];

    public void hit() { counts[0]++; }
    public int[] snapshot() { return counts; }
}
~~~

A client runs:

~~~java
Hits h = new Hits();
h.hit();
h.hit();
int[] s = h.snapshot();
s[1] = 7;
h.hit();
~~~

What is true at the end of the client code? (`h.counts` is the array in `h`'s private field.)

- [ ] The code does not compile. :: `counts` is `final`, but nothing reassigns it. Changing an element is not reassigning the field.
- [ ] The code compiles, but throws an exception when it runs. :: Every index used is inside the array.
- [ ] The code runs, and at the end `h.counts` is `[3, 0]`. :: `snapshot` is a bad name. It hands out the array itself, so `s[1] = 7` changed the field.
- [x] The code runs, and at the end `h.counts` is `[3, 7]`.

> `final` fixes which array the field points to, not what is inside it. `snapshot()` returns that same array, so `s` and `h.counts` are two names for one object and `s[1] = 7` is a write into the rep. A real snapshot would return `counts.clone()`.
```

```quiz
~~~java
class Team {
    private final List<String> members = new ArrayList<>();

    public void add(String name) { members.add(name); }
    public List<String> view() { return Collections.unmodifiableList(members); }
}
~~~

A client runs:

~~~java
Team t = new Team();
t.add("Ann");
List<String> v = t.view();
t.add("Bo");
~~~

What is true at the end of the client code?

- [ ] The code does not compile. :: `view()` returns a `List<String>`, and every call is legal.
- [ ] The code compiles, but throws an exception when it runs. :: Nothing writes through the view. `t.add` is a normal method call.
- [ ] The code runs, and `v` is `[Ann]`. :: That would be a copy. An unmodifiable view is a read-only window onto the same list, not a snapshot.
- [x] The code runs, and `v` is `[Ann, Bo]`.

> `Collections.unmodifiableList` blocks writes through the view, but it does not copy. When the team's own list changes, the view shows the change. If the client needs a list that never changes, the getter should return `List.copyOf(members)` or `new ArrayList<>(members)`.
```

```quiz
~~~java
class Point {
    public int x;
    public int y;
    Point(int x, int y) { this.x = x; this.y = y; }
}

class Route {
    private final List<Point> stops;

    Route(List<Point> stops) { this.stops = new ArrayList<>(stops); }
    Point first() { return stops.get(0); }
}
~~~

A client runs:

~~~java
Point p = new Point(1, 2);
Route r = new Route(List.of(p));
p.x = 9;
System.out.println(r.first().x);
~~~

What does it print?

= 9
hint: The route copied the list. Did it copy the `Point` objects inside the list?

> `new ArrayList<>(stops)` is a shallow copy: a new list holding the same `Point` arrows. The client still holds an arrow to the same `Point`, and `Point`'s fields are public and mutable, so `p.x = 9` shows through `r.first().x`. A defensive copy has to copy as deep as the mutable parts go: here, a new `Point` for each stop.
```

```quiz
~~~java
class Basket {
    private final List<String> items = new ArrayList<>();

    public void add(String item) { items.add(item); }
    public List<String> items() { return new ArrayList<>(items); }
}
~~~

A client runs:

~~~java
Basket b = new Basket();
b.add("milk");
b.items().add("eggs");
~~~

What is true at the end of the client code? (`b.items` is the list stored in `b`'s private field.)

- [ ] The code does not compile. :: `items()` returns a `List<String>` and `add` is a method of `List`.
- [ ] The code compiles, but throws an exception when it runs. :: The copy is an ordinary `ArrayList`, so `add` works.
- [x] The code runs, and at the end `b.items` is `[milk]`.
- [ ] The code runs, and at the end `b.items` is `[milk, eggs]`. :: `items()` returns a copy. The `add("eggs")` went into the copy, which nobody holds.

> The getter returns a fresh list each time, so the client can change it freely without touching the basket. The only effect of `.add("eggs")` is on a list that is thrown away. Compare with an unmodifiable view, where the same call throws, and with returning `items` itself, where the basket would change.
```

```quiz
This class stores one `Date` (a mutable class: `setTime` changes it) and one `String`.

~~~java
class Booking {
    private final Date start;
    private final String guest;
    Booking(Date start, String guest) {            // line 1
        this.start = start;
        this.guest = guest;
    }
    String guest() { return guest; }               // line 2
    Date start() { return start; }                 // line 3
    long startMillis() { return start.getTime(); } // line 4
    Booking copy() {                               // line 5
        return new Booking(new Date(start.getTime()), guest);
    }
}
~~~

Which lines let a client change a `Booking`'s start time without calling a `Booking` method? Select all.

- [x] line 1 :: The constructor keeps the client's own `Date`. If the client calls `setTime` on it later, the booking changes.
- [ ] line 2 :: A `String` can never change. Returning it gives the client nothing it could use to change the booking.
- [x] line 3 :: This returns the booking's own `Date`, and `setTime` on it changes the field.
- [ ] line 4 :: A `long` is a plain value. Nothing inside the rep is shared.
- [ ] line 5 :: It builds the new booking from a new `Date`, so the copy shares nothing mutable with the original.

> Lines 1 and 3 both let a mutable `Date` cross the class boundary: one inward (the constructor), one outward (the getter). The fixes are `this.start = new Date(start.getTime())` and `return new Date(start.getTime())`.
```

## Rep invariants

A rep invariant (RI) is a rule about the fields that must be true whenever no operation is running. For each operation, assume the RI holds and the preconditions are met when it starts, and ask whether the RI can be false when it ends.

```java
/** A mutable stack of ints that can tell you its smallest element in one step. */
public class MinStack {
    private final List<Integer> items = new ArrayList<>();
    private int min;
    // Rep invariant:
    //   items is empty, or min is the smallest value in items

    public MinStack() { }

    public void push(int x) {
        items.add(x);
        if (items.size() == 1 || x < min) min = x;
    }

    /** requires: the stack is not empty */
    public int pop() { return items.remove(items.size() - 1); }

    /** requires: the stack is not empty */
    public int smallest() { return min; }

    public void clear() { items.clear(); }

    /** requires: the stack is not empty. Replaces the top element with x. */
    public void replaceTop(int x) { items.set(items.size() - 1, x); }

    /** Returns a new stack with the same elements in the same order. */
    public MinStack copy() {
        MinStack result = new MinStack();
        result.items.addAll(items);
        return result;
    }
}
```

```quiz
Which operations can violate the rep invariant (for the constructor: fail to establish it, for `copy`: return a stack that breaks it)? Select all.

- [ ] `MinStack()` :: The list is empty, and the RI allows an empty list.
- [ ] `push` :: The first push sets `min`. A later push lowers `min` when `x` is smaller. Either way `min` stays the smallest element.
- [x] `pop`
- [ ] `smallest` :: An observer. It changes nothing.
- [ ] `clear` :: The list becomes empty, and the RI allows that, whatever `min` holds.
- [x] `replaceTop`
- [x] `copy`

> `pop` can remove the smallest value and leave `min` pointing at a value that is no longer there: push 5, push 2, pop gives items `[5]` and `min` 2. `replaceTop` can do the same, or put in a value smaller than `min`. `copy` fills the new stack's list without ever setting its `min`, so it returns `[3, 4]` with `min` 0. Every operation that touches `items` must look after `min`.
```

```java
/** A mutable range of whole numbers, from lo up to hi, both included. */
public class Range {
    private int lo;
    private int hi;
    // Rep invariant:
    //   lo <= hi

    /** requires: lo <= hi */
    public Range(int lo, int hi) { this.lo = lo; this.hi = hi; }

    /** Moves the whole range up by d (d may be negative). */
    public void shift(int d) { lo += d; hi += d; }

    /** requires: d >= 0. Extends the range by d at each end. */
    public void widen(int d) { lo -= d; hi += d; }

    /** requires: k >= 1. Multiplies both ends by k. */
    public void scale(int k) { lo *= k; hi *= k; }

    /** Sets the lower end to x. */
    public void setLo(int x) { lo = x; }

    /** Returns the smallest range that contains both this range and other. */
    public Range union(Range other) {
        return new Range(Math.min(lo, other.lo), Math.max(hi, other.hi));
    }
}
```

```quiz
Which operations can violate the rep invariant? Select all.

- [ ] `Range(int lo, int hi)` :: Its precondition is `lo <= hi`, and it stores the two values as given. The RI holds.
- [ ] `shift` :: Adding the same `d` to both ends keeps `hi - lo` the same, so `lo <= hi` stays true, even for negative `d`.
- [ ] `widen` :: With `d >= 0`, `lo` goes down and `hi` goes up, so the gap only grows.
- [ ] `scale` :: With `k >= 1`, `lo * k <= hi * k` follows from `lo <= hi`. (If the precondition allowed a negative `k`, it would break.)
- [x] `setLo`
- [ ] `union` :: The new range runs from the smaller `lo` to the larger `hi`, and the smaller `lo` is at most the larger `hi`.

> Only `setLo` writes one end without looking at the other: `setLo(100)` on a range 1 to 5 leaves `lo = 100` and `hi = 5`. Each of the other operations changes both ends together in a way that keeps `lo <= hi`. Preconditions matter: `scale` is safe only because it requires `k >= 1`.
```

```quiz
A `Clock` stores the time of day in one field.

~~~java
class Clock {
    private int seconds;
    // Rep invariant: 0 <= seconds < 86400
    // Abstraction function: ???
}
~~~

Which one is a correct abstraction function?

- [x] AF(seconds) = the time of day that is `seconds` seconds after 00:00:00, so 3661 is 01:01:01.
- [ ] AF(seconds) = `seconds`. :: That says what the field is, not what it stands for. An abstraction function maps the field to the abstract value a client sees, a time of day.
- [ ] AF(seconds) = the integers from 0 up to 86399. :: That is the rep invariant restated, the set of legal field values. An AF says what each legal value means.
- [ ] AF(seconds) = the hour `seconds / 60`. :: There are 3600 seconds in an hour, not 60, and the minutes and seconds have gone missing.

> The rep invariant says which field values are legal. The abstraction function says what each legal value means to a client: here, a time of day. Writing both above the field is how a reader knows both what must stay true and what the object represents.
```

```quiz
A `NameSet` is a set of names with no repeats and no order that a client can see. It stores them in an `ArrayList<String>` with the rep invariant "no name appears twice". Which statements are true? Select all.

- [x] The reps `["ann", "bo"]` and `["bo", "ann"]` have the same abstract value.
- [x] The abstraction function is many-to-one: several legal reps map to the same abstract set.
- [ ] The reps `["ann"]` and `["ann", "ann"]` have the same abstract value, so the second rep is fine. :: The second rep breaks the rep invariant, so it is not a legal rep at all. `checkRep` should reject it.
- [ ] Because the order of the list is not observable, `get(i)` may be a public method. :: A public `get(i)` would make the order observable and tie clients to the rep.

> A set has no order, so every ordering of the same names is the same abstract set: the AF maps all of them to it. That is fine, and normal. What an AF may not do is accept reps that break the RI: `["ann", "ann"]` is not a rep of anything.
```

Now write the `checkRep` yourself.

```code
title: checkRep for a Tally
mode: class
hint: Check the sizes of the two lists first. If they differ, throw, before you loop over both.
hint: For "no name twice", the trick is `names.indexOf(names.get(i)) != i`: it finds an earlier copy.
hint: In the loop, `if (counts.get(i) < 1) throw ...` for the counts, plus the `indexOf` check for the names.
Write `checkRep()` so it throws `IllegalStateException` when any part of the rep invariant is false, and does nothing when the rep is legal. To let the checks hand it illegal reps, this version has a test-only constructor that builds a rep from two lists without checking it, and `checkRep` has no `private`. (In your own classes, make it `private`.)

~~~starter
import java.util.*;

class Tally {
    private final List<String> names;
    private final List<Integer> counts;
    // Abstraction function:
    //   AF(names, counts) = for each i, the word names.get(i) has been seen counts.get(i) times
    // Rep invariant:
    //   names.size() == counts.size()
    //   no word appears twice in names
    //   every count is at least 1

    Tally() {
        names = new ArrayList<>();
        counts = new ArrayList<>();
    }

    /** For the checks only: builds a rep from two lists without checking it. */
    Tally(List<String> names, List<Integer> counts) {
        this.names = new ArrayList<>(names);
        this.counts = new ArrayList<>(counts);
    }

    /** Throws IllegalStateException if the rep invariant is false. */
    void checkRep() {
    }
}
~~~
~~~check
import java.util.*;
Object[][] reps = {
    {List.of("a", "b"), List.of(2, 1), "no exception"},
    {List.of(), List.of(), "no exception"},
    {List.of("a"), List.of(1), "no exception"},
    {List.of("a", "b"), List.of(1), "IllegalStateException"},
    {List.of("a"), List.of(1, 1), "IllegalStateException"},
    {List.of("a", "a"), List.of(1, 2), "IllegalStateException"},
    {List.of("a", "b"), List.of(2, 0), "IllegalStateException"},
    {List.of("a", "b", "c"), List.of(1, 1, -3), "IllegalStateException"},
};
for (Object[] r : reps) {
    @SuppressWarnings("unchecked") List<String> n = (List<String>) r[0];
    @SuppressWarnings("unchecked") List<Integer> c = (List<Integer>) r[1];
    Check.check("checkRep() on names " + n + ", counts " + c, r[2], () -> {
        try { new Tally(n, c).checkRep(); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
    });
}
~~~
~~~solution
import java.util.*;

class Tally {
    private final List<String> names;
    private final List<Integer> counts;
    // Abstraction function:
    //   AF(names, counts) = for each i, the word names.get(i) has been seen counts.get(i) times
    // Rep invariant:
    //   names.size() == counts.size()
    //   no word appears twice in names
    //   every count is at least 1

    Tally() {
        names = new ArrayList<>();
        counts = new ArrayList<>();
    }

    /** For the checks only: builds a rep from two lists without checking it. */
    Tally(List<String> names, List<Integer> counts) {
        this.names = new ArrayList<>(names);
        this.counts = new ArrayList<>(counts);
    }

    /** Throws IllegalStateException if the rep invariant is false. */
    void checkRep() {
        if (names.size() != counts.size()) {
            throw new IllegalStateException("names and counts differ in size");
        }
        for (int i = 0; i < names.size(); i++) {
            if (names.indexOf(names.get(i)) != i) {
                throw new IllegalStateException("repeated word " + names.get(i));
            }
            if (counts.get(i) < 1) {
                throw new IllegalStateException("count below 1 at position " + i);
            }
        }
    }
}
~~~
```

## Subtypes

A subtype must keep every promise its supertype makes: it may ask less of the caller (a weaker precondition) and promise more (a stronger postcondition), never the other way round. Java checks only names and types. The promises in the spec are your job.

```quiz
A parent method has this spec:

~~~java
// requires: s is 1 to 9 characters long, and every character is a digit
// effects:  returns the number that s writes, in base 10
int parse(String s)
~~~

Which overriding specs keep the child a true subtype? Select all.

- [x] `requires: s is 1 to 9 digits, with an optional '-' in front` / same effects
- [ ] `requires: s is 1 to 5 characters long, and every character is a digit` / same effects :: It asks more. An old client may pass a 7-digit string, which the parent allowed, and now breaks the child's precondition.
- [x] Same requires / `effects: returns the number that s writes, in base 10; the result is never negative`
- [ ] Same requires / `effects: returns the number that s writes, in base 10, or -1 if s starts with '0'` :: For `"007"` the parent promised 7. The child returns -1 on an input the parent accepted, so it breaks the parent's promise.
- [ ] Same requires / `effects: returns the number that s writes, in base 16` :: Same method, a different answer for the same input. Every old client breaks.

> Look at the two halves separately. The requires may only get weaker (accept at least the same inputs: here, strings with a leading minus sign too). The effects, on the inputs the parent accepted, may only get stronger (every result must still satisfy the parent's promise). "Never negative" is true of the parent's answer already, so it adds a promise without breaking one. Everything that narrows the inputs or changes an answer on an old input fails.
```

```quiz
`Bag` is an interface with this spec:

~~~java
interface Bag {
    /** Adds the item to this bag. Afterwards this bag contains the item. */
    void add(String item);

    /** Returns true if this bag contains the item. */
    boolean contains(String item);
}
~~~

A new class `FrozenBag implements Bag` is built from a fixed set of items. Its `add` always throws `UnsupportedOperationException` (an unchecked exception) and its `contains` works. Does `FrozenBag` compile, and is it a subtype of `Bag` in the sense of the substitution principle?

- [ ] Does not compile, not a subtype :: The signatures match the interface and an unchecked exception needs no `throws`, so the compiler accepts it.
- [ ] Compiles, is a subtype :: The compiler is happy, but a client that calls `add` and then `contains` is promised `true`, and gets an exception instead.
- [x] Compiles, is not a subtype
- [ ] Does not compile, is a subtype :: A class that does not compile has no behaviour to compare, and anyway this one does compile.

> Java accepts any class that has the right method names and types, and unchecked exceptions are not part of the signature. But `Bag.add` promises "afterwards this bag contains the item", and `FrozenBag.add` breaks that promise on every call. So it is a Java subtype but not a true subtype. If bags were specified as possibly read-only, with `add` allowed to refuse, the story would change.
```

## Equality

Two objects that are `equals` must have equal `hashCode`s, `equals` must be symmetric, transitive and consistent, and `equals(null)` must be `false`. Hash-based collections (`HashSet`, `HashMap`) rely on all of it.

```quiz
~~~java
class Money {
    private final long cents;
    private final String currency;

    Money(long cents, String currency) { this.cents = cents; this.currency = currency; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Money m)) return false;
        return cents == m.cents;
    }

    @Override
    public int hashCode() { return Objects.hash(cents, currency); }
}
~~~

A client runs:

~~~java
Money a = new Money(500, "CAD");
Money b = new Money(500, "USD");
Set<Money> set = new HashSet<>();
set.add(a);
set.add(b);
System.out.println(a.equals(b));
~~~

Which statements are true? Select all.

- [x] `a.equals(b)` prints `true`.
- [x] The class breaks the `hashCode` contract: two equal objects can have different hash codes.
- [x] The set ends up holding both `a` and `b`, even though they are equal.
- [ ] `a.equals(b)` prints `false`, because the currencies differ. :: `equals` never looks at `currency`. It compares only `cents`.
- [ ] The set holds only one of them, because `a.equals(b)` is `true`. :: A `HashSet` uses `hashCode` first, to decide where to look. `a` and `b` have different hash codes, so the set never asks `equals` about them, and it keeps both.
- [ ] The class is fine as long as `equals` is symmetric. :: Symmetric is one rule among several. `hashCode` must also use no field that `equals` ignores.

> The contract is "equal objects have equal hash codes". Here `equals` ignores `currency`, and `hashCode` uses it, so two equal Moneys get different hash codes. A `HashSet` looks only where the hash code points, so it never compares `a` with `b` and keeps both. For the same reason, `set.contains(new Money(500, "EUR"))` is `false`, although that Money equals `a`. The fix is to make the two agree: either both use `cents` and `currency`, or both use `cents` only (which would call 5 CAD and 5 USD the same, probably not what you want).
```

```quiz
~~~java
class Money {
    private final long cents;

    Money(long cents) { this.cents = cents; }

    public boolean equals(Money other) { return cents == other.cents; }

    @Override
    public int hashCode() { return Long.hashCode(cents); }
}
~~~

What does this print?

~~~java
Money a = new Money(5);
Money b = new Money(5);
Object o = b;
System.out.println(a.equals(b) + " " + a.equals(o));
~~~

= true false
hint: Which `equals` does Java pick when the argument's declared type is `Money`? And when it is `Object`?

> `equals(Money other)` has a different parameter type from `Object.equals(Object)`, so it is an overload, not an override. Java chooses by the declared type of the argument: `a.equals(b)` has a `Money` argument and runs the new method, giving `true`; `a.equals(o)` has an `Object` argument and runs the inherited `Object.equals`, which compares arrows and gives `false`. Collections call `equals(Object)`, so a `HashSet<Money>` would treat every Money as different. `@Override` on the method would have turned this into a compile error.
```

Now write `equals` and `hashCode` yourself.

```code
title: equals and hashCode for a Version
mode: class
hint: Start with `@Override public boolean equals(Object o)` and `if (!(o instanceof Version v)) return false;`. Then compare the two fields.
hint: `instanceof` is false for null, so null needs no separate check. Compare `int` fields with `==`.
hint: `return major == v.major && minor == v.minor;` and `return Objects.hash(major, minor);`
A `Version` is a software version such as 2.14. Two versions are equal when their major and minor numbers are both equal. Write `equals` and `hashCode`. (`java.util.Objects` is imported for you.)

~~~starter
import java.util.Objects;

final class Version {
    private final int major;
    private final int minor;

    Version(int major, int minor) {
        this.major = major;
        this.minor = minor;
    }
}
~~~
~~~check
import java.util.*;
Object two14 = new Version(2, 14);
Check.check("2.14 equals 2.14 (declared Object)", true, () -> two14.equals(new Version(2, 14)));
Check.check("2.14 equals 2.15", false, () -> two14.equals(new Version(2, 15)));
Check.check("2.14 equals 3.14", false, () -> two14.equals(new Version(3, 14)));
Check.check("2.14 equals 14.2", false, () -> two14.equals(new Version(14, 2)));
Check.check("2.14 equals null", false, () -> two14.equals(null));
Check.check("2.14 equals the String \"2.14\"", false, () -> two14.equals("2.14"));
Check.check("equal versions have equal hash codes", true, () -> two14.hashCode() == new Version(2, 14).hashCode());
Check.check("a HashSet holding two copies of 2.14", 1, () -> {
    Set<Version> s = new HashSet<>();
    s.add(new Version(2, 14));
    s.add(new Version(2, 14));
    return s.size();
});
Check.check("a HashSet finds 3.0 again", true, () -> {
    Set<Version> s = new HashSet<>();
    s.add(new Version(3, 0));
    return s.contains(new Version(3, 0));
});
~~~
~~~solution
import java.util.Objects;

final class Version {
    private final int major;
    private final int minor;

    Version(int major, int minor) {
        this.major = major;
        this.minor = minor;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Version v)) return false;
        return major == v.major && minor == v.minor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor);
    }
}
~~~
```

## Recap

- Count paths from the conditions, and cross out the combinations no valid input can reach.
- A getter or constructor that passes a mutable object straight through, however `final` the field, is a rep exposure; copy as deep as the mutable parts go.
- An unmodifiable view is not a snapshot; a copy is.
- To find what breaks the rep invariant, look for operations that change one of two linked fields, or write one end of a range.
- A subtype asks no more and promises no less; Java checks the types and you check the promises.
- Change `equals` and `hashCode` together, and write `@Override`.
