package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class PostGradeTest {
    static Post p(String a, int t, Post... replies) {
        return new Post(a, t, List.of(replies));
    }

    @Test
    void lonePost() {
        Post solo = p("Ana", 3);
        assertEquals(1, solo.depth(), "no replies: depth 1, not 0");
        assertEquals(1, solo.countBy("Ana"));
        assertEquals(0, solo.countBy("Ben"));
        assertEquals(Set.of("Ana"), solo.participants());
        assertTrue(solo.isValid());
    }

    @Test
    void depthTakesTheDeepestReplyNotTheFirst() {
        Post t = p("A", 0, p("B", 1), p("C", 2, p("D", 3, p("E", 4))));
        assertEquals(4, t.depth());
    }

    @Test
    void replyNotLaterThanParent() {
        assertFalse(p("A", 10, p("B", 10)).isValid(), "rule 1: equal time is not later");
        assertFalse(p("A", 10, p("B", 11, p("C", 5))).isValid(), "rule 1 holds at every level, not just the top");
    }

    @Test
    void siblingsOutOfOrder() {
        assertFalse(p("A", 0, p("B", 8), p("C", 4)).isValid(), "rule 2: replies must be in increasing time order");
        assertFalse(p("A", 0, p("B", 1, p("C", 9), p("D", 6))).isValid(), "rule 2 deeper down");
    }

    @Test
    void sameTimeInDifferentBranches() {
        // every parent-child and sibling pair is fine, but 6 appears in two branches
        Post t = p("A", 0, p("B", 2, p("C", 6)), p("D", 4, p("E", 6)));
        assertFalse(t.isValid(), "rule 3 is global: no post can see both 6s from its own replies");
    }

    @Test
    void validDeepThread() {
        Post t = p("A", 0, p("B", 2, p("C", 3), p("D", 8)), p("E", 4, p("F", 5)));
        assertTrue(t.isValid());
    }
}
