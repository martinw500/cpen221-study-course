# Decisions and loops

```video
Q_ll-EKocuI | Java if statements · Bro Code · 13 min
vOmZ4JFhRds | Java for loops · Bro Code · 10 min
```

By the end of this lesson you can make a program choose between paths with `if` and `switch`, repeat work with `while` and `for`, and write the loop patterns used everywhere: count, add up, keep the best so far, and stop at the first match.

## Step 1: if, else if, else

An `if` runs a block of code only when a **condition** is true. A condition is anything that works out to a `boolean`: `true` or `false`. You usually make one by comparing two values:

| Operator | Meaning |
| --- | --- |
| `==` | equal to |
| `!=` | not equal to |
| `<`, `<=` | less than, less than or equal to |
| `>`, `>=` | greater than, greater than or equal to |

Careful: one `=` stores a value, and two `==` compare. `==` works on numbers, on `char`s (such as `grade == 'A'`) and on `boolean`s. Text (`String`) is compared another way, taught in lesson 5, Strings and characters.

Chain choices with `else if`. Java checks the conditions from the top and runs only the **first** block whose condition is true. `else` catches everything left.

```java
static String sign(int n) {
    if (n > 0) {
        return "positive";
    } else if (n < 0) {
        return "negative";
    } else {
        return "zero";
    }
}
```

A condition is a value, so you can also store it in a `boolean` variable, or `return` it from a method:

```java
boolean big = n > 100;       // true when n is more than 100

static boolean isEven(int n) {
    return n % 2 == 0;       // true when n is even
}
```

Arithmetic happens before comparing, so `n % 2 == 0` means `(n % 2) == 0`.

```code
title: Grade a score
hint: Check the highest cut-off first. If `score >= 80` is false, you know the score is below 80 and can test the next cut-off.
hint: Use `if (score >= 80)`, then `else if (score >= 50)`, then `else`.
hint: Return `"A"`, `"P"` or `"F"` inside each block.
Write `static String grade(int score)`. It returns `"A"` for 80 or more, `"P"` for 50 to 79, and `"F"` for anything below 50.

For example, `grade(85)` is `"A"` and `grade(50)` is `"P"`.

~~~starter
static String grade(int score) {
    return "";
}
~~~
~~~check
Check.check("grade(85)", "A", () -> grade(85));
Check.check("grade(80)", "A", () -> grade(80));
Check.check("grade(79)", "P", () -> grade(79));
Check.check("grade(50)", "P", () -> grade(50));
Check.check("grade(49)", "F", () -> grade(49));
Check.check("grade(0)", "F", () -> grade(0));
~~~
~~~solution
static String grade(int score) {
    if (score >= 80) {
        return "A";
    } else if (score >= 50) {
        return "P";
    } else {
        return "F";
    }
}
~~~
```

Combine conditions with `&&` (and: both must be true), `||` (or: at least one is true) and `!` (not: turns true into false and false into true). For example, `!(n > 5)` is true when `n` is not more than 5. Comparisons happen before `&&` and `||`, so `x > 0 && x < 10` means `(x > 0) && (x < 10)`.

```code
title: Is it in range?
hint: A number is in the range when it is at least `lo` AND at most `hi`.
hint: A comparison already gives a `boolean`, so you can return it directly, like `isEven` does. Join the two comparisons with `&&`.
hint: `return x >= lo && x <= hi;`
Write `static boolean inRange(int x, int lo, int hi)` that returns `true` when `x` is between `lo` and `hi`, including both ends.

For example, `inRange(5, 1, 10)` is `true` and `inRange(10, 1, 10)` is `true`, but `inRange(11, 1, 10)` is `false`.

~~~starter
static boolean inRange(int x, int lo, int hi) {
    return false;
}
~~~
~~~check
Check.check("inRange(5, 1, 10)", true, () -> inRange(5, 1, 10));
Check.check("inRange(1, 1, 10)", true, () -> inRange(1, 1, 10));
Check.check("inRange(10, 1, 10)", true, () -> inRange(10, 1, 10));
Check.check("inRange(0, 1, 10)", false, () -> inRange(0, 1, 10));
Check.check("inRange(11, 1, 10)", false, () -> inRange(11, 1, 10));
~~~
~~~solution
static boolean inRange(int x, int lo, int hi) {
    return x >= lo && x <= hi;
}
~~~
```

