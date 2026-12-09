package practice.exam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Gradebook {
    public static class UnknownStudentException extends Exception {
        public UnknownStudentException(String name) {
            super("unknown student: " + name);
        }
    }

    private final Map<String, List<Integer>> scores = new TreeMap<>();

    public void addScore(String name, int score) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is null or blank");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("score out of range: " + score);
        }
        scores.computeIfAbsent(name, k -> new ArrayList<>()).add(score);
    }

    public int studentCount() {
        return scores.size();
    }

    private double mean(List<Integer> list) {
        double sum = 0;
        for (int s : list) {
            sum += s;
        }
        return sum / list.size();
    }

    public double average(String name) throws UnknownStudentException {
        if (name == null) {
            throw new IllegalArgumentException("name is null");
        }
        List<Integer> list = scores.get(name);
        if (list == null) {
            throw new UnknownStudentException(name);
        }
        return mean(list);
    }

    public void remove(String name) throws UnknownStudentException {
        if (name == null) {
            throw new IllegalArgumentException("name is null");
        }
        if (scores.remove(name) == null) {
            throw new UnknownStudentException(name);
        }
    }

    public String best() {
        if (scores.isEmpty()) {
            throw new IllegalStateException("no students");
        }
        String bestName = null;
        double bestAvg = -1;
        for (Map.Entry<String, List<Integer>> e : scores.entrySet()) {   // alphabetical
            double a = mean(e.getValue());
            if (a > bestAvg) {
                bestAvg = a;
                bestName = e.getKey();
            }
        }
        return bestName;
    }

    public List<String> below(double cutoff) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, List<Integer>> e : scores.entrySet()) {
            if (mean(e.getValue()) < cutoff) {
                out.add(e.getKey());
            }
        }
        return out;
    }
}
