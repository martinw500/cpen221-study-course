# Generics

```video
K1iu1kXkVoA | Generics · Coding with John · 18 min
```

By the end of this lesson you can read and write generic types, write a generic class (`Box<T>`, `Pair<A, B>`) and a generic method (`<T>`), and explain what generics catch before the program runs. The video is long (18 minutes), so treat it as optional.

## Step 1: What `<String>` buys you

You have used types like `List<String>` and `Map<String, Integer>` for a while. The part in angle brackets is a **type argument**: it says what kind of value the collection holds. A type that takes type arguments is called **generic**.

Why bother? Imagine a box class from before generics existed. To hold any kind of value, it had to hold the type `Object`, which every object fits into. (Unit 4 of this module, Inheritance and interfaces, explains why.)

```java
class RawBox {
    private Object value;
    RawBox(Object value) { this.value = value; }
    Object get() { return value; }
}

RawBox box = new RawBox("hi");
String s = (String) box.get();      // a cast: "trust me, this Object is a String"
Integer n = (Integer) box.get();    // compiles fine! but throws ClassCastException when it runs
```

A **cast** like `(String)` tells Java to treat a value as a different type. Java only checks it when the line runs. If the value is not really that type, the program stops with a `ClassCastException`, the exception for a cast that does not fit. So a wrong cast is a bug found by whoever runs the program. A generic `Box<T>` (Step 2) moves that check to the compiler: the mistake becomes a compile-time error before anyone runs the program, and no cast is needed.

Put the cast in parentheses before the call, and wrap the whole thing in another pair to call a method on the result: `((String) box.get()).length()`.

```code
mode: class
title: Read a raw box
hint: `b.get()` gives an `Object`, and an `Object` has no `toUpperCase`. Cast it to `String` first.
hint: The cast goes in front: `(String) b.get()`. To call a method on the result, wrap it in parentheses as in the example.
hint: Call `toUpperCase()` on the cast value and return it.
`RawBox` is the class above. Write `static String shout(RawBox b)` in `Use`. The box always holds a `String`; return that string in upper case.

For example, `shout(new RawBox("hi"))` is `"HI"`.

~~~starter
class RawBox {
    private Object value;
    RawBox(Object value) { this.value = value; }
    Object get() { return value; }
}

class Use {
    static String shout(RawBox b) {
        return "";
    }
}
~~~
~~~check
Check.check("shout(RawBox(\"hi\"))", "HI", () -> Use.shout(new RawBox("hi")));
Check.check("shout(RawBox(\"Java\"))", "JAVA", () -> Use.shout(new RawBox("Java")));
Check.check("shout(RawBox(\"\"))", "", () -> Use.shout(new RawBox("")));
~~~
~~~solution
class RawBox {
    private Object value;
    RawBox(Object value) { this.value = value; }
    Object get() { return value; }
}

class Use {
    static String shout(RawBox b) {
        return ((String) b.get()).toUpperCase();
    }
}
~~~
```

You read nested generic types from the outside in. `Map<String, List<Integer>>` is a map whose keys are `String`s and whose values are lists of `Integer`s.

```quiz
What does `List<Map<String, Integer>>` hold?

- [ ] A map whose values are lists. :: That would be `Map<String, List<Integer>>`. Here `List` is the outer type.
- [x] A list in which every element is a map from `String` to `Integer`.
- [ ] A list of `String`s and a list of `Integer`s. :: There is only one list. The pair of types belongs to the inner map.

> Read the outer type first: it is a `List`. Its type argument, the thing each element is, is `Map<String, Integer>`. So it is a list of maps.
```

## Step 2: Write your own generic class

To make your own generic class, put a **type parameter** in angle brackets after the class name. The usual name is `T` (for "type"). Inside the class, `T` stands for the type the user will pick.

```java
class Box<T> {
    private T value;
    Box(T value) { this.value = value; }
    T get() { return value; }
}

Box<String> b = new Box<>("hi");     // T is String here
String s = b.get();                   // no cast needed
Box<Integer> n = new Box<>(42);       // T is Integer here
```

`T` is used like any type: for a field, a constructor parameter and a return type. In `new Box<>("hi")`, the empty `<>` is the **diamond**. It tells Java to fill in the type from the left side, so you do not write it twice.

