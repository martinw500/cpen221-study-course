package practice.exam.jobs;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * From Labs 5 and 6: a JobManager manages jobs numbered 1 to n and a pool of robots that do
 * them. A job is either unassigned or assigned to exactly one robot in the pool.
 *
 * <p>The fields and the rep invariant are given. Do not change the fields, any signature, or
 * the three "raw" methods at the bottom (the tests use them to break the rep on purpose).
 * Write every TODO, then call {@code checkRep()} before each exit point of every method that
 * changes the manager.
 *
 * <p>Rules the tests enforce (the lab leaves these open; here they are decided):
 * <ul>
 *   <li>A bad argument (a null robot, a robot that is not in the pool where the method needs
 *       one, a job id outside 1..n) throws IllegalArgumentException and changes nothing.
 *       Each method's javadoc lists its cases.
 *   <li>Adding a robot that is already in the pool does nothing.
 *   <li>Robots are compared with {@code equals}: {@code new SimpleRobot(1)} is the same robot
 *       as any other {@code new SimpleRobot(1)}.
 *   <li>checkRep is tested on its own: the tests use the raw methods to put the rep in a
 *       state the real methods can never reach, then call checkRep and expect AssertionError.
 *       So checkRep must check every line of the rep invariant itself, and must not throw for
 *       any state the real methods can reach.
 * </ul>
 */
public class JobManager {
    private final int n;
    private final Set<Robot> robots = new HashSet<>();
    private final Map<Integer, Robot> owner = new HashMap<>(); // jobId -> robot; unassigned jobs are absent

    // Rep invariant:
    //   n >= 1
    //   robots does not contain null
    //   every key of owner is between 1 and n
    //   every value of owner is a robot in robots
    //
    // Abstraction function:
    //   AF(this) = the manager of jobs 1..n whose pool is robots, where job j belongs to
    //   owner.get(j) if there is an entry, and is unassigned otherwise.

    /**
     * Creates a manager with n unassigned jobs and no robots.
     *
     * @throws IllegalArgumentException if n < 1
     */
    public JobManager(int n) {
        // TODO 1
        this.n = 1;
    }

    /**
     * Throws AssertionError (not with the assert keyword) if and only if the rep invariant is false.
     */
    void checkRep() {
        // TODO 2
    }

    /**
     * Adds the robot to the pool. Does nothing if it is already there.
     *
     * @throws IllegalArgumentException if robot is null
     */
    public void addRobot(Robot robot) {
        // TODO 3
    }

    /** Is the robot in the pool? A null robot is never in the pool; this does not throw. */
    public boolean hasRobot(Robot robot) {
        // TODO 4
        return false;
    }

    /**
     * Removes the robot from the pool. All the jobs assigned to it become unassigned.
     *
     * @throws IllegalArgumentException if robot is null or not in the pool
     */
    public void removeRobot(Robot robot) {
        // TODO 5
    }

    /**
     * Assigns every unassigned job with an id at most jobId to the robot. Jobs that already
     * have a robot stay with it.
     *
     * @throws IllegalArgumentException if robot is null or not in the pool, or jobId is not in 1..n
     */
    public void assignJobs(Robot robot, int jobId) {
        // TODO 6
    }

    /**
     * Is the job assigned to some robot?
     *
     * @throws IllegalArgumentException if jobId is not in 1..n
     */
    public boolean isAssigned(int jobId) {
        // TODO 7
        return false;
    }

    /**
     * The robot responsible for the job, or null if the job is unassigned.
     *
     * @throws IllegalArgumentException if jobId is not in 1..n
     */
    public Robot getRobot(int jobId) {
        // TODO 8
        return null;
    }

    /**
     * Moves every job with an id at most jobId that belongs to src over to dst. Other jobs
     * do not move.
     *
     * @throws IllegalArgumentException if src or dst is null or not in the pool, or jobId is not in 1..n
     */
    public void moveJobs(Robot src, Robot dst, int jobId) {
        // TODO 9
    }

    /**
     * Moves every job of src over to dst.
     *
     * @throws IllegalArgumentException if src or dst is null or not in the pool
     */
    public void moveJobs(Robot src, Robot dst) {
        // TODO 10
    }

    /**
     * The highest job id that is at most jobId and assigned to the robot, or 0 if there is none.
     *
     * @throws IllegalArgumentException if robot is null or not in the pool, or jobId is not in 1..n
     */
    public int getHighestPriorityJob(Robot robot, int jobId) {
        // TODO 11
        return 0;
    }

    /**
     * Are the two managers observationally the same: the same n, the same pool, and every
     * job assigned to an equal robot (or unassigned in both)?
     *
     * @throws IllegalArgumentException if other is null
     */
    public boolean sameAs(JobManager other) {
        // TODO 12
        return false;
    }

    // ---- Provided for the tests. Do not change, and do not call them from your code. ----
    // They skip every check on purpose, so a test can break the rep and see checkRep catch it.
    // They are package-private, so no client outside this package can call them.

    /** Test hook: puts an entry in owner without any check. */
    void rawAssign(int jobId, Robot robot) {
        owner.put(jobId, robot);
    }

    /** Test hook: puts a robot in the pool without any check (null too). */
    void rawAddRobot(Robot robot) {
        robots.add(robot);
    }

    /** Test hook: takes a robot out of the pool without touching owner. */
    void rawDropRobot(Robot robot) {
        robots.remove(robot);
    }
}
