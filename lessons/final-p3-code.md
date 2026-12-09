# Programming questions: Part 3

Four new programming questions in the Quiz 3 format: a recursive type split over a few files, with the fields, constructors and `toString()` provided, and methods for you to finish. Each method has its own tests, so one broken method does not fail the others, just as on the quiz.

How to work each question, as on the quiz:

- Read the type and the example, and draw the example tree on paper.
- For each method, decide the base case answer first (the empty variant, or a node with no children), then the recursive step.
- Run the **quick tests** (like `Tests.java` on PrairieLearn) as you go, then the **full tests** (like the hidden grading tests).
- On the quiz you will not see grading results: the last version you save is marked after the quiz ends. So debug with the quick tests and with small examples of your own, and save often.
- A helper that you call on a child (such as `tail.reverseOnto(...)`) must be declared in the interface and written in every class. If a method does not compile, every test that calls it fails, so keep each method compiling.

Each question has its own editors; every Run button in one question runs the same tests and saves all of that question's editors first. **Solution ideas** under each question give the plan for every method, if you get stuck.

## Question 1: IntList

```text
IntList = Empty + Cons(head: int, tail: IntList)
```

A list is either empty, or one number (the **head**) in front of a shorter list (the **tail**). `Empty` is the empty list; there is only one, `Empty.get()`. The fields, the constructor and `toString()` are provided. The list 4, 9, 2 is built and printed like this:

```java
IntList E = Empty.get();
IntList list = new Cons(4, new Cons(9, new Cons(2, E)));
System.out.println(list);   // 4 :: 9 :: 2 :: []
```

**Your task.** Complete the TODOs in `Empty.java` and `Cons.java`. Do not change any method signature. You may add helper methods to the interface (then write them in both classes, not `static`). No method may change an existing list.

1. `int size()` and `int sum()`: the number of values and their sum; both `0` for the empty list. In the example, `3` and `15`.
2. `boolean contains(int x)`: is `x` in the list? `list.contains(9)` is `true`, `list.contains(5)` is `false`.
3. `IntList append(IntList other)`: the values of this list followed by those of `other`. `list.append(new Cons(7, E))` prints `4 :: 9 :: 2 :: 7 :: []`.
4. `IntList reverse()`: the same values in the opposite order. `list.reverse()` prints `2 :: 9 :: 4 :: []`.
5. `int max()`: the largest value; throws `NoSuchElementException` on the empty list. `list.max()` is `9`.

The full tests also try the empty list for every method, a list of 500 values, values first, middle and last, all-negative lists for `max`, and check that `append` and `reverse` leave both original lists unchanged.

```exercise
title: IntList (1 of 3): Cons.java
file: src/main/java/practice/exam/intlist/Cons.java
smoke: practice.exam.intlist.IntListSmokeTest
grade: practice.exam.intlist.IntListGradeTest
solution: solutions/exam/intlist/Cons.java
```

```exercise
title: IntList (2 of 3): Empty.java
file: src/main/java/practice/exam/intlist/Empty.java
smoke: practice.exam.intlist.IntListSmokeTest
grade: practice.exam.intlist.IntListGradeTest
solution: solutions/exam/intlist/Empty.java
```

```exercise
title: IntList (3 of 3): IntList.java, for your helpers
file: src/main/java/practice/exam/intlist/IntList.java
smoke: practice.exam.intlist.IntListSmokeTest
grade: practice.exam.intlist.IntListGradeTest
solution: solutions/exam/intlist/IntList.java
```

<details><summary>Solution ideas</summary>

- **`size`, `sum`, `contains`**: `Empty` answers `0`, `0`, `false`. A `Cons` handles its head and trusts the tail: `1 + tail.size()`, `head + tail.sum()`, `head == x || tail.contains(x)`.
- **`append(other)`**: putting nothing in front of `other` gives `other`, so `Empty` returns `other`. A `Cons` keeps its head in front of (its tail followed by `other`): `new Cons(head, tail.append(other))`. Nothing is changed; new `Cons` cells are built along this list, and `other` is shared.
- **`reverse()`**: `Empty` reverses to itself. The simplest step for a `Cons`: reverse the tail, then put the head at the end: `tail.reverse().append(new Cons(head, Empty.get()))`. It is correct, but it copies the list again at every level, so it is slow on long lists. The faster way uses a helper with an extra parameter, `IntList reverseOnto(IntList acc)`, declared in the interface: "this list reversed, followed by `acc`". `Empty` returns `acc`. A `Cons` moves its head onto the front of `acc` and carries on with the tail: `tail.reverseOnto(new Cons(head, acc))`. Then `reverse()` is `reverseOnto(Empty.get())`.
- **`max()`**: `Empty` throws `NoSuchElementException`. A `Cons` must never ask the empty list: if `tail == Empty.get()`, its head is the max; otherwise `Math.max(head, tail.max())`. Do not make `Empty` return `0`: for a list of negative numbers, that fake `0` would win.

