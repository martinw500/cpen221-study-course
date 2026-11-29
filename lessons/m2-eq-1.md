# Writing equals

```video
-H0cHtZSics | equals and hashcode contract in Java · Siva Reddy · 11 min
```

By the end of this lesson you can write a correct `equals` method for a class, avoid the trap that makes `equals(MyType)` silently do nothing, and say which rules `equals` must follow.

## Step 1: What should "equal" mean?

Two reminders from Module 0. `==` on objects asks "are these the same object?" (do both arrows lead to one object). `.equals` is the question "do these have the same value?", but only if the class says what "same value" means. A **record** writes that for you. A plain class gets Java's free `equals`, and the free one is just `==` again.

So for your own class you write `equals`. First you must decide what "the same value" means. In the lesson "The abstraction function" (`m2-ri-3`) you met the **abstraction function**: the rule that turns a class's fields (its rep) into the **abstract value** the client thinks about. The answer here is built on it: **two objects are equal when they stand for the same abstract value.**

That is not always "all the fields match". A `Time(hours, minutes)` that is allowed to hold `Time(0, 90)` and `Time(1, 30)` has different fields but means the same moment: one and a half hours.

```code
mode: class
title: Same time?
hint: The abstract value is a number of minutes. Turn each `Time` into one.
hint: `a.hours * 60 + a.minutes` is the total minutes of `a`.
hint: `return a.hours * 60 + a.minutes == b.hours * 60 + b.minutes;`
A `Time` holds `hours` and `minutes`, and `minutes` may be more than 59. Two times stand for the same length of time when their total minutes are the same. Write `static boolean sameTime(Time a, Time b)` in `Times` that says whether two times are the same. (This is a helper outside the class. You will move the idea into `equals` soon.)

~~~starter
class Time {
    final int hours;
    final int minutes;

    Time(int hours, int minutes) {
        this.hours = hours;
        this.minutes = minutes;
    }
}

class Times {
    static boolean sameTime(Time a, Time b) {
        return false;
    }
}
~~~
~~~check
Check.check("sameTime(Time(1, 30), Time(0, 90))", true, () -> Times.sameTime(new Time(1, 30), new Time(0, 90)));
Check.check("sameTime(Time(1, 30), Time(1, 30))", true, () -> Times.sameTime(new Time(1, 30), new Time(1, 30)));
Check.check("sameTime(Time(2, 0), Time(1, 30))", false, () -> Times.sameTime(new Time(2, 0), new Time(1, 30)));
Check.check("sameTime(Time(1, 0), Time(0, 1))", false, () -> Times.sameTime(new Time(1, 0), new Time(0, 1)));
~~~
~~~solution
class Time {
    final int hours;
    final int minutes;

    Time(int hours, int minutes) {
        this.hours = hours;
        this.minutes = minutes;
    }
}

class Times {
    static boolean sameTime(Time a, Time b) {
        return a.hours * 60 + a.minutes == b.hours * 60 + b.minutes;
    }
}
~~~
```

Some classes are not values at all, and for them the free `equals` is exactly right. A running thread or an open network connection is one particular thing. Two connections to the same address are still two connections.

```quiz
Which of these should keep Java's free `equals` ("same object?")? Select all.

- [x] A class for an open network connection.
- [x] A class for one running thread.
- [ ] A class for an amount of money, like `Money(500)` meaning five dollars. :: Two `Money(500)` objects are interchangeable. Anyone holding one would say they are the same amount, so `equals` should say so too.
- [ ] A class for a point `Point(3, 4)` on a grid. :: Two points with the same coordinates are the same place. That is a value, so it needs an `equals` that compares the values.

> Ask: "if I swap this object for another that looks the same, does anything change?" For money and points, no, so they are values and need their own `equals`. For a connection or a thread, yes: each one is a particular thing, and "same object?" is the right question.
```

## Step 2: The recipe

Here is the shape of a correct `equals` for a value class. `Card` is a playing card with a `rank` and a `suit`, both `String`s.

```java
final class Card {
    private final String rank;
    private final String suit;

    Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Card c)) return false;
        return rank.equals(c.rank) && suit.equals(c.suit);
    }
}
```

Go through it line by line:

