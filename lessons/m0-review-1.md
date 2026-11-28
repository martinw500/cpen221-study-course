# Review: basics and classes

```video
drQK8ciCAjY | Learn Java in one video · Coding with John · 15 min
```

By the end of this lesson you can mix what you learned in Units 1 and 2: pick the right tool for a small problem (arithmetic, strings, arrays, a class, equality) and write it without being told which lesson it came from.

Every step names the lesson to reread if you get stuck. As in every lesson since "Static methods", short code leaves out the `main` around it: statements run inside `main`, and any class shown above them sits outside it.

## Step 1: Numbers and types

*Stuck? Unit 1, lesson "From source code to a running program" (steps "Int division and remainder" and "Keeping the fraction with double and casts").*

Quick recall: `int` with `int` gives an `int`, so `7 / 2` is `3`. To keep the fraction, make one side a `double` with a cast: `(double) 7 / 2` is `3.5`. A cast applies to the thing right after it, so `(double) (7 / 2)` divides first (getting `3`) and only then turns it into `3.0`.

```java
int a = 3;
int b = 4;
double bad  = a / b;            // 0.0   (0 stored as a double)
double good = (double) a / b;   // 0.75
```

Try a trace. Work out each line before you type.

```quiz
What does this print? Type the three numbers as Java prints them, with one space between.

~~~java
int a = 7;
int b = 2;
double x = a / b;
double y = (double) a / b;
double z = (double) (a / b);
System.out.println(x + " " + y + " " + z);
~~~

= 3.0 3.5 3.0
hint: `a / b` is an `int` division. Work out what it gives before it is stored in a `double`.
hint: Only `y` makes one side a `double` before the division happens.

> `x` and `z` both divide two `int`s first, which gives `3`; the `double` only changes how the `3` is stored (`3.0`). In `y` the cast comes before the `/`, so the division keeps its fraction: `3.5`.
```

```code
title: Percent
hint: Try `percent(1, 4)` by hand with `part / whole * 100`: `1 / 4` is an `int` division, so it is `0` before you ever multiply. What makes Java keep the fraction?
hint: `part * 100.0 / whole` works because `100.0` is a `double`, so the whole expression keeps its fraction.
Write `static double percent(int part, int whole)` that returns what percent `part` is of `whole`.

For example, `percent(1, 4)` is `25.0` and `percent(3, 8)` is `37.5`. Assume `whole` is not `0`.

~~~starter
static double percent(int part, int whole) {
    return 0;
}
~~~
~~~check
Check.check("percent(1, 4)", 25.0, () -> percent(1, 4));
Check.check("percent(3, 8)", 37.5, () -> percent(3, 8));
Check.check("percent(1, 2)", 50.0, () -> percent(1, 2));
Check.check("percent(0, 5)", 0.0, () -> percent(0, 5));
~~~
~~~solution
static double percent(int part, int whole) {
    return part * 100.0 / whole;
}
~~~
```

## Step 2: Strings and loops

*Stuck? Unit 1, lesson "Strings and characters" (steps "Looking inside a String", "Strings never change" and "Building new strings").*

Quick recall: `s.charAt(i)` is the character at index `i` (counting from `0`), and `s.split(" ")` cuts a string at each space into an array of pieces. A string never changes: `s.toUpperCase()` hands back a new string, and `s` stays as it was unless you store the result. To build text in a loop, use a `StringBuilder`: `append` adds to the same builder each time, and `toString()` gives the finished `String`.

Here is a loop over the words of a sentence that builds one new string:

```java
static String shout(String sentence) {
    StringBuilder sb = new StringBuilder();
    for (String word : sentence.split(" ")) {
        sb.append(word.toUpperCase());   // the key line: add to the same builder
        sb.append("!");
    }
    return sb.toString();
}
```

`shout("hi there")` is `"HI!THERE!"`. `split` gives the array `{"hi", "there"}`, and each pass of the loop appends one word and one `!`.

