package practice.exam.inttree;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class IntTreeGradeTest {
    static final IntTree E = EmptyTree.get();

    static IntTree leaf(int v) {
        return new TreeNode(v, E, E);
    }

    static IntTree node(int v, IntTree l, IntTree r) {
        return new TreeNode(v, l, r);
    }

    /** 1, 2, ..., n, each the right child of the one before: a "stick" of height n. */
    static IntTree rightStick(int n) {
        IntTree t = E;
        for (int v = n; v >= 1; v--) {
            t = node(v, E, t);
        }
        return t;
    }

    // ---- size ----

    @Test
    void sizeOfEmptyAndSingle() {
        assertEquals(0, E.size());
        assertEquals(1, leaf(4).size());
    }

    @Test
    void sizeOfLopsidedTrees() {
        assertEquals(6, rightStick(6).size());
        assertEquals(4, node(1, node(2, node(3, leaf(4), E), E), E).size());
    }

    // ---- sum ----

    @Test
    void sumOfEmptyAndSingle() {
        assertEquals(0, E.sum());
        assertEquals(-8, leaf(-8).sum());
    }

    @Test
    void sumWithNegativesAndZeros() {
        assertEquals(-3, node(0, node(-5, E, leaf(4)), node(-2, leaf(0), E)).sum());
        assertEquals(21, rightStick(6).sum());
    }

    // ---- height ----

    @Test
    void heightOfEmptyAndSingle() {
        assertEquals(0, E.height());
        assertEquals(1, leaf(9).height());
    }

    @Test
    void heightTakesTheLongerSide() {
        assertEquals(6, rightStick(6).height());
        //    1
        //   / \
        //  2   3
        //     /
        //    4
        //     \
        //      5
        assertEquals(4, node(1, leaf(2), node(3, node(4, E, leaf(5)), E)).height(), "the longest path is on the right");
        assertEquals(4, node(1, node(3, node(4, E, leaf(5)), E), leaf(2)).height(), "the longest path is on the left");
    }

    // ---- contains ----

    @Test
    void containsOnEmptyAndSingle() {
        assertFalse(E.contains(0));
        assertTrue(leaf(-3).contains(-3));
        assertFalse(leaf(-3).contains(3));
    }

    @Test
    void containsSearchesBothSidesOfAnUnorderedTree() {
        //       5
        //      / \
        //    20   1
        //   /       \
        //  -7        40
        IntTree t = node(5, node(20, leaf(-7), E), node(1, E, leaf(40)));
        for (int v : new int[] {5, 20, -7, 1, 40}) {
            assertTrue(t.contains(v), "the values are in no order, so " + v + " can be anywhere");
        }
        assertFalse(t.contains(6));
        assertFalse(t.contains(0));
    }

    @Test
    void containsDeepDown() {
        assertTrue(rightStick(30).contains(30));
        assertFalse(rightStick(30).contains(31));
    }

    // ---- isBst ----

    @Test
    void emptyAndSingleAreBsts() {
        assertTrue(E.isBst());
        assertTrue(leaf(0).isBst());
    }

    @Test
    void lopsidedBstsAreBsts() {
        assertTrue(rightStick(8).isBst());
        assertTrue(node(10, node(5, node(1, E, leaf(3)), E), E).isBst());
    }

    @Test
    void childOnTheWrongSide() {
        assertFalse(node(5, leaf(8), E).isBst());
        assertFalse(node(5, E, leaf(2)).isBst());
    }

    @Test
    void violationOfAnAncestorDeepDown() {
        //        7
        //      /   \
        //     3     10
        //      \
        //       9        9 is right of 3 (fine) but left of 7 (not fine)
        assertFalse(node(7, node(3, E, leaf(9)), leaf(10)).isBst());
        //     8
        //      \
        //       12
        //      /
        //     7          7 is left of 12 (fine) but right of 8 (not fine)
        assertFalse(node(8, E, node(12, leaf(7), E)).isBst());
        // three levels down on the right
        assertFalse(node(50, leaf(20), node(70, node(60, leaf(45), E), leaf(80))).isBst());
    }

    @Test
    void duplicatesAreNotAllowed() {
        assertFalse(node(5, leaf(5), E).isBst(), "left values must be LESS than 5");
        assertFalse(node(5, E, leaf(5)).isBst(), "right values must be GREATER than 5");
        assertFalse(node(5, leaf(2), node(8, leaf(5), E)).isBst(), "5 appears twice, far apart");
    }

    @Test
    void extremeIntValues() {
        assertTrue(node(0, leaf(Integer.MIN_VALUE), leaf(Integer.MAX_VALUE)).isBst());
        assertTrue(leaf(Integer.MIN_VALUE).isBst());
        assertTrue(leaf(Integer.MAX_VALUE).isBst());
        assertFalse(node(Integer.MIN_VALUE, leaf(Integer.MIN_VALUE), E).isBst());
    }

    @Test
    void subtreeOfANonBstCanBeABst() {
        IntTree good = node(3, leaf(1), leaf(4));
        assertFalse(node(2, good, E).isBst());
        assertTrue(good.isBst());
    }
}
