package practice.exam.rect;

public class Square extends Rect {
    public Square(int side) {
        super(side, side);
    }

    public int side() {
        return width();
    }

    public Square grow(int delta) {
        return new Square(side() + delta);
    }
}
