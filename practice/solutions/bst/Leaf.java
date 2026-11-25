package practice.bst;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public final class Leaf implements Bst {
    private static final Leaf INSTANCE = new Leaf();

    private Leaf() { }

    public static Leaf get() {
        return INSTANCE;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public boolean contains(int x) {
        return false;
    }

    @Override
    public Bst insert(int x) {
        return new Node(x, this, this);
    }

    @Override
    public int min() {
        throw new NoSuchElementException("empty tree");
    }

    @Override
    public List<Integer> inOrder() {
        return new ArrayList<>();
    }

    @Override
    public int countBetween(int lo, int hi) {
        return 0;
    }

    @Override
    public Bst remove(int x) {
        return this;
    }

    @Override
    public int height() {
        return 0;
    }
}
