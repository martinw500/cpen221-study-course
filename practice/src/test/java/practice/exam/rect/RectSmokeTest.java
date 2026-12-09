package practice.exam.rect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class RectSmokeTest {
    @Test
    void areaAndEquality() {
        assertEquals(12, new Rect(3, 4).area());
        assertEquals(new Rect(3, 4), new Rect(3, 4));
        assertEquals(new Rect(3, 4).hashCode(), new Rect(3, 4).hashCode());
    }

    @Test
    void hashSetFindsEqualRects() {
        Set<Rect> set = new HashSet<>();
        set.add(new Rect(2, 5));
        assertTrue(set.contains(new Rect(2, 5)));
    }

    @Test
    void squareBasics() {
        Square s = new Square(3);
        assertEquals(3, s.side());
        assertEquals(9, s.area());
        assertEquals(new Rect(3, 3), s);
    }

    @Test
    void withWidthOnASquare() {
        assertEquals(new Rect(5, 3), new Square(3).withWidth(5));
    }

    @Test
    void badSidesThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Rect(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Square(0));
    }
}
