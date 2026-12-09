package practice.exam.inttree;

/** A tree with a value and two subtrees, left and right. */
public final class TreeNode implements IntTree {
    private final int value;
    private final IntTree left;
    private final IntTree right;

    public TreeNode(int value, IntTree left, IntTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    @Override
    public int size() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int sum() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int height() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean contains(int x) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean isBst() {
        throw new UnsupportedOperationException("TODO");
    }

    /** (value left right). Example: (3 (2 . .) .) */
    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
