# Recursive datatypes

Lots of real data is a **tree**: folders inside folders, an email thread with replies to replies, an org chart, a math expression like `(a && !b) || c`. A **recursive datatype** is a type that contains smaller values of the same type. This lesson shows how to define one in Java, and how to write methods on it with recursion. Trees are a big part of the programming quiz, and binary search trees in particular, so this lesson has three exercises.

**By the end of this lesson you can:**

- tell whether a structure is a tree
- write a recursive datatype as an interface plus one class per variant
- write recursive methods with the base case in the empty class (no `if` needed)
- check a rule that needs the whole tree (like the BST rule) by passing information down
- add helper methods to an interface correctly, and read the compile errors when you do not
- recurse over trees with any number of children

```video
s2Yyk3qdy3o | How to solve (almost) any binary tree problem · Inside code · 4 min
b_NjndniOqY | Tree traversal in 3 minutes · Bro Code · 4 min
Gt2yBZAhsGM | Binary search trees in Java · Bro Code · 20 min
```


```quiz
Review from the last lesson: every recursive call must get closer to a base case. In `Branch.size()`, which calls `left.size()` and `right.size()`, what gets smaller with each call?
- [ ] The value stored in the node
- [x] The number of nodes in the tree it is called on
- [ ] The height of the whole tree
> A subtree has fewer nodes than the tree containing it, and a count of nodes cannot go below zero, so the calls must reach Nil. Values can be anything, so they prove nothing. The height of the whole tree never changes; only the subtree gets smaller.
```

## 1. What is a tree?

A **tree** has one root, every other node has **exactly one parent**, and there are no cycles. The lecture asks which of these are trees:

| Structure | Tree? | Why |
| --- | --- | --- |
| Email thread | yes | each reply answers exactly one earlier message |
| File system | yes | each folder is inside one parent folder (until you add shortcuts/links) |
| Org chart | yes | each person has one manager |
| Book outline | yes | each section belongs to one chapter |
| Git history | **no** | a merge commit has two parents |
| Course prerequisites | **no** | one course can be required by several others, and one course can require several |

The "no" ones are **DAGs** (directed acyclic graphs): no cycles, but a node can have several parents.

## 2. A type defined in terms of itself

```text
IntList = Empty + Node(value: int, next: IntList)
NumTree = Nil   + Branch(value: int, left: NumTree, right: NumTree)
```

Read `+` as "or": a NumTree is either a Nil (empty) or a Branch. The type appears inside its own definition, so it is **recursive**.

In Java, this becomes:

1. The type becomes an **interface**.
2. Each variant becomes a **class** that implements it.
3. A variant's parts become `private final` fields.
4. Every operation is declared in the interface and written **once per variant**.

```java
public interface NumTree { int size(); }

public final class Nil implements NumTree {
    public int size() { return 0; }                         // base case
}

public final class Branch implements NumTree {
    private final int value;
    private final NumTree left, right;
    public int size() { return 1 + left.size() + right.size(); }   // recursive step
}
```

## 3. Where is the base case? There is no if.

In `Branch.size()`, when `left` is a `Nil`, `left.size()` runs `Nil.size()`, which returns 0. Java picks the method by the object's actual class at run time (**dynamic dispatch**). The base case lives in the `Nil` class.

One catch: this only works when the operation has a sensible answer for an empty tree. `max()` of an empty tree has no answer, so `Nil.max()` throws. `Branch.max()` must not call `max()` on an empty child. Two fixes: check with the singleton, `if (left == Nil.get())`, or add a helper to the interface that does have an empty answer, like `maxAtLeast(int floor)`, which returns `floor` for Nil.

That is why the course uses a `Nil` object instead of `null`. With `null`, every method needs `if (left != null)`, and one forgotten check is a `NullPointerException`. With `Nil`, there is nothing to forget.

There is only one `Nil`, shared by everyone: `Nil.get()`. That is safe because it is immutable, so nobody can notice it is shared.

**Rule of thumb:** recurse where the type recurses. `Branch` has two `NumTree` fields, so its methods usually make two recursive calls.

