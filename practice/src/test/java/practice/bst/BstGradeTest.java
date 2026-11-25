package practice.bst;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class BstGradeTest {
    static Bst of(int... xs) {
        Bst t = Bst.empty();
        for (int x : xs) {
            t = t.insert(x);
        }
        return t;
    }

    @Test
    void duplicatesAreIgnored() {
        Bst t = of(5, 5, 3, 3, 5);
        assertEquals(2, t.size());
        assertEquals(List.of(3, 5), t.inOrder());
    }

    @Test
    void insertDoesNotChangeTheOriginal() {
        Bst t = of(5, 3);
        Bst u = t.insert(8);
        assertEquals(List.of(3, 5), t.inOrder(), "insert must build a new tree, not change this one");
        assertEquals(List.of(3, 5, 8), u.inOrder());
    }

    @Test
    void minFindsTheLeftmost() {
        assertEquals(1, of(7, 3, 10, 1, 5).min());
        assertEquals(7, of(7, 10, 12).min(), "with no left subtree, the root is the smallest");
        assertEquals(-50, of(-5, -50, -1).min());
    }

    @Test
    void inOrderReturnsAFreshList() {
        Bst t = of(2, 1, 3);
        t.inOrder().add(99);
        assertEquals(List.of(1, 2, 3), t.inOrder());
    }

    @Test
    void heightCountsValues() {
        assertEquals(0, Bst.empty().height());
        assertEquals(1, of(4).height());
        assertEquals(2, of(4, 2, 6).height());
        assertEquals(4, of(1, 2, 3, 4).height(), "inserting in order makes a chain");
    }

    @Test
    void countBetweenIsInclusive() {
        Bst t = of(7, 3, 10, 1, 5, 9, 12);
        assertEquals(3, t.countBetween(3, 7), "3, 5 and 7: both ends count");
        assertEquals(7, t.countBetween(Integer.MIN_VALUE, Integer.MAX_VALUE));
        assertEquals(0, t.countBetween(13, 20));
        assertEquals(1, t.countBetween(9, 9));
        assertEquals(0, t.countBetween(8, 4), "lo > hi gives 0");
    }

    @Test
    void removeEveryShapeOfNode() {
        Bst t = of(7, 3, 10, 1, 5, 9, 12, 11);
        assertEquals(List.of(1, 3, 5, 7, 9, 10, 11, 12), t.inOrder());
        assertEquals(List.of(1, 3, 5, 7, 9, 10, 11), t.remove(12).inOrder(), "12 has one child (11)");
        assertEquals(List.of(1, 5, 7, 9, 10, 11, 12), t.remove(3).inOrder(), "3 has two children");
        assertEquals(List.of(1, 3, 5, 9, 10, 11, 12), t.remove(7).inOrder(), "removing the root");
        assertEquals(t.inOrder(), t.remove(4).inOrder(), "removing a missing value changes nothing");
        assertEquals(List.of(1, 3, 5, 7, 9, 10, 11, 12), t.inOrder(), "remove must not change the original");
        assertEquals(List.of(), of(4).remove(4).inOrder());
    }

    @Test
    void removedTreeIsStillASearchTree() {
        Bst t = of(50, 30, 70, 20, 40, 60, 80, 35, 45, 65).remove(30).remove(70);
        for (int x : List.of(50, 20, 40, 60, 80, 35, 45, 65)) {
            assertTrue(t.contains(x), "after removing, contains(" + x + ") should still find it");
        }
        assertFalse(t.contains(30));
        assertFalse(t.contains(70));
    }

    @Test
    void matchesTreeSetOnRandomOperations() {
        Random rnd = new Random(221);
        Bst t = Bst.empty();
        TreeSet<Integer> expected = new TreeSet<>();
        for (int i = 0; i < 2000; i++) {
            int x = rnd.nextInt(200) - 100;
            if (rnd.nextInt(3) == 0) {
                t = t.remove(x);
                expected.remove(x);
            } else {
                t = t.insert(x);
                expected.add(x);
            }
        }
        assertEquals(new ArrayList<>(expected), t.inOrder());
        assertEquals(expected.size(), t.size());
        for (int x = -101; x <= 100; x++) {
            assertEquals(expected.contains(x), t.contains(x), "contains(" + x + ")");
        }
        assertEquals(expected.subSet(-20, true, 35, true).size(), t.countBetween(-20, 35));
    }
}
