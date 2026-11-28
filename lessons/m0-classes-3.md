# static, constants and packages

```video
-Y67pdWHr9Y | Static vs non-static · Coding with John · 11 min
```

By the end of this lesson you can tell a `static` member (one per class) from an instance member (one per object), write a `static final` constant, fix the error "non-static variable cannot be referenced from a static context", and read `package` and `import` lines.

## Step 1: A static field is shared

In lessons 1 and 2 of this unit, every field belonged to an object: each `Rectangle` had its own `width`. These are **instance fields**. One more kind exists. A field marked **`static`** belongs to the class itself. There is exactly one copy, and every object shares it.

```java
class Dog {
    String name;                // instance field: one per Dog
    static int dogCount;        // static field: one for the whole class

    Dog(String name) {
        this.name = name;
        dogCount = dogCount + 1;   // every constructor call adds to the same number
    }
}
```

```java
Dog a = new Dog("Rex");
Dog b = new Dog("Fido");
System.out.println(Dog.dogCount);   // 2
System.out.println(a.name);         // Rex
```

You reach a static field through the class name, `Dog.dogCount`, because it does not belong to any one dog. A static field also starts at its default (`0` here), the same as other fields. This is the usual way to count how many objects a class has made.

```quiz
What does this print?

~~~java
class Ticket {
    int seat;
    static int sold;

    Ticket(int seat) {
        this.seat = seat;
        sold = sold + 1;
    }
}

Ticket a = new Ticket(10);
Ticket b = new Ticket(20);
a.seat = 99;
System.out.println(a.seat + " " + b.seat + " " + Ticket.sold);
~~~

- [ ] `99 99 2` :: `seat` is an instance field. `a` and `b` each have their own, so changing `a.seat` leaves `b.seat` at `20`.
- [ ] `99 20 1` :: `sold` is shared, and the constructor ran twice, so it was increased twice.
- [x] `99 20 2`
- [ ] `10 20 2` :: `a.seat = 99` changed `a`'s own `seat` after the constructor ran, so it is `99`.

> `seat` is one per object: `a` has `99` and `b` has `20`. `sold` is one for the whole class, and both constructor calls added to it, so it is `2`.
```

```code
mode: class
title: Count the visitors
hint: A shared counter is a `static` field. Declare `static int total;` inside the class, next to the other field.
hint: The constructor must add 1 to `total` each time it runs.
hint: `total = total + 1;` as the new line inside the constructor.
Add a `static int total` field to `Visitor`. The constructor must increase it by `1` each time a `Visitor` is made, so `Visitor.total` counts every visitor. Leave `private` off the field, as in the `Dog` example: the check reads `Visitor.total` from outside the class.

~~~starter
class Visitor {
    String name;

    Visitor(String name) {
        this.name = name;
    }
}
~~~
~~~check
int before = Visitor.total;
Visitor v1 = new Visitor("Ana");
Visitor v2 = new Visitor("Bo");
Check.check("Visitor.total after two new Visitors (change from before)", 2, () -> Visitor.total - before);
Check.check("the first visitor's name is still its own", "Ana Bo", () -> v1.name + " " + v2.name);
Check.check("Visitor.total after a third (change from before)", 3, () -> { new Visitor("Cy"); return Visitor.total - before; });
~~~
~~~solution
class Visitor {
    String name;
    static int total;

    Visitor(String name) {
        this.name = name;
        total = total + 1;
    }
}
~~~
```

## Step 2: static methods have no object

A **static method** belongs to the class too. You call it on the class name, with no object: `Math.max(3, 8)`, `Dog.howMany()`. That is why every method in Unit 1 of this module was `static`: those methods were called with no object. It is also why `main` is `static`. When a program starts, no object exists yet, so Java has to call `main` on the class.

This gives a rule. A static method runs with no particular object, so it has no `this`. It cannot use instance fields or call instance methods, because there is no object to take them from. It can use static fields. An instance method can use both kinds.

```java
class Circle {
    private double radius;                 // instance field
    private static int made = 0;           // static field

    public Circle(double radius) {
        this.radius = radius;
        made = made + 1;
    }

    public double area() {                 // instance method: can use radius and made
        return 3.14 * radius * radius;
    }

    public static int getMade() {          // static method: can use made only
        return made;
    }
}
```

A static method that tries to use `radius` fails to compile with: "non-static variable radius cannot be referenced from a static context". Read it as: "`radius` needs an object, and this method has none."

