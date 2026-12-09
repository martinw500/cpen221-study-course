# Official questions: Part 2

Every official question for Part 2 (coverage, mutability and aliasing, ADTs, rep invariants, subtypes; Quiz 2 and PrairieLearn PR2) in one place, in the course's own wording with an explanation after each. It covers PR2.1 to PR2.6, the Lab 4, 5, 6 and 7 conceptual questions, and the programming tasks from Labs 4 to 7. Nothing is taught here: it is drill. Do the sections in any order.

Each programming question here has quick (smoke) tests, like `Tests.java` on PrairieLearn, and full tests, like the hidden grading tests. On Quiz 2 you will not see any grading results: the button is just Save, and the last version you save is graded after the quiz ends. So practise checking your own work with the smoke tests and with small examples of your own.

## PR2.1: coverage of shippingCost

From PR2.1:

```java
/**
 * @param weight package weight in kg, weight >= 1
 * @return the shipping cost in dollars
 */
int shippingCost(int weight) {
    int cost = 5;
    if (weight > 10) {
        cost = cost + 10;
    }
    if (weight < 5) {
        cost = cost - 2;
    }
    return cost;
}
```

"A path is one route through the method: which way each if goes. Path coverage means every feasible path — every path that some valid input can actually take — is executed by at least one test."

"Part 1. What is the minimum number of tests needed to achieve each kind of coverage?" On PrairieLearn you type three numbers; here each is its own question.

```quiz
From PR2.1, Part 1. Statement coverage: what is the minimum number of tests?

= 2
hint: Can one weight run both `cost = cost + 10` and `cost = cost - 2`?
hint: `weight > 10` and `weight < 5` are never true together.

> Statement coverage means every statement runs in at least one test. The body of the first `if` needs a weight above 10, the body of the second needs a weight below 5, and no weight is both. So one test is not enough, and two (for example `weight = 11` and `weight = 1`) are.
```

```quiz
From PR2.1, Part 1. Branch coverage: what is the minimum number of tests?

= 2
hint: Each `if` must go true in some test and false in some test. One test gives one outcome for each of the two `if`s.
hint: Try `weight = 11` and `weight = 1`. What does each `if` do in each test?

> Branch coverage counts outcomes: each `if` must be true in some test and false in some test, four outcomes in all. But one test gives an outcome for both `if`s at once. `weight = 11` makes the first true and the second false; `weight = 1` makes the first false and the second true. Two tests give all four outcomes.
```

```quiz
From PR2.1, Part 1. Path coverage: what is the minimum number of tests?

= 3
hint: Two `if`s give four combinations of true and false. Can all four happen for some weight?
hint: Both true would need a weight above 10 and below 5.

> A path is one combination of how the two `if`s go. Of the four combinations, "both true" is not feasible: no weight is above 10 and below 5. The other three are: first only (above 10), second only (below 5), and neither (5 to 10). Each feasible path needs its own test, so three. Infeasible paths never count.
```

Now do the second half of that question as code: choose the tests.

```code
title: Tests for path coverage (From PR2.1, Part 2)
mode: method
hint: Make a table with one row for each feasible path. On each row, write whether `weight > 10` and `weight < 5` are true.
hint: One weight above 10, one below 5, and one from 5 to 10. Those are the only ways the two `if`s can come out together.
hint: `return new int[]{11, 1, 7};` is one answer.
From PR2.1, Part 2: "Write a set of tests that achieves path coverage using as few tests as possible." On PrairieLearn, "each test beyond the minimum needed costs a quarter of the marks for this part, and a test whose input breaks the precondition counts as an unnecessary test."

Write `static int[] pathTests()` that returns one `weight` for each test. Every weight must follow the precondition (`weight >= 1`).

~~~starter
static int[] pathTests() {
    return new int[]{1};
}
~~~
~~~check
Check.check("number of tests", 3, () -> pathTests().length);
Check.check("every weight is allowed (at least 1)", true, () -> {
    for (int w : pathTests()) {
        if (w < 1) return false;
    }
    return true;
});
Check.check("number of different paths reached", 3, () -> {
    java.util.Set<String> paths = new java.util.HashSet<>();
    for (int w : pathTests()) {
        paths.add((w > 10) + "," + (w < 5));
    }
    return paths.size();
});
~~~
~~~solution
static int[] pathTests() {
    return new int[]{11, 1, 7};
}
~~~
```

## PR2.2: a constructor that keeps a list

From PR2.2:

```java
class Team {
    private final List<String> members;

    public Team(List<String> members) { this.members = members; }
    public int size() { return members.size(); }
}
```

A client runs:

```java
List<String> names = new ArrayList<>();
names.add("Alice");
Team t = new Team(names);
names.add("Bob");
```

```quiz
From PR2.2. What is true at the end of the client code? (`t.members` means the list stored in `t`'s private field.)

- [ ] The code does not compile. :: Nothing here is a compile error. The field is private, but the client never writes its name.
- [ ] The code compiles, but throws an exception when it runs. :: Adding to an `ArrayList` is fine. No exception happens.
- [ ] The code runs, and at the end `t.members` is `[Alice]`. :: That would need a copy made in the constructor. This constructor stores the list itself.
- [x] The code runs, and at the end `t.members` is `[Alice, Bob]`.

> `names` and `t.members` are two arrows to one list. `names.add("Bob")` changes that list, so the team gained a member without any `Team` operation running. The fix is `this.members = new ArrayList<>(members);`.
```

## PR2.3 and PR2.4: final fields and unmodifiable views

### From PR2.3

