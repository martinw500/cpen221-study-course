package practice.exam.robots;

/**
 * A robot that does the shortest job first, and breaks ties by the smaller jobId.
 * Provided as a model for EDFRobot: do not change.
 */
public class SJFRobot extends AbstractRobot {
    public SJFRobot(int id) {
        super(id, (a, b) -> {
            int gap = Integer.compare(a.executionTime(), b.executionTime());
            return gap != 0 ? gap : Integer.compare(a.jobId(), b.jobId());
        });
    }
}
