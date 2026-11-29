# Inheritance vs. composition

```video
hxGOiiR9ZKg | The Flaws of Inheritance · CodeAesthetic · 10 min
```

By the end of this lesson you can explain how a subclass can break when it depends on how its parent is written, and fix it with composition: keep the object in a field, forward calls to it, and implement an interface to stay substitutable.

## Step 1: A subclass that counts wrong

The lecture wants a `HashSet` that also counts how many elements were ever added to it. Inheritance looks perfect: extend `HashSet`, override the two adding methods, and add one counter.

```java
public class InstrumentedHashSet<E> extends HashSet<E> {
    private int addCount = 0;   // number of insertions attempted

    public InstrumentedHashSet(Collection<? extends E> c) {
        super(c);               // start with the elements of c
    }

    @Override
    public boolean add(E o) {
        addCount++;
        return super.add(o);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);
    }

    public int getAddCount() { return addCount; }
}
```

Remember from Module 0 ("Polymorphism: compile-time and run-time types"): the **object** decides which version of a method runs. That stays true even when the call comes from inside the parent's own code.

```quiz
From Lecture 11. What does this code print? Type the two numbers, separated by a comma.

~~~java
InstrumentedHashSet<String> s = new InstrumentedHashSet<String>(List.of());
System.out.println(s.getAddCount());
s.addAll(Arrays.asList("CPEN", "221"));
System.out.println(s.getAddCount());
~~~

= 0, 4
= 0,4
hint: The first line is easy: the set starts from `List.of()`, an empty list, so nothing has been added yet. For the second, follow `super.addAll(c)`: how does `HashSet` add each element?
hint: `HashSet`'s `addAll` adds the elements one at a time by calling `add`. On this object, which `add` runs?
> The set starts from an empty list, so the first line prints 0. Then `addAll` adds 2 to the count and calls `super.addAll`. `HashSet` gets its `addAll` from `AbstractCollection`, and that version calls `add` once per element. The object is an `InstrumentedHashSet`, so each of those calls runs the **overridden** `add`, which adds 1 more each time. 2 + 1 + 1 = 4. Each element was counted twice.
```

```code
mode: class
title: Count each element once
hint: Each element passed to `addAll` already goes through your `add`, which counts it. So `addAll` is counting a second time.
hint: Remove the line `addCount += c.size();` from `addAll`. Keep `return super.addAll(c);`.
hint: `addAll` becomes `@Override public boolean addAll(Collection<? extends E> c) { return super.addAll(c); }` (or delete that override entirely).
Fix `InstrumentedHashSet` so `getAddCount()` is the number of elements passed to `add` and `addAll` since the set was made. Each element counts once, even one that was already in the set.

~~~starter
import java.util.*;

class InstrumentedHashSet<E> extends HashSet<E> {
    private int addCount = 0;

    @Override
    public boolean add(E o) {
        addCount++;
        return super.add(o);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);
    }

    public int getAddCount() { return addCount; }
}
~~~
~~~check
import java.util.*;
InstrumentedHashSet<String> s = new InstrumentedHashSet<>();
Check.check("getAddCount() after addAll([CPEN, 221])", 2, () -> { s.addAll(Arrays.asList("CPEN", "221")); return s.getAddCount(); });
Check.check("getAddCount() after add(\"x\")", 3, () -> { s.add("x"); return s.getAddCount(); });
Check.check("getAddCount() after addAll([a, a]): two attempts", 5, () -> { s.addAll(Arrays.asList("a", "a")); return s.getAddCount(); });
Check.check("size() (the set itself still works)", 4, () -> s.size());
~~~
~~~solution
import java.util.*;

class InstrumentedHashSet<E> extends HashSet<E> {
    private int addCount = 0;

    @Override
    public boolean add(E o) {
        addCount++;
        return super.add(o);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return super.addAll(c);
    }

    public int getAddCount() { return addCount; }
}
~~~
```

## Step 2: That fix leans on a secret

Your fix works today. But it only works because `HashSet`'s `addAll` happens to call `add`. Is that promised? Here is the spec of `addAll` that the lecture quotes from `AbstractCollection`:

```text
Adds all of the elements in the specified collection to this collection.
```

