# Course practice: exceptions

This lesson mixes questions from the course (each one is labelled with where it comes from) with a few new ones. Use it after the three exceptions lessons. Nothing new is taught here, and you can do the parts in any order.

## Part 1: Lecture questions

These come from Lecture 4. The first two are short, and the third makes a method compile.

```quiz
From Lecture 4, class activity 1. Is the following code legal?

~~~java
try {
    work();
} finally {
    cleanup();
}
~~~

- [x] Yes
- [ ] No :: A `try` block needs a `catch`, a `finally`, or both. It does not need a `catch` as well.

> A `try` with only a `finally` is legal. It means "run this, and no matter how it ends, run `cleanup()` afterwards". An exception thrown by `work()` is not caught here: `cleanup()` runs, and then the exception keeps travelling up.
```

```quiz
From Lecture 4, class activity 2. Is there anything wrong with the following exception handler as written? Will this code compile?

~~~java
try {
    work();
} catch (Exception e) {
    System.out.println("failed");
} catch (ArithmeticException a) {
    System.out.println("arithmetic");
}
~~~

- [ ] It compiles, and an `ArithmeticException` is caught by the second block. :: Java tries `catch` blocks from the top and uses the first that matches. An `ArithmeticException` is an `Exception`, so the first block takes it.
- [x] It does not compile, because the second `catch` can never run: every `ArithmeticException` is already caught by `catch (Exception e)`.
- [ ] It compiles, but the second block is simply ignored. :: Java does not allow this. A catch block that can never be reached is a compile error, not a warning.

> `ArithmeticException` is a subclass of `Exception`, so the first block already catches it. Java rejects the unreachable second block. Always order catch blocks from the most specific type to the most general.
```

