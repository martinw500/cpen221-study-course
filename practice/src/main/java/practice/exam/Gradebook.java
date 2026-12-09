package practice.exam;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.ArrayList;

/**
 * Scores for a class. A student has a name and any number of scores from 0 to 100.
 * A student exists once they have at least one score. Names are case sensitive: "Ana" and
 * "ana" are two different students. A call that throws changes nothing.
 * Finish the six methods.
 * Do not change any method signature or the exception types.
 */
public class Gradebook {
    /** Checked: thrown when a name has no scores in the gradebook. */
    public static class UnknownStudentException extends Exception {
        public UnknownStudentException(String name) {
            super("unknown student: " + name);
        }
    }

    private final Map<String, List<Integer>> scores = new TreeMap<>();

    /**
     * Records one score for a student. Creates the student if new.
     *
     * @throws IllegalArgumentException if name is null or blank (only whitespace), or if
     *         score is not in [0, 100]
     */
    public void addScore(String name, int score) {
        // TODO 1
    }

    /** How many students are in the gradebook. */
    public int studentCount() {
        // TODO 2
        return -1;
    }

    /**
     * The average of a student's scores, as a double (not rounded).
     *
     * @throws UnknownStudentException if the student has no scores
     * @throws IllegalArgumentException if name is null
     */
    public double average(String name) throws UnknownStudentException {
        // TODO 3
        return -1;
    }

    /**
     * Forgets a student and all their scores.
     *
     * @throws UnknownStudentException if the student has no scores
     * @throws IllegalArgumentException if name is null
     */
    public void remove(String name) throws UnknownStudentException {
        // TODO 4
    }

    /**
     * The student with the highest average. If several are tied, the name that comes first in
     * alphabetical order (String.compareTo) wins.
     *
     * @throws IllegalStateException if the gradebook has no students
     */
    public String best() {
        // TODO 5
        return null;
    }

    /**
     * The students whose average is strictly below a cutoff, in alphabetical order.
     * The list is new: changing it does not change the gradebook.
     *
     * @return the names, possibly empty
     */
    public List<String> below(double cutoff) {
        // TODO 6
        return null;
    }
}
