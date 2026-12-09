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
        return 1 + left.size() + right.size();
    }

    @Override
    public int sum() {
        return value + left.sum() + right.sum();
    }

    @Override
    public int height() {
        return 1 + Math.max(left.height(), right.height());
    }

    @Override
    public boolean contains(int x) {
        return value == x || left.contains(x) || right.contains(x);   // any order: search both sides
    }

    @Override
    public boolean isBst() {
        return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    @Override
    public boolean isBstBetween(long lo, long hi) {
        if (value <= lo || value >= hi) {
            return false;
        }
        // everything on the left must also be below this value; everything on the right above it
        return left.isBstBetween(lo, value) && right.isBstBetween(value, hi);
    }

    /** (value left right). Example: (3 (2 . .) .) */
    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