```quiz
~~~java
class Team {
    private final List<String> members = new ArrayList<>();

    public void add(String name) { members.add(name); }
    public void reset() { members = new ArrayList<>(); }
}
~~~

A client runs:

~~~java
Team t = new Team();
t.add("Alice");
t.reset();
~~~

What is true at the end of the client code? (`t.members` means the list stored in `t`'s private field.)

- [x] The code does not compile.
- [ ] The code compiles, but throws an exception when it runs. :: The problem is found earlier: the compiler rejects `reset`, so nothing runs.
- [ ] The code runs, and at the end `t.members` is `[]`. :: This is what `reset` was meant to do, but `members` is `final`, so the assignment is not allowed.
- [ ] The code runs, and at the end `t.members` is `[Alice]`. :: The class never gets as far as running. Look at the line `members = new ArrayList<>();`.

> `members` is a `final` field, so it can be given a value only once. `members = new ArrayList<>()` in `reset` is a reassignment, and it does not compile. (Calling `members.clear()` would have been fine: that mutates the list and does not move the arrow.)
```

### From PR2.4

```quiz
~~~java
class Team {
    private final List<String> members = new ArrayList<>();

    public void add(String name) { members.add(name); }
    public List<String> getMembers() { return Collections.unmodifiableList(members); }
}
~~~

A client runs:

~~~java
Team t = new Team();
t.add("Alice");
t.getMembers().add("Bob");
~~~

What is true at the end of the client code? (`t.members` means the list stored in `t`'s private field.)

- [ ] The code does not compile. :: `getMembers()` returns a `List<String>`, and `add` is a method of `List`. The compiler is happy.
- [x] The code compiles, but throws an exception when it runs.
- [ ] The code runs, and at the end `t.members` is `[Alice]`. :: The code does not get to the end: the `add` call throws first.
- [ ] The code runs, and at the end `t.members` is `[Alice, Bob]`. :: This would mean the view let the client change the team. A view is read-only, so the `add` is refused.

> `Collections.unmodifiableList` returns a read-only view. The type is still `List`, so the code compiles, but calling `add` on it throws `UnsupportedOperationException`. `t.members` is never changed.
```

## PR2.5: the Leaderboard

From PR2.5: the class below is used for two parts. Part 1 classifies each operation; Part 2 asks which can break the rep invariant (a rule about the fields that must hold whenever no operation is running).

```java
/** A mutable leaderboard of distinct players, highest score first. */
public class Leaderboard {
    private final List<String> names = new ArrayList<>();
    private final List<Integer> scores = new ArrayList<>();
    // Rep invariant:
    //   names.size() == scores.size()
    //   no name appears twice in names
    //   scores is sorted from highest to lowest
    // (scores.get(i) is the score of names.get(i))

    public Leaderboard() { }

    /** requires: name is not on this leaderboard */
    public void add(String name, int score) {
        int i = 0;
        while (i < scores.size() && scores.get(i) >= score) i++;
        names.add(i, name);
        scores.add(i, score);
    }

    /** requires: this leaderboard is not empty */
    public String leader() { return names.get(0); }

    /** requires: name is on this leaderboard, points > 0 */
    public void addPoints(String name, int points) {
        int i = names.indexOf(name);
        scores.set(i, scores.get(i) + points);
    }

    /** requires: this leaderboard is not empty.
     *  Removes the last-placed player and returns their name. */
    public String dropLast() {
        return names.remove(names.size() - 1);
    }

    /** requires: 0 <= k <= number of players.
     *  Returns a new leaderboard holding the top k players. */
    public Leaderboard top(int k) {
        Leaderboard result = new Leaderboard();
        for (int i = 0; i < k; i++) result.add(names.get(i), scores.get(i));
        return result;
    }
}
```

Part 1. Classify each operation. An operation that modifies the object is a mutator, whatever it returns.

```quiz
From PR2.5, Part 1. Which operations of `Leaderboard` are mutators? Select all.

- [x] `add`
- [ ] `leader` :: It only reads the first name. Nothing changes, so it is an observer.
- [x] `addPoints`
- [x] `dropLast`
- [ ] `top` :: It builds a new leaderboard and leaves this one as it was. That makes it a producer.
- [ ] `Leaderboard()` :: It makes a new, empty leaderboard from nothing. That is a creator.

> `add`, `addPoints` and `dropLast` all change the object they are called on. `dropLast` also returns a name, but a change makes it a mutator whatever it returns.
```

```quiz
From PR2.5, Part 1. What kind of operation is `top(int k)`?

= producer
hint: It takes a `Leaderboard` and gives back a different, new `Leaderboard`.
> `top` takes this leaderboard (and a number) and returns a new `Leaderboard`. It does not change the original. A producer makes a new object of the type from an old one.
```

```quiz
From PR2.5, Part 1. What kind of operation is `Leaderboard()`?

= creator
hint: It makes a leaderboard without being given one.

> The constructor builds a new leaderboard from nothing: it takes no `Leaderboard`. That makes it a creator. (A creator may take arguments, but not of the type it creates.)
```

```quiz
From PR2.5, Part 1. What kind of operation is `leader()`?

= observer
hint: Does it change the leaderboard? Does it return a `Leaderboard`?

> `leader` returns a `String` and changes nothing, so it is an observer: it reports something about the object without changing it or making a new one.
```

### PR2.5, Part 2

Part 2. For each operation, assume the rep invariant holds and the preconditions are met when it starts. Does the operation preserve the rep invariant, or can it violate it — leave this leaderboard, or a leaderboard it returns, with the rep invariant false? For the constructor, the question is whether it establishes the rep invariant.

