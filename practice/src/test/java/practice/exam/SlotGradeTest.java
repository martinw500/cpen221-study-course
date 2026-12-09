package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class SlotGradeTest {
    private static void bad(String text) {
        assertThrows(IllegalArgumentException.class, () -> new Slot(text), text);
    }

    @Test
    void constructorAcceptsEdges() {
        assertEquals("00:00-23:59", new Slot("00:00-23:59").toString());
        assertEquals("00:00-00:01", new Slot("00:00-00:01").toString());
    }

    @Test
    void constructorRejectsBadFormat() {
        bad("9:05-10:00");
        bad("09:05 10:00");
        bad("09:05-10:0");
        bad("09:05-10:000");
        bad("09-05-10-00");
        bad("");
        bad("ab:cd-ef:gh");
        bad("09:0x-10:00");
        bad("+9:05-10:00");
    }

    @Test
    void constructorRejectsOutOfRangeTimes() {
        bad("24:00-24:30");
        bad("09:60-10:00");
        bad("09:00-10:75");
        bad("23:00-24:00");
    }

    @Test
    void constructorRejectsEmptyAndReversedSlots() {
        bad("09:00-09:00");
        bad("10:00-09:59");
    }

    @Test
    void minutes() {
        assertEquals(1, new Slot("00:00-00:01").minutes());
        assertEquals(60, new Slot("09:00-10:00").minutes());
        assertEquals(1439, new Slot("00:00-23:59").minutes());
        assertEquals(125, new Slot("08:30-10:35").minutes(), "minutes must borrow across the hour");
    }

    @Test
    void overlapsIsSymmetricAndExclusiveAtTheEnds() {
        Slot a = new Slot("09:00-10:00");
        Slot b = new Slot("10:00-11:00");
        Slot c = new Slot("09:59-10:01");
        assertFalse(a.overlaps(b));
        assertFalse(b.overlaps(a));
        assertTrue(a.overlaps(c));
        assertTrue(c.overlaps(a));
        assertTrue(b.overlaps(c));
    }

    @Test
    void overlapsWhenOneContainsTheOther() {
        Slot big = new Slot("08:00-12:00");
        Slot small = new Slot("09:00-10:00");
        assertTrue(big.overlaps(small));
        assertTrue(small.overlaps(big));
        assertTrue(big.overlaps(big));
    }

    @Test
    void overlapsFalseWhenApart() {
        assertFalse(new Slot("08:00-09:00").overlaps(new Slot("11:00-12:00")));
        assertFalse(new Slot("11:00-12:00").overlaps(new Slot("08:00-09:00")));
    }

    @Test
    void containsEdges() {
        Slot s = new Slot("09:30-10:15");
        assertTrue(s.contains("09:30"));
        assertTrue(s.contains("10:14"));
        assertFalse(s.contains("09:29"));
        assertFalse(s.contains("10:15"));
        assertTrue(s.contains("10:00"), "10:00 is inside even though 00 minutes is lower than 30");
    }

    @Test
    void containsBadTimeThrows() {
        Slot s = new Slot("09:00-10:00");
        assertThrows(IllegalArgumentException.class, () -> s.contains(null));
        assertThrows(IllegalArgumentException.class, () -> s.contains("9:30"));
        assertThrows(IllegalArgumentException.class, () -> s.contains("25:00"));
        assertThrows(IllegalArgumentException.class, () -> s.contains("noon"));
    }
}
