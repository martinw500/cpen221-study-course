# Helpers on the interface

```video
b_NjndniOqY | Learn Tree traversal in 3 minutes · Bro Code · 4 min
```

By the end of this lesson you can add a new operation to a recursive type, decide what the empty tree returns (or why it cannot return anything), and write a helper with extra parameters that compiles, because it is declared in the interface.

## Step 1: A new operation goes everywhere

Last lesson every operation followed one recipe: declare it in the interface, then write it once in each class. Adding a new operation means touching **all three** parts: the interface and both classes. Forget one class and Java refuses to compile:

```text
error: EmptyTree is not abstract and does not override abstract method doubled() in IntTree
```

That error is a feature: the compiler will not let a variant go without an answer.

For each new operation, start with the empty tree. Some examples:

- `contains(x)`: is `x` anywhere in the tree? An empty tree contains nothing, so `false`. A node: `value == x || left.contains(x) || right.contains(x)`. (The values can be in any order, so it searches both sides.)
- `mirror()`: a new tree, flipped left to right. The mirror of an empty tree is the empty tree, so `EmptyTree` can return itself.
- A rule like "every value is positive": an empty tree has no values that break it, so `true`.

`mirror()` is a **producer**, as in [What an ADT is](#/m2-adt-1): it builds and returns a new tree, and the old one is untouched. On a node it makes a new `TreeNode` from the mirrored subtrees:

```java
public IntTree mirror() { return new TreeNode(value, right.mirror(), left.mirror()); }   // swap AND recurse
```

```quiz
Which of these `EmptyTree` answers are right? Select all.

- [x] `contains(x)` returns `false`
- [x] `count(x)`, the number of times `x` appears, returns `0`
- [x] `mirror()` returns the empty tree itself
- [ ] `allPositive()` returns `false` :: An empty tree has no values at all, so none of them is zero or negative. Nothing breaks the rule, so the answer is `true`. With `false`, every tree would say `false`, because every tree has empty subtrees at the bottom.
- [ ] `product()` returns `0` :: Multiplying by `0` wipes out every other value, so every product would come out `0`. The product of no values is `1`.

> The empty tree's answer must be right for "no values" and must keep the node's formula correct. A test that helps: try the formula on a single node. For `allPositive()` on a single node `5`, the formula is `5 > 0 && left.allPositive() && right.allPositive()`, which needs the empty trees to say `true`.
```

```code
mode: class
title: Double every value
hint: Press Check: the error says `doubled()` cannot be found on an `IntTree`. Declare it in the interface first: `IntTree doubled();`.
hint: In `EmptyTree`, doubling nothing gives nothing: `return this;`.
hint: In `TreeNode`, build a new node: `return new TreeNode(2 * value, left.doubled(), right.doubled());`
Add a producer `IntTree doubled()` to all three parts. It returns a new tree with the same shape, where every value is twice as big. The original tree must not change. (`toString` is given so the check can print trees.)

~~~starter
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    @Override public String toString() { return "."; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    @Override public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}
~~~
~~~check
IntTree E = EmptyTree.get();
IntTree t = new TreeNode(3, new TreeNode(-1, E, E), new TreeNode(5, E, new TreeNode(0, E, E)));
Check.check("empty.doubled()", ".", () -> E.doubled().toString());
Check.check("3(-1, 5(., 0)).doubled()", "(6 (-2 . .) (10 . (0 . .)))", () -> t.doubled().toString());
Check.check("the original after doubled()", "(3 (-1 . .) (5 . (0 . .)))", () -> { t.doubled(); return t.toString(); });
~~~
~~~solution
interface IntTree {
    IntTree doubled();
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public IntTree doubled() { return this; }

    @Override public String toString() { return "."; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public IntTree doubled() { return new TreeNode(2 * value, left.doubled(), right.doubled()); }

    @Override public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}
~~~
```

## Step 2: When the empty tree has no answer

What is the `max()` of an empty tree? There is no good number. You have three honest options:

- A **precondition**: the spec says `requires` the tree is not empty (from Module 1), and calling it on an empty tree is the caller's bug.
- An **exception**: `EmptyTree.max()` throws `NoSuchElementException`, as Java's own collections do when you ask an empty one for an element.
- A **sentinel**: a special value that means "nothing", such as `Integer.MIN_VALUE`. Risky, because a caller can mistake it for a real value.

This unit's exercises use the exception. But then `TreeNode` must be careful. This looks natural and is wrong:

```java
public int max() { return Math.max(value, Math.max(left.max(), right.max())); }   // wrong
```

Every tree has empty trees at the bottom, so this calls `EmptyTree.max()` on every tree, and it always throws. The node must only ask a child that is not empty. Because there is exactly one `EmptyTree` object, `==` can test for it:

```java
public int max() {
    int best = value;
    if (left != EmptyTree.get()) best = Math.max(best, left.max());
    if (right != EmptyTree.get()) best = Math.max(best, right.max());
    return best;
}
```

Notice the starting point is `value`, a real value from the tree, never `0`.

```quiz
To avoid the exception, someone makes `EmptyTree.max()` return `0`, and `TreeNode.max()` uses the "natural" one-liner above. For which tree does `max()` now give a wrong answer?

- [x] `-5(-8, -2)`
- [ ] `5(8, 2)` :: All values are bigger than `0`, so the fake `0`s from the empty trees never win. It returns `8`, which is right.
- [ ] `0(., 3)` :: The answer is `3`, and the fake `0`s cannot beat it.
- [ ] A single node `7` :: `Math.max(7, Math.max(0, 0))` is `7`, which is right.

> When every value is negative, the fake `0` from an empty tree beats all of them, so `max()` returns `0`, a value that is not even in the tree. That is the danger of a sentinel: it looks like a real answer. The exception (with the node skipping empty children) gives `-2`.
```

```code
mode: class
title: The smallest value
hint: In `EmptyTree`, there is no smallest value: `throw new NoSuchElementException("empty tree");`. The import is already there.
hint: In `TreeNode`, start with `int best = value;`. Only ask a child for its `min()` if it is not the empty tree: `if (left != EmptyTree.get()) ...`.
hint: `if (left != EmptyTree.get()) best = Math.min(best, left.min());`, the same for `right`, then `return best;`.
Write `int min()` in both classes. It returns the smallest value in the tree, and throws `NoSuchElementException` for an empty tree. It must work when every value is negative, and when every value is positive.

~~~starter
import java.util.NoSuchElementException;

interface IntTree { int min(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int min() {
        return 0;
    }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int min() {
        return Math.min(value, Math.min(left.min(), right.min()));
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("a single node 7", 7, () -> new TreeNode(7, E, E).min());
Check.check("4(9, 6(., 5))", 4, () -> new TreeNode(4, new TreeNode(9, E, E), new TreeNode(6, E, new TreeNode(5, E, E))).min());
Check.check("-5(-8, -2)", -8, () -> new TreeNode(-5, new TreeNode(-8, E, E), new TreeNode(-2, E, E)).min());
Check.check("empty.min() throws", "NoSuchElementException", () -> { try { E.min(); return "no exception"; } catch (java.util.NoSuchElementException e) { return "NoSuchElementException"; } });
~~~
~~~solution
import java.util.NoSuchElementException;

interface IntTree { int min(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int min() {
        throw new NoSuchElementException("empty tree");
    }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int min() {
        int best = value;
        if (left != EmptyTree.get()) best = Math.min(best, left.min());
        if (right != EmptyTree.get()) best = Math.min(best, right.min());
        return best;
    }
}
~~~
```

## Step 3: A helper with extra parameters must be in the interface

Some operations need more information than their spec gives them. `depthOf(x)` returns how far down `x` is (the root is depth 0), or `-1` if `x` is not in the tree. To know the depth, each call must be told how deep it is. So you write a **helper**, `depthFrom(x, d)`, with an extra parameter `d`, and `depthOf(x)` calls `depthFrom(x, 0)`.

Here is a very common mistake on tree questions: the helper is written only in `TreeNode`.

```java
interface IntTree { int depthOf(int x); }

final class TreeNode implements IntTree {
    ...
    public int depthOf(int x) { return depthFrom(x, 0); }
    int depthFrom(int x, int d) {
        if (value == x) return d;
        int found = left.depthFrom(x, d + 1);          // does not compile
        if (found != -1) return found;
        return right.depthFrom(x, d + 1);
    }
}
```

```text
error: cannot find symbol
        int found = left.depthFrom(x, d + 1);
                        ^
  symbol:   method depthFrom(int,int)
  location: variable left of type IntTree
```

Read the last line: `left` has type `IntTree`. That is its **compile-time type** ([Polymorphism: compile-time and run-time types](#/m0-inherit-3)), and the compiler only allows the methods that `IntTree` declares. It does not matter that `left` may be a `TreeNode` when the program runs.

The messages in this lesson are from `javac`, the compiler this site uses. Other compilers word the same mistake differently. The Eclipse compiler, for example, gives a message of this shape: `The method depthFrom(int, int) is undefined for the type IntTree`. Whatever the wording, look for the type it names: if that is the interface, the interface is missing the method.

The fix, every time:

1. **Declare** the helper in the interface, not `static`: `int depthFrom(int x, int d);`
2. **Implement** it in every class: `EmptyTree.depthFrom` returns `-1` (nothing here). In `TreeNode` it must now be `public`, like every interface method.
3. **Call** it from the original method: `return depthFrom(x, 0);`

Each missing piece gives its own error:

| What is missing | Where the error shows | What it says (javac) |
| --- | --- | --- |
| Not declared in the interface | at `left.depthFrom(...)` | `cannot find symbol ... location: variable left of type IntTree` |
| Declared, but not in `EmptyTree` | at `class EmptyTree` | `EmptyTree is not abstract and does not override abstract method depthFrom(int,int)` |
| Only in `EmptyTree`, or `static` in the interface | at the call inside `TreeNode` | `cannot find symbol ... location: class TreeNode`, or, if the helper reuses the name `depthOf`, `method depthOf in class TreeNode cannot be applied to given types` |

The last row trips people up: a `static` method in an interface is **not** inherited by the classes that implement it, so `TreeNode` cannot see it.

```code
mode: class
title: Fix the helper
hint: Press Check and read the error. Which type does it say has no `depthFrom`?
hint: Add `int depthFrom(int x, int d);` to the interface. Then the compiler will tell you `EmptyTree` is missing it: add `public int depthFrom(int x, int d) { return -1; }` there.
hint: Last, `TreeNode`'s `depthFrom` must be `public`, because it now implements an interface method.
This code does not compile. Fix it without changing what `depthOf` returns. `depthOf(x)` gives the depth of `x` (the root is depth 0), or `-1` if `x` is not in the tree. Each value appears at most once.

~~~starter
interface IntTree {
    int depthOf(int x);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int depthOf(int x) { return -1; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int depthOf(int x) { return depthFrom(x, 0); }

    int depthFrom(int x, int d) {
        if (value == x) return d;
        int found = left.depthFrom(x, d + 1);
        if (found != -1) return found;
        return right.depthFrom(x, d + 1);
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
IntTree t = new TreeNode(8, new TreeNode(3, new TreeNode(1, E, E), new TreeNode(6, new TreeNode(4, E, E), E)), new TreeNode(10, E, E));
Check.check("depthOf(8), the root", 0, () -> t.depthOf(8));
Check.check("depthOf(10)", 1, () -> t.depthOf(10));
Check.check("depthOf(4)", 3, () -> t.depthOf(4));
Check.check("depthOf(5), not in the tree", -1, () -> t.depthOf(5));
Check.check("empty.depthOf(1)", -1, () -> E.depthOf(1));
~~~
~~~solution
interface IntTree {
    int depthOf(int x);
    int depthFrom(int x, int d);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int depthOf(int x) { return -1; }
    public int depthFrom(int x, int d) { return -1; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int depthOf(int x) { return depthFrom(x, 0); }

    public int depthFrom(int x, int d) {
        if (value == x) return d;
        int found = left.depthFrom(x, d + 1);
        if (found != -1) return found;
        return right.depthFrom(x, d + 1);
    }
}
~~~
```

```quiz
A different helper. Inside `TreeNode`, the line `public int weight() { return weight(1); }` fails with:

~~~text
error: method weight in class TreeNode cannot be applied to given types;
  required: no arguments
  found:    int
~~~

Which mistake causes exactly this error?

- [x] The helper `weight(int level)` is written only in `EmptyTree`, or is `static` in the interface.
- [ ] The helper is in `TreeNode` but not declared in the interface. :: Then `TreeNode` would have `weight(int)`, and this line would compile. The error would move to `left.weight(...)`, and it would name `IntTree`, not `TreeNode`.
- [ ] The helper is declared in the interface but not implemented in `EmptyTree`. :: That error is reported at `class EmptyTree`: "EmptyTree is not abstract and does not override abstract method weight(int)".
- [ ] The helper should have a different name from `weight()`. :: Two methods may share a name if their parameters differ (an overload). The name is not the problem; `TreeNode` simply has no `weight(int)` it can see.

> The error says class `TreeNode` only has a `weight()` with no arguments. So `TreeNode` cannot see any `weight(int)`: it is somewhere `TreeNode` does not inherit from, either in `EmptyTree` only, or as a `static` method in the interface (static interface methods are not inherited). Fix: declare `int weight(int level);` in the interface, not static, and implement it in both classes.
```

Now write one from scratch. Plan which helper you need before you type.

```code
mode: class
title: Weighted sum
hint: The helper needs to know the level of the node it is called on: declare `int weightedSum(int level);` in the interface, next to `weightedSum()`.
hint: `EmptyTree`: both versions return `0`. `TreeNode.weightedSum()` is `return weightedSum(1);`.
hint: `TreeNode.weightedSum(int level)`: `return value * level + left.weightedSum(level + 1) + right.weightedSum(level + 1);`
Write `int weightedSum()`. Each value is multiplied by its level, where the root is level 1, its children are level 2, and so on, and the results are added up. An empty tree gives `0`.

For example, `2(3, 4(., 5))` gives `2·1 + 3·2 + 4·2 + 5·3 = 31`.

You will need a helper with an extra parameter. Put it where `left` and `right` can see it.

~~~starter
interface IntTree {
    int weightedSum();
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int weightedSum() { throw new UnsupportedOperationException("write this"); }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int weightedSum() { throw new UnsupportedOperationException("write this"); }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("empty tree", 0, () -> E.weightedSum());
Check.check("a single node 7", 7, () -> new TreeNode(7, E, E).weightedSum());
Check.check("2(3, 4(., 5))", 31, () -> new TreeNode(2, new TreeNode(3, E, E), new TreeNode(4, E, new TreeNode(5, E, E))).weightedSum());
Check.check("1(1(1(1, .), .), .)", 10, () -> new TreeNode(1, new TreeNode(1, new TreeNode(1, new TreeNode(1, E, E), E), E), E).weightedSum());
~~~
~~~solution
interface IntTree {
    int weightedSum();
    int weightedSum(int level);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int weightedSum() { return 0; }
    public int weightedSum(int level) { return 0; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int weightedSum() { return weightedSum(1); }

    public int weightedSum(int level) {
        return value * level + left.weightedSum(level + 1) + right.weightedSum(level + 1);
    }
}
~~~
```

## Step 4: Local rules and global rules

Some operations check a rule about the tree. How far apart are the nodes the rule compares?

- A **local** rule compares a node only with itself or its children. "Every value is positive" or "every parent is bigger than its children" are local. Check this node, then ask both subtrees to check themselves: the recursion visits every node, so the rule ends up checked everywhere.
- A **global** rule compares nodes that can be far apart. "No value appears twice" is global: the two copies might sit deep in the left and right subtrees. No node can see both by looking at its children, so checking each node with its children says yes when the answer is no.

For a global rule you need more information than one node has. Two ways to get it:

1. **Collect** everything into one place with a helper, then check once. For "no repeats", a helper `collect(List<Integer> out)` adds every value to a list, and then a `HashSet` (which drops duplicates) tells you whether any value was repeated: `new HashSet<>(all).size() == all.size()`.
2. **Pass information down** as extra parameters. The next lesson does this for binary search trees.

Either way it is a helper, so it goes in the interface, as in Step 3.

```quiz
Which rules can be checked correctly by looking at each node and its two children only (and recursing so every node is looked at)? Select all.

- [x] Every value is between 0 and 100.
- [x] Every node's value is larger than the values of its children.
- [ ] No value appears twice in the tree. :: Two equal values can be far apart, say one deep in the left subtree and one deep in the right. No single node sees both among its children.
- [ ] The tree's values add up to less than 50. :: The total depends on every value at once. A node and its children can all look small while the whole tree is too big.
- [x] Every node has either zero children or two (no node has just one).

> The first and the last look at one node at a time. The second compares a parent with its children; checked at every node, it chains all the way down. The other two are global: they depend on nodes that never meet as parent and child, so you need a helper that collects or carries information across the whole tree.
```

```code
mode: class
title: No repeated values
hint: Declare `void collect(List<Integer> out);` in the interface. `EmptyTree.collect` adds nothing. `TreeNode.collect` adds `value`, then calls `collect(out)` on both subtrees.
hint: `EmptyTree.noRepeats()` is `true`. In `TreeNode`, make `List<Integer> all = new ArrayList<>();` and call `collect(all);`.
hint: Then `return new HashSet<>(all).size() == all.size();`: the set is smaller only if some value was repeated.
Write `boolean noRepeats()`: true if and only if no value appears more than once anywhere in the tree. An empty tree has no repeats. You will need a helper that collects values.

The trap: in `5(3(9, .), 8(., 9))`, every node is different from its own children, but `9` appears twice.

~~~starter
import java.util.*;

interface IntTree {
    boolean noRepeats();
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean noRepeats() { throw new UnsupportedOperationException("write this"); }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean noRepeats() { throw new UnsupportedOperationException("write this"); }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("empty tree", true, () -> E.noRepeats());
Check.check("5(3, 8)", true, () -> new TreeNode(5, new TreeNode(3, E, E), new TreeNode(8, E, E)).noRepeats());
Check.check("5(5, .)", false, () -> new TreeNode(5, new TreeNode(5, E, E), E).noRepeats());
Check.check("5(3(9, .), 8(., 9)): 9 in both subtrees", false, () -> new TreeNode(5, new TreeNode(3, new TreeNode(9, E, E), E), new TreeNode(8, E, new TreeNode(9, E, E))).noRepeats());
Check.check("1(2(3(., 1), .), .): the root's value deep down", false, () -> new TreeNode(1, new TreeNode(2, new TreeNode(3, E, new TreeNode(1, E, E)), E), E).noRepeats());
~~~
~~~solution
import java.util.*;

interface IntTree {
    boolean noRepeats();
    void collect(List<Integer> out);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean noRepeats() { return true; }
    public void collect(List<Integer> out) { }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean noRepeats() {
        List<Integer> all = new ArrayList<>();
        collect(all);
        return new HashSet<>(all).size() == all.size();
    }

    public void collect(List<Integer> out) {
        out.add(value);
        left.collect(out);
        right.collect(out);
    }
}
~~~
```

## Step 5: Put it together: the Branch exercise

This Gradle exercise has the same shape as the tree question on Quiz 3 (practice set PR3): an interface and two classes, six methods to fill in, and helpers allowed anywhere. The names are different from the lecture's, but the type is the same:

```text
NumTree = Nil + Branch(value: int, left: NumTree, right: NumTree)
```

`NumTree` is the interface (like `IntTree`), `Nil` is the empty tree (like `EmptyTree`, shared as `Nil.get()`), and `Branch` is a node (like `TreeNode`). The methods are `sum`, `contains`, `leaves` (nodes with two empty children), `max`, `mirror` and `isBst`.

- `max()` on an empty tree must throw `NoSuchElementException`, and a tree of all-negative values must still work (Step 2).
- You will need at least one helper, so you will edit all three files (Step 3).
- `isBst()` is the subject of the next lesson. Do the other five now, and leave `isBst` as it is in both classes. Until you write it, the `isBst` tests fail (one quick test and several full ones); that is expected. Come back to it after [Binary search trees](#/m3-tree-4), Step 3, which builds the helper you need.

**How the three editors work.** Each editor below opens one file: `Branch.java`, `Nil.java` or `NumTree.java`. They are three parts of one exercise, and every Run button runs the same tests on all three files. Any Run button saves all three editors first, so you can press it from whichever file you are in. If a run says it did not compile, check the file name in the error: the mistake may be in one of the other two files.

```exercise
title: Binary tree (1 of 3): Branch.java
file: src/main/java/practice/recursion/Branch.java
smoke: practice.recursion.NumTreeSmokeTest
grade: practice.recursion.NumTreeGradeTest
solution: solutions/Branch.java
```

```exercise
title: Binary tree (2 of 3): Nil.java
file: src/main/java/practice/recursion/Nil.java
smoke: practice.recursion.NumTreeSmokeTest
grade: practice.recursion.NumTreeGradeTest
solution: solutions/Nil.java
```

```exercise
title: Binary tree (3 of 3): NumTree.java, for your helpers
file: src/main/java/practice/recursion/NumTree.java
smoke: practice.recursion.NumTreeSmokeTest
grade: practice.recursion.NumTreeGradeTest
solution: solutions/NumTree.java
```

## Recap

- A new operation goes in the interface and in every class; the compiler reports any class that is missing it.
- Decide the empty tree's answer first. When there is none (`max`, `min`), throw `NoSuchElementException`, and have the node skip empty children (`left != EmptyTree.get()`) and start from its own value, never `0`.
- A helper with extra parameters (`depthFrom(x, d)`) is called through `left` and `right`, whose type is the interface. So it must be **declared in the interface** (not `static`) and **implemented in every class**.
- Local rules compare a node with its children; recursion checks them everywhere. Global rules compare far-apart nodes; collect the values with a helper, or pass information down.
