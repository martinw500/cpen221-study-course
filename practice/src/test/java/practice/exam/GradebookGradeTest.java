package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class GradebookGradeTest {
    @Test
    void addScoreRejectsBadNames() {
        Gradebook g = new Gradebook();
        assertThrows(IllegalArgumentException.class, () -> g.addScore(null, 50));
        assertThrows(IllegalArgumentException.class, () -> g.addScore("", 50));
        assertThrows(IllegalArgumentException.class, () -> g.addScore("   ", 50));
        assertEquals(0, g.studentCount(), "a rejected call must not create a student");
    }

    @Test
    void addScoreRejectsOutOfRangeButAcceptsEdges() throws Gradebook.UnknownStudentException {
        Gradebook g = new Gradebook();
        assertThrows(IllegalArgumentException.class, () -> g.addScore("Ana", -1));
        assertThrows(IllegalArgumentException.class, () -> g.addScore("Ana", 101));
        assertEquals(0, g.studentCount(), "a rejected score must not create a student");
        g.addScore("Ana", 0);
        g.addScore("Ana", 100);
        assertEquals(50.0, g.average("Ana"), 1e-9);
    }

    @Test
    void studentCountCountsStudentsNotScores() {
        Gradebook g = new Gradebook();
        g.addScore("Ana", 1);
        g.addScore("Ana", 2);
        g.addScore("Bo", 3);
        assertEquals(2, g.studentCount());
    }

    @Test
    void averageIsNotRounded() throws Gradebook.UnknownStudentException {
        Gradebook g = new Gradebook();
        g.addScore("Ana", 1);
        g.addScore("Ana", 0);
        g.addScore("Ana", 0);
        assertEquals(1.0 / 3, g.average("Ana"), 1e-9, "use double division, not int division");
    }

    @Test
    void averageExceptions() {
        Gradebook g = new Gradebook();
        g.addScore("Ana", 5);
        assertThrows(Gradebook.UnknownStudentException.class, () -> g.average("ana"), "names are case sensitive");
        assertThrows(IllegalArgumentException.class, () -> g.average(null));
    }

    @Test
    void removeForgetsTheStudent() throws Gradebook.UnknownStudentException {
        Gradebook g = new Gradebook();
        g.addScore("Ana", 5);
        g.addScore("Bo", 6);
        g.remove("Ana");
        assertEquals(1, g.studentCount());
        assertThrows(Gradebook.UnknownStudentException.class, () -> g.average("Ana"));
        g.addScore("Ana", 90);
        assertEquals(90.0, g.average("Ana"), 1e-9, "old scores are forgotten");
    }

    @Test
    void removeExceptions() {
        Gradebook g = new Gradebook();
        assertThrows(Gradebook.UnknownStudentException.class, () -> g.remove("Ana"));
        assertThrows(IllegalArgumentException.class, () -> g.remove(null));
    }

    @Test
    void bestHighestAverageNotHighestTotal() {
        Gradebook g = new Gradebook();
        g.addScore("Ana", 60);
        g.addScore("Ana", 60);
        g.addScore("Ana", 60);
        g.addScore("Bo", 80);
        assertEquals("Bo", g.best());
    }

    @Test
    void bestBreaksTiesAlphabetically() {
        Gradebook g = new Gradebook();
        g.addScore("Zed", 80);
        g.addScore("Bo", 80);
        g.addScore("Cy", 80);
        assertEquals("Bo", g.best());
    }

    @Test
    void bestOnEmptyThrowsIllegalState() {
        assertThrows(IllegalStateException.class, () -> new Gradebook().best());
    }

    @Test
    void belowIsStrictSortedAndNew() {
        Gradebook g = new Gradebook();
        g.addScore("Zed", 40);
        g.addScore("Bo", 50);
        g.addScore("Cy", 60);
        g.addScore("Di", 90);
        List<String> out = g.below(60);
        assertEquals(List.of("Bo", "Zed"), out, "strictly below 60, alphabetical");
        out.add("Hacker");
        assertEquals(List.of("Bo", "Zed"), g.below(60), "the returned list is a copy");
        assertTrue(new Gradebook().below(100).isEmpty());
    }
}
