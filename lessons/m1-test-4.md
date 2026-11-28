# Good tests and testable code

By the end of this lesson you can spot tests that break the rules of good testing, write code that is easy to test, check how strong a test suite is by breaking the code on purpose, and write JUnit tests that catch five broken versions of a method.

## Step 1: What makes a test good

A test suite is code, and it can be badly written. A good test:

1. **is fast.** The whole suite runs in seconds, so people run it after every change.
2. **is simple.** No loops and no `if`s. A test with its own logic can have its own bugs.
3. **does not copy the code's logic.** If the test works out the expected answer the same way the code does, a wrong idea in the code is also in the test, and the test agrees with it. The expected value should be a fixed number you worked out from the spec.
4. **is readable.** The name says which partition or edge it checks.
5. **is deterministic.** It gives the same result on every run. Random numbers, the clock and the order of a `HashSet` can all change between runs.
6. **does not depend on implementation details.** It only uses what the spec promises, so you can change the code without changing the tests.

Here is a test that breaks some of them. The spec is the entry fee from the last lesson: under 5 is `0`, 5 to 17 is `6`, 18 to 64 is `10`, 65 up is `7`.

```java
@Test
void testEntryFees() {
    for (int age = 0; age < 100; age++) {
        int expected;
        if (age < 5) expected = 0;
        else if (age < 18) expected = 6;
        else if (age < 65) expected = 10;
        else expected = 7;
        assertEquals(expected, entryFee(age));
    }
}
```

```quiz
Which good-testing rules does `testEntryFees` break? Select all.

- [x] It should be simple.
- [x] It should not copy the code's logic.
- [ ] It should be deterministic. :: This test gives the same answer on every run. Nothing random or time-based is involved.
- [ ] It should be fast. :: One hundred quick calls take almost no time. The test is slow to read, not slow to run.

> It breaks two rules. It is not simple: it has a loop and an `if` / `else` chain, so the test is a small program that could have its own bugs. And it copies the code's logic: the chain of `if`s recomputes the fee the same way `entryFee` does, so if the idea is wrong, both are wrong together. Better: a few tiny tests with fixed numbers, one for each group and edge, like `assertEquals(6, entryFee(5))`. Each one is simple, has no logic of its own, and names the edge it checks.
```

A test can also tie itself to the code by checking more than the spec promises. If the spec says only "throws `IllegalArgumentException` if `age < 0`", then a test that also asserts the exact text of the exception message fails on a correct `entryFee` that words the message differently. Check only what the spec says.

## Step 2: Write code that is easy to test

Some code is hard to test, whatever the tests look like. The hard parts are:

- it **prints** its answer instead of returning it, so a test cannot read it
- it reads a **file**, the keyboard or the network
- it reads the **clock** or random numbers, so the answer changes between runs

The fix is the same each time: put the computing in its own method that takes its input as parameters and returns its output. Then a test can call it directly. Keep a thin method around it that does the printing or the reading.

Here is a method that is hard to test, because it needs a real file on disk. Say you want to test the case where the first line is empty:

```java
public boolean hasHeader(String path) throws IOException {
    List<String> lines = Files.readAllLines(Path.of(path));
    return !lines.get(0).isEmpty();
}
```

You would have to create a file just for each test. Split the file reading from the computing:

```java
public List<String> getLines(String path) throws IOException {
    return Files.readAllLines(Path.of(path));
}

public boolean hasHeader(List<String> lines) {
    return !lines.get(0).isEmpty();
}
```

Now `hasHeader` can be tested with `List.of("name,age")` and `List.of("")`, with no files at all. The code is also better designed: each method does one job.

