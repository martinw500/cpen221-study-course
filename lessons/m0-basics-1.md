# From source code to a running program

```video
P-_Nzi_mCRo | The main method explained · Coding with John · 7 min
WQ7mvQFSmYc | Primitive data types · Coding with John · 10 min
```

By the end of this lesson you can say how Java code becomes a running program, write a `main` that prints, declare variables of the basic types, and predict what `int` arithmetic gives.

## Step 1: From source code to a running program

You write Java as text in a `.java` file. This text is called **source code**. A computer cannot run it directly. Two tools sit in between:

1. The **compiler**, `javac`, reads your source code and checks it. If it is valid, it writes **bytecode** into a `.class` file. Bytecode is a simple set of instructions made for Java, not for any one computer.
2. The **JVM** (Java Virtual Machine) reads the bytecode and runs it. As it goes, it turns the bytecode into **machine code**: the instructions that this particular computer understands.

The **JDK** (Java Development Kit) is the package you install to get both tools. It also comes with Java's **standard library**, a large set of ready-made code, such as the code that prints text. This course uses Java 25.

```text
Hello.java  --javac-->  Hello.class  --JVM-->  program runs
 (source)               (bytecode)
```

Every kind of computer (Windows, Mac, Linux) has its own JVM. So the same `.class` file runs on all of them. You compile once, and each JVM does the translation for its own machine.

Because the compiler runs first, it catches many mistakes before anything runs. Here is one. In Java, every variable (a named value) has a **type** that says what kind of value it holds, such as a whole number or text. `int n = "five";` sets up `n` to hold a whole number (`int`), then tries to store the text `"five"` in it. The compiler refuses. Step 3 covers types properly.

Mistakes the compiler catches are **compile-time** errors. Mistakes that only show up while the program runs, such as dividing a whole number by zero, are **run-time** errors.

```quiz
You write `int n = "five";` in a Java file. Which tool reports the problem, and when?

- [ ] The JVM, while the program is running :: The JVM only sees bytecode, and bytecode is only produced if the compiler accepted your code. This line never gets that far.
- [x] `javac`, before the program is run at all
- [ ] Nobody: Java turns `"five"` into `5` :: Java never turns words into numbers on its own. The type of `n` is `int`, and text does not fit in it.
- [ ] The computer's processor, as the program finishes :: The processor only runs machine code. A type error is found much earlier, by the compiler.

> The compiler checks types before it writes any bytecode. `int n = "five";` puts text into a number variable, so `javac` stops with an error and no `.class` file is made. Catching mistakes at this stage is a big reason people like Java.
```

```quiz
Why can one `Hello.class` file run on a Windows laptop and on a Mac?

- [ ] `javac` writes a separate `.class` file for each kind of computer :: It writes one bytecode file. It does not know which computer will run it.
- [x] Each computer has its own JVM, which turns the same bytecode into instructions for that machine.
- [ ] Bytecode is the instruction set that every processor understands :: Processors differ. Bytecode is made for the JVM, and the JVM is what bridges the gap.

> Bytecode is written for the JVM, not for a processor. Each platform has its own JVM that translates bytecode for the machine it sits on. That is why you compile once and run anywhere.
```

## Step 2: The main method and printing

