package practice.adts;

import java.util.List;

/**
 * An immutable log of borrowed titles, in the order they were borrowed.
 *
 * <p>requires for the constructor: {@code titles} is not null and contains no nulls.
 * effects: the log's titles are exactly the strings in {@code titles} at the moment
 * of the call. Later changes to that list do not change this log.
 */
public final class BorrowLog {
    private final List<String> titles;

    public BorrowLog(List<String> titles) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * effects: returns the titles in order. Adding to the returned list throws
     * {@code UnsupportedOperationException} and does not change this log.
     */
    public List<String> titles() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: {@code title} is not null.
     * effects: returns a new log with the same titles followed by {@code title}.
     * This log is unchanged.
     */
    public BorrowLog plus(String title) {
        throw new UnsupportedOperationException("TODO");
    }
}
