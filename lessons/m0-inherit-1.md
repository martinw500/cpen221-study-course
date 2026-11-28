# extends, super and Object

```video
Qb_NUn0TSAU | The super keyword · Coding with John · 12 min
```

By the end of this lesson you can build a new class on top of an existing one with `extends`, call the parent's constructor with `super(...)`, replace a parent's method with your own version, and make your objects print nicely with `toString`.

## Step 1: A subclass gets the parent's fields and methods

In Unit 2 of this module, lesson "A class defines a new type", you wrote classes with fields and methods. Often two classes share most of that code. A dog and a cat both have a name, and both can describe themselves. If you copy the same fields and methods into both classes, every bug has to be fixed twice.

**Inheritance** lets one class reuse another. You write `class Dog extends Animal`. `Dog` is the **subclass** (the child). `Animal` is the **superclass** (the parent). The subclass **inherits** the parent's fields and methods: every `Dog` object has them, without writing them again. The subclass can also add fields and methods of its own.

```java
class Animal {
    protected String name;

    String describe() {
        return name + " makes a sound";
    }
}

class Dog extends Animal {
    String fetch() {                          // a new method: only Dogs have it
        return name + " fetches the ball";    // name was inherited from Animal
    }
}
```

```java
Dog d = new Dog();
d.name = "Rex";                     // a field Dog got from Animal
System.out.println(d.describe());   // Rex makes a sound
System.out.println(d.fetch());      // Rex fetches the ball
```

Inheritance goes one way. A `Dog` has everything an `Animal` has, but an `Animal` does not get `fetch()`.

What about `private`? Unit 2, lesson "Private fields, this, and choosing fields", said a `private` field can be used only by code inside its own class. That stays true for a subclass. If `name` were `private`, every `Dog` would still have a name, but the code inside `Dog` could not use it. **`protected`** is the setting made for this case: the class itself, its subclasses, and classes in the same package (Unit 2, lesson "static, constants and packages") may use it. Mark a field `protected` when subclasses need it. That is also why the example above can set `d.name` from outside both classes: all the code on this page sits in one file, which counts as one package.

```quiz
Which lines compile? Select all.

~~~java
class Animal {
    private int age;
    protected String name;

    String describe() { return name + " makes a sound"; }
}

class Dog extends Animal {
    String fetch() { return name + " fetches"; }
}
~~~

- [x] Inside `Dog`: `String tag() { return "Dog " + name; }`
- [ ] Inside `Dog`: `int years() { return age; }` :: `age` is `private` in `Animal`. A `Dog` object has an age, but code in `Dog` may not use it.
- [x] Anywhere: `String s = new Dog().describe();`
- [ ] Anywhere: `String s = new Animal().fetch();` :: `fetch()` was added in `Dog`. An `Animal` does not get its child's methods.

> `name` is `protected`, so `Dog` may use it. `age` is `private`, so only `Animal`'s own code may. `describe()` is inherited, so every `Dog` has it. Inheritance goes from parent to child only, so an `Animal` has no `fetch()`.
```

