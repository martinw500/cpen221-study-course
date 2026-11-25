# Module 3 practice

Mixed questions on everything in Module 3: recursion, recursive datatypes and binary search trees, lambdas and streams. They are new questions in the shape of the quiz ones. Trace each one on paper before you answer.

At the end there is a programming question on binary search trees, the topic that trips up the most people on the tree question.

## Recursion

```quiz
What does `h(13)` return?

~~~java
int h(int n) {
    if (n <= 1) return n;
    return h(n / 2) + n % 2;
}
~~~
= 3
> h(13) = h(6) + 1. h(6) = h(3) + 0. h(3) = h(1) + 1 = 2. So h(6) = 2 and h(13) = 3. It counts the 1 bits in the binary form of n: 13 is 1101.
```

```quiz
What does `p(3)` print?

~~~java
void p(int n) {
    if (n == 0) return;
    System.out.print(n);
    p(n - 1);
    System.out.print(n);
}
~~~
= 321123
> The first print runs on the way down (3, 2, 1), and the second runs on the way back up (1, 2, 3). Each call prints its own `n` twice, around everything its smaller call prints.
```

```quiz
Which calls never finish normally? Select all.

~~~java
int f(int n) {
    if (n == 10) return 0;
    return 1 + f(n + 3);
}
~~~
- [ ] `f(1)`
- [x] `f(2)`
- [ ] `f(10)`
- [x] `f(13)`
> f(1) goes 1, 4, 7, 10 and stops. f(10) stops at once. f(2) goes 2, 5, 8, 11, ... and jumps over 10. f(13) starts past 10 and only grows. Both keep calling until the stack runs out: `StackOverflowError`. Every call must get closer to the base case, and "closer" has to actually land on it.
```

```quiz
A recursive method calls itself twice on `n - 1` (like naive Fibonacci, but both calls on `n - 1`). Roughly how many calls does `f(20)` make, without memoization?
- [ ] About 20
- [ ] About 400
- [x] About two million
- [ ] About 40
> Each call makes two more, so the calls double at every level: 1 + 2 + 4 + ... + 2^20, about 2 million. That is exponential growth. If both calls are on the same `n - 1`, compute it once and reuse the result: then it is only about 20 calls.
```

## Recursive datatypes and BSTs

Trees below are written as `value(left, right)`, with `-` for an empty side.

```quiz
Which trees are valid binary search trees (everything left of a node is smaller, everything right is bigger)? Select all.
- [x] `8(4(2, 6), 12)`
- [ ] `8(4(-, 9), 12)`
- [ ] `8(4, 12(7, -))`
- [x] `8(-, 12(10, -))`
> In the second, 9 is right of 4 (fine for 4) but inside 8's left subtree, and 9 > 8. In the third, 7 is left of 12 (fine for 12) but inside 8's right subtree, and 7 < 8. Checking each node only against its own children misses both. The BST rule is about whole subtrees.
```

```quiz
You insert 5, 2, 8, 1, 9, 3 (in that order) into an empty BST. What is its height, counting values on the longest path?
= 3
> 5 is the root. 2 goes left, 8 goes right. 1 goes left of 2, 9 goes right of 8, 3 goes right of 2. Every path from the root has 3 values (for example 5, 2, 1). If you inserted 1, 2, 3, 5, 8, 9 in sorted order instead, you would get a chain of height 6.
```

```quiz
In that same tree (root 5, left 2 with children 1 and 3, right 8 with right child 9), you remove 5 using the usual rule: replace it with the smallest value in its right subtree. What is the new root?
= 8
> The right subtree is 8 with a right child 9. Its smallest value is 8 (it has no left child). 8 becomes the root, and 8 is removed from the right subtree, which leaves just 9. Everything left of the root (1, 2, 3) is still smaller than 8.
```

```quiz
`NumTree` is an interface with classes `Nil` and `Branch`. Inside `Branch`, the line `return left.countAbove(x) + right.countAbove(x) + (value > x ? 1 : 0);` fails with "The method countAbove(int) is undefined for the type NumTree". What is the fix?
- [x] Declare `int countAbove(int x);` in the `NumTree` interface, and implement it in `Nil` (return 0) and in `Branch`
- [ ] Make `countAbove` `static` in `Branch`
- [ ] Cast: `((Branch) left).countAbove(x)`
- [ ] Write `countAbove` only in `Nil`
> `left` has the compile-time type `NumTree`, so the compiler only allows methods declared in `NumTree`. Making it static would stop it being called on each subtree. The cast would crash with `ClassCastException` whenever `left` is a `Nil`.
```