- `@Override` and the parameter `Object o`: this is the method every class inherits from `Object`, so it has to take any object. (Step 3 shows what goes wrong with any other parameter type.)
- `o instanceof Card c` is `true` when `o` really is a `Card`, and it also names it `c`, so you can use `c.rank` without a cast. It is `false` when `o` is `null` or some other type, so those cases return `false` instead of crashing.
- The last line compares the parts that make up the value. The parts are `String`s, so they use `.equals`, not `==`. (`==` on two `String`s asks "same object?", and two equal-looking `String`s can be separate objects.)
- The class is `final` so that nobody can write a subclass. Step 4 shows why that matters.

```code
mode: class
title: Equal cards
hint: Start with the check that `o` is a `Card`: `if (!(o instanceof Card c)) return false;`.
hint: After that line `c` is a `Card`. Compare `rank` with `.equals`, not `==`.
hint: `return rank.equals(c.rank) && suit.equals(c.suit);`
Finish `equals` in `Card`. Two cards are equal when they have the same rank and the same suit.

~~~starter
final class Card {
    private final String rank;
    private final String suit;

    Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }
}
~~~
~~~check
Card king = new Card("K", "hearts");
Check.check("king.equals(king)", true, () -> king.equals(king));
Check.check("K hearts equals another K hearts", true, () -> king.equals(new Card("K", "hearts")));
Check.check("K hearts equals a K hearts built from new Strings", true, () -> king.equals(new Card(new String("K"), new String("hearts"))));
Check.check("K hearts vs Q hearts", false, () -> king.equals(new Card("Q", "hearts")));
Check.check("K hearts vs K spades", false, () -> king.equals(new Card("K", "spades")));
Check.check("king.equals(null)", false, () -> king.equals(null));
Check.check("king.equals(\"K hearts\"), a String", false, () -> king.equals("K hearts"));
~~~
~~~solution
final class Card {
    private final String rank;
    private final String suit;

    Card(String rank, String suit) {
        this.rank = rank;
        this.suit = suit;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Card c)) return false;
        return rank.equals(c.rank) && suit.equals(c.suit);
    }
}
~~~
```

Back to the rule from Step 1: the comparison follows the abstract value, which may be fewer than all the fields. Say a `Reading` holds `sensor` (the name of the device, only a label) and `degrees`. If the spec says "two readings are equal when they show the same number of degrees", then `equals` compares `degrees` and ignores `sensor`.

```code
mode: class
title: Equal readings
hint: Use the same first line as `Card`: if `o` is not a `Reading`, return `false`.
hint: The spec says only `degrees` matters, so do not compare `sensor` at all.
hint: `return degrees == r.degrees;` (these are `int`s, so `==` is right here).
Write `equals` in `Reading`. Two readings are equal when they have the same `degrees`, whatever their `sensor` names are.

~~~starter
final class Reading {
    private final String sensor;
    private final int degrees;

    Reading(String sensor, int degrees) {
        this.sensor = sensor;
        this.degrees = degrees;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }
}
~~~
~~~check
Reading kitchen = new Reading("kitchen", 20);
Check.check("kitchen 20 equals itself", true, () -> kitchen.equals(kitchen));
Check.check("kitchen 20 equals garage 20", true, () -> kitchen.equals(new Reading("garage", 20)));
Check.check("kitchen 20 vs kitchen 21", false, () -> kitchen.equals(new Reading("kitchen", 21)));
Check.check("kitchen 20 equals null", false, () -> kitchen.equals(null));
Check.check("kitchen 20 equals the Integer 20", false, () -> kitchen.equals(Integer.valueOf(20)));
~~~
~~~solution
final class Reading {
    private final String sensor;
    private final int degrees;

    Reading(String sensor, int degrees) {
        this.sensor = sensor;
        this.degrees = degrees;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Reading r)) return false;
        return degrees == r.degrees;
    }
}
~~~
```

```quiz
Which `equals` for `Card` is correct?

- [ ] `Card c = (Card) o; return rank.equals(c.rank) && suit.equals(c.suit);` :: The cast fails with a `ClassCastException` when `o` is a `String` or any other type, and `c.rank` crashes when `o` is `null`. `equals` must answer `false` for those, not crash.
- [ ] `return o instanceof Card c && rank == c.rank && suit == c.suit;` :: `==` on `String`s asks "same object?". `new Card(new String("K"), ...)` has equal-looking letters in a different object, so this says `false` for two cards that are equal.
- [x] `return o instanceof Card c && rank.equals(c.rank) && suit.equals(c.suit);`
- [ ] `return o instanceof Card;` :: This says every `Card` equals every other `Card`, whatever its rank and suit.

> The correct one first checks the type (which also handles `null`), and then compares the parts that make up the value with `.equals`. It is the same method as in the recipe, written on one line.
```

