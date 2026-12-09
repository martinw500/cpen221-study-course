package practice.exam.robots;

/**
 * A robot that does the job with the earliest deadline first, and breaks ties by the smaller
 * jobId. Write it like SJFRobot. It must be a true subtype of Robot: it keeps every promise
 * in the Robot and AbstractRobot specs and only chooses the order they leave open.
 */
public class EDFRobot extends AbstractRobot {
    public EDFRobot(int id) {
        // TODO: pass the priority rule to super
        super(id, (a, b) -> 0);
    }
}
