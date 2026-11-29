# Generics and subtyping

```video
HHKRo_UkHW0 | Java Generics III - Wildcards · nipafx · 14 min
```

By the end of this lesson you can explain, with the Liskov substitution principle, why a `List<Dog>` is not a `List<Animal>`, predict when an array store throws `ArrayStoreException`, and write methods that accept a list of any subtype with `?` and `? extends`.

## Step 1: Why a List<Dog> is not a List<Animal>

Module 0 (lesson "Casting, instanceof, and one-off classes") showed that Java refuses `List<Animal> zoo = dogs;` when `dogs` is a `List<Dog>`. Now you can say why in LSP terms.

A `List<Animal>` makes a promise: `add(a)` works for **any** `Animal` `a`, and afterwards `a` is in the list. A list of dogs can't keep that promise for a `Cat`, because it also promises that everything inside is a `Dog`. To stay a list of dogs, it would have to refuse the cat: it would ask more than `List<Animal>` does. So `List<Dog>` is not a true subtype of `List<Animal>`.

The other way fails too. A `List<Dog>` promises that `get(0)` returns a `Dog`, and a `List<Animal>` can't promise that. So there is no subtype relation either way, even though `Dog` is a subtype of `Animal`. Generic types are called **invariant**: `List<A>` and `List<B>` are unrelated unless `A` and `B` are the same type.

```quiz
From Lecture 11. Is this legal code? Java rejects one line. Which one?

~~~java
List<String> ls = new ArrayList<String>();   // 1
List<Object> lo = ls;                         // 2
lo.add(new Object());                         // 3
String s = ls.get(0);                         // 4
~~~

- [ ] Line 1 :: Making a list of strings is fine.
- [x] Line 2
- [ ] Line 3 :: If line 2 were allowed, line 3 would look fine: adding an `Object` to a `List<Object>` is what that type promises. That is exactly why line 2 must go.
- [ ] Line 4 :: `ls` is a `List<String>`, so `get` returns a `String` and the assignment is fine on its own. The trouble would only appear here if line 2 had been allowed.

> The lecture's trick: assume line 2 is legal and see what happens. Line 3 adds a plain `Object` through `lo`. But `lo` and `ls` point at the same list, so line 4 would take that `Object` out as a `String`. Java stops the chain at line 2, at compile time: `List<String>` is not a subtype of `List<Object>`.
```

The fix you saw in Module 0 still works, and now you know why: a **new** `List<Animal>` is a real list of animals. Adding a bird to it keeps every promise, and the list of dogs never sees the bird.

```code
mode: class
title: A dog party with a guest
hint: Press Check and read the error: a `List<Dog>` cannot be converted to a `List<Animal>`.
hint: Make a new `List<Animal>` that starts with the same dogs: `new ArrayList<>(dogs)`. Then add the guest to that new list.
hint: `List<Animal> all = new ArrayList<>(dogs); all.add(guest); return Zoo.totalLegs(all);`
Write `static int legsWithGuest(List<Dog> dogs, Animal guest)` in `Zoo`. It returns the total legs of all the dogs plus the guest, using `totalLegs`. It must not change `dogs`. Do not change `totalLegs`.

~~~starter
import java.util.*;

class Animal { int legs() { return 4; } }
class Dog extends Animal { }
class Bird extends Animal { @Override int legs() { return 2; } }

class Zoo {
    static int totalLegs(List<Animal> animals) {
        int total = 0;
        for (Animal a : animals) total += a.legs();
        return total;
    }

    static int legsWithGuest(List<Dog> dogs, Animal guest) {
        List<Animal> all = dogs;
        all.add(guest);
        return totalLegs(all);
    }
}
~~~
~~~check
import java.util.*;
List<Dog> dogs = new ArrayList<>(List.of(new Dog(), new Dog()));
Check.check("legsWithGuest([Dog, Dog], a Bird)", 10, () -> Zoo.legsWithGuest(dogs, new Bird()));
Check.check("dogs.size() afterwards (unchanged)", 2, () -> dogs.size());
Check.check("legsWithGuest([], a Bird)", 2, () -> Zoo.legsWithGuest(new ArrayList<>(), new Bird()));
Check.check("legsWithGuest([Dog, Dog, Dog], a Dog)", 16, () -> Zoo.legsWithGuest(new ArrayList<>(List.of(new Dog(), new Dog(), new Dog())), new Dog()));
~~~
~~~solution
import java.util.*;

class Animal { int legs() { return 4; } }
class Dog extends Animal { }
class Bird extends Animal { @Override int legs() { return 2; } }

class Zoo {
    static int totalLegs(List<Animal> animals) {
        int total = 0;
        for (Animal a : animals) total += a.legs();
        return total;
    }

    static int legsWithGuest(List<Dog> dogs, Animal guest) {
        List<Animal> all = new ArrayList<>(dogs);
        all.add(guest);
        return totalLegs(all);
    }
}
~~~
```

