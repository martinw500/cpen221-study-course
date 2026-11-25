# Module 2 practice

Mixed questions on everything in Module 2: mutability, ADTs, rep invariants, abstraction functions, subtypes and equality. They are new questions in the shape of the quiz ones. Try each before you look at the answer.

At the end there is a programming question: build a complete immutable ADT, with a rep invariant, defensive copies, and `equals` and `hashCode`.

## Mutability and aliasing

```quiz
What is `b[0]` at the end?

~~~java
int[] a = {1, 2};
int[] b = a;
b[0] = 9;
a = new int[] {5};
~~~
= 9
> `b = a` makes both point at the same array. `b[0] = 9` changes that array. Then `a = new int[] {5}` only moves `a` to a new array; `b` still points at the original, which holds 9.
```

```quiz
What does `s` contain after `f(s)`?

~~~java
static void f(StringBuilder sb) {
    sb.append("x");
    sb = new StringBuilder("y");
    sb.append("z");
}

StringBuilder s = new StringBuilder("a");
f(s);
~~~
= ax
> `sb.append("x")` follows the arrow to your object: `"ax"`. Then `sb` is pointed at a brand-new builder, and `"z"` goes there. Your `s` never moved, so it is `"ax"`.
```

```quiz
Which classes have representation exposure? Select all.

~~~java
// P
private final int[] scores;
public P(int[] s) { scores = s.clone(); }
public int[] scores() { return scores; }

// Q
private final List<String> names;
public Q(List<String> n) { names = new ArrayList<>(n); }
public List<String> names() { return Collections.unmodifiableList(names); }

// R
private final List<String> names;
public R(List<String> n) { names = Collections.unmodifiableList(n); }
public List<String> names() { return names; }

// S
private final String label;
public S(String l) { label = l; }
public String label() { return label; }
~~~
- [x] P
- [ ] Q
- [x] R
- [ ] S
> P copies on the way in but returns its own array, and `final` does not stop `scores()[0] = 99`. R stores a read-only view of the caller's list: the caller can still change it. Q copies in and returns a view that nobody else can change underneath. S stores a `String`, which is immutable, so sharing it is harmless.
```

## ADTs

```quiz
An immutable `Polynomial` ADT. Which operations are **producers**? Select all.
- [ ] `new Polynomial(int[] coefficients)`
- [x] `p.derivative()`, which returns a `Polynomial`
- [x] `p.plus(q)`, which returns a `Polynomial`
- [ ] `p.degree()`, which returns an `int`
- [ ] `p.evaluate(2.0)`, which returns a `double`
> A producer takes a `Polynomial` and returns a new `Polynomial`: `derivative` and `plus`. The constructor takes an `int[]`, not a polynomial, so it is a creator. `degree` and `evaluate` return other types: observers. An immutable type has no mutators.
```

```quiz
Which of these specs for a `Calendar` ADT break representation independence? Select all.
- [x] `effects: adds e to the end of the events ArrayList`
- [ ] `effects: after this call, e is one of the events in this calendar`
- [x] `returns: the private events field`
- [ ] `returns: the number of events in this calendar`
> The first and third name the representation (an `ArrayList`, a field), so the implementer can never switch reps without breaking clients. The others describe only the abstract value, a set of events.
```

## Rep invariants and abstraction functions

A `Fraction` is stored as two ints:

```text
private final int num, den;
RI: den > 0, and num and den have no common factor greater than 1
AF: the rational number num / den
```

```quiz
Which reps satisfy the `Fraction` RI? Select all.
- [x] `num = 1, den = 2`
- [ ] `num = 2, den = 4`
- [x] `num = -1, den = 2`
- [ ] `num = 1, den = -2`
- [x] `num = 0, den = 1`
- [ ] `num = 0, den = 5`
> `2/4` shares the factor 2. `1/-2` has a negative denominator. `0/5` shares the factor 5 (5 divides both 0 and 5), so zero must be stored as `0/1`. The others follow both rules.
```

```quiz
Under that RI, is the `Fraction` AF injective (exactly one legal rep for each rational number)?
- [x] Yes
- [ ] No, because 1/2 and 2/4 are the same number
> The RI forces lowest terms and a positive denominator, so `2/4` and `-1/-2` are not legal reps. Each rational number has exactly one legal rep. Without the RI, the AF would be many-to-one.
```

