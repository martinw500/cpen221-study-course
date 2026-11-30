# Review: recursion and recursive datatypes

By the end of this lesson you can trace a recursive method to see whether it stops and what it prints, count its calls, and write a new operation on a tree, including one that needs a helper and one that uses the order rule of a binary search tree. Every question here is new, so do not expect to have seen it.

## Step 1: Does it stop, and in what order?

Two checks you can run on any recursive method before you trust it:

- **Does it stop?** Every call must move toward the base case. If the input can skip over the base case, the calls never end and Java throws a `StackOverflowError` ([Does it stop, and is it right?](#/m3-rec-2)).
- **When does the work happen?** Code before the recursive call runs on the way down. Code after it runs on the way back up, in the opposite order of the calls.

```quiz
Here is a method.

~~~java
static int total(int n) {
    if (n == 0) return 0;
    return n + total(n - 2);
}
~~~

For which inputs does `total(n)` finish and return an answer? Select all.

- [x] `4` :: The calls go 4, 2, 0, and `0` is the base case. The answer is 6.
- [x] `6` :: The calls go 6, 4, 2, 0. It reaches the base case and returns 12.
- [ ] `5` :: The calls go 5, 3, 1, -1, -3 ... The number goes down by 2 and jumps over 0, so the base case is never reached.
- [x] `0` :: The base case answers at once.
- [ ] `-2` :: It goes -2, -4, -6 ... away from 0, so it never stops.

> The base case `n == 0` is only reached if counting down by 2 lands exactly on 0. That happens for even numbers that are 0 or more. For odd numbers, or negative ones, the argument skips or runs away from 0 and the method ends in a `StackOverflowError`. Checking the base case alone is not enough. Check that every allowed input gets to it.
```

```quiz
What does `go(3)` print?

~~~java
static void go(int n) {
    System.out.print(n);
    if (n > 1) go(n - 1);
    System.out.print(n);
}
~~~

Type all the digits with no spaces.

= 321123
hint: The first `print` runs before each recursive call, so the digits count down at first.
hint: When `go(1)` finishes, each waiting call runs its second `print` in turn: first the `1`, then the `2` of `go(2)`, then the `3` of `go(3)`.

> Going down, each call prints its `n` and then calls the next one: `3`, `2`, `1`. `go(1)` makes no more calls, so it prints its second `1` and returns. Then `go(2)` continues after its call and prints `2`, then `go(3)` prints `3`. The digits after the call come out in reverse order of the calls: `123`.
```

Now write one. `toBinary(n)` gives the binary digits of `n` as a string. The last binary digit of `n` is `n % 2`, and the digits in front of it are the binary digits of `n / 2`. For example, `toBinary(6)` is `"110"`: `6 / 2 = 3` gives `"11"`, and `6 % 2 = 0` goes on the end.

```code
title: Binary digits
hint: The base case is a number with a single binary digit: `n < 2`. Its answer is `String.valueOf(n)`.
hint: The smaller problem is `n / 2`. Its answer goes in front, because it holds the earlier digits.
hint: `return toBinary(n / 2) + (n % 2);`
Write `static String toBinary(int n)`. It returns `n` written in binary, with no leading zeros, except that `0` gives `"0"`. You can assume `n >= 0`.

For example, `toBinary(6)` is `"110"` and `toBinary(5)` is `"101"`.

~~~starter
static String toBinary(int n) {
    return "";
}
~~~
~~~check
Check.check("toBinary(0)", "0", () -> toBinary(0));
Check.check("toBinary(1)", "1", () -> toBinary(1));
Check.check("toBinary(5)", "101", () -> toBinary(5));
Check.check("toBinary(6)", "110", () -> toBinary(6));
Check.check("toBinary(40)", "101000", () -> toBinary(40));
~~~
~~~solution
static String toBinary(int n) {
    if (n < 2) return String.valueOf(n);
    return toBinary(n / 2) + (n % 2);
}
~~~
```

```quiz
How many calls to `toBinary` happen, counting the first one, when you run `toBinary(100)`? Type the number.

= 7
hint: Write the argument of each call: 100, then 100 / 2, and so on, until `n < 2`.
hint: The arguments are 100, 50, 25, 12, 6, 3, 1. Count them.

> The argument is halved each time (rounding down): 100, 50, 25, 12, 6, 3, 1. The call with `1` hits the base case, so there are 7 calls. Halving means the number of calls grows with the number of digits of `n`, not with `n` itself: `toBinary(1000000)` needs only about 20 calls ([Halving the problem](#/m3-rec-3)).
```

## Step 2: A type that is defined with itself

A recursive datatype needs at least one variant that does **not** contain the type again. That variant is the base case. A tree has the empty tree, and it has no children to ask ([A type defined in terms of itself](#/m3-tree-1)).

```quiz
Nobody may pass `null` to this constructor.

~~~java
record Chain(int value, Chain next) { }
~~~

Why can no program ever build a `Chain`?

- [ ] Because a record cannot contain a field of its own type. :: It can. A recursive type is allowed to refer to itself, as `Link` did in [A type defined in terms of itself](#/m3-tree-1). The problem is not the field.
- [x] Because to build a `Chain` you must already have a `Chain` to pass as `next`, and there is no variant that ends the chain.
- [ ] Because `value` is an `int`, and `int` cannot be used with recursion. :: The `int` has nothing to do with it. The same problem would happen with any other field type.
- [ ] Because `Chain` needs a `toString` method first. :: No method is needed to create an object. The missing piece is a way to stop.

> Every `Chain` needs a smaller `Chain` first, and that one needs another, so the first one can never be made. The fix is the one from [A type defined in terms of itself](#/m3-tree-1): make `Chain` an interface with two variants, a `Link` that holds the next `Chain` and an `End` that holds none, as the tree had its `EmptyTree`. Then `new Link(1, new End())` can be built, and `End` is where every operation stops.
```

Now an operation that needs a helper. Here is the tree type you know, with a new question: how many nodes have a value equal to their depth? Depth is how far a node is from the root, so the root has depth 0, its children depth 1, and so on.

```text
//        0            0 is at depth 0: counts
//      /   \
//     1     5         1 is at depth 1: counts. 5 is at depth 1: no.
//          /
//         2           2 is at depth 2: counts
```

A node cannot know its depth by itself. So the operation needs a helper with an extra parameter, `countMatchingDepth(int d)`, which is told its own depth. The one thing from [Helpers on the interface](#/m3-tree-3) you must remember: a helper called through `left` or `right` must be **declared in the interface**, and written in every class.

```code
mode: class
title: Nodes whose value equals their depth
hint: Press Check and read the error. `left` has type `Tree`, so `Tree` must declare the helper: `int countMatchingDepth(int d);`
hint: `Empty` has no nodes: its version of both methods returns `0`. Both new helpers must be `public`, because every method declared in an interface is public.
hint: In `Node`: `int here = (value == d) ? 1 : 0;` then `return here + left.countMatchingDepth(d + 1) + right.countMatchingDepth(d + 1);`
This code does not compile yet. Declare the helper, write it in both classes, and make `Node.countMatchingDepth()` start it at depth 0. The method returns how many nodes have a `value` equal to their depth.

~~~starter
interface Tree {
    int countMatchingDepth();
}

final class Empty implements Tree {
    private static final Empty INSTANCE = new Empty();
    private Empty() { }
    static Empty get() { return INSTANCE; }

    public int countMatchingDepth() { return 0; }
}

final class Node implements Tree {
    private final int value;
    private final Tree left, right;

    Node(int value, Tree left, Tree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int countMatchingDepth() {
        int here = (value == 0) ? 1 : 0;
        return here + left.countMatchingDepth(1) + right.countMatchingDepth(1);
    }
}
~~~
~~~check
Tree E = Empty.get();
Tree t = new Node(0, new Node(1, E, E), new Node(5, new Node(2, E, E), E));
Check.check("0(1, 5(2, .))", 3, () -> t.countMatchingDepth());
Check.check("empty tree", 0, () -> E.countMatchingDepth());
Check.check("single node 0", 1, () -> new Node(0, E, E).countMatchingDepth());
Check.check("single node 4", 0, () -> new Node(4, E, E).countMatchingDepth());
Check.check("3(1(2, .), .)", 2, () -> new Node(3, new Node(1, new Node(2, E, E), E), E).countMatchingDepth());
~~~
~~~solution
interface Tree {
    int countMatchingDepth();
    int countMatchingDepth(int d);
}

final class Empty implements Tree {
    private static final Empty INSTANCE = new Empty();
    private Empty() { }
    static Empty get() { return INSTANCE; }

    public int countMatchingDepth() { return 0; }
    public int countMatchingDepth(int d) { return 0; }
}

final class Node implements Tree {
    private final int value;
    private final Tree left, right;

    Node(int value, Tree left, Tree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int countMatchingDepth() { return countMatchingDepth(0); }

    public int countMatchingDepth(int d) {
        int here = (value == d) ? 1 : 0;
        return here + left.countMatchingDepth(d + 1) + right.countMatchingDepth(d + 1);
    }
}
~~~
```

## Step 3: Search trees

A binary search tree (BST) has a global rule: every value in the left subtree is below the node, and every value in the right subtree is above it. It is a rep invariant, like the ones in [Rep invariants](#/m2-ri-1). Checking only a node's two children is not enough; the bounds have to be carried down ([Carry the bounds down](#/m3-tree-4)).

```text
//          20
//        /    \
//      10      30
//     /  \    /
//    5   25  28
```

```quiz
You check whether this tree is a BST with `isBstBetween(lo, hi)`, starting at the root with no bounds. When the call reaches the node `25`, what are `lo` and `hi`? Write them as `lo, hi`.

= 10, 20
= (10, 20)
= lo=10, hi=20
= 10 and 20
hint: `25` is the right child of `10`. Going right from `10` sets the lower bound to `10`.
hint: Before that, the call went left from `20`, which set the upper bound to `20` and kept going.

> Going left from `20` gives the range `(-inf, 20)`. Going right from `10` raises the lower bound: `(10, 20)`. The value `25` is not below `20`, so `isBstBetween` returns `false`. Each parent looks fine on its own: `10 < 25`. Only the bound carried from the grandparent `20` catches it. So this tree is not a BST, even though no node is wrong about its own children.
```

Now use the order rule to do less work. In a BST, if a node's value is below `lo`, then everything in its left subtree is below `lo` too, so you only need to look right. The same idea works for `hi`.

```code
mode: class
title: Count values in a range
hint: There are three cases for a `Node`: the value is below `lo`, above `hi`, or inside `[lo, hi]`.
hint: If `value < lo`, the left subtree has only smaller values, so return `right.countBetween(lo, hi)`. If `value > hi`, return `left.countBetween(lo, hi)` only.
hint: If the value is inside, it counts as 1, and both sides may hold more: `1 + left.countBetween(lo, hi) + right.countBetween(lo, hi)`.
`countBetween(lo, hi)` returns how many values in this binary search tree are at least `lo` and at most `hi`. `Empty.countBetween` is written for you. Write `Node.countBetween`. The tree always obeys the BST rule, so skip any subtree that cannot hold a value in the range.

~~~starter
interface Bst {
    int countBetween(int lo, int hi);
}

final class Empty implements Bst {
    private static final Empty INSTANCE = new Empty();
    private Empty() { }
    static Empty get() { return INSTANCE; }

    public int countBetween(int lo, int hi) { return 0; }
}

final class Node implements Bst {
    private final int value;
    private final Bst left, right;

    Node(int value, Bst left, Bst right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int countBetween(int lo, int hi) {
        return 0;
    }
}
~~~
~~~check
Bst E = Empty.get();
Bst t = new Node(8, new Node(3, new Node(1, E, E), new Node(6, new Node(4, E, E), new Node(7, E, E))), new Node(10, E, new Node(14, new Node(13, E, E), E)));
Check.check("countBetween(4, 10)", 5, () -> t.countBetween(4, 10));
Check.check("countBetween(0, 100)", 9, () -> t.countBetween(0, 100));
Check.check("countBetween(9, 9)", 0, () -> t.countBetween(9, 9));
Check.check("countBetween(14, 14)", 1, () -> t.countBetween(14, 14));
Check.check("countBetween(11, 20)", 2, () -> t.countBetween(11, 20));
Check.check("empty tree", 0, () -> E.countBetween(0, 10));
Bst noLook = (lo, hi) -> { throw new IllegalStateException("searched a subtree that the BST rule says cannot hold a value in the range"); };
Check.check("5 with range [6, 20] skips its left subtree", 0, () -> new Node(5, noLook, E).countBetween(6, 20));
Check.check("5 with range [1, 4] skips its right subtree", 0, () -> new Node(5, E, noLook).countBetween(1, 4));
~~~
~~~solution
interface Bst {
    int countBetween(int lo, int hi);
}

final class Empty implements Bst {
    private static final Empty INSTANCE = new Empty();
    private Empty() { }
    static Empty get() { return INSTANCE; }

    public int countBetween(int lo, int hi) { return 0; }
}

final class Node implements Bst {
    private final int value;
    private final Bst left, right;

    Node(int value, Bst left, Bst right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public int countBetween(int lo, int hi) {
        if (value < lo) return right.countBetween(lo, hi);
        if (value > hi) return left.countBetween(lo, hi);
        return 1 + left.countBetween(lo, hi) + right.countBetween(lo, hi);
    }
}
~~~
```

## Step 4: Put it together: the folder tree

A file system is a tree with any number of children. A `Doc` is a file with a size. A `Folder` has a name and a list of children, each a whole `Item`. A folder with no children is where the recursion stops. Fill in `Doc` and `Folder`:

- `totalSize()` adds up the size of every `Doc` inside. A folder itself has size 0. Sizes can pass the `int` limit, so it returns a `long`.
- `pathTo(target)` lists the names from this item down to `target`, or is empty if `target` is not there.
- `namesUnique()` is true if no name appears twice anywhere in the tree. It is a global rule, so you will want a helper on `Item`, declared in the interface.

The exercise has three files, one editor each: `Doc.java`, `Folder.java`, and `Item.java` for your helper. Every Run button saves all three editors and runs the same tests on all of them.

```exercise
title: Folder tree (1 of 3): Doc.java
file: src/main/java/practice/recursion/Doc.java
smoke: practice.recursion.ItemSmokeTest
grade: practice.recursion.ItemGradeTest
solution: solutions/Doc.java
```

```exercise
title: Folder tree (2 of 3): Folder.java
file: src/main/java/practice/recursion/Folder.java
smoke: practice.recursion.ItemSmokeTest
grade: practice.recursion.ItemGradeTest
solution: solutions/Folder.java
```

```exercise
title: Folder tree (3 of 3): Item.java, for your helper
file: src/main/java/practice/recursion/Item.java
smoke: practice.recursion.ItemSmokeTest
grade: practice.recursion.ItemGradeTest
solution: solutions/Item.java
```

## Recap

- A recursive method must move toward its base case on every allowed input. Check the odd and the negative ones too.
- Code before the recursive call runs going down; code after it runs coming back up, in reverse.
- A recursive type needs a variant without the type inside it, and that variant is the base case.
- A helper with extra parameters, called through `left` or `right`, must be declared in the interface and written in every class.
- A BST check carries bounds down. A search over a BST can skip a whole subtree when the order rule says it cannot hold the answer.
