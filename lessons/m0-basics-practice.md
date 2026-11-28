# Course practice: Java basics

Practice for the Java basics unit: two problems from Lab 1 and a few new questions. They use the whole unit: int arithmetic, methods, loops, arrays and strings. The Lab 1 problems are quoted in the lab's own words, with notes in plain English. The reference solutions behind the checks are new.

## From Lab 1 (LB1.1): Wireless signal strength

Tutorial 1 solves this problem in four steps. Use the same four for any problem:

1. **Modelling:** decide how to store the real-world quantities. Which types? Which arrays?
2. **Algorithm design:** work out the steps in plain words, with no Java yet.
3. **Programming:** write the steps in Java.
4. **Testing:** run the examples and check that the answers are right. (Tutorial 1 calls this step "Testing & Verification".)

```quiz
You turn the three examples in a problem statement into checks and run them against your method. Which of the four steps is this?

- [ ] Modelling :: Modelling is choosing how to store the data, before anything is written.
- [ ] Algorithm design :: Algorithm design is working out the steps. No code exists yet at that point.
- [ ] Programming :: Programming is writing the code. Here the code is already written.
- [x] Testing

> Testing means running the code on examples with known answers. If an example fails, you go back to find out which of the earlier three steps had the mistake.
```

Here is the problem in the lab's own words. The page cannot show maths symbols, so the lab's formula (a sum written with the Σ sign) is written out term by term.

> **Wireless Signal Strength**
>
> The strength of a wireless channel is measured in decibels, and the strength changes as the distance between the transmitter and the receiver increases. There are several different models for the signal strength of a channel but we will use one of the simplest models. If the initial signal strength is s decibels and the distance between the transmitter is d metres then the received signal strength is:
>
> `r = s * (a1 * d^x1 + a2 * d^x2 + ... + an * d^xn)`
>
> One can represent the model using an array coefficients (coefficients of the polynomial in the model) and an array exponents (exponents of the polynomial). The lengths of coefficients and exponents will be the same. Given s, coefficients, exponents and d, implement a method that computes r. For this exercise, you may assume that all inputs used for testing will be valid (e.g., no null inputs will be used).
>
> Examples
>
> - s = 10, a = {5, 4}, x = {-1, 0}, d = 10: r = 45.
> - s = 100, a = {100}, x = {-2}, d = 13: r = 59.1715976331361.
> - s = 5, a = {-1, 20}, x = {1, 0}, d = 25: r = -25.0 (some models are not realistic!).

In plain words: `d^x` means `d` to the power `x`, which is `Math.pow(d, x)` from lesson 2. The `a` numbers are the **coefficients** and the `x` numbers are the **exponents**. They come in pairs: `coefficients[i]` goes with `exponents[i]`. So the two arrays are **parallel arrays**, like `prices` and `counts` in lesson 4's Order total.

The first example by hand. A negative exponent means "one over": `10^-1` is `1 / 10`.

```text
term 0:  5 * 10^-1  =  5 * 0.1  =  0.5
term 1:  4 * 10^0   =  4 * 1    =  4
sum = 4.5, so r = 10 * 4.5 = 45
```

The four steps for this problem:

- **Modelling:** `s` and `d` are `double`s. The coefficients and exponents are two `double[]` arrays, kept index by index. Tutorial 1 calls both of these modelling choices.
- **Algorithm design:** start a sum at `0`. For each position `i`, add `coefficients[i]` times `d` to the power `exponents[i]`. At the end, multiply the sum by `s`.
- **Programming:** the same shape as Order total in lesson 4: one index loop over two parallel arrays, adding to a running total.
- **Testing:** the three examples are among the checks.

