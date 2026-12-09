package practice.exam.inttree;

/**
 * An immutable binary tree of ints, from the lecture on recursive types.
 *
 * <pre>
 * IntTree = EmptyTree + TreeNode(value: int, left: IntTree, right: IntTree)
 * </pre>
 *
 * <p>You may add helper methods to this interface. If you do, implement them in both
 * EmptyTree and TreeNode, and do not make them static.
 */
public interface IntTree {

    /** @return the number of values in the tree; 0 for an empty tree */
    int size();

    /** @return the sum of the values in the tree; 0 for an empty tree */
    int sum();

    /**
     * @return the number of values on the longest path from the root down; 0 for an
     *         empty tree
     */
    int height();

    /** @return true if and only if x is in the tree. The values can be in any order. */
    boolean contains(int x);

    /**
     * A tree is a binary search tree (BST) if, for every TreeNode, every value in its left
     * subtree is less than its value, and every value in its right subtree is greater than
     * its value.
     *
     * @return true if and only if the tree is a BST. The empty tree is a BST.
     */
    boolean isBst();

    // ---- helper added to the interface, so both variants implement it ----

    /**
     * @return true if and only if the tree is a BST and every value v in it has
     *         lo &lt; v &lt; hi. long bounds, so that every int fits strictly inside.
     */
    boolean isBstBetween(long lo, long hi);
}
