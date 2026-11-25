package practice.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class IndexSpecsSmokeTest {
    @Test
    void meetsBPicksTheLastMatch() {
        assertEquals(2, IndexSpecs.meetsB(new int[] {3, 7, 7}, 7),
                "7 is at index 1 and index 2. B wants the largest index, 2");
    }

    @Test
    void meetsCPicksTheFirstMatch() {
        assertEquals(1, IndexSpecs.meetsC(new int[] {3, 7, 7}, 7),
                "7 is at index 1 and index 2. C wants the smallest index, 1");
    }

    @Test
    void meetsCThrowsForAMissingValue() {
        assertThrows(NoSuchElementException.class, () -> IndexSpecs.meetsC(new int[] {1, 2}, 7),
                "C allows a missing x and says: throw NoSuchElementException. Not -1");
    }

    @Test
    void meetsAOnlyFindsAOneOffMatch() {
        assertEquals(2, IndexSpecs.meetsAOnly(new int[] {3, 7, 9}, 9),
                "9 occurs once, at index 2, so A allows only one answer here");
    }
}
