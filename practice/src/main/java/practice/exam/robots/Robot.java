package practice.exam.robots;

import java.util.Set;

/**
 * A real-world robot with a unique positive integer id, which is stable for the object's
 * lifetime. Provided: do not change.
 */
public interface Robot {
    /** The robot's id. */
    int getId();

    /**
     * Assigns a job to this robot. The job is added only if the robot can complete it
     * (its execution time is at most its deadline) and no job with the same jobId is
     * already assigned to this robot.
     *
     * @param job not null
     * @return true if the job was added, false otherwise
     */
    boolean assignJob(Job job);

    /**
     * Removes a job from this robot.
     *
     * @param job not null
     * @return true if that job was assigned and has been removed, false otherwise
     */
    boolean removeJob(Job job);

    /**
     * The jobs assigned to this robot. Changes to the returned set do not affect this robot.
     */
    Set<Job> getJobs();

    /**
     * Completes every assigned job, one after another starting at time 0, in this robot's
     * priority order. A job finishes at the time its predecessors finished plus its own
     * execution time. Afterwards the robot has no jobs left.
     *
     * @return how many jobs were completed, how many finished after their deadline, and the
     *     average finishing time
     */
    SchedulerStats completeJobs();
}
