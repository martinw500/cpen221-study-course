package practice.exam.jobs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class JobManagerGradeTest {
    static final Robot A = new SimpleRobot(1);
    static final Robot B = new SimpleRobot(2);
    static final Robot C = new SimpleRobot(3);

    static JobManager two(int n) {
        JobManager m = new JobManager(n);
        m.addRobot(A);
        m.addRobot(B);
        return m;
    }

    @Test
    void constructor() {
        assertThrows(IllegalArgumentException.class, () -> new JobManager(0));
        assertThrows(IllegalArgumentException.class, () -> new JobManager(-4));
        JobManager m = new JobManager(1);
        assertFalse(m.isAssigned(1));
        assertFalse(m.hasRobot(A));
    }

    @Test
    void addAndHasRobot() {
        JobManager m = new JobManager(3);
        m.addRobot(A);
        m.addRobot(A);
        assertTrue(m.hasRobot(A));
        assertTrue(m.hasRobot(new SimpleRobot(1)), "robots are compared with equals");
        assertFalse(m.hasRobot(B));
        assertFalse(m.hasRobot(null));
        assertThrows(IllegalArgumentException.class, () -> m.addRobot(null));
    }

    @Test
    void assignJobsOnlyTakesUnassignedOnes() {
        JobManager m = two(6);
        m.assignJobs(A, 2);
        m.assignJobs(B, 4);
        assertEquals(A, m.getRobot(1));
        assertEquals(A, m.getRobot(2));
        assertEquals(B, m.getRobot(3));
        assertEquals(B, m.getRobot(4));
        assertNull(m.getRobot(5));
        assertFalse(m.isAssigned(6));
    }

    @Test
    void assignJobsChecksArguments() {
        JobManager m = two(3);
        assertThrows(IllegalArgumentException.class, () -> m.assignJobs(C, 2));
        assertThrows(IllegalArgumentException.class, () -> m.assignJobs(null, 2));
        assertThrows(IllegalArgumentException.class, () -> m.assignJobs(A, 0));
        assertThrows(IllegalArgumentException.class, () -> m.assignJobs(A, 4));
        assertFalse(m.isAssigned(1), "a failed call changes nothing");
    }

    @Test
    void jobIdChecks() {
        JobManager m = two(3);
        assertThrows(IllegalArgumentException.class, () -> m.isAssigned(0));
        assertThrows(IllegalArgumentException.class, () -> m.isAssigned(4));
        assertThrows(IllegalArgumentException.class, () -> m.getRobot(0));
        assertThrows(IllegalArgumentException.class, () -> m.getRobot(4));
        assertThrows(IllegalArgumentException.class, () -> m.getHighestPriorityJob(A, 0));
        assertThrows(IllegalArgumentException.class, () -> m.getHighestPriorityJob(A, 4));
        assertThrows(IllegalArgumentException.class, () -> m.getHighestPriorityJob(C, 2));
    }

    @Test
    void removeRobotUnassignsOnlyItsJobs() {
        JobManager m = two(5);
        m.assignJobs(A, 2);
        m.assignJobs(B, 5);
        m.removeRobot(A);
        assertFalse(m.hasRobot(A));
        assertTrue(m.hasRobot(B));
        assertFalse(m.isAssigned(1));
        assertFalse(m.isAssigned(2));
        assertEquals(B, m.getRobot(3));
        m.addRobot(A);
        assertFalse(m.isAssigned(1), "a robot that comes back does not get its old jobs back");
        assertThrows(IllegalArgumentException.class, () -> m.removeRobot(C));
        assertThrows(IllegalArgumentException.class, () -> m.removeRobot(null));
    }

    @Test
    void moveSomeJobs() {
        JobManager m = two(6);
        m.assignJobs(A, 3);
        m.assignJobs(B, 6);
        m.moveJobs(B, A, 5);
        assertEquals(A, m.getRobot(1));
        assertEquals(A, m.getRobot(4));
        assertEquals(A, m.getRobot(5));
        assertEquals(B, m.getRobot(6));
        m.moveJobs(A, B, 1);
        assertEquals(B, m.getRobot(1));
        assertEquals(A, m.getRobot(2));
    }

    @Test
    void moveAllJobs() {
        JobManager m = two(4);
        m.assignJobs(A, 2);
        m.assignJobs(B, 4);
        m.moveJobs(A, B);
        for (int j = 1; j <= 4; j++) assertEquals(B, m.getRobot(j));
        m.moveJobs(A, B);
        m.moveJobs(B, B);
        assertEquals(B, m.getRobot(1));
    }

    @Test
    void moveChecksArguments() {
        JobManager m = two(4);
        m.assignJobs(A, 4);
        assertThrows(IllegalArgumentException.class, () -> m.moveJobs(A, C));
        assertThrows(IllegalArgumentException.class, () -> m.moveJobs(C, A));
        assertThrows(IllegalArgumentException.class, () -> m.moveJobs(A, null, 2));
        assertThrows(IllegalArgumentException.class, () -> m.moveJobs(A, B, 5));
        assertEquals(A, m.getRobot(1), "a failed call changes nothing");
    }

    @Test
    void highestPriorityJob() {
        JobManager m = two(8);
        m.assignJobs(A, 3);
        m.assignJobs(B, 8);
        assertEquals(3, m.getHighestPriorityJob(A, 8));
        assertEquals(2, m.getHighestPriorityJob(A, 2));
        assertEquals(8, m.getHighestPriorityJob(B, 8));
        assertEquals(6, m.getHighestPriorityJob(B, 6));
        assertEquals(0, m.getHighestPriorityJob(B, 3), "B has no job at most 3");
    }

    @Test
    void sameAs() {
        JobManager x = two(4);
        JobManager y = two(4);
        assertTrue(x.sameAs(y));
        x.assignJobs(A, 2);
        assertFalse(x.sameAs(y));
        y.assignJobs(new SimpleRobot(1), 2);
        assertTrue(x.sameAs(y), "equal robots count as the same robot");
        y.addRobot(C);
        assertFalse(x.sameAs(y));
        assertFalse(two(4).sameAs(two(5)));
        assertThrows(IllegalArgumentException.class, () -> x.sameAs(null));
    }

    @Test
    void checkRepAcceptsEveryReachableState() {
        JobManager m = two(5);
        m.assignJobs(A, 3);
        m.moveJobs(A, B, 2);
        m.removeRobot(B);
        assertDoesNotThrow(m::checkRep);
        assertDoesNotThrow(() -> new JobManager(1).checkRep());
    }

    @Test
    void checkRepCatchesAnOutOfRangeJob() {
        JobManager low = two(3);
        low.rawAssign(0, A);
        assertThrows(AssertionError.class, low::checkRep);
        JobManager high = two(3);
        high.rawAssign(4, A);
        assertThrows(AssertionError.class, high::checkRep);
        JobManager edge = two(3);
        edge.rawAssign(3, A);
        edge.rawAssign(1, B);
        assertDoesNotThrow(edge::checkRep);
    }

    @Test
    void checkRepCatchesARobotThatIsNotInThePool() {
        JobManager m = two(3);
        m.rawAssign(2, C);
        assertThrows(AssertionError.class, m::checkRep);
        JobManager gone = two(3);
        gone.assignJobs(A, 3);
        gone.rawDropRobot(A);
        assertThrows(AssertionError.class, gone::checkRep);
    }

    @Test
    void checkRepCatchesANullRobot() {
        JobManager m = two(3);
        m.rawAddRobot(null);
        assertThrows(AssertionError.class, m::checkRep);
        JobManager owned = new JobManager(3);
        owned.rawAssign(1, null);
        assertThrows(AssertionError.class, owned::checkRep);
    }
}
