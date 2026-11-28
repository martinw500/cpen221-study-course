# Casting, instanceof, and one-off classes

```video
HpuH7n9VOYk | Upcasting and downcasting · Coding with John · 10 min
BwkmIXjWWJc | Inner classes · Coding with John · 8 min
```

By the end of this lesson you can cast an object down to a more specific type safely with `instanceof`, predict which casts fail to compile and which throw a `ClassCastException`, and write the two kinds of one-off class you will meet in course code: static nested classes and anonymous classes, including an anonymous `Comparator`.

## Step 1: Upcasting and downcasting

The last lesson's rule was: the compile-time type decides what you may call. So how do you call `fetch()` on a `Dog` that sits in an `Animal` variable? You change the compile-time type with a **cast**. You met casts for numbers in Unit 1: `(int) 3.7` is `3`. A cast is a type in round brackets in front of a value.

- Going **up**, from `Dog` to `Animal` or `Object`, is an **upcast**. It is automatic: `Animal a = new Dog("Rex");` needs no cast, because every `Dog` is an `Animal`.
- Going **down**, from `Animal` to `Dog`, is a **downcast**. Not every `Animal` is a `Dog`, so you must write the cast yourself.

```java
Animal a = new Dog("Rex");
Dog d = (Dog) a;            // downcast: "this Animal is really a Dog"
d.fetch();                  // allowed: d's compile-time type is Dog
((Dog) a).fetch();          // the same in one line
```

Note the extra brackets in the last line. A cast applies to the whole value right after it, including any `.method()` calls on it. So `(Dog) a.fetch()` would try to call `a.fetch()` first, and that does not compile. Unit 3, lesson "Generics", Step 1, used the same brackets: `((String) box.get()).length()`. A cast does happen **before** arithmetic like `*` and `+`, so `(Integer) box.get() * 2` casts first, then multiplies.

A cast on an object does **not** change the object. It is the same `Dog`, with the same fields. The cast only changes the compile-time type, which is what the compiler lets you call.

```quiz
From Tutorial 4. `DNA` has a method `sequence()`. Will this code compile?

~~~java
Object d2 = new DNA("TAG");
System.out.println(d2.toString());
DNA d3 = (DNA) d2;
System.out.println(d3.sequence());
~~~

- [x] A. Yes
- [ ] B. No :: Line 3 casts `d2` down to `DNA`, so `d3`'s compile-time type is `DNA`, and `DNA` has `sequence()`. Line 2 only needs `Object`'s `toString()`.

> `d2.sequence()` would not compile, because `d2`'s compile-time type is `Object`. The cast `(DNA) d2` makes a new reference, `d3`, to the same object, with compile-time type `DNA`. Now `sequence()` is allowed. When it runs, the object really is a `DNA`, so it works.
```

Unit 3, lesson "Generics", showed a `RawBox` that holds an `Object`. Getting a value out needs a downcast:

```java
RawBox box = new RawBox("hello");
String s = (String) box.get();        // box.get() is an Object; the cast makes it a String
int n = ((String) box.get()).length();
```

```code
mode: class
title: Double what is in the box
hint: `box.get()` has compile-time type `Object`, and you cannot multiply an `Object`. Cast it first.
hint: The box holds an `Integer`, so cast to `Integer`. An `Integer` unboxes to an `int` when you do arithmetic with it (Unit 3, lesson "Lists").
hint: `return (Integer) box.get() * 2;`. The cast happens before the `*`.
`RawBox` is written for you. Write `static int doubled(RawBox box)` in `Boxes`. The box always holds an `Integer`. Return twice that number. For example, a box holding `21` gives `42`.

~~~starter
class RawBox {
    private final Object value;

    RawBox(Object value) {
        this.value = value;
    }

    Object get() {
        return value;
    }
}

class Boxes {
    static int doubled(RawBox box) {
        return 0;
    }
}
~~~
~~~check
Check.check("doubled(box holding 21)", 42, () -> Boxes.doubled(new RawBox(21)));
Check.check("doubled(box holding -5)", -10, () -> Boxes.doubled(new RawBox(-5)));
Check.check("doubled(box holding 0)", 0, () -> Boxes.doubled(new RawBox(0)));
~~~
~~~solution
class RawBox {
    private final Object value;

    RawBox(Object value) {
        this.value = value;
    }

    Object get() {
        return value;
    }
}

class Boxes {
    static int doubled(RawBox box) {
        return (Integer) box.get() * 2;
    }
}
~~~
```

