# Official questions: Part 1

Every official question for Part 1 (specifications, exceptions, testing; Quiz 1 and PrairieLearn PR1) in one place, in the course's own wording with an explanation after each. It covers PR1.1 to PR1.4, the Reading 2 questions (CN2.1 to CN2.6), Lab 1 (LB1.1 to LB1.3), Lab 2 and Lab 3 conceptual questions, and the Lab 2 and Lab 3 programming tasks. Nothing is taught here: it is drill. Do the sections in any order.

On the quiz you get 10 grading attempts per programming question, so debug with the smoke tests first and grade last.


## PR1.1: comparing three specs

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
From PR1.1, part 1. Which implementation satisfies which specification? Select every statement that is true.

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

From PR1.1, part 2: Safe replacements.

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

## PR1.2: a checked exception inside a search

These three questions use one piece of code. From PR1.2: "You are given one method. Only its declaration is shown; its body does not matter here. Assume that `UnsortedException` is a checked exception." A second method, `search`, uses it before searching.

```java
/** @throws UnsortedException if data is not sorted in ascending order */
static void checkSorted(int[] data) throws UnsortedException;

/**
 * requires: data is not null, and data is sorted in ascending order
 * effects:  returns the index of x in data, or -1 if x does not occur in data
 */
static int search(int[] data, int x) {
    try {
        checkSorted(data);
    } catch (UnsortedException e) {
        return -1;
    }

    int low = 0;
    int high = data.length - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (data[mid] == x) {
            return mid;
        } else if (data[mid] < x) {
            low = mid + 1;
        } else {
            high = mid - 1;
        }
    }
    return -1;
}
```

```quiz
From PR1.2, part 1. `search` has no `throws` clause. Does it compile?

- [ ] No — `search` calls a method that throws a checked exception, so it must declare it too. :: That is only true if the exception can escape. Here the `catch` block handles it, so nothing escapes.
- [x] Yes — `UnsortedException` is caught inside `search`, so it never escapes and nothing needs declaring.
- [ ] No — a `catch` block may not return a value. :: A `catch` block may return, like any other block.
- [ ] Yes, but only because the precondition guarantees that `checkSorted` never throws. :: The compiler does not read preconditions. It compiles because the exception is caught.

> The compiler's rule is only about whether a checked exception can escape the method. A `catch` for it means it cannot, so no `throws` is needed. Preconditions are not part of that check.
```

```quiz
From PR1.2, part 2. Suppose the `try` and `catch` were deleted, leaving `checkSorted(data);` as the first statement of `search`. What would have to change?

- [ ] Nothing. `UnsortedException` is thrown by `checkSorted`, not by `search`. :: A method that calls something that can throw a checked exception is affected too: the exception travels through it.
- [ ] `search` would have to declare `throws UnsortedException`, but its callers would be unaffected, since they do not call `checkSorted` themselves. :: Declaring spreads. Every caller of `search` must now also catch or declare it.
- [x] `search` would have to declare `throws UnsortedException` — and then every caller of `search` would have to catch or declare it too, even though the precondition already promises a sorted array.
- [ ] Nothing would compile: a checked exception must be caught, and may not be passed on with `throws`. :: Passing it on with `throws` is exactly the second legal way to handle it.

> A checked exception that escapes a method must be declared, and then it is a problem for every caller. Here that is a lot of extra code to handle a failure the precondition says cannot happen.
```

```quiz
From PR1.2, part 3. Should `search` check that `data` is sorted at all?

- [ ] Yes — an implementation is obliged to detect violations of its own precondition. :: The opposite: when a precondition is broken, the spec promises nothing, so the implementation is not obliged to check.
- [ ] No — a method may never throw an exception unless its specification says that it does. :: Methods may throw in many ways. The reason not to check here is different.
- [ ] Yes — checking is the only way this method can avoid returning a wrong answer on an unsorted array. :: On an unsorted array the spec allows any answer, so a "wrong" answer would not break the spec.
- [x] No — verifying that `data` is sorted examines every element, which costs more than the search it is protecting.

> Binary search looks at about log n elements. Checking that the array is sorted looks at all n. A precondition exists exactly so that the caller takes responsibility and the method does not pay for the check.
```

## PR1.3: write tests for `meanOfPositive`

This is the style of question that appears on the quizzes. You write test cases from the spec alone, and they are run on a correct version and on four broken ones.

