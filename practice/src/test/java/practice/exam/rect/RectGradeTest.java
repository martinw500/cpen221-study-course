package practice.exam.rect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class RectGradeTest {
    @Test
    void rectConstructorChecks() {
        assertThrows(IllegalArgumentException.class, () -> new Rect(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Rect(3, 0));
        assertThrows(IllegalArgumentException.class, () -> new Rect(-1, -1));
        assertEquals(1, new Rect(1, 1).area());
    }

    @Test
    void observers() {
        Rect r = new Rect(3, 4);
        assertEquals(3, r.width());
        assertEquals(4, r.height());
        assertEquals(12, r.area());
        assertEquals("3x4", r.toString());
    }

    @Test
    void equalsIsOnWidthAndHeight() {
        assertEquals(new Rect(3, 4), new Rect(3, 4));
        assertNotEquals(new Rect(3, 4), new Rect(4, 3), "3x4 and 4x3 are different rects");
        assertNotEquals(new Rect(3, 4), new Rect(3, 5));
        assertNotEquals(new Rect(3, 4), new Rect(2, 4));
        Rect r = new Rect(3, 4);
        assertEquals(r, r);
    }

    @Test
    void equalsRejectsNullAndOtherTypes() {
        Rect r = new Rect(3, 4);
        assertFalse(r.equals(null));
        assertFalse(r.equals("3x4"));
        assertFalse(r.equals(12));
        assertFalse(new Square(2).equals(null));
    }

    @Test
    void equalsIsSymmetricAcrossSubtypes() {
        Rect r = new Rect(3, 3);
        Square s = new Square(3);
        assertTrue(r.equals(s), "a plain 3x3 Rect equals a Square of side 3");
        assertTrue(s.equals(r), "and the other way round");
        assertFalse(new Rect(3, 4).equals(s));
        assertFalse(s.equals(new Rect(3, 4)));
        assertEquals(new Square(4), new Square(4));
        assertNotEquals(new Square(4), new Square(5));
    }

    @Test
    void equalsIsTransitiveAcrossSubtypes() {
        Rect a = new Rect(5, 5);
        Square b = new Square(5);
        Rect c = new Rect(5, 5).withWidth(5);
        assertTrue(a.equals(b) && b.equals(c) && a.equals(c));
    }

    @Test
    void hashCodeMatchesEquals() {
        assertEquals(new Rect(3, 3).hashCode(), new Square(3).hashCode());
        assertEquals(new Rect(7, 2).hashCode(), new Rect(7, 2).hashCode());
        Rect r = new Rect(7, 2);
        assertEquals(r.hashCode(), r.hashCode());
    }

    @Test
    void hashSetTreatsEqualRectsAsOne() {
        Set<Rect> set = new HashSet<>();
        set.add(new Rect(3, 3));
        set.add(new Square(3));
        set.add(new Rect(3, 3));
        assertEquals(1, set.size());
        assertTrue(set.contains(new Square(3)));
        set.add(new Rect(3, 4));
        set.add(new Rect(4, 3));
        assertEquals(3, set.size());
    }

    @Test
    void hashCodeSpreadsDifferentRects() {
        Set<Integer> codes = new HashSet<>();
        for (int w = 1; w <= 30; w++) {
            for (int h = 1; h <= 30; h++) codes.add(new Rect(w, h).hashCode());
        }
        assertTrue(codes.size() >= 400, "900 different rects gave only " + codes.size() + " hash codes");
        assertNotEquals(new Rect(3, 4).hashCode(), new Rect(4, 3).hashCode(), "3x4 and 4x3 should differ");
    }

    @Test
    void withWidthOnARect() {
        Rect r = new Rect(3, 4);
        Rect w = r.withWidth(10);
        assertEquals(new Rect(10, 4), w);
        assertEquals(new Rect(3, 4), r, "r is not changed");
        assertEquals(1, r.withWidth(1).width());
        assertThrows(IllegalArgumentException.class, () -> r.withWidth(0));
        assertThrows(IllegalArgumentException.class, () -> r.withWidth(-3));
    }

    @Test
    void squareConstructorAndObservers() {
        assertThrows(IllegalArgumentException.class, () -> new Square(0));
        assertThrows(IllegalArgumentException.class, () -> new Square(-2));
        Square s = new Square(6);
        assertEquals(6, s.side());
        assertEquals(6, s.width());
        assertEquals(6, s.height());
        assertEquals(36, s.area());
        assertEquals("6x6", s.toString());
        assertTrue(s instanceof Rect);
    }

    @Test
    void growMakesASquare() {
        Square s = new Square(4);
        assertEquals(7, s.grow(3).side());
        assertEquals(4, s.grow(0).side());
        assertEquals(1, s.grow(-3).side());
        assertEquals(4, s.side(), "s is not changed");
        assertThrows(IllegalArgumentException.class, () -> s.grow(-4));
        assertThrows(IllegalArgumentException.class, () -> s.grow(-100));
    }

    @Test
    void aSquareKeepsTheRectSpecOfWithWidth() {
        Rect r = new Square(3).withWidth(5);
        assertEquals(5, r.width());
        assertEquals(3, r.height(), "withWidth keeps the height; the result is no longer a square");
        assertEquals(new Rect(5, 3), r);
        assertEquals(new Square(3), new Square(3).withWidth(3));
        assertThrows(IllegalArgumentException.class, () -> new Square(3).withWidth(0));
    }

    @Test
    void codeWrittenForRectsWorksOnSquares() {
        Rect[] all = {new Rect(2, 6), new Square(4), new Rect(1, 1), new Square(1)};
        int total = 0;
        for (Rect r : all) {
            Rect wider = r.withWidth(r.width() + 1);
            assertEquals(r.height(), wider.height());
            assertEquals(r.width() + 1, wider.width());
            total += wider.area();
        }
        assertEquals(3 * 6 + 5 * 4 + 2 * 1 + 2 * 1, total);
    }
}
