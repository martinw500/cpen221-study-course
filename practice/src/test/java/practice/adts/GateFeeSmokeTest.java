package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class GateFeeSmokeTest {
    @Test
    void offPeakMatchesItsSpecAndTheParentRange() {
        assertEquals(200, new GateFee().fare(1), "do not change GateFee.fare: 100 * (stops + 1)");
        OffPeakFee fee = new OffPeakFee();
        assertEquals(40, fee.fare(0), "40 * (0 + 1)");
        assertEquals(160, fee.fare(3), "40 * (3 + 1)");
        int fare = fee.fare(3);
        assertTrue(fare >= 0 && fare <= 100 * (3 + 1),
                "a GateFee client is allowed to rely on 0 <= fare <= 100 * (stops + 1)");
    }

    @Test
    void equalBadgesShareAHashAndSitInAHashSet() {
        Badge a = new Badge("99", 1);
        Badge b = new Badge("99", 1);
        assertTrue(a.equals(b), "same line and zone");
        assertEquals(a.hashCode(), b.hashCode(), "if equals is true, the hash codes must match");
        Set<Badge> signed = new HashSet<>();
        signed.add(a);
        assertTrue(signed.contains(b),
                "HashSet may skip equals when the hash codes differ. Object.hashCode is not the badge's value");
    }
}
