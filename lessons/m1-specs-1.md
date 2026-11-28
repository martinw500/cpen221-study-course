# What the compiler checks, and what it cannot

```video
qJr1PjTt2S8 | Java is "strongly typed": what that means · Coding with John · 9 min
```

By the end of this lesson you can sort a mistake into one of three kinds: caught before the program runs, caught while it runs, or never caught. You will also see why code that compiles can still be wrong, which is why we write specifications.

## Step 1: A type is values plus operations

A **type** is two things together: a set of values, and the operations you are allowed to do on them.

- `int`: whole numbers from about -2.1 billion to 2.1 billion. You can add, subtract, multiply, divide and compare them. An `int` has no methods, so `n.length()` makes no sense.
- `String`: pieces of text. You can join them with `+` and call methods like `length()` and `charAt(i)`. You cannot multiply two strings.
- `boolean`: just `true` and `false`. You can use `&&`, `||` and `!`.

Every variable, parameter and return value in Java has a type, and you write it down. Java uses those types to check your code. The same symbol can mean different things for different types:

```java
int a = 5 + 3;           // 8: + adds two ints
String b = "5" + 3;      // "53": + joins when one side is a String
```

```quiz
What does this print?

~~~java
System.out.println("2" + 2 + 2);
~~~

= 222
= "222"
hint: Java does the `+` signs one at a time, from left to right. What is `"2" + 2` on its own?
hint: `"2" + 2` is the `String` `"22"`. Now `+ 2` again, with a `String` on the left.
> Java works left to right. `"2" + 2` has a `String` on the left, so `+` joins and gives `"22"`. Then `"22" + 2` joins again and gives `"222"`. The type of the values decides which operation `+` is.
```

```code
title: Total length
hint: A `String` has a `length()` method. An `int` does not.
hint: Call `length()` on each string and add the two results.
hint: `return a.length() + b.length();`
Write `static int totalLength(String a, String b)` that returns the length of `a` plus the length of `b`.

For example, `totalLength("hi", "you")` is `5`.

~~~starter
static int totalLength(String a, String b) {
    return 0;
}
~~~
~~~check
Check.check("totalLength(\"hi\", \"you\")", 5, () -> totalLength("hi", "you"));
Check.check("totalLength(\"\", \"abc\")", 3, () -> totalLength("", "abc"));
Check.check("totalLength(\"a\", \"b\")", 2, () -> totalLength("a", "b"));
~~~
~~~solution
static int totalLength(String a, String b) {
    return a.length() + b.length();
}
~~~
```

## Step 2: Static checks happen before the program runs

A **static check** is a check the compiler does by reading your code, before anything runs. If the compiler can see from the text alone that something is wrong, it refuses to build the program, and nothing runs until you fix it. This is the best case: you find the mistake at once.

Mistakes the compiler can see:

- a value of the wrong type: `int n = "four";`
- a method that the type does not have: `name.size()` when `String` has no `size()`
- a variable used before it has a value
- a method with a return type that can finish without returning

```java
static double total(double[] prices, int[] qty) {
    double sum;                          // no starting value
    for (int i = 0; i < prices.length; i++) {
        sum += prices[i] * qty[i];       // error: variable sum might not have been initialized
    }
    return sum;                          // the same error again
}
```

`sum += x` means `sum = sum + x`, so the first time round it reads `sum` before `sum` has any value. And if the arrays were empty, the loop would never run, so `return sum` would have nothing to return. The compiler sees both from the text alone, so it stops you and names the line of each problem.

```quiz
Which lines does the compiler reject? Select all.

- [x] `int x = "7";`
- [ ] `int[] a = new int[2]; a[5] = 1;` :: The compiler does not track array lengths. This compiles and fails only when it runs.
- [x] `String s = "hi"; s.size();`
- [ ] `String t = null; t.length();` :: This compiles. `t` is a `String`, and `String` has `length()`. The problem, that `t` points at nothing, only shows up when it runs.
- [x] `boolean b = 5;`

> The compiler rejects what it can prove wrong from the text: a `String` is not an `int`, `String` has no `size()`, and `5` is not a `boolean`. The array write and the `null` call are fine as far as types go. They depend on values that exist only while the program runs.
```

