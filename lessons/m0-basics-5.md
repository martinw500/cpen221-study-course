# Strings and characters

```video
Ntl3DxhyrQQ | Useful string methods in Java · Bro Code · 9 min
```

By the end of this lesson you can pull a `String` apart with its common methods, work with single `char` values, build new text with `StringBuilder`, compare strings correctly, and combine everything from this unit in one exercise.

## Step 1: Looking inside a String

You met `String` in lesson 1: text in double quotes, joined with `+`. Like an array, a string's characters have indexes starting at `0`. You call a method on a string with its name, a dot, and the method, as in `s.length()`. Here are the ones you will use all the time:

```java
String s = "Hello";
s.length()           // 5      (with brackets, unlike an array's .length)
s.charAt(1)          // 'e'    the character at index 1
s.substring(1, 3)    // "el"   from index 1 up to, but NOT including, index 3
s.substring(2)       // "llo"  from index 2 to the end
s.indexOf('l')       // 2      first position of that character, or -1 if none
s.indexOf("lo")      // 3      it also finds a piece of text
s.contains("ell")    // true
"a,b,c".split(",")   // an array of Strings: {"a", "b", "c"}
```

Here are the indexes of `"Hello"`:

```text
H e l l o
0 1 2 3 4
```

The one to remember: `substring(a, b)` starts at index `a` and stops just **before** index `b`. So `substring(1, 3)` takes indexes 1 and 2, which is `"el"`. The result always has `b - a` characters.

```code
title: Without the first and last letter
hint: `substring(a, b)` includes `a` and leaves out `b`.
hint: Start at index 1. The end index is the length minus 1, so the last letter is left out.
hint: `return s.substring(1, s.length() - 1);`
Write `static String trimEnds(String s)` that returns `s` without its first and last characters. Assume `s` has at least 2 characters.

For example, `trimEnds("(hello)")` is `"hello"` and `trimEnds("ab")` is `""`.

~~~starter
static String trimEnds(String s) {
    return s;
}
~~~
~~~check
Check.check("trimEnds(\"(hello)\")", "hello", () -> trimEnds("(hello)"));
Check.check("trimEnds(\"ab\")", "", () -> trimEnds("ab"));
Check.check("trimEnds(\"xyz\")", "y", () -> trimEnds("xyz"));
~~~
~~~solution
static String trimEnds(String s) {
    return s.substring(1, s.length() - 1);
}
~~~
```

```code
title: The part after the comma
hint: First find where the comma is. `indexOf` does that.
hint: The text you want starts one position after the comma.
hint: `return s.substring(s.indexOf(',') + 1);`
Write `static String afterComma(String s)` that returns everything after the first comma in `s`. Assume `s` contains at least one comma.

For example, `afterComma("Ada,Lovelace")` is `"Lovelace"`.

~~~starter
static String afterComma(String s) {
    return "";
}
~~~
~~~check
Check.check("afterComma(\"Ada,Lovelace\")", "Lovelace", () -> afterComma("Ada,Lovelace"));
Check.check("afterComma(\"a,b,c\")", "b,c", () -> afterComma("a,b,c"));
Check.check("afterComma(\"x,\")", "", () -> afterComma("x,"));
~~~
~~~solution
static String afterComma(String s) {
    return s.substring(s.indexOf(',') + 1);
}
~~~
```

```quiz
What does `"computer".substring(3, 6)` return?

= put
hint: Count from 0: c=0, o=1, m=2, p=3. The end index is not included.

> Index 3 is `p`, and the result stops before index 6, so it takes indexes 3, 4 and 5: `p`, `u`, `t`.
```

```quiz
What does `"banana".indexOf("x")` return?

- [ ] `0` :: `0` would mean the text was found at the very start.
- [ ] `false` :: That is what `contains("x")` gives. `indexOf` gives a position, which is an `int`.
- [x] `-1`
- [ ] An error :: It does not stop the program. A missing piece of text is reported with the number `-1`.

> `-1` can never be a real index, so `indexOf` uses it to mean "not found". Test for it before you use the result as a position.
```

## Step 2: Strings never change

A `String` is **immutable**: once made, its characters never change. Methods such as `toUpperCase()`, `toLowerCase()` and `trim()` (which removes spaces from both ends) do not change the string. They **return a new one**.

```java
String s = "  Hi ";
s.trim();                 // returns "Hi", but nothing uses it
System.out.println(s);    // still "  Hi "
s = s.trim();             // now s refers to the new string "Hi"
```

