# A method that calls itself

```video
k-7jJP7QFEM | Recursion in Java Full Tutorial - How to Create Recursive Methods · Coding with John · 11 min
```

By the end of this lesson you can write a recursive method with a base case and a recursive step, and trace it on the call stack to see what each call does.

## Step 1: A base case and a recursive step

A **recursive** method solves a problem by calling itself on a smaller version of the same problem. It always has two parts:

- **Base case:** an input so small that the method can answer it directly, with no call to itself.
- **Recursive step:** make the problem smaller, call the method on the smaller problem, then use that answer to build your own.

Here is a method that adds `1 + 2 + ... + n`. There is no loop:

```java
static int sumTo(int n) {              // requires n >= 0
    if (n == 0) return 0;              // base case: nothing to add
    return n + sumTo(n - 1);           // step: n, plus the sum of everything below n
}
```

The key line is the last one. Do not try to follow every call in your head. Instead, **pretend `sumTo(n - 1)` already works**. If it gives the right sum of `1 + ... + (n - 1)`, then adding `n` gives the right sum of `1 + ... + n`. You only have to get two things right: the base case, and one step.

```quiz
Here is a method that should return `n * (n - 1) * ... * 1`.

~~~java
static int product(int n) {   // requires n >= 1
    if (n == 1) return 1;
    return n * product(n - 1);
}
~~~

Which line is the base case?

- [x] `if (n == 1) return 1;`
- [ ] `return n * product(n - 1);` :: This line calls `product` again, so it is the recursive step. A base case answers without calling the method.
- [ ] `static int product(int n) {` :: That line only names the method. The base case is the line that answers directly for the smallest input.

> The base case is the input the method answers directly, with no recursive call: `n == 1`. The last line is the recursive step: it makes the problem smaller (`n - 1`) and combines the answer with `n`.
```

```code
title: Factorial
hint: The smallest input is `n == 0`. Its answer is `1`, because the product of nothing is `1`.
hint: For any larger `n`, the answer is `n` times the answer for `n - 1`.
hint: `if (n == 0) return 1;` then `return n * factorial(n - 1);`
Write `static int factorial(int n)`. The **factorial** of `n` is `n * (n - 1) * ... * 1`, and the factorial of `0` is `1`. Use recursion, not a loop.

For example, `factorial(4)` is `24`, because `4 * 3 * 2 * 1 = 24`.

~~~starter
static int factorial(int n) {   // requires n >= 0
    return 0;
}
~~~
~~~check
Check.check("factorial(0)", 1, () -> factorial(0));
Check.check("factorial(1)", 1, () -> factorial(1));
Check.check("factorial(4)", 24, () -> factorial(4));
Check.check("factorial(6)", 720, () -> factorial(6));
~~~
~~~solution
static int factorial(int n) {
    if (n == 0) return 1;
    return n * factorial(n - 1);
}
~~~
```

## Step 2: The call stack

Each call to a method gets its own **frame** on the **call stack**. A frame holds that call's own copy of the parameters. The newest frame is on top. A call waits, frozen in its frame, until the call it made returns.

Here is `sumTo(3)` going down, and then coming back up:

```text
Going down (each call makes a new frame on top):

  | sumTo(0)   n = 0  |   <- top: base case, returns 0
  | sumTo(1)   n = 1  |   waits for sumTo(0)
  | sumTo(2)   n = 2  |   waits for sumTo(1)
  | sumTo(3)   n = 3  |   waits for sumTo(2)
  | main              |

Coming back up (each frame finishes and is removed):

  sumTo(0) returns 0
  sumTo(1) returns 1 + 0 = 1
  sumTo(2) returns 2 + 1 = 3
  sumTo(3) returns 3 + 3 = 6
```

Notice two things. Every frame has its own `n`: the `n` in the `sumTo(1)` frame is `1`, whatever the other frames hold. And the adding happens on the way **up**. The base case's answer is what everything else is built on.

```quiz
`sumTo(4)` is called from `main`. At the deepest moment, how many `sumTo` frames are on the stack?

- [ ] 4 :: Count the base case too. `sumTo(0)` has its own frame.
- [x] 5
- [ ] 1 :: A call does not leave the stack when it calls itself. It waits there, so frames pile up.
- [ ] 10 :: That is the sum, not the number of frames. There is one frame per call, and the calls are `sumTo(4)`, `sumTo(3)`, and so on down to `sumTo(0)`.

> The calls are `sumTo(4)`, `sumTo(3)`, `sumTo(2)`, `sumTo(1)` and `sumTo(0)`. Each waits on the stack for the next, so at the deepest moment all 5 are there.
```

```quiz
Look at the `sumTo(3)` stack above. When the `sumTo(2)` frame finishes, what does it return, and what is the value of `n` in it?

- [ ] It returns `2`, with `n = 2`. :: It adds `n` to the answer from the call below it, which is `1`, so it returns more than `2`.
- [x] It returns `3`, with `n = 2`.
- [ ] It returns `3`, with `n = 3`. :: `n = 3` belongs to the `sumTo(3)` frame. Each frame has its own copy of `n`, and this one is the `sumTo(2)` frame.
- [ ] It returns `6`, with `n = 2`. :: `6` is the final answer, returned by the `sumTo(3)` frame after `sumTo(2)` is done.

> The `sumTo(2)` frame holds `n = 2`. It waits for `sumTo(1)`, which returns `1`, and then returns `2 + 1 = 3`.
```

## Step 3: Recursion on strings and lists

You can shrink a problem by making a string shorter. Two `String` methods help: `s.charAt(0)` is the first character, and `s.substring(1)` is everything after the first character. `s.isEmpty()` is `true` for the empty string `""`, which is the natural base case.

```java
static int length(String s) {
    if (s.isEmpty()) return 0;               // base case: empty string
    return 1 + length(s.substring(1));       // one for the first char, plus the rest
}
```

The same shape works on a linked list, a chain of nodes where each `Node` has an `int value` and a `Node next`, and the last node's `next` is `null`. Lecture 13 adds up such a list this way:

```java
static int sumNodes(Node node) {
    if (node == null) return 0;                    // base case: no node left
    return node.value + sumNodes(node.next);       // this value + the sum of the rest
}
```

*From Lecture 13, slide 21. The slide gives the base case and the step in words; the code is written out here.* The recursive call gets the list one node shorter, just as `substring(1)` gets a string one character shorter.

```code
title: Count a letter
hint: The base case is the empty string: it has no copies of any letter, so return `0`.
hint: Look at `s.charAt(0)`. If it equals `c`, this character counts as 1, otherwise 0.
hint: Return that 0 or 1 plus `countChar(s.substring(1), c)`.
Write `static int countChar(String s, char c)` that returns how many times `c` appears in `s`.

For example, `countChar("banana", 'a')` is `3`.

~~~starter
static int countChar(String s, char c) {
    return 0;
}
~~~
~~~check
Check.check("countChar(\"\", 'a')", 0, () -> countChar("", 'a'));
Check.check("countChar(\"banana\", 'a')", 3, () -> countChar("banana", 'a'));
Check.check("countChar(\"banana\", 'n')", 2, () -> countChar("banana", 'n'));
Check.check("countChar(\"banana\", 'z')", 0, () -> countChar("banana", 'z'));
~~~
~~~solution
static int countChar(String s, char c) {
    if (s.isEmpty()) return 0;
    int first = 0;
    if (s.charAt(0) == c) first = 1;
    return first + countChar(s.substring(1), c);
}
~~~
```

```code
title: Double each letter
hint: The base case is the empty string. Its answer is the empty string.
hint: Take the first character, write it twice, then add the doubled rest of the string.
hint: `String first = s.substring(0, 1);` then `return first + first + doubleEach(s.substring(1));`
Write `static String doubleEach(String s)` that writes every character twice.

For example, `doubleEach("abc")` is `"aabbcc"`.

~~~starter
static String doubleEach(String s) {
    return s;
}
~~~
~~~check
Check.check("doubleEach(\"\")", "", () -> doubleEach(""));
Check.check("doubleEach(\"a\")", "aa", () -> doubleEach("a"));
Check.check("doubleEach(\"abc\")", "aabbcc", () -> doubleEach("abc"));
~~~
~~~solution
static String doubleEach(String s) {
    if (s.isEmpty()) return "";
    String first = s.substring(0, 1);
    return first + first + doubleEach(s.substring(1));
}
~~~
```

## Step 4: Work before the call, or after it

A recursive method can do work in two places: **before** the recursive call (on the way down) or **after** it (on the way up). The order of the lines decides the order of the results.

```java
static void show(int n) {
    if (n == 0) return;
    System.out.print(n);     // before the call: runs on the way down
    show(n - 1);
}
```

`show(3)` prints `321`: the frame for `3` prints before it calls `show(2)`. Move the print below the call, and the frame for `3` prints only after `show(2)` has finished, so `show(3)` prints `123`.

```quiz
What does `show(3)` print?

~~~java
static void show(int n) {
    if (n == 0) return;
    System.out.print(n);
    show(n - 1);
    System.out.print(n);
}
~~~

= 321123
hint: The first print runs on the way down, so it prints `3`, `2`, `1` in that order.
hint: The second print runs on the way back up, after the deeper calls have finished, so the deepest frame prints first.

> `show(3)` prints `3`, then calls `show(2)`, which prints `2`, then calls `show(1)`, which prints `1` and calls `show(0)`. That call returns at once. Now each frame finishes, deepest first, and prints its `n` again: `1`, then `2`, then `3`. Together: `321` going down and `123` coming back up.
```

```code
title: Build a string on the way up
hint: The base case is `n == 0`, which gives the empty string `""`.
hint: To get `"1234"` for `n = 4`, take the answer for `n - 1`, which is `"123"`, and put `4` at the end.
hint: `return countUp(n - 1) + n;`
Write `static String countUp(int n)` that returns the numbers `1` to `n` joined together, with no spaces. Use recursion.

For example, `countUp(4)` is `"1234"`, and `countUp(0)` is `""`.

~~~starter
static String countUp(int n) {
    return "";
}
~~~
~~~check
Check.check("countUp(0)", "", () -> countUp(0));
Check.check("countUp(1)", "1", () -> countUp(1));
Check.check("countUp(4)", "1234", () -> countUp(4));
Check.check("countUp(9)", "123456789", () -> countUp(9));
~~~
~~~solution
static String countUp(int n) {
    if (n == 0) return "";
    return countUp(n - 1) + n;
}
~~~
```

## Step 5: Put it together

Now write a whole recursive method yourself, from the base case up. Remember: pick the smallest inputs and answer them directly, then for a bigger input shrink the string by one character, trust the recursive call, and build your answer from it. Here the smallest inputs need some thought: a one-letter string has nothing to put a star between.

```code
title: Stars between the letters
hint: What is the answer for `""`, and for a one-letter string such as `"a"`? Neither needs a star, so both come back unchanged.
hint: `stars("abc")` is `"a"`, then `"*"`, then `stars("bc")`. Make the base case `s.length() <= 1`.
hint: `if (s.length() <= 1) return s;` then `return s.charAt(0) + "*" + stars(s.substring(1));`
Write `static String stars(String s)` that puts a `*` between every two letters of `s`. Use recursion, not a loop.

For example, `stars("abc")` is `"a*b*c"`, `stars("a")` is `"a"`, and `stars("")` is `""`.

~~~starter
static String stars(String s) {
    return s;
}
~~~
~~~check
Check.check("stars(\"\")", "", () -> stars(""));
Check.check("stars(\"a\")", "a", () -> stars("a"));
Check.check("stars(\"ab\")", "a*b", () -> stars("ab"));
Check.check("stars(\"abc\")", "a*b*c", () -> stars("abc"));
Check.check("stars(\"recursion\")", "r*e*c*u*r*s*i*o*n", () -> stars("recursion"));
~~~
~~~solution
static String stars(String s) {
    if (s.length() <= 1) return s;
    return s.charAt(0) + "*" + stars(s.substring(1));
}
~~~
```

```quiz
Use the solution above, with base case `s.length() <= 1`. What does the stack look like at the deepest point of `stars("abc")`?

- [ ] One frame, with `s = "abc"`. :: Each recursive call gets a new frame; the first frame stays on the stack, waiting.
- [x] Three frames, with `s` equal to `"abc"`, `"bc"` and `"c"`.
- [ ] Four frames, with `s` equal to `"abc"`, `"bc"`, `"c"` and `""`. :: Look at the base case. `"c"` has length 1, so `stars("c")` returns `"c"` straight away and never calls `stars("")`.
- [ ] Three frames, all with `s = "abc"`. :: Each frame has its own copy of the parameter, and each call passes a shorter string.

> The calls are `stars("abc")`, `stars("bc")` and `stars("c")`. The last one is a base case and returns `"c"` straight away. Then the frames finish on the way up: `"b" + "*" + "c"`, then `"a" + "*" + "b*c"`. Where the base case is decides how deep the stack goes.
```

## Recap

- A recursive method has a **base case** (answer directly) and a **recursive step** (shrink the problem, call yourself, combine).
- Trust the recursive call to work on the smaller input, then check only your one step.
- Every call has its own **frame** on the call stack, with its own copy of the parameters. Frames pile up on the way down and finish on the way up.
- For strings, `substring(1)` makes the problem one character smaller, and the empty string is the usual base case.
- Work placed before the recursive call happens on the way down, and work placed after it happens on the way up.
