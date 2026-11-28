# Course practice: collections

Practice for the Collections and generics unit: questions from Lecture 2 and Tutorial 4, some new ones, and, last and hardest, one problem from Lab 1. They use lists, maps, sets, stacks, queues and generics. Each official question is labelled with its source and quoted where the source has wording; the reference solutions behind the checks are new.

## From Lecture 2

**After Problem 3.** Lesson 2 of this unit asked Lecture 2's Problem 3 (student IDs and grades: a map from ID to grade). The next slide asks a follow-up.

```quiz
From Lecture 2, the slide after Problem 3: "What if we had to store lots of student data?"

Say each student has an ID (a whole number), a name and several grades, and you define a class `Student` that holds the name and the list of grades. Which type lets you find a student's data quickly from their ID?

- [ ] `List<Student>` :: Finding one student by ID means looking at the students one after another, until you meet the right one.
- [x] `Map<Integer, Student>`
- [ ] `Set<Student>` :: A set can say whether a student is in it, but it cannot hand you the student that goes with an ID.
- [ ] `Map<Student, Integer>` :: This looks up an ID from a student. You have the ID and want the student.

> You start from the ID and want the data that belongs to it, which is a lookup by key: `Map<Integer, Student>`. The `Student` object holds the rest of the details, so you do not need a separate map for names and another for grades. The lecture's own answer is "It depends?", then "A Map mapping IDs to a Student class?": the right choice depends on what you will ask of the data.
```

**Problem 4, bracket validation.** Lecture 2 sketches the stack method from lesson 4 of this unit, then asks: "What happens with `abc]`? Any other corner cases?"

