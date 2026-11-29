# Functions as values

```video
tj5sLSFjVj4 | Lambda Expressions in Java - Full Simple Tutorial · Coding with John · 13 min
DwtPWZn6T1A | Java Anonymous Inner Classes Explained in 6 Minutes · Coding with John · 6 min
```

By the end of this lesson you can write a lambda (a method with no name), say which standard functional interface it fits, and use it as a value: store it, pass it, and return it.

## Step 1: What a lambda replaces

In Module 0 you gave `Comparator<String>` its sort order with an anonymous class: a class with no name, made on the spot, that has one method.

```java
Comparator<String> byLength = new Comparator<String>() {
    public int compare(String a, String b) {
        return a.length() - b.length();
    }
};
```

Look at what is really yours here. `Comparator<String>` already fixes the method name (`compare`), its parameter types (two `String`s) and its return type (`int`). The only thing you wrote that was new is the body: `a.length() - b.length()`.

A **lambda** lets you write only that part. It is a method with no name, written as the parameters, an arrow `->`, and the body:

```java
Comparator<String> byLength = (a, b) -> a.length() - b.length();
```

The two versions do the same job. The lambda is shorter because Java fills in everything that `Comparator<String>` already says.

A lambda is a **value**. You can put it in a variable, pass it to a method, or return it from a method. The code inside does not run when you make the lambda. It runs each time someone calls its method (here, `byLength.compare("hi", "hello")`).

```quiz
In the anonymous class above, which part could Java **not** work out from `Comparator<String>` alone, so the lambda still has to contain it?

- [ ] The method name `compare` :: `Comparator` has exactly one method to fill in, so its name is already known.
- [ ] The parameter types `String a, String b` :: The `<String>` in `Comparator<String>` already says both parameters are `String`s.
- [x] The body `a.length() - b.length()`
- [ ] The return type `int` :: `Comparator` declares that `compare` returns an `int`, so you never write it.

> `Comparator<String>` fixes the name, the parameter types and the return type. Only the body is your own idea, and that is all a lambda keeps.
```

```code
title: Biggest first
mode: method
hint: Start with `return (a, b) -> ...;`. The two parameters are the two numbers being compared.
hint: `compare` returns a negative number when `a` should come first. For biggest first, a bigger `a` must come first, so subtract the other way round.
hint: Return `(a, b) -> b - a;`
Write `static Comparator<Integer> biggestFirst()`. It returns a comparator, written as a lambda, that puts bigger numbers first.

~~~java
List<Integer> nums = new ArrayList<>(List.of(3, 9, 1));
nums.sort(biggestFirst());   // nums is now [9, 3, 1]
~~~

~~~starter
import java.util.*;

static Comparator<Integer> biggestFirst() {
    return (a, b) -> a - b;
}
~~~
~~~check
import java.util.*;
Check.check("sorting [3, 9, 1]", List.of(9, 3, 1), () -> { List<Integer> n = new ArrayList<>(List.of(3, 9, 1)); n.sort(biggestFirst()); return n; });
Check.check("sorting [5, 5, 2, 8]", List.of(8, 5, 5, 2), () -> { List<Integer> n = new ArrayList<>(List.of(5, 5, 2, 8)); n.sort(biggestFirst()); return n; });
~~~
~~~solution
import java.util.*;

static Comparator<Integer> biggestFirst() {
    return (a, b) -> b - a;
}
~~~
```

## Step 2: Lambda syntax

A lambda has three forms. Each is a little shorter than the one before.

```java
(String a, String b) -> { return a.length() - b.length(); }   // types, braces and return
(a, b) -> { return a.length() - b.length(); }                 // types left out
(a, b) -> a.length() - b.length()                             // one expression: no braces, no return
```

The rules:

- **Parameters** go in parentheses, separated by commas. With one parameter you may drop the parentheses: `x -> x * x`. With none, write `()`.
- You may write the parameter types or leave them out. Java works them out from the interface.
- **A body that is one expression** needs no braces and no `return`. Its value is what the lambda gives back.
- **A body in braces** is a list of statements, so you write `return` yourself. Use this form when you need several lines.

