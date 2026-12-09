package practice.exam.robots;

public class EDFRobot extends AbstractRobot {
    public EDFRobot(int id) {
        super(id, (a, b) -> {
            int gap = Integer.compare(a.deadline(), b.deadline());
            return gap != 0 ? gap : Integer.compare(a.jobId(), b.jobId());
        });
    }
}