```quiz
From PR2.5, Part 2. Which operations can violate the rep invariant (for the constructor: fail to establish it)? Select all.

- [ ] `Leaderboard()` :: Two new empty lists have the same size, no names, and nothing out of order. It establishes the RI.
- [ ] `add` :: The loop stops at the first score below `score`, so everything before `i` is at least `score` and everything from `i` on is below it. Inserting at `i` keeps the order, both lists grow at the same `i`, and the precondition says the name is new.
- [ ] `leader` :: An observer. It changes nothing.
- [x] `addPoints`
- [x] `dropLast`
- [ ] `top` :: It builds the new leaderboard with `add`, which keeps the RI, from names that are already distinct. It doesn't touch this leaderboard.

> `addPoints` raises one score in place, so it can pass the score above it: Ann 10, Bob 5, then `addPoints("Bob", 6)` gives scores `[10, 11]`, which is not sorted. `dropLast` removes the last name but not the last score, so the lists no longer have the same size. Every other operation keeps (or makes) the RI true.
```

## Lab 4 (LB4.2.1): comparing specs

The StudentRecord type allows us to keep track of student performance in a course. A StudentRecord is defined as follows:

```java
class StudentRecord {
    private String identifier;
    private int grade;

    // and other implementation details
    // are assumed to follow...
}
```

Student performance in a course is recorded in a collection with the reference name `studentList`, which is declared as `List<StudentRecord> studentList;`

To identify the best performing students in a course for awards, one has to implement the function getTopStudents that has the following signature:

```java
List<StudentRecord> getTopStudents(List<StudentRecord> studentList, int topK)
```

getTopStudents takes as arguments a list and an int, topK, and returns the topK students in the course based on their grade. For instance, if topK == 1 then the returned list contains exactly one student: the student with the highest grade, and if topK == 3 then the returned list contains the three students who achieved the highest three grades. There are multiple possible specifications for getTopStudents and you will analyze some of them.

```text
Spec A   @param studentList is not empty.
         @param topK - 0 < topK <= studentList.size().
         @return a list that contains the topK students in studentList based on their grades.

Spec B   @param studentList is not empty.
         @param topK > 0.
         @return a list that contains the topK students in studentList based on their grades,
                 and this list is sorted in non-ascending order based on student grades.
                 If topK > studentList.size() then this list contains all elements in studentList.

Spec C   @param studentList is not empty.
         @param topK > 0.
         @return a list that contains the topK students in studentList based on their grades,
                 and this list is sorted in non-ascending order based on student grades. If multiple
                 students have the same grade then ties are broken arbitrarily when selecting the
                 topK students and when building the returned list. If topK > studentList.size() then
                 the returned list contains all students in studentList.

Spec D   @param studentList is not empty.
         @param topK - 0 < topK <= studentList.size().
         @return a list that contains the topK students in studentList based on their grades,
                 and this list is sorted in non-ascending order based on student grades. If multiple
                 students have the same grade then ties are broken arbitrarily when selecting the
                 topK students and when building the returned list.

Spec E   @param studentList is not empty.
         @param topK > 0.
         @return a list that contains the topK students in studentList based on their grades,
                 and this list is sorted in non-ascending order based on student grades. If multiple
                 students have the same grade then ties are broken arbitrarily when selecting the
                 topK students and when building the returned list.
         @throws IllegalArgumentException if topK > studentList.size().

Spec F   @param studentList.
         @param topK.
         @return a list that contains the topK students in studentList based on their grades,
                 and this list is sorted in non-ascending order based on student grades. If multiple
                 students have the same grade then ties are broken arbitrarily when selecting the
                 topK students and when building the returned list.
         @throws IllegalArgumentException if studentList is empty
                 or if topK < 1 or if topK > studentList.size().

Spec G   @param studentList - is not empty.
         @param topK - 0 < topK <= studentList.size().
         @return a list that contains the topK students in studentList based on their grades,
                 and this list is sorted in non-ascending order based on student grades, and
                 students with the same grade are sorted in ascending order of their identifiers.
                 If multiple students have the same grade then ties are broken arbitrarily when
                 selecting the topK students.
```

The lab asks: *Order the specifications, from strongest to weakest. When two specifications are not comparable then the relative order between them does not matter.* Here the lab's drag-and-drop is split into three parts. A `@param` line that limits a value (such as `topK > 0`) is a precondition.

```quiz
From LB4.2.1, Part 1. Which spec is weaker than every other spec? Type its letter.

= A
= Spec A
hint: Look for a spec that asks the most of the client and promises the least.
hint: Which specs demand `topK <= studentList.size()`? Of those, which one promises nothing about the order of the list?

> Spec A has the strictest precondition (like D and G, it demands `topK <= studentList.size()`) and the weakest postcondition: it promises the right students, but in no particular order. Every other spec accepts at least A's inputs and, on those inputs, also promises the list is sorted. So every other spec is stronger than A.
```

```quiz
From LB4.2.1, Part 2. Which pairs are **not comparable**? Select all.

- [x] G and F
- [ ] F and E :: F accepts every input E accepts (and more), and on E's inputs it does the same thing: the same sorted list, and the same `IllegalArgumentException` when `topK > studentList.size()`. F is stronger.
- [x] C and E
- [ ] G and D :: Same precondition, and G promises everything D does plus an order for students with equal grades. G is stronger.
- [ ] E and D :: E accepts `topK > studentList.size()`, which D refuses, and on D's inputs the two promise the same. E is stronger.

> G and F: F accepts more inputs, but on G's inputs G promises more (ties ordered by identifier). Each beats the other on one rule, so neither is stronger. C and E have the same precondition but disagree when `topK > studentList.size()`: C returns every student, E throws. Neither promise covers the other.
```