```quiz
`Box` has `private int size;` and `private static int made;`. Which methods compile? Select all.

- [x] `public int getSize() { return size; }`
- [ ] `public static int doubled() { return size * 2; }` :: A static method has no object, so there is no `size` to read. This gives the "non-static variable" error.
- [x] `public static int getMade() { return made; }`
- [x] `public int madeSoFar() { return made; }`

> An instance method may use both instance and static fields, so `getSize` and `madeSoFar` are fine. A static method may only use static fields, so `getMade` is fine and `doubled` is not.
```

```code
mode: class
title: Fix the static error
hint: Press Check and read the error. The method `volume` uses `side`, which belongs to one cube.
hint: The check calls `volume()` on a cube object, with no arguments, so the method has to work on that object.
hint: Remove the word `static` from `volume`.
This class does not compile: the static method `volume` uses the field `side`. Fix it so that `new Cube(2).volume()` is `8.0`.

~~~starter
class Cube {
    private double side;

    public Cube(double side) {
        this.side = side;
    }

    public static double volume() {
        return side * side * side;
    }
}
~~~
~~~check
Check.check("new Cube(2).volume()", 8.0, () -> new Cube(2).volume());
Check.check("new Cube(0.5).volume()", 0.125, () -> new Cube(0.5).volume());
Check.check("two cubes keep their own side", "1.0 27.0", () -> { Cube c1 = new Cube(1); Cube c2 = new Cube(3); return c1.volume() + " " + c2.volume(); });
~~~
~~~solution
class Cube {
    private double side;

    public Cube(double side) {
        this.side = side;
    }

    public double volume() {
        return side * side * side;
    }
}
~~~
```

A static field is often `private`, so outside code cannot change the count. A `public static` method can then report it, as `getMade` does above. The next one does that and also takes an argument.

```code
mode: class
title: Seats left
hint: A static method may use the static field `enrolled`. It must be written with `static` in front, so it can be called as `Student.seatsLeft(10)`.
hint: Every new `Student` adds 1 to `enrolled`, so `enrolled` already is the number of students made. The seats left are `capacity` take away that number.
hint: `return capacity - enrolled;`
`Student` counts the students made so far in a private static field `enrolled`. Add `public static int seatsLeft(int capacity)`, which returns `capacity` minus the number of students made so far.

For example, if 3 students have been made, `Student.seatsLeft(10)` is `7`.

~~~starter
class Student {
    private String name;
    private static int enrolled;

    public Student(String name) {
        this.name = name;
        enrolled = enrolled + 1;
    }
}
~~~
~~~check
int s0 = Student.seatsLeft(10);
Student a1 = new Student("Ana");
Student b1 = new Student("Bo");
Check.check("seatsLeft(10) after two new Students (change)", -2, () -> Student.seatsLeft(10) - s0);
Check.check("seatsLeft(10) minus seatsLeft(5)", 5, () -> Student.seatsLeft(10) - Student.seatsLeft(5));
Check.check("seatsLeft(10) after a third Student (change)", -3, () -> { new Student("Cy"); return Student.seatsLeft(10) - s0; });
~~~
~~~solution
class Student {
    private String name;
    private static int enrolled;

    public Student(String name) {
        this.name = name;
        enrolled = enrolled + 1;
    }

    public static int seatsLeft(int capacity) {
        return capacity - enrolled;
    }
}
~~~
```

## Step 3: static final constants

A **constant** is a value that never changes, such as the number of seconds in a minute. In Java a constant is a field that is both `static` and `final`. `final` (from lesson 2 of this unit) makes it settable once. `static` makes it one copy for the whole class. By convention, constants are written in `CAPITALS_WITH_UNDERSCORES`.

```java
class Circle {
    private static final double PI = 3.14159;   // one copy, never changes
    private double radius;

    public Circle(double radius) {
        this.radius = radius;
    }

    public double circumference() {
        return 2 * PI * radius;
    }
}
```

Why `static`? Look at the version without it:

```java
private final double PI = 3.14159;    // no static: every Circle holds its own copy
```

Each `Circle` object now stores its own `PI`. With `n` circles, that is `n` extra `double`s of memory, all with the same value. Nothing is gained: the objects do not need separate copies. A `static` field is stored once, however many objects exist.

