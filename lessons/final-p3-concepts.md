# Practice questions: Part 3

New questions on recursion and recursive datatypes, for Part 3 of the final. Quiz 3 is a programming question, so most of this page is short code to write, with tracing questions in between. Trace on paper before you answer: draw the calls, or draw the tree.

Two words used all through the page:

- The **base case** is the input a recursive method answers directly, without calling itself (the empty tree, a message with no replies, a string of length 0 or 1).
- The **recursive step** calls the same method on something smaller (a subtree, a reply, a shorter string) and builds the answer from what comes back.

## Tracing recursion

```quiz
What does `g("abcdef")` return? Type the string without quotes.

~~~java
static String g(String s) {
    if (s.length() <= 1) return s;
    return g(s.substring(2)) + s.charAt(0);
}
~~~

= eca
hint: Write the calls down first: `g("abcdef")` calls `g("cdef")`, which calls `g("ef")`, which calls `g("")`.
hint: `g("")` returns `""`. Now go back up: `g("ef")` is `g("") + 'e'`. Each call adds its own first character *after* the answer from below.

> The calls go down two characters at a time: `g("abcdef")`, `g("cdef")`, `g("ef")`, `g("")`. The base case returns `""`. Then each call adds its first character to the *end* of the answer from below: `"" + 'e'` is `"e"`, then `"e" + 'c'` is `"ec"`, then `"ec" + 'a'` is `"eca"`. The work after the recursive call happens on the way back up, so the deepest call's character comes first.
```

```quiz
How many times is `f` called in total when you run `f(4)`? Count the first call too.

~~~java
static int f(int n) {
    if (n < 2) return n;
    return f(n - 1) + f(n - 2);
}
~~~

= 9
hint: Draw the calls as a tree: `f(4)` has two children, `f(3)` and `f(2)`. Keep going until every branch reaches `f(1)` or `f(0)`.
hint: `f(2)` makes 3 calls in all (itself, `f(1)`, `f(0)`). `f(3)` makes itself, plus all of `f(2)`'s, plus `f(1)`.

> Let C(n) be the number of calls `f(n)` makes, itself included. C(0) = C(1) = 1 (base cases). Otherwise C(n) = 1 + C(n-1) + C(n-2). So C(2) = 3, C(3) = 1 + 3 + 1 = 5, C(4) = 1 + 5 + 3 = 9. The same smaller problems (`f(2)`, `f(1)`) are solved again and again, which is why this way of computing Fibonacci numbers gets slow very fast.
```

```quiz
`digitSum(n)` should return the sum of the digits of `n`, for any `n >= 0`. For example `digitSum(472)` is `13`. The method has no base case yet:

~~~java
static int digitSum(int n) {
    // base case goes here
    return n % 10 + digitSum(n / 10);
}
~~~

Which lines, put at the comment, make it correct for every `n >= 0`? Select all.

- [x] `if (n == 0) return 0;`
- [x] `if (n < 10) return n;`
- [ ] `if (n == 1) return 1;` :: Try `n = 20`: it calls `digitSum(2)`, then `digitSum(0)`, and `0 / 10` is `0` again, so `digitSum(0)` calls itself forever (a `StackOverflowError`). Only numbers whose calls happen to pass through `1` would stop.
- [ ] `if (n < 10) return 0;` :: This stops, but it throws away the last remaining digit: `digitSum(472)` gives `2 + 7 + 0 = 9` instead of `13`. A one-digit number's digit sum is the number itself.
- [ ] `if (n < 0) return 0;` :: `n` never becomes negative: `n / 10` of a non-negative number is never below `0`. So the calls reach `0` and then call `digitSum(0)` forever.

> A base case must be **reached** by every chain of calls, and it must **return the right answer** for its input. Dividing by 10 always ends at `0`, so `n == 0` is reached, and the digit sum of 0 is 0. `n < 10` is reached one step earlier, and a one-digit number's digit sum is itself. The other choices either are never reached (`n < 0`), are reached only by some inputs (`n == 1`), or give the wrong value (`n < 10` returning `0`).
```

