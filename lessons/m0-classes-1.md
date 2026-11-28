# A class defines a new type

```video
pgBk8HC7jbU | Constructors · Coding with John · 8 min
```

By the end of this lesson you can write a class with fields, a constructor and instance methods, create objects with `new`, and explain that every object has its own copy of the fields.

## Step 1: A class can define a new type

A **type** is two things together: a set of values, and the operations you may do on them. The type `int` has the whole numbers from about -2 billion to 2 billion, and you may add, subtract, multiply and divide them. You may not ask an `int` for its `length()`.

In Unit 1 of this module, Java basics, every class you wrote was a **utility class**: a box of `static` methods and nothing else. `Math` is the one you know. You never make a `Math`. You just call `Math.max(3, 8)`. A utility class defines no new type. It only holds methods.

```java
class Shapes {
    static double circleArea(double r) {
        return 3.14 * r * r;
    }
}
// Shapes.circleArea(2) is 12.56. Call it on the class name, like Math.max.
```

A class can also define a **new type**. Say you keep a date in three `int` variables: `day`, `month`, `year`. Java cannot stop you from writing `month = month + 13`, which is nonsense for a month. If you bundle the three numbers into one `Date` type, you decide which operations exist. The rest of this lesson builds such classes.

The code you write on this page uses `class Name` without `public` in front. Lesson 1 of Unit 1 said a `public` class must sit in a file with its own name (`Hello` in `Hello.java`), so a file can hold only one of them. This page puts all your classes in one file, so leave `public` off the class line.

```quiz
Which of these classes define a new type? Select all.

- [ ] `Stats`: only `static double mean(int[] a)` and `static int max(int[] a)` :: Both methods are `static` and nothing is stored. This is a utility class, like `Math`.
- [x] `Temperature`: a field `double degrees`, and a method `toFahrenheit()` that uses it
- [x] `Date`: three `int` fields `day`, `month`, `year`
- [ ] `Validator`: only `static boolean isEmail(String s)` :: One `static` method, no stored data. A utility class again.

> A class defines a type when objects of it hold data: there is a set of values (every possible `Temperature`, every possible `Date`) and operations that work on them. `Stats` and `Validator` only bundle `static` methods, so they define no values.
```

```code
mode: class
title: A utility class
hint: Inside the braces of `TempTools`, write the method the same way `circleArea` sits inside `Shapes`: `static` first, then the return type, the name and the parameter.
hint: The header is `static double toFahrenheit(double c)`. The body is one `return` of the formula, written with `c`: times 9, divided by 5, plus 32.
hint: `return c * 9 / 5 + 32;` inside that method.
Write a utility class `TempTools` with one method, `static double toFahrenheit(double c)`. It turns degrees Celsius into degrees Fahrenheit: multiply by 9, divide by 5, add 32.

For example, `TempTools.toFahrenheit(100)` is `212.0`.

~~~starter
class TempTools {
}
~~~
~~~check
Check.check("toFahrenheit(100)", 212.0, () -> TempTools.toFahrenheit(100));
Check.check("toFahrenheit(0)", 32.0, () -> TempTools.toFahrenheit(0));
Check.check("toFahrenheit(-40)", -40.0, () -> TempTools.toFahrenheit(-40));
Check.check("toFahrenheit(10)", 50.0, () -> TempTools.toFahrenheit(10));
~~~
~~~solution
class TempTools {
    static double toFahrenheit(double c) {
        return c * 9 / 5 + 32;
    }
}
~~~
```

## Step 2: Fields and new

A **field** is a variable that belongs to an object. You declare fields inside the class, outside any method. An **object** is one thing made from a class, and it has its own copy of every field. You make one with `new`.

```java
class Rectangle {
    double width;
    double height;
}
```

```java
Rectangle a = new Rectangle();   // new makes an object; a holds a reference to it
Rectangle b = new Rectangle();   // a second, separate object
a.width = 4;                     // dot: the field `width` of the object a
b.width = 10;
System.out.println(a.width);     // 4.0: b.width = 10 did not touch a
```

The variables `a` and `b` hold references (arrows) to their objects, as lesson 4 of Unit 1 showed for arrays. Each object has its own `width` and its own `height`.

A field you never set starts with a default value: `0` for number types (`0.0` for `double`), `false` for `boolean`, and `null` for objects. So `a.height` is `0.0` here.

