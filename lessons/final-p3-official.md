# Official questions: Part 3

Part 3 of the final repeats Quiz 3: recursion and recursive datatypes. Quiz 3 is a programming quiz: you get a recursive type, often split over a few files, with the fields, constructors and `toString()` already written, and you finish the methods. The practice set for it (PR3) had three such questions, and all three are on this page, in their original wording.

How each question works here:

- Each editor opens one file of the question. All the editors of one question run the same tests, and any Run button saves every editor of that question first.
- **Quick tests** are like the `Tests.java` smoke tests in the PrairieLearn workspace: a few checks on the example from the question. **Full tests** are like the hidden grading tests: empty and one-node cases, rules broken deep in the tree, and so on.
- On the quiz you will not see any grading results: the button is just Save, and the last version you save is graded after the quiz ends. So practise checking your own work with the quick tests and with small trees you build yourself.
- On the quiz, a method that does not compile fails every test that calls it, and the rest of your code is still marked. If you are stuck on one method, make it compile (return a dummy value) and move on.

Under each question, **Solution ideas** gives the base case and the recursive step of every method in a sentence or two. Try the question first; open the ideas when you are stuck or to check your plan.

One rule that matters in all three questions: a helper method that you call on a child (`left.isBstBetween(...)`, `r.addNames(...)`) must be declared in the **interface**, not only in one class, and then written in every class. The compiler only lets you call methods that the child's declared type has, and a child's declared type is the interface.

## PR3.1: IntTree

From PR3.1 (the Quiz 3 practice set). The task, in its original wording:

> **The IntTree Datatype**
>
> This is a practice question. It uses the IntTree datatype from the lecture on recursive types:
>
> ```text
> IntTree = EmptyTree + TreeNode(value: int, left: IntTree, right: IntTree)
> ```
>
> - IntTree (in IntTree.java) is the interface.
> - EmptyTree is the empty tree. There is only one, EmptyTree.get().
> - TreeNode has a value and two subtrees, left and right.
>
> The fields, constructors and toString() are provided. For example:
>
> ```java
> //        7
> //      /   \
> //     3     10
> //    / \   /  \
> //   2   5 9    15
> IntTree E = EmptyTree.get();
> IntTree t = new TreeNode(7,
>         new TreeNode(3, new TreeNode(2, E, E), new TreeNode(5, E, E)),
>         new TreeNode(10, new TreeNode(9, E, E), new TreeNode(15, E, E)));
> ```
>
> **Your task**
>
> Complete the TODOs in both EmptyTree.java and TreeNode.java. Do not change any method signature. You may add helper methods to any of the three files, including new methods in the interface.
>
> 1. Size, sum and height. `int size()`, `int sum()`, `int height()`
>
>    size() returns the number of values in the tree, sum() returns their sum, and height() returns the number of values on the longest path from the root down. All three return 0 for an empty tree. In the example, t.size() is 7, t.sum() is 51 and t.height() is 3.
>
> 2. Search. `boolean contains(int x)`
>
>    Returns true if and only if x is in the tree. The values can be in any order. In the example, t.contains(5) is true and t.contains(8) is false.
>
> 3. Binary search trees. `boolean isBst()`
>
>    A tree is a binary search tree (BST) if, for every TreeNode, every value in its left subtree is less than its value, and every value in its right subtree is greater than its value. isBst() returns true if and only if the tree is a BST. The example is a BST, and so is the empty tree.
>
>    Be careful: comparing each node only with its two children is not enough. In the tree below, every node is on the correct side of its parent, but 9 is in the left subtree of 7, so the tree is not a BST.
>
>    ```text
>        7
>       / \
>      3   10
>       \
>        9
>    ```

Here the three files are in `practice/src/main/java/practice/exam/inttree/`. The full tests also try the empty tree, a single node, lopsided trees whose longest path is on either side, negative values, a value that breaks the BST rule two or three levels below the node it must be compared with, repeated values, and the values `Integer.MIN_VALUE` and `Integer.MAX_VALUE` in a BST.

```exercise
title: IntTree (1 of 3): EmptyTree.java
file: src/main/java/practice/exam/inttree/EmptyTree.java
smoke: practice.exam.inttree.IntTreeSmokeTest
grade: practice.exam.inttree.IntTreeGradeTest
solution: solutions/exam/inttree/EmptyTree.java
```

```exercise
title: IntTree (2 of 3): TreeNode.java
file: src/main/java/practice/exam/inttree/TreeNode.java
smoke: practice.exam.inttree.IntTreeSmokeTest
grade: practice.exam.inttree.IntTreeGradeTest
solution: solutions/exam/inttree/TreeNode.java
```

