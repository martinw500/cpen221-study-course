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

    /** The empty tree prints as a dot. */
    @Override
    public String toString() {
        return ".";
    }
}
