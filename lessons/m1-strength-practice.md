# Course practice: comparing specs

This page collects official course questions about comparing specs, in the course's own words (code formatting lightly tidied), each with an explanation. New questions are marked New: one coding check after the lab question, and two at the end. Use it after the three lessons of this unit.

The two tools from this unit, for every comparison:

- **Client's view:** can every client of the old spec still rely on the new one? (Every old call still allowed, every answer one the old spec allowed.)
- **Implementer's view:** does every implementation of A also satisfy B? If so, A is stronger than or equal to B.

## From PR1.1: three specs, three implementations

Below are three specifications and three implementations of a method that finds the first negative value in an int array. The three implementations are identical except for the line that runs when the loop finds no negative value at all.

```java
// Specification 1
// requires: a is not null, and a contains at least one negative value
// effects:  returns the index of the first negative value in a

// Specification 2
// requires: a is not null
// effects:  returns the index of the first negative value in a,
//           or -1 if a contains no negative value

// Specification 3
// requires: a is not null
// effects:  returns the index of the first negative value in a
// throws:   NoSuchElementException if a contains no negative value
```

```java
// Implementation 1
int firstNegative(int[] a) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] < 0) return i;
    }
    return -1;
}

// Implementation 2
int firstNegative(int[] a) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] < 0) return i;
    }
    throw new NoSuchElementException();
}

// Implementation 3
int firstNegative(int[] a) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] < 0) return i;
    }
    return 0;
}
```

```quiz
Part 1. Which implementation satisfies which specification? Select every statement that is true.

- [x] Implementation 1 satisfies Specification 1
- [x] Implementation 1 satisfies Specification 2
- [ ] Implementation 1 satisfies Specification 3 :: On `{5}` (no negative value) it returns `-1`, but Specification 3 promises a `NoSuchElementException`.
- [x] Implementation 2 satisfies Specification 1
- [ ] Implementation 2 satisfies Specification 2 :: On `{5}` it throws, but Specification 2 promises `-1`.
- [x] Implementation 2 satisfies Specification 3
- [x] Implementation 3 satisfies Specification 1
- [ ] Implementation 3 satisfies Specification 2 :: On `{5}` it returns `0`, but Specification 2 promises `-1`. (Worse, `0` looks like a real index.)
- [ ] Implementation 3 satisfies Specification 3 :: On `{5}` it returns `0`, but Specification 3 promises an exception.

> All three implementations find the first negative value correctly when there is one, and that is the only case Specification 1 allows. So all three satisfy it: the last line never runs on its inputs. Specifications 2 and 3 also allow an array with no negative value, and then each one promises a specific outcome: `-1` for Specification 2, the exception for Specification 3. Only the implementation whose last line does exactly that satisfies it.
```

Part 2: Safe replacements.

```quiz
A program calls an implementation of firstNegative that satisfies Specification 1. Can this implementation be safely replaced with one that satisfies Specification 2 instead?

- [x] Yes
- [ ] No :: The program only ever passes arrays with a negative value (Specification 1 demands it). On those arrays, a Specification 2 implementation returns the same index.

> Specification 2 accepts every array Specification 1 accepts, and on those arrays it promises the same index. Weaker precondition, same postcondition on the old inputs: Specification 2 is stronger, so the swap is safe.
```

```quiz
A program calls an implementation of firstNegative that satisfies Specification 1. Can this implementation be safely replaced with one that satisfies Specification 3 instead?

- [x] Yes
- [ ] No :: The exception happens only for arrays with no negative value, and this program never passes one. `NoSuchElementException` is unchecked, so the calls also still compile.

> Specification 3 accepts more arrays, and on Specification 1's inputs it never throws and returns the same index. It is stronger than Specification 1. Because the exception is unchecked, no caller has to change.
```

```quiz
A program calls an implementation of firstNegative that satisfies Specification 2. Can this implementation be safely replaced with one that satisfies Specification 1 instead?

- [ ] Yes :: This program may pass `{5}` and expect `-1`. A Specification 1 implementation may do anything on `{5}`, for example return `0` like Implementation 3.
- [x] No

> Specification 1 has a stronger precondition: it refuses arrays with no negative value. A Specification 2 client is allowed to send those arrays, so the replacement can break it. Specification 1 is weaker than Specification 2.
```