It never says whether `addAll` calls `add`. A method calling another method of the same object like this is called **self-use**. Nobody promised it, so a future Java could add the elements another way. Then your fixed class would count 0 for every `addAll`, and nothing would warn you. The lecture's point: a subclass can end up depending on **unspecified details** of how its parent is written. That is what "inheritance can break encapsulation" means.

Note that `InstrumentedHashSet` is not an LSP problem. It has the same signatures, adds no exceptions, asks no more, and keeps every promise `HashSet` makes. The trouble is that **its own** count depends on the parent's insides.

The lecture lists three ways out:

1. **Redesign for inheritance:** the parent documents its self-use in the spec, for example `// self-use: calls add(E) once per element of c`. Now it is a promise, and the parent must keep it.
2. **Prohibit inheritance:** declare the parent `final class`, so nothing can subclass it, and nothing can depend on what it never promised.
3. **Composition:** don't extend at all (next step).

```quiz
From Lecture 11. Does `InstrumentedHashSet` violate the LSP?

- [ ] Yes, because it counts each element twice. :: Counting is `InstrumentedHashSet`'s own feature. `HashSet` makes no promise about counting, so a wrong count breaks `InstrumentedHashSet`'s own spec, not `HashSet`'s.
- [x] No. It keeps every promise `HashSet` makes, but it is still broken, because it depends on how `HashSet`'s `addAll` is written.
- [ ] Yes, because it overrides `add` and `addAll`. :: Overriding is allowed. A subtype breaks the LSP only when an override asks more or promises less than the parent's spec.
- [ ] No, so the class is fine. :: Keeping `HashSet`'s promises makes it substitutable, but its own count is still wrong, and the "fixed" version only works by luck.

> Same signatures, same return types, no new exceptions, no stronger preconditions: a `HashSet` client can't tell the difference. Yet the class is broken, because its correctness hangs on a detail (`addAll` calls `add`) that `HashSet`'s spec never promised. The LSP is about the parent's promises; this bug is about the parent's secrets.
```

You are the author of a parent class now. Use solution 1: keep a self-use promise.

```code
mode: class
title: Keep the self-use promise
hint: Right now `addAll` adds straight to `items`, so it never calls `add`. A subclass that counts inside `add` would miss these elements.
hint: Loop over `c` and call `add(e)` for each element, in order. Don't touch `items` directly in `addAll`.
hint: `for (E e : c) { add(e); }`
`Bag`'s spec for `addAll` promises self-use: it calls `add(e)` once for each element of `c`, in order. The starter breaks that promise. Fix `addAll` so it keeps it.

The check makes a subclass of `Bag` that counts calls to `add`, and holds it in a `Bag` variable.

~~~starter
import java.util.*;

class Bag<E> {
    private final List<E> items = new ArrayList<>();

    // effects: adds e to the bag
    void add(E e) { items.add(e); }

    // effects:  adds every element of c to the bag, in order
    // self-use: calls add(e) once for each element e of c, in order
    void addAll(Collection<? extends E> c) {
        items.addAll(c);
    }

    int size() { return items.size(); }

    List<E> contents() { return new ArrayList<>(items); }
}
~~~
~~~check
import java.util.*;
class CountingBag<E> extends Bag<E> {
    final List<E> seen = new ArrayList<>();
    @Override void add(E e) { seen.add(e); super.add(e); }
}
CountingBag<String> counting = new CountingBag<>();
Bag<String> bag = counting;
Check.check("add calls seen by a subclass after bag.addAll([x, y, z])", List.of("x", "y", "z"), () -> { bag.addAll(List.of("x", "y", "z")); return counting.seen; });
Check.check("bag.contents() afterwards", List.of("x", "y", "z"), () -> bag.contents());
Check.check("a plain Bag: addAll([p, q]) then size()", 2, () -> { Bag<String> b = new Bag<>(); b.addAll(List.of("p", "q")); return b.size(); });
~~~
~~~solution
import java.util.*;

class Bag<E> {
    private final List<E> items = new ArrayList<>();

    // effects: adds e to the bag
    void add(E e) { items.add(e); }

    // effects:  adds every element of c to the bag, in order
    // self-use: calls add(e) once for each element e of c, in order
    void addAll(Collection<? extends E> c) {
        for (E e : c) {
            add(e);
        }
    }

    int size() { return items.size(); }

    List<E> contents() { return new ArrayList<>(items); }
}
~~~
```