</details>

## Question 2: Arithmetic expressions

```text
Expr = Num(value: int) + Var(name: String) + Add(left: Expr, right: Expr) + Mul(left: Expr, right: Expr)
```

An expression is a number, a variable, a sum of two expressions, or a product of two expressions. `(x + 2) * y` is this tree:

```java
//        Mul
//       /   \
//     Add    Var y
//    /   \
// Var x  Num 2
Expr e = new Mul(new Add(new Var("x"), new Num(2)), new Var("y"));
```

The fields, constructors, getters (`value()`, `name()`, `left()`, `right()`), `equals` and `hashCode` are provided. Two expressions are `equals` when they have the same shape, numbers and names.

**Your task.** Complete the TODOs in all four classes. Do not change any method signature. You may add helper methods to the interface.

1. `int eval(Map<String, Integer> env)`: the value of the expression when each variable has its value in `env` (the **environment**). Throws `NoSuchElementException` if a variable in the expression has no value in `env`. `e.eval(Map.of("x", 3, "y", 4))` is `(3 + 2) * 4 = 20`.
2. `int countVars()`: the number of `Var` nodes; a variable that appears twice counts twice. `e.countVars()` is `2`, and for `x * x + y` it is `3`.
3. `Expr simplify()`: simplify the parts first, then apply these rules to the result:
   - constant folding: `Num a + Num b` becomes `Num (a + b)`, and `Num a * Num b` becomes `Num (a * b)`;
   - `e + 0` and `0 + e` become `e`;
   - `e * 1` and `1 * e` become `e`.

   No other rules (`x * 0` stays as it is). The original expression does not change. For example, `(x + 0) * (2 + 3)` simplifies to `x * 5`, and `1 * (x + (0 * 4))` simplifies to `x`: `0 * 4` folds to `0`, then `x + 0` becomes `x`, then `1 * x` becomes `x`.
4. `String toString()`: parentheses around every `Add` and every `Mul`, and one space on each side of `+` and `*`. `e.toString()` is `((x + 2) * y)`; a negative number prints as `-1`.

Write `toString()` early: when a test fails, the message prints the expressions with it. The full tests also try deep expressions, a missing variable two levels down, every simplify rule on both sides, rules that only apply after the parts are simplified, and expressions no rule changes.

```exercise
title: Expr (1 of 5): Num.java
file: src/main/java/practice/exam/expr/Num.java
smoke: practice.exam.expr.ExprSmokeTest
grade: practice.exam.expr.ExprGradeTest
solution: solutions/exam/expr/Num.java
```

```exercise
title: Expr (2 of 5): Var.java
file: src/main/java/practice/exam/expr/Var.java
smoke: practice.exam.expr.ExprSmokeTest
grade: practice.exam.expr.ExprGradeTest
solution: solutions/exam/expr/Var.java
```

```exercise
title: Expr (3 of 5): Add.java
file: src/main/java/practice/exam/expr/Add.java
smoke: practice.exam.expr.ExprSmokeTest
grade: practice.exam.expr.ExprGradeTest
solution: solutions/exam/expr/Add.java
```

```exercise
title: Expr (4 of 5): Mul.java
file: src/main/java/practice/exam/expr/Mul.java
smoke: practice.exam.expr.ExprSmokeTest
grade: practice.exam.expr.ExprGradeTest
solution: solutions/exam/expr/Mul.java
```

```exercise
title: Expr (5 of 5): Expr.java, for your helpers
file: src/main/java/practice/exam/expr/Expr.java
smoke: practice.exam.expr.ExprSmokeTest
grade: practice.exam.expr.ExprGradeTest
solution: solutions/exam/expr/Expr.java
```

<details><summary>Solution ideas</summary>

- **Base cases and recursive steps.** `Num` and `Var` hold no `Expr`, so they are the base cases. `Add` and `Mul` hold two, so they recurse on both: recurse where the type recurses.
- **`eval`**: `Num` returns its value. `Var` looks itself up: `env.get(name)` gives `null` for a missing name, so check for `null` and throw `NoSuchElementException` (otherwise Java throws a `NullPointerException` when it turns `null` into an `int`). `Add` is `left.eval(env) + right.eval(env)`, and `Mul` uses `*`.
- **`countVars`**: `Num` gives `0`, `Var` gives `1`, `Add` and `Mul` give `left.countVars() + right.countVars()`.
- **`simplify`**: `Num` and `Var` return themselves. In `Add`, first `Expr l = left.simplify(); Expr r = right.simplify();`, then check the rules on `l` and `r` (not on `left` and `right`, or rules that appear only after simplifying are missed): `if (l instanceof Num a && r instanceof Num b) return new Num(a.value() + b.value());`, then `if (r.equals(new Num(0))) return l;` and the mirror case, else `return new Add(l, r);`. `Mul` is the same with `*` and `1`.
- **`toString`**: `Num` is `Integer.toString(value)`, `Var` is `name`, and `Add` is `"(" + left + " + " + right + ")"` (string concatenation calls `toString()` on each part, which is the recursive call). `Mul` uses `" * "`.

