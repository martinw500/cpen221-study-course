# References, null and equality

```video
AoUVdLWLFQw | .equals() vs == · Coding with John · 9 min
gJ9DYC-jswo | Records · Coding with John · 14 min
wq9SJb8VeyM | Enums · Coding with John · 6 min
```

By the end of this lesson you can explain that an object variable holds a reference, predict `==` and `.equals` on objects, spot a `NullPointerException`, and use enums and records, which compare themselves correctly.

## Step 1: Variables hold arrows

Lesson 4 of Unit 1, Arrays, Step 4, "Two names, one array", showed that an array variable holds a reference (an arrow to the array), so `b = a` copies the arrow and not the array. The same is true for every object, including the ones you build from your own classes.

A variable of a **primitive** type (`int`, `double`, `boolean`, `char`) holds the value itself. A variable of any other type holds a **reference** to an object.

To keep the examples short, this lesson uses a `Box` class with an open field:

```java
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}
```

```java
int x = 5;
int y = x;          // y gets a copy of the value 5
y = 9;              // x is still 5

Box a = new Box(5);
Box b = a;          // b gets a copy of the ARROW: one Box, two names
b.size = 9;
System.out.println(a.size);   // 9
```

```text
a ---+
     +--->  Box (size 9)
b ---+
```

`new` makes one object, and `=` between variables never makes another. The only way to get a second object is to run `new` again. Writing `b = something` points `b` at something else, and the old object stays put for anyone else still pointing at it.

```quiz
What does this print?

~~~java
Box a = new Box(1);
Box b = a;
Box c = new Box(1);
b.size = 7;
c = b;
c.size = c.size + 1;
System.out.println(a.size + " " + c.size);
~~~

- [ ] `7 8` :: `c = b` points `c` at the same box as `b`, which is `a`'s box. So `c.size = c.size + 1` changes `a.size` as well.
- [ ] `1 8` :: `b.size = 7` changed the box that `a` also points at, so `a.size` is not `1`.
- [x] `8 8`
- [ ] `7 7` :: `c` ends up pointing at the same box as `a` and `b`, so adding 1 through `c` shows up in all three names.

> Only two boxes are ever made. `a` and `b` share the first, and `b.size = 7` changes it. Then `c = b` moves `c` onto that first box, so `c.size = c.size + 1` makes it 8, and `a.size` is 8 too.
```

A method's parameter is another name for the same kind of arrow. When you call a method, the parameter gets a copy of the caller's arrow. Changing the object through it changes the caller's object. But pointing the parameter somewhere new moves only the copy.

```java
static void resetRight(Box b) { b.size = 0; }       // follows the arrow: the caller's box changes
static void resetWrong(Box b) { b = new Box(0); }   // moves the copy of the arrow: the caller sees nothing
```

```code
mode: class
title: Make a copy
hint: `return b;` hands back the same arrow, so it is not a copy. A copy needs `new`.
hint: Build a new `Box` with the size of `b`.
hint: `return new Box(b.size);`
`Box` is written for you. Write `static Box copyOf(Box b)` in `Boxes`. It returns a new `Box` with the same size as `b`. It must be a different object, so that changing the copy does not change the original.

~~~starter
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}

class Boxes {
    static Box copyOf(Box b) {
        return null;
    }
}
~~~
~~~check
Box orig = new Box(5);
Box copy = Boxes.copyOf(orig);
Check.check("copy.size", 5, () -> copy.size);
Check.check("copy is a different object from the original", true, () -> copy != orig);
Check.check("orig.size after setting copy.size = 99", 5, () -> { copy.size = 99; return orig.size; });
~~~
~~~solution
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}

class Boxes {
    static Box copyOf(Box b) {
        return new Box(b.size);
    }
}
~~~
```

```code
mode: class
title: Grow the caller's box
hint: Run the checks. The caller's box did not grow. `b = new Box(...)` only moves the parameter's own arrow.
hint: Do not make a new box. Change the size of the box `b` points at.
hint: `b.size = b.size + 1;`
This method is supposed to make the caller's box one bigger, but the caller never sees a change. Fix it.

~~~starter
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}

class Boxes {
    static void grow(Box b) {
        b = new Box(b.size + 1);
    }
}
~~~
~~~check
Box x = new Box(5);
Check.check("x.size after grow(x)", 6, () -> { Boxes.grow(x); return x.size; });
Check.check("x.size after grow(x) a second time", 7, () -> { Boxes.grow(x); return x.size; });
~~~
~~~solution
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}

class Boxes {
    static void grow(Box b) {
        b.size = b.size + 1;
    }
}
~~~
```

