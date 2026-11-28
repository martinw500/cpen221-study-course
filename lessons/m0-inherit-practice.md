# Course practice: inheritance and interfaces

Practice for the Inheritance and interfaces unit. The course's PrairieLearn sets, quizzes and labs have no questions on these Java mechanics (Lab 7 is about subtypes, which are Module 2), so this page uses questions from Tutorials 4 and 6, rebuilt where needed, plus new ones. Each official question keeps its original wording and is labelled with its source.

The examples use these classes unless a question says otherwise:

```java
class Animal {
    protected final String name;
    Animal(String name) { this.name = name; }
    String describe() { return name + " makes a sound"; }
}
class Dog extends Animal {
    Dog(String name) { super(name); }
    @Override String describe() { return name + " barks"; }
    String fetch() { return name + " fetches"; }
}
class Puppy extends Dog {
    Puppy(String name) { super(name); }
}
class Cat extends Animal {
    Cat(String name) { super(name); }
}
```

## From Tutorial 4: Will this code compile and run?

Tutorial 4 asks this question about printing a `DNA` object. Here it is on four new snippets, with the tutorial's three options. Remember when each check happens. The compiler looks only at compile-time types: it decides which methods you may call and which casts are allowed. When the program runs, Java checks each cast against the real object and picks which override runs.

```quiz
From Tutorial 4 (new snippet). Will this code compile and run?

~~~java
Object o = "hello";
String s = (String) o;
System.out.println(s.length());
~~~

- [ ] A. It will not compile :: Casting `Object` down to `String` is allowed, since an `Object` might be a `String`. After the cast, `s` has `length()`.
- [ ] B. It will compile but it will lead to a RuntimeException :: The object really is a `String`, so the cast succeeds when it runs.
- [x] C. It will both compile and run with no exceptions thrown at runtime

> The downcast compiles because it could succeed, and it does succeed, because the object is the `String` `"hello"`. It prints `5`.
```

```quiz
From Tutorial 4 (new snippet). Will this code compile and run?

~~~java
Object o = "hello";
Integer n = (Integer) o;
System.out.println(n + 1);
~~~

- [ ] A. It will not compile :: The compiler only knows `o` is an `Object`, and an `Object` might be an `Integer`, so the cast is allowed.
- [x] B. It will compile but it will lead to a RuntimeException
- [ ] C. It will both compile and run with no exceptions thrown at runtime :: When the cast runs, Java checks the real object. It is a `String`, not an `Integer`.

> The cast compiles, because an `Object` could be an `Integer`. When it runs, the object turns out to be a `String`, so the second line throws a `ClassCastException`, which is a kind of RuntimeException.
```

```quiz
From Tutorial 4 (new snippet). Will this code compile and run?

~~~java
Object o = "hello";
System.out.println(o.length());
~~~

- [x] A. It will not compile
- [ ] B. It will compile but it will lead to a RuntimeException :: The program never gets to run. The compiler checks `o.length()` against `o`'s compile-time type first.
- [ ] C. It will both compile and run with no exceptions thrown at runtime :: The object is a `String`, but the compiler only knows `o` as an `Object`, and `Object` has no `length()`.

> The compile-time type decides what you may call. `o` is declared `Object`, which has no `length()`, so this does not compile, even though the object is a `String`. `((String) o).length()` would work.
```

```quiz
From Tutorial 4 (new snippet). Will this code compile and run?

~~~java
Animal a = new Dog("Rex");
Dog d = (Dog) a;
Puppy p = (Puppy) a;
System.out.println(p.describe());
~~~

- [ ] A. It will not compile :: Both casts go down from `Animal`, and an `Animal` might be a `Dog` or a `Puppy`, so both compile.
- [x] B. It will compile but it will lead to a RuntimeException
- [ ] C. It will both compile and run with no exceptions thrown at runtime :: The first cast works: the object is a `Dog`. But it is a plain `Dog`, not a `Puppy`.

> Both casts compile. The first succeeds, because the object is a `Dog`. The second fails when it runs: a plain `Dog` is not a `Puppy` (a `Puppy` is a `Dog`, not the other way round), so it throws a `ClassCastException`.
```

