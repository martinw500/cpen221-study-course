package practice.adts;

import java.util.Objects;

public class GateFee {
    public int fare(int stops) {
        return 100 * (stops + 1);
    }
}

class OffPeakFee extends GateFee {
    @Override
    public int fare(int stops) {
        return 40 * (stops + 1);
    }
}

final class Badge {
    private final String line;
    private final int zone;

    Badge(String line, int zone) {
        this.line = line;
        this.zone = zone;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || other.getClass() != Badge.class) {
            return false;
        }
        Badge that = (Badge) other;
        return zone == that.zone && line.equals(that.line);
    }

    @Override
    public int hashCode() {
        return Objects.hash(line, zone);
    }
}
