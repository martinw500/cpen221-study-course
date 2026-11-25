package practice.specs;

/**
 * A sensor records one int reading per hour. Implement each method so it does
 * exactly what its spec says, for every input its precondition allows.
 *
 * <p>The tests never call a method with an input its precondition forbids. What
 * a method does on such an input is not specified, so nothing is checked there.
 *
 * <p>No method here modifies {@code readings}.
 */
public final class Readings {
    private Readings() { }

    /**
     * requires: readings is not null and not empty
     * effects:  returns the mean of the readings, exactly as a double would
     *           compute it. The mean of {1, 2} is 1.5.
     */
    public static double average(int[] readings) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: readings is not null
     * effects:  returns the sum of r * r over every reading r, with no overflow.
     *           Returns 0 when readings is empty.
     */
    public static long sumOfSquares(int[] readings) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: readings is not null and not empty
     * effects:  returns the smallest index i such that readings[i] is the
     *           largest value in readings
     */
    public static int firstPeak(int[] readings) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: readings is not null, and lo &lt;= hi
     * effects:  returns how many readings r satisfy lo &lt;= r &lt; hi
     */
    public static int countInRange(int[] readings, int lo, int hi) {
        throw new UnsupportedOperationException("TODO");
    }
}