## Step 2: Arrays made the other choice

Arrays follow a different rule. For arrays, Java says `Dog[]` **is** a subtype of `Animal[]`. Arrays are **covariant**: the array type follows its element type. So this compiles:

```java
Animal[] pets = new Dog[2];   // compiles: a Dog[] is an Animal[]
pets[0] = new Dog();          // fine
pets[1] = new Cat();          // compiles, then throws ArrayStoreException
```

It is the same hole as Step 1. An `Animal[]` promises you can store any animal, and an array of dogs can't keep that promise. So `Dog[]` is a Java subtype of `Animal[]`, but not a true subtype. Java plugs the hole at **run time** instead: every array remembers its real element type (here `Dog`, from `new Dog[2]`), and every store into it is checked. A store that doesn't fit throws `ArrayStoreException`.

The lecture puts the two side by side. Arrays: compiles, then throws. Generics: does not compile. Same unsoundness, caught earlier.

```quiz
From Lecture 11. Does subtyping carry over to containers? Which of these is a true subtype? Select all.

- [x] `String` is a true subtype of `Object`.
- [ ] `String[]` is a true subtype of `Object[]`. :: Java does treat it as a subtype (arrays are covariant), but an `Object[]` promises it can store any object, and a `String[]` can't. That is why stores are checked at run time.
- [ ] `List<String>` is a true subtype of `List<Object>`. :: A `List<Object>` promises `add(any object)`, which a list of strings can't keep. Java agrees: it is not even a Java subtype.

> Only the first. A `String` keeps every promise an `Object` makes. A container of strings does not keep every promise a container of objects makes, because the bigger container promises you can **put** any object in. Java rejects the list version at compile time and lets the array version through, checking each store as the program runs.
```

```code
title: Try a store
hint: Put `slots[0] = x;` inside a `try` block, and return `"stored"` after it.
hint: Catch `ArrayStoreException` and return its name as a `String`.
hint: `try { slots[0] = x; return "stored"; } catch (ArrayStoreException e) { return "ArrayStoreException"; }`
Write `static String tryStore(Object[] slots, Object x)`. It stores `x` in `slots[0]` and returns `"stored"`. If the store throws an `ArrayStoreException`, it returns `"ArrayStoreException"` instead.

The array passed in may really be a `String[]` or an `Integer[]`, even though the parameter type is `Object[]`.

~~~starter
static String tryStore(Object[] slots, Object x) {
    slots[0] = x;
    return "stored";
}
~~~
~~~check
Object[] names = new String[1];
Check.check("tryStore(new String[1], \"hi\")", "stored", () -> tryStore(names, "hi"));
Check.check("that String[] now holds \"hi\" in slot 0", "hi", () -> names[0]);
Check.check("tryStore(new String[1], 42)", "ArrayStoreException", () -> tryStore(new String[1], 42));
Check.check("tryStore(new Object[1], 42)", "stored", () -> tryStore(new Object[1], 42));
Check.check("tryStore(new Integer[2], 3.5)", "ArrayStoreException", () -> tryStore(new Integer[2], 3.5));
~~~
~~~solution
static String tryStore(Object[] slots, Object x) {
    try {
        slots[0] = x;
        return "stored";
    } catch (ArrayStoreException e) {
        return "ArrayStoreException";
    }
}
~~~
```

