package practice.basics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class WordStatsSmokeTest {
    @Test
    void countsSimple() {
        assertEquals(Map.of("a", 2, "b", 1), WordStats.counts(List.of("a", "b", "a")));
    }

    @Test
    void distinctSortedSimple() {
        assertEquals(List.of("apple", "fig", "pear"),
                WordStats.distinctSorted(List.of("pear", "apple", "pear", "fig")));
    }

    @Test
    void mostCommonSimple() {
        assertEquals("b", WordStats.mostCommon(List.of("a", "b", "b")));
    }

    @Test
    void removeShortSimple() {
        List<String> words = new ArrayList<>(List.of("a", "tree", "is", "green"));
        WordStats.removeShort(words, 3);
        assertEquals(List.of("tree", "green"), words);
    }

    @Test
    void lastOrSimple() {
        assertEquals("y", WordStats.lastOr(List.of("x", "y"), "none"));
    }
}
