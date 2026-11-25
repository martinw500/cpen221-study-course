package practice.bst;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class BstSmokeTest {
    static Bst of(int... xs) {
        Bst t = Bst.empty();
        for (int x : xs) {
            t = t.insert(x);
        }
        return t;
    }

    @Test
    void emptyTree() {
        assertEquals(0, Bst.empty().size());
        assertFalse(Bst.empty().contains(1));
        assertEquals(List.of(), Bst.empty().inOrder());
    }

    @Test
    void insertAndContains() {
        Bst t = of(7, 3, 10);
        assertEquals(3, t.size());
        assertTrue(t.contains(3));
        assertFalse(t.contains(5));
    }

    @Test
    void inOrderIsSorted() {
        assertEquals(List.of(2, 3, 5, 7, 10), of(7, 3, 10, 2, 5).inOrder(),
                "in-order means: left subtree, then this value, then right subtree");
    }

    @Test
    void minOfEmptyThrows() {
        assertThrows(NoSuchElementException.class, () -> Bst.empty().min());
    }

    @Test
    void removeALeaf() {
        assertEquals(List.of(3, 7), of(7, 3, 10).remove(10).inOrder());
    }
}