For now, the fields have no `private` in front, so any code can read and change them. Lesson 2 of this unit, Private fields, `this`, and choosing fields, locks them.

If you print an object, `System.out.println(a)`, you get something like `Rectangle@1b6d3586`: the class name, an `@`, and a code number Java uses to tell objects apart. It is not useful to read. Unit 4 of this module, Inheritance and interfaces, shows how to print it nicely. For now, print a field instead.

```quiz
What does this print?

~~~java
Rectangle a = new Rectangle();
Rectangle b = new Rectangle();
a.width = 5;
b.width = a.width + 1;
a.width = 1;
System.out.println(b.width + " " + a.height);
~~~

- [ ] `1.0 0.0` :: `b.width` was set once, to `a.width + 1` while `a.width` was `5`. Changing `a.width` later does not drag `b.width` along: they are separate objects with separate fields.
- [x] `6.0 0.0`
- [ ] `6.0 5.0` :: `a.height` was never set. A `double` field starts at `0.0`, and `a.width` is a different field.
- [ ] `6.0 null` :: `null` is the default for objects. A `double` field starts at `0.0`.

> `b.width` becomes `5 + 1 = 6`, and a later change to `a.width` does not affect it. `a.height` was never set, so it is still the default `0.0`.
```

```code
mode: class
title: A class with two fields
hint: A field is a declaration inside the class braces, like `double width;` above.
hint: You need two lines: one for `minutes` and one for `seconds`, both `int`.
hint: `int minutes;` and `int seconds;` inside `class Timer { ... }`.
Write a class `Timer` with two `int` fields, `minutes` and `seconds`. Do not write a constructor yet. For example, after `Timer t = new Timer(); t.minutes = 3;`, `t.minutes` is `3` and `t.seconds` is `0`.

~~~starter
class Timer {
}
~~~
~~~check
Timer t = new Timer();
Check.check("new Timer(): minutes and seconds", "0 0", () -> t.minutes + " " + t.seconds);
Timer u = new Timer();
Check.check("u after u.minutes = 3 and u.seconds = 20", "3 20", () -> { u.minutes = 3; u.seconds = 20; return u.minutes + " " + u.seconds; });
Check.check("t, the first Timer, after u changed", "0 0", () -> t.minutes + " " + t.seconds);
~~~
~~~solution
class Timer {
    int minutes;
    int seconds;
}
~~~
```

Now make an object inside a method. Here a method builds a `Timer` from a number of seconds, using the `Timer` you just wrote. It has three parts: make the object with `new`, set its fields, return it.

```java
static Timer fromSeconds(int total) {
    Timer t = new Timer();        // 1. make the object
    t.minutes = total / 60;       // 2. set its fields
    t.seconds = total % 60;
    return t;                     // 3. hand it back
}
// fromSeconds(125) is a Timer with minutes 2 and seconds 5
```

```code
mode: class
title: Make a square
hint: Follow the three parts of `fromSeconds`: make a `Rectangle` with `new`, set its fields, return it.
hint: A square has both sides equal, so both fields get the same value: `side`.
hint: `Rectangle r = new Rectangle();`, then `r.width = side;` and `r.height = side;`, then `return r;`.
`Rectangle` is written for you. Finish `static Rectangle makeSquare(double side)` in `Shapes` so it returns a new `Rectangle` whose width and height are both `side`. Each call must make a new object.

The last check uses `!=` on two objects. As with arrays in lesson 4 of Unit 1, it asks "are these two different objects?".

~~~starter
class Rectangle {
    double width;
    double height;
}

class Shapes {
    static Rectangle makeSquare(double side) {
        return null;
    }
}
~~~
~~~check
Check.check("makeSquare(4): width and height", "4.0 4.0", () -> { Rectangle r = Shapes.makeSquare(4); return r.width + " " + r.height; });
Check.check("makeSquare(2.5): width and height", "2.5 2.5", () -> { Rectangle r = Shapes.makeSquare(2.5); return r.width + " " + r.height; });
Check.check("two calls give two different objects", true, () -> Shapes.makeSquare(1) != Shapes.makeSquare(1));
~~~
~~~solution
class Rectangle {
    double width;
    double height;
}

class Shapes {
    static Rectangle makeSquare(double side) {
        Rectangle r = new Rectangle();
        r.width = side;
        r.height = side;
        return r;
    }
}
~~~
```

