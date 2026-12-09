package practice.exam.robots;

/**
 * Statistics after a robot completes its jobs. Provided: do not change.
 *
 * @param completed the number of jobs completed
 * @param missedDeadlines the number of jobs that finished after their deadline
 * @param averageCompletionTime the average time at which the jobs finished, 0.0 if there were no jobs
 */
public record SchedulerStats(int completed, int missedDeadlines, double averageCompletionTime) {
}