```code
mode: class
title: A bike is a vehicle
hint: A subclass names its parent on its first line, after the word `extends`, like `class Dog extends Animal` in the example.
hint: `brand` is inherited from `Vehicle` and is `protected`, so `ring()` can use it by name.
hint: `return brand + " goes ring ring";`
`Vehicle` is written for you. Make `Bike` a subclass of `Vehicle`, so every bike gets `brand`, `wheels` and `label()` without writing them again. Then finish `ring()`: it returns the brand followed by ` goes ring ring`.

For example, a bike whose `brand` is `"BMX"` and `wheels` is `2` gives `label()` = `"BMX with 2 wheels"` and `ring()` = `"BMX goes ring ring"`.

~~~starter
class Vehicle {
    protected String brand;
    protected int wheels;

    String label() {
        return brand + " with " + wheels + " wheels";
    }
}

class Bike {
    String ring() {
        return "";
    }
}
~~~
~~~check
Object o = new Bike();
Check.check("Bike is a subclass of Vehicle", true, () -> o instanceof Vehicle);
Check.check("label() on a BMX bike with 2 wheels", "BMX with 2 wheels", () -> {
    if (!(o instanceof Vehicle v)) return "(no label(): Bike does not extend Vehicle yet)";
    v.brand = "BMX";
    v.wheels = 2;
    return v.label();
});
Check.check("ring() on that bike", "BMX goes ring ring", () -> ((Bike) o).ring());
Check.check("ring() after brand = \"Trek\"", "Trek goes ring ring", () -> {
    if (o instanceof Vehicle v) v.brand = "Trek";
    return ((Bike) o).ring();
});
~~~
~~~solution
class Vehicle {
    protected String brand;
    protected int wheels;

    String label() {
        return brand + " with " + wheels + " wheels";
    }
}

class Bike extends Vehicle {
    String ring() {
        return brand + " goes ring ring";
    }
}
~~~
```

## Step 2: The parent's constructor: super(...)

Real classes have constructors (Unit 2, lesson "A class defines a new type"). Constructors are **not** inherited. Instead, a subclass's constructor must first let the parent set up its part of the object, by calling the parent's constructor. That call is written **`super(...)`**, with the parent constructor's arguments in the brackets.

```java
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }
}

class Dog extends Animal {
    private final boolean trained;

    Dog(String name, boolean trained) {
        super(name);              // runs Animal's constructor, which sets name
        this.trained = trained;   // then Dog sets its own field
    }
}
```

Three rules:

- Write `super(...)` as the **first line** of the constructor. The parent's part is built first, then the child's. (Older Java required this. Java 25 relaxes it slightly, but course code always puts it first.)
- If you write no `super(...)`, Java quietly inserts `super();`, a call with **no** arguments. Here `Animal` has only `Animal(String name)`, so that call fails to compile with "constructor Animal in class Animal cannot be applied to given types".
- A class with no constructor at all gets an empty one with no parameters, which calls `super()`. That is why the classes in Step 1 needed none.

```quiz
What does `new C();` print?

~~~java
class A {
    A() { System.out.print("A"); }
}
class B extends A {
    B() { System.out.print("B"); }
}
class C extends B {
    C() {
        super();
        System.out.print("C");
    }
}
~~~

- [ ] `C` :: `C()` starts with `super()`, which runs `B()` before `C` is printed.
- [ ] `BC` :: `B()` has no `super(...)` written, so Java inserts `super();` as its first line. That runs `A()` first.
- [ ] `CBA` :: Each constructor calls its parent's constructor **before** the rest of its own body, so the parents print first.
- [x] `ABC`

> `C()` calls `B()` first. `B()` has no `super(...)` written, so Java inserts `super();`, which calls `A()`. `A()` prints `A` and returns, then `B()` prints `B`, then `C()` prints `C`. The parent's part is always built before the child's.
```

```code
mode: class
title: Fix the puppy
hint: Press Check and read the error. It says `Dog`'s constructor "cannot be applied to given types": Java inserted `super();`, and `Dog` has no constructor without arguments.
hint: `Puppy`'s constructor has to pass the name up to `Dog`'s constructor.
hint: Add `super(name);` as the first line of `Puppy`'s constructor.
`Dog` is correct. `Puppy` does not compile. Fix `Puppy`'s constructor, without changing `Dog`, so that a puppy keeps both its name and its age in weeks (`age()` returns the `weeks` field).

~~~starter
class Dog {
    protected final String name;

    Dog(String name) {
        this.name = name;
    }

    String describe() {
        return name + " barks";
    }
}

class Puppy extends Dog {
    private final int weeks;

    Puppy(String name, int weeks) {
        this.weeks = weeks;
    }

    int age() {
        return weeks;
    }
}
~~~
~~~check
Check.check("new Puppy(\"Bit\", 8).describe()", "Bit barks", () -> new Puppy("Bit", 8).describe());
Check.check("new Puppy(\"Bit\", 8).age()", 8, () -> new Puppy("Bit", 8).age());
Check.check("new Puppy(\"Ash\", 12).describe()", "Ash barks", () -> new Puppy("Ash", 12).describe());
~~~
~~~solution
class Dog {
    protected final String name;

    Dog(String name) {
        this.name = name;
    }

    String describe() {
        return name + " barks";
    }
}

class Puppy extends Dog {
    private final int weeks;

    Puppy(String name, int weeks) {
        super(name);
        this.weeks = weeks;
    }

    int age() {
        return weeks;
    }
}
~~~
```

