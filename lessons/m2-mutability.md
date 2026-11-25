# Mutability and aliasing

Some objects can change after they are created (a `List` you can `add` to). Others never change (a `String`). When two variables point at the same changeable object, a change made through one shows up through the other, often in code that never asked for it. This lesson is about seeing that coming, and about writing classes that cannot be broken that way.

**By the end of this lesson you can:**

- draw what a variable actually holds: a value, or a reference to an object
- tell mutable from immutable types, and reassignment from mutation
- spot aliasing and predict what every variable sees after a change
- explain what `final` does and does not protect
- find and fix representation exposure with defensive copies

```video
-5NC5_sI-vQ | Java is always pass by value · Coding with John · 5 min
Bj9Mx_Lx3q4 | Strings are immutable · Coding with John · 7 min
r9CMJZ4T__8 | The final keyword · Coding with John · 10 min
```

## 1. What a variable holds

A variable of a **primitive** type (`int`, `double`, `boolean`, ...) holds the value itself. A variable of an **object** type holds a **reference**: an arrow to an object that lives somewhere else in memory.

```java
int a = 5;
int b = a;          // b gets its own copy of 5
b = 6;              // a is still 5

List<String> x = new ArrayList<>();
List<String> y = x; // y gets a copy of the ARROW. Both point at the same list.
y.add("hi");        // x.size() is now 1
```

Picture it like this:

```text
a: 5        b: 6

x ──┐
    ├──▶ [ "hi" ]     one list, two arrows
y ──┘
```

The same rule applies to method calls. Java always copies what the variable holds. For an object, that is the arrow. So a method can change the object you passed in, but cannot make your variable point somewhere else:

```java
static void addOne(List<String> list) { list.add("one"); }      // changes YOUR list
static void replace(List<String> list) { list = new ArrayList<>(); } // only moves its own copy of the arrow

List<String> mine = new ArrayList<>();
addOne(mine);    // mine is ["one"]
replace(mine);   // mine is still ["one"]
```

```quiz
After these lines, what is `mine`?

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
> `list.add("a")` follows the arrow to your list. Then `list = new ArrayList<>()` points the method's copy of the arrow at a brand-new list, and `"b"` goes into that one, which is thrown away when the method ends. Your variable still points at the original list, which holds only `"a"`.
```

## 2. Mutable and immutable types

A type is **mutable** if its objects can change after they are created. It is **immutable** if they never can.

| Immutable | Mutable |
| --- | --- |
| `String`, `Integer`, `List.of(...)`, records with immutable fields | `StringBuilder`, `ArrayList`, `HashMap`, arrays |

With an immutable type, every "change" actually makes a new object. Here is the example from the lecture:

```java
String a = "foo";
a = a.concat("bar");     // a new string "foobar". a now points at it.
String b = a;
b = b.concat("baz");     // another new string. a is still "foobar".

StringBuilder sb = new StringBuilder("foo");
sb.append("bar");        // changes the object itself: "foobar"
StringBuilder tb = sb;   // alias
tb.append("baz");        // changes the same object: sb is "foobarbaz" too
```

Two different things can happen to a variable, and you need to keep them apart:

- **Reassignment**: the variable points at a different object (`a = ...`). Nothing else is affected.
- **Mutation**: the object itself changes (`sb.append(...)`). Everyone pointing at it sees the change.

A common trap: calling a method on an immutable object and ignoring the result.

```java
String label = "R4";
label.toLowerCase();      // makes "r4" and throws it away. label is still "R4".
label = label.toLowerCase();  // this is what you meant
```

```quiz
After the lecture example above, what are `a` and `sb`? Type them as `a, sb`.
= foobar, foobarbaz
= foobar,foobarbaz
> `b.concat("baz")` made a new string and moved only `b` to it, so `a` stays `"foobar"`. `tb` and `sb` point at the same `StringBuilder`, and `append` changes that object, so `sb` sees `"baz"` too.
```

**Why have both?** Immutable objects are safe to share: nobody can change them under you. But every change makes a copy. Building a long string with `+` in a loop makes a new string each time. A `StringBuilder` changes one object in place and only makes a `String` when you call `toString()`.