## Step 3: Composition: wrap it, don't extend it

**Composition** means an object holds another object in a field and uses it to do its work. It **has** a set; it is not a set. Forwarding a call to that object is called **delegation**. The lecture's third solution:

```java
public class InstrumentedHashSet<E> {             // no extends
    private final HashSet<E> s = new HashSet<E>();  // the set we delegate to
    private int addCount = 0;
    // (the lecture's constructor is left out here)

    public boolean add(E o) {
        addCount++;
        return s.add(o);                           // forward to the inner set
    }
    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return s.addAll(c);                        // forward
    }
    public int getAddCount() { return addCount; }
    // ... and every other method we want to offer, forwarded the same way
}
```

The key line is `s.addAll(c)`. When the inner `HashSet` calls `add` on itself, it calls **its own** `add`, because the inner object is a plain `HashSet`. The wrapper's `add` is never involved. So the double count from Step 1 can't happen, and it doesn't matter how `HashSet` is written inside. This kind of class is called a **wrapper**.

```code
mode: class
title: A counting wrapper
hint: Delete `extends HashSet<E>` and add a field `private final Set<E> s = new HashSet<>();`.
hint: Each method forwards to `s`: `add` counts 1 then returns `s.add(o)`; `addAll` counts `c.size()` then returns `s.addAll(c)`.
hint: `contains` returns `s.contains(o)` and `size` returns `s.size()`. Without `extends`, `super` no longer works, so every `super.` becomes `s.`.
Rewrite `CountingSet` with composition: no `extends`, a private `Set<E>` field, and forwarding. It offers `add`, `addAll`, `contains`, `size` and `getAddCount`. `getAddCount()` is the number of elements passed to `add` and `addAll`, each counted once.

~~~starter
import java.util.*;

class CountingSet<E> extends HashSet<E> {
    private int addCount = 0;

    @Override
    public boolean add(E o) {
        addCount++;
        return super.add(o);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);
    }

    public int getAddCount() { return addCount; }
}
~~~
~~~check
import java.util.*;
CountingSet<String> cs = new CountingSet<>();
Check.check("getAddCount() after addAll([CPEN, 221])", 2, () -> { cs.addAll(Arrays.asList("CPEN", "221")); return cs.getAddCount(); });
Check.check("add(\"CPEN\") again returns false (already there)", false, () -> cs.add("CPEN"));
Check.check("getAddCount() now", 3, () -> cs.getAddCount());
Check.check("contains(\"221\"), and size()", List.of(true, 2), () -> List.of(cs.contains("221"), cs.size()));
Check.check("CountingSet extends nothing (its superclass is Object)", "Object", () -> CountingSet.class.getSuperclass().getSimpleName());
Check.check("CountingSet has a private Set field to delegate to", true, () -> {
    for (java.lang.reflect.Field f : CountingSet.class.getDeclaredFields())
        if (Set.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isPrivate(f.getModifiers())) return true;
    return false;
});
~~~
~~~solution
import java.util.*;

class CountingSet<E> {
    private final Set<E> s = new HashSet<>();
    private int addCount = 0;

    public boolean add(E o) {
        addCount++;
        return s.add(o);
    }

    public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return s.addAll(c);
    }

    public boolean contains(Object o) {
        return s.contains(o);
    }

    public int size() {
        return s.size();
    }

    public int getAddCount() { return addCount; }
}
~~~
```

Composition has a price. Your `CountingSet` is no longer a `HashSet`, or a `Set` of any kind, as far as Java is concerned. It may behave exactly like one, but Java only allows a substitution that is **declared** with `extends` or `implements`.

```quiz
`CountingSet<E>` is your class from above: no `extends`, no `implements`. Which lines compile? Select all.

- [x] `CountingSet<String> c = new CountingSet<>(); c.add("x");`
- [ ] `Set<String> s = new CountingSet<>();` :: `CountingSet` never says it is a `Set`. Having the same methods is not enough: Java needs a declared relationship.
- [ ] `HashSet<String> h = new CountingSet<>();` :: It doesn't extend `HashSet` any more. That was the whole point of composition.
- [x] `CountingSet<String> c = new CountingSet<>(); int n = c.size();`

> Composition gives you code reuse without depending on the parent's insides, but it does not give you subtyping. Code that asks for a `Set` can't take a `CountingSet`. The next step gets subtyping back.
```

