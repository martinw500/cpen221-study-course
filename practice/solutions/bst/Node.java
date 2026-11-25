package practice.bst;

import java.util.List;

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
        return 1 + left.size() + right.size();
    }

    @Override
    public boolean contains(int x) {
        if (x == value) {
            return true;
        }
        return x < value ? left.contains(x) : right.contains(x);   // one side only
    }

    @Override
    public Bst insert(int x) {
        if (x < value) {
            return new Node(value, left.insert(x), right);
        }
        if (x > value) {
            return new Node(value, left, right.insert(x));
        }
        return this;   // already present: same values, and it is immutable, so sharing is safe
    }

    @Override
    public int min() {
        return left == Leaf.get() ? value : left.min();
    }

    @Override
    public List<Integer> inOrder() {
        List<Integer> out = left.inOrder();   // a new list each time, so adding to it is safe
        out.add(value);
        out.addAll(right.inOrder());
        return out;
    }

    @Override
    public int countBetween(int lo, int hi) {
        if (lo > hi) {
            return 0;
        }
        int count = (lo <= value && value <= hi) ? 1 : 0;
        if (lo < value) {
            count += left.countBetween(lo, hi);    // only smaller values live on the left
        }
        if (hi > value) {
            count += right.countBetween(lo, hi);   // only larger values live on the right
        }
        return count;
    }

    @Override
    public Bst remove(int x) {
        if (x < value) {
            return new Node(value, left.remove(x), right);
        }
        if (x > value) {
            return new Node(value, left, right.remove(x));
        }
        if (left == Leaf.get()) {
            return right;
        }
        if (right == Leaf.get()) {
            return left;
        }
        int next = right.min();   // smallest value bigger than this one
        return new Node(next, left, right.remove(next));
    }

    @Override
    public int height() {
        return 1 + Math.max(left.height(), right.height());
    }
}