The parameter type `Object[]` never decided anything. What decided each store was the **real** array the caller made: `new String[1]` takes only strings.

```quiz
Which of these compile? Select all.

- [x] `Object[] objs = new String[1];`
- [x] `Object[] objs = new String[1]; objs[0] = Integer.valueOf(42);`
- [ ] `List<Object> lo = new ArrayList<String>();` :: Generic types are invariant: a list of strings is not a `List<Object>`, so this is a compile error.
- [ ] `Collection<Object> c = new ArrayList<String>();` :: Same rule with a different interface: `ArrayList<String>` is a `Collection<String>`, which is not a `Collection<Object>`.

> Arrays and generic lists do **not** follow the same rule. The two array lines compile, and the second one throws `ArrayStoreException` when it runs. The two generic lines don't compile at all, so the bad store can never happen.
```

## Step 3: A collection of anything: Collection<?>

Invariance has a cost. The lecture's example: a method that prints every element of a collection.

```java
static void printCollection(Collection<Object> c) {
    for (Object e : c) System.out.println(e);
}
printCollection(List.of("a", "b"));   // compile error: a List<String> is not a Collection<Object>
```

Printing only **reads** the elements, so any collection should do. The answer is a **wildcard**. `Collection<?>` means "a collection of some type, I don't know which". It accepts a `List<String>`, a `Set<Integer>`, a `List<Object>`, anything.

What can you do with it?

- **Read:** yes. Whatever the unknown type is, each element is at least an `Object`, so `for (Object e : c)` works.
- **Write:** no. `c.add("x")` is a compile error, because the unknown type might be `Integer`. (Only `null` fits every type.)

```java
static void printCollection(Collection<?> c) {
    for (Object e : c) System.out.println(e);   // reading is allowed
}
printCollection(List.of("a", "b"));   // fine
printCollection(Set.of(1, 2, 3));     // fine
```

```quiz
Inside `static void show(Collection<?> c)`, which lines compile? Select all.

- [x] `for (Object e : c) System.out.println(e);`
- [x] `int n = c.size();`
- [ ] `c.add("hello");` :: `c` could be a `Collection<Integer>`. Java can't know a `String` fits, so it refuses every `add` (except `add(null)`).
- [ ] `for (String s : c) System.out.println(s);` :: The elements are only known to be `Object`s. `c` might hold integers, so Java won't let you read them as strings.

> With `?` you know nothing about the element type except that it is some kind of `Object`. That is enough to read and to ask for the size. It is not enough to add, or to read the elements as anything more specific than `Object`.
```

```code
mode: class
title: Join anything
hint: Press Check: `joinNames` and `joinCounts` don't compile, because `joinAll` takes a `Collection<Object>`. Change only that parameter type.
hint: `Collection<?> c` accepts both. Then build the string with `for (Object e : c)`.
hint: Use `String out = ""; boolean first = true;` and in the loop: `if (!first) out += ", "; out += e; first = false;`. Return `out`.
Fix and finish `joinAll`. It returns the elements of `c`, in the order the loop visits them, joined by `", "`. For an empty collection it returns `""`. For example, a list of `"ann"` and `"bo"` gives `"ann, bo"`.

Do not change `joinNames` or `joinCounts`: they must compile as they are.

~~~starter
import java.util.*;

class Printer {
    static String joinAll(Collection<Object> c) {
        return "";
    }

    static String joinNames(List<String> names) {
        return joinAll(names);
    }

    static String joinCounts(Set<Integer> counts) {
        return joinAll(counts);
    }
}
~~~
~~~check
import java.util.*;
Check.check("joinNames([ann, bo])", "ann, bo", () -> Printer.joinNames(List.of("ann", "bo")));
Check.check("joinCounts(a TreeSet of 3, 1, 2)", "1, 2, 3", () -> Printer.joinCounts(new TreeSet<>(List.of(3, 1, 2))));
Check.check("joinAll(an empty list)", "", () -> Printer.joinAll(List.of()));
Check.check("joinAll(a List<Object> of 7, \"x\", 2.5)", "7, x, 2.5", () -> Printer.joinAll(new ArrayList<Object>(List.of(7, "x", 2.5))));
~~~
~~~solution
import java.util.*;

class Printer {
    static String joinAll(Collection<?> c) {
        String out = "";
        boolean first = true;
        for (Object e : c) {
            if (!first) out += ", ";
            out += e;
            first = false;
        }
        return out;
    }

    static String joinNames(List<String> names) {
        return joinAll(names);
    }

    static String joinCounts(Set<Integer> counts) {
        return joinAll(counts);
    }
}
~~~
```

