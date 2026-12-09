package practice.exam;

/**
 * A booking slot on one day, written "hh:mm-hh:mm", for example "09:05-10:00".
 * A Slot is immutable. Times are 24 hour, with exactly two digits each for hours and
 * minutes. Do not change any method signature.
 */
public final class Slot {
    private final int start;   // minutes after midnight
    private final int end;     // minutes after midnight

    /**
     * Reads a slot.
     *
     * @param text for example "09:05-10:00"
     * @throws IllegalArgumentException if text is null, is not exactly "hh:mm-hh:mm"
     *         (11 characters, digits in the right places), if an hour is not in 0..23 or
     *         a minute is not in 0..59, or if the start is not strictly before the end
     */
    public Slot(String text) {
        // TODO 1
        this.start = 0;
        this.end = 0;
    }

    /** The length in minutes. "09:05-10:00" is 55. */
    public int minutes() {
        // TODO 2
        return 0;
    }

    /**
     * Do two slots share any time? Slots that only touch do not: "09:00-10:00" and
     * "10:00-11:00" do not overlap.
     *
     * @param other not null
     */
    public boolean overlaps(Slot other) {
        // TODO 3
        return false;
    }

    /**
     * Is a moment inside the slot? The start is inside, the end is not:
     * "09:00-10:00" contains "09:00" and "09:59" but not "10:00".
     *
     * @param time a time written "hh:mm"
     * @throws IllegalArgumentException if time is null or is not a valid "hh:mm"
     */
    public boolean contains(String time) {
        // TODO 4
        return false;
    }

    /** The slot as "hh:mm-hh:mm", the same text the constructor accepts. */
    @Override
    public String toString() {
        // TODO 5
        return "";
    }
}
