package practice.exam;

public final class Isbn {
    private final String digits;

    public Isbn(String text) {
        if (text == null) {
            throw new IllegalArgumentException("text is null");
        }
        String d = text.replace("-", "");
        if (d.length() != 10) {
            throw new IllegalArgumentException("need 10 characters: " + text);
        }
        char check = checkDigit(d.substring(0, 9));
        if (d.charAt(9) != check) {
            throw new IllegalArgumentException("wrong check digit: " + text);
        }
        this.digits = d;
    }

    public String digits() {
        return digits;
    }

    public static char checkDigit(String firstNine) {
        if (firstNine == null || firstNine.length() != 9) {
            throw new IllegalArgumentException("need exactly 9 digits");
        }
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            char c = firstNine.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("not a digit: " + c);
            }
            sum += (10 - i) * (c - '0');
        }
        int r = (11 - sum % 11) % 11;
        return r == 10 ? 'X' : (char) ('0' + r);
    }

    public String format() {
        return digits.substring(0, 1) + "-" + digits.substring(1, 4) + "-"
                + digits.substring(4, 9) + "-" + digits.substring(9);
    }

    public String toIsbn13() {
        String twelve = "978" + digits.substring(0, 9);
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            sum += (i % 2 == 0 ? 1 : 3) * (twelve.charAt(i) - '0');
        }
        return twelve + (10 - sum % 10) % 10;
    }
}
