package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class GateFeeGradeTest {
    @Test
    void offPeakNeverLeavesTheParentRange() {
        OffPeakFee fee = new OffPeakFee();
        for (int stops = 0; stops <= 30; stops++) {
            int fare = fee.fare(stops);
            assertEquals(40 * (stops + 1), fare);
            assertTrue(fare >= 0 && fare <= 100 * (stops + 1),
                    "stops=" + stops + " is a legal GateFee input, so throwing or charging more breaks the parent spec");
        }
    }

    @Test
    void equalsIsAnEquivalenceOnBadgesOnly() {
        Badge a = new Badge("99", 1);
        Badge same = new Badge("99", 1);
        Badge otherZone = new Badge("99", 2);
        Badge otherLine = new Badge("14", 1);
        assertTrue(a.equals(a), "reflexive");
        assertTrue(a.equals(same) && same.equals(a), "symmetric");
        assertFalse(a.equals(null), "equals(null) is false. Do not throw");
        assertFalse(a.equals("99"), "a badge is not a String. Return false, do not cast blindly");
        assertFalse(a.equals(otherZone));
        assertFalse(a.equals(otherLine));
        assertEquals(same.hashCode(), new Badge("99", 1).hashCode());
    }
}
