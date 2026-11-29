# How a pipeline runs

```video
fCamyWJ6JNk | Java Streams Intermediate vs Terminal Operations · Java Guides · 4 min
```

By the end of this lesson you can predict what a stream pipeline does and in what order: nothing runs until the terminal operation, each element goes through all the stages before the next one starts, and the order of the stages changes the answer.

## Step 1: Nothing runs until the end

Building a pipeline does not run it. The intermediate operations (`filter`, `map` and the rest) only **describe** the work. The terminal operation is what **starts** it: it asks the source for elements and pulls them through. This is called being **lazy**.

You can see it by making a lambda print. A lambda with several statements uses braces and a `return`:

```java
Stream<String> pending = names.stream().filter(n -> {
    System.out.println("checking " + n);
    return n.length() > 1;
});
System.out.println("pipeline built");
long c = pending.count();
```

For `names = [a, bb, ccc]` this prints:

```text
pipeline built
checking a
checking bb
checking ccc
```

`pipeline built` comes first. The `checking` lines appear only when `count()` runs. Without a terminal operation, the lambda would never run at all.

```quiz
A pipeline has a `filter` with a printing lambda and a `map`, and no terminal operation. How many lines does it print?

- [x] None
- [ ] One for each element :: That is what happens once a terminal operation such as `toList()` pulls the elements through. Without one, nothing pulls.
- [ ] One, for the first element only :: Nothing asks for the first element either. The lambda is only called when a terminal operation needs elements.

> Intermediate operations are lazy: they describe work. With no terminal operation, no element is ever requested, so no lambda runs.
```

```code
title: Make the pipeline run
hint: Run it and look at the output: only `done` is printed. The pipeline is built but never used.
hint: A stream has no result until a terminal operation runs. Add one on the stream `s`, before the line that prints `done`.
hint: Add the line `s.count();` just before `System.out.println("done");`.
This method builds a pipeline that prints `checking` and each word, then prints `done`. Add one line so that the `checking` lines print **before** `done`. For `[a, bb]`, the output must be:

~~~text
checking a
checking bb
done
~~~

~~~starter
import java.util.*;
import java.util.stream.*;

static void run(List<String> words) {
    Stream<String> s = words.stream().filter(w -> {
        System.out.println("checking " + w);
        return w.length() > 0;
    });
    System.out.println("done");
}
~~~
~~~check
import java.util.*;
Check.check("output of run([a, bb])", "checking a\nchecking bb\ndone\n", () -> Check.capture(() -> run(List.of("a", "bb"))));
Check.check("output of run([])", "done\n", () -> Check.capture(() -> run(List.of())));
~~~
~~~solution
import java.util.*;
import java.util.stream.*;

static void run(List<String> words) {
    Stream<String> s = words.stream().filter(w -> {
        System.out.println("checking " + w);
        return w.length() > 0;
    });
    s.count();
    System.out.println("done");
}
~~~
```

## Step 2: One element at a time

When the terminal operation starts, the stream does **not** run `filter` on every element and then `map` on every element. Each element goes through **all** the stages before the next element starts.

```java
List.of("a", "bb", "ccc").stream()
    .filter(w -> { System.out.println("filter " + w); return w.length() > 1; })
    .map(w -> { System.out.println("map " + w); return w.toUpperCase(); })
    .toList();
```

```text
filter a
filter bb
map bb
filter ccc
map ccc
```

`a` is dropped by `filter`, so it never reaches `map`. `bb` goes through both stages before `ccc` even starts.

Because of this, some operations can **stop early**. `findFirst()` needs only one element, so as soon as one reaches the end of the pipeline, the stream stops asking for more. The rest of the list is never touched. `limit(n)` does the same after `n` elements.

```quiz
What does this print?

~~~java
List.of("to", "a", "sun").stream()
    .filter(w -> { System.out.println("filter " + w); return w.length() > 1; })
    .map(w -> { System.out.println("map " + w); return w.toUpperCase(); })
    .toList();
~~~

- [ ] `filter to`, `filter a`, `filter sun`, `map to`, `map sun` :: That runs one whole stage after another. The stream does not work that way: each element goes through every stage before the next starts.
- [x] `filter to`, `map to`, `filter a`, `filter sun`, `map sun`
- [ ] `filter to`, `map to`, `filter a`, `map a`, `filter sun`, `map sun` :: `a` is only one letter, so `filter` drops it. It never reaches `map`.
- [ ] Nothing :: `toList()` is a terminal operation, so the pipeline does run.

> `to` passes the filter and goes straight on to `map`. Then `a` fails the filter and stops there. Then `sun` passes and is mapped. Elements move through the pipeline one at a time.
```

