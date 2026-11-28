# Stronger and weaker specs

By the end of this lesson you can decide whether one spec is stronger than another by checking its precondition and its postcondition, and explain why a stronger spec can safely replace a weaker one.

## Step 1: Can I swap it in?

Recall the two sides of a spec. The **client** (the caller) must make the **precondition** true. The **implementer** (whoever writes the method) must then make the **postcondition** true.

Your code is a client of `maxOf`:

```java
// Old spec
// requires: a is not empty
// effects:  returns the largest element of a
```

A teammate rewrites `maxOf` with a new spec. Before you swap the new version in, ask two questions as the client:

1. **Is every call I make still allowed?** Every input the old precondition allowed must still meet the new one.
2. **Is every answer I can get one I was ready for?** On the inputs you send, the new postcondition must promise at least what the old one did.

Two candidate new specs:

```java
// New spec 1
// requires: a is not null
// effects:  returns the largest element of a
// throws:   IllegalArgumentException if a is empty

// New spec 2
// requires: a is not empty, and a is sorted in ascending order
// effects:  returns a[a.length - 1]
```

**New spec 1 is safe.** Your calls all pass non-empty arrays, which are still allowed, and you still get the largest element. The exception happens only for empty arrays, which you never send.

**New spec 2 is not safe.** Question 1 fails: you might call `maxOf(new int[]{3, 1, 2})`, which the old spec allowed and the new one forbids. Being right on sorted arrays does not help a client who sends unsorted ones.

When both answers are yes, nothing a client relied on is lost. That is what it means for the new spec to be **stronger** (or equivalent).

```quiz
Old spec for `sumOf(int[] a)`: `requires: a is not null, and every value in a is between 0 and 100` / `effects: returns the sum of the values in a`. Which new specs can replace it without hurting any old client? Select all.

- [x] `requires: a is not null` / `effects: returns the sum of the values in a`
- [ ] `requires: a is not null, a is not empty, and every value in a is between 0 and 100` / `effects: returns the sum of the values in a` :: An old client may pass an empty array, which the old spec allowed. The new precondition forbids it, so question 1 fails.
- [ ] `requires: a is not null, and every value in a is between 0 and 100` / `effects: returns the sum of the values in a, but never more than 1000` :: An old client may pass eleven 100s and expect 1100. The new spec may return 1000, so question 2 fails.
- [x] `requires: a is not null` / `effects: returns the sum of the values in a that are between 0 and 100`

> Ask the two client questions. The first and last accept every array an old client sends. On those arrays every value is between 0 and 100, so both return the full sum, exactly what the old spec promised. The last one returns something different for other arrays, but old clients never send them. The second option shuts out an old call, and the third breaks an old promise.
```

Now be the implementer. A weaker precondition means more inputs to handle, and sometimes a fast trick no longer works.

```code
title: Drop the "sorted" requirement
hint: Run the checks. The sorted cases pass. The unsorted ones fail, because binary search only works on a sorted array.
hint: Without the "sorted" precondition you cannot skip half the array. Look at every element instead.
hint: `for (int v : a) { if (v == x) return true; } return false;`
The old spec of `contains` was:

~~~java
// requires: a is sorted in ascending order
// effects:  returns true if x occurs in a, false otherwise
~~~

The starter is its implementation, a binary search. The new spec drops the `requires` line: any array is allowed. Rewrite `contains` so it satisfies the new spec. Old clients, who pass sorted arrays, must still get the right answers.

~~~starter
static boolean contains(int[] a, int x) {
    int lo = 0, hi = a.length - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == x) return true;
        if (a[mid] < x) lo = mid + 1;
        else hi = mid - 1;
    }
    return false;
}
~~~
~~~check
Check.check("old client: contains({1, 3, 5, 7}, 5)", true, () -> contains(new int[]{1, 3, 5, 7}, 5));
Check.check("old client: contains({1, 3, 5, 7}, 4)", false, () -> contains(new int[]{1, 3, 5, 7}, 4));
Check.check("old client: contains({}, 4)", false, () -> contains(new int[]{}, 4));
Check.check("new client: contains({5, 1, 3}, 5)", true, () -> contains(new int[]{5, 1, 3}, 5));
Check.check("new client: contains({9, 2, 7, 4}, 9)", true, () -> contains(new int[]{9, 2, 7, 4}, 9));
Check.check("new client: contains({9, 2, 7, 4}, 3)", false, () -> contains(new int[]{9, 2, 7, 4}, 3));
~~~
~~~solution
static boolean contains(int[] a, int x) {
    for (int v : a) {
        if (v == x) return true;
    }
    return false;
}
~~~
```

