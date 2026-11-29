# Representation exposure

By the end of this lesson you can find the three ways a class leaks its rep (a public field, keeping the caller's object, handing out your own object), and fix each one.

## Step 1: Private is not enough

An ADT makes a promise through its operations: "a `Poll` has these options, and they never change." That promise is only true if the **only** way to change the object is through its operations.

**Representation exposure** (rep exposure) happens when a client can change the rep without going through an operation. Then the client can break the promise, and the class can do nothing about it.

Many beginners think `private` fields prevent this. They don't. `private` only stops other code from writing the field's *name*. It does nothing about an object the class stored or handed out. Here is a `Poll` of voting options with every field private:

```java
class Poll {
    private final String[] options;
    Poll(String[] options) { this.options = options; }
    String option(int i) { return options[i]; }
}

String[] names = {"Cats", "Dogs"};
Poll p = new Poll(names);
names[0] = "Birds";                 // the client changes its own array...
System.out.println(p.option(0));    // ...and the poll changed too
```

The constructor kept the caller's array. Both `names` and `p.options` are arrows to one array:

```text
names ----------+
                +--->  ["Birds", "Dogs"]
p.options ------+
```

```quiz
A class has only `private final` fields. Can a client still change its rep without calling a mutator?

- [ ] No. A `private` field cannot be reached from outside the class. :: `private` blocks the field's name, not an object that the class stored from the caller or returned from a method.
- [ ] No, `final` makes it impossible to change. :: `final` fixes which object the field points to. The object itself (an array or a list) can still change.
- [x] Yes. A mutable object stored from the caller, or returned to it, is still shared.

> A `private final` field is an arrow that cannot move and cannot be named from outside. The object at the other end of the arrow can still be reached through some other arrow, such as the one the caller already holds.
```

## Step 2: Leak 1: keeping the caller's object

The first leak is in the **constructor** (or any method that takes a mutable object): the class stores the object it was given. The caller still holds an arrow to it, so the caller can change it later.

The fix is a **defensive copy**: store a copy of your own. Then there is one object for the client and a different one for you.

- For an array, `options.clone()` makes a new array with the same elements.
- For a list, `new ArrayList<>(list)` makes a new list with the same elements.

```java
Poll(String[] options) {
    this.options = options.clone();    // our own array; the caller's is separate
}
```

A copy is **shallow**: it copies the array's slots, not the objects inside. That is fine here, because `String` is immutable. If the elements were mutable, you would have to copy those too.

```code
title: Copy on the way in
mode: class
hint: The problem is `this.options = options;`. It stores the caller's array.
hint: Store a copy of the array instead. An array has a `clone()` method.
hint: `this.options = options.clone();`
`Poll` below stores the caller's array. Fix the constructor so a later change to the caller's array does not change the poll.

~~~starter
class Poll {
    private final String[] options;

    Poll(String[] options) {
        this.options = options;
    }

    String option(int i) {
        return options[i];
    }

    int count() {
        return options.length;
    }
}
~~~
~~~check
String[] in = {"Cats", "Dogs"};
Poll p = new Poll(in);
Check.check("count() right after the constructor", 2, () -> p.count());
Check.check("option(1) right after the constructor", "Dogs", () -> p.option(1));
in[0] = "Birds";
Check.check("option(0) after the caller changes its own array", "Cats", () -> p.option(0));
~~~
~~~solution
class Poll {
    private final String[] options;

    Poll(String[] options) {
        this.options = options.clone();
    }

    String option(int i) {
        return options[i];
    }

    int count() {
        return options.length;
    }
}
~~~
```

## Step 3: Leak 2: handing out your own object

The second leak is in a **getter**: it returns the field itself. The client now holds an arrow to the rep and can mutate it.

```java
class Basket {
    private final List<String> items = new ArrayList<>();
    void add(String item) { items.add(item); }
    List<String> items() { return items; }         // leak: hands out the rep
}

Basket b = new Basket();
b.items().add("anything");   // changes the basket without calling add
```

There are two ways to fix it. Both are the copies and views from the mutability lessons.

| Fix | Code | Cost |
| --- | --- | --- |
| **Copy** | `return new ArrayList<>(items);` | A new list on every call. The client may change its copy freely. It is a snapshot: it does not see later `add` calls. |
| **Read-only view** | `return Collections.unmodifiableList(items);` | No copying. The client cannot change it (`add` throws `UnsupportedOperationException`), but it does show later changes to the basket. |

```quiz
Here is a client, run against a `Basket` that has one item `"fig"`:

~~~java
List<String> got = b.items();
b.add("pear");
System.out.println(got.size());
~~~

What does it print if `items()` returns a copy, and what if it returns `Collections.unmodifiableList(items)`?

- [ ] `1` for both. :: A read-only view is a window onto the basket's own list, so it shows the later `add`.
- [ ] `2` for both. :: A copy is made at the moment of the call, so it does not contain `"pear"`.
- [x] `1` for the copy, `2` for the read-only view.
- [ ] `2` for the copy, `1` for the read-only view. :: It is the other way around: the copy is a snapshot, and the view is a live window.

> A copy is a snapshot, so it still has 1 item. An unmodifiable view looks at the basket's real list, so after `add("pear")` it shows 2. Pick the view when you want it cheap and always current, and the copy when the client needs its own list to change.
```

```code
title: Copy on the way out
mode: class
hint: `items()` returns the field itself. The client can call `add` on it.
hint: Return something the client cannot use to change `items`: either a copy or a read-only view.
hint: `return new ArrayList<>(items);` or `return Collections.unmodifiableList(items);`
Fix `items()` so a client cannot change the basket through the list it gets back.

~~~starter
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Basket {
    private final List<String> items = new ArrayList<>();

    void add(String item) {
        items.add(item);
    }

    List<String> items() {
        return items;
    }
}
~~~
~~~check
import java.util.ArrayList;
import java.util.List;

Basket b = new Basket();
b.add("fig");
b.add("kiwi");
List<String> got = b.items();
Check.check("items() right away", List.of("fig", "kiwi"), () -> new ArrayList<>(b.items()));
try {
    got.add("hack");
} catch (UnsupportedOperationException e) {
    // a read-only list refuses: that is fine
}
Check.check("items() after the client tries got.add(\"hack\")", List.of("fig", "kiwi"), () -> new ArrayList<>(b.items()));
b.add("pear");
Check.check("items() after the basket's own add", List.of("fig", "kiwi", "pear"), () -> new ArrayList<>(b.items()));
~~~
~~~solution
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Basket {
    private final List<String> items = new ArrayList<>();

    void add(String item) {
        items.add(item);
    }

    List<String> items() {
        return Collections.unmodifiableList(items);
    }
}
~~~
```

## Step 4: Leak 3: a public or changeable field

The third leak is the plainest: a field that clients can reach. A `public` field lets anyone assign to it. A non-`final` field is a field the class itself might reassign by mistake.

```java
class Range {
    public int low;
    public int high;
    Range(int low, int high) { this.low = low; this.high = high; }
}

Range r = new Range(1, 5);
r.low = 9;        // now low > high, and the Range cannot stop it
```

Say the promise of `Range` is "`low <= high`". The constructor can check that once. But with a public field, any client can break it afterwards, and no operation runs to stop it. Fixes:

- Make the fields `private`, so no one outside can write them.
- Make them `final` if the value never changes, so the class itself cannot change them either.
- Let clients read through an observer such as `low()`.

Fields of **primitive** or **immutable** types (`int`, `String`) are safe to return from a getter. The leaks in Steps 2 and 3 were about **mutable** objects.

```quiz
Each getter below returns a `private final` field as it is. Which ones leak the rep? Select all.

- [ ] `int low()`, where the field is an `int` :: The caller gets a copy of the number. Changing it cannot reach the field.
- [ ] `String name()`, where the field is a `String` :: A `String` can never change, so sharing it is safe.
- [x] `int[] bounds()`, where the field is an `int[]`
- [ ] `List<String> tags()`, where the constructor stored `List.copyOf(tags)` :: `List.copyOf` made a read-only list. A client who calls `add` on it gets an exception, and the field is untouched.

> Only the array leaks: the client gets an arrow to the same array and can write `bounds()[0] = 99`. A number is copied out, a `String` cannot change, and a read-only list refuses every change.
```

```code
title: A Range that cannot be broken
mode: class
hint: Declare the fields `private final int low;` and `private final int high;`.
hint: Before assigning, check `low > high` and throw `new IllegalArgumentException(...)` if it is true.
hint: Keep the observers `low()` and `high()`, which return the fields.
`Range` below has public fields, so a client can break `low <= high`. Fix it:

- both fields `private` and `final`
- the constructor throws `IllegalArgumentException` when `low > high`
- `low()` and `high()` still return the two numbers

~~~starter
class Range {
    public int low;
    public int high;

    Range(int low, int high) {
        this.low = low;
        this.high = high;
    }

    int low() {
        return low;
    }

    int high() {
        return high;
    }
}
~~~
~~~check
Range r = new Range(1, 5);
Check.check("low() of Range(1, 5)", 1, () -> r.low());
Check.check("high() of Range(1, 5)", 5, () -> r.high());
Check.check("new Range(5, 2) throws IllegalArgumentException", true, () -> {
    try {
        new Range(5, 2);
        return false;
    } catch (IllegalArgumentException e) {
        return true;
    }
});
Check.check("every field is private and final", true, () -> {
    for (java.lang.reflect.Field f : Range.class.getDeclaredFields()) {
        int m = f.getModifiers();
        if (!java.lang.reflect.Modifier.isPrivate(m) || !java.lang.reflect.Modifier.isFinal(m)) return false;
    }
    return true;
});
~~~
~~~solution
class Range {
    private final int low;
    private final int high;

    Range(int low, int high) {
        if (low > high) {
            throw new IllegalArgumentException("low > high");
        }
        this.low = low;
        this.high = high;
    }

    int low() {
        return low;
    }

    int high() {
        return high;
    }
}
~~~
```

## Step 5: Put it together: the Menu

A `Menu` is an immutable list of dish names with no dish twice. That sentence is the abstract value. The rep is whatever fields you pick, and it must not leak.

```quiz
Here are three lines of a `Menu` class. Which ones leak the rep? Select all.

~~~java
private final List<String> dishes;
public Menu(List<String> dishes) { this.dishes = dishes; }
public List<String> dishes() { return dishes; }
public boolean contains(String dish) { return dishes.contains(dish); }
~~~

- [x] The constructor, because it stores the caller's list.
- [x] `dishes()`, because it returns the stored list.
- [ ] `contains`, because it reads the field. :: Reading the field inside the class and returning a `boolean` leaks nothing. Only a mutable object reaching a client does.
- [ ] The field declaration, because it is a `List`. :: A `private final List` is fine, as long as the list never reaches a client.

> There are two arrows to leak: the one coming in (the constructor keeps the client's list) and the one going out (`dishes()` returns the stored list). Fix both, with a copy in the constructor and an unmodifiable list on the way out.
```

```code
title: Copy both ways
mode: class
hint: There are two leaks: the constructor keeps the caller's list, and `names()` returns the stored list.
hint: In the constructor, store `new ArrayList<>(names)`. In `names()`, return a copy or a read-only view.
hint: `this.names = new ArrayList<>(names);` and `return Collections.unmodifiableList(names);`
`Tags` is an immutable list of tags. It leaks twice. Fix both leaks.

~~~starter
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Tags {
    private final List<String> names;

    Tags(List<String> names) {
        this.names = names;
    }

    List<String> names() {
        return names;
    }
}
~~~
~~~check
import java.util.ArrayList;
import java.util.List;

List<String> in = new ArrayList<>(List.of("red", "blue"));
Tags t = new Tags(in);
in.add("green");
Check.check("names() after the caller adds to its own list", List.of("red", "blue"), () -> new ArrayList<>(t.names()));
try {
    t.names().add("hack");
} catch (UnsupportedOperationException e) {
    // a read-only list refuses: that is fine
}
Check.check("names() after a client tries names().add(\"hack\")", List.of("red", "blue"), () -> new ArrayList<>(t.names()));
~~~
~~~solution
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Tags {
    private final List<String> names;

    Tags(List<String> names) {
        this.names = new ArrayList<>(names);
    }

    List<String> names() {
        return Collections.unmodifiableList(names);
    }
}
~~~
```

Now write `Menu` in the exercise below. The abstract value is the first time each name appears, in order, so `new Menu(List.of("soup", "tea", "soup"))` is the menu `soup, tea`. It has a producer too: `with(dish)` returns a new menu with one more dish and leaves this one alone. The grading tests change the list they passed in, and try to add to the list `dishes()` returns, so every leak you left in will show up.

```exercise
title: A menu the client cannot break
file: src/main/java/practice/adts/Menu.java
smoke: practice.adts.MenuSmokeTest
grade: practice.adts.MenuGradeTest
solution: solutions/Menu.java
```

## Recap

- **Rep exposure**: a client can change the rep without calling an operation. `private` fields do not prevent it.
- **Leak 1**: the constructor stores the caller's mutable object. Fix: copy it on the way in.
- **Leak 2**: a getter returns the field. Fix: return a copy (a snapshot) or a read-only view (cheap, always current).
- **Leak 3**: a public or non-`final` field. Fix: `private final`, and read it through an observer.
- Fields of immutable types (`int`, `String`) are safe to hand out. Mutable ones need a copy in both directions.
