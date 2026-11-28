# Private fields, this, and choosing fields

```video
ETLHbHenW44 | The this keyword · Coding with John · 8 min
```

By the end of this lesson you can hide a class's fields behind `private`, use `this` and `final` in a constructor, write methods that take another object of the same class, and choose fields that cannot disagree with each other.

## Step 1: private fields

In lesson 1 of this unit, anyone could write `a.width = 4`. That is risky. Suppose a `Lamp` class promises "brightness is never above 100". If any code can set the field `brightness` directly, the class cannot keep its promise.

Java lets you restrict who can use a field or method with an **access modifier**, a word placed first on the line:

- `private`: only code inside the same class can use it.
- `public`: any code can use it.

In lesson 1 we wrote neither. That gives a middle setting: code in the same **package** (a named group of classes) may use it. Lesson 3 of this unit, `static`, constants and packages, explains packages. All the code in one box on this site is in one package, which is why lesson 1's open fields worked like `public` ones. From now on, mark fields `private` and the constructors and methods you want others to call `public`.

```java
class Counter {
    private int count;                   // only Counter's own code can touch this

    public Counter() {
        count = 0;
    }

    public void increment() {
        count = count + 1;
    }

    public int getCount() {              // an observer: lets others read the field
        return count;
    }
}
```

```java
Counter c = new Counter();
c.increment();
System.out.println(c.getCount());        // 1
c.count = 99;                            // compile error: count is private
```

Code outside the class must go through the public methods. That is how a class keeps its promises: every change to `count` happens inside code the class author wrote. `getCount` is an **observer**, as in lesson 1: it reports something and changes nothing. By convention, an observer that returns a field is named `get` plus the field's name.

```quiz
`Account` has `private int balance;`, a `public int getBalance()` and a `public void deposit(int n)`. Code in a different class has `Account a = new Account();`. Which lines compile? Select all.

- [ ] `a.balance = 50;` :: `balance` is `private`, so code outside `Account` cannot write it.
- [x] `a.deposit(50);`
- [ ] `int x = a.balance;` :: `private` blocks reading too, not only writing. Use `a.getBalance()`.
- [x] `int y = a.getBalance();`

> `private` means "only code inside `Account`". The two `public` methods are the only way in, so outside code can read the balance and add to it, but never set it to any number it likes.
```

```code
mode: class
title: A lamp that keeps its promise
hint: Start by putting `private` in front of the field.
hint: In `brighten`, add `by` first, then check whether `brightness` is now above 100, and set it back to 100 if so.
hint: `if (brightness > 100) { brightness = 100; }`, or in one line `brightness = Math.min(100, brightness + by);`
A `Lamp` starts at brightness `0`. `brighten(by)` adds `by` to the brightness, but the brightness must never go above `100`. The class below works for small amounts only, and its field is open to everyone. Make the field `private` and make `brighten` keep the promise. Add `public` to the methods too.

For example, after `brighten(80)` twice, `getBrightness()` is `100`.

~~~starter
class Lamp {
    int brightness;

    void brighten(int by) {
        brightness = brightness + by;
    }

    int getBrightness() {
        return brightness;
    }
}
~~~
~~~check
Check.check("new Lamp().getBrightness()", 0, () -> new Lamp().getBrightness());
Check.check("brighten(30), getBrightness()", 30, () -> { Lamp l = new Lamp(); l.brighten(30); return l.getBrightness(); });
Check.check("brighten(80) twice, getBrightness()", 100, () -> { Lamp l = new Lamp(); l.brighten(80); l.brighten(80); return l.getBrightness(); });
Check.check("brighten(100), getBrightness()", 100, () -> { Lamp l = new Lamp(); l.brighten(100); return l.getBrightness(); });
Check.check("the field brightness is private", true, () -> { try { return java.lang.reflect.Modifier.isPrivate(Lamp.class.getDeclaredField("brightness").getModifiers()); } catch (Exception e) { return false; } });
~~~
~~~solution
class Lamp {
    private int brightness;

    public void brighten(int by) {
        brightness = brightness + by;
        if (brightness > 100) {
            brightness = 100;
        }
    }

    public int getBrightness() {
        return brightness;
    }
}
~~~
```