## Step 2: When a cast fails

A downcast **compiles** whenever it **could** succeed. The compiler knows `a` is an `Animal`, and some animals are dogs, so `(Dog) a` might work. But the compiler cannot see which object `a` will hold when the program runs. So the check happens when the line runs. If the object is not a `Dog` (or a subclass of `Dog`), the program stops with a **`ClassCastException`**: "this object is not of the type you cast it to". You met it in Unit 3, lesson "Generics", with a `RawBox` that held the wrong type. The rule is the same for your own classes.

```java
Animal a = new Cat("Tom");
Dog d = (Dog) a;      // compiles: an Animal might be a Dog.
                      // When it runs: ClassCastException, because this one is a Cat.
```

A cast that could **never** succeed does not compile at all. No object is both a `Dog` and a `String`, and no object is both a `Dog` and a `Cat` (they are siblings: neither class extends the other).

```java
Dog rex = new Dog("Rex");
String s = (String) rex;   // does not compile: "incompatible types: Dog cannot be converted to String"
Cat c = (Cat) rex;         // does not compile, for the same reason
```

So a cast has three possible outcomes, the same three as Tutorial 4's question "Will this code compile and run?": it does not compile; it compiles but throws an exception when it runs; or it compiles and runs fine.

```quiz
`Dog` and `Cat` both extend `Animal`. After the two lines below, which of the options compile? Select all.

~~~java
Animal a = new Cat("Tom");
Dog rex = new Dog("Rex");
~~~

- [x] `Dog d = (Dog) a;`
- [ ] `Cat c = (Cat) rex;` :: `rex` is declared `Dog`, and a `Dog` can never be a `Cat`. The compiler knows this cast is hopeless, so it refuses.
- [ ] `String s = (String) rex;` :: `Dog` and `String` are unrelated. No object can be both, so this does not compile.
- [x] `Object o = rex;`
- [ ] `Dog d2 = a;` :: Going down from `Animal` to `Dog` is not automatic. It needs a cast, `(Dog) a`.

> `(Dog) a` compiles, because an `Animal` might be a `Dog`, but this one is a `Cat`, so it throws `ClassCastException` when it runs. `Object o = rex` is an upcast, always fine. Casts between unrelated types, or between siblings like `Dog` and `Cat`, can never work, so they do not compile. A downcast without a cast does not compile either.
```

```code
mode: class
title: A cast that compiles but can throw
hint: One line is enough: the parameter is an `Animal`, and the return type is `Cat`. Which kind of cast goes from `Animal` down to `Cat`?
hint: Write the cast as in Step 1: the type in round brackets in front of the value.
hint: `return (Cat) a;`
`Animal`, `Dog` and `Cat` are written for you. Write `static Cat asCat(Animal a)` in `Casts`: it returns `a` cast to `Cat`. Return the very same object, not a new `Cat`.

The checks call it with a `Cat`, then with a `Dog`. Your code is correct even though the second call fails: the checks catch the exception and show its name, so you can see what a bad downcast does.

~~~starter
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }
}

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }

    String meow() {
        return name + " meows";
    }
}

class Casts {
    static Cat asCat(Animal a) {
        return null;
    }
}
~~~
~~~check
Animal tom = new Cat("Tom");
Check.check("asCat(a Cat named Tom).meow()", "Tom meows", () -> { Cat c = Casts.asCat(tom); return c == null ? "(asCat returned null)" : c.meow(); });
Check.check("asCat(a Cat) returns that same object", true, () -> Casts.asCat(tom) == tom);
Check.check("what asCat(a Dog) does", "throws ClassCastException", () -> {
    try {
        Cat c = Casts.asCat(new Dog("Rex"));
        return "returned " + c + " with no exception";
    } catch (RuntimeException e) {
        return "throws " + e.getClass().getSimpleName();
    }
});
~~~
~~~solution
class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }
}

class Dog extends Animal {
    Dog(String name) {
        super(name);
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }

    String meow() {
        return name + " meows";
    }
}

class Casts {
    static Cat asCat(Animal a) {
        return (Cat) a;
    }
}
~~~
```

