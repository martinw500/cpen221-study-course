# Interfaces and abstract classes

```video
HvPlEJ3LHgE | Abstract classes and methods · Coding with John · 7 min
GhslBwrRsnw | Interfaces · Bro Code · 8 min
```

By the end of this lesson you can write an interface and the classes that implement it, give an interface a `default` method, write an abstract class, choose between the two, and make your own objects sortable with `Comparable`.

## Step 1: An interface is a role

In the last lesson, a subclass got code from its parent. Sometimes you do not want to share code. You only want to promise **what** a class can do. An **interface** is a list of methods that a class promises to have. Think of it as a role: "anything with an area", "anything that can greet someone".

```java
interface Shape {
    double area();          // no body, just a semicolon: this is only the promise
    String name();
}

class Rectangle implements Shape {
    private final double width;
    private final double height;

    Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() { return width * height; }

    @Override
    public String name() { return "rectangle"; }
}
```

The rules:

- `class Rectangle implements Shape` promises to have every method the interface lists. Leave one out and it does not compile: "Rectangle is not abstract and does not override abstract method name() in Shape".
- An interface's methods are automatically `public`. So, as with `toString()` in the last lesson, the class must write them as `public`.
- You cannot write `new Shape()`: an interface has no code to run. But you can use it as a **type**. `Shape s = new Rectangle(2, 3);` is allowed, because a `Rectangle` is a `Shape`. Then `s.area()` is `6.0`.
- A class may implement **several** interfaces, separated by commas: `class Duck implements Swimmer, Flyer`. This is how one class plays several roles, even though it has only one parent class.

```code
mode: class
title: Two greeters
hint: Each class's first line must say which interface it implements, like `class Rectangle implements Shape` in the example.
hint: Inside each class, write the method the interface lists, as `public String greet(String name)`, with `@Override` above it.
hint: `English` returns `"Hello, " + name`. `French` returns `"Bonjour, " + name`.
The interface `Greeter` is written for you. Make `English` and `French` implement it. `English` greets `Ana` with `Hello, Ana`; `French` greets her with `Bonjour, Ana`. Any other name works the same way.

~~~starter
interface Greeter {
    String greet(String name);
}

class English {
}

class French {
}
~~~
~~~check
Object en = new English();
Object fr = new French();
Check.check("English implements Greeter", true, () -> en instanceof Greeter);
Check.check("French implements Greeter", true, () -> fr instanceof Greeter);
Check.check("new English().greet(\"Ana\")", "Hello, Ana", () -> en instanceof Greeter g ? g.greet("Ana") : "(not a Greeter yet)");
Check.check("new French().greet(\"Leo\")", "Bonjour, Leo", () -> fr instanceof Greeter g ? g.greet("Leo") : "(not a Greeter yet)");
~~~
~~~solution
interface Greeter {
    String greet(String name);
}

class English implements Greeter {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
}

class French implements Greeter {
    @Override
    public String greet(String name) {
        return "Bonjour, " + name;
    }
}
~~~
```

```quiz
Which of these compile? Select all.

~~~java
interface Swimmer { String swim(); }
interface Flyer   { String fly(); }
~~~

- [x] `class Duck implements Swimmer, Flyer { public String swim() { return "paddle"; } public String fly() { return "flap"; } }`
- [ ] `class Fish implements Swimmer { }` :: `Fish` promises to be a `Swimmer` but has no `swim()`. The compiler refuses until it does.
- [ ] `class Eel implements Swimmer { String swim() { return "wiggle"; } }` :: `swim()` in the interface is automatically `public`. Writing it without `public` makes it less visible, which is not allowed.
- [ ] `Swimmer s = new Swimmer();` :: An interface has no code to run, so you cannot make one with `new`.
- [x] `Swimmer s = new Duck();` (with the `Duck` from the first option)

> A class that implements an interface must write every listed method, and write them as `public`. A class may implement several interfaces at once. You cannot make an object of an interface, but a variable of the interface's type can hold any object whose class implements it, like a `Duck`.
```

## Step 2: List is an interface

Unit 3 of this module, lesson "Lists", said: "`List` names what you can do with the list; `ArrayList` is one way of doing it." Now you can see how. `List` is an interface in `java.util`. It lists `add`, `get`, `size`, `remove` and the rest. `ArrayList` and `LinkedList` (the second kind of list from the side note in "Lists", Step 5) are two classes that implement it. One stores the elements in an array, the other in a chain, but both keep the `List` promise. The same goes for `Set` (`HashSet`, `TreeSet`) and `Map` (`HashMap`, `TreeMap`).

