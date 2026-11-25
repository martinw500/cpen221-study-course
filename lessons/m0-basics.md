# Java basics

Everything in this course is written in Java, and every later lesson assumes the basics on this page. If any of it feels shaky, this is the place to fix it. Watch the videos for the parts you are unsure of, then do the quizzes: they check the details that cause bugs later.

**By the end of this lesson you can:**

- explain how a Java program goes from source code to running
- use variables, primitive types, `String`, `if`, loops and arrays
- write static methods and call them
- write a class with fields, a constructor and methods, and create objects from it
- explain `static` vs instance, `this`, and `==` vs `.equals()`

```video
drQK8ciCAjY | Learn Java in one video · Coding with John · 15 min
P-_Nzi_mCRo | The main method explained · Coding with John · 7 min
WQ7mvQFSmYc | Primitive data types · Coding with John · 10 min
-Y67pdWHr9Y | Static vs non-static · Coding with John · 11 min
pgBk8HC7jbU | Constructors · Coding with John · 8 min
ETLHbHenW44 | The this keyword · Coding with John · 8 min
wq9SJb8VeyM | Enums · Coding with John · 6 min
AoUVdLWLFQw | .equals() vs == · Coding with John · 9 min
```

## 1. How a Java program runs

1. You write **source code** in a `.java` file.
2. The **compiler** (`javac`) checks it and turns it into **bytecode** (a `.class` file). Type errors are caught here, before anything runs.
3. The **JVM** (Java Virtual Machine) runs the bytecode. The same bytecode runs on Windows, Mac or Linux, because each has its own JVM.

The **JDK** (Java Development Kit) is what you install to write Java: the compiler, the JVM, and the standard library. This course uses Java 25. Gradle is the build tool that compiles your code and runs your tests (that is what the test buttons on this site use).

Every program starts in a `main` method:

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, CPEN 221");
    }
}
```

- `public class Hello` must live in a file called `Hello.java`.
- `public static void main(String[] args)` is the exact signature Java looks for. `static` means it belongs to the class, so Java can call it without making a `Hello` object. `args` holds any command-line arguments.

## 2. Variables and types

Every variable has a type, fixed when you declare it:

```java
int count = 3;               // whole number, about ±2.1 billion
long big = 9_000_000_000L;   // bigger whole number (note the L)
double price = 4.99;         // decimal number
boolean done = false;        // true or false
char grade = 'A';            // one character: single quotes
String name = "Ada";         // text: double quotes. String is a class, not a primitive.
var total = 0;               // var lets Java infer the type (here, int). The type is still fixed.
```

Arithmetic follows the types: `7 / 2` is `3` (both ints, so the fraction is dropped), `7 / 2.0` is `3.5`, and `7 % 2` is `1` (the remainder). You will see much more of this in Module 1.

```quiz
What is `x` after these lines?

~~~java
int x = 10;
x += 5;      // same as x = x + 5
x = x / 4;
x++;         // adds 1
~~~
= 4
> 10 + 5 = 15. 15 / 4 is int division: 3. Then `x++` makes it 4.
```

## 3. Strings

A `String` is an object holding text. Common methods:

```java
String s = "Hello";
s.length()            // 5
s.charAt(0)           // 'H'  (indexes start at 0)
s.substring(1, 3)     // "el" (from index 1, up to but NOT including 3)
s.substring(2)        // "llo" (from index 2 to the end)
s.indexOf('l')        // 2    (first match, or -1 if none)
s.toUpperCase()       // "HELLO" (a NEW string; s itself never changes)
s.contains("ell")     // true
s + " world"          // "Hello world"
"a,b,c".split(",")    // the array ["a", "b", "c"]
```

Strings are **immutable**: no method changes the string. Methods like `toUpperCase` return a new one.

```quiz
What does `"computer".substring(3, 6)` return?
= put
> Index 3 is `p` (c=0, o=1, m=2, p=3). It goes up to, but not including, index 6: indexes 3, 4, 5, which are `p`, `u`, `t`.
```

## 4. Control flow and arrays

```java
if (score >= 80) {
    grade = 'A';
} else if (score >= 50) {
    grade = 'P';
} else {
    grade = 'F';
}

for (int i = 0; i < 5; i++) { ... }     // i = 0, 1, 2, 3, 4
while (n > 0) { n = n / 10; }           // repeats while the condition is true

int[] marks = {70, 85, 92};             // an array: fixed length, one type
marks.length                            // 3 (a field, no parentheses)
marks[0]                                // 70
marks[3]                                // throws ArrayIndexOutOfBoundsException
int[] empty = new int[4];               // [0, 0, 0, 0]: numbers start at 0

for (int m : marks) { ... }             // "for each": m is each element in turn
```

`&&` is "and", `||` is "or", `!` is "not". `&&` and `||` stop early: in `a != null && a.length > 0`, the second part is never evaluated when `a` is null.

```quiz
What does this print?

