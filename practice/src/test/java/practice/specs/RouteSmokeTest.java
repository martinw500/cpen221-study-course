package practice.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class RouteSmokeTest {
    @Test
    void countsEveryStop() {
        assertEquals(3, new Route("Main>Oak>Elm").stopCount());
    }

    @Test
    void trimsSpaces() {
        assertEquals(Set.of("Main", "Oak"), new Route(" Main > Oak ").distinctStops(),
                "spaces at either end of a name are removed: use trim()");
    }

    @Test
    void nullTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Route(null),
                "the spec says null text throws IllegalArgumentException, not NullPointerException");
    }

    @Test
    void firstIndexOfFindsTheFirstVisit() {
        assertEquals(0, new Route("A>B>A").firstIndexOf("A"));
    }

    @Test
    void missingStopThrows() {
        assertThrows(NoSuchElementException.class, () -> new Route("A>B").firstIndexOf("Z"),
                "a stop not on the route throws NoSuchElementException. Do not return -1");
    }

    @Test
    void hopsCountsMoves() {
        assertEquals(2, new Route("A>B>C>B").hops("A", "C"));
    }
}
