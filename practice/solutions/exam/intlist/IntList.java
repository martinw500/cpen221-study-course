package practice.exam.intlist;

/**
 * An immutable list of ints, built the recursive way.
 *
 * <pre>
 * IntList = Empty + Cons(head: int, tail: IntList)
 * </pre>
 *
 * A Cons is one number (the head) in front of a shorter list (the tail). The list
 * 1, 2, 3 is new Cons(1, new Cons(2, new Cons(3, Empty.get()))), and it prints as
 * 1 :: 2 :: 3 :: [].
 *
 * <p>No method changes an existing list. You may add helper methods to this interface.
 * If you do, implement them in both Empty and Cons, and do not make them static.
 */
public interface IntList {

    /** @return the number of values in the list; 0 for the empty list */
    int size();

    /** @return the sum of the values in the list; 0 for the empty list */
    int sum();

    /** @return true if and only if x is in the list */
    boolean contains(int x);

    /**
     * @return a list of the values of this list followed by the values of other, in
     *         order. Neither list changes.
     */
    IntList append(IntList other);

    /** @return a list of the same values in the opposite order. This list does not change. */
    IntList reverse();

    /**
     * @return the largest value in the list
     * @throws java.util.NoSuchElementException if the list is empty
     */
    int max();

    // ---- helper added to the interface, so both variants implement it ----

    /** @return the values of this list in the opposite order, followed by the values of acc */
    IntList reverseOnto(IntList acc);
}
