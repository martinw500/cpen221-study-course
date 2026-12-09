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
        return 0;
    }

    @Override
    public int sum() {
        return 0;
    }

    @Override
    public boolean contains(int x) {
        return false;
    }

    @Override
    public IntList append(IntList other) {
        return other;                      // nothing in front of other
    }

    @Override
    public IntList reverse() {
        return this;
    }

    @Override
    public int max() {
        throw new java.util.NoSuchElementException("empty list has no max");
    }

    @Override
    public IntList reverseOnto(IntList acc) {
        return acc;                       // nothing left to move
    }

    /** The empty list prints as []. */
    @Override
    public String toString() {
        return "[]";
    }
}
