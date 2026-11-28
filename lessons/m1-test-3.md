# Black-box, glass-box and coverage

By the end of this lesson you can tell tests written from the spec (black-box) from tests written from the code (glass-box), count the statements, branches and paths a test set reaches, and explain why 100% coverage still does not prove a method correct.

## Step 1: Black-box and glass-box

In the last lesson you chose test inputs from the spec alone: groups, edges, and what the spec promises. That is **black-box** testing. You treat the method as a closed box. Your tests work for any correct implementation, because they only use what the spec says.

A **glass-box** test (also called white-box) picks inputs by reading the code too. You can see inside the box. Here is a method with a bug that no spec-based plan would find:

```java
// requires: n >= 0
// effects:  returns 0 + 1 + 2 + ... + n
static int triangle(int n) {
    if (n == 42) return 0;          // a leftover from debugging
    return n * (n + 1) / 2;
}
```

Black-box tests pick `0`, `1`, `2`, `10` and a big number, and all of them pass. The spec gives no reason to try `42`. Someone reading the code sees `n == 42` and adds a test for it.

Glass-box changes **which inputs** you choose. It does not change **what you expect**. The expected value for `triangle(42)` is `903`, because the spec says so. If you ran the code to get the expected value, you would copy the bug into the test.

```quiz
Which of these tests are glass-box? Select all.

- [ ] "I split `n` into 0, 1 and bigger, and tested one number from each group." :: The groups came from the spec alone, so this is black-box.
- [x] "I saw `if (n == 42)` in the code, so I added a test for 42."
- [x] "I looked at the code and picked inputs so that every line runs at least once."
- [ ] "The spec says `requires: n >= 0`, so I tested `0`, the smallest allowed value." :: An edge of the spec, found without looking at the code. Black-box.

> A test is glass-box when the code, not only the spec, helped you pick the input. Both kinds are useful. Black-box covers everything the spec promises. Glass-box finds the special cases that only the code knows about.
```

```code
title: The glass-box test for triangle
hint: Read the code of `triangle` above. Which input does it treat in a special way?
hint: The input is `42`. The expected value comes from the spec, `0 + 1 + ... + 42`, not from what the code returns.
hint: `n * (n + 1) / 2` with `n = 42` is `42 * 43 / 2`. Return `new int[]{42, 903}`.
Write `static int[] glassBoxTest()` that returns one test for `triangle` as `{n, expected}`. It must be valid (it meets `n >= 0` and `expected` is what the spec says), and it must fail on the buggy `triangle` above.

~~~starter
static int[] glassBoxTest() {
    return new int[]{10, 55};
}
~~~
~~~check
Check.check("your test is valid", "valid", () -> {
    int[] r = glassBoxTest();
    if (r.length != 2) return "it needs exactly 2 numbers: n, expected";
    if (r[0] < 0 || r[0] > 60000) return "n must be from 0 to 60000";
    int spec = r[0] * (r[0] + 1) / 2;
    return r[1] == spec ? "valid" : "the spec says triangle(" + r[0] + ") is " + spec + ", not " + r[1];
});
Check.check("the buggy triangle fails your test", true, () -> { int[] r = glassBoxTest(); return r.length == 2 && (r[0] == 42 ? 0 : r[0] * (r[0] + 1) / 2) != r[1]; });
~~~
~~~solution
static int[] glassBoxTest() {
    return new int[]{42, 903};
}
~~~
```

## Step 2: Statement and branch coverage

How do you know your tests have reached all the code? **Coverage** measures how much of the code your tests ran. Two common kinds:

- **Statement coverage**: every statement ran at least once.
- **Branch coverage**: every decision (every `if` condition) was true at least once and false at least once.

A **branch** is one outcome of a decision. An `if` has two: true and false. Here is a method from a payment app:

```java
// A wallet that holds some money
public boolean pay(int cost) {
    if (cost <= this.money) {
        this.money -= cost;
        return true;
    }
    return false;
}
```

The test `new DebitWallet(100).pay(10)` runs the condition, the subtraction and `return true`. It never reaches `return false`. A second test, `new DebitWallet(0).pay(10)`, reaches it. Now every statement has run.

