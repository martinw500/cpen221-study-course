# Inheritance and interfaces

Java lets you describe what several classes have in common, and then write code that works with all of them at once. A method that takes a `Shape` can be given a circle, a rectangle, or a shape someone invents next year. That is the idea behind ADTs and subtypes in Module 2, and behind recursive datatypes in Module 3, so this lesson gives you the Java tools first.

**By the end of this lesson you can:**

- write a subclass with `extends`, call the parent with `super`, and override methods
- explain abstract classes and interfaces, and when to use each
- use polymorphism: call one method on many kinds of object
- predict what upcasting, downcasting and `instanceof` do
- read inner and anonymous classes

```video
Qb_NUn0TSAU | The super keyword · Coding with John · 12 min
HvPlEJ3LHgE | Abstract classes and methods · Coding with John · 7 min
GhslBwrRsnw | Interfaces · Bro Code · 8 min
jhDUxynEQRI | Polymorphism · Coding with John · 7 min
HpuH7n9VOYk | Upcasting and downcasting · Coding with John · 10 min
BwkmIXjWWJc | Inner classes · Coding with John · 8 min
```

## 1. extends and super

A **subclass** gets every field and method of its **superclass** (parent), and can add more:

```java
public class Animal {
    protected final String name;          // protected: visible to subclasses too

    public Animal(String name) { this.name = name; }

    public String describe() { return name + " makes a sound"; }
}

public class Dog extends Animal {
    public Dog(String name) {
        super(name);                       // call the parent's constructor: must be the first line
    }

    @Override
    public String describe() {             // replaces the parent's version for Dogs
        return name + " barks";
    }

    public String fetch() { return name + " fetches"; }   // a new method only Dogs have
}
```

- `super(...)` calls the parent's constructor. If you leave it out, Java calls `super()` with no arguments, which fails to compile when the parent has no such constructor.
- `super.describe()` would call the parent's version from inside the subclass.
- `@Override` asks the compiler to check that you really are overriding a parent method. Always use it.
- A class can extend only **one** class. Every class without `extends` secretly extends `Object`, which is where `toString`, `equals` and `hashCode` come from.

```quiz
`Puppy extends Dog`, and its constructor is `public Puppy(String name) { }` (empty body). What happens?
- [ ] It compiles; the name is set to null
- [x] It does not compile, because Java calls `super()` and `Dog` has no constructor with no arguments
- [ ] It compiles; Java passes `name` to `Dog` automatically
> When you do not write `super(...)`, Java inserts `super()` for you. `Dog` only has `Dog(String name)`, so there is no matching constructor. Fix: `super(name);` as the first line.
```

## 2. Abstract classes

Sometimes the parent is only an idea, and makes no sense on its own. Mark it `abstract`:

```java
public abstract class Shape {
    public abstract double area();         // no body: every subclass MUST provide one

    public String summary() {              // a normal method can use the abstract one
        return "area " + area();
    }
}

public class Circle extends Shape {
    private final double r;
    public Circle(double r) { this.r = r; }
    @Override public double area() { return Math.PI * r * r; }
}
```

- You cannot write `new Shape()`. You can only create concrete subclasses.
- A non-abstract subclass that forgets to implement `area()` does not compile.
- An abstract class can still have fields, constructors and normal methods.

## 3. Interfaces

An **interface** lists methods that a class promises to provide, with no fields:

```java
public interface Shape {
    double area();                         // automatically public and abstract
    String name();

    default String summary() {             // a default method has a body that classes inherit
        return name() + " with area " + area();
    }
}

public class Square implements Shape {
    private final double side;
    public Square(double side) { this.side = side; }
    public double area() { return side * side; }
    public String name() { return "square"; }
}
```

A class can `implement` **many** interfaces but `extend` only one class.

| | Abstract class | Interface |
| --- | --- | --- |
| Fields (state) | yes | no (only constants) |
| Constructors | yes | no |
| A class can have | one parent class | many interfaces |
| Use it for | shared code and state for closely related classes | a role many unrelated classes can play |

