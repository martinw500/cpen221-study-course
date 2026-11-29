# Course practice: mutability and aliasing

This page collects official course questions about mutability and aliasing, in their original wording, each with an explanation. It also adds three new questions. Every question is labelled with where it comes from. Use it after the three lessons of this unit.

## From the practice quiz (PR2)

### From PR2.3

```quiz
~~~java
class Team {
    private final List<String> members = new ArrayList<>();

    public void add(String name) { members.add(name); }
    public void reset() { members = new ArrayList<>(); }
}
~~~

A client runs:

~~~java
Team t = new Team();
t.add("Alice");
t.reset();
~~~

What is true at the end of the client code? (`t.members` means the list stored in `t`'s private field.)

- [x] The code does not compile.
- [ ] The code compiles, but throws an exception when it runs. :: The problem is found earlier: the compiler rejects `reset`, so nothing runs.
- [ ] The code runs, and at the end `t.members` is `[]`. :: This is what `reset` was meant to do, but `members` is `final`, so the assignment is not allowed.
- [ ] The code runs, and at the end `t.members` is `[Alice]`. :: The class never gets as far as running. Look at the line `members = new ArrayList<>();`.

> `members` is a `final` field, so it can be given a value only once. `members = new ArrayList<>()` in `reset` is a reassignment, and it does not compile. (Calling `members.clear()` would have been fine: that mutates the list and does not move the arrow.)
```

### From PR2.4

```quiz
~~~java
class Team {
    private final List<String> members = new ArrayList<>();

    public void add(String name) { members.add(name); }
    public List<String> getMembers() { return Collections.unmodifiableList(members); }
}
~~~

A client runs:

~~~java
Team t = new Team();
t.add("Alice");
t.getMembers().add("Bob");
~~~

What is true at the end of the client code? (`t.members` means the list stored in `t`'s private field.)

- [ ] The code does not compile. :: `getMembers()` returns a `List<String>`, and `add` is a method of `List`. The compiler is happy.
- [x] The code compiles, but throws an exception when it runs.
- [ ] The code runs, and at the end `t.members` is `[Alice]`. :: The code does not get to the end: the `add` call throws first.
- [ ] The code runs, and at the end `t.members` is `[Alice, Bob]`. :: This would mean the view let the client change the team. A view is read-only, so the `add` is refused.

> `Collections.unmodifiableList` returns a read-only view. The type is still `List`, so the code compiles, but calling `add` on it throws `UnsupportedOperationException`. `t.members` is never changed.
```

## From the lab (Lab 3)

### From LB3.2.5

In Lab 3, `DNA` is a class that stores a nucleotide sequence such as `"ACGT"`, and `sequence()` returns that sequence as a `String`. The lab question writes `substr`; Java's real `String` method is `substring`, and it works the same way here.

```quiz
The sequence method returns a (reference) to a String object. Suppose we write the following code:

~~~java
String s = dna1.sequence();
if (s.length() > 5) {
    s = s.substr(0, 3);
}
~~~

This code snippet will alter the String internal to the instance of DNA referred to by dna1.

- [x] No
- [ ] Yes :: `s` and the `DNA`'s field may be aliases, but a `String` cannot be changed, so nothing can alter it through `s`.

> In Java, `String`s are immutable. Even if `sequence` returns the very `String` object that is inside the `DNA`, `s.substr(0, 3)` (really `substring`) builds a **new** `String`, and `s = ...` only moves the variable `s`. The `String` inside the `DNA` is untouched.
```

## From the textbook (Mutability, Aliasing, and Debugging)

### From the textbook

```quiz
"The field is `private` and `final`, so the class is immutable." True or false?

- [ ] True :: `private` only controls which code can write the field's name, and `final` only stops the field from being reassigned. Neither stops the object at the end of the arrow from changing.
- [x] False

> `private final List<String> items;` can still be changed by `items.add(...)` inside the class, or by a client if the class hands out `items`. A class is immutable when no path at all can change its state: that needs the whole recipe (no mutators, copy in, no mutable field out).
```

### From the textbook

```quiz
"I copied the list, so there are no aliases." A programmer writes `List<Cup> ys = new ArrayList<>(xs);`, where `Cup` is a mutable class. Which statement is correct?

- [ ] There are no aliases: `ys` is a separate list. :: `ys` is a separate list, but every `Cup` inside it is the same object as in `xs`.
- [x] `xs` and `ys` are separate lists, but each `Cup` is shared between them.
- [ ] `xs` and `ys` are the same list. :: `new ArrayList<>(xs)` builds a new list, so `xs` and `ys` are two lists.

> A shallow copy removes the alias to the outer list and keeps the aliases to the elements. That is safe when the elements are immutable and unsafe when they are mutable. Draw one more level of arrows: from each list to each `Cup`.
```

### From the textbook

