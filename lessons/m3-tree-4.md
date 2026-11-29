# Binary search trees

```video
JhbP1U0iivs | Validate Binary Search Tree (BST) | Recursion & DFS · RisingBrain · 17 min
```

By the end of this lesson you can state the binary search tree rule as a rule about whole subtrees, check it with a helper that carries a lower and an upper bound, and use the order to search and insert while looking at only one side.

## Step 1: The rule is about whole subtrees

A **binary search tree** (BST) is a binary tree with one extra rule (Lecture 14):

> Everything in the **left subtree** is smaller than the node, and everything in the **right subtree** is larger.

The rule holds at **every** node, and it talks about the whole subtree, not just the child directly below.

```text
//          7
//        /   \
//       3     10
//      / \   /  \
//     2   5 9    15
```

This is a BST: at `7`, all of `2, 3, 5` are smaller and all of `9, 10, 15` are larger; at `3`, `2` is smaller and `5` is larger; and so on. A BST keeps its values sorted in a way that makes searching fast. Java's `TreeSet` and `TreeMap` are BSTs inside (balanced ones, kept from growing lopsided).

The BST rule is a **rep invariant**, exactly as in [The rep invariant](#/m2-ri-1): a rule the fields must always obey. Every method may assume it, and every method that builds a new tree must keep it true.

Since the rule says "everything in the left subtree", you can check it directly with two helpers: `allLess(x)` (is every value in this tree less than `x`?) and `allGreater(x)`. Then a node is fine if `left.allLess(value)` and `right.allGreater(value)`, and both subtrees are BSTs too.

```quiz
From Lecture 14. How do you find 5 in this tree?

~~~text
//          7
//        /   \
//       3     10
//      / \   /  \
//     2   5 9    15
~~~

- [x] 5 < 7: go left to 3. 5 > 3: go right to 5. Three comparisons, not seven.
- [ ] Compare 5 with all seven values, top to bottom. :: That works on any tree, but it ignores the order. In a BST, one comparison tells you which side 5 must be on, and the other side can be skipped.
- [ ] 5 < 7: go left to 3, then compare 5 with both of 3's children. :: After 3 you already know which way to go: 5 > 3, so it can only be on the right. Each step picks one side.
- [ ] 5 < 7 and 5 < 10, so go left. :: The search compares with the node it is at, not with the node's children. At 7 you only need 5 < 7.

> Each comparison throws away one whole side. In a balanced tree of a million values, the lecture notes, that is about 20 steps instead of a million.
```

```code
mode: class
title: allLess and allGreater
hint: What is true of every value in an empty tree? There are none, so nothing breaks the rule: `true`.
hint: In `TreeNode`, this node's value must pass, and so must every value in both subtrees.
hint: `return value < x && left.allLess(x) && right.allLess(x);` and the same with `>` for `allGreater`.
Write `allLess(x)` (true if every value in the tree is less than `x`) and `allGreater(x)` (true if every value is greater than `x`) in both classes. The values can be in any order, so check both sides.

~~~starter
interface IntTree {
    boolean allLess(int x);
    boolean allGreater(int x);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean allLess(int x) { throw new UnsupportedOperationException("write this"); }
    public boolean allGreater(int x) { throw new UnsupportedOperationException("write this"); }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean allLess(int x) { throw new UnsupportedOperationException("write this"); }
    public boolean allGreater(int x) { throw new UnsupportedOperationException("write this"); }
}
~~~
~~~check
IntTree E = EmptyTree.get();
IntTree t = new TreeNode(3, new TreeNode(9, E, E), new TreeNode(1, E, E));
Check.check("empty.allLess(0) and empty.allGreater(0)", java.util.List.of(true, true), () -> java.util.List.of(E.allLess(0), E.allGreater(0)));
Check.check("3(9, 1).allLess(10)", true, () -> t.allLess(10));
Check.check("3(9, 1).allLess(7): 9 is deep in the left", false, () -> t.allLess(7));
Check.check("3(9, 1).allGreater(0)", true, () -> t.allGreater(0));
Check.check("3(9, 1).allGreater(1): 1 is not greater than 1", false, () -> t.allGreater(1));
~~~
~~~solution
interface IntTree {
    boolean allLess(int x);
    boolean allGreater(int x);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean allLess(int x) { return true; }
    public boolean allGreater(int x) { return true; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean allLess(int x) { return value < x && left.allLess(x) && right.allLess(x); }
    public boolean allGreater(int x) { return value > x && left.allGreater(x) && right.allGreater(x); }
}
~~~
```

## Step 2: The trap: checking only the children

The tempting shortcut is to compare each node with its two children: left child smaller, right child larger, and recurse. Every check is local and easy. Here is the lecture's example of why it fails:

```text
//          7
//        /   \
//       3     10        3 < 7   fine for 7
//        \              10 > 7  fine for 7
//         9             9 > 3   fine for 3
```

Every parent and child pair is in the right order, yet this is **not** a BST: `9` is in `7`'s left subtree, and `9 > 7`. The node `7` never sees `9`, because `9` is not its child. This is a global rule (last lesson's Step 4) dressed up to look local.