```code
title: Stop at the first match
hint: Run it and read the output. It checks every word, because `toList()` wants all of them.
hint: You only need the first word with more than 3 letters. Which terminal operation (Lesson 2 of this unit) gives just the first?
hint: Replace `.toList()` with `.findFirst()`. Once one word passes, the stream stops asking for more.
This method prints `checking` and each word it examines, while looking for words with more than 3 letters. It only needs the **first** such word, but right now it examines every word. Change the last step so it stops early. For `[ox, cat, horse, tiger]` the output must be:

~~~text
checking ox
checking cat
checking horse
~~~

~~~starter
import java.util.*;

static void firstLong(List<String> words) {
    words.stream().filter(w -> {
        System.out.println("checking " + w);
        return w.length() > 3;
    }).toList();
}
~~~
~~~check
import java.util.*;
Check.check("output of firstLong([ox, cat, horse, tiger])", "checking ox\nchecking cat\nchecking horse\n", () -> Check.capture(() -> firstLong(List.of("ox", "cat", "horse", "tiger"))));
Check.check("output of firstLong([whale, ox])", "checking whale\n", () -> Check.capture(() -> firstLong(List.of("whale", "ox"))));
Check.check("output of firstLong([ox, cat])", "checking ox\nchecking cat\n", () -> Check.capture(() -> firstLong(List.of("ox", "cat"))));
~~~
~~~solution
import java.util.*;

static void firstLong(List<String> words) {
    words.stream().filter(w -> {
        System.out.println("checking " + w);
        return w.length() > 3;
    }).findFirst();
}
~~~
```

## Step 3: The order of the stages matters

`limit(n)` is an intermediate operation that passes on only the first `n` elements it sees, then stops the stream. Where you put it changes the answer. Take `nums = [9, 4, 7, 2, 6]`:

```java
nums.stream().filter(n -> n % 2 == 0).limit(2).toList();   // [4, 2]
nums.stream().limit(2).filter(n -> n % 2 == 0).toList();   // [4]
```

The first keeps the even numbers (4, 2, 6) and then takes the first two of them. The second takes the first two numbers (9, 4) and then keeps the even ones. Read a pipeline from the top and say what is left after each stage.

The same goes for `filter` and `map`. Changing the order can change the result, or stop the pipeline from compiling, as you saw in the first lesson.

```quiz
`nums = [8, 3, 6, 1, 4]`. What does this return? Write the elements with commas and no spaces.

~~~java
nums.stream().limit(3).filter(n -> n % 2 == 0).toList()
~~~

= 8,6
hint: `limit(3)` runs first. Which numbers are left after it?
hint: After `limit(3)` the numbers are 8, 3, 6. Now keep the even ones.
> `limit(3)` passes 8, 3 and 6 and then cuts the stream. `filter` keeps the even ones, 8 and 6. If the stages were swapped, `filter` would keep 8, 6 and 4, and `limit(3)` would then return all three.
```

```code
title: Filter first or limit first
hint: Both methods use the same two stages. Only their order differs.
hint: `firstTwoEven` filters first: `filter(n -> n % 2 == 0).limit(2)`. `evenAmongFirstTwo` limits first.
hint: `evenAmongFirstTwo` is `nums.stream().limit(2).filter(n -> n % 2 == 0).toList()`.
Write two methods, each returning a list:

- `static List<Integer> firstTwoEven(List<Integer> nums)` returns the first two even numbers in the list (fewer if there are not two).
- `static List<Integer> evenAmongFirstTwo(List<Integer> nums)` looks only at the first two numbers of the list, and returns those that are even.

For `[9, 4, 7, 2, 6]`, the first returns `[4, 2]` and the second returns `[4]`.

~~~starter
import java.util.*;

static List<Integer> firstTwoEven(List<Integer> nums) {
    return new ArrayList<>();
}

static List<Integer> evenAmongFirstTwo(List<Integer> nums) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
List<Integer> n1 = List.of(9, 4, 7, 2, 6), n2 = List.of(2, 6, 8, 5), n3 = List.of(1, 3, 5, 4);
Check.check("firstTwoEven([9, 4, 7, 2, 6])", List.of(4, 2), () -> firstTwoEven(n1));
Check.check("firstTwoEven([1, 3, 5, 4])", List.of(4), () -> firstTwoEven(n3));
Check.check("evenAmongFirstTwo([9, 4, 7, 2, 6])", List.of(4), () -> evenAmongFirstTwo(n1));
Check.check("evenAmongFirstTwo([2, 6, 8, 5])", List.of(2, 6), () -> evenAmongFirstTwo(n2));
Check.check("evenAmongFirstTwo([1, 3, 5, 4])", List.of(), () -> evenAmongFirstTwo(n3));
~~~
~~~solution
import java.util.*;

static List<Integer> firstTwoEven(List<Integer> nums) {
    return nums.stream().filter(n -> n % 2 == 0).limit(2).toList();
}

static List<Integer> evenAmongFirstTwo(List<Integer> nums) {
    return nums.stream().limit(2).filter(n -> n % 2 == 0).toList();
}
~~~
```

