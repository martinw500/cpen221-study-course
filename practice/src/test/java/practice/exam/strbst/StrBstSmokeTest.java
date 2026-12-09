package practice.exam.strbst;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class StrBstSmokeTest {
    //          kiwi
    //        /      \
    //     fig        pear
    //    /   \          \
    //  apple  grape      plum
    static final StrBst E = EmptyBst.get();
    static final StrBst T = new BstNode("kiwi",
            new BstNode("fig", new BstNode("apple", E, E), new BstNode("grape", E, E)),
            new BstNode("pear", E, new BstNode("plum", E, E)));

    @Test
    void insert() {
        assertEquals("(kiwi (fig (apple . .) (grape . .)) (pear (lime . .) (plum . .)))", T.insert("lime").toString());
    }

    @Test
    void contains() {
        assertTrue(T.contains("grape"));
        assertFalse(T.contains("mango"));
    }

    @Test
    void height() {
        assertEquals(3, T.height());
    }

    @Test
    void countInRange() {
        assertEquals(3, T.countInRange("b", "kiwi"), "fig, grape, kiwi");
    }

    @Test
    void kthSmallest() {
        assertEquals("apple", T.kthSmallest(1));
        assertEquals("kiwi", T.kthSmallest(4));
    }

    @Test
    void isBalanced() {
        assertTrue(T.isBalanced());
    }
}
