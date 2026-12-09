package practice.exam.jobs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class JobManagerSmokeTest {
    @Test
    void newJobsAreUnassigned() {
        JobManager m = new JobManager(3);
        assertFalse(m.isAssigned(2));
        assertEquals(null, m.getRobot(2));
    }

    @Test
    void assignJobsTakesEverythingUpToTheId() {
        JobManager m = new JobManager(5);
        Robot a = new SimpleRobot(1);
        m.addRobot(a);
        m.assignJobs(a, 3);
        assertTrue(m.isAssigned(3));
        assertFalse(m.isAssigned(4));
        assertEquals(a, m.getRobot(1));
    }

    @Test
    void removeRobotUnassignsItsJobs() {
        JobManager m = new JobManager(3);
        Robot a = new SimpleRobot(1);
        m.addRobot(a);
        m.assignJobs(a, 3);
        m.removeRobot(a);
        assertFalse(m.hasRobot(a));
        assertFalse(m.isAssigned(1));
    }

    @Test
    void badJobIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> new JobManager(3).isAssigned(4));
    }

    @Test
    void checkRepAcceptsAFreshManager() {
        new JobManager(2).checkRep();
    }
}
