package practice.adts;

import java.util.Objects;

/**
 * A gate fare.
 *
 * <p>requires: {@code stops >= 0}
 * effects: returns a fare in cents such that {@code 0 <= fare <= 100 * (stops + 1)}.
 *
 * <p>Do not change this method. {@link OffPeakFee} must stay inside this promise.
 */
public class GateFee {
    public int fare(int stops) {
        return 100 * (stops + 1);
    }
}

/**
 * A behavioural subtype of {@link GateFee}.
 *
 * <p>requires: {@code stops >= 0} (the same inputs the parent allows).
 * effects: returns exactly {@code 40 * (stops + 1)}.
 * That number is inside the parent's range, so a client written against {@code GateFee}
 * is still right when it is handed an {@code OffPeakFee}.
 */
class OffPeakFee extends GateFee {
    @Override
    public int fare(int stops) {
        throw new UnsupportedOperationException("TODO");
    }
}

/**
 * An immutable transit badge. Two badges are equal when the line and the zone are equal.
 * Equal badges must have the same hash code. {@code equals(null)} is false, and a badge
 * is not equal to a value of another class.
 */
final class Badge {
    private final String line;
    private final int zone;

    Badge(String line, int zone) {
        this.line = line;
        this.zone = zone;
    }

    @Override
    public boolean equals(Object other) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("TODO");
    }
}
