package practice.adts;

import java.util.Map;
import java.util.Set;

/**
 * An immutable set of elements together with an operation table. For every two
 * elements a and b, the table gives the result of a * b under the key
 * {@code new Pair<>(a, b)}. The row is the left operand.
 *
 * <p>Choose the fields yourself. A client must not be able to change a group by
 * changing a set or map it passed in, or one a getter returned.
 */
public class ProbableGroup {

    /**
     * requires: nothing.
     * effects: a group with these elements and this table.
     *
     * @throws IllegalArgumentException if {@code elements} or {@code opTable} is null;
     *     if {@code elements} is empty or contains null or ""; or if for some two
     *     elements a and b (possibly the same), {@code opTable} has no entry for
     *     {@code new Pair<>(a, b)} or maps it to null. A result that is not one of
     *     the elements is allowed.
     */
    public ProbableGroup(Set<String> elements, Map<Pair<String>, String> opTable) {
        throw new UnsupportedOperationException("TODO");
    }

    /** effects: the elements. Changing the returned set must not change this group. */
    public Set<String> getElements() {
        throw new UnsupportedOperationException("TODO");
    }

    /** effects: the operation table. Changing the returned map must not change this group. */
    public Map<Pair<String>, String> getOpTable() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: {@code a} and {@code b} are elements.
     * effects: returns a * b.
     */
    public String product(String a, String b) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * effects: returns the element e such that a * e = a and e * a = a for every
     * element a, or "" if there is no such element.
     */
    public String getIdentity() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * effects: returns true if a * b = b * a for every two elements a and b,
     * and false otherwise.
     */
    public boolean isCommutative() {
        throw new UnsupportedOperationException("TODO");
    }
}