```quiz
How many times is `size()` called in total when you call it on this tree?

~~~java
NumTree t = new Branch(7, new Branch(3, Nil.get(), Nil.get()), Nil.get());
t.size();
~~~
= 5
> One call per Branch (7 and 3) and one per Nil reached: 3's two Nils and 7's right Nil. 2 + 3 = 5 calls. It returns 2.
```

```quiz
`height()` returns the number of values on the longest path down from the root, and 0 for Nil. Which is the right `Branch.height()`?
- [ ] `return left.height() + right.height();`
- [ ] `return 1 + left.height() + right.height();`
- [x] `return 1 + Math.max(left.height(), right.height());`
- [ ] `return Math.max(left.height(), right.height());`
> The longest path goes down one side only, so take the larger side and add 1 for this node. Option 1 returns 0 for every tree: every leaf is 0 + 0, and nothing ever adds 1. Option 2 adds 1 at every node, so it counts nodes, which is `size`. Option 4 also never adds 1, so it is 0 everywhere.

Conventions differ: the recursion lesson measured height in **edges** (a single node has height 0), while this lesson counts **values** (empty is 0, a single node is 1). Use whichever the spec gives.
```

## 4. Local rules versus global rules

Some properties can be checked at each node with only its children. Others cannot.

A binary search tree needs every value in the left **subtree** to be less than the node, not just the left child:

```text
      7
     / \
    3   10
     \
      9      <- 9 > 3, fine for its parent. But 9 > 7 and it is left of 7. Not a BST.
```

Checking each node against its children says yes. The right answer is no.

The fix is to pass more information down. Each subtree has an allowed range. The root allows anything. Going left lowers the upper bound to the node's value; going right raises the lower bound:

```java
boolean isBstBetween(long lo, long hi) {         // in Branch
    if (value <= lo || value >= hi) return false;
    return left.isBstBetween(lo, value) && right.isBstBetween(value, hi);
}
```

The bounds are `long` so that the "no bound" start, `Long.MIN_VALUE` and `Long.MAX_VALUE`, sits strictly outside every `int`. If you used `Integer.MIN_VALUE` as "no bound", a tree containing that value would be wrongly rejected.

## 5. Adding a helper to the interface

This is one of the most common compile errors on tree questions. Say you name the helper `isBst(long, long)`, an overload of `isBst()`, and call it on the line `return isBst(Long.MIN_VALUE, Long.MAX_VALUE);` inside `Branch`:

```text
The method isBst() in the type Branch is not applicable for the arguments (long, long)
```

"In the type Branch" means the compiler looked in `Branch` and found only `isBst()`, with no parameters. So `Branch` had no `isBst(long, long)` it could see. That happens when the helper was written only in `Nil`, or was declared `static` in the interface. Static interface methods are not inherited by the classes that implement the interface.

There are three places a helper has to be, and each missing one gives a different error:

| Missing | Error |
| --- | --- |
| Not declared in the interface | at `left.isBstBetween(...)`: undefined for the type `NumTree` |
| Declared, but not implemented in Nil (or in Branch) | `Nil is not abstract and does not override isBstBetween(long,long)` |
| Only in Nil, or declared `static` in the interface | at the call inside Branch: undefined (or "not applicable") for the type `Branch` |

The fix, every time:

1. Declare it in the interface, **not static**: `boolean isBstBetween(long lo, long hi);`
2. Implement it in **both** classes. `Nil.isBstBetween` returns `true`: an empty tree has nothing out of range.
3. Call it from `isBst()`: `return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE);`

Tree questions on the quiz usually say "you may add helper methods to any of the three files, including new methods in the interface". This is why.

```quiz
Inside `Branch.isBst()`, the line `return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE);` fails with "The method isBstBetween(long, long) is undefined for the type Branch". Which mistake causes exactly this?
- [x] The helper is written only in `Nil`, or is `static` in the interface
- [ ] The helper is in `Branch` but not declared in the interface
- [ ] The helper is declared in the interface but not implemented in `Nil`
> The error names Branch, so Branch has no such method. If it were in Branch but missing from the interface, this line would compile and the error would move to `left.isBstBetween(...)`, naming the interface. If Nil were missing it, the error would be "Nil is not abstract and does not override isBstBetween".
```