## Step 3: Check first with instanceof

To avoid a `ClassCastException`, check the object's type before you cast. **`x instanceof Dog`** is `true` when the object `x` points at is a `Dog` (or a subclass of `Dog`, such as a `Puppy`). It is `false` otherwise, and always `false` when `x` is `null`.

The usual form also names the result. **`if (a instanceof Dog d)`** checks the type and, if it matches, makes a new variable `d` of type `Dog` that points at the same object. No separate cast is needed. `d` can be used only where the check is known to be true: inside the `if`, and also after `&&` in the same condition, as in `if (a instanceof Dog d && d.fetch().length() > 10)`. A variable made this way is called a **pattern variable**.

```java
static String play(Animal a) {
    if (a instanceof Dog d) {     // is it a Dog? If so, call it d
        return d.fetch();         // d has compile-time type Dog
    }
    return a.describe();
}
```

You will also see the older form, which does the same thing in two steps. Tutorial 4 uses it inside an `equals` method, and you will write that kind of `equals` in Module 2:

```java
if (a instanceof Dog) {
    Dog d = (Dog) a;     // safe: we just checked
    ...
}
```

```code
title: Add up the strings
hint: Loop over the list with `for (Object t : things)`, and keep a running total. `t` has compile-time type `Object`, so `t.length()` does not compile.
hint: Use the pattern form of `instanceof`, as in `play` above: it gives you a new variable with compile-time type `String`. `null` needs no special case, because `instanceof` is `false` for it.
hint: `if (t instanceof String s) { total += s.length(); }` inside the loop.
Write `static int totalLength(List<Object> things)`. The list holds all sorts of objects (strings, numbers, a `char` boxed as a `Character`, even another list), and maybe `null`. Return the total length of the `String`s in it, and ignore everything else.

For example, `["ab", 5, "cde"]` gives `5`.

~~~starter
import java.util.*;

static int totalLength(List<Object> things) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("totalLength([\"ab\", 5, \"cde\"])", 5, () -> totalLength(Arrays.asList("ab", 5, "cde")));
Check.check("totalLength([\"hi\", null, 3.5, \"\", List.of(1, 2)])", 2, () -> totalLength(Arrays.asList("hi", null, 3.5, "", List.of(1, 2))));
Check.check("totalLength([7, 'x'])", 0, () -> totalLength(Arrays.asList(7, 'x')));
~~~
~~~solution
import java.util.*;

static int totalLength(List<Object> things) {
    int total = 0;
    for (Object t : things) {
        if (t instanceof String s) {
            total += s.length();
        }
    }
    return total;
}
~~~
```

```quiz
`Puppy extends Dog`, `Dog extends Animal` and `Cat extends Animal`. Which are `true`? Select all.

~~~java
Animal a = new Puppy("Bit");
Animal b = new Cat("Tom");
Animal c = null;
~~~

- [x] `a instanceof Dog`
- [x] `a instanceof Object`
- [ ] `b instanceof Dog` :: `b` is declared `Animal`, but `instanceof` looks at the object, which is a `Cat`. A `Cat` is not a `Dog`.
- [ ] `c instanceof Animal` :: `c` points at no object at all. `instanceof` is always `false` for `null`, whatever the declared type.
- [ ] `a instanceof Cat` :: The object is a `Puppy`, which is a `Dog` and an `Animal`, but not a `Cat`.

> `instanceof` checks the runtime type of the object, and it counts subclasses: a `Puppy` is a `Dog`, an `Animal` and an `Object`. A `Cat` is none of `Dog` or `Puppy`. `null` is not an object, so `instanceof` gives `false` for it.
```