## Step 2: this and final

Constructors often take parameters with the same names as the fields. That is natural, but it causes a trap. When a parameter and a field share a name, the name means the **parameter** inside that method. To reach the field, write `this.` in front. **`this`** is the object whose method or constructor is running right now.

```java
class Seat {
    private int row;

    public Seat(int row) {
        this.row = row;        // field on the left, parameter on the right
    }
}
```

If you forget `this.`, Java does not complain:

```java
public Seat(int row) {
    row = row;                 // parameter assigned to itself; the field stays 0
}
```

That is a silent bug: `new Seat(12)` has `row` `0`. The keyword **`final`** turns it into a loud one. A `final` field may be assigned exactly once, in the constructor, and never again. If a constructor finishes without assigning a `final` field, the program does not compile. A `final` field also tells the reader that the value never changes.

```java
private final int row;         // set once in the constructor, then fixed
```

```quiz
What does each class do when it is compiled and `new A(7)` or `new B(7)` runs?

~~~java
class A {
    private int number;
    public A(int number) { number = number; }
    public int get() { return number; }
}

class B {
    private final int number;
    public B(int number) { number = number; }
    public int get() { return number; }
}
~~~

- [ ] `A` gives `get()` equal to `7`, and `B` does too :: Inside the constructor, `number` means the parameter. `number = number` copies the parameter onto itself, and the field is never set.
- [x] `A` compiles and `get()` is `0`; `B` does not compile
- [ ] Both do not compile :: `A`'s line is legal Java. It assigns the parameter to itself, which is useless but allowed.
- [ ] `A` does not compile; `B` compiles and `get()` is `0` :: It is the other way round. `final` is what makes the compiler notice that the field was never set.

> In both constructors, `number` is the parameter, so the field is never assigned. In `A` that is silent, and the field keeps its default `0`. In `B`, `final` makes Java insist the field is assigned, so the mistake is caught at compile time. Writing `this.number = number` fixes both.
```

```code
mode: class
title: Fix the constructor
hint: Inside the constructor, `row` means the parameter, so `row = row;` copies the parameter onto itself. The field needs `this.` in front of it on the left side.
hint: `final` goes after `private` on each field line. Once both fields are `final`, Java refuses to compile until the constructor really sets them, so it tells you if one is still missing.
hint: `this.row = row;` and `this.number = number;` in the constructor, and `private final int row;` and `private final int number;` for the fields.
This `Seat` has two bugs: the constructor never sets the fields, and the fields could be changed later. Fix the constructor with `this`, and mark both fields `final`.

For example, `new Seat(12, 7).getRow()` should be `12`.

~~~starter
class Seat {
    private int row;
    private int number;

    public Seat(int row, int number) {
        row = row;
        number = number;
    }

    public int getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }
}
~~~
~~~check
Check.check("new Seat(12, 7): row and number", "12 7", () -> { Seat s = new Seat(12, 7); return s.getRow() + " " + s.getNumber(); });
Check.check("another Seat keeps its own values", "3 4", () -> { Seat s1 = new Seat(1, 2); Seat s2 = new Seat(3, 4); return s2.getRow() + " " + s2.getNumber(); });
Check.check("row and number are final", true, () -> { try { return java.lang.reflect.Modifier.isFinal(Seat.class.getDeclaredField("row").getModifiers()) && java.lang.reflect.Modifier.isFinal(Seat.class.getDeclaredField("number").getModifiers()); } catch (Exception e) { return false; } });
~~~
~~~solution
class Seat {
    private final int row;
    private final int number;

    public Seat(int row, int number) {
        this.row = row;
        this.number = number;
    }

    public int getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }
}
~~~
```

## Step 3: Methods that take another object

A method can take another object of the same class as a parameter. There is one thing to know: `private` means private to the **class**, not to one object. So inside `Money`, the code may read the private field of any `Money`, not only its own.

```java
class Money {
    private final int cents;

    public Money(int cents) {
        this.cents = cents;
    }

    public int getCents() {
        return cents;
    }

    public Money plus(Money other) {                 // instance method
        return new Money(this.cents + other.cents);
    }

    public static Money larger(Money a, Money b) {   // static method
        if (a.cents >= b.cents) {
            return a;
        }
        return b;
    }
}
```