A class can take more than one type parameter, separated by commas. `Pair<A, B>` holds two values that can have different types, such as a `String` and an `Integer`. Its methods can use `A` and `B` in any order. A method that makes a new pair with the two values exchanged returns a `Pair<B, A>`: its first value is a `B`.

```code
mode: class
title: A box you can change
hint: Write each method as you would for a box of `String`s, with `T` where the type goes. The field is already `private T value;`.
hint: The constructor and `set` both store their parameter in the field. The parameter has the same name as the field, so use `this.value` (Unit 2, lesson "Private fields, this, and choosing fields", Step 2).
hint: `get` returns the field.
Finish the generic class `Box<T>`: a constructor that stores the value, `get()` that returns it, and `set(T value)` that replaces it. The stub compiles but does not do any of this yet.

~~~starter
class Box<T> {
    private T value;

    Box(T value) { }

    T get() { return null; }

    void set(T value) { }
}
~~~
~~~check
Box<String> b = new Box<>("hi");
Check.check("new Box<>(\"hi\").get()", "hi", () -> b.get());
Check.check("get() after set(\"yo\")", "yo", () -> { b.set("yo"); return b.get(); });
Box<Integer> n = new Box<>(42);
Check.check("new Box<>(42).get()", 42, () -> n.get());
~~~
~~~solution
class Box<T> {
    private T value;

    Box(T value) { this.value = value; }

    T get() { return value; }

    void set(T value) { this.value = value; }
}
~~~
```

```code
mode: class
title: A pair of two types
hint: The constructor stores both parameters in the fields, with `this.` as in `Box`. `first()` and `second()` return the fields.
hint: `swap()` must not change this pair. It makes a **new** pair with `new Pair<>(...)` and returns it.
hint: The new pair's first value is this pair's `second`, and its second value is this pair's `first`.
Finish the generic class `Pair<A, B>`: a constructor taking `A first` and `B second`, the methods `first()` and `second()`, and `swap()` which returns a new `Pair<B, A>` with the two values exchanged, leaving this pair as it was. A field and a method may share a name, as a record's accessors do: `first` is the field, `first()` the method.

For example, `new Pair<>("x", 1).swap()` has `first()` equal to `1` and `second()` equal to `"x"`.

~~~starter
class Pair<A, B> {
    private A first;
    private B second;

    Pair(A first, B second) { }

    A first() { return null; }

    B second() { return null; }

    Pair<B, A> swap() { return null; }
}
~~~
~~~check
Pair<String, Integer> p = new Pair<>("x", 1);
Check.check("first()", "x", () -> p.first());
Check.check("second()", 1, () -> p.second());
Check.check("swap().first()", 1, () -> p.swap().first());
Check.check("swap().second()", "x", () -> p.swap().second());
Check.check("swap() leaves p alone", "x", () -> { p.swap(); return p.first(); });
~~~
~~~solution
class Pair<A, B> {
    private A first;
    private B second;

    Pair(A first, B second) { this.first = first; this.second = second; }

    A first() { return first; }

    B second() { return second; }

    Pair<B, A> swap() { return new Pair<>(second, first); }
}
~~~
```

```quiz
`RawBox` is the class from Step 1, and `Box<T>` is the generic class you just finished. What happens?

~~~java
RawBox r = new RawBox("hi");
Box<String> g = new Box<>("hi");

Integer a = (Integer) r.get();
Integer b = g.get();
~~~

- [ ] Both lines compile, and both fail when the program runs. :: The second line never gets that far: `g.get()` is a `String`, and Java refuses to put a `String` into an `Integer` variable, right when it compiles.
- [x] The `a` line compiles and fails when it runs (`ClassCastException`); the `b` line is rejected when the program compiles.
- [ ] Both lines are rejected when the program compiles. :: The first line compiles: `r.get()` is only an `Object`, and Java lets you cast an `Object` to anything. The mistake is found only when that line runs.
- [ ] Both lines work. :: The `Object` inside `r` is a `String`, not an `Integer`, so the cast fails. And `g.get()` is a `String`, which cannot be an `Integer`.

> With a raw box the compiler only sees `Object`, so it trusts your cast and the crash comes later, when someone runs it. With `Box<String>` the compiler knows `get()` returns a `String`, so it stops the mistake immediately.
```

## Step 3: A generic method