</details>

## Question 3: A string BST

```text
StrBst = EmptyBst + BstNode(value: String, left: StrBst, right: StrBst)
```

An immutable binary search tree of distinct strings, ordered by `String.compareTo`. Rep invariant: at every node, every value on the left is less than the node's value, and every value on the right is greater. `EmptyBst` is the empty tree; there is only one, `EmptyBst.get()`. The fields, the constructor, `toString()` and `size()` (the number of values) are provided. For example:

```java
//          kiwi
//        /      \
//     fig        pear
//    /   \          \
//  apple  grape      plum
StrBst E = EmptyBst.get();
StrBst t = new BstNode("kiwi",
        new BstNode("fig", new BstNode("apple", E, E), new BstNode("grape", E, E)),
        new BstNode("pear", E, new BstNode("plum", E, E)));
System.out.println(t);   // (kiwi (fig (apple . .) (grape . .)) (pear . (plum . .)))
```

`s.compareTo(v)` is negative when `s` comes before `v`, zero when they are equal, and positive when `s` comes after. Every capital letter comes before every small letter, and `"app"` comes before `"apple"`.

**Your task.** Complete the TODOs in `EmptyBst.java` and `BstNode.java`. Do not change any method signature. Every method may assume the rep invariant, and no method changes an existing tree.

1. `StrBst insert(String s)`: a tree with every value plus `s`, placed where a search for `s` falls off the tree. If `s` is already there, the same values. `t.insert("lime")` prints `(kiwi (fig (apple . .) (grape . .)) (pear (lime . .) (plum . .)))`.
2. `boolean contains(String s)`: is `s` in the tree? Look on one side only.
3. `int height()`: the number of values on the longest path down; `0` if empty. `t.height()` is `3`.
4. `int countInRange(String lo, String hi)`: how many values `v` have `lo <= v <= hi`; `0` if `lo > hi`. `t.countInRange("b", "kiwi")` is `3` (fig, grape, kiwi). Skip every subtree that cannot hold a value in the range.
5. `String kthSmallest(int k)`: the k-th smallest value, counting from 1, so `t.kthSmallest(1)` is `"apple"` and `t.kthSmallest(4)` is `"kiwi"`. Throws `IndexOutOfBoundsException` if `k < 1` or `k > size()`.
6. `boolean isBalanced()`: is the tree balanced at **every** node, meaning the heights of the node's left and right subtrees differ by at most 1? The empty tree is balanced, and so is `t`.

`contains` and `countInRange` must use the search-tree order. The full tests check this with a tree that breaks the rep invariant on purpose, with a planted value in a subtree that a correct search never visits. They also try every position for `kthSmallest`, positions out of range, capital letters, bounds that are not in the tree, and a tree that is balanced at the root but not below it.

```exercise
title: String BST (1 of 3): BstNode.java
file: src/main/java/practice/exam/strbst/BstNode.java
smoke: practice.exam.strbst.StrBstSmokeTest
grade: practice.exam.strbst.StrBstGradeTest
solution: solutions/exam/strbst/BstNode.java
```

```exercise
title: String BST (2 of 3): EmptyBst.java
file: src/main/java/practice/exam/strbst/EmptyBst.java
smoke: practice.exam.strbst.StrBstSmokeTest
grade: practice.exam.strbst.StrBstGradeTest
solution: solutions/exam/strbst/EmptyBst.java
```

```exercise
title: String BST (3 of 3): StrBst.java, for your helpers
file: src/main/java/practice/exam/strbst/StrBst.java
smoke: practice.exam.strbst.StrBstSmokeTest
grade: practice.exam.strbst.StrBstGradeTest
solution: solutions/exam/strbst/StrBst.java
```

<details><summary>Solution ideas</summary>

