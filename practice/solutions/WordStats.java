package practice.basics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public final class WordStats {
    private WordStats() { }

    public static Map<String, Integer> counts(List<String> words) {
        Map<String, Integer> out = new HashMap<>();
        for (String w : words) {
            out.merge(w, 1, Integer::sum);
        }
        return out;
    }

    public static List<String> distinctSorted(List<String> words) {
        return new ArrayList<>(new TreeSet<>(words));   // TreeSet drops repeats and sorts
    }

    public static String mostCommon(List<String> words) {
        Map<String, Integer> c = counts(words);
        String best = words.get(0);
        for (String w : words) {                 // list order, so the earliest wins ties
            if (c.get(w) > c.get(best)) {        // strictly greater: a tie keeps the earlier word
                best = w;
            }
        }
        return best;
    }

    public static void removeShort(List<String> words, int minLength) {
        words.removeIf(w -> w.length() < minLength);
    }

    public static <T> T lastOr(List<T> list, T fallback) {
        return list.isEmpty() ? fallback : list.get(list.size() - 1);
    }
}
