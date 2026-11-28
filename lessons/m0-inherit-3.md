# Polymorphism: compile-time and run-time types

```video
jhDUxynEQRI | Polymorphism · Coding with John · 7 min
```

By the end of this lesson you can name a variable's compile-time type and its object's runtime type, write one loop that works for many kinds of object, and predict which method Java picks: for an override, the object decides; for an overload, the declared types decide.

## Step 1: Two types for one variable

The last two lessons used lines like `Shape s = new Rectangle(2, 3);` and `List<String> x = new ArrayList<>();`. A variable of a parent type (or an interface type) may hold an object of any **Java subtype**: a class that extends it or implements it, directly or through its parents. (This is Tutorial 6's term. Module 2 uses the plain word "subtype" for something stricter, so the course keeps the two words apart.) So with the classes from lesson 1 of this unit, `Animal a = new Dog("Rex");` is allowed, because a `Dog` is an `Animal`.

That line involves two types, and they have names. From Tutorial 4:

- The **compile-time type** of the variable `a` is the type written in its declaration: `Animal`. The compiler reads it from the code, before the program runs, and it never changes.
- The **runtime type** of the object is the class it was made from with `new`: `Dog`. It is fixed when the object is made.

```java
Animal a = new Dog("Rex");   // a: compile-time type Animal.  The object: runtime type Dog
Object o = a;                // o: compile-time type Object.  The same object, still a Dog
a = new Cat("Tom");          // a is still declared Animal; it now points at a Cat
```

Every class extends `Object`, so an `Object` variable can hold any object at all. That is what Unit 3, lesson "Generics", meant when its box held an `Object`.

```quiz
From Tutorial 4. `DNA` is a class with a constructor `DNA(String sequence)`. What is the runtime type of the object created in line 2?

~~~java
DNA d1 = new DNA("TAG");
Object d2 = new DNA("TAG");
~~~

- [x] A. DNA
- [ ] B. Object :: `Object` is the compile-time type of the variable `d2`. The object itself was made with `new DNA(...)`.
- [ ] C. String :: `"TAG"` is a `String`, but it is only the argument. The object made is a `DNA`.
- [ ] D. All of the above :: An object has exactly one runtime type: the class named after `new`.
- [ ] E. None of the above :: The runtime type is the class used to create the object, and that is listed.

> The runtime type comes from the constructor used to make the object: `new DNA("TAG")` makes a `DNA`. Storing it in an `Object` variable does not change the object. It only changes what the compiler knows about it: `d2`'s compile-time type is `Object`.
```

Different calls can hand back different runtime types under one compile-time type. A method whose return type is `Animal` may return a `Dog` one time and a `Cat` the next.

```code
mode: class
title: Adopt a pet
hint: Compare `kind` with `.equals`, as for any `String`: `if (kind.equals("dog")) { ... }`.
hint: The return type stays `Animal` for all three branches. A `Dog` and a `Cat` are both `Animal`s, so a `return new Dog(...)` fits.
hint: `if (kind.equals("dog")) { return new Dog(name); }`, the same for `"cat"`, and at the end `return new Animal(name);`.
`Animal`, `Dog` and `Cat` are written for you. Write `static Animal adopt(String kind, String name)` in `Shelter`. It returns a new `Dog` when `kind` is `"dog"`, a new `Cat` when it is `"cat"`, and a plain `Animal` otherwise, each with the given name.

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

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    @Override
    String describe() {
        return name + " barks";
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

class Shelter {
    static Animal adopt(String kind, String name) {
        return new Animal(name);
    }
}
~~~
~~~check
Check.check("runtime type of adopt(\"dog\", \"Rex\")", "Dog", () -> Shelter.adopt("dog", "Rex").getClass().getSimpleName());
Check.check("runtime type of adopt(\"cat\", \"Tom\")", "Cat", () -> Shelter.adopt("cat", "Tom").getClass().getSimpleName());
Check.check("runtime type of adopt(\"owl\", \"Hoot\")", "Animal", () -> Shelter.adopt("owl", "Hoot").getClass().getSimpleName());
Check.check("adopt(\"dog\", \"Rex\").describe()", "Rex barks", () -> Shelter.adopt("dog", "Rex").describe());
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

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    @Override
    String describe() {
        return name + " barks";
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

class Shelter {
    static Animal adopt(String kind, String name) {
        if (kind.equals("dog")) {
            return new Dog(name);
        }
        if (kind.equals("cat")) {
            return new Cat(name);
        }
        return new Animal(name);
    }
}
~~~
```

## Step 2: The object decides which version runs

When you call an overridden method through a variable, which version runs? The **object's** version, picked while the program runs, from the object's runtime type. This is called **dynamic dispatch**. The compile-time type of the variable plays no part in that choice.

That is what lets one piece of code handle many kinds of object. Tutorial 6 defines **polymorphism** as the ability to use objects of different types through a common type, while each object behaves in its own way:

```java
List<Shape> shapes = List.of(new Rectangle(2, 3), new Circle(1), new Rectangle(1, 1));
double total = 0;
for (Shape s : shapes) {
    total += s.area();      // Rectangle's area() for two of them, Circle's for one
}
```

(`Circle` is one more class that implements `Shape`, with a radius.) The loop never mentions `Rectangle` or `Circle`. If someone writes a `Triangle` class next year that implements `Shape`, this loop works for it unchanged. (The Course practice lesson of this unit has Tutorial 6's version of this idea, with points.)

`println` works the same way. Unit 1, lesson "Static methods", said there is one `println` for each type. One of them takes an `Object`, and that is the one used for your own classes. It calls `toString()` on the object, so each object's own `toString()` runs:

```quiz
`Point` is the class from lesson 1 of this unit, with its `toString()` that prints `(x, y)`. `Box` is a class with no `toString()` of its own. What does this print?

~~~java
Object[] things = { new Point(1, 2), "hi", List.of(3, 4), new Box(5) };
for (Object t : things) {
    System.out.println(t);
}
~~~

- [ ] `Object@...` four times :: The array's type is `Object[]`, but that is only the compile-time type. Each `toString()` call runs the version of the object's own class.
- [x] `(1, 2)`, then `hi`, then `[3, 4]`, then something like `Box@1b6d3586`
- [ ] `(1, 2)`, then `hi`, then `[3, 4]`, then `5` :: `Box` never overrode `toString()`, so the search goes up to `Object`'s version: the class name, `@` and a code.
- [ ] It does not compile: `println` cannot take an `Object`. :: `println` takes any `Object`. That is exactly how it can print everything.

> `println(t)` calls `t.toString()`, and dynamic dispatch picks each object's own version: `Point`'s, `String`'s (the text itself), the list's (its elements in brackets). `Box` has none, so `Object`'s runs.
```

```code
mode: class
title: Count the legs
hint: Loop over the list with `for (Animal a : animals)`, and add up as you go.
hint: Do not check what kind each animal is. Call `a.legs()`: each object runs its own version.
hint: `int total = 0; for (Animal a : animals) { total += a.legs(); } return total;`
The classes are written for you. An `Animal` has 4 legs, but `Bird` and `Snake` override `legs()`. Write `static int totalLegs(List<Animal> animals)` in `Zoo`. It returns the total number of legs of all the animals in the list.

For example, a dog, a bird and a snake have `4 + 2 + 0 = 6` legs.

~~~starter
import java.util.*;

class Animal {
    int legs() {
        return 4;
    }
}

class Dog extends Animal {
}

class Bird extends Animal {
    @Override
    int legs() {
        return 2;
    }
}

class Snake extends Animal {
    @Override
    int legs() {
        return 0;
    }
}

class Zoo {
    static int totalLegs(List<Animal> animals) {
        return 0;
    }
}
~~~
~~~check
import java.util.*;
Check.check("totalLegs([Dog, Bird, Snake])", 6, () -> Zoo.totalLegs(List.of(new Dog(), new Bird(), new Snake())));
Check.check("totalLegs([Bird, Bird, Animal])", 8, () -> Zoo.totalLegs(List.of(new Bird(), new Bird(), new Animal())));
Check.check("totalLegs([])", 0, () -> Zoo.totalLegs(List.of()));
~~~
~~~solution
import java.util.*;

class Animal {
    int legs() {
        return 4;
    }
}

class Dog extends Animal {
}

class Bird extends Animal {
    @Override
    int legs() {
        return 2;
    }
}

class Snake extends Animal {
    @Override
    int legs() {
        return 0;
    }
}

class Zoo {
    static int totalLegs(List<Animal> animals) {
        int total = 0;
        for (Animal a : animals) {
            total += a.legs();
        }
        return total;
    }
}
~~~
```

```code
mode: class
title: The biggest shape
hint: Keep the biggest shape seen so far in a variable of type `Shape`, starting with the first element. Its compile-time type `Shape` lets it hold a `Rect` or a `Circle`.
hint: Loop over every shape and compare areas: each `area()` call runs that object's own version. Return the shape object itself, not its area.
hint: `Shape best = shapes.get(0);`, then in the loop `if (s.area() > best.area()) { best = s; }`, then `return best;`.
`Shape`, `Rect` and `Circle` are written for you. Write `static Shape largest(List<Shape> shapes)` in `Shapes`. It returns the shape with the biggest area. You can assume the list is not empty and has no ties.

For example, among a 2 by 3 rectangle (area 6) and a circle of radius 2 (area about 12.6), the circle is the largest.

~~~starter
import java.util.*;

interface Shape {
    double area();
    String name();
}

class Rect implements Shape {
    private final double width;
    private final double height;

    Rect(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public String name() {
        return "rect " + width + "x" + height;
    }
}

class Circle implements Shape {
    private final double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public String name() {
        return "circle " + radius;
    }
}

class Shapes {
    static Shape largest(List<Shape> shapes) {
        return shapes.get(0);
    }
}
~~~
~~~check
import java.util.*;
Check.check("largest([rect 2x3, circle 2]).name()", "circle 2.0", () -> Shapes.largest(List.of(new Rect(2, 3), new Circle(2))).name());
Check.check("largest([circle 1, rect 4x1, rect 1x1]).name()", "rect 4.0x1.0", () -> Shapes.largest(List.of(new Circle(1), new Rect(4, 1), new Rect(1, 1))).name());
Check.check("largest([circle 1, rect 1x1, rect 2x2, circle 0.5]).name()", "rect 2.0x2.0", () -> Shapes.largest(List.of(new Circle(1), new Rect(1, 1), new Rect(2, 2), new Circle(0.5))).name());
~~~
~~~solution
import java.util.*;

interface Shape {
    double area();
    String name();
}

class Rect implements Shape {
    private final double width;
    private final double height;

    Rect(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public String name() {
        return "rect " + width + "x" + height;
    }
}

class Circle implements Shape {
    private final double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public String name() {
        return "circle " + radius;
    }
}

class Shapes {
    static Shape largest(List<Shape> shapes) {
        Shape best = shapes.get(0);
        for (Shape s : shapes) {
            if (s.area() > best.area()) {
                best = s;
            }
        }
        return best;
    }
}
~~~
```

## Step 3: The declared type decides what you may call

Which methods may you call on a variable? The compiler decides that, before the program runs. All it knows is the variable's compile-time type, so it lets you call only the methods that type has.

```java
Animal a = new Dog("Rex");
a.describe();    // compiles: Animal has describe(). At run time, Dog's version runs.
a.fetch();       // does NOT compile: "cannot find symbol". Animal has no fetch(),
                 // even though this particular object is a Dog.
```

Tutorial 6 shows the same thing with points. `Point` is an interface that lists `getX()` and `getY()`. The class `PolarPoint` implements it and adds one more method, `getAngle()`:

```java
PolarPoint pp = new PolarPoint(5, .245);
Point p = new PolarPoint(5, .245);
pp.getAngle();   // okay: PolarPoint has getAngle()
p.getAngle();    // compilation error: the Point interface does not list getAngle()
```

Together with Step 2, this gives the rule for the whole lesson:

**The compile-time type decides what you may call. The runtime type decides which version runs.**

If you need `fetch()`, keep the object in a variable whose compile-time type has it: `Dog d = new Dog("Rex");`. The next lesson shows a second way, casting.

```quiz
From Tutorial 4. `DNA` has a method `sequence()` and overrides `toString()`. Will this code compile?

~~~java
Object d2 = new DNA("TAG");
System.out.println(d2.sequence());
System.out.println(d2.toString());
~~~

- [ ] A. Yes :: The object is a `DNA`, but the compiler only knows `d2` as an `Object`, and `Object` has no `sequence()`.
- [x] B. No, because sequence() is called on an Object reference and not a DNA reference
- [ ] C. No, for another reason :: Line 3 is fine: `Object` has `toString()`. The only problem is line 2.

> The compiler checks each call against the compile-time type, `Object`. `Object` has `toString()`, so line 3 is allowed, and when it runs, `DNA`'s own `toString()` is used. `Object` has no `sequence()`, so line 2 does not compile, whatever the object really is.
```

```code
mode: class
title: Fix the trick
hint: Press Check and read the error: "cannot find symbol ... method fetch()". The compiler is looking at the declared type of `a`.
hint: `Animal` has no `fetch()`. Which declared type does have it?
hint: Declare the variable as a `Dog`: `Dog a = new Dog(name);`.
`showOff` does not compile. Fix it by changing only the line that declares `a`. Do not change the classes: one check makes sure `Animal` still has no `fetch()`.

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

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    String fetch() {
        return name + " fetches the ball";
    }
}

class Shelter {
    static String showOff(String name) {
        Animal a = new Dog(name);
        return a.fetch();
    }
}
~~~
~~~check
Check.check("Shelter.showOff(\"Rex\")", "Rex fetches the ball", () -> Shelter.showOff("Rex"));
Check.check("Shelter.showOff(\"Fido\")", "Fido fetches the ball", () -> Shelter.showOff("Fido"));
Check.check("Animal still has no fetch()", false, () -> java.util.Arrays.stream(Animal.class.getDeclaredMethods()).anyMatch(m -> m.getName().equals("fetch")));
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

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    String fetch() {
        return name + " fetches the ball";
    }
}

class Shelter {
    static String showOff(String name) {
        Dog a = new Dog(name);
        return a.fetch();
    }
}
~~~
```

## Step 4: Overloading: same name, different parameters

**Overloading** means two or more methods with the **same name** but **different parameter types** (or a different number of parameters). You have used it already: `Math.max(3, 9)` and `Math.max(2.5, 1.0)` call two different `max` methods, one for `int`s and one for `double`s. Java tells them apart by the arguments.

```java
static String twice(int n)    { return "" + (n * 2); }
static String twice(String s) { return s + s; }

twice(4)      // "8":    the int version
twice("ab")   // "abab": the String version
```

Do not mix it up with **overriding** (lesson 1 of this unit): the same name **and** the same parameter types, written again in a subclass to replace the parent's version. Change the parameters, and you have not replaced anything. You have added a second method next to the inherited one.

```code
title: Two overloads
hint: Two methods may share a name as long as their parameter types differ, like the two `twice` methods above.
hint: Keep the `int` one and fix its body. Then add a second `static String label(...)` whose parameter is a `boolean`.
hint: `static String label(int n) { return "number " + n; }` and `static String label(boolean b) { return "flag " + b; }`.
Write two overloads of `label`, both `static`, like the starter:

- `static String label(int n)` returns `number ` followed by `n`. For example, `label(7)` is `"number 7"`.
- `static String label(boolean b)` returns `flag ` followed by `b`. For example, `label(true)` is `"flag true"`.

The starter has only the `int` version, and it is wrong.

~~~starter
static String label(int n) {
    return "";
}
~~~
~~~check
Check.check("label(7)", "number 7", () -> label(7));
Check.check("label(-2)", "number -2", () -> label(-2));
Check.check("label(true)", "flag true", () -> { try { return Main.class.getDeclaredMethod("label", boolean.class).invoke(null, true); } catch (NoSuchMethodException e) { return "(no label(boolean) method)"; } catch (Exception e) { return "error: " + e.getCause(); } });
Check.check("label(false)", "flag false", () -> { try { return Main.class.getDeclaredMethod("label", boolean.class).invoke(null, false); } catch (NoSuchMethodException e) { return "(no label(boolean) method)"; } catch (Exception e) { return "error: " + e.getCause(); } });
~~~
~~~solution
static String label(int n) {
    return "number " + n;
}

static String label(boolean b) {
    return "flag " + b;
}
~~~
```

```quiz
`Animal` has the method `String describe()`. Which of these, written inside `class Dog extends Animal`, **override** it? Select all.

- [x] `String describe() { return name + " barks"; }`
- [ ] `String describe(String mood) { return name + " barks " + mood; }` :: The parameters differ, so this is an overload. A `Dog` now has two `describe` methods, and `describe()` with no argument still runs `Animal`'s.
- [ ] `String descrbe() { return name + " barks"; }` :: A different name (one letter is missing) is a brand-new method. It neither overrides nor overloads `describe`.
- [x] `@Override String describe() { return "Woof"; }`

> An override has the same name and the same parameter types as the parent's method. What the body does does not matter. `describe(String mood)` keeps the name but changes the parameters, so it overloads instead: it sits next to the inherited `describe()` and replaces nothing.
```

## Step 5: Overloads are picked from the declared types

Here is the key difference. Java picks an **overload** when the program **compiles**, from the **compile-time types** of the arguments. It picks an **override** when the program **runs**, from the runtime type of the object.

```java
static String kind(Animal a) { return "some animal"; }
static String kind(Dog d)    { return "a dog"; }

Dog d = new Dog("Rex");
Animal a = d;              // the same Dog object
kind(d)     // "a dog":       d's compile-time type is Dog
kind(a)     // "some animal": a's compile-time type is Animal, so kind(Animal) was chosen
```

Tutorial 4 shows how this bites. Its `Duration` class wanted its own `equals`, but its author wrote `equals(Duration d)`:

```java
class Duration {
    private final int min;
    private final int sec;

    Duration(int min, int sec) { this.min = min; this.sec = sec; }

    public boolean equals(Duration d) {
        return d.min == min && d.sec == sec;
    }
}
```

That does not override `Object`'s `equals(Object o)`, because the parameter type differs. It **overloads** it. Now `Duration` has two `equals` methods: its own, and the one inherited from `Object`, which asks "same object?". The compile-time types decide which one a call uses.

With both variables declared `Duration`, the overload works as its author hoped:

```java
Duration d1 = new Duration(10, 5);
Duration d2 = new Duration(10, 5);
System.out.println(d1.equals(d2));   // true: d2 is declared Duration, so equals(Duration d) is the closest fit
```

```quiz
From Tutorial 4. Now the variables are declared `Object`. Does line 3 print true or false?

~~~java
Object o1 = new Duration(10, 5);
Object o2 = new Duration(10, 5);
System.out.println(o1.equals(o2));
~~~

- [ ] A. true :: The objects are `Duration`s, but the overload is chosen when the program compiles, and the compiler only sees `Object`s. `Object` has one `equals`, `equals(Object o)`, so that is the one chosen. `Duration` never overrode it.
- [x] B. false

> The compiler sees `o1.equals(o2)` with both declared `Object`. `Object` only has `equals(Object o)`, so that method is chosen. At run time Java looks for an **override** of `equals(Object o)` in `Duration`, finds none (its `equals(Duration d)` is a different method), and runs `Object`'s version: "same object?". These are two objects, so `false`. Tutorial 4 sums it up: "We did not override the equals method of the Object class — we overloaded it!" The fix is to override `equals(Object o)` itself; Module 2 shows how.
```

```code
title: Predict the calls
hint: For `kind(...)`, look only at how the argument's variable is **declared**. That is an overload, picked when the program compiles.
hint: For `.sound()`, look at the object that was made with `new`. That is an override, picked when the program runs.
hint: `a` is declared `Animal` but holds a `Dog`. So `kind(a)` uses `kind(Animal)`, and `a.sound()` uses `Dog`'s `sound()`.
Read the code below. It is only for reading: you do not paste it anywhere. Then write `static String[] predict()` that returns your five answers, in order. Each answer is the exact text the line returns, without the quotes: for example `animal` or `woof`. The checks only say right or wrong for each line, so think before you press Check.

~~~java
class Animal { String sound() { return "..."; } }
class Dog extends Animal { @Override String sound() { return "woof"; } }

static String kind(Animal x) { return "animal"; }
static String kind(Dog x)    { return "dog"; }

Animal a = new Dog();
Dog d = new Dog();
Animal b = new Animal();

kind(a)      // line 1
kind(d)      // line 2
kind(b)      // line 3
a.sound()    // line 4
b.sound()    // line 5
~~~

~~~starter
static String[] predict() {
    return new String[]{"?", "?", "?", "?", "?"};
}
~~~
~~~check
String[] truth = {"animal", "dog", "animal", "woof", "..."};
String[] p = predict();
for (int i = 0; i < 5; i++) {
    int k = i;
    Check.check("line " + (k + 1) + " predicted correctly", true, () -> p != null && p.length > k && p[k] != null && truth[k].equals(p[k].trim()));
}
~~~
~~~solution
static String[] predict() {
    return new String[]{"animal", "dog", "animal", "woof", "..."};
}
~~~
```

## Step 6: Put it together: a shape hierarchy

One more tool for this task. A constructor should refuse bad arguments. Unit 1, lesson "Strings and characters", used `throw new UnsupportedOperationException("TODO");` to stop a method with an error. `IllegalArgumentException` is the error that means "this argument is not allowed":

```java
Circle(double radius) {
    if (radius < 0) {
        throw new IllegalArgumentException("negative radius: " + radius);
    }
    this.radius = radius;
}
```

```quiz
In the exercise below, `Rectangle(width, height)` stores its two sides, its `area()` returns width times height, and its `name()` returns `"rectangle"`. `Square extends Rectangle`. Its constructor calls `super(side, side)`, and it overrides only `name()` (to return `"square"`). What does the last line print?

~~~java
Rectangle r = new Square(3);
System.out.println(r.name() + " " + r.area());
~~~

- [x] `square 9.0`
- [ ] `rectangle 9.0` :: `name()` is overridden in `Square`, and the object is a `Square`. The runtime type decides which version runs.
- [ ] `square 0.0` :: `super(side, side)` hands 3 and 3 to `Rectangle`, which stores them as the width and height. `Rectangle`'s `area()` uses them.
- [ ] It does not compile: `r` is a `Rectangle`. :: `name()` and `area()` are both in `Rectangle`, the compile-time type, so the calls are allowed.

> The compile-time type `Rectangle` has both methods, so the line compiles. At run time, the object is a `Square`. `Square` overrides `name()`, so `"square"`. It does not override `area()`, so `Rectangle`'s runs, using the width and height that `super(3, 3)` stored: `9.0`.
```

Now the exercise. The file `Shapes.java` holds an interface and three classes. They are written **inside** the class `Shapes`, as `static class Circle` and so on: a class inside another class. The next lesson explains why. For now, treat each one as a normal class. A few other words in the file can be ignored for now: `public` (the classes and methods can be used from any package), `final` and `private Shapes() { }` (no one may extend `Shapes` or make a `Shapes` object). The `/** ... */` comments describe each part: `@throws` names the exception a method throws, `requires:` says what the caller must make sure of, and `effects:` says what the method does.

Fill in every `TODO`:

- `Circle` and `Rectangle` implement `Shape`. Each constructor throws an `IllegalArgumentException` for a negative size. `name()` returns `"circle"` or `"rectangle"`.
- `Square extends Rectangle`. Reuse `Rectangle` through `super(side, side)`. Its name is `"square"`.
- `totalArea(shapes)` adds up the areas. `countNamed(shapes, name)` counts the shapes with that name. Neither may check which class a shape is: let each object answer for itself.

```exercise
title: A shape hierarchy
file: src/main/java/practice/basics/Shapes.java
smoke: practice.basics.ShapesSmokeTest
grade: practice.basics.ShapesGradeTest
solution: solutions/Shapes.java
```

## Recap

- A variable has a **compile-time type** (its declared type). The object it points at has a **runtime type** (the class after `new`). A variable may hold any Java subtype of its compile-time type.
- **The compile-time type decides what you may call. The runtime type decides which version runs.** `a.fetch()` does not compile on an `Animal` variable, even if the object is a `Dog`.
- **Dynamic dispatch** picks an overridden method from the runtime type, while the program runs. That gives **polymorphism**: one loop over `List<Shape>` works for every kind of shape.
- **Overloading** is the same name with different parameter types. Java picks the overload at compile time, from the arguments' compile-time types. `equals(Duration d)` overloads `equals(Object o)`; it does not override it.