```quiz
A program calls an implementation of firstNegative that satisfies Specification 2. Can this implementation be safely replaced with one that satisfies Specification 3 instead?

- [ ] Yes :: On `{5}`, the program expects `-1`, and a Specification 3 implementation throws instead.
- [x] No

> The preconditions are equal, and the postconditions disagree on arrays with no negative value: `-1` against an exception. Neither promise covers the other, so Specifications 2 and 3 are not comparable, and neither can replace the other.
```

## From Lab 4 (LB4.2.1): getTopStudents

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
Part 1. Which spec is weaker than every other spec? Type its letter.

= A
= Spec A
hint: Look for a spec that asks the most of the client and promises the least.
hint: Which specs demand `topK <= studentList.size()`? Of those, which one promises nothing about the order of the list?

> Spec A has the strictest precondition (like D and G, it demands `topK <= studentList.size()`) and the weakest postcondition: it promises the right students, but in no particular order. Every other spec accepts at least A's inputs and, on those inputs, also promises the list is sorted. So every other spec is stronger than A.
```

```quiz
Part 2. Which pairs are **not comparable**? Select all.

- [x] G and F
- [ ] F and E :: F accepts every input E accepts (and more), and on E's inputs it does the same thing: the same sorted list, and the same `IllegalArgumentException` when `topK > studentList.size()`. F is stronger.
- [x] C and E
- [ ] G and D :: Same precondition, and G promises everything D does plus an order for students with equal grades. G is stronger.
- [ ] E and D :: E accepts `topK > studentList.size()`, which D refuses, and on D's inputs the two promise the same. E is stronger.

> G and F: F accepts more inputs, but on G's inputs G promises more (ties ordered by identifier). Each beats the other on one rule, so neither is stronger. C and E have the same precondition but disagree when `topK > studentList.size()`: C returns every student, E throws. Neither promise covers the other.
```

```quiz
Part 3. Which of these orders, strongest to weakest, is acceptable? (Remember: two specs that are not comparable, or equivalent, may appear in either order.)

- [x] G, F, C, E, B, D, A
- [ ] A, D, B, E, C, F, G :: This is weakest first. A is the weakest spec, so it must come last.
- [ ] F, G, E, D, C, B, A :: D appears before C, but C is strictly stronger than D: same postcondition on D's inputs, and C also accepts `topK > studentList.size()`.
- [ ] G, E, F, C, B, D, A :: E appears before F, but F is strictly stronger than E: F accepts every input, and on E's inputs it does the same thing.

> Other orders that respect the same "stronger than" pairs are correct too. The pairs that fix the order: F is stronger than E (weaker precondition, same postcondition). E, C and B are stronger than D (they accept `topK > studentList.size()`, and agree with D otherwise). G is stronger than D (it orders ties). B and C are equivalent. B never says how ties are broken, so it already allows any tie order; C only says so out loud. So C may come before or after B. And every spec is stronger than A, which promises no order at all. G is not comparable with F, E, C or B: they accept more inputs, but on G's inputs G promises more. So G may go anywhere above D.
```

New. Spec E from the lab, cut down so that a student is just a grade:

```code
title: Implement Spec E
hint: Spec E's exception comes first: `if (topK > grades.size()) throw new IllegalArgumentException("topK is too big: " + topK);`
hint: Then copy the list (`new ArrayList<>(grades)`), sort the copy with `Collections.sort`, and read it from the end: the largest grades are last.
hint: `List<Integer> s = new ArrayList<>(grades); Collections.sort(s); List<Integer> out = new ArrayList<>(); for (int i = 0; i < topK; i++) out.add(s.get(s.size() - 1 - i)); return out;`
~~~java
/**
 * @param grades is not empty.
 * @param topK > 0.
 * @return a list of the topK highest grades in grades, highest first.
 * @throws IllegalArgumentException if topK > grades.size().
 */
~~~

Write `static List<Integer> topGrades(List<Integer> grades, int topK)` to satisfy it. Do not change `grades`.

~~~starter
import java.util.*;

