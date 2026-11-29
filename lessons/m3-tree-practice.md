# Course practice: recursive datatypes

Practice on the whole unit: the lecture's Boolean expressions, a question from the textbook, four new questions on common mistakes in tree code, and then the OrgMember programming question from the Quiz 3 practice set. Trace each one on paper before you answer.

## The lecture's Boolean expressions

The lecture builds a tiny language of true/false expressions as a recursive type with five variants:

```text
Expr = Const(value: boolean) + Var(name: String) + Not(e: Expr)
     + And(left: Expr, right: Expr) + Or(left: Expr, right: Expr)
```

`(a && !b) || false` is this tree:

```text
//              Or
//            /    \
//         And      Const false
//        /   \
//    Var a    Not
//              |
//            Var b
```

```quiz
From Lecture 14. Which variants are base cases? Select all.

- [x] `Const`
- [x] `Var`
- [ ] `Not` :: `Not` holds an `Expr`, and its value depends on that smaller expression, so it recurses once.
- [ ] `And` :: `And` holds two `Expr`s and recurses on both.
- [ ] `Or` :: `Or` holds two `Expr`s and recurses on both.

> `Const` and `Var`: they contain no `Expr`, so there is nothing smaller to recurse on. The other three recurse once per `Expr` field: recurse where the type recurses.
```

```code
mode: class
title: Evaluate an expression
hint: The two base cases answer directly: `Const` returns `value`, and `Var` looks its name up with `env.get(name)`.
hint: `Not` returns the opposite of its inner expression: `!e.eval(env)`.
hint: `And` is `left.eval(env) && right.eval(env)`, and `Or` is the same with `||`.
From Lecture 14. `env` (the environment) gives each variable a value, for example `{a=true, b=false}`, and `e.eval(env)` is the value of `e` with those values. Implement `eval` in each of the five records.

~~~starter
import java.util.*;

interface Expr {
    boolean eval(Map<String, Boolean> env);
}

record Const(boolean value) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return false; }
}

record Var(String name) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return false; }
}

record Not(Expr e) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return false; }
}

record And(Expr left, Expr right) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return false; }
}

record Or(Expr left, Expr right) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return false; }
}
~~~
~~~check
import java.util.*;
Expr ex = new Or(new And(new Var("a"), new Not(new Var("b"))), new Const(false));
Check.check("(a && !b) || false, with a=true, b=false", true, () -> ex.eval(Map.of("a", true, "b", false)));
Check.check("(a && !b) || false, with a=true, b=true", false, () -> ex.eval(Map.of("a", true, "b", true)));
Check.check("Const(true)", true, () -> new Const(true).eval(Map.of()));
Check.check("!(a || b), with a=false, b=false", true, () -> new Not(new Or(new Var("a"), new Var("b"))).eval(Map.of("a", false, "b", false)));
~~~
~~~solution
import java.util.*;

interface Expr {
    boolean eval(Map<String, Boolean> env);
}

record Const(boolean value) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return value; }
}

record Var(String name) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return env.get(name); }
}

record Not(Expr e) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return !e.eval(env); }
}

record And(Expr left, Expr right) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return left.eval(env) && right.eval(env); }
}

record Or(Expr left, Expr right) implements Expr {
    public boolean eval(Map<String, Boolean> env) { return left.eval(env) || right.eval(env); }
}
~~~
```

```quiz
You want `countVars()`, the number of `Var` nodes in an expression, written with a helper `countVars(Set<String> seen)` that skips names already counted. In `Not`, the line `return e.countVars(seen);` must compile. Where must the helper be declared?

- [x] In the `Expr` interface (not `static`), and written in all five records
- [ ] Only in `Var`, since that is where variables are counted :: `e` has type `Expr`, so the compiler only allows methods that `Expr` declares. It does not matter that `e` will sometimes be a `Var`.
- [ ] As a `static` method in `Expr` :: Static interface methods are not inherited by the records, and `e.countVars(seen)` is a call on an object, which needs an instance method.
- [ ] In `Not`, `And` and `Or`, the three variants that recurse :: The call is made through the type `Expr`, so `Expr` must declare it, and then every record, `Const` and `Var` included, must write it, or the code does not compile.

> A helper that is called through a field of the interface's type (`e`, `left`, `right`) must be declared in the interface. Once it is declared there, every variant must implement it; the compiler checks that for you. This is the same rule as `left.isBstBetween(...)` on a binary tree.
```

## From the textbook

The textbook's chapter on recursion models a journey as a chain: each `Travel` leg holds the rest of the journey, until an `Arrive`. Its practice list ends with a tree.

```quiz
From the textbook (9.10). Consider a binary itinerary tree in which a traveller may choose either branch. Identify a measure that decreases along both recursive calls. Select all that work.

- [x] The number of nodes in the tree the call receives
- [x] The height of the tree the call receives
- [ ] The total travel minutes in the tree :: The textbook allows a leg of `0` minutes, so a smaller tree need not have fewer minutes. A measure must get strictly smaller on every call.
- [ ] The number of calls made so far :: That number goes up with every call, not down. A measure has to shrink toward the base case.

> Each recursive call receives one branch, which is a proper part of the tree: it has fewer nodes, and its height is at least one less. Both are whole numbers that cannot drop below 0, so the calls must reach the base case. This is exactly the argument for `size()` in Lecture 14.
```