```java
Money x = new Money(250);
Money y = new Money(100);
x.plus(y).getCents();       // 350
Money.larger(x, y);         // the very object x
```

In `x.plus(y)`, `this` is `x` (the object before the dot) and `other` is `y`. You can write `cents` or `this.cents` for the first one, and you must write `other.cents` for the second.

`larger` is `static`. A static method belongs to the class, not to one object, so it has no `this`: both objects have to come in as parameters. You call it on the class name, like `Math.max`. Lesson 3 of this unit, `static`, constants and packages, explains `static` fully.

```quiz
What does this print?

~~~java
class Money {
    private final int cents;
    public Money(int cents) { this.cents = cents; }
    public boolean isMoreThan(Money other) {
        return this.cents > other.cents;
    }
}

Money a = new Money(300);
Money b = new Money(500);
System.out.println(a.isMoreThan(b) + " " + b.isMoreThan(a));
~~~

- [ ] `true false` :: That would be right if `this` were the argument. `this` is the object before the dot, so in `a.isMoreThan(b)` it is `a`, and `300 > 500` is `false`.
- [x] `false true`
- [ ] `false false` :: The second call has `this` equal to `b`, so it asks `500 > 300`, which is `true`.
- [ ] `true true` :: Each call compares two different numbers, so the two answers cannot both be `true`.

> In `a.isMoreThan(b)`, `this` is `a` and `other` is `b`, so it asks `300 > 500`: `false`. In `b.isMoreThan(a)`, `this` is `b`: `500 > 300` is `true`.
```

```code
mode: class
title: Difference of lengths
hint: This is an instance method like `plus`: use `this.meters` and `other.meters`.
hint: The difference could be negative. `Math.max(0, ...)` keeps it at 0 or more.
hint: `return new Length(Math.max(0, this.meters - other.meters));`
Add `public Length minus(Length other)` to `Length`. It returns a new `Length` of `this` minus `other`, but never less than `0`. Neither original object may change.

For example, a `Length` of `5.0` `minus` a `Length` of `2.0` is `3.0`. A `Length` of `2.0` `minus` `5.0` is `0.0`.

~~~starter
class Length {
    private final double meters;

    public Length(double meters) {
        this.meters = meters;
    }

    public double getMeters() {
        return meters;
    }
}
~~~
~~~check
Check.check("5.0 minus 2.0", 3.0, () -> new Length(5).minus(new Length(2)).getMeters());
Check.check("2.0 minus 5.0 (never below 0)", 0.0, () -> new Length(2).minus(new Length(5)).getMeters());
Check.check("1.5 minus 1.5", 0.0, () -> new Length(1.5).minus(new Length(1.5)).getMeters());
Check.check("this and other after minus", "5.0 2.0", () -> { Length p = new Length(5); Length q = new Length(2); p.minus(q); return p.getMeters() + " " + q.getMeters(); });
~~~
~~~solution
class Length {
    private final double meters;

    public Length(double meters) {
        this.meters = meters;
    }

    public double getMeters() {
        return meters;
    }

    public Length minus(Length other) {
        return new Length(Math.max(0, this.meters - other.meters));
    }
}
~~~
```

Now the same idea as a `static` method. There is no `this`, so both lengths come in as parameters.

```code
mode: class
title: The shorter of two
hint: A `static` method has no `this`. Use `a.meters` and `b.meters`.
hint: Compare them with `<`, and `return` one of the two parameters.
hint: `if (a.meters <= b.meters) { return a; }` then `return b;`
Add `public static Length shorter(Length a, Length b)` to `Length`. It returns whichever of the two is shorter. Return the very object that was passed in, not a new one. If they are equal, return `a`.

~~~starter
class Length {
    private final double meters;

    public Length(double meters) {
        this.meters = meters;
    }

    public double getMeters() {
        return meters;
    }

    public static Length shorter(Length a, Length b) {
        return null;
    }
}
~~~
~~~check
Check.check("shorter(2.0, 5.0) is the first object", true, () -> { Length p = new Length(2); Length q = new Length(5); return Length.shorter(p, q) == p; });
Check.check("shorter(5.0, 2.0) is the second object", true, () -> { Length p = new Length(5); Length q = new Length(2); return Length.shorter(p, q) == q; });
Check.check("shorter(3.0, 3.0) is the first object", true, () -> { Length p = new Length(3); Length q = new Length(3); return Length.shorter(p, q) == p; });
~~~
~~~solution
class Length {
    private final double meters;

    public Length(double meters) {
        this.meters = meters;
    }

    public double getMeters() {
        return meters;
    }

    public static Length shorter(Length a, Length b) {
        if (a.meters <= b.meters) {
            return a;
        }
        return b;
    }
}
~~~
```