```code
mode: class
title: A savings account
hint: The editor shows errors until the constructor is written. `Account`'s constructor needs two arguments, so the first line must pass them up.
hint: `owner` and `balance` belong to `Account`, so `Account`'s constructor sets them. Pass them up with `super(...)`, in the same order as `Account(String owner, int balance)`.
hint: `super(owner, balance);` first, then `this.rate = rate;`, because `rate` is `SavingsAccount`'s own field.
`Account` is written for you. Write the constructor `SavingsAccount(String owner, int balance, int rate)`. The owner and balance go to `Account`'s constructor; the rate (a percent) is stored in `SavingsAccount`'s own field.

For example, `new SavingsAccount("Mia", 200, 5).interest()` is `10` (5% of 200).

~~~starter
class Account {
    protected final String owner;
    protected int balance;

    Account(String owner, int balance) {
        this.owner = owner;
        this.balance = balance;
    }
}

class SavingsAccount extends Account {
    private final int rate;

    SavingsAccount(String owner, int balance, int rate) {
        // TODO
    }

    int interest() {
        return balance * rate / 100;
    }
}
~~~
~~~check
Check.check("new SavingsAccount(\"Mia\", 200, 5).interest()", 10, () -> new SavingsAccount("Mia", 200, 5).interest());
Check.check("owner of new SavingsAccount(\"Mia\", 200, 5)", "Mia", () -> new SavingsAccount("Mia", 200, 5).owner);
Check.check("balance of new SavingsAccount(\"Leo\", 1000, 3)", 1000, () -> new SavingsAccount("Leo", 1000, 3).balance);
Check.check("new SavingsAccount(\"Leo\", 1000, 3).interest()", 30, () -> new SavingsAccount("Leo", 1000, 3).interest());
~~~
~~~solution
class Account {
    protected final String owner;
    protected int balance;

    Account(String owner, int balance) {
        this.owner = owner;
        this.balance = balance;
    }
}

class SavingsAccount extends Account {
    private final int rate;

    SavingsAccount(String owner, int balance, int rate) {
        super(owner, balance);
        this.rate = rate;
    }

    int interest() {
        return balance * rate / 100;
    }
}
~~~
```

## Step 3: Overriding a method

A subclass can also **replace** a method it inherits. Write a method with the same name and the same parameter types in the subclass. This is called **overriding**. On a `Dog` object, `Dog`'s version runs. Plain `Animal` objects keep `Animal`'s version.

```java
class Animal {
    protected final String name;
    Animal(String name) { this.name = name; }

    String describe() { return name + " makes a sound"; }
}

class Dog extends Animal {
    Dog(String name) { super(name); }

    @Override
    String describe() { return name + " barks"; }    // replaces Animal's describe for Dogs
}

new Animal("Generic").describe()   // "Generic makes a sound"
new Dog("Rex").describe()          // "Rex barks"
```

`@Override` is an **annotation**: a note to the compiler, written on the line above a method. It is optional, but it asks the compiler to check that the method really replaces one from the parent. Why that matters: misspell the name as `descrbe()` without `@Override`, and Java just adds a new method called `descrbe`, while `describe()` still runs the parent's version. Nothing warns you. With `@Override`, the misspelling is a compile error: "method does not override or implement a method from a supertype". Always write it.

