# Static types and specifications

Most bugs you will hit in this course are not crashes. They are methods that run fine and return the wrong answer. This lesson is about the two tools that catch them:

- **Types**, which Java checks for you automatically, before your program even runs.
- **Specifications**, which you write in plain words, saying exactly what a method should do.

**By the end of this lesson you can:**

- say what a type is, and which mistakes Java catches before running, while running, or never
- avoid the classic traps with `int`, `double` and `null`
- read and write a method specification (requires, effects, modifies)
- decide whether a piece of code does what its specification says

```video
qJr1PjTt2S8 | Java is "strongly typed": what that means · Coding with John · 9 min
WQ7mvQFSmYc | Primitive data types · Coding with John · 10 min
```

## 1. What a type is

A **type** is two things: a set of values, and the operations you are allowed to do with them.

| Type | Values | Some operations |
| --- | --- | --- |
| `int` | whole numbers from about -2.1 billion to 2.1 billion | `+ - * / %`, compare with `<` |
| `double` | decimal numbers like `3.5` | `+ - * /`, compare with `<` |
| `boolean` | `true`, `false` | `&&`, `\|\|`, `!` |
| `String` | text like `"hello"` | `.length()`, `.charAt(i)`, joining with `+` |

In Java every variable, parameter and return value has a type, and you write it down:

```java
int count = 3;
String name = "Ada";
double average(int[] marks) { ... }   // takes an int[], gives back a double
```

Java uses those types to check your code. If you try an operation the type does not have, it refuses to compile:

```java
int n = "four";        // error: a String is not an int
name.length();         // fine: String has length()
count.length();        // error: int has no methods at all
```

The same symbol can mean different operations for different types. `+` adds two numbers but joins two strings:

```quiz
What does this print?

~~~java
System.out.println("5" + 3);
~~~
= 53
> `"5"` is a `String`, so `+` means "join", not "add". Java turns `3` into `"3"` and joins them: `"53"`. With `5 + 3` (two `int`s) you would get `8`. The type of the values decides which operation `+` is.
```

## 2. When does Java catch a mistake?

There are three possibilities, and you need to know which one applies to each kind of bug.

**Before the program runs (static checking).** The compiler reads your code and rejects anything it can prove is wrong from the text alone. Nothing runs until you fix it. This is the best case: you find the bug immediately.

**While the program runs (dynamic checking).** Some mistakes depend on the actual values, so Java can only spot them when it gets there. It stops and throws an exception, like `ArrayIndexOutOfBoundsException`.

**Never.** The program runs to the end and gives you an answer. The answer is just wrong. Nobody warns you.

| When | Who checks | Examples |
| --- | --- | --- |
| **Static**: before running | the compiler, from the code alone | wrong type (`int n = "four";`), variable used before it is given a value, missing `return`, misspelled method name |
| **Dynamic**: while running | Java, using the actual values | array index out of bounds, calling a method on `null`, bad cast, `int` divided by `0` |
| **Never** | nobody, unless you wrote a spec and a test | wrong formula, `=` where you meant `+=`, `int` overflow, `int` division dropping the fraction |

Here is one method that shows both a static bug and an unchecked one. It should total a shopping cart: `prices[i]` is the price of item `i` and `qty[i]` is how many you bought.

```java
static double total(double[] prices, int[] qty) {
    double sum;
    for (int i = 0; i < prices.length; i++) {
        sum = prices[i] * qty[i];
    }
    return sum;
}
```

**Bug 1, caught statically.** It does not compile:

```text
error: variable sum might not have been initialized
```

If the array is empty, the loop never runs and `sum` never gets a value. The compiler can see that from the code, so it refuses. Fix: `double sum = 0;`.

**Bug 2, never caught.** Now it compiles and runs. Try two items costing 2.0 and 3.0, one of each:

```java
total(new double[]{2.0, 3.0}, new int[]{1, 1})   // returns 3.0, should be 5.0
```

The loop says `sum = ...`, which *replaces* the total each time, so only the last item survives. It should be `sum += ...`. Nothing crashes. You only know `3.0` is wrong because you know what the method is *supposed* to return. Writing that down precisely is what a **specification** is for (section 5).

