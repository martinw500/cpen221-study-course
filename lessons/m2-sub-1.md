# True subtypes: the Liskov substitution principle

```video
ObHQHszbIcE | Liskov's Substitution Principle · Christopher Okhravi · 16 min
```

By the end of this lesson you can tell a Java subclass from a true subtype, and check an overriding method against its parent's spec with the stronger-spec rule from Module 1.

## Step 1: Overriding, overloading and @Override

A quick recall from Module 0. `class B extends A` makes `B` a subclass of `A`. If `B` has a method with the **same name and the same parameter types** as one in `A`, it **overrides** it, and the object's run-time type decides which version runs. A method with the same name but **different parameters** **overloads** instead: it is a separate method, and the compiler picks it from the declared (compile-time) type.

Here is a warm-up question from the lecture. Read `B` carefully.

```quiz
From Lecture 11. What is the output?

~~~java
public class A {
    public int f() {
        return 10;
    }
}

public class B extends A {
    public int f(int x) {
        return x;
    }
}

A a1 = new A();
A a2 = new B();
System.out.println(a1.f());
System.out.println(a2.f());
~~~

- [ ] `10, 20` :: That would need `B` to replace `f()`. But `B`'s method is `f(int x)`: it takes a parameter, so it is a different method. It overloads `f`; it does not override it.
- [x] `10, 10`
- [ ] Compile-time error :: `a2.f()` calls `f()` with no arguments, and `A` has `f()`. The call is fine. (Calling `a2.f(20)` would be the error: `A` has no `f(int)`.)

> `B` inherits `f()` from `A` and adds a second, unrelated method `f(int)`. `a2.f()` calls the no-argument `f()`, and `B` never replaced it, so `A`'s version runs: 10. This is accidental overloading. It compiles without a word.
```

The fix for accidental overloading is the `@Override` annotation (Module 0, lesson "extends, super and Object"). It asks the compiler to check that the method really replaces one from the parent:

```java
@Override
public int f(int x) { return x; }   // error: method does not override or implement a method from a supertype
```

Accidental overloading compiles silently. With `@Override` it is a compile error. Put it on every method you mean to override.

```code
mode: class
title: Make B override f
hint: Put `@Override` above `B`'s method first and press Check. Read the compile error: it tells you the method is not an override.
hint: To override, the name **and** the parameter list must match `A`'s method exactly. `A`'s `f` takes no parameters.
hint: `@Override public int f() { return 20; }`
`B` was meant to replace `A`'s `f()`, so that every `B` returns 20. Instead it overloads. Fix `B` so that `A a2 = new B(); a2.f()` returns 20, and put `@Override` above its method. Do not change `A`.

~~~starter
class A {
    public int f() {
        return 10;
    }
}

class B extends A {
    public int f(int x) {
        return 20;
    }
}
~~~
~~~check
A a1 = new A();
A a2 = new B();
Check.check("a1.f()", 10, () -> a1.f());
Check.check("a2.f(), a B held in an A variable", 20, () -> a2.f());
Check.check("new B().f()", 20, () -> new B().f());
~~~
~~~solution
class A {
    public int f() {
        return 10;
    }
}

class B extends A {
    @Override
    public int f() {
        return 20;
    }
}
~~~
```

## Step 2: The compiler checks names, not promises

When you write `class B extends A` (or `implements A`), Java lets you put a `B` anywhere an `A` is expected. That makes `B` a **Java subtype** of `A`. To allow it, the compiler checks the **signatures**: each overriding method has the same name and parameter types, a compatible return type, and no new checked exceptions.

The compiler never reads the spec. So a subclass can compile and still break the parent's promises. The lecture puts it this way: every subclass is a Java subtype, but not necessarily a **true subtype**. A true subtype keeps **every promise in the parent's spec**, so code written for the parent still works when it is handed the subtype.

