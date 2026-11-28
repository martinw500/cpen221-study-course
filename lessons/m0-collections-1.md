# Lists

```video
5dscMs2hnDI | LinkedList vs ArrayList · Coding with John · 12 min
```

By the end of this lesson you can store values in a list that grows and shrinks, use its common methods, avoid the two traps of `List<Integer>`, and tell a fixed list from one you can change.

## Step 1: A list is an array that grows

An array (Unit 1, lesson 4 "Arrays") has a length that is fixed when you make it. A **list** is like an array that can grow and shrink. You add a value and the list gets longer; you remove one and it gets shorter.

```java
import java.util.*;

List<String> names = new ArrayList<>();   // a new, empty list
names.add("Ada");                         // [Ada]
names.add("Linus");                       // [Ada, Linus]
```

Read the first line in pieces. `List<String>` is the type: a list whose elements are all `String`s. The `<String>` part says what kind of value the list holds. `new ArrayList<>()` makes an empty one. Always write `List` on the left and `ArrayList` on the right. `List` names what you can do with the list; `ArrayList` is one way of doing it. Unit 4 of this module, Inheritance and interfaces, explains how the two fit together.

The line `import java.util.*;` brings in every class of the `java.util` package, which holds `List` and `ArrayList` (Unit 2, lesson "static, constants and packages", Step 4). Keep it at the top of the editor.

`add(x)` puts `x` at the end. Printing a list shows its elements in square brackets, separated by a comma and a space: `[Ada, Linus]`. A list keeps repeats: adding `"Ada"` twice gives two `"Ada"`s.

The checks build the list they expect with `List.of("x", "y")`, a quick way to write a list in one line (Step 5 says more about it). Two lists are `equals` when they hold the same elements in the same order, whichever kind of list each one is.

```code
title: Two in a row
hint: Start with `List<String> out = new ArrayList<>();`.
hint: Call `out.add(...)` once for each of the two values.
hint: Add `a` first, then `b`, then `return out;`.
Write `static List<String> pair(String a, String b)` that returns a new list holding `a` and then `b`.

For example, `pair("x", "y")` is `[x, y]`.

~~~starter
import java.util.*;

static List<String> pair(String a, String b) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("pair(\"x\", \"y\")", List.of("x", "y"), () -> pair("x", "y"));
Check.check("pair(\"b\", \"a\")", List.of("b", "a"), () -> pair("b", "a"));
Check.check("pair(\"z\", \"z\")", List.of("z", "z"), () -> pair("z", "z"));
~~~
~~~solution
import java.util.*;

static List<String> pair(String a, String b) {
    List<String> out = new ArrayList<>();
    out.add(a);
    out.add(b);
    return out;
}
~~~
```

```quiz
What does the last line print?

~~~java
List<String> l = new ArrayList<>();
l.add("a");
l.add("b");
l.add("a");
System.out.println(l);
~~~

Type exactly what Java prints, brackets included.

= [a, b, a]
hint: Each `add` puts a value at the end. Does a list drop a repeated value?
hint: Nothing is dropped. Write the three values in the order they were added, inside square brackets.

> A list keeps every value you add, repeats included, in the order you added them. (A set, in a later lesson of this unit, is the collection that drops repeats.)
```

## Step 2: The common methods

A list has its own methods instead of the array's `[ ]` and `.length`. Here they are, traced on one list. The comment shows the list after each line.

```java
List<String> names = new ArrayList<>();
names.add("Ada");           // [Ada]
names.add("Linus");         // [Ada, Linus]
names.add(0, "Grace");      // [Grace, Ada, Linus]   insert at index 0; the rest shift right
names.get(1)                // "Ada"                 the element at index 1 (like a[1])
names.set(1, "Alan");       // [Grace, Alan, Linus]  replace the element at index 1
names.remove("Linus");      // [Grace, Alan]         remove by value: the first element equal to "Linus"
names.remove(0);            // [Alan]                remove by index: the element at index 0
names.size()                // 1                     the number of elements (like a.length)
names.contains("Alan")      // true
names.indexOf("Zed")        // -1                    not found, as with a String
names.isEmpty()             // false
```

`remove` has two forms, by value and by index. Step 3 shows when Java mixes them up. Indexes start at `0`, as with arrays. `get(5)` on a list that is too short throws `IndexOutOfBoundsException`, the list version of the array's `ArrayIndexOutOfBoundsException`.

To visit every element, use a for-each loop, exactly as with an array:

```java
int total = 0;
for (String s : names) {
    total += s.length();
}
```

To swap two elements you need a spare variable, because `set` overwrites. Here is how to swap the first two. The key line is the first: it saves the old value before `set` replaces it.

