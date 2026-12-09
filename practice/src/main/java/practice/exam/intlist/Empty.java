package practice.exam.intlist;

/** The empty list. There is only one: Empty.get(). */
public final class Empty implements IntList {
    private static final Empty INSTANCE = new Empty();

    private Empty() { }

    /** @return the empty list */
    public static Empty get() {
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
    public boolean contains(int x) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public IntList append(IntList other) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public IntList reverse() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int max() {
        throw new UnsupportedOperationException("TODO");
    }

    /** The empty list prints as []. */
    @Override
    public String toString() {
        return "[]";
    }
}
