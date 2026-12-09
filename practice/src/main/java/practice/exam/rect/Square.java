package practice.exam.rect;

/**
 * A Rect whose sides are equal. A Square is a subtype of Rect: anything that works with any
 * Rect must still work, and give the answers the Rect spec promises, when it is given a Square.
 * That includes {@code withWidth}: on a Square of side 3, {@code withWidth(5)} must return a Rect
 * 5 wide and 3 high (not a square). Do not change any signature.
 */
public class Square extends Rect {

    /**
     * A square with the given side.
     *
     * @throws IllegalArgumentException if side < 1
     */
    public Square(int side) {
        // TODO 1
        super(1, 1);
    }

    /** The side length. */
    public int side() {
        // TODO 2
        return -1;
    }

    /**
     * A Square whose side is this side plus delta (delta may be negative or zero).
     *
     * @throws IllegalArgumentException if the new side would be below 1
     */
    public Square grow(int delta) {
        // TODO 3
        return null;
    }
}