## From Tutorial 4: Compile-time and runtime types

Tutorial 4 asks, line by line, for the compile-time type of each variable and the runtime type of the object it refers to. Here is a longer set. `DNA` is a class with a constructor `DNA(String sequence)`, and `Animal` and `Puppy` are the classes at the top of this page.

```code
title: Name both types
hint: The compile-time type is the type written at the start of the line, in front of the variable name.
hint: The runtime type is the class named after `new`. A cast or an assignment never changes it; follow the arrow back to where the object was made.
hint: Line 2 casts, but a cast never changes the object, so its runtime type is whatever line 1 made. Line 4 copies `a`'s arrow: follow it back to line 3.
For each line, give the compile-time type of the variable it declares, then the runtime type of the object that variable refers to. Write `static String[] types()` (a plain `static` method, as in Unit 1) that returns eight class names, in this order: line 1 compile-time, line 1 runtime, line 2 compile-time, line 2 runtime, and so on. The checks only say right or wrong for each line.

~~~java
Object d2 = new DNA("TAG");     // line 1
DNA d3 = (DNA) d2;              // line 2
Animal a = new Puppy("Bit");    // line 3
Object o = a;                   // line 4
~~~

~~~starter
static String[] types() {
    return new String[]{"?", "?", "?", "?", "?", "?", "?", "?"};
}
~~~
~~~check
String[] truth = {"Object", "DNA", "DNA", "DNA", "Animal", "Puppy", "Object", "Puppy"};
String[] t = types();
for (int i = 0; i < 4; i++) {
    int k = i;
    Check.check("line " + (k + 1) + ": both types right", true, () -> t != null && t.length == 8 && truth[2 * k].equals(t[2 * k].trim()) && truth[2 * k + 1].equals(t[2 * k + 1].trim()));
}
~~~
~~~solution
static String[] types() {
    return new String[]{"Object", "DNA", "DNA", "DNA", "Animal", "Puppy", "Object", "Puppy"};
}
~~~
```

## From Tutorial 6: Rectangle and Square

Tutorial 6 reviews this code. Here `Rectangle` is an **interface**, and `Square` implements it. The comments above each method are its **spec**: `requires` says what the caller must make sure of, and `effects` and `returns` say what the method promises to do.

```java
interface Rectangle {
    // requires: w > 0, h > 0
    // effects: sets width to w and height to h
    void setSize(int w, int h);
    // returns: width * height
    int getArea();
}

class Square implements Rectangle {
    private int side;
    public Square(int side) {
        if (side <= 0) throw new IllegalArgumentException();
        this.side = side;
    }
    @Override
    public void setSize(int w, int h) {
        if (w != h) throw new IllegalArgumentException();
        side = w;
    }
    @Override
    public int getArea() { return side * side; }
}
```

```quiz
`Rectangle r = new Square(2);` Which of these compile **and** run without an exception? Select all.

- [x] `r.setSize(3, 3); int x = r.getArea();`
- [ ] `r.setSize(2, 5);` :: It compiles, because `Rectangle` has `setSize`. But the object is a `Square`, so `Square`'s `setSize` runs, and it throws when `w != h`.
- [ ] `Square s = r;` :: Going down from `Rectangle` to `Square` needs a cast: `(Square) r`.
- [ ] `Object o = r; int y = o.getArea();` :: `o`'s compile-time type is `Object`, which has no `getArea()`, so this does not compile.
- [x] `Square s = (Square) r; s.setSize(4, 4);`

> Through `r`, you may call what `Rectangle` lists, and `Square`'s versions run. `setSize(3, 3)` works and the area becomes 9. `setSize(2, 5)` compiles but throws `IllegalArgumentException`, though `Rectangle`'s spec allows any positive `w` and `h`. Keep that in mind for the next question.
```

