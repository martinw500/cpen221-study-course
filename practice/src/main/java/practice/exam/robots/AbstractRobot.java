package practice.exam.robots;

import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

/**
 * From Lab 7: the part of a robot that does not depend on the scheduling policy. A concrete
 * robot passes the policy to the constructor as a comparator: the job that comes first in
 * that order is done first. (A TreeSet keeps its elements in comparator order, and treats two
 * jobs the comparator calls equal as the same job, so a comparator must break ties.)
 *
 * <p>Fields are given. Do not change signatures. The tests enforce:
 * <ul>
 *   <li>Constructor: IllegalArgumentException if id < 1 or priorityRule is null.
 *   <li>assignJob and removeJob throw IllegalArgumentException for a null job.
 *   <li>assignJob refuses (returns false, changes nothing) a job whose execution time is
 *       more than its deadline, and a job whose jobId is already assigned, even if the
 *       other fields differ.
 *   <li>removeJob removes only a job that {@code equals} the argument (all three fields
 *       the same). A job with the same jobId but another deadline or execution time is not
 *       removed, and the call returns false. Careful: {@code jobs.remove(job)} on a TreeSet
 *       uses the comparator, not equals, so it can remove the wrong job.
 *   <li>getJobs returns a new set each call (a copy, not a view): changing it never changes
 *       the robot, and later changes to the robot do not show in it.
 *   <li>completeJobs empties the robot; see {@link Robot#completeJobs()}.
 * </ul>
 */
public abstract class AbstractRobot implements Robot {
    private final int id;
    private final TreeSet<Job> jobs;

    // Rep invariant: id > 0; jobs is not null and contains no null; no two jobs in jobs
    // have the same jobId; every job in jobs has executionTime <= deadline.
    // Abstraction function: the robot with this id whose assigned jobs are the elements of
    // jobs, to be done in the order of the comparator that jobs was built with.

    /**
     * @param id the robot's id
     * @param priorityRule the job order: the smaller job is done first
     * @throws IllegalArgumentException if id < 1 or priorityRule is null
     */
    protected AbstractRobot(int id, Comparator<Job> priorityRule) {
        // TODO 1
        this.id = 1;
        this.jobs = new TreeSet<>();
    }

    @Override
    public int getId() {
        // TODO 2
        return 0;
    }

    @Override
    public boolean assignJob(Job job) {
        // TODO 3
        return false;
    }

    @Override
    public boolean removeJob(Job job) {
        // TODO 4
        return false;
    }

    @Override
    public Set<Job> getJobs() {
        // TODO 5
        return null;
    }

    @Override
    public SchedulerStats completeJobs() {
        // TODO 6
        return null;
    }
}