## Lambdas and streams

```quiz
What does this print? (Write the letters with no spaces.)

~~~java
Stream.of("a", "bb", "ccc")
      .filter(s -> { System.out.print("F" + s); return s.length() > 1; })
      .map(s -> { System.out.print("M" + s); return s; })
      .findFirst();
~~~
= FaFbbMbb
> Elements go through the pipeline one at a time. "a" is filtered and rejected. "bb" passes the filter, then goes through `map`. `findFirst` now has its answer, so "ccc" is never even looked at. If you wrote FaFbbFcccMbbMccc, you ran the stages one after the other.
```

```quiz
What does this print?

~~~java
List.of(1, 2, 3).stream()
    .map(x -> { System.out.print(x); return x * 2; });
~~~
- [x] Nothing
- [ ] `123`
- [ ] `246`
> There is no terminal operation, so nothing runs. `map` only describes work. Add `.toList()` and it prints `123`.
```

```quiz
`nums` is a `List<Integer>`. Which lines compile? Select all.
- [x] `Integer a = nums.stream().reduce(0, Integer::sum);`
- [ ] `int b = nums.stream().reduce(Integer::sum);`
- [x] `Optional<Integer> c = nums.stream().reduce(Integer::max);`
- [x] `int d = nums.stream().reduce(Integer::max).orElse(0);`
> With a starting value, `reduce` returns a plain value. Without one, it returns an `Optional`, because the stream might be empty, so it cannot be stored straight into an `int`. `orElse(0)` takes the value out of the `Optional`.
```

```quiz
Which functions are safe to use with `reduce`, because they are associative? Select all.
- [x] `(a, b) -> a + b`
- [x] `(a, b) -> Math.max(a, b)`
- [x] `(s, t) -> s + t` on strings
- [ ] `(a, b) -> a - b`
- [ ] `(a, b) -> (a + b) / 2`
> Associative means `(a op b) op c` equals `a op (b op c)`. Adding, max, and joining strings all are. (Joining is not commutative, but it does not need to be.) Subtraction is not: (5 - 3) - 1 = 1, but 5 - (3 - 1) = 3. Averaging pairs is not either: avg(avg(0, 4), 8) = 5, but avg(0, avg(4, 8)) = 3.
```

```quiz
What does this return?

~~~java
List<List<Integer>> ll = List.of(List.of(1, 2), List.of(3), List.of());
ll.stream().flatMap(List::stream).map(x -> x * 10).toList();
~~~
= [10, 20, 30]
= 10, 20, 30
> `flatMap` turns each inner list into a stream and joins them into one: 1, 2, 3. The empty list adds nothing. Then `map` multiplies each by 10. With `map(List::stream)` instead, you would get a stream of streams.
```

```quiz
`students` is a `List<Student>` with `getName()` and `getGrade()`. Which pipeline gives "the names of students with a grade of at least 80, alphabetical, with no repeats"?
- [ ] `students.stream().map(Student::getName).filter(s -> s.getGrade() >= 80).distinct().sorted().toList()`
- [x] `students.stream().filter(s -> s.getGrade() >= 80).map(Student::getName).distinct().sorted().toList()`
- [ ] `students.stream().filter(s -> s.getGrade() > 80).map(Student::getName).sorted().toList()`
- [ ] `students.stream().sorted().filter(s -> s.getGrade() >= 80).map(Student::getName).toList()`
> Filter on the grade **before** mapping to names: after `map`, the stream holds `String`s, which have no `getGrade()`, so the first one does not compile. The third uses `> 80` (drops exactly 80) and keeps repeats. The fourth sorts students, not names (and `Student` may not even be sortable), and keeps repeats.
```

```quiz
What does this return when `words` is `[apple, kiwi]`?

~~~java
words.stream().filter(w -> w.startsWith("z")).findFirst().orElse("none")
~~~
= none
> No word starts with "z", so `findFirst` returns an empty `Optional`, and `orElse` gives the fallback. If you had called `.get()` instead, it would throw `NoSuchElementException`.
```

## Programming question

An immutable binary search tree, written as an interface and two classes, like the tree question on the quiz. Fill in both `Leaf` and `Node`. `contains` and `countBetween` should use the search-tree order to skip the side that cannot hold the answer. The hard part is `remove` on a node with two children; the hint is at the top of `Node.java`.

```exercise
title: An immutable binary search tree
file: src/main/java/practice/bst/Node.java
smoke: practice.bst.BstSmokeTest
grade: practice.bst.BstGradeTest
solution: solutions/bst/Node.java
```