Tutorial 6 then separates two words. Java calls `Square` a **Java subtype** of `Rectangle` because `implements` lets a `Square` sit in a `Rectangle` variable (lesson "Polymorphism: compile-time and run-time types", Step 1). A **subtype**, with no "Java" in front, is stricter. In the tutorial's words: "Type A is a subtype of type B if and only if objects of type A can be used wherever objects of type B are expected, without violating any specifications of type B." Writing `extends` or `implements` does not by itself make a class a subtype in this sense.

```quiz
From Tutorial 6. Select the false statement (A-F) or G if none.

- [ ] A. Square is a subclass of Object :: `Square` does not write `extends`, so it extends `Object`, like every class.
- [ ] B. Square is a Java subtype of Object :: Every class is a Java subtype of `Object`.
- [ ] C. Square is a subtype of Object :: A `Square` can be used anywhere an `Object` is expected without breaking anything `Object` promises.
- [ ] D. Square implements Rectangle :: The code says `class Square implements Rectangle`.
- [ ] E. Square is a Java subtype of Rectangle :: Java accepts `Rectangle r = new Square(2);`, which is what makes it a Java subtype.
- [x] F. Square is a subtype of Rectangle
- [ ] G. All statements above are true. :: One statement is false. Look at what `setSize(2, 5)` does on a `Square`, and what `Rectangle`'s spec says it should do.

> Tutorial 6 separates two ideas. A **Java subtype** is what `extends` or `implements` gives you: Java lets a `Square` sit in a `Rectangle` variable. A **subtype** is stricter: objects of the type can be used **wherever** a `Rectangle` is expected **without breaking `Rectangle`'s spec**. `Rectangle`'s spec says `setSize(2, 5)` sets width 2 and height 5, but a `Square` throws instead. So `Square` is a Java subtype of `Rectangle` but not a true subtype. Module 2 builds on this idea.
```

## From Tutorial 6, Subtype Polymorphism: Points

The tutorial's `Point` interface, with one class that implements it:

```java
interface Point {
    int getX();
    int getY();
}

class CartesianPoint implements Point {
    int x, y;
    CartesianPoint(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return this.x; }
    public int getY() { return this.y; }
}
```

The tutorial then adds a `PolarPoint`, which stores a point as a length and an angle instead. Code that only uses `getX()` and `getY()` works for both, however differently each one stores its data.

```code
mode: class
title: A polar point
hint: `class PolarPoint implements Point`, with two `double` fields for the length and the angle, set by the constructor.
hint: `getX()` and `getY()` must be `public`, because they come from an interface. Each one is a single `return` of the rounded value.
hint: `public int getX() { return (int) Math.round(len * Math.cos(angle)); }`, and the same with `Math.sin` for `getY()`.
Write `class PolarPoint implements Point`, with a constructor `PolarPoint(double len, double angle)`. Its `getX()` is `len * cos(angle)` and its `getY()` is `len * sin(angle)`, each rounded to the nearest `int`.

Three library methods you need, all returning numbers you can use directly:
- `Math.cos(angle)` and `Math.sin(angle)` take an angle in **radians** (`Math.PI` radians is half a turn, so `Math.PI / 2` is a quarter turn) and return a `double`.
- `Math.round(x)` rounds a `double` to the nearest whole number. It returns a `long` (a bigger kind of `int`), so write `(int) Math.round(...)` to get an `int`.

(The tutorial's slide writes `return this.len * cos(this.angle);` with no rounding. That would not compile in a method that returns `int`: a `double` does not fit in an `int` without a cast.)

For example, `new PolarPoint(2, 0)` is at x = 2, y = 0, and `new PolarPoint(5, Math.PI / 2)` is at x = 0, y = 5.

~~~starter
interface Point {
    int getX();
    int getY();
}

class CartesianPoint implements Point {
    int x, y;
    CartesianPoint(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return this.x; }
    public int getY() { return this.y; }
}

class PolarPoint {
    PolarPoint(double len, double angle) {
    }
}
~~~
~~~check
Object p1 = new PolarPoint(2, 0), p2 = new PolarPoint(5, Math.PI / 2), p3 = new PolarPoint(10, Math.PI);
Check.check("PolarPoint implements Point", true, () -> p1 instanceof Point);
Check.check("new PolarPoint(2, 0): x and y", "2 0", () -> p1 instanceof Point p ? p.getX() + " " + p.getY() : "(not a Point yet)");
Check.check("new PolarPoint(5, PI / 2): x and y", "0 5", () -> p2 instanceof Point p ? p.getX() + " " + p.getY() : "(not a Point yet)");
Check.check("new PolarPoint(10, PI): x and y", "-10 0", () -> p3 instanceof Point p ? p.getX() + " " + p.getY() : "(not a Point yet)");
~~~
~~~solution
interface Point {
    int getX();
    int getY();
}

class CartesianPoint implements Point {
    int x, y;
    CartesianPoint(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return this.x; }
    public int getY() { return this.y; }
}

class PolarPoint implements Point {
    private final double len;
    private final double angle;

    PolarPoint(double len, double angle) {
        this.len = len;
        this.angle = angle;
    }

    public int getX() {
        return (int) Math.round(len * Math.cos(angle));
    }

    public int getY() {
        return (int) Math.round(len * Math.sin(angle));
    }
}
~~~
```

