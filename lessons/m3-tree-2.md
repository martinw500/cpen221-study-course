# One method, once per variant

```video
s2Yyk3qdy3o | How to solve (almost) any binary tree coding problem · Inside code · 4 min
ZSm1ibc7Yxs | Sealed Classes and Interfaces - Java Programming · Will Tollefson · 11 min
```

By the end of this lesson you can write an operation such as `size`, `sum` or `height` once in each variant class, point to where its base case is (the empty class, with no `if`), and explain why it always stops and gives the right answer.

## Step 1: size, and where the base case went

Last lesson built `IntTree` as an interface with two classes. Now give it an operation. The lecture's recipe: declare the method in the interface, then ask one question per variant.

**What should `size()` return for an empty tree?** It has no nodes, so `0`. It has no children either, so there is nothing to recurse on.

**What should it return for a node with a value and two subtrees?** This node, plus everything in the left subtree, plus everything in the right: `1 + left.size() + right.size()`.

```java
interface IntTree { int size(); }

final class EmptyTree implements IntTree {
    ...
    public int size() { return 0; }                                   // the base case
}

final class TreeNode implements IntTree {
    ...
    public int size() { return 1 + left.size() + right.size(); }     // the recursive step
}
```

Notice there is no `if` anywhere. When `left` is an `EmptyTree`, the call `left.size()` runs `EmptyTree`'s `size()`, which returns `0` and stops. Java picks the method from the object's runtime type, as in [Polymorphism: compile-time and run-time types](#/m0-inherit-3). This is called **dynamic dispatch**. So the base case is not a line inside `TreeNode`; it is the whole `EmptyTree` class.

Tracing `7` with a left child `3` and no right child:

```text
t.size()              = 1 + [3].size() + [empty].size()
  [3].size()          = 1 + [empty].size() + [empty].size() = 1 + 0 + 0 = 1
                      = 1 + 1 + 0 = 2
```

```quiz
From Lecture 14. Here are `size()`, `sum()` and `height()`, written once per variant. There is no if. Where is the base case?

~~~text
             in EmptyTree        in TreeNode
size()       return 0;           return 1 + left.size() + right.size();
sum()        return 0;           return value + left.sum() + right.sum();
height()     return 0;           return 1 + Math.max(left.height(), right.height());
~~~

- [x] In `EmptyTree`: dynamic dispatch picks the case, so `left.size()` on an empty tree runs `EmptyTree.size()`.
- [ ] There is none, so these methods never stop on a real tree. :: They do stop. Every path down a tree ends at an empty tree, and the call there returns `0` without recursing.
- [ ] In `TreeNode`, at the moment `left` turns out to be empty. :: `TreeNode`'s code never checks what `left` is. It just calls `left.size()`, and the object decides which `size()` runs.
- [ ] In the interface `IntTree`. :: The interface only declares `size()`. It has no code, so it cannot return anything.

> The base case lives in `EmptyTree`. Each class answers for its own variant: `EmptyTree` answers directly (it has nothing to recurse on), and `TreeNode` answers using its subtrees. Which answer runs is chosen by the object, so no `if` is needed.
```

```code
mode: class
title: Count the even values
hint: Ask the lecture's two questions. How many even values does an empty tree have? Write that in `EmptyTree`.
hint: In `TreeNode`: does this node count (`value % 2 == 0`)? Then add the counts from `left` and `right`.
hint: `return (value % 2 == 0 ? 1 : 0) + left.countEven() + right.countEven();`
Write `int countEven()` in both classes. It returns how many values in the tree are even. For an empty tree, decide what makes sense.

~~~starter
interface IntTree { int countEven(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int countEven() {
        throw new UnsupportedOperationException("write this");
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

    public int countEven() {
        throw new UnsupportedOperationException("write this");
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("empty tree", 0, () -> E.countEven());
Check.check("a single node 4", 1, () -> new TreeNode(4, E, E).countEven());
Check.check("a single node 7", 0, () -> new TreeNode(7, E, E).countEven());
Check.check("6(3(2, -4), 8(., 5))", 4, () -> new TreeNode(6, new TreeNode(3, new TreeNode(2, E, E), new TreeNode(-4, E, E)), new TreeNode(8, E, new TreeNode(5, E, E))).countEven());
~~~
~~~solution
interface IntTree { int countEven(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int countEven() {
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

    public int countEven() {
        return (value % 2 == 0 ? 1 : 0) + left.countEven() + right.countEven();
    }
}
~~~
```

## Step 2: sum and height the same way

The same two questions give `sum` and `height`:

```java
// in EmptyTree
public int sum()    { return 0; }
public int height() { return 0; }

// in TreeNode
public int sum()    { return value + left.sum() + right.sum(); }
public int height() { return 1 + Math.max(left.height(), right.height()); }
```

`height()` counts the values on the longest path from the root down. The longest path goes down **one** side, so take the larger of the two heights (`Math.max`) and add 1 for this node. An empty tree has height 0, and a single node has height 1.

The lecture's rule of thumb: **recurse where the type recurses**. `TreeNode` has two `IntTree` fields, so its methods usually make two recursive calls, one on each.

The empty tree's answer is not always `0`. It must be the answer that is right for a tree with no values, and it must also make the `TreeNode` line come out right when a child is empty. For a sum, `0` works because adding `0` changes nothing.

```quiz
What does `t.height()` return for this tree?

~~~text
//          4
//        /   \
//       2     9
//            /
//           6
//            \
//             7
~~~

= 4
hint: Count the values on the longest path from the root down, including the root.
hint: The path 4 → 9 → 6 → 7 is the longest.

> The longest path is 4, 9, 6, 7: four values. The left side (4, 2) has only two. `height` takes the larger side at every node, so the short path through 2 never matters. If you got 3, you counted the lines between nodes instead of the values. If you got 5, you counted every value in the tree, which is `size`, not `height`.
```

```quiz
From Lecture 14. The tree is `7` with children `3` and `10`, and `3` and `10` each have two empty subtrees. How many calls does `size()` make on this tree, and what does it return?

- [x] Returns 3, using 7 calls: one per TreeNode and one per EmptyTree.
- [ ] Returns 3, using 3 calls. :: The empty trees get calls too. `[3].size()` calls `left.size()` and `right.size()`, and both of those are calls on an `EmptyTree`, even though each returns `0` at once.
- [ ] Returns 7, using 7 calls. :: There are 7 calls, but the four calls on empty trees each return `0`. Only the three `TreeNode` calls add 1.
- [ ] Returns 3, using 4 calls. :: There is one shared `EmptyTree` object, but `size()` is called on it four times, once for each missing child. Calls are counted, not objects.

> Every `TreeNode` call makes two more calls, one per subtree, so the three nodes lead to four calls on empty trees. That is 3 + 4 = 7 calls. Only the `TreeNode` calls add 1, so it returns 3.
```

```code
mode: class
title: Multiply the values
hint: Try it on a single node `5`. The `TreeNode` line gives `5 * left.product() * right.product()`. For that to be `5`, what must each empty child return?
hint: Multiplying by `0` wipes everything out. Which number can you multiply by without changing anything?
hint: In `EmptyTree`, return `1`. The `TreeNode` line is already right.
Write `int product()`: the product of all the values in the tree. The product of no values at all is `1`, the same way the sum of no values is `0`. Right now the starter returns `0` for every tree. Find out why and fix it.

~~~starter
interface IntTree { int product(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int product() {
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

    public int product() {
        return value * left.product() * right.product();
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("a single node 5", 5, () -> new TreeNode(5, E, E).product());
Check.check("2(3, 4)", 24, () -> new TreeNode(2, new TreeNode(3, E, E), new TreeNode(4, E, E)).product());
Check.check("-1(., 6(2, .))", -12, () -> new TreeNode(-1, E, new TreeNode(6, new TreeNode(2, E, E), E)).product());
Check.check("empty tree", 1, () -> E.product());
~~~
~~~solution
interface IntTree { int product(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int product() {
        return 1;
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

    public int product() {
        return value * left.product() * right.product();
    }
}
~~~
```

## Step 3: Why it stops, and why it is right

In [Does it stop, and is it right?](#/m3-rec-2) you argued about recursive methods with two tools: a **measure** that shrinks, and **induction**. Both carry over to trees. The lecture's argument for `size()`:

**It stops.** The measure is the number of nodes in the tree the method is called on. Each recursive call gets the left or the right subtree, which has fewer nodes than the whole tree (it is missing at least this node). A count of nodes cannot go down forever, so every chain of calls reaches an `EmptyTree`, which does not recurse.

**It is right**, by **structural induction**: induction that follows the shape of the type, with one case per variant.

- **Base:** an `EmptyTree` has 0 nodes, and `size()` returns 0.
- **Step:** assume `left.size()` and `right.size()` are correct, since those trees are smaller (the induction hypothesis). Then `1 + left.size() + right.size()` counts this node and every node below it, so it is correct too.

The same argument tells you where to look when a method is wrong. Check the empty class first: is its answer right for a tree with no values? Then check one `TreeNode` step, trusting the calls on the subtrees.

```quiz
Each line is a possible body for `size()` in `TreeNode`. Which one never stops on a non-empty tree?

- [x] `return 1 + size() + right.size();`
- [ ] `return 1 + left.size() + right.size();` :: This is the correct one. Each call is on a subtree, which has fewer nodes, so it reaches the empty trees.
- [ ] `return 1 + left.size();` :: It stops, because `left` is smaller. It is wrong (it skips every right subtree), but stopping and being right are separate questions.
- [ ] `return 2 + left.size() + right.size();` :: Every call is still on a smaller subtree, so it stops. It just counts each node twice.

> `size()` with no object in front means `this.size()`: a call on the same tree, with the same number of nodes. The measure never shrinks, so the calls pile up until the program crashes with a `StackOverflowError`. The other three all recurse only on subtrees, so they stop, even though two of them give wrong answers.
```

```code
mode: class
title: Find the broken part
hint: Use induction. Is `EmptyTree.sum()` right for a tree with no values? Then assume both subtree sums are right: does the `TreeNode` line add up everything?
hint: The base case is fine. The step leaves out one subtree.
hint: Add `right.sum()`: `return value + left.sum() + right.sum();`
This `sum()` gives wrong answers. Use the induction argument to find which part is broken, then fix it.

~~~starter
interface IntTree { int sum(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int sum() {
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

    public int sum() {
        return value + left.sum();
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("empty tree", 0, () -> E.sum());
Check.check("a single node 8", 8, () -> new TreeNode(8, E, E).sum());
Check.check("8(., 5)", 13, () -> new TreeNode(8, E, new TreeNode(5, E, E)).sum());
Check.check("1(2(3, 4), 5)", 15, () -> new TreeNode(1, new TreeNode(2, new TreeNode(3, E, E), new TreeNode(4, E, E)), new TreeNode(5, E, E)).sum());
~~~
~~~solution
interface IntTree { int sum(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int sum() {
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

    public int sum() {
        return value + left.sum() + right.sum();
    }
}
~~~
```

## Step 4: The other style: a sealed interface and a switch

There is a second way to write the same operations, which the lecture and the textbook also show. Instead of a method in each class, write **one** method with a `switch` that has one case per variant:

```java
sealed interface IntTree permits EmptyTree, TreeNode {
    static int size(IntTree t) {
        return switch (t) {
            case EmptyTree() -> 0;
            case TreeNode(int v, IntTree l, IntTree r) -> 1 + size(l) + size(r);
        };
    }
}

record EmptyTree() implements IntTree { }
record TreeNode(int value, IntTree left, IntTree right) implements IntTree { }
```

The new pieces:

- `sealed ... permits EmptyTree, TreeNode` says these are the **only** variants of `IntTree`. No other class may implement it.
- Each `case` is a **record pattern**. `case TreeNode(int v, IntTree l, IntTree r)` matches a `TreeNode` and pulls out its three fields into the new variables `v`, `l` and `r`.
- The switch must cover every variant, and because the interface is sealed, the compiler can check that. No `default` is needed.
- It is a `static` method, called as `IntTree.size(t)`. The variants are records, which give you the fields, constructor and `equals` for free.

Both styles follow the same plan: one case per variant, recurse on the recursive fields. **The course's programming quizzes (like PR3) use one class per variant**, with a method in each class, so that is the style to practise. Know the switch style when you read it.

```quiz
Someone adds a third variant, `record Leaf(int value) implements IntTree { }`, and adds `Leaf` to the `permits` list. They do not touch the `size` switch above. What happens?

- [x] A compile error: the switch expression does not cover all possible input values.
- [ ] It compiles. Calling `size` on a `Leaf` throws an exception at run time. :: Because the interface is sealed, the compiler knows every variant, and it checks the switch before the program ever runs.
- [ ] It compiles, and `size` returns 0 for a `Leaf`. :: A switch expression has no silent default. Without a case for `Leaf`, there is no value to return, so Java refuses to compile it.
- [ ] The `TreeNode` case also matches a `Leaf`. :: A record pattern only matches its own record. A `Leaf` is not a `TreeNode`.

> The compiler knows the full list of variants from `permits`, so it can check that the switch handles each one. That check is the point of a sealed interface: add a variant, and every switch that forgot it stops compiling, which tells you exactly what to update.
```

```code
mode: class
title: sum and height as switches
hint: Copy the shape of `size` from the example. In `sum`, the `TreeNode` case is `v + sum(l) + sum(r)`.
hint: `height` needs both cases too. The `EmptyTree()` case is `0`.
hint: The `TreeNode` case of `height` is `1 + Math.max(height(l), height(r))`.
Finish the two `static` methods in the sealed interface. `sum` returns the sum of the values, and `height` the number of values on the longest path down. Both give `0` for an empty tree.

~~~starter
sealed interface IntTree permits EmptyTree, TreeNode {
    static int sum(IntTree t) {
        return switch (t) {
            case EmptyTree() -> 0;
            case TreeNode(int v, IntTree l, IntTree r) -> 0;
        };
    }

    static int height(IntTree t) {
        return 0;
    }
}

record EmptyTree() implements IntTree { }
record TreeNode(int value, IntTree left, IntTree right) implements IntTree { }
~~~
~~~check
IntTree E = new EmptyTree();
IntTree t = new TreeNode(4, new TreeNode(2, E, E), new TreeNode(9, new TreeNode(6, E, new TreeNode(7, E, E)), E));
Check.check("sum(empty)", 0, () -> IntTree.sum(E));
Check.check("sum of 4(2, 9(6(., 7), .))", 28, () -> IntTree.sum(t));
Check.check("height(empty)", 0, () -> IntTree.height(E));
Check.check("height of a single node", 1, () -> IntTree.height(new TreeNode(5, E, E)));
Check.check("height of 4(2, 9(6(., 7), .))", 4, () -> IntTree.height(t));
~~~
~~~solution
sealed interface IntTree permits EmptyTree, TreeNode {
    static int sum(IntTree t) {
        return switch (t) {
            case EmptyTree() -> 0;
            case TreeNode(int v, IntTree l, IntTree r) -> v + sum(l) + sum(r);
        };
    }

    static int height(IntTree t) {
        return switch (t) {
            case EmptyTree() -> 0;
            case TreeNode(int v, IntTree l, IntTree r) -> 1 + Math.max(height(l), height(r));
        };
    }
}

record EmptyTree() implements IntTree { }
record TreeNode(int value, IntTree left, IntTree right) implements IntTree { }
~~~
```

## Step 5: Put it together: size, sum and height

Back to the quiz style: one class per variant. For each method, answer the two questions (empty tree? node with two subtrees?) and write one line in each class.

```code
mode: class
title: size, sum and height
hint: In `EmptyTree`, all three return `0`: an empty tree has no values, no total, and no path.
hint: In `TreeNode`, `size` is `1 + left.size() + right.size()` and `sum` is `value + left.sum() + right.sum()`.
hint: `height` takes the larger side: `1 + Math.max(left.height(), right.height())`.
Write `size()`, `sum()` and `height()` in both classes. `height()` is the number of values on the longest path from the root down. All three return `0` for an empty tree. The check tries an empty tree, a single node, a lopsided tree and a full one.

~~~starter
interface IntTree {
    int size();
    int sum();
    int height();
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int size() { throw new UnsupportedOperationException("write this"); }
    public int sum() { throw new UnsupportedOperationException("write this"); }
    public int height() { throw new UnsupportedOperationException("write this"); }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int size() { throw new UnsupportedOperationException("write this"); }
    public int sum() { throw new UnsupportedOperationException("write this"); }
    public int height() { throw new UnsupportedOperationException("write this"); }
}
~~~
~~~check
IntTree E = EmptyTree.get();
IntTree one = new TreeNode(-3, E, E);
IntTree chain = new TreeNode(1, E, new TreeNode(2, new TreeNode(3, E, new TreeNode(4, E, E)), E));
IntTree full = new TreeNode(7, new TreeNode(3, new TreeNode(2, E, E), new TreeNode(5, E, E)), new TreeNode(10, new TreeNode(9, E, E), new TreeNode(15, E, E)));
Check.check("empty: size, sum, height", java.util.List.of(0, 0, 0), () -> java.util.List.of(E.size(), E.sum(), E.height()));
Check.check("single node -3: size, sum, height", java.util.List.of(1, -3, 1), () -> java.util.List.of(one.size(), one.sum(), one.height()));
Check.check("lopsided 1(., 2(3(., 4), .)): size, sum, height", java.util.List.of(4, 10, 4), () -> java.util.List.of(chain.size(), chain.sum(), chain.height()));
Check.check("full 7(3(2, 5), 10(9, 15)): size, sum, height", java.util.List.of(7, 51, 3), () -> java.util.List.of(full.size(), full.sum(), full.height()));
~~~
~~~solution
interface IntTree {
    int size();
    int sum();
    int height();
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int size() { return 0; }
    public int sum() { return 0; }
    public int height() { return 0; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int size() { return 1 + left.size() + right.size(); }
    public int sum() { return value + left.sum() + right.sum(); }
    public int height() { return 1 + Math.max(left.height(), right.height()); }
}
~~~
```

One more, with the same shape as `height` but adding values instead of counting them.

```code
mode: class
title: The best path down
hint: What is the best path sum of an empty tree? There are no values on its path.
hint: In `TreeNode`, the path takes this node's value and then continues down the better of the two sides.
hint: `return value + Math.max(left.bestPath(), right.bestPath());` and `EmptyTree` returns `0`.
Write `int bestPath()`. A path starts at the root and goes down one child at a time until it steps off the tree into an empty subtree. `bestPath()` returns the largest sum of values along any such path. For an empty tree it is `0`.

For example, in `5(-2(9, .), 4)` the paths are 5, -2, 9 (sum 12), 5, -2 (sum 3: from -2, step right into its empty side), and 5, 4 (sum 9). The best is 12.

~~~starter
interface IntTree { int bestPath(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int bestPath() { throw new UnsupportedOperationException("write this"); }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int bestPath() { throw new UnsupportedOperationException("write this"); }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("empty tree", 0, () -> E.bestPath());
Check.check("a single node 6", 6, () -> new TreeNode(6, E, E).bestPath());
Check.check("5(-2(9, .), 4)", 12, () -> new TreeNode(5, new TreeNode(-2, new TreeNode(9, E, E), E), new TreeNode(4, E, E)).bestPath());
Check.check("1(2, 3(., 4))", 8, () -> new TreeNode(1, new TreeNode(2, E, E), new TreeNode(3, E, new TreeNode(4, E, E))).bestPath());
~~~
~~~solution
interface IntTree { int bestPath(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int bestPath() { return 0; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int bestPath() { return value + Math.max(left.bestPath(), right.bestPath()); }
}
~~~
```

## Recap

- To add an operation, declare it in the interface, then ask two questions: what does an empty tree return, and how does a node combine its value with the answers from its two subtrees?
- The base case is the **empty class**. There is no `if`: dynamic dispatch runs `EmptyTree`'s version whenever a child is empty.
- The empty tree's answer must be right for "no values" and must not spoil the node's formula: `0` for a sum, `1` for a product.
- **Recurse where the type recurses:** two `IntTree` fields, two recursive calls.
- It stops because every call is on a subtree with fewer nodes. It is right by structural induction: check the empty case, then trust the subtree calls and check one step.
- The sealed-interface `switch` is another way to write the same cases; the course's quizzes use one class per variant.