## Step 2: The rule, and the funnel

The two client questions turn into a rule. **Spec A is stronger than spec B** when both hold:

1. **A's precondition is weaker than or equal to B's.** A accepts every input B accepts, maybe more.
2. **On B's inputs, A's postcondition is stronger than or equal to B's.** For each input B accepts, every result A allows is also a result B allows.

In short: a stronger spec **asks no more and promises no less**. Picture each spec as a funnel. The top is the set of inputs it accepts; the bottom is the set of results it allows. A stronger spec is **wider at the top and narrower at the bottom**.

Rule 2 only looks at B's inputs. What A does on the extra inputs cannot hurt a client of B, because that client never sends them.

Two wrong rules to throw away now:

- **"A precondition makes a spec stronger."** No. A `requires` line is a demand on the client. More demands mean fewer inputs accepted: the spec gets **weaker** (or stays equal, if the new demand refuses no input).
- **"More words make a spec stronger."** No, just as with statements. Check the two parts, never the length.

```quiz
Old spec: `requires: s is not null` / `effects: returns the number of vowels in s`. Which new spec is stronger than the old one?

- [ ] `requires: s is not null, and s has only lower-case letters` / `effects: returns the number of vowels in s` :: More words, but the new words are a demand on the client. `"Hello"` was allowed before and is not now, so the precondition got stronger and the spec got weaker.
- [x] `requires: nothing` / `effects: returns the number of vowels in s, or 0 if s is null`
- [ ] `requires: s is not null` / `effects: returns the number of vowels in s, or -1 if s is empty` :: On `""` the old spec promised `0` (no vowels) and this one promises `-1`. An old client gets an answer it never expected. (The old spec is not stronger either: these two are not comparable.)
- [ ] `requires: s is not null` / `effects: returns a number from 0 to s.length()` :: This allows many more results. `"aaa"` might now give `0`. A wider bottom is a weaker postcondition.

> The second spec accepts every old input and more (null), and on old inputs it promises the same count. Wider top, same bottom: stronger. Adding a `requires` clause narrows the top, so it can only weaken a spec, however many words it adds.
```

Now the postcondition half of the rule, with a worked example from the "satisfies" lesson:

```java
// Spec A   requires: a is not empty
//          effects:  returns the smallest index i such that a[i] is the largest value in a
// Spec B   requires: a is not empty
//          effects:  returns an index i such that a[i] is the largest value in a
```

The preconditions are equal. For `{4, 9, 9}`, A allows only the result `1`, while B allows `1` or `2`. On every input, A's allowed results are among B's. So A is stronger, and strictly so.

A postcondition is a statement about the result, so you can write it as a `boolean` method, the same way you wrote statements in the last lesson.

