package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import practice.adts.Pair;

@Tag("smoke")
class GroupTableSmokeTest {
    /** xi * xj = x((i + j - 1) mod 3 + 1): the example from the task. */
    static GroupTable cyclic() {
        Map<Pair<String>, String> table = new HashMap<>();
        for (int i = 1; i <= 3; i++) {
            for (int j = 1; j <= 3; j++) {
                table.put(new Pair<>("x" + i, "x" + j), "x" + ((i + j - 1) % 3 + 1));
            }
        }
        return new GroupTable(Set.of("x1", "x2", "x3"), table);
    }

    @Test
    void productFollowsTheTable() {
        assertEquals("x3", cyclic().product("x1", "x2"));
    }

    @Test
    void identityOfTheExample() {
        assertEquals("x3", cyclic().getIdentity());
    }

    @Test
    void powerAndOrder() {
        assertEquals("x3", cyclic().power("x1", 3));
        assertEquals(3, cyclic().order("x1"));
    }

    @Test
    void inverseAndGroup() {
        assertEquals("x2", cyclic().getInverse("x1"));
        assertTrue(cyclic().isGroup());
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(null, new HashMap<>()));
    }
}