## Step 4: A List<Dog> is not a List<Animal>

A `Dog` is an `Animal`. So is a `List<Dog>` a `List<Animal>`? Surprisingly, **no**. Suppose it were:

```java
List<Dog> dogs = new ArrayList<>();
List<Animal> animals = dogs;        // suppose this were allowed (it is not)...
animals.add(new Cat("Tom"));        // ...adding a Cat to a List<Animal> is fine...
Dog d = dogs.get(0);                // ...but now the list of dogs holds a Cat!
```

The second line would let a `Cat` sneak into a list that promises only `Dog`s. Unit 3, lesson "Generics", said the point of `<Dog>` is that the compiler guarantees what is inside. So Java refuses that line: "incompatible types: List<Dog> cannot be converted to List<Animal>".

What does work:

- A `List<Animal>` can hold `Dog`s and `Cat`s. Each `add` is an upcast.
- To hand your dogs to code that wants a `List<Animal>`, make a **new** list: `List<Animal> animals = new ArrayList<>(dogs);`. It starts with the same dogs, but it is a separate list, so adding a `Cat` to it does not touch `dogs`.

```quiz
`Dog` and `Cat` extend `Animal`. Which lines compile? Select all.

- [x] `List<Animal> zoo = new ArrayList<>(); zoo.add(new Dog("Rex"));`
- [ ] `List<Animal> zoo = new ArrayList<Dog>();` :: A list of `Dog`s is not a list of `Animal`s: through `zoo`, someone could add a `Cat` to it.
- [x] `List<Dog> dogs = new ArrayList<>(); List<Animal> zoo = new ArrayList<>(dogs);`
- [ ] `List<Object> things = new ArrayList<String>();` :: Same rule: a `List<String>` is not a `List<Object>`, even though a `String` is an `Object`.

> `Dog` being an `Animal` does not make `List<Dog>` a `List<Animal>`. If it did, you could add a `Cat` to the dogs through the `List<Animal>` name. A `List<Animal>` that you fill with dogs is fine, and so is a new `List<Animal>` copied from a `List<Dog>`.
```

```code
mode: class
title: Hand the dogs over
hint: Press Check and read the error: a `List<Dog>` cannot be converted to a `List<Animal>`.
hint: The step above shows what does work: a **new** `List<Animal>` that starts with the same dogs. Pass that instead.
hint: `return Zoo.totalLegs(new ArrayList<>(dogs));`
`Zoo.totalLegs` takes a `List<Animal>`. `dogLegs` wants to reuse it for a list of dogs, but it does not compile. Fix `dogLegs` without changing `totalLegs`.

~~~starter
import java.util.*;

class Animal {
    int legs() {
        return 4;
    }
}

class Dog extends Animal {
}

class Zoo {
    static int totalLegs(List<Animal> animals) {
        int total = 0;
        for (Animal a : animals) {
            total += a.legs();
        }
        return total;
    }

    static int dogLegs(List<Dog> dogs) {
        return totalLegs(dogs);
    }
}
~~~
~~~check
import java.util.*;
Check.check("dogLegs([Dog, Dog])", 8, () -> Zoo.dogLegs(List.of(new Dog(), new Dog())));
Check.check("dogLegs([])", 0, () -> Zoo.dogLegs(List.of()));
Check.check("dogLegs(5 dogs)", 20, () -> Zoo.dogLegs(List.of(new Dog(), new Dog(), new Dog(), new Dog(), new Dog())));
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

class Zoo {
    static int totalLegs(List<Animal> animals) {
        int total = 0;
        for (Animal a : animals) {
            total += a.legs();
        }
        return total;
    }

    static int dogLegs(List<Dog> dogs) {
        return totalLegs(new ArrayList<>(dogs));
    }
}
~~~
```

## Step 5: A class inside a class