```quiz
How many tests does `pay` need for every statement to run at least once?

= 2
hint: One test ends at `return true`. What reaches the last line?

> Two. A wallet with enough money runs the `if` body and `return true`. A wallet without enough money skips the body and reaches `return false`. No single call can do both.
```

Statement coverage can hide a missed branch. When an `if` has no `else`, one test can run every statement and still never make the condition false:

```java
static int fee(int balance) {
    int fee = 5;
    if (balance < 1000) fee = fee + 2;     // only runs when the condition is true
    return fee;
}
```

`fee(500)` runs every statement, but the condition was only ever true. Branch coverage also needs a test where it is false.

```code
title: The missing branch
hint: The condition is `balance < 1000`. You need it to be false.
hint: Pick any balance that is not less than 1000.
hint: Return `1000` or `5000`.
The test `fee(500)` has 100% statement coverage of `fee` above, but not 100% branch coverage. Write `static int otherBalance()` that returns a balance for a second test, so that the two tests together cover both branches of `balance < 1000`.

~~~starter
static int otherBalance() {
    return 500;
}
~~~
~~~check
Check.check("your balance makes the condition false", false, () -> otherBalance() < 1000);
~~~
~~~solution
static int otherBalance() {
    return 2000;
}
~~~
```

## Step 3: Path coverage, and why it can't be total

A **path** is one complete route through a method, from the start to a `return`: the list of decisions it took. **Path coverage** asks that every path ran. It is stricter than branch coverage, because it also asks about combinations of decisions.

Here is another wallet. It can pay with credit, or with cash:

```java
public boolean pay(int cost, boolean useCredit) {
    if (useCredit) {
        if (enoughCredit) {          // true if the credit limit covers cost
            return true;             // paid with credit
        }
    }
    if (enoughCash) {                // true if the cash covers cost
        return true;                 // paid with cash
    }
    return false;                    // could not pay
}
```

Three tests give 100% branch coverage. For example: use credit and have enough credit; use credit, not enough credit, enough cash; do not use credit and not enough cash. But many routes through the method have still not run.

To count paths, follow each decision. Two `if`s in a row, with no way to skip, give 2 times 2 = 4 paths. Real code has some combinations that cannot happen, such as the inner `if (enoughCredit)` after `useCredit` is false: it is never asked.

```quiz
How many different paths are there through the `pay(int cost, boolean useCredit)` method above?

= 5
hint: Start with `useCredit` true. The credit check can succeed or fail, and if it fails the cash check can succeed or fail. Then `useCredit` false: how many?

> Five. With `useCredit` true: pay with credit; or fail credit and pay with cash; or fail credit and fail cash. With `useCredit` false: pay with cash; or fail cash. That is 3 + 2. The naive count of 2 * 2 * 2 = 8 is too many, because `enoughCredit` is never asked when `useCredit` is false.
```

Counting paths gets out of hand quickly. Every independent `if` in a row doubles the number of paths. A loop is worse: a loop with an `if` in its body has a different path for each number of times it runs, and it can run any number of times. So **100% path coverage is usually impossible**, and branch coverage is the goal most teams aim for.

```code
title: Path explosion
hint: Each `if` doubles the count: 0 ifs give 1 path, 1 gives 2, 2 gives 4.
hint: The answer is 2 to the power `k`: start with `1` and double it `k` times in a loop.
hint: For `k = 40` the answer is bigger than the largest `int`, so keep the running answer in a `long`: `long paths = 1;`.
Write `static long pathCount(int k)`. It returns the number of paths through a method with `k` independent `if`s in a row, and no other branching. It requires `0 <= k <= 60`.

For example, `pathCount(3)` is `8`.

~~~starter
static long pathCount(int k) {
    return 0;
}
~~~
~~~check
Check.check("pathCount(0)", 1L, () -> pathCount(0));
Check.check("pathCount(1)", 2L, () -> pathCount(1));
Check.check("pathCount(3)", 8L, () -> pathCount(3));
Check.check("pathCount(10)", 1024L, () -> pathCount(10));
Check.check("pathCount(40)", 1099511627776L, () -> pathCount(40));
~~~
~~~solution
static long pathCount(int k) {
    long paths = 1;
    for (int i = 0; i < k; i++) paths = paths * 2;
    return paths;
}
~~~
```