```quiz
This binary search uses a helper with two extra parameters, `lo` and `hi`. It searches `a[lo]` to `a[hi - 1]` of a sorted array. For some inputs it never stops (it throws `StackOverflowError`). Which line causes that?

~~~java
static boolean has(int[] a, int x) {
    return has(a, x, 0, a.length);                 // line A
}

static boolean has(int[] a, int x, int lo, int hi) {
    if (lo >= hi) return false;                    // line B
    int mid = (lo + hi) / 2;
    if (a[mid] == x) return true;
    if (a[mid] < x) return has(a, x, mid, hi);     // line C
    return has(a, x, lo, mid);                     // line D
}
~~~

- [x] Line C
- [ ] Line A :: Starting with `lo = 0` and `hi = a.length` covers the whole array, since `hi` is one past the last index searched.
- [ ] Line B :: When `lo >= hi`, the range `a[lo]` to `a[hi - 1]` is empty, so `x` is not there. This is the right base case.
- [ ] Line D :: The new range `lo` to `mid - 1` leaves out `mid`, which was already checked, and `mid < hi`, so the range always gets smaller.

> Each call must make the range strictly smaller, or it can repeat itself. Line C keeps `mid` in the range. When the range has one element (`hi = lo + 1`), `mid` is `lo`, so the call is `has(a, x, lo, hi)` again with the same `lo` and `hi`, forever. Try `has(new int[]{1, 3}, 5)`. The fix is `has(a, x, mid + 1, hi)`: `a[mid]` was already checked, so leave it out.
```

```code
title: Palindrome with a helper
mode: method
hint: Base case of the helper: when `lo >= hi`, there are zero or one characters left, and that reads the same both ways, so return `true`.
hint: Recursive step: if `s.charAt(lo) != s.charAt(hi)`, return `false`. Otherwise the answer is the same question on the inside: `isPal(s, lo + 1, hi - 1)`.
hint: `isPalindrome(s)` asks about the whole string: `return isPal(s, 0, s.length() - 1);`
A palindrome reads the same forwards and backwards, like `"level"`. Write both methods. Use recursion, not a loop.

- `static boolean isPal(String s, int lo, int hi)`: is the part of `s` from index `lo` to index `hi` (both included) a palindrome? If `lo >= hi`, the part has 0 or 1 characters, so it is.
- `static boolean isPalindrome(String s)`: is all of `s` a palindrome? It just calls the helper with the right starting values.

For example, `isPal("xabay", 1, 3)` is `true` (the part is `"aba"`), and `isPalindrome("abca")` is `false`.

~~~starter
static boolean isPal(String s, int lo, int hi) {
    return false;
}

static boolean isPalindrome(String s) {
    return false;
}
~~~
~~~check
Check.check("isPal(\"xabay\", 1, 3)", true, () -> isPal("xabay", 1, 3));
Check.check("isPal(\"xabay\", 0, 4)", false, () -> isPal("xabay", 0, 4));
Check.check("isPalindrome(\"level\")", true, () -> isPalindrome("level"));
Check.check("isPalindrome(\"abba\")", true, () -> isPalindrome("abba"));
Check.check("isPalindrome(\"abca\")", false, () -> isPalindrome("abca"));
Check.check("isPalindrome(\"\")", true, () -> isPalindrome(""));
Check.check("isPalindrome(\"z\")", true, () -> isPalindrome("z"));
Check.check("isPalindrome(\"ab\")", false, () -> isPalindrome("ab"));
~~~
~~~solution
static boolean isPal(String s, int lo, int hi) {
    if (lo >= hi) return true;
    if (s.charAt(lo) != s.charAt(hi)) return false;
    return isPal(s, lo + 1, hi - 1);
}

static boolean isPalindrome(String s) {
    return isPal(s, 0, s.length() - 1);
}
~~~
```

## Trees

The questions in this section use this tree:

```text
//          8
//        /   \
//       3     10
//      / \      \
//     1   6      14
//        / \
//       4   7
```

Three ways to visit every node, each named by *when* the node itself is visited:

- **Pre-order**: the node first, then its whole left subtree, then its whole right subtree.
- **In-order**: the whole left subtree, then the node, then the whole right subtree.
- **Post-order**: the whole left subtree, then the whole right subtree, then the node last.