## Step 2: == and equals

Because variables hold arrows, `==` on two object variables compares the **arrows**. It asks "do these two names lead to the very same object?" Lesson 5 of Unit 1, Strings and characters, Step 5, showed this for `String`: `==` asks "same string object?", and `.equals` asks "same letters?".

Your own classes behave the same way. Every class gets an `equals` method for free from Java, and the free one only asks "same object?" (Unit 4 of this module, Inheritance and interfaces, shows where the free one comes from.) So with `Box`:

```java
Box p = new Box(3);
Box q = new Box(3);       // a second object with the same size
Box r = p;                // the same object as p

p == q          // false: two objects
p == r          // true:  one object, two names
p.equals(q)     // false: the free equals asks "same object?" too
p.equals(r)     // true
p.size == q.size   // true: this compares two ints
```

`String` is different because its authors wrote their own `equals` that compares letters. To make `.equals` compare the contents of your own class, you have to write that method yourself. Module 2, ADTs and mutability, teaches how. Until then, if you want to compare two objects by content, compare their fields yourself.

```quiz
Which expressions are `true`? Select all.

~~~java
Box p = new Box(3);
Box q = new Box(3);
Box r = p;
~~~

- [ ] `p == q` :: `p` and `q` came from two separate `new` calls. They are two objects, whatever their sizes.
- [x] `p == r`
- [ ] `p.equals(q)` :: `Box` has no `equals` of its own, so the free one is used, and it only asks "same object?". `q` is a different object.
- [x] `p.equals(r)`
- [x] `p.size == q.size`

> `==` and the free `equals` both ask "same object?". That is true only for `p` and `r`, which are two names for one box. `p.size == q.size` compares two `int`s, `3` and `3`, so it is true.
```

```code
mode: class
title: Same size?
hint: `a == b` asks whether they are the same object, which is not what is wanted when they are two separate boxes.
hint: Compare the contents: the `size` of each box.
hint: `return a.size == b.size;`
Write `static boolean sameSize(Box a, Box b)` in `Compare`. It returns `true` when the two boxes have the same size, even if they are two different objects.

~~~starter
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}

class Compare {
    static boolean sameSize(Box a, Box b) {
        return false;
    }
}
~~~
~~~check
Check.check("sameSize(Box(3), Box(3)), two objects", true, () -> Compare.sameSize(new Box(3), new Box(3)));
Check.check("sameSize(Box(3), Box(4))", false, () -> Compare.sameSize(new Box(3), new Box(4)));
Check.check("sameSize of one box with itself", true, () -> { Box k = new Box(8); return Compare.sameSize(k, k); });
~~~
~~~solution
class Box {
    int size;

    Box(int size) {
        this.size = size;
    }
}

class Compare {
    static boolean sameSize(Box a, Box b) {
        return a.size == b.size;
    }
}
~~~
```

## Step 3: null

`null` is a reference that points at nothing. A variable of an object type can hold `null`, and an object field you never set starts as `null`, as does every slot of a new array of objects.

```java
String s = null;
String[] names = new String[3];   // three slots, every one null
```

You cannot follow an arrow that is not there. Calling a method or reading a field through `null` stops the program with a **`NullPointerException`**:

```java
String s = null;
int n = s.length();     // NullPointerException: s points at nothing
```

To be safe, test for `null` first with `!= null`. Use `&&` to guard the call. Lesson 3 of Unit 1 showed that `&&` works left to right and **stops as soon as the left side is false**, so the right side never runs. That is the same guard as `b != 0 && a / b > 1` there:

```java
if (s != null && s.length() > 0) {   // if s is null, s.length() is never called
    ...
}
```

Note that `==` and `!=` are the right tools for `null`: you are asking "does this arrow point at nothing?", which is a question about the arrow.