```quiz
From LB4.2.1, Part 3. Which of these orders, strongest to weakest, is acceptable? (Remember: two specs that are not comparable, or equivalent, may appear in either order.)

- [x] G, F, C, E, B, D, A
- [ ] A, D, B, E, C, F, G :: This is weakest first. A is the weakest spec, so it must come last.
- [ ] F, G, E, D, C, B, A :: D appears before C, but C is strictly stronger than D: same postcondition on D's inputs, and C also accepts `topK > studentList.size()`.
- [ ] G, E, F, C, B, D, A :: E appears before F, but F is strictly stronger than E: F accepts every input, and on E's inputs it does the same thing.

> Other orders that respect the same "stronger than" pairs are correct too. The pairs that fix the order: F is stronger than E (weaker precondition, same postcondition). E and C are stronger than D (they accept `topK > studentList.size()`, and agree with D otherwise). G is stronger than D (it orders ties). The lab's answer puts C above B: they accept the same inputs, but C also says what happens with ties (they may be broken any way), while B leaves ties unsaid, so the course counts B's postcondition as weaker. And every spec is stronger than A, which promises no order at all. G is not comparable with F, E, C or B: they accept more inputs, but on G's inputs G promises more. So G may go anywhere above D.
```

## Lab 5 (LB5.2.1): the JobManager ADT

From the Lab 5 handout: a `JobManager` is seeded with a positive integer `n`, the number of jobs it manages, with IDs 1 to `n`. Each job starts unassigned (not assigned to a robot). One can then add robots, assign jobs to the robots, and move jobs among the robots. Its operations:

| Operation | What it does |
| --- | --- |
| `JobManager(int n)` | Creates a manager with `n` jobs, IDs 1 to `n`. |
| `addRobot(Robot robot)` | Adds a new robot to the pool of robots that can complete jobs. |
| `hasRobot(Robot robot)` | Checks if the robot is in the pool. |
| `removeRobot(Robot robot)` | Removes a robot from the pool. All jobs assigned to it become unassigned. |
| `assignJobs(Robot robot, int jobId)` | Assigns all unassigned jobs with ID at most `jobId` to `robot`. |
| `isAssigned(int jobId)` | Checks if that job is assigned to any robot in the pool. |
| `moveJobs(Robot srcRobot, Robot dstRobot, int jobId)` | Moves all jobs with ID at most `jobId` from `srcRobot` to `dstRobot`. |
| `moveJobs(Robot srcRobot, Robot dstRobot)` | Moves all jobs from `srcRobot` to `dstRobot`. |
| `getRobot(int jobId)` | Returns the robot responsible for that job. |
| `getHighestPriorityJob(Robot robot, int jobId)` | A higher ID means a higher priority. Returns the highest-priority job of `robot` with ID at most `jobId`. |
| `sameAs(JobManager o)` | Says whether two managers are observationally identical. |

Based on the description of the JobManager ADT, and a general understanding of ADTs, answer the following questions.

```quiz
From LB5.2.1. Which of the operations in the JobManager ADT are mutators? Select all.

- [ ] `getRobot` :: It looks up which robot has a job and changes nothing.
- [ ] `sameAs` :: It compares two managers and answers true or false. Nothing changes.
- [x] `assignJobs`
- [x] `removeRobot`

> `assignJobs` and `removeRobot` change which jobs belong to which robot. `getRobot` and `sameAs` only report.
```

```quiz
From LB5.2.1. Which of the operations in the JobManager ADT are observers? Select all.

- [ ] `JobManager` (the constructor) :: It takes no manager and makes one. That is a creator.
- [x] `getRobot`
- [ ] `assignJobs` :: It changes the manager, so it is a mutator.
- [x] `sameAs`

> An observer takes the manager and returns information (a robot, a `boolean`) without changing it.
```

A **copy constructor** is a constructor that takes an object of the same class and builds a new object with the same value, such as `new JobManager(other)`.

```quiz
From LB5.2.1. A copy constructor, like in C++, is a ...

- [ ] observer :: It does not just report on `other`: it gives back a whole new object of the type.
- [ ] mutator :: It leaves `other` as it was. Nothing existing is changed.
- [ ] creator :: Lecture 8 says a creator may take arguments, "but not of the same type being created". A copy constructor takes exactly that.
- [x] producer

> A producer makes a new object of the type from an existing one. A copy constructor takes a `JobManager` and returns a new `JobManager`, so it is a producer, even though Java writes it as a constructor. What matters is what it takes and gives back, not its syntax.
```

### From LB5.2.1: the ComplexNumber

```java
/* This class represents a complex number
   whose value is this.real() + i * this.imaginary() */
public class ComplexNumber {
  public double realComponent;
  public double imaginaryComponent;
  private double magnitude;

  public ComplexNumber(double realComponent, double imaginaryComponent) {
    this.realComponent = realComponent;
    this.imaginaryComponent = imaginaryComponent;
    this.computeMagnitude();
  }
  private void computeMagnitude() {
    magnitude = Math.sqrt(realComponent * realComponent + imaginaryComponent * imaginaryComponent);
  }
  public double getMagnitude() { return magnitude; }
  // and other methods
}
```

