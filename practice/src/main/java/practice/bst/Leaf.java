package practice.bst;

import java.util.List;

/** The empty tree. There is only one, shared by everyone: Leaf.get(). */
public final class Leaf implements Bst {
    private static final Leaf INSTANCE = new Leaf();

    private Leaf() { }

    public static Leaf get() {
        return INSTANCE;
    }

    @Override
    public int size() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean contains(int x) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Bst insert(int x) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int min() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Integer> inOrder() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int countBetween(int lo, int hi) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Bst remove(int x) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int height() {
        throw new UnsupportedOperationException("TODO");
    }
}