`&&` and `||` are **short-circuit**: they stop as soon as the answer is known. In `a && b`, if `a` is false then `b` is never looked at. That lets you guard a risky test:

```java
b != 0 && a / b > 1     // if b is 0, the first part is false, so a / b never runs
```

```quiz
`a` is 6 and `b` is 0. Which line crashes with a divide-by-zero error?

- [ ] `if (b != 0 && a / b > 1)` :: The `b != 0` test is false, so `&&` stops. `a / b` is never run.
- [x] `if (a / b > 1 && b != 0)`
- [ ] `if (b == 0 || a / b > 1)` :: `b == 0` is true, so `||` stops. `a / b` is never run.

> Java reads left to right and stops as soon as the answer is known. In `a / b > 1 && b != 0` the division comes first, so it divides by zero before the safety test is ever reached. Put the guard first.
```

## Step 2: A neater choice: switch

When you choose by matching one value against a list of options, a **switch expression** is shorter than a long `else if` chain:

```java
static String dayType(int day) {
    return switch (day) {
        case 6, 7 -> "weekend";
        case 1, 2, 3, 4, 5 -> "weekday";
        default -> "not a day";
    };
}
```

How to read it:

- `switch (day)` names the value to match.
- Each line is `case value -> result`. Several values can share a line, separated by commas.
- `default` covers every value that no `case` lists.

Only the matching line runs. The whole `switch` works out to one value, so you can `return` it or store it in a variable. That is why there is a `;` after the closing brace: `return switch (day) { ... };` is one statement, just like `return 5;`.

Java insists that every possible value gets an answer. Without `default`, `dayType(9)` would have none, so the code would not compile. (Older code writes `case 6:` with a colon. This course uses the arrow form.)

```quiz
What does `kind(2)` return?

~~~java
static String kind(int n) {
    return switch (n) {
        case 1, 2 -> "low";
        case 3 -> "mid";
        default -> "high";
    };
}
~~~

- [x] `"low"`
- [ ] `"high"` :: `default` only runs when no other `case` matches. Here `2` is listed on the first line.
- [ ] `"low"` and then `"mid"` :: Only the one matching line runs. Java does not carry on to the next `case`.

> `2` appears in `case 1, 2`, so that line runs and gives `"low"`. With `->` only the matching line runs, and `default` is used only when nothing matches.
```

```code
title: Which season?
hint: Months 12, 1 and 2 are winter, so they can share one `case` line.
hint: Write `case 12, 1, 2 -> "winter";`, then similar lines for the other three seasons.
hint: Finish with `default -> "invalid";` for numbers that are not months, and put `;` after the closing brace.
Write `static String season(int month)` using a `switch`. Months 12, 1, 2 are `"winter"`; 3, 4, 5 are `"spring"`; 6, 7, 8 are `"summer"`; 9, 10, 11 are `"fall"`. Anything else is `"invalid"`.

~~~starter
static String season(int month) {
    return "";
}
~~~
~~~check
Check.check("season(1)", "winter", () -> season(1));
Check.check("season(12)", "winter", () -> season(12));
Check.check("season(4)", "spring", () -> season(4));
Check.check("season(8)", "summer", () -> season(8));
Check.check("season(10)", "fall", () -> season(10));
Check.check("season(13)", "invalid", () -> season(13));
Check.check("season(0)", "invalid", () -> season(0));
~~~
~~~solution
static String season(int month) {
    return switch (month) {
        case 12, 1, 2 -> "winter";
        case 3, 4, 5 -> "spring";
        case 6, 7, 8 -> "summer";
        case 9, 10, 11 -> "fall";
        default -> "invalid";
    };
}
~~~
```

