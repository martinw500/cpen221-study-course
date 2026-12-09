package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class GradebookSmokeTest {
    @Test
    void addAndAverage() throws Gradebook.UnknownStudentException {
        Gradebook g = new Gradebook();
        g.addScore("Ana", 80);
        g.addScore("Ana", 91);
        assertEquals(85.5, g.average("Ana"), 1e-9);
        assertEquals(1, g.studentCount());
    }

    @Test
    void addRejectsBadScore() {
        assertThrows(IllegalArgumentException.class, () -> new Gradebook().addScore("Ana", 101));
    }

    @Test
    void unknownStudentIsChecked() {
        assertThrows(Gradebook.UnknownStudentException.class, () -> new Gradebook().average("Bo"));
    }

    @Test
    void bestStudent() {
        Gradebook g = new Gradebook();
        g.addScore("Bo", 70);
        g.addScore("Ana", 90);
        assertEquals("Ana", g.best());
    }

    @Test
    void belowCutoff() {
        Gradebook g = new Gradebook();
        g.addScore("Bo", 50);
        g.addScore("Ana", 90);
        assertEquals(List.of("Bo"), g.below(60));
    }
}
