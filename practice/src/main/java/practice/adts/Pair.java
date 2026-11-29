package practice.adts;

/**
 * An ordered pair of two elements. Immutable: it cannot change after it is created.
 * Two pairs are equal when their first elements are equal and their second elements are equal.
 */
public record Pair<E>(E first, E second) {
}
