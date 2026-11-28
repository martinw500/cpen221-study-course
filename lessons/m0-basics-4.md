# Arrays

```video
9dr2mHYYoug | Learn Java arrays in 9 minutes · Bro Code · 9 min
```

By the end of this lesson you can create an array, read and change its elements with an index or a for-each loop, build and return a new array, and explain why `int[] b = a;` does not make a copy.

## Step 1: Making and reading an array

An **array** is a row of boxes that all hold the same type. Its length is fixed when you make it. Each box has an **index**, its position, and the first index is `0`.

```java
int[] marks = {70, 85, 92};      // an array of 3 ints, filled in
int[] empty = new int[4];        // 4 ints, all start at 0
marks.length                     // 3   (no brackets after length)
marks[0]                         // 70  (the first one)
marks[2]                         // 92  (the last one: length - 1)
marks[1] = 100;                  // change the middle one
```

The type `int[]` means "an array of `int`". A new array starts with a default value in every box: `0` for numbers, `false` for `boolean`, and `null` for `String`. (`null` means "no value at all". Unit 2 of this module, Classes and objects, covers it.)

The valid indexes are `0` up to `length - 1`. Any other index is a run-time error (lesson 1). The compiler does not notice, but when the line runs, Java stops the program with an `ArrayIndexOutOfBoundsException`. An error like this is called an **exception**, and we say Java **throws** it.

```java
marks[3]       // throws: only 0, 1 and 2 exist
marks[-1]      // throws
```

To make an array where there is no declaration, for example to pass it straight into a method, write `new int[]{...}`. The examples on this page use this form, as in `lastElement(new int[]{4, 8, 15})`.

```code
title: The last element
hint: The last index is one less than the length.
hint: `a.length` is the number of elements, so the last element is at `a.length - 1`.
hint: `return a[a.length - 1];`
Write `static int lastElement(int[] a)` that returns the last element of `a`. Assume `a` has at least one element, so there is a last one to return.

For example, `lastElement(new int[]{4, 8, 15})` is `15`.

~~~starter
static int lastElement(int[] a) {
    return 0;
}
~~~
~~~check
Check.check("lastElement({4, 8, 15})", 15, () -> lastElement(new int[]{4, 8, 15}));
Check.check("lastElement({7})", 7, () -> lastElement(new int[]{7}));
Check.check("lastElement({-1, -2})", -2, () -> lastElement(new int[]{-1, -2}));
~~~
~~~solution
static int lastElement(int[] a) {
    return a[a.length - 1];
}
~~~
```

```quiz
What happens when this code runs?

~~~java
int[] a = new int[5];
a[a.length] = 1;
~~~

- [ ] It adds a sixth element :: An array's length never changes after it is made. There are only 5 boxes.
- [ ] The program does not compile :: The compiler does not check index values. The mistake only shows up when the line runs.
- [x] It throws `ArrayIndexOutOfBoundsException`.
- [ ] It sets the last element, `a[4]` :: `a.length` is `5`, and Java never adjusts an index for you. The last element is `a[a.length - 1]`.

> `a.length` is `5`, so the line is `a[5] = 1`. The valid indexes of a 5-element array are `0` to `4`. Index `5` is one past the end, so the program stops with `ArrayIndexOutOfBoundsException` when that line runs. This off-by-one mistake is very common: the last box is always `length - 1`.
```

```quiz
What is `a[2]` after this code?

~~~java
int[] a = new int[3];
a[1] = 5;
a[2] = a[0] + a[1];
~~~

= 5
hint: A new `int` array starts with `0` in every box. Which boxes does the code change, and in what order?
hint: `a[0]` is never changed, so it is still `0`.

> `new int[3]` starts as `{0, 0, 0}`. Then `a[1]` becomes `5`. So `a[2]` is `a[0] + a[1]`, which is `0 + 5`, which is `5`.
```

## Step 2: Looping over an array

To visit every element, use a loop. There are two kinds.

An **index loop** counts through the positions, so you have both the position `i` and the element `a[i]`. This one returns the position of the first box that holds `target`:

```java
static int indexOf(int[] a, int target) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] == target) return i;   // i is the position, a[i] the value there
    }
    return -1;                           // not found anywhere
}
```

A **for-each loop** hands you each element in turn, with no index at all:

```java
int total = 0;
for (int x : a) {
    total += x;        // x is each element, one after another
}
```

Read `for (int x : a)` as "for each `int x` in `a`". Use for-each when you only need the values. It is shorter, and there is no index to get wrong.

Use an index loop when you need the position: to know where something is, to **write** into the array, or to walk two arrays side by side. A for-each variable is only a copy of the element, so changing it does not change the array.

```java
for (int i = 0; i < a.length; i++) {
    a[i] = a[i] + 1;       // changes the array itself
}
for (int x : a) {
    x = x + 1;             // changes only the copy x: the array is unchanged
}
```

When a method writes into an array it was given, the caller sees the change. Lesson 2 said a method cannot change its caller's variables. Step 4 shows why arrays do not break that rule.

```code
title: Position of the biggest
hint: You need the position, not the value, so use an index loop.
hint: This is "keep the best so far" from lesson 3, but you keep a position. Start with `int best = 0;` and update `best` to `i` when `a[i] > a[best]`.
hint: Start the loop at `i = 1`. Use `>`, not `>=`, so a later equal value does not replace the first one. Return `best` after the loop.
Write `static int indexOfMax(int[] a)` that returns the index of the largest element. If the largest value appears more than once, return the first position. Assume `a` has at least one element.

For example, `indexOfMax(new int[]{3, 9, 2, 9})` is `1`.

~~~starter
static int indexOfMax(int[] a) {
    return 0;
}
~~~
~~~check
Check.check("indexOfMax({3, 9, 2, 9})", 1, () -> indexOfMax(new int[]{3, 9, 2, 9}));
Check.check("indexOfMax({5})", 0, () -> indexOfMax(new int[]{5}));
Check.check("indexOfMax({1, 2, 3, 4})", 3, () -> indexOfMax(new int[]{1, 2, 3, 4}));
Check.check("indexOfMax({-5, -2, -9})", 1, () -> indexOfMax(new int[]{-5, -2, -9}));
~~~
~~~solution
static int indexOfMax(int[] a) {
    int best = 0;
    for (int i = 1; i < a.length; i++) {
        if (a[i] > a[best]) {
            best = i;
        }
    }
    return best;
}
~~~
```

```code
title: Double every element in place
hint: The starter changes only the copy `x`. To change the array itself, you need the position of each element.
hint: Use an index loop: `for (int i = 0; i < a.length; i++)`.
hint: `a[i] = a[i] * 2;` inside the loop. The method returns nothing: the array itself is changed.
Write `static void doubleAll(int[] a)` that multiplies every element of `a` by 2, changing `a` itself.

For example, after `doubleAll(a)` with `a = {1, 2, 3}`, the array `a` is `{2, 4, 6}`.

~~~starter
static void doubleAll(int[] a) {
    for (int x : a) {
        x = x * 2;
    }
}
~~~
~~~check
Check.check("a after doubleAll({1, 2, 3})", new int[]{2, 4, 6}, () -> { int[] arr = {1, 2, 3}; doubleAll(arr); return arr; });
Check.check("a after doubleAll({-4, 0})", new int[]{-8, 0}, () -> { int[] arr = {-4, 0}; doubleAll(arr); return arr; });
Check.check("a after doubleAll({})", new int[]{}, () -> { int[] arr = {}; doubleAll(arr); return arr; });
~~~
~~~solution
static void doubleAll(int[] a) {
    for (int i = 0; i < a.length; i++) {
        a[i] = a[i] * 2;
    }
}
~~~
```

```quiz
What is `a` after this code?

~~~java
int[] a = {1, 2, 3};
for (int x : a) {
    x = x * 10;
}
~~~

- [ ] `{10, 20, 30}` :: `x` is only a copy of each element. Changing the copy does not change the array.
- [x] `{1, 2, 3}`
- [ ] `{10, 2, 3}` :: Nothing is written into the array, not even the first element.

> The for-each variable `x` is a copy of each element. Multiplying `x` changes the copy and then throws it away. To change the array you write into it by position: `a[i] = ...`.
```