The tutorial's next slide is a `MiddlePoint`: a point halfway between two other points. It stores two `Point`s and asks each one for its coordinates, so it "works with all implementations of Point", including another `MiddlePoint`.

```code
mode: class
title: The middle point
hint: `MiddlePoint` implements `Point` and has two fields of type `Point`, `a` and `b`. Their compile-time type is the interface, so they can hold any kind of point.
hint: Do not check which kind of point `a` and `b` are. Ask each one for its coordinates: each one's own `getX()` runs.
hint: `getX()` returns `(a.getX() + b.getX()) / 2`. The same for `getY()`.
`Point`, `CartesianPoint` and `PolarPoint` are written for you. Write `class MiddlePoint implements Point` with a constructor `MiddlePoint(Point a, Point b)`. Its `getX()` is the average of the two points' x values, using `int` division (`/ 2`), and the same for `getY()`.

For example, the middle of `(0, 0)` and `(4, 6)` is `(2, 3)`.

~~~starter
interface Point {
    int getX();
    int getY();
}

class CartesianPoint implements Point {
    int x, y;
    CartesianPoint(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return this.x; }
    public int getY() { return this.y; }
}

class PolarPoint implements Point {
    private final double len;
    private final double angle;

    PolarPoint(double len, double angle) {
        this.len = len;
        this.angle = angle;
    }

    public int getX() {
        return (int) Math.round(len * Math.cos(angle));
    }

    public int getY() {
        return (int) Math.round(len * Math.sin(angle));
    }
}

class MiddlePoint {
    MiddlePoint(Point a, Point b) {
    }
}
~~~
~~~check
java.util.function.Function<Object, String> xy = o -> o instanceof Point p ? p.getX() + " " + p.getY() : "(MiddlePoint is not a Point yet)";
Check.check("middle of (0, 0) and (4, 6)", "2 3", () -> xy.apply(new MiddlePoint(new CartesianPoint(0, 0), new CartesianPoint(4, 6))));
Check.check("middle of (3, 3) and PolarPoint(5, 0)", "4 1", () -> xy.apply(new MiddlePoint(new CartesianPoint(3, 3), new PolarPoint(5, 0))));
Check.check("middle of (8, 0) and the middle of (0, 0) and (0, 8)", "4 2", () -> {
    Object inner = new MiddlePoint(new CartesianPoint(0, 0), new CartesianPoint(0, 8));
    if (!(inner instanceof Point ip)) return "(MiddlePoint is not a Point yet)";
    return xy.apply(new MiddlePoint(new CartesianPoint(8, 0), ip));
});
~~~
~~~solution
interface Point {
    int getX();
    int getY();
}

class CartesianPoint implements Point {
    int x, y;
    CartesianPoint(int x, int y) { this.x = x; this.y = y; }
    public int getX() { return this.x; }
    public int getY() { return this.y; }
}

class PolarPoint implements Point {
    private final double len;
    private final double angle;

    PolarPoint(double len, double angle) {
        this.len = len;
        this.angle = angle;
    }

    public int getX() {
        return (int) Math.round(len * Math.cos(angle));
    }

    public int getY() {
        return (int) Math.round(len * Math.sin(angle));
    }
}

class MiddlePoint implements Point {
    private final Point a;
    private final Point b;

    MiddlePoint(Point a, Point b) {
        this.a = a;
        this.b = b;
    }

    public int getX() {
        return (a.getX() + b.getX()) / 2;
    }

    public int getY() {
        return (a.getY() + b.getY()) / 2;
    }
}
~~~
```

