package practice.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class TimesSmokeTest {
    @Test
    void toMinutesOfAnOrdinaryTime() throws BadTimeException {
        assertEquals(545, Times.toMinutes("9:05"), "9:05 is 9 * 60 + 5 = 545 minutes after midnight");
    }

    @Test
    void toMinutesThrowsBadTimeForWords() {
        assertThrows(BadTimeException.class, () -> Times.toMinutes("noon"),
                "\"noon\" has no ':'. Throw new BadTimeException(...); do not return 0 or -1");
    }

    @Test
    void earliestPicksTheSmallest() {
        assertEquals(495, Times.earliest(List.of("9:30", "8:15", "12:00")),
                "8:15 is 495 minutes, the smallest of the three");
    }

    @Test
    void countValidLinesCounts() throws Exception {
        BufferedReader in = new BufferedReader(new StringReader("9:00\nlunch\n23:59\n"));
        assertEquals(2, Times.countValidLines(in), "two of the three lines are valid times");
    }
}