```quiz
Type the pre-order of the tree above: the values in the order a pre-order visit reaches them, separated by commas.

= 8,3,1,6,4,7,10,14
= 8 3 1 6 4 7 10 14
hint: Pre-order starts at the root, so the first value is `8`. Next comes the *whole* left subtree (rooted at `3`) before anything on the right.
hint: The left subtree in pre-order is `3, 1, 6, 4, 7`: `3`, then its left (`1`), then its right subtree (`6, 4, 7`).

> Pre-order visits a node, then finishes its entire left subtree, then its entire right subtree. From `8`: go to `3`, then `1` (a leaf), back to `3`'s right subtree: `6`, `4`, `7`. The left side is done, so do `8`'s right subtree: `10`, `14`. Result: 8, 3, 1, 6, 4, 7, 10, 14. Rebuilding a BST by inserting its pre-order gives back the same tree, which is one reason pre-order is useful.
```

```quiz
`print()` is called on the root of the tree above. What does it print?

~~~java
// in EmptyTree
public void print() { }

// in TreeNode
public void print() {
    left.print();
    right.print();
    System.out.print(value + " ");
}
~~~

- [x] `1 4 7 6 3 14 10 8`
- [ ] `8 3 1 6 4 7 10 14` :: That is pre-order, where a node prints *before* its subtrees. Here the `print` line comes after both recursive calls.
- [ ] `1 3 4 6 7 8 10 14` :: That is in-order, which prints the node *between* its left and right subtrees. Here the node prints after both.
- [ ] `8 3 10 1 6 14 4 7` :: That is level by level, top to bottom. A recursive method like this one always finishes a whole subtree before moving on, so it cannot jump across levels.

> The node's own value prints after both recursive calls have finished, so this is post-order: left subtree, right subtree, node. The root `8` prints last. In `3`'s subtree: `1`, then `6`'s subtree (`4 7 6`), then `3`. Then `10`'s subtree: `14 10`. Then `8`. The position of the line that does the work, before, between or after the recursive calls, decides the order.
```

```quiz
This `leaves()` should count the leaves (nodes whose two children are both empty). What does it return for the tree above?

~~~java
// in EmptyTree
public int leaves() { return 1; }

// in TreeNode
public int leaves() { return left.leaves() + right.leaves(); }
~~~

= 9
hint: The method only gets numbers from `EmptyTree`. So it counts the empty trees, not the leaves.
hint: Count the empty subtrees: every node has two child slots. `1` has two empty ones, `10` has one (on its left), and so on.

> It returns 9, but the tree has only 4 leaves (`1`, `4`, `7`, `14`). Only `EmptyTree` ever returns a non-zero number, so the method counts empty trees: every node has 2 child slots, 8 nodes have 16 slots, 7 of them hold real nodes, so 9 are empty. (A tree with n nodes always has n + 1 empty subtrees.) The fix: `EmptyTree` returns `0`, and a `TreeNode` returns `1` when both children are empty and the sum of its children's counts otherwise.
```

```code
title: Height and leaves
mode: class
hint: `Empty` is the base case: it has no values, so its height is `0` and it has no leaves.
hint: A node's height is `1 + Math.max(left.height(), right.height())`.
hint: For `leaves()` in `Node`: if `left instanceof Empty && right instanceof Empty`, this node is a leaf, so return `1`. Otherwise return `left.leaves() + right.leaves()`.
`Tree = Empty + Node(value, left, right)`, written with records. Write both methods in both records.

- `height()`: the number of values on the longest path from the root down; `0` for an empty tree.
- `leaves()`: the number of nodes whose left and right are both empty.

For the tree `8(3(1, 6(4, 7)), 10(., 14))` above, the height is `4` and there are `4` leaves.

~~~starter
interface Tree {
    int height();
    int leaves();
}

record Empty() implements Tree {
    public int height() { return -1; }
    public int leaves() { return -1; }
}

record Node(int value, Tree left, Tree right) implements Tree {
    public int height() { return -1; }
    public int leaves() { return -1; }
}
~~~
~~~check
Tree E = new Empty();
Tree t = new Node(8, new Node(3, new Node(1, E, E), new Node(6, new Node(4, E, E), new Node(7, E, E))), new Node(10, E, new Node(14, E, E)));
Check.check("empty: height", 0, () -> E.height());
Check.check("empty: leaves", 0, () -> E.leaves());
Check.check("one node: height", 1, () -> new Node(5, E, E).height());
Check.check("one node: leaves", 1, () -> new Node(5, E, E).leaves());
Check.check("the tree above: height", 4, () -> t.height());
Check.check("the tree above: leaves", 4, () -> t.leaves());
Check.check("5(., 6(., 7)): leaves (a stick has one leaf)", 1, () -> new Node(5, E, new Node(6, E, new Node(7, E, E))).leaves());
~~~
~~~solution
interface Tree {
    int height();
    int leaves();
}

record Empty() implements Tree {
    public int height() { return 0; }
    public int leaves() { return 0; }
}

record Node(int value, Tree left, Tree right) implements Tree {
    public int height() { return 1 + Math.max(left.height(), right.height()); }
    public int leaves() {
        if (left instanceof Empty && right instanceof Empty) return 1;
        return left.leaves() + right.leaves();
    }
}
~~~
```

