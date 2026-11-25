# Stronger and weaker specs

Libraries get upgraded, methods get rewritten, and teammates swap one implementation for another. The question this lesson answers: **when is it safe to replace one method with another without breaking the code that calls it?** The answer comes from comparing their specs.

**By the end of this lesson you can:**

- say which of two statements is stronger, or that they are not comparable
- compare two specs and decide which is stronger, step by step
- decide which specs an implementation satisfies
- tell deterministic from underdetermined specs, and write declarative ones
- explain why a checked exception can stop a "stronger" spec from being a drop-in replacement

## 1. Is it safe to upgrade?

Your code uses a library method with this spec:

```java
// requires: x occurs in a
// effects:  returns some i such that a[i] == x
int find(int[] a, int x)
```

You call it in a loop. Sometimes `x` is not in the array. You noticed the old version returned `-1` then, so you wrote `if (i == -1) ...`. Version 2 of the library comes out, with a faster implementation. Now your program crashes with `ArrayIndexOutOfBoundsException`.

Who broke it? You did. The spec never promised `-1`. You depended on behaviour outside the precondition, and version 2 was free to change it.

The question "can I swap one implementation for another without breaking clients?" has a precise answer. It comes from comparing specs.

## 2. Stronger statements

Statement P is **stronger** than statement Q if every value that makes P true also makes Q true. A stronger statement is more specific: it allows fewer values.

- `0 < x < 10` is stronger than `x < 10`. Every x in (0, 10) is below 10.
- `x > 10` and `0 < x < 10` are **not comparable**. Neither set is inside the other.
- If each is stronger than the other, they are equivalent.

Picture each statement as the set of values it allows. Stronger means a smaller set inside the bigger one.

```quiz
In which pairs is the first statement stronger than the second? Select all.
- [x] `x > 5` and `x >= 0`
- [ ] `x < 10` and `0 < x < 10`
- [ ] `x > 10` and `0 < x < 10`
- [x] `s has at least 3 characters` and `s is not empty`
> Every x above 5 is also at least 0, and every string with 3 or more characters is not empty, so those firsts are stronger. `x < 10` allows more values than `0 < x < 10` (it allows -4), so it is weaker, not stronger. `x > 10` and `0 < x < 10` share no values at all, so neither is inside the other: not comparable.
```

## 3. Stronger specs

Spec S2 is **stronger** than spec S1 when both hold:

1. S2's precondition is **weaker or equal**: S2 accepts every input S1 accepts, maybe more.
2. On the inputs S1 accepts, S2's postcondition is **stronger or equal**: S2 promises at least what S1 promises.

Short form: a stronger spec **asks less** of the client and **promises more**. Picture a funnel: wider at the top (more inputs), narrower at the bottom (fewer allowed outputs).

Why it matters: every implementation of S2 also satisfies S1. So a client written against S1 can be given an S2 implementation, and nothing breaks. That is the upgrade question from the top of the page.

Note rule 2: you only compare postconditions on S1's inputs. What S2 does on extra inputs cannot hurt an S1 client, because an S1 client never sends them.

## 4. Worked example: four specs for indexOfMax

```text
S1  requires: a is not empty
    effects:  returns an index i such that a[i] is the largest value in a

S2  requires: a is not empty
    effects:  returns the smallest index i such that a[i] is the largest value in a

S3  requires: a is not null
    effects:  same as S2 when a is not empty; returns -1 when a is empty

S4  requires: a is not null
    effects:  same as S2 when a is not empty
    throws:   IllegalArgumentException when a is empty
```

Compare them two at a time. Always check the precondition first, then the postcondition on the stricter spec's inputs.

| Pair | Preconditions | Postconditions | Result |
| --- | --- | --- | --- |
| S2 vs S1 | equal | S2 picks one specific index; S1 allows any max | S2 stronger |
| S3 vs S2 | S3 weaker (also allows empty) | equal on non-empty arrays | S3 stronger |
| S4 vs S2 | S4 weaker | equal on non-empty arrays | S4 stronger |
| S3 vs S4 | equal | differ on empty: -1 versus an exception | not comparable |

Now three implementations. Which specs does each one satisfy?

