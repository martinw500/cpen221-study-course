# Does this code satisfy the spec?

By the end of this lesson you can decide whether a piece of code satisfies a spec, find an input that proves it does not, and explain why two different implementations can both be right.

## Step 1: What "satisfies" means

The last lesson was about writing a spec. This lesson is about the most common question in this course: here is a spec, here is some code, does the code do what the spec says?

**An implementation satisfies a spec when, for every input that meets the precondition, the result meets the postcondition (and the method changes only what `modifies` allows).**

Three consequences:

1. **Only inputs the precondition allows count.** If the spec says `requires: a is not empty`, then what the code does on an empty array does not matter. You can never use an input outside the precondition as evidence against the code.
2. **One bad allowed input is enough** to say "does not satisfy".
3. To say "does satisfy", you must be sure about **every** allowed input.

Take this spec and this code:

```java
// requires: a is not empty
// effects:  returns the largest element of a
static int maxOf(int[] a) {
    int max = 0;
    for (int v : a) if (v > max) max = v;
    return max;
}
```

Try `{3, 1, 2}`: it returns `3`, which is right. Try `{-5, -2}`: it returns `0`, which is not even in the array. That one allowed input is enough. The code starts at `0`, which quietly assumes some element is positive.

```quiz
Same spec and code. Which inputs prove that the code does not satisfy the spec? Select all.

- [ ] `{3, 1, 2}` :: The code returns `3`, which is correct here. An input where the code is right proves nothing.
- [x] `{-5, -2}`
- [ ] `{}` :: The code returns `0` on `{}`, but the precondition says `a` is not empty. An input outside the precondition can never count against the code.
- [x] `{-1}`

> `{-5, -2}` and `{-1}` are allowed, and the code returns `0` where the largest element is negative. `{}` is the trap: it looks like the most suspicious input, but the spec excludes it.
```

```code
title: Find a counterexample
hint: The code starts `max` at `0`. Which arrays make that wrong?
hint: Use an array whose elements are all negative.
hint: `return new int[]{-3, -7};`
The method `maxOf` in the starter has the bug above. Write `static int[] counterexample()` that returns an input the precondition allows, on which `maxOf` returns the wrong answer.

~~~starter
static int maxOf(int[] a) {
    int max = 0;
    for (int v : a) if (v > max) max = v;
    return max;
}

static int[] counterexample() {
    return new int[]{3, 1, 2};
}
~~~
~~~check
int[] in = counterexample();
Check.check("your input is allowed: not null and not empty", true, () -> in != null && in.length > 0);
Check.check("your input makes maxOf wrong", true, () -> {
    int truth = in[0];
    for (int v : in) if (v > truth) truth = v;
    int buggy = 0;
    for (int v : in) if (v > buggy) buggy = v;
    return buggy != truth;
});
~~~
~~~solution
static int maxOf(int[] a) {
    int max = 0;
    for (int v : a) if (v > max) max = v;
    return max;
}

static int[] counterexample() {
    return new int[]{-3, -7};
}
~~~
```

```code
title: Make it satisfy the spec
hint: Run the checks. The array of negative numbers returns `0`.
hint: Start from an element of the array, not from `0`.
hint: `int max = a[0];` is safe, because the spec says `a` is not empty.
Now fix the code. Write `static int maxOf(int[] a)` so that it satisfies the spec: `requires: a is not empty`, `effects: returns the largest element of a`.

~~~starter
static int maxOf(int[] a) {
    int max = 0;
    for (int v : a) if (v > max) max = v;
    return max;
}
~~~
~~~check
Check.check("maxOf([3,1,2])", 3, () -> maxOf(new int[]{3, 1, 2}));
Check.check("maxOf([-5,-2])", -2, () -> maxOf(new int[]{-5, -2}));
Check.check("maxOf([7])", 7, () -> maxOf(new int[]{7}));
~~~
~~~solution
static int maxOf(int[] a) {
    int max = a[0];
    for (int v : a) if (v > max) max = v;
    return max;
}
~~~
```

## Step 2: Same behaviour on every allowed input

Two implementations can be written in different ways and still be interchangeable. Here is a spec, and two methods that search an array.

```java
// requires: val occurs exactly once in a
// effects:  returns the index i such that a[i] == val
```

```java
static int findA(int[] a, int val) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] == val) return i;
    }
    return a.length;                 // val is missing: not allowed by the spec
}

static int findB(int[] a, int val) {
    for (int i = a.length - 1; i >= 0; i--) {
        if (a[i] == val) return i;
    }
    return -1;                       // val is missing: not allowed by the spec
}
```