```code
title: Mirror a tree
mode: class
hint: The mirror of an empty tree is an empty tree: `Empty` can return `this`.
hint: A node's mirror keeps its value and swaps its sides. But each side must be mirrored too, not just moved.
hint: `return new Node(value, right.mirror(), left.mirror());`
`mirror()` returns a new tree that is the left-right mirror image of this one: at every node, the left and right subtrees swap places, all the way down. It is a **producer**: the old tree must not change (records cannot change anyway). `toString()` is given: `.` is an empty tree, and `(v L R)` is a node.

For example, the mirror of `(1 (2 (4 . .) .) (3 . .))` is `(1 (3 . .) (2 . (4 . .)))`.

~~~starter
interface Tree {
    Tree mirror();
}

record Empty() implements Tree {
    public Tree mirror() { return null; }
    public String toString() { return "."; }
}

record Node(int value, Tree left, Tree right) implements Tree {
    public Tree mirror() { return this; }
    public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}
~~~
~~~check
Tree E = new Empty();
Tree t = new Node(1, new Node(2, new Node(4, E, E), E), new Node(3, E, E));
Check.check("empty.mirror()", ".", () -> String.valueOf(E.mirror()));
Check.check("(5 . .).mirror()", "(5 . .)", () -> String.valueOf(new Node(5, E, E).mirror()));
Check.check("(1 (2 (4 . .) .) (3 . .)).mirror()", "(1 (3 . .) (2 . (4 . .)))", () -> String.valueOf(t.mirror()));
Check.check("mirror twice gives the original", t.toString(), () -> String.valueOf(t.mirror().mirror()));
~~~
~~~solution
interface Tree {
    Tree mirror();
}

record Empty() implements Tree {
    public Tree mirror() { return this; }
    public String toString() { return "."; }
}

record Node(int value, Tree left, Tree right) implements Tree {
    public Tree mirror() { return new Node(value, right.mirror(), left.mirror()); }
    public String toString() { return "(" + value + " " + left + " " + right + ")"; }
}
~~~
```

