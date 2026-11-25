package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class NumTreeGradeTest {
    static final NumTree E = Nil.get();

    static NumTree leaf(int v) {
        return new Branch(v, E, E);
    }

    @Test
    void emptyTree() {
        assertEquals(0, E.leaves());
        assertThrows(NoSuchElementException.class, E::max, "the spec says throw on empty");
        assertSame(E, E.mirror(), "the mirror of Nil is Nil");
        assertTrue(E.isBst());
    }

    @Test
    void sumAndContainsEdges() {
        assertEquals(0, E.sum());
        assertFalse(E.contains(0), "the empty tree contains nothing, not even 0");
        NumTree unordered = new Branch(1, leaf(50), new Branch(-4, E, leaf(9)));
        assertEquals(56, unordered.sum(), "negatives count");
        assertTrue(unordered.contains(50), "not a BST: search both sides");
        assertTrue(unordered.contains(9));
        assertFalse(unordered.contains(2));
    }

    @Test
    void oneNode() {
        assertEquals(1, leaf(4).leaves(), "a lone Branch is a leaf");
        assertEquals(4, leaf(4).max());
        assertTrue(leaf(4).isBst());
    }

    @Test
    void maxWithNegativesAndMaxOnTheLeft() {
        NumTree t = new Branch(-5, new Branch(-1, leaf(-9), E), leaf(-7));
        assertEquals(-1, t.max(), "do not start from 0: every value is negative");
    }

    @Test
    void mirrorLeavesTheOriginalAlone() {
        NumTree t = new Branch(2, leaf(1), E);
        String before = t.toString();
        assertEquals("(2 . (1 . .))", t.mirror().toString());
        assertEquals(before, t.toString(), "mirror returns a new tree");
        assertEquals(t.toString(), t.mirror().mirror().toString(), "mirror twice is the original");
    }

    @Test
    void grandchildOnTheWrongSideIsNotABst() {
        //      7
        //     / \
        //    3   10
        //     \
        //      9     <- 9 > 7 but it is in 7's left subtree
        NumTree t = new Branch(7, new Branch(3, E, leaf(9)), leaf(10));
        assertFalse(t.isBst(), "checking only parent and child is not enough");
    }

    @Test
    void deepRightViolation() {
        //    5
        //     \
        //      8
        //     /
        //    2     <- 2 < 5 but it is in 5's right subtree
        NumTree t = new Branch(5, E, new Branch(8, leaf(2), E));
        assertFalse(t.isBst());
    }

    @Test
    void duplicatesAreNotABst() {
        assertFalse(new Branch(5, leaf(5), E).isBst(), "left values must be strictly less");
        assertFalse(new Branch(5, E, leaf(5)).isBst(), "right values must be strictly greater");
    }

    @Test
    void extremeValuesAreFine() {
        NumTree t = new Branch(0, leaf(Integer.MIN_VALUE), leaf(Integer.MAX_VALUE));
        assertTrue(t.isBst(), "bounds that use int MIN/MAX as 'no bound' break here");
        assertEquals(Integer.MAX_VALUE, t.max());
    }

    @Test
    void leavesInALopsidedTree() {
        NumTree t = new Branch(1, E, new Branch(2, E, new Branch(3, leaf(4), leaf(5))));
        assertEquals(2, t.leaves());
    }
}