Note: a class that writes `equals` must also write `hashCode`. The next lesson explains why and how. This lesson is about `equals` alone.

## Step 3: The overloading trap

Here is a version of `equals` that looks fine and quietly does nothing.

```java
class Money {
    final int cents;
    Money(int cents) { this.cents = cents; }

    public boolean equals(Money m) {          // parameter is Money, not Object
        return cents == m.cents;
    }
}
```

The parameter type is `Money`, not `Object`. In Module 0 you saw that this makes it an **overload**: a second method that sits next to the inherited `equals(Object)`, and replaces nothing. Java picks between overloads at compile time, from the declared types. `money1.equals(money2)` with two `Money` variables finds the new one. But every library class that asks "are these equal?", such as `List.contains`, `HashSet` and `assertEquals`, only knows `equals(Object)`. It calls that one, finds the free version, and gets `false` for equal-looking objects.

```java
List<Money> wallet = new ArrayList<>();
wallet.add(new Money(500));
wallet.contains(new Money(500));        // false: contains calls equals(Object), the free one
```

The compiler gives no warning. The fix is to type `@Override` above `equals`. If the method does not really override something, `@Override` makes the compiler stop with an error.

```quiz
`Money` is the class above, with `equals(Money m)`. What does this print? Type the two words with a space between.

~~~java
List<Money> wallet = new ArrayList<>();
wallet.add(new Money(500));
System.out.println(wallet.contains(new Money(500)) + " " + wallet.get(0).equals(new Money(500)));
~~~

= false true
hint: The first call goes through `List.contains`, which only knows `equals(Object)`. The second is called directly on a variable of type `Money`.
> `contains` uses `equals(Object)`, which `Money` never overrode, so it uses the free "same object?" version: `false`. The second call has `Money` as both declared types, so Java picks the overload `equals(Money)`: `true`. The same two objects get two different answers depending on who asks. That is why one `equals` method with `Object` is the only safe version.
```

```code
mode: class
title: Make it an override
hint: Put `@Override` above the method and press Check. The compiler error tells you it overrides nothing.
hint: An override must have the same parameter type as the method it replaces, which is `Object`.
hint: Change the parameter to `Object o`, add the `instanceof` check from Step 2, and compare `cents`.
`Money`'s `equals` is an overload, so `List.contains` ignores it. Fix `Money` so that it overrides `equals(Object)`, and put `@Override` above it. Two `Money`s are equal when they have the same `cents`.

~~~starter
final class Money {
    final int cents;

    Money(int cents) {
        this.cents = cents;
    }

    public boolean equals(Money m) {
        return cents == m.cents;
    }
}
~~~
~~~check
import java.util.*;
Money five = new Money(500);
Object oa = new Money(500);
Object ob = new Money(500);
Check.check("a.equals(b), both declared Object", true, () -> oa.equals(ob));
Check.check("List.of(five).contains(new Money(500))", true, () -> List.of(five).contains(new Money(500)));
Check.check("five.equals(new Money(501))", false, () -> five.equals(new Money(501)));
Check.check("five.equals(null)", false, () -> five.equals(null));
Check.check("five.equals(\"500\"), a String", false, () -> five.equals("500"));
~~~
~~~solution
final class Money {
    final int cents;

    Money(int cents) {
        this.cents = cents;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Money m)) return false;
        return cents == m.cents;
    }
}
~~~
```

## Step 4: The rules equals must follow

`equals` has a contract. For objects that are not `null`:

- **Reflexive:** `x.equals(x)` is always `true`.
- **Symmetric:** `x.equals(y)` and `y.equals(x)` give the same answer.
- **Transitive:** if `x.equals(y)` and `y.equals(z)`, then `x.equals(z)`.
- **Consistent:** asking again gives the same answer, as long as the objects have not changed.
- **Never equal to null:** `x.equals(null)` is `false`.

These are the rules of "being the same" in everyday life, and library code depends on them. A set that asks `a.equals(b)` and a set that asks `b.equals(a)` must get one answer.

