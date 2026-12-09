# Programming questions: Part 2

Three workspace-style programming questions in the shape of PR2.6 (the ProbableGroup question): an ADT that has to protect itself. The first is an immutable class with a rep invariant and no rep exposure. The second is a mutable class with observers, mutators and defensive copies. The third is a pair of classes, `Rect` and its subtype `Square`, where you write `equals` and `hashCode` and keep the supertype's spec. Each has smoke tests you can run yourself (like `Tests.java` on PrairieLearn) and full grading tests. Read each javadoc carefully: every rule in it is something the grading tests check.

The grading tests of the first two attack the object the way the PR2.6 tests did: they change the array or list they passed in, change what a getter returned, and then check that the object did not notice.

On Quiz 2 you will not see grading results: the last version you save is marked after the quiz ends. So debug with the smoke tests and with small examples of your own.

## Polynomial: an immutable ADT with a rep invariant

A `Polynomial` such as `3x^2 - x + 5` is stored as an `int[]` of coefficients from the constant term up: `{5, -1, 3}`. Two different arrays can mean the same polynomial (`{5, -1, 3}` and `{5, -1, 3, 0}`), so the class keeps its rep **normalized**: no zeros at the end, except that the zero polynomial is `{0}`. That rule is the rep invariant.

Provided, do not change: the field `coeffs` and every signature. Yours (11 TODOs in `Polynomial.java`):

- the rep invariant and abstraction function, as comments above the field;
- the constructor (throws `IllegalArgumentException` for a `null` or empty array; trims trailing zeros) and `checkRep` (throws `IllegalStateException` if the rep invariant is false);
- observers `degree()`, `coefficient(i)` (`0` above the degree; `IllegalArgumentException` if `i` is negative), `coefficients()` (a new array each call), `isZero()`, `at(x)` (computed in `long`);
- producers `plus(other)` and `times(other)`, and `toString()`.

Worked example: `new Polynomial(new int[]{5, -1, 3, 0})` has degree 2 and `coefficients()` `{5, -1, 3}`; `at(2)` is `15`; `toString()` is `"3x^2 - x + 5"`; `plus(new Polynomial(new int[]{-5, 1, -3}))` gives the zero polynomial, whose `toString()` is `"0"`. The array is the rep, and arrays are mutable, so copy on the way in and on the way out.

```exercise
title: Polynomial: constructor, checkRep, degree, coefficient, plus, times, at, toString
file: src/main/java/practice/exam/Polynomial.java
smoke: practice.exam.PolynomialSmokeTest
grade: practice.exam.PolynomialGradeTest
solution: solutions/exam/Polynomial.java
```

## Waitlist: a mutable ADT

A `Waitlist` holds distinct names in order with a fixed capacity. You choose the fields, write the rep invariant and abstraction function, and call `checkRep` before each exit of the constructor and of every mutator. Do not change any signature. The methods:

- `Waitlist(capacity, initial)`: throws `IllegalArgumentException` if `capacity < 1`, `initial` is `null`, has a `null` or a repeated name, or has more than `capacity` names.
- Observers: `capacity()`, `size()`, `position(name)` (1 for the front, `-1` if absent), `toList()` (a new list each call).
- Mutators: `join(name)` adds at the back and returns `false` if the list is full or the name is already on it; `leave(name)` removes it anywhere and returns whether it was there; `next()` removes and returns the front (`NoSuchElementException` if empty); `bump(name)` moves it to the front (`IllegalArgumentException` if it is not on the list).
- Producer: `withCapacity(n)` returns an independent copy with a new capacity (`IllegalArgumentException` if `n < 1` or `n < size()`).

Worked example: capacity 3 with `[ann, bob]`. `join("cy")` gives `[ann, bob, cy]` and returns `true`; `join("di")` returns `false` (full); `bump("cy")` gives `[cy, ann, bob]`; `next()` returns `"cy"`; `position("bob")` is now `2`.

It is mutable, so the rep invariant must hold after every mutator, and it has three ways to leak its rep: the list passed to the constructor, the list `toList` returns, and a list shared with a `Waitlist` made by `withCapacity`. A method that refuses (returns `false` or throws) must leave the list as it was.

```exercise
title: Waitlist: join, leave, position, next, bump, toList, withCapacity
file: src/main/java/practice/exam/Waitlist.java
smoke: practice.exam.WaitlistSmokeTest
grade: practice.exam.WaitlistGradeTest
solution: solutions/exam/Waitlist.java
```

## Rect and Square: equality and a subtype

`Rect` is an immutable rectangle with whole-number sides of at least 1. Provided, do not change: the fields, `width()`, `height()`, `toString()` (`"3x4"`) and every signature. Yours in `Rect.java`: the constructor (`IllegalArgumentException` for a side below 1), `area()`, `withWidth(newWidth)` (a new `Rect` with that width and the same height), `equals` and `hashCode`.

Two rects are equal when they have the same width and height, even if one is a `Square`, so `new Rect(3, 3).equals(new Square(3))` and `new Square(3).equals(new Rect(3, 3))` are both `true`: that is what keeps `equals` symmetric. `equals(null)` is `false`. `hashCode` must agree with `equals`, so a `HashSet` treats the two as one, and should spread different rects out: the tests check that `3x4` and `4x3` get different hash codes, and that the 900 rects from `1x1` to `30x30` get at least 400 different ones.

Then `Square extends Rect`. Yours in `Square.java`: the constructor `Square(side)`, `side()`, and `grow(delta)` (a new square with side `side() + delta`; `IllegalArgumentException` if that is below 1). A `Square` has to keep everything the `Rect` spec promises, and that includes `withWidth`: on a square of side 3, `withWidth(5)` returns a rect 5 wide and 3 high, which is no longer a square. Do the `Rect` block first, then `Square`; both run the same tests.

```exercise
title: Rect and Square (1 of 2): Rect.java
file: src/main/java/practice/exam/rect/Rect.java
smoke: practice.exam.rect.RectSmokeTest
grade: practice.exam.rect.RectGradeTest
solution: solutions/exam/rect/Rect.java
```

```exercise
title: Rect and Square (2 of 2): Square.java
file: src/main/java/practice/exam/rect/Square.java
smoke: practice.exam.rect.RectSmokeTest
grade: practice.exam.rect.RectGradeTest
solution: solutions/exam/rect/Square.java
```

## Recap

- Copy mutable inputs in the constructor and mutable results in getters; `final` does not protect what a field points to.
- Normalize the rep so one abstract value has one rep, and write that rule as the rep invariant, then call `checkRep` where it can break.
- A method that refuses must change nothing: check the arguments before the first write.
- Write `equals` over the fields that define the value, `hashCode` over the same fields, and let `equals` accept any subtype.
- A subtype may add methods, but every inherited method must still keep the parent's spec.