```java
List<String> names = new ArrayList<>();   // the variable's type is the interface
names.add("Ana");
names = new LinkedList<>();               // allowed: a LinkedList is a List too
names.add("Bo");
```

That is why you always write the interface on the left. Every line after the `new` only uses `List` methods, so it works with any kind of list. To switch kinds, change one word: the class after `new`.

The same idea works for parameters and return types. A method with a parameter `List<String> words` accepts an `ArrayList`, a `LinkedList` or a `List.of(...)`. A method that returns `Set<String>` may hand back any kind of set:

```java
static List<Integer> firstNumbers(int n, boolean linked) {
    List<Integer> out;             // declared now; the if below gives it a value
    if (linked) {
        out = new LinkedList<>();
    } else {
        out = new ArrayList<>();
    }
    for (int i = 1; i <= n; i++) {
        out.add(i);                // the same code for either kind of list
    }
    return out;
}
```

```quiz
Which lines compile? Select all.

- [x] `List<String> a = new LinkedList<>();`
- [ ] `ArrayList<String> b = new LinkedList<>();` :: Both are `List`s, but a `LinkedList` is not an `ArrayList`. They are two separate classes that implement the same interface.
- [ ] `List<String> c = new List<>();` :: `List` is an interface, so it cannot be made with `new`. Pick a class that implements it.
- [x] `Set<Integer> d = new TreeSet<>();`
- [ ] `Map<String, Integer> e = new HashSet<>();` :: `HashSet` implements `Set`, not `Map`. A variable of an interface type only accepts classes that implement that interface.

> A variable whose type is an interface can hold an object of any class that implements it: `LinkedList` implements `List`, and `TreeSet` implements `Set`. Two classes that implement the same interface are still different types, so a `LinkedList` cannot go into an `ArrayList` variable.
```

```code
title: Sorted or not
hint: Follow `firstNumbers` above: declare the variable with the interface type, then let an `if` choose which class to make.
hint: After the `if`, the rest is the same for both kinds of set: loop over `words` and `add` each one, then return the set.
hint: `Set<String> out;` then `if (sorted) { out = new TreeSet<>(); } else { out = new HashSet<>(); }`, then the loop, then `return out;`.
Write `static Set<String> uniqueWords(String[] words, boolean sorted)`. It puts every word into a new set and returns it. When `sorted` is true, use a `TreeSet`, which keeps the words in alphabetical order. Otherwise use a `HashSet`.

For example, `uniqueWords(new String[]{"pear", "apple", "pear", "fig"}, true)` prints as `[apple, fig, pear]`.

~~~starter
import java.util.*;

static Set<String> uniqueWords(String[] words, boolean sorted) {
    return new HashSet<>();
}
~~~
~~~check
import java.util.*;
String[] w = {"pear", "apple", "pear", "fig"};
Check.check("uniqueWords({pear, apple, pear, fig}, true), printed", "[apple, fig, pear]", () -> String.valueOf(uniqueWords(w, true)));
Check.check("uniqueWords(..., true) is a TreeSet", true, () -> uniqueWords(w, true) instanceof TreeSet);
Check.check("uniqueWords(..., false) is a HashSet", true, () -> uniqueWords(w, false) instanceof HashSet);
Check.check("uniqueWords(..., false) holds", Set.of("pear", "apple", "fig"), () -> uniqueWords(w, false));
~~~
~~~solution
import java.util.*;

static Set<String> uniqueWords(String[] words, boolean sorted) {
    Set<String> out;
    if (sorted) {
        out = new TreeSet<>();
    } else {
        out = new HashSet<>();
    }
    for (String word : words) {
        out.add(word);
    }
    return out;
}
~~~
```

## Step 3: default methods

An interface can also contain a method **with** a body, if you mark it **`default`**. Every class that implements the interface gets that method for free, and may override it if it wants something different. Inside a default method, you can call the interface's other methods. They run the object's own versions.

```java
interface Shape {
    double area();
    String name();

    default String describe() {                   // a body, shared by every Shape
        return name() + " with area " + area();
    }
}

new Rectangle(2, 3).describe()   // "rectangle with area 6.0", though Rectangle never wrote describe()
```

