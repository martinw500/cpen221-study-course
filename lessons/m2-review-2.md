# Review: subtypes and equality

By the end of this lesson you can tell a true subtype from a false one by comparing specs, write a subtype that keeps its parent's promise, write an `equals` and `hashCode` that still work when the variable has the parent's type, and finish a class that uses both ideas.

The steps are mixed on purpose. In real work nobody tells you which idea a problem needs. If something feels rusty, the hints and the explanations after each question repeat the key point. Every question here is new.

## Step 1: Is it a true subtype?

Recall the rule. Java lets any class that `extends` another stand in for it. But a **true subtype** also keeps the parent's promises. Compare the child's spec with the parent's spec:

- The child may accept **more** inputs (a weaker precondition), never fewer.
- The child must promise **at least as much** (a stronger postcondition), never less.
- The child must not fail where the parent would not.

Here is the parent.

~~~java
class Ticket {
    // requires: age >= 0
    // effects: returns the discount in percent, from 0 to 50 (both included)
    public int discount(int age) { ... }
}
~~~

Six classes extend `Ticket` and override `discount`. Each has its own spec:

| Child | requires | effects (returns) | throws |
| --- | --- | --- | --- |
| A | `age >= 0` | always `10` | nothing |
| B | `age >= 18` | any value from 0 to 50 | nothing |
| C | any `int` | from 0 to 50; for a negative age it returns `0` | nothing |
| D | `age >= 0` | any value from 0 to 60 | nothing |
| E | `age >= 0` | any value from 25 to 50 | nothing |
| F | `age >= 0` | any value from 0 to 50 | `IllegalArgumentException` if `age > 120` |

```quiz
Which of the children A to F are true subtypes of `Ticket`? Select all.

- [x] A :: `10` is inside 0 to 50. The child promises something more exact, and the same inputs are allowed.
- [ ] B :: The child asks for `age >= 18`. A client following `Ticket`'s spec may pass `age = 5`, and B did not promise to handle it. The precondition got stronger, which is not allowed.
- [x] C :: It accepts every age the parent accepts, and more (negative ages). A weaker precondition is allowed, and for the parent's inputs it keeps the 0 to 50 promise.
- [ ] D :: A client may rely on "at most 50". D can return 60, so the postcondition got weaker.
- [x] E :: 25 to 50 is a smaller range inside 0 to 50. A stronger postcondition is allowed.
- [ ] F :: A new exception for an input the parent accepts (`age = 130`) is a new way to fail, so a client of `Ticket` can be surprised.

> Check the input side first (can the child accept less? then it is false), then the output side (can it promise less, or fail somewhere new? then it is false). Java compiles all six, so only the specs tell you.
```

Now see it from the client's side. `GateFee` (used in the exercise at the end) has this spec:

~~~java
// requires: stops >= 0
// effects: returns a fare in cents such that 0 <= fare <= 100 * (stops + 1)
public int fare(int stops)
~~~

```quiz
A test is written against a variable `GateFee g`. Which assertions are safe for **every** true subtype of `GateFee`? Select all.

- [x] `g.fare(2) <= 300` :: The spec promises `fare <= 100 * (2 + 1)`. Every true subtype keeps it.
- [ ] `g.fare(2) == 300` :: A subtype may return any value in the allowed range, such as `120`. The spec only gives a range.
- [x] `g.fare(0) >= 0` :: Zero is the lowest value the spec allows, and every true subtype keeps that.
- [ ] `g.fare(3) > g.fare(2)` :: The spec does not say the fare grows with the number of stops. A subtype could return the same value for both.
- [ ] `g.fare(-1)` throws an exception. :: `stops >= 0` is a precondition. For `-1` the spec says nothing, so the parent and any subtype may do anything.

> Only the promises in the spec are safe to test through the parent's type. What the parent's code happens to do (always 100 per stop) is not a promise, and a true subtype is free to do something else.
```

Now write one that follows the table.