~~~java
int[] a = {3, 8, 1, 9, 4};
int best = a[0];
for (int i = 1; i < a.length; i++) {
    if (a[i] > best) best = a[i];
}
System.out.println(best);
~~~
= 9
> `best` starts at the first element and is replaced whenever a bigger one appears: 3, then 8, then 9. 1 and 4 are smaller. This "keep the best so far" loop is one of the most common patterns you will write.
```

## 5. Methods

A method is a named piece of code with parameters and a return type:

```java
static int square(int n) {
    return n * n;
}

static void greet(String name) {        // void: returns nothing
    System.out.println("Hi " + name);
}

int nine = square(3);
```

`static` methods belong to the class, and you call them without an object (like `Math.max(a, b)` or `Integer.parseInt("42")`). Two methods can share a name if their parameters differ (**overloading**): `Math.max(int, int)` and `Math.max(double, double)`.

## 6. Classes and objects

A **class** is a blueprint. An **object** is one thing built from it, with its own copy of the fields.

```java
public class Counter {
    private int count;               // a field: each Counter object has its own
    private final String label;      // final: set once, in the constructor

    public Counter(String label) {   // constructor: same name as the class, no return type
        this.label = label;          // this.label is the field; label is the parameter
        this.count = 0;
    }

    public void increment() {        // instance method: works on one particular Counter
        count++;
    }

    public int getCount() {
        return count;
    }
}

Counter a = new Counter("clicks");   // new calls the constructor
Counter b = new Counter("views");
a.increment();
a.increment();
b.increment();
// a.getCount() is 2, b.getCount() is 1: separate objects, separate fields
```

- `private` fields can only be used inside the class. Other code goes through public methods. That is what lets a class protect its data.
- `this` means "the object this method was called on". You need it when a parameter has the same name as a field.
- A field marked `static` would be **shared by all objects** of the class (one copy for the whole class). Static methods cannot use instance fields, because there is no particular object.

```quiz
`Counter` has a `static int created = 0;` field, and the constructor does `created++`. After `new Counter("a"); new Counter("b"); new Counter("c");`, what is `Counter.created`?
= 3
> A static field has one copy shared by the whole class, so every constructor call adds to the same number. If `created` were an instance field, each object would have its own, each equal to 1.
```

```quiz
Inside the `Counter` constructor, a student writes `label = label;` instead of `this.label = label;`. What happens?
- [ ] It works the same
- [x] It does not compile, because `label` is a `final` field that is never assigned
- [ ] It assigns the field, because Java figures out which `label` you mean
> Inside the constructor, the name `label` means the parameter, so `label = label` just assigns the parameter to itself. The `final` field is never set, and Java refuses to compile a constructor that leaves a `final` field unassigned. Without `final`, it would compile and leave the field `null`, which is worse: a silent bug.
```

## 7. == vs .equals(), and enums

For primitives, `==` compares values. For objects, `==` asks: **are these the same object?** To compare contents, use `.equals()`:

```java
String a = new String("hi");
String b = new String("hi");
a == b          // false: two separate objects
a.equals(b)     // true: same characters
```

Always compare strings with `.equals()`. (Sometimes `==` seems to work on strings, because Java reuses identical string literals. Do not rely on it.)

An **enum** is a type with a fixed list of values:

```java
enum Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

Suit s = Suit.HEARTS;
if (s == Suit.HEARTS) { ... }    // == is fine for enums: each value exists exactly once
Suit.values()                    // all four, in order
s.ordinal()                      // 2: its position in the list
```

```quiz
Which comparisons are `true`? Select all.

~~~java
String a = new String("cpen");
String b = new String("cpen");
String c = a;
int x = 221, y = 221;
~~~
- [ ] `a == b`
- [x] `a.equals(b)`
- [x] `a == c`
- [x] `x == y`
> `a` and `b` are two different objects with the same text, so `==` is false and `.equals` is true. `c = a` copies the reference, so `a` and `c` are the same object. `x` and `y` are primitives, so `==` compares their values.
```

## Recap

- Source code → compiler (`javac`) → bytecode → JVM. Programs start at `public static void main(String[] args)`.
- Every variable has a type. `int / int` drops the fraction. Strings are immutable objects.
- `substring(a, b)` includes `a` but not `b`. Arrays have `.length`, start at index 0, and throw when you go past the end.
- A class has fields, constructors and methods. `new` makes an object, each with its own fields. `static` belongs to the class, not to one object.
- `this.x` is the field `x`. Use it when a parameter has the same name.
- `==` on objects asks "same object?". Use `.equals()` to compare contents. Enums can use `==`.

## Your turn

Five small static methods that use everything above: strings, loops, arrays, and the keep-the-best pattern. Read each spec carefully, including what to do with empty input.

```exercise
title: Java warm-up
file: src/main/java/practice/basics/Basics.java
smoke: practice.basics.BasicsSmokeTest
grade: practice.basics.BasicsGradeTest
solution: solutions/Basics.java
```