```quiz
From LB5.2.1. Which of the following statements are true? Select all.

- [x] The representation of ComplexNumber uses three doubles, one for the realPart, one for the imaginary part, and one for the magnitude.
- [x] This implementation has representation exposure.
- [ ] The best way to represent a ComplexNumber is to use a double for the real component and a double for the imaginary component. :: There is no single best rep. A magnitude and an angle would make multiplying two complex numbers cheaper, for example. The choice depends on which operations clients use most, and clients never see it.
- [ ] The representation of ComplexNumber uses two doubles, one for the realPart and one for the imaginary part. :: The rep is all the fields. `magnitude` is a field too, so the rep has three doubles, even though the abstract value needs only two.

> The rep is the list of fields: `realComponent`, `imaginaryComponent` and `magnitude`. The first two are `public`, so a client can write `c.realComponent = 5` and leave `magnitude` out of date. That is rep exposure. Which rep is "best" depends on which operations clients use most.
```

## Lab 6 (LB6.2): SequenceToDnaMap

`DNA` is the class from Labs 2 and 3. It is **mutable**: `mutateCodon` changes a DNA object's sequence.

Consider the following code for a class called SequenceToDnaMap, which maps String representations of DNA sequences to objects of the DNA class from Labs 2 & 3.

```java
public class SequenceToDnaMap {

    private final List<String> keys = new ArrayList<>();
    private final List<DNA> values = new ArrayList<>();

    public SequenceToDnaMap() {

    }

    public void put(DNA dna) {
        if (!keys.contains(dna.sequence())) {
            this.keys.add(dna.sequence());
            this.values.add(dna);
        }
    }

    public Set<String> getSequenceSet() {
        return new HashSet<>(this.keys);
    }

    public Set<DNA> getDNASet() {
        return new HashSet<>(this.values);
    }

}
```

```quiz
From LB6.2. Which of the following statements are true for SequenceToDnaMap? Select all possible options that apply.

- [x] The SequenceToDnaMap class is mutable.
- [ ] It is not possible to mutate the object referred to by this.values from outside the class by accessing only the object at the reference returned by getDNASet(). :: The new `HashSet` holds the same `DNA` objects as `values`. A client can call `mutateCodon` on one of them, and the rep changes: the `DNA` in `values` no longer has the sequence stored next to it in `keys`.
- [x] This SequenceToDnaMap class implementation has rep exposure.
- [ ] Since this.keys is final and Strings which are immutable, its reference can never change and the underlying object is immutable. :: `final` fixes the arrow, not the list. `put` adds to the list, so the list object is mutable even though its `String`s are not.
- [x] Since the this.keys field is final, its reference can never change.
- [x] It is not possible to mutate the object referred to by this.keys from outside the class by accessing only the object at the reference returned by getSequenceSet().

> `put` is a mutator, so the class is mutable. `getSequenceSet` copies the keys into a new set, and `String`s can't change, so `keys` is safe. `getDNASet` copies the set, but not the `DNA` objects inside it, and those are mutable: that is rep exposure. (The same is true of `put`, which keeps the caller's `DNA` object.) The class needs a rep invariant that ties the two lists together, such as `keys.get(i)` equals `values.get(i).sequence()`, and a client who mutates a `DNA` breaks it from outside.
```

Now, consider an updated version called SequenceToDnaMapV2.

```java
public class SequenceToDnaMapV2 {

    private final List<String> keys = new ArrayList<>();
    private final List<DNA> values = new ArrayList<>();

    public SequenceToDnaMapV2() {

    }

    public void put(DNA dna) {
        if (!keys.contains(dna.sequence())) {
            this.keys.add(dna.sequence());
            this.values.add(dna);
        }
    }

    public Set<String> getSequenceSet() {
        Set<String> retSet = new HashSet<>();
        for (String s: this.keys) {
            retSet.add(new String(s));
        }
        return retSet;
    }

    public Set<DNA> getDNASet() {
        Set<DNA> retSet = new HashSet<>();
        for (DNA d: this.values) {
            retSet.add(new DNA(d.sequence()));
        }
        return retSet;
    }

}
```

```quiz
From LB6.2. Which of the following statements are true for SequenceToDnaMapV2? Select all possible options that apply.

- [x] It is not possible to mutate the object referred to by this.values from outside the class by accessing only the object at the reference returned by getDNASet().
- [x] It is not possible to mutate the object referred to by this.keys from outside the class by accessing only the object at the reference returned by getSequenceSet().
- [x] The SequenceToDnaMapV2 class is mutable.
- [x] This SequenceToDnaMapV2 class implementation has rep exposure.

> `getDNASet` now returns new `DNA` objects, so mutating them can't reach `values`. `getSequenceSet` was already safe (copying each `String` with `new String(s)` is harmless but unneeded, since strings are immutable). `put` still makes the class mutable. And `put` still stores the caller's own `DNA` object: the caller keeps an arrow to it, can call `mutateCodon` later, and so changes `values` from outside. The getters are fixed, but the way in is not. The fix is `this.values.add(new DNA(dna.sequence()));`.
```

## Lab 7 (LB7.1): subtypes

From LB7.1. Consider the following definition of a Robot interface:

```java
/**
 * An instance of this interface represents a real-world Robot, which has a unique positive integer id.
 * Any Robot instance with id = 0 does not represent a real-world robot and is called a Null Robot.
 *
 * <p>The identifier returned by {@link #getId()} must be <strong>stable</strong>:
 * it should never change for the lifetime of the object.</p>
 */
public interface Robot {
    /**
     * Checks if this Robot is a Null Robot
     *
     * @return true iff the robot is NullRobot
     */
    boolean isNull();

    /**
     * Returns the unique ID of this Robot
     *
     * @return robot ID
     */
    public int getId();

    /**
     * Assign a job to this Robot.
     * A job is successfully added if the Robot can complete the job and
     * if the job has not already been assigned to this Robot.
     *
     * @param job the job to add, {@code job} is not null
     * @return true if the job was added and false otherwise.
     */
    boolean assignJob(Job job);

    /**
     * Remove a job from the job's assigned to this Robot.
     * @param job the job to remove, {@code job} is not null
     * @return true if the job was correctly removed and false otherwise.
     */
    boolean removeJob(Job job);

    /**
     * Obtain the set of jobs assigned to this Robot.
     * Changes to the returned set <strong>do not</strong> affect this
     * Robot.
     * @return the set of jobs assigned to this Robot.
     */
    Set<Job> getJobs();

    /**
     * Complete the jobs assigned to this Robot, and report
     * completion statistics:
     * <p>
     *     <ul>
     *         <li>the number of jobs completed</li>
     *         <li>the number of jobs that missed their deadlines</li>
     *         <li>the average completion time for each job</li>
     *     </ul>
     * </p>
     * @return the job completion statistics after all jobs are executed
     */
    SchedulerStats completeJobs();
}
```