```code
title: From PR1.3: test meanOfPositive
hint: Press Check and read which bugs were missed. Each bug name says what kind of input shows it.
hint: Zero is not positive, and a mean need not be a whole number. Think about an array with no positive values at all, and about very large values that add up past the limit of an `int`.
hint: Try `{0, 4}` (zero must not count), `{1, 2, 4}` (the mean is 2.3333), `{}` and `{-3, 0}` (nothing is positive), and an array holding `Integer.MAX_VALUE` twice.
**From PR1.3.** `meanOfPositive(a)` returns the mean of the positive values in `a`. A value is positive when it is 1 or more, so zero does not count. If `a` contains no positive values at all, because it is empty or because every value is zero or negative, the method returns -1.

~~~java
/**
 * requires: a is not null
 * @return the mean of the positive values in a,
 *         or -1 if a contains no positive values
 */
double meanOfPositive(int[] a)
~~~

For example, `meanOfPositive({2, 3, 7})` is `4.0`, and `meanOfPositive({5})` is `5.0`.

You have not seen the implementation, and you will not see it. Write test cases from the specification alone. They run against the correct implementation and against four incorrect ones. A test earns nothing unless it is valid: its input must respect the precondition, and its expected result must be the one the specification requires. An invalid test is ignored. There is room for 6 tests. The values are Java `int`s, so they run from `-2147483648` to `2147483647` (`Integer.MIN_VALUE` and `Integer.MAX_VALUE`). The method returns a `double`, so the check accepts an expected value within a relative tolerance of `1e-3`.

Write `static Object[][] tests()` that returns one row per test: the array, then the expected result. A row looks like `new Object[]{new int[]{2, 3, 7}, 4.0}`. Write the expected result as a decimal, such as `-1.0`.

~~~starter
static Object[][] tests() {
    return new Object[][]{
        // new Object[]{new int[]{...}, expected}
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
Object[][] rows = tests();
ToDoubleFunction<int[]> truth = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) sum / count;
};
ToDoubleFunction<int[]> countsZero = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 0) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) sum / count;
};
ToDoubleFunction<int[]> wholeNumberMean = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) (sum / count);
};
ToDoubleFunction<int[]> returnsZeroWhenNone = v -> {
    long sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? 0.0 : (double) sum / count;
};
ToDoubleFunction<int[]> intOverflow = v -> {
    int sum = 0; int count = 0;
    for (int x : v) if (x >= 1) { sum += x; count++; }
    return count == 0 ? -1.0 : (double) sum / count;
};
BiPredicate<Double, Double> close = (got, want) -> Math.abs(got - want) <= 1e-3 * Math.abs(want);
List<String> bad = new ArrayList<>();
List<Object[]> good = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    Object[] r = rows[i];
    if (r.length == 2 && r[0] == null) {
        bad.add("row " + (i + 1) + ": breaks the precondition, a is not null");
        continue;
    }
    if (r.length != 2 || !(r[0] instanceof int[]) || !(r[1] instanceof Number)) {
        bad.add("row " + (i + 1) + " must be new Object[]{ an int array, a number }");
        continue;
    }
    double want = truth.applyAsDouble((int[]) r[0]);
    double given = ((Number) r[1]).doubleValue();
    if (!close.test(given, want)) bad.add("row " + (i + 1) + " " + Arrays.toString((int[]) r[0]) + ": the spec says " + want + ", not " + given);
    else good.add(r);
}
Check.check("rows in use (at most 6)", "6 or fewer", () -> rows.length <= 6 ? "6 or fewer" : rows.length + " rows");
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
Check.check("bug 'zero counts as positive'", "caught", () -> good.stream().anyMatch(r -> !close.test(countsZero.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
Check.check("bug 'the mean is rounded down to a whole number'", "caught", () -> good.stream().anyMatch(r -> !close.test(wholeNumberMean.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
Check.check("bug 'no positive values gives 0, not -1'", "caught", () -> good.stream().anyMatch(r -> !close.test(returnsZeroWhenNone.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
Check.check("bug 'very large values overflow'", "caught", () -> good.stream().anyMatch(r -> !close.test(intOverflow.applyAsDouble((int[]) r[0]), ((Number) r[1]).doubleValue())) ? "caught" : "missed");
~~~
~~~solution
static Object[][] tests() {
    return new Object[][]{
        new Object[]{new int[]{0, 4}, 4.0},
        new Object[]{new int[]{1, 2, 4}, 2.3333333},
        new Object[]{new int[]{}, -1.0},
        new Object[]{new int[]{-3, 0}, -1.0},
        new Object[]{new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, 2147483647.0}
    };
}
~~~
```

## PR1.4: the DNA datatype (Lab 2)

This is the PR1.4 workspace question and the Lab 2 programming exercise in one. A `DNA` object wraps a nucleotide sequence given as a `String`. The nucleotides are the characters `A`, `C`, `G` and `T`. Any other character is **junk**: it stays in the sequence, but is ignored when the sequence is split into codons. A **codon** is a group of three consecutive nucleotides, with junk skipped. `"ACGT-!BAG"` contains two codons: `"ACG"` and `"TAG"`.

Complete the six TODOs in `DNA.java`. The first three are PR1.4. The last three are the other Lab 2 methods: `totalMass`, `isProtein` and `mutateCodon`. Do not change any method signature. The worked examples are in the javadoc of each method.

The lab left a few details open; the javadoc fixes them, and the grading tests check them. Only upper case `A`, `C`, `G`, `T` are nucleotides, so lower case letters are junk. In `isProtein`, junk counts toward the total mass (100.000 u each), C and G must be at least 30% of the unrounded mass, and there must be at least five codons. In `mutateCodon`, if either codon is not exactly three of `A`, `C`, `G`, `T` (or is `null`), nothing changes at all, junk included; otherwise the junk is removed even if the codon never occurs.

```exercise
title: DNA: constructor, counts, codons, mass, protein, mutation
file: src/main/java/practice/exam/DNA.java
smoke: practice.exam.DNASmokeTest
grade: practice.exam.DNAGradeTest
solution: solutions/exam/DNA.java
```

On the quiz: 10 grading attempts, so debug with the smoke tests first.

## Reading 2 (CN2.1 to CN2.5): specifications

#### From CN2.1

```quiz
If we define a class in Java named `XYZ` then the constructor for that class will also have the name `XYZ`.

- [x] True
- [ ] False :: A constructor is declared with the same name as its class and has no return type, so `XYZ(...)` is the constructor of `XYZ`.

> A constructor always carries the class name. That is how Java tells a constructor from an ordinary method.
```

#### From CN2.2

```quiz
What is the postcondition after the following code segment is executed if the precondition is `a > 10 and 0 <= b < 20`? (`a` and `b` are `int`s.)

~~~java
if (a < 10) {
    b = b - 5;
    a = a - 5;
} else {
    b = b + 10;
    a = a + 10;
}
~~~

Select the best option from the following choices. The best option is that postcondition that provides us with the most specific information about the state of the program after the provided code segment has been executed.

- [ ] `a > 20` :: True, but it says nothing about `b`. Another option tells you more.
- [ ] `b > 10` :: `b` can be `0` before, and `0 + 10 = 10`, which is not greater than `10`. It also says nothing about `a`.
- [ ] `b > 10 and a > 20` :: `b` can be `0` before, and `0 + 10 = 10`, which is not greater than `10`.
- [ ] `b < 30 and a > 10` :: True, but weaker than another option about `a`.
- [x] `a > 20 and 10 <= b < 30`

> The precondition says `a > 10`, so `a < 10` is false and only the `else` part runs. Then `a` becomes `a + 10`, which is more than `20`, and `b` becomes `b + 10`, which is between `10` and `29`. The best postcondition keeps both facts.
```

