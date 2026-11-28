# Stacks, queues and choosing a collection

```video
KInG04mAjO0 | Learn Stack data structures in 10 minutes · Bro Code · 10 min
nqXaPZi99JI | Learn Queue data structures in 10 minutes · Bro Code · 10 min
7z_HXFZqXqc | Learn Priority Queue data structures in 5 minutes · Bro Code · 5 min
```

By the end of this lesson you can pick the right collection for a problem, use `ArrayDeque` as a stack and as a queue, use a `PriorityQueue` to get the smallest value first, and solve a problem by choosing the collection that fits it.

## Step 1: Pick the collection from the question

Lecture 2's message is: "Choosing the right data abstraction enables clear expression of our ideas." A **data abstraction** is a kind of collection described by what you can do with it, such as a list, a set or a map. You choose one by asking what you will do with the data.

- Keep values in order, repeats allowed, find them by position: a `List`.
- Keep each different value once, ask "is it there?": a `Set`.
- Find a value by some key: a `Map`.

```quiz
From Lecture 2, Problem 1: "You want to implement a system that collects data from a sensor periodically (e.g., a camera that counts the number of people in a room every hour). How would you organize this data?"

- [x] A `List`, since the readings come in order and the same count can repeat.
- [ ] A `Set` :: A set drops repeats. If 3 people are counted in two different hours, a set would keep only one `3` and lose the hour.
- [ ] A `Map` from each reading to its hour :: Two hours with the same count would share one key, and the earlier hour would be lost.

> The readings arrive one after another, in time order, and the same number can come twice. That is a list: it keeps order and keeps repeats.
```

```quiz
From Lecture 2, Problem 2: "You want to keep track of unique words in a document. How would you organize this data?"

- [ ] A `List` :: A list keeps every repeat, so you would have to check `contains` yourself each time, and that check looks through the whole list (lesson 3 of this unit, Step 5).
- [x] A `Set`
- [ ] A `Map` from each word to its position :: A word can appear at many positions, and you do not need positions at all.

> "Unique" is exactly what a set does: `add` ignores a word it already has, and `contains` is fast. (A map is for when you also want a value for each word.)
```

## Step 2: A stack: last in, first out

A **stack** is a pile. You can only add to the top and take from the top, so the last value in is the first value out. Think of a stack of plates.

In Java, use `ArrayDeque` for a stack, with the type `Deque` on the left (said "deck"). A stack prints top first, like a list: `[c, b, a]`. As with `List` and `ArrayList`, the left side names what you can do and the right side is one way to do it. Java also has an old class called `Stack`. It still works, but new code uses `ArrayDeque`.

```java
import java.util.*;

Deque<String> stack = new ArrayDeque<>();
stack.push("a");        // stack, top first: [a]
stack.push("b");        // [b, a]
stack.push("c");        // [c, b, a]
stack.peek()            // "c": look at the top, do not remove it
stack.pop()             // "c": remove and return the top.  now [b, a]
stack.isEmpty()         // false
stack.size()            // 2
```

`pop()` on an empty stack throws `NoSuchElementException`, so check `isEmpty()` first. `peek()` on an empty stack returns `null`.

```quiz
What does the last line print?

~~~java
Deque<String> s = new ArrayDeque<>();
s.push("a");
s.push("b");
s.push("c");
s.pop();
s.push("d");
System.out.println(s.pop() + s.pop() + s.peek());
~~~

= dba
hint: Write the stack, top first, after each line. After the three pushes it is `[c, b, a]`.
hint: `pop()` removes `c`, then `push("d")` gives `[d, b, a]`. The last line pops `d`, then pops `b`, then peeks at `a`.

> The stack after the first five lines is `[d, b, a]`, top first. The expression pops `d`, pops `b`, and peeks at `a` without removing it, so it prints `dba`.
```

```code
title: Reverse with a stack
hint: Push each character of `s` onto a `Deque<Character>`, going from left to right with `s.charAt(i)`.
hint: The last character pushed is on top, so popping gives the characters in reverse.
hint: Keep popping while the stack is not empty, and `append` each popped character to a `StringBuilder` (Unit 1, lesson 5 "Strings and characters", Step 4).
Write `static String reverse(String s)` that returns `s` backwards, using a stack. Push the characters from left to right, then pop them all. The stack is a `Deque<Character>`, and `char` values are boxed into `Character`s for you, as `int`s are into `Integer`s.

For example, `reverse("abc")` is `"cba"`, and `reverse("")` is `""`.

~~~starter
import java.util.*;

static String reverse(String s) {
    return s;
}
~~~
~~~check
import java.util.*;
Check.check("reverse(\"abc\")", "cba", () -> reverse("abc"));
Check.check("reverse(\"\")", "", () -> reverse(""));
Check.check("reverse(\"a\")", "a", () -> reverse("a"));
Check.check("reverse(\"stack\")", "kcats", () -> reverse("stack"));
~~~
~~~solution
import java.util.*;

static String reverse(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    for (int i = 0; i < s.length(); i++) {
        stack.push(s.charAt(i));
    }
    StringBuilder sb = new StringBuilder();
    while (!stack.isEmpty()) {
        sb.append(stack.pop());
    }
    return sb.toString();
}
~~~
```