```code
title: Postconditions as code
hint: "An index" means `0 <= r` and `r < a.length`. Check that first, or `a[r]` crashes for `r = -1`.
hint: For `bAllows`, find the smallest value in `a` with a loop, then return whether `a[r]` equals it. For `aAllows`, also make sure no index after `r` holds that same value.
hint: `aAllows` can start with `if (!bAllows(a, r)) return false;` and then loop `j` from `r + 1` to the end, returning `false` if `a[j] == a[r]`.
Two specs for `indexOfMin`. Both require `a` is not empty.

~~~java
// Spec A   effects: returns the largest index i such that a[i] is the smallest value in a
// Spec B   effects: returns an index i such that a[i] is the smallest value in a
~~~

Write `static boolean bAllows(int[] a, int r)`: true when Spec B's postcondition allows the result `r` for input `a`. Then write `static boolean aAllows(int[] a, int r)` for Spec A.

The checks list, for each array, every `r` from `-1` to `a.length` that your method allows.

~~~starter
static boolean bAllows(int[] a, int r) {
    return false;
}

static boolean aAllows(int[] a, int r) {
    return false;
}
~~~
~~~check
import java.util.*;
java.util.function.BiFunction<int[], Boolean, List<Integer>> allowed = (arr, useA) -> {
    List<Integer> out = new ArrayList<>();
    for (int r = -1; r <= arr.length; r++) if (useA ? aAllows(arr, r) : bAllows(arr, r)) out.add(r);
    return out;
};
Check.check("results bAllows for {3, 1, 1}", List.of(1, 2), () -> allowed.apply(new int[]{3, 1, 1}, false));
Check.check("results bAllows for {5, 5, 5}", List.of(0, 1, 2), () -> allowed.apply(new int[]{5, 5, 5}, false));
Check.check("results bAllows for {2, 8, 4}", List.of(0), () -> allowed.apply(new int[]{2, 8, 4}, false));
Check.check("results aAllows for {3, 1, 1}", List.of(2), () -> allowed.apply(new int[]{3, 1, 1}, true));
Check.check("results aAllows for {5, 5, 5}", List.of(2), () -> allowed.apply(new int[]{5, 5, 5}, true));
Check.check("results aAllows for {-4}", List.of(0), () -> allowed.apply(new int[]{-4}, true));
~~~
~~~solution
static boolean bAllows(int[] a, int r) {
    if (r < 0 || r >= a.length) return false;
    int min = a[0];
    for (int v : a) if (v < min) min = v;
    return a[r] == min;
}

static boolean aAllows(int[] a, int r) {
    if (!bAllows(a, r)) return false;
    for (int j = r + 1; j < a.length; j++) {
        if (a[j] == a[r]) return false;
    }
    return true;
}
~~~
```

Look at your results: every `r` that `aAllows` is also one `bAllows`, and `{3, 1, 1}` shows a result (`1`) that only B allows. Same top, narrower bottom: A is strictly stronger.

## Step 3: Lecture example: four specs for splitString

From Lecture 7. `splitString(text, delim)` splits a string around a delimiter:

```text
splitString("alice,bob,carol", ",")             → ["alice", "bob", "carol"]
splitString("Boston to London to Sochi", " to ") → ["Boston", "London", "Sochi"]
splitString("bandana", "nda")                    → ["ba", "na"]
```

In every option below, the returned array `a` glues back into the original: `a[0] + delim + a[1] + delim + ... + a[a.length - 1]` equals `text`.

```text
Option A   requires: delim is not empty
           effects:  returns a

Option B   requires: delim is not empty
           effects:  returns a where none of a[i] contain substring delim

Option C   requires: text contains delim, and delim is not empty
           effects:  returns a where none of a[i] contain substring delim

Option D   requires: delim is not empty
           effects:  throws NoSplitsException if and only if text does not contain delim;
                     otherwise, returns a where none of a[i] contain substring delim
```

Compare two specs in a fixed order: **preconditions first, then postconditions on the stricter spec's inputs.** Worked example, B against C:

1. Preconditions: C also demands that `text` contains `delim`. C is stricter, so B's precondition is weaker.
2. Postconditions, on C's inputs: both promise the same thing.
3. Wider top, same bottom on C's inputs: **B is stronger than C.**

Client check: code written against C only sends text that contains `delim`. A B implementation handles that text exactly as C promised, so the swap is safe.

```quiz
Using Options A to D above, which claims are true? Select all.

- [x] B is stronger than A.
- [ ] A is stronger than B, because A is easier to satisfy. :: Easier to satisfy means A promises less. A client of B needs pieces without `delim`, and an A implementation does not have to give them. Promising less is weaker.
- [x] B and D are not comparable.
- [x] A and D are not comparable.
- [ ] D is stronger than B, because D also promises an exception. :: Take `splitString("abc", ",")`. B promises an array (it must be `["abc"]`), and D promises `NoSplitsException`. A B client expects an array there, and a D client expects the exception. Neither can replace the other.

> A vs B: same precondition, and B promises one more thing (no piece contains `delim`), so B is stronger. For B vs D and A vs D, the preconditions are equal, and the two specs disagree when `text` does not contain `delim`: an array versus an exception. Neither promise implies the other, so neither spec is stronger.
```