```java
String temp = names.get(0);
names.set(0, names.get(1));
names.set(1, temp);
```

```quiz
What is `l` after the last line?

~~~java
List<String> l = new ArrayList<>();
l.add("x");
l.add("y");
l.add(1, "z");
l.set(0, "w");
l.remove("y");
~~~

Type the list as Java prints it, brackets included.

= [w, z]
hint: Write the list after each line. After `add(1, "z")` the list is `[x, z, y]`.
hint: `set(0, "w")` replaces the element at index 0. `remove("y")` removes the element equal to `"y"`.

> Line by line: `[x]`, `[x, y]`, then `add(1, "z")` inserts at index 1 to give `[x, z, y]`. `set(0, "w")` replaces `x`: `[w, z, y]`. `remove("y")` takes out `y`: `[w, z]`.
```

```code
title: Swap each pair
hint: The pairs start at the even indexes: 0, 2, 4, and so on. A loop can jump by 2 with `i += 2`.
hint: Loop `for (int i = 0; i + 1 < list.size(); i += 2)`. The condition `i + 1 < list.size()` stops before a last element that has no partner.
hint: Inside the loop, swap index `i` and index `i + 1` the way the example swapped `0` and `1`, with a spare variable.
Write `static void swapPairs(List<String> list)` that swaps the elements at indexes 0 and 1, then 2 and 3, and so on, changing `list` itself. If the list has an odd length, the last element has no partner and stays where it is.

For example, `[a, b, c, d, e]` becomes `[b, a, d, c, e]`.

The method returns nothing, yet the caller sees the change. The parameter is an arrow to the caller's list, the same way an array parameter is (Unit 1, lesson 4 "Arrays", Step 4).

~~~starter
import java.util.*;

static void swapPairs(List<String> list) {
}
~~~
~~~check
import java.util.*;
Check.check("swapPairs([a, b, c, d])", List.of("b", "a", "d", "c"), () -> { List<String> l = new ArrayList<>(List.of("a", "b", "c", "d")); swapPairs(l); return l; });
Check.check("swapPairs([a, b, c, d, e])", List.of("b", "a", "d", "c", "e"), () -> { List<String> l = new ArrayList<>(List.of("a", "b", "c", "d", "e")); swapPairs(l); return l; });
Check.check("swapPairs([a])", List.of("a"), () -> { List<String> l = new ArrayList<>(List.of("a")); swapPairs(l); return l; });
Check.check("swapPairs([])", List.of(), () -> { List<String> l = new ArrayList<>(); swapPairs(l); return l; });
~~~
~~~solution
import java.util.*;

static void swapPairs(List<String> list) {
    for (int i = 0; i + 1 < list.size(); i += 2) {
        String temp = list.get(i);
        list.set(i, list.get(i + 1));
        list.set(i + 1, temp);
    }
}
~~~
```

```code
title: The longest word
hint: Keep the best word so far, as in Unit 1, lesson 3 "Decisions and loops", Step 5. Start with `""`.
hint: Use a for-each loop. Replace `best` only when `w.length() > best.length()`, so the first of two equal-length words stays.
hint: An empty list never enters the loop, so `""` is returned for it.
Write `static String longest(List<String> words)` that returns the longest word. If two words are equally long, return the earlier one. For an empty list, return `""`.

For example, `longest(List.of("a", "abc", "de"))` is `"abc"`.

~~~starter
import java.util.*;

static String longest(List<String> words) {
    return "";
}
~~~
~~~check
import java.util.*;
Check.check("longest([a, abc, de])", "abc", () -> longest(List.of("a", "abc", "de")));
Check.check("longest([ab, cd])", "ab", () -> longest(List.of("ab", "cd")));
Check.check("longest([])", "", () -> longest(List.of()));
Check.check("longest([hello, hi, hey])", "hello", () -> longest(List.of("hello", "hi", "hey")));
~~~
~~~solution
import java.util.*;

static String longest(List<String> words) {
    String best = "";
    for (String w : words) {
        if (w.length() > best.length()) best = w;
    }
    return best;
}
~~~
```

## Step 3: Lists hold objects, and `remove` has two meanings

A list can only hold **objects**, not the primitive types `int`, `double` and `boolean`. So you write `List<Integer>`, never `List<int>`. `Integer` is the object version of `int`. Java converts between them for you, which is called **boxing**:

```java
List<Integer> nums = new ArrayList<>();
nums.add(5);            // the int 5 is boxed into an Integer
int first = nums.get(0); // and unboxed back into an int
```

