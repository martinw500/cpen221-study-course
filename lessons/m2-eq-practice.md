# Course practice: equality

This page collects official course questions about equality, with an explanation for each, and then some new ones. Every question is labelled with where it comes from, and a new one says so. Use it after the two lessons of this unit.

## Tutorial 3: Are they equal?

Tutorial 3 opens with a few slides that each show two `1`s side by side and ask "[Q] Are they equal? A. Yes B. No". On the last one the two `1`s look exactly the same, and the slide's answer is still **No**: "The one on the left occupies different pixels on the slide than the one on the right. So, they are clearly distinguishable! Lesson: We need ways to consistently and contractually agree on what we mean by equality!"

```quiz
New question about that slide. Why can the answer to "Are they equal?" be "No" for two `1`s that look the same?

- [ ] Because the slide is wrong: they are obviously equal. :: By one meaning of "equal" they are. But the slide is making a point about the word, not about the digit.
- [ ] Because two drawings can never be equal. :: By one meaning of "equal" that is right, and by another it is wrong. The answer depends on the meaning, and that is the point.
- [x] The answer depends on what "equal" means, so a program needs a clear, agreed meaning of equality for each type.

> As numbers they are the same. As two marks on a slide they are two different things. Same value and same object are two different questions. `==` asks the second, `equals` is meant to ask the first, and for your own class you decide what the first means and write it down in `equals`.
```

## From Tutorial 3: DNA objects and equality

Tutorial 3 asks these questions about short programs that use the `DNA` class from Lab 2. The slides show the code as pictures, so the code below was typed out from them. Two facts about Lab 2's `DNA`:

- `sequence()` returns the letters of the sequence.
- `mutateCodon(originalCodon, newCodon)` "alters the DNA sequence by replacing all occurrences of originalCodon with newCodon, and eliminates all junk regions" (Lab 2 handout). So on `"ATCx"`, `mutateCodon("ATC", "TAG")` gives `"TAG"`: `ATC` becomes `TAG`, and the junk `x` is dropped.

`DNA` does **not** override `equals`. It uses the one it inherits from `Object`.

```java
DNA d1 = new DNA("ATC");
DNA d2 = new DNA("TAG");
DNA d3 = new DNA("ATC");
DNA d4 = null;
```

```quiz
From Tutorial 3. How many distinct objects are created in memory?

- [ ] 0 :: Each `new DNA(...)` makes an object.
- [ ] 1 :: Count the `new`s.
- [ ] 2 :: `d1` and `d3` hold the same letters, but each `new` makes its own object.
- [x] 3
- [ ] 4 :: `null` is not an object. It means "no arrow". `d4` points at nothing.

> One object for every `new`: three. `d1` and `d3` both hold `ATC`, but they are still two objects. `d4 = null` makes no object. (The slides first ask this about lines 1-3 alone, and the answer is also 3.)
```

```quiz
From Tutorial 3. How many distinct reference variables exist?

- [ ] 0 :: `d1` to `d4` are all variables of a class type, so each one holds a reference (an arrow).
- [ ] 2 :: Count every name, not every distinct value.
- [ ] 3 :: That is the count of objects. `d4` is a variable too, even though it holds `null`.
- [x] 4

> Four names, four variables: `d1`, `d2`, `d3` and `d4`. A variable exists even when it holds `null`. (For lines 1-3 alone the answer is 3.)
```

The next program makes only two objects:

```java
DNA d1 = new DNA("ATCx");
DNA d2 = new DNA("TAG");
DNA d3 = d1;
```

```quiz
From Tutorial 3. How many distinct objects are created in memory?

- [ ] 1 :: `d1` and `d2` each come from a `new`.
- [x] 2
- [ ] 3 :: `d3 = d1` makes no object. It copies `d1`'s arrow, so `d3` points at the object `d1` points at.
- [ ] 4 :: There are only two `new`s.

> Two `new`s, two objects. `d3 = d1` copies the arrow, not the object, so `d1` and `d3` lead to one object. There are still three reference variables.
```

Then the tutorial runs this program:

```java
DNA d1 = new DNA("ATCx");                    // line 1
DNA d2 = new DNA("TAG");                     // line 2
DNA d3 = d1;                                 // line 3
System.out.println(d3.sequence());           // line 4
d1.mutateCodon("ATC", "TAG");                // line 5
System.out.println(d3.sequence());           // line 6
if (d1 == d3) {                              // line 7
    System.out.println("entered if#1");
}
if (d1 == d2) {                              // line 10
    System.out.println("entered if#2");
}
```

Line 4 prints `ATCx`.

```quiz
From Tutorial 3. What does line #6 print?

- [ ] ATCx :: That is what `d3` held before line 5. But line 5 changed the object, and `d3` points at that same object.
- [x] TAG
- [ ] ATC :: `mutateCodon` replaced `ATC` with `TAG`.
- [ ] TAGx :: `mutateCodon` also drops the junk `x`.

> `d3 = d1` made both names lead to one object. Line 5 changes that object through `d1`, so reading it through `d3` shows the change: `TAG`. Now `d1`, `d3` and `d2` all hold `TAG`, but there are still two objects.
```

```quiz
From Tutorial 3. Does "entered if#1" ever get printed? And does "entered if#2"? Select every line that gets printed.

- [x] `entered if#1`
- [ ] `entered if#2` :: `d1` and `d2` both hold `TAG` now, but `==` on objects asks "same object?", and they are two objects from two `new`s.

> The tutorial asks this as two questions. `d1 == d3` is `true` because both arrows lead to one object. `d1 == d2` is `false`: same letters, different objects. On objects, `==` checks whether the references are equal.
```

The tutorial then changes lines 7 and 10 to use `equals`:

```java
if (d1.equals(d3)) {                         // line 7
    System.out.println("entered if#1");
}
if (d1.equals(d2)) {                         // line 10
    System.out.println("entered if#2");
}
```

```quiz
From Tutorial 3. Assuming you only implemented the methods in the Lab 2 guide, does "entered if#2" ever get printed?

- [ ] Yes :: `d1` and `d2` both hold `TAG`, so a value comparison would say yes. But `DNA` never overrode `equals`, so it has `Object`'s, and that one does not look at the letters.
- [x] No

> With only the Lab 2 methods, `DNA` uses `Object`'s `equals`, which is `this == obj`: "same object?". `d1` and `d2` are two objects, so `if#2` is not printed, even though both hold `TAG`. (`if#1` is printed: `d1` and `d3` are one object, and an object always equals itself.) To make equal letters count as equal, `DNA` would have to override `equals(Object)`, and `hashCode` too.
```

## From Tutorial 4: why override equals?

Tutorial 4 starts with a `HashSet` (a `DNA` here still has only the Lab 2 methods, so no `equals` of its own):

```java
DNA d1 = new DNA("ATG");
Set<DNA> strands = new HashSet<>();
strands.add(d1);
DNA d2 = new DNA("ATG");
boolean exists = strands.contains(d2); // T or F?
```

```quiz
From Tutorial 4. What is `exists`, `true` or `false`? The tutorial adds: "How does the HashSet know whether the objects referred to by d1 and d2 are equal or not?"

- [ ] true :: The two strands have the same letters, but the set has no way to know that. It can only ask `equals` (and `hashCode`), and `DNA` has `Object`'s versions.
- [x] false

> A `HashSet` asks the objects themselves, through `hashCode` and `equals`. With `Object`'s versions, `d2` is equal only to itself, so `contains(d2)` is `false`. The tutorial's answer to "why override `equals`?": classes like `HashSet` and `HashMap` rely on `equals`, so if you want them to use your meaning of "equal", you must override it.
```

Tutorial 4 then shows the source of `Object.equals`:

```java
public boolean equals(Object obj) {
    return this == obj;
}
```

```quiz
From Tutorial 4. Does this implementation satisfy the specification? (The specification: reflexive, symmetric, transitive, consistent, and `a.equals(null)` is `false`.)

- [x] Yes
- [ ] No :: Check each rule for "same object?". An object is itself (reflexive); if `a` is `b`, then `b` is `a` (symmetric); and so on. Ignoring the fields is a choice about what equality means, not a rule break.

