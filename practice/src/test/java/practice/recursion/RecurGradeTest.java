package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class RecurGradeTest {
    @Test
    void noLoops() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/recursion/Recur.java")).replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", "");
        assertEquals(2, Recur.countDigit(1717, 7), "write the methods first; this check is about how");
        assertFalse(src.matches("(?s).*\\b(for|while)\\s*\\(.*"), "no loops: use recursion");
    }

    @Test
    void countDigitEdges() {
        assertEquals(1, Recur.countDigit(0, 0), "0 is written with one digit, 0");
        assertEquals(0, Recur.countDigit(0, 5));
        assertEquals(2, Recur.countDigit(100, 0), "zeros inside the number count");
        assertEquals(1, Recur.countDigit(5, 5), "one digit");
        assertEquals(3, Recur.countDigit(Integer.MAX_VALUE, 4), "2147483647");
        assertEquals(0, Recur.countDigit(1234, 9));
    }

    @Test
    void palindromeEdges() {
        assertTrue(Recur.isPalindrome(""), "empty string");
        assertTrue(Recur.isPalindrome("a"));
        assertTrue(Recur.isPalindrome("abba"), "even length");
        assertFalse(Recur.isPalindrome("ab"));
        assertFalse(Recur.isPalindrome("abca"), "ends match, middle does not");
    }

    @Test
    void tilingsBaseCases() {
        assertEquals(1, Recur.tilings(0), "the empty strip has one tiling");
        assertEquals(0, Recur.tilings(1), "no tile fits in length 1");
        assertEquals(1, Recur.tilings(4), "only 2+2");
        assertEquals(3, Recur.tilings(7), "2+2+3, 2+3+2, 3+2+2");
        assertEquals(12, Recur.tilings(12));
    }

    @Test
    void tilingsIsFastForLargeN() {
        long expected = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> Recur.tilings(120),
                "too slow: remember answers you already computed (memoization)");
        assertEquals(slowTruth(120), expected);
    }

    private static long slowTruth(int n) {     // bottom-up table, independent check
        long[] t = new long[n + 1];
        t[0] = 1;
        IntStream.rangeClosed(1, n).forEach(i -> t[i] = (i >= 2 ? t[i - 2] : 0) + (i >= 3 ? t[i - 3] : 0));
        return t[n];
    }

    @Test
    void lowerBoundEdges() {
        assertEquals(0, Recur.lowerBound(new int[] {}, 3), "empty array: the length, 0");
        assertEquals(0, Recur.lowerBound(new int[] {7}, 7));
        assertEquals(1, Recur.lowerBound(new int[] {7}, 8));
        assertEquals(0, Recur.lowerBound(new int[] {7}, -1), "smaller than everything: 0");
        int[] dups = {2, 2, 2, 2, 5};
        assertEquals(0, Recur.lowerBound(dups, 2), "first of many duplicates");
        assertEquals(4, Recur.lowerBound(dups, 3));
    }

    @Test
    void lowerBoundMillion() {
        int[] big = IntStream.range(0, 1_000_000).map(i -> 2 * i).toArray();
        assertEquals(500_000, Recur.lowerBound(big, 1_000_000), "a linear recursion overflows the stack here");
        assertEquals(500_000, Recur.lowerBound(big, 999_999), "odd x: the next even one");
        assertEquals(1_000_000, Recur.lowerBound(big, 5_000_000));
    }

    @Test
    void powerEdges() {
        assertEquals(1.0, Recur.power(5, 0), 1e-12, "anything to the 0 is 1");
        assertEquals(-8.0, Recur.power(-2, 3), 1e-12, "odd power keeps the sign");
        assertEquals(0.25, Recur.power(0.5, 2), 1e-12);
    }

    @Test
    void powerHuge() {
        double r = assertTimeoutPreemptively(Duration.ofMillis(200), () -> Recur.power(1.0, Integer.MAX_VALUE),
                "compute power(x, n/2) ONCE and square it; two calls per level is about 2n calls");
        assertEquals(1.0, r, 1e-12);
    }
}