```code
mode: class
title: The cat meows
hint: Inside `Cat`, write a method with exactly the same name and parameters as the one in `Animal`: `String describe()`.
hint: Put `@Override` on the line above it, so the compiler checks the name for you.
hint: The body is `return name + " meows";`. Leave `Animal` as it is.
`Animal` is written for you. In `Cat`, override `describe()` so that a cat returns its name followed by ` meows`. Plain animals must still make a sound.

~~~starter
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    String describe() {
        return name + " makes a sound";
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }
}
~~~
~~~check
Check.check("new Cat(\"Tom\").describe()", "Tom meows", () -> new Cat("Tom").describe());
Check.check("new Cat(\"Luna\").describe()", "Luna meows", () -> new Cat("Luna").describe());
Check.check("new Animal(\"Generic\").describe()", "Generic makes a sound", () -> new Animal("Generic").describe());
~~~
~~~solution
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    String describe() {
        return name + " makes a sound";
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }

    @Override
    String describe() {
        return name + " meows";
    }
}
~~~
```

```quiz
`Animal` is the class from the example above. `Cow` tries to override `describe()`, but its author left out `@Override`. What does the last line print?

~~~java
class Cow extends Animal {
    Cow(String name) { super(name); }

    String descibe() { return name + " moos"; }
}

System.out.println(new Cow("Bess").describe());
~~~

- [ ] `Bess moos` :: Look at the spelling: `descibe` is missing an `r`. It is a brand-new method, so it does not replace `describe()`.
- [x] `Bess makes a sound`
- [ ] It does not compile. :: Without `@Override`, the compiler has nothing to check. `descibe` is a legal new method, so the code compiles.
- [ ] `null makes a sound` :: `super(name)` passes `"Bess"` up, so `name` is set.

> `descibe` is spelled differently, so it is a new method and `describe()` is still `Animal`'s. The code compiles and prints `Bess makes a sound`, with no warning. With `@Override` on `descibe`, the compiler would have stopped with "method does not override or implement a method from a supertype".
```

Sometimes you want to **add to** the parent's version, not replace it. Inside the subclass, `super.describe()` calls the parent's version:

```java
class GuideDog extends Dog {
    GuideDog(String name) { super(name); }

    @Override
    String describe() {
        return super.describe() + " and guides";   // Dog's describe(), then more
    }
}

new GuideDog("Max").describe()   // "Max barks and guides"
```

`super(...)` with brackets calls the parent's **constructor**. `super.describe()`, with a dot and a method name, calls one of the parent's **methods**.

```code
mode: class
title: Show dog
hint: `breed` is `private` in `Dog`, so `ShowDog` cannot use it. The only way to get Dog's text is to call Dog's `describe()`.
hint: Inside `ShowDog`, override `String describe()` (with `@Override`), and build the answer from `super.describe()`, like `GuideDog` above.
hint: `return super.describe() + " and has " + medals + " medals";`
`Dog` is written for you. Override `describe()` in `ShowDog` so it returns `Dog`'s description followed by ` and has N medals`.

For example, `new ShowDog("Lady", "poodle", 3).describe()` is `"Lady the poodle barks and has 3 medals"`.

~~~starter
class Dog {
    protected final String name;
    private final String breed;

    Dog(String name, String breed) {
        this.name = name;
        this.breed = breed;
    }

    String describe() {
        return name + " the " + breed + " barks";
    }
}

class ShowDog extends Dog {
    private final int medals;

    ShowDog(String name, String breed, int medals) {
        super(name, breed);
        this.medals = medals;
    }
}
~~~
~~~check
Check.check("new ShowDog(\"Lady\", \"poodle\", 3).describe()", "Lady the poodle barks and has 3 medals", () -> new ShowDog("Lady", "poodle", 3).describe());
Check.check("new ShowDog(\"Duke\", \"beagle\", 7).describe()", "Duke the beagle barks and has 7 medals", () -> new ShowDog("Duke", "beagle", 7).describe());
Check.check("new Dog(\"Rex\", \"pug\").describe()", "Rex the pug barks", () -> new Dog("Rex", "pug").describe());
~~~
~~~solution
class Dog {
    protected final String name;
    private final String breed;

    Dog(String name, String breed) {
        this.name = name;
        this.breed = breed;
    }

    String describe() {
        return name + " the " + breed + " barks";
    }
}

class ShowDog extends Dog {
    private final int medals;

    ShowDog(String name, String breed, int medals) {
        super(name, breed);
        this.medals = medals;
    }

    @Override
    String describe() {
        return super.describe() + " and has " + medals + " medals";
    }
}
~~~
```