```quiz
Draw the variables and objects after these statements:

~~~java
List<String> a = new ArrayList<>(List.of("R4"));
List<String> b = a;
List<String> c = new ArrayList<>(a);
b.add("99");
c.add("14");
~~~

Predict the contents observed through `a`, `b`, and `c`.

- [ ] `a = [R4]`, `b = [R4, 99]`, `c = [R4, 14]` :: `a` and `b` are the same list, so they cannot show different contents.
- [x] `a = [R4, 99]`, `b = [R4, 99]`, `c = [R4, 14]`
- [ ] `a = [R4, 99, 14]`, `b = [R4, 99, 14]`, `c = [R4, 99, 14]` :: `c` was copied from `a` before `99` was added, and it is a separate list afterwards.
- [ ] `a = [R4]`, `b = [R4, 99]`, `c = [R4, 99, 14]` :: `b = a` made an alias, not a copy, so `a` sees the `99`.

> `b` is an alias of `a`, so `b.add("99")` changes the one list both point at. `c` is a copy made before the `add`. It is its own list, so `c.add("14")` changes only `c`.
```

## New practice

Tutorial 4 defines an immutable type this way: every field always refers to the same object (or holds the same value, for primitive types), and any object a field refers to never changes. This new question is based on that definition.

```quiz
Which of these classes are immutable by that definition? Select all.

~~~java
class A { private final int n; A(int n) { this.n = n; } }

class B { private final List<String> xs; B(List<String> xs) { this.xs = new ArrayList<>(xs); } void add(String s) { xs.add(s); } }

class C { private final StringBuilder sb = new StringBuilder("hi"); StringBuilder get() { return sb; } }

class D { private final String s; D(String s) { this.s = s; } }
~~~

- [x] `A` :: Its only field is a `final int`, which is a value and cannot change.
- [ ] `B` :: The field is `final` but the list it points at changes every time `add` is called.
- [ ] `C` :: The field is `final`, but a client who calls `get()` can append to the builder.
- [x] `D` :: Its only field is a `final String`, and a `String` can never change.

> A class is immutable only if the field never moves **and** the object it points at never changes. `A` and `D` hold a number and a `String`. `B` has a mutator, and `C` hands out a mutable object.
```

```quiz
Count the arrows after these four lines. Which statements are true? Select all.

~~~java
StringBuilder a = new StringBuilder("p");
StringBuilder b = a;
List<StringBuilder> xs = new ArrayList<>(List.of(a, b));
b = new StringBuilder("q");
~~~

- [x] `a` and `xs.get(1)` are the same object. :: Both come from `b`'s old arrow, which was `a`'s object.
- [x] `xs.get(0)` and `xs.get(1)` are the same object. :: Both elements are copies of an arrow to the same builder.
- [ ] `b` and `a` are the same object. :: Line 4 moved `b` to a new builder. `a` was not affected.
- [ ] `xs.get(1)` is the builder with `"q"`. :: The list stored an arrow to the old builder. Moving the variable `b` later does not change what the list holds.

> Line 2 makes `b` an alias of `a`. Line 3 stores two arrows to that one builder in the list. Line 4 moves only `b`, so the list and `a` still point at the original builder, and `b` is alone with `"q"`.
```

```code
title: Copy the cups
mode: class
hint: `new ArrayList<>(xs)` gives a new list that still holds the old cups.
hint: Make a new `Cup` for every old one, using its `ml`, and add it to a new list.
hint: `result.add(new Cup(c.ml));` inside `for (Cup c : xs)`, then `return result;`
`Cup` is a mutable class with a field `ml`. Finish `Copier.deepCopy` so it returns a new list of new cups with the same `ml`. Changing a cup in the original list must not change the copy.

~~~starter
import java.util.*;

class Cup {
    int ml;
    Cup(int ml) { this.ml = ml; }
}

class Copier {
    static List<Cup> deepCopy(List<Cup> xs) {
        return new ArrayList<>(xs);
    }
}
~~~
~~~check
import java.util.*;
Check.check("ml values of deepCopy([100, 250])", List.of(100, 250), () -> { List<Cup> copy = Copier.deepCopy(new ArrayList<>(List.of(new Cup(100), new Cup(250)))); List<Integer> out = new ArrayList<>(); for (Cup c : copy) out.add(c.ml); return out; });
Check.check("the copy after the original's first cup is changed", 100, () -> { List<Cup> xs = new ArrayList<>(List.of(new Cup(100), new Cup(250))); List<Cup> copy = Copier.deepCopy(xs); xs.get(0).ml = 0; return copy.get(0).ml; });
Check.check("the original list is not changed", 2, () -> { List<Cup> xs = new ArrayList<>(List.of(new Cup(1), new Cup(2))); Copier.deepCopy(xs); return xs.size(); });
Check.check("the copy is a different list", false, () -> { List<Cup> xs = new ArrayList<>(); return Copier.deepCopy(xs) == xs; });
~~~
~~~solution
import java.util.*;

class Cup {
    int ml;
    Cup(int ml) { this.ml = ml; }
}

class Copier {
    static List<Cup> deepCopy(List<Cup> xs) {
        List<Cup> result = new ArrayList<>();
        for (Cup c : xs) {
            result.add(new Cup(c.ml));
        }
        return result;
    }
}
~~~
```
