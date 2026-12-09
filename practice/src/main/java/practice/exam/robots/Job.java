package practice.exam.robots;

/**
 * An immutable job. Provided: do not change.
 *
 * @param jobId the job's identifier, jobId > 0
 * @param deadline the time by which the job must be finished, deadline >= 0
 * @param executionTime the time a robot needs to do the job, executionTime >= 0
 */
public record Job(int jobId, int deadline, int executionTime) {
}
