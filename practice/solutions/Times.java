package practice.specs;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public final class Times {
    private Times() { }

    public static int toMinutes(String text) throws BadTimeException {
        Objects.requireNonNull(text, "text");           // null is the caller's bug: NPE, not BadTime
        String[] parts = text.split(":", -1);           // -1 keeps "12:30:" as three parts
        if (parts.length != 2) {
            throw new BadTimeException("expected hours:minutes, got " + text);
        }
        int hours;
        int minutes;
        try {
            hours = Integer.parseInt(parts[0]);
            minutes = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new BadTimeException("not a number: " + text, e);   // keep the cause
        }
        if (hours < 0 || hours > 23 || minutes < 0 || minutes > 59) {
            throw new BadTimeException("out of range: " + text);
        }
        return hours * 60 + minutes;
    }

    public static int earliest(List<String> times) {
        int best = Integer.MAX_VALUE;
        boolean found = false;
        for (String t : times) {
            try {                                       // try INSIDE the loop: one bad line skips one line
                best = Math.min(best, toMinutes(t));
                found = true;
            } catch (BadTimeException e) {
                // recover: the spec says skip it
            }
        }
        if (!found) {
            throw new NoSuchElementException("no valid time in " + times);
        }
        return best;
    }

    public static int countValidLines(BufferedReader in) throws IOException {
        try (in) {                                      // closes in on return and on throw
            int count = 0;
            String line;
            while ((line = in.readLine()) != null) {
                try {
                    toMinutes(line);
                    count++;
                } catch (BadTimeException e) {
                    // not a valid time: do not count it
                }
            }
            return count;
        }
    }
}