static List<Integer> topGrades(List<Integer> grades, int topK) {
    return new ArrayList<>(grades);
}
~~~
~~~check
import java.util.*;
import java.util.function.Supplier;
java.util.function.Function<Supplier<Object>, String> attempt = c -> { try { return "returns " + c.get(); } catch (RuntimeException e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("topGrades([70, 95, 80], 2)", "returns [95, 80]", () -> attempt.apply(() -> topGrades(List.of(70, 95, 80), 2)));
Check.check("topGrades([70, 95, 80, 95], 3)", "returns [95, 95, 80]", () -> attempt.apply(() -> topGrades(List.of(70, 95, 80, 95), 3)));
Check.check("topGrades([50], 1)", "returns [50]", () -> attempt.apply(() -> topGrades(List.of(50), 1)));
Check.check("topGrades([70, 95, 80], 3)", "returns [95, 80, 70]", () -> attempt.apply(() -> topGrades(List.of(70, 95, 80), 3)));
Check.check("topGrades([70, 95], 3)", "throws IllegalArgumentException", () -> attempt.apply(() -> topGrades(List.of(70, 95), 3)));
List<Integer> mine = new ArrayList<>(List.of(70, 95, 80));
Check.check("grades is unchanged after topGrades(grades, 2)", "[70, 95, 80]", () -> { attempt.apply(() -> topGrades(mine, 2)); return mine.toString(); });
~~~
~~~solution
import java.util.*;

static List<Integer> topGrades(List<Integer> grades, int topK) {
    if (topK > grades.size()) {
        throw new IllegalArgumentException("topK is too big: " + topK);
    }
    List<Integer> sorted = new ArrayList<>(grades);
    Collections.sort(sorted);
    List<Integer> out = new ArrayList<>();
    for (int i = 0; i < topK; i++) {
        out.add(sorted.get(sorted.size() - 1 - i));
    }
    return out;
}
~~~
```

Under Spec C, `topGrades([70, 95], 3)` would have to return `[95, 70]` instead of throwing. One input, two different promises: that is why C and E are not comparable.

## From Reading 2 (CN2.6)

```quiz
Which of these statements about an int x do you think is stronger?

- [ ] The two statements about x are not comparable. :: Every `x` with `10 < x < 20` is also greater than 10, so one set sits inside the other.
- [x] 10 < x < 20
- [ ] x > 10 :: `25` makes `x > 10` true and `10 < x < 20` false, so `x > 10` is the weaker one.

> The values for `10 < x < 20` (11 to 19) all make `x > 10` true. So `10 < x < 20` implies `x > 10`: it is stronger.
```

```quiz
Which of the following statements is stronger?

- [x] The two statements about x are not comparable.
- [ ] 10 < x < 20 :: `15` makes `10 < x < 20` true and `x < 10` false, so it is not stronger.
- [ ] x < 10 :: `5` makes `x < 10` true and `10 < x < 20` false, so it is not stronger.

> The two sets (11 to 19, and everything below 10) do not overlap at all, so neither is inside the other. One counterexample in each direction proves it: not comparable.
```

We would like to implement a method splitString that has functionality that looks like this:

```text
splitString("alice,bob,chloe", ",") → [ "alice", "bob", "chloe" ]
splitString("Boston to London to Sochi", " to ") → [ "Boston", "London", "Sochi" ]
splitString("bandana", "nda") → [ "ba", "na" ]
```

A skeleton for the method's specification would look like this:

```java
/**
 * Split text into an array a = [ a_0, a_1, ..., a_k ] such that
 * a_0 + delim + a_1 + delim + ... + delim + a_k is equal to text.
 *
 * @param text String to be split
 * @param delim String to split on
 * @return array of substrings of text appearing between instances of delim
 */
public static String[] splitString(String text, String delim)
```

We now have four alternative specifications that build on the above skeleton:

```text
Option A:  requires: delim is not empty
           effects: returns a
Option B:  requires: delim is not empty
           effects: returns a where none of a[i] contain substring delim
Option C:  requires: text contains delim, and delim is not empty
           effects: returns a where none of a[i] contain substring delim
Option D:  requires: delim is not empty
           effects: throws NoSplitsException if and only if text does not contain delim;
                    otherwise, returns a where none of a[i] contain substring delim
```

```quiz
Which of the following claims are true? Select all.

- [x] B is stronger than C
- [ ] A is weaker than C :: C's precondition is stronger than A's (it also demands `text` contains `delim`), so C cannot be stronger. But on C's inputs, C promises more (no piece contains `delim`), so A is not stronger either. Not comparable.
- [ ] A is stronger than B :: Same precondition, and B promises one more thing about the pieces. B is stronger.
- [ ] C and D are definitely not comparable :: On C's inputs (text contains `delim`), D never throws and promises the same pieces. D also accepts more inputs. So D is stronger, as long as `NoSplitsException` is unchecked.

> B vs C: B accepts more (text without `delim`) and promises the same on C's inputs, so B is stronger. A and C are not comparable: C wins on the postcondition, A wins on the precondition. C and D are comparable: compare postconditions only on the stricter spec's inputs, and D is stronger.
```

## From Lecture 7: strength of statements

```quiz
For each pair, the lecture asks: which statement is strongest, or are they not comparable? Select every true claim. (For the string pairs, treat a null `s` as having no characters, as the lecture does.)

- [x] `0 < x < 10` is stronger than `x < 10`.
- [ ] `x > 10` is stronger than `0 < x < 10`. :: `20` makes the first true and the second false, and `5` does the opposite. They are not comparable.
- [x] `x > 10` and `0 < x < 10` are not comparable.
- [x] `s is not null and has upper-case characters [A-Z]` is stronger than `s is not null`.
- [x] `s is not empty` is stronger than `s is not null`.
- [ ] `s has at least 3 characters` is stronger than `s does not have upper-case characters [A-Z]`. :: `"ABC"` has 3 characters and has upper-case letters. One counterexample is enough.

> `&&` adds a condition, so "not null and has upper-case letters" is stronger than "not null". A string that is not empty has at least one character, so it cannot be null: "not empty" is stronger. And `"ABC"` (3 characters, upper-case) and `"a"` (no upper-case, 1 character) show that "at least 3 characters" and "no upper-case characters" are not comparable.
```

## New practice

```quiz
Picture a spec as a funnel: the top is the set of inputs it accepts, and the bottom is, for each input, the set of results it allows. Which changes always give a spec that is stronger than or equal to the original? Select all.

- [x] Widen the top: accept more inputs, and keep the same results for the old inputs.
- [x] Narrow the bottom: for the old inputs, allow only some of the results allowed before.
- [ ] Narrow the top: add a `requires` clause. :: A `requires` clause refuses some inputs an old client may send. That makes the spec weaker.
- [ ] Widen the bottom: for the old inputs, also allow some new results. :: An old client may now get a result it never expected. That makes the spec weaker.
- [x] Widen the top, and for the new inputs only, promise whatever you like.

> Stronger means wider at the top and narrower at the bottom. The last option is the fine print of the rule: postconditions are compared only on the old inputs, so whatever the spec promises on the new inputs cannot hurt an old client, who never sends them.
```

```quiz
Spec W and Spec S below are for `indexOfMax(int[] a)`. S is strictly stronger than W.

~~~text
Spec W   requires: a is not empty
         effects:  returns an index of a largest value in a

Spec S   requires: a is not null
         effects:  returns the smallest index of a largest value in a, or -1 if a is empty
~~~

Write a spec strictly between them: strictly stronger than W, and strictly weaker than S. Keep W's `requires` line, and fill in one word:

`effects: returns the ___ index of a largest value in a`

= smallest
= first
= lowest
= leftmost
= earliest
hint: Your spec keeps W's precondition, so it accepts fewer inputs than S. To be weaker than S and not just incomparable, it must agree with S on every non-empty array.
hint: Try "last" or "largest", and test it on `{9, 9}` against S. What does each spec allow?

> "the smallest index" (or "first") gives the spec `requires: a is not empty`, `effects: returns the smallest index of a largest value`. Against W: same precondition, and it allows one result where W allows several, so it is strictly stronger. Against S: S accepts more (the empty array) and promises the same on non-empty arrays, so S is strictly stronger. "Last" does not work: on `{9, 9}` it demands `1` while S demands `0`, so it is not comparable with S.
```

## Recap

- To compare two specs, check the preconditions first, then the postconditions on the stricter spec's inputs.
- Client's view: can every old client still rely on it? Implementer's view: does every implementation of one also satisfy the other?
- Adding a `requires` clause makes a spec weaker (or leaves it equal). A longer spec is not a stronger one.
- Some pairs, like Specifications 2 and 3 of PR1.1 or getTopStudents G and F, are not comparable.