```code
title: Initials
hint: Follow the example: split the sentence into words and loop over them, with a `StringBuilder` made before the loop.
hint: You need only the first character of each word. Which `String` method gives the character at index `0`?
hint: Inside the loop, `sb.append(word.charAt(0));`. After the loop, `return sb.toString();`.
Write `static String initials(String sentence)` that returns the first letter of each word, in order, with no spaces.

The words are separated by single spaces, and there are no empty words. For example, `initials("ada lovelace")` is `"al"`.

~~~starter
static String initials(String sentence) {
    return "";
}
~~~
~~~check
Check.check("initials(\"ada lovelace\")", "al", () -> initials("ada lovelace"));
Check.check("initials(\"grace brewster murray hopper\")", "gbmh", () -> initials("grace brewster murray hopper"));
Check.check("initials(\"java\")", "j", () -> initials("java"));
~~~
~~~solution
static String initials(String sentence) {
    StringBuilder sb = new StringBuilder();
    for (String word : sentence.split(" ")) {
        sb.append(word.charAt(0));
    }
    return sb.toString();
}
~~~
```

```quiz
What does this print? Type the two pieces as Java prints them, with a space between.

~~~java
String s = "java";
s.toUpperCase();
s = s + "!";
String t = s.substring(1, 3);
System.out.println(s + " " + t);
~~~

= java! av
hint: What happens to the text that `s.toUpperCase()` returns? Is it stored anywhere?
hint: `substring(1, 3)` includes index 1 and stops before index 3, so it takes two characters of `"java!"`.

> The result of `s.toUpperCase()` is thrown away, because nothing stores it, so `s` stays `"java"`. Then `s + "!"` makes a new string, `"java!"`, and `s` points at that. `substring(1, 3)` takes the characters at indexes 1 and 2 of `"java!"`: `"av"`.
```

## Step 3: Arrays and aliases

*Stuck? Unit 1, lesson "Arrays" (steps "Returning a new array", "Two names, one array" and "Copying an array"), and lesson "Static methods" (step "The Math class") for `Math.min`.*

Quick recall: an array variable holds an arrow to the array. `int[] b = a;` makes no copy, so `a` and `b` are two names for one array. `Arrays.copyOf(a, n)` makes a real copy. To return a changed array without touching the input, make a new array with `new int[a.length]`, fill it in a loop and return it.

```java
static int[] plusOne(int[] a) {
    int[] result = new int[a.length];
    for (int i = 0; i < a.length; i++) {
        result[i] = a[i] + 1;
    }
    return result;      // a is untouched
}
```

```quiz
This code is run with `import java.util.Arrays;` at the top. What does it print? Type the four numbers with one space between.

~~~java
int[] a = {1, 2, 3};
int[] b = a;
b[0] = 9;
int[] c = Arrays.copyOf(a, 3);
c[1] = 7;
System.out.println(a[0] + " " + a[1] + " " + c[0] + " " + c[1]);
~~~

= 9 2 9 7
hint: Does `b[0] = 9;` change the array that `a` points at?
hint: `c` is copied after `b[0] = 9;`, so ask what the array held at that moment. Then ask whether `c[1] = 7;` can reach `a`.

> `b` is another name for `a`'s array, so `b[0] = 9` makes `a[0]` `9` too. `c` is a copy made after that, so it starts as `9, 2, 3`. Changing `c[1]` to `7` changes only the copy, so `a[1]` is still `2`.
```

