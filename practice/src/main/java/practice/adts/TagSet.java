package practice.adts;

import java.util.List;

/**
 * An immutable set of tags, like the labels on a photo. Tags are not case-sensitive:
 * "Beach", "beach" and " BEACH " are all the same tag, "beach".
 *
 * <p>Abstract value: a set of lowercase, non-empty strings with no spaces at either end.
 *
 * <p>You choose the representation. Write your rep invariant and abstraction function
 * as comments next to your fields, then make checkRep check the rep invariant.
 */
public final class TagSet {

    // TODO: fields, with the rep invariant and abstraction function written next to them

    /**
     * Makes a tag set from a list of tags. Each tag is trimmed and lowercased first.
     * Repeats are fine: they count once. Later changes to {@code tags} do not change
     * this set.
     *
     * @throws IllegalArgumentException if tags is null, contains null, or contains a tag
     *         that is empty after trimming
     */
    public TagSet(List<String> tags) {
        throw new UnsupportedOperationException("TODO");
    }

    /** @return the number of distinct tags */
    public int size() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: tag is not null
     *
     * @return true if this set has tag, ignoring case and spaces at either end
     */
    public boolean contains(String tag) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return the tags in alphabetical order. The caller may change the returned list
     *         without affecting this set.
     */
    public List<String> tags() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return a tag set with every tag of this one plus {@code tag} (trimmed and
     *         lowercased). This set does not change.
     * @throws IllegalArgumentException if tag is null or empty after trimming
     */
    public TagSet with(String tag) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Checks the rep invariant.
     *
     * @throws IllegalStateException if the rep invariant does not hold
     */
    public void checkRep() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Two tag sets are equal when they have the same tags. */
    @Override
    public boolean equals(Object other) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Must agree with equals. */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("TODO");
    }
}