```java
// I1
int best = 0;
for (int i = 1; i < a.length; i++) if (a[i] > a[best]) best = i;
return best;

// I2: same, but with >=
int best = 0;
for (int i = 1; i < a.length; i++) if (a[i] >= a[best]) best = i;
return best;

// I3
if (a.length == 0) throw new IllegalArgumentException("empty");
int best = 0;
for (int i = 1; i < a.length; i++) if (a[i] > a[best]) best = i;
return best;
```

- **I1**: `>` keeps the first maximum. Satisfies S1 and S2. On `{}` it returns `0`, so it breaks S3 (wants `-1`) and S4 (wants an exception).
- **I2**: `>=` moves to the last maximum. On `{4, 9, 9}` it returns `2`. S1 allows that. S2 wants `1`. Satisfies only S1.
- **I3**: Satisfies S1, S2 and S4. Not S3.

Check the pattern: I3 satisfies S4, and S4 is stronger than S2 and S1, so I3 had to satisfy those too.

## 5. Deterministic and underdetermined

S1 is **underdetermined**: for `{4, 9, 9}` it allows two answers, 1 and 2. S2 is **deterministic**: for each input it allows exactly one answer.

Underdetermined is a choice, not a mistake. It gives the implementer freedom, for example to search in parallel. The cost: a client cannot rely on which answer it gets, and neither can a test. A test for S1 must accept any largest index.

Do not confuse this with randomness. I2 always returns the same answer for the same input. The spec is what allows more than one answer.

```quiz
Spec: `returns an index i such that a[i] is the largest value in a`. Which statements are true? Select all.
- [ ] It is deterministic, because each implementation returns the same index every time.
- [x] It is underdetermined: for `{4, 9, 9}`, both 1 and 2 are correct.
- [ ] `assertEquals(1, f(new int[] {4, 9, 9}))` is a valid test.
- [x] `int r = f(new int[] {4, 9, 9}); assertTrue(r == 1 || r == 2);` is a valid test.
> Determinism is a property of the spec, not of one implementation. This spec allows two answers for that input, so it is underdetermined. A correct implementation could return 2, and the `assertEquals(1, ...)` test would fail it. That test is too strong. The second test accepts exactly what the spec allows.
```

## 6. Declarative, not operational

A **declarative** spec says what the result is: a property of the answer. An **operational** spec says how to compute it: the steps.

```text
declarative:  returns the smallest index i such that a[i] is the largest value in a
operational:  starts best at 0, loops i from 1, sets best = i when a[i] > a[best], returns best
```

The second one forces one algorithm forever, and it talks about `best`, a local variable the client cannot see. Write specs declaratively. ("Declarative" is the word this course uses. You will not be asked to name the other kind.)

```quiz
Which effects clauses are declarative? Select all.
- [x] returns the number of values in `a` that are greater than `t`
- [ ] keeps a counter `c`, adds 1 to `c` for each `a[i] > t`, then returns `c`
- [x] returns a new list with the same elements as `list`, in ascending order
- [ ] copies `list` and sorts the copy with merge sort
> The first and third describe the result, so any algorithm that produces it is fine. The second names a local variable and a loop. The fourth names an algorithm. Both stop the implementer from switching to something faster, and neither tells the client anything it needs.
```

## 7. Lecture examples: searching, sorting and max

These three comparisons are from the lectures. Try each before reading the explanation.

```quiz
Which spec is stronger?

~~~text
linearSearch(a, val)
  requires: val occurs in a
  effects:  returns i such that a[i] == val

binarySearch(a, val)
  requires: val occurs in a, and a is sorted in ascending order
  effects:  returns i such that a[i] == val
~~~
- [x] linearSearch
- [ ] binarySearch
- [ ] They are equally strong
- [ ] Not comparable
> The effects are identical. linearSearch's precondition is weaker: it does not need `a` sorted, so every input valid for binarySearch is valid for linearSearch. Weaker precondition + same postcondition = stronger spec. linearSearch can replace binarySearch anywhere, but not the other way around. The trade-off is speed: O(n) instead of O(log n). Asking less of the client often gives the implementer less to work with.
```

