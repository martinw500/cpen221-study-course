package practice.exam.strbst;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class StrBstGradeTest {
    static final StrBst E = EmptyBst.get();

    static StrBst leaf(String v) {
        return new BstNode(v, E, E);
    }

    static StrBst node(String v, StrBst l, StrBst r) {
        return new BstNode(v, l, r);
    }

    /** A balanced tree of the sorted values, built with the constructor (not insert). */
    static StrBst balanced(List<String> sorted) {
        if (sorted.isEmpty()) {
            return E;
        }
        int mid = sorted.size() / 2;
        return node(sorted.get(mid), balanced(sorted.subList(0, mid)), balanced(sorted.subList(mid + 1, sorted.size())));
    }

    static final List<String> LETTERS = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o");
    static final StrBst FULL = balanced(LETTERS);   // 15 values, height 4

    // ---- insert ----

    @Test
    void insertIntoEmpty() {
        assertEquals("(x . .)", E.insert("x").toString());
    }

    @Test
    void insertGoesWhereTheSearchEnds() {
        StrBst t = node("m", leaf("c"), leaf("t"));
        assertEquals("(m (c (a . .) .) (t . .))", t.insert("a").toString());
        assertEquals("(m (c . (f . .)) (t . .))", t.insert("f").toString());
        assertEquals("(m (c . .) (t (p . .) .))", t.insert("p").toString());
        assertEquals("(m (c . .) (t . (z . .)))", t.insert("z").toString());
    }

    @Test
    void insertUsesCompareTo() {
        // compareTo puts every capital letter before every small letter
        assertEquals("(b (Zed . .) .)", leaf("b").insert("Zed").toString());
        assertEquals("(app . (apple . .))", leaf("app").insert("apple").toString(), "a longer word with the same start comes after");
    }

    @Test
    void insertDuplicateKeepsTheValues() {
        StrBst t = node("m", leaf("c"), leaf("t"));
        assertEquals("(m (c . .) (t . .))", t.insert("c").toString());
        assertEquals("(m (c . .) (t . .))", t.insert("m").toString());
    }

    @Test
    void insertDoesNotChangeTheTree() {
        StrBst t = node("m", leaf("c"), E);
        StrBst bigger = t.insert("a").insert("z");
        assertEquals("(m (c . .) .)", t.toString());
        assertEquals("(m (c (a . .) .) (z . .))", bigger.toString());
    }

    @Test
    void insertManyGivesSortedValues() {
        StrBst t = E;
        for (String s : List.of("dog", "cat", "eel", "ant", "fox", "bee", "cow")) {
            t = t.insert(s);
        }
        assertEquals(7, t.size());
        assertEquals("(dog (cat (ant . (bee . .)) (cow . .)) (eel . (fox . .)))", t.toString());
    }

    // ---- contains ----

    @Test
    void containsOnEmptyAndOne() {
        assertFalse(E.contains("a"));
        assertTrue(leaf("a").contains("a"));
        assertFalse(leaf("a").contains("A"), "compareTo is case-sensitive");
    }

    @Test
    void containsEveryValueOfABigTree() {
        for (String s : LETTERS) {
            assertTrue(FULL.contains(s), s);
        }
        assertFalse(FULL.contains("p"));
        assertFalse(FULL.contains("bb"));
        assertFalse(FULL.contains(""));
    }

    @Test
    void containsLooksOnOneSideOnly() {
        // x is planted on the wrong side of m: a search for x goes right at m, so never finds it
        StrBst t = node("m", node("c", E, leaf("x")), leaf("t"));
        assertFalse(t.contains("x"), "contains searched the left of m for a value greater than m");
    }

    // ---- height ----

    @Test
    void heightOfEmptyAndOne() {
        assertEquals(0, E.height());
        assertEquals(1, leaf("q").height());
    }

    @Test
    void heightOfBalancedAndStick() {
        assertEquals(4, FULL.height());
        assertEquals(3, node("a", E, node("b", E, leaf("c"))).height());
        assertEquals(4, node("m", leaf("a"), node("t", node("p", E, leaf("r")), E)).height());
    }

    // ---- countInRange ----

    @Test
    void countInRangeEmptyAndBackwards() {
        assertEquals(0, E.countInRange("a", "z"));
        assertEquals(0, FULL.countInRange("k", "c"), "lo > hi");
    }

    @Test
    void countInRangeIsInclusive() {
        assertEquals(15, FULL.countInRange("a", "o"));
        assertEquals(1, FULL.countInRange("g", "g"));
        assertEquals(5, FULL.countInRange("c", "g"), "c, d, e, f, g");
        assertEquals(4, FULL.countInRange("cc", "g"), "d, e, f, g: the bounds need not be in the tree");
        assertEquals(0, FULL.countInRange("p", "z"));
    }

    @Test
    void countInRangeSkipsSubtrees() {
        // x is planted on the left of m; the range [p, z] is all greater than m, so the left is never visited
        StrBst t = node("m", node("c", E, leaf("x")), leaf("t"));
        assertEquals(1, t.countInRange("p", "z"), "countInRange visited the left of m although every value there is less than m");
        // a is planted on the right of m; the range [a, f] is all less than m
        StrBst u = node("m", leaf("c"), node("t", leaf("a"), E));
        assertEquals(1, u.countInRange("a", "f"), "countInRange visited the right of m although every value there is greater than m");
    }

    // ---- kthSmallest ----

    @Test
    void kthSmallestEveryPosition() {
        for (int k = 1; k <= 15; k++) {
            assertEquals(LETTERS.get(k - 1), FULL.kthSmallest(k), "k = " + k);
        }
    }

    @Test
    void kthSmallestOnLopsidedTrees() {
        StrBst t = node("d", node("b", leaf("a"), leaf("c")), node("f", E, node("h", leaf("g"), E)));
        List<String> sorted = List.of("a", "b", "c", "d", "f", "g", "h");
        for (int k = 1; k <= 7; k++) {
            assertEquals(sorted.get(k - 1), t.kthSmallest(k), "k = " + k);
        }
    }

    @Test
    void kthSmallestOutOfRangeThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> E.kthSmallest(1));
        assertThrows(IndexOutOfBoundsException.class, () -> FULL.kthSmallest(0));
        assertThrows(IndexOutOfBoundsException.class, () -> FULL.kthSmallest(-3));
        assertThrows(IndexOutOfBoundsException.class, () -> FULL.kthSmallest(16));
    }

    // ---- isBalanced ----

    @Test
    void emptyAndSmallTreesAreBalanced() {
        assertTrue(E.isBalanced());
        assertTrue(leaf("a").isBalanced());
        assertTrue(node("b", leaf("a"), E).isBalanced(), "heights 1 and 0 differ by 1");
        assertTrue(FULL.isBalanced());
    }

    @Test
    void stickIsNotBalanced() {
        assertFalse(node("a", E, node("b", E, leaf("c"))).isBalanced(), "heights 0 and 2 at the root");
    }

    @Test
    void imbalanceDeepDown() {
        // the root's sides both have height 3, but the left child has sides of heights 2 and 0
        StrBst left = node("d", node("b", leaf("a"), leaf("c")), E);
        StrBst right = node("t", node("p", leaf("o"), E), leaf("x"));
        assertFalse(node("m", left, right).isBalanced(), "every node must be balanced, not only the root");
        assertTrue(right.isBalanced());
    }
}