## Step 4: A list of some kind of Shape: ? extends

`Collection<?>` is too weak when you need to **call** something on the elements. Say every shape has an `area()`:

```java
interface Shape { double area(); }
record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
record Square(double side) implements Shape { public double area() { return side * side; } }
```

(A record can implement an interface, like any class. Its interface methods must be `public`.)

A method taking `List<Shape>` can't accept a `List<Circle>` (invariance). A method taking `List<?>` sees only `Object`s, so it can't call `area()`. The lecture's answer is a **bounded wildcard**:

```java
static double sumAreas(List<? extends Shape> shapes) {   // a list of Shape, or of some subtype of Shape
    double total = 0;
    for (Shape s : shapes) total += s.area();           // reading as a Shape is allowed
    return total;
}
```

`List<? extends Shape>` accepts a `List<Shape>`, a `List<Circle>` or a `List<Square>`. Reading is safe: whatever the list really holds, each element is some kind of `Shape`. **Adding is still not allowed**, even adding a `Shape`: the list might really be a `List<Square>`, and `shapes.add(new Circle(1))` would sneak a circle into it. It is Step 1's hole again, and Java closes it at compile time.

```quiz
Inside `static void drawAll(List<? extends Shape> shapes)`, which lines compile? Select all.

- [x] `for (Shape s : shapes) System.out.println(s.area());`
- [x] `Shape first = shapes.get(0);`
- [ ] `shapes.add(new Circle(1));` :: `shapes` might be a `List<Square>`. `? extends` lets you read elements as `Shape`; it never lets you add, because Java can't know which subtype the list really holds.
- [ ] `Circle c = shapes.get(0);` :: The element is only known to be some `Shape`. In a `List<Square>` it is a `Square`, so Java won't let you treat it as a `Circle`.

> `? extends Shape` tells Java one thing: every element is a `Shape`. So reading an element as a `Shape` is safe, and so is calling `Shape` methods on it. Adding is not, and neither is reading an element as one particular subtype, because the real list could hold any kind of shape.
```

## Step 5: Put it together: total area

Two last methods, using everything in this lesson.

```code
mode: class
title: totalArea
hint: Press Check: `areaOfCircles` doesn't compile, because a `List<Circle>` is not a `List<Shape>`. Which wildcard accepts both and lets you read each element as a `Shape`?
hint: `static double totalArea(List<? extends Shape> shapes)`. In the body, add up `s.area()` for every shape.
hint: `double total = 0; for (Shape s : shapes) total += s.area(); return total;`
Write `totalArea` in `Shapes`. It returns the sum of the areas of the shapes in the list. Its parameter type is wrong in the starter: `areaOfCircles` and `areaOfSquares` must compile as they are, and the check also calls `totalArea` with a `List<Shape>`. Choose the parameter type yourself.

The check rounds your answer to 2 decimal places.

~~~starter
import java.util.*;

interface Shape { double area(); }
record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
record Square(double side) implements Shape { public double area() { return side * side; } }

class Shapes {
    static double totalArea(List<Shape> shapes) {
        return 0;
    }

    static double areaOfCircles(List<Circle> circles) {
        return totalArea(circles);
    }

    static double areaOfSquares(List<Square> squares) {
        return totalArea(squares);
    }
}
~~~
~~~check
import java.util.*;
List<Circle> circles = List.of(new Circle(1), new Circle(2));
List<Square> squares = List.of(new Square(2), new Square(3));
List<Shape> mixed = List.of(new Circle(1), new Square(1));
Check.check("areaOfCircles(List<Circle> of r = 1, 2)", 15.71, () -> Math.round(Shapes.areaOfCircles(circles) * 100) / 100.0);
Check.check("areaOfSquares(List<Square> of side = 2, 3)", 13.0, () -> Math.round(Shapes.areaOfSquares(squares) * 100) / 100.0);
Check.check("totalArea(List<Shape> of Circle(1), Square(1))", 4.14, () -> Math.round(Shapes.totalArea(mixed) * 100) / 100.0);
Check.check("areaOfCircles(an empty List<Circle>)", 0.0, () -> Shapes.areaOfCircles(new ArrayList<Circle>()));
~~~
~~~solution
import java.util.*;

interface Shape { double area(); }
record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
record Square(double side) implements Shape { public double area() { return side * side; } }

class Shapes {
    static double totalArea(List<? extends Shape> shapes) {
        double total = 0;
        for (Shape s : shapes) total += s.area();
        return total;
    }

    static double areaOfCircles(List<Circle> circles) {
        return totalArea(circles);
    }

    static double areaOfSquares(List<Square> squares) {
        return totalArea(squares);
    }
}
~~~
```

