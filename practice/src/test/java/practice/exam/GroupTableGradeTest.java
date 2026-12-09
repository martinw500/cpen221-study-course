package practice.exam;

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
import practice.adts.Pair;

@Tag("grade")
class GroupTableGradeTest {
    static Map<Pair<String>, String> cyclicTable(int n) {
        Map<Pair<String>, String> table = new HashMap<>();
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n; j++) {
                table.put(new Pair<>("x" + i, "x" + j), "x" + ((i + j - 1) % n + 1));
            }
        }
        return table;
    }

    static Set<String> names(int n) {
        Set<String> s = new HashSet<>();
        for (int i = 1; i <= n; i++) s.add("x" + i);
        return s;
    }

    /** The cyclic group of size n: xi * xj = x((i + j - 1) mod n + 1), and xn is the identity. */
    static GroupTable z(int n) {
        return new GroupTable(names(n), cyclicTable(n));
    }

    /** {a, b} where every product is a: a is a left identity only, so there is no identity. */
    static GroupTable leftZero() {
        Map<Pair<String>, String> t = new HashMap<>();
        for (String x : new String[] {"a", "b"}) for (String y : new String[] {"a", "b"}) t.put(new Pair<>(x, y), x);
        return new GroupTable(Set.of("a", "b"), t);
    }

    /** Identity e, but a * a = a, a * e = a, so a has no inverse: a monoid. */
    static GroupTable monoid() {
        Map<Pair<String>, String> t = new HashMap<>();
        t.put(new Pair<>("e", "e"), "e");
        t.put(new Pair<>("e", "a"), "a");
        t.put(new Pair<>("a", "e"), "a");
        t.put(new Pair<>("a", "a"), "a");
        return new GroupTable(Set.of("e", "a"), t);
    }

    /** Identity e, every element has an inverse, closed, but a * (a * b) = a and (a * a) * b = b. */
    static GroupTable nonAssociative() {
        // rows are the left operand: e * x = x, a * (e, a, b) = (a, e, e), b * (e, a, b) = (b, e, a)
        Map<Pair<String>, String> t = new HashMap<>();
        String[] el = {"e", "a", "b"};
        String[][] rows = {{"e", "a", "b"}, {"a", "e", "e"}, {"b", "e", "a"}};
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) t.put(new Pair<>(el[i], el[j]), rows[i][j]);
        return new GroupTable(Set.of(el), t);
    }

    /** Identity e, a and b are inverses, but a * a is "zzz", which is not an element. */
    static GroupTable notClosed() {
        Map<Pair<String>, String> t = new HashMap<>();
        String[] el = {"e", "a", "b"};
        String[][] rows = {{"e", "a", "b"}, {"a", "zzz", "e"}, {"b", "e", "a"}};
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) t.put(new Pair<>(el[i], el[j]), rows[i][j]);
        return new GroupTable(Set.of(el), t);
    }

    @Test
    void constructorRejectsBadInput() {
        Map<Pair<String>, String> ok = cyclicTable(3);
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(names(3), null));
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(new HashSet<>(), ok));
        Set<String> withEmpty = names(3);
        withEmpty.add("");
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(withEmpty, ok));
        Set<String> withNull = names(3);
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(withNull, ok));
        Map<Pair<String>, String> missing = cyclicTable(3);
        missing.remove(new Pair<>("x2", "x3"));
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(names(3), missing));
        Map<Pair<String>, String> nullValue = cyclicTable(3);
        nullValue.put(new Pair<>("x1", "x1"), null);
        assertThrows(IllegalArgumentException.class, () -> new GroupTable(names(3), nullValue));
    }

    @Test
    void constructorAllowsResultsOutsideTheSet() {
        notClosed();
    }

    @Test
    void productAndPower() {
        // In z(5), xi stands for i mod 5 and x5 is the identity.
        GroupTable g = z(5);
        assertEquals("x5", g.product("x2", "x3"));
        assertEquals("x4", g.product("x2", "x2"));
        assertEquals("x5", g.power("x2", 5));
    }

    @Test
    void powerBuildsFromOneUp() {
        GroupTable g = z(5);
        assertEquals("x2", g.power("x2", 1));
        assertEquals("x4", g.power("x2", 2));
        assertEquals("x1", g.power("x2", 3));
    }

    @Test
    void getIdentity() {
        assertEquals("x5", z(5).getIdentity());
        assertEquals("x1", z(1).getIdentity());
        assertEquals("", leftZero().getIdentity());
        assertEquals("e", monoid().getIdentity());
    }

    @Test
    void orderAndInverse() {
        GroupTable g = z(6);
        assertEquals(1, g.order("x6"));
        assertEquals(6, g.order("x1"));
        assertEquals(3, g.order("x2"));
        assertEquals(2, g.order("x3"));
        assertEquals("x6", g.getInverse("x6"));
        assertEquals("x5", g.getInverse("x1"));
        assertEquals("x3", g.getInverse("x3"));
        assertEquals("x4", g.getInverse("x2"));
    }

    @Test
    void isGroupAcceptsGroups() {
        assertTrue(z(1).isGroup());
        assertTrue(z(2).isGroup());
        assertTrue(z(7).isGroup());
    }

    @Test
    void isGroupRejectsEachBrokenCondition() {
        assertFalse(leftZero().isGroup(), "no identity");
        assertFalse(monoid().isGroup(), "a has no inverse");
        assertFalse(notClosed().isGroup(), "product outside the set");
        assertFalse(nonAssociative().isGroup(), "not associative");
    }

    @Test
    void subgroups() {
        GroupTable g = z(6);
        assertTrue(g.isSubgroup(Set.of("x6")));
        assertTrue(g.isSubgroup(Set.of("x6", "x3")));
        assertTrue(g.isSubgroup(Set.of("x6", "x2", "x4")));
        assertTrue(g.isSubgroup(names(6)));
        assertFalse(g.isSubgroup(Set.of("x3")), "missing the identity: x3 * x3 is x6");
        assertFalse(g.isSubgroup(Set.of("x6", "x2")), "inverse of x2 is x4");
        assertFalse(g.isSubgroup(Set.of("x6", "x1", "x5")), "x1 * x1 is x2");
    }

    @Test
    void isSubgroupLeavesTheArgumentAlone() {
        Set<String> h = new HashSet<>(Set.of("x6", "x3"));
        z(6).isSubgroup(h);
        assertEquals(Set.of("x6", "x3"), h);
    }

    @Test
    void changingTheInputsLaterDoesNotChangeTheGroup() {
        Set<String> els = names(3);
        Map<Pair<String>, String> table = cyclicTable(3);
        GroupTable g = new GroupTable(els, table);
        els.add("x9");
        table.put(new Pair<>("x1", "x2"), "x1");
        table.clear();
        assertEquals("x3", g.product("x1", "x2"));
        assertEquals("x3", g.getIdentity());
        assertTrue(g.isGroup());
    }
}