```quiz
Which spec is stronger?

~~~text
sort(Student[] a)
  requires: a is non-null, with no null elements
  modifies: a
  effects:  a is a permutation of its original contents, ordered by ascending grade

stableSort(Student[] a)
  requires: a is non-null, with no null elements
  modifies: a
  effects:  a is a permutation of its original contents, ordered by ascending grade;
            students with equal grades stay in the same order as before
~~~
- [ ] sort
- [x] stableSort
- [ ] They are equally strong
- [ ] Not comparable
> Same precondition. stableSort promises everything sort does, plus one more guarantee about ties, so its postcondition is stronger. Any client of sort can use stableSort. A client that relies on ties keeping their order cannot use sort. (For an `int[]` the two would be equally strong: two equal ints cannot be told apart, so "keeps their order" adds nothing.)
```

```quiz
Three specs for max. Which statements are true? Select all.

~~~text
maxA  requires: a is non-empty
      effects:  returns the largest element of a

maxB  requires: a is non-null
      effects:  returns the largest element of a if a is non-empty; otherwise returns 0

maxC  requires: a is non-null
      effects:  returns the largest element of a if a is non-empty; otherwise returns Integer.MIN_VALUE
~~~
- [x] maxB is stronger than maxA
- [x] maxC is stronger than maxA
- [ ] maxB is stronger than maxC
- [x] maxB and maxC are not comparable
> maxB and maxC both accept the empty array, so their preconditions are weaker than maxA's, and on non-empty arrays all three promise the same thing. So both are stronger than maxA. maxB and maxC have the same precondition but promise different results on `{}` (0 versus MIN_VALUE), so neither can replace the other: not comparable. "Stronger" is not a ranking of everything. Some pairs simply cannot be compared.
```

## 8. Lecture example: four specs for splitString

The lectures compare four specs for splitting a string around a delimiter, like `splitString("alice,bob,carol", ",")` giving `["alice", "bob", "carol"]`. In every option, the returned array `a` glues back together to the original: `a[0] + delim + a[1] + ... + a[last]` equals `text`.

```text
A  requires: delim is not empty
   effects:  returns such an array a

B  requires: delim is not empty
   effects:  returns such an a, where no a[i] contains delim

C  requires: delim is not empty, and text contains delim
   effects:  returns such an a, where no a[i] contains delim

D  requires: delim is not empty
   effects:  throws NoSplitsException if and only if text does not contain delim;
             otherwise returns such an a, where no a[i] contains delim
```

Work through it pair by pair, always precondition first:

| Pair | Preconditions | Postconditions (on the stricter inputs) | Result |
| --- | --- | --- | --- |
| A vs B | equal | B promises more (no piece contains delim) | **B stronger** |
| B vs C | C stricter | equal | **B stronger** |
| A vs C | C stricter | C promises more | **not comparable** |
| C vs D | C stricter | on C's inputs, D never throws and promises the same | **D stronger** (if the exception is unchecked) |
| A vs D, B vs D | equal | differ when text has no delim: a result versus an exception | **not comparable** |

A good way to check: "If my code was written against spec X, can I safely be given an implementation of Y?" If yes, Y is at least as strong as X.

```quiz
Using the four splitString specs above: your code was written against spec C. Which implementations can you safely be given? Select all.
- [x] one that satisfies B
- [x] one that satisfies D
- [ ] one that satisfies A
> Your code only ever passes text that contains delim, and needs pieces without delim. B and D both promise exactly that on those inputs (D's exception only happens on inputs you never send). A does not promise "no piece contains delim", so it could return pieces you cannot use.
```

## 9. Practice: three specs, three implementations

Vowels are `a`, `e`, `i`, `o`, `u`.

```text
Spec 1  requires: s contains a vowel
        effects:  returns the index of the first vowel in s

Spec 2  requires: s is not null
        effects:  returns the index of the first vowel in s, or s.length() if s has no vowel

Spec 3  requires: s is not null
        effects:  returns the index of the first vowel in s
        throws:   NoSuchElementException if s has no vowel
```