## Step 3: while and for loops

A **loop** repeats a block of code. A `while` loop checks its condition, runs the block if the condition is true, then checks again:

```java
int n = 3;
while (n > 0) {
    System.out.println(n);
    n--;                  // n = n - 1
}
```

`n--` means `n = n - 1`. It is the opposite of `n++` from lesson 1. The loop prints `3`, `2`, `1`. When `n` reaches `0` the condition is false and the loop ends. If nothing in the block ever makes the condition false, the loop never ends.

A `for` loop packs the three parts of a counting loop into one line: where to start, when to keep going, and how to step.

```java
for (int i = 0; i < 3; i++) {
    System.out.println(i);        // 0, 1, 2
}
```

Read it as: start with `i = 0`; while `i < 3`, run the block; after each pass do `i++`. To understand any loop, **trace** it: write down the loop variable on each pass. Here `i` is 0, 1, 2, and then 3, which stops the loop.

Most beginner bugs here are **off by one**: using `<` where you meant `<=`, or the other way round. `i < 3` starting from 0 runs 3 times. `i <= 3` would run 4 times (0, 1, 2, 3).

```quiz
How many times does the block run in `for (int i = 1; i <= 5; i++)`?

- [ ] 4 :: That would be `i < 5`. With `<=`, the loop also runs when `i` is 5.
- [x] 5
- [ ] 6 :: `i` goes 1, 2, 3, 4, 5. When it becomes 6 the condition `i <= 5` is false, so the block does not run for 6.

> `i` takes the values 1, 2, 3, 4, 5, which is five passes. At 6 the condition is false. A quick rule for `<=`: the count is the end value minus the start value, plus 1 (here 5 - 1 + 1 = 5).
```

```quiz
What is the last number printed?

~~~java
int n = 20;
while (n > 3) {
    n = n - 6;
    System.out.println(n);
}
~~~

= 2
hint: Trace it: write down `n` after each pass, starting from 20. Before each pass, check whether `n > 3` is still true.
hint: The subtraction comes before the print, so the first number printed is 14, not 20.

> `n` goes 20 to 14, 8, then 2, printing each. After 2 the condition `2 > 3` is false, so the loop stops. The block ran three times and printed 14, 8, 2.
```

A loop often builds up an answer as it goes. Make a variable **before** the loop, then change it on each pass. This adds up 1 + 2 + 3:

```java
int total = 0;
for (int i = 1; i <= 3; i++) {
    total += i;
}
// trace:  i = 1, total = 1    i = 2, total = 3    i = 3, total = 6
```

This is the **sum** pattern. `total` must be made before the loop. A variable made inside the loop's braces is made fresh on every pass, so it would start again at 0 each time, and it cannot be used after the loop.

```code
title: Sum from 1 to n
hint: Make a variable `total` that starts at 0, before the loop.
hint: A `for` loop with `i` from 1 up to and including `n` visits every number you need.
hint: Inside the loop do `total += i;`. After the loop, `return total;`.
Write `static int sumTo(int n)` that returns `1 + 2 + ... + n`. For `n` of 0 it returns `0`.

For example, `sumTo(4)` is `10`.

~~~starter
static int sumTo(int n) {
    return 0;
}
~~~
~~~check
Check.check("sumTo(4)", 10, () -> sumTo(4));
Check.check("sumTo(1)", 1, () -> sumTo(1));
Check.check("sumTo(100)", 5050, () -> sumTo(100));
Check.check("sumTo(0)", 0, () -> sumTo(0));
~~~
~~~solution
static int sumTo(int n) {
    int total = 0;
    for (int i = 1; i <= n; i++) {
        total += i;
    }
    return total;
}
~~~
```