```code
title: Make cat compile
hint: Press Check and read the error. It names the checked exception that nothing handles. `finally` does not count as handling it.
hint: `new RandomAccessFile`, `readLine()` and `close()` can all throw `IOException`. The smallest fix is to declare it, one change to the method's first line.
hint: `public static void cat(File file) throws IOException {`
From Lecture 4, class activity 3. Modify the following `cat` method so that it will compile. (Keep the body as it is.)

~~~starter
import java.io.*;

public static void cat(File file) {
    RandomAccessFile input = null;
    String line = null;
    try {
        input = new RandomAccessFile(file, "r");
        while ((line = input.readLine()) != null) {
            System.out.println(line);
        }
        return;
    } finally {
        if (input != null) {
            input.close();
        }
    }
}
~~~
~~~check
import java.io.*;
import java.nio.file.*;
File[] f = new File[1];
try {
    f[0] = File.createTempFile("cat", ".txt");
    Files.writeString(f[0].toPath(), "hello\nworld\n");
} catch (IOException e) {
    f[0] = null;
}
Check.check("cat prints the file's lines", "hello\nworld\n", () -> Check.capture(() -> { try { cat(f[0]); } catch (Exception e) { System.out.print("exception: " + e); } }));
~~~
~~~solution
import java.io.*;

public static void cat(File file) throws IOException {
    RandomAccessFile input = null;
    String line = null;
    try {
        input = new RandomAccessFile(file, "r");
        while ((line = input.readLine()) != null) {
            System.out.println(line);
        }
        return;
    } finally {
        if (input != null) {
            input.close();
        }
    }
}
~~~
```

## Part 2: Which kind of exception, and does it compile?

```quiz
`b` declares `throws Exception`. Which of these compile? Select all.

~~~java
// A
static void a() {
    throw new Exception("x");
}

// B
static void b() throws Exception {
    throw new Exception("x");
}

// C
static void c() {
    throw new RuntimeException("x");
}

// D
static void d() {
    try {
        b();
    } catch (Exception e) {
        System.out.println("handled");
    }
}

// E
static void e() {
    b();
}
~~~

- [ ] A :: `Exception` is checked, and `a` neither declares nor catches it.
- [x] B
- [x] C
- [x] D
- [ ] E :: `b` can throw a checked exception, and `e` neither catches nor declares it.

> Throwing a checked exception, or calling a method that throws one, needs a `catch` or a `throws`. `RuntimeException` is unchecked, so C needs nothing. D catches the exception from `b`. A and E do neither, so they do not compile.
```

```quiz
Call `outer()`. Each `print` shows its label. What is printed, in order? Type the labels with no spaces, for example `m1i1`.

~~~java
static void inner() {
    print("i1");
    throw new IllegalStateException("x");
}

static void middle() {
    try {
        print("m1");
        inner();
        print("m2");
    } finally {
        print("m3");
    }
    print("m4");
}

static void outer() {
    try {
        middle();
        print("o1");
    } catch (IllegalStateException e) {
        print("o2");
    }
    print("o3");
}
~~~

= m1i1m3o2o3
hint: `inner` throws, so everything after it in `middle`'s `try` is skipped. Does `finally` still run?
hint: After `middle`'s `finally` runs, the exception is still on its way up. Where is it caught?
> `m1`, then `inner` prints `i1` and throws. `m2` is skipped. `middle` has no `catch`, but its `finally` runs: `m3`. The exception leaves `middle`, so `m4` and `o1` are skipped. `outer`'s `catch` matches: `o2`. Then the program carries on normally: `o3`.
```

## Part 3: PR1.2, a checked exception inside a search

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

- [ ] No, because `search` calls a method that throws a checked exception, so it must declare it too. :: That is only true if the exception can escape. Here the `catch` block handles it, so nothing escapes.
- [x] Yes, because `UnsortedException` is caught inside `search`, so it never escapes and nothing needs declaring.
- [ ] No, because a `catch` block may not return a value. :: A `catch` block may return, like any other block.
- [ ] Yes, but only because the precondition guarantees that `checkSorted` never throws. :: The compiler does not read preconditions. It compiles because the exception is caught.

> The compiler's rule is only about whether a checked exception can escape the method. A `catch` for it means it cannot, so no `throws` is needed. Preconditions are not part of that check.
```

```quiz
From PR1.2, part 2. Suppose the `try` and `catch` were deleted, leaving `checkSorted(data);` as the first statement of `search`. What would have to change?

- [ ] Nothing. `UnsortedException` is thrown by `checkSorted`, not by `search`. :: A method that calls something that can throw a checked exception is affected too: the exception travels through it.
- [ ] `search` would have to declare `throws UnsortedException`, but its callers would be unaffected, since they do not call `checkSorted` themselves. :: Declaring spreads. Every caller of `search` must now also catch or declare it.
- [x] `search` would have to declare `throws UnsortedException`, and then every caller of `search` would have to catch or declare it too, even though the precondition already promises a sorted array.
- [ ] Nothing would compile: a checked exception must be caught, and may not be passed on with `throws`. :: Passing it on with `throws` is exactly the second legal way to handle it.

> A checked exception that escapes a method must be declared, and then it is a problem for every caller. Here that is a lot of extra code to handle a failure the precondition says cannot happen.
```

```quiz
From PR1.2, part 3. Should `search` check that `data` is sorted at all?

- [ ] Yes, because an implementation is obliged to detect violations of its own precondition. :: The opposite: when a precondition is broken, the spec promises nothing, so the implementation is not obliged to check.
- [ ] No, because a method may never throw an exception unless its specification says that it does. :: Methods may throw in many ways. The reason not to check here is different.
- [ ] Yes, because checking is the only way this method can avoid returning a wrong answer on an unsorted array. :: On an unsorted array the spec allows any answer, so a "wrong" answer would not break the spec.
- [x] No, because verifying that `data` is sorted examines every element, which costs more than the search it is protecting.

> Binary search looks at about log n elements. Checking that the array is sorted looks at all n. A precondition exists exactly so that the caller takes responsibility and the method does not pay for the check.
```

## Part 4: PR1.4, the DNA datatype

From PR1.4 and Lab 2. A `DNA` object wraps a nucleotide sequence given as a `String`.

- The nucleotides are the characters `A`, `C`, `G` and `T`.
- Any other character is **junk**. Junk stays in the sequence, but is ignored when the sequence is split into codons.
- A **codon** is a group of three consecutive nucleotides, with junk skipped. `"ACGT-!BAG"` contains two codons: `"ACG"` and `"TAG"`.

You build the class in three steps. The tool `"ACGT".indexOf(c) >= 0` is `true` exactly when the character `c` is a nucleotide.

```code
mode: class
title: DNA, part 1: the constructor
hint: Count the nucleotides first. Loop over the positions of `sequence` with `charAt(i)`, and count the characters `c` where `"ACGT".indexOf(c) >= 0`.
hint: A bad sequence is `null`, or a count that is `0` or not a multiple of 3 (`count % 3 != 0`). Check `null` before you call anything on `sequence`.
hint: `if (sequence == null) { throw new IllegalArgumentException("sequence is null"); }`, then count, then `if (count == 0 || count % 3 != 0) { throw new IllegalArgumentException("..." + sequence); }`
From PR1.4, task 1 (the DNA datatype from Lab 2). Write the constructor `DNA(String sequence)`. It stores the sequence (junk and all). It throws `IllegalArgumentException` if `sequence` is `null`, or if the number of nucleotides in it is zero or is not a multiple of three. So `"ATCGAA"` and `"ACGT-!BAG"` are accepted, while `"ACGT"`, `"---"` and `"ATCGAxbTTz"` are rejected. `sequence()` already returns what was stored.

~~~starter
class DNA {
    private final String sequence;

    DNA(String sequence) {
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }
}
~~~
~~~check
import java.util.concurrent.Callable;
import java.util.function.Function;
Function<Callable<Object>, String> attempt = c -> { try { return "returns " + c.call(); } catch (Throwable e) { return "throws " + e.getClass().getSimpleName(); } };
Check.check("new DNA(\"ATCGAA\").sequence()", "returns ATCGAA", () -> attempt.apply(() -> new DNA("ATCGAA").sequence()));
Check.check("new DNA(\"ACGT-!BAG\").sequence() keeps the junk", "returns ACGT-!BAG", () -> attempt.apply(() -> new DNA("ACGT-!BAG").sequence()));
Check.check("new DNA(null)", "throws IllegalArgumentException", () -> attempt.apply(() -> new DNA(null).sequence()));
Check.check("new DNA(\"ACGT\") (4 nucleotides)", "throws IllegalArgumentException", () -> attempt.apply(() -> new DNA("ACGT").sequence()));
Check.check("new DNA(\"---\") (no nucleotides)", "throws IllegalArgumentException", () -> attempt.apply(() -> new DNA("---").sequence()));
Check.check("new DNA(\"ATCGAxbTTz\") (7 nucleotides)", "throws IllegalArgumentException", () -> attempt.apply(() -> new DNA("ATCGAxbTTz").sequence()));
~~~
~~~solution
class DNA {
    private final String sequence;

    DNA(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if ("ACGT".indexOf(sequence.charAt(i)) >= 0) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }
}
~~~
```

```code
mode: class
title: DNA, part 2: count a nucleotide
hint: This is the same counting loop as the constructor, but it counts only the characters equal to `c`.
hint: If `c` is not one of `A`, `C`, `G`, `T`, the answer is `0`. Counting characters equal to `c` already gives `0` for `'X'`, but junk such as `'-'` can be in the sequence, so check `c` first.
hint: `if ("ACGT".indexOf(c) < 0) { return 0; }` then loop with `if (sequence.charAt(i) == c) count++;`
From PR1.4, task 2. Write `int nucleotideCount(char c)`. It returns the number of times `c` occurs in the sequence, and `0` if `c` is not one of `A`, `C`, `G` or `T`. For `"ATCGAA"`, `nucleotideCount('A')` is `3` and `nucleotideCount('X')` is `0`. The constructor is already done for you.

~~~starter
class DNA {
    private final String sequence;

    DNA(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if ("ACGT".indexOf(sequence.charAt(i)) >= 0) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }

    int nucleotideCount(char c) {
        return 0;
    }
}
~~~
~~~check
Check.check("\"ATCGAA\": count of 'A'", 3, () -> new DNA("ATCGAA").nucleotideCount('A'));
Check.check("\"ATCGAA\": count of 'C'", 1, () -> new DNA("ATCGAA").nucleotideCount('C'));
Check.check("\"ATCGAA\": count of 'X'", 0, () -> new DNA("ATCGAA").nucleotideCount('X'));
Check.check("\"ACGT-!BAG\": count of 'G'", 2, () -> new DNA("ACGT-!BAG").nucleotideCount('G'));
Check.check("\"ACGT-!BAG\": count of '-' (junk)", 0, () -> new DNA("ACGT-!BAG").nucleotideCount('-'));
~~~
~~~solution
class DNA {
    private final String sequence;

    DNA(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if ("ACGT".indexOf(sequence.charAt(i)) >= 0) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }

    int nucleotideCount(char c) {
        if ("ACGT".indexOf(c) < 0) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if (sequence.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }
}
~~~
```

```code
mode: class
title: DNA, part 3: the distinct codons
hint: First build a string with only the nucleotides, by going through `sequence` and adding each character that `"ACGT".indexOf(c) >= 0` accepts.
hint: Then walk that string in steps of 3 (`i += 3`) and add `clean.substring(i, i + 3)` to a `HashSet<String>`. The set keeps each codon once.
hint: `Set<String> codons = new HashSet<>(); for (int i = 0; i < clean.length(); i += 3) { codons.add(clean.substring(i, i + 3)); } return codons;`
From PR1.4, task 3. Write `Set<String> codonSet()`. It returns a set holding every distinct codon of the sequence. For `"ATCGAA"` this is `{"ATC", "GAA"}`, for `"AAAAAA"` it is `{"AAA"}`, and for `"ACGT-!BAG"` it is `{"ACG", "TAG"}`. Because the constructor already guarantees the count of nucleotides is a multiple of three, you never meet a partial codon.

~~~starter
import java.util.*;

class DNA {
    private final String sequence;

    DNA(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if ("ACGT".indexOf(sequence.charAt(i)) >= 0) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }

    Set<String> codonSet() {
        return new HashSet<>();
    }
}
~~~
~~~check
import java.util.*;
Check.check("codonSet of \"ATCGAA\"", Set.of("ATC", "GAA"), () -> new DNA("ATCGAA").codonSet());
Check.check("codonSet of \"AAAAAA\"", Set.of("AAA"), () -> new DNA("AAAAAA").codonSet());
Check.check("codonSet of \"ACGT-!BAG\"", Set.of("ACG", "TAG"), () -> new DNA("ACGT-!BAG").codonSet());
Check.check("codonSet of \"A-C-G-A-C-G\"", Set.of("ACG"), () -> new DNA("A-C-G-A-C-G").codonSet());
~~~
~~~solution
import java.util.*;

class DNA {
    private final String sequence;

    DNA(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (int i = 0; i < sequence.length(); i++) {
            if ("ACGT".indexOf(sequence.charAt(i)) >= 0) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    String sequence() {
        return sequence;
    }

    Set<String> codonSet() {
        String clean = "";
        for (int i = 0; i < sequence.length(); i++) {
            char c = sequence.charAt(i);
            if ("ACGT".indexOf(c) >= 0) {
                clean += c;
            }
        }
        Set<String> codons = new HashSet<>();
        for (int i = 0; i < clean.length(); i += 3) {
            codons.add(clean.substring(i, i + 3));
        }
        return codons;
    }
}
~~~
```

## Recap

- A `try` can have a `finally` and no `catch`. Catch blocks go from the most specific type to the most general, or the later ones are unreachable.
- A checked exception that escapes a method must be declared, and then every caller must handle it too. Catching it inside means no `throws` is needed.
- A precondition is the caller's job. An implementation need not check it, especially when the check would cost more than the work itself.
- A constructor can throw to refuse bad input, so an object that exists is always valid.
