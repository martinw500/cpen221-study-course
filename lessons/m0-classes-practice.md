# Course practice: classes and objects

Practice for the Classes and objects unit: two questions from Lab 2, four from Tutorials 2 and 3, and some new ones. They use the whole unit: fields, constructors, `private`, `this`, `static`, constants and equality. Labs and tutorials are CPEN 221's weekly sessions. Each question is copied here in full, so you do not need the handouts. The official questions keep their original wording, with notes in plain English where a word needs one. The explanations and the code solutions behind the checks are new.

## From Lab 2 (LB2.2.1): The package line

This is a true/false question from the lab about the `DNA` class. In the lab, `DNA` is a type for DNA sequences, and the code sits in a package called `dna`.

```quiz
From Lab 2 (LB2.2.1). The first line in your implementation of the DNA class, or more specifically, the first line in the file DNA.java should be `package dna;`. Is the statement above true or false?

- [ ] False :: A file that belongs to a package says so with a `package` line, and that line must come first. `DNA` is meant to live in the package `dna`.
- [x] True

> The `DNA` type is part of the package `dna`. A file says which package it belongs to with `package dna;` as its first line. The folder holding the file must also be named `dna`, as lesson 3 of this unit showed.
```

## From Lab 2 (LB2.2.2): A private field

In this question, "the representation of the datatype" means the data a type stores to stand for its values. For `DNA`, that is the text of the sequence. Module 2, ADTs and mutability, goes deeper into this idea.

```quiz
From Lab 2 (LB2.2.2). Your definition of the DNA type in Java may look like this:

~~~java
public class DNA {
    private String sequence;
    ... // other things
}
~~~

Which of the following statements are true? Select all possible options that apply.

- [ ] Code that exists outside of the DNA class can access `sequence`. :: `sequence` is `private`, so only code inside `DNA` can use it. Outside code has to go through public methods.
- [x] `sequence` is part of the representation of the DNA datatype.
- [x] `sequence` is called a field of the DNA class or type.

> `sequence` is a field: a variable stored inside each `DNA` object. It holds the data that stands for the object's value, so it is part of the representation. Because it is `private`, code outside the class cannot read or change it.
```

## From Tutorial 2: Memory for n circles

These two questions compare a class that keeps `PI` as a `static` field with one that keeps its own copy of `PI` in every object. Count only the memory of the fields, `static` ones included, once for each copy that exists. `PI` and `radius` are both `double`s.

```quiz
From Tutorial 2 (the Circle example). If a client creates n Circle objects, how many bytes of memory do the fields require in total? Assume each double requires 8 bytes.

~~~java
class Circle {
    static final double PI = 3.14;
    double radius;
}
~~~

- [ ] A. 16n :: That would be right if every circle held its own copy of `PI`. Here `PI` is `static`, so it exists once.
- [x] B. 8(n + 1)
- [ ] C. 16(n + 1) :: Each `double` takes 8 bytes, not 16. Each circle has just one `double`, its radius.
- [ ] D. 16n + 1 :: The 1 is a count of values, not bytes, and each circle only has one instance field.
- [ ] E. 8n + 1 :: The shared `PI` is a `double`, so it costs 8 bytes, not 1.

> Each of the n circles has its own `radius`: 8 bytes each, so 8n. `PI` is `static`, so there is one copy for the whole class: 8 more bytes. The total is 8n + 8, which is 8(n + 1).
```

```quiz
From Tutorial 2 (the CircleV2 example). If a client creates n CircleV2 objects, how many bytes of memory do the fields require in total? Assume each double requires 8 bytes.

~~~java
class CircleV2 {
    final double PI = 3.14;
    double radius;
}
~~~

- [x] A. 16n
- [ ] B. 8(n + 1) :: That would be right if `PI` were `static`. Without `static`, every object has its own `PI`.
- [ ] C. 16(n + 1) :: The two fields are inside each object, and nothing else is stored once for the class. There is no extra 16.
- [ ] D. 16n + 1 :: There is nothing extra to add. Each object has two `double`s, and that is all.
- [ ] E. 8n + 1 :: Each object has two `double`s, not one.

> There is no `static`, so every `CircleV2` object holds its own `PI` and its own `radius`: two doubles, 16 bytes. For n objects that is 16n. The tutorial then asks whether this extra memory is worth it. It is not, because the objects have no reason to hold separate copies of the same constant.
```