This lets you add a method to an interface without editing every class that implements it.

```code
mode: class
title: A loud greeting
hint: The new method goes inside `Greeter`, not in the classes. Like `describe()` in the example, it starts with the word `default` and has a body.
hint: Call the interface's own `greet(name)` to get the greeting, then change it to capitals with `toUpperCase()` (Unit 1, lesson "Strings and characters").
hint: `return greet(name).toUpperCase() + "!";`
`English` and `French` are written for you. Add a default method `String shout(String name)` to `Greeter`. It returns what `greet(name)` returns, in capital letters, followed by `!`. Both classes must get it without changing them.

For example, `new English().shout("Ana")` is `"HELLO, ANA!"`.

~~~starter
interface Greeter {
    String greet(String name);
}

class English implements Greeter {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
}

class French implements Greeter {
    @Override
    public String greet(String name) {
        return "Bonjour, " + name;
    }
}
~~~
~~~check
java.util.function.BiFunction<Object, String, Object> shout = (o, arg) -> {
    try { return o.getClass().getMethod("shout", String.class).invoke(o, arg); }
    catch (NoSuchMethodException e) { return "(no shout(String) method)"; }
    catch (Exception e) { return "error: " + e.getCause(); }
};
Check.check("new English().shout(\"Ana\")", "HELLO, ANA!", () -> shout.apply(new English(), "Ana"));
Check.check("new French().shout(\"Leo\")", "BONJOUR, LEO!", () -> shout.apply(new French(), "Leo"));
Check.check("shout is declared in Greeter, not in each class", true, () -> { try { Greeter.class.getMethod("shout", String.class); return java.util.Arrays.stream(English.class.getDeclaredMethods()).noneMatch(m -> m.getName().equals("shout")); } catch (NoSuchMethodException e) { return false; } });
~~~
~~~solution
interface Greeter {
    String greet(String name);

    default String shout(String name) {
        return greet(name).toUpperCase() + "!";
    }
}

class English implements Greeter {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
}

class French implements Greeter {
    @Override
    public String greet(String name) {
        return "Bonjour, " + name;
    }
}
~~~
```

```quiz
What does the last line print?

~~~java
interface Greeter {
    String greet(String name);

    default String welcome(String name) {
        return greet(name) + ", welcome!";
    }
}

class Pirate implements Greeter {
    public String greet(String name) { return "Ahoy, " + name; }
}

class Robot implements Greeter {
    public String greet(String name) { return "HELLO " + name; }

    @Override
    public String welcome(String name) { return "ACCESS GRANTED"; }
}

System.out.println(new Pirate().welcome("Jo") + " / " + new Robot().welcome("Jo"));
~~~

- [x] `Ahoy, Jo, welcome! / ACCESS GRANTED`
- [ ] `Ahoy, Jo, welcome! / HELLO Jo, welcome!` :: `Robot` overrides `welcome`, so its own version runs instead of the default.
- [ ] `Jo, welcome! / ACCESS GRANTED` :: The default `welcome` calls `greet(name)`, which runs `Pirate`'s `greet`: `"Ahoy, Jo"`.
- [ ] It does not compile: `Pirate` has no `welcome`. :: A default method comes with the interface. Every class that implements `Greeter` gets `welcome` for free.

> `Pirate` gets the default `welcome`, which calls `greet` on the same object, so it uses `Pirate`'s `greet`: `Ahoy, Jo, welcome!`. `Robot` overrides `welcome`, so its own version runs: `ACCESS GRANTED`.
```

## Step 4: Abstract classes

Sometimes related classes **do** share fields and code, but the parent on its own makes no sense. Every pet has a name and can speak, but what sound does a plain "pet" make? Mark such a class **`abstract`**.

An **abstract class** is a class you cannot make objects of: `new Pet("Rex")` does not compile. Otherwise it is a normal class, with fields, a constructor and normal methods. It may also have **abstract methods**: methods marked `abstract`, with no body, that each subclass must write. A subclass that does not write them must be abstract itself, or it does not compile.