A constant can be `public`, because it cannot be changed, so nobody can break anything. `Math.PI` is exactly this: a public static final field of `Math`.

```java
class Game {
    public static final int MAX_LEVEL = 99;
}
// Game.MAX_LEVEL is 99. Game.MAX_LEVEL = 100; does not compile.
```

```quiz
Which statements about this class are true? Select all.

~~~java
class Player {
    private String name;
    private static int players;
    public static final int MAX_LEVEL = 99;
}
~~~

- [x] Each `Player` object has its own `name`.
- [ ] Each `Player` object stores its own copy of `MAX_LEVEL`. :: `MAX_LEVEL` is `static`, so there is one copy for the whole class, however many players exist.
- [x] After 1000 `Player` objects are made, there is still exactly one `players` variable.
- [ ] Code can run `Player.MAX_LEVEL = 100;` to raise the limit. :: `final` means the field cannot be assigned again. This line does not compile.

> `name` is an instance field, so each object has one. `players` and `MAX_LEVEL` are `static`, so each exists once for the class. `final` on `MAX_LEVEL` makes it a constant: it can be read but never reassigned.
```

```code
mode: class
title: A constant
hint: A constant is a field marked `static final`, declared inside the class.
hint: The type is `int`, the name is `SECONDS_PER_MINUTE`, and the value is `60`.
hint: `static final int SECONDS_PER_MINUTE = 60;`, then use it in `secondsIn`.
Add a constant `static final int SECONDS_PER_MINUTE` with the value `60` to `TimeUnits`, and use it in `secondsIn(int minutes)`, which returns the number of seconds in `minutes` minutes. Do not make the constant `private`: the check reads `TimeUnits.SECONDS_PER_MINUTE` from outside the class. (`public` is fine, as in `Game.MAX_LEVEL`.)

For example, `TimeUnits.secondsIn(3)` is `180`.

~~~starter
class TimeUnits {
    static int secondsIn(int minutes) {
        return 0;
    }
}
~~~
~~~check
Check.check("TimeUnits.secondsIn(3)", 180, () -> TimeUnits.secondsIn(3));
Check.check("TimeUnits.secondsIn(0)", 0, () -> TimeUnits.secondsIn(0));
Check.check("TimeUnits.SECONDS_PER_MINUTE", 60, () -> TimeUnits.SECONDS_PER_MINUTE);
Check.check("SECONDS_PER_MINUTE is static and final", true, () -> { try { int m = TimeUnits.class.getDeclaredField("SECONDS_PER_MINUTE").getModifiers(); return java.lang.reflect.Modifier.isStatic(m) && java.lang.reflect.Modifier.isFinal(m); } catch (Exception e) { return false; } });
~~~
~~~solution
class TimeUnits {
    static final int SECONDS_PER_MINUTE = 60;

    static int secondsIn(int minutes) {
        return minutes * SECONDS_PER_MINUTE;
    }
}
~~~
```

```code
mode: class
title: One copy of PI
hint: Every `Disk` object stores its own `PI` right now. What one word makes a field belong to the class?
hint: Add `static` to the `PI` line. Keep `final`.
hint: `private static final double PI = 3.14;`
Each `Disk` keeps its own copy of `PI`. Change the class so there is only one copy for all disks. The methods must keep working.

~~~starter
class Disk {
    private final double PI = 3.14;
    private double radius;

    public Disk(double radius) {
        this.radius = radius;
    }

    public double circumference() {
        return 2 * PI * radius;
    }
}
~~~
~~~check
Check.check("new Disk(1).circumference()", 6.28, () -> new Disk(1).circumference());
Check.check("new Disk(0.5).circumference()", 3.14, () -> new Disk(0.5).circumference());
Check.check("PI is static and final", true, () -> { try { int m = Disk.class.getDeclaredField("PI").getModifiers(); return java.lang.reflect.Modifier.isStatic(m) && java.lang.reflect.Modifier.isFinal(m); } catch (Exception e) { return false; } });
~~~
~~~solution
class Disk {
    private static final double PI = 3.14;
    private double radius;

    public Disk(double radius) {
        this.radius = radius;
    }

    public double circumference() {
        return 2 * PI * radius;
    }
}
~~~
```

## Step 4: Packages and imports

A big program has many classes. A **package** is a named group of related classes, like a folder for them. A file says which package it belongs to with a `package` line, which must come **first** in the file. The folder holding the file must have the package's name.

