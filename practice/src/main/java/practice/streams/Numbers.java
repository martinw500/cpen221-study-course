package practice.streams;

import java.util.List;
import java.util.Optional;

/**
 * Short stream drills. Each method is one pipeline: no loops, no local variables.
 */
public final class Numbers {
    private Numbers() { }

    /** The even values, in the same order. */
    public static List<Integer> evens(List<Integer> nums) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Each value doubled, in the same order. */
    public static List<Integer> doubled(List<Integer> nums) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * The sum of the values. An empty list sums to 0.
     * {@code mapToInt} then {@code sum} is the direct way.
     */
    public static int sum(List<Integer> nums) {
        throw new UnsupportedOperationException("TODO");
    }

    /** The first value strictly greater than {@code limit}, or empty. */
    public static Optional<Integer> firstOver(List<Integer> nums, int limit) {
        throw new UnsupportedOperationException("TODO");
    }
}