## Step 4: Choosing fields

Which fields should a class have? You have a choice, and a bad choice causes trouble later. Two tests help.

**Sufficient:** the fields must hold everything that every method needs. If `Rectangle` stores `private int width`, it cannot hold a width of `2.5`, so a method that must return `2.5` cannot work. No amount of clever code fixes missing information.

**Coherent:** fields that depend on each other must always agree. Suppose a `Square` stores `side` and also `perimeter`, which is always `4 * side`:

```java
class Square {
    private int side;
    private int perimeter;                 // always 4 * side... until a method forgets

    public Square(int side) {
        this.side = side;
        this.perimeter = 4 * side;
    }

    public void grow(int by) {
        side = side + by;                  // perimeter is now out of date
    }

    public int getPerimeter() {
        return perimeter;
    }
}
```

After `grow`, `perimeter` still holds the old number. The two fields disagree, and every method added later has to remember to fix both. The simplest cure: **do not store what you can work out**. Keep only `side`, and let `getPerimeter()` return `4 * side` each time.

```quiz
A `Clock` class must answer `hours()` (0 to 23), `minutes()` (0 to 59) and `seconds()` (0 to 59). Which choices of fields are sufficient? Select all.

- [ ] `private int hours;` and `private int minutes;` :: The seconds are not stored anywhere, so `seconds()` has nothing to answer from.
- [x] `private int totalSeconds;` (from 0 to 86399)
- [x] `private int hours;`, `private int minutes;` and `private int seconds;`
- [ ] `private int minutes;` and `private int seconds;` :: The hours are lost. With only minutes and seconds, `hours()` cannot be answered.

> Sufficient means every method can be answered from the fields. `totalSeconds` works because hours, minutes and seconds can all be worked out from it: `totalSeconds / 3600`, and so on. Dropping any one of the three units loses information that cannot be rebuilt.
```

```quiz
What does this print?

~~~java
class Circle {
    private double radius;
    private double diameter;     // always 2 * radius

    public Circle(double radius) { this.radius = radius; this.diameter = 2 * radius; }
    public void setRadius(double r) { radius = r; }
    public double getRadius() { return radius; }
    public double getDiameter() { return diameter; }
}

Circle c = new Circle(3);
c.setRadius(5);
System.out.println(c.getRadius() + " " + c.getDiameter());
~~~

- [ ] `5.0 10.0` :: That is what the author wanted, but `setRadius` changes only `radius`. Nothing updates `diameter`.
- [x] `5.0 6.0`
- [ ] `3.0 6.0` :: `setRadius(5)` does change `radius`. It is `diameter` that is left behind.
- [ ] `5.0 5.0` :: The two fields are separate variables. Setting `radius` does not copy it into `diameter`.

> `setRadius` updates `radius` and forgets `diameter`, which stays at `6.0`. The fields are no longer coherent: the diameter is not twice the radius. The cure is to store only `radius` and compute the diameter in `getDiameter()`.
```