`findA` searches from the front, `findB` from the back. They return different things when `val` is missing (`a.length` against `-1`). They would even disagree if `val` occurred twice. But the spec says neither can happen.

Two implementations are **behaviourally equivalent** for a spec when no input the precondition allows can tell them apart. On every allowed input both return the one index where `val` sits. A client who follows the spec can use `findA` anywhere `findB` is used.

The things the two disagree on, a missing value, are exactly what the spec left out. Behaviour outside the precondition is not part of the contract. Nobody should rely on it.

```quiz
Spec: `requires: val occurs exactly once in a`, `effects: returns the index i such that a[i] == val`. Which statements are true? Select all.

- [x] On every input the spec allows, `findA` and `findB` return the same index.
- [ ] `findA` and `findB` differ on `{4, 7, 4}` with `val = 4`, so they are not equivalent. :: `4` occurs twice in `{4, 7, 4}`, so this input is not allowed. It cannot count against either method.
- [x] A client who follows the spec cannot be hurt by swapping `findA` for `findB`.
- [ ] `findB` is better, because it returns `-1` for a missing value, which is easier to detect. :: The spec forbids a missing value, so that result is never promised to anyone. A client who relies on it breaks the contract.

> What happens outside the precondition is not part of the contract. Inside it, both methods always give the one right index, so they are interchangeable.
```

```code
title: A third implementation
hint: The first two checks pass already. The last one needs a different answer than `a.length` for a missing value.
hint: When the loop finds nothing, return something other than `a.length`.
hint: `return -42;` after the loop is enough. Any value is fine, because the spec does not allow a missing `val`.
`findC` below is a copy of `findA`. Change it so that it still satisfies the spec on every allowed input, but on an input where `val` does not occur it returns something other than `a.length`.

~~~starter
static int findC(int[] a, int val) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] == val) return i;
    }
    return a.length;
}
~~~
~~~check
Check.check("findC({5,6,7}, 6)", 1, () -> findC(new int[]{5, 6, 7}, 6));
Check.check("findC({9}, 9)", 0, () -> findC(new int[]{9}, 9));
Check.check("findC({5,6}, 9) differs from findA, which would return 2", true, () -> findC(new int[]{5, 6}, 9) != 2);
~~~
~~~solution
static int findC(int[] a, int val) {
    for (int i = 0; i < a.length; i++) {
        if (a[i] == val) return i;
    }
    return -42;
}
~~~
```

## Step 3: A spec that allows more than one answer

Now loosen the spec. A search spec might not care which index it returns, as long as it is a correct one:

```java
// requires: a is not empty
// effects:  returns an index i such that a[i] is the largest value in a
static int indexOfMax(int[] a)
```

For `{4, 9, 9}` both `1` and `2` are right. A spec like this is **underdetermined**: for some inputs more than one answer is allowed. (A spec that allows exactly one answer for each input is **deterministic**.)

Underdetermined is a choice, not a mistake. It gives the implementer freedom: one may return the first largest index, another the last. The cost is for the client, who cannot rely on which one they get.

Do not mix this up with randomness. A single implementation still returns the same answer every time you run it on the same input. It is the **spec** that allows more than one answer. It is also the reason a test for this spec must not demand `1`: a correct implementation could return `2`.

```quiz
Spec: `returns an index i such that a[i] is the largest value in a`. Which statements are true? Select all.

- [x] It is underdetermined: for `{4, 9, 9}` both `1` and `2` are correct.
- [ ] It is deterministic, because each implementation returns the same index every time it runs. :: Determinism is about the spec, not one implementation. The spec allows two answers for that input, so it is not deterministic.
- [ ] An implementation that returns `2` for `{4, 9, 9}` does not satisfy it. :: `a[2]` is `9`, the largest value, so `2` is a correct answer.
- [x] An implementation that returns `1` for `{4, 9, 9}` satisfies it.

> The spec says "an index", not "the first index". Both `1` and `2` meet it. Each implementation still picks one and sticks to it.
```

```code
title: The other correct answer
hint: The starter returns the first index of the largest value, using `>`. Both are allowed.
hint: To get the last index, `>=` moves the choice forward on a tie.
hint: Change `a[i] > a[best]` to `a[i] >= a[best]`.
This starter returns the first index of the largest value. Change it to return the **last** index of the largest value instead. Both satisfy the spec above.

For example, `{4, 9, 9}` must now return `2`.

~~~starter
static int indexOfMax(int[] a) {
    int best = 0;
    for (int i = 1; i < a.length; i++) {
        if (a[i] > a[best]) best = i;
    }
    return best;
}
~~~
~~~check
Check.check("indexOfMax({4,9,9})", 2, () -> indexOfMax(new int[]{4, 9, 9}));
Check.check("indexOfMax({1,5,3})", 1, () -> indexOfMax(new int[]{1, 5, 3}));
Check.check("indexOfMax({7})", 0, () -> indexOfMax(new int[]{7}));
Check.check("indexOfMax({6,6,6})", 2, () -> indexOfMax(new int[]{6, 6, 6}));
~~~
~~~solution
static int indexOfMax(int[] a) {
    int best = 0;
    for (int i = 1; i < a.length; i++) {
        if (a[i] >= a[best]) best = i;
    }
    return best;
}
~~~
```