Here is a `Counter` ADT like the one in [What an ADT is](#/m2-adt-1), and a subclass that compiles fine. Note the `@Override`: it does not help here, because it checks only the name and the parameters.

```java
class Counter {
    private int count = 0;
    // effects: adds 1 to the count
    void increment() { count++; }
    // effects: returns the count
    int value() { return count; }
}

class FastCounter extends Counter {
    @Override
    void increment() { super.increment(); super.increment(); }   // adds 2
}

Counter c = new FastCounter();   // the compiler is happy
c.increment();
c.value();                       // 2, but Counter's spec promised the count goes up by 1
```

A client counting people through a door would now count everyone twice. To catch this, write a **substitution test**: take the parent's test rows, and run them through a **parent-typed variable** (`Counter c`) that holds the subtype.

```code
mode: class
title: A substitution test for Counter
hint: Inside the loop, read `c.value()` before and after one `c.increment()`.
hint: Counter's spec says each `increment` adds exactly 1. So if `after != before + 1` on any of the three calls, the promise is broken: return `false` right away.
hint: `for (int i = 0; i < 3; i++) { int before = c.value(); c.increment(); if (c.value() != before + 1) return false; } return true;`
Write `static boolean keepsIncrementPromise(Counter c)` in `Tester`. It calls `c.increment()` three times. Each time, it checks the promise in `Counter`'s spec: the count goes up by exactly 1. It returns `true` if all three calls keep the promise, and `false` as soon as one breaks it.

The check hands your method a plain `Counter` and three subclasses you can't see. All of them compile. Your test has to tell them apart.

~~~starter
class Counter {
    private int count = 0;
    // effects: adds 1 to the count
    void increment() { count++; }
    // effects: returns the count
    int value() { return count; }
}

class Tester {
    static boolean keepsIncrementPromise(Counter c) {
        return true;
    }
}
~~~
~~~check
import java.util.*;
class FastCounter extends Counter {
    @Override void increment() { super.increment(); super.increment(); }
}
class StuckCounter extends Counter {
    @Override void increment() { if (value() < 2) super.increment(); }
}
class LoggedCounter extends Counter {
    final List<String> log = new ArrayList<>();
    @Override void increment() { super.increment(); log.add("tick"); }
}
Check.check("keepsIncrementPromise(new Counter())", true, () -> Tester.keepsIncrementPromise(new Counter()));
Check.check("keepsIncrementPromise(a subclass that also keeps a log)", true, () -> Tester.keepsIncrementPromise(new LoggedCounter()));
Check.check("keepsIncrementPromise(a subclass that adds 2)", false, () -> Tester.keepsIncrementPromise(new FastCounter()));
Check.check("keepsIncrementPromise(a subclass that stops at 2)", false, () -> Tester.keepsIncrementPromise(new StuckCounter()));
~~~
~~~solution
class Counter {
    private int count = 0;
    // effects: adds 1 to the count
    void increment() { count++; }
    // effects: returns the count
    int value() { return count; }
}

class Tester {
    static boolean keepsIncrementPromise(Counter c) {
        for (int i = 0; i < 3; i++) {
            int before = c.value();
            c.increment();
            if (c.value() != before + 1) return false;
        }
        return true;
    }
}
~~~
```

The subclass that stops at 2 passes the first two calls and fails only the third. A test with one row would have missed it.

## Step 3: LSP: the subtype's spec is stronger or equal

The rule for true subtypes is the **Liskov substitution principle** (LSP), named after Barbara Liskov: if `B` is a subtype of `A`, a `B` can always be used where an `A` is expected, and anything `A`'s spec promises is still true.

You already have the tool to check it: the stronger-spec rule from [Stronger and weaker specs](#/m1-strength-2). A subtype is a new implementation swapped in under old clients, so **each overriding method's spec must be stronger than or equal to the parent's**. It asks no more and promises no less:

- **Precondition: weaker or equal.** The override accepts every input the parent accepts. It asks nothing extra of the client.
- **Postcondition: stronger or equal, on the parent's inputs.** It promises everything the parent promised, maybe more.
- **No new exceptions** on inputs the parent accepts, and **nothing new in the modifies clause**.
- **No removed methods.** (Java already gives a subclass every parent method.)

Two tempting ideas are wrong. "A subtype is more specialised, so it may demand more": no, a stricter `requires` shuts out calls the parent allowed. "A subtype may do less": no, a client of the parent relies on the full promise.

```java
class Discount {
    // requires: cents >= 0
    // effects:  returns a price p with 0 <= p <= cents
    int price(int cents) { return cents; }
}
```

```quiz
Which specs for an overriding `price` make a true subtype of `Discount`? Select all.

- [x] `requires: cents >= 0` / `effects: returns cents / 2`
- [ ] `requires: cents >= 500` / `effects: returns cents - 500` :: It asks more. A `Discount` client may call `price(300)`, which the parent allowed and this spec forbids. A stronger precondition makes the spec weaker.
- [ ] `requires: cents >= 0` / `effects: returns cents - 500` :: Same inputs, but for `price(300)` it returns `-200`. The parent promised `0 <= p`. Breaking a promise on a parent input makes the postcondition weaker.
- [x] `requires: nothing` / `effects: returns 0 if cents < 0; otherwise returns cents * 9 / 10`
- [ ] `requires: cents >= 0` / `effects: returns a price p with 0 <= p <= cents + 100` :: It allows results the parent never allowed, such as `price(50)` returning `120`. A wider bottom is a weaker postcondition.

> Use the funnel from Module 1: wider (or same) top, narrower (or same) bottom. `cents / 2` and `cents * 9 / 10` always land between `0` and `cents`, so they promise more than the parent. The second one also accepts negative inputs, which only widens the top. Demanding `cents >= 500` narrows the top; returning `cents - 500` or up to `cents + 100` widens the bottom.
```

```code
mode: class
title: A coupon that keeps the promise
hint: Press Check. Rows 3 and 4 call `price(150)` and `price(0)`. `Discount` accepts both, so the coupon may not throw for them.
hint: Removing the throw is not enough: `150 - 200` is `-50`, and `Discount` promised `0 <= p`. Read the "every cents from 0 to 300" row.
hint: `return Math.max(0, cents - 200);`, or an `if` that returns `0` when `cents < 200`.
`Coupon` takes 200 cents off. Its spec is:

~~~java
// requires: cents >= 0
// effects:  returns cents - 200, or 0 if that would be below 0
~~~

The starter refuses cheap prices with an exception. It compiles, so Java accepts `Coupon` as a `Discount`. Fix `price` so `Coupon` is a true subtype. The check runs `Discount`'s rows through a `Discount` variable that holds a `Coupon`.

~~~starter
class Discount {
    // requires: cents >= 0
    // effects:  returns a price p with 0 <= p <= cents
    int price(int cents) {
        return cents;
    }
}

class Coupon extends Discount {
    @Override
    int price(int cents) {
        if (cents < 200) throw new IllegalArgumentException("too cheap for this coupon");
        return cents - 200;
    }
}
~~~
~~~check
Discount d = new Coupon();
Check.check("row 1: d.price(1000)", 800, () -> d.price(1000));
Check.check("row 2: d.price(200)", 0, () -> d.price(200));
Check.check("row 3: d.price(150)", 0, () -> d.price(150));
Check.check("row 4: d.price(0)", 0, () -> d.price(0));
Check.check("Discount's promise for every cents from 0 to 300: 0 <= p <= cents", "kept", () -> {
    for (int c = 0; c <= 300; c++) {
        int p;
        try { p = d.price(c); } catch (RuntimeException e) { return "broken at cents = " + c + ": " + e; }
        if (p < 0 || p > c) return "broken at cents = " + c + ": got " + p;
    }
    return "kept";
});
~~~
~~~solution
class Discount {
    // requires: cents >= 0
    // effects:  returns a price p with 0 <= p <= cents
    int price(int cents) {
        return cents;
    }
}

class Coupon extends Discount {
    @Override
    int price(int cents) {
        return Math.max(0, cents - 200);
    }
}
~~~
```

## Step 4: A parent that leaves room

A parent's spec can leave room on purpose. Then many different subtypes fit inside it. Here is a fare for a bus ride:

```java
class Fare {
    // requires: stops >= 0
    // effects:  returns a fare in cents, from 0 up to 100 * (stops + 1)
    int fare(int stops) { return 100 * (stops + 1); }
}
```

For 3 stops, `Fare` promises some number from 0 to 400. A client can rely on that range, but not on one exact number. Check each override against the range for **every** `stops` the parent accepts:

```text
override                                          stops = 0   1     2     3     true subtype?
return 40 * (stops + 1);                          40          80    120   160   yes: always inside the range
return 0;                                         0           0     0     0     yes: 0 is always allowed
return 100 * (stops + 1) + 25;                    125         225   325   425   no: always over the top
return 250;                                       250         250   250   250   no: over the top at 0 and 1 stops
if (stops == 0) throw ...; else 100 * stops       throws      100   200   300   no: a new failure at 0 stops
```

The key move: a single row that breaks the promise is enough. `return 250;` is fine for 2 stops or more, and still not a true subtype, because a client may ask for 0 stops.

```quiz
Which overrides of `fare` make a true subtype of `Fare`? Select all.

- [x] `return 50 * stops;`
- [x] `return 100 * stops + 100;`
- [ ] `return 300;` :: For 0 stops the most `Fare` allows is 100, and for 1 stop it is 200. One broken row is enough.
- [x] `if (stops > 10) return 0; return 100 * (stops + 1);`
- [ ] `if (stops == 0) return -1; return 40 * stops;` :: `-1` is below 0, so the row `stops = 0` breaks the promise.

> Test each override against `0 <= fare <= 100 * (stops + 1)` for every `stops >= 0`. `50 * stops` stays under the top, and `100 * stops + 100` is exactly the top, which is allowed. Free rides after 10 stops are inside the range too. `300` breaks the top for short trips, and `-1` breaks the bottom.
```

## Step 5: Put it together: a tighter pager

A pager splits a list of items into pages. The parent leaves a lot of room:

```java
class Pager {
    // requires: items >= 0, perPage >= 1
    // effects:  returns a number of pages p that holds every item: p * perPage >= items
    int pages(int items, int perPage) { return items; }   // one page per item: wasteful, but enough
}
```

You will write `TightPager`, with this spec for `pages`:

```java
// requires: items >= 0          (perPage may be anything; below 1 it counts as 1)
// effects:  returns the fewest pages that hold every item
```

```quiz
Compare `TightPager`'s spec for `pages` with `Pager`'s. Which is true?

- [x] `TightPager`'s spec is stronger, so it can be a true subtype.
- [ ] `TightPager`'s spec is weaker, because it drops the condition on `perPage`. :: Dropping a `requires` condition accepts more inputs. A wider top makes a spec stronger, not weaker.
- [ ] The two specs are not comparable, because "the fewest pages" is a different promise from `p * perPage >= items`. :: The fewest pages that hold every item still hold every item, so the parent's promise is kept. "Fewest" only adds a promise: a narrower bottom.
- [ ] They are equal, because both return a number of pages. :: For 25 items at 10 per page, `Pager` allows 3, 4, 5 or more pages. `TightPager` allows only 3. That is a narrower bottom.

> Precondition: `TightPager` asks for less (any `perPage`), so the top is wider. Postcondition, on `Pager`'s inputs: the fewest pages that hold every item is one of the answers `Pager` allows, so the bottom is narrower. Asks no more, promises no less: stronger, so it can be a true subtype.
```

```code
mode: class
title: TightPager
hint: Start with `if (perPage < 1) perPage = 1;` so you never divide by 0.
hint: `items / perPage` rounds down: `25 / 10` is `2`, and 2 pages of 10 hold only 20 items. Read the row that checks `Pager`'s promise.
hint: Add one page when there is a remainder: `int p = items / perPage; if (items % perPage != 0) p++; return p;`
Write `class TightPager extends Pager` that overrides `pages` with `TightPager`'s spec above. Put `@Override` on it.

The check runs `Pager`'s rows through a `Pager` variable that holds your `TightPager`, and reports any row that fails. Then it tries the new inputs that only `TightPager` accepts.

~~~starter
class Pager {
    // requires: items >= 0, perPage >= 1
    // effects:  returns a number of pages p that holds every item: p * perPage >= items
    int pages(int items, int perPage) {
        return items;
    }
}

class TightPager extends Pager {
    @Override
    int pages(int items, int perPage) {
        return items / perPage;
    }
}
~~~
~~~check
Pager p = new TightPager();
Check.check("Pager row: p.pages(0, 10)", 0, () -> p.pages(0, 10));
Check.check("Pager row: p.pages(25, 10)", 3, () -> p.pages(25, 10));
Check.check("Pager row: p.pages(30, 10)", 3, () -> p.pages(30, 10));
Check.check("Pager row: p.pages(7, 1)", 7, () -> p.pages(7, 1));
Check.check("Pager's promise p * perPage >= items, for items 0 to 40 and perPage 1 to 12", "kept", () -> {
    for (int items = 0; items <= 40; items++) {
        for (int per = 1; per <= 12; per++) {
            int got = p.pages(items, per);
            if (got * per < items) return "broken at pages(" + items + ", " + per + "): got " + got;
        }
    }
    return "kept";
});
Check.check("new input: new TightPager().pages(5, 0)", 5, () -> new TightPager().pages(5, 0));
Check.check("new input: new TightPager().pages(4, -2)", 4, () -> new TightPager().pages(4, -2));
~~~
~~~solution
class Pager {
    // requires: items >= 0, perPage >= 1
    // effects:  returns a number of pages p that holds every item: p * perPage >= items
    int pages(int items, int perPage) {
        return items;
    }
}

class TightPager extends Pager {
    @Override
    int pages(int items, int perPage) {
        if (perPage < 1) perPage = 1;
        int p = items / perPage;
        if (items % perPage != 0) p++;
        return p;
    }
}
~~~
```

## Recap

- Overriding needs the same name and parameter types; anything else overloads. Put `@Override` on every override so the compiler catches the mistake.
- `extends` makes a **Java subtype**: the compiler checks signatures, never specs. A **true subtype** keeps every promise of the parent's spec.
- **LSP**: each overriding method's spec must be stronger than or equal to the parent's. It asks no more (weaker or equal precondition) and promises no less (stronger or equal postcondition on the parent's inputs), with no new exceptions.
- To check a subtype, run the parent's test rows through a parent-typed variable holding it. One broken row is enough to show it is not a true subtype.