## Step 4: Object is everyone's parent, and toString

A class with no `extends` still has a parent. Java makes it extend **`Object`**, a class built into Java. So `Dog` extends `Animal`, and `Animal` extends `Object`. Every class is a subclass of `Object`, directly or through its parents, so every object has `Object`'s methods. Three of them:

- `toString()` returns the object as text.
- `equals(Object o)` is the "free" `equals` from Unit 2, lesson "References, null and equality". This is where it comes from. `Object`'s version only asks "same object?".
- `hashCode()` returns a number that `HashSet` and `HashMap` use. Module 2 covers it.

Now the puzzle from Unit 2: why does printing an object show `Rectangle@1b6d3586`? From Tutorial 4: `println` was written long before your class existed. It knows nothing about your fields or methods. It only knows that every object is an `Object`, so every object has `toString()`. So `println(x)` calls `x.toString()` and prints the result. `Object`'s `toString()` gives the class name, an `@`, and a code number.

To print something useful, override `toString()`:

```java
class DNA {
    private final String sequence;

    DNA(String sequence) { this.sequence = sequence; }

    @Override
    public String toString() {
        return "DNA " + sequence;
    }
}

DNA d = new DNA("TAG");
System.out.println(d);          // DNA TAG
String s = "I have " + d;       // "I have DNA TAG": + with a String calls toString() too
```

Note the word `public`. `Object`'s `toString()` is `public`, and an override may not be **less** visible than the method it replaces. Without `public`, the compiler says "attempting to assign weaker access privileges; was public".

```quiz
From Tutorial 4. Here `DNA` is a class with a constructor `DNA(String sequence)` and no `toString()` of its own. Will this code compile and run?

~~~java
DNA d1 = new DNA("TAG");
System.out.println(d1);
~~~

- [ ] A. It will not compile :: `println` accepts any object. `DNA` is a subclass of `Object`, so `d1` is allowed.
- [ ] B. It will compile but it will lead to a RuntimeException :: `println` calls `d1.toString()`. `DNA` has one, inherited from `Object`, so nothing goes wrong.
- [x] C. It will both compile and run with no exceptions thrown at runtime

> Every class extends `Object`, so `DNA` inherits `Object`'s `toString()`. `println(d1)` calls it and prints something like `DNA@1b6d3586`. It works; it just is not useful to read. Overriding `toString()` in `DNA` fixes that.
```

```code
mode: class
title: Print a point
hint: Override `toString()` the way `DNA` does: `@Override`, then a `public` method that returns a `String` and takes nothing.
hint: Build the text from the fields with `+`: an opening bracket, `x`, a comma and a space, `y`, a closing bracket.
hint: `return "(" + x + ", " + y + ")";`
Override `toString()` in `Point` so that a point prints as `(x, y)`, with a comma and one space between the numbers. For example, `System.out.println(new Point(3, 4))` prints `(3, 4)`.

~~~starter
class Point {
    private final int x;
    private final int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
~~~
~~~check
Check.check("new Point(3, 4).toString()", "(3, 4)", () -> new Point(3, 4).toString());
Check.check("\"at \" + new Point(-1, 0)", "at (-1, 0)", () -> "at " + new Point(-1, 0));
Check.check("printed by println(new Point(7, 2))", "(7, 2)\n", () -> Check.capture(() -> System.out.println(new Point(7, 2))));
~~~
~~~solution
class Point {
    private final int x;
    private final int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
~~~
```