```code
title: Cap every value
hint: Make a new array with `new int[a.length]`, the same length as the input.
hint: In an index loop, put into `result[i]` the smaller of `a[i]` and `max`. `Math.min` does that.
hint: Do not write into `a` itself: the input must stay unchanged. Return `result`.
Write `static int[] capped(int[] a, int max)` that returns a new array in which every value larger than `max` is replaced by `max`. Smaller values stay as they are.

The input array must not change. For example, `capped(new int[]{1, 9, 4, 12}, 5)` is `[1, 5, 4, 5]`, and the array you passed in is still `[1, 9, 4, 12]`.

~~~starter
static int[] capped(int[] a, int max) {
    return a;
}
~~~
~~~check
import java.util.Arrays;
Check.check("capped([1, 9, 4, 12], 5)", "[1, 5, 4, 5]", () -> Arrays.toString(capped(new int[]{1, 9, 4, 12}, 5)));
int[] input = {1, 9, 4, 12};
Check.check("the input after capped(input, 5)", "[1, 9, 4, 12]", () -> { capped(input, 5); return Arrays.toString(input); });
Check.check("capped([], 3)", "[]", () -> Arrays.toString(capped(new int[]{}, 3)));
Check.check("capped([-7, 2], 0)", "[-7, 0]", () -> Arrays.toString(capped(new int[]{-7, 2}, 0)));
~~~
~~~solution
static int[] capped(int[] a, int max) {
    int[] result = new int[a.length];
    for (int i = 0; i < a.length; i++) {
        result[i] = Math.min(a[i], max);
    }
    return result;
}
~~~
```

## Step 4: A class with private fields and a static counter

*Stuck? Unit 2, lessons "Private fields, this, and choosing fields" and "static, constants and packages".*

Quick recall: `private` fields can only be used inside the class. In a constructor, a parameter with the same name as a field hides the field, so you write `this.name = name;` to reach the field. A `static` field belongs to the class, with one copy shared by all objects. An instance field has one copy per object.

```java
class Door {
    private static int doors = 0;     // one copy, shared
    private final String room;        // one copy per Door

    Door(String room) {
        this.room = room;
        doors++;
    }

    static int getDoors() { return doors; }
}
```

```quiz
What does this print?

~~~java
class Counter {
    private int n;
    Counter(int n) { n = n; }
    int get() { return n; }
}

System.out.println(new Counter(5).get());
~~~

- [ ] `5` :: In `n = n;` both sides are the parameter, because the parameter hides the field. The field is never set.
- [x] `0`
- [ ] It does not compile. :: Java accepts `n = n;`: it just copies the parameter into itself. Only a `final` field would turn this into a compile error ("never assigned"), and this field is not `final`.
- [ ] `null` :: `n` is an `int`, so it is never `null`. An unset `int` field starts at `0`.

> Inside the constructor, `n` means the parameter, so `n = n;` copies the parameter into itself and the field stays `0`. The fix is `this.n = n;`. Making the field `final` would turn this silent bug into a compile error.
```

```quiz
What does this print? Type the three numbers with one space between.

~~~java
class Cup {
    static int made = 0;
    int size;
    Cup(int size) { this.size = size; made++; }
}

Cup a = new Cup(1);
Cup b = new Cup(2);
a.size = 10;
System.out.println(Cup.made + " " + a.size + " " + b.size);
~~~

= 2 10 2
hint: `made` is `static`: how many copies exist, and how many times did the constructor add to it?
hint: `size` is not `static`. Does changing `a.size` touch `b`?

> `made` is one shared counter and the constructor ran twice, so it is `2`. `size` is a separate field in each `Cup`: `a.size` was changed to `10`, and `b.size` is still `2`.
```

