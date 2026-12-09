package practice.exam;

import java.util.Map;
import java.util.Set;
import practice.adts.Pair;

/**
 * From Lab 4: a finite set of String elements with a binary operation given by a table,
 * where {@code table.get(new Pair<>(a, b))} is a * b (the row is the left operand).
 * Example: elements {x1, x2, x3} and xi * xj = x((i + j - 1) mod 3 + 1), so x1 * x2 = x3
 * and the identity is x3.
 *
 * <p>A GroupTable is immutable: a client must not be able to change one by changing the set or
 * map it passed to the constructor, or the set it passed to isSubgroup. Choose the fields
 * yourself, write the rep invariant above them, and do not change any method signature.
 * Methods other than the constructor may assume their {@code requires} clauses.
 */
public class GroupTable {

    /**
     * @throws IllegalArgumentException if elements or table is null; if elements is empty or
     *     contains null or ""; or if for some two elements a and b (possibly equal) the
     *     table has no entry for {@code new Pair<>(a, b)} or maps it to null. A result that
     *     is not an element is allowed.
     */
    public GroupTable(Set<String> elements, Map<Pair<String>, String> table) {
        throw new UnsupportedOperationException("TODO");
    }

    /** requires: a and b are elements. Returns a * b. */
    public String product(String a, String b) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: a is an element, n >= 1.
     * Returns a^n, where a^1 = a and a^(n+1) = a * a^n. In the example, power("x1", 3) is "x3".
     * Result is only defined when every product on the way is in the table; you may assume it is.
     */
    public String power(String a, int n) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Returns the element e with a * e = a and e * a = a for every element a, or "" if
     * there is none.
     */
    public String getIdentity() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: this is a group (isGroup() is true) and a is an element.
     * Returns the smallest m >= 1 with a^m equal to the identity. In the example, the
     * order of "x1" is 3 and the order of "x3" is 1.
     */
    public int order(String a) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: this is a group and a is an element.
     * Returns the element a' with a * a' = identity and a' * a = identity.
     */
    public String getInverse(String a) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Returns true if this is a group: (1) there is an identity; (2) every element has an
     * inverse that is an element; (3) the operation is associative; (4) every product of
     * two elements is an element.
     */
    public boolean isGroup() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: this is a group, h is a non-empty subset of the elements.
     * Returns true if and only if h is a subgroup: the inverse of every element of h is in
     * h, and s * t is in h for all s and t in h. Does not change h.
     */
    public boolean isSubgroup(Set<String> h) {
        throw new UnsupportedOperationException("TODO");
    }
}