```quiz
Here is a first attempt at the bracket checker. It follows the lecture's idea and nothing more. Characters that are not brackets are skipped.

~~~java
static boolean firstTry(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c == '[' || c == '{') {
            stack.push(c);
        } else if (c == ']' || c == '}') {
            char open = stack.pop();
            if (c == ']' && open != '[') return false;
            if (c == '}' && open != '{') return false;
        }
    }
    return true;
}
~~~

For which inputs does `firstTry` give a wrong answer or crash? Select all.

- [x] `"abc]"` :: The `]` makes it call `pop()` on an empty stack, which throws `NoSuchElementException`.
- [x] `"["` :: Nothing goes wrong inside the loop, so it returns `true`. But the `[` was never closed, so the answer should be `false`.
- [x] `"[{"` :: Both brackets stay open to the end. Nothing goes wrong inside the loop, so it returns `true`, but the answer should be `false`.
- [ ] `"[a]b"` :: The `a` and `b` are ignored, and the `[` is popped by the `]`. The attempt gives the right answer, `true`.
- [ ] `""` :: There is no bracket. The loop does nothing and `true` is right.

> The attempt has two holes: a closer when nothing is open (`"abc]"`), and openers left over at the end (`"["`, `"[{"`). The fixes are the two checks from the bracket lesson: `isEmpty()` before each `pop()`, and `stack.isEmpty()` at the end.
```

**Problem 5, k-th largest.** Lecture 2, Problem 5: "Given an array of integers a and an integer k, return the k-th largest element in the array." Its second example is the array `[3, 2, -2, 0, 2, 4, 5, 5, 6]` with `k = 4`, and the answer is `4`. Repeated values count separately: the largest values in order are 6, 5, 5, 4. This time the input is a `List<Integer>`.

```code
title: The k-th largest of a list
hint: Lesson 4 of this unit, Step 5, solved this for an array. A for-each loop works the same over a list.
hint: Keep a `PriorityQueue<Integer>` that never holds more than `k` values: after each `offer`, if the size goes above `k`, `poll()` removes the smallest.
hint: At the end, the smallest value left is the k-th largest.
From Lecture 2, Problem 5. Write `static int kthLargest(List<Integer> nums, int k)` that returns the k-th largest value, counting repeats separately. Assume `1 <= k <= nums.size()`.

For example, `kthLargest(List.of(5, 2, 1, 3, 6, 4), 2)` is `5`.

~~~starter
import java.util.*;

static int kthLargest(List<Integer> nums, int k) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("kthLargest([5, 2, 1, 3, 6, 4], 2)", 5, () -> kthLargest(List.of(5, 2, 1, 3, 6, 4), 2));
Check.check("kthLargest([3, 2, -2, 0, 2, 4, 5, 5, 6], 4)", 4, () -> kthLargest(List.of(3, 2, -2, 0, 2, 4, 5, 5, 6), 4));
Check.check("kthLargest([3, 2, -2, 0, 2, 4, 5, 5, 6], 9)", -2, () -> kthLargest(List.of(3, 2, -2, 0, 2, 4, 5, 5, 6), 9));
Check.check("kthLargest([8], 1)", 8, () -> kthLargest(List.of(8), 1));
Check.check("kthLargest([1000, 1000, 1], 2)", 1000, () -> kthLargest(List.of(1000, 1000, 1), 2));
~~~
~~~solution
import java.util.*;

static int kthLargest(List<Integer> nums, int k) {
    Queue<Integer> pq = new PriorityQueue<>();
    for (int x : nums) {
        pq.offer(x);
        if (pq.size() > k) {
            pq.poll();
        }
    }
    return pq.peek();
}
~~~
```

## From Tutorial 4: Why use generics?

```quiz
From Tutorial 4, slide 62, "Why use Generics?". Which are benefits of generics? Select all.

- [x] Type safety at compile time: a wrong type is caught before the program runs.
- [x] No need for an explicit cast in many cases, such as `String s = box.get();`.
- [x] Clearer code: `Box<String>` shows what it holds, so you depend less on variable names like `boxStr`.
- [ ] A wrong type in a box is found when the program runs, so the error message is clearer. :: That is what happens **without** generics: a wrong cast throws `ClassCastException` when the line runs. Generics move the check to compile time.
- [ ] `List<int>` becomes legal. :: Type arguments must still be object types, so you write `List<Integer>`.

> The three right options are the three benefits Tutorial 4 lists: the compiler checks types, you write fewer casts, and the type in the name tells the reader what the thing holds. A wrong type is caught before the program runs, not while it runs, and primitives are still not allowed.
```

## New questions

```code
title: Reverse the words
hint: Split the text into words with `text.split(" ")` (Unit 1, lesson 5 "Strings and characters", Step 1), which gives an array of words.
hint: Push each word onto a `Deque<String>`. Popping them gives the last word first.
hint: Pop them into a `StringBuilder`, putting a single space between words (not after the last one), and return `toString()`.
Write `static String reverseWords(String text)` that returns the words of `text` in reverse order, separated by single spaces. The words in `text` are separated by single spaces too. The answer has no space at the start or the end. An empty string gives an empty string. Use a stack.

For example, `reverseWords("one two three")` is `"three two one"`.

~~~starter
import java.util.*;

static String reverseWords(String text) {
    return text;
}
~~~
~~~check
import java.util.*;
Check.check("reverseWords(\"one two three\")", "three two one", () -> reverseWords("one two three"));
Check.check("reverseWords(\"hello\")", "hello", () -> reverseWords("hello"));
Check.check("reverseWords(\"\")", "", () -> reverseWords(""));
Check.check("reverseWords(\"a b\")", "b a", () -> reverseWords("a b"));
~~~
~~~solution
import java.util.*;

static String reverseWords(String text) {
    if (text.isEmpty()) {
        return "";
    }
    Deque<String> stack = new ArrayDeque<>();
    for (String w : text.split(" ")) {
        stack.push(w);
    }
    StringBuilder sb = new StringBuilder();
    while (!stack.isEmpty()) {
        sb.append(stack.pop());
        if (!stack.isEmpty()) {
            sb.append(" ");
        }
    }
    return sb.toString();
}
~~~
```

```quiz
What does the last line print?

~~~java
List<Integer> a = new ArrayList<>(List.of(10, 20, 30, 1, 2));
a.remove(1);
a.remove(Integer.valueOf(1));
a.remove(0);
System.out.println(a);
~~~

Type exactly what Java prints, brackets included.

= [30, 2]
hint: `a.remove(1)` with a plain number removes the element at index 1. Write the list after each line.
hint: After the first line: `[10, 30, 1, 2]`. `remove(Integer.valueOf(1))` removes the value `1`, and `remove(0)` removes the element at index 0.

> `remove(1)` is an index, so `20` goes: `[10, 30, 1, 2]`. `remove(Integer.valueOf(1))` is a value, so the `1` goes: `[10, 30, 2]`. `remove(0)` is an index again, so the `10` goes: `[30, 2]`.
```

```code
title: Scores per name
hint: The result is a `Map<String, List<Integer>>`. Make a `HashMap`.
hint: Loop `i` over the positions. The key is `names.get(i)` and the score is `scores.get(i)`.
hint: If the map has no list for the name, `put` a new `ArrayList` first. Then `get(name).add(score)`.
Two lists of the same length go together by position: `names.get(i)` scored `scores.get(i)`. Write `static Map<String, List<Integer>> scoresByName(List<String> names, List<Integer> scores)` that returns, for each name, the list of that name's scores in the order they appear. A name can appear more than once.

For example, names `[ann, bob, ann]` and scores `[5, 7, 9]` give `{ann=[5, 9], bob=[7]}`.

~~~starter
import java.util.*;

static Map<String, List<Integer>> scoresByName(List<String> names, List<Integer> scores) {
    return new HashMap<>();
}
~~~
~~~check
import java.util.*;
Check.check("scoresByName([ann, bob, ann], [5, 7, 9])", Map.of("ann", List.of(5, 9), "bob", List.of(7)), () -> scoresByName(List.of("ann", "bob", "ann"), List.of(5, 7, 9)));
Check.check("scoresByName([], [])", Map.of(), () -> scoresByName(List.of(), List.of()));
Check.check("scoresByName([x, x, x], [3, 2, 1])", Map.of("x", List.of(3, 2, 1)), () -> scoresByName(List.of("x", "x", "x"), List.of(3, 2, 1)));
Check.check("scoresByName([p, q], [1000, 1000])", Map.of("p", List.of(1000), "q", List.of(1000)), () -> scoresByName(List.of("p", "q"), List.of(1000, 1000)));
~~~
~~~solution
import java.util.*;

static Map<String, List<Integer>> scoresByName(List<String> names, List<Integer> scores) {
    Map<String, List<Integer>> out = new HashMap<>();
    for (int i = 0; i < names.size(); i++) {
        String name = names.get(i);
        if (!out.containsKey(name)) {
            out.put(name, new ArrayList<>());
        }
        out.get(name).add(scores.get(i));
    }
    return out;
}
~~~
```

```code
title: Are all the values different?
hint: A set drops repeats. Put the list's values into a set and compare sizes.
hint: If the set is smaller than the list, some value was dropped, so something repeated.
hint: A `HashSet` of `T` built from the list works for any type `T`; the method body never needs to know what `T` is.
Write `static <T> boolean allDistinct(List<T> list)` that returns `true` when no value appears twice in `list`. An empty list is all distinct.

For example, `allDistinct(List.of(1, 2, 3))` is `true` and `allDistinct(List.of("a", "b", "a"))` is `false`.

~~~starter
import java.util.*;

static <T> boolean allDistinct(List<T> list) {
    return false;
}
~~~
~~~check
import java.util.*;
Check.check("allDistinct([1, 2, 3])", true, () -> allDistinct(List.of(1, 2, 3)));
Check.check("allDistinct([a, b, a])", false, () -> allDistinct(List.of("a", "b", "a")));
Check.check("allDistinct([])", true, () -> allDistinct(List.of()));
Check.check("allDistinct([1000, 1000])", false, () -> allDistinct(List.of(1000, 1000)));
~~~
~~~solution
import java.util.*;

static <T> boolean allDistinct(List<T> list) {
    return new HashSet<>(list).size() == list.size();
}
~~~
```

```quiz
A print server receives print jobs from many users. They must be printed one at a time, in the same order they arrived. Which collection should hold the waiting jobs?

- [ ] A stack (`Deque` with `push` and `pop`) :: A stack hands out the newest job first. A user who sent a job early could wait forever while newer jobs jump ahead.
- [x] A queue (`Queue` with `offer` and `poll`)
- [ ] A `Set` :: A set has no order, and it would merge two identical jobs into one.
- [ ] A `PriorityQueue` of the jobs :: It hands out the smallest value, which is not the same as the earliest. It would only be right if the jobs were ranked by arrival time.

> First come, first served is a queue: `offer` adds a job at the back and `poll` takes the oldest from the front. A stack does the opposite (last in, first out), as in an undo history.
```

## From Lab 1 (LB1.2): Addition closure

The lab's problem, in its own words:

> You are given a List of Integers, listInt, and another integer n. We will define closure under addition for listInt to mean that for any two distinct values of i and j, (listInt[i]+listInt[j]) % n is in listInt or k * n + (listInt[i]+listInt[j]) % n (for some int k) is in listInt.
>
> Your goal is to determine if a given List of Integers is closed under addition for some modulus n. You will implement a method, isClosed, that will return true if a List is closed under addition for a given n and false otherwise.

In plain words: look at every pair of **different positions** `i` and `j` in the list (the two values can be equal, as in `[1, 1]`). Add the two values, then take the remainder after dividing by `n`. Call it `r`. The list must contain `r`, or any number `k * n + r` for a whole number `k`. That is the same as "the list contains a value with the same remainder as `r`". If every pair passes, the list is closed.

The trap is a negative remainder. In Java, `-1 % 2` is `-1`, but the value `1` has the same remainder as `-1` in the lab's sense, because `-1 = (-1) * 2 + 1`. `Math.floorMod(x, n)` (Unit 1, lesson 2 "Static methods", Step 5) always gives `0` up to `n - 1`.

Why does `floorMod` settle it? `k * n + r` for a whole number `k` means `r` plus or minus any number of `n`s. With `n = 2` and `r = -1` that is `..., -3, -1, 1, 3, ...`: every odd number. Those are exactly the numbers whose `floorMod(x, 2)` is `1`, the same as `floorMod(-1, 2)`. In general, the list passes for a pair when it contains a value `x` with `Math.floorMod(x, n) == Math.floorMod(sum, n)`. A list with fewer than two values has no pairs, so it is closed.

Example 1 by hand: the list is `[-1, 0, 1]` and `n = 2`.

```text
-1 + 0 = -1   floorMod(-1, 2) = 1.   Is there a value with floorMod 1? yes: -1 (and 1)
-1 + 1 =  0   floorMod(0, 2) = 0.    yes: 0
 0 + 1 =  1   floorMod(1, 2) = 1.    yes
every pair passes, so the answer is true
```

```code
title: Addition closure
hint: You need every pair of positions, so use two loops: `i` from 0, and `j` from `i + 1`.
hint: For each pair, work out the `floorMod` of the sum. Then you need a yes/no answer: does any value of the list have the same `floorMod`? A third loop with a `boolean found` answers it.
hint: If no value matches for some pair, return `false` straight away. If every pair passes, return `true` after the loops.
From Lab 1 (LB1.2). Write `static boolean isClosed(List<Integer> listInt, int n)` as described above. Assume `n > 0`. The checks run all eight examples from the lab; the lab's own note on the first is "(-1 + 0) % 2 = -1; (-1 + 1) % 2 = 0, (0 + 1) % 2 = 1."

~~~starter
import java.util.*;

static boolean isClosed(List<Integer> listInt, int n) {
    return true;
}
~~~
~~~check
import java.util.*;
Check.check("isClosed([-1, 0, 1], 2)", true, () -> isClosed(List.of(-1, 0, 1), 2));
Check.check("isClosed([-2, 3], 4)", false, () -> isClosed(List.of(-2, 3), 4));
Check.check("isClosed([1, 1, 0], 2)", true, () -> isClosed(List.of(1, 1, 0), 2));
Check.check("isClosed([1, 1], 3)", false, () -> isClosed(List.of(1, 1), 3));
Check.check("isClosed([1, 1, 2], 2)", true, () -> isClosed(List.of(1, 1, 2), 2));
Check.check("isClosed([0, 1, 1, 2], 2)", true, () -> isClosed(List.of(0, 1, 1, 2), 2));
Check.check("isClosed([0, 1, 100, 50, 50], 100)", false, () -> isClosed(List.of(0, 1, 100, 50, 50), 100));
Check.check("isClosed([0, 1, 100, 50, 50], 50)", true, () -> isClosed(List.of(0, 1, 100, 50, 50), 50));
~~~
~~~solution
import java.util.*;

static boolean isClosed(List<Integer> listInt, int n) {
    for (int i = 0; i < listInt.size(); i++) {
        for (int j = i + 1; j < listInt.size(); j++) {
            int want = Math.floorMod(listInt.get(i) + listInt.get(j), n);
            boolean found = false;
            for (int x : listInt) {
                if (Math.floorMod(x, n) == want) {
                    found = true;
                }
            }
            if (!found) {
                return false;
            }
        }
    }
    return true;
}
~~~
```