```quiz
Which line throws a `NullPointerException`?

~~~java
String[] names = new String[3];     // line 1
names[0] = "Ana";                   // line 2
int a = names[0].length();          // line 3
int b = names[2].length();          // line 4
~~~

- [ ] Line 1 :: Making the array is fine. It holds three `null` slots, and nothing has followed one yet.
- [ ] Line 3 :: `names[0]` was set to `"Ana"` on line 2, so it points at a real string with a length of 3.
- [x] Line 4
- [ ] None: `length()` of nothing is `0` :: There is no such rule. Calling a method on `null` always throws.

> Only slot 0 was filled. `names[2]` is still `null`, so `names[2].length()` follows an arrow that is not there, and line 4 throws.
```

```code
mode: method
title: Count the long words
hint: Some slots of the array may be `null`. The loop will meet them.
hint: In the condition, test `w != null` first, then `&&`, then the length test.
hint: `for (String w : words) { if (w != null && w.length() >= min) { count = count + 1; } }`
Write `static int countLong(String[] words, int min)`. It counts the words with `min` or more letters. Some entries of `words` may be `null`: skip them.

For example, `countLong(new String[]{"hello", null, "hi"}, 2)` is `2`.

~~~starter
static int countLong(String[] words, int min) {
    int count = 0;
    for (String w : words) {
        if (w.length() >= min) {
            count = count + 1;
        }
    }
    return count;
}
~~~
~~~check
Check.check("countLong({\"hello\", null, \"hi\"}, 2)", 2, () -> countLong(new String[]{"hello", null, "hi"}, 2));
Check.check("countLong({\"hello\", null, \"hi\"}, 3)", 1, () -> countLong(new String[]{"hello", null, "hi"}, 3));
Check.check("countLong({null, null}, 1)", 0, () -> countLong(new String[]{null, null}, 1));
Check.check("countLong({}, 1)", 0, () -> countLong(new String[]{}, 1));
~~~
~~~solution
static int countLong(String[] words, int min) {
    int count = 0;
    for (String w : words) {
        if (w != null && w.length() >= min) {
            count = count + 1;
        }
    }
    return count;
}
~~~
```

## Step 4: Enums

An **enum** is a type with a fixed list of values, which you name when you write it. You cannot make new ones with `new`.

```java
enum Suit { CLUBS, DIAMONDS, HEARTS, SPADES }
```

```java
Suit s = Suit.HEARTS;
s == Suit.HEARTS               // true
System.out.println(s);         // HEARTS
Suit.values()                  // an array of all four, in the order written
Suit.values().length           // 4
s.ordinal()                    // 2: the position in the list, counting from 0
```

Each enum value exists exactly once, so there can never be two different `HEARTS` objects. So `==` is the right way to compare enums: "same value?" and "same object?" are the same question.

To step through the values, use `values()` and `ordinal()`. Here is the next suit, wrapping from the last back to the first:

```java
Suit next = Suit.values()[(s.ordinal() + 1) % 4];   // HEARTS -> SPADES, SPADES -> CLUBS
```

```quiz
What does this print?

~~~java
Suit a = Suit.HEARTS;
Suit b = Suit.values()[2];
System.out.println((a == b) + " " + Suit.SPADES.ordinal());
~~~

- [ ] `false 3` :: `values()[2]` is the third value, `HEARTS`, the same one as `a`. There is only one `HEARTS`, so `==` is `true`.
- [ ] `true 4` :: Positions count from 0: `CLUBS` is 0 and `SPADES`, the fourth, is 3.
- [x] `true 3`
- [ ] `true 2` :: `2` is the position of `HEARTS`. The question asks about `SPADES`, which is last.

> `values()` counts from 0, so `values()[2]` is `HEARTS`, the one and only `HEARTS`, so `a == b`. `SPADES` is the fourth value, position 3.
```

```code
mode: class
title: The opposite direction
hint: Use `values()` and `ordinal()` as in the `next` example, but move two places instead of one.
hint: There are 4 directions, so wrap with `% 4`, or use `Direction.values().length`.
hint: `return Direction.values()[(d.ordinal() + 2) % 4];`
`Direction` is written for you. Write `static Direction opposite(Direction d)` in `Compass`. It returns the direction that points the other way: `NORTH` and `SOUTH` are opposites, and so are `EAST` and `WEST`.

~~~starter
enum Direction { NORTH, EAST, SOUTH, WEST }

class Compass {
    static Direction opposite(Direction d) {
        return d;
    }
}
~~~
~~~check
Check.check("opposite(NORTH)", Direction.SOUTH, () -> Compass.opposite(Direction.NORTH));
Check.check("opposite(EAST)", Direction.WEST, () -> Compass.opposite(Direction.EAST));
Check.check("opposite(SOUTH)", Direction.NORTH, () -> Compass.opposite(Direction.SOUTH));
Check.check("opposite(WEST)", Direction.EAST, () -> Compass.opposite(Direction.WEST));
~~~
~~~solution
enum Direction { NORTH, EAST, SOUTH, WEST }

class Compass {
    static Direction opposite(Direction d) {
        return Direction.values()[(d.ordinal() + 2) % 4];
    }
}
~~~
```