```quiz
A `Counter` has `private int count;` with RI `count >= 0`. Its methods are `inc()` (adds 1), `dec()` (subtracts 1) and `get()`. A test finds `get()` returning -1. Which method must be fixed?
- [ ] `get`, because it returned the illegal value
- [x] `dec`, because it is the only method that can make `count` negative
- [ ] `inc`, because it should have kept the count higher
> An observer cannot break the RI, it only shows that it is already broken. `inc` keeps count non-negative. `dec` on a count of 0 makes it -1, so `dec` must check first (or the spec must forbid calling it on 0).
```

```quiz
A `CharSet` stored as a list with RI "no nulls, no duplicates". Its spec says `insert(c)` adds `c` to the set. Someone writes `public void insert(Character c) { }` (it does nothing). Which statements are true? Select all.
- [x] It preserves the RI
- [x] It does not satisfy its spec
- [ ] It is correct, because an operation only needs to preserve the RI
> Doing nothing cannot create a null or a duplicate, so the RI still holds. But afterwards `AF(rep)` does not contain `c`, so the spec is broken. Every operation has two jobs: keep the RI, and meet the spec through the AF.
```

## Subtypes

```quiz
`Bird.fly()` says `effects: this bird's altitude becomes greater than 0`. `Penguin extends Bird` overrides `fly()` to throw `UnsupportedOperationException`. Is `Penguin` a true subtype of `Bird`?
- [ ] Yes, because it compiles and the exception is unchecked
- [x] No, because it does not keep the parent's postcondition
- [ ] Yes, because penguins are birds
> Code written for `Bird` may call `fly()` and rely on the altitude going up. A `Penguin` throws instead. A new failure on an input the parent accepted weakens the postcondition. Being a bird in real life does not make it a behavioural subtype.
```

```quiz
The parent's method says `requires: x > 0`, `effects: returns a value >= 0`. Which overrides are allowed in a true subtype? Select all.
- [x] `requires: x >= 0`, `effects: returns a value >= 0`
- [x] `requires: x > 0`, `effects: returns a value > 0`
- [ ] `requires: x > 10`, `effects: returns a value >= 0`
- [ ] `requires: x > 0`, `effects: returns any int`
> The first accepts more inputs (weaker precondition) with the same promise. The second promises more (stronger postcondition). The third refuses 1 to 10, which the parent accepted. The fourth may return a negative number, which a parent client does not expect.
```

```quiz
What does `a.greet(d)` return?

~~~java
class Animal {
    String greet(Animal other) { return "animal"; }
}
class Dog extends Animal {
    String greet(Dog other) { return "dog"; }
}

Animal a = new Dog();
Dog d = new Dog();
~~~
= animal
> `Dog.greet(Dog)` has a different parameter type, so it **overloads**; it does not override. `a`'s compile-time type is `Animal`, which only has `greet(Animal)`, so that is the method chosen. `Dog` never overrode it, so `Animal`'s version runs. With `@Override` on `Dog.greet`, the compiler would have caught this.
```

## Equality

`Point` has `int x, y` and a `String color`. Its `equals` compares only `x` and `y`.

```quiz
Which `hashCode` implementations follow the contract? Select all.
- [x] `return 0;`
- [x] `return x + y;`
- [x] `return Objects.hash(x, y);`
- [ ] `return Objects.hash(x, y, color);`
- [ ] `return System.identityHashCode(this);`
> The rule is: equal points must have equal hash codes. Returning 0 always is legal, just slow (every point lands in one bucket). `x + y` is legal: `(1, 2)` and `(2, 1)` share a code, which is allowed. Including `color` breaks it: two equal points with different colors get different codes. Identity hash codes differ for different objects even when they are equal.
```

```quiz
`p` is a mutable `Point` whose `equals` and `hashCode` use `x` and `y`. After these lines, what does `set.contains(p)` return?

~~~java
Set<Point> set = new HashSet<>();
set.add(p);
p.x = p.x + 1;
~~~
- [ ] `true`, because it is the same object
- [x] usually `false`, because `p` is now in the bucket for its old hash code
- [ ] It throws `ConcurrentModificationException`
> The set filed `p` under its old hash code. Now `p.hashCode()` is different, so `contains` looks in a different bucket and does not find it, even though the object is in the set. Never change an object's `equals` fields while it is in a hash-based collection. This is one more reason to make value types immutable.
```

## Programming question

Build a complete immutable ADT. You choose the fields. Write the rep invariant and abstraction function as comments, make `checkRep` enforce the RI, copy on the way in and the way out, and make `equals` and `hashCode` agree.

```exercise
title: An immutable tag set
file: src/main/java/practice/adts/TagSet.java
smoke: practice.adts.TagSetSmokeTest
grade: practice.adts.TagSetGradeTest
solution: solutions/TagSet.java
```
