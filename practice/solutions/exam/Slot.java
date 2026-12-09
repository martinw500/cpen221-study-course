package practice.exam;

public final class Slot {
    private final int start;
    private final int end;

    public Slot(String text) {
        if (text == null || text.length() != 11 || text.charAt(5) != '-') {
            throw new IllegalArgumentException("not hh:mm-hh:mm: " + text);
        }
        start = parse(text.substring(0, 5));
        end = parse(text.substring(6));
        if (start >= end) {
            throw new IllegalArgumentException("start must be before end: " + text);
        }
    }

    private static int parse(String t) {
        if (t == null || t.length() != 5 || t.charAt(2) != ':') {
            throw new IllegalArgumentException("not hh:mm: " + t);
        }
        for (int i : new int[]{0, 1, 3, 4}) {
            if (t.charAt(i) < '0' || t.charAt(i) > '9') {
                throw new IllegalArgumentException("not hh:mm: " + t);
            }
        }
        int h = Integer.parseInt(t.substring(0, 2));
        int m = Integer.parseInt(t.substring(3));
        if (h > 23 || m > 59) {
            throw new IllegalArgumentException("out of range: " + t);
        }
        return h * 60 + m;
    }

    private static String show(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    public int minutes() {
        return end - start;
    }

    public boolean overlaps(Slot other) {
        return start < other.end && other.start < end;
    }

    public boolean contains(String time) {
        int t = parse(time);
        return start <= t && t < end;
    }

    @Override
    public String toString() {
        return show(start) + "-" + show(end);
    }
}
