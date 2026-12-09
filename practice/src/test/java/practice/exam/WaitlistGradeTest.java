package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class WaitlistGradeTest {
    static Waitlist w(int cap, String... names) {
        return new Waitlist(cap, Arrays.asList(names));
    }

    @Test
    void constructorChecks() {
        assertThrows(IllegalArgumentException.class, () -> w(0));
        assertThrows(IllegalArgumentException.class, () -> w(-2, "a"));
        assertThrows(IllegalArgumentException.class, () -> new Waitlist(2, null));
        assertThrows(IllegalArgumentException.class, () -> w(2, "a", "b", "c"));
        assertThrows(IllegalArgumentException.class, () -> w(3, "a", "b", "a"));
        assertThrows(IllegalArgumentException.class, () -> w(3, "a", null));
        assertEquals(2, w(2, "a", "b").size(), "size equal to capacity is allowed");
        assertEquals(0, w(1).size());
        assertEquals(5, w(5, "a").capacity());
    }

    @Test
    void constructorCopiesTheList() {
        List<String> in = new ArrayList<>(List.of("a", "b"));
        Waitlist wl = new Waitlist(3, in);
        in.add("c");
        in.set(0, "z");
        in.remove("b");
        assertEquals(List.of("a", "b"), wl.toList());
        assertEquals(2, wl.size());
        assertTrue(wl.join("c"), "the extra name the client added did not count");
    }

    @Test
    void join() {
        Waitlist wl = w(3, "a");
        assertTrue(wl.join("b"));
        assertFalse(wl.join("b"), "already there");
        assertFalse(wl.join("a"), "already there");
        assertTrue(wl.join("c"));
        assertFalse(wl.join("d"), "full");
        assertEquals(List.of("a", "b", "c"), wl.toList());
        assertThrows(IllegalArgumentException.class, () -> wl.join(null));
        assertEquals(3, wl.size());
    }

    @Test
    void joinComparesWithEquals() {
        Waitlist wl = w(3, "a");
        assertFalse(wl.join(new String("a")));
    }

    @Test
    void leaveAndPosition() {
        Waitlist wl = w(5, "a", "b", "c", "d");
        assertEquals(1, wl.position("a"));
        assertEquals(4, wl.position("d"));
        assertEquals(-1, wl.position("z"));
        assertEquals(-1, wl.position(null));
        assertTrue(wl.leave("b"));
        assertFalse(wl.leave("b"));
        assertFalse(wl.leave(null));
        assertEquals(List.of("a", "c", "d"), wl.toList());
        assertEquals(2, wl.position("c"));
        assertTrue(wl.join("b"), "a freed place can be used again");
        assertEquals(4, wl.position("b"));
    }

    @Test
    void next() {
        Waitlist wl = w(3, "a", "b");
        assertEquals("a", wl.next());
        assertEquals("b", wl.next());
        assertEquals(0, wl.size());
        assertThrows(NoSuchElementException.class, wl::next);
        assertTrue(wl.join("a"));
        assertEquals("a", wl.next());
    }

    @Test
    void bump() {
        Waitlist wl = w(4, "a", "b", "c", "d");
        wl.bump("c");
        assertEquals(List.of("c", "a", "b", "d"), wl.toList());
        wl.bump("c");
        assertEquals(List.of("c", "a", "b", "d"), wl.toList(), "already at the front");
        wl.bump("d");
        assertEquals(List.of("d", "c", "a", "b"), wl.toList());
        assertThrows(IllegalArgumentException.class, () -> wl.bump("z"));
        assertThrows(IllegalArgumentException.class, () -> wl.bump(null));
        assertEquals(List.of("d", "c", "a", "b"), wl.toList(), "a failed call changes nothing");
    }

    @Test
    void toListReturnsACopy() {
        Waitlist wl = w(3, "a", "b");
        List<String> out = wl.toList();
        try {
            out.add("c");
            out.remove("a");
            out.clear();
        } catch (UnsupportedOperationException ignored) {
            // a read-only copy is fine too
        }
        assertEquals(List.of("a", "b"), wl.toList());
        assertEquals(2, wl.size());
        assertTrue(wl.join("c"));
        assertFalse(wl.toList() == wl.toList(), "a new list each call");
    }

    @Test
    void withCapacity() {
        Waitlist a = w(3, "a", "b");
        Waitlist b = a.withCapacity(5);
        assertEquals(5, b.capacity());
        assertEquals(3, a.capacity());
        assertEquals(List.of("a", "b"), b.toList());
        b.join("x");
        b.next();
        assertEquals(List.of("a", "b"), a.toList(), "a is not changed by changes to b");
        a.leave("a");
        assertEquals(List.of("b", "x"), b.toList(), "b is not changed by changes to a");
        assertEquals(2, w(3, "a", "b").withCapacity(2).size());
        assertThrows(IllegalArgumentException.class, () -> w(3, "a", "b", "c").withCapacity(2));
        assertThrows(IllegalArgumentException.class, () -> w(3).withCapacity(0));
    }

    @Test
    void longRunKeepsTheRules() {
        Waitlist wl = w(4);
        for (int i = 0; i < 50; i++) {
            wl.join("n" + (i % 7));
            if (i % 3 == 0) wl.leave("n" + ((i + 2) % 7));
            if (i % 5 == 0 && wl.size() > 0) wl.next();
            if (i % 4 == 0 && wl.size() > 0) wl.bump(wl.toList().get(wl.size() - 1));
            assertTrue(wl.size() <= 4);
            assertEquals(wl.size(), new java.util.HashSet<>(wl.toList()).size(), "no repeated names");
        }
    }
}