## Step 3: Returning a new array

A method can build a new array from the one it receives and return it. The steps are always the same: make an array of the right length, fill it in a loop, and return it.

```java
static int[] negated(int[] a) {
    int[] out = new int[a.length];     // same length as a
    for (int i = 0; i < a.length; i++) {
        out[i] = -a[i];                // fill each box
    }
    return out;
}
```

The input `a` is not changed. The loop reads from `a` and writes to `out`.

Sometimes box `i` of the result depends on the box before it. A **running total** is like that: box `i` holds the sum of the elements up to `i`. Keep the running total in a variable, and write it out on each pass.

```java
int running = 0;
for (int i = 0; i < a.length; i++) {
    running += a[i];
    out[i] = running;
}
```

```code
title: Squares
hint: Make a new array the same length as `a`, then fill it in an index loop.
hint: `int[] out = new int[a.length];`, then `out[i] = a[i] * a[i];` for each `i`.
hint: Return `out` after the loop.
Write `static int[] squares(int[] a)` that returns a new array where each element is the square of the element of `a` at the same position. `a` must not change.

For example, `squares(new int[]{1, -2, 3})` is `{1, 4, 9}`.

~~~starter
static int[] squares(int[] a) {
    return new int[0];
}
~~~
~~~check
Check.check("squares({1, -2, 3})", new int[]{1, 4, 9}, () -> squares(new int[]{1, -2, 3}));
Check.check("squares({})", new int[]{}, () -> squares(new int[]{}));
Check.check("squares({5})", new int[]{25}, () -> squares(new int[]{5}));
Check.check("input unchanged after squares({2, 3})", new int[]{2, 3}, () -> { int[] arr = {2, 3}; squares(arr); return arr; });
~~~
~~~solution
static int[] squares(int[] a) {
    int[] out = new int[a.length];
    for (int i = 0; i < a.length; i++) {
        out[i] = a[i] * a[i];
    }
    return out;
}
~~~
```

```code
title: Running totals
hint: Each box of the result is the sum of the input boxes from position 0 up to that position.
hint: Keep a variable `running` that starts at 0. On each pass add `a[i]` to it and store it in `out[i]`.
hint: Make `out` with `new int[a.length]`, loop with an index, `running += a[i]; out[i] = running;`, then return `out`.
Write `static int[] prefixSums(int[] a)` that returns a new array where each element is the sum of all elements of `a` up to and including that position.

For example, `prefixSums(new int[]{1, 2, 3, 4})` is `{1, 3, 6, 10}`.

~~~starter
static int[] prefixSums(int[] a) {
    return new int[0];
}
~~~
~~~check
Check.check("prefixSums({1, 2, 3, 4})", new int[]{1, 3, 6, 10}, () -> prefixSums(new int[]{1, 2, 3, 4}));
Check.check("prefixSums({5})", new int[]{5}, () -> prefixSums(new int[]{5}));
Check.check("prefixSums({})", new int[]{}, () -> prefixSums(new int[]{}));
Check.check("prefixSums({3, -3, 3})", new int[]{3, 0, 3}, () -> prefixSums(new int[]{3, -3, 3}));
~~~
~~~solution
static int[] prefixSums(int[] a) {
    int[] out = new int[a.length];
    int running = 0;
    for (int i = 0; i < a.length; i++) {
        running += a[i];
        out[i] = running;
    }
    return out;
}
~~~
```

