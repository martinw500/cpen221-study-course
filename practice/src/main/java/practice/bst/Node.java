package practice.bst;

import java.util.List;

/**
 * A non-empty tree: a value with a left and a right subtree.
 * Everything in left is less than value; everything in right is greater.
 *
 * <p>Fill in Leaf too. Hints: the base cases live in Leaf. For remove, the hard case is a
 * node with two non-empty children: replace its value with the smallest value in the
 * right subtree, and remove that value from the right subtree.
 */
public final class Node implements Bst {
    private final int value;
    private final Bst left;
    private final Bst right;

    Node(int value, Bst left, Bst right) {
        this.value = value;
        this.left = left;
        this.right = right;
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