> "Same object" is reflexive, symmetric, transitive, consistent (nothing changes which object is which), and `this == null` is never true. The tutorial's summary: "The Object class implements referential equality for objects". Your own `equals` replaces it with "same abstract value", and it must still follow the same five rules.
```


Tutorial 3 ends with a demo: "Implementing .equals() & .hashCode()" for `DNA`. Here is that task, written for this page (new code, cut down to one field).

```code
mode: class
title: DNA equality, after the demo
hint: Use the recipe: `@Override public boolean equals(Object o)`, then `if (!(o instanceof DNA d)) return false;`.
hint: Two strands are equal when their `sequence` strings are equal. Compare them with `.equals`, not `==`. For `hashCode`, hash the same thing `equals` compares.
hint: `return sequence.equals(d.sequence);` and `return Objects.hash(sequence);`
Give `DNA` an `equals` and a `hashCode` so that two strands with the same `sequence` are equal, and a `HashSet` finds one by the other (Tutorial 4's `strands.contains(d2)` should be `true`).

~~~starter
import java.util.Objects;

final class DNA {
    private final String sequence;

    DNA(String sequence) {
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }
}
~~~
~~~check
import java.util.*;
Check.check("new DNA(ATG).equals(new DNA(ATG))", true, () -> new DNA("ATG").equals(new DNA("ATG")));
Check.check("equal sequences built from new Strings", true, () -> new DNA(new String("ATG")).equals(new DNA(new String("ATG"))));
Check.check("ATG vs TAG", false, () -> new DNA("ATG").equals(new DNA("TAG")));
Check.check("new DNA(ATG).equals(null)", false, () -> new DNA("ATG").equals(null));
Check.check("new DNA(ATG).equals(\"ATG\"), a String", false, () -> new DNA("ATG").equals("ATG"));
Check.check("strands.contains(d2) from Tutorial 4", true, () -> {
    Set<DNA> strands = new HashSet<>();
    strands.add(new DNA("ATG"));
    return strands.contains(new DNA("ATG"));
});
~~~
~~~solution
import java.util.Objects;

final class DNA {
    private final String sequence;

    DNA(String sequence) {
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DNA d)) return false;
        return sequence.equals(d.sequence);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequence);
    }
}
~~~
```

## From the textbook (7.8): predict the collection behaviour

The textbook asks you to predict each result before running code and to explain it using the relevant contract. The five situations, as quizzes.

### From the textbook: inherited hashCode

"A class overrides `equals` using `tripId` but inherits `Object.hashCode`. One allocation is inserted into a `HashSet`; an equal allocation is passed to `contains`. State what the Java specifications guarantee and what they do not."

```quiz
Select every true statement.

- [x] The class breaks the `hashCode` contract: two equal objects have different hash codes.
- [x] The specifications do not guarantee that `contains` returns `true`.
- [ ] The specifications guarantee that `contains` returns `false`. :: They guarantee nothing either way. Two unlucky hash codes could coincide and make `contains` find the object. Code must not depend on that.
- [ ] Overriding `equals` is enough, because `contains` is documented as using `equals`. :: A `HashSet` uses the hash code first to choose where to look, and it may never call `equals` on an object in another bucket.

> The contract says equal objects have equal hash codes, and this class breaks it. The set may look in the wrong bucket, so `contains` can say `false`. In practice it nearly always does, but the specifications only promise that a correct class works, and this class is not correct.
```

### From the textbook: a record with a mutable list

"A record contains a mutable `ArrayList<String>` component. The list changes after the record becomes a `HashMap` key. Explain why the record syntax does not make this use safe."

```quiz
Which explanation is right?

- [ ] Records cannot be used as map keys. :: They can. Records write `equals` and `hashCode` for you, which is what a key needs.
- [x] The record's reference to the list can never change, but the list object it points to can, and the record's `equals` and `hashCode` read the list. So the key's hash code changes while it is stored.
- [ ] A record's `hashCode` is computed once and saved, so it goes stale. :: A record recomputes `hashCode` each time from its components. That is exactly why a changed list gives a new hash code.

> A record is only **shallowly** immutable: its fields are fixed arrows, but an object behind an arrow can still change. The key behaves like the mutable `Point` in `m2-eq-2`: filed under one hash code, looked up under another.
```

### From the textbook: ordering and TreeSet

"A `TreeSet` orders `JourneyOption` values only by arrival. Two unequal options arrive at 08:30. Predict the result of adding both."

```quiz
Both journeys are different (different origin, say) but arrive at the same time, and the `TreeSet` compares by arrival only. After adding both, what is the set's `size()`? Type the number.