## Step 4: Counting

**Counting** works like the running total from Step 3. Start a counter at `0` before the loop, and add 1 to it each time the thing you are counting happens:

```java
int count = 0;
for (int i = 1; i <= 10; i++) {
    if (i % 3 == 0) {
        count++;          // counts 3, 6 and 9
    }
}
// count is 3
```

You can also count the passes of a `while` loop. This one counts the digits of `n`. Each pass drops the last digit with `n / 10` (from lesson 1), so the loop runs once per digit:

```java
int digits = 0;
while (n > 0) {
    n = n / 10;           // drop the last digit
    digits++;             // one more digit counted
}
```

For `n = 345`, `n` goes 34, then 3, then 0, so `digits` ends at 3.

```code
title: How many halvings?
hint: This is the digit-counting loop, but each pass halves `n` instead of dividing it by 10.
hint: Make `int count = 0;` before a `while (n > 0)` loop, and `return count;` after it.
hint: Inside the loop: `n = n / 2;` then `count++;`.
Write `static int halvings(int n)` that counts how many times you can halve `n` before it reaches `0`. Halve with int division, which drops the fraction. Assume `n` is 0 or more.

For example, `halvings(8)` is `4`, because 8 goes to 4, 2, 1, 0. `halvings(10)` is also `4`: 10 goes to 5, then 2 (the .5 is dropped), then 1, then 0. And `halvings(0)` is `0`.

~~~starter
static int halvings(int n) {
    return 0;
}
~~~
~~~check
Check.check("halvings(8)", 4, () -> halvings(8));
Check.check("halvings(1)", 1, () -> halvings(1));
Check.check("halvings(10)", 4, () -> halvings(10));
Check.check("halvings(0)", 0, () -> halvings(0));
~~~
~~~solution
static int halvings(int n) {
    int count = 0;
    while (n > 0) {
        n = n / 2;
        count++;
    }
    return count;
}
~~~
```

```code
title: Add up the digits
hint: Start from the digit-counting loop. Instead of adding 1 each pass, add the last digit, which is `n % 10`.
hint: Keep a `sum` that starts at 0, and use a `while (n > 0)` loop. Add the last digit before you drop it.
hint: In the loop: `sum += n % 10;` then `n = n / 10;`. Return `sum` after the loop.
Write `static int digitSum(int n)` that adds up the digits of `n`. Assume `n` is 0 or more.

For example, `digitSum(1234)` is `10`, and `digitSum(0)` is `0`.

~~~starter
static int digitSum(int n) {
    return 0;
}
~~~
~~~check
Check.check("digitSum(1234)", 10, () -> digitSum(1234));
Check.check("digitSum(7)", 7, () -> digitSum(7));
Check.check("digitSum(1000)", 1, () -> digitSum(1000));
Check.check("digitSum(0)", 0, () -> digitSum(0));
Check.check("digitSum(999)", 27, () -> digitSum(999));
~~~
~~~solution
static int digitSum(int n) {
    int sum = 0;
    while (n > 0) {
        sum += n % 10;
        n = n / 10;
    }
    return sum;
}
~~~
```

## Step 5: Keep the best, stop at the first match

**Keep the best so far**: make a variable for the best answer seen so far, and replace it whenever something better comes along. This finds the largest digit of `n`. `best` starts at 0, because no digit is smaller than 0:

```java
int best = 0;
while (n > 0) {
    int digit = n % 10;       // the last digit
    if (digit > best) {
        best = digit;         // found a bigger one
    }
    n = n / 10;               // drop the last digit
}
```

`digit` is made inside the loop, so each pass gets a new one.