## 3. Aliasing

Two references to the same object are **aliases**. Aliasing a mutable object means a change through one alias is seen through all of them, even by code that never asked for it.

A departure board and a display share a list of routes:

```java
List<String> feed = new ArrayList<>(List.of("R4", "99"));
List<String> display = feed;
display.add("14");
```

```quiz
After the three lines above, what does `feed` contain?
= [R4, 99, 14]
= R4, 99, 14
> `display = feed` copies the reference, not the list. `add` mutates that one list, so both variables see 14. If you said `[R4, 99]`, you treated `=` as a copy of the elements.
```

Aliasing an **immutable** object is harmless: nobody can change it, so nobody can be surprised.

## 4. final is not frozen

`final` on a variable means the variable can never be **reassigned**. It says nothing about whether the object it points at can change.

```java
final int x = 10;              // x is 10 forever: the value is stored directly
final List<String> routes = new ArrayList<>();
routes.add("R4");              // legal. The list object changed.
// routes = new ArrayList<>(); // does not compile. The arrow cannot move.
```

So `final` + an immutable type (like `final String s`) really is fixed. `final` + a mutable type only fixes which object you point at.

```quiz
What is true of this fragment?

~~~java
final List<String> routes = new ArrayList<>();
routes.add("R4");
~~~
- [x] It compiles, and `routes` contains `R4`
- [ ] It does not compile, because a `final` list cannot change
- [ ] It compiles, and `routes` is empty, because `final` ignored the `add`
> `final` blocks `routes = somethingElse`. It does not block `add`, which mutates the `ArrayList`. Thinking of `final` as a snapshot is the mistake.
```

## 5. Making a copy

To stop sharing, copy the elements into a new object:

```java
List<String> feed = new ArrayList<>(List.of("R4"));

List<String> a = new ArrayList<>(feed);              // new, modifiable copy
List<String> b = List.copyOf(feed);                  // new, unmodifiable copy
List<String> c = Collections.unmodifiableList(feed); // NOT a copy: a read-only VIEW of feed

feed.add("99");
// a is [R4], b is [R4], but c is [R4, 99]: it shows feed's changes
// b.add("x") and c.add("x") both throw UnsupportedOperationException
```

`unmodifiableList` stops *you* from changing the list through `c`, but whoever holds `feed` can still change it, and you will see it.

```quiz
`feed` is a modifiable list `[R4]`. After the lines below, which variables contain `99`? Select all.

~~~java
List<String> a = feed;
List<String> b = List.copyOf(feed);
List<String> c = Collections.unmodifiableList(feed);
List<String> d = new ArrayList<>(feed);
feed.add("99");
~~~
- [x] `a`
- [ ] `b`
- [x] `c`
- [ ] `d`
> `a` is an alias, and `c` is a read-only view of the same list, so both see the change. `b` and `d` are real copies made before the `add`.
```

## 6. Representation exposure: the Transaction story

This example is from the lecture. It shows every way a class can leak its insides, one fix at a time.

**Step 1.** We want an immutable `Transaction`:

```java
public class Transaction {
    public int amount;
    public Calendar date;
    public Transaction(int amount, Calendar date) {
        this.amount = amount;
        this.date = date;
    }
}
```

Public fields: any client can write `t.amount += 10`. Fix: make the fields `private final` and add getters.

**Step 2.** Now it looks immutable:

```java
public class Transaction {
    private final int amount;
    private final Calendar date;
    public Transaction(int amount, Calendar date) { this.amount = amount; this.date = date; }
    public int getAmount() { return amount; }
    public Calendar getDate() { return date; }
}
```

But a client writes this:

```java
/** @return a transaction of the same amount as t, one month later */
static Transaction makeNextPayment(Transaction t) {
    Calendar d = t.getDate();
    d.add(Calendar.MONTH, 1);
    return new Transaction(t.getAmount(), d);
}
```