In this course you will mostly use **interfaces** for ADTs and recursive datatypes (like `NumTree`, with classes `Nil` and `Branch`).

## 4. Polymorphism

A variable of a parent type can hold any subtype. When you call a method, the **actual object's** version runs:

```java
List<Shape> shapes = List.of(new Circle(1), new Square(2));
double total = 0;
for (Shape s : shapes) {
    total += s.area();        // Circle.area for the first, Square.area for the second
}
```

The loop does not know or care which kinds of shape exist. That is **polymorphism** ("many forms"). Java picks the method at run time, from the object's real class: **dynamic dispatch**.

```quiz
What does this print?

~~~java
Animal a = new Dog("Rex");
System.out.println(a.describe());
~~~
= Rex barks
> The variable's type is `Animal`, but the object is a `Dog`, and `Dog` overrides `describe`. The object decides which version runs.
```

## 5. Upcasting, downcasting and instanceof

Every `Dog` is an `Animal`, so going **up** is automatic (upcasting):

```java
Animal a = new Dog("Rex");     // fine, no cast needed
a.fetch();                     // does not compile: the compiler only knows a is an Animal
```

The variable's declared type decides which methods you are **allowed** to call. To call `fetch`, you must go **down** with a cast, and only if the object really is a `Dog`:

```java
if (a instanceof Dog d) {      // checks the type, and names it d if it matches
    d.fetch();
}

Animal c = new Animal("Tom");
Dog bad = (Dog) c;             // compiles, but throws ClassCastException when it runs
```

```quiz
`Cat extends Animal`, and `Dog extends Animal`. Which lines compile **and** run without an exception? Select all.

~~~java
Animal a = new Cat("Tom");
~~~
- [x] `Object o = a;`
- [ ] `Dog d = (Dog) a;`
- [x] `Cat c = (Cat) a;`
- [ ] `Cat c = a;`
> Going up to `Object` is always fine. `(Dog) a` compiles (an `Animal` might be a `Dog`), but the object is a `Cat`, so it throws `ClassCastException`. `(Cat) a` is correct. `Cat c = a;` does not compile: going down needs an explicit cast.
```

## 6. Inner and anonymous classes

A class can be declared inside another class. A `static` nested class is just a class that lives inside another for organisation:

```java
public class Shapes {
    public static final class Circle implements Shape { ... }   // used as Shapes.Circle
}
```

An **anonymous class** creates a one-off implementation of an interface right where you need it:

```java
Comparator<String> byLength = new Comparator<String>() {
    @Override
    public int compare(String a, String b) { return a.length() - b.length(); }
};
```

When the interface has just one method, a **lambda** does the same thing in one line: `(a, b) -> a.length() - b.length()`. You will meet lambdas properly in Module 3.

```quiz
Which statements are true? Select all.
- [x] A class can implement several interfaces
- [ ] A class can extend several classes
- [x] You cannot write `new` on an abstract class
- [x] A variable's declared type decides which methods you may call on it
- [ ] A variable's declared type decides which version of an overridden method runs
> Java allows many interfaces but one parent class. Abstract classes cannot be created directly. The declared type controls what the compiler allows; the object's real class controls which overridden version runs.
```

## Recap

- `extends` makes a subclass. `super(...)` calls the parent constructor (first line). `@Override` checks that you really override.
- An **abstract** class cannot be created and can leave methods for subclasses to fill in.
- An **interface** lists methods a class promises to provide. A class can implement many interfaces but extend one class.
- **Polymorphism**: one call, `s.area()`, runs the right version for each object, chosen at run time.
- The declared type decides what you may call. Casting down needs `(Type)`, and throws `ClassCastException` if the object is not that type. Check with `instanceof` first.
- Anonymous classes create one-off implementations; lambdas are the short form for one-method interfaces.

## Your turn

Implement a small shape hierarchy behind one interface, then two methods that work on any list of shapes without knowing which kinds are in it.

```exercise
title: A shape hierarchy
file: src/main/java/practice/basics/Shapes.java
smoke: practice.basics.ShapesSmokeTest
grade: practice.basics.ShapesGradeTest
solution: solutions/Shapes.java
```