```quiz
Which is stronger, Option C or Option D? (Assume `NoSplitsException` is an unchecked exception.)

- [ ] C :: C has the stricter precondition: it refuses text without `delim`, which D accepts. A stricter precondition can only make a spec weaker.
- [x] D
- [ ] They are equally strong :: D accepts inputs C does not (text without `delim`), so they are not the same funnel.
- [ ] Not comparable :: The postconditions differ only on text without `delim`, and C's clients never send that text. Compare postconditions on the stricter spec's inputs only.

> Preconditions: D accepts more (it also takes text without `delim`). Postconditions on C's inputs, where `text` contains `delim`: D never throws there and promises the same pieces as C. Wider top, same bottom on C's inputs, so D is stronger. D's exception lives only on inputs C never allowed. (Why "unchecked" matters is in the next lesson.)
```

## Step 4: Put it together: the implementer's view

So far you compared specs as a client. Now look from the implementer's side:

**A is stronger than B exactly when every implementation that satisfies A also satisfies B.**

This gives a quick way to show a spec is *strictly* stronger. First use the rule to show A is stronger than B. Then find one implementation that satisfies B but breaks A. It shows B is not also stronger than A, so A is strictly stronger. You did this in the "satisfies" lesson: "returns the smallest index" is stronger than "returns an index of the largest value", and the version that returned the *last* index satisfied the second but broke the first.

Careful: the implementation alone is not enough. It only shows B is not stronger than A. The pair could still be not comparable, like splitString B and D. Always check the rule first.

```code
title: Satisfy A, break B
hint: Read Option A again. What is the only thing it promises about the pieces?
hint: A only promises that the pieces glue back into `text`. It never says how many pieces there are.
hint: An array with one element glues back into that element: `return new String[]{text};`
The starter is a real splitter. It satisfies both Option A and Option B.

Change `splitA` so that it still satisfies **Option A** (the pieces glue back into `text`), but breaks **Option B** (some piece contains `delim`) for at least one input. Step 3 showed B is stronger than A. This one method shows A is not also stronger than B, so B is strictly stronger.

The checks only use a `delim` that is not empty.

~~~starter
import java.util.*;

static String[] splitA(String text, String delim) {
    List<String> parts = new ArrayList<>();
    int start = 0;
    int at = text.indexOf(delim, start);
    while (at >= 0) {
        parts.add(text.substring(start, at));
        start = at + delim.length();
        at = text.indexOf(delim, start);
    }
    parts.add(text.substring(start));
    return parts.toArray(new String[0]);
}
~~~
~~~check
import java.util.*;
String[][] inputs = {{"alice,bob,carol", ","}, {"bandana", "nda"}, {"abc", ","}, {"", ","}};
for (String[] in : inputs) {
    Check.check("satisfies A on splitString(\"" + in[0] + "\", \"" + in[1] + "\"): the pieces glue back", true, () -> {
        String[] got = splitA(in[0], in[1]);
        return got != null && String.join(in[1], got).equals(in[0]);
    });
}
Check.check("breaks B on at least one of those inputs: some piece contains delim", true, () -> {
    for (String[] in : inputs) {
        String[] got = splitA(in[0], in[1]);
        if (got != null) for (String piece : got) if (piece.contains(in[1])) return true;
    }
    return false;
});
~~~
~~~solution
static String[] splitA(String text, String delim) {
    return new String[]{text};
}
~~~
```

Now write the rule itself as code. Model a tiny spec as data:

- `pre` is the set of inputs its precondition accepts.
- `post` maps each accepted input to the set of results it allows.