The common bug is calling such a method and forgetting to use the result. Java gives no warning. You can also chain calls, because each one returns a string you can call the next method on: `s.trim().toLowerCase()`.

```quiz
What does this print?

~~~java
String s = "cpen";
s.toUpperCase();
System.out.println(s);
~~~

- [ ] `CPEN` :: `toUpperCase()` returns a new string. Here the new string is thrown away, and `s` itself is untouched.
- [x] `cpen`
- [ ] Nothing, it does not compile :: It compiles. Java allows you to call a method and ignore the result, which is why this mistake is easy to make.

> Strings are immutable, so `s.toUpperCase()` cannot change `s`. It returns `"CPEN"`, and that result is lost because it is not stored. The fix is `s = s.toUpperCase();`.
```

```code
title: Fix the forgotten result
hint: Press Check. The result is wrong because the new strings are thrown away.
hint: Each method returns a new string. The method must `return` what they give back, not `s`.
hint: Use `return s.trim().toLowerCase();`.
This method should remove the spaces at both ends of `s` and make it lower case. It does neither, because it ignores what `trim` and `toLowerCase` return. Fix it.

For example, `cleaned("  Hello ")` is `"hello"`.

~~~starter
static String cleaned(String s) {
    s.trim();
    s.toLowerCase();
    return s;
}
~~~
~~~check
Check.check("cleaned(\"  Hello \")", "hello", () -> cleaned("  Hello "));
Check.check("cleaned(\"ABC\")", "abc", () -> cleaned("ABC"));
Check.check("cleaned(\"  \")", "", () -> cleaned("  "));
~~~
~~~solution
static String cleaned(String s) {
    return s.trim().toLowerCase();
}
~~~
```

## Step 3: Characters

A `char` is **one** character, written in **single quotes**: `'a'`. A `String` uses double quotes: `"a"`. They are different types, even when they look alike. `s.charAt(i)` gives a `char`, while `s.substring(i, i + 1)` gives a one-letter `String`.

The computer stores everything as numbers, so each character has a number, its **code**. The letters have codes in alphabet order: `'a'` is 97, `'b'` is 98, up to `'z'` at 122. You never need to remember 97. What matters is that the letters are in order, so subtracting tells you how far apart two letters are:

```java
'c' - 'a'              // 2    'c' is 2 letters after 'a' (an int)
'a' + 1                // 98   char plus int is an int
(char) ('a' + 1)       // 'b'  a cast turns the number back into a char
```

A cast, as in lesson 1 (`(int) 4.99`), turns a value into another type. Here `(char)` turns a code back into its character. Because a `char` is a number inside, two chars compare with `==`, just like two `int`s: `s.charAt(0) == 'c'`.

Together these move a letter along the alphabet. Turn the letter into its position (0 to 25), add, wrap round with `Math.floorMod` (lesson 2, the circle of seats), then turn the position back into a letter:

```java
char c = 'y';
int pos = c - 'a';                        // 24
int moved = Math.floorMod(pos + 3, 26);   // 27 goes round to 1
char result = (char) ('a' + moved);       // 'b'
```

The `Character` class has helpers that test one character: `Character.isLetter(c)` and `Character.isDigit(c)` each return a `boolean`. With a loop over `charAt`, you can look at every character of a string:

```java
int letters = 0;
for (int i = 0; i < s.length(); i++) {
    if (Character.isLetter(s.charAt(i))) letters++;
}
```

```code
title: Shift a letter
hint: Follow the example in three moves: letter to position with `c - 'a'`, add `n` and wrap round, then position back to a letter.
hint: Wrap with `Math.floorMod(..., 26)`, not `%`. When `n` is negative, `%` can give a negative position.
hint: `return (char) ('a' + Math.floorMod(c - 'a' + n, 26));`
Write `static char shiftBy(char c, int n)` that moves a lower-case letter `n` places along the alphabet, going back to `'a'` after `'z'`. `n` may be negative (which moves backward).

For example, `shiftBy('c', 2)` is `'e'`, `shiftBy('z', 1)` is `'a'` and `shiftBy('c', -3)` is `'z'`.

~~~starter
static char shiftBy(char c, int n) {
    return c;
}
~~~
~~~check
Check.check("shiftBy('c', 2)", 'e', () -> shiftBy('c', 2));
Check.check("shiftBy('z', 1)", 'a', () -> shiftBy('z', 1));
Check.check("shiftBy('c', -3)", 'z', () -> shiftBy('c', -3));
Check.check("shiftBy('m', 0)", 'm', () -> shiftBy('m', 0));
Check.check("shiftBy('a', 26)", 'a', () -> shiftBy('a', 26));
~~~
~~~solution
static char shiftBy(char c, int n) {
    return (char) ('a' + Math.floorMod(c - 'a' + n, 26));
}
~~~
```

