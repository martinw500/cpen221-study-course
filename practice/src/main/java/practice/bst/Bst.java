package practice.bst;

import java.util.List;

/**
 * An immutable binary search tree of distinct ints.
 *
 * <pre>
 * Bst = Leaf + Node(value: int, left: Bst, right: Bst)
 * </pre>
 *
 * Rep invariant: in every Node, every value in left is less than value, and every value
 * in right is greater than value. So there are no duplicates.
 *
 * <p>Every method may assume the rep invariant, and every method that returns a Bst must
 * return one that satisfies it. No method changes an existing tree.
 *
 * <p>You may add helper methods to this interface. If you do, implement them in both
 * Leaf and Node, and do not make them static.
 */
public interface Bst {

    /** @return the empty tree */
    static Bst empty() {
        return Leaf.get();
    }

    /** @return the number of values in the tree */
    int size();

    /**
     * @return true if and only if x is in the tree. Use the search-tree order: look on one
     *         side only.
     */
    boolean contains(int x);

    /**
     * @return a tree with every value of this one plus x. If x is already present, the
     *         result has the same values as this tree. This tree does not change.
     */
    Bst insert(int x);

    /**
     * @return the smallest value in the tree
     * @throws java.util.NoSuchElementException if the tree is empty
     */
    int min();

    /** @return a new list of every value in the tree, in increasing order */
    List<Integer> inOrder();

    /**
     * @return how many values v in the tree have lo <= v <= hi. 0 if lo > hi.
     */
    int countBetween(int lo, int hi);

    /**
     * @return a tree with every value of this one except x. If x is not present, the
     *         result has the same values as this tree. This tree does not change.
     */
    Bst remove(int x);

    /** @return the number of values on the longest path from the root down. 0 if empty. */
    int height();
}
