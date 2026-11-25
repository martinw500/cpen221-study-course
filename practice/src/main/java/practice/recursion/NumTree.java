package practice.recursion;

/**
 * An immutable binary tree of ints.
 *
 * <pre>
 * NumTree = Nil + Branch(value: int, left: NumTree, right: NumTree)
 * </pre>
 *
 * You may add helper methods to this interface. If you add one here, both
 * Nil and Branch must implement it.
 */
public interface NumTree {
    /** Sum of every value. 0 for an empty tree. */
    int sum();

    /** True if and only if x is somewhere in the tree. The values may be in any order. */
    boolean contains(int x);

    /** Number of leaves: Branches whose left and right are both Nil. */
    int leaves();

    /**
     * Largest value in the tree.
     * @throws java.util.NoSuchElementException if the tree is empty
     */
    int max();

    /** A new tree that is the left-right mirror image of this one. This tree is unchanged. */
    NumTree mirror();

    /**
     * True if and only if this is a binary search tree: for every Branch, every
     * value in its left subtree is less than its value, and every value in its
     * right subtree is greater. Nil is a BST.
     */
    boolean isBst();
}
