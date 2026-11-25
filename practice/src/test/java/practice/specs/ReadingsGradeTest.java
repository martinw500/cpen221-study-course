package practice.specs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class ReadingsGradeTest {
    private static final int MAX = Integer.MAX_VALUE;
    private static final int MIN = Integer.MIN_VALUE;

    @Test
    void averageOfNegativesAndOneReading() {
        assertEquals(-3.5, Readings.average(new int[] {-3, -4}), 1e-9);
        assertEquals(7.0, Readings.average(new int[] {7}), 1e-9);
    }

    @Test
    void averageOfHugeReadingsDoesNotOverflow() {
        assertEquals((double) MAX, Readings.average(new int[] {MAX, MAX}), 1e-3,
                "MAX + MAX does not fit in an int, so an int sum wraps to -2. Sum into a long");
    }

    @Test
    void sumOfSquaresOfBigReadingsIsExact() {
        assertEquals(2_500_000_000L, Readings.sumOfSquares(new int[] {50_000}),
                "50000 * 50000 is bigger than Integer.MAX_VALUE. Write (long) r * r: "
                        + "(long) (r * r) multiplies as int first, and that already overflowed");
        assertEquals(4_611_686_018_427_387_904L, Readings.sumOfSquares(new int[] {MIN}));
    }

    @Test
    void sumOfSquaresOfEmptyIsZeroAndNegativesCountPositive() {
        assertEquals(0L, Readings.sumOfSquares(new int[] {}));
        assertEquals(25L, Readings.sumOfSquares(new int[] {-3, 4}));
    }

    @Test
    void firstPeakWhenEveryReadingIsNegative() {
        assertEquals(1, Readings.firstPeak(new int[] {-5, -2, -9}),
                "starting with max = 0 never finds a peak below zero. Start from readings[0]");
        assertEquals(0, Readings.firstPeak(new int[] {MIN}));
    }

    @Test
    void firstPeakBreaksTiesTowardTheSmallestIndex() {
        assertEquals(1, Readings.firstPeak(new int[] {3, 7, 7, 1}),
                "the spec asks for the smallest index. >= moves to the later 7; use >");
        assertEquals(0, Readings.firstPeak(new int[] {MIN, MIN}));
    }

    @Test
    void firstPeakAtTheEnds() {
        assertEquals(0, Readings.firstPeak(new int[] {9, 1, 2}));
        assertEquals(2, Readings.firstPeak(new int[] {1, 2, 9}));
    }

    @Test
    void countInRangeBoundaries() {
        int[] r = {-2, -1, 0, 1, 2};
        assertEquals(2, Readings.countInRange(r, -1, 1), "-1 and 0 are in [-1, 1)");
        assertEquals(0, Readings.countInRange(r, 1, 1), "[1, 1) is empty when lo == hi");
        assertEquals(5, Readings.countInRange(r, MIN, MAX));
        assertEquals(0, Readings.countInRange(new int[] {MAX}, 0, MAX), "MAX is not < MAX");
    }

    @Test
    void noMethodModifiesTheArray() {
        int[] r = {4, 8, 8, -1};
        Readings.average(r);
        Readings.sumOfSquares(r);
        assertEquals(1, Readings.firstPeak(r));
        assertEquals(3, Readings.countInRange(r, 0, 9));
        assertArrayEquals(new int[] {4, 8, 8, -1}, r, "the spec has no modifies clause, so leave readings alone");
    }
}
