# Course practice: specifications

This page collects official course questions about specifications, in the course's own words (lightly trimmed), with an explanation for each. It also adds two new tasks. Each question is labelled with where it comes from. Use it after the four lessons of this unit.

## From the reading (Reading 2)

### From CN2.1

```quiz
If you define a class named `XYZ` in Java, its constructor also has the name `XYZ`. True or false?

- [x] True
- [ ] False :: A constructor is declared with the same name as its class and has no return type, so `XYZ(...)` is the constructor of `XYZ`.

> A constructor always carries the class name. That is how Java tells a constructor from an ordinary method.
```

### From CN2.2

```quiz
What is the postcondition after this code runs, if the precondition is `a > 10 and 0 <= b < 20`? (`a` and `b` are `int`s.) Choose the one that tells you the most about the state afterwards.

~~~java
if (a < 10) {
    b = b - 5;
    a = a - 5;
} else {
    b = b + 10;
    a = a + 10;
}
~~~

- [ ] `a > 20` :: True, but it says nothing about `b`. Another option tells you more.
- [ ] `b > 10 and a > 20` :: `b` can be `0` before, and `0 + 10 = 10`, which is not greater than `10`.
- [ ] `b < 30 and a > 10` :: True, but weaker than another option about `a`.
- [x] `a > 20 and 10 <= b < 30`

> The precondition says `a > 10`, so `a < 10` is false and only the `else` part runs. Then `a` becomes `a + 10`, which is more than `20`, and `b` becomes `b + 10`, which is between `10` and `29`. The best postcondition keeps both facts.
```

```quiz
What is the strongest precondition that will result in a postcondition of `a > 10 and b > 10 and c > 0` after this code? (All variables are `int`.) The best option is the precondition that gives the most general information about the state before the code runs.

(The question says "strongest", but "most general" means the one that allows the most inputs. Unit 4 calls that the **weakest** precondition. Pick the option that allows every input that works, and nothing that fails.)

~~~java
if (a < 10) {
    b = b + 5;
    a = a + 5;
} else {
    b = b + 10;
    a = a + 10;
}
~~~

- [ ] `a > 10 and b > 0 and c > 0` :: This is safe but rules out cases that also work, such as `a = 8` with `b = 6`.
- [ ] `a >= 10 and b > 0 and c > 0` :: Also safe, but it still leaves out the `a < 10` cases that work.
- [x] `((6 <= a < 10 and b > 5) or (a >= 10 and b > 0)) and c > 0`
- [ ] `b > 0` :: This ignores `a` and `c`. With `a = 0`, the first branch gives `a = 5`, which is not greater than `10`.

> Work backwards through each branch. If `a < 10`, then `a + 5 > 10` needs `a >= 6` (the official option writes `6 < a`, which leaves out `a = 6` by mistake; `6 + 5 = 11` works), and `b + 5 > 10` needs `b > 5`. If `a >= 10`, then `a + 10 > 10` always holds, and `b + 10 > 10` needs `b > 0`. `c` is not changed, so it must already be positive. The answer joins the two cases.
```

### From CN2.3

```quiz
Suppose you implement a method to check if a number is prime or not. You state, as a precondition, that anyone using this method can only provide arguments that are greater than or equal to `11`. True or false: I should be able to call your method with an input argument of `5` because `5` is prime.

- [ ] True :: The precondition decides what is allowed. `5` is below `11`, so the client breaks the contract, whatever the number is.
- [x] False

> A precondition is a rule about the call, not about whether the answer would be correct. A client who breaks it gets no promise, even for a number that would have worked.
```

```quiz
You were asked to write a method that computes the area of a triangle. Instead of a spec, you publish the source code. Why is this a problem? Select all.

- [ ] Your method wrongly assumes the triangle is right-angled. :: Nothing in the question says that. Publishing code is not the same as the code being wrong.
- [x] You cannot easily change your implementation, because users may now depend on exactly how it works.
- [x] The person using your method has to understand how the area of a triangle is computed, instead of just reading what the method promises.
- [ ] You cannot change the method to compute the area of a square. :: You can write a new method. The problem is about depending on the code, not about triangles.

> Source code mixes what the method promises with how it happens to work. A spec keeps only the promise, so the client reads less and the implementer is free to change the body.
```

