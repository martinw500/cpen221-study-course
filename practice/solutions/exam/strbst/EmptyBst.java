package practice.exam.strbst;

/** The empty tree. There is only one: EmptyBst.get(). */
public final class EmptyBst implements StrBst {
    private static final EmptyBst INSTANCE = new EmptyBst();

    private EmptyBst() { }

    /** @return the empty tree */
    public static EmptyBst get() {
        return INSTANCE;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public StrBst insert(String s) {
        return new BstNode(s, this, this);   // the search ends here: a new leaf
    }

    @Override
    public boolean contains(String s) {
        return false;
    }

    @Override
    public int height() {
        return 0;
    }

    @Override
    public int countInRange(String lo, String hi) {
        return 0;
    }

    @Override
    public String kthSmallest(int k) {
        throw new IndexOutOfBoundsException("no value at position " + k);
    }

    @Override
    public boolean isBalanced() {
        return true;
    }

    /** The empty tree prints as a dot. */
    @Override
    public String toString() {
        return ".";
    }
}