Writing `equals` by hand for a **non-final** class is where symmetry breaks. Say `Point(x, y)` compares `x` and `y`, and then someone adds a subclass `ColorPoint` with a `color`, whose `equals` compares `x`, `y` and `color`:

```java
class Point {
    final int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Point p)) return false;
        return x == p.x && y == p.y;
    }
}

class ColorPoint extends Point {
    final String color;
    ColorPoint(int x, int y, String color) { super(x, y); this.color = color; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ColorPoint c)) return false;
        return x == c.x && y == c.y && color.equals(c.color);
    }
}
```

Take `p = new Point(1, 2)` and `cp = new ColorPoint(1, 2, "red")`. `p.equals(cp)` is `true`: `cp` is a `Point` with the same `x` and `y`. But `cp.equals(p)` is `false`: `p` is not a `ColorPoint`. The same two objects give different answers depending on which one you ask. The code compiles and runs.

```code
mode: class
title: Test for symmetry
hint: Call `equals` both ways round: `a.equals(b)` and `b.equals(a)`.
hint: The helper should say `true` when the two answers match, and `false` when they differ.
hint: `return a.equals(b) == b.equals(a);`
`Point` and `ColorPoint` are written for you, as above. Do not change them. Write `static boolean symmetric(Object a, Object b)` in `ContractTest`. It returns `true` when `a.equals(b)` and `b.equals(a)` give the same answer, and `false` when they differ.

~~~starter
class Point {
    final int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Point p)) return false;
        return x == p.x && y == p.y;
    }
}

class ColorPoint extends Point {
    final String color;
    ColorPoint(int x, int y, String color) { super(x, y); this.color = color; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ColorPoint c)) return false;
        return x == c.x && y == c.y && color.equals(c.color);
    }
}

class ContractTest {
    static boolean symmetric(Object a, Object b) {
        return true;
    }
}
~~~
~~~check
Point p = new Point(1, 2);
Point cp = new ColorPoint(1, 2, "red");
Check.check("symmetric(Point(1,2), ColorPoint(1,2,red))", false, () -> ContractTest.symmetric(p, cp));
Check.check("symmetric(ColorPoint(1,2,red), Point(1,2))", false, () -> ContractTest.symmetric(cp, p));
Check.check("symmetric(Point(1,2), Point(1,2))", true, () -> ContractTest.symmetric(p, new Point(1, 2)));
Check.check("symmetric(Point(1,2), Point(5,5))", true, () -> ContractTest.symmetric(p, new Point(5, 5)));
Check.check("symmetric(two red ColorPoints)", true, () -> ContractTest.symmetric(cp, new ColorPoint(1, 2, "red")));
~~~
~~~solution
class Point {
    final int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Point p)) return false;
        return x == p.x && y == p.y;
    }
}

class ColorPoint extends Point {
    final String color;
    ColorPoint(int x, int y, String color) { super(x, y); this.color = color; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ColorPoint c)) return false;
        return x == c.x && y == c.y && color.equals(c.color);
    }
}

class ContractTest {
    static boolean symmetric(Object a, Object b) {
        return a.equals(b) == b.equals(a);
    }
}
~~~
```

A tempting patch: let `ColorPoint.equals` ignore the color when the other object is a plain `Point`.

```quiz
Now `ColorPoint.equals(o)` works like this: if `o` is a `ColorPoint`, compare `x`, `y` and `color`. If `o` is any other `Point`, compare only `x` and `y`. Let `p = Point(1, 2)`, `red = ColorPoint(1, 2, "red")` and `blue = ColorPoint(1, 2, "blue")`. What is true?

- [ ] Everything is fixed: symmetry now holds, so the contract is satisfied. :: Symmetry does hold now, but check the other rules too.
- [x] `red.equals(p)` and `p.equals(blue)` are both `true`, but `red.equals(blue)` is `false`, so transitivity breaks.
- [ ] `red.equals(blue)` is `true`, because both are equal to `p`. :: Two `ColorPoint`s still compare their colors, so `red` and `blue` are different. That is exactly the problem: both are equal to `p`, but not to each other.
- [ ] `p.equals(red)` is `false`, so symmetry still breaks. :: `p.equals(red)` compares `x` and `y` only, so it is `true`, matching `red.equals(p)`.

> The patch fixes symmetry and breaks transitivity: `red = p` and `p = blue`, but `red != blue`. No `equals` in a non-final class can safely add a field to the comparison. The two real fixes are to make `Point` `final` (no subclass, no problem), or to use composition: a `ColorPoint` that has a `Point` field and does not extend it (see `m2-sub-4`).
```

