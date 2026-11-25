package practice.basics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class WordStatsGradeTest {
    @Test
    void countsEmptyAndCase() {
        assertEquals(Map.of(), WordStats.counts(List.of()));
        assertEquals(Map.of("A", 1, "a", 2), WordStats.counts(List.of("a", "A", "a")),
                "words are compared exactly: \"A\" and \"a\" are different");
    }

    @Test
    void countsReturnsAChangeableNewMap() {
        Map<String, Integer> m = WordStats.counts(List.of("x"));
        m.put("y", 5);   // must not throw
        assertEquals(1, WordStats.counts(List.of("x")).size());
    }

    @Test
    void distinctSortedEmpty() {
        assertEquals(List.of(), WordStats.distinctSorted(List.of()));
    }

    @Test
    void mostCommonTieGoesToFirstAppearance() {
        assertEquals("b", WordStats.mostCommon(List.of("b", "a", "a", "b")),
                "a and b both appear twice; b appears first");
        assertEquals("solo", WordStats.mostCommon(List.of("solo")));
        assertEquals("z", WordStats.mostCommon(List.of("q", "z", "z", "q", "z")));
    }

    @Test
    void removeShortHandlesNeighbours() {
        List<String> words = new ArrayList<>(List.of("a", "b", "long", "c", "d", "words", "e"));
        WordStats.removeShort(words, 2);
        assertEquals(List.of("long", "words"), words,
                "two short words in a row: an index loop that removes as it goes skips the second one");
    }

    @Test
    void removeShortKeepsExactLength() {
        List<String> words = new ArrayList<>(List.of("abc", "ab", "abcd"));
        WordStats.removeShort(words, 3);
        assertEquals(List.of("abc", "abcd"), words, "shorter than 3 is removed; exactly 3 stays");
    }

    @Test
    void lastOrIsGeneric() {
        assertEquals(0, WordStats.lastOr(List.<Integer>of(), 0));
        assertEquals(9, WordStats.lastOr(List.of(4, 9), 0));
        assertEquals("none", WordStats.lastOr(new ArrayList<String>(), "none"));
    }
}