```quiz
`left` is declared as `NumTree`. `Branch` has a method `int depthOf(int x, int d)` that is not in the `NumTree` interface. Does `left.depthOf(x, d + 1)` compile inside `Branch`?
- [ ] Yes, because `left` might be a Branch at run time
- [x] No
> The compiler only knows `left` is a `NumTree`, and the interface has no `depthOf`. It does not matter what the object turns out to be when the program runs. Declare `depthOf` in the interface and implement it in Nil too.
```

## 6. Trees with any number of children

Take an org chart: a `Manager` has a **list** of reports, and each report is an `OrgMember` (an `Employee` or another `Manager`). The recursion is inside a list, so you loop over the children and recurse on each:

```java
public int payroll() {                            // in Manager
    int total = salary;
    for (OrgMember r : reports) total += r.payroll();
    return total;
}
```

There is no empty variant here. The base case is an `Employee`, or a `Manager` whose list is empty, where the loop simply does nothing.

**Finding a path**: ask each child for its path to the target. The first child that returns a non-empty path wins; put your own name in front of it. If nobody finds it, return an empty list.

**A global rule** like "no name appears twice anywhere" cannot be checked child by child: two children can each be fine on their own and still share a name. Collect every name with a helper, then check the whole collection once at the top.

In Java, collect into a fresh `ArrayList` and compare against a `HashSet`, which drops duplicates:

```java
List<String> names = allNames();                        // helper declared in the interface
return new HashSet<>(names).size() == names.size();     // same size means no repeats
```

And one trap when building paths: lists from `List.of(...)` or `List.copyOf(...)` cannot be changed, so `path.add(0, name)` on one throws `UnsupportedOperationException`. Make a new list:

```java
List<String> path = new ArrayList<>();
path.add(name);
path.addAll(below);   // the child's path
return path;
```

```quiz
The tree is `src` containing `main` containing `src`. Which version of `Folder.namesUnique()` returns the correct answer, `false`?
- [ ] Check that this folder's children have different names from each other
- [ ] Return true if every child's `namesUnique()` is true
- [x] Collect every name in the tree, this folder's included, and compare the list's size with a `HashSet` of it
> The first only looks at `main`, a single child, so it sees no repeat. The second asks `main`, which asks the inner `src`; each is unique on its own, so it says true. Neither ever compares the top `src` with the bottom one. Only collecting every name in one place catches it.
```

## 7. Lecture example: boolean expressions

The lecture builds a tiny expression language. An expression is a constant, a variable, or a combination of smaller expressions:

```text
Expr = Const(value: boolean) + Var(name: String) + Not(e: Expr)
     + And(left: Expr, right: Expr) + Or(left: Expr, right: Expr)
```

`(a && !b) || false` is this tree:

```text
            Or
          /    \
        And    Const(false)
       /   \
   Var(a)   Not
             |
           Var(b)
```

In Java, a `record` is a short way to write an immutable class with those fields:

```java
public interface Expr { boolean eval(Map<String, Boolean> env); }   // env gives each variable a value

record Const(boolean value) implements Expr { public boolean eval(Map<String, Boolean> env) { return value; } }
record Var(String name) implements Expr     { public boolean eval(Map<String, Boolean> env) { return env.get(name); } }
record Not(Expr e) implements Expr          { public boolean eval(Map<String, Boolean> env) { return !e.eval(env); } }
record And(Expr left, Expr right) implements Expr { public boolean eval(Map<String, Boolean> env) { return left.eval(env) && right.eval(env); } }
record Or(Expr left, Expr right) implements Expr  { public boolean eval(Map<String, Boolean> env) { return left.eval(env) || right.eval(env); } }
```

The base cases are the variants with no `Expr` inside: `Const` and `Var`. The others recurse once per `Expr` field: **recurse where the type recurses**.