## Step 3: Matching brackets with a stack

From Lecture 2, Problem 4. A string may contain the brackets `[`, `]`, `{` and `}`. It is **valid** if every opening bracket is closed by the same kind of bracket, in the right order. So `"ab{c]"` is invalid (a `{` was closed by `]`), and `"[1{2]34}"` is invalid (the `{` is still open when `]` arrives).

Why a stack? In `"[1{2]34}"` the `{` was opened after the `[`, so it must be closed before the `]`. The bracket you must close next is always the one you opened most recently: last in, first out. Lecture 2's idea: walk through the string. Push each opening bracket. For a closing bracket, pop the top and see if it is the matching opener.

```text
"ab{c]"          a, b, c: ignore other characters
  {              push {         stack: [{]
  ]              pop gives {, but ] needs [  ->  invalid
```

The corner cases are what break a first attempt:

- A closing bracket when the stack is empty, as in `"abc]"`. There is nothing to pop, and the string is invalid.
- Brackets left open at the end, as in `"["`. The loop finishes without a mistake, but the stack is not empty, so the string is invalid.

When you pop, store the result in a plain `char` first (`char open = stack.pop();`) and compare that. A `Character` is an object, so like `Integer` (lesson 1 of this unit, Step 4), `==` on two `Character`s compares objects. Unboxed into a `char`, `==` compares the characters themselves.