`Calendar` is mutable, and `getDate()` returned the transaction's own `Calendar`. `d.add(...)` changes `t`'s date. The "immutable" `t` just moved a month. Fix: return a copy, `return (Calendar) date.clone();`.

**Step 3.** Still broken:

```java
/** @return 12 monthly payments of the same amount */
static List<Transaction> makeYearOfPayments(int amount) {
    List<Transaction> list = new ArrayList<>();
    Calendar date = new GregorianCalendar();
    for (int i = 0; i < 12; i++) {
        list.add(new Transaction(amount, date));
        date.add(Calendar.MONTH, 1);
    }
    return list;
}
```

The constructor stored the caller's `Calendar`. All 12 transactions share one `date` object, and every `date.add` moves all of them. They all end up with the same date, 12 months out. Fix: copy in the constructor too.

**Final version:**

```java
public Transaction(int amount, Calendar date) {
    this.amount = amount;
    this.date = (Calendar) date.clone();   // copy on the way IN
}
public Calendar getDate() {
    return (Calendar) date.clone();        // copy on the way OUT
}
```

That is a **defensive copy**. The rule: **a mutable field needs a copy in both directions**, when it comes in through a constructor or setter and when it goes out through a getter. Even better: store an immutable type (`java.time.LocalDate`) and there is nothing to copy at all.

This whole problem is called **representation exposure**: a client can change an object's internal state without calling its methods. `private` does not prevent it. `private` only stops other code from writing the field's *name*. It does nothing about a reference you handed out.

```quiz
In Step 3 (`makeYearOfPayments` with the Step 2 class), what is wrong with the 12 transactions?
- [ ] Nothing. Each one is created with `new`, so each has its own date.
- [x] They all share one `Calendar`, so they all end up with the same date.
- [ ] Only the last one has the right date. The others have no date.
> `new Transaction(...)` makes 12 transaction objects, but each one stores the same `Calendar` reference it was given. There is only one `Calendar`. After the loop, it has moved 12 months, and every transaction reports that date.
```

```quiz
A class promises that its list of titles never changes unless you call its methods. Which constructors expose the representation? Select all.

~~~java
// A
this.titles = titles;

// B
this.titles = List.copyOf(titles);

// C
this.titles = new ArrayList<>(titles);

// D
this.titles = Collections.unmodifiableList(titles);
~~~
- [x] A
- [ ] B
- [ ] C
- [x] D
> A stores the caller's reference, so a later `titles.add` by the caller changes the object. D looks safe but is only a view of the caller's list: the caller can still change it underneath. B and C copy the elements into a list the caller does not hold. C is modifiable, but only through the object's own field, which no client can reach.
```

```quiz
The constructor makes a copy. The getter is `public List<String> titles() { return titles; }`, where the field is an `ArrayList`. Is there representation exposure?
- [x] Yes. A client can call `titles().add(...)` and change the object.
- [ ] No. The constructor already made a copy.
- [ ] No. The field is private.
> Copying on the way in is only half the job. The getter hands out the object's own list. Return `List.copyOf(titles)` or `Collections.unmodifiableList(titles)` (a view is fine here, because only this object can change the underlying list).
```

## Recap

- Primitive variables hold values. Object variables hold references (arrows). `=` copies whatever the variable holds.
- **Mutable** objects can change; **immutable** ones never do. Immutable "changes" return a new object, so use the result.
- **Reassignment** moves an arrow. **Mutation** changes the object, and every alias sees it.
- `final` stops reassignment, not mutation.
- `new ArrayList<>(x)` and `List.copyOf(x)` copy. `Collections.unmodifiableList(x)` is only a view.
- **Representation exposure**: a client can change your object's insides without calling its methods. Fix it with defensive copies on the way in and on the way out, or by using immutable types.

## Your turn

`BorrowLog` must keep its own copy of the titles, return a list the caller cannot add to, and `plus` must return a new log without changing the old one.

```exercise
title: A log that does not share its list
file: src/main/java/practice/adts/BorrowLog.java
smoke: practice.adts.BorrowLogSmokeTest
grade: practice.adts.BorrowLogGradeTest
solution: solutions/BorrowLog.java
```
