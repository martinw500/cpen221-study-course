package practice.exam.intlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class IntListGradeTest {
    static final IntList E = Empty.get();

    static IntList of(int... xs) {
        IntList l = E;
        for (int i = xs.length - 1; i >= 0; i--) {
            l = new Cons(xs[i], l);
        }
        return l;
    }

    // ---- size, sum ----

    @Test
    void sizeOfEmptyAndOne() {
        assertEquals(0, E.size());
        assertEquals(1, of(5).size());
    }

    @Test
    void sizeOfLongList() {
        assertEquals(500, of(new int[500]).size());
    }

    @Test
    void sumOfEmptyAndOne() {
        assertEquals(0, E.sum());
        assertEquals(-7, of(-7).sum());
    }

    @Test
    void sumWithNegatives() {
        assertEquals(0, of(3, -5, 2).sum());
        assertEquals(-10, of(-1, -2, -3, -4).sum());
    }

    // ---- contains ----

    @Test
    void containsOnEmpty() {
        assertFalse(E.contains(0));
    }

    @Test
    void containsFirstMiddleLast() {
        IntList l = of(8, -3, 0, 12);
        assertTrue(l.contains(8), "the head");
        assertTrue(l.contains(0), "in the middle");
        assertTrue(l.contains(12), "the last value");
        assertFalse(l.contains(5));
    }

    // ---- append ----

    @Test
    void appendWithEmpty() {
        assertEquals("[]", E.append(E).toString());
        assertEquals("1 :: 2 :: []", E.append(of(1, 2)).toString(), "empty in front");
        assertEquals("1 :: 2 :: []", of(1, 2).append(E).toString(), "empty at the end");
    }

    @Test
    void appendKeepsOrder() {
        assertEquals("1 :: 2 :: 3 :: 4 :: 5 :: []", of(1, 2, 3).append(of(4, 5)).toString());
        assertEquals("4 :: 5 :: 1 :: 2 :: 3 :: []", of(4, 5).append(of(1, 2, 3)).toString());
    }

    @Test
    void appendChangesNeitherList() {
        IntList a = of(1, 2), b = of(3);
        a.append(b);
        assertEquals("1 :: 2 :: []", a.toString());
        assertEquals("3 :: []", b.toString());
        IntList ab = a.append(b);
        ab.append(of(9));
        assertEquals("1 :: 2 :: 3 :: []", ab.toString(), "appending to the result does not change it either");
    }

    // ---- reverse ----

    @Test
    void reverseOfEmptyAndOne() {
        assertEquals("[]", E.reverse().toString());
        assertEquals("6 :: []", of(6).reverse().toString());
    }

    @Test
    void reverseOfLongerLists() {
        assertEquals("2 :: 1 :: []", of(1, 2).reverse().toString());
        assertEquals("5 :: 4 :: 3 :: 2 :: 1 :: []", of(1, 2, 3, 4, 5).reverse().toString());
        assertEquals("1 :: 2 :: 3 :: []", of(1, 2, 3).reverse().reverse().toString(), "reversing twice gives the original order");
    }

    @Test
    void reverseDoesNotChangeTheList() {
        IntList l = of(1, 2, 3);
        l.reverse();
        assertEquals("1 :: 2 :: 3 :: []", l.toString());
    }

    // ---- max ----

    @Test
    void maxOfEmptyThrows() {
        assertThrows(NoSuchElementException.class, () -> E.max());
    }

    @Test
    void maxOfOneValue() {
        assertEquals(-4, of(-4).max(), "a single negative value is its own max");
    }

    @Test
    void maxAnywhereInTheList() {
        assertEquals(9, of(9, 1, 2).max(), "first");
        assertEquals(9, of(1, 9, 2).max(), "middle");
        assertEquals(9, of(1, 2, 9).max(), "last");
    }

    @Test
    void maxOfAllNegatives() {
        assertEquals(-2, of(-5, -2, -8).max(), "not 0: the empty tail has no value to offer");
        assertEquals(Integer.MIN_VALUE, of(Integer.MIN_VALUE, Integer.MIN_VALUE).max());
    }
}
