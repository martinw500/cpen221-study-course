# Static methods

```video
v5p_SUfi710 | Java methods explained · Bro Code · 11 min
```

By the end of this lesson you can write and call methods that take parameters and return values, tell when two methods with the same name are different, and use the `Math` methods that later labs need.

## Step 1: The parts of a method

A **method** is a named piece of code you can run whenever you want. Here is one, with its parts named:

```java
static int square(int n) {
    return n * n;
}
```

- `static` goes on every method in this unit, the same way it does on `main`. Unit 2 of this module, Classes and objects, explains what it means and when to leave it out.
- `int` before the name is the **return type**: the type of the value the method gives back.
- `square` is the **name**.
- `(int n)` is the **parameter list**: what the method needs in order to work. Here it is one `int`, called `n` inside the method.
- The code in braces is the **body**. `return n * n;` ends the method and hands that value back.

The first line, up to the brace, is the **signature**. To run a method you **call** it: `square(5)` runs the body with `n` set to `5`, and the call is replaced by the answer, `25`.

```java
int x = square(5);                  // x is 25
System.out.println(square(3) + 1);  // 10
```

A method that gives nothing back has the return type `void`. It does its job (for example, printing) and has no `return` value:

```java
static void shout(String word) {
    System.out.println(word + "!");
}
```

Calling `shout("hey")` prints `hey!`. You cannot write `int x = shout("hey");`, because there is no value to store.

```code
title: Cube
hint: The method needs a `return` statement that sends a value back.
hint: A cube is `n * n * n`.
Write `static int cube(int n)` that returns `n` times `n` times `n`.

For example, `cube(3)` is `27`.

~~~starter
static int cube(int n) {
    return 0;
}
~~~
~~~check
Check.check("cube(3)", 27, () -> cube(3));
Check.check("cube(0)", 0, () -> cube(0));
Check.check("cube(-2)", -8, () -> cube(-2));
~~~
~~~solution
static int cube(int n) {
    return n * n * n;
}
~~~
```

```code
title: Say hello
hint: This method returns nothing, so it prints instead, like `shout`.
hint: Join three pieces with `+`: the text `"Hello, "`, then `name`, then `"!"`.
hint: The body is one line: `System.out.println("Hello, " + name + "!");`
Write `static void greet(String name)` that prints `Hello, ` then the name then `!`, and starts a new line.

For example, `greet("Ana")` prints `Hello, Ana!`.

~~~starter
static void greet(String name) {
}
~~~
~~~check
Check.check("output of greet(\"Ana\")", "Hello, Ana!\n", () -> Check.capture(() -> greet("Ana")));
Check.check("output of greet(\"Sam\")", "Hello, Sam!\n", () -> Check.capture(() -> greet("Sam")));
~~~
~~~solution
static void greet(String name) {
    System.out.println("Hello, " + name + "!");
}
~~~
```

```quiz
Which method can be used like this: `int r = f(4);`?

- [ ] `static void f(int n) { System.out.println(n); }` :: A `void` method returns no value, so there is nothing to put in `r`.
- [x] `static int f(int n) { return n + 1; }`
- [ ] `static String f(int n) { return "n"; }` :: It returns a `String`, and `r` is an `int`. The return type must match what you store.

> The return type says what comes back. `int r = f(4);` needs a method that returns an `int`. A `void` method returns nothing, and a `String` cannot go into an `int` variable.
```

## Step 2: What happens when you call a method

Each call to a method gets its own fresh **local variables**: its parameters, plus any variables made inside its body. Java keeps them in a **frame**, a small private box for that one call. When the method returns, the frame is thrown away, and its variables go with it.

Frames pile up like plates on the **call stack**. When `main` calls `square(5)`, `square`'s frame goes on top of `main`'s. Only the top one runs. When `square` returns, its frame comes off and `main` carries on. You will use this picture again in Module 3, Recursion and streams.

