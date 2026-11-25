package practice.recursion;

public interface NumTree {
    /** Sum of every value. 0 for an empty tree. */
    int sum();

    /** True if and only if x is somewhere in the tree. The values may be in any order. */
    boolean contains(int x);

    int leaves();

    int max();

    NumTree mirror();

    boolean isBst();

    // ---- helpers added to the interface, so both variants implement them ----

    /** The larger of floor and every value in this tree. Nil returns floor. */
    int maxAtLeast(int floor);

    /**
     * True if every node is a BST node AND every value is strictly between lo and hi.
     * long bounds, so Integer.MIN_VALUE and MAX_VALUE still fit strictly inside.
     */
    boolean isBstBetween(long lo, long hi);
}