## Step 4: Coverage measures what ran, not what was checked

Coverage tells you which code your tests **ran**. It does not tell you whether they **checked the answers**. A test with no assertion can give full coverage and check nothing:

```java
@Test
void runsTheParser() {
    parse("UBC_EXCHANGE|4");      // runs the code, never looks at the result
}
```

Even a suite with good assertions can miss a bug that depends on one particular value. Look at this method:

```java
static int ratio(int a, int z) {
    int x = 5;
    if (a <= 1) x = a - 1;
    return z / x;
}
```

The two tests `ratio(0, 10)` and `ratio(7, 10)` make the condition true once and false once. Every statement ran, every branch ran, and both tests pass.

```quiz
Those two tests give 100% statement and branch coverage of `ratio`. Which value of `a` still makes the method crash?

= 1
hint: The crash is a division by zero. When can `x` be `0`?

> `a = 1`: the condition `a <= 1` is true, so `x` becomes `1 - 1 = 0`, and `z / 0` throws `ArithmeticException`. The tests used `0` (condition true) and `7` (condition false), so both branches ran, but never with the one value that breaks the code. Coverage makes you walk through the code. It does not make you try the right values.
```

A good habit is to check that your tests can fail. Break the code on purpose and see if a test goes red. A test that cannot fail is not testing anything.

```code
title: Make the test able to fail
hint: Press Check once. The test passes today, which is the problem: it does not check anything.
hint: You need one assertion that compares `abs(-5)` with the right answer. Use the `assertEq` helper that is already in the editor.
hint: `assertEq(5, abs(-5));`. The expected value comes first, and it is the true absolute value, not what the buggy code returns.
`abs` below is buggy. `testAbs` runs it on two inputs, which is full coverage of `abs`, but it has no assertion, so it stays green. Add one assertion to `testAbs` so that the test fails and exposes the bug. Do not change `abs`.

~~~starter
static void assertEq(int expected, int actual) {
    if (expected != actual) {
        throw new AssertionError("expected: <" + expected + "> but was: <" + actual + ">");
    }
}

// requires: nothing
// effects:  returns the absolute value of n
static int abs(int n) {
    if (n < 0) return -n - 1;     // buggy
    return n;
}

static void testAbs() {
    abs(-5);
    abs(7);
}
~~~
~~~check
java.util.function.Supplier<String> run = () -> {
    try { testAbs(); return "passed"; }
    catch (AssertionError err) { return String.valueOf(err.getMessage()); }
};
Check.check("running testAbs() on the buggy abs", "fails", () -> run.get().equals("passed") ? "passes (green)" : "fails");
Check.check("the true answer is first (expected), what abs returned is second", "yes", () -> {
    String msg = run.get();
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("expected: <(\\d+)> but was: <(-?\\d+)>").matcher(msg);
    return m.matches() && Integer.parseInt(m.group(2)) == Integer.parseInt(m.group(1)) - 1 ? "yes" : "no, the failure said: " + msg;
});
~~~
~~~solution
static void assertEq(int expected, int actual) {
    if (expected != actual) {
        throw new AssertionError("expected: <" + expected + "> but was: <" + actual + ">");
    }
}

static int abs(int n) {
    if (n < 0) return -n - 1;     // buggy
    return n;
}

static void testAbs() {
    assertEq(5, abs(-5));
    abs(7);
}
~~~
```

## Step 5: Put it together: reach every branch

Here is a method and its spec. You need to choose the smallest set of tests that makes every decision go both ways.

```java
// requires: kg >= 0
// effects:  starts at 4. If kg > 10, adds 6. If rush is true, doubles the total.
//           If rush is false and kg > 30, takes 1 off.
static int courierFee(int kg, boolean rush) {
    int fee = 4;
    if (kg > 10) fee = fee + 6;
    if (rush) {
        fee = fee * 2;
    } else {
        if (kg > 30) fee = fee - 1;
    }
    return fee;
}
```