```quiz
What does `out` hold after this code?

~~~java
int[] a = {2, 5, 1};
int[] out = new int[a.length];
for (int i = 1; i < a.length; i++) {
    out[i] = a[i] + a[i - 1];
}
~~~

- [ ] `{2, 7, 6}` :: The loop starts at `i = 1`, so box 0 of `out` is never written. It keeps its starting value.
- [ ] `{7, 6}` :: `out` was made with `new int[a.length]`, so it has 3 boxes, even though one is never written.
- [x] `{0, 7, 6}`
- [ ] It throws `ArrayIndexOutOfBoundsException` :: `i` starts at 1, so `i - 1` is never below 0. And `i` stops before `a.length`. Every index used is valid.

> `out` has 3 boxes, all starting at `0`. The loop runs for `i = 1` (`5 + 2` is `7`) and `i = 2` (`1 + 5` is `6`). Box 0 is never written, so it stays `0`.
```

## Step 4: Two names, one array

An array is an **object**: a value that has its own place in the computer's memory, apart from any variable. An array variable does not hold the array itself. It holds a **reference**: something that says where the array is, like an arrow pointing at it. So `=` between array variables copies the arrow, not the array.

```java
int[] a = {1, 2, 3};
int[] b = a;                 // b gets a copy of the arrow: same array
b[0] = 99;
System.out.println(a[0]);    // 99
```

```text
a ---+
     +--->  {99, 2, 3}
b ---+
```

When two names lead to the same array, they are **aliases**, and this is called **aliasing**. A change made through one name shows up through the other.

This is also why `doubleAll` in Step 2 works. The call copies the caller's arrow into the parameter `a`, so the method and the caller share one array. The caller's variable never changes, just as lesson 2 said. Only the array it points at changes.

Because array variables hold arrows, `==` on two arrays asks "is this the same array?", not "do they hold the same values?":

```java
int[] c = {99, 2, 3};
a == b      // true: one array, two names
a == c      // false: same values, but two separate arrays
```

Strings are objects too, and lesson 5 uses this same rule for them. Unit 2 of this module, Classes and objects, draws this arrow picture for every kind of object.

```quiz
What does this print?

~~~java
int[] a = {5, 6};
int[] b = a;
b[1] = 0;
System.out.println(a[1]);
~~~

- [ ] `6` :: That would be true if `b` were a copy. But `b = a` copies the reference, so both names reach the same array.
- [x] `0`
- [ ] `5` :: `a[1]` is the second element, not the first.

> `int[] b = a;` makes no new array. `a` and `b` are two names for the same one, so writing through `b` shows up in `a`.
```

```quiz
Which of these are `true`? Select all.

~~~java
int[] a = {4, 5};
int[] b = a;
int[] c = {4, 5};
~~~

- [x] `a == b`
- [ ] `a == c` :: `a` and `c` hold the same values, but they are two separate arrays. `==` asks "same array?", not "same values?".
- [ ] `b == c` :: `b` leads to `a`'s array, and `c` is a separate array. Two different arrays are never `==`.
- [x] `a[0] == c[0]`

> `==` on two array variables asks whether they lead to the same array. Only `a` and `b` do. `a[0] == c[0]` is different: it compares two `int`s, `4` and `4`, so it is `true`.
```

## Step 5: Copying an array

To get a separate array, you must make a new one. `new int[n]` does that (Step 3), but its boxes start at `0`. To copy the values as well, use `Arrays`.

`Arrays` is a class in Java's standard library with ready-made methods for arrays, the way `Math` (lesson 2) has them for numbers. A file that uses it needs this line at the very top:

```java
import java.util.Arrays;
```

An `import` line tells Java where to find a class. The starters below already have it, so leave it there. Unit 2 of this module, Classes and objects, explains `import`.

- `Arrays.copyOf(a, n)` returns a new array of length `n`, with the values of `a` copied in. If `n` is longer than `a`, the extra boxes are `0`.
- `Arrays.toString(a)` turns an array into text you can print. Printing an array directly shows a code like `[I@1b6d3586`, not its values.

```java
int[] a = {4, 5};
int[] c = Arrays.copyOf(a, a.length);    // {4, 5}: a separate array
c[1] = 50;                               // a is still {4, 5}
int[] d = Arrays.copyOf(a, 3);           // {4, 5, 0}: one box longer
System.out.println(Arrays.toString(c));  // [4, 50]
```