```quiz
With `env = {a=true, b=true}`, what does `(a && !b) || false` evaluate to? Type true or false.
= false
> `!b` is false, so `a && !b` is false, and `false || false` is false. Evaluate from the leaves up, exactly like the recursion does.
```

```quiz
How many `eval` calls happen in total when you evaluate `(a && !b) || false` (count the first call too), with `a = false`?
= 4
> `Or.eval` calls `And.eval`. `And.eval` calls `Var(a).eval`, which is false, so `&&` short-circuits and never evaluates `!b`. Then `Or` evaluates its right side, `Const(false).eval`. That is Or, And, Var(a), Const: 4 calls. With `a = true`, `Not` and `Var(b)` would also run, for 6.
```

## 8. Pick or skip: recursion that tries both choices

The lecture opens with the 0/1 knapsack problem: items with values and weights, and a bag with capacity W. Decide about item `i`, then recurse on the rest:

```java
int best(int i, int W) {                         // best value using items i..n-1
    if (i == n) return 0;                        // no items left
    int skip = best(i + 1, W);
    if (w[i] > W) return skip;                   // does not fit: only skip
    int pick = v[i] + best(i + 1, W - w[i]);
    return Math.max(skip, pick);
}
```

The same pair `(i, W)` can be reached along different paths, so memoize on the pair, just like Fibonacci.

```quiz
Why is the answer to `best(i, W)` correct, assuming the recursive calls are correct? Pick the reason that is the induction step.
- [x] Every packing either uses item i or does not; each branch is the best for its case, so the larger of the two is the best overall
- [ ] Taking the item with the best value per weight first is always optimal
- [ ] It tries every item exactly once
> This is structural induction: assume the smaller calls are right, then show this call is right. Picking by value per weight is the greedy idea the lecture shows failing for whole items (W = 10, A (7, 6), B (5, 5), C (5, 5): greedy gets 7, the best is 10). "Every item once" describes the work, not why the answer is right.
```

## Recap

- A **tree** has one root, each other node has one parent, and no cycles. Several parents make it a DAG.
- A recursive datatype like `NumTree = Nil + Branch(value, left, right)` becomes an interface plus one class per variant, with `private final` fields.
- Write each operation once per variant. The base case lives in the empty variant (`Nil`), so there is no `if`: dynamic dispatch picks the right method.
- **Recurse where the type recurses**: one recursive call per recursive field.
- Some rules are global (the BST rule, "no repeated names"). Pass information down (a range), or collect everything and check once.
- A helper called on a child must be declared in the interface (not `static`) and implemented in every class.
- Trees with lists of children: loop over the children and recurse on each.

## Your turn

Fill in `Nil` and `Branch`. You will need to add at least one helper to `NumTree`. `max` on an empty tree must throw `NoSuchElementException`, and a tree of all-negative values must still work.

```exercise
title: Binary tree: leaves, max, mirror, isBst
file: src/main/java/practice/recursion/Branch.java
smoke: practice.recursion.NumTreeSmokeTest
grade: practice.recursion.NumTreeGradeTest
solution: solutions/Branch.java
```

Then the folder tree. Fill in `Doc` and `Folder`; add a helper to `Item` for `namesUnique`. Sizes can pass the `int` limit.

```exercise
title: Folder tree: totalSize, pathTo, namesUnique
file: src/main/java/practice/recursion/Folder.java
smoke: practice.recursion.ItemSmokeTest
grade: practice.recursion.ItemGradeTest
solution: solutions/Folder.java
```

Last, a type with only **one** class, like an email thread. A `Post` has a list of replies, each a whole `Post`. There is no empty variant: a post with no replies is where the recursion stops. `isValid` mixes two local rules (a post against its own replies) with one global rule (no repeated time anywhere), so you will need a private helper for each kind.

```exercise
title: One-class tree: depth, countBy, participants, isValid
file: src/main/java/practice/recursion/Post.java
smoke: practice.recursion.PostSmokeTest
grade: practice.recursion.PostGradeTest
solution: solutions/Post.java
```