```code
title: Wireless signal strength
hint: Start with `double sum = 0;`. You need an index loop, because `coefficients[i]` and `exponents[i]` are used together.
hint: One term is `coefficients[i] * Math.pow(d, exponents[i])`. Add it to `sum` with `+=`.
hint: After the loop, `return s * sum;`. With empty arrays the loop never runs, so the answer is `0`.
From Lab 1 (LB1.1). Write `static double rss(double s, double[] coefficients, double[] exponents, double d)` that returns the received signal strength `r` from the problem above.

The checks run the three examples, an empty model, and one more. A `double` stores some decimals only roughly (lesson 1: `0.1 + 0.2` prints `0.30000000000000004`), so the checks round your answer to 6 decimal places before comparing.

~~~starter
static double rss(double s, double[] coefficients, double[] exponents, double d) {
    return 0;
}
~~~
~~~check
Check.check("rss(10, {5, 4}, {-1, 0}, 10), to 6 places", 45.0, () -> Math.round(rss(10, new double[]{5, 4}, new double[]{-1, 0}, 10) * 1e6) / 1e6);
Check.check("rss(100, {100}, {-2}, 13), to 6 places", 59.171598, () -> Math.round(rss(100, new double[]{100}, new double[]{-2}, 13) * 1e6) / 1e6);
Check.check("rss(5, {-1, 20}, {1, 0}, 25), to 6 places", -25.0, () -> Math.round(rss(5, new double[]{-1, 20}, new double[]{1, 0}, 25) * 1e6) / 1e6);
Check.check("rss(2, {}, {}, 7)", 0.0, () -> rss(2, new double[]{}, new double[]{}, 7));
Check.check("rss(3, {1, 1, 1}, {0, 1, 2}, 2), to 6 places", 21.0, () -> Math.round(rss(3, new double[]{1, 1, 1}, new double[]{0, 1, 2}, 2) * 1e6) / 1e6);
~~~
~~~solution
static double rss(double s, double[] coefficients, double[] exponents, double d) {
    double sum = 0;
    for (int i = 0; i < coefficients.length; i++) {
        sum += coefficients[i] * Math.pow(d, exponents[i]);
    }
    return s * sum;
}
~~~
```

## From Lab 1 (LB1.3): String chopping

Lab 1's String Chopping problem starts like this, in the lab's own words:

> For a String s, we can refer the first third of a s as its head, the last third of it as its tail and the remaining characters as its middle.
>
> If l is the length of a String, then let t = ceiling(l/3) represent the length of the head and tail. The ceiling of a non-integer value x is the smallest integer c such that c >= x. ceiling(4.3) is 5. ceiling(5) is 5.
>
> For the String "marathon", the head is "mar", the middle is "at", and the tail is "hon".
>
> One can chop a string by removing its head, middle or tail. Chopping off the head of "marathon" gives us the String "athon". Chopping off the tail of "marathon" gives us the String "marat", and chopping the middle gives us "marhon".
>
> We will use h or H to denote chopping off the head of a string, t or T for chopping off the tail, and m or M for chopping off the middle.
>
> We can dice "marathon" to the single character t using the chop sequence "THHH", which represents the following sequence of chops: "marathon" -> "marat" -> "rat" -> "at" -> 't'.

In plain words: the **ceiling** of a number is that number rounded up to a whole number, the job `Math.ceil` does (lesson 2). `t` is the length of the head and also of the tail. For `"marathon"`, `l` is 8. In ordinary maths 8 / 3 is about 2.67, and rounded up that is 3, so `t` is 3. A **chop sequence** is a string of chop letters, done one after another from left to right.

The lab's end goal is to find, for each letter of the alphabet, a chop sequence that turns a string into just that letter. That needs a search, so it comes back in Module 3, Recursion and streams. Here you write the three building blocks: the head length, one chop, and a whole chop sequence.

First, the head length. In Java, `8 / 3` is int division, which drops the fraction and gives `2`, not `3`. Lesson 2's `ceilDiv` showed the fix: divide by a `double` so the fraction stays, round up with `Math.ceil`, then cast back to `int`.

```java
(int) Math.ceil(7 / 2.0)    // 4: 7 / 2.0 is 3.5, ceil makes it 4.0, the cast makes it 4
```