Each **argument** (the value you pass in a call) is **copied** into the matching parameter. For primitive types such as `int`, the method works on its own copy, so it can never change the caller's variable:

```java
static void bump(int n) {
    n = n + 1;                 // changes only this method's own n
}

public static void main(String[] args) {
    int a = 5;
    bump(a);
    System.out.println(a);     // still 5
}
```

If you want the caller to get a new value, **return it** and store the result. (From here on, short examples leave out the `main` around lines like these.)

```java
static int bumped(int n) {
    return n + 1;
}

int a = 5;
a = bumped(a);                 // a is now 6
```

Methods can call other methods. A call is just a value, so it can go anywhere a value can. An argument can also be a calculation, such as `2 + 1`. Java works it out first, then passes the answer:

```java
static int sumOfSquares(int a, int b) {
    return square(a) + square(b);    // two calls, then add
}

square(2 + 1)                        // 2 + 1 is 3 first, so this is 9
```

```quiz
What does this print?

~~~java
static int addTen(int n) {
    n = n + 10;
    return n;
}

int x = 1;
addTen(x);
System.out.println(x);
~~~

- [ ] `11` :: `addTen` returns 11, but the result is thrown away, and `x` itself was never changed. The method worked on a copy of `x`.
- [x] `1`
- [ ] `10` :: Nothing adds 10 to `x`. The method has its own `n`, a copy of `x`.

> `n` is a copy of `x`, so changing `n` does not change `x`. The return value `11` is thrown away because the call is not stored anywhere. To keep it you would write `x = addTen(x);`.
```

```code
title: Return, don't just change
hint: Press Check and read the error. The checks use the answer of `addFive`, but the method is `void`.
hint: Change `void` to `int`. A method must `return` a value to give it back.
hint: Replace the body with `return n + 5;`.
This method tries to add 5 to a number, but a method cannot change its caller's variable. Fix it so it returns the result instead.

For example, `addFive(10)` should be `15`.

~~~starter
static void addFive(int n) {
    n = n + 5;
}
~~~
~~~check
Check.check("addFive(10)", 15, () -> addFive(10));
Check.check("addFive(-5)", 0, () -> addFive(-5));
~~~
~~~solution
static int addFive(int n) {
    return n + 5;
}
~~~
```

```code
title: Call another method
hint: This is not `sumOfSquares`. Add the two numbers first, then square the total once.
hint: The argument to `square` can be the sum itself, like `square(2 + 1)`.
hint: `return square(a + b);`
Write `static int squareOfSum(int a, int b)` that adds `a` and `b`, then returns that total squared. Call the `square` method given in the editor.

For example, `squareOfSum(3, 4)` is `49`, because 3 + 4 is 7 and 7 squared is 49.

~~~starter
static int square(int n) {
    return n * n;
}

static int squareOfSum(int a, int b) {
    return 0;
}
~~~
~~~check
Check.check("squareOfSum(3, 4)", 49, () -> squareOfSum(3, 4));
Check.check("squareOfSum(0, 5)", 25, () -> squareOfSum(0, 5));
Check.check("squareOfSum(-2, 1)", 1, () -> squareOfSum(-2, 1));
~~~
~~~solution
static int square(int n) {
    return n * n;
}

static int squareOfSum(int a, int b) {
    return square(a + b);
}
~~~
```

## Step 3: Same name, different parameters

Java lets two methods share a name if their parameter lists differ. This is **overloading**. Java looks at the arguments in each call and picks the method whose parameters fit.

```java
static String describe(int n) {
    return "int " + n;
}

static String describe(String s) {
    return "text " + s;
}

describe(7)       // "int 7"
describe("hi")    // "text hi"
```

The parameters can differ in **type**, as above, or in **how many** there are:

```java
static int add(int a, int b)        { return a + b; }
static int add(int a, int b, int c) { return a + b + c; }

add(1, 2)       // two arguments, so the first one: 3
add(1, 2, 3)    // three arguments, so the second one: 6
```