```quiz
This copy of the loop has one change, and now it returns 0 for every `n`. For example, `largestDigit(5)` is 0. What is wrong?

~~~java
static int largestDigit(int n) {
    int best = 0;
    while (n > 0) {
        int digit = n % 10;
        if (digit < best) {
            best = digit;
        }
        n = n / 10;
    }
    return best;
}
~~~

- [ ] `best` should start at `n` :: That changes the start, but the test `digit < best` would still replace `best` only with smaller digits. The bug is the comparison.
- [x] The comparison points the wrong way: it should be `digit > best`.
- [ ] The loop should be `n >= 0` :: With `n >= 0` the loop would never end, because `n / 10` stays at 0.

> "Keep the best" means replace `best` when you find something **better**. For the largest digit, better means bigger, so the test is `digit > best`. With `<`, a digit is never smaller than 0, so `best` stays 0 forever.
```

**Stop at the first match**: `return` ends the whole method at once, even in the middle of a loop. So when you find what you are looking for, return it straight away:

```java
static boolean hasEvenDigit(int n) {
    while (n > 0) {
        int digit = n % 10;
        if (digit % 2 == 0) {
            return true;      // found one: stop right here
        }
        n = n / 10;
    }
    return false;             // the loop checked every digit and found none
}
```

The `return false` after the loop is the answer for "none found". It must be there. If the loop ends without returning, the method still has to give back a value, and Java will not compile a method that can reach its end without a `return`.

```code
title: First divisor
hint: Try the candidates 2, 3, 4, ... in order, and stop at the first one that divides `n` evenly (`n % d == 0`).
hint: Use `for (int d = 2; d < n; d++)`, with `if (n % d == 0) { return d; }` inside.
hint: If the loop ends, nothing from 2 up to `n - 1` divided `n`, so `n` is prime. Put `return n;` after the loop.
Write `static int firstDivisor(int n)` that returns the smallest number greater than 1 that divides `n` evenly. Assume `n` is at least 2. A **prime** number has no divisor between 1 and itself, so for a prime the answer is the number itself.

For example, `firstDivisor(15)` is `3`, `firstDivisor(49)` is `7`, and `firstDivisor(13)` is `13`.

~~~starter
static int firstDivisor(int n) {
    return 0;
}
~~~
~~~check
Check.check("firstDivisor(15)", 3, () -> firstDivisor(15));
Check.check("firstDivisor(49)", 7, () -> firstDivisor(49));
Check.check("firstDivisor(13)", 13, () -> firstDivisor(13));
Check.check("firstDivisor(2)", 2, () -> firstDivisor(2));
Check.check("firstDivisor(8)", 2, () -> firstDivisor(8));
~~~
~~~solution
static int firstDivisor(int n) {
    for (int d = 2; d < n; d++) {
        if (n % d == 0) {
            return d;
        }
    }
    return n;
}
~~~
```

## Step 6: Put it together

Two tasks that combine conditions and loops. Remember the order of an `if`/`else if` chain: Java stops at the first true condition, so put the most specific test first.

```code
title: Fizz and Buzz
hint: A number divisible by both 3 and 5 is also divisible by 3, so test for both first.
hint: Order: first `n % 3 == 0 && n % 5 == 0`, then `n % 3 == 0`, then `n % 5 == 0`, then the plain number.
hint: For the plain number, `return "" + n;` joins it to an empty text, which turns it into a `String`.
Write `static String fizzLike(int n)`. It returns `"FizzBuzz"` if `n` is divisible by both 3 and 5, `"Fizz"` if divisible by 3 only, `"Buzz"` if divisible by 5 only, and otherwise the number as text.

For example, `fizzLike(9)` is `"Fizz"`, `fizzLike(10)` is `"Buzz"`, `fizzLike(15)` is `"FizzBuzz"` and `fizzLike(7)` is `"7"`.

~~~starter
static String fizzLike(int n) {
    return "";
}
~~~
~~~check
Check.check("fizzLike(15)", "FizzBuzz", () -> fizzLike(15));
Check.check("fizzLike(30)", "FizzBuzz", () -> fizzLike(30));
Check.check("fizzLike(9)", "Fizz", () -> fizzLike(9));
Check.check("fizzLike(10)", "Buzz", () -> fizzLike(10));
Check.check("fizzLike(7)", "7", () -> fizzLike(7));
Check.check("fizzLike(1)", "1", () -> fizzLike(1));
~~~
~~~solution
static String fizzLike(int n) {
    if (n % 3 == 0 && n % 5 == 0) {
        return "FizzBuzz";
    } else if (n % 3 == 0) {
        return "Fizz";
    } else if (n % 5 == 0) {
        return "Buzz";
    } else {
        return "" + n;
    }
}
~~~
```