### From CN2.4

```quiz
This method is supposed to compute `a * b`:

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

Which statements are true? Select all.

- [x] The method would be correct if `a >= 0` were a precondition.
- [ ] The method requires `a >= 0 and b >= 0` as a precondition. :: `b` can be negative. For `a = 3` and `b = -2` the loop adds `-2` three times and gives `-6`, which is right.
- [x] As written, with no precondition, the method is incorrect.

> The loop counts `a` down to `0`, adding `b` each time. That works when `a` starts at `0` or more. For a negative `a`, `a--` moves `a` away from `0`, so in ordinary arithmetic the loop never ends. The spec has no precondition, so negative `a` is allowed, and the method does not satisfy it. (A side note: in real Java, `a` would wrap around past the smallest `int`, as in the first lesson of this unit, and the loop would stop after about 4 billion steps. The question means ordinary arithmetic; a multiply that takes billions of steps is not one anyone would accept.)
```

```quiz
Is `int x = null;` legal Java (does it compile)?

- [ ] Yes, it compiles. :: `int` is a primitive type and has no `null` value. An `Integer` could hold `null`, but not an `int`.
- [x] No, it does not compile.

> `null` means "no object". A primitive `int` always holds a number, so Java rejects this line before running.
```

```quiz
Is this a good spec? Which statements are true? Select all.

~~~java
// requires: x is an int
// effects:  computes the square of x in a variable c and returns the int c
int sqr(int x) {
    int c = x * x;
    return c;
}
~~~

- [x] The spec does not need to say that `x` is an `int`, because the signature already says so.
- [ ] The spec does not need to say that the square of `x` is returned, because the method name says so. :: Names are not specs. The spec has to say what is returned.
- [x] The spec should not mention `c`, because `c` is a local variable and belongs to the implementation.

> A spec talks about parameters and results, never local variables or private fields. The reader cannot see them, and the implementer must be free to change them.
```

### From CN2.5

```quiz
This is the spec of `squareRoot`:

~~~java
/**
 * Returns the square root of a floating-point number.
 * The tolerable error is epsilon = 0.001.
 * @param x: x must be at least 0.
 * @return a double y such that y*y is x +/- epsilon.
 */
public static double squareRoot(double x)
~~~

Is this spec deterministic?

- [ ] True :: Deterministic means exactly one answer per input. Many `y` values have `y*y` within `0.001` of `x`.
- [x] False

> Because of the allowed error, several different answers are correct for the same `x`. The spec is underdetermined, so two correct implementations may return different numbers.
```

```quiz
A method is **total** if its behaviour is specified for every legal input. Otherwise it is **partial**. The spec of a partial method should always include a:

- [x] precondition
- [ ] postcondition :: Every spec has a postcondition, partial or not.
- [ ] frame condition :: The frame condition says what may be changed. It does not narrow the inputs.

> A partial method gives no promise for some inputs. The precondition is where the spec says which ones.
```

```quiz
Two different implementations, `I1` and `I2`, both correctly implement the same spec. A correct test written with `I1` in mind ______ pass when run on `I2`.

- [x] should
- [ ] might :: A correct test checks only what the spec promises, and `I2` keeps that promise.
- [ ] should not :: That would mean a correct test can fail a correct implementation.

> A correct test only checks what the spec requires. If it fails on a second correct implementation, it was checking something the spec never promised, such as one particular answer from an underdetermined spec.
```

```quiz
`ShoppingCart` has a private `List<Item> items`. Here is the spec for `getTotalCost()`:

~~~java
/**
 * Compute the total cost of items in the shopping cart
 * @return the total cost of items in the `List` `items`
 *         after computing the sum of individual item costs
 */
public double getTotalCost()
~~~

Which statements are true? Select all.

- [x] The spec does not need to say the `ShoppingCart` is not `null`. The object the method is called on is never `null`, or the call would not happen.
- [x] The spec should not mention the `List items`, because it is private.
- [x] The spec should not say how the sum is computed.
- [ ] The method should throw a checked exception if the cart is empty. :: An empty cart has a total of `0`. No exception is needed.

> The client sees the cart, not its private fields, and the client needs to know what comes back, not how. An empty cart is a normal case with a normal answer.
```