```quiz
From LB7.1. Suppose that EDFRobot is a class that implements the Robot interface. The EDFRobot completes job in earliest deadline first order. Is EDFRobot a subtype of Robot?

- [ ] No :: Look at what `completeJobs` promises: it completes the jobs and reports statistics. It says nothing about the order, so any order keeps the promise.
- [x] Yes

> `EDFRobot` implements `Robot`, so it is a Java subtype. It is also a true subtype (assuming its other methods meet the spec), because `Robot`'s spec leaves the order open. Earliest deadline first is one of the orders the spec allows: a stronger postcondition, which is fine.
```

```quiz
From LB7.1. Suppose that the specification for completeJobs in Robot said that jobs were to be executed in shortest-job-first order. The EDFRobot class implements Robot and completes job in earliest deadline first order. Would the code compile assuming no other bugs? Is EDFRobot a subtype of Robot?

- [ ] No, No :: The compiler only checks signatures. `EDFRobot` has every method with the right types, so it compiles.
- [x] Yes, No
- [ ] Yes, Yes :: It compiles, but it breaks the spec: jobs must run shortest first, and `EDFRobot` runs them by deadline. A Java subtype is not automatically a true subtype.
- [ ] No, Yes :: It does compile. And a class that breaks the spec can't be a true subtype.

> Java checks names and types, never the order a method promises. So `EDFRobot` compiles and is a Java subtype of `Robot`. But its `completeJobs` breaks the new spec, so it is not a true subtype: a client relying on shortest-job-first gets surprised.
```

```quiz
From LB7.1. Suppose that the specification for completeJobs in Robot said that jobs were to be executed in shortest-job-first order. The SJFRobot1 class implements Robot and completes job in shortest-job-first order but breaks ties arbitrarily. Is SJFRobot1 a subtype of Robot?

- [x] Yes
- [ ] No :: The spec says shortest job first and says nothing about ties. Any tie-break keeps the promise.

> When two jobs are equally short, the spec allows either order. `SJFRobot1` always runs shorter jobs first, so it keeps the spec, whatever it does with ties.
```

```quiz
From LB7.1. Suppose that the specification for completeJobs in Robot said that jobs were to be executed in shortest-job-first order. The SJFRobot2 class implements Robot and completes job in shortest-job-first order but breaks ties using jobId. Is SJFRobot2 a subtype of Robot? Is SJFRobot2 a subtype of SJFRobot1?

- [ ] Yes, No :: `SJFRobot1`'s spec allows any tie-break. Breaking ties by `jobId` is one of those, so `SJFRobot2` keeps every promise `SJFRobot1` makes.
- [x] Yes, Yes
- [ ] No, No :: `SJFRobot2` runs shortest jobs first, so it keeps `Robot`'s spec. And its tie rule is one that `SJFRobot1`'s "arbitrary" allows.
- [ ] No, Yes :: It keeps `Robot`'s spec: shortest job first, with a tie rule the spec doesn't forbid.

> Compare the specs. `Robot`: shortest first. `SJFRobot1`: shortest first, any tie order. `SJFRobot2`: shortest first, ties by `jobId`. Each one promises at least as much as the one before, so `SJFRobot2`'s spec is stronger than both, and it is a true subtype of both. (For Java to let you use an `SJFRobot2` where an `SJFRobot1` is expected, it would also have to declare `extends SJFRobot1`.)
```

From LB7.1. Let us now consider the Point type defined as follows, and a PointSet interface:

```java
/**
 * Represents an immutable point in two dimensions
 */
public record Point(double x, double y) {}

/**
 PointSet represents an immutable set of points
 */
public interface PointSet {
  /**
   * Check if point is in this PointSet
   * @return true iff an only point is in this PointSet and false otherwise
   */
  boolean contains(Point point);

  // returns the set of points inside, or on the edge of, a circle [spec may be incomplete]
  PointSet disk(Point center, double radius);

  // returns the set of points in the intersection of this PointSet and otherSet [spec may be incomplete]
  PointSet intersect(PointSet otherSet);

  // returns the set of points in the union of this PointSet and otherSet [spec may be incomplete]
  PointSet union(PointSet otherset);
}
```

```quiz
From LB7.1. What type of operation is intersect?

- [x] producer
- [ ] observer :: An observer returns information of a different type, like a `boolean`. `intersect` returns a whole new `PointSet`.
- [ ] mutator :: `PointSet` is immutable, so nothing changes `this`. `intersect` builds a new set.
- [ ] creator :: A creator makes a new object without taking one of the same type. `intersect` takes `this` and `otherSet`, both `PointSet`s.

> `intersect` takes existing `PointSet`s and returns a new `PointSet`, leaving both alone. That makes it a producer.
```

