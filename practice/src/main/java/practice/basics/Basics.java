package practice.basics;

/** Five warm-up methods. Implement each one so it does exactly what its spec says. */
public final class Basics {
    private Basics() { }

    /**
     * requires: s is not null
     * effects:  returns how many characters of s are vowels (a, e, i, o, u),
     *           ignoring case. countVowels("Java IO") is 4.
     */
    public static int countVowels(String s) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: a is not null
     * effects:  returns a NEW array with the elements of a in reverse order.
     *           a itself does not change. reversed({1, 2, 3}) is {3, 2, 1}.
     */
    public static int[] reversed(int[] a) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: a contains at least two different values
     * effects:  returns the second-largest DIFFERENT value in a.
     *           secondLargest({5, 9, 9, 2}) is 5, not 9.
     */
    public static int secondLargest(int[] a) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: name is not null and contains at least one letter
     * effects:  returns the first letter of each word, in upper case. Words are
     *           separated by one or more spaces, and there may be spaces at either end.
     *           initials("  ada   lovelace ") is "AL".
     */
    public static String initials(String name) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * effects: returns true if year is a leap year: divisible by 4, except years
     *          divisible by 100, which are leap years only if divisible by 400.
     *          2024 and 2000 are leap years; 1900 and 2023 are not.
     */
    public static boolean isLeapYear(int year) {
        throw new UnsupportedOperationException("TODO");
    }
}
