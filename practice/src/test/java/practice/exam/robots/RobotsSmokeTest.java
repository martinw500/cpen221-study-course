package practice.exam.robots;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class RobotsSmokeTest {
    @Test
    void assignAndGetJobs() {
        Robot r = new SJFRobot(7);
        assertEquals(7, r.getId());
        assertTrue(r.assignJob(new Job(1, 10, 5)));
        assertFalse(r.assignJob(new Job(1, 20, 6)), "same jobId");
        assertEquals(Set.of(new Job(1, 10, 5)), r.getJobs());
    }

    @Test
    void sjfOrderGivesTheLabStats() {
        // execution times 5, 5 and 15: finish at 5, 10, 25 -> average 40/3
        Robot r = new SJFRobot(1);
        r.assignJob(new Job(1, 100, 5));
        r.assignJob(new Job(2, 100, 15));
        r.assignJob(new Job(3, 100, 5));
        SchedulerStats s = r.completeJobs();
        assertEquals(3, s.completed());
        assertEquals(0, s.missedDeadlines());
        assertEquals(40.0 / 3, s.averageCompletionTime(), 1e-9);
    }

    @Test
    void edfDoesTheEarliestDeadlineFirst() {
        Robot r = new EDFRobot(1);
        r.assignJob(new Job(1, 20, 10));
        r.assignJob(new Job(2, 5, 5));
        SchedulerStats s = r.completeJobs();
        assertEquals(0, s.missedDeadlines());
    }

    @Test
    void nullJobThrows() {
        assertThrows(IllegalArgumentException.class, () -> new EDFRobot(1).assignJob(null));
    }
}