```quiz
From LB7.1. Suppose we have a class MutablePointSet that implements PointSet and looks like this:

~~~java
public class MutablePointSet implements PointSet {
  // implementation of methods in PointSet ...

  public void add(Point point) {
    // implementation of add
  }
}
~~~

Is MutablePointSet a subtype of PointSet?

- [ ] Yes :: A subtype may add methods, but the new method must not break a promise the parent makes. `PointSet` promises an immutable set, and `add` changes the set.
- [x] No

> It is a Java subtype (it compiles), but not a true subtype. `PointSet`'s spec says the set is immutable, and clients rely on that: they may share a `PointSet` or keep it as a result, trusting it never changes. `add` breaks that promise. A subtype may add methods, but only ones that keep every promise of the parent.
```


## PR2.6: ProbableGroup (programming)

From PR2.6: "This is not exactly Lab 4: there are fewer methods, and the constructor checks its inputs and throws IllegalArgumentException instead of assuming them." The fuller Lab 4 version is the next exercise, `GroupTable`.

This question has two classes:

- `Pair<E>` (in `Pair.java`) is provided. Do not change it. A `Pair` holds two elements in order, and cannot be changed after it is created.
- `ProbableGroup` (in `ProbableGroup.java`) is yours to complete. A `ProbableGroup` is an immutable set of elements together with an operation table: for every two elements `a` and `b`, the table gives the result of `a * b`, stored under the key `new Pair<>(a, b)`.

For example, with elements `{x1, x2, x3}`:

| `*` | x1 | x2 | x3 |
| --- | --- | --- | --- |
| **x1** | x2 | x3 | x1 |
| **x2** | x3 | x1 | x2 |
| **x3** | x1 | x2 | x3 |

The row is the left operand, so `x1 * x2` is `x3`, and the table maps `new Pair<>("x1", "x2")` to `"x3"`.

**Your task.** Choose the fields of `ProbableGroup`, and complete the TODOs in `ProbableGroup.java`. Do not change any method signature.

1. **The constructor.** `public ProbableGroup(Set<String> elements, Map<Pair<String>, String> opTable)`

   Throws `IllegalArgumentException` if:
   - `elements` or `opTable` is null;
   - `elements` is empty, or contains `null` or `""`; or
   - for some two elements `a` and `b` (possibly the same), `opTable` has no entry for `new Pair<>(a, b)`, or maps it to `null`.

   A result that is not one of the elements is allowed.
2. **The getters.** `public Set<String> getElements()` and `public Map<Pair<String>, String> getOpTable()`

   Return the elements and the operation table.
3. **The product.** `public String product(String a, String b)`

   Returns `a * b`. You may assume that `a` and `b` are elements. In the example, `product("x1", "x2")` is `"x3"`.
4. **The identity.** `public String getIdentity()`

   Returns the element `e` such that `a * e = a` and `e * a = a` for every element `a`, or `""` if there is no such element. In the example, the identity is `x3`.
5. **Commutativity.** `public boolean isCommutative()`

   Returns `true` if `a * b = b * a` for every two elements `a` and `b`, and `false` otherwise. The example is commutative.

Mind the word "immutable". Both constructor inputs and both getter results are mutable collections, so each one is a way to leak the rep: the grading tests change the set and map they passed in, and try to change the ones the getters return, then check the group did not change.

```exercise
title: ProbableGroup (From PR2.6)
file: src/main/java/practice/adts/ProbableGroup.java
smoke: practice.adts.ProbableGroupSmokeTest
grade: practice.adts.ProbableGroupGradeTest
solution: solutions/ProbableGroup.java
```

## Lab 4 (LB4.1): the full ProbableGroup, as GroupTable

Lab 4's `ProbableGroup` has more methods than PR2.6 asks for: `power`, `order`, `getInverse`, `isGroup` and `isSubgroup`. This exercise is that part of the lab. What is changed from the lab: the class is called `GroupTable` (so it does not clash with the PR2.6 file); it has no `isCommutative` and no getters (PR2.6 has those); and the constructor checks its inputs and throws `IllegalArgumentException`, with the same rules as PR2.6, where the lab let you assume them. The background is the lab's:

- A **group** is a set `G` with a binary operation `*` such that: (1) there is an **identity** `e` with `a * e = a` and `e * a = a` for every `a`; (2) every `a` has an **inverse** `a'` in `G` with `a * a' = e` and `a' * a = e`; (3) `*` is **associative**: `a * (b * c) = (a * b) * c`; (4) `G` is **closed**: `a * b` is in `G` for all `a`, `b`.
- The **n-th power** `a^n` is defined by `a^1 = a` and `a^(n+1) = a * a^n`. The **order** of `a` is the smallest `m >= 1` with `a^m = e` (only meaningful in a group).
- A non-empty subset `S` is a **subgroup** if the inverse of every element of `S` is in `S`, and `s * t` is in `S` for every `s` and `t` in `S`.
- The operation is given as a table: `table.get(new Pair<>(a, b))` is `a * b`, and the row is the left operand. With elements `{x1, x2, x3}` and `xi * xj = x((i + j - 1) mod 3 + 1)`, the identity is `x3`, the order of `x1` is 3, and `{x3}` is a subgroup.

The methods: `product(a, b)`, `power(a, n)`, `getIdentity()` (`""` if there is none), `order(a)`, `getInverse(a)`, `isGroup()` and `isSubgroup(h)`. Every rule is in the javadoc. The class is immutable, like in PR2.6: the grading tests change the set and map they passed in and expect the group not to notice. Do the methods in the order of the file. `isGroup` is the longest one: the tests give it a table that has no identity, one where some element has no inverse, one that is not closed, and one that is not associative, and each must give `false`.