Boxing is silent, so it causes a trap. `remove` has two forms: `remove(int index)` removes the element at a position, and `remove(Object o)` removes the first element equal to `o`. On a `List<String>` there is no confusion, because a `String` is never an `int`. On a `List<Integer>`, a plain number means a position:

```java
List<Integer> nums = new ArrayList<>(List.of(10, 2, 30, 1));
nums.remove(1);                    // index 1: removes the 2.        [10, 30, 1]
nums.remove(Integer.valueOf(1));   // the value 1: removes the 1.    [10, 30]
```

`Integer.valueOf(1)` is how you say "the `Integer` object 1", which tells Java you mean the value, not the position.

Boxing also happens when you pass an `int` to a method whose parameter is an `Integer`: `sameValue(7, 7)` in the next step boxes both 7s for you.

```quiz
What is `n` after the last line?

~~~java
List<Integer> n = new ArrayList<>(List.of(2, 0, 1));
n.remove(2);
n.remove(Integer.valueOf(0));
~~~

Type the list as Java prints it, brackets included.

= [2]
hint: `n.remove(2)` has a plain number, so it removes the element at index 2. Which element is that?
hint: Index 2 holds `1`, so after the first line `n` is `[2, 0]`. Then the second line removes the value `0`.

> `remove(2)` means index 2, which holds `1`. That leaves `[2, 0]`. `remove(Integer.valueOf(0))` removes the value `0`, leaving `[2]`. If the second line had been `remove(0)`, it would have removed the element at index 0, the `2`.
```

```code
title: Remove a value
hint: `v` is an `int`, and a plain `int` inside `remove(...)` is read as an index. You want the value.
hint: Turn `v` into an `Integer` object first, the way the example did with the number 1.
hint: Pass `Integer.valueOf(v)` to `remove`. One line is enough, and it removes only the first match, as the `[5, 7, 5]` check expects.
Write `static void removeValue(List<Integer> list, int v)` that removes the first element equal to `v` from `list`. If `v` is not in the list, nothing changes.

For example, `[10, 2, 30, 1]` with `v = 1` becomes `[10, 2, 30]`.

~~~starter
import java.util.*;

static void removeValue(List<Integer> list, int v) {
}
~~~
~~~check
import java.util.*;
Check.check("removeValue([10, 2, 30, 1], 1)", List.of(10, 2, 30), () -> { List<Integer> l = new ArrayList<>(List.of(10, 2, 30, 1)); removeValue(l, 1); return l; });
Check.check("removeValue([5, 7, 5], 5)", List.of(7, 5), () -> { List<Integer> l = new ArrayList<>(List.of(5, 7, 5)); removeValue(l, 5); return l; });
Check.check("removeValue([4, 6], 9)", List.of(4, 6), () -> { List<Integer> l = new ArrayList<>(List.of(4, 6)); removeValue(l, 9); return l; });
~~~
~~~solution
import java.util.*;

static void removeValue(List<Integer> list, int v) {
    list.remove(Integer.valueOf(v));
}
~~~
```

## Step 4: Comparing `Integer`s

The second trap is `==`. Unit 1, lesson 5 "Strings and characters", Step 5, showed that `==` on two `String`s asks "are these the same object?" and `.equals` asks "do they have the same text?". Unit 2, lesson "References, null and equality", Step 2, showed the same rule for all objects. `Integer` is an object too, so the same rule applies:

```java
Integer a = 1000;
Integer b = 1000;
a == b          // false: two separate objects
a.equals(b)     // true: the same value
```

It gets worse. To save memory, boxing reuses one ready-made `Integer` for each small value, from `-128` to `127`. Two boxed `5`s are the same object, so `==` happens to say `true`. Two boxed `1000`s are two objects, so it says `false`. A program using `==` can pass its small tests and fail on real data. Always use `.equals` to compare two `Integer`s.

The comparisons `<`, `<=`, `>` and `>=` are safe. They unbox both sides and compare the numbers. Only `==` and `!=` are the problem.

```code
title: Same value?
hint: `==` asks whether `a` and `b` are the same object. It happens to work for 7, but the 1000 check shows it fails for big values.
hint: You want the method that compares contents, the one you use for two `String`s.
hint: Call `equals` on `a`, pass it `b`, and return the answer.
Write `static boolean sameValue(Integer a, Integer b)` that returns `true` when `a` and `b` hold the same number.

For example, `sameValue(7, 7)` is `true` and `sameValue(7, 8)` is `false`.

~~~starter
static boolean sameValue(Integer a, Integer b) {
    return false;
}
~~~
~~~check
Check.check("sameValue(7, 7)", true, () -> sameValue(7, 7));
Check.check("sameValue(7, 8)", false, () -> sameValue(7, 8));
Check.check("sameValue(1000, 1000)", true, () -> sameValue(1000, 1000));
Check.check("sameValue(-500, -500)", true, () -> sameValue(-500, -500));
~~~
~~~solution
static boolean sameValue(Integer a, Integer b) {
    return a.equals(b);
}
~~~
```

