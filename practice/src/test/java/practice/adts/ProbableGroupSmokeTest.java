package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ProbableGroupSmokeTest {
    /** The example from the task: xi * xj = x((i + j - 1) mod 3 + 1). Identity is x3. */
    static Map<Pair<String>, String> cyclicTable() {
        Map<Pair<String>, String> table = new HashMap<>();
        for (int i = 1; i <= 3; i++) {
            for (int j = 1; j <= 3; j++) {
                table.put(new Pair<>("x" + i, "x" + j), "x" + ((i + j - 1) % 3 + 1));
            }
        }
        return table;
    }

    static Set<String> cyclicElements() {
        return new HashSet<>(Set.of("x1", "x2", "x3"));
    }

    @Test
    void productFollowsTheTable() {
        ProbableGroup g = new ProbableGroup(cyclicElements(), cyclicTable());
        assertEquals("x3", g.product("x1", "x2"));
        assertEquals("x1", g.product("x2", "x2"));
    }

    @Test
    void identityAndCommutativityOfTheExample() {
        ProbableGroup g = new ProbableGroup(cyclicElements(), cyclicTable());
        assertEquals("x3", g.getIdentity());
        assertTrue(g.isCommutative());
    }

    @Test
    void gettersReturnTheElementsAndTable() {
        ProbableGroup g = new ProbableGroup(cyclicElements(), cyclicTable());
        assertEquals(Set.of("x1", "x2", "x3"), g.getElements());
        assertEquals(cyclicTable(), g.getOpTable());
    }

    @Test
    void constructorRejectsNullElements() {
        assertThrows(IllegalArgumentException.class, () -> new ProbableGroup(null, cyclicTable()));
    }
}