A rule in words turns into a condition piece by piece: "and" is `&&`, "or" is `||`, and "not" is `!`. Brackets keep each piece together, as in maths. Say a number counts when it is even or bigger than 100, but not both:

```java
boolean even = n % 2 == 0;
boolean big = n > 100;
if ((even || big) && !(even && big)) {
    // (even or big) and not (even and big)
}
```

So 4 counts (even only), 101 counts (big only), but 102 does not (both).

```code
title: Count in a range
hint: Use the counting pattern: `int count = 0;` before a `for` loop that goes from `lo` up to and including `hi`. If `lo` is bigger than `hi`, the loop never runs, so you get 0 without any extra code.
hint: Inside the loop, store two conditions in `boolean` variables: `boolean by3 = n % 3 == 0;` and `boolean by7 = n % 7 == 0;`.
hint: Translate the rule like the even-or-big example: `if ((by3 || by7) && !(by3 && by7)) { count++; }`. Return `count` after the loop.
Write `static int countSpecial(int lo, int hi)`. Look at every whole number from `lo` to `hi`, including both ends. Count a number when it is divisible by 3 or by 7, but **not** by both. So 21 is not counted, because it is divisible by both.

If `lo` is bigger than `hi`, there are no numbers to look at, so the answer is `0`. `lo` and `hi` can be negative. `n % 3 == 0` still works for a negative `n`: by the sign rule from lesson 2, Static methods, a remainder of 0 is just 0.

For example, `countSpecial(1, 10)` is `4`: the numbers 3, 6, 9 (by 3) and 7 (by 7).

~~~starter
static int countSpecial(int lo, int hi) {
    return 0;
}
~~~
~~~check
Check.check("countSpecial(1, 10)", 4, () -> countSpecial(1, 10));
Check.check("countSpecial(1, 21)", 8, () -> countSpecial(1, 21));
Check.check("countSpecial(21, 21)", 0, () -> countSpecial(21, 21));
Check.check("countSpecial(3, 3)", 1, () -> countSpecial(3, 3));
Check.check("countSpecial(5, 4)", 0, () -> countSpecial(5, 4));
Check.check("countSpecial(-21, 0)", 8, () -> countSpecial(-21, 0));
~~~
~~~solution
static int countSpecial(int lo, int hi) {
    int count = 0;
    for (int n = lo; n <= hi; n++) {
        boolean by3 = n % 3 == 0;
        boolean by7 = n % 7 == 0;
        if ((by3 || by7) && !(by3 && by7)) {
            count++;
        }
    }
    return count;
}
~~~
```

## Recap

- `if`, `else if` and `else` run only the first block whose condition is true. A condition is a `boolean` value, so you can store it or return it.
- Combine conditions with `&&`, `||` and `!`. `&&` and `||` stop early, so put a guard test first.
- A `switch` expression with `case a, b -> result` and a `default` picks a value from a list of options. Only the matching line runs.
- `while` repeats while its condition is true. A `for` loop packs start, condition and step into one line. Trace the loop variable to see what a loop does, and watch for off-by-one with `<` and `<=`.
- Loop patterns: sum (`total += x`), count (`count++`), keep the best so far (replace when something is better), and stop at the first match (`return` inside the loop, then a `return` after it for "none found"). Set up the variable before the loop.