A single method can be generic too, even in a class that is not. Put the type parameter in angle brackets **before the return type**. That tells Java "this method has its own `T`".

```java
static <T> T firstOr(List<T> list, T fallback) {
    if (list.isEmpty()) {
        return fallback;
    }
    return list.get(0);
}

String s = firstOr(List.of("x", "y"), "none");   // T is String
Integer n = firstOr(new ArrayList<Integer>(), 0); // T is Integer
```

You do not write the `T` when you call the method: Java works it out from the arguments. The same method body works for every `T`, with no casts. In the second call the `int` 0 is boxed into an `Integer`, as in lesson 1 of this unit, Step 3.

Inside a generic method, you cannot do anything that depends on what `T` really is. You can only pass values of type `T` around, store them, return them, and put them in lists. That is enough for many jobs.

```code
title: Swap two elements of any list
hint: Swap the way lesson 1 of this unit, Step 2, did, with a spare variable, because `set` overwrites.
hint: The spare variable holds an element of a `List<T>`, so its type is `T`.
hint: Save the element at `i`, put the element at `j` into position `i`, then put the saved one into position `j`.
Write `static <T> void swap(List<T> list, int i, int j)` that swaps the elements at positions `i` and `j`, changing the list. Assume `i` and `j` are valid indexes.

For example, swapping positions `0` and `2` of `[a, b, c]` gives `[c, b, a]`. It works for a list of any type.

~~~starter
import java.util.*;

static <T> void swap(List<T> list, int i, int j) {
}
~~~
~~~check
import java.util.*;
Check.check("swap([a, b, c], 0, 2)", List.of("c", "b", "a"), () -> { List<String> l = new ArrayList<>(List.of("a", "b", "c")); swap(l, 0, 2); return l; });
Check.check("swap([1, 2, 3, 4], 1, 2)", List.of(1, 3, 2, 4), () -> { List<Integer> l = new ArrayList<>(List.of(1, 2, 3, 4)); swap(l, 1, 2); return l; });
Check.check("swap([x, y], 1, 1)", List.of("x", "y"), () -> { List<String> l = new ArrayList<>(List.of("x", "y")); swap(l, 1, 1); return l; });
Check.check("swap([5, 6], 1, 0)", List.of(6, 5), () -> { List<Integer> l = new ArrayList<>(List.of(5, 6)); swap(l, 1, 0); return l; });
~~~
~~~solution
import java.util.*;

static <T> void swap(List<T> list, int i, int j) {
    T temp = list.get(i);
    list.set(i, list.get(j));
    list.set(j, temp);
}
~~~
```

```code
title: A list of copies
hint: The list you build holds values of type `T`, so declare it as a `List<T>`.
hint: A counting `for` loop that runs `n` times can `add(x)` once each time.
hint: For `n = 0` the loop never runs and the list stays empty. Return the list.
Write `static <T> List<T> repeat(T x, int n)` that returns a new list holding `n` copies of `x`. Assume `n >= 0`.

For example, `repeat("ab", 3)` is `[ab, ab, ab]`.

~~~starter
import java.util.*;

static <T> List<T> repeat(T x, int n) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("repeat(\"ab\", 3)", List.of("ab", "ab", "ab"), () -> repeat("ab", 3));
Check.check("repeat(7, 2)", List.of(7, 7), () -> repeat(7, 2));
Check.check("repeat(\"z\", 0)", List.of(), () -> repeat("z", 0));
Check.check("repeat(true, 1)", List.of(true), () -> repeat(true, 1));
~~~
~~~solution
import java.util.*;

static <T> List<T> repeat(T x, int n) {
    List<T> out = new ArrayList<>();
    for (int i = 0; i < n; i++) {
        out.add(x);
    }
    return out;
}
~~~
```

## Step 4: Type arguments must be objects

A type argument has to be a class type. The primitive types `int`, `double`, `boolean` and `char` are not allowed. Each has an object version, called a **wrapper type**:

| primitive | wrapper |
|---|---|
| `int` | `Integer` |
| `double` | `Double` |
| `boolean` | `Boolean` |
| `char` | `Character` |

So `List<int>` is a compile error, and `List<Integer>` is right. `Box<int>` is an error, `Box<Integer>` is right. Java boxes and unboxes for you, as in lesson 1 of this unit, Step 3: you can write `list.add(5)` and `int x = list.get(0);`.