```code
title: Split the printing from the computing
hint: Move the loop that adds up the prices into `totalLine`, and have it return the text instead of printing it.
hint: `totalLine` returns `"Total: " + sum`. The method does not print anything.
hint: Then change `printTotal` to one line: `System.out.println(totalLine(prices));`.
`printTotal` below adds up some prices and prints the result. That makes it hard to test. Write `static String totalLine(int[] prices)` so that it returns the text `printTotal` prints, for example `"Total: 12"`. Then change `printTotal` to print what `totalLine` returns.

~~~starter
static void printTotal(int[] prices) {
    int sum = 0;
    for (int p : prices) sum += p;
    System.out.println("Total: " + sum);
}

static String totalLine(int[] prices) {
    return null;
}
~~~
~~~check
Check.check("totalLine({5, 7})", "Total: 12", () -> totalLine(new int[]{5, 7}));
Check.check("totalLine({})", "Total: 0", () -> totalLine(new int[]{}));
Check.check("totalLine({100})", "Total: 100", () -> totalLine(new int[]{100}));
~~~
~~~solution
static void printTotal(int[] prices) {
    System.out.println(totalLine(prices));
}

static String totalLine(int[] prices) {
    int sum = 0;
    for (int p : prices) sum += p;
    return "Total: " + sum;
}
~~~
```

The clock works the same way. A method that reads the time itself gives a different answer depending on when the test runs. Pass the time in as a parameter instead.

```code
title: Take the clock out
hint: `greetingFor` gets the hour as a parameter, so it never calls `LocalTime.now()`.
hint: Copy the `if` from `greeting` into `greetingFor`, and use the parameter `hour`.
hint: `if (hour < 12) return "Good morning"; return "Good afternoon";` Then `greeting()` can be `return greetingFor(java.time.LocalTime.now().getHour());`.
`greeting` below reads the clock, so a test of it passes in the morning and fails in the afternoon. Write `static String greetingFor(int hour)` that returns the same text for a given hour from `0` to `23`. Then change `greeting` to call it.

~~~starter
static String greeting() {
    int hour = java.time.LocalTime.now().getHour();
    if (hour < 12) return "Good morning";
    return "Good afternoon";
}

static String greetingFor(int hour) {
    return "";
}
~~~
~~~check
Check.check("greetingFor(0)", "Good morning", () -> greetingFor(0));
Check.check("greetingFor(11)", "Good morning", () -> greetingFor(11));
Check.check("greetingFor(12)", "Good afternoon", () -> greetingFor(12));
Check.check("greetingFor(23)", "Good afternoon", () -> greetingFor(23));
~~~
~~~solution
static String greeting() {
    return greetingFor(java.time.LocalTime.now().getHour());
}

static String greetingFor(int hour) {
    if (hour < 12) return "Good morning";
    return "Good afternoon";
}
~~~
```

## Step 3: Test your tests by breaking the code

How do you know your tests are strong enough? Break the code on purpose and see whether a test notices. Change one small thing, such as `<` to `<=`, run the tests, and look. If a test goes red, your tests protect that line. If none do, there is a hole. A broken copy of the code is called a **mutant**. A mutant that no test catches is said to **survive**.

Take this method and a small suite:

```java
// requires: age >= 0
// effects:  returns true if age is 18 or more
static boolean isAdult(int age) {
    return age >= 18;
}
```

Suite: `isAdult(10)` is `false`, `isAdult(40)` is `true`, `isAdult(90)` is `true`. All three pass.

Now try a mutant: change `>=` to `<=`. `isAdult(10)` returns `true`, and the first test goes red. The mutant is **killed**. This suite looks fine so far. But some mutants survive it.

```quiz
Which of these mutants of `isAdult` survive the suite `isAdult(10)` is `false`, `isAdult(40)` is `true`, `isAdult(90)` is `true`? Select all. (A mutant survives when all three tests still pass.)

- [x] `age > 18`
- [x] `age >= 19`
- [ ] `age < 18` :: `isAdult(10)` would return `true`, so the first test fails, and the mutant is killed.
- [ ] `age >= 81` :: `isAdult(40)` would return `false`, so the second test fails, and the mutant is killed.

> `age > 18` and `age >= 19` only differ from the real method at `18`, and no test uses `18`. The suite has no value on the edge, so these two survive. The fix is one more test: `isAdult(18)` is `true` kills both, and `isAdult(17)` is `false` guards the other side.
```

