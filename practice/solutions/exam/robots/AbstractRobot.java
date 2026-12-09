package practice.exam.robots;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

public abstract class AbstractRobot implements Robot {
    private final int id;
    private final TreeSet<Job> jobs;

    protected AbstractRobot(int id, Comparator<Job> priorityRule) {
        if (id < 1 || priorityRule == null) throw new IllegalArgumentException("bad id or rule");
        this.id = id;
        this.jobs = new TreeSet<>(priorityRule);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public boolean assignJob(Job job) {
        if (job == null) throw new IllegalArgumentException("null job");
        if (job.executionTime() > job.deadline()) return false;
        for (Job j : jobs) {
            if (j.jobId() == job.jobId()) return false;
        }
        return jobs.add(job);
    }

    @Override
    public boolean removeJob(Job job) {
        if (job == null) throw new IllegalArgumentException("null job");
        for (Job j : jobs) {
            if (j.equals(job)) {
                jobs.remove(j);
                return true;
            }
        }
        return false;
    }

    @Override
    public Set<Job> getJobs() {
        return new HashSet<>(jobs);
    }

    @Override
    public SchedulerStats completeJobs() {
        int time = 0;
        int missed = 0;
        long sum = 0;
        int count = jobs.size();
        for (Job j : jobs) {
            time += j.executionTime();
            sum += time;
            if (time > j.deadline()) missed++;
        }
        jobs.clear();
        return new SchedulerStats(count, missed, count == 0 ? 0.0 : (double) sum / count);
    }
}