```java
Comparator<String> c = (a, b) -> {
    int gap = a.length() - b.length();   // a local variable inside the lambda
    return gap;
};
```

```quiz
Which of these is **not** a correctly written lambda?

- [ ] `x -> x + 1` :: One parameter needs no parentheses, and one expression needs no braces or `return`. This is fine.
- [ ] `(a, b) -> a.length() - b.length()` :: Two parameters need parentheses, and the body is one expression. This is fine.
- [x] `(a, b) -> { a.length() - b.length(); }`
- [ ] `(a, b) -> { return a.length() - b.length(); }` :: Braces plus `return` is the long form. This is fine.

> With braces you are writing statements, so a value has to be handed back with `return`. The third lambda has braces but no `return`, and `a.length() - b.length();` alone is not even a valid statement. Either drop the braces or add `return`.
```

```code
title: Order by last letter
mode: method
hint: With braces you need `return`. Start the lambda with `(a, b) -> {`.
hint: Compare the last characters: `a.charAt(a.length() - 1)` is the last character of `a`. Subtracting two `char`s gives an `int`.
hint: `return a.charAt(a.length() - 1) - b.charAt(b.length() - 1);` inside the braces.
Write `static Comparator<String> byLastLetter()`. Use the **braces-and-return** form. It orders strings by their last character, so a string ending in `a` comes before one ending in `z`.

For example, sorting `["bat", "cab", "ax"]` gives `["cab", "bat", "ax"]`: the last letters are `t`, `b` and `x`, and in order they are `b`, `t`, `x`.

Every string in the checks has at least one character, and no two have the same last letter.

~~~starter
import java.util.*;

static Comparator<String> byLastLetter() {
    return (a, b) -> 0;
}
~~~
~~~check
import java.util.*;
Check.check("sorting [bat, cab, ax]", List.of("cab", "bat", "ax"), () -> { List<String> n = new ArrayList<>(List.of("bat", "cab", "ax")); n.sort(byLastLetter()); return n; });
Check.check("sorting [zed, ant, bee, fog]", List.of("zed", "bee", "fog", "ant"), () -> { List<String> n = new ArrayList<>(List.of("zed", "ant", "bee", "fog")); n.sort(byLastLetter()); return n; });
~~~
~~~solution
import java.util.*;

static Comparator<String> byLastLetter() {
    return (a, b) -> {
        return a.charAt(a.length() - 1) - b.charAt(b.length() - 1);
    };
}
~~~
```

## Step 3: Where a lambda gets its type

Java has no "function type". You cannot write a variable of type "a thing that takes a `String` and returns an `int`". A lambda always gets its type from a **functional interface**: an interface with exactly one abstract method. The lambda becomes the body of that one method. This is why `Comparator<String>` worked above.

Java ships with ready-made ones. Learn these six. The first five live in `java.util.function` (add `import java.util.function.*;`); `Comparator` lives in `java.util`.

| Interface | Its one method | In words |
| --- | --- | --- |
| `Predicate<T>` | `boolean test(T t)` | a value in, true or false out |
| `Function<T, R>` | `R apply(T t)` | a `T` in, an `R` out |
| `BiFunction<T, U, R>` | `R apply(T t, U u)` | two values in, one out |
| `Supplier<T>` | `T get()` | nothing in, a `T` out |
| `Consumer<T>` | `void accept(T t)` | a value in, nothing out |
| `Comparator<T>` | `int compare(T a, T b)` | two values in, a number out: negative means `a` first, 0 a tie, positive `b` first |

To pick the right one, ask what goes in and what comes out.

```java
Predicate<String> isLong = s -> s.length() > 3;
isLong.test("hello");                       // true

Function<String, Integer> lengthOf = s -> s.length();
lengthOf.apply("hello");                    // 5

Supplier<String> greeting = () -> "hi";
greeting.get();                             // "hi"
```

Because a lambda is a value, a method can take one as a parameter and call it:

```java
static int applyTwice(Function<Integer, Integer> f, int x) {
    return f.apply(f.apply(x));
}
// applyTwice(n -> n + 3, 10) is 16
```

```quiz
Which functional interface does `s -> s.length() > 3` fit, where `s` is a `String`?

- [x] `Predicate<String>`
- [ ] `Function<String, Integer>` :: `s.length() > 3` is a comparison, so it gives `boolean`, not an `Integer`. A `Function` with a `boolean` result would be `Function<String, Boolean>`; `Predicate` is the interface made for exactly that.
- [ ] `Supplier<String>` :: A `Supplier` takes nothing in. This lambda takes one parameter, `s`.
- [ ] `Consumer<String>` :: A `Consumer` returns nothing. This lambda gives back a `boolean`.

> One `String` goes in and a `boolean` comes out, which is what `Predicate<String>` is for. Look at what goes in and what comes out and the interface is almost always clear.
```

```code
title: Take a function as a parameter
mode: method
hint: `f` is a `Function<Integer, Integer>`. To use it, call `f.apply(...)`.
hint: Apply `f` to `x`, and then apply `f` to that result: `f.apply(f.apply(x))` is two steps.
hint: For three times, nest one more: `f.apply(f.apply(f.apply(x)))`.
Write `static int applyThrice(Function<Integer, Integer> f, int x)`. It applies `f` to `x`, then applies `f` to that result, then once more, and returns the final number.

For example, `applyThrice(n -> n * 2, 1)` is `8` (1, then 2, then 4, then 8).

~~~starter
import java.util.function.*;

static int applyThrice(Function<Integer, Integer> f, int x) {
    return f.apply(x);
}
~~~
~~~check
import java.util.function.*;
Check.check("applyThrice(n -> n * 2, 1)", 8, () -> applyThrice(n -> n * 2, 1));
Check.check("applyThrice(n -> n + 5, 0)", 15, () -> applyThrice(n -> n + 5, 0));
Check.check("applyThrice(n -> n, 7)", 7, () -> applyThrice(n -> n, 7));
~~~
~~~solution
import java.util.function.*;

static int applyThrice(Function<Integer, Integer> f, int x) {
    return f.apply(f.apply(f.apply(x)));
}
~~~
```

## Step 4: Using variables from outside

A lambda may read a local variable from the method around it. This is called **capturing** the variable. There is one rule: the variable must be **effectively final**, meaning it is never given a new value after it is first set.

```java
int limit = 3;
Predicate<String> isLong = s -> s.length() > limit;   // fine: limit is never reassigned
```

If anything reassigns `limit`, even a line after the lambda, the lambda stops compiling:

```java
int limit = 3;
Predicate<String> isLong = s -> s.length() > limit;   // error
limit = 4;
```

The error says "local variables referenced from a lambda expression must be final or effectively final". The reason: the lambda keeps a **copy** of the value, so a later change would make the copy and the original disagree.

The rule is about **reassigning the variable**, not about changing the object it points to. This compiles:

```java
List<Integer> out = new ArrayList<>();
Consumer<Integer> collect = x -> out.add(x);   // out is never reassigned, so this is fine
```

A lambda's own parameters and its own local variables are not captured. It may change those freely.

```quiz
Which of these lines compile? Assume `import java.util.*;` and `import java.util.function.*;`. (`list.forEach(c)` calls the `Consumer` `c` once for each item in the list.)

- [x] `int base = 10; Function<Integer, Integer> f = x -> x + base;`
- [ ] `int total = 0; List.of(1, 2, 3).forEach(x -> total += x);` :: `total += x` reassigns `total`, so it is not effectively final and the lambda cannot use it.
- [ ] `int n = 5; n = 6; Predicate<String> p = s -> s.length() > n;` :: `n` is reassigned on the second statement. Even though the lambda comes after, `n` is not effectively final, so capturing it is an error.
- [x] `List<Integer> out = new ArrayList<>(); Consumer<Integer> c = x -> out.add(x);`

> `base` is set once and never changes, and `out` is never reassigned (adding to the list changes the list, not the variable). The other two reassign a captured variable. To add up numbers without a captured counter, use a loop, or the streams you will meet in the next unit.
```

```code
title: Capture a prefix
mode: method
hint: The method must return a lambda that uses `prefix`, so the lambda goes in the `return` statement: `return s -> ...;`.
hint: A `String` has `startsWith(...)`. Call it on `s` with `prefix` as the argument.
hint: `return s -> s.startsWith(prefix);`
Write `static Predicate<String> startsWith(String prefix)`. It returns a predicate that is true for strings starting with `prefix`.

The returned predicate keeps the `prefix` it was made with. Making a second one with a different prefix does not change the first.

~~~starter
import java.util.function.*;

static Predicate<String> startsWith(String prefix) {
    return s -> false;
}
~~~
~~~check
import java.util.function.*;
Check.check("startsWith(\"ab\").test(\"abc\")", true, () -> startsWith("ab").test("abc"));
Check.check("startsWith(\"ab\").test(\"cab\")", false, () -> startsWith("ab").test("cab"));
Check.check("two predicates, first one still checks \"x\"", true, () -> { Predicate<String> px = startsWith("x"); Predicate<String> py = startsWith("y"); return px.test("xray") && !py.test("xray") && py.test("yak"); });
~~~
~~~solution
import java.util.function.*;

static Predicate<String> startsWith(String prefix) {
    return s -> s.startsWith(prefix);
}
~~~
```

## Step 5: Code you pass to be run later

In Module 1 (*Unit tests and JUnit*, Step 4) you wrote tests like this one, and you were told to read `() ->` as "run this code":

```java
assertThrows(IllegalArgumentException.class, () -> parseAge("-5"));
```

The second argument is a lambda with no parameters and no result: `() -> parseAge("-5")`. It is the **code to run**. `assertThrows` runs it inside its own `try`, and passes if it throws `IllegalArgumentException`. Without the `() ->`, Java would call `parseAge("-5")` first, to work out the argument, before `assertThrows` even started. The exception would escape the test. (In fact Java rejects that line: `assertThrows` wants code to run, not a result.) The lambda delays the call until `assertThrows` is ready.

This is the same idea as every lambda in this lesson: the method gets code as a value and decides when to run it. You can do the same job yourself. `Runnable` is the functional interface for "nothing in, nothing out": its one method is `void run()`.

```java
static boolean throwsIllegalArgument(Runnable job) {
    try {
        job.run();
        return false;
    } catch (IllegalArgumentException e) {
        return true;
    }
}
```

```quiz
Why does `assertThrows(IllegalArgumentException.class, () -> parseAge("-5"))` need the `() ->`?

- [ ] Because `parseAge` returns nothing. :: The `() ->` is there whatever `parseAge` returns. Its job is to hold the call, not to match a return type.
- [x] So the call to `parseAge("-5")` runs inside `assertThrows`, where the exception can be caught, instead of running before it starts.
- [ ] Because lambdas are faster than normal method calls. :: Speed is not the reason. A lambda is a way to hand over code without running it yet.

> A method call is run the moment Java reaches it. Wrapping it in `() -> ...` makes it a value that `assertThrows` can run later, inside its own `try`.
```

```code
title: Count the jobs that fail
mode: method
hint: Loop over `jobs`. For each job, run it with `job.run()` inside a `try`, like `throwsIllegalArgument` above.
hint: Keep a counter outside the loop. In the `catch (IllegalArgumentException e)` part, add 1 to it. After the loop, return it.
hint: `int count = 0; for (Runnable job : jobs) { try { job.run(); } catch (IllegalArgumentException e) { count++; } } return count;`
Write `static int countFailures(List<Runnable> jobs)`. It runs every job in the list, in order, and returns how many of them threw an `IllegalArgumentException`. A job that throws must not stop the others from running.

A lambda that calls a method can be a `Runnable` even when the method returns something, like `() -> Integer.parseInt("12")`. The result is just thrown away.

~~~starter
import java.util.*;

static int countFailures(List<Runnable> jobs) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("one job that throws", 1, () -> { List<Runnable> jobs = List.of(() -> { throw new IllegalArgumentException("bad"); }); return countFailures(jobs); });
Check.check("jobs that all finish normally", 0, () -> { List<Runnable> jobs = List.of(() -> Integer.parseInt("12"), () -> { int x = 1 + 1; }); return countFailures(jobs); });
Check.check("Integer.parseInt(\"abc\") throws NumberFormatException, a kind of IllegalArgumentException", 2, () -> { List<Runnable> jobs = List.of(() -> Integer.parseInt("abc"), () -> { }, () -> { throw new IllegalArgumentException(); }); return countFailures(jobs); });
Check.check("every job still runs after one throws", 3, () -> { int[] ran = {0}; List<Runnable> jobs = List.of(() -> { ran[0]++; throw new IllegalArgumentException(); }, () -> ran[0]++, () -> ran[0]++); countFailures(jobs); return ran[0]; });
~~~
~~~solution
import java.util.*;

static int countFailures(List<Runnable> jobs) {
    int count = 0;
    for (Runnable job : jobs) {
        try {
            job.run();
        } catch (IllegalArgumentException e) {
            count++;
        }
    }
    return count;
}
~~~
```

## Step 6: Put it together

Build functions from their parameters, which is the same shape as the exercise you will do next lesson.

```code
title: Functions built from numbers
mode: method
hint: Each method returns a lambda, and the lambda uses the parameters of the method it came from.
hint: `inRange` returns a `Predicate<Integer>`. The number `n` is in range when it is at least `lo` and at most `hi`; join the two tests with `&&`.
hint: `multiplier` returns a `Function<Integer, Integer>`. Return `n -> n * k;`. `inRange` is `return n -> n >= lo && n <= hi;`.
Write two methods that return lambdas.

- `static Predicate<Integer> inRange(int lo, int hi)` is true for numbers from `lo` to `hi`, both ends included.
- `static Function<Integer, Integer> multiplier(int k)` multiplies its input by `k`.

~~~starter
import java.util.function.*;

static Predicate<Integer> inRange(int lo, int hi) {
    return n -> false;
}

static Function<Integer, Integer> multiplier(int k) {
    return n -> n;
}
~~~
~~~check
import java.util.function.*;
Check.check("inRange(2, 5).test(2)", true, () -> inRange(2, 5).test(2));
Check.check("inRange(2, 5).test(5)", true, () -> inRange(2, 5).test(5));
Check.check("inRange(2, 5).test(6)", false, () -> inRange(2, 5).test(6));
Check.check("inRange(2, 5).test(1)", false, () -> inRange(2, 5).test(1));
Check.check("multiplier(3).apply(4)", 12, () -> multiplier(3).apply(4));
Check.check("multiplier(0).apply(9)", 0, () -> multiplier(0).apply(9));
~~~
~~~solution
import java.util.function.*;

static Predicate<Integer> inRange(int lo, int hi) {
    return n -> n >= lo && n <= hi;
}

static Function<Integer, Integer> multiplier(int k) {
    return n -> n * k;
}
~~~
```

## Recap

- A lambda is a method with no name: `(params) -> expression`, or `(params) -> { statements; }` with `return` when it gives back a value.
- A lambda's type is a functional interface, one with exactly one abstract method. `Predicate` (to `boolean`), `Function` and `BiFunction` (to a value), `Supplier` (from nothing), `Consumer` (to nothing), `Comparator` (compare two).
- A lambda is a value: you can store it, pass it to a method, and return it. Its code runs only when its method is called.
- A lambda may use an outside local variable only if it is never reassigned (effectively final). Changing the object it points to is still allowed.
- `assertThrows(X.class, () -> ...)` works because the lambda is code that `assertThrows` runs for you, inside its own `try`.
