# Subtypes and equality

Java lets one class `extend` another, or `implement` an interface, and then use the child anywhere the parent is expected. The compiler only checks that the method names and types line up. It does **not** check that the child keeps the parent's promises. This lesson is about the rule that makes substitution safe, and about the most important promises every Java object makes: `equals` and `hashCode`.

**By the end of this lesson you can:**

- predict which method runs, from the compile-time and runtime types
- tell overriding from overloading, and use `@Override`
- decide whether a subclass is a true subtype (the Liskov Substitution Principle)
- explain why `List<String>` is not a `List<Object>`, and use wildcards
- write `equals` and `hashCode` that follow their contracts

```video
jhDUxynEQRI | Polymorphism · Coding with John · 7 min
AoUVdLWLFQw | .equals() vs == · Coding with John · 9 min
7V3589CReug | Overriding equals and hashCode · Deege · 7 min
```

## 1. Subclasses and inheritance

A subclass gets every field and method of its parent, and only writes what is different. The lecture's example is a web store:

```java
class Product {
    private float price;
    public float getPrice() { return price; }
    public float getTax() { return getPrice() * 0.095f; }
}

class SaleProduct extends Product {
    private float factor;
    @Override
    public float getPrice() { return super.getPrice() * factor; }   // super = the parent's version
}
```

`SaleProduct` did not rewrite `getTax`, and it still works correctly: `getTax` calls `getPrice()`, and on a `SaleProduct` that means the discounted price.

## 2. Which method runs?

Every variable has a **compile-time type** (what you declared it as). Every object has a **runtime type** (the class it was created with, by `new`).

```java
A a2 = new B();   // compile-time type of a2: A.  Runtime type of the object: B.
```

Two rules:

- The **compile-time type** decides which method calls are **allowed**. You can only call methods that `A` has.
- The **runtime type** decides which version **runs**. If `B` overrides the method, `B`'s version runs. This is called **dynamic dispatch**.

```quiz
What does this print? Type the two numbers separated by a comma.

~~~java
class A { public int f() { return 10; } }
class B extends A { public int f() { return 20; } }

A a1 = new A();
A a2 = new B();
System.out.println(a1.f());
System.out.println(a2.f());
~~~
= 10, 20
= 10,20
> `a1` points at an `A`, so `A.f` runs: 10. `a2` is declared as `A`, but the object is a `B`, and `B` overrides `f`, so `B.f` runs: 20. The declared type does not choose the version; the object does.
```

## 3. Overriding vs overloading

- **Overriding**: the subclass has a method with the **same name and same parameter types**. It replaces the parent's version.
- **Overloading**: a method with the **same name but different parameters**. It is a separate, unrelated method that just happens to share a name.

Overloading by accident is a classic bug. The lecture's example:

```java
class A { public int f() { return 10; } }
class B extends A { public int f(int x) { return x; } }   // f(int), not f(): overloads!

A a2 = new B();
a2.f();      // 10. B did not override f(), so A's version runs.
a2.f(20);    // compile error: A has no f(int), and a2's compile-time type is A
```

**Always write `@Override`** on a method you mean to override. Then the compiler checks it, and the mistake above becomes an error: "method does not override a method from its superclass".

```quiz
With `B` defining only `f(int x)` (no `f()`), which statements are true? Select all.
- [x] `new B().f()` returns 10
- [x] `A a2 = new B(); a2.f(20);` does not compile
- [x] `B b = new B(); b.f(20);` returns 20
- [ ] Adding `@Override` above `f(int x)` would make it override `f()`
> `B` inherits `f()` from `A`, so it returns 10. `a2.f(20)` fails because `A` has no `f(int)`. Through a `B` variable, `f(20)` is allowed and returns 20. `@Override` does not change what the method is; it makes the compiler reject `f(int x)`, because it does not override anything.
```

## 4. True subtypes: the Liskov Substitution Principle

Java accepts any `extends` as long as the method signatures match. But a subclass can still break code that was written for the parent:

```java
class FullDay {
    /** effects: returns 8 */
    int hours() { return 8; }
}
class ShortDay extends FullDay {
    @Override int hours() { return 6; }   // compiles, but breaks the promise
}
```

A client written for `FullDay` may rely on getting 8. Hand it a `ShortDay` and it breaks. `ShortDay` is a Java subtype, but not a **true subtype**.

**The Liskov Substitution Principle (LSP)**: B is a true subtype of A if code that works with an A still works when given a B. In practice, every overriding method's spec must be **at least as strong** as the parent's (the rule from Stronger and weaker specs):

- **precondition: weaker or equal.** Accept every input the parent accepts. Ask nothing extra.
- **postcondition: stronger or equal.** On those inputs, promise everything the parent promised.
- **no new exceptions** on inputs the parent accepts, and **nothing new in the modifies clause**.
- **no removing methods.**

Types follow the same logic:

- A **return type** may be replaced by a **subtype** (a `SaleProduct` is still a `Product`). This is called covariance, and Java allows it.
- A **parameter type** could in theory be replaced by a **supertype**, but Java treats that as overloading, not overriding. A parameter may never be narrowed to a subtype.

