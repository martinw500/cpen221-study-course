package practice.specs;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Write black-box tests for Postage.cost, using only its spec in
 * src/main/java/practice/specs/Postage.java.
 *
 * <p>The grader runs every @Test method in this class against the correct
 * implementation and against five broken ones.
 * <ul>
 *   <li>A test must pass on the correct one. If it does not, its expected value
 *       is wrong, and the grader ignores that test.</li>
 *   <li>Each broken one must fail at least one of your tests.</li>
 * </ul>
 *
 * <p>Rules: use plain @Test methods (the grader only runs those). Call
 * postage().cost(...) in each test. Only check what the spec promises. Name each
 * test after the partition or boundary it checks.
 */
abstract class PostageTest {
    /** The implementation under test. The grader supplies it. Do not change this line. */
    abstract Postage postage();

    // This example test is WRONG. Run the quick tests, read the message, then fix it.
    @Test
    void thirtyGramsIsStillTheFirstBand() {
        assertEquals(150, postage().cost(30));
    }

    // Add your tests below. For a weight that must throw, use
    // assertThrows(IllegalArgumentException.class, () -> postage().cost(...));
}