```quiz
What is the strongest precondition that will result in a postcondition of `a > 10 and b > 10 and c > 0` after the following code segment is executed? (All the variables are of type `int`.)

~~~java
if (a < 10) {
    b = b + 5;
    a = a + 5;
} else {
    b = b + 10;
    a = a + 10;
}
~~~

Select the best option from the following choices. The best option is that precondition that provides us with the most general information about the state of the program before the provided code segment has been executed.

(Here "most general" means the one that allows the most inputs, which is usually called the **weakest** precondition. Pick the option that allows the most inputs while never allowing one that fails.)

- [ ] `b > 0` :: This ignores `a` and `c`. With `a = 0`, the first branch gives `a = 5`, which is not greater than `10`.
- [ ] `a >= 10 and b > 0 and c > 0` :: Safe, but it leaves out the `a < 10` cases that work, such as `a = 8` with `b = 6`.
- [x] `((6 < a < 10 and b > 5) or (a >= 10 and b > 0)) and (c > 0)`
- [ ] `a > 10` :: This says nothing about `b` or `c`. With `a = 11` and `b = -20`, `b` ends at `-10`.
- [ ] `a > 10 and b > 0 and c > 0` :: This is safe but rules out cases that also work, such as `a = 10`, or `a = 8` with `b = 6`.

> Work backwards through each branch. If `a < 10`, then `a + 5 > 10` needs `a >= 6` (the official option writes `6 < a`, which leaves out `a = 6` even though `6 + 5 = 11` works; it is still the best of the options), and `b + 5 > 10` needs `b > 5`. If `a >= 10`, then `a + 10 > 10` always holds, and `b + 10 > 10` needs `b > 0`. `c` is not changed, so it must already be positive. The answer joins the two cases.
```

#### From CN2.3

```quiz
Suppose you implement a method to check if a number is prime or not. You state, as a precondition, that anyone using this method can only provide arguments that are greater than or equal to `11`. I should be able to call your method with an input argument of `5` because `5` is prime.

- [ ] True :: The precondition decides what is allowed. `5` is below `11`, so the client breaks the contract, whatever the number is.
- [x] False

> A precondition is a rule about the call, not about whether the answer would be correct. A client who breaks it gets no promise, even for a number that would have worked.
```

```quiz
You have been asked to implement a method that computes the area of a triangle. Instead of writing a clear specification for this method, you publish the source code for this method. This is problematic because ... Select all possible options that apply.

- [ ] Your method incorrectly assumes the triangle is always right-angled. :: Nothing in the question says that. Publishing code is not the same as the code being wrong.
- [x] You cannot easily change your implementation because users may depend on how your implementation works.
- [x] The person using your method has to understand how the area of a triangle should be computed.
- [ ] You cannot change the method to compute the area of a square. :: You can write a new method. The problem is about depending on the code, not about triangles.

> Source code mixes what the method promises with how it happens to work. A client who reads the code has to work out the area formula themselves, and may start to rely on details you wanted to keep free to change. A spec keeps only the promise.
```

#### From CN2.4

```quiz
We have implemented a method to compute the product of two `int`s as follows:

~~~java
// effects: computes and returns the product a * b
int product(int a, int b) {
    int prod = 0;
    while (a != 0) {
        prod += b;
        a--;
    }
    return prod;
}
~~~

Select the statements from the following list that are true.

- [x] This method would be correct if `a >= 0` was a precondition.
- [ ] This method requires `a >= 0 and b >= 0` as a precondition. :: `b` can be negative. For `a = 3` and `b = -2` the loop adds `-2` three times and gives `-6`, which is right.
- [ ] This method will always terminate. :: Try `a = -1`. `a--` makes it `-2`, then `-3`: it moves away from `0`, so in ordinary arithmetic the loop never stops.
- [x] This method, as is, is incorrect.

> The loop counts `a` down to `0`, adding `b` each time. That works when `a` starts at `0` or more. For a negative `a`, `a--` moves `a` away from `0`, so in ordinary arithmetic the loop never ends. The spec has no precondition, so negative `a` is allowed, and the method does not satisfy it. (A side note: in real Java, `a` would overflow, wrapping round from the smallest `int` to the largest, and the loop would stop after about 4 billion steps. The question means ordinary arithmetic; a multiply that takes billions of steps is not one anyone would accept.)
```

```quiz
Is the following statement legal (would it compile) in Java?

~~~java
int x = null;
~~~

- [ ] Yes, this statement will compile. :: `int` is a primitive type and has no `null` value. An `Integer` could hold `null`, but not an `int`.
- [x] No, this statement will not compile.

> `null` means "no object". A primitive `int` always holds a number, so Java rejects this line before running.
```

```quiz
Is this a valid specification?

~~~java
// requires: x is an int
// effects:  computes the square of x in a variable c and returns the int c
int sqr(int x) {
    int c = x * x;
    return c;
}
~~~

Which of the following statements are true? Select all possible options that apply.

- [x] The specification does not have to say that `x` is an `int`.
- [ ] The specification should state that an `int` is being returned. :: The signature already says the method returns an `int`. A spec does not repeat types.
- [ ] The specification need not state that the square of `x` is returned because that is evident from the method name. :: Names are not specs. The spec has to say what is returned.
- [x] The specification should not refer to `c` because that is a local variable and is specific to the implementation.

> The signature already gives the types, so the spec does not repeat them. A spec talks about parameters and results, never local variables or private fields. The reader cannot see them, and the implementer must be free to change them.
```

#### From CN2.5

```quiz
Consider the specification for method `squareRoot`:

~~~java
/**
 * Returns the square root of a floating-point number.
 * The tolerable error is epsilon = 0.001.
 * @param x: x must be at least 0.
 * @return a double y such that y*y is x +/- epsilon.
 */
public static double squareRoot(double x)
~~~

Is this specification deterministic? (Answer with true/false.)

- [ ] True :: Deterministic means exactly one answer per input. Many `y` values have `y*y` within `0.001` of `x`.
- [x] False

> Because of the allowed error, several different answers are correct for the same `x`. The spec is underdetermined, so two correct implementations may return different numbers.
```

```quiz
A method/procedure is **total** if its behaviour is specified for all legal inputs; otherwise it is a **partial** procedure. The specification of a partial procedure should always include a ( ... ). Select one of the following choices:

- [x] precondition
- [ ] postcondition :: Every spec has a postcondition, partial or not.
- [ ] frame condition :: The frame condition says what may be changed. It does not narrow the inputs.

> A partial method gives no promise for some inputs. The precondition is where the spec says which ones.
```

