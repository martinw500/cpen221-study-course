package practice.basics;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import practice.basics.Shapes.Circle;
import practice.basics.Shapes.Rectangle;
import practice.basics.Shapes.Shape;
import practice.basics.Shapes.Square;

@Tag("smoke")
class ShapesSmokeTest {
    @Test
    void areas() {
        assertEquals(Math.PI, new Circle(1).area(), 1e-9);
        assertEquals(6.0, new Rectangle(2, 3).area(), 1e-9);
        assertEquals(9.0, new Square(3).area(), 1e-9);
    }

    @Test
    void names() {
        assertEquals("circle", new Circle(1).name());
        assertEquals("square", new Square(1).name(), "Square must override name()");
    }

    @Test
    void totalAreaAddsUp() {
        List<Shape> shapes = List.of(new Rectangle(2, 3), new Square(2));
        assertEquals(10.0, Shapes.totalArea(shapes), 1e-9);
    }
}