```exercise
title: IntTree (3 of 3): IntTree.java, for your helpers
file: src/main/java/practice/exam/inttree/IntTree.java
smoke: practice.exam.inttree.IntTreeSmokeTest
grade: practice.exam.inttree.IntTreeGradeTest
solution: solutions/exam/inttree/IntTree.java
```

<details><summary>Solution ideas</summary>

- **The pattern.** Every method has two halves: the `EmptyTree` version is the base case (no values), and the `TreeNode` version is the recursive step. In the recursive step, trust that `left.m()` and `right.m()` already give the right answer for the two smaller trees, and only combine them with this node's `value`.
- **`size()`**: empty gives `0`. A node is `1 + left.size() + right.size()`: this value plus every value on each side.
- **`sum()`**: empty gives `0`. A node is `value + left.sum() + right.sum()`.
- **`height()`**: empty gives `0`. A node is `1 + Math.max(left.height(), right.height())`: this node, plus the longer of the two paths below it. Adding the two heights instead would count both paths, which is not one path.
- **`contains(x)`**: empty gives `false` (nothing is in it). A node is `value == x || left.contains(x) || right.contains(x)`. The values are in any order, so you must look on both sides; that is the difference from a BST search.
- **`isBst()`**: comparing a node with its children misses values deeper down (the 7, 3, 9 tree). Instead, carry the allowed range down. Add a helper `boolean isBstBetween(long lo, long hi)` **to the interface**, meaning "this tree is a BST and every value v has `lo < v < hi`". Empty gives `true`. A node checks `lo < value < hi`, then asks `left.isBstBetween(lo, value)` (the left must also stay below this value) and `right.isBstBetween(value, hi)` (the right must stay above it). `TreeNode.isBst()` starts it with `isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE)`, and `EmptyTree.isBst()` is just `true`. Trace the 7, 3, 9 tree: `7` must be in (no limit, no limit), fine; going left, `3` must be below 7, fine; going right from `3`, `9` must be above 3 **and still below 7**, and it is not, so the answer is `false`. The bounds are `long` so that every `int`, even `Integer.MIN_VALUE`, is strictly inside the starting range.

</details>

## PR3.2: OrgMember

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

