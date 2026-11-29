# The rep invariant

By the end of this lesson you can write a rep invariant (the rule every legal value of a class's fields must follow), turn it into a `checkRep()` method, and use it to say which method of a buggy class is wrong.

## Step 1: Which method is wrong?

The last unit's practice page showed this `CharSet` (a mutable set of characters, stored in a list). It comes from Lecture 9, and it has a bug:

```java
class CharSet {
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) { elts.add(c); }
    void delete(Character c) { elts.remove(c); }        // removes the FIRST copy only
    boolean member(Character c) { return elts.contains(c); }
    int size() { return elts.size(); }
}
```

A client inserts `'a'` twice, deletes it once, and asks `member('a')`. The answer is `true`, because the list was `['a', 'a']` and `delete` took out one copy. A set should have forgotten `'a'`.

So which method has the bug? There are two honest answers:

- **`insert` is wrong.** It should never add a character that is already there. Then the list never has copies, and `delete` is fine as it is.
- **`delete` is wrong.** Copies in the list are fine, so `delete` should remove every copy (and `size` should not count copies).

Both fixes give the client a working set. Two teammates could each "fix" a different method, and each would think the other's code is the broken one. The code alone cannot settle it, because nobody wrote down what the list is allowed to hold.

```quiz
In the buggy `CharSet` above, which method is the bug?

- [ ] `insert`, because it adds a second `'a'` :: That is one good answer, but only if the list is not allowed to hold copies. Nothing in the code says that.
- [ ] `delete`, because it leaves a copy of `'a'` behind :: That is the other good answer, but only if copies are allowed. Nothing in the code says that either.
- [ ] `member`, because it says `true` :: `member` answers honestly about the list it was given. The list is what went wrong.
- [x] You can't tell yet: it depends on a rule about the list that nobody wrote down.

> Both `insert` and `delete` can be blamed, and either fix works. What is missing is a written rule saying which lists are allowed. Once that rule exists, exactly one method breaks it, and that method is the bug.
```

Here is the second fix, written out. Try it, so you can see that it really does work.

```code
title: The "delete is wrong" fix
mode: class
hint: `insert` stays as it is, so the list may hold copies. `delete` must remove every copy of `c`, not just the first.
hint: `elts.remove(c)` returns `true` if it removed something. Keep calling it until it returns `false`: `while (elts.remove(c)) { }`.
hint: `size()` must count each character once. A `HashSet` drops copies: `return new HashSet<>(elts).size();`
In this version the list is allowed to hold copies. Keep `insert` as it is. Change `delete` so it removes every copy, and `size` so it counts each character once.

~~~starter
import java.util.*;

class CharSet {
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) {
        elts.add(c);
    }

    void delete(Character c) {
        elts.remove(c);
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return elts.size();
    }
}
~~~
~~~check
CharSet s = new CharSet();
s.insert('a');
s.insert('a');
s.insert('b');
Check.check("size() after insert a, a, b", 2, () -> s.size());
Check.check("member('a') after insert a, a, b, then delete('a')", false, () -> { s.delete('a'); return s.member('a'); });
Check.check("size() after that delete", 1, () -> s.size());
Check.check("member('b') is still true", true, () -> s.member('b'));
~~~
~~~solution
import java.util.*;

class CharSet {
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) {
        elts.add(c);
    }

    void delete(Character c) {
        while (elts.remove(c)) { }
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return new HashSet<>(elts).size();
    }
}
~~~
```

## Step 2: Write the rule down

The missing rule has a name. The **rep invariant** (RI) is a rule about the fields (the rep) that must be true whenever no method of the class is running: when the object is created, and before and after every call. A rep that follows the rule is **legal** (the lecture also says *well-formed*).

You write the RI as a comment right above the fields. Lecture 9 picks the first fix:

```java
class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();
```

Now the question has one answer. Inserting `'a'` twice made `['a', 'a']`, which has a duplicate. So **`insert` is the bug**. The fix is to add only a character that is not null and not already there:

```java
void insert(Character c) {
    if (c != null && !elts.contains(c)) elts.add(c);
}
```

And `delete` is already right. `remove(c)` takes out the first copy, and the RI promises there is at most one.

That shows the deal every method makes. A method may **assume** the RI is true when it starts (that is what `delete` just did). In return, it must make sure the RI is **true again** when it ends.

The Step 1 code you wrote follows a different rule: "`elts` has no nulls", with copies allowed. Under that rule, `delete` and `size` were the bugs. Neither rule is wrong. The point is to pick one and write it down.

```quiz
Rep invariant: `elts` has no nulls and no duplicates. Which values of `elts` are legal? Select all.

- [x] `[]`
- [x] `['b', 'a']`
- [ ] `['a', 'b', 'a']` :: `'a'` is in the list twice. That is a duplicate.
- [ ] `['a', null]` :: The RI rules out nulls.
- [x] `['a', 'A']`

> A list is legal when no slot holds `null` and no character is in it twice. The empty list breaks neither rule. Order is not part of this RI, so `['b', 'a']` is fine. `'a'` and `'A'` are different characters, so `['a', 'A']` has no duplicate.
```

```code
title: Fix the method the RI blames
mode: class
hint: The RI says `elts` never holds a null or a duplicate. Which method can put one there?
hint: `insert` must check before it adds. `elts.contains(c)` tells you if `c` is already there.
hint: `if (c != null && !elts.contains(c)) elts.add(c);`
Here is the buggy class with its RI written down. Fix the one method the RI blames, and leave the others alone.

~~~starter
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) {
        elts.add(c);
    }

    void delete(Character c) {
        elts.remove(c);
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return elts.size();
    }
}
~~~
~~~check
CharSet s = new CharSet();
s.insert('a');
s.insert('a');
Check.check("size() after inserting 'a' twice", 1, () -> s.size());
Check.check("member('a') after insert a, a, then delete('a')", false, () -> { s.delete('a'); return s.member('a'); });
CharSet t = new CharSet();
Check.check("size() after insert(null) on a new set", 0, () -> { t.insert(null); return t.size(); });
Check.check("size() after insert x, y", 2, () -> { t.insert('x'); t.insert('y'); return t.size(); });
~~~
~~~solution
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();

    void insert(Character c) {
        if (c != null && !elts.contains(c)) elts.add(c);
    }

    void delete(Character c) {
        elts.remove(c);
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    int size() {
        return elts.size();
    }
}
~~~
```

## Step 3: An RI is about the fields, not the abstract value

Beginners often write an RI like "the set has no duplicates". That sentence is always true, so it tells you nothing. The **abstract value** of a `CharSet` (what a client thinks it is) is a set, and a set can't hold something twice. That is what "set" means.

The list is different. A list *can* hold copies, which is exactly why the rule is needed. So an RI talks about the **fields**: which values of them are allowed. Lecture 9 puts it as a function: the RI takes a rep and answers true (legal) or false (not legal).

You can see this by giving one ADT three reps. The spec and the abstract value stay the same. Only the RI changes:

| Rep (the fields) | Rep invariant |
| --- | --- |
| `List<Character> elts` | `elts` has no nulls and no duplicates |
| `String s` | no character appears twice in `s` |
| `boolean[] on` (the `LetterSet` from the last unit) | `on` is not null and has length 26 |

Two quick tests for a sentence that claims to be an RI:

- Does it name the fields?
- Could it be **false** for some values of those fields? If it can never be false, it rules nothing out.

```quiz
A `Clock` stores a time of day, like 9:05, in two fields: `private int hours;` and `private int minutes;`. Which of these belong in its rep invariant? Select all.

- [x] `0 <= hours <= 23`
- [x] `0 <= minutes <= 59`
- [ ] A time of day is between midnight and 11:59 pm. :: This is about the abstract value, and it is true of every time of day. It never mentions the fields, so it rules out nothing, not even `hours = 99`.
- [ ] `tick()` moves the time forward by one minute. :: That is the spec of an operation: what it does. The RI only says which field values are allowed.
- [ ] Two clocks that show the same time are equal. :: That is about comparing abstract values, not about which field values are legal.

> The RI is a rule about `hours` and `minutes`, and it is false for reps like `hours = 25` or `minutes = -1`. A sentence about the time itself, or about what an operation does, does not limit the fields at all.
```

Since an RI takes a rep and says true or false, you can write it as a Java method. For the `String` rep, you need to spot a repeated character. One way: `s.indexOf(ch)` gives the **first** position of `ch` in `s`. Walk along `"aba"` and compare:

```text
i = 0: s.charAt(0) is 'a', s.indexOf('a') is 0   same: no earlier copy
i = 1: s.charAt(1) is 'b', s.indexOf('b') is 1   same: no earlier copy
i = 2: s.charAt(2) is 'a', s.indexOf('a') is 0   not 2: there is an earlier 'a'
```

When the first position is not `i`, the character at `i` is a repeat, so the rep breaks the RI.

```code
title: The RI as a method
hint: The rep is a `String`. You need to know whether any character appears in it twice.
hint: Do what the `"aba"` walk did: for each position `i`, compare `s.indexOf(s.charAt(i))` with `i`. If they differ, the character at `i` also appears earlier.
hint: Loop `i` from `0` to `s.length() - 1`. If `s.indexOf(s.charAt(i)) != i`, return `false`. After the loop, return `true`.
A `CharSet` with a `String` rep has this RI: no character appears twice in `s`. Write `static boolean repOk(String s)`. It returns `true` when `s` is a legal rep, and `false` when it is not.

For example, `repOk("abc")` is `true` and `repOk("aba")` is `false`.

~~~starter
static boolean repOk(String s) {
    return true;
}
~~~
~~~check
Check.check("repOk(\"abc\")", true, () -> repOk("abc"));
Check.check("repOk(\"aba\")", false, () -> repOk("aba"));
Check.check("repOk(\"\")", true, () -> repOk(""));
Check.check("repOk(\"aA\")", true, () -> repOk("aA"));
Check.check("repOk(\"xyzz\")", false, () -> repOk("xyzz"));
~~~
~~~solution
static boolean repOk(String s) {
    for (int i = 0; i < s.length(); i++) {
        if (s.indexOf(s.charAt(i)) != i) {
            return false;
        }
    }
    return true;
}
~~~
```

## Step 4: checkRep

`repOk` answers a question. Inside a class, you usually want something louder: a method that **stops the program** the moment the RI is false. That method is called `checkRep()`. It checks each part of the RI and throws an exception if one fails.

It throws `IllegalStateException`, a built-in unchecked exception that means "this object is in a state it should never be in". Lecture 9 writes `checkRep` with `assert` instead. But assertions are off unless Java runs with `-ea` (you saw this in Module 1), and they are off on this site, so an `assert` would never fire here. Tutorial 6 also says not to use `assert` in the labs.

```java
private void checkRep() {
    for (int i = 0; i < elts.size(); i++) {
        Character c = elts.get(i);
        if (c == null) throw new IllegalStateException("null in elts");
        if (elts.indexOf(c) != i) throw new IllegalStateException("duplicate " + c);
    }
}
```

The key line is `elts.indexOf(c) != i`, the same trick as `repOk`. Check for `null` first. Here `indexOf` happens to cope with `null`, but many checks call a method on the element (like `c.compareTo(...)`). On a `null` that crashes with a `NullPointerException` from inside your checker, instead of your clear message.

Call `checkRep()` at the **end** of every creator, producer and mutator: every method that builds or changes a rep. While you debug, you can call it at the start too. Observers change nothing, so they can skip it.

What `checkRep` gives you: in testing, a bug shows up in the method that broke the rule, not ten calls later. What it does **not** give you: proof. It only checks the reps your tests happen to build, and it says nothing about whether a method did the right thing.

```code
title: Write checkRep
mode: class
hint: Loop over the positions of `elts`. Get the element at each position.
hint: Throw `new IllegalStateException(...)` if the element is `null`. Check that before anything else.
hint: Then throw if `elts.indexOf(c) != i`: that means `c` also appears earlier in the list.
This `CharSet` still has the buggy `insert`, and it already calls `checkRep()` at the end of the creator and both mutators. Write the body of `checkRep()` from the RI. Don't fix `insert`: the checks want `checkRep` to catch it.

~~~starter
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();

    CharSet() {
        checkRep();
    }

    void insert(Character c) {
        elts.add(c);
        checkRep();
    }

    void delete(Character c) {
        elts.remove(c);
        checkRep();
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    private void checkRep() {
    }
}
~~~
~~~check
CharSet s = new CharSet();
Check.check("insert('a'), then insert('b')", "no exception", () -> {
    try { s.insert('a'); s.insert('b'); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("then insert('a') a second time", "IllegalStateException", () -> {
    try { s.insert('a'); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("insert(null) on a new set", "IllegalStateException", () -> {
    try { new CharSet().insert(null); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("insert('x'), insert('y'), delete('x') on a new set", "no exception", () -> {
    try { CharSet t = new CharSet(); t.insert('x'); t.insert('y'); t.delete('x'); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
import java.util.*;

class CharSet {
    // Rep invariant: elts has no nulls and no duplicates
    private final List<Character> elts = new ArrayList<>();

    CharSet() {
        checkRep();
    }

    void insert(Character c) {
        elts.add(c);
        checkRep();
    }

    void delete(Character c) {
        elts.remove(c);
        checkRep();
    }

    boolean member(Character c) {
        return elts.contains(c);
    }

    private void checkRep() {
        for (int i = 0; i < elts.size(); i++) {
            Character c = elts.get(i);
            if (c == null) throw new IllegalStateException("null in elts");
            if (elts.indexOf(c) != i) throw new IllegalStateException("duplicate " + c);
        }
    }
}
~~~
```

```quiz
Ana writes an `insert` that does nothing: `void insert(Character c) { checkRep(); }`. Her `checkRep` is correct, and her tests call it after every operation. What happens?

- [ ] `checkRep` throws on the first `insert`. :: The list stays empty. An empty list has no nulls and no duplicates, so the RI is true.
- [x] `checkRep` never throws, and `insert` is still wrong.
- [ ] `checkRep` never throws, so `insert` is correct. :: `checkRep` only asks "is this rep legal?". It never asks "did `insert` add `c`?". A legal rep can still be the wrong answer.
- [ ] It does not compile, because `insert` must change `elts`. :: Java has no such rule. An empty method body compiles.

> The RI says which reps are legal, not which rep is the right one. An empty list is always legal, so a do-nothing `insert` passes every `checkRep`. Catching that bug needs a test that checks the result (`member(c)` after `insert(c)`). Lesson 4 of this unit names this as the second job every method has.
```

## Step 5: Put it together: a two-field RI

A `Battery` has a fixed capacity and a current charge, both whole numbers. Here is its spec:

| Operation | Spec |
| --- | --- |
| `Battery(int capacity)` | requires `capacity > 0`. Makes an empty battery. |
| `void use(int n)` | requires `n >= 0`. The charge drops by `n`, but never below `0`. |
| `void recharge(int n)` | requires `n >= 0`. The charge rises by `n`, but never above the capacity. |
| `int charge()` | Returns the current charge. |

Two fields, and the RI ties them together: `capacity > 0`, and `0 <= charge <= capacity`. One of the methods below breaks it.

```code
title: checkRep for Battery
mode: class
hint: The RI has two parts: `capacity > 0`, and `charge` is between `0` and `capacity`. Throw `new IllegalStateException(...)` if either part is false.
hint: `checkRep()` must also be called. Put a call at the end of the constructor, `use` and `recharge`.
hint: `if (capacity <= 0 || charge < 0 || charge > capacity) throw new IllegalStateException("bad battery");`
Write `checkRep()` and call it at the end of the creator and both mutators. Don't fix any method yet: the checks expect your `checkRep` to catch the buggy one.

~~~starter
class Battery {
    // Rep invariant: capacity > 0, and 0 <= charge <= capacity
    private int charge;
    private final int capacity;

    Battery(int capacity) {
        this.capacity = capacity;
        this.charge = 0;
    }

    void use(int n) {
        charge = Math.max(0, charge - n);
    }

    void recharge(int n) {
        charge = charge + n;
    }

    int charge() {
        return charge;
    }

    private void checkRep() {
    }
}
~~~
~~~check
Battery b = new Battery(10);
Check.check("Battery(10), recharge(6), use(2), use(20)", "no exception", () -> {
    try { b.recharge(6); b.use(2); b.use(20); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("then recharge(50)", "IllegalStateException", () -> {
    try { b.recharge(50); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
Check.check("Battery(3), recharge(3)", "no exception", () -> {
    try { new Battery(3).recharge(3); return "no exception"; } catch (RuntimeException e) { return e.getClass().getSimpleName(); }
});
~~~
~~~solution
class Battery {
    // Rep invariant: capacity > 0, and 0 <= charge <= capacity
    private int charge;
    private final int capacity;

    Battery(int capacity) {
        this.capacity = capacity;
        this.charge = 0;
        checkRep();
    }

    void use(int n) {
        charge = Math.max(0, charge - n);
        checkRep();
    }

    void recharge(int n) {
        charge = charge + n;
        checkRep();
    }

    int charge() {
        return charge;
    }

    private void checkRep() {
        if (capacity <= 0 || charge < 0 || charge > capacity) {
            throw new IllegalStateException("bad battery: charge " + charge + ", capacity " + capacity);
        }
    }
}
~~~
```

```quiz
A battery has capacity `10` and charge `7`. What is the smallest `n` for which the buggy `recharge(n)` leaves the RI false?

= 4
hint: The RI says `charge <= capacity`. After `recharge(n)` the charge is `7 + n`.
hint: Find the smallest `n` with `7 + n > 10`.
> After `recharge(n)` the charge is `7 + n`. The RI needs that to be at most `10`, so `n = 3` is fine and `n = 4` (charge `11`) breaks it. `use` can't break the RI, because `Math.max(0, ...)` stops at `0`. So `recharge` is the bug.
```

```code
title: Fix the method that breaks the RI
mode: class
hint: The spec says the charge "never goes above the capacity".
hint: After adding `n`, the charge must be at most `capacity`. `Math.min` picks the smaller of two numbers.
hint: `charge = Math.min(capacity, charge + n);`
Your `checkRep` found the bug. Fix `recharge` so it keeps the RI and meets its spec.

~~~starter
class Battery {
    // Rep invariant: capacity > 0, and 0 <= charge <= capacity
    private int charge;
    private final int capacity;

    Battery(int capacity) {
        this.capacity = capacity;
        this.charge = 0;
        checkRep();
    }

    void use(int n) {
        charge = Math.max(0, charge - n);
        checkRep();
    }

    void recharge(int n) {
        charge = charge + n;
        checkRep();
    }

    int charge() {
        return charge;
    }

    private void checkRep() {
        if (capacity <= 0 || charge < 0 || charge > capacity) {
            throw new IllegalStateException("bad battery: charge " + charge + ", capacity " + capacity);
        }
    }
}
~~~
~~~check
Battery b = new Battery(10);
Check.check("Battery(10), recharge(7): charge()", 7, () -> { b.recharge(7); return b.charge(); });
Check.check("then recharge(50): charge()", 10, () -> { b.recharge(50); return b.charge(); });
Check.check("then use(4): charge()", 6, () -> { b.use(4); return b.charge(); });
Check.check("then recharge(3): charge()", 9, () -> { b.recharge(3); return b.charge(); });
~~~
~~~solution
class Battery {
    // Rep invariant: capacity > 0, and 0 <= charge <= capacity
    private int charge;
    private final int capacity;

    Battery(int capacity) {
        this.capacity = capacity;
        this.charge = 0;
        checkRep();
    }

    void use(int n) {
        charge = Math.max(0, charge - n);
        checkRep();
    }

    void recharge(int n) {
        charge = Math.min(capacity, charge + n);
        checkRep();
    }

    int charge() {
        return charge;
    }

    private void checkRep() {
        if (capacity <= 0 || charge < 0 || charge > capacity) {
            throw new IllegalStateException("bad battery: charge " + charge + ", capacity " + capacity);
        }
    }
}
~~~
```

## Recap

- The **rep invariant** (RI) is a rule about the fields that must hold whenever no method is running. Write it as a comment above the fields.
- Without a written RI, a bug can be blamed on more than one method. With one, the bug is the method that leaves the RI false.
- An RI talks about the **fields**, and it can be false for some of their values. "The set has no duplicates" is about the abstract value and rules out nothing.
- `checkRep()` turns the RI into code that throws `IllegalStateException`. Call it at the end of every creator, producer and mutator. Check for `null` first.
- `checkRep` catches bugs while you test. It proves nothing: a method can keep the RI true and still do the wrong thing.