```quiz
`Product` has `Product recommend(Product ref)`. Which would be valid overrides in a true subtype `SaleProduct`? Select all.
- [ ] `Product recommend(SaleProduct ref)`
- [x] `SaleProduct recommend(Product ref)`
- [ ] `Product recommend(Product ref) throws NoSaleException` (a checked exception)
- [ ] `Product recommend(Object ref)`
> Returning a `SaleProduct` is fine: callers expect a `Product`, and they get one. Narrowing the parameter to `SaleProduct` would refuse plain products the parent accepted (and Java would treat it as an overload). A new checked exception is a new failure, and callers do not handle it. `recommend(Object)` would be fine in theory, but Java treats it as an overload, not an override.
```

## 5. Lecture examples: when "is a" is not a subtype

**Square and Rectangle.** Mathematically every square is a rectangle. But a mutable `Rectangle` promises this:

```java
// requires: w > 0, h > 0
// effects:  this.width becomes w and this.height becomes h
void setSize(int w, int h);
```

A `Square` cannot keep that promise for `setSize(2, 5)`. Requiring `w == h` strengthens the precondition. Ignoring `h` weakens the postcondition. Throwing an exception is a new failure. Every option breaks the LSP. And `Rectangle` is not a subtype of `Square` either, because a square promises equal sides. The fixes: make them unrelated (or siblings under a common `Shape`), or make them **immutable**, so there is no `setSize` at all.

**NonEmptySet.** A subtype of `CharSet` that must never be empty. Its `delete` throws `EmptySetException` instead of removing the last element.

```quiz
Is `NonEmptySet` (a `CharSet` whose `delete` throws instead of removing the last element) a true subtype of `CharSet`?
- [ ] Yes, because its RI is just stricter
- [ ] Yes, if `EmptySetException` is unchecked
- [x] No, because `delete` no longer always removes the element, which weakens the postcondition
> `CharSet.delete` promises the set afterwards is the old set minus `c`. On a one-element `NonEmptySet`, that promise fails. Making the exception unchecked does not help: the problem is the broken postcondition, not the signature. (Its RI does gain a clause, `size >= 1`, and its AF stays the same, but that is not what decides subtyping.)
```

## 6. A parent that leaves room

A parent can promise less, which gives subclasses more room. `GateFee` does not promise one number. For `stops >= 0` it promises `0 <= fare <= 100 * (stops + 1)`. So `fare(3)` may return anything from 0 to 400. `OffPeakFee` promises exactly `40 * (stops + 1)`, which is 160 for 3 stops, inside 0 to 400. A `GateFee` client cannot tell.

These overrides would **not** be subtypes:

- `return 100 * (stops + 1) + 1` is 401 when `stops` is 3, past the parent's maximum.
- `if (stops == 0) throw new IllegalArgumentException()` rejects an input the parent accepts.

```quiz
`GateFee.fare(stops)` promises only `0 <= fare <= 100 * (stops + 1)` for every `stops >= 0`. Which overrides are true subtypes? Select all.
- [x] `return 40 * (stops + 1);`
- [x] `return 0;`
- [ ] `return 100 * (stops + 1) + 1;`
- [ ] `if (stops == 0) throw new IllegalArgumentException(); return 0;`
> 40 × (stops + 1) and 0 are both inside the range for every stops, including 0. One past the maximum breaks a client that trusts the upper bound. Throwing at 0 is a new failure on an input the parent allowed.
```

## 7. Generics and subtyping

`String` is a subtype of `Object`. Is `List<String>` a subtype of `List<Object>`? **No.** The lecture shows why:

```java
List<String> ls = new ArrayList<>();
List<Object> lo = ls;          // suppose Java allowed this
lo.add(new Object());          // fine for a List<Object>
String s = ls.get(0);          // but ls now holds an Object, not a String!
```

So Java rejects line 2 at compile time. Arrays made the opposite choice, and pay for it at runtime:

```java
Object[] objs = new String[1];     // compiles: arrays ARE covariant
objs[0] = Integer.valueOf(42);     // compiles, then throws ArrayStoreException
```

To write a method that accepts "a list of any type", use a **wildcard**:

```java
void printAll(Collection<?> c) {              // a collection of some unknown type
    for (Object e : c) System.out.println(e); // reading is fine
    // c.add(...)  does not compile: we do not know what type fits
}

void drawAll(List<? extends Shape> shapes) {  // a list of Shape or any subtype
    for (Shape s : shapes) s.draw();          // reading as Shape is fine
    // shapes.add(new Circle())  does not compile: it might be a List<Square>
}
```

The rule: with `?` or `? extends T`, **reading is safe, writing is not**.

```quiz
Which of these compile? Select all.
- [ ] `List<Object> lo = new ArrayList<String>();`
- [x] `Object[] arr = new String[3];`
- [x] `List<? extends Number> nums = new ArrayList<Integer>();`
- [ ] `List<? extends Number> nums = new ArrayList<Integer>(); nums.add(5);`
> Generic types do not follow their type arguments, so a `List<String>` is not a `List<Object>`. Arrays do, so the second compiles (and can throw `ArrayStoreException` later). `? extends Number` accepts a list of `Integer`, but you cannot add to it: Java cannot know it is safe, because it could be a `List<Double>`.
```

