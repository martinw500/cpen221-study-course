package practice.adts;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class TagSetGradeTest {
    @Test
    void badTagsThrow() {
        assertThrows(IllegalArgumentException.class, () -> new TagSet(Arrays.asList("a", null)));
        assertThrows(IllegalArgumentException.class, () -> new TagSet(List.of("a", "  ")));
        assertThrows(IllegalArgumentException.class, () -> new TagSet(List.of("")));
        TagSet t = new TagSet(List.of("a"));
        assertThrows(IllegalArgumentException.class, () -> t.with(null));
        assertThrows(IllegalArgumentException.class, () -> t.with(" "));
    }

    @Test
    void emptyListIsAnEmptySet() {
        TagSet t = new TagSet(List.of());
        assertEquals(0, t.size());
        assertEquals(List.of(), t.tags());
        assertDoesNotThrow(t::checkRep);
    }

    @Test
    void inputListIsCopied() {
        List<String> in = new ArrayList<>(List.of("a"));
        TagSet t = new TagSet(in);
        in.add("b");
        assertFalse(t.contains("b"), "the constructor kept the caller's list: copy it");
        assertEquals(1, t.size());
    }

    @Test
    void returnedListIsACopy() {
        TagSet t = new TagSet(List.of("a", "b"));
        List<String> out = t.tags();
        out.add("zzz");
        assertEquals(List.of("a", "b"), t.tags(), "tags() handed out the rep: return a new list");
    }

    @Test
    void tagsAreSorted() {
        assertEquals(List.of("apple", "mango", "zebra"),
                new TagSet(List.of("Zebra", "apple", "MANGO")).tags());
    }

    @Test
    void withNormalizesAndIgnoresRepeats() {
        TagSet t = new TagSet(List.of("a"));
        assertEquals(1, t.with(" A ").size());
        assertEquals(List.of("a", "b"), t.with(" B").tags());
        assertDoesNotThrow(t.with("Q").with("r")::checkRep);
    }

    @Test
    void containsTrimsToo() {
        assertTrue(new TagSet(List.of("sun")).contains("  Sun "));
        assertFalse(new TagSet(List.of("sun")).contains("su"));
    }

    @Test
    void equalsContract() {
        TagSet a = new TagSet(List.of("x", "y"));
        TagSet b = new TagSet(List.of("Y", "x", "x"));
        TagSet c = new TagSet(List.of("x"));
        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertNotEquals(a, c);
        assertFalse(a.equals(null), "equals(null) must be false");
        assertFalse(a.equals("x"), "an object of another class is not equal, and must not throw");
        assertFalse(a.equals(List.of("x", "y")), "a List is not a TagSet");
    }

    @Test
    void equalSetsHaveEqualHashCodes() {
        TagSet a = new TagSet(List.of("x", "y"));
        TagSet b = new TagSet(List.of("y", "X"));
        assertEquals(a.hashCode(), b.hashCode());
        Set<TagSet> set = new HashSet<>();
        set.add(a);
        assertTrue(set.contains(b), "HashSet could not find an equal TagSet: check hashCode");
        assertEquals(a, new TagSet(List.of("x")).with("y"), "with should give a set equal to one built directly");
    }

    @Test
    void checkRepPassesOnLegalSets() {
        assertDoesNotThrow(new TagSet(List.of(" A ", "b", "B"))::checkRep);
    }
}