```quiz
Which of these lines does the compiler reject? Select all.
- [x] `int x = null;`
- [ ] `Integer x = null; int y = x;`
- [x] `String s = 42;`
- [ ] `int[] a = new int[3]; a[3] = 1;`
- [ ] `int big = Integer.MAX_VALUE + 1;`
- [x] `double d; System.out.println(d);`
> `int` can never hold `null`, an `int` is not a `String`, and `d` is read before it has a value. All three are visible in the code itself, so they are static errors. The `Integer` line compiles but throws `NullPointerException` when it runs (dynamic). `a[3]` compiles but throws `ArrayIndexOutOfBoundsException` when it runs, because the compiler does not track array lengths. `MAX_VALUE + 1` compiles and runs, and silently gives `-2147483648`: never caught.
```

## 3. Primitive types and object types

Java has two families of types, and they behave differently.

**Primitive types**: `int`, `long`, `double`, `boolean`, `char` (and a few rarer ones). The variable holds the value itself. It can never be `null`, and it has no methods.

**Object types** (also called reference types): `String`, `Integer`, arrays like `int[]`, `List<String>`, and every class you write. The variable holds a *reference*, an arrow pointing at an object somewhere in memory. Because it is an arrow, it can also point at nothing: `null`.

Every primitive has an object version: `int` ↔ `Integer`, `double` ↔ `Double`, `boolean` ↔ `Boolean`. Java converts between them automatically, which is convenient until the object is `null`:

```java
int a = null;          // does not compile: an int is never null
Integer b = null;      // fine: Integer is an object type
int c = b;             // compiles, then throws NullPointerException when it runs
```

The last line passes the static check (an `Integer` can go into an `int`) and fails the dynamic one (there is no object to take the number out of).

### Arithmetic traps nobody catches

```java
int big = Integer.MAX_VALUE + 1;   // -2147483648. It wraps around. No error.
int half = 7 / 2;                  // 3. int / int throws away the fraction.
int neg = -7 / 2;                  // -3. It rounds toward zero, not down.
double d = 7 / 2;                  // 3.0. The division happens in int first, then becomes a double.
double e = (double) 7 / 2;         // 3.5. Make one side a double first.
```

The rule behind all of these: **Java works out the right-hand side using the types of the values on the right**, and only then stores the result. The type of the variable on the left does not change how the maths is done.

```quiz
What is `r`?

~~~java
int a = 7, b = 2;
double r = a / b;
~~~
= 3.0
= 3
> `a / b` is `int / int`, so Java computes `3` and only then widens it to `3.0`. The variable being a `double` does not change how the right-hand side is computed. Write `(double) a / b` to get `3.5`. `(double) (a / b)` is still `3.0`, because the cast happens after the division.
```

```quiz
What does `-7 / 2` evaluate to in Java?
= -3
> Java integer division rounds toward zero, so `-3.5` becomes `-3`. If you said `-4`, you rounded down, which is what Python's `//` does. Java does not.
```

Rounding toward zero catches people out on exams. Look at this code. The goal is that `alpha` is never `-1`:

```java
int x = y / 2;
int z = x * 2;
int alpha = z + 1;
```

For which `y` does it fail? `y = -2` gives `x = -1`, `z = -2`, `alpha = -1`. But `y = -3` also fails: `-3 / 2` is `-1` in Java (toward zero), so again `alpha = -1`. If you assumed rounding down, you would think `-3 / 2` is `-2` and miss that case.

## 4. Types for your own ideas

Types are not only for Java's built-in values. When two numbers mean different things, giving each its own type lets the compiler catch mix-ups for you.

```java
double fare(double distanceKm, double minutes) { ... }

fare(12.0, 3.5);   // 12 km, 3.5 minutes
fare(3.5, 12.0);   // swapped by accident. Compiles fine. Wrong fare.
```

Both arguments are `double`, so Java cannot tell them apart. Give them their own types:

```java
record Distance(double km) {}
record Duration(double minutes) {}

double fare(Distance d, Duration t) { ... }

