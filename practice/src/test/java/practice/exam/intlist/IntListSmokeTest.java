package practice.exam.intlist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class IntListSmokeTest {
    static final IntList E = Empty.get();
    static final IntList L = new Cons(4, new Cons(9, new Cons(2, E)));   // 4 :: 9 :: 2 :: []

    @Test
    void sizeAndSum() {
        assertEquals(3, L.size());
        assertEquals(15, L.sum());
    }

    @Test
    void contains() {
        assertTrue(L.contains(9));
        assertFalse(L.contains(5));
    }

    @Test
    void append() {
        assertEquals("4 :: 9 :: 2 :: 7 :: []", L.append(new Cons(7, E)).toString());
    }

    @Test
    void reverse() {
        assertEquals("2 :: 9 :: 4 :: []", L.reverse().toString());
    }

    @Test
    void max() {
        assertEquals(9, L.max());
    }
}