## Step 4: An interface gives the subtyping back

The lecture's fix: declare that the wrapper **implements an interface**. `class InstrumentedHashSet<E> implements Set<E>` is a Java subtype of `Set` again, and it is a true subtype if every method keeps `Set`'s spec. It is still not a `HashSet`, and that is fine: clients should ask for the interface (`Set`), not one particular class.

An interface gives you subtyping **without inheriting any code**, so there are no parent insides to depend on. An **abstract class** sits in between: it can hand subclasses some shared code (a helper or template), which saves writing methods. The lecture's advice is to offer one when it helps, but keep using it optional, and document any self-use it relies on.

The cost of a wrapper: it must forward **every** method the interface lists. The real `Set` has more than a dozen. This lesson uses a smaller interface:

```java
interface Basket<E> {
    boolean add(E e);                          // effects: adds e; returns true if e was not already there
    void addAll(Collection<? extends E> c);    // effects: adds every element of c
    boolean contains(E e);                     // effects: returns true if e is in the basket
    int size();                                // effects: returns how many elements are in the basket
}
```

```quiz
`class W<E> implements Basket<E>` holds a `private final Basket<E> inner` and forwards every call to it. Which statements are true? Select all.

- [x] A `W<String>` can be passed to a method that takes a `Basket<String>`.
- [x] If `inner`'s `addAll` calls `add`, it calls `inner`'s own `add`, not `W`'s.
- [ ] `W` must also extend whatever class `inner` is, or it won't compile. :: `W` only has to implement `Basket`'s methods. It never extends the class it wraps; it just holds one in a field.
- [ ] `W` may skip `size()`, because `inner` already has it. :: An interface's methods are promises the class itself must keep. Leave one out and Java refuses to compile `W`: it "does not override abstract method size()".

> `implements Basket<E>` makes `W` a Java subtype of `Basket`, so it is substitutable again, while composition keeps it safe from `inner`'s self-use. The price is forwarding every method by hand.
```

```code
mode: class
title: Implement the interface
hint: Press Check and read the error: `report` wants a `Basket<String>`, and `CountingBasket` doesn't say it is one.
hint: Add `implements Basket<E>` to the class header. Java then complains that `size()` is missing, so write it, forwarding to `inner`.
hint: `public int size() { return inner.size(); }`, and put `@Override` on all four `Basket` methods.
`CountingBasket` already wraps a `HashBasket` and forwards three of the four methods. Make it a `Basket` so `Report.report` accepts it. Do not change `Basket`, `HashBasket` or `Report`.

~~~starter
import java.util.*;

interface Basket<E> {
    boolean add(E e);
    void addAll(Collection<? extends E> c);
    boolean contains(E e);
    int size();
}

class HashBasket<E> implements Basket<E> {
    private final Set<E> s = new HashSet<>();
    public boolean add(E e) { return s.add(e); }
    public void addAll(Collection<? extends E> c) { for (E e : c) add(e); }   // self-use
    public boolean contains(E e) { return s.contains(e); }
    public int size() { return s.size(); }
}

class CountingBasket<E> {
    private final Basket<E> inner = new HashBasket<>();
    private int addCount = 0;

    public boolean add(E e) { addCount++; return inner.add(e); }
    public void addAll(Collection<? extends E> c) { addCount += c.size(); inner.addAll(c); }
    public boolean contains(E e) { return inner.contains(e); }
    public int getAddCount() { return addCount; }
}

class Report {
    static String report(Basket<String> b) {
        b.addAll(List.of("CPEN", "221"));
        return b.size() + " in the basket";
    }

    static String countedReport() {
        CountingBasket<String> cb = new CountingBasket<>();
        return report(cb) + ", " + cb.getAddCount() + " added";
    }
}
~~~
~~~check
import java.util.*;
Check.check("Report.countedReport()", "2 in the basket, 2 added", () -> Report.countedReport());
Check.check("CountingBasket is a Basket", true, () -> Basket.class.isAssignableFrom(CountingBasket.class));
Check.check("CountingBasket extends nothing (its superclass is Object)", "Object", () -> CountingBasket.class.getSuperclass().getSimpleName());
~~~
~~~solution
import java.util.*;

interface Basket<E> {
    boolean add(E e);
    void addAll(Collection<? extends E> c);
    boolean contains(E e);
    int size();
}

class HashBasket<E> implements Basket<E> {
    private final Set<E> s = new HashSet<>();
    public boolean add(E e) { return s.add(e); }
    public void addAll(Collection<? extends E> c) { for (E e : c) add(e); }   // self-use
    public boolean contains(E e) { return s.contains(e); }
    public int size() { return s.size(); }
}

class CountingBasket<E> implements Basket<E> {
    private final Basket<E> inner = new HashBasket<>();
    private int addCount = 0;

    @Override public boolean add(E e) { addCount++; return inner.add(e); }
    @Override public void addAll(Collection<? extends E> c) { addCount += c.size(); inner.addAll(c); }
    @Override public boolean contains(E e) { return inner.contains(e); }
    @Override public int size() { return inner.size(); }
    public int getAddCount() { return addCount; }
}

class Report {
    static String report(Basket<String> b) {
        b.addAll(List.of("CPEN", "221"));
        return b.size() + " in the basket";
    }

    static String countedReport() {
        CountingBasket<String> cb = new CountingBasket<>();
        return report(cb) + ", " + cb.getAddCount() + " added";
    }
}
~~~
```

