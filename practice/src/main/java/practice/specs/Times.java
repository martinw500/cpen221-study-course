package practice.specs;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

/**
 * Times of day written like "9:05" or "23:59". Implement each method to its spec,
 * including the exceptions. BadTimeException (in its own file) is checked.
 *
 * <p>One library detail: {@code "12:30:".split(":")} returns {"12", "30"}. Java
 * drops empty strings at the end. {@code split(":", -1)} keeps them.
 */
public final class Times {
    private Times() { }

    /**
     * Converts a time to minutes after midnight.
     *
     * @param text hours, then one ':', then minutes
     * @return hours * 60 + minutes
     * @throws NullPointerException if text is null
     * @throws BadTimeException if text does not contain exactly one ':', if the text
     *         on either side of it is not an int (as Integer.parseInt reads it), if
     *         hours is not in [0, 23], or if minutes is not in [0, 59]. When a side
     *         is not an int, the BadTimeException's cause is the
     *         NumberFormatException that Integer.parseInt threw.
     */
    public static int toMinutes(String text) throws BadTimeException {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * The earliest valid time in a list.
     *
     * <p>requires: times is not null and contains no null elements
     *
     * @return the smallest toMinutes(t) over the elements t that are valid times.
     *         Elements that are not valid times are skipped.
     * @throws java.util.NoSuchElementException if no element is a valid time,
     *         including when times is empty
     */
    public static int earliest(List<String> times) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Counts the lines of {@code in} that are valid times.
     *
     * <p>requires: in is not null
     *
     * <p>modifies: in. It is read to the end and then closed. It is closed in
     * every case, whether this method returns or throws.
     *
     * @return the number of lines t for which toMinutes(t) does not throw
     * @throws IOException if reading from in throws IOException
     */
    public static int countValidLines(BufferedReader in) throws IOException {
        throw new UnsupportedOperationException("TODO");
    }
}
