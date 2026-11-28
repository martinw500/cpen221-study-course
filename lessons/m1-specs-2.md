# A specification is a contract

```video
MskSpxNl-K8 | Contracts in Java: preconditions, postconditions, invariants · ProgrammingHelp · 10 min
```

By the end of this lesson you can read and write a method specification (what must be true before, what the method promises after, and what it may change) and say who is responsible for each part.

## Step 1: Why a method needs a spec

Look at this method. There is no comment and the names say nothing.

```java
int f(int a, int b) {
    int r = 1;
    while (b > 1) {
        if (b % 2 == 1) r = a * r;
        a = a * a;
        b = b / 2;
    }
    return r * a;
}
```

What does it do? You could read the loop and guess "it computes `a` to the power `b`". But you are guessing. And what happens when `b` is `0`? Reading code is slow, and the code may be wrong in ways you cannot see.

In real programs two different people work on a method. The **client** is whoever calls it. The **implementer** is whoever writes its body. The client does not want to read the body, and the implementer wants the freedom to change it. They need an agreement written down. That agreement is the **specification** (spec) of the method. It is a **contract**:

```text
requires: b >= 1, and the result fits in an int
effects:  returns a to the power b (a multiplied by itself b times)
```

Now the client knows what to pass and what comes back. The implementer knows what to deliver. And the guess about `b = 0` is answered: it is not allowed.

```quiz
What is a method spec for? Select all.

- [x] It tells the client what it must pass in and what it gets back.
- [ ] It tells the client which loop the method uses inside. :: The client does not need the inside, and the implementer wants to be free to change it. A spec says what, not how.
- [x] It tells the implementer when the work is finished.
- [x] It lets the implementer replace the body later without telling clients, as long as the contract still holds.

> A spec is the only thing the two sides share. It says what the method needs and what it promises, and leaves the how to the implementer.
```

```code
title: Implement the spec
hint: Start with `result = 1`, then multiply by `a` a total of `b` times.
hint: Use a `for` loop that repeats `b` times.
hint: `for (int i = 0; i < b; i++) result = result * a;` then `return result;`
Write `static int power(int a, int b)` to this spec:

~~~text
requires: b >= 1, and the result fits in an int
effects:  returns a to the power b (a multiplied by itself b times)
~~~

For example, `power(2, 3)` is `8`. The checks only use inputs that follow `requires`.

~~~starter
static int power(int a, int b) {
    return 0;
}
~~~
~~~check
Check.check("power(2, 3)", 8, () -> power(2, 3));
Check.check("power(5, 1)", 5, () -> power(5, 1));
Check.check("power(-3, 3)", -27, () -> power(-3, 3));
Check.check("power(0, 4)", 0, () -> power(0, 4));
~~~
~~~solution
static int power(int a, int b) {
    int result = 1;
    for (int i = 0; i < b; i++) result = result * a;
    return result;
}
~~~
```

## Step 2: requires and effects

A spec has two main parts.

- **`requires`** is the **precondition**: what must be true when the method is called. Making it true is the **client's** job.
- **`effects`** is the **postcondition**: what the method returns or does, **if** the precondition held. Making it true is the **implementer's** job.

The deal works like this. If the client keeps its side, the implementer must keep theirs. Here are two methods with specs in the style the course calls `requires` / `effects`:

```java
// requires: n >= 0
// effects:  returns the number of decimal digits of n; 0 has one digit
static int digitCount(int n)

// requires: a is not empty
// effects:  returns the smallest element of a
static int smallest(int[] a)
```

Real Java code usually writes the same thing in a **Javadoc** comment: a comment that starts with `/**`, with tags that start with `@`. `@param` describes a parameter (and where it needs something, the precondition goes there). `@return` describes the result:

```java
/**
 * Counts the digits in a number.
 * @param n the number; requires n >= 0
 * @return the number of decimal digits of n; 0 has one digit
 */
static int digitCount(int n)
```

The two styles say exactly the same thing. The course uses both, so learn to read both.

```quiz
This Javadoc spec says the same as which requires / effects pair?

~~~java
/**
 * @param a the readings; requires a is not null
 * @param k how many to keep; requires 0 <= k <= a.length
 * @return the sum of the first k readings
 */
static int sumFirst(int[] a, int k)
~~~

- [ ] `requires: a is not null` / `effects: returns the sum of the first k readings` :: The `@param k` line puts a condition on `k` too. This drops it, so a caller could not tell that `k = 99` is not allowed.
- [x] `requires: a is not null and 0 <= k <= a.length` / `effects: returns the sum of the first k readings`
- [ ] `requires: none` / `effects: returns the sum of the first k readings, or 0 if k is too big` :: That is a different contract. It accepts more inputs and promises something the Javadoc never says.

> Every condition on a parameter in `@param` becomes part of `requires`. `@return` becomes `effects`. Nothing is added and nothing is lost when you change style.
```

