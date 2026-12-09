package practice.exam.inttree;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class IntTreeSmokeTest {
    //        7
    //      /   \
    //     3     10
    //    / \   /  \
    //   2   5 9    15
    static final IntTree E = EmptyTree.get();
    static final IntTree T = new TreeNode(7,
            new TreeNode(3, new TreeNode(2, E, E), new TreeNode(5, E, E)),
            new TreeNode(10, new TreeNode(9, E, E), new TreeNode(15, E, E)));

    @Test
    void sizeSumHeight() {
        assertEquals(7, T.size());
        assertEquals(51, T.sum());
        assertEquals(3, T.height());
    }

    @Test
    void containsFiveNotEight() {
        assertTrue(T.contains(5));
        assertFalse(T.contains(8));
    }

    @Test
    void exampleIsBst() {
        assertTrue(T.isBst());
    }

    @Test
    void comparingWithChildrenIsNotEnough() {
        //     7
        //    / \
        //   3   10
        //    \
        //     9
        IntTree bad = new TreeNode(7, new TreeNode(3, E, new TreeNode(9, E, E)), new TreeNode(10, E, E));
        assertFalse(bad.isBst(), "9 is in the left subtree of 7");
    }
}