```exercise
title: GroupTable (From Lab 4)
file: src/main/java/practice/exam/GroupTable.java
smoke: practice.exam.GroupTableSmokeTest
grade: practice.exam.GroupTableGradeTest
solution: solutions/exam/GroupTable.java
```

## Labs 5 and 6: JobManager with a rep invariant and checkRep

Lab 5 asked you to choose a rep for `JobManager` and write all its operations (the table in the Lab 5 section). Lab 6 gave you a buggy implementation and its rep invariant; you wrote `checkRep`, called it in the methods, and used it to find and fix the bugs. This exercise puts both labs in one file that fits in about 45 minutes. What is changed from the labs:

- The fields, the rep invariant and the abstraction function are given. You do not choose the rep, and there is no buggy code to fix: you write all twelve TODOs yourself.
- `Robot` is a one-method interface (`getId`), and `SimpleRobot` is a record that is just an id. Robots are compared with `equals`, so `new SimpleRobot(1)` is the same robot as any other `new SimpleRobot(1)`.
- The labs leave some details open. Here they are decided, and the tests check each one: a bad argument (a null robot, a robot not in the pool, a job id outside 1 to `n`) throws `IllegalArgumentException` and changes nothing; adding a robot that is already in the pool does nothing; a removed robot's jobs become unassigned and do not come back if it is added again; `getRobot` of an unassigned job returns `null`; `getHighestPriorityJob` returns the job's id, or `0` if the robot has no job with an id at most `jobId`.

As in Lab 6, `checkRep` throws `AssertionError` (with `throw new AssertionError()`, not the `assert` keyword) if and only if the rep invariant is false. Call it before each exit point of every method that changes the manager.

The grading tests also test `checkRep` on its own. The real methods should never break the rep, so the tests need another way in: three provided package-private methods, `rawAssign`, `rawAddRobot` and `rawDropRobot`, change the fields directly with no checks. The tests use them to make a job outside 1 to `n`, a job owned by a robot that is not in the pool, and a null robot, and expect `AssertionError` each time. They also expect no error for every state the real methods can reach. Do not change these three methods or call them yourself; they exist only for the tests.

```exercise
title: JobManager (From Labs 5 and 6)
file: src/main/java/practice/exam/jobs/JobManager.java
smoke: practice.exam.jobs.JobManagerSmokeTest
grade: practice.exam.jobs.JobManagerGradeTest
solution: solutions/exam/jobs/JobManager.java
```

## Lab 7: Robot subtypes

Lab 7 adds behaviour to robots: each robot keeps its assigned jobs and completes them in a scheduling order. The type hierarchy is `Robot` (interface) <- `AbstractRobot` (shared code) <- `SJFRobot` (given) and `EDFRobot` (yours). A `Job` has an id, a deadline and an execution time. When a robot completes its jobs it runs them one after another from time 0 and reports how many it did, how many finished late, and the average finishing time. The lab's own example: three jobs of 5, 5 and 15 time units in shortest-job-first order finish at 5, 10 and 25, an average of 40/3.

What is changed from the lab:

- In the lab, `AbstractRobot` and `SJFRobot` were given; you wrote `EDFRobot`, then found a bug in the given completion code and a bug in `JobManager` (with its `checkRep`). Here there are no bugs to find. You write `AbstractRobot` yourself, then `EDFRobot`. There is no `JobManager` part.
- `Robot` has no `isNull`, and there is no Null Robot or null job. `Robot`, `Job`, `SchedulerStats` and `SJFRobot` are provided; do not change them.
- The lab leaves some details open. Here they are decided, and each is in the javadoc of `Robot` or `AbstractRobot`: "the robot can complete the job" means its execution time is at most its deadline; a job whose `jobId` is already assigned is refused, even if its other fields differ; `removeJob` removes only a job that `equals` the argument; `getJobs` returns a new set each call; `completeJobs` empties the robot; a null job, a robot id below 1 or a null priority rule throws `IllegalArgumentException`; the average for no jobs is `0.0`.

Two files, so two blocks; do them in order, and both run the same tests. First `AbstractRobot`: the constructor takes the priority rule as a `Comparator<Job>`, and a `TreeSet` built with it keeps the jobs in that order. Mind the trap the lab points out: a `TreeSet` treats two jobs the comparator calls equal as one job, so the rule must break ties by `jobId`. Then `EDFRobot`: copy the shape of `SJFRobot`, with the earliest deadline first and ties broken by the smaller `jobId`. Both must be true subtypes of `Robot`: they keep every promise in its javadoc.

```exercise
title: Robots (1 of 2): AbstractRobot.java
file: src/main/java/practice/exam/robots/AbstractRobot.java
smoke: practice.exam.robots.RobotsSmokeTest
grade: practice.exam.robots.RobotsGradeTest
solution: solutions/exam/robots/AbstractRobot.java
```

```exercise
title: Robots (2 of 2): EDFRobot.java
file: src/main/java/practice/exam/robots/EDFRobot.java
smoke: practice.exam.robots.RobotsSmokeTest
grade: practice.exam.robots.RobotsGradeTest
solution: solutions/exam/robots/EDFRobot.java
```

## Recap

- Count coverage by feasible paths, not by branch outcomes: two `if`s make four paths only if all four can happen.
- `final` fixes the arrow, not the object; an unmodifiable view throws when written; a constructor or getter that passes a mutable object straight through leaks the rep.
- Ask of every operation: can it leave the rep invariant false? A mutator that changes one field of two linked fields usually can.
- A subtype may ask for less and promise more, never the reverse; a mutable "subtype" of an immutable type breaks the parent's promise.