## Step 5: Records

Writing a small class that only holds a few values takes a lot of code: fields, a constructor, observers, `equals`. A **record** writes all of that for you. You only list the fields.

```java
record Point(int x, int y) { }
```

That one line gives you:

- a constructor, `new Point(1, 2)`
- fields that are `private` and `final`, so a record never changes after it is made
- an observer for each field, named after it: `p.x()` and `p.y()`
- an `equals` that compares **all the fields**: two points with the same `x` and `y` are `.equals`
- a `toString` that prints the fields: `Point[x=1, y=2]`

```java
Point p = new Point(1, 2);
Point q = new Point(1, 2);
p.x()               // 1
p == q              // false: still two objects
p.equals(q)         // true: same fields
System.out.println(p);   // Point[x=1, y=2]
```

You may write methods inside the braces, just as in a class. Inside, the fields can be used by name (`x`), and the observers (`other.x()`) work on any point:

```java
record Point(int x, int y) {
    int sum() {
        return x + y;
    }
}
```

So for a record, `==` is still "same object?" but `.equals` is "same fields?". Use `.equals` to compare records, as you do for strings.

```quiz
What does this print?

~~~java
record Point(int x, int y) { }

Point p = new Point(1, 2);
Point q = new Point(1, 2);
System.out.println(p.equals(q) + " " + p);
~~~

- [ ] `false Point@1b6d3586` :: A record's `equals` compares the fields, which are equal. And `Point@1b6d3586` is how a plain class prints (lesson 1 of this unit); a record prints its fields instead.
- [ ] `true Point@1b6d3586` :: The `equals` part is right, but a record prints its fields instead of that code.
- [x] `true Point[x=1, y=2]`
- [ ] `false Point[x=1, y=2]` :: The printing is right, but `equals` on a record compares the fields. `1` and `2` match, so it is `true`.

> A record gives you `equals` by fields and a `toString` that shows them. Two separate objects with the same fields are `.equals`, and `println` prints `Point[x=1, y=2]`.
```

```code
mode: class
title: A Range record
hint: A record starts with the word `record`, then the name and the fields in parentheses: `record Range(int lo, int hi) { ... }`.
hint: Inside the braces write the two methods. `length()` is `hi - lo`. `contains(int n)` is true when `n` is at least `lo` and less than `hi`.
hint: `int length() { return hi - lo; }` and `boolean contains(int n) { return n >= lo && n < hi; }`
Write a record `Range` with two `int` fields, `lo` and `hi`, and two methods.

- `int length()` returns `hi - lo`.
- `boolean contains(int n)` is `true` when `n` is at least `lo` and less than `hi`.

For example, `new Range(2, 7).length()` is `5`, and `new Range(2, 7).contains(7)` is `false`.

~~~starter
// write the record Range here
~~~
~~~check
Check.check("new Range(2, 7).length()", 5, () -> new Range(2, 7).length());
Check.check("new Range(2, 7).lo() and hi()", "2 7", () -> { Range r = new Range(2, 7); return r.lo() + " " + r.hi(); });
Check.check("new Range(2, 7).contains(2)", true, () -> new Range(2, 7).contains(2));
Check.check("new Range(2, 7).contains(7)", false, () -> new Range(2, 7).contains(7));
Check.check("new Range(2, 7).contains(1)", false, () -> new Range(2, 7).contains(1));
Check.check("two Ranges with the same fields are equal", true, () -> new Range(1, 4).equals(new Range(1, 4)));
~~~
~~~solution
record Range(int lo, int hi) {
    int length() {
        return hi - lo;
    }

    boolean contains(int n) {
        return n >= lo && n < hi;
    }
}
~~~
```

## Step 6: Put it together

