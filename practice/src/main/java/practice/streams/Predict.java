package practice.streams;

/**
 * Predict pipeline results for this list, then check with {@code ./gradlew test}.
 *
 * <pre>
 * words = red, blue, red, green, gold
 * </pre>
 *
 * <p>Return the elements separated by commas and no spaces, like {@code blue,green}.
 * For a number, return the digits, like {@code 7}. For an empty Optional, return
 * {@code empty}. Write the value itself. Do not call {@code stream()} in this class.
 */
public final class Predict {
    private Predict() { }

    /** filter length &gt; 3, then limit 2, then toList */
    public static String filterThenLimit() {
        return "";
    }

    /** limit 2, then filter length &gt; 3, then toList */
    public static String limitThenFilter() {
        return "";
    }

    /** distinct, then toList */
    public static String distinctWords() {
        return "";
    }

    /** map to length, filter length &gt; 3, reduce(0, sum) */
    public static String sumOfLongWordLengths() {
        return "";
    }

    /** filter equals "red", then count */
    public static String countRed() {
        return "";
    }

    /** sorted, then findFirst. The word, or empty */
    public static String firstSorted() {
        return "";
    }

    /** filter length &gt; 10, then max. The word, or empty */
    public static String maxWhenNoneMatch() {
        return "";
    }
}