```quiz
From Lecture 14. BST rep invariant: everything in the left subtree < value < everything in the right subtree. Proposed check: compare each node with its two children. Is this enough?

- [x] No: even if parents and their children meet the condition, the invariant might be broken.
- [ ] Yes, because the check is repeated at every node, so the order chains all the way down. :: Repeating it does chain for a rule like "parent bigger than children". But here a value can be on the correct side of its parent and still on the wrong side of its grandparent, as `9` is in the tree above.
- [ ] Yes, as long as the tree is also balanced. :: Balance is about shape, not order. You can draw the same trap with a perfectly balanced tree: `7(3(1, 9), 10(8, 12))`.

> No. In the example, `9` is fine compared with its parent `3`, but it sits in `7`'s left subtree and is larger than `7`. The lecture's fix: pass each subtree the range of values it may hold. Everything under `3` must also stay below `7`.
```

```quiz
Which of these are binary search trees? Select all.

~~~text
//   (A)           (B)           (C)           (D)
//       8             8             8           8
//      / \           / \           / \           \
//     4   12        4   12        4   12          12
//    / \             \               /           /
//   2   6             9             7           10
~~~

- [x] (A)
- [ ] (B) :: `9` is right of `4`, which is fine for `4`, but it is inside `8`'s left subtree, and `9 > 8`.
- [ ] (C) :: `7` is left of `12`, which is fine for `12`, but it is inside `8`'s right subtree, and `7 < 8`.
- [x] (D)

> (A) and (D) obey the rule at every node, for whole subtrees: in (D), `10` and `12` are both in `8`'s right subtree and both are larger than `8`, and `10` is left of `12` and smaller. (B) and (C) each hide a value that is right for its parent and wrong for its grandparent. A children-only check would wrongly accept all four.
```