```java
package dna;                       // first line: this class is in the package dna

public class DNA {
    private String sequence;
}
```

This file must be `DNA.java`, inside a folder named `dna`. A package name can have dots, like `ds.core`, and then the folders nest: `ds/core/`.

The standard library is organised in packages too. `java.util` holds `Arrays` and `List`, among others. To use a class from another package, you can write its full name, or you can put an **`import`** line at the top, after the `package` line. Then the short name works:

```java
package shapes;

import java.util.Arrays;               // now Arrays means java.util.Arrays

public class Polygon {
    static String show(int[] a) {
        return Arrays.toString(a);     // without the import: java.util.Arrays.toString(a)
    }
}
```

`import java.util.*;` imports every class in `java.util`. Classes in `java.lang`, such as `String`, `Math` and `System`, need no import: Java brings them in for you. That is why `Math.max` has always worked without one.

Packages also finish the story from lesson 2 of this unit. Writing neither `public` nor `private` gives **package access**: code in the same package may use it. That is the middle setting.

```quiz
A class `Stack` belongs to the package `ds.core`. Which is correct? (`ds/core/Stack.java` means the file `Stack.java` inside a folder `core`, inside a folder `ds`.)

- [ ] First line `import ds.core;`, file at `ds/core/Stack.java` :: `import` is for using classes from another package. A file states its own package with `package`.
- [ ] First line `package ds.core;`, file at `core/Stack.java` :: The package line is right. But the package name has two parts, so the folders nest: `ds`, then `core` inside it.
- [x] First line `package ds.core;`, file at `ds/core/Stack.java`
- [ ] First line `class Stack {`, with `package ds.core;` further down, file at `ds/core/Stack.java` :: The `package` line must come first in the file, before any class.

> The first line of the file is `package ds.core;`. Each part of the name is a folder, so the file is at `ds/core/Stack.java`.
```

```quiz
A file starts with `package shapes;`, then has no `import` lines. Which of these lines compile inside its class? Select all.

- [x] `int big = Math.max(3, 8);`
- [ ] `String s = Arrays.toString(new int[]{1, 2});` :: `Arrays` lives in `java.util`, which is not imported here. Java does not know the short name.
- [x] `String s = java.util.Arrays.toString(new int[]{1, 2});`
- [ ] `import java.util.Arrays;` on the line just above the method :: `import` lines go at the top of the file, after `package`, not inside a class.

> `Math` is in `java.lang`, which is always available. `Arrays` is in `java.util`, so it needs either an `import java.util.Arrays;` at the top of the file or its full name `java.util.Arrays` where it is used.
```

```code
mode: method
title: Show an array
hint: The starter has no import line, so Java does not know `Arrays`. Add one at the very top of your code.
hint: The class lives in `java.util`, so the line is `import java.util.Arrays;`.
hint: With the import in place, `return Arrays.toString(a);`
Write `static String show(int[] a)`, which returns the array as text using `Arrays.toString(a)`. Use an `import` line (or the full name `java.util.Arrays`). This box holds a method, not a whole file, so put the `import` line on the very first line of the box, above `static`. The site moves it to the top of the file for you.

For example, `show(new int[]{3, 1})` is `"[3, 1]"`.

~~~starter
static String show(int[] a) {
    return "";
}
~~~
~~~check
Check.check("show({3, 1})", "[3, 1]", () -> show(new int[]{3, 1}));
Check.check("show({})", "[]", () -> show(new int[]{}));
Check.check("show({-5})", "[-5]", () -> show(new int[]{-5}));
~~~
~~~solution
import java.util.Arrays;

static String show(int[] a) {
    return Arrays.toString(a);
}
~~~
```

## Step 5: Put it together

Use everything from this lesson in one class: a `static` counter, a `static final` constant, and instance fields, checked across several objects.

```code
mode: class
title: Tickets with ids
hint: Ask of each new field: one per class, or one per ticket? The prefix and the count are shared, so they are `static`. Each ticket has its own id, so `id` is not `static`, like `holder`.
hint: In the constructor, add 1 to `issued` first, then copy it into `this.id`. In the other order, the first ticket gets id `0`.
hint: `label()` is `return PREFIX + id;`. `getIssued()` is `public static int getIssued() { return issued; }`.
Finish the class `Ticket` for a queue. The holder's name is done for you. Add:

- A constant `public static final String PREFIX` with the value `"T-"`.
- A `private static int issued`, the number of tickets made so far.
- A `private final int id`.
- Two more lines in the constructor: add 1 to `issued`, then set the new ticket's `id` to the new value of `issued`. So the first ticket made has id `1`, the next `2`, and so on.
- Observers `int getId()` and `String label()`, which returns `PREFIX` followed by the id, such as `"T-2"`.
- `static int getIssued()` returns how many tickets have been made.

Make every method `public`.

~~~starter
class Ticket {
    private final String holder;

    public Ticket(String holder) {
        this.holder = holder;
    }

    public String getHolder() {
        return holder;
    }
}
~~~
~~~check
Ticket t1 = new Ticket("Ana");
Ticket t2 = new Ticket("Bo");
Ticket t3 = new Ticket("Cy");
Check.check("ids of the first three tickets", "1 2 3", () -> t1.getId() + " " + t2.getId() + " " + t3.getId());
Check.check("holders of the three tickets", "Ana Bo Cy", () -> t1.getHolder() + " " + t2.getHolder() + " " + t3.getHolder());
Check.check("t2.label()", "T-2", () -> t2.label());
Check.check("Ticket.getIssued() after three tickets", 3, () -> Ticket.getIssued());
Check.check("Ticket.PREFIX", "T-", () -> Ticket.PREFIX);
Check.check("Ticket.getIssued() after a fourth", 4, () -> { new Ticket("Di"); return Ticket.getIssued(); });
Check.check("t1 still has id 1 after more tickets", 1, () -> t1.getId());
Check.check("PREFIX is static final; issued is private static; id is private final", true, () -> { try { Class<?> c = Ticket.class; int p = c.getDeclaredField("PREFIX").getModifiers(); int i = c.getDeclaredField("issued").getModifiers(); int d = c.getDeclaredField("id").getModifiers(); return java.lang.reflect.Modifier.isStatic(p) && java.lang.reflect.Modifier.isFinal(p) && java.lang.reflect.Modifier.isStatic(i) && java.lang.reflect.Modifier.isPrivate(i) && !java.lang.reflect.Modifier.isStatic(d) && java.lang.reflect.Modifier.isFinal(d); } catch (Exception e) { return false; } });
~~~
~~~solution
class Ticket {
    public static final String PREFIX = "T-";
    private static int issued = 0;
    private final int id;
    private final String holder;

    public Ticket(String holder) {
        issued = issued + 1;
        this.id = issued;
        this.holder = holder;
    }

    public int getId() {
        return id;
    }

    public String getHolder() {
        return holder;
    }

    public String label() {
        return PREFIX + id;
    }

    public static int getIssued() {
        return issued;
    }
}
~~~
```

```quiz
A classmate writes `Ticket` with `private static int id;` instead of `private final int id;`, and the constructor still does `issued = issued + 1; id = issued;`. After this code runs, what does `t1.getId()` return?

~~~java
Ticket t1 = new Ticket("Ana");
Ticket t2 = new Ticket("Bo");
Ticket t3 = new Ticket("Cy");
~~~

- [ ] `1` :: That is what the instance version gives. With `static`, there is only one `id` for the whole class, and each constructor overwrites it.
- [ ] `0` :: The constructor assigns `id` every time a ticket is made, so it is not left at the default.
- [x] `3`
- [ ] It does not compile :: A `static` field that is not `final` may be assigned in a constructor. It compiles, and it is wrong.

> With `static`, `id` is one shared variable. The first constructor sets it to 1, the second to 2, the third to 3, and every ticket reads that same variable. The id has to differ per ticket, so it must be an instance field. Only the counter `issued` and the constant `PREFIX` are shared.
```

## Recap

- An **instance** field or method belongs to one object. A **`static`** field or method belongs to the class: one copy, shared by all objects, reached through the class name (`Dog.dogCount`, `Math.max`).
- A static method has no object, so it has no `this` and cannot use instance fields. That causes "non-static variable ... cannot be referenced from a static context". An instance method can use static fields.
- `main` and the methods of Unit 1 were `static` because they run before, or without, any object.
- A constant is a `static final` field, with a name in `CAPITALS`. It is stored once and never changes.
- A `package` line comes first in a file and matches the folder names. `import java.util.Arrays;` lets you write `Arrays`. `java.lang` (`String`, `Math`, `System`) needs no import.