A class can be written inside another class. With `static` in front, it is a **static nested class**: an ordinary class that lives inside another one, to keep related classes together in one file. The Shapes exercise in the last lesson was built this way.

```java
class Shapes {
    static class Circle {
        private final double radius;
        Circle(double radius) { this.radius = radius; }
        double area() { return Math.PI * radius * radius; }
    }

    static double twoCircles(double r) {
        return new Circle(r).area() * 2;      // inside Shapes, the short name works
    }
}

Shapes.Circle c = new Shapes.Circle(2);       // outside Shapes, use the full name
```

Inside the outer class, the short name `Circle` works. Outside it, write `Shapes.Circle`. A nested class can also be `private`: then only the outer class can use it, which suits a helper class nobody else should touch. (Without `static`, a nested class is an **inner class**, and each of its objects is tied to an object of the outer class. This course uses static nested classes.)

```quiz
`Shapes` is the class from the example above. Which lines compile in a class **outside** `Shapes`? Select all.

- [x] `Shapes.Circle c = new Shapes.Circle(1);`
- [ ] `Circle c = new Circle(1);` :: The short name `Circle` works only inside `Shapes`. Outside, the class is `Shapes.Circle`.
- [x] `double a = new Shapes.Circle(3).area();`
- [x] `double b = Shapes.twoCircles(1);`

> Outside the outer class, a static nested class goes by its full name, `Shapes.Circle`, and then works like any other class. `twoCircles` is an ordinary static method of `Shapes`, so `Shapes.twoCircles(1)` is fine.
```

```code
mode: class
title: Move Range inside Stats
hint: Cut the whole `Range` class and paste it inside the braces of `Stats`.
hint: A nested class needs one more word in front to be a **static** nested class, like `Circle` inside `Shapes` above.
hint: `static class Range { ... }` inside `Stats`. `range` can keep saying `Range`: inside `Stats`, the short name works.
`Range` is only ever used by `Stats`. Move it **inside** `Stats` as a static nested class, so code outside calls it `Stats.Range`. Do not change what `range` computes.

~~~starter
class Stats {
    static Range range(int[] a) {
        int min = a[0];
        int max = a[0];
        for (int x : a) {
            min = Math.min(min, x);
            max = Math.max(max, x);
        }
        return new Range(min, max);
    }
}

class Range {
    final int min;
    final int max;

    Range(int min, int max) {
        this.min = min;
        this.max = max;
    }
}
~~~
~~~check
Object r = Stats.range(new int[]{3, 1, 4, 1, 5});
Check.check("Range is written inside Stats", true, () -> r.getClass().getEnclosingClass() == Stats.class);
Check.check("the Range inside Stats is marked static", true, () -> r.getClass().getEnclosingClass() == Stats.class && java.lang.reflect.Modifier.isStatic(r.getClass().getModifiers()));
Check.check("range({3, 1, 4, 1, 5}): min and max", "1 5", () -> { try { var c = r.getClass(); return c.getDeclaredField("min").get(r) + " " + c.getDeclaredField("max").get(r); } catch (Exception e) { return "error: " + e; } });
~~~
~~~solution
class Stats {
    static class Range {
        final int min;
        final int max;

        Range(int min, int max) {
            this.min = min;
            this.max = max;
        }
    }

    static Range range(int[] a) {
        int min = a[0];
        int max = a[0];
        for (int x : a) {
            min = Math.min(min, x);
            max = Math.max(max, x);
        }
        return new Range(min, max);
    }
}
~~~
```

## Step 6: Anonymous classes

Sometimes you need an object that implements an interface **once**, in one place, and a whole named class feels like too much. An **anonymous class** is a class with no name, written right where its one object is made.

Here is one for the `Shape` interface from lesson 2 of this unit (`area()` and `name()`):

```java
Shape unit = new Shape() {                 // a class with no name that implements Shape...
    @Override
    public double area() { return 1.0; }

    @Override
    public String name() { return "unit square"; }
};                                         // ...and its one object. Note the ; at the end.

unit.area()   // 1.0
```