```code
title: Head length
hint: `s.length() / 3` is int division, so it drops the fraction. For `"marathon"` it is `8 / 3`, which is `2`. You want `3`.
hint: Divide by `3.0` instead, so the fraction stays. Then round up with `Math.ceil`, as in the example above.
hint: `Math.ceil` gives back a `double`, so cast it to `int`: `return (int) Math.ceil(s.length() / 3.0);`
From Lab 1 (LB1.3). Write `static int headLength(String s)` that returns `t`: the length of `s` divided by 3, rounded up.

For example, `headLength("marathon")` is `3`, `headLength("abc")` is `1` and `headLength("abcd")` is `2`.

~~~starter
static int headLength(String s) {
    return s.length() / 3;
}
~~~
~~~check
Check.check("headLength(\"marathon\")", 3, () -> headLength("marathon"));
Check.check("headLength(\"abc\")", 1, () -> headLength("abc"));
Check.check("headLength(\"abcd\")", 2, () -> headLength("abcd"));
Check.check("headLength(\"x\")", 1, () -> headLength("x"));
Check.check("headLength(\"\")", 0, () -> headLength(""));
Check.check("headLength(\"abcdefghi\")", 3, () -> headLength("abcdefghi"));
~~~
~~~solution
static int headLength(String s) {
    return (int) Math.ceil(s.length() / 3.0);
}
~~~
```

Now one chop. Chopping one part keeps the other two, and `substring` (lesson 5) cuts out each part. For `"marathon"`, `l` is 8 and `t` is 3, so the tail starts at index `l - t`, which is 5:

```java
String s = "marathon";
s.substring(0, 3)    // "mar"     the head: the first t characters
s.substring(3, 5)    // "at"      the middle: from index t up to index l - t
s.substring(5)       // "hon"     the tail: from index l - t to the end
s.substring(3)       // "athon"   middle and tail: what is left after chopping the head
```

`op` is a `char`, so compare it with `==`, as in `op == 'h'`. That is right for a `char`, because a `char` is a primitive (a small number). The "use `.equals`" rule from lesson 5 is only for strings.

`chop` needs `t`, so it calls `headLength`. The editor starts with a **stub** for `headLength`: a placeholder that only returns `0`. Paste your own `headLength` from the last problem over it.

```code
title: Chop once
hint: Paste your `headLength` over the stub first. With the stub, `t` is always `0`, so nothing gets chopped. Then start `chop` with `int t = headLength(s);` and `int l = s.length();`.
hint: Chopping the head leaves `s.substring(t)`. Chopping the tail leaves `s.substring(0, l - t)`.
hint: Chopping the middle joins the head and the tail: `s.substring(0, t) + s.substring(l - t)`. Choose with `if (op == 'h' || op == 'H')`, then `else if` for the tail, then `else` for the middle.
From Lab 1 (LB1.3). Write `static String chop(String s, char op)` that returns `s` with one part removed: `op` is `'h'` or `'H'` to remove the head, `'t'` or `'T'` for the tail, and `'m'` or `'M'` for the middle. Assume `s` has at least 2 characters (so the head and the tail never overlap) and `op` is one of those six letters.

For example, `chop("marathon", 'h')` is `"athon"`, `chop("marathon", 't')` is `"marat"` and `chop("marathon", 'm')` is `"marhon"`.

~~~starter
static int headLength(String s) {
    return 0; // stub: paste your headLength from the last problem over this method
}

static String chop(String s, char op) {
    return s;
}
~~~
~~~check
Check.check("chop(\"marathon\", 'h')", "athon", () -> chop("marathon", 'h'));
Check.check("chop(\"marathon\", 't')", "marat", () -> chop("marathon", 't'));
Check.check("chop(\"marathon\", 'm')", "marhon", () -> chop("marathon", 'm'));
Check.check("chop(\"marathon\", 'H')", "athon", () -> chop("marathon", 'H'));
Check.check("chop(\"marathon\", 'T')", "marat", () -> chop("marathon", 'T'));
Check.check("chop(\"marathon\", 'M')", "marhon", () -> chop("marathon", 'M'));
Check.check("chop(\"ab\", 'h')", "b", () -> chop("ab", 'h'));
Check.check("chop(\"ab\", 'm')", "ab", () -> chop("ab", 'm'));
Check.check("chop(\"abcde\", 'm')", "abde", () -> chop("abcde", 'm'));
~~~
~~~solution
static int headLength(String s) {
    return (int) Math.ceil(s.length() / 3.0);
}

static String chop(String s, char op) {
    int t = headLength(s);
    int l = s.length();
    if (op == 'h' || op == 'H') {
        return s.substring(t);
    } else if (op == 't' || op == 'T') {
        return s.substring(0, l - t);
    } else {
        return s.substring(0, t) + s.substring(l - t);
    }
}
~~~
```

