package practice.exam.jobs;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class JobManager {
    private final int n;
    private final Set<Robot> robots = new HashSet<>();
    private final Map<Integer, Robot> owner = new HashMap<>();

    public JobManager(int n) {
        if (n < 1) throw new IllegalArgumentException("n must be at least 1");
        this.n = n;
        checkRep();
    }

    void checkRep() {
        if (n < 1) throw new AssertionError("n < 1");
        if (robots.contains(null)) throw new AssertionError("null robot in pool");
        for (Map.Entry<Integer, Robot> e : owner.entrySet()) {
            int id = e.getKey();
            if (id < 1 || id > n) throw new AssertionError("job id out of range: " + id);
            if (!robots.contains(e.getValue())) throw new AssertionError("owner not in pool");
        }
    }

    private void needRobot(Robot r) {
        if (r == null || !robots.contains(r)) throw new IllegalArgumentException("robot not in pool");
    }

    private void needJob(int jobId) {
        if (jobId < 1 || jobId > n) throw new IllegalArgumentException("job id out of range");
    }

    public void addRobot(Robot robot) {
        if (robot == null) throw new IllegalArgumentException("null robot");
        robots.add(robot);
        checkRep();
    }

    public boolean hasRobot(Robot robot) {
        return robot != null && robots.contains(robot);
    }

    public void removeRobot(Robot robot) {
        needRobot(robot);
        robots.remove(robot);
        owner.values().removeIf(r -> r.equals(robot));
        checkRep();
    }

    public void assignJobs(Robot robot, int jobId) {
        needRobot(robot);
        needJob(jobId);
        for (int j = 1; j <= jobId; j++) {
            owner.putIfAbsent(j, robot);
        }
        checkRep();
    }

    public boolean isAssigned(int jobId) {
        needJob(jobId);
        return owner.containsKey(jobId);
    }

    public Robot getRobot(int jobId) {
        needJob(jobId);
        return owner.get(jobId);
    }

    public void moveJobs(Robot src, Robot dst, int jobId) {
        needRobot(src);
        needRobot(dst);
        needJob(jobId);
        for (int j = 1; j <= jobId; j++) {
            if (src.equals(owner.get(j))) owner.put(j, dst);
        }
        checkRep();
    }

    public void moveJobs(Robot src, Robot dst) {
        moveJobs(src, dst, n);
    }

    public int getHighestPriorityJob(Robot robot, int jobId) {
        needRobot(robot);
        needJob(jobId);
        for (int j = jobId; j >= 1; j--) {
            if (robot.equals(owner.get(j))) return j;
        }
        return 0;
    }

    public boolean sameAs(JobManager other) {
        if (other == null) throw new IllegalArgumentException("null manager");
        return n == other.n && robots.equals(other.robots) && owner.equals(other.owner);
    }

    void rawAssign(int jobId, Robot robot) {
        owner.put(jobId, robot);
    }

    void rawAddRobot(Robot robot) {
        robots.add(robot);
    }

    void rawDropRobot(Robot robot) {
        robots.remove(robot);
    }
}
