package practice.basics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import practice.basics.Shapes.Circle;
import practice.basics.Shapes.Rectangle;
import practice.basics.Shapes.Shape;
import practice.basics.Shapes.Square;

@Tag("grade")
class ShapesGradeTest {
    @Test
    void negativeSizesThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Circle(-1));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(-1, 2));
        assertThrows(IllegalArgumentException.class, () -> new Rectangle(2, -1));
        assertThrows(IllegalArgumentException.class, () -> new Square(-0.5));
    }

    @Test
    void zeroIsFine() {
        assertEquals(0.0, new Circle(0).area(), 1e-12);
        assertEquals(0.0, new Square(0).area(), 1e-12);
    }

    @Test
    void squareIsARectangle() {
        Rectangle r = new Square(4);
        assertTrue(r instanceof Shape);
        assertEquals(16.0, r.area(), 1e-9, "Square should reuse Rectangle's area through super(side, side)");
        assertEquals("square", r.name(), "the object is a Square, so Square's name() runs");
        assertEquals("rectangle", new Rectangle(4, 4).name());
    }

    @Test
    void totalAreaOfEmptyIsZero() {
        assertEquals(0.0, Shapes.totalArea(List.of()), 1e-12);
    }

    @Test
    void totalAreaMixed() {
        List<Shape> shapes = List.of(new Circle(2), new Rectangle(1, 5), new Square(1), new Circle(0));
        assertEquals(Math.PI * 4 + 5 + 1, Shapes.totalArea(shapes), 1e-9);
    }

    @Test
    void countNamedSeparatesSquaresFromRectangles() {
        List<Shape> shapes = List.of(new Square(1), new Rectangle(1, 1), new Square(2), new Circle(1));
        assertEquals(2, Shapes.countNamed(shapes, "square"));
        assertEquals(1, Shapes.countNamed(shapes, "rectangle"));
        assertEquals(1, Shapes.countNamed(shapes, "circle"));
        assertEquals(0, Shapes.countNamed(shapes, "triangle"));
    }
}