## New practice

### Overloading and overriding together

When one call involves both, Java decides in two stages. **When it compiles**, it picks the method's parameter types (the overload) from the compile-time types of the object and the arguments. **When it runs**, it picks whose version of that exact method runs (the override) from the runtime type of the object. For example, with `Animal a = new Dog("Rex");`, the compiler picks `describe()` from `Animal`; then `Dog`'s version runs.

One more rule for stage 1. An `int` argument can be **boxed** into an `Integer` (Unit 3, lesson "Lists"), and an `Integer` is an `Object`, so a parameter of type `Object` accepts an `int`. A parameter of type `String` does not.

```code
title: Two stages
hint: Stage 1: look at the compile-time types. `x` is declared `A`, so the compiler chooses between `A`'s two `f` methods by the **declared** type of each argument, not by what the object really is.
hint: Stage 2: the object `x` points at is a `B`, and `B` overrides only one of the two `f` methods. Line 3 calls on a plain `A` object, so nothing is overridden there.
hint: Line 1 picks `f(String)`, which `B` does not override, so `A.f(String)`. Line 2 picks `f(Object)`, because `s` is declared `Object`, and the object is a `B`.
Read the code; it is only for reading. Each numbered line is one call. Then write `static String[] predict()` that returns exactly what each of the four calls returns, in order, as text without the quotes (for example `A.f(Object)`). The checks only say right or wrong for each line.

~~~java
class A {
    String f(Object o) { return "A.f(Object)"; }
    String f(String s) { return "A.f(String)"; }
}
class B extends A {
    @Override String f(Object o) { return "B.f(Object)"; }
}

A x = new B();
Object s = "hi";

x.f("hi")      // line 1
x.f(s)         // line 2
new A().f(s)   // line 3
x.f(42)        // line 4
~~~

~~~starter
static String[] predict() {
    return new String[]{"?", "?", "?", "?"};
}
~~~
~~~check
String[] truth = {"A.f(String)", "B.f(Object)", "A.f(Object)", "B.f(Object)"};
String[] p = predict();
for (int i = 0; i < 4; i++) {
    int k = i;
    Check.check("line " + (k + 1) + " predicted correctly", true, () -> p != null && p.length > k && p[k] != null && truth[k].equals(p[k].trim()));
}
~~~
~~~solution
static String[] predict() {
    return new String[]{"A.f(String)", "B.f(Object)", "A.f(Object)", "B.f(Object)"};
}
~~~
```

### Which casts throw?

```quiz
Every line below compiles. Which ones throw a `ClassCastException` when they run? Select all.

~~~java
Object a = "text";
Object b = 42;
Animal c = new Puppy("Bit");
Animal d = new Cat("Tom");
~~~

- [ ] `String s = (String) a;` :: The object is the `String` `"text"`, so the cast succeeds.
- [x] `String t = (String) b;`
- [ ] `Dog e = (Dog) c;` :: The object is a `Puppy`, and a `Puppy` is a `Dog`, so the cast succeeds.
- [ ] `Puppy f = (Puppy) c;` :: The object really is a `Puppy`.
- [x] `Dog g = (Dog) d;`
- [ ] `Integer h = (Integer) b;` :: `42` was boxed into an `Integer`, so the cast succeeds.

> A cast that compiles is checked against the real object when it runs. It succeeds when the object's class is the target type or a subclass of it. `b` holds an `Integer`, not a `String`, and `d` holds a `Cat`, not a `Dog`, so those two throw. To be safe, check with `instanceof` first.
```