Read the first line as "a new object of a class that implements `Shape`, whose code is in these braces". `new Shape()` alone would not compile, because an interface has no code. The braces supply the code. Inside them you write the interface's methods, as `public`, just as in a named class.

```code
mode: class
title: A pirate greeter
hint: The method returns a `Greeter`, so it can return the anonymous object directly: `return new Greeter() { ... };`.
hint: Inside the braces, write the one method `Greeter` lists, `public String greet(String name)`, with `@Override` above it.
hint: `return new Greeter() { @Override public String greet(String name) { return "Ahoy, " + name; } };`
`Greeter` is the interface from lesson 2 of this unit. Write `static Greeter pirate()` in `Greeters`. It returns a greeter whose `greet(name)` returns `Ahoy, ` followed by the name. Write it as an **anonymous class** (`new Greeter() { ... }`), not as a named class: one check tests for that.

~~~starter
interface Greeter {
    String greet(String name);
}

class Greeters {
    static Greeter pirate() {
        return null;
    }
}
~~~
~~~check
Greeter g = Greeters.pirate();
Check.check("pirate().greet(\"Jo\")", "Ahoy, Jo", () -> g == null ? "(pirate() returned null)" : g.greet("Jo"));
Check.check("pirate().greet(\"Sam\")", "Ahoy, Sam", () -> g == null ? "(pirate() returned null)" : g.greet("Sam"));
Check.check("pirate() is written as an anonymous class: new Greeter() { ... }", true, () -> g != null && g.getClass().isAnonymousClass());
~~~
~~~solution
interface Greeter {
    String greet(String name);
}

class Greeters {
    static Greeter pirate() {
        return new Greeter() {
            @Override
            public String greet(String name) {
                return "Ahoy, " + name;
            }
        };
    }
}
~~~
```

```quiz
`Greeter` is the interface from lesson 2 of this unit, with its default method `shout`:

~~~java
interface Greeter {
    String greet(String name);

    default String shout(String name) {
        return greet(name).toUpperCase() + "!";
    }
}
~~~

What does this print?

~~~java
Greeter g = new Greeter() {
    @Override
    public String greet(String name) {
        return "Yo " + name;
    }
};
System.out.println(g.greet("Sam") + " / " + g.shout("Sam"));
~~~

- [x] `Yo Sam / YO SAM!`
- [ ] It does not compile: you cannot write `new Greeter()`. :: `new Greeter()` alone would not compile, but the braces after it make a new class that implements `Greeter`. That class has a body, so its object can be made.
- [ ] `Yo Sam / Yo Sam!` :: `shout` changes the greeting to capitals with `toUpperCase()` before adding `!`.
- [ ] It does not compile: the anonymous class has no `shout`. :: `shout` is a default method, so every class that implements `Greeter` gets it, named or not.

> The anonymous class implements `Greeter` with its own `greet`. It gets `shout` for free from the interface, and `shout` calls `greet` on the same object, so it uses `"Yo Sam"` and turns it into `YO SAM!`.
```

## Step 7: A sort order from outside: Comparator

The classic use of an anonymous class is a sort order. Lesson 2 of this unit gave a class its own order with `Comparable`. **`Comparator<T>`** (in `java.util`) is the library interface for an order chosen from **outside** the class. Its one method is `int compare(T a, T b)`, with the same rule as `compareTo`: negative if `a` comes first, 0 for a tie, positive if `b` comes first.

Two library methods take one: `Collections.sort(list, comparator)` sorts a list by it, and `new TreeSet<>(comparator)` keeps a set in that order.

```java
Comparator<String> byLength = new Comparator<String>() {   // an anonymous class that implements Comparator<String>
    @Override
    public int compare(String a, String b) {
        return Integer.compare(a.length(), b.length());     // shorter first
    }
};

List<String> words = new ArrayList<>(List.of("banana", "fig", "kiwi"));
Collections.sort(words, byLength);    // [fig, kiwi, banana]
```

Use a `Comparator` when a class has no natural order of its own, when you cannot change the class (like `String`), or when you want a different order from its `compareTo`.