`HashBasket`'s `addAll` calls `add`, exactly the self-use that broke `InstrumentedHashSet`. The count is still 2, because those calls go to `HashBasket`'s own `add`.

## Step 5: Put it together: a wrapper for any basket

The textbook's version of a wrapper goes one step further: it takes the object to delegate to **in its constructor**, with the interface as the field's type. Then one wrapper works around any implementation:

```java
public final class AuditedRouter implements Router {
    private final Router delegate;                       // any Router at all
    public AuditedRouter(Router delegate) { this.delegate = delegate; }
    // ... each method forwards to delegate
}
```

The check below uses two `Basket` implementations you can't see. `SelfUseBasket`'s `addAll` calls `add` for each element. `BulkBasket`'s `addAll` adds them all at once without calling `add`. A lecture-style **subclass** of `SelfUseBasket` would count 4 for `addAll` of two elements, and a subclass of `BulkBasket` would count 2: the answer depends on the parent's insides. Your wrapper must count 2 over both.

```code
mode: class
title: CountingBasket for any basket
hint: Store the constructor's argument in a field: `private final Basket<E> inner;` and `this.inner = inner;` in the constructor.
hint: Every `Basket` method forwards to `inner`. `add` also adds 1 to the count, and `addAll` adds `c.size()`.
hint: `@Override public void addAll(Collection<? extends E> c) { addCount += c.size(); inner.addAll(c); }`. Write the other three the same way, then `getAddCount()`.
Write `class CountingBasket<E> implements Basket<E>`. Its constructor `CountingBasket(Basket<E> inner)` takes the basket to wrap. Every `Basket` method forwards to `inner`. `getAddCount()` returns the number of elements passed to `add` and `addAll` since the wrapper was made, each counted once (even an element that was already there).

~~~starter
import java.util.*;

interface Basket<E> {
    boolean add(E e);
    void addAll(Collection<? extends E> c);
    boolean contains(E e);
    int size();
}

class CountingBasket<E> implements Basket<E> {
    CountingBasket(Basket<E> inner) {
    }

    @Override public boolean add(E e) { return false; }
    @Override public void addAll(Collection<? extends E> c) { }
    @Override public boolean contains(E e) { return false; }
    @Override public int size() { return 0; }
    public int getAddCount() { return 0; }
}
~~~
~~~check
import java.util.*;
class SelfUseBasket<E> implements Basket<E> {
    private final Set<E> s = new HashSet<>();
    public boolean add(E e) { return s.add(e); }
    public void addAll(Collection<? extends E> c) { for (E e : c) add(e); }
    public boolean contains(E e) { return s.contains(e); }
    public int size() { return s.size(); }
}
class BulkBasket<E> implements Basket<E> {
    private final List<E> items = new ArrayList<>();
    public boolean add(E e) { if (items.contains(e)) return false; items.add(e); return true; }
    public void addAll(Collection<? extends E> c) { for (E e : c) if (!items.contains(e)) items.add(e); }
    public boolean contains(E e) { return items.contains(e); }
    public int size() { return items.size(); }
}
CountingBasket<String> overSelf = new CountingBasket<>(new SelfUseBasket<>());
CountingBasket<String> overBulk = new CountingBasket<>(new BulkBasket<>());
Basket<String> asBasket = overBulk;
Check.check("over SelfUseBasket: addAll([CPEN, 221]), then getAddCount()", 2, () -> { overSelf.addAll(List.of("CPEN", "221")); return overSelf.getAddCount(); });
Check.check("over BulkBasket: addAll([CPEN, 221]), then getAddCount()", 2, () -> { asBasket.addAll(List.of("CPEN", "221")); return overBulk.getAddCount(); });
Check.check("over BulkBasket, through a Basket variable: add(\"CPEN\") again", false, () -> asBasket.add("CPEN"));
Check.check("over BulkBasket: add(\"x\"), then size(), contains(\"x\"), getAddCount()", List.of(3, true, 4), () -> { asBasket.add("x"); return List.of(asBasket.size(), asBasket.contains("x"), overBulk.getAddCount()); });
Check.check("over SelfUseBasket: the elements really reach the inner basket", true, () -> {
    Basket<String> inner = new SelfUseBasket<>();
    new CountingBasket<>(inner).addAll(List.of("a", "b"));
    return inner.contains("a") && inner.contains("b") && inner.size() == 2;
});
~~~
~~~solution
import java.util.*;

interface Basket<E> {
    boolean add(E e);
    void addAll(Collection<? extends E> c);
    boolean contains(E e);
    int size();
}

class CountingBasket<E> implements Basket<E> {
    private final Basket<E> inner;
    private int addCount = 0;

    CountingBasket(Basket<E> inner) {
        this.inner = inner;
    }

    @Override public boolean add(E e) { addCount++; return inner.add(e); }
    @Override public void addAll(Collection<? extends E> c) { addCount += c.size(); inner.addAll(c); }
    @Override public boolean contains(E e) { return inner.contains(e); }
    @Override public int size() { return inner.size(); }
    public int getAddCount() { return addCount; }
}
~~~
```