## From Lecture 3

### From Lecture 3, Question 1

```quiz
Which values of `y` break the postcondition `alpha != -1`? (`y` is an `int`. Java's `/` on `int`s rounds toward zero.) Select all.

~~~java
int x = y / 2;
int z = x * 2;
int alpha = z + 1;
~~~

- [ ] `y = -1` :: `-1 / 2` is `0`, so `x = 0`, `z = 0` and `alpha = 1`. That is fine.
- [x] `y = -2`
- [x] `y = -3`
- [ ] `y = 4` :: `x = 2`, `z = 4` and `alpha = 5`. That is fine.

> `alpha` is `-1` only when `z` is `-2`, which needs `x = -1`. Both `-2 / 2` and `-3 / 2` give `-1`, because Java rounds toward zero. So the least restrictive precondition is `y != -2 and y != -3`.
```

### From Lecture 3, Question 2 (code rebuilt)

```quiz
Precondition: `x >= 0 and y >= 0` (both `double`s). The code is:

~~~java
double s = x + y;
x = Math.sqrt(x);
y = y - x;
~~~

Which postcondition is true **and** tells you the most?

- [ ] `s >= 0 and x >= 0` :: This is true, but it says nothing about `y`.
- [ ] `s >= 0 and x >= 0 and y >= 0` :: `y` can be negative afterwards. With `x = 4` and `y = 1`, the new `x` is `2` and the new `y` is `-1`.
- [x] `s >= 0 and x >= 0 and x + y >= 0`

> After the code, the new `x + y` is `sqrt(oldx) + (oldy - sqrt(oldx))`, which is `oldy`, and the precondition said `oldy >= 0`. So `x + y >= 0` is true and says more than the others.
```

### From Lecture 3, Question 3

```quiz
The Fibonacci numbers are `fib(1) = 1`, `fib(2) = 1`, and `fib(n) = fib(n-1) + fib(n-2)` for `n > 2`. This method uses a `long`. It calls itself (a **recursive** method, Module 3): `fibonacci(n)` calls `fibonacci(n - 1)` and `fibonacci(n - 2)`, and those call smaller ones, until they reach `1` or `2`.

~~~java
/**
 * Compute the n-th Fibonacci number
 * @return the n-th Fibonacci number
 */
long fibonacci(int n) {
    if (n == 1) return 1;
    if (n == 2) return 1;
    return fibonacci(n - 1) + fibonacci(n - 2);
}
~~~

Which values of `n` does the spec need to rule out with a precondition? Select all.

- [x] `n = 0` or any negative `n`
- [ ] `n = 10` :: `fibonacci(10)` is `55`. This is fine.
- [x] `n = 93` and anything larger

> The method needs `1 <= n <= 92`. Below `1` the recursion never reaches `1` or `2`, so it calls itself forever, until Java runs out of room for calls and throws `StackOverflowError`. From `93` the answer no longer fits in a `long`, so the sum wraps around silently to a wrong value, and Java does not warn you.
```

### From Lecture 3, Question 4

```quiz
A sort method has this spec:

~~~text
sort(int[] a, boolean ascending)
requires: a is not null
modifies: a
effects:  if ascending, a[i] <= a[i+1] for all valid i;
          otherwise a[i] >= a[i+1] for all valid i
~~~

This implementation satisfies it: `for (int i = 0; i < a.length; i++) a[i] = ascending ? i : -i;`. (`ascending ? i : -i` means "`i` if `ascending` is true, otherwise `-i`".) What does that show?

- [ ] The implementation is wrong, but the spec is fine. :: The implementation is allowed by every word of the spec, so the spec is where the problem is.
- [x] The spec is too weak: it never says that `a` must hold the same values as before, only reordered.
- [ ] The spec should have said `a` is not modified. :: Sorting has to modify `a`. The missing part is what the new contents must be.

> The spec only says the result is in order, and an array filled with `0, 1, 2, ...` is in order. The effects must also say the final `a` is a **permutation** of the original: the same values, the same number of times each.
```

### From Lecture 3, Question 5