```quiz
Suppose you have two correct implementations, `I1` and `I2`, of the same specification. A correct test written with `I1` in mind ______ pass when run on `I2`. Fill in the blank with one of these three phrases: (i) should, (ii) might, (iii) should not.

- [x] should
- [ ] might :: A correct test checks only what the spec promises, and `I2` keeps that promise.
- [ ] should not :: That would mean a correct test can fail a correct implementation.

> A correct test only checks what the spec requires. If it fails on a second correct implementation, it was checking something the spec never promised, such as one particular answer from an underdetermined spec.
```

```quiz
Suppose you are asked to implement a method `getTotalCost()` as part of the `ShoppingCart` datatype (class) to compute the total cost of all items in a `ShoppingCart`. `ShoppingCart` is a datatype that uses a private `List<Item> items` to maintain the items in the cart.

You are given the following specification for `getTotalCost()`:

~~~java
/**
 * Compute the total cost of items in the shopping cart
 * @return the total cost of items in the `List` `items`
 *         after computing the sum of individual item costs
 */
public double getTotalCost()
~~~

Which of the following statements are true? Select all possible options that apply.

- [x] The specification need not mention that the `ShoppingCart` is not `null`.
- [x] The specification should not mention the `List` `items`, which is private to `ShoppingCart`.
- [ ] The specification should indicate that a `double` value is returned. :: The signature already says `double`. A spec does not repeat types.
- [x] The specification should not mention that the sum has to be computed.
- [ ] The method should throw a checked exception if the shopping cart is empty. :: An empty cart has a total of `0`. No exception is needed.

> The object a method is called on is never `null` (calling on `null` fails before the method runs), so the spec need not say so. The client sees the cart, not its private fields, and needs to know what comes back, not how it is computed. The return type is in the signature. An empty cart is a normal case with a normal answer.
```

## Reading 2 (CN2.6): which spec is stronger

#### From CN2.6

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

From CN2.6. We would like to implement a method splitString that has functionality that looks like this:

```text
splitString("alice,bob,chloe", ",") → [ "alice", "bob", "chloe" ]
splitString("Boston to London to Sochi", " to ") → [ "Boston", "London", "Sochi" ]
splitString("bandana", "nda") → [ "ba", "na" ]
```

An skeleton for the method's specification would look like this:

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
Which of the following claims are true? Select all possible options that apply.

- [x] B is stronger than C
- [ ] A is weaker than C :: C's precondition is stronger than A's (it also demands `text` contains `delim`), so C cannot be stronger. But on C's inputs, C promises more (no piece contains `delim`), so A is not stronger either. Not comparable.
- [ ] A is stronger than B :: Same precondition, and B promises one more thing about the pieces. B is stronger.
- [ ] C and D are definitely not comparable :: On C's inputs (text contains `delim`), D never throws and promises the same pieces. D also accepts more inputs. So D is stronger, as long as `NoSplitsException` is unchecked.

> B vs C: B accepts more (text without `delim`) and promises the same on C's inputs, so B is stronger. A and C are not comparable: C wins on the postcondition, A wins on the precondition. C and D are comparable: compare postconditions only on the stricter spec's inputs, and D is stronger.
```

## Lab 1 (LB1.1 to LB1.3)

### From Lab 1 (LB1.1): Wireless signal strength

Tutorial 1 solves this problem in four steps. Use the same four for any problem:

1. **Modelling:** decide how to store the real-world quantities. Which types? Which arrays?
2. **Algorithm design:** work out the steps in plain words, with no Java yet.
3. **Programming:** write the steps in Java.
4. **Testing:** run the examples and check that the answers are right. (Tutorial 1 calls this step "Testing & Verification".)

```quiz
You turn the three examples in a problem statement into checks and run them against your method. Which of the four steps is this?

- [ ] Modelling :: Modelling is choosing how to store the data, before anything is written.
- [ ] Algorithm design :: Algorithm design is working out the steps. No code exists yet at that point.
- [ ] Programming :: Programming is writing the code. Here the code is already written.
- [x] Testing

> Testing means running the code on examples with known answers. If an example fails, you go back to find out which of the earlier three steps had the mistake.
```

Here is the problem in the lab's own words. The page cannot show maths symbols, so the lab's formula (a sum written with the Σ sign) is written out term by term.

> **Wireless Signal Strength**
>
> The strength of a wireless channel is measured in decibels, and the strength changes as the distance between the transmitter and the receiver increases. There are several different models for the signal strength of a channel but we will use one of the simplest models. If the initial signal strength is s decibels and the distance between the transmitter is d metres then the received signal strength is:
>
> `r = s * (a1 * d^x1 + a2 * d^x2 + ... + an * d^xn)`
>
> One can represent the model using an array coefficients (coefficients of the polynomial in the model) and an array exponents (exponents of the polynomial). The lengths of coefficients and exponents will be the same. Given s, coefficients, exponents and d, implement a method that computes r. For this exercise, you may assume that all inputs used for testing will be valid (e.g., no null inputs will be used).
>
> Examples
>
> - s = 10, a = {5, 4}, x = {-1, 0}, d = 10: r = 45.
> - s = 100, a = {100}, x = {-2}, d = 13: r = 59.1715976331361.
> - s = 5, a = {-1, 20}, x = {1, 0}, d = 25: r = -25.0 (some models are not realistic!).

In plain words: `d^x` means `d` to the power `x`, which is `Math.pow(d, x)` in Java. The `a` numbers are the **coefficients** and the `x` numbers are the **exponents**. They come in pairs: `coefficients[i]` goes with `exponents[i]`. So the two arrays are **parallel arrays**: two arrays of the same length where the same index belongs together.

The first example by hand. A negative exponent means "one over": `10^-1` is `1 / 10`.

```text
term 0:  5 * 10^-1  =  5 * 0.1  =  0.5
term 1:  4 * 10^0   =  4 * 1    =  4
sum = 4.5, so r = 10 * 4.5 = 45
```

The four steps for this problem:

- **Modelling:** `s` and `d` are `double`s. The coefficients and exponents are two `double[]` arrays, kept index by index. Tutorial 1 calls both of these modelling choices.
- **Algorithm design:** start a sum at `0`. For each position `i`, add `coefficients[i]` times `d` to the power `exponents[i]`. At the end, multiply the sum by `s`.
- **Programming:** one index loop over the two parallel arrays, adding to a running total.
- **Testing:** the three examples are among the checks.

```code
title: Wireless signal strength
hint: Start with `double sum = 0;`. You need an index loop, because `coefficients[i]` and `exponents[i]` are used together.
hint: One term is `coefficients[i] * Math.pow(d, exponents[i])`. Add it to `sum` with `+=`.
hint: After the loop, `return s * sum;`. With empty arrays the loop never runs, so the answer is `0`.
From Lab 1 (LB1.1). Write `static double rss(double s, double[] coefficients, double[] exponents, double d)` that returns the received signal strength `r` from the problem above.

