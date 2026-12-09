package practice.exam.robots;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class RobotsGradeTest {
    @Test
    void constructorChecks() {
        assertThrows(IllegalArgumentException.class, () -> new SJFRobot(0));
        assertThrows(IllegalArgumentException.class, () -> new EDFRobot(-1));
        assertThrows(IllegalArgumentException.class, () -> new AbstractRobot(3, null) { });
        assertEquals(3, new AbstractRobot(3, (a, b) -> Integer.compare(a.jobId(), b.jobId())) { }.getId());
    }

    @Test
    void assignJobRules() {
        Robot r = new SJFRobot(1);
        assertTrue(r.assignJob(new Job(1, 5, 5)), "execution time equal to the deadline is fine");
        assertFalse(r.assignJob(new Job(2, 4, 5)), "cannot finish by its own deadline");
        assertFalse(r.assignJob(new Job(1, 50, 1)), "jobId 1 is taken");
        assertTrue(r.assignJob(new Job(3, 0, 0)));
        assertEquals(Set.of(new Job(1, 5, 5), new Job(3, 0, 0)), r.getJobs());
        assertThrows(IllegalArgumentException.class, () -> r.assignJob(null));
        assertEquals(2, r.getJobs().size(), "a refused or failed call changes nothing");
    }

    @Test
    void sameJobIdIsRefusedWhateverTheRuleCompares() {
        Robot e = new EDFRobot(1);
        assertTrue(e.assignJob(new Job(1, 10, 4)));
        assertFalse(e.assignJob(new Job(1, 11, 4)));
        assertFalse(e.assignJob(new Job(1, 10, 5)));
        assertEquals(1, e.getJobs().size());
    }

    @Test
    void jobsWithTheSameKeyButDifferentIdsAreKept() {
        Robot s = new SJFRobot(1);
        Robot e = new EDFRobot(2);
        for (Robot r : new Robot[] {s, e}) {
            assertTrue(r.assignJob(new Job(1, 10, 5)));
            assertTrue(r.assignJob(new Job(2, 10, 5)));
            assertEquals(2, r.getJobs().size());
        }
    }

    @Test
    void removeJob() {
        Robot r = new EDFRobot(1);
        r.assignJob(new Job(1, 10, 5));
        assertFalse(r.removeJob(new Job(1, 10, 6)), "not the same job");
        assertFalse(r.removeJob(new Job(2, 10, 5)));
        assertTrue(r.removeJob(new Job(1, 10, 5)));
        assertFalse(r.removeJob(new Job(1, 10, 5)), "already gone");
        assertTrue(r.getJobs().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> r.removeJob(null));
        assertTrue(r.assignJob(new Job(1, 10, 6)), "the id is free again");
    }

    @Test
    void getJobsReturnsACopy() {
        Robot r = new SJFRobot(1);
        r.assignJob(new Job(1, 10, 5));
        Set<Job> got = r.getJobs();
        try {
            got.add(new Job(2, 10, 5));
        } catch (UnsupportedOperationException ignored) {
            // a read-only copy is fine too
        }
        try {
            got.clear();
        } catch (UnsupportedOperationException ignored) {
            // fine
        }
        assertEquals(Set.of(new Job(1, 10, 5)), r.getJobs());
        r.assignJob(new Job(3, 10, 5));
        assertFalse(got.contains(new Job(3, 10, 5)), "later changes do not show in an old copy");
    }

    @Test
    void sjfRunsTheShortestFirstAndBreaksTiesById() {
        Robot r = new SJFRobot(1);
        r.assignJob(new Job(9, 100, 5));
        r.assignJob(new Job(8, 100, 15));
        r.assignJob(new Job(2, 100, 5));
        SchedulerStats s = r.completeJobs();
        assertEquals(3, s.completed());
        assertEquals(0, s.missedDeadlines());
        assertEquals((5 + 10 + 25) / 3.0, s.averageCompletionTime(), 1e-9);
    }

    @Test
    void sjfAndEdfMissDifferentDeadlines() {
        Job[] jobs = {new Job(1, 3, 3), new Job(2, 6, 2), new Job(3, 5, 1)};
        // SJF: 3(1) ends 1, 2(2) ends 3, 1(3) ends 6 -> missed: job 1 (6 > 3); job 2 ok (3<=6); job 3 ok.
        // EDF: 1(dl 3) ends 3, 3(dl 5) ends 4, 2(dl 6) ends 6 -> none missed.
        Robot s = new SJFRobot(1);
        Robot e = new EDFRobot(2);
        for (Job j : jobs) {
            assertTrue(s.assignJob(j));
            assertTrue(e.assignJob(j));
        }
        SchedulerStats ss = s.completeJobs();
        SchedulerStats es = e.completeJobs();
        assertEquals(1, ss.missedDeadlines());
        assertEquals(10 / 3.0, ss.averageCompletionTime(), 1e-9);
        assertEquals(0, es.missedDeadlines());
        assertEquals(13 / 3.0, es.averageCompletionTime(), 1e-9);
    }

    @Test
    void edfBreaksTiesById() {
        Robot e = new EDFRobot(1);
        e.assignJob(new Job(2, 10, 4));
        e.assignJob(new Job(1, 10, 6));
        // job 1 first: ends 6, then job 2 ends 10 -> average 8
        SchedulerStats s = e.completeJobs();
        assertEquals(8.0, s.averageCompletionTime(), 1e-9);
        assertEquals(0, s.missedDeadlines());
    }

    @Test
    void completeJobsOnAnEmptyRobot() {
        SchedulerStats s = new EDFRobot(1).completeJobs();
        assertEquals(0, s.completed());
        assertEquals(0, s.missedDeadlines());
        assertEquals(0.0, s.averageCompletionTime(), 0.0);
    }

    @Test
    void completeJobsEmptiesTheRobot() {
        Robot r = new SJFRobot(1);
        r.assignJob(new Job(1, 10, 5));
        r.completeJobs();
        assertTrue(r.getJobs().isEmpty());
        assertEquals(0, r.completeJobs().completed());
        assertTrue(r.assignJob(new Job(1, 10, 5)));
    }

    @Test
    void robotsWorkAsRobotsInOneList() {
        Set<Robot> all = new HashSet<>();
        all.add(new SJFRobot(1));
        all.add(new EDFRobot(2));
        for (Robot r : all) {
            assertTrue(r.assignJob(new Job(1, 9, 9)));
            assertEquals(1, r.completeJobs().completed());
        }
    }
}