The textbook's rule of thumb for choosing: "needs the services of" suggests composition. "Can replace every use of" is what public subtyping needs.

```quiz
In which of these cases is `extends` (inheriting from a concrete class) a good choice? Select all.

- [x] The parent was designed for extension: its spec documents its self-use, and your subclass is a true subtype.
- [ ] A `Stack` class wants to reuse `ArrayList`'s storage, so it writes `class Stack<E> extends ArrayList<E>`. :: The stack would inherit `add(int index, E e)`, `remove(int index)` and the rest, so a client could break stack order. A stack needs the services of a list: hold one in a field and delegate.
- [ ] You want a counting wrapper that works around any `Basket` implementation. :: A subclass is tied to one parent class and its insides. Implement `Basket` and delegate to a `Basket` field, as you just did.
- [ ] The class you want to reuse is declared `final`. :: Then Java won't let you extend it at all. That is the lecture's solution 2: the author chose to prohibit inheritance.

> Inherit only when the subclass really can replace the parent everywhere and the parent was built to be extended. Otherwise, wrap it: composition reuses the code without depending on how the parent is written, and an interface gives the substitutability back.
```

## Recap

- A subclass can depend on how its parent is written inside, such as whether `addAll` calls `add` (**self-use**). The lecture's `InstrumentedHashSet` counts 4 instead of 2 because of it.
- That class keeps every `HashSet` promise, so it is not an LSP violation; it is broken because it relies on a detail the parent never promised.
- Three ways out: the parent documents its self-use, the parent is `final`, or you use **composition**.
- Composition: hold the object in a private field and **delegate** (forward) each call. The inner object's self-calls never reach the wrapper.
- A wrapper is not a subtype of what it wraps. Declare `implements` on an interface to get substitutability back, and forward every method the interface lists.