### Finish the abstract class

```code
mode: class
title: Bank accounts
hint: The two subclasses do not compile yet, because their `@Override int monthlyFee()` has nothing to override. Declare it in `Account` as an abstract method, like `sound()` in `Pet` (lesson "Interfaces and abstract classes", Step 4).
hint: `deposit` and `endOfMonth` are normal methods in `Account`, written once. `endOfMonth` can call `monthlyFee()`, and each account's own version runs. Neither subclass needs to change.
hint: `abstract int monthlyFee();`, then `void deposit(int amount) { balance = balance + amount; }` and `void endOfMonth() { balance = balance - monthlyFee(); }`.
`Chequing` and `Basic` are written for you. Finish the abstract class `Account`:

- an abstract method `int monthlyFee()`, which each subclass writes;
- `void deposit(int amount)`, which adds to the balance;
- `void endOfMonth()`, which takes this month's fee off the balance.

A `Chequing` account's fee is 4, or 0 when the balance is at least 1000. A `Basic` account's fee is always 1.

~~~starter
abstract class Account {
    protected final String owner;
    protected int balance;

    Account(String owner, int balance) {
        this.owner = owner;
        this.balance = balance;
    }
}

class Chequing extends Account {
    Chequing(String owner, int balance) {
        super(owner, balance);
    }

    @Override
    int monthlyFee() {
        if (balance >= 1000) {
            return 0;
        }
        return 4;
    }
}

class Basic extends Account {
    Basic(String owner, int balance) {
        super(owner, balance);
    }

    @Override
    int monthlyFee() {
        return 1;
    }
}
~~~
~~~check
Check.check("monthlyFee() in Account is abstract", true, () -> { try { return java.lang.reflect.Modifier.isAbstract(Account.class.getDeclaredMethod("monthlyFee").getModifiers()); } catch (NoSuchMethodException e) { return false; } });
java.util.function.Function<Object[], Object> call = args -> {
    for (Class<?> c = args[0].getClass(); c != null; c = c.getSuperclass()) {
        for (var m : c.getDeclaredMethods()) {
            if (m.getName().equals(args[1]) && m.getParameterCount() == args.length - 2) {
                try { m.setAccessible(true); return m.invoke(args[0], java.util.Arrays.copyOfRange(args, 2, args.length)); }
                catch (Exception e) { return "error: " + e.getCause(); }
            }
        }
    }
    return "(no method " + args[1] + ")";
};
Check.check("Chequing with 500, after endOfMonth()", 496, () -> { Account acct = new Chequing("Ana", 500); Object r = call.apply(new Object[]{acct, "endOfMonth"}); return r instanceof String ? r : acct.balance; });
Check.check("Chequing with 500, deposit(600), then endOfMonth()", 1100, () -> { Account acct = new Chequing("Ana", 500); Object r = call.apply(new Object[]{acct, "deposit", 600}); if (r instanceof String) return r; r = call.apply(new Object[]{acct, "endOfMonth"}); return r instanceof String ? r : acct.balance; });
Check.check("Basic with 50, after two endOfMonth() calls", 48, () -> { Account acct = new Basic("Bo", 50); call.apply(new Object[]{acct, "endOfMonth"}); Object r = call.apply(new Object[]{acct, "endOfMonth"}); return r instanceof String ? r : acct.balance; });
~~~
~~~solution
abstract class Account {
    protected final String owner;
    protected int balance;

    Account(String owner, int balance) {
        this.owner = owner;
        this.balance = balance;
    }

    abstract int monthlyFee();

    void deposit(int amount) {
        balance = balance + amount;
    }

    void endOfMonth() {
        balance = balance - monthlyFee();
    }
}

class Chequing extends Account {
    Chequing(String owner, int balance) {
        super(owner, balance);
    }

    @Override
    int monthlyFee() {
        if (balance >= 1000) {
            return 0;
        }
        return 4;
    }
}

class Basic extends Account {
    Basic(String owner, int balance) {
        super(owner, balance);
    }

    @Override
    int monthlyFee() {
        return 1;
    }
}
~~~
```
