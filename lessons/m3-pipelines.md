# A pipeline waits

A **stream** lets you process a collection by describing **what** you want (keep these, change those, add them up) instead of writing the loop yourself. This lesson is about how a stream actually runs, which is where most quiz questions catch people out: nothing happens until the end, and elements go through one at a time.

**By the end of this lesson you can:**

- name the three parts of a pipeline: source, intermediate operations, terminal operation
- predict exactly what a pipeline prints, and in what order
- explain why the order of stages matters
- use `distinct`, `sorted` and `limit`, and get a `List` out with `toList` or `collect`
- explain why a lambda in a stream must not change outside state

```video
t1-YZ6bF-g0 | Java streams tutorial · Programming and Math Tutorials · 18 min
Q93JsQ8vcwY | Java streams tutorial, coded step by step · Amigoscode · 19 min
```

A stream is a pipeline over a source, like a list. It does not hold elements itself. You build it in three parts:

```java
words.stream()                  // 1. source
     .filter(w -> w.length() > 3)  // 2. intermediate operations: describe work
     .map(String::toUpperCase)
     .toList();                 // 3. terminal operation: does the work, returns a result
```

**Intermediate** operations return another stream: `filter`, `map`, `limit`, `distinct`, `sorted`, `flatMap`.
**Terminal** operations return something that is not a stream: `toList`, `collect`, `count`, `reduce`, `sum`, `findFirst`, `max`, `forEach`.


## 1. Nothing runs until the terminal operation

This is the program in `practice/src/main/java/practice/demo/Trace.java`:

```java
var pending = words.stream().filter(w -> {
    System.out.println("  checked " + w);
    return w.length() > 3;
});
System.out.println("pipeline exists");
long n = pending.count();
```

It prints `pipeline exists` first, and only then the `checked ...` lines. Building the pipeline only describes the work. `count()` starts it.

Streams are also **single-use**. Calling a second terminal operation on `pending` throws `IllegalStateException: stream has already been operated upon or closed`.

```quiz
A pipeline has `filter` and `map` but no terminal operation. How many times does the `filter` lambda run?
- [x] Zero
- [ ] Once per element
- [ ] Once
> Intermediate operations are lazy. With no terminal operation, nothing pulls elements through, so neither lambda ever runs. "Once per element" is what happens after you add a terminal like `toList()`. "Once" would mean the lambda is called on the whole list, but a `filter` lambda always takes one element at a time.
```

## 2. Elements go through one at a time

The stream does not filter the whole list, then map the whole list. Each element goes through every stage before the next element starts. That is why `limit` can stop early: once it has enough, nothing else is pulled from the source.

One exception: `sorted` has to see every element before it can pass the smallest one on, so the stages before `sorted` finish for the whole list first.

## 3. Order of stages matters

Use `words = red, blue, red, green, gold`.

```java
words.stream().filter(w -> w.length() > 3).limit(2).toList();   // [blue, green]
words.stream().limit(2).filter(w -> w.length() > 3).toList();   // [blue]
```

The first keeps long words, then takes the first two of those. The second takes the first two words (red, blue), then keeps the long ones. Quizzes love this.

```quiz
`words = red, blue, red, green, gold`. What does this return? Write the elements with commas, no spaces.

~~~java
words.stream().limit(3).filter(w -> !w.equals("red")).toList()
~~~
= blue
> `limit(3)` keeps red, blue, red. Removing "red" leaves only blue.
```

## 4. Stateful operations: distinct and sorted

`filter` and `map` look at one element at a time. `distinct` and `sorted` have to remember elements they have already seen, so they are called **stateful**.

- `distinct()` keeps the first time a value appears, in encounter order. It uses `equals`.
- `sorted()` uses natural order. For strings that is dictionary order: `blue, gold, green, red, red`.

```quiz
`words = red, blue, red, green, gold`. What does this return?

~~~java
words.stream().distinct().limit(3).toList()
~~~
= red,blue,green
> `distinct` drops the second "red", leaving red, blue, green, gold. Then `limit(3)`.
```

## 5. Getting a List out: toList and collect

These lessons use `.toList()` (Java 16 and later). Lecture code and quiz questions often write the older form, which needs an import:

```java
import java.util.stream.Collectors;

List<String> a = words.stream().map(String::toUpperCase).toList();
List<String> b = words.stream().map(String::toUpperCase).collect(Collectors.toList());
```

Both give a `List` of whatever the stream holds at the end. The difference: `toList()` returns an unmodifiable list, so `a.add("x")` throws. Read either one the same way on the quiz.

```quiz
Does this compile? (`Book.getPages()` returns `int`.)

~~~java
List<Integer> r = books.stream().map(Book::getPages).collect(Collectors.toList());
~~~
- [x] Yes
- [ ] No, because `getPages` returns `int`, not `Integer`
- [ ] No, because `collect` returns a `Stream`
> `map` boxes each `int` into an `Integer`, so the stream is `Stream<Integer>` and it collects into `List<Integer>`. `collect` is a terminal operation; it returns the list, not a stream.
```

## 6. Lambdas must not touch outside state

A stream can be run in **parallel**: `list.parallelStream()` splits the work across several threads. That is only safe if each lambda just computes from its input. The lecture's example:

```java
List<Integer> seen = new ArrayList<>();
List<Integer> result = listOfIntegers.parallelStream()
        .map(e -> { seen.add(e); return e * 2; })
        .toList();
```

```quiz
What can go wrong in the parallel pipeline above? Select all.
- [x] `seen` can end up missing elements, or `add` can throw, because several threads change the same `ArrayList` at once
- [x] The order of elements in `seen` can change from run to run
- [ ] `result` can come out in the wrong order
- [ ] It does not compile, because `seen` is not final
> `ArrayList` is not safe to change from several threads at once, so elements can be lost or a resize can crash. The threads also run in an unpredictable order. `result` is fine: `toList` and `collect` keep the original order even in parallel. It compiles because `seen` is never reassigned (effectively final). The fix: `.map(e -> e * 2)`, and no lambda passed to `map` or `filter` should touch anything outside itself.
```

## Recap

- A pipeline is a **source**, zero or more **intermediate** operations (`filter`, `map`, `sorted`, `distinct`, `limit`, `flatMap`), and one **terminal** operation (`toList`, `collect`, `count`, `reduce`, `sum`, `findFirst`, `forEach`).
- Nothing runs until the terminal operation. Without one, a pipeline does nothing at all.
- Elements go through the stages **one at a time**, not stage by stage. `limit` and `findFirst` can stop early.
- The order of stages changes the result and the amount of work.
- `distinct` and `sorted` are stateful: they remember elements.
- `toList()` gives an unmodifiable list. `collect(Collectors.toList())` is the older form.
- Lambdas in a stream must not change outside state, especially in parallel.

## Practice in code

The coding exercise for pipelines is in the lesson on `reduce`, once you know every operation it uses.