```code
mode: class
title: Fix the children-only check
hint: Press Check. The trap tree `7(3(., 9), 10)` passes, but it should not. Which calls look only at a child's own value?
hint: `rootLess` and `rootGreater` only look at the root of a subtree. The rule needs every value in the subtree.
hint: In `TreeNode.isBst()`, call `left.allLess(value)` and `right.allGreater(value)` instead of `rootLess` and `rootGreater`.
This `isBst()` compares each node only with its children, so it accepts the trap tree. `allLess` and `allGreater` from Step 1 are already written. Fix `isBst()` in `TreeNode` so it checks the rule on whole subtrees.

~~~starter
interface IntTree {
    boolean isBst();
    boolean rootLess(int x);
    boolean rootGreater(int x);
    boolean allLess(int x);
    boolean allGreater(int x);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean isBst() { return true; }
    public boolean rootLess(int x) { return true; }
    public boolean rootGreater(int x) { return true; }
    public boolean allLess(int x) { return true; }
    public boolean allGreater(int x) { return true; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean isBst() {
        return left.rootLess(value) && right.rootGreater(value) && left.isBst() && right.isBst();
    }

    /** This tree's root value is less than x (true if empty). */
    public boolean rootLess(int x) { return value < x; }
    /** This tree's root value is greater than x (true if empty). */
    public boolean rootGreater(int x) { return value > x; }
    public boolean allLess(int x) { return value < x && left.allLess(x) && right.allLess(x); }
    public boolean allGreater(int x) { return value > x && left.allGreater(x) && right.allGreater(x); }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("7(3(2, 5), 10(9, 15)) is a BST", true, () -> new TreeNode(7, new TreeNode(3, new TreeNode(2, E, E), new TreeNode(5, E, E)), new TreeNode(10, new TreeNode(9, E, E), new TreeNode(15, E, E))).isBst());
Check.check("the trap 7(3(., 9), 10)", false, () -> new TreeNode(7, new TreeNode(3, E, new TreeNode(9, E, E)), new TreeNode(10, E, E)).isBst());
Check.check("8(4, 12(7, .)): 7 is right of 8", false, () -> new TreeNode(8, new TreeNode(4, E, E), new TreeNode(12, new TreeNode(7, E, E), E)).isBst());
Check.check("8(., 12(10, .))", true, () -> new TreeNode(8, E, new TreeNode(12, new TreeNode(10, E, E), E)).isBst());
~~~
~~~solution
interface IntTree {
    boolean isBst();
    boolean rootLess(int x);
    boolean rootGreater(int x);
    boolean allLess(int x);
    boolean allGreater(int x);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean isBst() { return true; }
    public boolean rootLess(int x) { return true; }
    public boolean rootGreater(int x) { return true; }
    public boolean allLess(int x) { return true; }
    public boolean allGreater(int x) { return true; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean isBst() {
        return left.allLess(value) && right.allGreater(value) && left.isBst() && right.isBst();
    }

    /** This tree's root value is less than x (true if empty). */
    public boolean rootLess(int x) { return value < x; }
    /** This tree's root value is greater than x (true if empty). */
    public boolean rootGreater(int x) { return value > x; }
    public boolean allLess(int x) { return value < x && left.allLess(x) && right.allLess(x); }
    public boolean allGreater(int x) { return value > x && left.allGreater(x) && right.allGreater(x); }
}
~~~
```

## Step 3: Carry the bounds down

The fix you just wrote is correct but slow: every node scans its whole subtree again, so values near the bottom get checked over and over. The lecture's better idea: **pass each subtree the range of values it may hold**, and narrow the range on the way down.

- The root may hold anything: no lower bound, no upper bound.
- Going **left** from a node with value `v`, everything must also be below `v`: the upper bound becomes `v`.
- Going **right**, everything must also be above `v`: the lower bound becomes `v`.
- Each node checks only itself against its range: `lo < value < hi`.

The range is an extra pair of parameters, so you need a helper, `isBstBetween(lo, hi)`, called through `left` and `right`. As last lesson showed, it must be **declared in the interface** and written in both classes. An empty tree has nothing out of range, so it returns `true`. Here is the trap tree traced:

```text
at 7:        isBstBetween(-inf, +inf)   7 is inside        -> left gets (-inf, 7), right gets (7, +inf)
  at 3:      isBstBetween(-inf, 7)      3 is inside        -> left gets (-inf, 3), right gets (3, 7)
    empty:   isBstBetween(-inf, 3)      true
    at 9:    isBstBetween(3, 7)         9 is NOT below 7   -> false
```

The bounds have type `long`, and `isBst()` starts the helper with `isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE)`. Every `int` fits strictly inside that range, even `Integer.MIN_VALUE`. (If you used `Integer.MIN_VALUE` as "no bound", a tree holding that very value would fail `lo < value`.)