## Step 3: The constructor

Setting every field after `new`, line by line, is easy to forget. A **constructor** does it for you, at the moment the object is made. It is a special method with two rules:

- Its name is exactly the name of the class.
- It has **no return type**, not even `void`.

`new` calls it, and you pass the starting values as arguments:

```java
class Rectangle {
    double width;
    double height;

    Rectangle(double w, double h) {   // the constructor
        width = w;
        height = h;
    }
}
```

```java
Rectangle r = new Rectangle(3, 4);    // width is 3.0, height is 4.0
```

`3` and `4` are `int`s, but the parameters are `double`s. That is fine: an `int` fits in a `double`, as lesson 1 of Unit 1 showed, so Java turns `3` into `3.0`.

The constructor's job is to leave the object ready to use.

Two traps:

- If you write a return type, even `void`, it is not a constructor. It is an ordinary method that happens to share the class's name.
- If you write **no** constructor at all, Java supplies a free one that takes no arguments. That is why `new Rectangle()` worked in Step 2. As soon as you write any constructor, the free one is gone. Then `new Rectangle()` does not compile unless you write that constructor yourself.

```quiz
What happens when this code is compiled?

~~~java
class Rectangle {
    double width;
    double height;

    void Rectangle(double w, double h) {
        width = w;
        height = h;
    }
}

Rectangle r = new Rectangle(3, 4);
~~~

- [ ] It compiles, and `r.width` is `3.0` :: The `void` in front means this is an ordinary method, not a constructor. So it never runs on `new`.
- [ ] It compiles, and `r.width` is `0.0` :: Right that the `void` method never runs on `new`. But then the class has only the free constructor, which takes no arguments, so `new Rectangle(3, 4)` has nothing to call and the code is rejected.
- [x] It does not compile: `new Rectangle(3, 4)` has no constructor that takes two numbers
- [ ] It does not compile because a method cannot be named `Rectangle` :: A method may share the class's name. It is allowed, just confusing. The error comes from `new Rectangle(3, 4)`.

> `void Rectangle(...)` is a plain method, so the class has no written constructor. Java then supplies only the free no-argument one, and `new Rectangle(3, 4)` does not match it. Remove `void` to make it a real constructor.
```

```code
mode: class
title: A Date constructor
hint: The constructor has the same name as the class and no return type: `Date(int d, int m, int y)`.
hint: Inside it, copy each parameter into its field.
hint: `day = d;`, `month = m;`, `year = y;`.
Add a constructor `Date(int d, int m, int y)` to `Date`. It sets `day` to `d`, `month` to `m` and `year` to `y`.

For example, `new Date(27, 11, 2026)` has `day` `27`, `month` `11` and `year` `2026`.

~~~starter
class Date {
    int day;
    int month;
    int year;
}
~~~
~~~check
Check.check("new Date(27, 11, 2026): day month year", "27 11 2026", () -> { Date d = new Date(27, 11, 2026); return d.day + " " + d.month + " " + d.year; });
Check.check("new Date(1, 2, 3): day month year", "1 2 3", () -> { Date d = new Date(1, 2, 3); return d.day + " " + d.month + " " + d.year; });
Check.check("two Dates keep their own fields", "5 9", () -> { Date d1 = new Date(5, 1, 1); Date d2 = new Date(9, 1, 1); return d1.day + " " + d2.day; });
~~~
~~~solution
class Date {
    int day;
    int month;
    int year;

    Date(int d, int m, int y) {
        day = d;
        month = m;
        year = y;
    }
}
~~~
```

## Step 4: Instance methods

Fields are the data. **Methods** are the operations. A method written **without** `static` is an **instance method**: it is called on one object, and it can use that object's fields.

```java
class Rectangle {
    double width;
    double height;

    Rectangle(double w, double h) {
        width = w;
        height = h;
    }

    double area() {                      // no static: it works on one Rectangle
        return width * height;
    }

    Rectangle scaled(double k) {         // returns a NEW rectangle
        return new Rectangle(width * k, height * k);
    }

    double halfArea() {
        return area() / 2;               // calls area() on this same object
    }
}
```

```java
Rectangle r = new Rectangle(2, 5);
Rectangle big = r.scaled(3);             // big is 6 by 15; r is still 2 by 5
System.out.println(r.area());            // 10.0
System.out.println(big.area());          // 90.0
```