```code
title: Count the digits
hint: Look at each character in turn, like the letter-counting loop above.
hint: `s.charAt(i)` gives the character at position `i`. `Character.isDigit(...)` tells you if it is a digit.
hint: Keep a `count` that starts at 0. In the loop: `if (Character.isDigit(s.charAt(i))) count++;`.
Write `static int countDigits(String s)` that returns how many characters of `s` are digits (`0` to `9`).

For example, `countDigits("a1b22")` is `3`.

~~~starter
static int countDigits(String s) {
    return 0;
}
~~~
~~~check
Check.check("countDigits(\"a1b22\")", 3, () -> countDigits("a1b22"));
Check.check("countDigits(\"abc\")", 0, () -> countDigits("abc"));
Check.check("countDigits(\"\")", 0, () -> countDigits(""));
Check.check("countDigits(\"2024\")", 4, () -> countDigits("2024"));
~~~
~~~solution
static int countDigits(String s) {
    int count = 0;
    for (int i = 0; i < s.length(); i++) {
        if (Character.isDigit(s.charAt(i))) {
            count++;
        }
    }
    return count;
}
~~~
```

```quiz
What does this print?

~~~java
System.out.println('a' + 1);
System.out.println((char) ('a' + 1));
~~~

- [ ] `b` and `b` :: Adding a number to a `char` gives an `int`, not a `char`. Only the cast turns the number back into a letter.
- [x] `98` and `b`
- [ ] `a1` and `b` :: That would be joining text. Here `'a'` is a `char` and `1` is an `int`, so `+` adds the numbers.
- [ ] `98` and `98` :: The cast `(char)` changes the number 98 back into the char `'b'`, which prints as a letter.

> `'a'` is the number 97, so `'a' + 1` is the `int` 98. The cast `(char)` turns 98 back into the character `'b'`. Type matters: the same value prints as a number or a letter depending on whether it is an `int` or a `char`.
```

```quiz
`String s = "cat";` Which of these lines compile? Select all.

- [x] `char c = s.charAt(0);`
- [ ] `String t = s.charAt(0);` :: `charAt` gives a `char`, and a `char` is not a `String`, even when it is one letter. The compiler reports "incompatible types".
- [ ] `char d = s.substring(0, 1);` :: `substring` always gives a `String`, even when it is one letter long. A `String` cannot go into a `char` variable.
- [x] `boolean b = s.charAt(0) == 'c';`

> `charAt` gives a `char` and `substring` gives a `String`, and Java will not swap one for the other. Two chars compare with `==`, like two ints, because a `char` is a number inside.
```

## Step 4: Building new strings

Because strings never change, `s += "x"` does not add to `s`. It builds a whole new string and points `s` at it. For a few joins that is fine. In a loop that runs many times, all that copying wastes work. Java has a tool for this: a **`StringBuilder`**, a holder for text that you can keep adding to.

```java
StringBuilder sb = new StringBuilder();   // a new, empty builder
for (int i = 1; i <= 3; i++) {
    sb.append(i);                         // adds to the end of the same builder
}
sb.append('!');                           // chars and text can be added too
String result = sb.toString();            // "123!": turn it into a String at the end
```

`new StringBuilder()` makes a new, empty builder, the same way `new int[4]` makes a new array. `new StringBuilder("abc")` makes one that starts with `abc`. Unit 2 of this module, Classes and objects, explains `new` for every class.

A `String` can never change, but a `StringBuilder` is made to be changed. `append` adds to the same builder each time, and `reverse()` flips the text inside it. Call `toString()` when you want the finished `String`.

Two more tools turn text into numbers and back:

```java
Integer.parseInt("42")     // 42    the number inside the text
Integer.parseInt("-5")     // -5    a minus sign is fine
String.valueOf(42)         // "42"  a number as text
```

`parseInt` stops the program with an error if the text is not a whole number, such as `"4x"`. Note that `"7" + 1` is the text `"71"`, while `Integer.parseInt("7") + 1` is the number `8`.