```java
abstract class Pet {
    protected final String name;

    Pet(String name) { this.name = name; }

    abstract String sound();                  // no body: each subclass must write one

    String speak() {                          // a normal method, shared by every pet
        return name + " says " + sound();
    }
}

class Cat extends Pet {
    Cat(String name) { super(name); }

    @Override
    String sound() { return "meow"; }
}

new Cat("Tom").speak()   // "Tom says meow"
```

`speak()` is written once, in `Pet`, and it calls `sound()`. As in the last lesson's Step 5, Java looks for `sound()` starting at the object's own class, `Cat`. So every pet speaks with its own sound.

Notice that `sound()` has no `public` here. That is fine: only an **interface** makes its methods `public` automatically. In a class (abstract or not), a method is only as visible as you write it, and an override just must not be less visible than the method it replaces.

```code
mode: class
title: Make Shape abstract
hint: Put the word `abstract` in front of `class Shape`. Then the compiler will no longer let anyone write `new Shape(...)`.
hint: An abstract method is written like `sound()` in `Pet`: the word `abstract`, then the first line of the method, then `;` with no body. Replace the fake `area()` that way.
hint: In `Rect`, add `@Override double area() { return width * height; }`.
A plain `Shape` has no area, so its `area()` returns a made-up `0`. That is risky: a subclass that forgets `area()` quietly reports `0`. Fix it:

1. Make `Shape` abstract.
2. Make `area()` in `Shape` an abstract method (no body).
3. Write `area()` in `Rect`: width times height.

`summary()` stays as it is. For example, `new Rect("door", 2, 3).summary()` is `"door has area 6.0"`.

~~~starter
class Shape {
    protected final String label;

    Shape(String label) {
        this.label = label;
    }

    double area() {
        return 0;
    }

    String summary() {
        return label + " has area " + area();
    }
}

class Rect extends Shape {
    private final double width;
    private final double height;

    Rect(String label, double width, double height) {
        super(label);
        this.width = width;
        this.height = height;
    }
}
~~~
~~~check
Check.check("Shape is abstract", true, () -> java.lang.reflect.Modifier.isAbstract(Shape.class.getModifiers()));
Check.check("area() in Shape is abstract", true, () -> { try { return java.lang.reflect.Modifier.isAbstract(Shape.class.getDeclaredMethod("area").getModifiers()); } catch (NoSuchMethodException e) { return false; } });
Check.check("new Rect(\"door\", 2, 3).summary()", "door has area 6.0", () -> new Rect("door", 2, 3).summary());
Check.check("new Rect(\"tile\", 0.5, 4).summary()", "tile has area 2.0", () -> new Rect("tile", 0.5, 4).summary());
~~~
~~~solution
abstract class Shape {
    protected final String label;

    Shape(String label) {
        this.label = label;
    }

    abstract double area();

    String summary() {
        return label + " has area " + area();
    }
}

class Rect extends Shape {
    private final double width;
    private final double height;

    Rect(String label, double width, double height) {
        super(label);
        this.width = width;
        this.height = height;
    }

    @Override
    double area() {
        return width * height;
    }
}
~~~
```

```quiz
`Pet` and `Cat` are the classes from the example above. Which of these compile? Select all.

- [ ] `Pet p = new Pet("Rex");` :: `Pet` is abstract, so `new Pet(...)` is not allowed, even though `Pet` has a constructor.
- [x] `Pet p = new Cat("Tom");`
- [ ] `class Fish extends Pet { Fish(String n) { super(n); } }` :: `Fish` is not abstract, so it must write `sound()`. It does not, so it does not compile.
- [x] `abstract class Bird extends Pet { Bird(String n) { super(n); } }`

> You cannot make an object of an abstract class, but a `Pet` variable can hold a `Cat`. A class that leaves an abstract method unwritten must itself be abstract, so `Bird` is fine and `Fish` is not. The abstract class's constructor is still used: subclasses call it with `super(...)`.
```

## Step 5: Interface or abstract class?

Both let you write code that works for many kinds of object. They differ in what they may hold:

| | Interface | Abstract class |
| --- | --- | --- |
| Fields | no (only `static final` constants) | yes |
| Constructors | no | yes |
| Methods with a body | only `default` ones (and `static` ones, not used in this unit) | yes, any |
| A class can have | many: `implements A, B` | one: `extends A` |
| Fits | a role that unrelated classes can play | close relatives that share fields and code |

A class can do both at once. Write `extends` first, then `implements`:

```java
class Duck extends Bird implements Swimmer, Flyer { ... }   // Swimmer and Flyer from the Step 1 quiz
```

In CPEN 221 you will mostly write **interfaces**: for abstract data types in Module 2, and for recursive data types in Module 3. Reach for an abstract class when subclasses really share fields and code.

```quiz
For which of these does an **abstract class** fit better than an interface? Select all.

- [x] Bank accounts that all store an owner and a balance and share the same `deposit` code, but each kind works out interest its own way.
- [ ] Anything that can be saved to a file: songs, photos and spreadsheets, which share no fields at all. :: These classes are unrelated and share no fields. That is a role, which is what an interface is for.
- [ ] A `Robot` class that must play two roles at once, `Speaker` and `Mover`. :: A class can have only one parent class, but many interfaces. Two roles call for two interfaces.
- [x] Chess pieces that all have a colour and a position and share the same code to move, but each piece checks its own legal moves.

> An abstract class is for close relatives that share fields and code, with a few abstract methods each subclass fills in, like the accounts and the chess pieces. An interface is for a role, especially one that unrelated classes play, or when one class needs several roles.
```

```code
mode: class
title: A duck is a bird and a swimmer
hint: The first line of `Duck` names both its parent and its interface, in the order shown above: `extends` first, then `implements`.
hint: `Bird` has a constructor that takes a name, so `Duck`'s constructor must pass the name up with `super(...)`.
hint: `Duck` must write both missing methods: `@Override String sound()` returning `"quack"`, and `@Override public String swim()` returning `name + " paddles"`. `swim()` comes from an interface, so it must be `public`.
`Bird` and `Swimmer` are written for you. Make `Duck` a subclass of `Bird` that also implements `Swimmer`. A duck's sound is `quack`, and `swim()` returns its name followed by ` paddles`. `Duck` must write both missing methods, `sound()` and `swim()`.

For example, `new Duck("Don").intro()` is `"Don the bird says quack"`, and `new Duck("Don").swim()` is `"Don paddles"`.

~~~starter
abstract class Bird {
    protected final String name;

    Bird(String name) {
        this.name = name;
    }

    abstract String sound();

    String intro() {
        return name + " the bird says " + sound();
    }
}

interface Swimmer {
    String swim();
}

class Duck {
    Duck(String name) {
    }
}
~~~
~~~check
Object d = new Duck("Don");
Check.check("Duck is a Bird", true, () -> d instanceof Bird);
Check.check("Duck is a Swimmer", true, () -> d instanceof Swimmer);
Check.check("new Duck(\"Don\").intro()", "Don the bird says quack", () -> d instanceof Bird b ? b.intro() : "(Duck is not a Bird yet)");
Check.check("new Duck(\"Don\").swim()", "Don paddles", () -> d instanceof Swimmer s ? s.swim() : "(Duck is not a Swimmer yet)");
~~~
~~~solution
abstract class Bird {
    protected final String name;

    Bird(String name) {
        this.name = name;
    }

    abstract String sound();

    String intro() {
        return name + " the bird says " + sound();
    }
}

interface Swimmer {
    String swim();
}

class Duck extends Bird implements Swimmer {
    Duck(String name) {
        super(name);
    }

    @Override
    String sound() {
        return "quack";
    }

    @Override
    public String swim() {
        return name + " paddles";
    }
}
~~~
```

## Step 6: Comparable: a real library interface

Java's library is full of interfaces. One you will use often is `Comparable<T>`. It is built into Java (no import needed) and lists just one method:

```java
interface Comparable<T> {
    int compareTo(T other);
}
```

`a.compareTo(b)` returns a **negative** number if `a` comes before `b`, **0** if they tie, and a **positive** number if `a` comes after `b`. `String` implements `Comparable<String>`, so `"apple".compareTo("pear")` is negative. That is how a `TreeSet` (Unit 3, lesson "Sets") keeps strings sorted: it calls `compareTo`.

Make your own class implement `Comparable`, and `TreeSet` can sort your objects too. So can **`Collections.sort(list)`**, a library method in `java.util` (so it needs `import java.util.*;`) that sorts a list in place. A handy helper: **`Integer.compare(x, y)`** compares two `int`s and returns negative, 0 or positive in the same way.

