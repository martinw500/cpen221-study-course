# A type defined in terms of itself

```video
jxdEgfAsEg0 | Binary Trees Introduction · Nikhil Lohia · 12 min
```

By the end of this lesson you can read a recursive datatype definition like `IntTree = EmptyTree + TreeNode(value: int, left: IntTree, right: IntTree)`, write it in Java as an interface with one class per variant, and build trees with one shared empty tree instead of `null`.

## Step 1: Data that contains smaller data

In [A method that calls itself](#/m3-rec-1) you wrote methods that solve a problem by calling themselves on a smaller version of it. This unit does the same thing with **data**: a value that contains smaller values of its own type. A folder holds files and smaller folders. An email holds replies, and each reply can have its own replies.

The most common shape for this is a **tree**. Some words for its parts:

- A **node** is one item in the tree. The **root** is the node at the top.
- If node `b` hangs directly under node `a`, then `b` is a **child** of `a`, and `a` is the **parent** of `b`.
- A **leaf** is a node with no children.
- A **subtree** is any node together with everything below it.

A structure is a tree when three things are true:

1. There is exactly **one root**.
2. Every other node has **exactly one parent**.
3. There are **no cycles**: going down from parent to child, you never come back to a node you already passed.

```text
//          a           a is the root
//        /   \         b and c are children of a
//       b     c        d, e and c are leaves
//      / \             b, d, e is the subtree at b
//     d   e
```

A structure where some node has two parents, but there are still no cycles, is called a **DAG** (directed acyclic graph). It is not a tree.

```quiz
From Lecture 14. Which of these six structures are trees? Which are not, and why?

- [x] Email thread: each message replies to one earlier message
- [x] File system: folders contain files and folders
- [x] Org chart: everyone reports to one manager
- [ ] Git history: each commit points to its parent commit(s) :: A merge commit has two parents. One node with two parents breaks rule 2, so Git history is a DAG, not a tree.
- [ ] Course prerequisites: a course requires other courses :: One course (say, a first-year maths course) can be required by many others, and a course can require several. Nodes with several parents make it a DAG.
- [x] Book outline: chapters → sections → subsections

> A tree needs one root, exactly one parent for every other node, and no cycles. Email threads, file systems, org charts and book outlines all have that shape. Git history and prerequisites are DAGs: no cycles, but some nodes have more than one parent. (The lecture adds: a file system with shortcuts or links stops being a tree too, because a link gives a folder a second parent.)
```

```quiz
Each structure is written as a list of parent → child arrows. Which ones are trees? Select all.

- [x] `a → b`, `a → c`, `b → d`, `b → e`
- [ ] `a → b`, `a → c`, `b → d`, `c → d` :: `d` has two parents, `b` and `c`. That breaks "exactly one parent", so this is a DAG.
- [ ] `a → b`, `b → c`, `c → a` :: Following the arrows from `a` comes back to `a`: a cycle. There is not even a root, since every node has a parent.
- [ ] `a → b`, `c → d` :: Both `a` and `c` have no parent, so there are two roots. This is two separate trees, not one.

> Only the first passes all three rules: one root (`a`), one parent for every other node, and no cycles. The others each break one rule: two parents, a cycle, two roots.
```

## Step 2: Writing the definition, then the Java

The lecture writes a recursive type as a **datatype definition**:

```text
IntTree = EmptyTree + TreeNode(value: int, left: IntTree, right: IntTree)
```

Read `+` as "or". An `IntTree` is either an `EmptyTree` (a tree with no nodes) or a `TreeNode` (a value with a left and a right subtree). Each choice is called a **variant**. The type is **recursive** because `IntTree` appears inside its own definition: a `TreeNode` holds two smaller `IntTree`s. Two more from the lecture: `IntList = Empty + Node(value: int, next: IntList)` is a linked list, and `NatNum = Zero + Succ(pred: NatNum)` builds whole numbers as "zero, or one more than a smaller number".

To turn a definition into Java (Lecture 14):

1. The datatype becomes an **interface**.
2. Each variant becomes a **class** that implements it.
3. The variant's parts become **`private final` fields**, so the tree is immutable (see [Copies, views and immutable classes](#/m2-mut-3)).
4. Each operation is declared in the interface and written once in each class (next lesson).

```java
interface IntTree { }

final class EmptyTree implements IntTree { }

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;   // the key line: IntTree, not TreeNode

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }
}
```

The key line types `left` and `right` as `IntTree`, so each one can be either variant: another `TreeNode`, or an `EmptyTree` where the tree stops. `final class` means no one can write a subclass, so no surprise third variant can appear.

```quiz
`NatNum = Zero + Succ(pred: NatNum)`. Which field belongs in the class `Succ`?

- [x] `private final NatNum pred;`
- [ ] `private final Succ pred;` :: Then `pred` could never be a `Zero`. Every `Succ` would need another `Succ` inside it, forever, so you could never finish building one.
- [ ] `private final int pred;` :: The definition says `pred` is a `NatNum`, not an `int`. An `int` field loses the recursion: the smaller number is gone.
- [ ] `private NatNum pred;` :: The type is right, but without `final` the field could be changed later. The course's recursive types are immutable.

> The field gets the type written in the definition, `NatNum`, so it can hold either variant: a `Zero`, where the number stops, or another `Succ`. `private final` keeps it hidden and unchangeable.
```

```code
mode: class
title: Fix the Link class
hint: Look at the definition: what type does it give `next`? The starter uses a different one.
hint: With `Link next`, a link can only point at another `Link`, so `new Link(2, new End())` cannot compile. Change the field and the constructor parameter to `Chain`.
hint: Then make both fields `private final`: `private final int value;` and `private final Chain next;`.
This definition describes a chain of numbers:

~~~text
Chain = End + Link(value: int, next: Chain)
~~~

`Chain` and `End` are done. `Link` does not follow the definition or the recipe. Fix it so that the check can build the chain `1 → 2 → end` with `new Link(1, new Link(2, new End()))`.

~~~starter
interface Chain { }

final class End implements Chain { }

final class Link implements Chain {
    int value;
    Link next;

    Link(int value, Link next) {
        this.value = value;
        this.next = next;
    }
}
~~~
~~~check
import java.lang.reflect.*;
Check.check("new Link(1, new Link(2, new End())) builds a Chain", true, () -> { Chain c = new Link(1, new Link(2, new End())); return c instanceof Link; });
Check.check("type of the field next", "Chain", () -> { try { return Link.class.getDeclaredField("next").getType().getSimpleName(); } catch (NoSuchFieldException e) { return "no field called next"; } });
Check.check("value and next are both private final", true, () -> {
    try {
        int mv = Link.class.getDeclaredField("value").getModifiers(), mn = Link.class.getDeclaredField("next").getModifiers();
        return Modifier.isPrivate(mv) && Modifier.isFinal(mv) && Modifier.isPrivate(mn) && Modifier.isFinal(mn);
    } catch (NoSuchFieldException e) { return false; }
});
~~~
~~~solution
interface Chain { }

final class End implements Chain { }

final class Link implements Chain {
    private final int value;
    private final Chain next;

    Link(int value, Chain next) {
        this.value = value;
        this.next = next;
    }
}
~~~
```

## Step 3: An empty-tree object, not null

Why have an `EmptyTree` class at all? You could write `null` for "no child". The trouble: `null` is not an object, so calling a method on it stops the program with a `NullPointerException` (from [Module 0](#/m0-classes-4)). Every method would need an `if (left != null)` before each call, and one forgotten check is a crash.

With an `EmptyTree` class, every child is a real object, so every call works. Here both classes answer `isEmpty()`, and `isLeaf()` asks its children without any `null` check:

```java
interface IntTree { boolean isEmpty(); }

final class EmptyTree implements IntTree {
    public boolean isEmpty() { return true; }
}

final class TreeNode implements IntTree {
    ...
    public boolean isEmpty() { return false; }
    public boolean isLeaf() { return left.isEmpty() && right.isEmpty(); }   // left is never null
}
```

Every empty tree is the same, so one object can stand for all of them. Making exactly one object of a class and handing it to everyone is called the **Singleton pattern**:

```java
final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();   // the one object
    private EmptyTree() { }                                      // nobody else can call new
    static EmptyTree get() { return INSTANCE; }                  // everyone asks for it here
    public boolean isEmpty() { return true; }
}
```

The `private` constructor is the key line: outside the class, `new EmptyTree()` no longer compiles, so `EmptyTree.get()` is the only way to get one.

```quiz
From Lecture 14. Suppose `null` means "no child", so every method has to check `if (left != null)` before it calls `left.size()`. What happens if one method forgets a null check?

- [x] A `NullPointerException` when that method reaches a missing child
- [ ] A compile error :: The compiler cannot see which variables will hold `null` when the program runs, so the code compiles. The mistake shows up only when the program runs.
- [ ] The call returns 0 :: Java never makes up an answer for a call on `null`. There is no object to run a method on, so the program stops.
- [ ] Nothing, as long as the tree has no missing children :: Every tree has missing children: each leaf has two. Sooner or later the method reaches one.

> A NullPointerException. The lecture's point: with an `EmptyTree` class there is nothing to forget, because every child is a real object with its own methods, and the compiler insists that every variant implements every operation.
```

```code
mode: class
title: One EmptyTree for everyone
hint: Follow the Singleton example above: three lines.
hint: Add `private static final EmptyTree INSTANCE = new EmptyTree();` and make the constructor `private`.
hint: Add `static EmptyTree get() { return INSTANCE; }`.
Make `EmptyTree` a singleton: give it a `static EmptyTree get()` that always returns the same object, and make sure no other class can call `new EmptyTree()`.

~~~starter
interface IntTree { boolean isEmpty(); }

final class EmptyTree implements IntTree {
    EmptyTree() { }

    public boolean isEmpty() { return true; }
}
~~~
~~~check
import java.lang.reflect.*;
Check.check("EmptyTree.get().isEmpty()", true, () -> EmptyTree.get().isEmpty());
Check.check("EmptyTree.get() == EmptyTree.get() (the same object)", true, () -> EmptyTree.get() == EmptyTree.get());
Check.check("the constructor is private", true, () -> { try { return Modifier.isPrivate(EmptyTree.class.getDeclaredConstructor().getModifiers()); } catch (NoSuchMethodException e) { return false; } });
~~~
~~~solution
interface IntTree { boolean isEmpty(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();

    private EmptyTree() { }

    static EmptyTree get() { return INSTANCE; }

    public boolean isEmpty() { return true; }
}
~~~
```

```code
mode: class
title: No more null
hint: Press Check and read the error: a `NullPointerException`. Which line passes `null` as a child?
hint: Every `null` in `Trees` stands for "no child". The shared empty tree means the same thing.
hint: Replace each `null` with `EmptyTree.get()`. Leave the tree classes alone.
The tree classes are done. `Trees` builds small trees, but it uses `null` for a missing child, so `isLeaf()` crashes. Fix `Trees` so every missing child is the shared empty tree.

~~~starter
interface IntTree { boolean isEmpty(); boolean isLeaf(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean isEmpty() { return true; }
    public boolean isLeaf() { return false; }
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

    public boolean isEmpty() { return false; }
    public boolean isLeaf() { return left.isEmpty() && right.isEmpty(); }
}

class Trees {
    /** A single node holding v, with no children. */
    static TreeNode leaf(int v) {
        return new TreeNode(v, null, null);
    }

    /** A node holding v, with a leaf l on its left and nothing on its right. */
    static TreeNode withLeft(int v, int l) {
        return new TreeNode(v, leaf(l), null);
    }
}
~~~
~~~check
Check.check("Trees.leaf(4).isLeaf()", true, () -> Trees.leaf(4).isLeaf());
Check.check("Trees.withLeft(5, 6).isLeaf()", false, () -> Trees.withLeft(5, 6).isLeaf());
Check.check("Trees.withLeft(5, 6).right().isEmpty()", true, () -> Trees.withLeft(5, 6).right().isEmpty());
Check.check("Trees.withLeft(5, 6).left().isLeaf()", true, () -> Trees.withLeft(5, 6).left().isLeaf());
~~~
~~~solution
interface IntTree { boolean isEmpty(); boolean isLeaf(); }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    public boolean isEmpty() { return true; }
    public boolean isLeaf() { return false; }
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

    public boolean isEmpty() { return false; }
    public boolean isLeaf() { return left.isEmpty() && right.isEmpty(); }
}

class Trees {
    /** A single node holding v, with no children. */
    static TreeNode leaf(int v) {
        return new TreeNode(v, EmptyTree.get(), EmptyTree.get());
    }

    /** A node holding v, with a leaf l on its left and nothing on its right. */
    static TreeNode withLeft(int v, int l) {
        return new TreeNode(v, leaf(l), EmptyTree.get());
    }
}
~~~
```

## Step 4: The tree in memory, and sharing

A variable never holds a whole tree. It holds an arrow (a reference) to one `TreeNode` object, and that object's `left` and `right` fields are arrows to other objects. Here is `7` with children `3` and `10`. With the singleton, all four "no child" arrows point at the same `EmptyTree`:

```text
              t
              |
              v
        [TreeNode 7]
         left  right
          |      |
          v      v
 [TreeNode 3]  [TreeNode 10]
  left right    left right
    |    |       |    |
    +----+---+---+----+
             |
             v
        [EmptyTree]      one shared object
```

Because nothing points back up, there are no cycles, and building always starts from the bottom: you cannot make a `TreeNode` until its children exist.

Two trees can even share a subtree:

```java
IntTree E = EmptyTree.get();
IntTree small = new TreeNode(3, E, E);
IntTree a = new TreeNode(7, small, E);   // a's left is small
IntTree b = new TreeNode(9, E, small);   // b's right is the SAME small object
```

That is three `TreeNode` objects for two trees of two nodes each. Sharing parts like this is called **structural sharing**. It is safe only because the tree is immutable: no one can change `small`, so `a` and `b` each always look exactly as they did when built. If `TreeNode` had a `setValue` method, changing `small` through `a` would also change `b`, the aliasing bug from [Aliasing: two names, one object](#/m2-mut-2). The lecture asks the same question about the one `EmptyTree`: sharing it is safe because it is immutable, so nobody can change it, and nobody can notice it is shared.

```quiz
How many `TreeNode` objects does this code create?

~~~java
IntTree E = EmptyTree.get();
IntTree x = new TreeNode(1, E, E);
IntTree y = new TreeNode(2, x, x);
IntTree z = new TreeNode(3, y, x);
~~~

= 3
hint: Count the `new TreeNode` calls, not the values you would see if you drew `z`.
hint: Drawn out, `z` shows five values (3, then 2 and 1, then 1 and 1), but some of them are the same object.

> Each `new` makes one object, and there are three. Drawn as a tree, `z` shows five values: `3` at the root, `2` and `1` below it, and two more `1`s below the `2`. All three `1`s are the same `x` object, reached by three different arrows. That is safe because `x` can never change.
```

```code
mode: class
title: Two trees, one shared subtree
hint: Build from the bottom up: first the shared subtree `5(4, 6)`, stored in a variable, then each root.
hint: `IntTree E = EmptyTree.get(); IntTree five = new TreeNode(5, new TreeNode(4, E, E), new TreeNode(6, E, E));`
hint: Then `a` is `new TreeNode(8, five, E)` and `b` is `new TreeNode(2, E, five)`. Return `new IntTree[]{a, b}`.
The tree classes are done. Write `static IntTree[] twoTrees()` in `Forest`. It returns `{a, b}`, these two trees:

~~~text
//   a:     8            b:   2
//         / \               / \
//        5   .             .   5
//       / \                   / \
//      4   6                 4   6
~~~

A `.` is an empty tree. The subtree `5(4, 6)` must be built only once: `a`'s left and `b`'s right must be the very same object.

~~~starter
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    int value() { return value; }
    IntTree left() { return left; }
    IntTree right() { return right; }
}

class Forest {
    static IntTree[] twoTrees() {
        return new IntTree[]{ EmptyTree.get(), EmptyTree.get() };
    }
}
~~~
~~~check
class Show { static String of(IntTree t) { return t instanceof TreeNode n ? "(" + n.value() + " " + of(n.left()) + " " + of(n.right()) + ")" : "."; } }
Check.check("tree a, written (value left right) with . for empty", "(8 (5 (4 . .) (6 . .)) .)", () -> Show.of(Forest.twoTrees()[0]));
Check.check("tree b", "(2 . (5 (4 . .) (6 . .)))", () -> Show.of(Forest.twoTrees()[1]));
Check.check("a's left and b's right are the same object", true, () -> {
    IntTree[] t = Forest.twoTrees();
    return t[0] instanceof TreeNode ta && t[1] instanceof TreeNode tb && ta.left() instanceof TreeNode && ta.left() == tb.right();
});
~~~
~~~solution
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    int value() { return value; }
    IntTree left() { return left; }
    IntTree right() { return right; }
}

class Forest {
    static IntTree[] twoTrees() {
        IntTree E = EmptyTree.get();
        IntTree five = new TreeNode(5, new TreeNode(4, E, E), new TreeNode(6, E, E));
        IntTree a = new TreeNode(8, five, E);
        IntTree b = new TreeNode(2, E, five);
        return new IntTree[]{ a, b };
    }
}
~~~
```

## Step 5: Put it together: build a tree and print it

A tree is easier to check when it can print itself. The course writes a tree as `(value left right)`, with `.` for an empty tree, so a single node `4` is `(4 . .)`.

Here is the trick. When Java joins an object into a `String` with `+`, it calls that object's `toString()`. So in `TreeNode`, the line

```java
return "(" + value + " " + left + " " + right + ")";
```

asks `left` and `right` to print themselves. An `EmptyTree` answers `"."`. A `TreeNode` answers with its own brackets, which ask its own children, and so on down to the empty trees. This is your first method that follows the shape of the tree; the next lesson shows why methods like it always finish and give the right answer.

```code
mode: class
title: Print a tree
hint: `EmptyTree.toString()` has one job: return `"."`.
hint: In `TreeNode.toString()`, use the line from the explanation above. Mind the spaces: one between each part.
hint: Both methods need `public String toString()`, because they override `Object`'s `toString`.
Write `toString()` in both classes. An empty tree prints as `.`, and a node prints as `(value left right)`. For example, `7` with a left child `3` and no right child prints as `(7 (3 . .) .)`.

~~~starter
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    @Override
    public String toString() {
        return "";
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

    @Override
    public String toString() {
        return "" + value;
    }
}
~~~
~~~check
IntTree E = EmptyTree.get();
Check.check("EmptyTree.get().toString()", ".", () -> EmptyTree.get().toString());
Check.check("a single node 4", "(4 . .)", () -> new TreeNode(4, E, E).toString());
Check.check("7 with left child 3", "(7 (3 . .) .)", () -> new TreeNode(7, new TreeNode(3, E, E), E).toString());
Check.check("a three-level tree", "(1 (2 . (3 . .)) (4 . .))", () -> new TreeNode(1, new TreeNode(2, E, new TreeNode(3, E, E)), new TreeNode(4, E, E)).toString());
~~~
~~~solution
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    @Override
    public String toString() {
        return ".";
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

    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
~~~
```

Now build one from a drawing. The `toString` you just wrote is already in place, so the check can print your tree.

```code
mode: class
title: Build it from the drawing
hint: Start with `IntTree E = EmptyTree.get();` so the empty trees are short to write.
hint: Build from the leaves up: make `3`, then `4` (with `3` on its left), then `2` (with `1` and `4`), and so on, keeping each in a variable.
hint: The root is `new TreeNode(6, two, eight)`, where `eight` is `new TreeNode(8, E, new TreeNode(9, E, E))`.
Write `static IntTree build()` in `Trees`. It returns this tree:

~~~text
//          6
//        /   \
//       2     8
//      / \     \
//     1   4     9
//        /
//       3
~~~

~~~starter
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    @Override
    public String toString() { return "."; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}

class Trees {
    static IntTree build() {
        IntTree E = EmptyTree.get();
        return new TreeNode(6, E, E);
    }
}
~~~
~~~check
Check.check("Trees.build()", "(6 (2 (1 . .) (4 (3 . .) .)) (8 . (9 . .)))", () -> Trees.build().toString());
~~~
~~~solution
interface IntTree { }

final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();
    private EmptyTree() { }
    static EmptyTree get() { return INSTANCE; }

    @Override
    public String toString() { return "."; }
}

final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left, right;

    TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}

class Trees {
    static IntTree build() {
        IntTree E = EmptyTree.get();
        IntTree four = new TreeNode(4, new TreeNode(3, E, E), E);
        IntTree two = new TreeNode(2, new TreeNode(1, E, E), four);
        IntTree eight = new TreeNode(8, E, new TreeNode(9, E, E));
        return new TreeNode(6, two, eight);
    }
}
~~~
```

## Recap

- A **tree** has one root, exactly one parent for every other node, and no cycles. Several parents make it a DAG.
- A **recursive datatype** names itself in its definition: `IntTree = EmptyTree + TreeNode(value: int, left: IntTree, right: IntTree)`. Read `+` as "or"; each choice is a variant.
- In Java: an interface for the type, one `final class` per variant, and `private final` fields typed as the interface (`IntTree left`), so a child can be either variant.
- Use one shared `EmptyTree` object (`EmptyTree.get()`, the Singleton pattern) instead of `null`, so every child is a real object and no method can crash on a missing child.
- Immutable trees can safely share subtrees (structural sharing): nobody can change a shared part.