```java
record Spec(Set<Integer> pre, Map<Integer, Set<Integer>> post) { }

// requires n is even; returns n / 2
Spec half = new Spec(Set.of(0, 2), Map.of(0, Set.of(0), 2, Set.of(1)));
```

```code
title: The rule as code
hint: Rule 1 first: `a.pre()` must contain every input in `b.pre()`. `containsAll` does that in one call.
hint: Rule 2: loop over `b.pre()` only. For each input `x`, every result in `a.post().get(x)` must be in `b.post().get(x)`.
hint: `if (!a.pre().containsAll(b.pre())) return false; for (int x : b.pre()) { if (!b.post().get(x).containsAll(a.post().get(x))) return false; } return true;`
Write `static boolean stronger(Spec a, Spec b)`: true when spec `a` is stronger than or equal to spec `b`, by the two rules of Step 2. `compare` is written for you and uses your method.

~~~starter
import java.util.*;

record Spec(Set<Integer> pre, Map<Integer, Set<Integer>> post) { }

static boolean stronger(Spec a, Spec b) {
    return false;
}

static String compare(Spec a, Spec b) {
    boolean ab = stronger(a, b), ba = stronger(b, a);
    if (ab && ba) return "equivalent";
    if (ab) return "A stronger";
    if (ba) return "B stronger";
    return "not comparable";
}
~~~
~~~check
import java.util.*;
Spec half = new Spec(Set.of(0, 2), Map.of(0, Set.of(0), 2, Set.of(1)));
Spec anyRound = new Spec(Set.of(0, 1, 2, 3), Map.of(0, Set.of(0), 1, Set.of(0, 1), 2, Set.of(1), 3, Set.of(1, 2)));
Spec zeroOnly = new Spec(Set.of(0), Map.of(0, Set.of(0)));
Spec wildExtra = new Spec(Set.of(0, 1, 2), Map.of(0, Set.of(0), 1, Set.of(5, 6, 7), 2, Set.of(1)));
Spec other = new Spec(Set.of(0, 1, 2), Map.of(0, Set.of(0), 1, Set.of(0), 2, Set.of(2)));
Check.check("compare(anyRound, half): wider top, same results on half's inputs", "A stronger", () -> compare(anyRound, half));
Check.check("compare(zeroOnly, half): a stricter precondition", "B stronger", () -> compare(zeroOnly, half));
Check.check("compare(wildExtra, half): anything goes on the extra input 1", "A stronger", () -> compare(wildExtra, half));
Check.check("compare(other, half): wider top, but a different result for 2", "not comparable", () -> compare(other, half));
Check.check("compare(half, half)", "equivalent", () -> compare(half, half));
~~~
~~~solution
import java.util.*;

record Spec(Set<Integer> pre, Map<Integer, Set<Integer>> post) { }

static boolean stronger(Spec a, Spec b) {
    if (!a.pre().containsAll(b.pre())) return false;
    for (int x : b.pre()) {
        if (!b.post().get(x).containsAll(a.post().get(x))) return false;
    }
    return true;
}

static String compare(Spec a, Spec b) {
    boolean ab = stronger(a, b), ba = stronger(b, a);
    if (ab && ba) return "equivalent";
    if (ab) return "A stronger";
    if (ba) return "B stronger";
    return "not comparable";
}
~~~
```

The `wildExtra` case is rule 2's fine print at work: on input 1, which `half` never accepts, `wildExtra` may allow any results at all.

## Recap

- Client's view: a new spec can replace an old one when every old call is still allowed and every answer is one the old spec allowed.
- **A is stronger than B** when A's precondition is weaker or equal, and on B's inputs A's postcondition is stronger or equal. Asks no more, promises no less: wider top, narrower bottom.
- Compare postconditions only on the stricter spec's inputs. Behaviour on extra inputs cannot hurt old clients.
- Adding a `requires` clause makes a spec **weaker** (or leaves it equal), however many words it adds.
- Implementer's view: A is stronger than B when every implementation of A also satisfies B. Once the rule says A is stronger, one implementation of B that breaks A proves A is *strictly* stronger.
- Some pairs, such as splitString B and D, are not comparable.
