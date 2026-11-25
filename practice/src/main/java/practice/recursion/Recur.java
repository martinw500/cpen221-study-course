package practice.recursion;

/**
 * Recursion practice. No loops anywhere in this file: every method must call
 * itself (or a recursive helper you add). Helpers may take extra parameters.
 */
public final class Recur {
    private Recur() { }

    /**
     * How many times digit d appears in n, written in decimal.
     * requires: n >= 0 and 0 <= d <= 9
     * Example: countDigit(1717, 7) is 2. countDigit(100, 0) is 2. countDigit(0, 0) is 1.
     */
    public static int countDigit(int n, int d) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * True if and only if s reads the same forwards and backwards.
     * The empty string and one-character strings are palindromes.
     */
    public static boolean isPalindrome(String s) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Number of ways to cover a strip of length n with tiles of length 2 and 3,
     * where order matters (2+3 and 3+2 are different).
     * requires: n >= 0. tilings(0) is 1: the empty strip has one tiling, using no tiles.
     * Example: tilings(5) is 2, tilings(1) is 0.
     * Must handle n = 120 in well under a second.
     */
    public static long tilings(int n) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * The first index i with sorted[i] >= x, or sorted.length if every element is less than x.
     * requires: sorted is in non-decreasing order (duplicates allowed).
     * Example: lowerBound({1, 3, 3, 8}, 3) is 1, lowerBound({1, 3, 3, 8}, 4) is 3, lowerBound({1, 3, 3, 8}, 9) is 4.
     * Must be binary search: it must work on an array of a million elements.
     */
    public static int lowerBound(int[] sorted, int x) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * x to the power n.
     * requires: n >= 0
     * Must use O(log n) calls: it must work for n = 1,000,000,000.
     */
    public static double power(double x, int n) {
        throw new UnsupportedOperationException("TODO");
    }
}