```code
title: Digit count
hint: Count how many times you can divide by 10 before reaching 0, but `0` itself has one digit.
hint: Handle `n == 0` first, then loop with `while (n > 0)`, adding 1 to a counter and dividing `n` by 10.
hint: `if (n == 0) return 1; int count = 0; while (n > 0) { count++; n = n / 10; } return count;`
Write `static int digitCount(int n)` to this spec:

~~~java
/**
 * @param n the number; requires n >= 0
 * @return the number of decimal digits of n; 0 has one digit
 */
~~~

For example, `digitCount(407)` is `3`, and `digitCount(0)` is `1`.

~~~starter
static int digitCount(int n) {
    return 0;
}
~~~
~~~check
Check.check("digitCount(407)", 3, () -> digitCount(407));
Check.check("digitCount(0)", 1, () -> digitCount(0));
Check.check("digitCount(9)", 1, () -> digitCount(9));
Check.check("digitCount(1000)", 4, () -> digitCount(1000));
~~~
~~~solution
static int digitCount(int n) {
    if (n == 0) return 1;
    int count = 0;
    while (n > 0) {
        count++;
        n = n / 10;
    }
    return count;
}
~~~
```

## Step 3: What may the method change?

A spec also says what the method may **change**. This is the **frame condition**, written `modifies:` in the course's style. It lists the objects the method is allowed to change. Everything not listed must stay as it was.

If a spec has no `modifies` line, the method changes nothing. That is the default.

Here is a method that does change its argument, and says so:

```java
// modifies: a
// effects:  each element of a equal to val is replaced with newVal;
//           returns the number of elements replaced
static int replaceAll(int[] a, int val, int newVal)
```

In Javadoc, the frame condition goes into the `@param` for the thing that is modified: "`@param a` array to change; every `val` in it becomes `newVal`".

Why does this matter? A client who passes in an array and does not see `modifies` assumes the array is still the same afterward. A method that sorts the array to find the middle value gives the right answer and breaks the client's data.

```quiz
Spec: `requires: a is not empty`, `effects: returns the largest element of a`. There is no `modifies` line. Which implementation breaks the spec?

- [ ] Loop over `a`, keeping the largest value seen so far, and return it. :: This only reads `a`. Nothing is changed, so the frame condition holds.
- [x] Sort `a` in ascending order, then return `a[a.length - 1]`.
- [ ] Copy `a` into a new array, sort the copy, and return its last element. :: Sorting a copy leaves the caller's array alone. Only the copy changes, and the client never sees it.

> The sorting version returns the right number, but it changes the caller's array. With no `modifies` line, the method may change nothing. It satisfies `effects` and still breaks the contract.
```

```code
title: Replace all
hint: Walk through every index of `a` with a `for` loop.
hint: When `a[i] == val`, set `a[i] = newVal` and add 1 to a counter.
hint: Return the counter after the loop.
Write `static int replaceAll(int[] a, int val, int newVal)` to this spec:

~~~text
requires: a is not null
modifies: a
effects:  each element of a equal to val is replaced with newVal;
          returns the number of elements replaced
~~~

For example, if `a` is `{1, 2, 1}`, then `replaceAll(a, 1, 9)` returns `2` and `a` becomes `{9, 2, 9}`.

~~~starter
static int replaceAll(int[] a, int val, int newVal) {
    return 0;
}
~~~
~~~check
int[] arr1 = {1, 2, 1};
Check.check("replaceAll({1,2,1}, 1, 9) returns", 2, () -> replaceAll(arr1, 1, 9));
Check.check("the array afterward", new int[]{9, 2, 9}, () -> arr1);
int[] arr2 = {4, 5};
Check.check("replaceAll({4,5}, 7, 0) returns", 0, () -> replaceAll(arr2, 7, 0));
Check.check("the array is unchanged when nothing matches", new int[]{4, 5}, () -> arr2);
~~~
~~~solution
static int replaceAll(int[] a, int val, int newVal) {
    int count = 0;
    for (int i = 0; i < a.length; i++) {
        if (a[i] == val) {
            a[i] = newVal;
            count++;
        }
    }
    return count;
}
~~~
```

## Step 4: When the client breaks the precondition

The precondition belongs to the client. If the client calls the method when the precondition is false, the method owes nothing. It may return a wrong answer, loop forever, or crash. The bug is in the client's code, not in the method.

```java
// requires: a is not empty
// effects:  returns the first element of a
static int first(int[] a) {
    return a[0];
}
```

`first(new int[]{})` crashes with `ArrayIndexOutOfBoundsException`. That is allowed. The spec said not to do that. The implementer did not have to check.

This means the responsibility is shared:

- The **client** reads the spec and makes the precondition true before calling.
- The **implementer** makes the effects true for every input that meets the precondition.

A method that takes no parameters can still have a precondition. An instance method has a hidden parameter: the object it is called on. For example, a `pop()` method on a stack that takes nothing still requires that the stack is not empty.