## 8. Inheritance can break encapsulation

The lecture's `InstrumentedHashSet` counts how many elements were ever added:

```java
public class InstrumentedHashSet<E> extends HashSet<E> {
    private int addCount = 0;

    @Override public boolean add(E e) { addCount++; return super.add(e); }
    @Override public boolean addAll(Collection<? extends E> c) {
        addCount += c.size();
        return super.addAll(c);
    }
    public int getAddCount() { return addCount; }
}
```

```quiz
`s` is an empty `InstrumentedHashSet`. After `s.addAll(List.of("CPEN", "221"))`, what does `s.getAddCount()` return in standard Java?
= 4
> `addAll` adds 2. Then `super.addAll` (inherited from `AbstractCollection`) calls `add` once per element, and that is our overridden `add`, which adds 1 each time. Total 4. The parent's spec never said whether `addAll` calls `add`, so the subclass silently depended on a detail nobody promised.
```

Fixes: the parent documents its self-calls ("`addAll` calls `add` once per element"), or the parent is `final` so nobody can subclass it, or, best, use **composition**: keep a `HashSet` as a private field and forward calls to it. Then the parent's internal calls cannot reach your code. To keep substitutability, have the wrapper `implements Set<E>`.

## 9. equals and hashCode

`==` asks: **are these the same object?** `equals` asks: **do these have the same value?**

```java
String a = new String("hi");
String b = new String("hi");
a == b         // false: two different objects
a.equals(b)    // true: same characters
```

Every class inherits `equals` and `hashCode` from `Object`. The default `equals` is just `==`. To compare by value, override **both**.

**The `equals` contract** (for non-null `x`, `y`, `z`):

- reflexive: `x.equals(x)` is true
- symmetric: `x.equals(y)` is the same as `y.equals(x)`
- transitive: if `x.equals(y)` and `y.equals(z)`, then `x.equals(z)`
- `x.equals(null)` is false, and an object of a different class gives false, not an exception

**The `hashCode` contract**: if `x.equals(y)`, then `x.hashCode() == y.hashCode()`. Unequal objects *may* share a hash code. A `HashSet` first looks only in the bucket for the hash code, so if two equal objects have different hash codes, `contains` can miss.

For a badge whose value is its line and zone:

```java
@Override
public boolean equals(Object other) {
    if (this == other) return true;
    if (other == null || other.getClass() != Badge.class) return false;
    Badge that = (Badge) other;
    return zone == that.zone && line.equals(that.line);
}

@Override
public int hashCode() {
    return Objects.hash(line, zone);   // the same fields as equals
}
```

`getClass() != Badge.class` fits a `final` value class. `instanceof` would also accept a subclass, and then symmetry is easy to break.

```quiz
`a` and `b` are two `Badge` objects, both line `"99"` and zone `1`, and `equals` uses those fields. `hashCode` is still `Object.hashCode`. `set` is an empty `HashSet`. What can `set.add(a); set.contains(b)` return?
- [ ] Only `true`, because `a.equals(b)`
- [x] `false`, because the hashes differ and `HashSet` may not call `equals`
- [ ] It throws `ClassCastException`
> Equal values with different hash codes break the hash contract, so `contains` is allowed to miss: it looks in `b`'s bucket and `a` is not there. It does not throw. "Only true" would be right if `hashCode` used the same fields as `equals`.
```

```quiz
Which `equals` results does the contract require? Select all.
- [x] `badge.equals(badge)` is true
- [x] `badge.equals(null)` is false
- [ ] `badge.equals(other)` is true whenever the lines match, even if the zones differ
- [ ] `badge.equals("99")` throws `ClassCastException`
> Reflexive and non-null are required for every `equals`. The value of a badge includes the zone, so the line alone is not enough. An object of another class must give false; throwing would break collections, which pass any `Object`.
```

## Recap

- The **compile-time type** decides which calls are allowed. The **runtime type** decides which version runs.
- **Override** = same name and parameters. **Overload** = same name, different parameters. Use `@Override`.
- **LSP**: a true subtype's methods have weaker-or-equal preconditions, stronger-or-equal postconditions, no new exceptions. Java does not check this.
- Mutable Square/Rectangle and NonEmptySet are not true subtypes.
- `List<String>` is not a `List<Object>`. Use `?` or `? extends T` to read from "a list of some type".
- Subclassing can depend on the parent's hidden self-calls. Prefer composition.
- `==` is same object. `equals` is same value. Override `equals` and `hashCode` together, using the same fields.

## Your turn

`OffPeakFee.fare` returns `40 * (stops + 1)` for every `stops >= 0`. Do not change `GateFee.fare`. `Badge.equals` and `hashCode` implement the contracts above. The smoke test puts two equal badges in a `HashSet`.

```exercise
title: A fare subtype and a badge value
file: src/main/java/practice/adts/GateFee.java
smoke: practice.adts.GateFeeSmokeTest
grade: practice.adts.GateFeeGradeTest
solution: solutions/GateFee.java
```
