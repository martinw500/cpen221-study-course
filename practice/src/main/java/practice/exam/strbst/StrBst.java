package practice.exam.strbst;

/**
 * An immutable binary search tree of distinct Strings, ordered by String.compareTo.
 *
 * <pre>
 * StrBst = EmptyBst + BstNode(value: String, left: StrBst, right: StrBst)
 * </pre>
 *
 * Rep invariant: in every BstNode, every value in left is less than value, and every
 * value in right is greater than value (by compareTo). So there are no duplicates.
 *
 * <p>Every method may assume the rep invariant, and every method that returns a StrBst
 * must return one that satisfies it. No method changes an existing tree. contains and
 * countInRange must use the search-tree order: they never look inside a subtree that
 * cannot hold the answer. (The grading tests check this with a tree that breaks the rep
 * invariant on purpose, inside a subtree a correct search never visits.)
 *
 * <p>You may add helper methods to this interface. If you do, implement them in both
 * EmptyBst and BstNode, and do not make them static.
 */
public interface StrBst {

    /** @return the number of values in the tree. Provided. */
    int size();

    /**
     * @return a tree with every value of this one plus s, where s goes where a search for
     *         s ends (as a new leaf). If s is already present, the result has the same
     *         values as this tree. This tree does not change.
     */
    StrBst insert(String s);

    /** @return true if and only if s is in the tree */
    boolean contains(String s);

    /** @return the number of values on the longest path from the root down; 0 if empty */
    int height();

    /** @return how many values v in the tree have lo &lt;= v &lt;= hi; 0 if lo &gt; hi */
    int countInRange(String lo, String hi);

    /**
     * @param k a position, counting from 1: kthSmallest(1) is the smallest value
     * @return the k-th smallest value in the tree
     * @throws IndexOutOfBoundsException if k &lt; 1 or k &gt; size()
     */
    String kthSmallest(int k);

    /**
     * @return true if and only if, at every BstNode, the heights of its left and right
     *         subtrees differ by at most 1. The empty tree is balanced.
     */
    boolean isBalanced();
}