```quiz
What does this print?

~~~java
enum Color { RED, GREEN, BLUE }
record Pixel(int x, int y, Color color) { }

Pixel p = new Pixel(1, 2, Color.RED);
Pixel q = new Pixel(1, 2, Color.RED);
Pixel r = new Pixel(1, 2, Color.BLUE);
System.out.println((p == q) + " " + p.equals(q) + " " + p.equals(r) + " " + (p.color() == q.color()));
~~~

- [ ] `true true false true` :: `p` and `q` came from two `new` calls. `==` on records still asks "same object?", so `p == q` is `false`.
- [ ] `false false false true` :: `p` and `q` have all three fields equal, and a record's `equals` compares the fields, so `p.equals(q)` is `true`.
- [x] `false true false true`
- [ ] `false true true true` :: `p` and `r` differ in the `color` field. A record's `equals` compares every field, so `p.equals(r)` is `false`.

> `p == q` is `false`: two objects. `p.equals(q)` is `true`: every field matches. `p.equals(r)` is `false`, because the colors differ. `p.color() == q.color()` is `true`: both are the one and only `RED`.
```

```code
mode: class
title: Pixels
hint: `sameSpot` ignores the color. It compares this pixel's `x` and `y` with `other.x()` and `other.y()`, joined with `&&`, like `contains` in `Range`.
hint: `count` is a loop like `countLong` in Step 3: guard with `p != null` before calling `p.color()`. Colors are enum values, so compare them with `==`.
hint: `return x == other.x() && y == other.y();` in `sameSpot`, and in the loop of `count`: `if (p != null && p.color() == c) { n = n + 1; }`
`Color` and the header of the record `Pixel` are written for you. Write:

- In `Pixel`, a method `boolean sameSpot(Pixel other)` that is `true` when the two pixels have the same `x` and `y`, whatever their colors.
- In `Pixels`, `static int count(Pixel[] ps, Color c)`, which counts the pixels in `ps` that have color `c`. Some entries of `ps` may be `null`: skip them.

~~~starter
enum Color { RED, GREEN, BLUE }

record Pixel(int x, int y, Color color) {
    // write sameSpot here
}

class Pixels {
    static int count(Pixel[] ps, Color c) {
        return 0;
    }
}
~~~
~~~check
Pixel red = new Pixel(1, 2, Color.RED);
Pixel blue = new Pixel(1, 2, Color.BLUE);
Check.check("red.sameSpot(blue)", true, () -> red.sameSpot(blue));
Check.check("red.sameSpot(new Pixel(3, 2, RED))", false, () -> red.sameSpot(new Pixel(3, 2, Color.RED)));
Check.check("red.equals(blue)", false, () -> red.equals(blue));
Check.check("red.equals(new Pixel(1, 2, RED))", true, () -> red.equals(new Pixel(1, 2, Color.RED)));
Check.check("count of RED in {red, null, blue, red}", 2, () -> Pixels.count(new Pixel[]{red, null, blue, new Pixel(5, 5, Color.RED)}, Color.RED));
Check.check("count of GREEN in {red, blue}", 0, () -> Pixels.count(new Pixel[]{red, blue}, Color.GREEN));
Check.check("count in an empty array", 0, () -> Pixels.count(new Pixel[]{}, Color.RED));
~~~
~~~solution
enum Color { RED, GREEN, BLUE }

record Pixel(int x, int y, Color color) {
    boolean sameSpot(Pixel other) {
        return x == other.x() && y == other.y();
    }
}

class Pixels {
    static int count(Pixel[] ps, Color c) {
        int n = 0;
        for (Pixel p : ps) {
            if (p != null && p.color() == c) {
                n = n + 1;
            }
        }
        return n;
    }
}
~~~
```

## Recap

- A variable of a primitive type holds the value. A variable of any other type holds a **reference**. `b = a` copies the arrow, so both names reach one object. A method's parameter gets a copy of the arrow.
- On objects, `==` asks "same object?". A class with no `equals` of its own compares the same way. Module 2, ADTs and mutability, teaches how to write your own.
- `null` points at nothing. Calling a method on it throws a `NullPointerException`. Guard with `s != null && s.length() > 0`.
- An **enum** is a fixed list of values, and `==` is correct for it. `values()` lists them and `ordinal()` gives a position.
- A **record** gives you a constructor, accessors, `equals` by all fields, and a readable `toString`.