```code
title: Fix the compile error
hint: Read the error: "variable sum might not have been initialized".
hint: The variable needs a starting value before the loop.
hint: Change the first line to `double sum = 0;`.
This method should add up `prices[i] * qty[i]` for every item. It does not compile. Press Check first: instead of test results you get the compiler's message, which names the line and the problem. Then fix it.

~~~starter
static double total(double[] prices, int[] qty) {
    double sum;
    for (int i = 0; i < prices.length; i++) {
        sum += prices[i] * qty[i];
    }
    return sum;
}
~~~
~~~check
Check.check("total([2.0, 3.0], [1, 1])", 5.0, () -> total(new double[]{2.0, 3.0}, new int[]{1, 1}));
Check.check("total([1.5], [4])", 6.0, () -> total(new double[]{1.5}, new int[]{4}));
Check.check("total([], [])", 0.0, () -> total(new double[]{}, new int[]{}));
~~~
~~~solution
static double total(double[] prices, int[] qty) {
    double sum = 0;
    for (int i = 0; i < prices.length; i++) {
        sum += prices[i] * qty[i];
    }
    return sum;
}
~~~
```

## Step 3: Dynamic checks happen while it runs

Some mistakes depend on the actual values, and the compiler cannot know those. Java checks them **dynamically**: while the program runs, at the moment the bad thing happens. It stops the program and throws an exception.

You met most of these in Module 0:

- **`ArrayIndexOutOfBoundsException`**: you used an index that is not in the array.
- **`NullPointerException`**: you followed a `null` reference as if it were an object.
- **`ClassCastException`**: a cast to a type the object is not.
- **`ArithmeticException`**: an `int` divided by `0`.

```java
int[] a = new int[3];
int i = 3;
a[i] = 1;          // compiles; throws ArrayIndexOutOfBoundsException when it runs
```

The compiler would need to know that `i` is `3` at that line. In general it cannot. A dynamic check is better than nothing, but your program has already started, so a user may see it crash.

You can also add your own dynamic check: test the value yourself before you use it.

```java
static int firstOrZero(int[] a) {
    if (a.length == 0) return 0;     // our own check, before a[0]
    return a[0];
}
```

```quiz
This compiles. What happens when it runs?

~~~java
String name = null;
int n = 10 / 2;
int len = name.length();
int m = 10 / 0;
~~~

- [ ] It does not compile, because `name` is `null`. :: `null` is a legal value for a `String` variable, so the compiler accepts it. The problem only appears when `name.length()` runs.
- [x] `name.length()` throws `NullPointerException`, and the last line never runs.
- [ ] `10 / 0` throws `ArithmeticException`, and `name.length()` is fine. :: The lines run in order. `name.length()` comes first and stops the program, so `10 / 0` is never reached.
- [ ] Nothing goes wrong, and `len` is `0`. :: There is no such rule. Calling a method on `null` always throws.

> The program runs line by line. `10 / 2` is fine. Then `name.length()` follows a `null` arrow and throws, which ends the program before `10 / 0`. Both mistakes are dynamic: only running the code shows them.
```

```code
title: Item or zero
hint: Check the index yourself, before you use it.
hint: A valid index is at least `0` and less than `a.length`.
hint: `if (i < 0 || i >= a.length) return 0;` then `return a[i];`
Write `static int itemOrZero(int[] a, int i)`. It returns `a[i]`, or `0` when `i` is not a valid index of `a`.

For example, `itemOrZero(new int[]{4, 5}, 1)` is `5`, and `itemOrZero(new int[]{4, 5}, 2)` is `0`.

~~~starter
static int itemOrZero(int[] a, int i) {
    return a[i];
}
~~~
~~~check
Check.check("itemOrZero([4,5], 1)", 5, () -> itemOrZero(new int[]{4, 5}, 1));
Check.check("itemOrZero([4,5], 2)", 0, () -> itemOrZero(new int[]{4, 5}, 2));
Check.check("itemOrZero([4,5], -1)", 0, () -> itemOrZero(new int[]{4, 5}, -1));
Check.check("itemOrZero([], 0)", 0, () -> itemOrZero(new int[]{}, 0));
~~~
~~~solution
static int itemOrZero(int[] a, int i) {
    if (i < 0 || i >= a.length) return 0;
    return a[i];
}
~~~
```