## Step 4: Stateless and stateful operations

`filter` and `map` can handle each element **on its own**. They need to remember nothing about the elements before it. They are **stateless**.

Some operations cannot. They have to **remember** something about the other elements, so they are **stateful**:

- `distinct()` remembers the values it has already passed on, to drop repeats. It keeps the first copy of each, in order.
- `sorted()` cannot pass on the smallest element until it has seen **all** the elements. So every stage before `sorted` finishes for the whole stream first.
- `limit(n)` counts how many elements it has passed.

You can see `sorted` wait:

```java
List.of(3, 1, 2).stream()
    .filter(n -> { System.out.println("filter " + n); return true; })
    .sorted()
    .map(n -> { System.out.println("map " + n); return n; })
    .toList();
```

```text
filter 3
filter 1
filter 2
map 1
map 2
map 3
```

All three `filter` lines come first, because `sorted` holds the elements back until it has them all. Stateful operations are not wrong, only more expensive: `sorted` must hold the whole stream in memory.

```quiz
Which operations must remember something about other elements, so they are stateful? Select all.

- [x] `distinct()`
- [x] `sorted()`
- [ ] `filter(...)` :: `filter` looks only at the element in front of it and decides to keep or drop it. It needs no memory.
- [ ] `map(...)` :: `map` changes each element on its own. It needs no memory.
- [x] `limit(n)`

> `distinct` remembers what it has seen, `sorted` holds everything until the end, and `limit` counts. `filter` and `map` only need the current element.
```

```code
title: Three smallest, no repeats
hint: Order matters. Drop the repeats, put what is left in order, then take the first three.
hint: `distinct()`, then `sorted()` (smallest first for numbers), then `limit(3)`.
hint: `return nums.stream().distinct().sorted().limit(3).toList();`
Write `static List<Integer> threeSmallest(List<Integer> nums)`. It returns the three smallest **different** values, smallest first. If there are fewer than three different values, return all of them.

For `[5, 3, 5, 1, 9, 3]` it returns `[1, 3, 5]`.

~~~starter
import java.util.*;

static List<Integer> threeSmallest(List<Integer> nums) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("threeSmallest([5, 3, 5, 1, 9, 3])", List.of(1, 3, 5), () -> threeSmallest(List.of(5, 3, 5, 1, 9, 3)));
Check.check("threeSmallest([2, 2, 2])", List.of(2), () -> threeSmallest(List.of(2, 2, 2)));
Check.check("threeSmallest([4, 8])", List.of(4, 8), () -> threeSmallest(List.of(8, 4)));
Check.check("threeSmallest([1, 1, 2, 2, 3, 3, 4, 4])", List.of(1, 2, 3), () -> threeSmallest(List.of(1, 1, 2, 2, 3, 3, 4, 4)));
~~~
~~~solution
import java.util.*;

static List<Integer> threeSmallest(List<Integer> nums) {
    return nums.stream().distinct().sorted().limit(3).toList();
}
~~~
```

## Step 5: Lambdas must not change outside state

A lambda in a pipeline should compute its answer **from its input**. It may read a value that never changes, such as a captured `limit` (from the Lambdas unit). It must **not change** anything outside itself: no adding to an outside list, no changing a counter, and no changing the list the stream came from. Java's stream rules call such a lambda **stateless** (its answer does not depend on anything that changes while the stream runs) and **non-interfering** (it leaves the source alone).

