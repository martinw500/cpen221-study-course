package practice.recursion;

public final class Branch implements NumTree {
    private final int value;
    private final NumTree left;
    private final NumTree right;

    public Branch(int value, NumTree left, NumTree right) {
        this.value = value;
        this.left = left;
        this.right = right;
    }

    @Override
    public int sum() {
        return value + left.sum() + right.sum();
    }

    @Override
    public boolean contains(int x) {
        return value == x || left.contains(x) || right.contains(x);   // any order: search both sides
    }

    @Override
    public int leaves() {
        if (left == Nil.get() && right == Nil.get()) return 1;   // this is a leaf
        return left.leaves() + right.leaves();
    }

    @Override
    public int max() {
        return maxAtLeast(value);     // start from a real value, never from 0
    }

    @Override
    public int maxAtLeast(int floor) {
        int best = Math.max(floor, value);
        return right.maxAtLeast(left.maxAtLeast(best));
    }

    @Override
    public NumTree mirror() {
        return new Branch(value, right.mirror(), left.mirror());   // swap AND recurse
    }

    @Override
    public boolean isBst() {
        return isBstBetween(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    @Override
    public boolean isBstBetween(long lo, long hi) {
        if (value <= lo || value >= hi) return false;
        // everything on the left must also be below value; on the right, above it
        return left.isBstBetween(lo, value) && right.isBstBetween(value, hi);
    }

    @Override
    public String toString() {
        return "(" + value + " " + left + " " + right + ")";
    }
}
