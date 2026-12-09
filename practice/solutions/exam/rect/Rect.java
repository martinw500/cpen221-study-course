package practice.exam.rect;

public class Rect {
    private final int width;
    private final int height;

    public Rect(int width, int height) {
        if (width < 1 || height < 1) throw new IllegalArgumentException("sides must be at least 1");
        this.width = width;
        this.height = height;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int area() {
        return width * height;
    }

    public Rect withWidth(int newWidth) {
        return new Rect(newWidth, height);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rect r)) return false;
        return width == r.width && height == r.height;
    }

    @Override
    public int hashCode() {
        return 31 * width + height;
    }

    @Override
    public String toString() {
        return width + "x" + height;
    }
}