The checks run the three examples, an empty model, and one more. A `double` stores some decimals only roughly (`0.1 + 0.2` prints `0.30000000000000004`), so the checks round your answer to 6 decimal places before comparing.

~~~starter
static double rss(double s, double[] coefficients, double[] exponents, double d) {
    return 0;
}
~~~
~~~check
Check.check("rss(10, {5, 4}, {-1, 0}, 10), to 6 places", 45.0, () -> Math.round(rss(10, new double[]{5, 4}, new double[]{-1, 0}, 10) * 1e6) / 1e6);
Check.check("rss(100, {100}, {-2}, 13), to 6 places", 59.171598, () -> Math.round(rss(100, new double[]{100}, new double[]{-2}, 13) * 1e6) / 1e6);
Check.check("rss(5, {-1, 20}, {1, 0}, 25), to 6 places", -25.0, () -> Math.round(rss(5, new double[]{-1, 20}, new double[]{1, 0}, 25) * 1e6) / 1e6);
Check.check("rss(2, {}, {}, 7)", 0.0, () -> rss(2, new double[]{}, new double[]{}, 7));
Check.check("rss(3, {1, 1, 1}, {0, 1, 2}, 2), to 6 places", 21.0, () -> Math.round(rss(3, new double[]{1, 1, 1}, new double[]{0, 1, 2}, 2) * 1e6) / 1e6);
~~~
~~~solution
static double rss(double s, double[] coefficients, double[] exponents, double d) {
    double sum = 0;
    for (int i = 0; i < coefficients.length; i++) {
        sum += coefficients[i] * Math.pow(d, exponents[i]);
    }
    return s * sum;
}
~~~
```

### From Lab 1 (LB1.3): String chopping

Lab 1's String Chopping problem starts like this, in the lab's own words:

> For a String s, we can refer the first third of a s as its head, the last third of it as its tail and the remaining characters as its middle.
>
> If l is the length of a String, then let t = ceiling(l/3) represent the length of the head and tail. The ceiling of a non-integer value x is the smallest integer c such that c >= x. ceiling(4.3) is 5. ceiling(5) is 5.
>
> For the String "marathon", the head is "mar", the middle is "at", and the tail is "hon".
>
> One can chop a string by removing its head, middle or tail. Chopping off the head of "marathon" gives us the String "athon". Chopping off the tail of "marathon" gives us the String "marat", and chopping the middle gives us "marhon".
>
> We will use h or H to denote chopping off the head of a string, t or T for chopping off the tail, and m or M for chopping off the middle.
>
> We can dice "marathon" to the single character t using the chop sequence "THHH", which represents the following sequence of chops: "marathon" -> "marat" -> "rat" -> "at" -> 't'.

In plain words: the **ceiling** of a number is that number rounded up to a whole number, the job `Math.ceil` does. `t` is the length of the head and also of the tail. For `"marathon"`, `l` is 8. In ordinary maths 8 / 3 is about 2.67, and rounded up that is 3, so `t` is 3. A **chop sequence** is a string of chop letters, done one after another from left to right.

The lab's end goal is to find, for each letter of the alphabet, a chop sequence that turns a string into just that letter. That needs a search, so it comes back in Module 3, Recursion and streams. Here you write the three building blocks: the head length, one chop, and a whole chop sequence.

First, the head length. In Java, `8 / 3` is int division, which drops the fraction and gives `2`, not `3`. The fix: divide by a `double` so the fraction stays, round up with `Math.ceil`, then cast back to `int`.

```java
(int) Math.ceil(7 / 2.0)    // 4: 7 / 2.0 is 3.5, ceil makes it 4.0, the cast makes it 4
```

```code
title: Head length
hint: `s.length() / 3` is int division, so it drops the fraction. For `"marathon"` it is `8 / 3`, which is `2`. You want `3`.
hint: Divide by `3.0` instead, so the fraction stays. Then round up with `Math.ceil`, as in the example above.
hint: `Math.ceil` gives back a `double`, so cast it to `int`: `return (int) Math.ceil(s.length() / 3.0);`
From Lab 1 (LB1.3). Write `static int headLength(String s)` that returns `t`: the length of `s` divided by 3, rounded up.

For example, `headLength("marathon")` is `3`, `headLength("abc")` is `1` and `headLength("abcd")` is `2`.

~~~starter
static int headLength(String s) {
    return s.length() / 3;
}
~~~
~~~check
Check.check("headLength(\"marathon\")", 3, () -> headLength("marathon"));
Check.check("headLength(\"abc\")", 1, () -> headLength("abc"));
Check.check("headLength(\"abcd\")", 2, () -> headLength("abcd"));
Check.check("headLength(\"x\")", 1, () -> headLength("x"));
Check.check("headLength(\"\")", 0, () -> headLength(""));
Check.check("headLength(\"abcdefghi\")", 3, () -> headLength("abcdefghi"));
~~~
~~~solution
static int headLength(String s) {
    return (int) Math.ceil(s.length() / 3.0);
}
~~~
```

Now one chop. Chopping one part keeps the other two, and `substring` cuts out each part. For `"marathon"`, `l` is 8 and `t` is 3, so the tail starts at index `l - t`, which is 5:

```java
String s = "marathon";
s.substring(0, 3)    // "mar"     the head: the first t characters
s.substring(3, 5)    // "at"      the middle: from index t up to index l - t
s.substring(5)       // "hon"     the tail: from index l - t to the end
s.substring(3)       // "athon"   middle and tail: what is left after chopping the head
```

`op` is a `char`, so compare it with `==`, as in `op == 'h'`. That is right for a `char`, because a `char` is a primitive (a small number). The "use `.equals`" rule is only for strings and other objects.

`chop` needs `t`, so it calls `headLength`. The editor starts with a **stub** for `headLength`: a placeholder that only returns `0`. Paste your own `headLength` from the last problem over it.

```code
title: Chop once
hint: Paste your `headLength` over the stub first. With the stub, `t` is always `0`, so nothing gets chopped. Then start `chop` with `int t = headLength(s);` and `int l = s.length();`.
hint: Chopping the head leaves `s.substring(t)`. Chopping the tail leaves `s.substring(0, l - t)`.
hint: Chopping the middle joins the head and the tail: `s.substring(0, t) + s.substring(l - t)`. Choose with `if (op == 'h' || op == 'H')`, then `else if` for the tail, then `else` for the middle.
From Lab 1 (LB1.3). Write `static String chop(String s, char op)` that returns `s` with one part removed: `op` is `'h'` or `'H'` to remove the head, `'t'` or `'T'` for the tail, and `'m'` or `'M'` for the middle. Assume `s` has at least 2 characters (so the head and the tail never overlap) and `op` is one of those six letters.