```quiz
What do the two `println` lines print?

~~~java
List<Integer> list = new ArrayList<>();
list.add(1000);
list.add(1000);
System.out.println(list.get(0) == list.get(1));
System.out.println(list.get(0).equals(list.get(1)));
~~~

- [ ] `true` then `true` :: 1000 is above 127, so boxing does not reuse one object: each `add(1000)` makes its own `Integer`, and `==` finds two different objects.
- [x] `false` then `true`
- [ ] `true` then `false` :: It is the other way round. `==` compares objects, and `equals` compares values.
- [ ] `false` then `false` :: The two `Integer`s hold the same number, so `equals` gives `true`.

> `get(0)` and `get(1)` are two separate `Integer` objects that both hold 1000. `==` asks whether they are the same object, so `false`. `equals` asks whether the values match, so `true`.
```

## Step 5: Fixed lists and changeable copies

`List.of(...)` makes a list in one line. It is a **fixed** list: it can never change. Any change, such as `add`, `remove` or `set`, throws `UnsupportedOperationException`.

```java
List<String> fixed = List.of("a", "b");
fixed.get(0)          // "a": reading is fine
fixed.add("c");       // throws UnsupportedOperationException
```

To get a list you can change, make a copy: `new ArrayList<>(fixed)` builds a new `ArrayList` holding the same elements. Changing the copy does not touch the original.

```java
List<String> copy = new ArrayList<>(fixed);
copy.add("c");        // fine: copy is [a, b, c], fixed is still [a, b]
```

One side note. Java has a second list, `LinkedList`, with the same methods. It stores its elements as a chain instead of inside an array. This course uses `ArrayList`; the video at the top compares the two if you are curious.

```quiz
`List<Integer> fixed = List.of(1, 2, 3);` Which lines throw `UnsupportedOperationException`? Select all.

- [x] `fixed.add(4);`
- [ ] `int x = fixed.get(0);` :: Reading never changes a list, so a fixed list allows it.
- [x] `fixed.set(0, 9);`
- [ ] `List<Integer> c = new ArrayList<>(fixed); c.add(4);` :: `c` is a separate `ArrayList` with its own elements, so it can change. Only `fixed` is locked.
- [ ] `fixed.size();` :: Asking for the size changes nothing, so it is allowed.

> A fixed list refuses every change, including `set`, which keeps the same length. Reading it is fine, and so is copying it into a new `ArrayList` that you can change.
```

```code
title: Add the total
hint: The input may be a fixed `List.of(...)`, so do not call `add` on it.
hint: Make a changeable copy with `new ArrayList<>(nums)`, then add to the copy.
hint: Add up the numbers with a for-each loop, then `out.add(total);` and `return out;`.
Write `static List<Integer> withTotal(List<Integer> nums)` that returns a new list holding the same numbers followed by their sum. Do not change `nums`.

For example, `withTotal(List.of(1, 2, 3))` is `[1, 2, 3, 6]`, and `withTotal(List.of())` is `[0]`.

~~~starter
import java.util.*;

static List<Integer> withTotal(List<Integer> nums) {
    return nums;
}
~~~
~~~check
import java.util.*;
Check.check("withTotal([1, 2, 3])", List.of(1, 2, 3, 6), () -> withTotal(List.of(1, 2, 3)));
Check.check("withTotal([])", List.of(0), () -> withTotal(List.of()));
Check.check("withTotal([-4, 4, 9])", List.of(-4, 4, 9, 9), () -> withTotal(List.of(-4, 4, 9)));
Check.check("input list unchanged", List.of(5, 5), () -> { List<Integer> in = new ArrayList<>(List.of(5, 5)); withTotal(in); return in; });
~~~
~~~solution
import java.util.*;

static List<Integer> withTotal(List<Integer> nums) {
    List<Integer> out = new ArrayList<>(nums);
    int total = 0;
    for (int x : nums) total += x;
    out.add(total);
    return out;
}
~~~
```

## Step 6: Put it together: merge two sorted lists

Two lists are each in increasing order. You want one new list, also in increasing order, holding all the values. The trick is to keep one position in each list, `i` and `j`. Take the smaller of `a.get(i)` and `b.get(j)`, add it to the new list, and move only that list's position forward. When one list runs out, add what is left of the other.

Merging `a = [1, 4]` and `b = [2, 3]`:

```text
i=0, j=0: compare 1 and 2, take 1 (from a)   out = [1]
i=1, j=0: compare 4 and 2, take 2 (from b)   out = [1, 2]
i=1, j=1: compare 4 and 3, take 3 (from b)   out = [1, 2, 3]
b has run out. Add the rest of a: 4.         out = [1, 2, 3, 4]
```

The first part, "while both lists still have values", is one `while` loop with two conditions joined by `&&`:

```java
while (i < a.size() && j < b.size()) {
    if (a.get(i) <= b.get(j)) {     // the smaller front value is taken
        out.add(a.get(i));
        i++;                        // only a moves on
    } else {
        out.add(b.get(j));
        j++;                        // only b moves on
    }
}
```

The loop stops as soon as one list runs out. Whatever is left in the other list still has to be added.

```quiz
Merging `a = [2, 5, 6]` and `b = [1, 7]`. What is `out` after the first three values have been taken? Type it as Java prints a list, brackets included.

= [1, 2, 5]
hint: Compare `a.get(0)` and `b.get(0)` first. The smaller one is taken, and only that list moves on.
hint: Take 1 (from b). Then compare 2 and 7: take 2. Then compare 5 and 7.

> Compare 2 and 1: take 1 from `b`. Compare 2 and 7: take 2 from `a`. Compare 5 and 7: take 5 from `a`. So `out` is `[1, 2, 5]`, and `a` still has `6`, `b` still has `7`.
```

```code
title: Merge two sorted lists
hint: Start with `out`, `int i = 0;` and `int j = 0;`, then the loop from the example. Run the `merge([], [5, 6])` check in your head: the first loop never runs.
hint: After the first loop, one list may still have values. You do not know which, so handle both: one more loop that adds what is left of `a`, and one that adds what is left of `b`.
hint: The loop for the rest of `a` runs while `i < a.size()`: add `a.get(i)`, then `i++`. The one for `b` is the same with `j`. The list that ran out skips its loop.
Write `static List<Integer> merge(List<Integer> a, List<Integer> b)` that returns a new list holding every value of `a` and `b` in increasing order. Both inputs are already in increasing order, and may be empty or fixed lists, so do not change them.

For example, `merge(List.of(1, 4), List.of(2, 3))` is `[1, 2, 3, 4]`.

~~~starter
import java.util.*;

static List<Integer> merge(List<Integer> a, List<Integer> b) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("merge([1, 4], [2, 3])", List.of(1, 2, 3, 4), () -> merge(List.of(1, 4), List.of(2, 3)));
Check.check("merge([], [5, 6])", List.of(5, 6), () -> merge(List.of(), List.of(5, 6)));
Check.check("merge([5, 6], [])", List.of(5, 6), () -> merge(List.of(5, 6), List.of()));
Check.check("merge([1, 1, 3], [1, 2])", List.of(1, 1, 1, 2, 3), () -> merge(List.of(1, 1, 3), List.of(1, 2)));
Check.check("merge([1, 2, 3], [7, 8])", List.of(1, 2, 3, 7, 8), () -> merge(List.of(1, 2, 3), List.of(7, 8)));
Check.check("merge([300, 500], [300, 400])", List.of(300, 300, 400, 500), () -> merge(List.of(300, 500), List.of(300, 400)));
~~~
~~~solution
import java.util.*;

static List<Integer> merge(List<Integer> a, List<Integer> b) {
    List<Integer> out = new ArrayList<>();
    int i = 0;
    int j = 0;
    while (i < a.size() && j < b.size()) {
        if (a.get(i) <= b.get(j)) {
            out.add(a.get(i));
            i++;
        } else {
            out.add(b.get(j));
            j++;
        }
    }
    while (i < a.size()) {
        out.add(a.get(i));
        i++;
    }
    while (j < b.size()) {
        out.add(b.get(j));
        j++;
    }
    return out;
}
~~~
```

## Recap

- A `List` grows and shrinks. Write `List<String> names = new ArrayList<>();`. Its methods are `add`, `get`, `set`, `remove`, `size`, `contains`, `indexOf` and `isEmpty`.
- Lists hold objects, so use `List<Integer>`. On one, `remove(1)` removes the element at **index** 1; `remove(Integer.valueOf(1))` removes the **value** 1.
- Compare two `Integer`s with `.equals`, never `==`. The `<` and `>` comparisons are safe.
- `List.of(...)` is fixed: any change throws `UnsupportedOperationException`. `new ArrayList<>(other)` makes a copy you can change.
- Two lists are `equals` when they hold the same elements in the same order. Swap two elements with a spare variable, because `set` overwrites.