Here the three files are in `practice/src/main/java/practice/org/` (the same exercise as in Module 3's course practice, so your work there carries over). The full tests also try a lone employee, a manager with no reports, a missing target, a target deep in the last branch, each validity rule broken deep in the chart (not at the top), and a name repeated in different branches.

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

<details><summary>Solution ideas</summary>

- **The pattern.** `Employee` is the base case (no reports). `Manager` is the recursive step, and it has a *list* of children, so it loops over `reports` and calls the method on each report. An empty list of reports just means the loop runs zero times.
- **`payroll()`**: an employee returns `salary`. A manager starts a total at its own `salary` and adds `r.payroll()` for each report `r`.
- **`chainOfCommand(target)`**: if this member's name is `target`, the path is just `[name]` (for an employee, that is the only non-empty answer). Otherwise a manager asks each report for its path to `target`; the first non-empty one is the path below, so return your own name followed by that path. If no report finds it, return an empty list. Build a new `ArrayList` for the path: lists from `List.of(...)` cannot be changed.
- **`isValid()`, rule 1 (salaries)** is *local*: each manager is compared only with its own direct reports. Add a helper `boolean salariesOk()` to the interface. An employee gives `true`; a manager checks `r.salary() < salary` for each report and also `r.salariesOk()`, so the rule is checked at every level.
- **`isValid()`, rule 2 (no repeated name)** is *global*: two Sams in different branches break it, and no single manager sees both. Add a helper `void addNames(List<String> names)` to the interface that adds every name in the chart to one shared list (an employee adds its name; a manager adds its name and calls `r.addNames(names)` on each report). Then a repeat exists exactly when `new HashSet<>(names).size() != names.size()`.
- **`isValid()` itself**: `salariesOk() && no repeated name`. An employee is always valid.

</details>

## PR3.3: Message (email threads)

From PR3.3 (the Quiz 3 practice set). The task, in its original wording:

> **The Message Datatype: Email Threads**
>
> This is a practice question. It uses the Message datatype from the lecture on recursive types:
>
> ```text
> Message = Message(id: int, author: String, time: int, body: String, replies: List<Message>)
> ```
>
> A Message is an immutable email thread: a message together with the threads that reply to it. A message with no replies is the base case. Times are written as hhmm: 941 is 9:41, and a later time is a larger number.
>
> The fields, the constructor, the getters id(), author(), time(), body() and replies(), and toString() are provided. For example:
>
> ```java
> //  #1 Ana 9:00
> //  +-- #2 Ben 9:12
> //  |   +-- #4 Ana 9:30
> //  |       +-- #6 Ben 9:41
> //  +-- #3 Cy 9:20
> //      +-- #5 Dana 9:35
> Message thread = new Message(1, "Ana", 900, "Lab 5 is posted", List.of(
>         new Message(2, "Ben", 912, "Is Q3 required?", List.of(
>                 new Message(4, "Ana", 930, "Yes, all of it.", List.of(
>                         new Message(6, "Ben", 941, "Thanks!", List.of()))))),
>         new Message(3, "Cy", 920, "When is it due?", List.of(
>                 new Message(5, "Dana", 935, "Next Monday.", List.of())))));
> ```
>
> **Your task**
>
> Complete the TODOs in Message.java. Do not change any method signature. You may add helper methods.
>
> 1. The operations from the lecture. `int size()`, `int depth()`, `Set<String> participants()`, `boolean contains(int id)`
>
>    - size() returns the number of messages in the thread. In the example, 6.
>    - depth() returns the number of messages on the longest chain of replies, starting with this message. A message with no replies has depth 1. In the example, 4 (Ana, Ben, Ana, Ben).
>    - participants() returns the authors of the messages in the thread. In the example, {Ana, Ben, Cy, Dana}.
>    - contains(id) returns true if and only if a message in the thread has this id. In the example, thread.contains(5) is true and thread.contains(7) is false.
>
> 2. Counting. `int countBy(String author)`
>
>    Returns the number of messages in the thread written by author. In the example, thread.countBy("Ana") is 2 and thread.countBy("Zed") is 0.
>
> 3. Validity. `boolean isValid()`
>
>    A thread is valid if:
>
>    - Every reply is later than the message it replies to.
>    - The replies to each message are listed from earliest to latest: each reply is earlier than the next one in the list.
>    - No id appears more than once in the thread.
>
>    isValid() returns true if and only if the thread is valid: all three rules hold everywhere in the thread, not only at the first message. The example is valid. The constructor accepts invalid threads; isValid() is how a client tells them apart.

Here the file is `practice/src/main/java/practice/exam/message/Message.java`. There is only one class, so there is no interface: a message with an empty `replies` list is where the recursion stops. The full tests also try a single message, a thread whose longest chain is under the last reply, a long chain of 40 messages, equal times (which are not "later"), each rule broken two or more levels down, and an id repeated in different branches.

```exercise
title: Message: email threads
file: src/main/java/practice/exam/message/Message.java
smoke: practice.exam.message.MessageSmokeTest
grade: practice.exam.message.MessageGradeTest
solution: solutions/exam/message/Message.java
```

<details><summary>Solution ideas</summary>

- **The pattern.** One class, so each method has the base case and the recursive step in the same body: handle *this* message, then loop over `replies` and call the same method on each reply. When `replies` is empty, the loop does nothing, and what you computed for this message alone is the answer. That is the base case.
- **`size()`**: start at `1` (this message) and add `r.size()` for each reply.
- **`depth()`**: find the largest `r.depth()` among the replies (start the largest at `0`, so a message with no replies gets `1 + 0 = 1`), then return `1 + largest`. Take the maximum, not the sum: depth is one chain, not all of them.
- **`participants()`**: make a new `HashSet`, add this author, then `addAll(r.participants())` for each reply. The set drops repeated names for you.
- **`contains(id)`**: return `true` if `this.id == id`; otherwise return `true` as soon as some `r.contains(id)` is true; after the loop, `false`. Do not `return r.contains(id)` inside the loop: that gives up after the first reply.
- **`countBy(author)`**: `1` if this message's author equals `author` (else `0`), plus `r.countBy(author)` for each reply. Compare strings with `equals`, not `==`.
- **`isValid()`, rules 1 and 2** are *local*: a message against its own replies, and the replies against each other. One private helper `timesOk()` can check both while walking the list once: keep `previous = time`; for each reply, it must have `r.time() > previous` (for the first reply, that is "later than the parent"; for the rest, "later than the previous reply", and because the list goes up, every reply is then also later than the parent), and `r.timesOk()` must hold; then set `previous = r.time()`.
- **`isValid()`, rule 3** is *global*: the same id in two different branches breaks it. A private helper `addIds(List<Integer> ids)` adds this id and calls `r.addIds(ids)` for each reply, all into one list; a repeat exists exactly when `new HashSet<>(ids).size() != ids.size()`. Then `isValid()` is `timesOk() && no repeat`.

</details>