A Java program starts running at `main`. `main` is a **method**: a named block of code. (Lesson 2 of this unit, Static methods, teaches methods properly.) Here is the smallest complete program:

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, CPEN 221");
    }
}
```

Read it piece by piece:

- `public class Hello { ... }` is a **class**. All Java code lives inside a class. For now, think of it as the box that holds the program. The **braces** `{` and `}` mark where the box starts and ends. A `public` class must sit in a file with the same name: `Hello.java`.
- `public static void main(String[] args)` is the exact line Java looks for, so copy it as it is. `void` means `main` gives no value back. `String[] args` holds extra words typed when the program starts; this course does not use them. Unit 2 of this module, Classes and objects, explains `static`.
- `System.out.println("...")` prints the text in quotes, then ends the line. `System.out.print("...")` prints the text and stays on the same line.

Each instruction, such as a `println` line, is a **statement**. A statement ends with `;`.

Newer versions of Java also accept a short `void main()` with no class around it. You may see that online. This course writes the classic form.

On this page you only write the **body** of `main`: the statements between its braces. The page supplies the rest.

```java
System.out.print("Hi ");
System.out.print("there");
System.out.println("!");
System.out.println("Bye");
```

That prints:

```text
Hi there!
Bye
```

How the coding boxes work: type your code and press **Check**. Each test shows as a pass or a fail, and a fail shows what was expected and what your code gave. If the code does not compile, you see the compiler's error instead. Each failed try shows one more hint; after two tries you can open the solution.

```code
title: Print two lines
mode: main
hint: Use `System.out.println(...)` once for each line.
hint: The text goes inside double quotes, and it must match exactly, including the comma and the capital letters.
Write statements that print exactly these two lines:

~~~text
Hello, CPEN 221
Welcome to Java
~~~

~~~starter
~~~
~~~check
Check.check("printed output", "Hello, CPEN 221\nWelcome to Java\n", () -> Check.capture(Main::studentMain));
~~~
~~~solution
System.out.println("Hello, CPEN 221");
System.out.println("Welcome to Java");
~~~
```

```code
title: Fix print and println
mode: main
hint: Press Check and compare what it printed with what you want. `println` ends the line after its text; `print` does not.
hint: `Name: ` and `Ada` belong on the same line, so the line must not end after `Name: `. It must end after `Ada`.
hint: Make the first statement `System.out.print("Name: ");` and the second `System.out.println("Ada");`.
This code should print exactly the two lines below, but the line breaks are in the wrong places. Fix it by changing `print` to `println` or back. Do not change the text in quotes.

~~~text
Name: Ada
Done
~~~

~~~starter
System.out.println("Name: ");
System.out.print("Ada");
System.out.println("Done");
~~~
~~~check
Check.check("printed output", "Name: Ada\nDone\n", () -> Check.capture(Main::studentMain));
~~~
~~~solution
System.out.print("Name: ");
System.out.println("Ada");
System.out.println("Done");
~~~
```

```quiz
A file `Hello.java` contains `public class Greeter { ... }`. What happens when you compile it?

- [x] The compiler reports an error: a `public` class `Greeter` must be in a file named `Greeter.java`.
- [ ] It compiles, and the program is called `Greeter` :: The file name and the public class name must match. The compiler checks this.
- [ ] It compiles, and the program is called `Hello` :: The compiler does not rename anything. It stops with an error instead.

> A `public` class must be in a file with the same name. This is a compile-time error, caught before anything runs.
```

## Step 3: Variables and types

A **variable** is a named box that holds one value. You **declare** it by giving its type and its name, and you can set its value in the same line:

```java
int count = 3;               // whole number, up to about 2.1 billion
long big = 9_000_000_000L;   // bigger whole number
double price = 4.99;         // number with a decimal point
boolean done = false;        // true or false
char grade = 'A';            // one character, in single quotes
String name = "Ada";         // text, in double quotes
```

Two details in the `long` line. The underscores only make the number easier to read, like commas, and Java ignores them. The `L` at the end marks the number as a `long`. Without it, Java treats a whole number as an `int`, and 9 billion is too big for an `int`.

The first five are **primitive types**: the basic kinds of value built into Java (numbers, true/false, and single characters). `String` is not a primitive. It is a class from the standard library, and lesson 5 of this unit, Strings and characters, covers it. The type is fixed once you declare it: `count` can hold only whole numbers from then on.

A small type fits in a bigger one: an `int` value can go into a `double` or a `long`. The other way round does not compile, because it could lose information (`int n = 4.99;` is an error). Step 5 shows how to force it.

Writing `var count = 3;` lets Java work out the type from the value. It is still `int`, and fixed.

The `+` sign joins text to anything else: `"Ada is " + 19` makes `"Ada is 19"`. You can print the result.

```java
String name = "Ada";
int age = 19;
System.out.println(name + " is " + age);   // Ada is 19
```

```code
title: Name and age
mode: main
hint: Declare the two variables first: a `String` for the name and an `int` for the age.
hint: `String name = "Ada";` and `int age = 19;` as the first two lines.
hint: Then `System.out.println(name + " is " + age + " years old");`.
Declare a `String` variable `name` set to `"Ada"` and an `int` variable `age` set to `19`. Then print this line, built from the variables with `+`:

