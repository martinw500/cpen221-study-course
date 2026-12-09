package practice.exam;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Write black-box tests for Parking.fee, using only its spec in
 * src/main/java/practice/exam/Parking.java.
 *
 * <p>The grader runs every @Test method in this class against the correct
 * implementation and against four broken ones.
 * <ul>
 *   <li>A test must pass on the correct one. If it does not, its expected value
 *       is wrong, and the grader ignores that test.</li>
 *   <li>Each broken one must fail at least one of your tests.</li>
 * </ul>
 *
 * <p>Rules: use plain @Test methods (the grader only runs those). Call
 * parking().fee(...) in each test. Only check what the spec promises. Name each
 * test after the partition or boundary it checks.
 */
abstract class ParkingTest {
    /** The implementation under test. The grader supplies it. Do not change this line. */
    abstract Parking parking();

    // This example test is WRONG. Run the quick tests, read the message, then fix it.
    @Test
    void fifteenMinutesIsFree() {
        assertEquals(300, parking().fee(15));
    }

    // Add your tests below. For a length that must throw, use
    // assertThrows(IllegalArgumentException.class, () -> parking().fee(...));
}