A row is `{kg, rush, expected}`, where `rush` is `1` for true and `0` for false. The page runs your rows on a copy of `courierFee` that counts which branches ran. It names the branches your rows never reached, and any invalid row.

```code
title: Full branch coverage
hint: Press Check and read which branches were never run. The names say which decision and which outcome.
hint: One row can make several decisions at once. A row with `rush` false and a very large `kg` goes through three decisions.
hint: Try `{40, 0, 9}`, `{5, 0, 4}` and `{20, 1, 20}`. Work out each expected value from the spec before you trust it.
Write `static int[][] tests()` that returns rows `{kg, rush, expected}` so that every branch of every decision in `courierFee` runs at least once. Every row must be valid: `kg >= 0`, `rush` is `0` or `1`, and `expected` is the fee the spec gives. Use as few rows as you can: 3 are enough.

For example, the row `{5, 0, 4}` says `courierFee(5, false)` should be `4`.

~~~starter
static int[][] tests() {
    return new int[][]{
        // {kg, rush (1 or 0), expected}
    };
}
~~~
~~~check
import java.util.*;
import java.util.function.*;
int[][] rows = tests();
boolean[] hit = new boolean[6];
String[] names = {"kg > 10 was never true", "kg > 10 was never false", "rush was never true", "rush was never false", "kg > 30 was never true", "kg > 30 was never false"};
BiFunction<Integer, Integer, Integer> counted = (kg, rush) -> {
    int fee = 4;
    if (kg > 10) { hit[0] = true; fee = fee + 6; } else { hit[1] = true; }
    if (rush == 1) { hit[2] = true; fee = fee * 2; }
    else {
        hit[3] = true;
        if (kg > 30) { hit[4] = true; fee = fee - 1; } else { hit[5] = true; }
    }
    return fee;
};
BiFunction<Integer, Integer, Integer> truth = (kg, rush) -> {
    int fee = 4;
    if (kg > 10) fee = fee + 6;
    if (rush == 1) fee = fee * 2; else if (kg > 30) fee = fee - 1;
    return fee;
};
List<String> bad = new ArrayList<>();
for (int i = 0; i < rows.length; i++) {
    int[] r = rows[i];
    if (r.length != 3) bad.add("row " + (i + 1) + " needs exactly 3 numbers: kg, rush, expected");
    else if (r[0] < 0) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": breaks the precondition kg >= 0");
    else if (r[1] != 0 && r[1] != 1) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": rush must be 0 or 1");
    else if (r[2] != truth.apply(r[0], r[1])) bad.add("row " + (i + 1) + " " + Arrays.toString(r) + ": the fee is " + truth.apply(r[0], r[1]) + ", not " + r[2]);
    else counted.apply(r[0], r[1]);
}
Check.check("invalid rows", "none", () -> bad.isEmpty() ? "none" : String.join("; ", bad));
List<String> missing = new ArrayList<>();
for (int i = 0; i < 6; i++) if (!hit[i]) missing.add(names[i]);
Check.check("branches your valid rows never reached", "none", () -> missing.isEmpty() ? "none" : String.join("; ", missing));
Check.check("rows used (3 are enough)", 3, () -> rows.length);
~~~
~~~solution
static int[][] tests() {
    return new int[][]{
        {40, 0, 9},
        {5, 0, 4},
        {20, 1, 20}
    };
}
~~~
```

## Recap

- **Black-box** tests are chosen from the spec alone. **Glass-box** tests are chosen with the code in view, for example to reach a special case like `if (n == 42)`. In both, the expected answer comes from the spec.
- **Statement coverage**: every statement ran. **Branch coverage**: every decision went both ways. Branch coverage is stricter, because an `if` with no `else` can be fully covered by statements while its false side never ran.
- **Path coverage** asks for every route through the method. Every `if` in a row doubles the count, and loops make it unlimited, so it is usually impossible to reach.
- Coverage measures what **ran**, not what was **checked**. A test without an assertion can reach every line, and a bug that needs one particular value (like `a = 1`) can hide behind 100% branch coverage.
- To trust a test, break the code on purpose and see that the test fails.