Here is a lambda that breaks the rule. It writes to a list outside the stream. This is the pipeline from Lecture 15, Class Activity 3:

```java
List<Integer> seen = new ArrayList<>();
List<Integer> result = listOfIntegers.parallelStream()
        .map(e -> { seen.add(e); return e * 2; })
        .collect(Collectors.toList());
```

`parallelStream()` is `stream()` that may split the elements among several threads, so that they work at the same time (Module 4 teaches threads). An `ArrayList` is not safe for several threads to change at once, so `seen` can lose elements or throw an exception. The order of `seen` can also change from run to run. Even without `parallelStream`, a lambda like this is a trap: Java is allowed to skip stages it can prove do not change the result. For example, `.map(...).count()` on a list can skip the `map`, so its printing or adding never happens.

*(The pipeline is from Lecture 15, Class Activity 3. The question is built around the activity's questions, and the options are written for this lesson.)*

```quiz
In the pipeline above, what can go wrong with `seen`, and is `result` affected? Select all that are true.

- [x] `seen` can end up missing elements, or `add` can throw, because several threads change the same `ArrayList`.
- [x] The order of the elements in `seen` can change from run to run.
- [ ] `result` can come out in a different order from `listOfIntegers`. :: `collect` keeps the original order, even when the stream runs in parallel. `result` is fine.
- [ ] The code does not compile because `seen` is not `final`. :: `seen` is never given a new value, so it is effectively final, and a lambda may use it. The problem is that the list it points to is being changed.

> The lambda changes `seen`, a list outside itself, from several threads at once. That is the bug. `result` is correct, because the stream itself puts the results together safely. The fix is to let the pipeline carry the values: `.map(e -> e * 2)`, with nothing outside touched.
```

```code
title: Rewrite with no outside state
hint: The doubled values are the result of the pipeline. You do not need a separate list to hold them.
hint: Use `map` to double each number, and end with `toList()`.
hint: `return in.stream().map(e -> e * 2).toList();`
*From Lecture 15, Class Activity 3 (the last part).* Rewrite the pipeline so no lambda touches state outside itself.

Write `static List<Integer> doubleAll(List<Integer> in)`. It returns every number doubled, in the same order. Use one pipeline, no `seen` list and no `forEach`.

~~~starter
import java.util.*;

static List<Integer> doubleAll(List<Integer> in) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("doubleAll([1, 2, 3])", List.of(2, 4, 6), () -> doubleAll(List.of(1, 2, 3)));
Check.check("doubleAll([])", List.of(), () -> doubleAll(List.of()));
Check.check("doubleAll([5, -1])", List.of(10, -2), () -> doubleAll(List.of(5, -1)));
~~~
~~~solution
import java.util.*;

static List<Integer> doubleAll(List<Integer> in) {
    return in.stream().map(e -> e * 2).toList();
}
~~~
```

One more thing about `parallelStream()`. It does not make a pipeline faster by itself. Splitting the work, running it, and joining the results all cost time, so a small or cheap pipeline often gets **slower**. Check that a pipeline is correct first, with lambdas that touch no outside state. Only then measure whether parallel helps.

## Step 6: Put it together: predict seven pipelines

In `Predict.java`, you type what each pipeline returns, as a string. Do not run a stream to get the answer: the test checks that you did not. Work through each pipeline stage by stage: what is left after each one? When a test fails, it shows the real answer as `expected`. Before you copy it, re-read the pipeline and find the stage you got wrong.

```exercise
title: Predict seven pipelines
file: src/main/java/practice/streams/Predict.java
smoke: practice.streams.PredictSmokeTest
solution: solutions/Predict.java
```

## Recap

- A pipeline is lazy. Intermediate operations describe the work, and nothing runs until the terminal operation pulls elements through.
- Each element goes through all the stages before the next one starts. `findFirst` and `limit` can stop the stream early.
- The order of the stages changes the answer: `filter(...).limit(2)` and `limit(2).filter(...)` are different.
- `filter` and `map` are stateless. `distinct`, `sorted` and `limit` are stateful: they remember or hold elements, and `sorted` waits for all of them.
- Lambdas in a pipeline must use only their input and not change anything outside. `parallelStream()` is not automatically faster.
