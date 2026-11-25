package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class TagSetSmokeTest {
    @Test
    void normalizesAndDropsRepeats() {
        TagSet t = new TagSet(List.of("Beach", " beach ", "Sun"));
        assertEquals(2, t.size(), "\"Beach\" and \" beach \" are the same tag");
        assertEquals(List.of("beach", "sun"), t.tags());
    }

    @Test
    void containsIgnoresCase() {
        assertTrue(new TagSet(List.of("Beach")).contains("BEACH"));
    }

    @Test
    void withDoesNotChangeTheOriginal() {
        TagSet t = new TagSet(List.of("a"));
        TagSet u = t.with("b");
        assertEquals(2, u.size());
        assertFalse(t.contains("b"), "TagSet is immutable: with must return a new set");
    }

    @Test
    void nullListThrows() {
        assertThrows(IllegalArgumentException.class, () -> new TagSet(null));
    }

    @Test
    void equalSetsAreEqual() {
        assertEquals(new TagSet(List.of("a", "b")), new TagSet(List.of("B", "a")));
    }
}
