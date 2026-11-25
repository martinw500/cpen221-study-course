package practice.recursion;

/** The empty tree. There is one, shared: Nil.get(). */
public final class Nil implements NumTree {
    private static final Nil INSTANCE = new Nil();

    private Nil() { }

    public static Nil get() {
        return INSTANCE;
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

    @Override
    public String toString() {
        return ".";
    }
}