## Step 4: Put it together: three implementations, two specs

Two specs for the same method, and three implementations. A spec that promises more is harder to satisfy:

```java
// Spec A
// requires: a is not empty
// effects:  returns the smallest index i such that a[i] is the largest value in a

// Spec B
// requires: a is not empty
// effects:  returns an index i such that a[i] is the largest value in a
```

```java
// I1
int best = 0;
for (int i = 1; i < a.length; i++) if (a[i] > a[best]) best = i;
return best;

// I2
int best = 0;
for (int i = 1; i < a.length; i++) if (a[i] >= a[best]) best = i;
return best;

// I3
if (a.length == 0) return -1;
int best = 0;
for (int i = 1; i < a.length; i++) if (a[i] > a[best]) best = i;
return best;
```

For each pair, ask the same question as in Step 1: for every allowed input, is the result right? Two inputs tell you almost everything here. Try a tie, such as `{4, 9, 9}`, on each implementation. Then look at what each does on `{}`, and ask whether either spec allows `{}` at all.

```quiz
Which implementations satisfy **Spec A** (the *smallest* index of the largest value)? Select all.

- [x] I1
- [ ] I2 :: On `{4, 9, 9}` it returns `2`, but Spec A wants the smallest index, `1`.
- [x] I3

> I1 and I3 both keep the first maximum. I3's `-1` for `{}` is outside the precondition, so it neither helps nor hurts.
```

```quiz
Which implementations satisfy **Spec B** (any index of the largest value)? Select all.

- [x] I1
- [x] I2
- [x] I3

> Spec B accepts any index that holds the largest value. I1 returns the first such index and I2 the last, and both are allowed. I3 behaves like I1 on every allowed input.
```

Now write one from scratch. Here is a third spec, a mirror image of Spec A:

```java
// Spec C
// requires: a is not empty
// effects:  returns the largest index i such that a[i] is the smallest value in a
```

Two words decide everything: "smallest value" says which comparison to use, and "largest index" says who wins a tie.

```code
title: Implement Spec C
hint: Smallest value means you compare with `<`, not `>`. Largest index means a later equal value should also win, so the tie goes forward.
hint: Start `best` at `0` (safe, because `a` is not empty) and walk `i` from `1`. Replace `best` with `i` when `a[i] <= a[best]`.
hint: `int best = 0; for (int i = 1; i < a.length; i++) { if (a[i] <= a[best]) best = i; } return best;`
Write `static int lastIndexOfMin(int[] a)` to Spec C.

For example, `lastIndexOfMin(new int[]{3, 1, 1})` is `2`. The checks only use non-empty arrays.

~~~starter
static int lastIndexOfMin(int[] a) {
    return 0;
}
~~~
~~~check
Check.check("lastIndexOfMin({3,1,1})", 2, () -> lastIndexOfMin(new int[]{3, 1, 1}));
Check.check("lastIndexOfMin({5,2,8})", 1, () -> lastIndexOfMin(new int[]{5, 2, 8}));
Check.check("lastIndexOfMin({-4})", 0, () -> lastIndexOfMin(new int[]{-4}));
Check.check("lastIndexOfMin({7,7,7})", 2, () -> lastIndexOfMin(new int[]{7, 7, 7}));
Check.check("lastIndexOfMin({-1,-5,-5,0})", 2, () -> lastIndexOfMin(new int[]{-1, -5, -5, 0}));
~~~
~~~solution
static int lastIndexOfMin(int[] a) {
    int best = 0;
    for (int i = 1; i < a.length; i++) {
        if (a[i] <= a[best]) best = i;
    }
    return best;
}
~~~
```

## Recap

- An implementation **satisfies** a spec when, for every input the precondition allows, the result meets the postcondition and nothing changes that should not.
- Inputs outside the precondition never count, for or against.
- One allowed input that breaks it is enough to show it does not satisfy.
- Two implementations are **behaviourally equivalent** for a spec when no allowed input tells them apart. They may differ outside the precondition.
- A spec can be **underdetermined**: more than one answer is allowed for some inputs. Each implementation still returns one fixed answer.