```quiz
Each implementation scans `s` and returns at the first vowel it meets. They differ only in where they scan from and what happens at the end. Select every true statement.

~~~java
// I1: scans from the start; after the loop:  return s.length();
// I2: scans from the start; after the loop:  throw new NoSuchElementException();
// I3: scans from the END;   after the loop:  return s.length();
~~~
- [x] I1 satisfies Spec 1
- [x] I1 satisfies Spec 2
- [ ] I1 satisfies Spec 3
- [x] I2 satisfies Spec 1
- [ ] I2 satisfies Spec 2
- [x] I2 satisfies Spec 3
- [ ] I3 satisfies Spec 1
- [ ] I3 satisfies Spec 2
> Spec 1 only allows strings with a vowel, and I1 and I2 both return the first one, so both satisfy it. The end of the loop is never reached on those inputs, so what they do there does not matter for Spec 1. For a string with no vowel, I1 returns `s.length()` (what Spec 2 wants), and I2 throws (what Spec 3 wants), so each satisfies one and breaks the other. I3 returns the last vowel. On `"ae"` it returns 1, and every spec wants 0, so I3 satisfies none of them.
```

```quiz
Same three specs. A program was written against one spec. Which replacements are safe? Select all.
- [x] It was written against Spec 1. You give it an implementation of Spec 2.
- [x] It was written against Spec 1. You give it an implementation of Spec 3.
- [ ] It was written against Spec 2. You give it an implementation of Spec 1.
- [ ] It was written against Spec 2. You give it an implementation of Spec 3.
- [ ] It was written against Spec 3. You give it an implementation of Spec 2.
> Spec 2 and Spec 3 each accept more inputs than Spec 1 and promise the same thing on Spec 1's inputs, so both are stronger than Spec 1 and safe to swap in. A Spec 1 implementation may do anything on a string with no vowel, and a Spec 2 client sends those strings and expects `s.length()`, so that swap is not safe. Spec 2 and Spec 3 are not comparable: on `"xyz"` one returns 3 and the other throws, so neither can replace the other.
```

## 10. Watch out: a checked exception changes the signature

In the splitString table, D beats C only "if the exception is unchecked". Here is why.

```text
Spec P  requires: id is a known user
        effects:  returns that user's name

Spec Q  effects:  returns that user's name
        throws:   UnknownUserException if id is not a known user
```

On P's inputs, Q promises the same name, and Q accepts more inputs. By the rules, Q is stronger. But if `UnknownUserException` is checked, Q's method is declared `throws UnknownUserException`, and every P client that calls it without a try does not compile anymore. It is not a drop-in replacement.

```quiz
In the P and Q specs above, is Q stronger than P?
- [x] Yes, if `UnknownUserException` is unchecked
- [ ] Yes, always
- [ ] No. Q can throw, so it promises less.
- [ ] Not comparable, because their postconditions are different
> For P's inputs (known ids), Q never throws and returns the same name. Its precondition is weaker. That makes Q stronger, as long as the exception does not change how clients must be written. A checked exception does: the compiler forces P's clients to add a catch. "Q can throw" is not a weakness, because it only throws on inputs P never allowed. And you only compare postconditions on the stricter spec's inputs, where these two agree.
```

Stronger is not always better. Every extra promise is something you can never change later, and more inputs mean more work for the implementer. A good spec promises what clients need and leaves the rest open.

## Recap

- Statement P is stronger than Q if every value allowed by P is allowed by Q.
- Spec S2 is stronger than S1 if S2's precondition is weaker or equal, and on S1's inputs, S2's postcondition is stronger or equal. Asks less, promises more.
- A stronger spec can always replace a weaker one. Some pairs are not comparable.
- Compare postconditions only on the stricter spec's inputs.
- Underdetermined specs allow several answers. Tests for them must accept all of them.
- Write specs declaratively: describe the result, not the steps.
- Adding a checked exception changes the method signature, so it is not a drop-in replacement.

## Your turn

`IndexSpecs.java` gives three specs for `find(a, x)`, a lot like the opening example. Write three methods:

- one that satisfies Spec B,
- one that satisfies Spec C,
- one that satisfies Spec A but neither B nor C.

The last one is the interesting one. A allows several answers and says nothing about a missing `x`. Use that freedom.

Before you start, answer for yourself: which pairs of these specs are comparable, and can any method satisfy both B and C?

```exercise
title: Satisfy one spec, break another
file: src/main/java/practice/specs/IndexSpecs.java
smoke: practice.specs.IndexSpecsSmokeTest
grade: practice.specs.IndexSpecsGradeTest
solution: solutions/IndexSpecs.java
```

After this one passes, test yourself on the **Module 1 practice** page.
