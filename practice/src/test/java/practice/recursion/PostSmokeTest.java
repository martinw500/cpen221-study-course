package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class PostSmokeTest {
    //  Ana  0   "Lab 5 is up"
    //  +-- Ben  5   "Is Q3 required?"
    //  |   +-- Ana  9   "Yes"
    //  +-- Cy   7   "Due when?"
    //      +-- Ana  12  "Monday"
    //          +-- Cy  20  "Thanks"
    static final Post T = new Post("Ana", 0, List.of(
            new Post("Ben", 5, List.of(new Post("Ana", 9, List.of()))),
            new Post("Cy", 7, List.of(new Post("Ana", 12, List.of(new Post("Cy", 20, List.of())))))));

    @Test
    void depthIsFour() {
        assertEquals(4, T.depth(), "Ana, Cy, Ana, Cy");
    }

    @Test
    void anaWroteThree() {
        assertEquals(3, T.countBy("Ana"));
    }

    @Test
    void threeParticipants() {
        assertEquals(Set.of("Ana", "Ben", "Cy"), T.participants());
    }

    @Test
    void exampleIsValid() {
        assertTrue(T.isValid());
    }
}
