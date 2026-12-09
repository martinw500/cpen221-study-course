package practice.exam.strbst;

/** A tree with a value and two subtrees, left and right. */
public final class BstNode implements StrBst {
    private final String value;
    private final StrBst left;
    private final StrBst right;
    private final int size;

    public BstNode(String value, StrBst left, StrBst right) {
        this.value = value;
        this.left = left;
        this.right = right;
        this.size = 1 + left.size() + right.size();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public StrBst insert(String s) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean contains(String s) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int height() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int countInRange(String lo, String hi) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String kthSmallest(int k) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean isBalanced() {
        throw new UnsupportedOperationException("TODO");
    }

    /** (value left right). Example: (kiwi (fig . .) .) */
    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