The return type alone is not enough. Two methods that differ only in return type are an error, because a call like `add(1, 2)` would not tell Java which one you meant.

You have used overloading already: `System.out.println` works for text, ints, doubles and more, because there is one `println` for each type.

```quiz
Which pair of methods can live in the same class together?

- [ ] `static int f(int n)` and `static double f(int n)` :: The parameter lists are identical. Only the return type differs, and that does not let Java choose a method at a call like `f(3)`.
- [ ] `static int f(int n)` and `static int f(int m)` :: Both take one `int`, so to Java they are the same method. A call like `f(3)` fits both. A parameter's name does not count.
- [x] `static int f(int n)` and `static int f(int a, int b)`
- [ ] `static void f(int n)` and `static int f(int n)` :: Same parameter list again. A different return type is not enough.

> Overloaded methods must have different parameter lists: different types, or a different number of them. A different return type or a different parameter name changes nothing about which method a call means.
```

```code
title: Area of a square or a rectangle
hint: You need two methods, both named `area`, like the two `add` methods. Java tells them apart by how many parameters they take.
hint: Keep the one with `int side`. Below it, add a second `area` with the parameters `int width, int height`.
hint: A square is `side * side`. A rectangle is `width * height`.
Write two overloaded methods: `static int area(int side)` returns the area of a square, and `static int area(int width, int height)` returns the area of a rectangle.

For example, `area(4)` is `16` and `area(3, 5)` is `15`.

~~~starter
static int area(int side) {
    return 0;
}
~~~
~~~check
Check.check("area(4)", 16, () -> area(4));
Check.check("area(3, 5)", 15, () -> area(3, 5));
Check.check("area(1, 7)", 7, () -> area(1, 7));
~~~
~~~solution
static int area(int side) {
    return side * side;
}

static int area(int width, int height) {
    return width * height;
}
~~~
```

## Step 4: The Math class

Java comes with a class called `Math` full of ready-made methods. It is a **utility class**: a class that only holds static methods. To call one, write the class name, a dot, then the method:

```java
Math.abs(-7)          // 7      absolute value (the minus sign removed)
Math.max(3, 9)        // 9      the larger one
Math.min(3, 9)        // 3      the smaller one
Math.pow(2, 10)       // 1024.0 (2 to the power 10)
Math.sqrt(49)         // 7.0    square root
Math.ceil(4.2)        // 5.0    round up to a whole number
```

`pow`, `sqrt` and `ceil` return a **`double`**, even when the answer looks whole. To get an `int`, **cast** it, as in lesson 1: `(int) Math.ceil(4.2)` is `5`. Casting a `double` to an `int` drops the fraction.

A trap: `Math.ceil(7 / 2)` is `3.0`, not `4.0`. The `7 / 2` is int division, so it is already `3` when `ceil` sees it. Make it a `double` division first: `Math.ceil(7 / 2.0)` is `4.0`.

```quiz
Which of these give exactly `3.0`? Select all.

- [x] `Math.ceil(2.5)`
- [ ] `Math.ceil(5 / 2)` :: `5 / 2` is int division, so it is already `2` when `ceil` sees it. The answer is `2.0`.
- [x] `Math.ceil(5 / 2.0)`
- [ ] `(int) Math.ceil(2.5)` :: `Math.ceil(2.5)` is `3.0`, but the cast turns it into the `int` `3`, with no `.0`.
- [x] `Math.sqrt(9)`

> `ceil` rounds a `double` up and gives back a `double`, so `Math.ceil(2.5)` and `Math.ceil(5 / 2.0)` are both `3.0`. `Math.sqrt(9)` is `3.0` too, because `sqrt` always returns a `double`. `Math.ceil(5 / 2)` goes wrong before `ceil` runs: int division makes it `2`. The cast in `(int) Math.ceil(2.5)` makes it the `int` `3`.
```

