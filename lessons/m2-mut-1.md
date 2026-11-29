# Changing an object vs. changing a variable

```video
-5NC5_sI-vQ | Java is ALWAYS Pass By Value. Here's Why · Coding with John · 5 min
```

By the end of this lesson you can tell apart two things that look alike (moving a variable's arrow, and changing the object it points at), and predict which other variables notice each one.

## Step 1: Reassignment moves the arrow

You met this idea in the lesson on classes: a variable of an object type does not hold the object. It holds an **arrow** to the object. Drawing the arrows makes most bugs in this unit easy to see.

Here is a program with `String` variables:

```java
String s = "a";
String t = s;
s = s + "b";
```

After line 2, both variables point at the same `"a"`. Line 3 does not change that `"a"`. It builds a **new** string `"ab"` and moves `s`'s arrow to it. `t` was never touched.

```text
after line 2:   s --->  "a"  <--- t

after line 3:   s --->  "ab"
                t --->  "a"
```

Changing which object a variable points at is called **reassignment**. Only that one variable is affected. Strings are built this way: no method ever changes a `String` object, so every "change" makes a new string.

That has a trap. If you call a `String` method and do not keep the result, the new string is thrown away:

```java
String label = "r4";
label.toUpperCase();            // makes "R4", then drops it. label is still "r4".
label = label.toUpperCase();    // this keeps the new string
```

```quiz
What are `s` and `t` after these lines? Type them as `s, t`.

~~~java
String s = "go";
String t = s;
s = s + "al";
~~~

= goal, go
= goal,go
hint: Line 3 builds a new string. Which variable's arrow moves to it?
hint: `t` still points at the old string `"go"`.

> `s + "al"` makes a new string `"goal"` and moves only `s` to it. `t` still points at the old `"go"`. Strings never change, so nothing else can notice.
```

```code
title: Keep the new string
mode: method
hint: `s.toUpperCase()` returns a new string. Where does that new string go in the starter?
hint: A method call that returns a value can be returned directly.
hint: `return s.toUpperCase();`
Write `static String shout(String s)` that returns `s` in upper case. The starter calls `toUpperCase()` but throws the answer away.

For example, `shout("hi")` is `"HI"`.

~~~starter
static String shout(String s) {
    s.toUpperCase();
    return s;
}
~~~
~~~check
Check.check("shout(\"hi\")", "HI", () -> shout("hi"));
Check.check("shout(\"Go Bears\")", "GO BEARS", () -> shout("Go Bears"));
Check.check("shout(\"\")", "", () -> shout(""));
~~~
~~~solution
static String shout(String s) {
    return s.toUpperCase();
}
~~~
```

## Step 2: Mutation changes the object

Some objects can change. An `ArrayList` is one: `add` puts a new element **inside the same list**.

```java
List<String> a = new ArrayList<>();
List<String> b = a;
a.add("red");
```

Line 3 follows `a`'s arrow to the list and changes the list. No arrow moves. Since `b` points at the same list, `b` sees the new element too:

```text
a --->  [ "red" ]  <--- b       one list, two arrows
```

Changing the object itself is called **mutation**. Compare the two side by side:

| | What happens | Who notices |
| --- | --- | --- |
| Reassignment `a = ...` | `a`'s arrow moves to another object | only `a` |
| Mutation `a.add(...)` | the object changes, arrows stay | everyone pointing at it |

When two variables point at the same object we call them **aliases**. The next lesson is all about them. For now, just keep the table in mind.

```code
title: Mutate, don't reassign
mode: main
hint: The printed list must have both words, so the list itself has to change.
hint: You need one more `add` call, on `a` or on `b`. Both reach the same list.
hint: Replace the comment with `a.add("blue");`
`a` and `b` point at the same list. Replace the comment with one line that **mutates** the list so the program prints `[red, blue]`.

~~~starter
import java.util.*;

List<String> a = new ArrayList<>();
List<String> b = a;
a.add("red");
// your line here
System.out.println(b);
~~~
~~~check
Check.check("printed output", "[red, blue]\n", () -> Check.capture(Main::studentMain));
~~~
~~~solution
import java.util.*;

List<String> a = new ArrayList<>();
List<String> b = a;
a.add("red");
a.add("blue");
System.out.println(b);
~~~
```

```quiz
Some of these lines reassign a variable, and some mutate an object. Which ones **mutate**? Select all.

~~~java
List<String> xs = new ArrayList<>();      // line 1
xs.add("a");                              // line 2
xs = new ArrayList<>();                   // line 3
xs.add("b");                              // line 4
String w = "a";                           // line 5
w = w + "b";                              // line 6
~~~

- [ ] Line 1 :: `xs` is a new variable here, getting its first arrow. Nothing existing is changed.
- [x] Line 2
- [ ] Line 3 :: `xs = ...` moves the arrow of `xs` to a brand-new list. The old list is not changed (it is just left behind).
- [x] Line 4
- [ ] Line 6 :: `w + "b"` builds a new string, and `w = ...` moves the arrow. No `String` object ever changes.

> `add` changes a list that already exists, so lines 2 and 4 are mutations. Lines 3 and 6 are reassignments: an arrow moves. Line 1 and line 5 create a variable.
```

## Step 3: Immutable and mutable types

A type is **immutable** if its objects can never change after they are created. A type is **mutable** if they can.

- Immutable: `String`, `Integer` (and the other wrappers), a `record` whose parts are immutable.
- Mutable: `ArrayList`, `HashMap`, `StringBuilder`, and arrays such as `int[]`.

A `StringBuilder` is like a `String` you are allowed to edit. `append` changes the very same object:

```java
StringBuilder sb = new StringBuilder("foo");
sb.append("bar");          // sb's object is now "foobar". No new object.
String s = "foo";
s.concat("bar");           // a new string "foobar" is made and dropped. s is still "foo".
```

Why have both? Immutable objects are safe to pass around, because nobody can change them behind your back. But every change makes a new object, which costs time when you change a lot. Mutable objects change in place.

```quiz
Which of these types are **mutable**? Select all.

- [x] `ArrayList<String>`
- [ ] `String` :: A `String` never changes. Methods like `concat` and `toUpperCase` return a new string.
- [x] `StringBuilder`
- [ ] `Integer` :: An `Integer` always holds the number it was made with. `x + 1` gives a new `Integer`.
- [x] `int[]`
- [ ] `record Point(int x, int y)` :: A record's parts are `final` `int`s, and an `int` cannot change. So a `Point` never changes either.

> Lists, builders and arrays can be changed in place, so they are mutable. `String`, `Integer` and a record of plain values never change.
```

```code
title: One method that mutates, one that does not
mode: method
hint: A `StringBuilder` is mutable, so `sb.append(...)` changes the caller's object. Your method does not need to return anything.
hint: A `String` is not mutable, so `withBang` must build and return a new string.
hint: `sb.append("!");` for the first method, and `return s + "!";` for the second.
Write two methods.

- `static void addBang(StringBuilder sb)` adds `"!"` to the end of `sb`, in place. It returns nothing.
- `static String withBang(String s)` returns a new string, `s` followed by `"!"`.

~~~starter
static void addBang(StringBuilder sb) {
}

static String withBang(String s) {
    return s;
}
~~~
~~~check
Check.check("sb after addBang(sb) with sb = \"hi\"", "hi!", () -> { StringBuilder sb = new StringBuilder("hi"); addBang(sb); return sb.toString(); });
Check.check("withBang(\"hi\")", "hi!", () -> withBang("hi"));
Check.check("withBang leaves its argument alone", "hi", () -> { String s = "hi"; withBang(s); return s; });
~~~
~~~solution
static void addBang(StringBuilder sb) {
    sb.append("!");
}

static String withBang(String s) {
    return s + "!";
}
~~~
```

## Step 4: `final` fixes the arrow, not the object

The keyword `final` on a variable means it can never be **reassigned**: its arrow can never move. It says nothing about whether the object at the end of the arrow can change.

```java
final int n = 10;                          // n is 10 forever
final List<String> xs = new ArrayList<>();
xs.add("R4");                              // fine: this mutates the list
xs = new ArrayList<>();                    // ERROR: this would move the arrow
```

So `final String s` really is frozen, because a `String` cannot change anyway. But `final List<String> xs` only fixes which list `xs` points at. You can still add, remove and clear.

```text
final xs ---> [ "R4" ]     the arrow is locked; the list is not
```

```quiz
Here are four lines that follow `final List<String> xs = new ArrayList<>();`. Which ones compile? Select all.

- [x] `xs.add("a");`
- [ ] `xs = List.of("a");` :: This reassigns `xs`. `final` forbids it, so it does not compile.
- [x] `xs.clear();`
- [ ] `xs = xs;` :: This is still an assignment to a `final` variable, so it does not compile, even though nothing would change.

> `add` and `clear` only change the list, and `final` does not forbid that. Any line of the form `xs = ...` moves the arrow, and that is exactly what `final` forbids.
```

```code
title: A final parameter can still be mutated
mode: method
hint: You cannot write `xs = ...` here. Use a method call on `xs` instead.
hint: Which `List` method puts a new element at the end?
hint: `xs.add("done");`
The parameter `xs` is `final`, so its arrow cannot move. Write `static void finish(final List<String> xs)` so that it adds `"done"` to the end of the caller's list.

~~~starter
import java.util.*;

static void finish(final List<String> xs) {
}
~~~
~~~check
import java.util.*;
Check.check("list after finish([])", List.of("done"), () -> { List<String> xs = new ArrayList<>(); finish(xs); return xs; });
Check.check("list after finish([a, b])", List.of("a", "b", "done"), () -> { List<String> xs = new ArrayList<>(List.of("a", "b")); finish(xs); return xs; });
~~~
~~~solution
import java.util.*;

static void finish(final List<String> xs) {
    xs.add("done");
}
~~~
```

## Step 5: Java passes the arrow

When you call a method, Java gives the method a **copy of what the argument holds**. For an object variable that is a copy of the arrow. This is called pass by value.

Two things follow:

1. The method can follow its arrow and **mutate** the caller's object. The caller sees it.
2. The method can **reassign** its own parameter, but that only moves the method's own copy of the arrow. The caller's variable does not move.

```java
static void addOne(List<String> list) {
    list.add("one");               // follows the arrow: the caller's list changes
}
static void swapIn(List<String> list) {
    list = new ArrayList<>();      // moves only this method's copy of the arrow
    list.add("lost");              // goes into a new list nobody else can reach
}
```

```text
caller's  mine ---> [ "one" ]
                      ^
inside addOne: list --+           same arrow, so the change is seen

inside swapIn: list ---> [ "lost" ]   a new list; mine is not affected
```

```quiz
What does `mine` hold after this code?

~~~java
static void f(List<String> list) {
    list.add("a");
    list = new ArrayList<>();
    list.add("b");
}

List<String> mine = new ArrayList<>();
f(mine);
~~~

= [a]
= a
hint: The first `add` follows the arrow to `mine`'s list. Then the arrow is moved.
hint: Where does `"b"` go?

> `list.add("a")` changes your list. Then `list = new ArrayList<>()` moves only the method's copy of the arrow, so `"b"` goes into a different list. Your `mine` still points at the original, which holds only `"a"`.
```

```code
title: Empty the caller's list
mode: method
hint: Assigning a new list to `xs` only moves the method's own arrow.
hint: You need a method call on `xs` that removes every element. The `List` method `clear()` does that.
hint: `xs.clear();`
Write `static void empty(List<String> xs)` so that the caller's list is empty afterwards. The starter tries it by reassigning, which does not reach the caller.

~~~starter
import java.util.*;

static void empty(List<String> xs) {
    xs = new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("list after empty([a, b])", List.of(), () -> { List<String> xs = new ArrayList<>(List.of("a", "b")); empty(xs); return xs; });
Check.check("list after empty([])", List.of(), () -> { List<String> xs = new ArrayList<>(); empty(xs); return xs; });
~~~
~~~solution
import java.util.*;

static void empty(List<String> xs) {
    xs.clear();
}
~~~
```

## Step 6: Put it together

Predict first, then write.

```quiz
What does this program print?

~~~java
static void fix(List<String> a, StringBuilder sb, String s) {
    a.add("x");
    a = new ArrayList<>();
    a.add("y");
    sb.append("!");
    sb = new StringBuilder("new");
    s = s + "?";
}

List<String> list = new ArrayList<>();
StringBuilder sb = new StringBuilder("hi");
String s = "ok";
fix(list, sb, s);
System.out.println(list + " " + sb + " " + s);
~~~

- [ ] `[x, y] hi! ok?` :: The `y` went into a new list the caller cannot reach. `s = s + "?"` made a new string for the method's own `s`.
- [x] `[x] hi! ok`
- [ ] `[x] hinew ok?` :: `sb = new StringBuilder("new")` moves only the method's copy of the arrow, so the caller's builder stays `hi!`. And `s = s + "?"` moves only the method's `s`.
- [ ] `[y] hi ok` :: The first `add("x")` happened before the reassignment, on the caller's list, and `sb.append("!")` changed the caller's builder.

> `a.add("x")` and `sb.append("!")` mutate the caller's objects, so those stay. Every reassignment (`a = ...`, `sb = ...`, `s = ...`) moves only the method's own arrow, so none of them reaches the caller.
```

```code
title: Double every number in place
mode: method
hint: You cannot build a new list and return it: the caller's own list must change.
hint: Loop over the positions `0` to `xs.size() - 1`. `xs.get(i)` reads position `i`, and `xs.set(i, value)` replaces it.
hint: `for (int i = 0; i < xs.size(); i++) { xs.set(i, xs.get(i) * 2); }`
Write `static void doubleAll(List<Integer> xs)` that multiplies every element by `2`, **in the caller's list**. It returns nothing.

`xs.set(i, v)` replaces the element at position `i` with `v`. For example, `[1, 2, 3]` becomes `[2, 4, 6]`.

The starter builds a new list and drops it, so the caller sees no change.

~~~starter
import java.util.*;

static void doubleAll(List<Integer> xs) {
    List<Integer> result = new ArrayList<>();
    for (int x : xs) {
        result.add(x * 2);
    }
    xs = result;
}
~~~
~~~check
import java.util.*;
Check.check("list after doubleAll([1, 2, 3])", List.of(2, 4, 6), () -> { List<Integer> xs = new ArrayList<>(List.of(1, 2, 3)); doubleAll(xs); return xs; });
Check.check("list after doubleAll([])", List.of(), () -> { List<Integer> xs = new ArrayList<>(); doubleAll(xs); return xs; });
Check.check("the same list object is changed", true, () -> { List<Integer> xs = new ArrayList<>(List.of(5)); List<Integer> alias = xs; doubleAll(xs); return alias.equals(List.of(10)); });
~~~
~~~solution
import java.util.*;

static void doubleAll(List<Integer> xs) {
    for (int i = 0; i < xs.size(); i++) {
        xs.set(i, xs.get(i) * 2);
    }
}
~~~
```

## Recap

- **Reassignment** (`x = ...`) moves one variable's arrow. Only that variable is affected.
- **Mutation** (`x.add(...)`) changes the object. Every variable pointing at it sees the change.
- Strings and other immutable objects never change, so "changing" one makes a new object. Keep the result.
- `final` locks the arrow, not the object. A `final` list can still be changed.
- Java passes a copy of the arrow. A method can mutate the caller's object, but cannot move the caller's variable.
