package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class WaitlistSmokeTest {
    @Test
    void joinUntilFull() {
        Waitlist w = new Waitlist(3, List.of("ann", "bob"));
        assertTrue(w.join("cy"));
        assertFalse(w.join("di"));
        assertEquals(List.of("ann", "bob", "cy"), w.toList());
    }

    @Test
    void nextTakesTheFront() {
        Waitlist w = new Waitlist(2, List.of("ann", "bob"));
        assertEquals("ann", w.next());
        assertEquals(1, w.position("bob"));
    }

    @Test
    void emptyNextThrows() {
        assertThrows(NoSuchElementException.class, () -> new Waitlist(2, List.of()).next());
    }

    @Test
    void constructorCopiesTheList() {
        List<String> in = new ArrayList<>(List.of("ann"));
        Waitlist w = new Waitlist(2, in);
        in.add("bob");
        assertEquals(1, w.size());
    }
}
