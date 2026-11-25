package practice.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class RouteGradeTest {
    @Test
    void emptyNamesThrow() {
        for (String bad : new String[] {"", " ", "Main>>Oak", "Main>", ">Main", "Main> >Oak"}) {
            assertThrows(IllegalArgumentException.class, () -> new Route(bad),
                    "\"" + bad + "\" has an empty stop name. Hint: split(\">\") drops empty parts "
                            + "at the end; split(\">\", -1) keeps them");
        }
    }

    @Test
    void oneStopIsNotARoute() {
        assertThrows(IllegalArgumentException.class, () -> new Route("Main"));
    }

    @Test
    void sameStopTwiceInARowThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Route("Main>Main>Oak"));
        assertThrows(IllegalArgumentException.class, () -> new Route("Oak>Main> Main"),
                "compare names after trimming");
    }

    @Test
    void sameStopLaterIsFine() {
        Route r = new Route("A>B>A>B");
        assertEquals(4, r.stopCount());
        assertEquals(Set.of("A", "B"), r.distinctStops());
    }

    @Test
    void distinctStopsIsACopy() {
        Route r = new Route("A>B>C");
        r.distinctStops().clear();
        assertEquals(Set.of("A", "B", "C"), r.distinctStops(),
                "clearing the returned set changed the route: return a new set");
    }

    @Test
    void firstIndexOfLaterStops() {
        Route r = new Route("A>B>C>B");
        assertEquals(1, r.firstIndexOf("B"));
        assertEquals(2, r.firstIndexOf("C"));
    }

    @Test
    void hopsUsesTheFirstVisitAfterFrom() {
        Route r = new Route("A>B>C>B");
        assertEquals(1, r.hops("C", "B"), "the B at index 1 comes before C, so it does not count");
        assertEquals(1, r.hops("A", "B"));
        assertEquals(2, r.hops("B", "B"), "from the first B (index 1) to the next B (index 3)");
    }

    @Test
    void hopsThrowsWhenToIsOnlyBefore() {
        Route r = new Route("A>B>C");
        assertThrows(NoSuchElementException.class, () -> r.hops("C", "A"));
        assertThrows(NoSuchElementException.class, () -> r.hops("A", "A"),
                "A is never visited again after its first visit");
    }

    @Test
    void hopsThrowsWhenFromOrToIsMissing() {
        Route r = new Route("A>B");
        assertThrows(NoSuchElementException.class, () -> r.hops("Z", "B"));
        assertThrows(NoSuchElementException.class, () -> r.hops("A", "Z"));
    }
}