## From Tutorial 2: Are the fields coherent?

The tutorial asks this about a `Rectangle` that stores its area as well as its sides. Coherent means that the fields agree with each other after every method call.

```quiz
From Tutorial 2 (coherence, rebuilt). Will the fields be coherent after every method call?

~~~java
class Rectangle {
    private double length;
    private double width;
    private double area;       // always length * width

    public Rectangle(double length, double width) {
        this.length = length;
        this.width = width;
        this.area = length * width;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getArea() {
        return area;
    }
}
~~~

- [ ] Yes :: The constructor sets `area` correctly, but `setLength` changes `length` and leaves `area` as it was.
- [x] No

> The assumption is `area == length * width`. The constructor makes it true, but `setLength` breaks it: after `setLength(10)`, `getArea()` still returns the old area. The fix is to not store `area` at all, and to return `length * width` from `getArea()`.
```

```quiz
Based on Tutorial 2 (the coherent version). Here `setLength` also updates `area`. Is the class now coherent after every method call?

~~~java
class Rectangle {
    private double length;
    private double width;
    private double area;       // always length * width

    public Rectangle(double length, double width) {
        this.length = length;
        this.width = width;
        this.area = length * width;
    }

    public void setLength(double length) {
        this.length = length;
        this.area = this.length * this.width;
    }

    public double getArea() {
        return area;
    }
}
~~~

- [x] Yes
- [ ] No, because `getArea` does not update `area` :: `getArea` only reads. If `area` is already right, there is nothing to update.
- [ ] No, because a class that stores `area` can never be coherent :: It can, as long as every method that changes a side also updates `area`. Here the only such method, `setLength`, does.

> The constructor and `setLength` both leave `area == length * width`, and `getArea` changes nothing. So the fields are coherent after every call. It is fragile, though: whoever adds a `setWidth` later must remember to update `area` too. Computing the area in `getArea` removes that risk.
```

## From Tutorial 3: The this keyword with CircleV3

Tutorial 3 shows a `CircleV3` class and asks how to extend it:

> Given two CircleV3 objects and a minimum radius, return a new CircleV3 whose radius is the smaller of the two circles' radii, but never less than the specified minimum.

It then shows two ways to write it, once as an instance method and once as a static method. Write both. `CircleV3` is written for you.

```code
mode: class
title: CircleV3, instance method
hint: As an instance method it has `this` (one circle) and `other` (the second). The radii are `this.radius` and `other.radius`.
hint: Find the smaller radius with `Math.min`, then keep it at least `min` with `Math.max`.
hint: `return new CircleV3(Math.max(min, Math.min(this.radius, other.radius)));`
From Tutorial 3. Add `public CircleV3 smallerWithMin(CircleV3 other, double min)` to `CircleV3`. It returns a **new** `CircleV3` whose radius is the smaller of the radii of `this` and `other`, but never less than `min`.

For example, with radii `3` and `5`, the new radius is `3` for `min` `1`, and `4` for `min` `4`.

~~~starter
class CircleV3 {
    private final double radius;

    public CircleV3(double radius) {
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }
}
~~~
~~~check
Check.check("3 and 5, min 1", 3.0, () -> new CircleV3(3).smallerWithMin(new CircleV3(5), 1).getRadius());
Check.check("3 and 5, min 4", 4.0, () -> new CircleV3(3).smallerWithMin(new CircleV3(5), 4).getRadius());
Check.check("6 and 5, min 1", 5.0, () -> new CircleV3(6).smallerWithMin(new CircleV3(5), 1).getRadius());
Check.check("the result is a new object", true, () -> { CircleV3 p = new CircleV3(3); CircleV3 q = new CircleV3(5); CircleV3 r = p.smallerWithMin(q, 1); return r != p && r != q; });
~~~
~~~solution
class CircleV3 {
    private final double radius;

    public CircleV3(double radius) {
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }

    public CircleV3 smallerWithMin(CircleV3 other, double min) {
        return new CircleV3(Math.max(min, Math.min(this.radius, other.radius)));
    }
}
~~~
```