For example, `chop("marathon", 'h')` is `"athon"`, `chop("marathon", 't')` is `"marat"` and `chop("marathon", 'm')` is `"marhon"`.

~~~starter
static int headLength(String s) {
    return 0; // stub: paste your headLength from the last problem over this method
}

static String chop(String s, char op) {
    return s;
}
~~~
~~~check
Check.check("chop(\"marathon\", 'h')", "athon", () -> chop("marathon", 'h'));
Check.check("chop(\"marathon\", 't')", "marat", () -> chop("marathon", 't'));
Check.check("chop(\"marathon\", 'm')", "marhon", () -> chop("marathon", 'm'));
Check.check("chop(\"marathon\", 'H')", "athon", () -> chop("marathon", 'H'));
Check.check("chop(\"marathon\", 'T')", "marat", () -> chop("marathon", 'T'));
Check.check("chop(\"marathon\", 'M')", "marhon", () -> chop("marathon", 'M'));
Check.check("chop(\"ab\", 'h')", "b", () -> chop("ab", 'h'));
Check.check("chop(\"ab\", 'm')", "ab", () -> chop("ab", 'm'));
Check.check("chop(\"abcde\", 'm')", "abde", () -> chop("abcde", 'm'));
~~~
~~~solution
static int headLength(String s) {
    return (int) Math.ceil(s.length() / 3.0);
}

static String chop(String s, char op) {
    int t = headLength(s);
    int l = s.length();
    if (op == 'h' || op == 'H') {
        return s.substring(t);
    } else if (op == 't' || op == 'T') {
        return s.substring(0, l - t);
    } else {
        return s.substring(0, t) + s.substring(l - t);
    }
}
~~~
```

Last, a whole chop sequence. Take the letters of the sequence one at a time, left to right, and chop with each. Here is `"THHH"` on `"marathon"`:

```text
"marathon" -T-> "marat" -H-> "rat" -H-> "at" -H-> "t"
```

This is the running-total pattern, with a `String` instead of a number. Keep a variable that starts as `s`. On each pass, replace it with the chopped version, the way `total += x` replaces the total.

```code
title: Apply a chop sequence
hint: Paste your `headLength` and `chop` over the stubs first. With the stubs, nothing gets chopped. Then make a `String current` that starts as `s`.
hint: Loop `i` over the positions of `sequence`. On each pass: `current = chop(current, sequence.charAt(i));`.
hint: Return `current` after the loop. For an empty sequence the loop never runs, so you get `s` back.
From Lab 1 (LB1.3). Write `static String applyChops(String s, String sequence)` that applies each chop in `sequence` to `s`, from left to right, and returns the result. Assume no chop is ever applied to a string shorter than 2 characters. Paste your own `headLength` and `chop` over the two stubs first.

For example, `applyChops("marathon", "THHH")` is `"t"`, and `applyChops("marathon", "")` is `"marathon"`.

~~~starter
static int headLength(String s) {
    return 0; // stub: paste your headLength over this method
}

static String chop(String s, char op) {
    return s; // stub: paste your chop over this method
}

static String applyChops(String s, String sequence) {
    return "";
}
~~~
~~~check
Check.check("applyChops(\"marathon\", \"THHH\")", "t", () -> applyChops("marathon", "THHH"));
Check.check("applyChops(\"marathon\", \"\")", "marathon", () -> applyChops("marathon", ""));
Check.check("applyChops(\"marathon\", \"m\")", "marhon", () -> applyChops("marathon", "m"));
Check.check("applyChops(\"marathon\", \"MT\")", "marh", () -> applyChops("marathon", "MT"));
Check.check("applyChops(\"abcdefghi\", \"HM\")", "dehi", () -> applyChops("abcdefghi", "HM"));
Check.check("applyChops(\"ab\", \"h\")", "b", () -> applyChops("ab", "h"));
~~~
~~~solution
static int headLength(String s) {
    return (int) Math.ceil(s.length() / 3.0);
}

static String chop(String s, char op) {
    int t = headLength(s);
    int l = s.length();
    if (op == 'h' || op == 'H') {
        return s.substring(t);
    } else if (op == 't' || op == 'T') {
        return s.substring(0, l - t);
    } else {
        return s.substring(0, t) + s.substring(l - t);
    }
}