fare(new Distance(12.0), new Duration(3.5));   // fine
fare(new Duration(3.5), new Distance(12.0));   // compile error: wrong types
```

You moved a bug from "never caught" to "caught statically". That is the general idea: **the more your types say, the more mistakes the compiler finds for you.** (A `record` is a short way to write a small class that just holds values.)

```quiz
`void book(String passengerName, String seatCode)`. A caller writes `book("14C", "Ada")`. When is this mistake caught?
- [ ] Static: the compiler rejects it
- [ ] Dynamic: it throws when it runs
- [x] Never, unless a test or a person notices
> Both parameters are `String`, and both arguments are `String`, so every check passes. The booking goes through with a passenger called "14C". Giving seats their own type (say `record Seat(String code)`) would turn this into a compile error.
```

## 5. Specifications: what a method promises

A type can say "this parameter is an `int`". It cannot say "an `int` between 1 and 92". It cannot say what the method returns, either. For that you write a **specification** (spec): a comment above the method that says exactly what it needs and what it guarantees.

Here is a method whose type alone is not enough:

```java
long fibonacci(int n) {
    if (n == 1 || n == 2) return 1;
    return fibonacci(n - 1) + fibonacci(n - 2);
}
```

The type allows any `int`. But `fibonacci(0)` calls itself forever until it crashes with `StackOverflowError`, and `fibonacci(93)` is too big for a `long` and comes out negative. A spec states the real rules:

```java
/**
 * requires: 1 <= n <= 92
 * effects:  returns the n-th Fibonacci number, where fibonacci(1) = fibonacci(2) = 1
 */
long fibonacci(int n)
```

A spec is a **contract** between two people:

- the **client**: whoever calls the method
- the **implementer**: whoever writes the method body

It has up to four parts:

| Part | Also called | Says | Whose job |
| --- | --- | --- | --- |
| **requires** | precondition | what must be true before calling | the client's |
| **effects** | postcondition | what the method returns or does, *if* the precondition held | the implementer's |
| **modifies** | frame condition | which objects the method is allowed to change | the implementer's |
| **throws** | | which exceptions, and when (next lesson) | the implementer's |

The deal works like this. If the client meets the precondition, the implementer must deliver the effects. If the client breaks the precondition, the method owes nothing: it may return garbage, loop forever, or crash, and the bug is the client's.

**Two defaults to remember:**

- **No modifies clause means it changes nothing.** If a method sorts your array and the spec did not say so, the method is wrong.
- **No mention of null means null is not allowed.** Unless the spec says a parameter may be `null`, the client must not pass `null`, and the method will not return `null`.

**What a spec may talk about:** parameters, the return value, and things the client can see. Never local variables or private fields. The client cannot see those, and the implementer should be free to change them.

In real Java code the same parts usually go into Javadoc tags:

```java
/**
 * Returns the n-th Fibonacci number, where fibonacci(1) = fibonacci(2) = 1.
 * @param n which number to return; requires 1 <= n <= 92
 * @return the n-th Fibonacci number
 */
```

```quiz
A method's spec says `requires: n >= 0`. A client calls it with `n = -1`, and the method loops forever. Whose bug is it?
- [x] The client's. It broke the precondition, so the method owes it nothing.
- [ ] The implementer's. A method must check its inputs and throw on bad ones.
- [ ] Nobody's. Java should have rejected `-1` at compile time.
> A precondition is the client's side of the deal. When it does not hold, any behaviour is allowed, including an infinite loop. The implementer may choose to check and throw (that is often kind), but the spec does not require it, so not checking is not a bug. Java cannot reject `-1` statically: `n` is an `int`, and `-1` is an `int`. That gap is exactly why the spec exists.
```

```quiz
Spec: `requires: list is not null`. `effects: returns the number of empty strings in list`. There is no modifies clause. Which of these does the implementation have to do? Select all.
- [x] Return `0` for an empty list
- [x] Leave `list` exactly as it was
- [ ] Throw an exception if `list` is null
- [ ] Return `-1` if the list contains `null` elements
> An empty list is allowed (only `null` is excluded), and it contains zero empty strings, so the answer must be `0`. No modifies clause means the method may not change `list`. A `null` list breaks the precondition, so the method can do anything there: throwing is allowed, but not required. The spec says nothing about returning `-1`, so that would be inventing a promise.
```

## 6. Does the code satisfy the spec?

This is the most common question type in this course: here is a spec, here is some code, does the code do what the spec says? Use the same four steps every time.

1. **Only consider inputs the precondition allows.** Anything else does not count.
2. For each allowed input, **does the result match the effects?**
3. **Does it change anything** the spec does not allow it to change?
4. **One allowed input that breaks it is enough** to say "does not satisfy".

Take this spec:

```java
// requires: a is not null and not empty
// effects:  returns the largest value in a
static int maxOf(int[] a)
```

**Version 1**

```java
int max = 0;
for (int v : a) if (v > max) max = v;
return max;
```

Does not satisfy. For `{-5, -2}` it returns `0`, which is not even in the array. Starting at `0` quietly assumes some value is positive.

**Version 2**

```java
int max = a[0];
for (int v : a) if (v > max) max = v;
return max;
```

Satisfies. Starting from a real element works for any non-empty array. On `{}` it crashes, but `{}` is not allowed, so that does not count against it.

**Version 3**

```java
Arrays.sort(a);
return a[a.length - 1];
```

Returns the right number, but does not satisfy. It reorders the caller's array, and there is no modifies clause. A client who still needed the original order now has a bug they did not write.

```quiz
Same spec: `a` is not null and not empty, and `maxOf` returns the largest value. Version 1 starts with `max = 0`. Which inputs show that Version 1 breaks the spec? Select all.
- [ ] `{3, 1, 2}`
- [x] `{-5, -2}`
- [ ] `{}`
- [ ] `{0}`
> `{-5, -2}` is allowed and Version 1 returns `0` instead of `-2`. `{3, 1, 2}` and `{0}` give the right answer. `{}` is the trap: Version 1 returns `0` there, but the precondition forbids an empty array, so nothing it does on `{}` can break the spec. Never use an input outside the precondition as a counterexample.
```

```quiz
Spec: `requires: a is not null`. `effects: returns how many values in a are negative`. Which implementations satisfy it? Select all.

