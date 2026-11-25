package practice.streams;

/** Drop-in answers. Copy over src only after you have tried. */
public final class Predict {
    private Predict() { }

    public static String filterThenLimit() {
        return "blue,green";
    }

    public static String limitThenFilter() {
        return "blue";
    }

    public static String distinctWords() {
        return "red,blue,green,gold";
    }

    public static String sumOfLongWordLengths() {
        return "13";
    }

    public static String countRed() {
        return "2";
    }

    public static String firstSorted() {
        return "blue";
    }

    public static String maxWhenNoneMatch() {
        return "empty";
    }
}