## Step 5: Put it together

A `Fraction` stores a numerator `num` and a denominator `den`, and its abstract value is the number `num / den`. The rep is not unique: `1/2` and `2/4` are different fields for the same value. The class keeps `den > 0`, so the sign is always in `num`.

To compare `a/b` and `c/d` without division (which would round), cross-multiply: `a/b == c/d` exactly when `a * d == c * b`.

```code
mode: class
title: Equal fractions
hint: Start with `if (!(o instanceof Fraction f)) return false;`.
hint: Do not compare `num` with `f.num` and `den` with `f.den`: `1/2` and `2/4` would come out different.
hint: `return num * f.den == f.num * den;`
Write `equals` for `Fraction`. Two fractions are equal when they stand for the same number, so `1/2` equals `2/4`.

~~~starter
final class Fraction {
    private final int num;
    private final int den;

    // requires: den > 0
    Fraction(int num, int den) {
        if (den <= 0) throw new IllegalArgumentException("den must be positive");
        this.num = num;
        this.den = den;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Fraction f)) return false;
        return num == f.num && den == f.den;
    }
}
~~~
~~~check
Fraction half = new Fraction(1, 2);
Check.check("1/2 equals 2/4", true, () -> half.equals(new Fraction(2, 4)));
Check.check("1/2 equals 50/100", true, () -> half.equals(new Fraction(50, 100)));
Check.check("1/2 equals itself", true, () -> half.equals(half));
Check.check("-1/2 equals -2/4", true, () -> new Fraction(-1, 2).equals(new Fraction(-2, 4)));
Check.check("0/5 equals 0/3", true, () -> new Fraction(0, 5).equals(new Fraction(0, 3)));
Check.check("1/2 vs 1/3", false, () -> half.equals(new Fraction(1, 3)));
Check.check("1/2 vs -1/2", false, () -> half.equals(new Fraction(-1, 2)));
Check.check("1/2 equals null", false, () -> half.equals(null));
Check.check("1/2 equals the String \"1/2\"", false, () -> half.equals("1/2"));
Object o = new Fraction(3, 6);
Check.check("1/2 equals an Object holding 3/6", true, () -> half.equals(o));
~~~
~~~solution
final class Fraction {
    private final int num;
    private final int den;

    // requires: den > 0
    Fraction(int num, int den) {
        if (den <= 0) throw new IllegalArgumentException("den must be positive");
        this.num = num;
        this.den = den;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Fraction f)) return false;
        return num * f.den == f.num * den;
    }
}
~~~
```

```quiz
Someone writes "close enough" `equals` for whole numbers stored in a class `Level(int n)`: `Level` objects are equal when their `n` differ by at most 1. Which contract rule breaks? (Think of `Level(0)`, `Level(1)` and `Level(2)`.)

- [ ] Reflexive :: `Level(n)` differs from itself by 0, so it is equal to itself.
- [ ] Symmetric :: The difference between `a` and `b` is the same as between `b` and `a`, so the answers always match.
- [x] Transitive
- [ ] Consistent :: Nothing changes between calls, so asking twice gives the same answer both times.

> `Level(0)` equals `Level(1)`, and `Level(1)` equals `Level(2)`, but `Level(0)` does not equal `Level(2)`. "Close enough" is not a kind of "the same", because the sameness does not carry along a chain. If an `equals` can break the chain like this, a set cannot decide which objects are duplicates.
```

## Recap

- `==` asks "same object?". `equals` should ask "same abstract value?", where the abstract value is what the fields stand for. Fields can differ for equal values (`Time(0, 90)` and `Time(1, 30)`, `1/2` and `2/4`), and some fields (a label) may not count at all.
- The recipe: `@Override public boolean equals(Object o)`, then `if (!(o instanceof T t)) return false;`, then compare the value parts, using `.equals` for objects like `String`.
- `equals(MyType)` is an overload, not an override. `List.contains` and the other library classes ignore it. `@Override` turns the mistake into a compile error.
- `equals` must be reflexive, symmetric, transitive, consistent, and `false` for `null`. Adding a field in a subclass breaks symmetry or transitivity, so make value classes `final`.
- A class that writes `equals` must also write `hashCode`. That is the next lesson.
