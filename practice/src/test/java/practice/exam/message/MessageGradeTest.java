package practice.exam.message;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class MessageGradeTest {
    static Message m(int id, String author, int time, Message... replies) {
        return new Message(id, author, time, "body " + id, List.of(replies));
    }

    /** A chain of n messages, each the only reply to the one before, ids 1..n, one minute apart. */
    static Message chain(int n) {
        Message t = m(n, "P" + n, 800 + n);
        for (int i = n - 1; i >= 1; i--) {
            t = m(i, "P" + i, 800 + i, t);
        }
        return t;
    }

    //  #10 Lee 8:00
    //  +-- #11 Mo 8:05
    //  +-- #12 Lee 8:10
    //  +-- #13 Nia 8:20
    //      +-- #14 Mo 8:25
    //      +-- #15 Oz 8:30
    //          +-- #16 Lee 8:40
    //              +-- #17 Pat 8:50
    static final Message WIDE = m(10, "Lee", 800,
            m(11, "Mo", 805),
            m(12, "Lee", 810),
            m(13, "Nia", 820,
                    m(14, "Mo", 825),
                    m(15, "Oz", 830, m(16, "Lee", 840, m(17, "Pat", 850)))));

    // ---- size ----

    @Test
    void sizeOfOneMessage() {
        assertEquals(1, m(1, "Ana", 900).size());
    }

    @Test
    void sizeOfWideAndLongThreads() {
        assertEquals(8, WIDE.size());
        assertEquals(25, chain(25).size());
    }

    // ---- depth ----

    @Test
    void depthOfOneMessage() {
        assertEquals(1, m(1, "Ana", 900).depth());
    }

    @Test
    void depthFollowsTheLongestChainNotTheFirst() {
        assertEquals(5, WIDE.depth(), "Lee, Nia, Oz, Lee, Pat: the longest chain is under the LAST reply");
        assertEquals(12, chain(12).depth());
        assertEquals(3, m(1, "A", 900, m(2, "B", 901, m(3, "C", 902)), m(4, "D", 903)).depth(), "longest chain under the first reply");
    }

    // ---- participants ----

    @Test
    void participantsOfOneMessage() {
        assertEquals(Set.of("Ana"), m(1, "Ana", 900).participants());
    }

    @Test
    void participantsEachOnceFromEveryLevel() {
        assertEquals(Set.of("Lee", "Mo", "Nia", "Oz", "Pat"), WIDE.participants());
    }

    @Test
    void participantsDoesNotChangeTheThread() {
        Set<String> first = WIDE.participants();
        try {
            first.add("Intruder");
        } catch (UnsupportedOperationException e) {
            // an unmodifiable set is fine too
        }
        assertEquals(Set.of("Lee", "Mo", "Nia", "Oz", "Pat"), WIDE.participants(), "a second call gives the same answer");
    }

    // ---- contains ----

    @Test
    void containsOnOneMessage() {
        assertTrue(m(7, "Ana", 900).contains(7));
        assertFalse(m(7, "Ana", 900).contains(8));
    }

    @Test
    void containsSearchesEveryBranchAndLevel() {
        for (int id = 10; id <= 17; id++) {
            assertTrue(WIDE.contains(id), "id " + id + " is in the thread");
        }
        assertFalse(WIDE.contains(9));
        assertFalse(WIDE.contains(18));
        assertTrue(chain(40).contains(40), "the last message of a long chain");
    }

    // ---- countBy ----

    @Test
    void countByOnOneMessage() {
        assertEquals(1, m(1, "Ana", 900).countBy("Ana"));
        assertEquals(0, m(1, "Ana", 900).countBy("ana"), "names are compared exactly");
    }

    @Test
    void countByAddsEveryLevel() {
        assertEquals(3, WIDE.countBy("Lee"), "at the top, as a direct reply, and three levels down");
        assertEquals(2, WIDE.countBy("Mo"));
        assertEquals(1, WIDE.countBy("Pat"));
        assertEquals(0, WIDE.countBy("Zed"));
    }

    // ---- isValid ----

    @Test
    void validThreads() {
        assertTrue(m(1, "Ana", 900).isValid(), "one message");
        assertTrue(WIDE.isValid());
        assertTrue(chain(10).isValid());
    }

    @Test
    void replyNotLaterThanParentDeepDown() {
        //  #16 (8:40) replies to #15 (8:30) but is moved to 8:29
        Message t = m(10, "Lee", 800, m(11, "Mo", 805),
                m(13, "Nia", 820, m(15, "Oz", 830, m(16, "Lee", 829))));
        assertFalse(t.isValid(), "rule 1 must hold at every message, not only at the top");
    }

    @Test
    void replyAtTheSameTimeIsNotLater() {
        assertFalse(m(1, "A", 900, m(2, "B", 900)).isValid());
        assertFalse(m(1, "A", 900, m(2, "B", 910, m(3, "C", 910))).isValid(), "equal times one level down");
    }

    @Test
    void repliesOutOfOrder() {
        assertFalse(m(1, "A", 900, m(2, "B", 920), m(3, "C", 910)).isValid(), "the replies must be listed earliest first");
        assertFalse(m(1, "A", 900, m(2, "B", 910), m(3, "C", 910)).isValid(), "two replies at the same time are not in order");
        // out of order two levels down
        assertFalse(m(1, "A", 900, m(2, "B", 905, m(3, "C", 930), m(4, "D", 920))).isValid());
    }

    @Test
    void laterReplyCanBeEarlierThanAnotherBranchsChild() {
        //  #1 9:00, #2 9:10 (has a reply #3 at 9:50), #4 9:20: valid, only siblings are compared
        assertTrue(m(1, "A", 900, m(2, "B", 910, m(3, "C", 950)), m(4, "D", 920)).isValid());
    }

    @Test
    void idRepeatedInDifferentBranches() {
        assertFalse(m(1, "A", 900, m(2, "B", 910, m(5, "C", 915)), m(3, "D", 920, m(5, "E", 925))).isValid(),
                "rule 3 is global: id 5 is in two branches");
    }

    @Test
    void idRepeatedAboveAndBelow() {
        assertFalse(m(1, "A", 900, m(2, "B", 910, m(3, "C", 920, m(1, "D", 930)))).isValid(), "the top id appears deep down");
        assertFalse(m(1, "A", 900, m(2, "B", 910), m(2, "C", 920)).isValid(), "two replies with the same id");
    }

    @Test
    void validReplyOfAnInvalidThread() {
        Message reply = m(2, "B", 910, m(3, "C", 920));
        assertFalse(m(1, "A", 930, reply).isValid());
        assertTrue(reply.isValid(), "isValid looks at the thread starting at this message only");
    }
}