```quiz
`a` is an `int[]`. After which of these lines does `c[0] = 99;` leave `a` unchanged? Select all.

- [ ] `int[] c = a;` :: This copies only the reference. `c` and `a` are two names for one array, so `c[0] = 99` changes `a[0]` too.
- [x] `int[] c = Arrays.copyOf(a, a.length);`
- [x] `int[] c = new int[a.length];`
- [ ] `int[] b = a; int[] c = b;` :: Each `=` copies the reference again. All three names still lead to the one array.

> Only `new` and `Arrays.copyOf` make a new array. `Arrays.copyOf` also copies the values in, while `new int[a.length]` starts with zeros. Plain `=` between array variables never makes a new array, however many times you do it.
```

```code
title: Copy, then change
hint: The starter changes `a[0]`. `a` is another name for the caller's array, so the caller sees the change. Work on a separate array instead.
hint: Make the copy with `Arrays.copyOf(a, a.length)`, and change that copy instead of `a`.
hint: `int[] c = Arrays.copyOf(a, a.length); c[0] = 0; return c;`
Write `static int[] withFirstZeroed(int[] a)` that returns a copy of `a` whose first element is `0`. The array `a` itself must not change. Assume `a` has at least one element.

For example, `withFirstZeroed(new int[]{7, 8, 9})` is `{0, 8, 9}`.

~~~starter
import java.util.Arrays;

static int[] withFirstZeroed(int[] a) {
    a[0] = 0;
    return a;
}
~~~
~~~check
import java.util.Arrays;
Check.check("withFirstZeroed({7, 8, 9})", new int[]{0, 8, 9}, () -> withFirstZeroed(new int[]{7, 8, 9}));
Check.check("input unchanged after withFirstZeroed({7, 8, 9})", new int[]{7, 8, 9}, () -> { int[] arr = {7, 8, 9}; withFirstZeroed(arr); return arr; });
Check.check("result is a different array from the input", false, () -> { int[] arr = {1, 2}; return withFirstZeroed(arr) == arr; });
~~~
~~~solution
import java.util.Arrays;

static int[] withFirstZeroed(int[] a) {
    int[] c = Arrays.copyOf(a, a.length);
    c[0] = 0;
    return c;
}
~~~
```

```code
title: Add one at the end
hint: Arrays cannot grow, so you need a new, longer array.
hint: `Arrays.copyOf(a, a.length + 1)` copies everything and adds one more box, filled with `0`.
hint: Put `x` in the last box of the new array, `c[c.length - 1] = x;`, and return it.
Write `static int[] append(int[] a, int x)` that returns a new array with the elements of `a` followed by `x`. `a` must not change.

For example, `append(new int[]{1, 2}, 3)` is `{1, 2, 3}`.

~~~starter
import java.util.Arrays;

static int[] append(int[] a, int x) {
    return a;
}
~~~
~~~check
import java.util.Arrays;
Check.check("append({1, 2}, 3)", new int[]{1, 2, 3}, () -> append(new int[]{1, 2}, 3));
Check.check("append({}, 9)", new int[]{9}, () -> append(new int[]{}, 9));
Check.check("input unchanged after append({1, 2}, 3)", new int[]{1, 2}, () -> { int[] arr = {1, 2}; append(arr, 3); return arr; });
~~~
~~~solution
import java.util.Arrays;

static int[] append(int[] a, int x) {
    int[] c = Arrays.copyOf(a, a.length + 1);
    c[c.length - 1] = x;
    return c;
}
~~~
```

## Step 6: Put it together

Two arrays are **parallel** when position `i` of one goes with position `i` of the other. For example, `prices[i]` is the price of item `i`, and `counts[i]` is how many of it were bought. To use both, walk them with one index loop. This one counts the positions where two arrays of the same length hold the same value:

```java
int same = 0;
for (int i = 0; i < a.length; i++) {
    if (a[i] == b[i]) same++;
}
```

The two tasks below use the same shape, together with the sum pattern from lesson 3 and the `double` cast from lesson 1.