```java
class Player implements Comparable<Player> {
    private final String name;
    private final int score;

    Player(String name, int score) { this.name = name; this.score = score; }

    @Override
    public int compareTo(Player other) {
        return Integer.compare(this.score, other.score);   // lower score comes first
    }

    @Override
    public String toString() { return name + ":" + score; }
}

List<Player> list = new ArrayList<>(List.of(new Player("Ana", 30), new Player("Bo", 10), new Player("Cy", 20)));
Collections.sort(list);
System.out.println(list);   // [Bo:10, Cy:20, Ana:30]
```

To put the **highest** first, swap the two arguments: `Integer.compare(other.score, this.score)`. To order by text, use `String`'s own `compareTo`: `this.name.compareTo(other.name)`.

One warning. Unit 3, lesson "Sets", said a set uses `equals` to decide whether two values are the same. That is true for a `HashSet`. A `TreeSet` uses `compareTo` instead: a `compareTo` of 0 means "the same value", and it keeps only one of them, even if `equals` would say they differ.

```code
mode: class
title: Longest song first
hint: Follow `Player`: the class line says it implements `Comparable` of its own type, and the class writes `compareTo`.
hint: `compareTo(Song other)` must be `public`, because every interface method is. It should be negative when `this` song is **longer** than `other`, since longer songs come first.
hint: Longest first means the bigger `seconds` comes first, so swap the arguments: `return Integer.compare(other.seconds, this.seconds);`.
Make `Song` implement `Comparable<Song>` so that sorting puts the **longest** song first. So a longer song comes before a shorter one: `longer.compareTo(shorter)` is negative, and `shorter.compareTo(longer)` is positive.

For example, sorting songs of 60, 420 and 200 seconds gives the 420-second song first, then 200, then 60. The checks sort a list of songs and also put them in a `TreeSet`; both use your `compareTo`.

~~~starter
class Song {
    private final String title;
    private final int seconds;

    Song(String title, int seconds) {
        this.title = title;
        this.seconds = seconds;
    }

    @Override
    public String toString() {
        return title;
    }
}
~~~
~~~check
import java.util.*;
List<Object> songs = List.of(new Song("Intro", 60), new Song("Epic", 420), new Song("Hit", 200));
Check.check("Song implements Comparable", true, () -> songs.get(0) instanceof Comparable);
Check.check("Intro (60 s).compareTo(Epic (420 s)) is positive", true, () -> songs.get(0) instanceof Comparable c && c.compareTo(songs.get(1)) > 0);
Check.check("[Intro, Epic, Hit], sorted", "[Epic, Hit, Intro]", () -> {
    if (!(songs.get(0) instanceof Comparable)) return "(Song is not Comparable yet)";
    List<Object> copy = new ArrayList<>(songs);
    copy.sort(null);
    return copy.toString();
});
Check.check("in a TreeSet with a 30 s song added", "[Epic, Hit, Intro, Jingle]", () -> {
    if (!(songs.get(0) instanceof Comparable)) return "(Song is not Comparable yet)";
    Set<Object> t = new TreeSet<>(songs);
    t.add(new Song("Jingle", 30));
    return t.toString();
});
~~~
~~~solution
class Song implements Comparable<Song> {
    private final String title;
    private final int seconds;

    Song(String title, int seconds) {
        this.title = title;
        this.seconds = seconds;
    }

    @Override
    public int compareTo(Song other) {
        return Integer.compare(other.seconds, this.seconds);
    }

    @Override
    public String toString() {
        return title;
    }
}
~~~
```

```quiz
`Player` is the class from the example above (lower score first). What does this print?

~~~java
Set<Player> ranked = new TreeSet<>();
ranked.add(new Player("Ana", 30));
ranked.add(new Player("Bo", 10));
ranked.add(new Player("Cy", 10));
System.out.println(ranked);
~~~

- [ ] `[Bo:10, Cy:10, Ana:30]` :: `Bo` and `Cy` both have 10, so `compareTo` returns 0 for them. A `TreeSet` reads 0 as "the same value" and does not add `Cy`.
- [x] `[Bo:10, Ana:30]`
- [ ] `[Ana:30, Bo:10]` :: `compareTo` puts the lower score first, so 10 comes before 30.
- [ ] `[Ana:30, Bo:10, Cy:10]` :: A `TreeSet` keeps its values sorted by `compareTo`, not in the order they were added.

> The `TreeSet` sorts with `compareTo`, lowest score first. When `Cy` arrives, `compareTo` against `Bo` gives 0, so the set treats `Cy` as already there and leaves it out. To keep both, `compareTo` would need a tie-breaker, such as comparing the names when the scores are equal.
```