```code
title: Are the brackets balanced?
hint: Go through the characters. Push `[` and `{`. Ignore characters that are not brackets.
hint: For `]` or `}`: if the stack is empty, return `false`. Otherwise pop, and return `false` unless it is the matching opener (`[` for `]`, `{` for `}`).
hint: After the loop, return `stack.isEmpty()`, so that an unclosed `[` makes the answer `false`.
Write `static boolean isBalanced(String s)` that returns `true` when every `[` and `{` in `s` is closed by the matching bracket in the right order, and `false` otherwise. Other characters are ignored. The empty string is valid. Handle both corner cases above.

For example, `isBalanced("ab{cde[fg]h{ij}k}")` is `true`, and `isBalanced("ab{c]")` is `false`.

~~~starter
import java.util.*;

static boolean isBalanced(String s) {
    return true;
}
~~~
~~~check
import java.util.*;
Check.check("isBalanced(\"ab{cde[fg]h{ij}k}\")", true, () -> isBalanced("ab{cde[fg]h{ij}k}"));
Check.check("isBalanced(\"ab{c]\")", false, () -> isBalanced("ab{c]"));
Check.check("isBalanced(\"[1{2]34}\")", false, () -> isBalanced("[1{2]34}"));
Check.check("isBalanced(\"abc]\")", false, () -> isBalanced("abc]"));
Check.check("isBalanced(\"[\")", false, () -> isBalanced("["));
Check.check("isBalanced(\"\")", true, () -> isBalanced(""));
Check.check("isBalanced(\"[]{}\")", true, () -> isBalanced("[]{}"));
Check.check("isBalanced(\"{[}]\")", false, () -> isBalanced("{[}]"));
Check.check("isBalanced(\"no brackets\")", true, () -> isBalanced("no brackets"));
~~~
~~~solution
import java.util.*;

static boolean isBalanced(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c == '[' || c == '{') {
            stack.push(c);
        } else if (c == ']' || c == '}') {
            if (stack.isEmpty()) {
                return false;
            }
            char open = stack.pop();
            if (c == ']' && open != '[') {
                return false;
            }
            if (c == '}' && open != '{') {
                return false;
            }
        }
    }
    return stack.isEmpty();
}
~~~
```

```quiz
A version of `isBalanced` forgets to check `stack.isEmpty()` before calling `pop()` on a closing bracket. For which inputs does it throw `NoSuchElementException`? Select all.

- [x] `"abc]"`
- [x] `"]["`
- [ ] `"[["` :: There is no closing bracket at all, and `pop()` is only called for a closing bracket, so it is never called. This input is invalid for another reason: two brackets are left open at the end.
- [ ] `"[]"` :: The `[` is pushed first, so the stack is not empty when `]` arrives.

> `pop()` throws when the stack is empty. In `"abc]"` and `"]["` a closing bracket comes while nothing is open, so the stack is empty. `"[["` never pops, and `"[]"` pops a bracket that was pushed. That is why a closing bracket on an empty stack needs its own check.
```

## Step 4: A queue: first in, first out

A **queue** is a line of people. New values join at the back, and values leave from the front, so the first value in is the first value out. Use `Queue` on the left and `ArrayDeque` on the right again.

```java
Queue<String> line = new ArrayDeque<>();
line.offer("ann");      // [ann]          offer: join at the back
line.offer("bob");      // [ann, bob]
line.offer("cy");       // [ann, bob, cy]
line.peek()             // "ann": the front, not removed
line.poll()             // "ann": leave from the front.  now [bob, cy]
line.size()             // 2
```

`poll()` on an empty queue does not throw: it returns `null`. So check `isEmpty()` before you use what `poll()` returns. A queue prints front first, like a list: `[bob, cy]`.

```quiz
What is `q` after the last line?

~~~java
Queue<String> q = new ArrayDeque<>();
q.offer("a");
q.offer("b");
q.offer("c");
q.poll();
q.offer("d");
q.poll();
~~~

Type it as Java prints it, front first, brackets included.

= [c, d]
hint: `poll()` removes from the front, and `offer` adds at the back. Write the queue after each line.
hint: After three offers it is `[a, b, c]`. The first `poll` removes `a`, the `offer` adds `d` at the back, and the second `poll` removes `b`.

> The queue goes `[a, b, c]`, then `[b, c]`, then `[b, c, d]`, then `[c, d]`. The first values in (`a`, then `b`) are the first to leave.
```

```code
title: Serve the line
hint: This is a line, so the first person to join must be served first. Use a `Queue`.
hint: For a name, `offer` it. For `"next"`, `poll` the front, but only if the queue is not empty.
hint: Add each polled name to the result list. Return the result after all events.
Write `static List<String> served(List<String> events)`. Each event is either a name, who joins the back of the line, or the word `"next"`, which serves the person at the front (nothing happens if the line is empty). Return the names in the order they were served.

For example, `["ann", "bob", "next", "cy", "next"]` gives `[ann, bob]`.

~~~starter
import java.util.*;

static List<String> served(List<String> events) {
    return new ArrayList<>();
}
~~~
~~~check
import java.util.*;
Check.check("served([ann, bob, next, cy, next])", List.of("ann", "bob"), () -> served(List.of("ann", "bob", "next", "cy", "next")));
Check.check("served([next, a, next, next])", List.of("a"), () -> served(List.of("next", "a", "next", "next")));
Check.check("served([a, b, c])", List.of(), () -> served(List.of("a", "b", "c")));
Check.check("served([a, b, c, next, next, next])", List.of("a", "b", "c"), () -> served(List.of("a", "b", "c", "next", "next", "next")));
~~~
~~~solution
import java.util.*;

static List<String> served(List<String> events) {
    Queue<String> line = new ArrayDeque<>();
    List<String> out = new ArrayList<>();
    for (String e : events) {
        if (e.equals("next")) {
            if (!line.isEmpty()) {
                out.add(line.poll());
            }
        } else {
            line.offer(e);
        }
    }
    return out;
}
~~~
```

## Step 5: A priority queue: smallest first

A `PriorityQueue` looks like a queue, but `poll()` always removes the **smallest** value, not the oldest. You can `offer` values in any order.

```java
Queue<Integer> pq = new PriorityQueue<>();
pq.offer(5);
pq.offer(2);
pq.offer(9);
pq.peek()       // 2: the smallest, not removed
pq.poll()       // 2: removed.  now the smallest is 5
pq.poll()       // 5
pq.size()       // 1
```

Do not print a `PriorityQueue` and expect sorted output. Only `peek()` and `poll()` promise the smallest value; the rest is in no useful order.

Lecture 2, Problem 5 uses this. To find the **k-th largest** value of an array, keep a priority queue that holds only the `k` largest values seen so far. Each time its size goes above `k`, `poll()` removes the smallest, which can no longer be among the `k` largest. When you finish, the smallest of the `k` largest values, `peek()`, is the k-th largest.

```text
a = [5, 2, 1, 3, 6, 4], k = 2
offer 5            queue {5}
offer 2            queue {2, 5}
offer 1            size 3 > 2, poll 1:   {2, 5}
offer 3            size 3 > 2, poll 2:   {3, 5}
offer 6            size 3 > 2, poll 3:   {5, 6}
offer 4            size 3 > 2, poll 4:   {5, 6}
peek() is 5: the 2nd largest
```

```code
title: The k-th largest
hint: Make a `Queue<Integer>` with `new PriorityQueue<>()`.
hint: Follow the trace: after each `offer`, if the queue holds more than `k` values, take out the smallest once.
hint: When the loop ends, the queue holds the `k` largest values, and the smallest of them is the answer. Repeats count: in `[5, 5, 1]` the 2nd largest is `5`.
Write `static int kthLargest(int[] a, int k)` that returns the k-th largest element of `a`, counting repeated values separately. Use the method above: a priority queue that never keeps more than `k` values. Assume `1 <= k <= a.length`.

For example, `kthLargest(new int[]{5, 2, 1, 3, 6, 4}, 2)` is `5`. For `{3, 2, -2, 0, 2, 4, 5, 5, 6}` with `k = 4` the answer is `4`, because the largest values in order are 6, 5, 5, 4.

~~~starter
import java.util.*;

static int kthLargest(int[] a, int k) {
    return 0;
}
~~~
~~~check
import java.util.*;
Check.check("kthLargest({5, 2, 1, 3, 6, 4}, 2)", 5, () -> kthLargest(new int[]{5, 2, 1, 3, 6, 4}, 2));
Check.check("kthLargest({3, 2, -2, 0, 2, 4, 5, 5, 6}, 4)", 4, () -> kthLargest(new int[]{3, 2, -2, 0, 2, 4, 5, 5, 6}, 4));
Check.check("kthLargest({7}, 1)", 7, () -> kthLargest(new int[]{7}, 1));
Check.check("kthLargest({4, 9, 2}, 1)", 9, () -> kthLargest(new int[]{4, 9, 2}, 1));
Check.check("kthLargest({4, 9, 2}, 3)", 2, () -> kthLargest(new int[]{4, 9, 2}, 3));
Check.check("kthLargest({5, 5, 1}, 2)", 5, () -> kthLargest(new int[]{5, 5, 1}, 2));
~~~
~~~solution
import java.util.*;

static int kthLargest(int[] a, int k) {
    Queue<Integer> pq = new PriorityQueue<>();
    for (int x : a) {
        pq.offer(x);
        if (pq.size() > k) {
            pq.poll();
        }
    }
    return pq.peek();
}
~~~
```

## Step 6: Put it together: choose the collection

This time the prompt does not say which collection to use. Think about what leaves first.

A browser keeps a history. Visiting a page adds it. The **back** button removes the page you are on and shows the one you were on before it.

The page you leave is the one you visited most recently, so the newest value must be the first to leave. Pick the collection (list, set, stack, queue or priority queue) that does that, and the checks will tell you if it was the wrong one.

```code
title: Browser history
hint: The newest page must be the first to leave. Which collection from this lesson is last in, first out?
hint: A stack. For a page name, `push` it. For `"back"`, `pop`, but only when the stack is not empty.
hint: The page you are on is the top of the stack, which `peek()` shows without removing it. An empty stack means `"(none)"`.
Write `static String currentPage(List<String> events)`. Each event is either a page name, which you visit, or the word `"back"`, which removes the page you are on (nothing happens if you have not visited any page). Return the page you are on after all the events, or `"(none)"` if there is none.

For example, `["a", "b", "c", "back"]` gives `"b"`, and `["a", "back", "back"]` gives `"(none)"`.

~~~starter
import java.util.*;

static String currentPage(List<String> events) {
    return "";
}
~~~
~~~check
import java.util.*;
Check.check("currentPage([a, b, c, back])", "b", () -> currentPage(List.of("a", "b", "c", "back")));
Check.check("currentPage([a, back, back])", "(none)", () -> currentPage(List.of("a", "back", "back")));
Check.check("currentPage([a, b])", "b", () -> currentPage(List.of("a", "b")));
Check.check("currentPage([])", "(none)", () -> currentPage(List.of()));
Check.check("currentPage([a, b, back, c, back, back])", "(none)", () -> currentPage(List.of("a", "b", "back", "c", "back", "back")));
Check.check("currentPage([a, b, back, c])", "c", () -> currentPage(List.of("a", "b", "back", "c")));
~~~
~~~solution
import java.util.*;

static String currentPage(List<String> events) {
    Deque<String> stack = new ArrayDeque<>();
    for (String e : events) {
        if (e.equals("back")) {
            if (!stack.isEmpty()) {
                stack.pop();
            }
        } else {
            stack.push(e);
        }
    }
    if (stack.isEmpty()) {
        return "(none)";
    }
    return stack.peek();
}
~~~
```

## Recap

- Choose by what you do with the data: `List` for ordered values with repeats, `Set` for each value once, `Map` for lookup by key.
- A stack is last in, first out. Use `Deque<T> s = new ArrayDeque<>()` with `push`, `pop` and `peek`. `pop` on an empty stack throws.
- A queue is first in, first out. Use `Queue<T> q = new ArrayDeque<>()` with `offer`, `poll` and `peek`. `poll` on an empty queue returns `null`.
- Matching brackets: push openers, pop on closers, and handle a closer on an empty stack and openers left at the end.
- A `PriorityQueue`'s `poll` always gives the smallest value. Keeping `k` values in one gives the k-th largest.
