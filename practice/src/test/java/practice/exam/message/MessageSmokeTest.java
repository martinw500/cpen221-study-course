package practice.exam.message;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class MessageSmokeTest {
    //  #1 Ana 9:00
    //  +-- #2 Ben 9:12
    //  |   +-- #4 Ana 9:30
    //  |       +-- #6 Ben 9:41
    //  +-- #3 Cy 9:20
    //      +-- #5 Dana 9:35
    static final Message THREAD = new Message(1, "Ana", 900, "Lab 5 is posted", List.of(
            new Message(2, "Ben", 912, "Is Q3 required?", List.of(
                    new Message(4, "Ana", 930, "Yes, all of it.", List.of(
                            new Message(6, "Ben", 941, "Thanks!", List.of()))))),
            new Message(3, "Cy", 920, "When is it due?", List.of(
                    new Message(5, "Dana", 935, "Next Monday.", List.of())))));

    @Test
    void sizeAndDepth() {
        assertEquals(6, THREAD.size());
        assertEquals(4, THREAD.depth(), "Ana, Ben, Ana, Ben");
    }

    @Test
    void participants() {
        assertEquals(Set.of("Ana", "Ben", "Cy", "Dana"), THREAD.participants());
    }

    @Test
    void containsFiveNotSeven() {
        assertTrue(THREAD.contains(5));
        assertFalse(THREAD.contains(7));
    }

    @Test
    void countBy() {
        assertEquals(2, THREAD.countBy("Ana"));
        assertEquals(0, THREAD.countBy("Zed"));
    }

    @Test
    void exampleIsValid() {
        assertTrue(THREAD.isValid());
    }
}