```code
mode: class
title: CircleV3, static method
hint: A static method has no `this`, so both circles come in as parameters, `a` and `b`.
hint: The same maths as the instance version, with `a.radius` and `b.radius` in place of `this.radius` and `other.radius`.
hint: `return new CircleV3(Math.max(min, Math.min(a.radius, b.radius)));`
From Tutorial 3. Now write the same thing as a `static` method: `public static CircleV3 smallerWithMin(CircleV3 a, CircleV3 b, double min)`. It returns a **new** `CircleV3` whose radius is the smaller of the two radii, but never less than `min`.

~~~starter
class CircleV3 {
    private final double radius;

    public CircleV3(double radius) {
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }
}
~~~
~~~check
Check.check("3 and 5, min 1", 3.0, () -> CircleV3.smallerWithMin(new CircleV3(3), new CircleV3(5), 1).getRadius());
Check.check("3 and 5, min 4", 4.0, () -> CircleV3.smallerWithMin(new CircleV3(3), new CircleV3(5), 4).getRadius());
Check.check("6 and 5, min 1", 5.0, () -> CircleV3.smallerWithMin(new CircleV3(6), new CircleV3(5), 1).getRadius());
Check.check("the result is a new object", true, () -> { CircleV3 p = new CircleV3(3); CircleV3 q = new CircleV3(5); CircleV3 r = CircleV3.smallerWithMin(p, q, 1); return r != p && r != q; });
~~~
~~~solution
class CircleV3 {
    private final double radius;

    public CircleV3(double radius) {
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }

    public static CircleV3 smallerWithMin(CircleV3 a, CircleV3 b, double min) {
        return new CircleV3(Math.max(min, Math.min(a.radius, b.radius)));
    }
}
~~~
```

## New practice

A `static` counter trace. Follow the counter by hand: write down the value of `on` after every call.

```quiz
What does this print? Type the number.

~~~java
class Light {
    static int on = 0;
    boolean lit;

    void turnOn() {
        if (!lit) {
            lit = true;
            on = on + 1;
        }
    }

    void turnOff() {
        if (lit) {
            lit = false;
            on = on - 1;
        }
    }
}

// then, in main:
Light a = new Light();
Light b = new Light();
Light c = new Light();
a.turnOn();
b.turnOn();
a.turnOn();
c.turnOn();
b.turnOff();
a.turnOff();
b.turnOff();
System.out.println(Light.on);
~~~

= 1
hint: `lit` belongs to each light. `on` is shared by all of them. Write the number of lights that are lit after each call.
hint: The calls `a.turnOn()` a second time and `b.turnOff()` a second time do nothing, because of the `if` on `lit`.

> `lit` is one per object and `on` is shared. After `a`, `b` and `c` are on, `on` is 3 (the second `a.turnOn()` does nothing, since `a` is lit already). `b.turnOff()` makes it 2, `a.turnOff()` makes it 1, and the second `b.turnOff()` does nothing. Only `c` is still lit, so it prints `1`.
```