Last, a whole chop sequence. Take the letters of the sequence one at a time, left to right, and chop with each. Here is `"THHH"` on `"marathon"`:

```text
"marathon" -T-> "marat" -H-> "rat" -H-> "at" -H-> "t"
```

This is the running-total pattern from lesson 3, with a `String` instead of a number. Keep a variable that starts as `s`. On each pass, replace it with the chopped version, the way `total += x` replaces the total.

```code
title: Apply a chop sequence
hint: Paste your `headLength` and `chop` over the stubs first. With the stubs, nothing gets chopped. Then make a `String current` that starts as `s`.
hint: Loop `i` over the positions of `sequence`. On each pass: `current = chop(current, sequence.charAt(i));`.
hint: Return `current` after the loop. For an empty sequence the loop never runs, so you get `s` back.
From Lab 1 (LB1.3). Write `static String applyChops(String s, String sequence)` that applies each chop in `sequence` to `s`, from left to right, and returns the result. Assume no chop is ever applied to a string shorter than 2 characters. Paste your own `headLength` and `chop` over the two stubs first.

For example, `applyChops("marathon", "THHH")` is `"t"`, and `applyChops("marathon", "")` is `"marathon"`.

~~~starter
static int headLength(String s) {
    return 0; // stub: paste your headLength over this method
}

static String chop(String s, char op) {
    return s; // stub: paste your chop over this method
}

static String applyChops(String s, String sequence) {
    return "";
}
~~~
~~~check
Check.check("applyChops(\"marathon\", \"THHH\")", "t", () -> applyChops("marathon", "THHH"));
Check.check("applyChops(\"marathon\", \"\")", "marathon", () -> applyChops("marathon", ""));
Check.check("applyChops(\"marathon\", \"m\")", "marhon", () -> applyChops("marathon", "m"));
Check.check("applyChops(\"marathon\", \"MT\")", "marh", () -> applyChops("marathon", "MT"));
Check.check("applyChops(\"abcdefghi\", \"HM\")", "dehi", () -> applyChops("abcdefghi", "HM"));
Check.check("applyChops(\"ab\", \"h\")", "b", () -> applyChops("ab", "h"));
~~~
~~~solution
static int headLength(String s) {
    return (int) Math.ceil(s.length() / 3.0);
}

static String chop(String s, char op) {
    int t = headLength(s);
    int l = s.length();
    if (op == 'h' || op == 'H') {
        return s.substring(t);
    } else if (op == 't' || op == 'T') {
        return s.substring(0, l - t);
    } else {
        return s.substring(0, t) + s.substring(l - t);
    }
}

static String applyChops(String s, String sequence) {
    String current = s;
    for (int i = 0; i < sequence.length(); i++) {
        current = chop(current, sequence.charAt(i));
    }
    return current;
}
~~~
```

## New practice

