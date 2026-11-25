package practice.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ReadingsSmokeTest {
    @Test
    void averageKeepsTheFraction() {
        assertEquals(1.5, Readings.average(new int[] {1, 2}), 1e-9,
                "average({1, 2}) is 1.5. If you got 1.0, you divided an int by an int: "
                        + "Java drops the fraction before the result becomes a double");
    }

    @Test
    void sumOfSquaresAddsEverySquare() {
        assertEquals(14L, Readings.sumOfSquares(new int[] {1, 2, 3}),
                "1*1 + 2*2 + 3*3 is 14. Add into the sum with +=, not =");
    }

    @Test
    void firstPeakIsAnIndex() {
        assertEquals(1, Readings.firstPeak(new int[] {3, 9, 2}),
                "the largest value 9 is at index 1. Return the index, not the value");
    }

    @Test
    void countInRangeIncludesLoButNotHi() {
        assertEquals(2, Readings.countInRange(new int[] {1, 5, 10}, 1, 10),
                "1 and 5 are in [1, 10). 10 is not: the spec says r < hi");
    }
}