```quiz
Trace `isBstBetween` on this tree. When the call reaches the node `11`, what are `lo` and `hi`? Write them as `lo, hi`.

~~~text
//          8
//        /   \
//       4     15
//            /
//           11
~~~

= 8, 15
= (8, 15)
= lo=8, hi=15
= 8 and 15
hint: Going right from `8` sets the lower bound to `8`. What does going left from `15` change?
hint: Going left from `15` sets the upper bound to `15`, and keeps the lower bound `8`.

> The root `8` starts with no bounds. Going right to `15` gives the range `(8, +inf)`. Going left from `15` to `11` keeps the lower bound and lowers the upper one: `(8, 15)`. Since `8 < 11 < 15`, the node is fine. Notice that `11` is checked against its grandparent `8` without ever looking back up the tree: the bound carried it down.
```

```code
mode: class
title: isBst with bounds
hint: Press Check: `left.isBstBetween(...)` does not compile, because `left` is an `IntTree`. Declare `boolean isBstBetween(long lo, long hi);` in the interface, and add it to `EmptyTree` returning `true`.
hint: Make `TreeNode`'s helper `public`. Its first line: if `value <= lo || value >= hi`, return `false`.
hint: Then `return left.isBstBetween(lo, value) && right.isBstBetween(value, hi);`
`isBst()` in `TreeNode` already starts the helper with no bounds. Finish the job: make the helper visible through `left` and `right`, write `EmptyTree`'s version, and write the body of `TreeNode`'s. Use the bounds; do not use `allLess` or `allGreater`.

~~~starter
interface IntTree {
    boolean isBst();
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean isBst() { return true; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean isBst() {
        return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    boolean isBstBetween(long lo, long hi) {
        return left.isBstBetween(lo, hi) && right.isBstBetween(lo, hi);
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("empty tree", true, () -> E.isBst());
Check.check("7(3(2, 5), 10(9, 15))", true, () -> new TreeNode(7, new TreeNode(3, new TreeNode(2, E, E), new TreeNode(5, E, E)), new TreeNode(10, new TreeNode(9, E, E), new TreeNode(15, E, E))).isBst());
Check.check("the trap 7(3(., 9), 10)", false, () -> new TreeNode(7, new TreeNode(3, E, new TreeNode(9, E, E)), new TreeNode(10, E, E)).isBst());
Check.check("8(4, 12(7, .))", false, () -> new TreeNode(8, new TreeNode(4, E, E), new TreeNode(12, new TreeNode(7, E, E), E)).isBst());
Check.check("5(5, .): equal is not smaller", false, () -> new TreeNode(5, new TreeNode(5, E, E), E).isBst());
Check.check("0(Integer.MIN_VALUE, Integer.MAX_VALUE)", true, () -> new TreeNode(0, new TreeNode(Integer.MIN_VALUE, E, E), new TreeNode(Integer.MAX_VALUE, E, E)).isBst());
~~~
~~~solution
interface IntTree {
    boolean isBst();
    boolean isBstBetween(long lo, long hi);
}

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean isBst() { return true; }
    public boolean isBstBetween(long lo, long hi) { return true; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public boolean isBst() {
        return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    public boolean isBstBetween(long lo, long hi) {
        if (value <= lo || value >= hi) return false;
        return left.isBstBetween(lo, value) && right.isBstBetween(value, hi);
    }
}
~~~
```

