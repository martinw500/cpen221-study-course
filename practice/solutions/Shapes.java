package practice.basics;

import java.util.List;

public final class Shapes {
    private Shapes() { }

    public interface Shape {
        double area();

        String name();
    }

    public static class Circle implements Shape {
        private final double radius;

        public Circle(double radius) {
            if (radius < 0) {
                throw new IllegalArgumentException("negative radius: " + radius);
            }
            this.radius = radius;
        }

        @Override
        public double area() {
            return Math.PI * radius * radius;
        }

        @Override
        public String name() {
            return "circle";
        }
    }

    public static class Rectangle implements Shape {
        private final double width;
        private final double height;

        public Rectangle(double width, double height) {
            if (width < 0 || height < 0) {
                throw new IllegalArgumentException("negative side");
            }
            this.width = width;
            this.height = height;
        }

        @Override
        public double area() {
            return width * height;
        }

        @Override
        public String name() {
            return "rectangle";
        }
    }

    public static class Square extends Rectangle {
        public Square(double side) {
            super(side, side);   // Rectangle checks for negatives
        }

        @Override
        public String name() {
            return "square";
        }
    }

    public static double totalArea(List<Shape> shapes) {
        double total = 0;
        for (Shape s : shapes) {
            total += s.area();   // each shape's own area(): polymorphism
        }
        return total;
    }

    public static int countNamed(List<Shape> shapes, String name) {
        int count = 0;
        for (Shape s : shapes) {
            if (s.name().equals(name)) {
                count++;
            }
        }
        return count;
    }
}
