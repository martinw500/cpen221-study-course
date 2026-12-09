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

    /** The empty tree prints as a dot. */
    @Override
    public String toString() {
        return ".";
    }
}
