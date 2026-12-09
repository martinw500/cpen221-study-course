package practice.exam.intlist;

/** A non-empty list: a head value in front of a tail list. */
public final class Cons implements IntList {
    private final int head;
    private final IntList tail;

    public Cons(int head, IntList tail) {
        this.head = head;
        this.tail = tail;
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

    /** head :: tail. Example: 1 :: 2 :: [] */
    @Override
    public String toString() {
        return head + " :: " + tail;
    }
}