~~~text
Ada is 19 years old
~~~

~~~starter
~~~
~~~check
Check.check("printed output", "Ada is 19 years old\n", () -> Check.capture(Main::studentMain));
~~~
~~~solution
String name = "Ada";
int age = 19;
System.out.println(name + " is " + age + " years old");
~~~
```

```code
title: Fix the types
mode: main
hint: Press Check and read the first error. It names a line where the value does not fit the declared type.
hint: `4.99` has a decimal point, so it needs a `double`. `'A'` in single quotes is a `char`. `true` is a `boolean`.
hint: The first three lines become `double price = 4.99;`, `char grade = 'A';` and `boolean done = true;`.
These lines do not compile because each variable has the wrong type for its value. Change only the type at the start of each of the first three lines; the values are already right. Then the program prints:

~~~text
4.99
A
true
~~~

~~~starter
int price = 4.99;
String grade = 'A';
String done = true;
System.out.println(price);
System.out.println(grade);
System.out.println(done);
~~~
~~~check
Check.check("printed output", "4.99\nA\ntrue\n", () -> Check.capture(Main::studentMain));
~~~
~~~solution
double price = 4.99;
char grade = 'A';
boolean done = true;
System.out.println(price);
System.out.println(grade);
System.out.println(done);
~~~
```

```quiz
Which declaration does **not** compile?

- [ ] `double d = 5;` :: A whole number fits in a `double`, so this is fine. `d` holds `5.0`.
- [ ] `long big = 5;` :: An `int` value fits in a `long`, so this is fine.
- [x] `int n = 5.5;`
- [ ] `char c = 'x';` :: Single quotes make a `char`, so this is fine.

> A `double` cannot go into an `int` because the `.5` would be lost, so Java refuses. Going the other way (whole number into `double` or `long`) loses nothing, so it is allowed.
```

## Step 4: Int division and remainder

Java's arithmetic operators are `+`, `-`, `*`, `/` and `%`. `%` gives the **remainder**: what is left over after dividing. As in maths, `*`, `/` and `%` happen before `+` and `-`, and operators at the same level go left to right. Brackets change the order.

The key rule: **an operation on two `int`s gives an `int`**. So `/` on two ints drops the fraction. It does not round to the nearest whole number; it just drops whatever comes after the decimal point.

```java
7 / 2        // 3     3.5 with the .5 dropped
7 % 2        // 1     7 = 3 * 2 + 1
9 / 10       // 0     0.9 with the .9 dropped, even though it is close to 1
-7 / 2       // -3    -3.5 with the .5 dropped
```

Together, `/` and `%` split a number apart. Dividing by 100 drops the last two digits, and `% 100` keeps only those two digits:

```java
1234 / 100   // 12    because 1234 = 12 * 100 + 34
1234 % 100   // 34
```

```quiz
What does this print?

~~~java
int x = 17;
System.out.println(x / 5 + " " + x % 5);
~~~

- [ ] `3.4 2` :: Both `x` and `5` are ints, so `x / 5` is int division and drops the `.4`.
- [x] `3 2`
- [ ] `3 3` :: 17 divided by 5 is 3 with 2 left over. `%` gives the 2 left over, not another 3.
- [ ] `2 3` :: The quotient comes first (`/`, 3), then the remainder (`%`, 2).