```code
title: A child that follows the table
mode: class
hint: Row C and row E of the table are the model: accept every age, and promise a smaller range.
hint: Check `age >= 65` first and return `50`. Every other age, including negative ones, returns `25`.
hint: `public int discount(int age) { if (age >= 65) return 50; return 25; }`
Here is `Ticket` with its spec from above. Write `FlexTicket extends Ticket` with this spec, which is a true subtype:

- requires: nothing (any `int` age is allowed, including negative ones)
- effects: returns `50` if `age >= 65`, otherwise returns `25`
- throws: nothing

~~~starter
class Ticket {
    // requires: age >= 0
    // effects: returns the discount in percent, from 0 to 50 (both included)
    public int discount(int age) {
        if (age < 0) throw new IllegalArgumentException("age");
        return age >= 65 ? 50 : 0;
    }
}

class FlexTicket extends Ticket {
    @Override
    public int discount(int age) {
        return super.discount(age);
    }
}
~~~
~~~check
Check.check("Ticket t = new FlexTicket(); t.discount(30)", 25, () -> { Ticket t = new FlexTicket(); return t.discount(30); });
Check.check("t.discount(0)", 25, () -> { Ticket t = new FlexTicket(); return t.discount(0); });
Check.check("t.discount(65)", 50, () -> { Ticket t = new FlexTicket(); return t.discount(65); });
Check.check("t.discount(64)", 25, () -> { Ticket t = new FlexTicket(); return t.discount(64); });
Check.check("t.discount(-7) does not throw", 25, () -> {
    Ticket t = new FlexTicket();
    try { return t.discount(-7); } catch (RuntimeException e) { return -1; }
});
Check.check("every allowed age stays in 0 to 50", true, () -> {
    Ticket t = new FlexTicket();
    for (int age = 0; age <= 130; age++) {
        int d = t.discount(age);
        if (d < 0 || d > 50) return false;
    }
    return true;
});
~~~
~~~solution
class Ticket {
    // requires: age >= 0
    // effects: returns the discount in percent, from 0 to 50 (both included)
    public int discount(int age) {
        if (age < 0) throw new IllegalArgumentException("age");
        return age >= 65 ? 50 : 0;
    }
}

class FlexTicket extends Ticket {
    @Override
    public int discount(int age) {
        if (age >= 65) return 50;
        return 25;
    }
}
~~~
```

## Step 2: equals through a parent-typed variable

Now equality. A class is a **value** when two objects with the same fields stand for the same thing. For such a class you write `equals(Object)` and `hashCode()` together, using the same fields. Two reminders:

- `equals` must take an `Object`. A method `equals(Locker other)` only *overloads* it. Code that holds an `Object`, and every `HashSet`, will not call it.
- If a subclass adds no state, objects of the subclass and parent with the same fields should be equal. `o.getClass()` gives the exact class `o` was made with (`new VipLocker(...)` gives `VipLocker`), so a `getClass()` check says "no" to that. `o instanceof Locker` is true for a `Locker` and for any subclass of it, so it says "yes".

Here is the class for the next two tasks. A `VipLocker` is just a `Locker` that also has a label. It adds no fields to compare.

```java
class Locker {
    final String building;
    final int number;
    Locker(String building, int number) { ... }
}

class VipLocker extends Locker {
    VipLocker(String building, int number) { super(building, number); }
    String label() { return "VIP"; }
}
```

A `Locker` and a `VipLocker` with the same building and number are the same locker.

```quiz
Which `equals(Object o)` bodies for `Locker` make a `Locker` and a `VipLocker` with the same building and number equal, in both directions, and also return `false` for `null` and for a `String`? Select all.

- [x] `if (!(o instanceof Locker l)) return false; return building.equals(l.building) && number == l.number;`
- [x] `return o instanceof Locker l && building.equals(l.building) && number == l.number;`
- [ ] `if (o == null || getClass() != o.getClass()) return false; Locker l = (Locker) o; return building.equals(l.building) && number == l.number;` :: A `Locker` and a `VipLocker` have different classes, so this says `false` for two lockers that are the same.
- [ ] `Locker l = (Locker) o; return building.equals(l.building) && number == l.number;` :: A `String` makes the cast throw `ClassCastException`, and `null` makes `building.equals(l.building)` throw. `equals` must return `false` for both.
- [ ] `return o instanceof Locker l && building == l.building && number == l.number;` :: `==` on two `String`s asks "same object?". Two lockers built with `new String("B2")` look the same but compare as different.

> `instanceof` is false for `null` and for any other class, so it handles those cases. It is also true for a subclass object, so the parent's `equals` works for the child. The first two bodies are the same check, written on two lines or one; `&&` stops at the first `false`, so `l` is only used when the `instanceof` was true.
```