~~~java
// P
int c = 0;
for (int v : a) if (v < 0) c++;
return c;

// Q
return (int) Arrays.stream(a).filter(v -> v < 0).count();

// R
int c = 0;
for (int v : a) if (v <= 0) c++;
return c;

// S
Arrays.sort(a);
int c = 0;
while (c < a.length && a[c] < 0) c++;
return c;

// T
if (a.length == 0) throw new IllegalArgumentException();
int c = 0;
for (int v : a) if (v < 0) c++;
return c;
~~~
- [x] P
- [x] Q
- [ ] R
- [ ] S
- [ ] T
> P and Q compute the same number in different ways. A spec does not care how. R counts zeros, so `{0}` gives `1` instead of `0`. S returns the right count but sorts `a`, and the spec does not allow changing `a`. T throws on `{}`. An empty array is allowed (only `null` is excluded), and the right answer there is `0`.
```

**From the lecture.** A spec can be too weak to be useful. Here is a sort spec:

```text
sort(int[] a, boolean ascending)
  requires: a is non-null
  modifies: a
  effects:  if ascending, a[i] <= a[i+1] for all i; otherwise a[i] >= a[i+1] for all i
```

```quiz
Does this implementation satisfy the sort spec above?

~~~java
for (int i = 0; i < a.length; i++) a[i] = ascending ? i : -i;
~~~
- [x] Yes, and that shows the spec is broken
- [ ] No, because it does not sort the original values
- [ ] No, because it modifies a
> The spec only says the final array is in order. `[0, 1, 2, ...]` is in ascending order, so it satisfies the spec, while throwing away all your data. So would filling the array with zeros. The fix is to add to the effects: "the final contents of a are a **permutation** of the original contents" (same values, same number of times each, just reordered). When an implementation that is obviously wrong satisfies a spec, the spec is the bug.
```

## Recap

- A **type** is a set of values plus the operations allowed on them.
- Mistakes are caught **statically** (compiler, before running), **dynamically** (exception while running), or **never** (wrong answer, no warning). Specs and tests exist for the "never" row.
- Primitives (`int`, `double`, ...) hold values and are never `null`. Object types hold references and can be `null`.
- `int / int` drops the fraction and rounds toward zero. `int` overflow wraps around silently.
- Your own types (like `Distance` and `Duration`) let the compiler catch mix-ups.
- A **spec** = requires (client's job) + effects, modifies, throws (implementer's job). No modifies clause means no changes. No mention of null means no nulls.
- To check code against a spec: only allowed inputs, compare to effects, check for unwanted changes, one counterexample is enough.

## Your turn

Four methods on an array of sensor readings, each with a precise spec. Between them they hide five traps from this lesson: `int / int`, overflow, a starting value that assumes positives, a tie, and an edge that is included on one side and not the other. Read each spec word by word before you write the loop.

The grading tests never call a method with an input its precondition forbids.

```exercise
title: Four specs and their traps
file: src/main/java/practice/specs/Readings.java
smoke: practice.specs.ReadingsSmokeTest
grade: practice.specs.ReadingsGradeTest
solution: solutions/Readings.java
```
