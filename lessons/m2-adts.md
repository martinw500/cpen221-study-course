# Abstract data types

When you use a `String` or a `List`, you never think about how it stores its characters or elements. You think about what you can **do** with it: `length()`, `charAt`, `add`, `get`. That is the idea of an **abstract data type** (ADT): a type defined by its operations, with its insides hidden. In this course you will design and build your own ADTs, so this lesson covers how to think about one.

**By the end of this lesson you can:**

- explain what an ADT is, and the difference between its abstract value and its representation
- classify operations as creators, producers, observers or mutators
- compare two representations of the same ADT
- explain representation independence, and why clients must not depend on the rep
- spot an ADT that leaks its representation

```video
ZniDyolzrBw | Data types vs abstract data types · Neso Academy · 8 min
GhslBwrRsnw | Interfaces · Bro Code · 8 min
HvPlEJ3LHgE | Abstract classes and methods · Coding with John · 7 min
```

## 1. What an ADT is

An **abstract data type** is described by the operations you can perform on it and what they do, not by how it is stored.

- A number is something you can add, multiply and compare.
- A string is something you can measure, index into and join.
- A set of characters is something you can insert into, delete from, and ask "is `c` in here?"

This is **abstraction**: hiding the low-level details behind a simple idea. Some related words you will hear in this course:

| Word | Meaning |
| --- | --- |
| **Abstraction** | hide the details behind a simpler idea |
| **Modularity** | build a system from small parts that each work, and can be tested, on their own |
| **Encapsulation** | each part manages its own state, so bugs elsewhere cannot corrupt it |
| **Information hiding** | hide how a part works, so it can change without breaking the rest |
| **Separation of concerns** | each feature is the job of one part, not spread across many |

Here is the `CharSet` ADT from the lecture. Notice that the specs only talk about the set, never about fields:

```java
// A CharSet is a finite mutable set of characters.

// effects: creates a new, empty CharSet
public CharSet()

// modifies: this
// effects:  adds c to this set
public void insert(Character c)

// modifies: this
// effects:  removes c from this set
public void delete(Character c)

// returns: true if c is in this set
public boolean member(Character c)

// returns: the number of characters in this set
public int size()
```

## 2. Abstract value and representation

Two different things are going on inside every ADT object:

- The **abstract value** is what the object means to a client. For a `CharSet`, it is a mathematical set, like `{a, b}`.
- The **representation** (rep) is the actual fields that store it. A `CharSet` could store a `List<Character>`, a `boolean[]`, a `String`, or a `BitSet`.

Many reps can stand for the same abstract value. The lists `['a', 'b']` and `['b', 'a']` both represent the set `{a, b}`.

Different sequences of operations can also reach the same abstract value. This example is from the tutorial:

```java
m1 = new Map();  m1.put("a", 1);  m1.put("b", 2);
m2 = new Map();  m2.put("b", 2);  m2.put("a", 1);
```

`m1` and `m2` have the same abstract value, `{a ↦ 1, b ↦ 2}`, because no observer (`get`) can tell them apart. Their fields might store the keys in a different order, but that is invisible from outside.

## 3. Four kinds of operation

Every operation of an ADT `T` falls into one of four kinds. In the notation below, `t` means some other type, `*` means "zero or more" and `+` means "one or more".

| Kind | Shape | What it does | Examples |
| --- | --- | --- | --- |
| **Creator** | `t* → T` | makes a `T` without taking a `T` | constructors, `List.of(...)`, literals like `"hi"` |
| **Producer** | `T+, t* → T` | makes a new `T` from existing ones | `String.concat`, `List.copyOf`, `+` on numbers |
| **Observer** | `T+, t* → t` | returns information, not a `T` | `size()`, `get(i)`, `contains`, `==` on numbers |
| **Mutator** | `T+, t* → void` | changes an existing `T` | `List.add`, `remove`, `Collections.sort` |

Two rules for tricky cases:

- **Mutator wins.** If an operation changes the object, it is a mutator, whatever it returns. `List.remove(int i)` returns the removed element, but it is still a mutator.
- An **immutable** type has no mutators. `double` and `String` have none.

```quiz
Classify `String.toUpperCase()`.
- [ ] Creator
- [x] Producer
- [ ] Observer
- [ ] Mutator
> It takes a `String` (the one you call it on) and returns a new `String`. It does not change the original, because `String` is immutable. A `String` in, a `String` out: producer.
```

```quiz
Which of these are mutators? Select all.
- [x] `list.add("x")` on an `ArrayList`
- [x] `list.remove(0)`, which returns the removed element
- [ ] `list.size()`
- [ ] `List.copyOf(list)`
- [x] `Collections.sort(list)`
> `add`, `remove` and `sort` all change the list. `remove` also returns something, but anything that changes the object counts as a mutator. `size` is an observer, and `List.copyOf` is a producer: it makes a new list and leaves the old one alone.
```

## 4. Choosing a representation

The client only sees operations, but the implementer has to pick fields. The choice affects speed and simplicity, never what the client is promised. Here are two reps for `CharSet` from the lecture.

**A `BitSet`** (a long row of on/off bits). Bit number `c` is on when character `c` is in the set:

```java
public class CharSet {
    private BitSet bits = new BitSet();

    public void insert(Character c) { bits.set(c); }
    public void delete(Character c) { bits.clear(c); }
    public boolean member(Character c) { return bits.get(c); }
    public int size() { return bits.cardinality(); }   // number of bits that are on
}
```

**A `List<Character>`.** Simple, but the lecture's version has a bug:

```java
public class CharSet {
    private List<Character> elts = new ArrayList<>();

    public void insert(Character c) { elts.add(c); }
    public void delete(Character c) { elts.remove(c); }
    public boolean member(Character c) { return elts.contains(c); }
    public int size() { return elts.size(); }
}
```

```quiz
With the `List` version above, what does this print?

~~~java
CharSet s = new CharSet();
s.insert('a');
s.insert('a');
s.delete('a');
System.out.println(s.member('a') + " " + s.size());
~~~
= true 1
> `insert` adds `'a'` twice, so the list is `['a', 'a']`. `List.remove(Object)` removes only the first match, leaving `['a']`. So `'a'` is still a member and the size is 1. For a set, inserting `'a'` twice should be the same as once, so after one delete, `'a'` should be gone and the size should be 0. The fix is to only add when it is not already there: `if (!elts.contains(c)) elts.add(c);`. The rule "no duplicates in `elts`" is a **rep invariant**, the topic of the next lesson.
```

| Rep | Good at | Bad at |
| --- | --- | --- |
| `BitSet` | very fast `member`, `insert`, `delete` | wastes space if characters are spread far apart |
| `List<Character>` | simple, small for few elements | `member` must scan the whole list; must avoid duplicates |

## 5. Representation independence

**Representation independence** means a client's code keeps working no matter which rep the implementer picks, and even if the implementer switches reps later.

For that to hold:

- the client may use only the ADT's operations, never its fields
- every operation needs a complete spec (requires, effects, modifies), written about the abstract value
- the ADT must not hand out references to its rep (that is representation exposure, from the previous lesson)

The lecture's example: suppose a client knows that a list class stores its elements in an array field called `elementData`, and copies data straight into that array. If the implementer switches to a linked list, the client breaks. Even worse, if the class keeps a separate `size` field, writing into the array directly does not update it, so the object is now inconsistent even before any switch.

```quiz
Which of these break representation independence? Select all.
- [x] A client reads the ADT's `public int[] data` field directly
- [x] A getter returns the ADT's private `ArrayList`, and clients rely on adding to it
- [ ] A client calls `size()` and `get(i)` in a loop
- [x] An effects clause says "adds c to the end of the `elts` list"
> Reading a public field and mutating a leaked private list both tie clients to one particular rep. A spec that names a field (`elts`) makes the rep part of the contract, so it can never change. Calling the ADT's own operations is exactly what clients are supposed to do.
```

## 6. Putting it together: the Menu

A menu is "soup, then tea, with no dish twice". That sentence is the **abstract value**. The list, the set, or the string you store is the **representation**. Clients depend on the sentence, not on which Java collection you picked.

| Kind | On a `Menu` |
| --- | --- |
| Creator | `new Menu(names)` |
| Producer | `menu.with("tea")` |
| Observer | `dishes()`, `contains` |
| Mutator | none. This menu is immutable |

`with` may return the same object when the dish is already there. The spec describes the abstract value, not object identity, so a test that demands `result != menu` is testing something the spec does not say.

Both of these could represent the menu soup-then-tea:

```text
List.of("soup", "tea")
a set {tea, soup} plus a list that records which came first
```

A client who only calls `dishes()` and `contains` cannot tell them apart, as long as `dishes()` returns soup then tea and neither rep is exposed. If `dishes()` returns your private list, a client can `add` a second soup, and the abstract value is no longer "no dish twice".

```quiz
Which kinds are these `Menu` operations? Select every creator.
- [x] `new Menu(List.of("soup"))`
- [ ] `menu.with("tea")`
- [ ] `menu.dishes()`
- [ ] `menu.contains("soup")`
> The constructor makes a menu from a `List`, and a `List` is not a `Menu`, so it is a creator. `with` takes a menu and returns a menu: a producer. `dishes` returns a `List` and `contains` returns a `boolean`: both observers. None of them change an existing menu, so none is a mutator.
```

```quiz
`with("soup")` is called on a menu that already has soup. Which results satisfy the spec? Select all.
- [x] A new `Menu` whose names are exactly the old names
- [x] The same `Menu` object that `with` was called on
- [ ] A menu whose names are the old names followed by a second soup
> The spec says the result has the same names when the dish is already present. It does not say the result is a different object, so returning `this` is allowed. A second soup breaks the abstract value.
```

```quiz
`dishes()` returns the private `ArrayList` the menu stores. What can a client do?
- [ ] Nothing. The field is `private`, so the returned list cannot be changed.
- [x] `dishes().add("soup")` can put a duplicate into the menu without calling `with`.
- [ ] The call does not compile, because a private list cannot be returned.
> `private` stops other classes from writing the field's name. The reference returned by `dishes()` is still the rep, so `add` mutates it. Returning it compiles. The fix is to return a copy, the same defensive copy as in the mutability lesson.
```

## Recap

- An **ADT** is defined by its operations and their specs, not by its fields.
- The **abstract value** is what an object means to clients. The **rep** is the fields that store it. Many reps can stand for one abstract value.
- Operations are **creators** (`t* → T`), **producers** (`T+, t* → T`), **observers** (`T+, t* → t`) and **mutators** (change `T`). Anything that changes the object is a mutator.
- Pick a rep for speed and simplicity. Clients must never be able to tell which one you picked.
- **Representation independence**: clients use only operations, specs talk only about abstract values, and the rep is never exposed.

## Your turn

Implement `Menu` so the abstract value is "the first time each name appears, in that order", and so neither the list passed in nor the list passed out is the rep.

```exercise
title: A menu the client cannot break
file: src/main/java/practice/adts/Menu.java
smoke: practice.adts.MenuSmokeTest
grade: practice.adts.MenuGradeTest
solution: solutions/Menu.java
```