```code
title: Root-to-leaf path sum
mode: class
hint: Pass down what is left to find: from a node with value `v`, the rest of the path must add up to `target - v`.
hint: An empty tree has no path at all, so `false`. A leaf (both children empty) is the end of a path: return `value == target`.
hint: Any other node: `return left.hasPathSum(target - value) || right.hasPathSum(target - value);`
`hasPathSum(target)` is `true` if some path from the root down to a **leaf** (a node whose two children are both empty) has values adding up to `target`. The path must end at a leaf: in `5(3, .)` the only path is 5, 3, so `hasPathSum(5)` is `false`. An empty tree has no paths.

For the tree `8(3(1, 6(4, 7)), 10(., 14))`, the paths add up to 12, 21, 24 and 32.

~~~starter
interface Tree {
    boolean hasPathSum(int target);
}

record Empty() implements Tree {
    public boolean hasPathSum(int target) { return false; }
}

record Node(int value, Tree left, Tree right) implements Tree {
    public boolean hasPathSum(int target) { return false; }
}
~~~
~~~check
Tree E = new Empty();
Tree t = new Node(8, new Node(3, new Node(1, E, E), new Node(6, new Node(4, E, E), new Node(7, E, E))), new Node(10, E, new Node(14, E, E)));
Check.check("tree: hasPathSum(21), 8+3+6+4", true, () -> t.hasPathSum(21));
Check.check("tree: hasPathSum(32), 8+10+14", true, () -> t.hasPathSum(32));
Check.check("tree: hasPathSum(12), 8+3+1", true, () -> t.hasPathSum(12));
Check.check("tree: hasPathSum(18), 8+10 does not end at a leaf", false, () -> t.hasPathSum(18));
Check.check("tree: hasPathSum(11), 8+3 does not end at a leaf", false, () -> t.hasPathSum(11));
Check.check("5(3, .): hasPathSum(5), 5 is not a leaf", false, () -> new Node(5, new Node(3, E, E), E).hasPathSum(5));
Check.check("empty: hasPathSum(0)", false, () -> E.hasPathSum(0));
Check.check("single node 0: hasPathSum(0)", true, () -> new Node(0, E, E).hasPathSum(0));
~~~
~~~solution
interface Tree {
    boolean hasPathSum(int target);
}

record Empty() implements Tree {
    public boolean hasPathSum(int target) { return false; }
}

record Node(int value, Tree left, Tree right) implements Tree {
    public boolean hasPathSum(int target) {
        if (left instanceof Empty && right instanceof Empty) return value == target;
        return left.hasPathSum(target - value) || right.hasPathSum(target - value);
    }
}
~~~
```

Trees with a **list** of children (like `Message` and `OrgMember`) have no empty variant: a node with an empty list is the base case, and the recursive step is a loop over the children.

```quiz
`pathTo(target)` should return the folder names from this folder down to the folder named `target`, or an empty list if there is none. This version has a bug. What does `home.pathTo("cat")` return?

~~~java
// home
// +-- docs
// |   +-- notes
// +-- pics
//     +-- cat

public List<String> pathTo(String target) {
    if (name.equals(target)) return new ArrayList<>(List.of(name));
    for (Folder f : subs) {
        List<String> below = f.pathTo(target);
        below.add(0, name);
        return below;
    }
    return new ArrayList<>();
}
~~~

- [x] `[home, docs]`
- [ ] `[home, pics, cat]` :: That is the right answer, but this code never looks at `pics`: the `return` inside the loop runs during the first pass, for `docs`.
- [ ] `[]` :: `cat` is not under `docs`, so `docs.pathTo("cat")` should be empty. But `docs` still puts its own name in front and returns `[docs]`, and then `home` adds its own name.
- [ ] `[home, docs, notes]` :: `notes` has no subfolders, so its loop does not run, and it returns an empty list. Nobody adds `notes`.

> Trace it from the bottom. `notes.pathTo("cat")` returns `[]`. `docs` gets `[]`, adds its own name anyway, and returns `[docs]`, without trying any other subfolder. `home` gets `[docs]`, adds `home`, and returns `[home, docs]`. Two bugs: the `return` sits inside the loop, so only the first subfolder is ever searched; and the name is added even when nothing was found. The fix: `if (!below.isEmpty()) { below.add(0, name); return below; }` inside the loop, so the loop moves on to the next subfolder when this one finds nothing.
```

