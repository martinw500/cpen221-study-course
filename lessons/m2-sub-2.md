# When "is a" is not a subtype

```video
J9WZ4xs4Tkc | The Square-Rectangle Problem · Christopher Okhravi · 10 min
```

By the end of this lesson you can use the Liskov substitution principle to show that a class that "is a" kind of its parent in real life can still break substitution, and say what to change so it doesn't.

## Step 1: Every square is a rectangle, in maths

Last lesson's rule: a true subtype keeps every promise of the parent's spec, so each override asks no more and promises no less. Now apply it to the most famous "is a" in programming.

In maths, every square is a rectangle. So `Square extends Rectangle` sounds right. But look at what a **mutable** `Rectangle` promises (this is the lecture's spec):

```java
class Rectangle {
    // requires: w > 0, h > 0
    // effects:  fits the shape to the given size: width becomes w, height becomes h
    void setSize(int w, int h) { ... }
}
```

A client may call `setSize(2, 5)` and then rely on a width of 2 and a height of 5. A square can't do that and stay a square. Whatever `Square` does with `setSize(2, 5)`, it breaks a promise somewhere.

```quiz
From Lecture 11. Every Square is a Rectangle (mathematically). Which is the best option for `Square.setSize()`?

~~~java
// Option 1
// requires: w = h and w > 0
// effects:  fits shape to given size
void setSize(int w, int h);

// Option 2
// requires: edgeLength > 0
// effects:  sets all edges to given size
void setSize(int edgeLength);

// Option 3
// requires: w > 0
// effects:  sets this.width and this.height to w
void setSize(int w, int h);

// Option 4
// requires: w > 0, h > 0
// effects:  fits shape to given size, throws BadSizeException if w != h
void setSize(int w, int h) throws BadSizeException;
~~~

- [ ] Option 1 :: It asks more: a `Rectangle` client may call `setSize(2, 5)`, which this precondition forbids. A stronger precondition breaks the LSP.
- [ ] Option 2 :: Different parameters, so it is an overload, not an override. `Square` still inherits `setSize(int w, int h)` from `Rectangle`, and `setSize(2, 5)` would make a square that is not square.
- [ ] Option 3 :: The precondition is fine, but it ignores `h`. After `setSize(2, 5)` the height is 2, not 5. It promises less than `Rectangle`.
- [ ] Option 4 :: It throws for `setSize(2, 5)`, a call `Rectangle` allowed with no exception. That is a new failure. (If `BadSizeException` is checked, Java also rejects it: an override may not add a checked exception.)
- [x] None of the above

> Every option breaks one part of the rule: Option 1 strengthens the precondition, Option 3 weakens the postcondition, Option 4 adds a new exception, and Option 2 doesn't override at all. No `setSize` can keep both promises, "width and height change separately" and "the sides stay equal". So a mutable `Square` is not a true subtype of a mutable `Rectangle`.
```

Now see it happen. Here `Square` picks Option 3's behaviour: it uses `w` for both sides.

```code
mode: class
title: Catch the square
hint: Call `r.setSize(w, h)`, then compare `r.getWidth()` with `w` and `r.getHeight()` with `h`.
hint: The promise is kept only if **both** sides match what was asked for. Use `&&`.
hint: `r.setSize(w, h); return r.getWidth() == w && r.getHeight() == h;`
Write `static boolean keepsSetSize(Rectangle r, int w, int h)` in `Tester`. It calls `r.setSize(w, h)` and returns whether `Rectangle`'s promise held: the width is now `w` and the height is now `h`.

The check runs `Rectangle`'s rows through `Rectangle` variables, some holding a `Rectangle` and some a `Square`.

~~~starter
class Rectangle {
    private int width, height;
    Rectangle(int w, int h) { width = w; height = h; }
    // requires: w > 0, h > 0
    // effects:  width becomes w, height becomes h
    void setSize(int w, int h) { width = w; height = h; }
    int getWidth() { return width; }
    int getHeight() { return height; }
}

class Square extends Rectangle {
    Square(int side) { super(side, side); }
    @Override
    void setSize(int w, int h) { super.setSize(w, w); }   // stay square
}

class Tester {
    static boolean keepsSetSize(Rectangle r, int w, int h) {
        return true;
    }
}
~~~
~~~check
Rectangle r1 = new Rectangle(1, 1), r2 = new Rectangle(1, 1), s1 = new Square(1), s2 = new Square(1);
Check.check("Rectangle, row setSize(2, 5)", true, () -> Tester.keepsSetSize(r1, 2, 5));
Check.check("Rectangle, row setSize(4, 4)", true, () -> Tester.keepsSetSize(r2, 4, 4));
Check.check("Square, row setSize(3, 3)", true, () -> Tester.keepsSetSize(s1, 3, 3));
Check.check("Square, row setSize(2, 5)", false, () -> Tester.keepsSetSize(s2, 2, 5));
~~~
~~~solution
class Rectangle {
    private int width, height;
    Rectangle(int w, int h) { width = w; height = h; }
    // requires: w > 0, h > 0
    // effects:  width becomes w, height becomes h
    void setSize(int w, int h) { width = w; height = h; }
    int getWidth() { return width; }
    int getHeight() { return height; }
}

class Square extends Rectangle {
    Square(int side) { super(side, side); }
    @Override
    void setSize(int w, int h) { super.setSize(w, w); }   // stay square
}

class Tester {
    static boolean keepsSetSize(Rectangle r, int w, int h) {
        r.setSize(w, h);
        return r.getWidth() == w && r.getHeight() == h;
    }
}
~~~
```

Notice the square passed the row `setSize(3, 3)`. A test that only used equal sides would never catch it.

## Step 2: Mutability is what breaks it

The trouble is the mutator. `setSize` promises that width and height can change **separately**, and a square promises they never differ. Take away `setSize` and the clash goes away.

Make both classes **immutable** (Unit 1): `final` fields, no mutators. To get a different size, a **producer** returns a new object instead:

```java
class Rectangle {
    private final int width, height;
    // effects: returns a NEW rectangle of width w and height h; this one does not change
    Rectangle withSize(int w, int h) { return new Rectangle(w, h); }
}
```

Now every promise `Rectangle` makes is about one fixed object: "my width is...", "my height is...", "here is a new rectangle of that size". A square keeps all of them. `square.withSize(2, 5)` returns a plain `Rectangle` of 2 by 5, which is exactly what the spec says, and the square itself stays square.

The lecture gives two fixes for Square and Rectangle: make them **immutable**, or make them **unrelated** (or **siblings**: two classes that both implement a common parent such as a `Shape` interface, with neither extending the other). Note the other direction fails too: a mutable `Rectangle` is not a true subtype of `Square`, because a square promises equal sides.

```code
mode: class
title: An immutable square
hint: `withSize` should not touch `this`. Build and return a new object: `return new Rectangle(w, h);`
hint: `Square` needs only a constructor. Pass the side to the parent twice, with `super(side, side)`.
hint: `Square(int side) { super(side, side); }`. Do not add any fields or setters to either class.
Finish the immutable versions. `withSize` returns a new `Rectangle` and leaves `this` alone. `Square(side)` makes a square with that side.

The check runs `Rectangle`'s rows through a `Rectangle` variable holding a `Square`.

~~~starter
class Rectangle {
    private final int width, height;
    // requires: w > 0, h > 0
    Rectangle(int w, int h) { width = w; height = h; }
    int getWidth() { return width; }
    int getHeight() { return height; }
    int area() { return width * height; }
    // requires: w > 0, h > 0
    // effects:  returns a new rectangle of width w and height h; this one does not change
    Rectangle withSize(int w, int h) {
        return this;
    }
}

class Square extends Rectangle {
    Square(int side) {
        super(1, 1);
    }
}
~~~
~~~check
Rectangle r = new Square(3);
Rectangle[] made = new Rectangle[1];
Check.check("r = new Square(3): r.getWidth(), r.getHeight(), r.area()", java.util.List.of(3, 3, 9), () -> java.util.List.of(r.getWidth(), r.getHeight(), r.area()));
Check.check("row: r.withSize(2, 5) has width 2 and height 5", java.util.List.of(2, 5), () -> { made[0] = r.withSize(2, 5); return java.util.List.of(made[0].getWidth(), made[0].getHeight()); });
Check.check("after withSize, r is still 3 by 3", java.util.List.of(3, 3), () -> java.util.List.of(r.getWidth(), r.getHeight()));
Check.check("new Rectangle(4, 6).withSize(1, 2).area()", 2, () -> new Rectangle(4, 6).withSize(1, 2).area());
Check.check("every field in Rectangle and Square is final", true, () -> {
    for (Class<?> k : new Class<?>[]{Rectangle.class, Square.class})
        for (java.lang.reflect.Field f : k.getDeclaredFields())
            if (!java.lang.reflect.Modifier.isFinal(f.getModifiers())) return false;
    return true;
});
~~~
~~~solution
class Rectangle {
    private final int width, height;
    // requires: w > 0, h > 0
    Rectangle(int w, int h) { width = w; height = h; }
    int getWidth() { return width; }
    int getHeight() { return height; }
    int area() { return width * height; }
    // requires: w > 0, h > 0
    // effects:  returns a new rectangle of width w and height h; this one does not change
    Rectangle withSize(int w, int h) {
        return new Rectangle(w, h);
    }
}

class Square extends Rectangle {
    Square(int side) {
        super(side, side);
    }
}
~~~
```

```quiz
Which designs make a true subtype relationship (or avoid a false one)? Select all.

- [ ] A mutable `Square extends` a mutable `Rectangle` that has `setSize(w, h)`. :: `setSize(2, 5)` must either leave the square not square or break `Rectangle`'s promise. You saw the row fail in Step 1.
- [x] An immutable `Square extends` an immutable `Rectangle` whose only way to change size is `withSize`, which returns a new object.
- [ ] A mutable `Rectangle extends` a mutable `Square`. :: A `Square` client relies on equal sides. A `Rectangle` can have width 2 and height 5, so it breaks that promise the other way round.
- [x] `Square` and `Rectangle` both implement a `Shape` interface with `area()`, and neither extends the other.

> "Is a" in real life is about the values: every square shape is a rectangle shape. Subtyping is about the **operations** and their promises. With a mutator that changes width and height separately, the promises clash. Remove the mutator (immutable), or stop claiming one is the other (siblings under `Shape`), and nothing is promised that can't be kept.
```

## Step 3: Which overrides keep the promise?

The lecture's Substitution Exercise looks at the types in a method's signature. Worked example, from Lecture 11:

```java
class Product {
    // given one product, recommends another
    Product recommend(Product ref);
}
```

Which of these are possible forms of the method in `SaleProduct`, a true subtype of `Product`?

```text
Product recommend(SaleProduct ref);                       // 1: bad
SaleProduct recommend(Product ref);                       // 2: OK
Product recommend(Object ref);                            // 3: OK, but Java overloads
Product recommend(Product ref) throws NoSaleException;    // 4: bad
```

Why, one at a time:

1. **Bad.** A `Product` client may pass any product. Accepting only `SaleProduct`s asks more. (Java treats it as an overload anyway.)
2. **OK.** The client expects a `Product` back, and a `SaleProduct` is one. Returning a subtype is called a **covariant return**, and Java allows it.
3. **OK in principle**: accepting any `Object` asks less. But Java only overrides when the parameter types match exactly, so this is an overload, a separate method.
4. **Bad.** A new exception is a new way to fail that the client was never told about. (If it is checked, Java rejects it.)

The bottom line: parameters may only get wider (and Java doesn't let them change at all); return types may get narrower.

```quiz
`Dog extends Animal`, and `Animal` has `Animal pick(Animal other)`. Which methods in `Dog` override `pick` and keep `Dog` a true subtype? Select all.

- [x] `Dog pick(Animal other)`
- [ ] `Animal pick(Dog other)` :: A client of `Animal` may pass a `Cat`. Narrowing the parameter asks more, and Java treats it as an overload, so `Animal`'s `pick` still runs through an `Animal` variable.
- [ ] `Object pick(Animal other)` :: A client expects an `Animal` back; an `Object` might not be one. Java rejects this: the return type is not compatible.
- [x] `Animal pick(Animal other)` with `@Override`, which picks the same animals the parent's spec allows, only faster

> Return types may narrow (a `Dog` is still an `Animal`), and an override may work differently inside as long as it keeps the parent's promises. Parameters may not narrow: that would ask more of the client. Java also turns any parameter change into an overload.
```

```code
mode: class
title: A covariant recommend
hint: Through a `Product` variable, only a method with the exact parameter type `Product` can override. Change the parameter to `Product ref`.
hint: The return type may be narrower than the parent's: make it `SaleProduct`, and put `@Override` above it.
hint: `@Override SaleProduct recommend(Product ref) { return new SaleProduct("Sale: " + ref.title, ref.price / 2); }`
`SaleProduct`'s `recommend` should suggest the same item on sale, at half its price: for a product titled `Lamp` priced `4000`, it returns a `SaleProduct` titled `Sale: Lamp` priced `2000`.

The starter overloads by mistake, so through a `Product` variable the parent's `recommend` runs. Make it a real override, with return type `SaleProduct` so a `SaleProduct` client gets a `SaleProduct` back without a cast.

~~~starter
class Product {
    final String title;
    final int price;
    Product(String title, int price) { this.title = title; this.price = price; }
    // effects: returns a product to suggest to someone who liked ref
    Product recommend(Product ref) {
        return new Product("Gift card", 2500);
    }
}

class SaleProduct extends Product {
    SaleProduct(String title, int price) { super(title, price); }

    Product recommend(SaleProduct ref) {
        return new SaleProduct("Sale: " + ref.title, ref.price / 2);
    }
}
~~~
~~~check
Product p = new SaleProduct("Mug", 1000);
Check.check("p.recommend(new Product(\"Lamp\", 4000)), p a SaleProduct in a Product variable: title", "Sale: Lamp", () -> p.recommend(new Product("Lamp", 4000)).title);
Check.check("same call: price", 2000, () -> p.recommend(new Product("Lamp", 4000)).price);
Check.check("same call: class of the result", "SaleProduct", () -> p.recommend(new Product("Lamp", 4000)).getClass().getSimpleName());
Check.check("return type of SaleProduct.recommend(Product)", "SaleProduct", () -> {
    try { return SaleProduct.class.getDeclaredMethod("recommend", Product.class).getReturnType().getSimpleName(); }
    catch (NoSuchMethodException e) { return "no recommend(Product) in SaleProduct"; }
});
Check.check("new Product(\"Pen\", 300).recommend(...) is unchanged", "Gift card", () -> new Product("Pen", 300).recommend(new Product("Ink", 100)).title);
~~~
~~~solution
class Product {
    final String title;
    final int price;
    Product(String title, int price) { this.title = title; this.price = price; }
    // effects: returns a product to suggest to someone who liked ref
    Product recommend(Product ref) {
        return new Product("Gift card", 2500);
    }
}

class SaleProduct extends Product {
    SaleProduct(String title, int price) { super(title, price); }

    @Override
    SaleProduct recommend(Product ref) {
        return new SaleProduct("Sale: " + ref.title, ref.price / 2);
    }
}
~~~
```

## Step 4: An exception the parent never promised

Rule 4 of the exercise deserves a closer look. If an override adds a **checked** exception, Java refuses to compile it (Module 1, "Checked and unchecked exceptions"). But an **unchecked** exception, such as `NoSuchElementException`, needs no `throws` clause, so the compiler lets it through. It still breaks the LSP: on an input the parent handles normally, the subtype now fails.

The other direction is allowed. If the parent's spec says `@throws IllegalArgumentException`, the override may throw a **subclass** of `IllegalArgumentException` in the same cases: a client that catches the parent's exception catches it too.

```java
class Inbox {
    // effects: the inbox afterwards is the inbox before, without id.
    //          If id is not in the inbox, nothing changes.
    void remove(String id) { ... }
}

class StrictInbox extends Inbox {
    @Override
    void remove(String id) {
        if (!has(id)) throw new NoSuchElementException(id);   // compiles, but Inbox promised "nothing changes"
        super.remove(id);
    }
}
```

A client of `Inbox` may tidy up with `box.remove("spam1")` without first checking that it is there. With a `StrictInbox`, that client crashes.

```quiz
A parent method's spec is: `effects: returns the square root of x, rounded down` / `throws: IllegalArgumentException if x < 0`. Which overrides keep the subtype a true subtype? Select all. (`NegativeInputException` is a class that `extends IllegalArgumentException`.)

- [x] Throws `NegativeInputException` if `x < 0`; otherwise the same result.
- [ ] Throws `IllegalStateException` if `x < 0`; otherwise the same result. :: `IllegalStateException` is not an `IllegalArgumentException`. A client that wrote `catch (IllegalArgumentException e)` would miss it and crash.
- [ ] Throws `IllegalArgumentException` if `x <= 0`. :: `x = 0` is an input the parent handles normally (the square root of 0 is 0). Failing there is a new exception on a parent input.
- [ ] Returns `0` if `x < 0` instead of throwing. :: The exception is part of the parent's promise. A client may rely on it to spot bad input; this override quietly hands back a wrong answer instead.

> An exception in a spec is a promise, just like a return value. A subtype may replace it with a more specific kind of the same exception, because every client handler still catches it. It may not swap in an unrelated exception, throw on inputs the parent accepts, or stop throwing when the parent promised it would.
```

```code
mode: class
title: Fix StrictInbox
hint: Press Check and find the row that crashes. `Inbox` promised that removing a missing id changes nothing, so `remove` may not throw.
hint: Replace the `throw` with recording the id: `missing.add(id);`. Then return, or let `super.remove(id)` do nothing, since the id is not there.
hint: `if (!has(id)) { missing.add(id); return; } super.remove(id);`
`StrictInbox` is meant to remember every id that someone tried to remove but that was not there. Its spec:

~~~java
// remove: same as Inbox. Also, if id was not in the inbox, adds id to the end of missing().
// missing: returns the ids that remove was asked for but were not in the inbox, in order
~~~

The starter throws instead. Fix `remove` so `StrictInbox` is a true subtype of `Inbox` and keeps its own spec. The check runs `Inbox`'s rows through an `Inbox` variable holding a `StrictInbox`.

~~~starter
import java.util.*;

class Inbox {
    private final List<String> ids = new ArrayList<>();
    // effects: adds id at the end, unless it is already there
    void add(String id) { if (!ids.contains(id)) ids.add(id); }
    // effects: the inbox afterwards is the inbox before, without id.
    //          If id is not in the inbox, nothing changes.
    void remove(String id) { ids.remove(id); }
    // effects: returns true if id is in the inbox
    boolean has(String id) { return ids.contains(id); }
    // effects: returns how many messages are in the inbox
    int size() { return ids.size(); }
}

class StrictInbox extends Inbox {
    private final List<String> missing = new ArrayList<>();

    @Override
    void remove(String id) {
        if (!has(id)) throw new NoSuchElementException("no message " + id);
        super.remove(id);
    }

    List<String> missing() { return new ArrayList<>(missing); }
}
~~~
~~~check
import java.util.*;
StrictInbox strict = new StrictInbox();
Inbox box = strict;
box.add("a");
box.add("b");
Check.check("Inbox row: box.remove(\"x\") when x is not there, then box.size()", 2, () -> { box.remove("x"); return box.size(); });
Check.check("Inbox row: box.remove(\"a\"), then box.size()", 1, () -> { box.remove("a"); return box.size(); });
Check.check("Inbox row: box.has(\"a\") after removing it", false, () -> box.has("a"));
Check.check("Inbox row: box.has(\"b\") is still true", true, () -> box.has("b"));
Check.check("StrictInbox's own spec: strict.missing() after removing x, then a, then z", List.of("x", "z"), () -> { box.remove("z"); return strict.missing(); });
~~~
~~~solution
import java.util.*;

class Inbox {
    private final List<String> ids = new ArrayList<>();
    // effects: adds id at the end, unless it is already there
    void add(String id) { if (!ids.contains(id)) ids.add(id); }
    // effects: the inbox afterwards is the inbox before, without id.
    //          If id is not in the inbox, nothing changes.
    void remove(String id) { ids.remove(id); }
    // effects: returns true if id is in the inbox
    boolean has(String id) { return ids.contains(id); }
    // effects: returns how many messages are in the inbox
    int size() { return ids.size(); }
}

class StrictInbox extends Inbox {
    private final List<String> missing = new ArrayList<>();

    @Override
    void remove(String id) {
        if (!has(id)) {
            missing.add(id);
            return;
        }
        super.remove(id);
    }

    List<String> missing() { return new ArrayList<>(missing); }
}
~~~
```

## Step 5: Put it together: whose fault is it?

When a client breaks on a subtype, ask: did the client rely only on the parent's spec? If so, the bug is in the subtype, not the client. Here you write a correct client against `Inbox`'s spec, and the check runs it on `Inbox` and four subclasses you can't see. All of them compile.

```code
mode: class
title: Tidy the inbox
hint: Loop over `spam` and call `box.remove(id)` for each one. `Inbox`'s spec says removing an id that is not there does nothing, so you can just call it.
hint: After the loop, return `box.size()`.
hint: `for (String id : spam) { box.remove(id); } return box.size();`
Write `static int tidy(Inbox box, List<String> spam)` in `Client`. It removes every id in `spam` from `box` (some of them may not be in the box) and returns how many messages are left. Use only `Inbox`'s methods and rely only on its spec.

The check first tests `tidy` on a plain `Inbox`. Then it runs the same two scenarios on each subclass and reports which subclasses break your correct client.

~~~starter
import java.util.*;

class Inbox {
    private final List<String> ids = new ArrayList<>();
    // effects: adds id at the end, unless it is already there
    void add(String id) { if (!ids.contains(id)) ids.add(id); }
    // effects: the inbox afterwards is the inbox before, without id.
    //          If id is not in the inbox, nothing changes.
    void remove(String id) { ids.remove(id); }
    // effects: returns true if id is in the inbox
    boolean has(String id) { return ids.contains(id); }
    // effects: returns how many messages are in the inbox
    int size() { return ids.size(); }
}

class Client {
    static int tidy(Inbox box, List<String> spam) {
        return 0;
    }
}
~~~
~~~check
import java.util.*;
class CountingInbox extends Inbox {
    int removals = 0;
    @Override void remove(String id) { removals++; super.remove(id); }
}
class KeepOneInbox extends Inbox {
    @Override void remove(String id) { if (size() > 1) super.remove(id); }
}
class CappedInbox extends Inbox {
    @Override void add(String id) { if (size() < 3) super.add(id); }
}
class GreedyInbox extends Inbox {
    @Override void remove(String id) {
        super.remove(id);
        for (String other : new String[]{"a", "ab", "c", "d"}) if (other.startsWith(id)) super.remove(other);
    }
}
java.util.function.Function<Inbox, String> run = box -> {
    for (String id : List.of("a", "ab", "c", "d")) box.add(id);
    int left;
    try { left = Client.tidy(box, List.of("a", "x", "c")); } catch (RuntimeException e) { return "breaks: " + e; }
    return left == 2 ? "ok" : "breaks: 2 left by Inbox's spec, got " + left;
};
java.util.function.Function<Inbox, String> runOne = box -> {
    box.add("a");
    int left = Client.tidy(box, List.of("a"));
    return left == 0 ? "ok" : "breaks: 0 left by Inbox's spec, got " + left;
};
Check.check("plain Inbox: box [a, ab, c, d], tidy(box, [a, x, c])", 2, () -> { Inbox b = new Inbox(); for (String id : List.of("a", "ab", "c", "d")) b.add(id); return Client.tidy(b, List.of("a", "x", "c")); });
Check.check("plain Inbox: box [a], tidy(box, [a])", 0, () -> { Inbox b = new Inbox(); b.add("a"); return Client.tidy(b, List.of("a")); });
Check.check("plain Inbox: box [p, q], tidy(box, [])", 2, () -> { Inbox b = new Inbox(); b.add("p"); b.add("q"); return Client.tidy(b, List.of()); });
Check.check("report: your client on each Inbox subclass, both scenarios", List.of(
        "CountingInbox: ok", "KeepOneInbox: breaks", "CappedInbox: breaks", "GreedyInbox: breaks"), () -> {
    List<String> out = new ArrayList<>();
    List<java.util.function.Supplier<Inbox>> makers = List.of(CountingInbox::new, KeepOneInbox::new, CappedInbox::new, GreedyInbox::new);
    for (java.util.function.Supplier<Inbox> make : makers) {
        String first = run.apply(make.get()), second = runOne.apply(make.get());
        String name = make.get().getClass().getSimpleName();
        out.add(name + (first.equals("ok") && second.equals("ok") ? ": ok" : ": breaks"));
    }
    return out;
});
~~~
~~~solution
import java.util.*;

class Inbox {
    private final List<String> ids = new ArrayList<>();
    // effects: adds id at the end, unless it is already there
    void add(String id) { if (!ids.contains(id)) ids.add(id); }
    // effects: the inbox afterwards is the inbox before, without id.
    //          If id is not in the inbox, nothing changes.
    void remove(String id) { ids.remove(id); }
    // effects: returns true if id is in the inbox
    boolean has(String id) { return ids.contains(id); }
    // effects: returns how many messages are in the inbox
    int size() { return ids.size(); }
}

class Client {
    static int tidy(Inbox box, List<String> spam) {
        for (String id : spam) {
            box.remove(id);
        }
        return box.size();
    }
}
~~~
```

Here is what the four subclasses do. `CountingInbox` counts removals and then calls `super.remove`. `KeepOneInbox` refuses to remove the last message. `CappedInbox` ignores every `add` after the third. `GreedyInbox` also removes every message whose id starts with the one asked for, so `remove("a")` removes `"ab"` too.

```quiz
Which statements about the four subclasses are true? Select all.

- [x] `CountingInbox` is a true subtype, even though it does extra work in `remove`.
- [ ] `KeepOneInbox` is a true subtype, because it never throws. :: Not throwing is not enough. `Inbox` promised that `remove("a")` leaves the inbox without `a`. On a one-message inbox, `KeepOneInbox` keeps `a`: a weaker postcondition.
- [x] `CappedInbox` breaks your client even though `tidy` never calls `add`: the setup code calls `add` through an `Inbox` variable, and `add` is where it breaks its promise.
- [x] `GreedyInbox` breaks `remove`'s postcondition: the inbox afterwards must be the inbox before without `id`, and nothing else may go.
- [ ] Your `tidy` should have checked each subclass with `instanceof` first. :: Then every new subclass would need a new case. A client written against the parent's spec is correct; the subclass that breaks it is the bug.

> Extra work is fine; breaking a promise is not, whatever method it is in. `KeepOneInbox` and `GreedyInbox` weaken `remove`'s postcondition, and `CappedInbox` weakens `add`'s. None of them throws, and all of them compile. Only the spec tells you they are not true subtypes.
```

## Recap

- "Is a" in real life is not enough. A subtype must keep the parent's **operations'** promises, and a mutator can make that impossible.
- A mutable `Square extends Rectangle` breaks `setSize(w, h)` whatever it does. Make both immutable, or make them siblings under a common interface.
- Overrides may return a **subtype** (covariant return). Parameters may not narrow, and Java turns any parameter change into an overload.
- An unchecked exception the parent never promised compiles, and still breaks substitution. Throwing a subclass of the parent's promised exception is fine.
- If a client relies only on the parent's spec and breaks on a subtype, the subtype is at fault.
