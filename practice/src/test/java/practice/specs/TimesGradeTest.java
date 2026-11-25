package practice.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class TimesGradeTest {
    /** A reader that remembers whether it was closed, and can fail after some lines. */
    private static final class TrackedReader extends BufferedReader {
        boolean closed;
        private int linesLeftBeforeFailure;

        TrackedReader(String text, int linesBeforeFailure) {
            super(new StringReader(text));
            this.linesLeftBeforeFailure = linesBeforeFailure;
        }

        @Override
        public String readLine() throws IOException {
            if (linesLeftBeforeFailure-- == 0) {
                throw new IOException("disk unplugged");
            }
            return super.readLine();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    @Test
    void toMinutesAtTheEdgesOfTheDay() throws BadTimeException {
        assertEquals(0, Times.toMinutes("0:00"));
        assertEquals(1439, Times.toMinutes("23:59"));
        assertEquals(725, Times.toMinutes("12:5"), "the spec only asks Integer.parseInt to read each side");
    }

    @Test
    void toMinutesRejectsHoursOutOfRange() {
        assertThrows(BadTimeException.class, () -> Times.toMinutes("24:00"), "hours must be in [0, 23]");
        assertThrows(BadTimeException.class, () -> Times.toMinutes("-1:30"), "hours must be in [0, 23]");
    }

    @Test
    void toMinutesRejectsMinutesOutOfRange() {
        assertThrows(BadTimeException.class, () -> Times.toMinutes("10:60"), "minutes must be in [0, 59]");
        assertThrows(BadTimeException.class, () -> Times.toMinutes("10:-1"), "minutes must be in [0, 59]");
    }

    @Test
    void toMinutesNeedsExactlyOneColon() {
        assertThrows(BadTimeException.class, () -> Times.toMinutes("1:2:3"));
        assertThrows(BadTimeException.class, () -> Times.toMinutes("12:30:"),
                "\"12:30:\" has two colons. split(\":\") drops the empty last part; use split(\":\", -1)");
        assertThrows(BadTimeException.class, () -> Times.toMinutes(""));
    }

    @Test
    void toMinutesChainsTheNumberFormatException() {
        BadTimeException e = assertThrows(BadTimeException.class, () -> Times.toMinutes("ab:10"));
        assertInstanceOf(NumberFormatException.class, e.getCause(),
                "catch the NumberFormatException and pass it on: new BadTimeException(message, e)");
        BadTimeException empty = assertThrows(BadTimeException.class, () -> Times.toMinutes(":30"));
        assertInstanceOf(NumberFormatException.class, empty.getCause(), "Integer.parseInt(\"\") throws too");
    }

    @Test
    void toMinutesOutOfRangeHasNoNumberFormatCause() {
        BadTimeException e = assertThrows(BadTimeException.class, () -> Times.toMinutes("25:00"));
        assertNull(e.getCause(), "25 is a fine int, so nothing failed to parse. There is no cause to chain");
    }

    @Test
    void toMinutesThrowsNullPointerForNull() {
        assertThrows(NullPointerException.class, () -> Times.toMinutes(null),
                "the spec says NullPointerException for null, not BadTimeException. "
                        + "Objects.requireNonNull(text) does it in one line");
    }

    @Test
    void earliestSkipsBadTimesAndKeepsGoing() {
        assertEquals(495, Times.earliest(List.of("noon", "9:30", "25:00", "8:15")),
                "a bad time skips that one element. If you stopped at \"noon\", "
                        + "your try/catch is around the loop instead of inside it");
        assertEquals(0, Times.earliest(List.of("0:00")));
    }

    @Test
    void earliestThrowsWhenNothingIsValid() {
        assertThrows(NoSuchElementException.class, () -> Times.earliest(List.of("noon", "24:00")),
                "the spec says NoSuchElementException, not a special value like -1");
        assertThrows(NoSuchElementException.class, () -> Times.earliest(List.of()));
    }

    @Test
    void countValidLinesClosesTheReader() throws IOException {
        TrackedReader in = new TrackedReader("0:00\n24:00\n7:07\n\n", 99);
        assertEquals(2, Times.countValidLines(in));
        assertTrue(in.closed, "the spec says in is closed. try (in) { ... } closes it for you");
    }

    @Test
    void countValidLinesClosesEvenWhenReadingFails() {
        TrackedReader in = new TrackedReader("9:00\n10:00\n11:00\n", 2);
        assertThrows(IOException.class, () -> Times.countValidLines(in),
                "pass the IOException on to the caller. Do not catch it and return a count");
        assertTrue(in.closed, "in must be closed even when readLine throws. Use try-with-resources or finally");
    }
}