A list prints by calling `toString()` on each element, so once a class has a good `toString()`, a whole list of its objects prints well:

```java
System.out.println(List.of(new DNA("TAG"), new DNA("CAT")));   // [DNA TAG, DNA CAT]
```

```code
mode: class
title: A coloured point
hint: `x` and `y` are `private` in `Point`, so `ColorPoint` cannot read them. Ask `Point` for its text instead.
hint: Override `toString()` in `ColorPoint` (it must be `public`), and start from `super.toString()`.
hint: `return super.toString() + " in " + color;`
`Point` is written for you, with its `toString()`. Override `toString()` in `ColorPoint` so a coloured point prints as the point, then ` in `, then the colour. For example, `new ColorPoint(1, 2, "red")` prints as `(1, 2) in red`.

~~~starter
class Point {
    private final int x;
    private final int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}

class ColorPoint extends Point {
    private final String color;

    ColorPoint(int x, int y, String color) {
        super(x, y);
        this.color = color;
    }
}
~~~
~~~check
import java.util.*;
Check.check("new ColorPoint(1, 2, \"red\").toString()", "(1, 2) in red", () -> new ColorPoint(1, 2, "red").toString());
Check.check("a list of two coloured points, printed", "[(0, 5) in blue, (3, 3) in green]", () -> List.of(new ColorPoint(0, 5, "blue"), new ColorPoint(3, 3, "green")).toString());
Check.check("new Point(1, 2).toString()", "(1, 2)", () -> new Point(1, 2).toString());
~~~
~~~solution
class Point {
    private final int x;
    private final int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}

class ColorPoint extends Point {
    private final String color;

    ColorPoint(int x, int y, String color) {
        super(x, y);
        this.color = color;
    }

    @Override
    public String toString() {
        return super.toString() + " in " + color;
    }
}
~~~
```

## Step 5: Only one parent, but a chain is fine

A class can extend **only one** class. `class Pegasus extends Horse, Bird` does not compile. One reason: if `Horse` and `Bird` both had a `describe()`, which one would a `Pegasus` get? Java avoids the question. (The next lesson shows **interfaces**, the way for one class to play several roles.)

A **chain** is fine, though. `Puppy extends Dog`, `Dog extends Animal`, and `Animal` extends `Object`. A `Puppy` has everything from all three.

When you call a method on an object, Java looks in the object's own class first. If that class does not have the method, Java looks in its parent, then the grandparent, and so on up to `Object`. The first version it finds runs. Inside a class, `super.describe()` starts the search one level up, in the parent.

This holds even for a call written inside a parent's method. If `Animal`'s code calls `describe()`, and the object is a `Dog`, the search still starts at `Dog`. The search always starts from the object, never from the class where the call is written (only `super.` changes that).

```java
class Animal {
    protected final String name;
    Animal(String name) { this.name = name; }

    String describe() { return name + " makes a sound"; }
    String home()     { return name + " lives in a house"; }
}
class Dog extends Animal {
    Dog(String name) { super(name); }
    @Override String describe() { return name + " barks"; }
}
class Puppy extends Dog {
    Puppy(String name) { super(name); }
}

new Puppy("Bit").describe()   // "Bit barks": Puppy has no describe(), Dog has one
new Puppy("Bit").home()       // "Bit lives in a house": found in Animal
```