```code
title: Depth and widest folder
mode: class
hint: Start with `depth()`: find the largest `f.depth()` among the subfolders (start at `0`), and return `1 +` that. A folder with no subfolders gets `1 + 0`.
hint: For `widest()`, start with `subs.size()`, this folder's own number of children.
hint: Then loop: `best = Math.max(best, f.widest());` for each subfolder `f`, and return `best`.
`Folder(name, subs)` is an n-ary tree: each folder has a list of subfolders, which may be empty. Write:

- `depth()`: the number of folders on the longest path down from this one, this one included. A folder with no subfolders has depth `1`.
- `widest()`: the largest number of direct subfolders that any one folder in this tree has (this folder or any folder below it).

For `home` below, `depth()` is `3` and `widest()` is `3` (`docs` has three subfolders).

~~~java
// home
// +-- docs
// |   +-- a
// |   +-- b
// |   +-- c
// +-- pics
//     +-- cat
~~~

~~~starter
import java.util.*;

record Folder(String name, List<Folder> subs) {
    int depth() { return 0; }
    int widest() { return 0; }
}
~~~
~~~check
import java.util.*;
Folder leaf = new Folder("x", List.of());
Folder docs = new Folder("docs", List.of(new Folder("a", List.of()), new Folder("b", List.of()), new Folder("c", List.of())));
Folder home = new Folder("home", List.of(docs, new Folder("pics", List.of(new Folder("cat", List.of())))));
Folder deepLast = new Folder("r", List.of(new Folder("s", List.of()), new Folder("t", List.of(new Folder("u", List.of(new Folder("v", List.of())))))));
Check.check("a folder with no subfolders: depth", 1, () -> leaf.depth());
Check.check("a folder with no subfolders: widest", 0, () -> leaf.widest());
Check.check("home: depth", 3, () -> home.depth());
Check.check("home: widest (docs has 3)", 3, () -> home.widest());
Check.check("r(s, t(u(v))): depth, longest path under the last subfolder", 4, () -> deepLast.depth());
Check.check("r(s, t(u(v))): widest (r itself has 2)", 2, () -> deepLast.widest());
~~~
~~~solution
import java.util.*;

record Folder(String name, List<Folder> subs) {
    int depth() {
        int deepest = 0;
        for (Folder f : subs) deepest = Math.max(deepest, f.depth());
        return 1 + deepest;
    }

    int widest() {
        int best = subs.size();
        for (Folder f : subs) best = Math.max(best, f.widest());
        return best;
    }
}
~~~
```

## BSTs

A **binary search tree** (BST) is a binary tree where, at every node, every value in the left subtree is smaller than the node's value, and every value in the right subtree is larger. The rule is about whole subtrees, not only children. Inserting a value walks down from the root, going left when the new value is smaller and right when it is larger, and puts the value where the walk falls off the tree. Existing nodes never move.

```quiz
Starting from an empty BST, these values are inserted in this order: `5, 2, 8, 6, 1, 9, 7, 3`. Which tree is built?

~~~text
//  (A)               (B)               (C)               (D)
//       5                 5                 5                 1
//     /   \             /   \             /   \                \
//    2     8           2     8           2     7                2
//   / \   / \         / \   / \         / \   / \                \
//  1   3 6   9       1   3 6   9       1   3 6   8                3
//         \               /                       \               ...
//          7             7                         9          (a line up to 9)
~~~

- [x] (A)
- [ ] (B) :: `7` is larger than `6`, so at `6` the walk goes right, not left. Compare the new value with each node on the way down, and go right whenever it is larger.
- [ ] (C) :: Here `7` is `5`'s right child. But `8` was inserted before `7`, so `8` is already `5`'s right child when `7` arrives, and inserts never move a node. `7` has to go below `8`.
- [ ] (D) :: The first value inserted becomes the root and stays there. Sorting the values first and inserting them in order would build this line, but these values are not sorted.

> The first value, `5`, is the root. `2` goes left, `8` right. `6`: larger than `5`, smaller than `8`, so it becomes `8`'s left child. `1`: left of `5`, left of `2`. `9`: right of `5`, right of `8`. `7`: right of `5`, left of `8`, right of `6`. `3`: left of `5`, right of `2`. The shape depends on the insert order, and nodes never move once placed.
```

```quiz
Which of these are BSTs? Select all.

~~~text
//  (A)            (B)            (C)            (D)
//      20             20             20            20
//     /  \           /  \           /  \             \
//   10    30       10    30       10    30            30
//   / \             \    /        /       \             \
//  5   15           25  21       5        20             40
~~~

- [x] (A)
- [x] (D)
- [ ] (B) :: `25` is on the correct side of its parent `10`, but it is in `20`'s **left** subtree, and `25 > 20`. Every value on the left must be smaller than `20`, however deep it is.
- [ ] (C) :: The second `20` is in the right subtree of the root `20`, and the rule needs values on the right to be strictly *greater*. A BST has no repeated values.

> Check each value against **every** node above it, not only its parent: going left from a node sets an upper limit, going right sets a lower limit, and the limits pile up on the way down. In (B), `25` must be below `20` (it is left of `20`) and above `10`; it breaks the first limit. (C) repeats `20`. (D) is lopsided but every value is larger than all the nodes it is right of, so it is a BST. Being lopsided does not break the rule.
```