## Step 4: Some mistakes are never caught

The third kind is the dangerous one. The program compiles. It runs to the end. It gives you an answer. The answer is just wrong, and nobody tells you.

```java
int big = Integer.MAX_VALUE + 1;   // -2147483648: an int wraps around, no error
int half = 7 / 2;                  // 3: int / int throws away the fraction
double d = 7 / 2;                  // 3.0: the division happens in int first
double e = 7 / 2.0;                // 3.5: one side is a double, so it is a double division
```

Java works out the right-hand side using the types of the values on the right. Only then does it store the result. The type of the variable on the left does not change how the sum is done. So `double d = 7 / 2;` is `3.0`, not `3.5`.

A wrong formula is the same kind of mistake: writing `sum = x` where you meant `sum += x`, or `<` where you meant `<=`. Java cannot know what you meant. It only knows that your code is legal.

```quiz
Which of these mistakes does Java never catch? Select all.

- [x] `int avg = total / count;` when you wanted `3.5` and `total` and `count` are `int`s.
- [ ] `int[] a = new int[3]; a[3] = 0;` :: The index `3` is outside the array, so Java throws `ArrayIndexOutOfBoundsException` when it runs. That is caught, but dynamically.
- [ ] `String s = 7;` :: A `String` variable cannot hold an `int`. The compiler rejects this.
- [x] `int big = Integer.MAX_VALUE + 1;`
- [ ] `String t = null; t.length();` :: This throws `NullPointerException` when it runs. It is caught, but dynamically.

> Integer division and overflow both give a legal answer that is not the one you wanted, so Java stays quiet. The array write and the `null` call are stopped while the program runs. The `String s = 7;` line is stopped before it runs.
```

```code
title: Add without overflow
hint: Run the checks. The last one adds two big numbers and gets a negative answer.
hint: Two `int`s are added as `int`s, and the result wraps around. Turn one of them into a `long` first.
hint: `return (long) a + b;` the cast is applied to `a` before the addition.
Write `static long add(int a, int b)` that returns `a + b` without overflow.

The starter has the trap: `a + b` is added as `int`s and only then widened to `long`.

~~~starter
static long add(int a, int b) {
    return a + b;
}
~~~
~~~check
Check.check("add(2, 3)", 5L, () -> add(2, 3));
Check.check("add(-4, 1)", -3L, () -> add(-4, 1));
Check.check("add(Integer.MAX_VALUE, 1)", 2147483648L, () -> add(Integer.MAX_VALUE, 1));
~~~
~~~solution
static long add(int a, int b) {
    return (long) a + b;
}
~~~
```

## Step 5: Types for your own ideas

Java checks types, so the more your types say, the more mistakes it can catch for you. Suppose a method takes a distance and a time, both as `double`:

```java
static double speed(double meters, double seconds) { ... }

speed(100, 9.58);   // right
speed(9.58, 100);   // swapped by mistake: it compiles, and the answer is wrong
```

Both arguments are `double`, so Java cannot tell them apart. This is a "never caught" mistake. Give each idea its own type and it becomes a static error. A **record** (Module 0) is a short way to do that:

```java
record Meters(double value) {}
record Seconds(double value) {}

static double speed(Meters d, Seconds t) { ... }

speed(new Meters(100), new Seconds(9.58));   // fine
speed(new Seconds(9.58), new Meters(100));   // does not compile: wrong types
```

A type only prevents the mixed-up calls that its design tells apart. The two `double`s are still both numbers. The records add the difference.

```quiz
`static void book(String passenger, String seat)`. A caller writes `book("14C", "Ada")`. When is this mistake caught?

- [ ] Statically: the compiler rejects it. :: Both parameters are `String` and both arguments are `String`, so every type check passes.
- [ ] Dynamically: it throws when it runs. :: Nothing in the call is illegal while running either. Both are valid strings.
- [x] Never, unless a test or a person notices it.

> The types match, so the compiler is happy, and nothing throws at run time. A passenger called "14C" gets seat "Ada". If seats had their own type, such as `record Seat(String code) {}`, the swap would not compile.
```