A spec is **stronger** than another when it accepts at least the same inputs (its precondition is no stronger) and promises at least as much (its postcondition is no weaker). Unit 4 of this module teaches this in full. For now, use that one sentence.

```quiz
Question 5A. Which spec is stronger?

~~~text
linearSearch(int[] a, int val)
requires: val occurs in a
effects:  returns i such that a[i] == val

binarySearch(int[] a, int val)
requires: val occurs in a, and a is sorted in ascending order
effects:  returns i such that a[i] == val
~~~

- [x] `linearSearch`
- [ ] `binarySearch` :: It asks more of the client (the array must also be sorted) and promises the same. That makes it weaker.
- [ ] They are the same strength. :: `linearSearch` accepts unsorted arrays too, so it accepts more inputs.

> The effects are the same. `linearSearch` has a weaker precondition, so it accepts every call `binarySearch` does, and more.
```

```quiz
Question 5B. Both methods have the same `requires`: `a` is not null with no null elements. Both modify `a`. Which spec is stronger?

~~~text
sort(Student[] a)
effects: a is a permutation of its original contents, ordered by ascending grade

stableSort(Student[] a)
effects: a is a permutation of its original contents, ordered by ascending grade;
         students with equal grades appear in the same relative order as before
~~~

- [ ] `sort` :: It promises less, so it is the weaker one.
- [x] `stableSort`
- [ ] They are the same strength. :: `stableSort` makes an extra promise about equal grades.

> The preconditions are the same. `stableSort` promises everything `sort` does and the order of ties as well, so it is stronger.
```

```quiz
Question 5C. Which statements are true? Select all.

~~~text
maxA(int[] a)
requires: a is non-empty
effects:  returns the largest element of a

maxB(int[] a)
effects:  returns the largest element of a if a is non-empty; otherwise returns 0

maxC(int[] a)
effects:  returns the largest element of a if a is non-empty; otherwise returns Integer.MIN_VALUE
~~~

- [x] `maxB` is stronger than `maxA`.
- [x] `maxC` is stronger than `maxA`.
- [ ] `maxB` is stronger than `maxC`. :: They disagree on an empty array (`0` against the smallest `int`), and neither answer implies the other. Neither is stronger.

> `maxB` and `maxC` have no precondition, so they accept every input `maxA` does, with the same effects on non-empty arrays. But for an empty array they promise different things, so they are not comparable.
```

### From Lecture 3, Question 6

```quiz
A `ShoppingCart` holds a list of `Item`s, and each `Item` has a `price`. The method below multiplies each price by the given factor.

~~~java
public void applyDiscount(double scaleFactor) {
    for (Item item : items) {
        item.setPrice(scaleFactor * item.getPrice());
    }
}
~~~

Which spec is best?

- [ ] `effects: returns the discounted total` :: The method is `void`. It returns nothing, and the spec does not say what changes.
- [ ] `effects: loops over items and calls setPrice on each` :: This is operational. It describes the steps, and `items` is private.
- [x] `modifies: the prices of the Items in this cart` / `effects: the price of each Item in the cart becomes scaleFactor times its old price`
- [ ] `effects: the price of each Item in the cart becomes scaleFactor times its old price` :: This has the right effects but leaves out `modifies`. With no `modifies`, the method would not be allowed to change any `Item`.

> The method changes objects the client can see, so the spec needs a `modifies` line. It says what happens to each price, not how the loop does it.
```

## From the labs

### From Lab 2 (LB2.2.3)

```quiz
This is the spec for `nucleotideCount` in a DNA class. The requirements document says that the method returns `0` for any invalid or junk nucleotide.

~~~java
/**
 * Obtain a count of the occurrences of a specific nucleotide in the DNA sequence.
 *
 * @param c is a valid nucleotide (one of A, C, G, T).
 * @return the number of times c occurs in the DNA sequence.
 */
public int nucleotideCount(char c)
~~~

Is this a correct specification?

- [ ] Yes. :: The requirements allow any `char`, but this spec only accepts four.
- [ ] No, because the types of the argument and the return value are not specified. :: The method signature already gives both types. A spec does not repeat them.
- [x] No, because it adds a precondition that is not necessary.
- [ ] No, because the return value is not correct. :: The `@return` line is fine for valid nucleotides, and the requirements agree.

> The `@param` line is a precondition: `c` must be one of four letters. The requirements say any `char` is fine and junk gives `0`, so the spec asks more of the client than it needs to. It makes the spec weaker than the requirements.
```

