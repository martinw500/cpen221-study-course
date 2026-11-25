package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class NumTreeSmokeTest {
    static final NumTree E = Nil.get();

    //        8
    //      /   \
    //     3     10
    //    / \      \
    //   1   6      14
    static final NumTree T = new Branch(8,
            new Branch(3, new Branch(1, E, E), new Branch(6, E, E)),
            new Branch(10, E, new Branch(14, E, E)));

    @Test
    void sumAndContains() {
        assertEquals(42, T.sum(), "8 + 3 + 1 + 6 + 10 + 14");
        assertTrue(T.contains(6));
        assertFalse(T.contains(7));
    }

    @Test
    void leavesAreOneSixFourteen() {
        assertEquals(3, T.leaves(), "1, 6 and 14 have no children");
    }

    @Test
    void maxIsFourteen() {
        assertEquals(14, T.max());
    }

    @Test
    void mirrorSwapsEveryLevel() {
        assertEquals("(8 (10 (14 . .) .) (3 (6 . .) (1 . .)))", String.valueOf(T.mirror()));
    }

    @Test
    void exampleIsABst() {
        assertTrue(T.isBst());
        assertFalse(new Branch(5, new Branch(9, E, E), E).isBst(), "9 is left of 5");
    }
}