Now go back to the Branch exercise at the end of [Helpers on the interface](#/m3-tree-3) and finish `isBst`. It is this same method with new names: declare `isBstBetween(long lo, long hi)` in `NumTree.java`, write it in `Nil.java` (it returns `true`) and in `Branch.java`, and have `isBst()` call it in both. Then run the full tests.

## Step 4: Search and insert use one side only

Once a method may **assume** the BST rule (it is the rep invariant), it can use the order to skip half the tree. `contains` compares with the node, then looks on one side only:

```java
// in EmptyTree
public boolean contains(int x) { return false; }

// in TreeNode
public boolean contains(int x) {
    if (x < value) return left.contains(x);    // x can only be on the left
    if (x > value) return right.contains(x);   // x can only be on the right
    return true;                               // x == value
}
```

`insert(x)` adds a value. The tree is immutable, so `insert` is a **producer** ([What an ADT is](#/m2-adt-1)): it returns a new tree and leaves the old one alone. It follows the same path as `contains`. At an empty tree, the new value becomes a single node. On the way back up, each node on the path is rebuilt with its new subtree, and the **other side is reused as it is**, not copied:

```java
if (x < value) return new TreeNode(value, left.insert(x), right);   // right is shared, untouched
```

So inserting into a tree of a million nodes builds only the handful of nodes on one path. Sharing the rest is safe because nobody can change it (structural sharing, from [A type defined in terms of itself](#/m3-tree-1)).

```quiz
Starting from an empty BST, you insert `6, 2, 9, 4, 7, 1` in that order. What is the height of the result (the number of values on the longest path down)?

= 3
hint: `6` is the root. Each later value starts at the root and goes left if smaller, right if larger, until it finds an empty spot.
hint: `2` goes left of `6`, `9` right of `6`, `4` right of `2`, `7` left of `9`, `1` left of `2`.

> The tree is `6(2(1, 4), 9(7, .))`: every path has at most 3 values, for example 6, 2, 1. The order of insertion decides the shape. Inserting the same values sorted, `1, 2, 4, 6, 7, 9`, makes a chain of height 6, and searching it is no faster than scanning a list.
```

```code
mode: class
title: The largest value
hint: In a BST, where is the largest value? Everything larger than a node is on its right.
hint: In `TreeNode`: if `right` is the empty tree (`right == EmptyTree.get()`), this node is the largest. Otherwise the answer is `right.max()`.
hint: `EmptyTree.max()` throws `new NoSuchElementException("empty tree")`. `TreeNode.max()` never calls `left`.
Write `int max()` for a BST. Use the order: never look at a left subtree. An empty tree has no largest value, so it throws `NoSuchElementException`.

The check counts how many nodes your `max()` visits, so a search of the whole tree will not pass.

~~~starter
import java.util.NoSuchElementException;

interface IntTree { int max(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int max() { throw new UnsupportedOperationException("write this"); }
}

final class TreeNode implements IntTree {
    static int visits = 0;   // the check uses this; leave it here
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int max() {
        visits++;
        throw new UnsupportedOperationException("write this");
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
IntTree t = new TreeNode(7, new TreeNode(3, new TreeNode(2, E, E), new TreeNode(5, E, E)), new TreeNode(10, new TreeNode(9, E, E), new TreeNode(15, new TreeNode(12, E, E), E)));
Check.check("max of 7(3(2, 5), 10(9, 15(12, .)))", 15, () -> t.max());
Check.check("nodes visited to find it", 3, () -> { TreeNode.visits = 0; t.max(); return TreeNode.visits; });
Check.check("max of 4(1, .): the root has no right side", 4, () -> new TreeNode(4, new TreeNode(1, E, E), E).max());
Check.check("empty.max() throws", "NoSuchElementException", () -> { try { E.max(); return "no exception"; } catch (java.util.NoSuchElementException e) { return "NoSuchElementException"; } });
~~~
~~~solution
import java.util.NoSuchElementException;

interface IntTree { int max(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public int max() { throw new NoSuchElementException("empty tree"); }
}

final class TreeNode implements IntTree {
    static int visits = 0;   // the check uses this; leave it here
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int max() {
        visits++;
        if (right == EmptyTree.get()) return value;
        return right.max();
    }
}
~~~
```

```code
mode: class
title: Insert without changing the tree
hint: `EmptyTree.insert(x)` makes a single node: `new TreeNode(x, this, this)`.
hint: In `TreeNode`, if `x < value`, return `new TreeNode(value, left.insert(x), right)`. Write the matching line for `x > value`.
hint: If `x == value`, the value is already there; returning `this` is fine, since nothing can change it.
Write `IntTree insert(int x)` in both classes. It returns a BST with every value of this one plus `x`; if `x` is already there, the result has the same values. The original tree must not change, and the side that `x` does not go into must be **reused**, not rebuilt. (`toString` and the getters are given for the check.)

~~~starter
interface IntTree { IntTree insert(int x); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public IntTree insert(int x) { return this; }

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

    IntTree left() { return left; }
    IntTree right() { return right; }

    public IntTree insert(int x) { return this; }

    @Override public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}
~~~
~~~check
IntTree E = EmptyTree.get();
IntTree t = new TreeNode(7, new TreeNode(3, E, E), new TreeNode(10, E, E));
Check.check("empty.insert(4)", "(4 . .)", () -> E.insert(4).toString());
Check.check("7(3, 10).insert(5)", "(7 (3 . (5 . .)) (10 . .))", () -> t.insert(5).toString());
Check.check("7(3, 10).insert(12)", "(7 (3 . .) (10 . (12 . .)))", () -> t.insert(12).toString());
Check.check("7(3, 10).insert(3): already there", "(7 (3 . .) (10 . .))", () -> t.insert(3).toString());
Check.check("the original after the inserts", "(7 (3 . .) (10 . .))", () -> { t.insert(5); t.insert(12); return t.toString(); });
Check.check("insert(5) reuses the right side (the same 10 object)", true, () -> t.insert(5) instanceof TreeNode n && n.right() == ((TreeNode) t).right());
~~~
~~~solution
interface IntTree { IntTree insert(int x); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public IntTree insert(int x) { return new TreeNode(x, this, this); }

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

    IntTree left() { return left; }
    IntTree right() { return right; }

    public IntTree insert(int x) {
        if (x < value) return new TreeNode(value, left.insert(x), right);
        if (x > value) return new TreeNode(value, left, right.insert(x));
        return this;
    }

    @Override public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}
~~~
```

## Step 5: Put it together: an immutable BST

This Gradle exercise is an immutable binary search tree, written as an interface and two classes, like the tree question on the quiz:

```text
Bst = Leaf + Node(value: int, left: Bst, right: Bst)
```

`Bst` is the interface, `Leaf` is the empty tree (shared as `Leaf.get()`), and `Node` is a node. Fill in both `Leaf` and `Node`. The two editors below open them, one file each; they are two parts of one exercise, and every Run button runs the same tests on both files. Any Run button saves both editors first. `contains` and `countBetween` should use the search-tree order to skip the side that cannot hold the answer. The hard part is `remove` on a node with two children; the hint is at the top of `Node.java`. You do not need to change `Bst.java`, but you may add helpers there (declared in the interface and written in both classes).

```exercise
title: An immutable binary search tree (1 of 2): Node.java
file: src/main/java/practice/bst/Node.java
smoke: practice.bst.BstSmokeTest
grade: practice.bst.BstGradeTest
solution: solutions/bst/Node.java
```

```exercise
title: An immutable binary search tree (2 of 2): Leaf.java
file: src/main/java/practice/bst/Leaf.java
smoke: practice.bst.BstSmokeTest
grade: practice.bst.BstGradeTest
solution: solutions/bst/Leaf.java
```

## Recap

- The BST rule: everything in the **left subtree** is smaller than the node, everything in the **right subtree** is larger, at every node. It is a rep invariant.
- Comparing each node with its children only is not enough: a value can be right for its parent and wrong for its grandparent (`7(3(., 9), 10)`).
- Check it with bounds: a helper `isBstBetween(long lo, long hi)`, declared in the interface, that narrows the range on the way down (left: `hi = value`; right: `lo = value`). Start with `Long.MIN_VALUE, Long.MAX_VALUE`.
- Methods may assume the rule, so `contains`, `max` and `insert` follow one path and skip the other side.
- `insert` on an immutable tree is a producer: it rebuilds the nodes on one path and shares everything else.