= 1
hint: A `TreeSet` decides whether an element is already there by whether the ordering says the two tie.
> The ordering says they tie (neither arrives first), so the `TreeSet` treats the second as a copy of the first and does not add it. The size is `1`. A `HashSet` using `equals` would keep both. A `TreeSet` follows its ordering and a `HashSet` follows `equals`; when the two disagree, the two sets disagree.
```

### From the textbook: a subtype that accepts fewer inputs

"A subtype accepts fewer valid inputs than its supertype documents. Construct a client that is correct under the supertype contract and fails with the subtype."

A parent class `Halver` documents `requires: n >= 0` and `effects: returns n / 2`. A subtype `SmallHalver` also returns `n / 2`, but throws an `IllegalArgumentException` if `n > 100`.

```quiz
Which client is correct for `Halver`'s contract and fails when it is given a `SmallHalver`?

- [ ] `static int f(Halver h) { return h.half(-4); }` :: This breaks the parent's precondition `n >= 0`, so it is not a correct client of `Halver` to begin with.
- [ ] `static int f(Halver h) { return h.half(50); }` :: `50` is no more than 100, so `SmallHalver` still handles it.
- [x] `static int f(Halver h) { return h.half(1000); }`
- [ ] `static int f(Halver h) { return h.half(0); }` :: `0` is fine for both.

> `half(1000)` is allowed by the parent's precondition, but `SmallHalver` refuses it. The subtype made the precondition **stronger** (it accepts fewer inputs), and that breaks substitution. A subtype may accept more inputs than the parent, never fewer. This is the rule from `m2-sub-1`.
```

### From the textbook: a cache in equals

"A generated class includes a cache field in `equals` but omits it from `hashCode`. Does it violate the hash contract? Does that make the equality decision suitable for the abstraction?"

```quiz
Select every true statement.

- [x] It does not break the `hashCode` contract: equal objects match on every compared field, including the fields `hashCode` uses, so equal objects still have equal hash codes.
- [ ] It breaks the contract, because `hashCode` and `equals` must use exactly the same fields. :: The contract is "equal means same hash code". Hashing fewer fields than `equals` compares still satisfies it. The reverse, hashing a field `equals` ignores, breaks it.
- [x] The equality is probably wrong for the abstraction: a cache is not part of the abstract value, so two objects for the same value can be unequal just because one has filled its cache.
- [ ] The equality is fine, because a cache never changes. :: A cache changes when it is filled, and that is the problem: filling it changes how `equals` answers.

> The hash is a function of a subset of what `equals` compares, so equal objects still get the same number. But `equals` should follow the abstract value, and a cache is a detail of the rep. Compare the parts that make up the value, and leave out the helper fields.
```

## New questions

These are new, written for this course.

### New: fix a broken equals and hashCode pair

A `Seat` is identified by its `row` and `letter`. A seat that has been booked is still the same seat, so `booked` is not part of its value. This version has two bugs.

```code
mode: class
title: Fix Seat
hint: Run the checks and read which ones fail. The first group is about `equals` through an `Object` variable, the second about hash codes.
hint: `equals(Seat s)` is an overload. Change it to override `equals(Object o)`, with `@Override` and an `instanceof` check. And `hashCode` hashes `booked`, which `equals` ignores.
hint: `if (!(o instanceof Seat s)) return false; return row == s.row && letter == s.letter;` and `return Objects.hash(row, letter);`
Fix `Seat` so that `equals` overrides `Object.equals` and compares `row` and `letter`, and `hashCode` agrees with it.

~~~starter
import java.util.Objects;

final class Seat {
    private final int row;
    private final char letter;
    private boolean booked;

    Seat(int row, char letter) {
        this.row = row;
        this.letter = letter;
    }

    void book() {
        booked = true;
    }

