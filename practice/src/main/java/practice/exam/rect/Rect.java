package practice.exam.rect;

/**
 * An immutable rectangle with whole-number sides, both at least 1.
 *
 * <p>Write the five TODOs. Do not change any signature. The tests enforce:
 * <ul>
 *   <li>Two Rects are equal exactly when they have the same width and the same height. This
 *       holds for any two Rects, including a {@link Square} and a plain Rect: a Square of
 *       side 3 equals a Rect 3 by 3, and the other way round (equals must be symmetric).
 *   <li>Equal Rects have equal hash codes. Rects that are not equal should usually have
 *       different ones, so a HashSet of many Rects stays fast. The tests check two cases:
 *       3x4 and 4x3 have different hash codes, and the 900 Rects from 1x1 to 30x30 have at
 *       least 400 different hash codes between them.
 *   <li>{@code equals(null)} and equals of an object that is not a Rect are false, never an exception.
 *   <li>Constructor and {@code withWidth} throw IllegalArgumentException for a side below 1.
 * </ul>
 */
public class Rect {
    private final int width;
    private final int height;

    /**
     * @throws IllegalArgumentException if width < 1 or height < 1
     */
    public Rect(int width, int height) {
        // TODO 1
        this.width = 1;
        this.height = 1;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** The area, width * height. */
    public int area() {
        // TODO 2
        return -1;
    }

    /**
     * A Rect with the given width and the SAME height as this one. Does not change this Rect.
     * Every subtype of Rect must keep this promise.
     *
     * @throws IllegalArgumentException if newWidth < 1
     */
    public Rect withWidth(int newWidth) {
        // TODO 3
        return null;
    }

    /** True if o is a Rect (of any subtype) with the same width and height as this one. */
    @Override
    public boolean equals(Object o) {
        // TODO 4
        return false;
    }

    /** Consistent with equals. */
    @Override
    public int hashCode() {
        // TODO 5
        return 0;
    }

    /** For example "3x4": width, the letter x, height. */
    @Override
    public String toString() {
        return width + "x" + height;
    }
}
