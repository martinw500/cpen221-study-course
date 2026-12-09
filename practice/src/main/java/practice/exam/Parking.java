package practice.exam;

/**
 * A car park. You do not implement this. You write tests for it in
 * src/test/java/practice/exam/ParkingTest.java, from this spec alone.
 */
public interface Parking {
    /**
     * The fee for one visit, in cents.
     *
     * <pre>
     *   1 to 15 minutes     free (0 cents)
     *   16 to 60 minutes    300 cents
     *   more than 60        300 cents, plus 200 cents for every hour, or part of an
     *                       hour, after the first hour. For example 61 minutes costs
     *                       500 and 120 minutes costs 500 and 121 minutes costs 700.
     *   The fee never goes above 1500 cents.
     * </pre>
     *
     * @param minutes how long the car stayed
     * @return the fee in cents
     * @throws IllegalArgumentException if minutes &lt; 1 or minutes &gt; 1440
     */
    int fee(int minutes);
}