```quiz
What does the last line print?

~~~java
class A {
    String who()   { return "A"; }
    String greet() { return "hi from " + who(); }
}
class B extends A {
    @Override String who() { return "B"; }
}
class C extends B {
    @Override String greet() { return super.greet() + "!"; }
}

System.out.println(new C().greet());
~~~

- [ ] `hi from A!` :: `greet()` in `A` calls `who()` on the same object, which is a `C`. The search for `who()` starts at `C`, finds nothing, and finds `B`'s version next.
- [x] `hi from B!`
- [ ] `hi from B` :: `C` overrides `greet()`, and its version adds `"!"` after the parent's text.
- [ ] It does not compile: `C` cannot reach `A`'s `greet()`. :: `super.greet()` searches from `B` upward. `B` has no `greet()`, so Java keeps going and finds `A`'s.

> `new C().greet()` runs `C`'s `greet()`. `super.greet()` searches upward from `B` and finds `A`'s `greet()`. That calls `who()` on the same `C` object. The search for `who()` starts at `C`, which has none, then `B`, which has one: `"B"`. So the text is `hi from B`, and `C` adds `!`.
```

```code
mode: class
title: Fix the middle of the chain
hint: `Puppy` calls `super.describe()`, which searches from `Dog` upward. Right now `Dog` has no `describe()`, so `Animal`'s is found.
hint: Override `describe()` in `Dog`, with `@Override`, so the search stops there.
hint: In `Dog`: `@Override String describe() { return name + " barks"; }`. Leave `Puppy` alone.
Only change `Dog`. Right now `new Puppy("Bit").describe()` gives `"Bit makes a sound softly"`. Make it give `"Bit barks softly"`, and make `new Dog("Rex").describe()` give `"Rex barks"`. Animals keep making a sound.

~~~starter
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    String describe() {
        return name + " makes a sound";
    }

    String home() {
        return name + " lives in a house";
    }
}

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }
}

class Puppy extends Dog {
    Puppy(String name) {
        super(name);
    }

    @Override
    String describe() {
        return super.describe() + " softly";
    }
}
~~~
~~~check
Check.check("new Puppy(\"Bit\").describe()", "Bit barks softly", () -> new Puppy("Bit").describe());
Check.check("new Dog(\"Rex\").describe()", "Rex barks", () -> new Dog("Rex").describe());
Check.check("new Animal(\"Generic\").describe()", "Generic makes a sound", () -> new Animal("Generic").describe());
Check.check("new Puppy(\"Bit\").home()", "Bit lives in a house", () -> new Puppy("Bit").home());
~~~
~~~solution
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    String describe() {
        return name + " makes a sound";
    }

    String home() {
        return name + " lives in a house";
    }
}

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    @Override
    String describe() {
        return name + " barks";
    }
}

class Puppy extends Dog {
    Puppy(String name) {
        super(name);
    }

    @Override
    String describe() {
        return super.describe() + " softly";
    }
}
~~~
```

## Step 6: Put it together: employees and managers

Write two classes. `Employee`'s fields and constructor are written for you; the rest uses every piece of this lesson: `extends`, a constructor that calls `super(...)`, an overridden method that calls the parent's version, and `toString()`.