```code
mode: class
title: Meters and seconds
hint: Write two records, `Meters` and `Seconds`, each with one `double` component called `value`.
hint: `record Meters(double value) {}` and `record Seconds(double value) {}`.
hint: In `speed`, return `d.value() / t.value()`.
Write the records `Meters` and `Seconds`, each holding one `double` called `value`. Then write `static double speed(Meters d, Seconds t)` in class `Units`. It returns the distance divided by the time.

For example, `speed(new Meters(100), new Seconds(10))` is `10.0`.

~~~starter
class Units {
    static double speed(Meters d, Seconds t) {
        return 0;
    }
}
~~~
~~~check
Check.check("speed(Meters(100), Seconds(10))", 10.0, () -> Units.speed(new Meters(100), new Seconds(10)));
Check.check("speed(Meters(9), Seconds(3))", 3.0, () -> Units.speed(new Meters(9), new Seconds(3)));
Check.check("Meters(5).value()", 5.0, () -> new Meters(5).value());
~~~
~~~solution
record Meters(double value) {}
record Seconds(double value) {}

class Units {
    static double speed(Meters d, Seconds t) {
        return d.value() / t.value();
    }
}
~~~
```

## Step 6: Put it together: it compiles, so is it correct?

A common wrong belief is "it type-checks, so it works". Static typing only shows that the program obeys Java's type rules. It does not show that the formula, the algorithm or the idea is right.

Here is a method that compiles, runs and never crashes:

```java
static double average(int[] a) {
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;      // int / int, then widened to double
}
```

It is supposed to return the mean. For `{2, 4}` it returns `3.0`, which is right. For `{1, 2}` the true mean is `1.5`, but the method returns `1.0`. Nothing warns you. You only know it is wrong because you know what `average` is supposed to do. Writing that down exactly is what a specification is for, and the next lesson shows how.

```code
title: Find the input that exposes the bug
hint: The mean of `{1, 2}` is `1.5`, but this method gives `1.0`. Think about when `sum / a.length` has a fraction.
hint: With three numbers, you need a sum that is not a multiple of `3`.
hint: `return new int[]{1, 1, 2};` works: the sum is `4`, the true mean is `1.33...`, and the method gives `1.0`.
The method `average` below compiles and never crashes, but it is wrong for some arrays. Write `static int[] exposingInput()` that returns an array of **three** numbers where `average` gives a different answer than the true mean.

Do not change `average`. Just return an array that shows the bug.

~~~starter
static double average(int[] a) {
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;
}

static int[] exposingInput() {
    return new int[]{2, 4, 6};
}
~~~
~~~check
int[] in = exposingInput();
Check.check("your input has exactly three numbers", true, () -> in != null && in.length == 3);
Check.check("average is wrong on your input", true, () -> {
    double truth = 0;
    for (int x : in) truth += x;
    truth = truth / in.length;
    return average(in) != truth;
});
~~~
~~~solution
static double average(int[] a) {
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;
}

static int[] exposingInput() {
    return new int[]{1, 1, 2};
}
~~~
```

```quiz
`static String nearest(double latitude, double longitude)` returns the right city for `nearest(49.26, -123.25)`. Someone calls `nearest(-123.25, 49.26)`, the other way round. Which statement is true?

- [ ] The compiler rejects the call, because a latitude cannot be `-123.25`. :: The compiler only sees two `double`s. It knows nothing about what a latitude may be.
- [ ] Java throws an exception, because the numbers are out of range. :: Nothing in the code says what range is allowed, so Java has nothing to check against.
- [x] It compiles and runs, and the answer is wrong. A spec saying that the first argument is a latitude between -90 and 90 would let a reader, or a tool, see the mistake.

> Types cannot say "latitude between -90 and 90". A specification can. This is the gap between "it type-checks" and "it is correct", and specifications fill it.
```

## Recap

- A **type** is a set of values plus the operations allowed on them.
- **Static** checks happen before the program runs: wrong types, missing methods, variables used before they have a value.
- **Dynamic** checks happen while it runs: a bad index, `null`, a bad cast, dividing by `0`. They throw an exception.
- Some mistakes are **never** caught: `int` overflow, integer division, a wrong formula, two `double`s swapped.
- Your own types, like `Meters` and `Seconds`, turn some "never caught" mistakes into static ones.
- Compiling does not mean correct. A **specification** says what the method must do, so that a wrong answer can be found.