## Find the mistake

```quiz
`sum()` gives an exception on every tree, even a single node. Which line is wrong?

~~~java
final class EmptyTree implements IntTree {
    public int sum() {
        throw new NoSuchElementException("empty tree has no values");   // line A
    }
}

final class TreeNode implements IntTree {
    public int sum() {
        return value + left.sum() + right.sum();                         // line B
    }
}
~~~

- [x] Line A
- [ ] Line B :: Line B is the usual recursive step: this value plus both subtree sums. Trust the subtree calls (induction); the problem is what the empty tree answers.
- [ ] Both :: Line B is correct once the empty tree gives a sensible answer.

> The base case is the `EmptyTree` class, and this one has no answer, so every tree's `sum()` reaches an empty child and throws. Unlike `max`, a sum does have an answer for no values: `0`. Throwing is only right when the empty tree truly has no answer.
```

```quiz
This `isBst()` compares each node with its children. Which tree does it get wrong?

~~~java
// in TreeNode
public boolean isBst() {
    if (left instanceof TreeNode l && l.value >= value) return false;
    if (right instanceof TreeNode r && r.value <= value) return false;
    return left.isBst() && right.isBst();
}
~~~

~~~text
//   (A)           (B)           (C)           (D)
//       6             6             6           6
//      / \           /             / \           \
//     2   9         2             2   9           9
//                    \               /             \
//                     4             3               12
~~~

- [x] (C)
- [ ] (A) :: `2 < 6 < 9` and both children are leaves, so this is a BST, and the method agrees.
- [ ] (B) :: `4` is right of `2` and also less than `6`, so it is in range everywhere. This is a BST, and the method says so.
- [ ] (D) :: `9` and `12` are both larger than `6`, and `12 > 9`. A BST, and the method says yes.

> In (C), `3 < 9`, so it is fine as `9`'s left child, but it is inside `6`'s right subtree and `3 < 6`. The method only ever compares `3` with its parent `9`, so it wrongly says yes. The BST rule is about whole subtrees: carry bounds down with `isBstBetween(lo, hi)`.
```

```quiz
This bounds version gives `true` for a tree that is not a BST. Which line is wrong?

~~~java
public boolean isBst() { return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE); }   // line A

public boolean isBstBetween(long lo, long hi) {
    if (value <= lo || value >= hi) return false;                                 // line B
    return left.isBstBetween(lo, value)                                           // line C
        && right.isBstBetween(lo, hi);                                            // line D
}
~~~

- [x] Line D
- [ ] Line A :: Starting with no bounds is right: the root may hold any `int`, and `long` bounds keep every `int` strictly inside.
- [ ] Line B :: This is the node's own check: `lo < value < hi`. Using `<=` and `>=` also rejects duplicates, which a BST does not allow.
- [ ] Line C :: Going left, every value must stay above `lo` and also go below this node's value. Line C does exactly that.

> Going right, every value must be larger than this node, so the lower bound must become `value`: `right.isBstBetween(value, hi)`. Line D passes the old `lo`, so nothing on the right is ever compared with this node. The tree `8(4, 12(7, .))` slips through: `7` is checked against `(-inf, 12)` instead of `(8, 12)`.
```

## Warm-up: a list of children behind an interface

The OrgMember question below combines this unit's two shapes: an interface with two classes (as for binary trees), and a list of children (as for email threads). Try the combination on a smaller type first.

```code
mode: class
title: Headcount
hint: A `Worker` is one person and has no team: `headcount()` is `1`, and `hasMember(n)` is `name.equals(n)`.
hint: A `Boss` counts itself and loops over `team`, adding each member's `headcount()`. Each member has type `Staff`, so its methods come from the interface.
hint: For `hasMember` in `Boss`: return `true` if `name.equals(n)`; inside the loop, return `true` if `s.hasMember(n)`; after the loop, `return false;`.
`Staff = Worker(name) + Boss(name, team: List<Staff>)`. Write `headcount()` (how many people in this part of the company, this one included) and `hasMember(n)` (is someone here named `n`?) in both classes. A boss's team may be empty.

~~~starter
import java.util.*;

interface Staff {
    int headcount();
    boolean hasMember(String n);
}

final class Worker implements Staff {
    private final String name;

    Worker(String name) { this.name = name; }

    public int headcount() { throw new UnsupportedOperationException("write this"); }
    public boolean hasMember(String n) { throw new UnsupportedOperationException("write this"); }
}

final class Boss implements Staff {
    private final String name;
    private final List<Staff> team;

    Boss(String name, List<Staff> team) {
        this.name = name;
        this.team = List.copyOf(team);
    }

    public int headcount() { throw new UnsupportedOperationException("write this"); }
    public boolean hasMember(String n) { throw new UnsupportedOperationException("write this"); }
}
~~~
~~~check
import java.util.*;
Staff co = new Boss("Ivy", List.of(new Boss("Jo", List.of(new Worker("Kai"), new Worker("Lu"))), new Boss("Mo", List.of()), new Worker("Ned")));
Check.check("a single worker: headcount", 1, () -> new Worker("Pat").headcount());
Check.check("a boss with an empty team: headcount", 1, () -> new Boss("Mo", List.of()).headcount());
Check.check("Ivy's company: headcount", 6, () -> co.headcount());
Check.check("Ivy's company has Lu (two levels down)", true, () -> co.hasMember("Lu"));
Check.check("Ivy's company has Ned (the last member)", true, () -> co.hasMember("Ned"));
Check.check("Ivy's company has Zed", false, () -> co.hasMember("Zed"));
~~~
~~~solution
import java.util.*;

interface Staff {
    int headcount();
    boolean hasMember(String n);
}

final class Worker implements Staff {
    private final String name;

    Worker(String name) { this.name = name; }

    public int headcount() { return 1; }
    public boolean hasMember(String n) { return name.equals(n); }
}

final class Boss implements Staff {
    private final String name;
    private final List<Staff> team;

    Boss(String name, List<Staff> team) {
        this.name = name;
        this.team = List.copyOf(team);
    }

    public int headcount() {
        int n = 1;
        for (Staff s : team) {
            n += s.headcount();
        }
        return n;
    }

    public boolean hasMember(String n) {
        if (name.equals(n)) return true;
        for (Staff s : team) {
            if (s.hasMember(n)) return true;
        }
        return false;
    }
}
~~~
```