```code
mode: class
title: Player with a score
hint: Which fields are per player (`name`, `score`) and which belong to the class (`created`)? Only `created` is `static`.
hint: In the constructor, set `this.name`, leave `score` at `0`, and do `created++`.
hint: `beats(Player other)` compares `score > other.score`. A class may read the private fields of another object of its own class.
Finish the class `Player`. The name and the constructor's first line are given. Add:

- A `private int score`, which starts at `0`.
- A `private static int created` that counts how many players have been made. The constructor adds 1 to it.
- `int getScore()` and `static int getCreated()`.
- `void addPoints(int points)` adds `points` to this player's score.
- `boolean beats(Player other)` is `true` only when this player's score is strictly higher than `other`'s.

Make every method `public`. The check also looks at each field's modifiers (`private`, `static`, `final`), so declare them exactly as listed.

~~~starter
class Player {
    private final String name;

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
~~~
~~~check
int before = Player.getCreated();
Player ann = new Player("Ann");
Player bo = new Player("Bo");
Check.check("getCreated() grew by two after two new players", 2, () -> Player.getCreated() - before);
Check.check("a new player's score", 0, () -> new Player("Cy").getScore());
Check.check("score after addPoints(5) and addPoints(3)", 8, () -> { Player p = new Player("Di"); p.addPoints(5); p.addPoints(3); return p.getScore(); });
Check.check("two players keep their own scores", "8 0", () -> { Player p = new Player("Ed"); Player q = new Player("Flo"); p.addPoints(8); return p.getScore() + " " + q.getScore(); });
Check.check("higher score beats lower, lower does not beat higher, equal does not beat equal", "true false false", () -> {
    Player p = new Player("Gus"); Player q = new Player("Hal");
    p.addPoints(4); q.addPoints(2);
    boolean one = p.beats(q);
    boolean two = q.beats(p);
    q.addPoints(2);
    return one + " " + two + " " + p.beats(q);
});
Check.check("score is private, created is private static, name is private final", true, () -> { try { Class<?> c = Player.class; int s = c.getDeclaredField("score").getModifiers(); int k = c.getDeclaredField("created").getModifiers(); int n = c.getDeclaredField("name").getModifiers(); return java.lang.reflect.Modifier.isPrivate(s) && !java.lang.reflect.Modifier.isStatic(s) && java.lang.reflect.Modifier.isPrivate(k) && java.lang.reflect.Modifier.isStatic(k) && java.lang.reflect.Modifier.isFinal(n); } catch (Exception e) { return false; } });
~~~
~~~solution
class Player {
    private final String name;
    private int score;
    private static int created = 0;

    public Player(String name) {
        this.name = name;
        created++;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public static int getCreated() {
        return created;
    }

    public void addPoints(int points) {
        score += points;
    }

    public boolean beats(Player other) {
        return score > other.score;
    }
}
~~~
```

## Step 5: Equality and null

*Stuck? Unit 2, lesson "References, null and equality" (steps "== and equals", "null", "Enums" and "Records"), and Unit 1, lesson "Strings and characters" (step "Comparing strings").*

Quick recall: on objects, `==` asks "the very same object?". `equals` asks "equal by value", but only if the class wrote its own `equals`. Strings and records have one. A record gets `equals` for free, comparing every field. An enum has a fixed set of values, so `==` is right for it. Calling a method on `null` throws `NullPointerException`; `target.equals(x)` is safe when `x` is `null` and `target` is not.

```quiz
Which of these are `true`? Pick all of them.

~~~java
record Point(int x, int y) { }
class Box { int v; Box(int v) { this.v = v; } }
enum Color { RED, GREEN }

Point p = new Point(1, 2);
Point q = p;
~~~

- [x] `new Point(1, 2).equals(new Point(1, 2))`
- [ ] `new Point(1, 2) == new Point(1, 2)` :: Each `new` makes a new object, and `==` asks "same object?". These are two objects.
- [ ] `new Box(3).equals(new Box(3))` :: `Box` is a plain class with no `equals` of its own, so `equals` falls back to "same object?", which is `false` here.
- [x] `Color.RED == Color.RED`
- [x] `p == q`
- [ ] `p.equals(new Point(2, 1))` :: A record's `equals` compares field by field: `x` with `x` and `y` with `y`. `1` is not `2`, so these points differ, even though they hold the same two numbers.

> A record's `equals` compares all its fields, but `==` still asks "same object?", so two separate `new Point(1, 2)` are equal but not `==`. A record compares field by field, so `Point(1, 2)` and `Point(2, 1)` differ. A plain class with no `equals` compares like `==`. An enum value exists once, so `==` is correct. `q = p` copies the arrow, so `p == q`.
```

