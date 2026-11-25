package practice.recursion;

/** A node with a value and two subtrees. */
public final class Branch implements NumTree {
    private final int value;
    private final NumTree left;
    private final NumTree right;

    public Branch(int value, NumTree left, NumTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    @Override
    public int sum() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean contains(int x) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int leaves() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int max() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public NumTree mirror() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean isBst() {
        throw new UnsupportedOperationException("TODO");
    }

    /** (value left right), with "." for Nil. Example: (7 (3 . .) .) */
    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