```code
title: Repeat a string
hint: Follow the example: make the builder before the loop, `append` inside it, and `toString()` after it.
hint: The loop runs `n` times, `for (int i = 0; i < n; i++)`, and each pass does `sb.append(s);`.
hint: After the loop, `return sb.toString();`.
Write `static String repeat(String s, int n)` that returns `s` joined to itself `n` times, using a `StringBuilder`. If `n` is `0`, the answer is `""`.

For example, `repeat("ab", 3)` is `"ababab"`.

~~~starter
static String repeat(String s, int n) {
    return "";
}
~~~
~~~check
Check.check("repeat(\"ab\", 3)", "ababab", () -> repeat("ab", 3));
Check.check("repeat(\"x\", 0)", "", () -> repeat("x", 0));
Check.check("repeat(\"hi\", 1)", "hi", () -> repeat("hi", 1));
Check.check("repeat(\"\", 5)", "", () -> repeat("", 5));
~~~
~~~solution
static String repeat(String s, int n) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < n; i++) {
        sb.append(s);
    }
    return sb.toString();
}
~~~
```

```code
title: Add up a list of numbers in text
hint: `split(",")` cuts the text at each comma and gives you an array of Strings.
hint: Loop over the pieces with a for-each loop. Turn each piece into a number with `Integer.parseInt`, and add it to a running total.
hint: `int total = 0; for (String p : s.split(",")) { total += Integer.parseInt(p); } return total;`
Write `static int sumOfNumbers(String s)` where `s` is whole numbers separated by commas, with no spaces. Return their sum.

For example, `sumOfNumbers("1,2,3")` is `6`.

~~~starter
static int sumOfNumbers(String s) {
    return 0;
}
~~~
~~~check
Check.check("sumOfNumbers(\"1,2,3\")", 6, () -> sumOfNumbers("1,2,3"));
Check.check("sumOfNumbers(\"10\")", 10, () -> sumOfNumbers("10"));
Check.check("sumOfNumbers(\"-5,5\")", 0, () -> sumOfNumbers("-5,5"));
Check.check("sumOfNumbers(\"100,200,300\")", 600, () -> sumOfNumbers("100,200,300"));
~~~
~~~solution
static int sumOfNumbers(String s) {
    int total = 0;
    for (String p : s.split(",")) {
        total += Integer.parseInt(p);
    }
    return total;
}
~~~
```

```quiz
What does this print?

~~~java
StringBuilder sb = new StringBuilder("abc");
sb.reverse();
System.out.println(sb.toString() + "|" + sb.length());
~~~

- [ ] `abc|3` :: `reverse()` changes the text inside the builder. (A `String` could not do this, but a `StringBuilder` can change.)
- [x] `cba|3`
- [ ] `cba|0` :: `length()` is the number of characters in the builder, which is still 3.

> Unlike a `String`, a `StringBuilder` is changed in place: after `reverse()` it holds `"cba"`. Its length is still 3.
```

## Step 5: Comparing strings

To test whether two strings hold the same text, use `.equals`:

```java
String a = "yes";
a.equals("yes")        // true
a.equals("no")         // false
"Yes".equals("yes")    // false: capital letters count
```

Why not `==`? Lesson 4 (Arrays, Step 4: Two names, one array) showed that an array variable holds a reference, an arrow to the array, and that `==` on two arrays asks "same array?", not "same values?". A `String` is an object too, so the same rule holds. `==` asks "do these two arrows point at the very same string?". `.equals` compares the letters.

Each time `+` joins a variable's text while the program runs, it builds a brand-new string. So the same letters can sit in two separate strings:

```java
String end = "s";
String word = "ye" + end;    // built while the program runs: a new string
word.equals("yes")           // true:  same letters
word == "yes"                // false: two separate strings
```

`==` can seem to work on two pieces of quoted text, such as `"yes"` and `"yes"`, because Java keeps only one copy of the same quoted text. Do not rely on it: text built with `+`, or typed in by a user, is a new string. So the rule is simple: **compare strings with `.equals`**. A `char` is different: it is a primitive, so `==` on two chars is fine, as in Step 3. Unit 2 of this module, Classes and objects, comes back to `==` and `equals`.

```code
title: Is it a yes?
hint: Press Check. The case that fails passes a string built with `+` while the program runs, like `word` in the example.
hint: `==` asks whether two names point at the same string. You want to know if the letters are the same.
hint: `return answer.equals("yes");`
Write `static boolean isYes(String answer)` that returns `true` exactly when `answer` is the text `"yes"` (lower case only). The starter uses `==`. Fix it.

~~~starter
static boolean isYes(String answer) {
    return answer == "yes";
}
~~~
~~~check
Check.check("isYes(\"yes\")", true, () -> isYes("yes"));
Check.check("isYes(\"ye\" + end), where end is \"s\"", true, () -> { String end = "s"; return isYes("ye" + end); });
Check.check("isYes(\"no\")", false, () -> isYes("no"));
Check.check("isYes(\"Yes\")", false, () -> isYes("Yes"));
~~~
~~~solution
static boolean isYes(String answer) {
    return answer.equals("yes");
}
~~~
```

