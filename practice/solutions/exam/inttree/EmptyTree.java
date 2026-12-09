package practice.exam.inttree;

/** The empty tree. There is only one: EmptyTree.get(). */
public final class EmptyTree implements IntTree {
    private static final EmptyTree INSTANCE = new EmptyTree();

    private EmptyTree() { }

    /** @return the empty tree */
    public static EmptyTree get() {
        return INSTANCE;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public int sum() {
        return 0;
    }

    @Override
    public int height() {
        return 0;
    }

    @Override
    public boolean contains(int x) {
        return false;                     // nothing is in an empty tree
    }

    @Override
    public boolean isBst() {
        return true;
    }

    @Override
    public boolean isBstBetween(long lo, long hi) {
        return true;                      // no values, so none is out of range
    }

    /** The empty tree prints as a dot. */
    @Override
    public String toString() {
        return ".";
    }
}
