package practice.basics;

import java.util.List;
import java.util.Map;

/** Methods on lists of words. Use the collections from the lesson; no streams needed. */
public final class WordStats {
    private WordStats() { }

    /**
     * requires: words is not null and has no null elements
     * effects:  returns a new map from each distinct word to how many times it appears.
     *           counts(["a", "b", "a"]) is {a=2, b=1}.
     */
    public static Map<String, Integer> counts(List<String> words) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: words is not null and has no null elements
     * effects:  returns a new list of the distinct words, in alphabetical order.
     */
    public static List<String> distinctSorted(List<String> words) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: words is not empty and has no null elements
     * effects:  returns the word that appears most often. If several words tie,
     *           returns the one whose FIRST appearance comes earliest in the list.
     */
    public static String mostCommon(List<String> words) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: words is a modifiable list with no null elements
     * modifies: words
     * effects:  removes every word shorter than minLength. The other words keep their order.
     */
    public static void removeShort(List<String> words, int minLength) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: list is not null
     * effects:  returns the last element of list, or fallback if the list is empty.
     */
    public static <T> T lastOr(List<T> list, T fallback) {
        throw new UnsupportedOperationException("TODO");
    }
}