You call an instance method with a dot on an object: `r.area()`. Inside the method, `width` means the `width` of the object it was called on. So `r.area()` uses `r`'s fields, and `big.area()` uses `big`'s. Inside the class, one method can call another on the same object by just its name, as `halfArea` does with `area()`.

A method that only reports something about the object, and changes nothing, is an **observer**. `area()` is one. A method like `scaled` makes and returns a different object, and leaves the first one alone.

```quiz
What does this print?

~~~java
Rectangle a = new Rectangle(2, 5);
Rectangle b = a.scaled(3);
Rectangle c = new Rectangle(1, 1);
System.out.println(a.area() + " " + b.area() + " " + c.area());
~~~

- [ ] `90.0 90.0 1.0` :: `scaled` builds a new rectangle with `new`. It does not change `a`, so `a.area()` is still `2 * 5`.
- [ ] `10.0 30.0 1.0` :: Both sides are scaled by 3, so the area grows by 3 times 3, not by 3. `b` is 6 by 15.
- [x] `10.0 90.0 1.0`
- [ ] `10.0 10.0 1.0` :: `b` is the result of `scaled(3)`, a new 6 by 15 rectangle, so its area is not `a`'s.

> `a` stays 2 by 5, so `a.area()` is 10.0. `b` is 6 by 15, so `b.area()` is 90.0. `c` is 1 by 1. Each call uses the fields of the object in front of the dot.
```

The class below is written for you, with its constructor. Add the method.

```code
mode: class
title: Total seconds
hint: This is an observer, like `area()`: no `static`, and it uses the fields.
hint: One minute is 60 seconds, so the answer starts with `minutes * 60`.
hint: `return minutes * 60 + seconds;`
Add an instance method `int totalSeconds()` to `Timer` that returns the whole time in seconds.

For example, `new Timer(2, 5).totalSeconds()` is `125`.

~~~starter
class Timer {
    int minutes;
    int seconds;

    Timer(int m, int s) {
        minutes = m;
        seconds = s;
    }
}
~~~
~~~check
Check.check("new Timer(2, 5).totalSeconds()", 125, () -> new Timer(2, 5).totalSeconds());
Check.check("new Timer(0, 59).totalSeconds()", 59, () -> new Timer(0, 59).totalSeconds());
Check.check("new Timer(10, 0).totalSeconds()", 600, () -> new Timer(10, 0).totalSeconds());
~~~
~~~solution
class Timer {
    int minutes;
    int seconds;

    Timer(int m, int s) {
        minutes = m;
        seconds = s;
    }

    int totalSeconds() {
        return minutes * 60 + seconds;
    }
}
~~~
```

```code
mode: class
title: A later time
hint: Do not change the fields of this object. Build and return a new `Timer`, the way `scaled` does.
hint: Work in seconds first: put the whole time, plus `extra`, into one `int total`. Then split it, as `fromSeconds` in Step 2 did: `/ 60` gives the minutes and `% 60` the seconds left over.
hint: `int total = minutes * 60 + seconds + extra;`, then `return new Timer(...)` with `total / 60` and `total % 60`.
Add `Timer plusSeconds(int extra)`, which returns a new `Timer` that is `extra` seconds later, with `seconds` always from `0` to `59`. The original `Timer` must not change.

For example, `new Timer(1, 50).plusSeconds(20)` is a timer at `2` minutes `10` seconds.

~~~starter
class Timer {
    int minutes;
    int seconds;

    Timer(int m, int s) {
        minutes = m;
        seconds = s;
    }
}
~~~
~~~check
Check.check("new Timer(1, 50).plusSeconds(20)", "2 10", () -> { Timer t = new Timer(1, 50).plusSeconds(20); return t.minutes + " " + t.seconds; });
Check.check("new Timer(0, 0).plusSeconds(5)", "0 5", () -> { Timer t = new Timer(0, 0).plusSeconds(5); return t.minutes + " " + t.seconds; });
Check.check("new Timer(3, 30).plusSeconds(90)", "5 0", () -> { Timer t = new Timer(3, 30).plusSeconds(90); return t.minutes + " " + t.seconds; });
Check.check("the original Timer after plusSeconds", "1 50", () -> { Timer t0 = new Timer(1, 50); t0.plusSeconds(20); return t0.minutes + " " + t0.seconds; });
~~~
~~~solution
class Timer {
    int minutes;
    int seconds;

    Timer(int m, int s) {
        minutes = m;
        seconds = s;
    }

    Timer plusSeconds(int extra) {
        int total = minutes * 60 + seconds + extra;
        return new Timer(total / 60, total % 60);
    }
}
~~~
```