Now do it the other way round. Here is a method and a suite, and your job is to write a mutant that survives. A mutant that survives shows exactly where the suite is weak.

```code
title: Write a surviving mutant
hint: The suite has `20`, `30` and `10` on one side of the edge, and `80` and `90` on the other. No test is near `65`.
hint: Change the comparison or the number a little, so that it only differs from `isSenior` close to the edge.
hint: Try `age > 65`, which differs only at `65`.
`isSenior` returns true for ages 65 and over. The suite tests it on `10`, `20`, `30` (all `false`) and on `80`, `90` (both `true`). Write `static boolean isSeniorMutant(int age)` so that it passes all five tests, but gives a different answer from `isSenior` for at least one age from `0` to `120`.

~~~starter
// requires: age >= 0
// effects:  returns true if age is 65 or more
static boolean isSenior(int age) {
    return age >= 65;
}

static boolean isSeniorMutant(int age) {
    return age >= 65;
}
~~~
~~~check
Check.check("the mutant passes the whole suite (10, 20, 30, 80, 90)", true, () -> {
    int[] ages = {10, 20, 30, 80, 90};
    for (int age : ages) if (isSeniorMutant(age) != isSenior(age)) return false;
    return true;
});
Check.check("the mutant is really different from isSenior for some age 0 to 120", true, () -> {
    for (int age = 0; age <= 120; age++) if (isSeniorMutant(age) != isSenior(age)) return true;
    return false;
});
~~~
~~~solution
static boolean isSenior(int age) {
    return age >= 65;
}

static boolean isSeniorMutant(int age) {
    return age > 65;
}
~~~
```

## Step 4: Put it together: break five postage machines

Now you write real JUnit tests, as a developer would. The method is `Postage.cost(grams)`, the price to mail a letter. You never see the code. You only have the spec:

```text
 1 to 30 g     100 cents
 31 to 50 g    150 cents
 51 to 500 g   150 cents, plus 10 cents for every 50 g, or part of 50 g,
               above 50 g. For example, 100 g costs 160 and 150 g costs 170.
 throws IllegalArgumentException if grams < 1 or grams > 500
```

The grader runs your tests on the correct version and on five broken ones (five mutants). It follows the rules you have just learned:

- A test that fails on the correct version is **invalid** and ignored. The first test in the file is invalid on purpose. Run the quick tests, read the message, and fix it.
- Each broken version must fail at least one of your valid tests. A suite that lets a mutant survive has a hole.

Work in this order:

1. Fix the invalid test.
2. Write the partition table as a comment at the top of the file: the groups of `grams`, including the group that throws.
3. Add one test for each group, then one for each edge on both sides. Read "or part of 50 g" slowly: the price steps up one gram after each multiple of 50. Do not assume the two examples in the spec are a good test plan.
4. Name each test after the group or edge it checks, and keep each test to one assertion.

The grading file holds the broken versions. Do not open it until you pass.

```exercise
title: Catch five broken postage machines
file: src/test/java/practice/specs/PostageTest.java
smoke: practice.specs.PostageSmokeTest
grade: practice.specs.PostageGradeTest
solution: solutions/PostageTest.java
```

## Recap

- Good tests are fast, simple, do not copy the code's logic, are readable, are deterministic and do not depend on implementation details.
- Code is easy to test when its computing is in a method that takes parameters and returns a result. Printing, reading files or input, and reading the clock or random numbers belong in thin methods around it.
- To check your tests, break the code on purpose. A broken copy that no test catches (a surviving mutant) shows where the suite is weak, usually at an edge.
- A good suite catches every mutant of the code it tests, as the postage exercise demands.