```code
title: Count the matches
hint: Loop over the array and add 1 to a counter when an element equals `target`.
hint: `==` on strings asks "same string object?", and the check builds some of its strings while it runs, so `==` misses them. Use `equals`.
hint: Calling `.equals` on an element that is `null` crashes. Call it on `target`, which is never `null`: `target.equals(x)`.
Write `static int countOf(String[] a, String target)` that returns how many elements of `a` have the same text as `target`.

Some elements of `a` may be `null`; they never match, and they must not crash your method. `target` is never `null`.

~~~starter
static int countOf(String[] a, String target) {
    return 0;
}
~~~
~~~check
String p = "a";
String built = p + "b";
Check.check("countOf([\"ab\", \"x\", \"ab\"], \"ab\")", 2, () -> countOf(new String[]{"ab", "x", "ab"}, "ab"));
Check.check("countOf with a null in the array", 1, () -> countOf(new String[]{null, "ab", "x"}, "ab"));
Check.check("countOf where one \"ab\" was built while the program ran", 2, () -> countOf(new String[]{built, null, "ab", "x"}, "ab"));
Check.check("countOf([], \"ab\")", 0, () -> countOf(new String[]{}, "ab"));
~~~
~~~solution
static int countOf(String[] a, String target) {
    int count = 0;
    for (String x : a) {
        if (target.equals(x)) {
            count++;
        }
    }
    return count;
}
~~~
```

## Step 6: Put it together

*Stuck? Unit 1, lessons "Arrays" and "Decisions and loops" (step "Keep the best, stop at the first match"); Step 1 of this lesson for the cast.*

Combine a loop over an array, the "keep the best so far" pattern, a cast so the average keeps its fraction, and building a string.

```code
title: Marks summary
hint: Keep two things while you loop: a `total`, and a `best` that starts at the first mark (not at `0`, in case every mark is negative).
hint: The empty array is the special case. Check `marks.length == 0` first and return `"none"`.
hint: The average is `(double) total / marks.length`. Without the cast the fraction is lost, and `85.0` prints as `85`.
Write `static String summary(int[] marks)`. It returns the best mark and the average, in this exact format:

~~~text
best=100 average=85.0
~~~

That text is for the marks `{80, 90, 70, 100}`. The average is a `double`, so it is printed the way Java prints a `double` (`85.0`, `1.5`). If the array is empty, return `"none"`.

~~~starter
static String summary(int[] marks) {
    return "";
}
~~~
~~~check
Check.check("summary([80, 90, 70, 100])", "best=100 average=85.0", () -> summary(new int[]{80, 90, 70, 100}));
Check.check("summary([50])", "best=50 average=50.0", () -> summary(new int[]{50}));
Check.check("summary([1, 2])", "best=2 average=1.5", () -> summary(new int[]{1, 2}));
Check.check("summary([-5, -2, -8])", "best=-2 average=-5.0", () -> summary(new int[]{-5, -2, -8}));
Check.check("summary([])", "none", () -> summary(new int[]{}));
~~~
~~~solution
static String summary(int[] marks) {
    if (marks.length == 0) {
        return "none";
    }
    int best = marks[0];
    int total = 0;
    for (int m : marks) {
        total += m;
        if (m > best) {
            best = m;
        }
    }
    return "best=" + best + " average=" + (double) total / marks.length;
}
~~~
```

## Recap

- With two `int`s, `/` drops the fraction. Put the `(double)` cast before the division: `(double) a / b`.
- A string never changes, so store the result of `toUpperCase()` or `substring(...)`. To build text in a loop, `append` to a `StringBuilder` and call `toString()` at the end.
- `b = a` for arrays copies the arrow. To return a changed array, build a new one and leave the input alone.
- Per-object data is an instance field (`this.name`). Data shared by the class is `static`. A parameter with a field's name hides the field.
- `==` asks "same object?"; `equals` asks "same value" when the class has its own. Records and strings do (a record compares every field); plain classes do not. An enum value exists once, so `==` is right. Call `equals` on the value that cannot be `null`.