> `17 = 3 * 5 + 2`. Int division gives the 3 and `%` gives the 2. `/` and `%` are done before the `+` that joins the pieces.
```

The next box asks you to finish a **method**: a named piece of code that takes values in and gives one value back. Here is one:

```java
static int twice(int n) {
    return n * 2;
}
```

The first line, the **signature**, says the method is called `twice`, takes one `int` called `n`, and gives back an `int`. The starter always gives you the signature. Keep `static` at the front; Unit 2 of this module, Classes and objects, explains it. The key line is `return n * 2;`. `return` gives back the value after it. When the page checks `twice(5)`, `n` is `5`, so `twice` gives back `10`. You only change what comes after `return`. Lesson 2 of this unit, Static methods, teaches the rest.

```code
title: Last digit and the rest
hint: Look at the `1234 % 100` example above. You want one digit here, not two.
hint: `lastDigit` is `n % 10`. For `dropLastDigit`, which operator drops the part after the division?
hint: `dropLastDigit` is `n / 10`, because int division drops the fraction. For example, `1234 / 10` is `123`.
Finish two methods. `lastDigit(n)` returns the last digit of `n`, and `dropLastDigit(n)` returns `n` without its last digit. Assume `n` is 0 or more.

For example, `lastDigit(1234)` is `4` and `dropLastDigit(1234)` is `123`.

~~~starter
static int lastDigit(int n) {
    return 0;
}

static int dropLastDigit(int n) {
    return 0;
}
~~~
~~~check
Check.check("lastDigit(1234)", 4, () -> lastDigit(1234));
Check.check("lastDigit(70)", 0, () -> lastDigit(70));
Check.check("lastDigit(9)", 9, () -> lastDigit(9));
Check.check("dropLastDigit(1234)", 123, () -> dropLastDigit(1234));
Check.check("dropLastDigit(70)", 7, () -> dropLastDigit(70));
Check.check("dropLastDigit(9)", 0, () -> dropLastDigit(9));
~~~
~~~solution
static int lastDigit(int n) {
    return n % 10;
}

static int dropLastDigit(int n) {
    return n / 10;
}
~~~
```

## Step 5: Keeping the fraction with double and casts

If at least one side of `/` is a `double`, the answer is a `double`, and the fraction stays: `7 / 2.0` is `3.5`.

With two `int` variables you cannot just add `.0`. Use a **cast** instead: a type in brackets, such as `(double)`, turns the value right after it into that type. It applies to that one thing only, so where the brackets go matters:

```java
int a = 7, b = 2;    // two int variables declared in one line
(double) a / b       // 3.5   a becomes 7.0 first, then 7.0 / 2
(double) (a / b)     // 3.0   a / b is 3 first, then 3 becomes 3.0
```

A cast also works the other way: `(int) 4.99` is `4`, with the fraction dropped. So `int n = 4.99;` does not compile, but `int n = (int) 4.99;` does.

```quiz
`int a = 7, b = 2;` Which expressions give `3.5`? Select all.

- [x] `(double) a / b`
- [ ] `(double) (a / b)` :: `a / b` is int division and is already `3` before the cast. The cast then turns that 3 into `3.0`.
- [ ] `a / b` :: Two ints give an int, so this is `3`.
- [x] `a / (double) b`

> The fraction survives only if one side is a `double` at the moment of the division. `(double) a / b` and `a / (double) b` both make that happen. In `(double) (a / b)` the damage is done before the cast.
```

```code
title: Average of two ints
hint: Dividing two ints drops the fraction, so one side must be a `double` at the moment you divide.
hint: Keep the brackets around `a + b`, and divide by `2.0` instead of `2`.
hint: `return (a + b) / 2.0;` does it. `(double) (a + b) / 2` also works.
Finish `static double average(int a, int b)` so it returns the exact average of `a` and `b`, with the fraction kept.