## Step 5: Put it together

Now write a whole class: fields, a constructor, observers, and a method that returns a new object.

```quiz
Here is the class you are about to write, used by some code. What does it print?

~~~java
Temperature a = new Temperature(0);
Temperature b = a.warmedBy(10);
Temperature c = b.warmedBy(10);
System.out.println(a.celsius + " " + c.celsius + " " + c.isFreezing());
~~~

`warmedBy(d)` returns a new `Temperature`, `d` degrees warmer. `isFreezing()` is `true` when the temperature is 0 or below. In `println`, `+` turns a `boolean` into the text `true` or `false`, the same way it turns a number into text.

- [ ] `20.0 20.0 false` :: `warmedBy` makes a new object each time. It never changes `a`, so `a.celsius` is still `0.0`.
- [ ] `0.0 20.0 true` :: `c` is 20 degrees, well above 0, so it is not freezing.
- [x] `0.0 20.0 false`
- [ ] `0.0 10.0 false` :: `c` comes from warming `b`, and `b` was already warmed once: 0 + 10 + 10 is `20.0`.

> `a` is never changed: `warmedBy` only builds new objects. `b` is 10 and `c` is 20, so `c.celsius` is `20.0` and `c` is not freezing.
```

```code
mode: class
title: Temperature
hint: Start with the field `double celsius;` and the constructor `Temperature(double c)`, which copies `c` into it, like the `Date` constructor in Step 3.
hint: `fahrenheit()` uses the same formula as `TempTools` in Step 1, with the field `celsius`. `isFreezing()` can return a comparison directly, like `isEven` in lesson 3 of Unit 1. `warmedBy` is like `scaled` in Step 4: it builds a new object.
hint: `return celsius <= 0;` for `isFreezing()`, and `return new Temperature(celsius + degrees);` for `warmedBy`.
Write a class `Temperature` that holds one temperature in degrees Celsius.

- A field `double celsius`.
- A constructor `Temperature(double c)`.
- `double fahrenheit()` returns the temperature in Fahrenheit.
- `boolean isFreezing()` is `true` when the temperature is 0 or below.
- `Temperature warmedBy(double degrees)` returns a new `Temperature`, `degrees` warmer. The original must not change.

For example, `new Temperature(100).fahrenheit()` is `212.0`.

~~~starter
class Temperature {
}
~~~
~~~check
Check.check("new Temperature(100).fahrenheit()", 212.0, () -> new Temperature(100).fahrenheit());
Check.check("new Temperature(-40).fahrenheit()", -40.0, () -> new Temperature(-40).fahrenheit());
Check.check("new Temperature(0).isFreezing()", true, () -> new Temperature(0).isFreezing());
Check.check("new Temperature(0.5).isFreezing()", false, () -> new Temperature(0.5).isFreezing());
Check.check("new Temperature(-3).isFreezing()", true, () -> new Temperature(-3).isFreezing());
Check.check("new Temperature(-5).warmedBy(10).celsius", 5.0, () -> new Temperature(-5).warmedBy(10).celsius);
Check.check("the original after warmedBy", -5.0, () -> { Temperature t = new Temperature(-5); t.warmedBy(10); return t.celsius; });
~~~
~~~solution
class Temperature {
    double celsius;

    Temperature(double c) {
        celsius = c;
    }

    double fahrenheit() {
        return celsius * 9 / 5 + 32;
    }

    boolean isFreezing() {
        return celsius <= 0;
    }

    Temperature warmedBy(double degrees) {
        return new Temperature(celsius + degrees);
    }
}
~~~
```

## Recap

- A **type** is a set of values plus operations. A utility class (`Math`) only holds `static` methods. A class like `Date` defines a new type.
- **Fields** are variables inside an object. `new` makes an object, and each object has its own copy of every field. Unset fields start at `0`, `0.0`, `false` or `null`.
- A **constructor** has the class's name and no return type. `new` calls it to set up the fields. If you write none, Java gives you a free one with no arguments.
- An **instance method** has no `static`. Call it on an object (`r.area()`) and it uses that object's fields. It can return a new object and leave the first one alone.