static String applyChops(String s, String sequence) {
    String current = s;
    for (int i = 0; i < sequence.length(); i++) {
        current = chop(current, sequence.charAt(i));
    }
    return current;
}
~~~
```

### From Lab 1 (LB1.2): Addition closure

The lab's problem, in its own words:

> You are given a List of Integers, listInt, and another integer n. We will define closure under addition for listInt to mean that for any two distinct values of i and j, (listInt[i]+listInt[j]) % n is in listInt or k * n + (listInt[i]+listInt[j]) % n (for some int k) is in listInt.
>
> Your goal is to determine if a given List of Integers is closed under addition for some modulus n. You will implement a method, isClosed, that will return true if a List is closed under addition for a given n and false otherwise.

In plain words: look at every pair of **different positions** `i` and `j` in the list (the two values can be equal, as in `[1, 1]`). Add the two values, then take the remainder after dividing by `n`. Call it `r`. The list must contain `r`, or any number `k * n + r` for a whole number `k`. That is the same as "the list contains a value with the same remainder as `r`". If every pair passes, the list is closed.

The trap is a negative remainder. In Java, `-1 % 2` is `-1`, but the value `1` has the same remainder as `-1` in the lab's sense, because `-1 = (-1) * 2 + 1`. `Math.floorMod(x, n)` always gives `0` up to `n - 1`.

Why does `floorMod` settle it? `k * n + r` for a whole number `k` means `r` plus or minus any number of `n`s. With `n = 2` and `r = -1` that is `..., -3, -1, 1, 3, ...`: every odd number. Those are exactly the numbers whose `floorMod(x, 2)` is `1`, the same as `floorMod(-1, 2)`. In general, the list passes for a pair when it contains a value `x` with `Math.floorMod(x, n) == Math.floorMod(sum, n)`. A list with fewer than two values has no pairs, so it is closed.

Example 1 by hand: the list is `[-1, 0, 1]` and `n = 2`.

```text
-1 + 0 = -1   floorMod(-1, 2) = 1.   Is there a value with floorMod 1? yes: -1 (and 1)
-1 + 1 =  0   floorMod(0, 2) = 0.    yes: 0
 0 + 1 =  1   floorMod(1, 2) = 1.    yes
every pair passes, so the answer is true
```

```code
title: Addition closure
hint: You need every pair of positions, so use two loops: `i` from 0, and `j` from `i + 1`.
hint: For each pair, work out the `floorMod` of the sum. Then you need a yes/no answer: does any value of the list have the same `floorMod`? A third loop with a `boolean found` answers it.
hint: If no value matches for some pair, return `false` straight away. If every pair passes, return `true` after the loops.
From Lab 1 (LB1.2). Write `static boolean isClosed(List<Integer> listInt, int n)` as described above. Assume `n > 0`. The checks run all eight examples from the lab; the lab's own note on the first is "(-1 + 0) % 2 = -1; (-1 + 1) % 2 = 0, (0 + 1) % 2 = 1."

~~~starter
import java.util.*;

static boolean isClosed(List<Integer> listInt, int n) {
    return true;
}
~~~
~~~check
import java.util.*;
Check.check("isClosed([-1, 0, 1], 2)", true, () -> isClosed(List.of(-1, 0, 1), 2));
Check.check("isClosed([-2, 3], 4)", false, () -> isClosed(List.of(-2, 3), 4));
Check.check("isClosed([1, 1, 0], 2)", true, () -> isClosed(List.of(1, 1, 0), 2));
Check.check("isClosed([1, 1], 3)", false, () -> isClosed(List.of(1, 1), 3));
Check.check("isClosed([1, 1, 2], 2)", true, () -> isClosed(List.of(1, 1, 2), 2));
Check.check("isClosed([0, 1, 1, 2], 2)", true, () -> isClosed(List.of(0, 1, 1, 2), 2));
Check.check("isClosed([0, 1, 100, 50, 50], 100)", false, () -> isClosed(List.of(0, 1, 100, 50, 50), 100));
Check.check("isClosed([0, 1, 100, 50, 50], 50)", true, () -> isClosed(List.of(0, 1, 100, 50, 50), 50));
~~~
~~~solution
import java.util.*;

static boolean isClosed(List<Integer> listInt, int n) {
    for (int i = 0; i < listInt.size(); i++) {
        for (int j = i + 1; j < listInt.size(); j++) {
            int want = Math.floorMod(listInt.get(i) + listInt.get(j), n);
            boolean found = false;
            for (int x : listInt) {
                if (Math.floorMod(x, n) == want) {
                    found = true;
                }
            }
            if (!found) {
                return false;
            }
        }
    }
    return true;
}
~~~
```

## Lab 2 conceptual questions (LB2.2.1 to LB2.2.3)

### From Lab 2 (LB2.2.1): The package line

This is a true/false question from the lab about the `DNA` class. In the lab, `DNA` is a type for DNA sequences, and the code sits in a package called `dna`.

```quiz
From Lab 2 (LB2.2.1). The first line in your implementation of the DNA class, or more specifically, the first line in the file DNA.java should be `package dna;`. Is the statement above true or false?

- [ ] False :: A file that belongs to a package says so with a `package` line, and that line must come first. `DNA` is meant to live in the package `dna`.
- [x] True

> The `DNA` type is part of the package `dna`. A file says which package it belongs to with `package dna;` as its first line. The folder holding the file must also be named `dna`.
```

### From Lab 2 (LB2.2.2): A private field

In this question, "the representation of the datatype" means the data a type stores to stand for its values. For `DNA`, that is the text of the sequence. Module 2, ADTs and mutability, goes deeper into this idea.

```quiz
From Lab 2 (LB2.2.2). Your definition of the DNA type in Java may look like this:

~~~java
public class DNA {
    private String sequence;
    ... // other things
}
~~~

Which of the following statements are true? Select all possible options that apply.

- [ ] Code that exists outside of the DNA class can access `sequence`. :: `sequence` is `private`, so only code inside `DNA` can use it. Outside code has to go through public methods.
- [x] `sequence` is part of the representation of the DNA datatype.
- [x] `sequence` is called a field of the DNA class or type.

> `sequence` is a field: a variable stored inside each `DNA` object. It holds the data that stands for the object's value, so it is part of the representation. Because it is `private`, code outside the class cannot read or change it.
```

### From Lab 2 (LB2.2.3)

```quiz
From Lab 2 (LB2.2.3). (The Lab 2 requirements say `nucleotideCount` returns `0` for all invalid or junk nucleotides.)

~~~java
/**
 * Obtain a count of the occurrences of a specific nucleotide in the DNA sequence.
 *
 * @param c is a valid nucleotide (one of A, C, G, T).
 * @return the number of times c occurs in the DNA sequence.
 */
public int nucleotideCount(char c)
~~~

Is this a correct specification for the method nucleotideCount?

- [ ] Yes. :: The requirements allow any `char`, but this spec only accepts four.
- [ ] No, because the datatypes for the arguments and the return type are not specified. :: The method signature already gives both types. A spec does not repeat them.
- [x] No, because it adds a precondition that is not necessary.
- [ ] No, because the return value is not correct. :: The `@return` line is fine for valid nucleotides, and the requirements agree.