```java
List<Double> out = new ArrayList<>();
out.add(3 / 2.0);                // the double 1.5 is boxed into a Double
double d = out.get(0);           // and unboxed back
```

```quiz
Which of these lines do not compile? Select all.

- [x] `List<int> nums = new ArrayList<>();`
- [ ] `List<Integer> nums = new ArrayList<>();` :: `Integer` is an object type, so it is allowed as a type argument.
- [x] `Map<String, double> prices = new HashMap<>();`
- [ ] `Map<Character, Boolean> seen = new HashMap<>();` :: `Character` and `Boolean` are the wrapper types for `char` and `boolean`, so this is fine.
- [x] `Set<boolean> flags = new HashSet<>();`

> A type argument must be an object type. `int`, `double` and `boolean` are primitives, so use `Integer`, `Double` and `Boolean`. The `Character`/`Boolean` map is fine.
```

```code
title: Half of every number
hint: The result is a `List<Double>`, not a `List<double>`.
hint: Loop over `nums`. Each element divided by `2.0` is a `double`.
hint: `out.add(x / 2.0);` boxes the `double` into a `Double` for you.
Write `static List<Double> halves(List<Integer> nums)` that returns a new list holding each number divided by 2, as a `double`, in the same order.

For example, `halves(List.of(3, 4))` is `[1.5, 2.0]`.

~~~starter
import java.util.*;

static List<Double> halves(List<Integer> nums) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("halves([3, 4])", List.of(1.5, 2.0), () -> halves(List.of(3, 4)));
Check.check("halves([])", List.of(), () -> halves(List.of()));
Check.check("halves([-1, 0, 7])", List.of(-0.5, 0.0, 3.5), () -> halves(List.of(-1, 0, 7)));
~~~
~~~solution
import java.util.*;

static List<Double> halves(List<Integer> nums) {
    List<Double> out = new ArrayList<>();
    for (int x : nums) {
        out.add(x / 2.0);
    }
    return out;
}
~~~
```

## Step 5: Put it together: word statistics

The class `WordStats` has five methods on lists of words. They use everything from this unit: a map, a set, a list, safe removal, and one generic method. Each method is described in its comment. Each stub starts as `throw new UnsupportedOperationException("TODO");`, a line that stops the method with an error; replace it with your code. Do them one at a time and run the quick tests after each. These are the key rules:

- `counts(words)`: returns a **new** map from each distinct word to how many times it appears. `["a", "b", "a"]` gives `{a=2, b=1}`. Words are compared exactly, so `"A"` and `"a"` are different. The tests compare maps with `equals`, so the order of the pairs does not matter. (Lesson 2, counting.)
- `distinctSorted(words)`: returns a **new** list of the distinct words in alphabetical order. (Lesson 3: a `TreeSet` drops repeats and sorts.) The order is Java's `String` order, in which capital letters come before small ones: `"Zoo"` before `"apple"`.
- `mostCommon(words)`: returns the word that appears most often. If several words tie, return the one whose **first appearance** is earliest in the list. The list is never empty. (A `HashMap`'s loop order is not the list's order, so think about which loop decides a tie.)
- `removeShort(words, minLength)`: removes, from the list itself, every word shorter than `minLength`. The other words keep their order. (Lesson 5: removing safely.)
- `lastOr(list, fallback)`: a generic method that returns the last element of `list`, or `fallback` if the list is empty. It works for a list of any type. (Step 3: like `firstOr`, but from the other end.)

```exercise
title: Word statistics
file: src/main/java/practice/basics/WordStats.java
smoke: practice.basics.WordStatsSmokeTest
grade: practice.basics.WordStatsGradeTest
solution: solutions/WordStats.java
```

## Recap

- A generic type takes type arguments in angle brackets: `List<String>`, `Map<String, Integer>`. Read nested ones from the outside in.
- Without generics a box holds `Object` and needs a cast, and a wrong cast fails only when the program runs. With generics the compiler checks it.
- A generic class puts its type parameters after the name: `class Box<T>`, `class Pair<A, B>`. `new Box<>("hi")` lets Java fill in the type (the diamond).
- A generic method puts `<T>` before the return type: `static <T> T firstOr(List<T> list, T fallback)`.
- Type arguments must be objects: `List<Integer>`, never `List<int>`.