```quiz
What does this print?

~~~java
int a = 17, b = 5;
System.out.println(a / b * b + a % b);
~~~

= 17
hint: Work from left to right. `a / b` is int division, so it is `3`. Then `* b`, then add `a % b`.

> `17 / 5` is `3`, times `5` is `15`, and `17 % 5` is `2`, so the total is `17`. This is no accident: for whole numbers, `a / b * b + a % b` is always `a`. The quotient and the remainder together give back the number you started from.
```

```quiz
What does `System.out.println(-7 / 2 + " " + -7 % 2);` print?

- [ ] `-3.5 -1` :: Both numbers are ints, so `/` is int division and the answer has no fraction.
- [ ] `-4 1` :: Int division drops the fraction: `-3.5` becomes `-3`, not `-4`. For a negative number, dropping the fraction moves it up, toward zero. Also, `%` gives its answer the sign of the left number, so it is negative here.
- [x] `-3 -1`
- [ ] `-3 1` :: `%` gives its answer the sign of the left number (lesson 2). `7 % 2` is `1`, and the left number is negative, so `-7 % 2` is `-1`.

> In ordinary maths `-7 / 2` is `-3.5`. Int division drops the `.5`, which leaves `-3` (lesson 1). For a negative number, dropping the fraction moves toward zero, so the answer is not `-4`. For `%`, work out `7 % 2`, which is `1`, then give it the sign of the left number: `-1`. The two fit together: `-3 * 2 + (-1)` is `-7`.
```

```quiz
A clock has 12 positions, numbered 0 to 11. `pos` is the current position and `steps` is how many places to move; it may be negative, which moves backward. Which expression always gives a valid position from 0 to 11?

- [ ] `(pos + steps) % 12` :: With `pos = 2` and `steps = -5` this is `-3 % 12`, which is `-3`. That is not a position on the clock.
- [x] `Math.floorMod(pos + steps, 12)`
- [ ] `Math.abs(pos + steps) % 12` :: This makes backward moves go forward. Moving from 2 back 5 places should land on 9, but this gives `3`.
- [ ] `(pos + steps) / 12` :: `/` counts whole trips round the clock, not where you land. With `pos = 2` and `steps = 3` it gives `0`, but the hand is on `5`.

> `%` can return a negative number when the left side is negative. `Math.floorMod` with a positive second number always returns from `0` to one less than that number, so it wraps around correctly in both directions: `Math.floorMod(2 - 5, 12)` is `9`.
```

```quiz
What does `"marathon".substring(2, 5)` return?

= rat
hint: Index 0 is `m`. The end index, 5, is not included.

> The letters are `m`(0) `a`(1) `r`(2) `a`(3) `t`(4) `h`(5). Indexes 2, 3 and 4 are `r`, `a` and `t`, and index 5 is left out.
```

```code
title: Acronym
hint: Build the result in a `StringBuilder`. You need one letter from each word.
hint: Loop over the words with for-each. The first letter of `w` is `w.substring(0, 1)`, and `toUpperCase()` makes it a capital.
hint: Inside the loop: `sb.append(w.substring(0, 1).toUpperCase());`. After the loop: `return sb.toString();`.
Write `static String acronym(String[] words)` that returns the first letter of each word, in upper case, joined into one string. Assume no word is empty.

For example, `acronym(new String[]{"portable", "network", "graphics"})` is `"PNG"`.

~~~starter
static String acronym(String[] words) {
    return "";
}
~~~
~~~check
Check.check("acronym({portable, network, graphics})", "PNG", () -> acronym(new String[]{"portable", "network", "graphics"}));
Check.check("acronym({java})", "J", () -> acronym(new String[]{"java"}));
Check.check("acronym({})", "", () -> acronym(new String[]{}));
Check.check("acronym({Ada, lovelace})", "AL", () -> acronym(new String[]{"Ada", "lovelace"}));
~~~
~~~solution
static String acronym(String[] words) {
    StringBuilder sb = new StringBuilder();
    for (String w : words) {
        sb.append(w.substring(0, 1).toUpperCase());
    }
    return sb.toString();
}
~~~
```