```code
mode: class
title: Employees and managers
hint: Do `Employee` first and press Check: the first two checks only need `pay()` and `toString()` there. `toString()` must be `public` (Step 4).
hint: `Manager` names its parent with `extends`. Its constructor passes the name and salary up with `super(...)` (Step 2), then stores `bonus` in its own field.
hint: In `Manager`, override `pay()` with `return super.pay() + bonus;`. Override `toString()` with `return super.toString() + " including a bonus of " + bonus;`. Note that `Employee`'s `toString()` calls `pay()`, so on a `Manager` it already includes the bonus.
Write two classes.

**`Employee`** (the fields and the constructor `Employee(String name, int salary)` are written)
- `int pay()` returns the salary.
- `toString()` returns the name, then ` earns `, then `pay()`. For example `new Employee("Bo", 3000)` prints as `Bo earns 3000`.

**`Manager`**, a subclass of `Employee`
- A constructor `Manager(String name, int salary, int bonus)`. The name and salary go to `Employee`'s constructor. The bonus is stored in `Manager`.
- `pay()` returns the salary plus the bonus. Use `super.pay()`.
- `toString()` returns `Employee`'s text, then ` including a bonus of `, then the bonus. For example `new Manager("Ana", 5000, 1000)` prints as `Ana earns 6000 including a bonus of 1000`.

~~~starter
class Employee {
    protected final String name;
    protected final int salary;

    Employee(String name, int salary) {
        this.name = name;
        this.salary = salary;
    }
}

class Manager {
}
~~~
~~~check
java.util.function.BiFunction<Class<?>, Object[], Object> make = (c, args) -> {
    for (var k : c.getDeclaredConstructors()) {
        if (k.getParameterCount() == args.length) {
            try { k.setAccessible(true); return k.newInstance(args); } catch (Exception ex) { return null; }
        }
    }
    return null;
};
java.util.function.BiFunction<Object, String, Object> call = (o, name) -> {
    if (o == null) return "(the object could not be made: check the constructor)";
    for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
        for (var m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 0) {
                try { m.setAccessible(true); return m.invoke(o); } catch (Exception ex) { return "error: " + ex.getCause(); }
            }
        }
    }
    return "(no method " + name + "())";
};
Object bo = make.apply(Employee.class, new Object[]{"Bo", 3000});
Object ana = make.apply(Manager.class, new Object[]{"Ana", 5000, 1000});
Object raj = make.apply(Manager.class, new Object[]{"Raj", 4000, 250});
Check.check("new Employee(\"Bo\", 3000).pay()", 3000, () -> call.apply(bo, "pay"));
Check.check("new Employee(\"Bo\", 3000), printed", "Bo earns 3000", () -> bo == null ? "(no constructor Employee(String, int))" : bo.toString());
Check.check("Manager is a subclass of Employee", true, () -> ana instanceof Employee);
Check.check("new Manager(\"Ana\", 5000, 1000).pay()", 6000, () -> call.apply(ana, "pay"));
Check.check("new Manager(\"Ana\", 5000, 1000), printed", "Ana earns 6000 including a bonus of 1000", () -> ana == null ? "(no constructor Manager(String, int, int))" : ana.toString());
Check.check("new Manager(\"Raj\", 4000, 250), printed", "Raj earns 4250 including a bonus of 250", () -> raj == null ? "(no constructor Manager(String, int, int))" : raj.toString());
~~~
~~~solution
class Employee {
    protected final String name;
    protected final int salary;

    Employee(String name, int salary) {
        this.name = name;
        this.salary = salary;
    }

    int pay() {
        return salary;
    }

    @Override
    public String toString() {
        return name + " earns " + pay();
    }
}

class Manager extends Employee {
    private final int bonus;

    Manager(String name, int salary, int bonus) {
        super(name, salary);
        this.bonus = bonus;
    }

    @Override
    int pay() {
        return super.pay() + bonus;
    }

    @Override
    public String toString() {
        return super.toString() + " including a bonus of " + bonus;
    }
}
~~~
```

## Recap

- `class Dog extends Animal` makes `Dog` a subclass: it inherits `Animal`'s fields and methods and can add its own. `private` members stay hidden from the subclass; `protected` ones do not.
- A subclass constructor starts with `super(...)`, which runs the parent's constructor. Leave it out and Java inserts `super()`, which fails if the parent has no constructor without arguments.
- Overriding replaces an inherited method. Put `@Override` on it so a misspelt name is a compile error. `super.method()` calls the parent's version.
- Every class extends `Object`, which gives `toString()`, `equals` and `hashCode()`. `println(x)` calls `x.toString()`; override it (as `public`) to print something useful.
- A class has one parent, but chains are fine. Java looks for a method in the object's class first, then upward.
