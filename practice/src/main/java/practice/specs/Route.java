package practice.specs;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * A bus route: the stops a bus visits, in order, written like {@code "Main>Oak>Elm"}.
 * A route may visit the same stop more than once, as in {@code "Main>Oak>Main"}.
 *
 * <p>Implement each method so it does exactly what its spec says. Read every
 * {@code @throws} line: each one is a promise the grading tests check.
 */
public final class Route {
    private final List<String> stops;

    /**
     * Makes a route from text like {@code "Main>Oak>Elm"}. Stop names are separated by
     * {@code '>'}, and spaces at either end of a name are removed, so
     * {@code " Main > Oak "} has the stops "Main" and "Oak".
     *
     * @throws IllegalArgumentException if text is null; if any stop name is empty after
     *         removing spaces (this includes {@code ""}, {@code "Main>>Oak"} and
     *         {@code "Main>"}); if there are fewer than 2 stops; or if two stops next
     *         to each other have the same name (like {@code "Main>Main>Oak"})
     */
    public Route(String text) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return the number of stops on the route, counting repeats. {@code "A>B>A"} has 3.
     */
    public int stopCount() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return a new set holding each distinct stop name once. Changing the returned set
     *         must not change this route.
     */
    public Set<String> distinctStops() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: stop is not null
     *
     * @return the index of the first time the route visits stop. The first stop is index 0.
     * @throws NoSuchElementException if the route never visits stop
     */
    public int firstIndexOf(String stop) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: from and to are not null
     *
     * @return how many stops the bus moves to get from the first visit of {@code from} to
     *         the first visit of {@code to} that comes after it. On {@code "A>B>C>B"},
     *         hops("A", "C") is 2 and hops("C", "B") is 1.
     * @throws NoSuchElementException if the route never visits {@code from}, or never
     *         visits {@code to} after the first visit of {@code from}
     */
    public int hops(String from, String to) {
        throw new UnsupportedOperationException("TODO");
    }
}