For example, `average(7, 2)` is `4.5`, and `average(4, 6)` is `5.0`.

~~~starter
static double average(int a, int b) {
    return (a + b) / 2;
}
~~~
~~~check
Check.check("average(7, 2)", 4.5, () -> average(7, 2));
Check.check("average(4, 6)", 5.0, () -> average(4, 6));
Check.check("average(-3, 2)", -0.5, () -> average(-3, 2));
Check.check("average(0, 1)", 0.5, () -> average(0, 1));
~~~
~~~solution
static double average(int a, int b) {
    return (a + b) / 2.0;
}
~~~
```

## Step 6: Changing a variable, and overflow

A variable can get a new value later. Write its name, `=`, and the new value, with no type in front. The right side is worked out first, using the old value:

```java
int x = 10;
x = x + 5;    // takes the old x (10), adds 5, stores 15 back in x
x += 5;       // short for x = x + 5, so x is now 20
x++;          // short for x = x + 1, so x is now 21
```

```quiz
What does this print?

~~~java
int x = 4;
x += 3;
x++;
x = x * 2;
System.out.println(x);
~~~

= 16
hint: Go one line at a time and write down `x` after each line.
hint: After `x += 3`, `x` is 7. After `x++`, it is 8.

> `x` goes 4, then 7 (`+= 3`), then 8 (`++`), then 16 (`* 2`). Each line starts from the value the line before it left behind.
```

An `int` also has a limit. It is stored in 32 **bits** (binary digits, each one a 0 or a 1), and 32 bits can hold only so many values: from -2147483648 up to 2147483647. Java gives the largest one a name, `Integer.MAX_VALUE`. Go past it and the number **wraps around** to the most negative `int`, the way a car's odometer rolls over from 999999 to 000000. There is no error.

```java
int big = Integer.MAX_VALUE;   // 2147483647
big = big + 1;                 // -2147483648
```

```quiz
What does this print?

~~~java
int n = Integer.MAX_VALUE;
n += 2;
System.out.println(n);
~~~

- [ ] `2147483649` :: That does not fit in 32 bits, so an `int` cannot hold it.
- [ ] `-2147483648` :: That is where `MAX_VALUE + 1` lands. The second `+ 1` moves one more step up from there.
- [x] `-2147483647`
- [ ] Nothing, because it crashes :: Java does not stop on `int` overflow. The result just wraps around, silently.

> The first `+ 1` wraps from the largest `int` to the smallest, `-2147483648`. The second `+ 1` counts up from there, to `-2147483647`, like an odometer going 999999, 000000, 000001. There is no error, so overflow bugs are quiet. (`long` has many more bits if you need bigger numbers.)
```

## Step 7: Put it together

Use variables, `/`, `%`, `+` and printing in two small jobs.

First, a receipt. The program keeps money as a whole number of **cents** in an `int`, because a `double` stores some decimals only roughly (`0.1 + 0.2` prints `0.30000000000000004`). For `1234` cents, `1234 / 100` is the dollars (`12`) and `1234 % 100` is the cents left over (`34`). Joined with a dot, that is `12.34`:

```java
int total = 1234;
System.out.println("Total: " + total / 100 + "." + total % 100);   // Total: 12.34
```

The `/` and `%` happen before the `+`s. This trick has one gap: `1205` cents prints `12.5`, not `12.05`, because `1205 % 100` is just `5`. Every amount in the task below has 10 cents or more, so the gap does not matter here.

To take a percent of an `int`, multiply first and divide last. 10% of `995` cents is `995 * 10 / 100`, which is `9950 / 100`, which is `99`. Dividing first goes wrong: `995 / 100 * 10` is `9 * 10`, which is `90`, because the division dropped the 95 cents before the multiply could use them.

```code
title: A receipt
mode: main
hint: Work in cents. `subtotal` is `price * qty`, which is 1750.
hint: For the tax, multiply first, then divide: `subtotal * 5 / 100` is 87. Then `total` is `subtotal + tax`.
hint: Print each line the way the example does: `"Tax: " + tax / 100 + "." + tax % 100`.
Each item costs `250` cents and the customer buys `7`. Start from the two given lines. Compute `subtotal` (price times qty), `tax` (5% of the subtotal, with any part of a cent dropped) and `total` (subtotal plus tax), all in cents. Then print exactly:

~~~text
Subtotal: 17.50
Tax: 0.87
Total: 18.37
~~~

~~~starter
int price = 250;
int qty = 7;
~~~
~~~check
Check.check("printed output", "Subtotal: 17.50\nTax: 0.87\nTotal: 18.37\n", () -> Check.capture(Main::studentMain));
~~~
~~~solution
int price = 250;
int qty = 7;
int subtotal = price * qty;
int tax = subtotal * 5 / 100;
int total = subtotal + tax;
System.out.println("Subtotal: " + subtotal / 100 + "." + subtotal % 100);
System.out.println("Tax: " + tax / 100 + "." + tax % 100);
System.out.println("Total: " + total / 100 + "." + total % 100);
~~~
```

The same `/` and `%` trick splits seconds into hours, minutes and seconds. There are 3600 seconds in an hour. For `7384` seconds, `7384 / 3600` is the hours (2). What is left after the hours is `7384 % 3600` (184 seconds), and `184 / 60` is the minutes (3). The seconds are what is left after the whole minutes: `7384 % 60` is 4.

```code
title: Seconds to hours, minutes, seconds
hint: Hours are `totalSeconds / 3600`.
hint: Minutes: first take what is left after the hours, `totalSeconds % 3600`, then divide that by 60.
hint: Seconds are `totalSeconds % 60`. Join the three numbers with text: `h + " h " + m + " min " + s + " s"`.
Finish `static String clockParts(int totalSeconds)` so it returns the time as text like `"1 h 2 min 3 s"`. Assume `totalSeconds` is 0 or more.

For example, `clockParts(3723)` is `"1 h 2 min 3 s"`, and `clockParts(59)` is `"0 h 0 min 59 s"`.

~~~starter
static String clockParts(int totalSeconds) {
    return "";
}
~~~
~~~check
Check.check("clockParts(3723)", "1 h 2 min 3 s", () -> clockParts(3723));
Check.check("clockParts(59)", "0 h 0 min 59 s", () -> clockParts(59));
Check.check("clockParts(7200)", "2 h 0 min 0 s", () -> clockParts(7200));
Check.check("clockParts(7199)", "1 h 59 min 59 s", () -> clockParts(7199));
Check.check("clockParts(0)", "0 h 0 min 0 s", () -> clockParts(0));
~~~
~~~solution
static String clockParts(int totalSeconds) {
    int h = totalSeconds / 3600;
    int m = totalSeconds % 3600 / 60;
    int s = totalSeconds % 60;
    return h + " h " + m + " min " + s + " s";
}
~~~
```

## Recap

- Source code goes through `javac` to become bytecode (`.class`), which a JVM runs. The JDK has both tools. Type errors are caught at compile time.
- A program starts in `public static void main(String[] args)`. `println` prints and ends the line; `print` does not.
- Every variable has a fixed type: the primitives `int`, `long`, `double`, `boolean` and `char`, and `String` (a class, not a primitive). `+` joins text.
- `int` with `int` gives an `int`: `7 / 2` is `3` (the fraction is dropped) and `7 % 2` is `1`. For a fraction, make one side a `double`: `(double) a / b`.
- `x += 5` and `x++` change a variable. An `int` has 32 bits, so going past `Integer.MAX_VALUE` silently wraps to a large negative number.