```code
mode: class
title: Make the fields coherent
hint: Run the checks and see which one fails. After `grow`, which number is out of date?
hint: The field `perimeter` can be worked out from `side`, so remove it.
hint: Delete the `perimeter` field and its line in the constructor. Make `getPerimeter()` return `4 * side`.
This `Square` goes out of date after `grow`. Make it coherent. Keep the public methods as they are.

For example, `new Square(3)` grown by `2` has a side of `5` and a perimeter of `20`.

~~~starter
class Square {
    private int side;
    private int perimeter;

    public Square(int side) {
        this.side = side;
        this.perimeter = 4 * side;
    }

    public void grow(int by) {
        side = side + by;
    }

    public int getSide() {
        return side;
    }

    public int getPerimeter() {
        return perimeter;
    }
}
~~~
~~~check
Check.check("new Square(3): side and perimeter", "3 12", () -> { Square s = new Square(3); return s.getSide() + " " + s.getPerimeter(); });
Check.check("new Square(3) after grow(2): side and perimeter", "5 20", () -> { Square s = new Square(3); s.grow(2); return s.getSide() + " " + s.getPerimeter(); });
Check.check("after grow(1) twice: perimeter", 24, () -> { Square s = new Square(4); s.grow(1); s.grow(1); return s.getPerimeter(); });
~~~
~~~solution
class Square {
    private int side;

    public Square(int side) {
        this.side = side;
    }

    public void grow(int by) {
        side = side + by;
    }

    public int getSide() {
        return side;
    }

    public int getPerimeter() {
        return 4 * side;
    }
}
~~~
```

## Step 5: Put it together

Write a class that uses `private`, `this`, `final`, an observer, and a method that takes another object. Choose its fields so they cannot go stale. You build it in two parts: first the fields and the simple methods, then the two methods that can fail.

```quiz
What does this print?

~~~java
class Jar {
    private int coins;
    private boolean empty;

    public Jar() { coins = 0; empty = true; }
    public void add(int n) { coins = coins + n; }
    public boolean isEmpty() { return empty; }
}

Jar j = new Jar();
j.add(3);
System.out.println(j.isEmpty());
~~~

- [ ] `false` :: That is the right answer for a jar holding 3 coins, but `add` never updates the field `empty`.
- [x] `true`
- [ ] It does not compile :: Every line is legal Java. The problem is in the logic, not in the syntax.

> `add` changes `coins` but not `empty`, so the jar holds 3 coins and says it is empty. `empty` can be worked out from `coins`, so it should not be a field: `isEmpty()` should return `coins == 0`.
```

```code
mode: class
title: BankAccount, part 1
hint: Two fields: `private final String owner;` and `private int balance;`. Do not add a field for "is it empty?": the `Jar` quiz above shows how that one goes stale.
hint: The constructor needs `this.owner = owner;`, because the parameter has the same name as the field. `balance` starts at `0` by default. `deposit` adds `amount` to `balance`.
hint: `isEmpty()` can return a comparison directly, like `isEven` in lesson 3 of Unit 1: `return balance == 0;`
Write a class `BankAccount`:

- A `private final String owner` and a `private int balance`. The balance starts at `0`. Use only these two fields.
- A constructor `BankAccount(String owner)`.
- `String getOwner()` and `int getBalance()`.
- `void deposit(int amount)` adds `amount`. You may assume it is more than 0.
- `boolean isEmpty()`: `true` when the balance is `0`.

Make the constructor and every method `public`.

~~~starter
class BankAccount {
}
~~~
~~~check
Check.check("new BankAccount(\"Ana\"): owner and balance", "Ana 0", () -> { BankAccount b = new BankAccount("Ana"); return b.getOwner() + " " + b.getBalance(); });
Check.check("new account isEmpty()", true, () -> new BankAccount("Ana").isEmpty());
Check.check("deposit(50): balance and isEmpty()", "50 false", () -> { BankAccount b = new BankAccount("Ana"); b.deposit(50); return b.getBalance() + " " + b.isEmpty(); });
Check.check("deposit(5) twice: balance", 10, () -> { BankAccount b = new BankAccount("Ana"); b.deposit(5); b.deposit(5); return b.getBalance(); });
Check.check("owner and balance are private, owner is final", true, () -> { try { Class<?> c = BankAccount.class; return java.lang.reflect.Modifier.isPrivate(c.getDeclaredField("owner").getModifiers()) && java.lang.reflect.Modifier.isFinal(c.getDeclaredField("owner").getModifiers()) && java.lang.reflect.Modifier.isPrivate(c.getDeclaredField("balance").getModifiers()); } catch (Exception e) { return false; } });
~~~
~~~solution
class BankAccount {
    private final String owner;
    private int balance;

    public BankAccount(String owner) {
        this.owner = owner;
        this.balance = 0;
    }

    public String getOwner() {
        return owner;
    }

    public int getBalance() {
        return balance;
    }

    public void deposit(int amount) {
        balance = balance + amount;
    }

    public boolean isEmpty() {
        return balance == 0;
    }
}
~~~
```