> The `@param` line is a precondition: `c` must be one of four letters. The requirements say any `char` is fine and junk gives `0`, so the spec asks more of the client than it needs to. It makes the spec weaker than the requirements.
```

## Lab 3 conceptual questions (LB3.2.1 to LB3.2.7)

### From Lab 3 (LB3.2.1)

```quiz
From Lab 3 (LB3.2.1). If a method is declared as `static` in a class, then that method can directly access only those variables or fields of that class that have also been declared as `static`.

- [x] True
- [ ] False :: An instance field belongs to one object. A `static` method is called on the class, with no object, so there is no object whose field it could read.

> A static method is not called on an instance. It runs with no `this`, so it can use only static fields (and its own parameters). To reach an instance field it would need an object handed to it.
```

### From Lab 3 (LB3.2.2)

```quiz
From Lab 3 (LB3.2.2). If a method has no parameters then it will not have a precondition.

- [ ] True :: A method on an object also takes the object itself, as a hidden input. A condition on that object's state is a precondition.
- [x] False

> Even with no explicit parameters, an instance method has the implicit parameter `this`, the object it is called on. A precondition can say something about it, for example "the stack is not empty" for a `pop()` method.
```

### From Lab 3 (LB3.2.3)

```quiz
From Lab 3 (LB3.2.3). The method `isProtein()` (of the Lab 2 `DNA` type) takes an explicit argument?

- [x] No
- [ ] Yes :: Look at the parentheses: they are empty. Nothing is passed in them.

> `isProtein()` has no explicit parameter. But it is called on a particular object, as in `d.isProtein()`, so that `DNA` object is an implicit argument (it is `this` inside the method).
```

### From Lab 3 (LB3.2.4)

```quiz
From Lab 3 (LB3.2.4). If a method is declared as `static` in a class, then that method should access/use the variables or fields of that class that have also been declared as `static`.

- [ ] True :: Nothing forces a static method to touch any field. It can work only from its parameters.
- [x] False

> "Can access" and "should use" are different. A static method such as `Math.max(a, b)` uses no fields at all. It is static because it needs no object, not because it needs static fields.
```

### From Lab 3 (LB3.2.5)

In Lab 3, `DNA` is a class that stores a nucleotide sequence such as `"ACGT"`, and `sequence()` returns that sequence as a `String`. The lab question writes `substr`; Java's real `String` method is `substring`, and it works the same way here.

```quiz
The sequence method returns a (reference) to a String object. Suppose we write the following code:

~~~java
String s = dna1.sequence();
if (s.length() > 5) {
    s = s.substr(0, 3);
}
~~~

This code snippet will alter the String internal to the instance of DNA referred to by dna1.

- [x] No
- [ ] Yes :: `s` and the `DNA`'s field may be aliases, but a `String` cannot be changed, so nothing can alter it through `s`.

> In Java, `String`s are immutable. Even if `sequence` returns the very `String` object that is inside the `DNA`, `s.substr(0, 3)` (really `substring`) builds a **new** `String`, and `s = ...` only moves the variable `s`. The `String` inside the `DNA` is untouched.
```

### From Lab 3 (LB3.2.6)

```quiz
From Lab 3 (LB3.2.6). What does a constructor for the `DNA` type return?

- [ ] A `String` object because DNA is represented by a `String` :: The representation is private. The constructor does not return the field.
- [ ] A reference to a `DNA` object :: Close, but the reference comes from `new`, not from the constructor.
- [ ] A reference to a `String` object because DNA is represented by a `String` :: The representation is private, and the constructor returns nothing.
- [ ] An `int` :: A constructor has no return type at all.
- [ ] A `DNA` object :: The object is made by `new`, not returned by the constructor.
- [x] None of the above

> A constructor, by itself, returns nothing: it has no return type. In `new DNA("ATC")`, the `new` operator allocates the memory and gives back a reference to the new object, and the constructor only sets up its state.
```

### From Lab 3 (LB3.2.7)

```quiz
From Lab 3 (LB3.2.7). (`totalMass()` returns the total mass of the `DNA` sequence and has no parameters.) The `totalMass()` method needs a precondition.

- [ ] Yes :: A precondition belongs where a call could go wrong. Every `DNA` object has a total mass, whatever its sequence.
- [x] No

> A method with no parameters can have a precondition about its object, but it only needs one if some objects would make the method fail. Here every `DNA` object has a total mass, so there is nothing to require.
```


## Lab 3 programming: cut and splice

From Lab 3. This builds on the DNA type. A `DnaSplice` strand has its constructor, `sequence()` and `withoutJunk()` already written. You write `occurrences` and `cutAndSplice`. A **site** (an enzyme or a splicee) is one or more codons with no junk. The cut-and-splice operation finds every occurrence of an enzyme in the strand, cuts the enzyme after its first `position` characters, and puts the splicee in the gap. All junk is removed, and if the enzyme is not there the strand is just cleaned.

The lab says to infer the exact rules from its tests, so here they are, as the grading tests check them. Search the strand with its junk removed, from left to right. A match may start at any index, not only at a codon boundary. After a match, carry on after its last character, so matches never overlap: `"AAA"` occurs twice in `"AAAAAA"`. A bad site, or a `position` outside `0` to the enzyme's length, throws `IllegalArgumentException`. The strand itself never changes: `cutAndSplice` returns a new one.

For `"ATCGGGAXTT"`, enzyme `"GGGATT"`, position `3` and splicee `"CCATCT"`, the answer is `"ATCGGGCCATCTATT"`: the junk `X` goes, the enzyme `GGGATT` is found, it is cut after `GGG`, and `CCATCT` goes in the gap. The other two lab examples are in the javadoc.

```exercise
title: DnaSplice: occurrences and cutAndSplice
file: src/main/java/practice/exam/DnaSplice.java
smoke: practice.exam.DnaSpliceSmokeTest
grade: practice.exam.DnaSpliceGradeTest
solution: solutions/exam/DnaSplice.java
```

On the quiz: 10 grading attempts, so debug with the smoke tests first.

## Recap

- A spec is a promise in two halves: the precondition is the caller's duty, the postcondition is the method's.
- To compare specs, ask whether every client of the old spec still works with the new one.
- A checked exception must be caught or declared; an unchecked one need not be.
- A good black-box test suite has one test on each side of every boundary, plus the error cases.