## Programming question: OrgMember

From PR3.2 (the Quiz 3 practice set). The task, in its original wording:

> **The OrgMember Datatype**
>
> An org chart is a member of an organization together with everyone who reports to them, directly or indirectly. It is a recursive, immutable datatype with three parts:
>
> - OrgMember (in OrgMember.java) is the interface. Every member has a name() and a salary().
> - Employee is an OrgMember with no reports.
> - Manager is an OrgMember with a list of direct reports, reports(), each of which is an OrgMember. The list may be empty.
>
> The fields, constructors, name(), salary(), reports() and toString() are provided. For example:
>
> ```java
> //  Ana 300
> //  +-- Ben 200
> //  |   +-- Dee 100
> //  |   +-- Eve 120
> //  +-- Cy 150
> OrgMember ben = new Manager("Ben", 200, List.of(new Employee("Dee", 100), new Employee("Eve", 120)));
> OrgMember ana = new Manager("Ana", 300, List.of(ben, new Employee("Cy", 150)));
> ```
>
> **Your task**
>
> Complete the TODOs in both Employee.java and Manager.java. Do not change any method signature. You may add helper methods to any of the three files, including new methods in the interface.
>
> 1. Payroll. `int payroll()`
>
>    Returns the total salary of this member and of everyone who reports to them, directly or indirectly. In the example, ana.payroll() is 870 and ben.payroll() is 420.
>
> 2. Chain of command. `List<String> chainOfCommand(String target)`
>
>    Returns the names on the path from this member down to the member named target, starting with this member's name and ending with target. Returns an empty list if no one in this chart is named target. You may assume that no name appears more than once in the chart. In the example, ana.chainOfCommand("Eve") is [Ana, Ben, Eve], ana.chainOfCommand("Ana") is [Ana], and ben.chainOfCommand("Cy") is [].
>
> 3. Validity. `boolean isValid()`
>
>    An org chart is valid if:
>
>    - Every manager's salary is greater than the salary of each of their direct reports.
>    - No name appears more than once in the chart.
>
>    isValid() returns true if and only if the chart rooted at this member is valid: both rules hold everywhere in the chart, not only at this member. The example is valid. The constructors accept invalid charts; isValid() is how a client tells them apart.

Here the three files are in `practice/src/main/java/practice/org/`. Each editor below opens one of them; they are three parts of one exercise, and every Run button runs the same tests on all three files. Any Run button saves all three editors first. The quick tests use the example above. The full tests also try a lone employee, a manager with no reports, a missing target, a target deep in the last branch, each validity rule broken deep in the chart (not at the top), and a name repeated in different branches.

Before you start, sort the two validity rules into local and global, and decide which helpers the interface needs. For `chainOfCommand`, ask each report for its path to `target`; the first one that is not empty is the path below you, so put your own name in front of it. It must not change a list it got from `List.of(...)`: build a new `ArrayList` for the path.

```exercise
title: OrgMember (1 of 3): Employee.java
file: src/main/java/practice/org/Employee.java
smoke: practice.org.OrgMemberSmokeTest
grade: practice.org.OrgMemberGradeTest
solution: solutions/org/Employee.java
```

```exercise
title: OrgMember (2 of 3): Manager.java
file: src/main/java/practice/org/Manager.java
smoke: practice.org.OrgMemberSmokeTest
grade: practice.org.OrgMemberGradeTest
solution: solutions/org/Manager.java
```

```exercise
title: OrgMember (3 of 3): OrgMember.java, for your helpers
file: src/main/java/practice/org/OrgMember.java
smoke: practice.org.OrgMemberSmokeTest
grade: practice.org.OrgMemberGradeTest
solution: solutions/org/OrgMember.java
```