```quiz
This `countBetween(lo, hi)` counts the values `v` with `lo <= v <= hi` and skips subtrees that cannot help. It is called on the root of tree (A) from the question above about inserting `5, 2, 8, 6, 1, 9, 7, 3`, with `lo = 6` and `hi = 8`. Which nodes are **never** visited? Select all.

~~~java
// in Node
public int countBetween(int lo, int hi) {
    int n = 0;
    if (lo < value) n += left.countBetween(lo, hi);
    if (lo <= value && value <= hi) n++;
    if (value < hi) n += right.countBetween(lo, hi);
    return n;
}
~~~

- [x] `1`
- [x] `2`
- [x] `3`
- [x] `9`
- [ ] `5` :: The root is always visited: it is where the call starts. Its value is not counted (`5 < 6`), but it decides where to go next.
- [ ] `8` :: At `5`, `5 < 8` (`value < hi`), so the call goes right and reaches `8`.
- [ ] `6` :: At `8`, `6 < 8` (`lo < value`), so the call goes left and reaches `6`.
- [ ] `7` :: At `6`, `6 < 8` (`value < hi`), so the call goes right and reaches `7`.

> At `5`: `lo < 5` is false, so the whole left subtree (`2`, `1`, `3`) is skipped, because everything there is smaller than `5`, so smaller than `6`. Go right to `8` (counted). At `8`: go left to `6` (counted); `8 < 8` is false, so `9` is skipped: everything right of `8` is above `8`, so above `hi`. At `6`: `6 < 6` is false, so its (empty) left is skipped, and it goes right to `7` (counted). The answer is 3, found by visiting only 4 of the 8 nodes. That skipping is the reason to use a BST.
```

```code
title: BST contains that skips a subtree
mode: class
hint: An empty tree contains nothing: `Empty.contains` returns `false`.
hint: In `Node`: if `x == value`, return `true`. Otherwise go to **one** side only.
hint: `if (x < value) return left.contains(x); return right.contains(x);`
Write `contains(x)` for a BST. Use the BST order: look in **one** subtree only, the one that could hold `x`. The check hides a `Trap` in places a correct search never goes; it throws if your code looks there.

For example, in the tree `50(30(., 40), 70)`, a search for `40` visits `50`, then `30`, then `40`, and never looks at `70` or `30`'s left.

~~~starter
interface Bst {
    boolean contains(int x);
}

record Empty() implements Bst {
    public boolean contains(int x) { return true; }
}

record Node(int value, Bst left, Bst right) implements Bst {
    public boolean contains(int x) { return false; }
}

/** Placed where a correct search never looks. Do not change. */
record Trap() implements Bst {
    public boolean contains(int x) { throw new IllegalStateException("searched a subtree that cannot hold " + x); }
}
~~~
~~~check
Bst E = new Empty();
Bst t = new Node(50, new Node(30, new Trap(), new Node(40, E, E)), new Trap());
Bst u = new Node(50, new Trap(), new Node(70, new Node(60, E, E), new Trap()));
Check.check("50(30(trap, 40), trap): contains(40)", true, () -> t.contains(40));
Check.check("50(30(trap, 40), trap): contains(35)", false, () -> t.contains(35));
Check.check("50(30(trap, 40), trap): contains(50)", true, () -> t.contains(50));
Check.check("50(trap, 70(60, trap)): contains(60)", true, () -> u.contains(60));
Check.check("50(trap, 70(60, trap)): contains(65)", false, () -> u.contains(65));
Check.check("empty: contains(1)", false, () -> E.contains(1));
~~~
~~~solution
interface Bst {
    boolean contains(int x);
}

record Empty() implements Bst {
    public boolean contains(int x) { return false; }
}

record Node(int value, Bst left, Bst right) implements Bst {
    public boolean contains(int x) {
        if (x == value) return true;
        if (x < value) return left.contains(x);
        return right.contains(x);
    }
}

/** Placed where a correct search never looks. Do not change. */
record Trap() implements Bst {
    public boolean contains(int x) { throw new IllegalStateException("searched a subtree that cannot hold " + x); }
}
~~~
```
