package practice.basics;

import java.util.List;

/** A small shape hierarchy. Fill in every TODO. */
public final class Shapes {
    private Shapes() { }

    /** Anything with an area and a name. */
    public interface Shape {
        /** @return the area, which is >= 0 */
        double area();

        /** @return the kind of shape in lower case: "circle", "rectangle" or "square" */
        String name();
    }

    /** A circle with a radius. */
    public static class Circle implements Shape {
        private final double radius;

        /** @throws IllegalArgumentException if radius < 0 */
        public Circle(double radius) {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public double area() {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public String name() {
            throw new UnsupportedOperationException("TODO");
        }
    }

    /** A rectangle with a width and a height. */
    public static class Rectangle implements Shape {
        private final double width;
        private final double height;

        /** @throws IllegalArgumentException if width < 0 or height < 0 */
        public Rectangle(double width, double height) {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public double area() {
            throw new UnsupportedOperationException("TODO");
        }

        @Override
        public String name() {
            throw new UnsupportedOperationException("TODO");
        }
    }

    /**
     * A square is a rectangle whose width and height are both {@code side}.
     * Reuse Rectangle: extend it, and call its constructor with super(...).
     * Its name is "square".
     */
    public static class Square extends Rectangle {
        /** @throws IllegalArgumentException if side < 0 */
        public Square(double side) {
            super(0, 0);   // TODO: replace this line
            throw new UnsupportedOperationException("TODO");
        }
    }

    /**
     * requires: shapes is not null and has no null elements
     * effects:  returns the total area of all the shapes. 0 for an empty list.
     */
    public static double totalArea(List<Shape> shapes) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: shapes is not null and has no null elements
     * effects:  returns how many shapes have the given name, like "square".
     */
    public static int countNamed(List<Shape> shapes, String name) {
        throw new UnsupportedOperationException("TODO");
    }
}
