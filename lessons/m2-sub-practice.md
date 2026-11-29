# Course practice: subtypes

This page collects official course questions about subtypes, in the course's own words (lightly trimmed), with an explanation for each. Every question is labelled with where it comes from; a new question about a course activity says so. Use it after the four lessons of this unit.

## From Lecture 11: which method runs?

The lecture asks this pair of questions about two small classes. (The first lesson of this unit used the version where `B` has `f(int x)`.)

```quiz
From Lecture 11. What does this print? Type the two numbers, separated by a comma.

~~~java
public class A {
    public int f() {
        return 10;
    }
}

public class B extends A {
    public int f() {
        return 20;
    }
}

public static void main(String[] a) {
    A a1 = new A();
    A a2 = new B();
    System.out.println(a1.f());
    System.out.println(a2.f());
}
~~~

= 10, 20
= 10,20
hint: `a2` is declared as an `A`, but what kind of object does it point at?
hint: `B` has a method with exactly the same name and parameters as `A`'s. That makes it an override.
> `a1` points at an `A`, so `A`'s `f` runs: 10. `a2` is declared as `A`, but the object is a `B`, and `B` overrides `f()`, so `B`'s version runs: 20. The run-time type of the object picks the version.
```

```quiz
From Lecture 11. How about now? `B` has `f(int x)` instead.

~~~java
public class A {
    public int f() {
        return 10;
    }
}

public class B extends A {
    public int f(int x) {
        return x;
    }
}

public static void main(String[] a) {
    A a1 = new A();
    A a2 = new B();
    System.out.println(a1.f(20));
    System.out.println(a2.f(20));
}
~~~

- [ ] `10, 20` :: Neither call can run, because the program does not compile. `A` has no method `f` that takes an `int`.
- [ ] `20, 20` :: That would need `A` to have `f(int)`. Only `B` has it.
- [x] Compile-time error, because `A` has no method `f(int)`, and both `a1` and `a2` are declared as `A`.
- [ ] Compile-time error only on the `a1.f(20)` line, because `a1` points at an `A`. :: `a2.f(20)` fails too. The compiler checks calls against the **declared** type, and `a2` is declared as an `A`, even though its object is a `B`.

> The compile-time (declared) type decides which calls are allowed. Both variables are declared as `A`, and `A` has only `f()`. `B`'s `f(int)` is an overload that only a `B` variable can see: `B b = new B(); b.f(20)` would compile and return 20.
```

## From Lecture 11, Class Activity 1: NonEmptySet

The activity builds on the `CharSet` ADT from Unit 2 (a mutable set of characters with `insert`, `delete`, `member` and `size`, stored in a `List<Character> elts`). In the lecture's words:

> Consider a subtype of CharSet called NonEmptySet, with the stipulation that it must never be empty. i.e., it has at least 1 element
> - Constructor takes the element as an argument and adds it to rep
> - insert, size, member work as before (no change)
> - But, delete must make sure it never leaves the set empty, otherwise it throws an EmptySetException (checked)
> - Write its rep invariant and its abstraction function.
>
> Does NonEmptySet satisfy the LSP? Why or why not? If not, how will you fix it to do so (assume you can't change the CharSet)?

The two specs for `delete`, side by side:

```java
// CharSet                                   // NonEmptySet
// modifies: this                            // modifies: this
// effects:  this_post = this_pre - {c}      // effects:  this_post = this_pre - {c};
public void delete(Character c);             //           throws EmptySetException
                                             //           if that would empty the set
                                             public void delete(Character c)
                                                     throws EmptySetException;
```

```quiz
From Lecture 11, Class Activity 1. "Write its rep invariant and its abstraction function." Which of these is `NonEmptySet`'s rep invariant? (`CharSet`'s is: no nulls, no duplicates.)

- [ ] No nulls and no duplicates, the same as `CharSet`. :: `NonEmptySet` promises something `CharSet` doesn't: at least one element. That rule about the fields belongs in its rep invariant.
- [x] No nulls, no duplicates, and `elts.size() >= 1`.
- [ ] `elts.size() >= 1` only. :: The subclass still stores its value in `CharSet`'s list, and `CharSet`'s rules about that list still hold. The RI gains a clause; it doesn't lose the old ones.
- [ ] `AF(s) = { s.elts.get(i) | 0 <= i < s.elts.size() }` :: That is the abstraction function (what the rep means), not the rep invariant (which reps are legal).

> The rep invariant gains a clause: no nulls, no duplicates, and at least one element. The abstraction function does not change: `AF(s) = { s.elts.get(i) | 0 <= i < s.elts.size() }`. A non-empty set means its elements, just like any other set.
```

```quiz
From Lecture 11, Class Activity 1. "Does NonEmptySet satisfy the LSP? Why or why not?"

- [ ] Yes, because its rep invariant is just stricter than `CharSet`'s. :: A stricter RI is fine on its own. What decides LSP is whether each method keeps the parent's spec, and `delete` doesn't.
- [ ] Yes, as long as `EmptySetException` is unchecked. :: Making it unchecked would let the code compile, but on the last element `delete` would still not remove `c`. The broken postcondition is the problem, not the exception's kind.
- [x] No: on the last element, `delete` does not give `this_post = this_pre - {c}`, so it weakens `CharSet`'s postcondition.
- [ ] No, but only because Java would reject the `throws EmptySetException` clause. :: Java would reject it (an override may not add a checked exception), but that is a symptom. Even without the clause, a `delete` that refuses to remove the last element breaks `CharSet`'s promise.

> `CharSet` promises that after `delete(c)` the set is the old set without `c`, every time. A one-element `NonEmptySet` can't keep that promise and stay non-empty. So it is not a true subtype, whichever kind of exception it throws. The lecture's fix: make it immutable, or make the two types siblings under a supertype with no `delete`. Both give up "a NonEmptySet is a CharSet".
```

## From Lecture 11, Class Activity 2: NonEmptySet by composition

> Consider the non-empty CharSet abstraction. How will you implement the NonEmpty set using the CharSet via composition?
> Also, define an interface to make both the types compatible.

```code
mode: class
title: NonEmptySet by composition
hint: Write `interface CharSetLike` with the three operations both types can promise: `void insert(Character c)`, `boolean member(Character c)` and `int size()`. Leave out `delete`.
hint: Add `implements CharSetLike` to `CharSet` (it already has those methods). Then write `class NonEmptySet implements CharSetLike` with a field `private final CharSet s = new CharSet();`.
hint: The constructor is `NonEmptySet(Character c) { s.insert(c); }`, and each method forwards: `public boolean member(Character c) { return s.member(c); }`, and the same for `insert` and `size`.
Define the interface `CharSetLike`, make `CharSet` implement it, and write `NonEmptySet` by composition: it holds a `CharSet` and forwards to it. `NonEmptySet(Character c)` makes a set holding `c`. `NonEmptySet` has no `delete`. Do not change `CharSet`'s methods, and do not change `Totals`.

~~~starter
import java.util.*;

class CharSet {
    private final List<Character> elts = new ArrayList<>();
    // Rep invariant: no nulls, no duplicates in elts

    public void insert(Character c) { if (!elts.contains(c)) elts.add(c); }
    public void delete(Character c) { elts.remove(c); }
    public boolean member(Character c) { return elts.contains(c); }
    public int size() { return elts.size(); }
}

class Totals {
    static int total(List<CharSetLike> sets) {
        int n = 0;
        for (CharSetLike s : sets) { n += s.size(); }
        return n;
    }
}
~~~
~~~check
import java.util.*;
CharSetLike plain = new CharSet();
CharSetLike b = new NonEmptySet('x');
plain.insert('p');
plain.insert('q');
Check.check("total(List.of(a CharSet holding p, q; new NonEmptySet('x')))", 3, () -> Totals.total(List.of(plain, b)));
Check.check("new NonEmptySet('x'): member('x'), member('y'), size()", List.of(true, false, 1), () -> List.of(b.member('x'), b.member('y'), b.size()));
Check.check("after insert('y') and insert('x'): size()", 2, () -> { b.insert('y'); b.insert('x'); return b.size(); });
Check.check("NonEmptySet has no delete method", true, () -> {
    for (java.lang.reflect.Method m : NonEmptySet.class.getMethods()) if (m.getName().equals("delete")) return false;
    return true;
});
Check.check("NonEmptySet extends nothing, and holds a private CharSet", true, () -> {
    if (NonEmptySet.class.getSuperclass() != Object.class) return false;
    for (java.lang.reflect.Field f : NonEmptySet.class.getDeclaredFields())
        if (f.getType() == CharSet.class && java.lang.reflect.Modifier.isPrivate(f.getModifiers())) return true;
    return false;
});
~~~
~~~solution
import java.util.*;

interface CharSetLike {
    void insert(Character c);
    boolean member(Character c);
    int size();
}

class CharSet implements CharSetLike {
    private final List<Character> elts = new ArrayList<>();
    // Rep invariant: no nulls, no duplicates in elts

    public void insert(Character c) { if (!elts.contains(c)) elts.add(c); }
    public void delete(Character c) { elts.remove(c); }
    public boolean member(Character c) { return elts.contains(c); }
    public int size() { return elts.size(); }
}

class NonEmptySet implements CharSetLike {
    private final CharSet s = new CharSet();   // RI: s.size() >= 1

    NonEmptySet(Character c) { s.insert(c); }

    @Override public void insert(Character c) { s.insert(c); }
    @Override public boolean member(Character c) { return s.member(c); }
    @Override public int size() { return s.size(); }
}

class Totals {
    static int total(List<CharSetLike> sets) {
        int n = 0;
        for (CharSetLike s : sets) { n += s.size(); }
        return n;
    }
}
~~~
```

## From Tutorial 6: programming against an interface

Tutorial 6 (Subtype polymorphism) gives this interface and asks: "What are possible implementations of the IntSet interface?"

```java
interface IntSet {
    boolean contains(int element);
    boolean isSubsetOf(IntSet otherSet);
}
```

```quiz
From Tutorial 6. What are possible implementations of the IntSet interface? Which of these reps could one use? Select all.

- [x] A `Set<Integer>` holding the elements.
- [x] Two `int` fields `lo` and `hi`, for the set of every integer from `lo` to `hi`.
- [x] A sorted `int[]` with no repeats.
- [ ] One `int` field holding how many elements the set has. :: It can't answer `contains(5)`: knowing there are 3 elements doesn't say which ones.

> An interface fixes the operations, not the fields. Any rep that can answer `contains` (and so `isSubsetOf`) works, and several can coexist in one program. Clients that only use `IntSet` work with all of them.
```

```code
mode: class
title: A range set
hint: `contains(x)` is true when `lo <= x && x <= hi`.
hint: For `isSubsetOf`, every element of this set must be in `otherSet`. Loop `x` from `lo` to `hi` and ask `otherSet.contains(x)`.
hint: `for (int x = lo; x <= hi; x++) { if (!otherSet.contains(x)) return false; } return true;`
A new exercise on Tutorial 6's interface. Write `RangeSet`, which implements `IntSet` as every integer from `lo` to `hi`, inclusive (empty if `lo > hi`). `isSubsetOf` must work when `otherSet` is any `IntSet`, including the `ListSet` the check uses. It may only call `otherSet.contains`.

~~~starter
import java.util.*;

interface IntSet {
    boolean contains(int element);
    boolean isSubsetOf(IntSet otherSet);
}

class RangeSet implements IntSet {
    private final int lo, hi;

    RangeSet(int lo, int hi) { this.lo = lo; this.hi = hi; }

    @Override
    public boolean contains(int element) {
        return false;
    }

    @Override
    public boolean isSubsetOf(IntSet otherSet) {
        return false;
    }
}
~~~
~~~check
import java.util.*;
class ListSet implements IntSet {
    private final List<Integer> elts;
    ListSet(Integer... xs) { elts = List.of(xs); }
    public boolean contains(int element) { return elts.contains(element); }
    public boolean isSubsetOf(IntSet other) { for (int x : elts) if (!other.contains(x)) return false; return true; }
}
IntSet r = new RangeSet(2, 4);
Check.check("RangeSet(2, 4): contains 1, 2, 4, 5", List.of(false, true, true, false), () -> List.of(r.contains(1), r.contains(2), r.contains(4), r.contains(5)));
Check.check("RangeSet(2, 4).isSubsetOf(RangeSet(0, 10))", true, () -> r.isSubsetOf(new RangeSet(0, 10)));
Check.check("RangeSet(2, 4).isSubsetOf(RangeSet(3, 10))", false, () -> r.isSubsetOf(new RangeSet(3, 10)));
Check.check("RangeSet(2, 4).isSubsetOf(ListSet{4, 3, 2, 9})", true, () -> r.isSubsetOf(new ListSet(4, 3, 2, 9)));
Check.check("RangeSet(2, 4).isSubsetOf(ListSet{2, 4})", false, () -> r.isSubsetOf(new ListSet(2, 4)));
Check.check("ListSet{3}.isSubsetOf(RangeSet(2, 4))", true, () -> new ListSet(3).isSubsetOf(r));
Check.check("RangeSet(5, 1) (empty).isSubsetOf(ListSet{})", true, () -> new RangeSet(5, 1).isSubsetOf(new ListSet()));
~~~
~~~solution
import java.util.*;

interface IntSet {
    boolean contains(int element);
    boolean isSubsetOf(IntSet otherSet);
}

class RangeSet implements IntSet {
    private final int lo, hi;

    RangeSet(int lo, int hi) { this.lo = lo; this.hi = hi; }

    @Override
    public boolean contains(int element) {
        return lo <= element && element <= hi;
    }

    @Override
    public boolean isSubsetOf(IntSet otherSet) {
        for (int x = lo; x <= hi; x++) {
            if (!otherSet.contains(x)) return false;
        }
        return true;
    }
}
~~~
```

Tutorial 6 ends with a "Check your understanding" quiz:

```quiz
From Tutorial 6. Which of these snippets compile? Select all.

~~~java
interface Animal {
    void makeSound();
}
class Dog implements Animal {
    public void makeSound() { System.out.println("bark!"); }
}
class Cow implements Animal {
    public void makeSound() { moo(); }
    public void moo() { System.out.println("moo!"); }
}
~~~

- [x] `Animal d = new Dog(); d.makeSound();`
- [ ] `Animal c = new Cow(); c.moo();` :: `c` is declared as an `Animal`, and `Animal` has no `moo`. The declared type decides what you may call, even though the object is a `Cow`.
- [x] `Animal c = new Cow(); c.makeSound();`
- [ ] `Animal a = new Animal(); a.makeSound();` :: You can't make an object of an interface directly: `makeSound` has no body. You need a class, or an anonymous class with braces that supplies the body.
- [x] `Animal x = new Animal() { public void makeSound() { System.out.println("chirp!"); } };`

> The three that compile print `bark!`, `moo!` (the object is a `Cow`, so `Cow`'s `makeSound` runs, and it calls `moo`) and, once `x.makeSound()` is called, `chirp!`. `c.moo()` fails because of the declared type, and `new Animal()` fails because an interface can't be made directly.
```

## From LB7.1: the Robot interface

Lab 7 gives this interface:

```java
/**
 * An instance of this interface represents a real-world Robot, which has a unique positive integer id.
 * Any Robot instance with id = 0 does not represent a real-world robot and is called a Null Robot.
 *
 * <p>The identifier returned by {@link #getId()} must be <strong>stable</strong>:
 * it should never change for the lifetime of the object.</p>
 */
public interface Robot {
    /**
     * Checks if this Robot is a Null Robot
     *
     * @return true iff the robot is NullRobot
     */
    boolean isNull();

    /**
     * Returns the unique ID of this Robot
     *
     * @return robot ID
     */
    public int getId();

    /**
     * Assign a job to this Robot.
     * A job is successfully added if the Robot can complete the job and
     * if the job has not already been assigned to this Robot.
     *
     * @param job the job to add, {@code job} is not null
     * @return true if the job was added and false otherwise.
     */
    boolean assignJob(Job job);

    /**
     * Remove a job from the job's assigned to this Robot.
     * @param job the job to remove, {@code job} is not null
     * @return true if the job was correctly removed and false otherwise.
     */
    boolean removeJob(Job job);

    /**
     * Obtain the set of jobs assigned to this Robot.
     * Changes to the returned set <strong>do not</strong> affect this
     * Robot.
     * @return the set of jobs assigned to this Robot.
     */
    Set<Job> getJobs();

    /**
     * Complete the jobs assigned to this Robot, and report
     * completion statistics:
     * <p>
     *     <ul>
     *         <li>the number of jobs completed</li>
     *         <li>the number of jobs that missed their deadlines</li>
     *         <li>the average completion time for each job</li>
     *     </ul>
     * </p>
     * @return the job completion statistics after all jobs are executed
     */
    SchedulerStats completeJobs();
}
```

```quiz
From LB7.1. Suppose that EDFRobot is a class that implements the Robot interface. The EDFRobot completes job in earliest deadline first order. Is EDFRobot a subtype of Robot?

- [ ] No :: Look at what `completeJobs` promises: it completes the jobs and reports statistics. It says nothing about the order, so any order keeps the promise.
- [x] Yes

> `EDFRobot` implements `Robot`, so it is a Java subtype. It is also a true subtype (assuming its other methods meet the spec), because `Robot`'s spec leaves the order open. Earliest deadline first is one of the orders the spec allows: a stronger postcondition, which is fine.
```

```quiz
From LB7.1. Suppose that the specification for completeJobs in Robot said that jobs were to be executed in shortest-job-first order. The EDFRobot class implements Robot and completes job in earliest deadline first order. Would the code compile assuming no other bugs? Is EDFRobot a subtype of Robot?

- [ ] No, No :: The compiler only checks signatures. `EDFRobot` has every method with the right types, so it compiles.
- [x] Yes, No
- [ ] Yes, Yes :: It compiles, but it breaks the spec: jobs must run shortest first, and `EDFRobot` runs them by deadline. A Java subtype is not automatically a true subtype.
- [ ] No, Yes :: It does compile. And a class that breaks the spec can't be a true subtype.

> Java checks names and types, never the order a method promises. So `EDFRobot` compiles and is a Java subtype of `Robot`. But its `completeJobs` breaks the new spec, so it is not a true subtype: a client relying on shortest-job-first gets surprised.
```

```quiz
From LB7.1. Suppose that the specification for completeJobs in Robot said that jobs were to be executed in shortest-job-first order. The SJFRobot1 class implements Robot and completes job in shortest-job-first order but breaks ties arbitrarily. Is SJFRobot1 a subtype of Robot?

- [x] Yes
- [ ] No :: The spec says shortest job first and says nothing about ties. Any tie-break keeps the promise.

> When two jobs are equally short, the spec allows either order. `SJFRobot1` always runs shorter jobs first, so it keeps the spec, whatever it does with ties.
```

```quiz
From LB7.1. Suppose that the specification for completeJobs in Robot said that jobs were to be executed in shortest-job-first order. The SJFRobot2 class implements Robot and completes job in shortest-job-first order but breaks ties using jobId. Is SJFRobot2 a subtype of Robot? Is SJFRobot2 a subtype of SJFRobot1?

- [ ] Yes, No :: `SJFRobot1`'s spec allows any tie-break. Breaking ties by `jobId` is one of those, so `SJFRobot2` keeps every promise `SJFRobot1` makes.
- [x] Yes, Yes
- [ ] No, No :: `SJFRobot2` runs shortest jobs first, so it keeps `Robot`'s spec. And its tie rule is one that `SJFRobot1`'s "arbitrary" allows.
- [ ] No, Yes :: It keeps `Robot`'s spec: shortest job first, with a tie rule the spec doesn't forbid.

> Compare the specs. `Robot`: shortest first. `SJFRobot1`: shortest first, any tie order. `SJFRobot2`: shortest first, ties by `jobId`. Each one promises at least as much as the one before, so `SJFRobot2`'s spec is stronger than both, and it is a true subtype of both. (For Java to let you use an `SJFRobot2` where an `SJFRobot1` is expected, it would also have to declare `extends SJFRobot1`.)
```

Next, the lab moves to points:

```java
/**
 * Represents an immutable point in two dimensions
 */
public record Point(double x, double y) {}

/**
 PointSet represents an immutable set of points
 */
public interface PointSet {
  /**
   * Check if point is in this PointSet
   * @return true iff an only point is in this PointSet and false otherwise
   */
  boolean contains(Point point);

  // returns the set of points inside, or on the edge of, a circle [spec may be incomplete]
  PointSet disk(Point center, double radius);

  // returns the set of points in the intersection of this PointSet and otherSet [spec may be incomplete]
  PointSet intersect(PointSet otherSet);

  // returns the set of points in the union of this PointSet and otherSet [spec may be incomplete]
  PointSet union(PointSet otherset);
}
```

```quiz
From LB7.1. What type of operation is intersect?

- [x] producer
- [ ] observer :: An observer returns information of a different type, like a `boolean`. `intersect` returns a whole new `PointSet`.
- [ ] mutator :: `PointSet` is immutable, so nothing changes `this`. `intersect` builds a new set.
- [ ] creator :: A creator makes a new object without taking one of the same type. `intersect` takes `this` and `otherSet`, both `PointSet`s.

> `intersect` takes existing `PointSet`s and returns a new `PointSet`, leaving both alone. That makes it a producer.
```

```quiz
From LB7.1. Suppose we have a class MutablePointSet that implements PointSet and looks like this:

~~~java
public class MutablePointSet implements PointSet {
  // implementation of methods in PointSet ...

  public void add(Point point) {
    // implementation of add
  }
}
~~~

Is MutablePointSet a subtype of PointSet?

- [ ] Yes :: A subtype may add methods, but the new method must not break a promise the parent makes. `PointSet` promises an immutable set, and `add` changes the set.
- [x] No

> It is a Java subtype (it compiles), but not a true subtype. `PointSet`'s spec says the set is immutable, and clients rely on that: they may share a `PointSet` or keep it as a result, trusting it never changes. `add` breaks that promise, the same way `setSize` broke "a square is a rectangle".
```

## New questions

```quiz
A new question. A parent method has this spec:

~~~java
// requires: list is sorted and not empty
// effects:  returns an index of x in list, or -1 if x is not in list
int find(List<Integer> list, int x)
~~~

Which overriding specs keep the subtype a true subtype? Select all.

- [x] `requires: list is not empty` / same effects
- [ ] `requires: list is sorted, not empty, and has no repeats` / same effects :: It asks more: an old client may pass `[1, 1, 2]`, which the parent allowed.
- [x] Same requires / `effects: returns the smallest index of x in list, or -1 if x is not in list`
- [ ] Same requires / `effects: returns an index of x in list; throws NoSuchElementException if x is not in list` :: The parent promised `-1` for a missing `x`. Throwing there is a new failure, even though it is unchecked and compiles.
- [ ] Same requires / `effects: returns an index of x, or -1 if x is not in the first 100 elements` :: For a long list with `x` at index 150, the parent promises 150 and this one may give `-1`. It promises less.

> Asks no more, promises no less. Dropping "sorted" widens the top. "The smallest index" is one of the indices the parent allowed, so it narrows the bottom. Demanding no repeats, throwing instead of `-1`, and searching only part of the list all break something an old client relied on.
```

```quiz
A new question. Which line throws an `ArrayStoreException` first?

~~~java
Object[] things = new Integer[3];   // line 1
things[0] = 7;                      // line 2
things[1] = "seven";                // line 3
things[2] = 7.0;                    // line 4
~~~

- [ ] Line 1 :: Arrays are covariant, so an `Integer[]` may sit in an `Object[]` variable. No store has happened yet.
- [ ] Line 2 :: `7` is boxed to an `Integer`, which fits an `Integer[]`.
- [x] Line 3
- [ ] Line 4 :: `7.0` would throw too (a `Double` is not an `Integer`), but line 3 throws first, so line 4 never runs.
- [ ] None: all four lines compile, so they all run. :: Compiling only means the types look fine as `Object[]`. Each store is checked at run time against the real array, an `Integer[]`.

> The array really is an `Integer[]`, whatever the variable says. Java checks every store as the program runs. `"seven"` is a `String`, not an `Integer`, so line 3 throws. A `List<Object> things = new ArrayList<Integer>()` would have been stopped at compile time instead.
```
