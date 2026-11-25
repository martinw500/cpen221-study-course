package practice.recursion;

import java.util.HashMap;
import java.util.Map;

public final class Recur {
    private Recur() { }

    public static int countDigit(int n, int d) {
        int here = (n % 10 == d) ? 1 : 0;          // does the last digit match?
        if (n < 10) return here;                   // base case: one digit (0 is the digit 0)
        return here + countDigit(n / 10, d);       // plus the count in the rest
    }

    public static boolean isPalindrome(String s) {
        if (s.length() <= 1) return true;          // base case
        if (s.charAt(0) != s.charAt(s.length() - 1)) return false;
        return isPalindrome(s.substring(1, s.length() - 1));   // strip both ends
    }

    // memoization: remember answers so each n is computed once
    private static final Map<Integer, Long> MEMO = new HashMap<>();

    public static long tilings(int n) {
        if (n < 0) return 0;                       // overshot: not a tiling
        if (n == 0) return 1;                      // exactly covered: one tiling
        if (MEMO.containsKey(n)) return MEMO.get(n);
        long answer = tilings(n - 2) + tilings(n - 3);   // first tile is a 2 or a 3
        MEMO.put(n, answer);
        return answer;
    }

    public static int lowerBound(int[] sorted, int x) {
        return lowerBound(sorted, x, 0, sorted.length);
    }

    /** The answer is somewhere in [lo, hi]. */
    private static int lowerBound(int[] sorted, int x, int lo, int hi) {
        if (lo == hi) return lo;                   // one candidate left
        int mid = (lo + hi) / 2;
        if (sorted[mid] >= x) return lowerBound(sorted, x, lo, mid);   // mid might be it
        return lowerBound(sorted, x, mid + 1, hi);                     // mid is too small
    }

    public static double power(double x, int n) {
        if (n == 0) return 1;
        double half = power(x, n / 2);             // one call, not two
        return n % 2 == 0 ? half * half : half * half * x;
    }
}