Now the writing side. You can't add to a `List<? extends Shape>`, but you can copy it into a new `List<Shape>`, which promises `add(any Shape)` and keeps that promise.

```code
mode: class
title: One more shape
hint: Press Check and read the error: Java won't let you add to a `List<? extends Shape>`.
hint: Make a new list that holds `Shape`s and starts with the same shapes: `new ArrayList<Shape>(shapes)`. Adding to that is fine.
hint: `List<Shape> out = new ArrayList<>(shapes); out.add(extra); return out;`
Write `static List<Shape> withExtra(List<? extends Shape> shapes, Shape extra)` in `Shapes`. It returns a **new** list holding every shape in `shapes`, in order, followed by `extra`. It must not change `shapes`.

~~~starter
import java.util.*;

interface Shape { double area(); }
record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
record Square(double side) implements Shape { public double area() { return side * side; } }

class Shapes {
    static List<Shape> withExtra(List<? extends Shape> shapes, Shape extra) {
        shapes.add(extra);
        return null;
    }
}
~~~
~~~check
import java.util.*;
List<Circle> circles = new ArrayList<>(List.of(new Circle(1)));
Check.check("withExtra(List<Circle> of Circle(1), Square(2))", List.of(new Circle(1), new Square(2)), () -> Shapes.withExtra(circles, new Square(2)));
Check.check("the List<Circle> afterwards (unchanged)", List.of(new Circle(1)), () -> circles);
Check.check("withExtra(an empty List<Square>, Circle(5))", List.of(new Circle(5)), () -> Shapes.withExtra(new ArrayList<Square>(), new Circle(5)));
Check.check("withExtra(List<Square> of Square(1), Square(2), Square(3))", List.of(new Square(1), new Square(2), new Square(3)), () -> Shapes.withExtra(new ArrayList<>(List.of(new Square(1), new Square(2))), new Square(3)));
~~~
~~~solution
import java.util.*;

interface Shape { double area(); }
record Circle(double r) implements Shape { public double area() { return Math.PI * r * r; } }
record Square(double side) implements Shape { public double area() { return side * side; } }

class Shapes {
    static List<Shape> withExtra(List<? extends Shape> shapes, Shape extra) {
        List<Shape> out = new ArrayList<>(shapes);
        out.add(extra);
        return out;
    }
}
~~~
```

## Recap

- Generic types are **invariant**: `List<Dog>` and `List<Animal>` are unrelated. A `List<Animal>` promises `add(any animal)`, which a list of dogs can't keep, so it isn't a true subtype.
- Arrays are **covariant**: a `Dog[]` is a Java subtype of `Animal[]`, but not a true one. Java checks each store at run time and throws `ArrayStoreException` when it doesn't fit. Same hole, caught later.
- `Collection<?>` accepts a collection of any type. You can read elements as `Object`, but not add.
- `List<? extends Shape>` accepts a list of `Shape` or any subtype. You can read elements as `Shape`, but **not add**. To add, copy into a new `List<Shape>`.
