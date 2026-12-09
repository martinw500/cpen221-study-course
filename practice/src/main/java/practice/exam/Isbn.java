package practice.exam;

/**
 * An ISBN-10, the old 10-character book number, for example "0-306-40615-2".
 *
 * <p>An ISBN-10 has 9 digits and then a <b>check digit</b>, which is a digit or the
 * letter X (upper case only). To find the check digit of the first nine digits d1 ... d9:
 * add up 10*d1 + 9*d2 + 8*d3 + ... + 2*d9, then take r = (11 - sum % 11) % 11. The check
 * digit is the digit r, or 'X' when r is 10. For "030640615" the sum is 130, so r is 2.
 *
 * <p>An Isbn object is immutable. Do not change any method signature.
 */
public final class Isbn {
    private final String digits;

    /**
     * Reads an ISBN-10. Hyphens may appear anywhere in the text and are ignored. What is
     * left must be exactly 10 characters: nine digits, then a check digit that is
     * correct for them.
     *
     * @param text the ISBN, for example "0306406152" or "0-306-40615-2"
     * @throws IllegalArgumentException if text is null, or what is left after removing the
     *         hyphens is not a valid ISBN-10 (wrong length, a character that is not a digit,
     *         a lower case 'x', or a wrong check digit)
     */
    public Isbn(String text) {
        // TODO 1: validate and remove the hyphens
        this.digits = text;
    }

    /** The 10 characters, without hyphens. For "0-306-40615-2" this is "0306406152". */
    public String digits() {
        return digits;
    }

    /**
     * The check digit that goes after nine digits.
     *
     * @param firstNine exactly nine characters, each a digit
     * @return '0' to '9', or 'X'
     * @throws IllegalArgumentException if firstNine is null, is not 9 characters long, or
     *         has a character that is not a digit
     */
    public static char checkDigit(String firstNine) {
        // TODO 2
        return '?';
    }

    /**
     * The ISBN written in groups of 1, 3, 5 and 1 characters, separated by hyphens.
     * For "0306406152" this is "0-306-40615-2".
     */
    public String format() {
        // TODO 3
        return "";
    }

    /**
     * The same book as a 13-digit ISBN: "978", then the first nine digits of this ISBN, then
     * a new check digit. To find the new check digit, take the 12 digits e1 ... e12, add
     * 1*e1 + 3*e2 + 1*e3 + 3*e4 + ... + 3*e12, and the check digit is (10 - sum % 10) % 10.
     * For "0306406152" the result is "9780306406157".
     */
    public String toIsbn13() {
        // TODO 4
        return "";
    }
}