When an interface has just one method, Java has a much shorter form, a **lambda**: `(a, b) -> Integer.compare(a.length(), b.length())`. Module 3 teaches lambdas. Until then, read one as a shortcut for an anonymous class like this.

```code
title: Shortest first, then A to Z
hint: Start from `byLength` above: `return new Comparator<String>() { ... };` with a `public int compare(String a, String b)` inside.
hint: Two cases. If the lengths differ, compare the lengths. If they are the same, compare the words themselves with `String`'s `compareTo` (lesson 2 of this unit, Step 6).
hint: `if (a.length() != b.length()) { return Integer.compare(a.length(), b.length()); } return a.compareTo(b);`
Write `static Comparator<String> shortThenAlpha()`. It returns a `Comparator<String>` that puts shorter words first, and words of the same length in alphabetical order. Write it as an **anonymous class** (`new Comparator<String>() { ... }`): one check tests for that. The checks sort lists with `Collections.sort(list, yourComparator)`.

For example, `[pear, fig, kiwi, apple, ant]` sorts to `[ant, fig, kiwi, pear, apple]`.

~~~starter
import java.util.*;

static Comparator<String> shortThenAlpha() {
    return null;
}
~~~
~~~check
import java.util.*;
Comparator<String> c = shortThenAlpha();
Check.check("sort [pear, fig, kiwi, apple, ant]", List.of("ant", "fig", "kiwi", "pear", "apple"), () -> { if (c == null) return "(shortThenAlpha() returned null)"; List<String> w = new ArrayList<>(List.of("pear", "fig", "kiwi", "apple", "ant")); Collections.sort(w, c); return w; });
Check.check("sort [ccc, bb, a, aa]", List.of("a", "aa", "bb", "ccc"), () -> { if (c == null) return "(shortThenAlpha() returned null)"; List<String> w = new ArrayList<>(List.of("ccc", "bb", "a", "aa")); Collections.sort(w, c); return w; });
Check.check("shortThenAlpha() is written as an anonymous class: new Comparator<String>() { ... }", true, () -> c != null && c.getClass().isAnonymousClass());
~~~
~~~solution
import java.util.*;

static Comparator<String> shortThenAlpha() {
    return new Comparator<String>() {
        @Override
        public int compare(String a, String b) {
            if (a.length() != b.length()) {
                return Integer.compare(a.length(), b.length());
            }
            return a.compareTo(b);
        }
    };
}
~~~
```

## Step 8: Put it together: the dog walker

Use `instanceof` and an anonymous `Comparator` together.