- **`insert(s)`**: the empty tree is where the search falls off, so `EmptyBst` returns `new BstNode(s, this, this)`, a new leaf. A node compares `int c = s.compareTo(value)`: if `c < 0`, return a new node with the same value and right side, and `left.insert(s)` as its left side; if `c > 0`, the same on the right; if `c == 0`, `s` is already there, so return `this`. Only the nodes on the path down are rebuilt; the other subtrees are shared, which is safe because they never change.
- **`contains(s)`**: empty gives `false`. A node returns `true` when `c == 0`, else asks only `left` (when `c < 0`) or only `right`.
- **`height()`**: empty gives `0`; a node gives `1 + Math.max(left.height(), right.height())`.
- **`countInRange(lo, hi)`**: empty gives `0`. A node goes left only if `lo` is less than `value` (otherwise everything on the left is below `lo`), counts itself if `lo <= value <= hi`, and goes right only if `value` is less than `hi`. Each check uses `compareTo`, for example `lo.compareTo(value) < 0`.
- **`kthSmallest(k)`**: the provided `size()` tells you how many values are on the left; call it `before`. Every left value is smaller than this node's, so: if `k <= before`, the answer is `left.kthSmallest(k)`; if `k == before + 1`, it is `value`; otherwise it is `right.kthSmallest(k - before - 1)`, because `before + 1` smaller values were skipped. `EmptyBst` throws `IndexOutOfBoundsException`, and an out-of-range `k` always ends up there.
- **`isBalanced()`**: empty gives `true`. A node checks `Math.abs(left.height() - right.height()) <= 1` **and** `left.isBalanced()` **and** `right.isBalanced()`. Checking only the root misses trees that are lopsided further down.

</details>

## Question 4: Store categories

```text
Category = Category(name: String, items: int, subs: List<Category>)
```

A store's categories form a tree: each category has a name, the number of items listed directly in it, and a list of subcategories, which may be empty. A category with no subcategories is the base case. Names may repeat in different parts of the tree. The fields, the constructor, the getters `name()`, `items()` and `subs()`, and `toString()` are provided. For example:

```java
//  Food 2
//  +-- Drinks 0
//  |   +-- Tea 4
//  |   +-- Juice 3
//  +-- Snacks 5
Category drinks = new Category("Drinks", 0, List.of(new Category("Tea", 4, List.of()), new Category("Juice", 3, List.of())));
Category food = new Category("Food", 2, List.of(drinks, new Category("Snacks", 5, List.of())));
```

**Search order** means: this category first, then the whole tree of its first subcategory, then the whole tree of the second, and so on (pre-order).

**Your task.** Complete the TODOs in `Category.java`. Do not change any method signature. You may add helper methods.

1. `int total()`: the items in this category and in every category below it. `food.total()` is `14`.
2. `int depth()`: the number of categories on the longest path down, this one included; `1` with no subcategories. `food.depth()` is `3`.
3. `Optional<Category> find(String name)`: the first category in search order with this name, or an empty `Optional`. `food.find("Tea").get().items()` is `4`, and `food.find("Bread")` is empty.
4. `List<String> leaves()`: the names of the categories with no subcategories, left to right. `food.leaves()` is `[Tea, Juice, Snacks]`.
5. `List<String> pathTo(String target)`: the names from this category down to the first category in search order named `target`, or an empty list if there is none. `food.pathTo("Juice")` is `[Food, Drinks, Juice]`, and `drinks.pathTo("Snacks")` is `[]`.

The lists you return must be new lists the caller may change. The full tests also try a single category, a longest path under the last subcategory, a name that appears twice (the first in search order wins), and changing a returned list.

```exercise
title: Store categories: Category.java
file: src/main/java/practice/exam/category/Category.java
smoke: practice.exam.category.CategorySmokeTest
grade: practice.exam.category.CategoryGradeTest
solution: solutions/exam/category/Category.java
```

<details><summary>Solution ideas</summary>

- **The pattern.** One class: handle this category, then loop over `subs` and call the same method on each. With no subcategories the loop does nothing, and that is the base case.
- **`total()`**: start at `items`, add `c.total()` for each subcategory.
- **`depth()`**: the largest `c.depth()` among the subcategories (start at `0`), plus `1`.
- **`find(name)`**: if this category's name matches, return `Optional.of(this)`. Otherwise, for each subcategory, `Optional<Category> found = c.find(name)`; if `found.isPresent()`, return it right away (the first one wins). After the loop, `Optional.empty()`.
- **`leaves()`**: make a new `ArrayList`. If `subs` is empty, add this name. Then `addAll(c.leaves())` for each subcategory, in order.
- **`pathTo(target)`**: if this name is `target`, return a new list holding just this name. Otherwise, for each subcategory, get `below = c.pathTo(target)`; if it is **not empty**, return this name followed by `below`. If no subcategory finds it, return a new empty list. Returning inside the loop without the "not empty" check would give up after the first subcategory.

</details>
