package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class SlotSmokeTest {
    @Test
    void minutesOfASlot() {
        assertEquals(55, new Slot("09:05-10:00").minutes());
    }

    @Test
    void toStringRoundTrips() {
        assertEquals("09:05-10:00", new Slot("09:05-10:00").toString());
    }

    @Test
    void constructorRejectsReversedSlot() {
        assertThrows(IllegalArgumentException.class, () -> new Slot("10:00-09:00"));
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Slot(null));
    }

    @Test
    void overlappingSlots() {
        assertTrue(new Slot("09:00-10:30").overlaps(new Slot("10:00-11:00")));
        assertFalse(new Slot("09:00-10:00").overlaps(new Slot("10:00-11:00")), "touching is not overlapping");
    }

    @Test
    void containsIncludesStartNotEnd() {
        Slot s = new Slot("09:00-10:00");
        assertTrue(s.contains("09:00"));
        assertFalse(s.contains("10:00"));
    }
}