```quiz
A method `int next()` on a `Counter` object takes no parameters. Which is true?

- [ ] It cannot have a precondition, because there are no parameters to put a condition on. :: The object `next()` is called on is also an input. A condition on its state, such as "the counter has not run out", is a precondition.
- [x] It can have a precondition about the state of the `Counter` it is called on.
- [ ] It must always throw an exception when the object is in a bad state. :: The spec decides that. A precondition lets the method do anything on bad state, including throwing, but it does not force it.

> Every method has an implicit input, the object itself (`this`). A precondition can talk about it, so a method with no parameters can still have one.
```

```code
title: Be a good client
hint: `first` requires a non-empty array, so check the length before you call it.
hint: If `a.length == 0`, do not call `first` at all. Return `-1`.
hint: `if (a.length == 0) return -1; return first(a);`
The method `first` below follows its spec and crashes on an empty array. Write `static int firstOrMinusOne(int[] a)`. It returns the first element of `a`, or `-1` if `a` is empty. It must call `first`, and only with an input that meets `first`'s precondition.

~~~starter
// requires: a is not empty
// effects:  returns the first element of a
static int first(int[] a) {
    return a[0];
}

static int firstOrMinusOne(int[] a) {
    return first(a);
}
~~~
~~~check
Check.check("firstOrMinusOne([7, 8])", 7, () -> firstOrMinusOne(new int[]{7, 8}));
Check.check("firstOrMinusOne([4])", 4, () -> firstOrMinusOne(new int[]{4}));
Check.check("firstOrMinusOne([])", -1, () -> firstOrMinusOne(new int[]{}));
~~~
~~~solution
static int first(int[] a) {
    return a[0];
}

static int firstOrMinusOne(int[] a) {
    if (a.length == 0) return -1;
    return first(a);
}
~~~
```

## Step 5: Put it together: from code to spec and back

You have implemented from a spec. The other direction matters too: given code, write the spec a client would need. A good spec follows three rules:

- It talks about **parameters and the result**. The client cannot see local variables or private fields, so a spec never mentions them.
- It asks for **only what the code truly needs**. Do not add a precondition the code does not need. That blocks clients for no reason.
- It says what is returned **exactly**, so two people reading it get the same answer.

```quiz
Here is a method:

~~~java
static int countAbove(int[] a, int t) {
    int c = 0;
    for (int x : a) if (x > t) c++;
    return c;
}
~~~

Which is the best spec?

- [x] `requires: a is not null` / `effects: returns the number of elements of a that are greater than t`
- [ ] `requires: a is not null and t > 0` / `effects: returns the number of elements of a that are greater than t` :: The code works for any `t`, positive or not. This precondition only stops clients for no reason.
- [ ] `requires: a is not null` / `effects: returns the number of elements of a that are at least t` :: "At least `t`" includes elements equal to `t`. The code uses `>`, so those are not counted.
- [ ] `requires: a is not null` / `effects: returns the final value of c` :: `c` is a local variable. The client cannot see it, and the spec does not say what `c` means.

> The good spec asks for what the code needs (not `null`), and says exactly what comes back, with no locals. Extra preconditions make the method harder to use for no gain.
```

```code
title: Last index of a value
hint: Walk the array from the end: start `i` at `a.length - 1` and go down.
hint: Return `i` the first time `a[i] == val`.
hint: `for (int i = a.length - 1; i >= 0; i--) { if (a[i] == val) return i; }` and then a final `return` that the spec says never happens.
Write `static int lastIndex(int[] a, int val)` to this spec:

~~~java
/**
 * @param a the array to search; requires val occurs in a
 * @param val the value to find
 * @return the largest index i such that a[i] == val
 */
~~~

For example, `lastIndex(new int[]{4, 7, 4}, 4)` is `2`. The checks only use inputs where `val` occurs. When it does not occur the spec gives no promise, so `return -1;` at the end is fine.

~~~starter
static int lastIndex(int[] a, int val) {
    return 0;
}
~~~
~~~check
Check.check("lastIndex({4,7,4}, 4)", 2, () -> lastIndex(new int[]{4, 7, 4}, 4));
Check.check("lastIndex({4,7,4}, 7)", 1, () -> lastIndex(new int[]{4, 7, 4}, 7));
Check.check("lastIndex({9}, 9)", 0, () -> lastIndex(new int[]{9}, 9));
~~~
~~~solution
static int lastIndex(int[] a, int val) {
    for (int i = a.length - 1; i >= 0; i--) {
        if (a[i] == val) return i;
    }
    return -1;
}
~~~
```

## Recap

- A **spec** is a contract between a **client** (who calls) and an **implementer** (who writes the body).
- **`requires`** (precondition) is the client's job. **`effects`** (postcondition) is the implementer's job, and only applies when the precondition held.
- **`modifies`** (frame condition) lists what the method may change. No `modifies` line means nothing is changed.
- If the client breaks the precondition, the method may do anything. The bug is the client's.
- Javadoc `@param` and `@return` say the same as `requires` and `effects`.
- A good spec talks about parameters and results only, asks only for what the code needs, and says exactly what is returned.