```code
title: Distance between two numbers
hint: The distance is never negative, whichever number is larger.
hint: Subtract, then use the `Math` method that removes a minus sign.
hint: `return Math.abs(a - b);`
Write `static int distance(int a, int b)` that returns how far apart `a` and `b` are on the number line.

For example, `distance(3, 10)` is `7`, and `distance(10, 3)` is `7` too.

~~~starter
static int distance(int a, int b) {
    return 0;
}
~~~
~~~check
Check.check("distance(3, 10)", 7, () -> distance(3, 10));
Check.check("distance(10, 3)", 7, () -> distance(10, 3));
Check.check("distance(-4, 2)", 6, () -> distance(-4, 2));
Check.check("distance(5, 5)", 0, () -> distance(5, 5));
~~~
~~~solution
static int distance(int a, int b) {
    return Math.abs(a - b);
}
~~~
```

## Step 5: Remainders of negative numbers

In lesson 1 you used `%` on positive numbers. When the left number is negative, `%` gives a negative answer. The rule: work it out as if both numbers were positive, then give the answer the **sign of the left number**.

```java
7 % 3     //  1
-7 % 3    // -1    7 % 3 is 1, and the left number is negative
-1 % 2    // -1
```

A negative answer is a problem when you want a position, such as a seat number. `Math.floorMod(a, b)` fixes that. Its answer is always from `0` up to `b - 1`. The rule: if `a % b` is negative, `floorMod` adds `b` to it. Otherwise the two give the same answer.

```java
Math.floorMod(7, 3)     // 1    same as 7 % 3
Math.floorMod(-7, 3)    // 2    -7 % 3 is -1, and -1 + 3 is 2
Math.floorMod(-1, 2)    // 1    -1 % 2 is -1, and -1 + 2 is 1
```

All of this is for a positive `b`. Here `b` is a count, such as the number of seats, so it is always positive.

That makes `floorMod` the tool for going round a circle. With 5 seats numbered 0 to 4, one step back from seat 0 is `Math.floorMod(0 - 1, 5)`, which is seat 4.

```quiz
What does `-9 % 4` give, and what does `Math.floorMod(-9, 4)` give?

- [ ] `-1` and `-1` :: `floorMod` never gives a negative answer when the second number is positive. Here the `%` answer is negative, so `floorMod` adds `4`.
- [x] `-1` and `3`
- [ ] `1` and `3` :: `%` gives the answer the sign of the left number. `9 % 4` is `1`, and the left number is negative, so `-9 % 4` is `-1`.
- [ ] `-1` and `1` :: `floorMod` does not just drop the minus sign. It adds `4` to the `-1`.
- [ ] `3` and `3` :: `%` keeps the minus sign when the left number is negative, so `-9 % 4` is not `3`.

> First `%`: `9 % 4` is `1`, and the left number is negative, so `-9 % 4` is `-1`. Then `floorMod`: that answer is negative, so add `4`, and `-1 + 4` is `3`. Check it on a circle of 4 seats: going 9 steps back from seat 0 is two full laps (8 steps) and 1 more step, which lands on seat 3.
```

```code
title: Wrap around
hint: The starter uses `%`. Press Check: `-1 % 5` is `-1`, which is not a seat number.
hint: Use the `Math` method that always gives an answer from `0` to `size - 1`.
hint: `return Math.floorMod(index, size);`
Seats in a circle of `size` seats are numbered `0` to `size - 1`. Write `static int wrap(int index, int size)` that turns any whole number `index` into the seat it lands on, going round the circle in either direction.

For example, `wrap(7, 5)` is `2`, and `wrap(-1, 5)` is `4`.

~~~starter
static int wrap(int index, int size) {
    return index % size;
}
~~~
~~~check
Check.check("wrap(7, 5)", 2, () -> wrap(7, 5));
Check.check("wrap(-1, 5)", 4, () -> wrap(-1, 5));
Check.check("wrap(0, 5)", 0, () -> wrap(0, 5));
Check.check("wrap(-12, 5)", 3, () -> wrap(-12, 5));
~~~
~~~solution
static int wrap(int index, int size) {
    return Math.floorMod(index, size);
}
~~~
```