```code
mode: class
title: The dog walker
hint: `countDogs`: loop over `animals` and count the ones that are dogs. `instanceof` counts subclasses, so a `Puppy` is included.
hint: `loudest`: keep the loudest dog so far, starting at `null` ("none yet"). For each animal that is a `Dog` (use the pattern form, to get a `Dog` variable), replace the best when there is none yet or this one's `volume()` is bigger.
hint: `byName`: `Collections.sort(out, new Comparator<Animal>() { @Override public int compare(Animal x, Animal y) { return x.getName().compareTo(y.getName()); } });`
The animal classes are written for you. Only a `Dog` has a `volume()`. Write three methods in `Walker`:

- `static int countDogs(List<Animal> animals)`: how many of the animals are dogs (a `Puppy` counts too).
- `static Dog loudest(List<Animal> animals)`: the dog with the biggest `volume()`, or `null` if there are no dogs. You can assume no two dogs tie. (The checks print the dog you return; an `Animal` prints as its name.)
- `static List<Animal> byName(List<Animal> animals)`: a **new** list of the same animals in alphabetical order by name. The copy is already made for you; sort it with `Collections.sort` and an **anonymous class** that implements `Comparator<Animal>`. One check tests that `Walker` contains that anonymous class.

~~~starter
import java.util.*;

class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}

class Dog extends Animal {
    private final int volume;

    Dog(String name, int volume) {
        super(name);
        this.volume = volume;
    }

    int volume() {
        return volume;
    }
}

class Puppy extends Dog {
    Puppy(String name) {
        super(name, 3);
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }
}

class Walker {
    static int countDogs(List<Animal> animals) {
        return 0;
    }

    static Dog loudest(List<Animal> animals) {
        return null;
    }

    static List<Animal> byName(List<Animal> animals) {
        List<Animal> out = new ArrayList<>(animals);
        // TODO: sort out by name
        return out;
    }
}
~~~
~~~check
import java.util.*;
List<Animal> park = List.of(new Dog("Rex", 7), new Cat("Tom"), new Puppy("Bit"), new Dog("Fido", 9), new Cat("Ash"));
Check.check("countDogs(Rex, Tom, Bit, Fido, Ash)", 3, () -> Walker.countDogs(park));
Check.check("countDogs([Cat Tom])", 0, () -> Walker.countDogs(List.of(new Cat("Tom"))));
Check.check("loudest(Rex 7, Tom, Bit 3, Fido 9, Ash)", "Fido", () -> String.valueOf(Walker.loudest(park)));
Check.check("loudest(Bit 3, Rex 7)", "Rex", () -> String.valueOf(Walker.loudest(List.of(new Puppy("Bit"), new Dog("Rex", 7)))));
Check.check("loudest([Cat Tom])", "null", () -> String.valueOf(Walker.loudest(List.of(new Cat("Tom")))));
Check.check("byName(Rex, Tom, Bit, Fido, Ash)", "[Ash, Bit, Fido, Rex, Tom]", () -> String.valueOf(Walker.byName(park)));
Check.check("byName left the given list alone", "[Rex, Tom, Bit, Fido, Ash]", () -> { List<Animal> mine = new ArrayList<>(park); Walker.byName(mine); return mine.toString(); });
Check.check("Walker contains an anonymous class: new Comparator<Animal>() { ... }", true, () -> { try { Class<?> k = Class.forName("Walker$1"); return k.isAnonymousClass() && Comparator.class.isAssignableFrom(k); } catch (ClassNotFoundException e) { return false; } });
~~~
~~~solution
import java.util.*;

class Animal {
    protected final String name;

    Animal(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}

class Dog extends Animal {
    private final int volume;

    Dog(String name, int volume) {
        super(name);
        this.volume = volume;
    }

    int volume() {
        return volume;
    }
}

class Puppy extends Dog {
    Puppy(String name) {
        super(name, 3);
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }
}

class Walker {
    static int countDogs(List<Animal> animals) {
        int count = 0;
        for (Animal a : animals) {
            if (a instanceof Dog) {
                count++;
            }
        }
        return count;
    }

    static Dog loudest(List<Animal> animals) {
        Dog best = null;
        for (Animal a : animals) {
            if (a instanceof Dog d && (best == null || d.volume() > best.volume())) {
                best = d;
            }
        }
        return best;
    }

    static List<Animal> byName(List<Animal> animals) {
        List<Animal> out = new ArrayList<>(animals);
        Collections.sort(out, new Comparator<Animal>() {
            @Override
            public int compare(Animal x, Animal y) {
                return x.getName().compareTo(y.getName());
            }
        });
        return out;
    }
}
~~~
```

## Recap

- An **upcast** (`Dog` to `Animal`) is automatic. A **downcast** needs `(Dog) a`. A cast never changes the object, only its compile-time type.
- A downcast compiles when it could succeed, and throws a **`ClassCastException`** when it runs if the object is the wrong type. A cast between unrelated types, or between siblings, does not compile at all.
- Check before casting: `if (a instanceof Dog d) { ... }` tests the runtime type and gives you `d` as a `Dog`. `instanceof` counts subclasses and is `false` for `null`.
- A `List<Dog>` is not a `List<Animal>`. Copy into a new list: `new ArrayList<>(dogs)`.
- A **static nested class** lives inside another class and is named `Outer.Inner` from outside. An **anonymous class** implements an interface once, right where it is used, as with a `Comparator`. A lambda is the short form (Module 3).