```code
title: Order total
hint: Walk both arrays with one index `i`, as in the example: you need `prices[i]` and `counts[i]` at the same position.
hint: Keep a `total` that starts at 0. Add `prices[i] * counts[i]` on each pass.
hint: The arrays have the same length, so loop `i` from 0 while `i < prices.length`. Return `total`.
Write `static int orderTotal(int[] prices, int[] counts)`. The two arrays have the same length: item `i` costs `prices[i]` and `counts[i]` of it were bought. Return the total cost.

For example, `orderTotal(new int[]{5, 2}, new int[]{3, 10})` is `35`, because 5 * 3 + 2 * 10.

~~~starter
static int orderTotal(int[] prices, int[] counts) {
    return 0;
}
~~~
~~~check
Check.check("orderTotal({5, 2}, {3, 10})", 35, () -> orderTotal(new int[]{5, 2}, new int[]{3, 10}));
Check.check("orderTotal({4}, {0})", 0, () -> orderTotal(new int[]{4}, new int[]{0}));
Check.check("orderTotal({}, {})", 0, () -> orderTotal(new int[]{}, new int[]{}));
Check.check("orderTotal({1, 1, 1}, {1, 2, 3})", 6, () -> orderTotal(new int[]{1, 1, 1}, new int[]{1, 2, 3}));
~~~
~~~solution
static int orderTotal(int[] prices, int[] counts) {
    int total = 0;
    for (int i = 0; i < prices.length; i++) {
        total += prices[i] * counts[i];
    }
    return total;
}
~~~
```

```code
title: Weighted average
hint: Add up `marks[i] * weights[i]` for every position, and also add up the weights.
hint: Keep two running totals, `weighted` and `weightSum`, both ints, in one index loop.
hint: Divide at the end with a `double`: `return (double) weighted / weightSum;`. An int division would drop the fraction.
Write `static double weightedAverage(int[] marks, int[] weights)`. The arrays have the same length, and the weights add up to more than 0. A weighted average is the sum of each `marks[i] * weights[i]`, divided by the sum of the weights.

For example, `weightedAverage(new int[]{80, 90}, new int[]{1, 3})` is `87.5`, because (80 * 1 + 90 * 3) / 4.

~~~starter
static double weightedAverage(int[] marks, int[] weights) {
    return 0;
}
~~~
~~~check
Check.check("weightedAverage({80, 90}, {1, 3})", 87.5, () -> weightedAverage(new int[]{80, 90}, new int[]{1, 3}));
Check.check("weightedAverage({70, 50}, {1, 1})", 60.0, () -> weightedAverage(new int[]{70, 50}, new int[]{1, 1}));
Check.check("weightedAverage({100}, {5})", 100.0, () -> weightedAverage(new int[]{100}, new int[]{5}));
Check.check("weightedAverage({60, 100}, {1, 0})", 60.0, () -> weightedAverage(new int[]{60, 100}, new int[]{1, 0}));
~~~
~~~solution
static double weightedAverage(int[] marks, int[] weights) {
    int weighted = 0;
    int weightSum = 0;
    for (int i = 0; i < marks.length; i++) {
        weighted += marks[i] * weights[i];
        weightSum += weights[i];
    }
    return (double) weighted / weightSum;
}
~~~
```

## Recap

- An array has a fixed length and one element type. Indexes run from `0` to `length - 1`; any other index throws `ArrayIndexOutOfBoundsException` when the line runs. `a.length` has no brackets. `new int[n]` starts filled with zeros.
- For-each (`for (int x : a)`) reads each value. Use an index loop when you need the position, want to write into the array, or walk two arrays together.
- To return a new array: `new int[a.length]`, fill it in a loop, `return` it. The input stays unchanged.
- An array variable holds a reference (an arrow) to the array. `int[] b = a;` makes no copy: `a` and `b` are two names for one array, and `a == b` asks "same array?", not "same values?".
- `Arrays.copyOf(a, n)` makes a real copy, and `Arrays.toString(a)` turns an array into text to print. Both need `import java.util.Arrays;`.
- Parallel arrays go together by position, so one index loop reads both.