```code
title: Locker equals and hashCode
mode: class
hint: The old method takes a `Locker`. Change the parameter to `Object`, and add `@Override` so Java checks it.
hint: `if (!(o instanceof Locker l)) return false;` then compare `building.equals(l.building)` and `number == l.number`.
hint: `hashCode` uses the same two fields: `return Objects.hash(building, number);`
`Locker.equals` below is not an override, and `hashCode` is not written. Fix both, so that checks through `Locker` and `Object` variables, and sets, agree. Don't change `VipLocker`.

~~~starter
import java.util.*;

class Locker {
    final String building;
    final int number;

    Locker(String building, int number) {
        this.building = building;
        this.number = number;
    }

    public boolean equals(Locker other) {
        return building.equals(other.building) && number == other.number;
    }
}

class VipLocker extends Locker {
    VipLocker(String building, int number) {
        super(building, number);
    }

    String label() {
        return "VIP";
    }
}
~~~
~~~check
Check.check("Locker a = new Locker(B2, 7); Object b = new Locker(B2, 7); a.equals(b)", true, () -> {
    Locker a0 = new Locker("B2", 7);
    Object b0 = new Locker("B2", 7);
    return a0.equals(b0);
});
Check.check("a Locker equals a VipLocker with the same fields", true, () -> {
    Locker a1 = new Locker("B2", 7);
    Locker v1 = new VipLocker("B2", 7);
    return a1.equals(v1);
});
Check.check("a VipLocker equals a Locker with the same fields", true, () -> {
    Locker a2 = new Locker("B2", 7);
    Locker v2 = new VipLocker("B2", 7);
    return v2.equals(a2);
});
Check.check("a different number is not equal", false, () -> {
    Object other3 = new Locker("B2", 8);
    return new Locker("B2", 7).equals(other3);
});
Check.check("equals(null) and equals(String) are false", false, () -> {
    Locker a4 = new Locker("B2", 7);
    Object s4 = "B2";
    return a4.equals((Object) null) || a4.equals(s4);
});
Check.check("equal lockers have the same hashCode", true, () -> {
    Locker a5 = new Locker("B2", 7);
    Locker v5 = new VipLocker(new String("B2"), 7);
    return a5.hashCode() == v5.hashCode();
});
Check.check("HashSet<Locker> contains a VipLocker equal to a stored Locker", true, () -> {
    Set<Locker> set6 = new HashSet<>();
    set6.add(new Locker("B2", 7));
    return set6.contains(new VipLocker("B2", 7));
});
~~~
~~~solution
import java.util.*;

class Locker {
    final String building;
    final int number;

    Locker(String building, int number) {
        this.building = building;
        this.number = number;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Locker l)) return false;
        return building.equals(l.building) && number == l.number;
    }

    @Override
    public int hashCode() {
        return Objects.hash(building, number);
    }
}

class VipLocker extends Locker {
    VipLocker(String building, int number) {
        super(building, number);
    }

    String label() {
        return "VIP";
    }
}
~~~
```

```quiz
Someone changes `Locker.equals` to the `getClass()` version from the quiz (the second option), and keeps `hashCode` as `Objects.hash(building, number)`. Then:

~~~java
Set<Locker> set = new HashSet<>();
set.add(new Locker("B2", 7));
Locker v = new VipLocker("B2", 7);
System.out.println(set.contains(v));
System.out.println(v.equals(new Locker("B2", 7)));
~~~

What does it print? Type the two words with a space between.

= false false
hint: `contains` finds the right bucket with `hashCode`, then asks `equals`. What does the `getClass()` version answer for a `Locker` and a `VipLocker`?

> The hash codes match, so `contains` looks in the right bucket. But then it calls `equals`, and the `getClass()` version says the two classes differ, so the answer is `false`. The second line is `false` for the same reason. Same hash is not enough: `equals` has the last word, so the two must agree about what counts as the same value.
```

## Step 3: Put it together with GateFee

The exercise uses both halves of this lesson. `OffPeakFee extends GateFee` must be a true subtype: its `fare` returns exactly `40 * (stops + 1)`, which is inside the parent's range `0` to `100 * (stops + 1)` for every `stops >= 0`. `Badge` is an immutable value: two badges are equal when the line and the zone are equal. Equal badges must have the same hash code, `equals(null)` is false, and a badge is not equal to a value of another class. Do not change `GateFee.fare`.

```exercise
title: A fare subtype and a badge value
file: src/main/java/practice/adts/GateFee.java
smoke: practice.adts.GateFeeSmokeTest
grade: practice.adts.GateFeeGradeTest
solution: solutions/GateFee.java
```

## Recap

- A child is a true subtype if it accepts at least what the parent accepts, promises at least what the parent promises, and fails nowhere new. Java does not check this: you compare specs.
- Through a parent-typed variable, only the parent's spec is safe to rely on, never what its code happens to do.
- `equals` takes an `Object`. Write it with `instanceof` so `null`, other classes and subclasses with no new state all give the right answer.
- `hashCode` uses the same fields as `equals`. A `HashSet` uses the hash to find the bucket and then `equals` to decide, so both must agree.