Now the two methods that can fail. Each one first checks whether there is enough money, and changes nothing if there is not.

```code
mode: class
title: BankAccount, part 2
hint: In `withdraw`, test `amount > balance` first. If it is true, `return false;` before touching `balance`.
hint: `transferTo` can reuse `withdraw`. Inside the class, call it on this account by its name alone, `withdraw(amount)`, the way `halfArea` called `area()` in lesson 1. Only if that returned `true`, call `other.deposit(amount)`.
hint: `if (!withdraw(amount)) { return false; }`, then `other.deposit(amount);` and `return true;`
Part 1 is filled in below. Add two `public` methods:

- `boolean withdraw(int amount)`: if `amount` is more than the balance, change nothing and return `false`. Otherwise subtract it and return `true`.
- `boolean transferTo(BankAccount other, int amount)`: move `amount` from this account to `other` and return `true`. If this account does not have enough, change nothing and return `false`.

~~~starter
class BankAccount {
    private final String owner;
    private int balance;

    public BankAccount(String owner) {
        this.owner = owner;
        this.balance = 0;
    }

    public String getOwner() {
        return owner;
    }

    public int getBalance() {
        return balance;
    }

    public void deposit(int amount) {
        balance = balance + amount;
    }

    public boolean isEmpty() {
        return balance == 0;
    }
}
~~~
~~~check
Check.check("withdraw(20) from 50: result and balance", "true 30", () -> { BankAccount b = new BankAccount("Ana"); b.deposit(50); boolean ok = b.withdraw(20); return ok + " " + b.getBalance(); });
Check.check("withdraw(60) from 50: result and balance", "false 50", () -> { BankAccount b = new BankAccount("Ana"); b.deposit(50); boolean ok = b.withdraw(60); return ok + " " + b.getBalance(); });
Check.check("deposit 10, withdraw 10: isEmpty()", true, () -> { BankAccount b = new BankAccount("Ana"); b.deposit(10); b.withdraw(10); return b.isEmpty(); });
Check.check("transferTo: result and both balances", "true 30 20", () -> { BankAccount from = new BankAccount("Ana"); BankAccount to = new BankAccount("Bo"); from.deposit(50); boolean ok = from.transferTo(to, 20); return ok + " " + from.getBalance() + " " + to.getBalance(); });
Check.check("transferTo with too little: result and balances", "false 5 0", () -> { BankAccount from = new BankAccount("Ana"); BankAccount to = new BankAccount("Bo"); from.deposit(5); boolean ok = from.transferTo(to, 9); return ok + " " + from.getBalance() + " " + to.getBalance(); });
~~~
~~~solution
class BankAccount {
    private final String owner;
    private int balance;

    public BankAccount(String owner) {
        this.owner = owner;
        this.balance = 0;
    }

    public String getOwner() {
        return owner;
    }

    public int getBalance() {
        return balance;
    }

    public void deposit(int amount) {
        balance = balance + amount;
    }

    public boolean isEmpty() {
        return balance == 0;
    }

    public boolean withdraw(int amount) {
        if (amount > balance) {
            return false;
        }
        balance = balance - amount;
        return true;
    }

    public boolean transferTo(BankAccount other, int amount) {
        if (!withdraw(amount)) {
            return false;
        }
        other.deposit(amount);
        return true;
    }
}
~~~
```

## Recap

- `private` means only code inside the class can use the member; `public` means anyone can. Private fields plus public methods let a class keep its promises.
- Inside a constructor or method, a parameter with the same name as a field hides it. `this.field` is the field of the object being worked on. `final` makes a field settable once only, so a forgotten `this.` fails to compile.
- A method can take another object of its class. In `x.plus(y)`, `this` is `x` and `other` is `y`, and private fields of `other` are allowed.
- Good fields are **sufficient** (they hold all the information the methods need) and **coherent** (they cannot disagree). Do not store what you can work out.