```quiz
Which of these are `true`? Select all.

~~~java
String end = "en";
String a = "cp" + end;
String b = "cp" + end;
String c = a;
~~~

- [ ] `a == b` :: `a` and `b` were each built with `+` while the program ran, so they are two separate strings with the same letters. `==` asks "same string?", not "same letters?".
- [x] `a.equals(b)`
- [x] `a == c`
- [x] `a.equals(c)`

> Each `+` builds a new string, so `a` and `b` are two strings with the same text: `equals` is true, `==` is false. `String c = a;` copies the arrow, just like `int[] b = a;` in lesson 4, so `a` and `c` are two names for one string. That makes even `a == c` true.
```

## Step 6: Put it together

This task is a real Java file, `Basics.java`, shown whole in the editor below. Each method starts with `throw new UnsupportedOperationException("TODO");`, a line that just stops the method with an error. Replace it with your code. Ignore the words `public`, `final` and `private` for now; Unit 2 of this module, Classes and objects, explains them. The comment above each method is its **spec**: `requires` is what you may assume, and `effects` is what the method must do.

The five methods and their special cases:

- **`countVowels(String s)`** counts the vowels `a`, `e`, `i`, `o`, `u`, in lower or upper case. `y` does not count. `countVowels("Java IO")` is `4`, and `""` gives `0`. Loop over `charAt` (Step 3). Calling `toLowerCase()` first (Step 2) saves testing both cases.
- **`reversed(int[] a)`** returns a **new** array with the elements of `a` in reverse order: `reversed({1, 2, 3})` is `{3, 2, 1}`. Do not change `a`, and do not return `a` itself (lesson 4, Arrays, Step 3). An empty array gives an empty array.
- **`secondLargest(int[] a)`** returns the second-largest **different** value: `secondLargest({5, 9, 9, 2})` is `5`, not `9`. `a` holds at least two different values, and they may all be negative, so a "best so far" that starts at `0` is wrong. `Integer.MIN_VALUE`, the smallest `int` (the partner of lesson 1's `Integer.MAX_VALUE`), is a safe start. Keep the best so far (lesson 3, Step 5), but track two values.
- **`initials(String name)`** returns the first letter of each word, in upper case. Words are separated by **one or more** spaces, and there may be spaces at the ends: `initials("  ada   lovelace ")` is `"AL"`. Careful: `split(" ")` cuts at every single space, so `"  ada   lovelace ".split(" ")` gives `{"", "", "ada", "", "", "lovelace"}`. Skip the empty pieces, whose `length()` is `0`. `Character.toUpperCase(c)` makes one `char` upper case, and a `StringBuilder` (Step 4) collects the letters.
- **`isLeapYear(int year)`** is `true` for years divisible by 4, except years divisible by 100, which are leap years only if also divisible by 400. 2024 and 2000 are leap years; 1900, 2100 and 2023 are not. "Divisible by 4" is `year % 4 == 0` (lesson 1, Step 4). Combine the tests with `&&` and `||` (lesson 3, Step 1).

Press **Run quick tests** while you work: it tries one example per method. When those pass, press **Run full grading tests**, which also tries the special cases above.

```exercise
title: Java warm-up
file: src/main/java/practice/basics/Basics.java
smoke: practice.basics.BasicsSmokeTest
grade: practice.basics.BasicsGradeTest
solution: solutions/Basics.java
```

## Recap

- `length()`, `charAt(i)`, `substring(a, b)` (includes `a`, excludes `b`), `indexOf` (`-1` if missing), `contains` and `split` take a string apart.
- Strings are immutable: `s.toUpperCase()` returns a new string and leaves `s` alone. Store the result, or return it.
- A `char` is one character in single quotes, and is a number inside. `c - 'a'` and `(char) ('a' + 2)` work on letters, and `==` compares two chars. `Character.isLetter` and `Character.isDigit` test one.
- Build strings in a loop with a `StringBuilder`: `append`, `reverse`, then `toString()`. `Integer.parseInt` turns text into a number, and `String.valueOf` turns a number into text.
- Compare strings with `.equals`, never `==`: `==` asks "same string?", and `+` builds new strings while the program runs.