## Step 7: Put it together: tickets

Finish an interface by adding a default method, and write three classes that implement it.

```code
mode: class
title: Tickets
hint: Start with `Ticket`: a `default` method, like `shout` in Step 3, can call the interface's own `kind()` and `price()`.
hint: Each class needs `implements Ticket` and two `public` methods, `price()` and `kind()`. `Child` also keeps its age in a field set by its constructor, and its `price()` uses an `if` on that field.
hint: `Child`'s `price()`: `if (age < 3) { return 0; } return 8;`. None of the classes writes `receipt()`; they get it from the interface.
`Ticket` is started for you. Finish it and write three classes.

- Give `Ticket` a default method `receipt()` that returns the kind, then ` ticket: $`, then the price. For example, an adult's receipt is `adult ticket: $15`.
- `Adult` implements `Ticket`: price `15`, kind `"adult"`.
- `Child` implements `Ticket`. Its constructor `Child(int age)` stores the age. Price `8`, or `0` for a child under 3. Kind `"child"`.
- `Senior` implements `Ticket`: price `10`, kind `"senior"`.

~~~starter
interface Ticket {
    int price();
    String kind();
}

class Adult {
}

class Child {
    Child(int age) {
    }
}

class Senior {
}
~~~
~~~check
java.util.function.Function<Object, Object> receipt = o -> {
    try { return o.getClass().getMethod("receipt").invoke(o); }
    catch (NoSuchMethodException e) { return "(no receipt() method)"; }
    catch (Exception e) { return "error: " + e.getCause(); }
};
Object adult = new Adult(), senior = new Senior(), kid = new Child(10), baby = new Child(2);
Check.check("Adult, Child and Senior all implement Ticket", true, () -> adult instanceof Ticket && kid instanceof Ticket && senior instanceof Ticket);
Check.check("new Adult().receipt()", "adult ticket: $15", () -> receipt.apply(adult));
Check.check("new Child(10).receipt()", "child ticket: $8", () -> receipt.apply(kid));
Check.check("new Child(2).receipt()", "child ticket: $0", () -> receipt.apply(baby));
Check.check("new Child(3).price()", 8, () -> new Child(3) instanceof Ticket t ? t.price() : "(not a Ticket yet)");
Check.check("new Senior().receipt()", "senior ticket: $10", () -> receipt.apply(senior));
Check.check("receipt() is written once, in Ticket", true, () -> { try { Ticket.class.getMethod("receipt"); return java.util.Arrays.stream(adult.getClass().getDeclaredMethods()).noneMatch(m -> m.getName().equals("receipt")); } catch (NoSuchMethodException e) { return false; } });
~~~
~~~solution
interface Ticket {
    int price();
    String kind();

    default String receipt() {
        return kind() + " ticket: $" + price();
    }
}

class Adult implements Ticket {
    @Override
    public int price() {
        return 15;
    }

    @Override
    public String kind() {
        return "adult";
    }
}

class Child implements Ticket {
    private final int age;

    Child(int age) {
        this.age = age;
    }

    @Override
    public int price() {
        if (age < 3) {
            return 0;
        }
        return 8;
    }

    @Override
    public String kind() {
        return "child";
    }
}

class Senior implements Ticket {
    @Override
    public int price() {
        return 10;
    }

    @Override
    public String kind() {
        return "senior";
    }
}
~~~
```

## Recap

- An **interface** lists methods a class promises to have. `class X implements I` must write each one as `public`. A class may implement many interfaces. You cannot `new` an interface, but you can use it as a type.
- `List`, `Set` and `Map` are interfaces. Write them on the left (and as parameter types) so any implementing class fits.
- A **`default`** method gives an interface a method with a body that every implementing class gets for free and may override.
- An **abstract class** cannot be made with `new`. It can have fields, constructors and code, plus **abstract** methods that every non-abstract subclass must write.
- Use an interface for a role, an abstract class for close relatives that share fields and code. `Comparable<T>`'s `compareTo` (negative, 0, positive) lets `TreeSet` and `Collections.sort` order your objects.