## Step 6: Put it together

Real programs are made of small methods that call each other. Use the methods from this lesson to finish two small jobs.

First, a triangle. A **right triangle** has one square corner, like the corner of a page. Its longest side, across from that corner, is the **hypotenuse**. If the two shorter sides are `a` and `b`, the hypotenuse is the square root of `a * a + b * b` (this is Pythagoras' rule). For sides 3 and 4: `9 + 16` is `25`, and the square root of 25 is `5`.

```code
title: Hypotenuse
hint: Follow the rule above: square each short side, add the two, then take the square root.
hint: `square` is given. Add `square(a) + square(b)`, then take the square root with a `Math` method.
hint: `return Math.sqrt(square(a) + square(b));`
Write `static double hypot(double a, double b)` that returns the hypotenuse of a right triangle whose two shorter sides are `a` and `b`. Use the `square` method that is given.

For example, `hypot(3, 4)` is `5.0`.

~~~starter
static double square(double x) {
    return x * x;
}

static double hypot(double a, double b) {
    return 0;
}
~~~
~~~check
Check.check("hypot(3, 4)", 5.0, () -> hypot(3, 4));
Check.check("hypot(5, 12)", 13.0, () -> hypot(5, 12));
Check.check("hypot(0, 2)", 2.0, () -> hypot(0, 2));
Check.check("hypot(1, 1)", Math.sqrt(2), () -> hypot(1, 1));
~~~
~~~solution
static double square(double x) {
    return x * x;
}

static double hypot(double a, double b) {
    return Math.sqrt(square(a) + square(b));
}
~~~
```

Second, dividing and rounding up. If 7 people need rides and each car takes 2, you need 4 cars, not 3. Plain `7 / 2` drops the fraction and gives `3`.

```code
title: Divide and round up
hint: Plain `a / b` drops the fraction, so `7 / 2` is `3`. You need the `3.5` first, then round it up.
hint: Make it a `double` division with `(double) a / b`, round up with `Math.ceil`, then cast the result back to `int`.
hint: `return (int) Math.ceil((double) a / b);`
Write `static int ceilDiv(int a, int b)` that divides `a` by `b` and rounds up to a whole number. Assume `a` is 0 or more and `b` is more than 0.

For example, `ceilDiv(7, 2)` is `4`, `ceilDiv(6, 3)` is `2` and `ceilDiv(0, 5)` is `0`.

~~~starter
static int ceilDiv(int a, int b) {
    return a / b;
}
~~~
~~~check
Check.check("ceilDiv(7, 2)", 4, () -> ceilDiv(7, 2));
Check.check("ceilDiv(6, 3)", 2, () -> ceilDiv(6, 3));
Check.check("ceilDiv(1, 5)", 1, () -> ceilDiv(1, 5));
Check.check("ceilDiv(0, 5)", 0, () -> ceilDiv(0, 5));
~~~
~~~solution
static int ceilDiv(int a, int b) {
    return (int) Math.ceil((double) a / b);
}
~~~
```

## Recap

- A method has a return type, a name, parameters and a body. `return` hands a value back. `void` means nothing is returned.
- Each call gets its own frame of local variables on the call stack. Primitive arguments are copied, so a method cannot change the caller's variable. Return the new value and store it.
- Overloading: the same name with different parameter lists (types or number). The return type alone does not count.
- `Math` is a utility class of static methods: `abs`, `max`, `min`, `pow`, `sqrt` and `ceil`. `pow`, `sqrt` and `ceil` return `double`, so cast with `(int)` when you need an `int`.
- `%` takes the sign of the left number, so `-7 % 3` is `-1`. For a positive `b`, `Math.floorMod(a, b)` always lands from `0` to `b - 1`.