    public boolean equals(Seat s) {
        return row == s.row && letter == s.letter;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, letter, booked);
    }
}
~~~
~~~check
import java.util.*;
Object sa = new Seat(3, 'A');
Object sb = new Seat(3, 'A');
Check.check("a.equals(b), both declared Object", true, () -> sa.equals(sb));
Check.check("Seat(3, A) vs Seat(3, B)", false, () -> sa.equals(new Seat(3, 'B')));
Check.check("Seat(3, A) vs Seat(4, A)", false, () -> sa.equals(new Seat(4, 'A')));
Check.check("Seat(3, A) equals null", false, () -> sa.equals(null));
Check.check("HashSet of two Seat(3, A), size", 1, () -> {
    Set<Seat> s = new HashSet<>();
    s.add(new Seat(3, 'A'));
    s.add(new Seat(3, 'A'));
    return s.size();
});
Check.check("a booked Seat(3, A) and a free Seat(3, A) are equal", true, () -> {
    Seat booked = new Seat(3, 'A');
    booked.book();
    return booked.equals(new Seat(3, 'A'));
});
Check.check("a booked Seat(3, A) and a free Seat(3, A) have the same hash code", true, () -> {
    Seat booked = new Seat(3, 'A');
    booked.book();
    return booked.hashCode() == new Seat(3, 'A').hashCode();
});
Check.check("a map finds a seat after it was booked", "ticket", () -> {
    Map<Seat, String> m = new HashMap<>();
    Seat s = new Seat(7, 'C');
    m.put(s, "ticket");
    s.book();
    return m.get(new Seat(7, 'C'));
});
~~~
~~~solution
import java.util.Objects;

final class Seat {
    private final int row;
    private final char letter;
    private boolean booked;

    Seat(int row, char letter) {
        this.row = row;
        this.letter = letter;
    }

    void book() {
        booked = true;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Seat s)) return false;
        return row == s.row && letter == s.letter;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, letter);
    }
}
~~~
```

### New: which equals breaks symmetry?

```quiz
New question. `Name` wraps a `String`, and its `equals` is generous: it accepts another `Name`, or a plain `String`.

~~~java
final class Name {
    private final String text;
    Name(String text) { this.text = text; }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Name n) return text.equals(n.text);
        if (o instanceof String s) return text.equals(s);
        return false;
    }
}

Name n = new Name("ada");
~~~

`n.equals("ada")` is `true`. Which rule of the `equals` contract does this break, and why?

- [ ] Reflexive :: `n.equals(n)` takes the first branch and gives `true`.
- [x] Symmetric: `"ada".equals(n)` is `false`, because `String.equals` only accepts a `String`.
- [ ] Transitive :: Chains do not come into it here. The problem shows up with just two objects.
- [ ] None. It is generous but correct. :: The pair `n` and `"ada"` gives different answers depending on which one you ask.

> `String.equals` returns `false` for anything that is not a `String`, and you cannot change `String`. So whenever your `equals` says "yes" to an object of a class you do not control, that class says "no" back. The rule: only be equal to objects of your own class (the `instanceof` check from the recipe).
```

### New: a HashMap with a mutable key

```quiz
New question. A `List<String>` is used as a map key and then changed.

~~~java
Map<List<String>, Integer> m = new HashMap<>();
List<String> key = new ArrayList<>();
m.put(key, 1);
key.add("x");
System.out.println(m.get(key) + " " + m.get(new ArrayList<String>()) + " " + m.size());
~~~

What is printed? Type three words separated by spaces.

= null null 1
hint: The first lookup uses the key's new hash code. The second uses the old one, but compares with the changed key.
> The map filed `key` under the hash code of the empty list. `m.get(key)` uses the hash code of `["x"]` instead, so it looks in a different place: `null`. `m.get(new ArrayList<String>())` looks in the right place, but the stored key is now `["x"]` and the empty list is not equal to it: `null`. The entry is still counted, so `size()` is `1`. The mapping is lost, not deleted.
```

## Recap

- Same value and same object are different questions. `equals` follows the abstract value, `==` follows the object.
- Three contract bugs to look for: `equals` that overloads instead of overrides, a `hashCode` that uses a field `equals` ignores, and an `equals` that is equal to objects of another class.
- A `HashSet` or `HashMap` uses `hashCode` then `equals`; a `TreeSet` uses the ordering. A key whose fields change while it is stored is lost.