### From Lab 3 (LB3.2.2)

```quiz
If a method has no parameters, it cannot have a precondition. True or false?

- [ ] True :: A method on an object also takes the object itself, as a hidden input. A condition on that object's state is a precondition.
- [x] False

> Even with no explicit parameters, an instance method has the implicit parameter `this`, the object it is called on. A precondition can say something about it, for example "the stack is not empty" for a `pop()` method.
```

### From Lab 3 (LB3.2.7)

```quiz
The `DNA` class has a method `totalMass()` that returns the total mass of all nucleotides in the sequence. It has no parameters. Does it need a precondition?

- [ ] Yes, `this` must satisfy some condition. :: A precondition belongs where a call could go wrong. Any `DNA` object has a total mass, including an empty one.
- [x] No. It works for any `DNA` object.

> A method with no parameters can have a precondition about its object, but it only needs one if some objects would make the method fail. Here every `DNA` object has a total mass, so there is nothing to require.
```

## New practice

```code
title: First n elements
hint: Make a new array of length `n` with `new int[n]`.
hint: Copy `a[i]` into `result[i]` for each `i` below `n`.
hint: `for (int i = 0; i < n; i++) result[i] = a[i];` then `return result;`
Write `static int[] firstN(int[] a, int n)` to this spec:

~~~java
/**
 * @param a the array to read from; requires a is not null; not modified
 * @param n how many elements to take; requires 0 <= n <= a.length
 * @return a new array holding the first n elements of a, in order
 */
~~~

For example, `firstN(new int[]{5, 6, 7}, 2)` is `{5, 6}`. The tests only use inputs that follow the precondition.

~~~starter
static int[] firstN(int[] a, int n) {
    return a;
}
~~~
~~~check
int[] src = {5, 6, 7};
Check.check("firstN({5,6,7}, 2)", new int[]{5, 6}, () -> firstN(src, 2));
Check.check("firstN({5,6,7}, 0)", new int[]{}, () -> firstN(src, 0));
Check.check("firstN({5,6,7}, 3)", new int[]{5, 6, 7}, () -> firstN(src, 3));
Check.check("the source array is unchanged", new int[]{5, 6, 7}, () -> src);
Check.check("the result is a new array, not a", true, () -> firstN(src, 3) != src);
~~~
~~~solution
static int[] firstN(int[] a, int n) {
    int[] result = new int[n];
    for (int i = 0; i < n; i++) result[i] = a[i];
    return result;
}
~~~
```

```quiz
This method has no precondition in its spec yet:

~~~java
// effects: returns the average of the values in a, with the fraction dropped (as int / int does)
static int average(int[] a) {
    int sum = 0;
    for (int x : a) sum += x;
    return sum / a.length;
}
~~~

Write the precondition that stops this method from crashing. Write it in words (like `x is positive`) or as code (like `x > 0`).

= a is not empty
= a is nonempty
= a is non-empty
= a.length > 0
= a.length != 0
= a.length >= 1
= a has at least one element
= a is not null and not empty
= a is not null and a is not empty
= a is not null and a.length > 0
= a not empty
= a is not an empty array
= the array is not empty
= a must not be empty
= a must be non-empty
= a has at least 1 element
= a.length is not 0
= a.length != 0 && a != null
= a != null && a.length > 0
= a != null and a.length > 0
= a.length > 0 and a != null
= requires: a is not empty
= requires a is not empty
= requires: a.length > 0
= a is not empty and the sum fits in an int
= a is non-empty and the sum fits in an int
hint: What goes wrong in `sum / a.length` for some arrays?
hint: Dividing by `0` throws `ArithmeticException`. Which arrays have length `0`?

> `sum / a.length` divides by zero when `a` is empty. So the spec must say `requires: a is not empty`. (By the null convention from this unit, `a` is also not `null`, so that part is already implied. A very careful spec would also ask that the sum fits in an `int`: that would not crash, but it would give a wrong answer.)
```
