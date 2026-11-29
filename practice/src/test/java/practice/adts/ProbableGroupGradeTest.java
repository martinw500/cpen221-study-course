package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class ProbableGroupGradeTest {
    static Map<Pair<String>, String> cyclicTable() {
        return ProbableGroupSmokeTest.cyclicTable();
    }

    static Set<String> cyclicElements() {
        return ProbableGroupSmokeTest.cyclicElements();
    }

    /** a * b = a: every element works on the right only, so no identity; not commutative. */
    static Map<Pair<String>, String> leftTable() {
        Map<Pair<String>, String> table = new HashMap<>();
        for (String a : new String[] {"a", "b"}) {
            for (String b : new String[] {"a", "b"}) {
                table.put(new Pair<>(a, b), a);
            }
        }
        return table;
    }

    /** a * b = b: every element works on the left only, so no identity. */
    static Map<Pair<String>, String> rightTable() {
        Map<Pair<String>, String> table = new HashMap<>();
        for (String a : new String[] {"a", "b"}) {
            for (String b : new String[] {"a", "b"}) {
                table.put(new Pair<>(a, b), b);
            }
        }
        return table;
    }

    /** A full table for these elements, so only the element rule can reject them. */
    static Map<Pair<String>, String> fullTable(Set<String> elements) {
        Map<Pair<String>, String> table = new HashMap<>();
        for (String x : elements) {
            for (String y : elements) {
                table.put(new Pair<>(x, y), "a");
            }
        }
        return table;
    }

    @Test
    void nullElementsOrTableAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(null, cyclicTable()));
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(cyclicElements(), null));
    }

    @Test
    void emptyElementsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(new HashSet<>(), new HashMap<>()));
    }

    @Test
    void aNullOrEmptyElementIsRejected() {
        Set<String> withNull = new HashSet<>(Set.of("a"));
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(withNull, fullTable(withNull)));

        Set<String> withEmpty = new HashSet<>(Set.of("a", ""));
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(withEmpty, fullTable(withEmpty)));
    }

    @Test
    void aMissingTableEntryIsRejected() {
        Map<Pair<String>, String> table = cyclicTable();
        table.remove(new Pair<>("x2", "x3"));
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(cyclicElements(), table));
    }

    @Test
    void aNullTableResultIsRejected() {
        Map<Pair<String>, String> table = cyclicTable();
        table.put(new Pair<>("x1", "x1"), null);
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(cyclicElements(), table));
    }

    @Test
    void aResultOutsideTheElementsIsAllowed() {
        Set<String> elements = new HashSet<>(Set.of("a"));
        Map<Pair<String>, String> table = new HashMap<>();
        table.put(new Pair<>("a", "a"), "z");
        ProbableGroup g = new ProbableGroup(elements, table);
        assertEquals("z", g.product("a", "a"));
        assertEquals("", g.getIdentity());
    }

    @Test
    void changingTheInputsLaterDoesNotChangeTheGroup() {
        Set<String> elements = cyclicElements();
        Map<Pair<String>, String> table = cyclicTable();
        ProbableGroup g = new ProbableGroup(elements, table);
        elements.add("x4");
        table.put(new Pair<>("x1", "x2"), "x1");
        assertEquals(Set.of("x1", "x2", "x3"), g.getElements());
        assertEquals("x3", g.product("x1", "x2"));
        assertEquals("x3", g.getIdentity());
    }

    @Test
    void changingAGetterResultDoesNotChangeTheGroup() {
        ProbableGroup g = new ProbableGroup(cyclicElements(), cyclicTable());
        try {
            g.getElements().add("x4");
        } catch (UnsupportedOperationException expected) {
            // a read-only set is fine
        }
        try {
            g.getOpTable().put(new Pair<>("x1", "x2"), "x1");
        } catch (UnsupportedOperationException expected) {
            // a read-only map is fine
        }
        try {
            g.getOpTable().clear();
        } catch (UnsupportedOperationException expected) {
            // a read-only map is fine
        }
        assertEquals(Set.of("x1", "x2", "x3"), g.getElements());
        assertEquals(cyclicTable(), g.getOpTable());
        assertEquals("x3", g.product("x1", "x2"));
    }

    @Test
    void productUsesTheLeftOperandAsTheRow() {
        ProbableGroup g = new ProbableGroup(new HashSet<>(Set.of("a", "b")), leftTable());
        assertEquals("a", g.product("a", "b"));
        assertEquals("b", g.product("b", "a"));
    }

    @Test
    void identityIsFoundWhenThereIsOne() {
        assertEquals("x3", new ProbableGroup(cyclicElements(), cyclicTable()).getIdentity());
    }

    @Test
    void identityIsEmptyWhenThereIsNone() {
        ProbableGroup left = new ProbableGroup(new HashSet<>(Set.of("a", "b")), leftTable());
        assertEquals("", left.getIdentity(), "a * e = a for every e, but e * a = a fails");
        ProbableGroup right = new ProbableGroup(new HashSet<>(Set.of("a", "b")), rightTable());
        assertEquals("", right.getIdentity(), "e * a = a for every e, but a * e = a fails");
    }

    @Test
    void commutativityBothWays() {
        assertTrue(new ProbableGroup(cyclicElements(), cyclicTable()).isCommutative());
        assertFalse(new ProbableGroup(new HashSet<>(Set.of("a", "b")), leftTable()).isCommutative());
    }
}