```quiz
Which expressions are `true`? Select all.

~~~java
record Pair(String name, int score) { }

Pair p = new Pair("Ana", 1);
Pair q = new Pair("Ana", 1);
Pair r = p;
String s = "A";
String t = s + "na";
String u = "Ana";
~~~

- [ ] `p == q` :: `p` and `q` came from two separate `new` calls: two objects. `==` asks "same object?", for records too.
- [x] `p.equals(q)`
- [x] `p == r`
- [ ] `t == u` :: `t` was built with `+` while the program runs, so it is a new string. `==` asks "same string object?", not "same letters?".
- [x] `t.equals(u)`
- [x] `p.score() == q.score()`

> A record's `equals` compares every field, so `p.equals(q)` is true even though they are two objects. `p == r` is true because `r` is another name for `p`. For strings, `.equals` compares letters, and `==` does not, so `t.equals(u)` is true but `t == u` is not. Comparing the two `int`s `p.score()` and `q.score()` with `==` compares values.
```

Now finish a class from a description. It uses a `static` counter and a field choice that cannot go stale. The title part is done for you.

```code
mode: class
title: Book
hint: Add two fields: `private boolean checkedOut` (one per book) and `private static int totalBooks` (one for the class), and a line in the constructor that adds 1 to `totalBooks`. "Available" is just "not checked out", so it needs no field of its own.
hint: `checkOut()` first asks whether the book is already out. If so, it returns `false` and changes nothing. Otherwise it sets `checkedOut` to `true` and returns `true`. `giveBack()` sets it back to `false`.
hint: `isAvailable()` is `return !checkedOut;`. `getTotalBooks()` must be `static`, because it has no one book to ask: `public static int getTotalBooks() { return totalBooks; }`.
Finish the class `Book` for a library. It already has a `private final String title`, a constructor and `getTitle()`. A new book is on the shelf (not checked out). Add:

- `boolean checkOut()`: if the book is on the shelf, mark it checked out and return `true`. If it is already checked out, change nothing and return `false`.
- `void giveBack()`: put the book back on the shelf.
- `boolean isAvailable()`: `true` when the book is on the shelf.
- `static int getTotalBooks()`: how many `Book` objects have been made so far, across the whole class.

Make every method `public`. Use at most three fields in total, counting `title`: one for the title, one saying whether the book is out, and one static counter. The last check counts them.

~~~starter
class Book {
    private final String title;

    public Book(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
~~~
~~~check
int t0 = Book.getTotalBooks();
Book b1 = new Book("Dune");
Book b2 = new Book("Emma");
Check.check("getTitle()", "Dune Emma", () -> b1.getTitle() + " " + b2.getTitle());
Check.check("a new book is available", true, () -> b1.isAvailable());
Check.check("checkOut() on a shelf book: result and isAvailable()", "true false", () -> { boolean ok = b1.checkOut(); return ok + " " + b1.isAvailable(); });
Check.check("checkOut() on a book already out", false, () -> b1.checkOut());
Check.check("the other book is not affected", true, () -> b2.isAvailable());
Check.check("giveBack(), then isAvailable()", true, () -> { b1.giveBack(); return b1.isAvailable(); });
Check.check("checkOut() works again after giveBack()", true, () -> b1.checkOut());
Check.check("getTotalBooks() after two new books (change)", 2, () -> Book.getTotalBooks() - t0);
Check.check("title is private final, and at most 3 fields in total", true, () -> { try { java.lang.reflect.Field f = Book.class.getDeclaredField("title"); int m = f.getModifiers(); return java.lang.reflect.Modifier.isPrivate(m) && java.lang.reflect.Modifier.isFinal(m) && Book.class.getDeclaredFields().length <= 3; } catch (Exception e) { return false; } });
~~~
~~~solution
class Book {
    private final String title;
    private boolean checkedOut;
    private static int totalBooks;

    public Book(String title) {
        this.title = title;
        this.checkedOut = false;
        totalBooks = totalBooks + 1;
    }

    public String getTitle() {
        return title;
    }

    public boolean checkOut() {
        if (checkedOut) {
            return false;
        }
        checkedOut = true;
        return true;
    }

    public void giveBack() {
        checkedOut = false;
    }

    public boolean isAvailable() {
        return !checkedOut;
    }

    public static int getTotalBooks() {
        return totalBooks;
    }
}
~~~
```
