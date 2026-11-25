package practice.specs;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class PostageSmokeTest {
    @Test
    void everyTestPassesOnTheCorrectVersion() {
        StringBuilder wrong = new StringBuilder();
        for (Method m : PostageGradeTest.studentTests()) {
            Throwable t = PostageGradeTest.run(m, PostageGradeTest.CORRECT);
            if (t != null) {
                wrong.append("\n  ").append(m.getName()).append(": ").append(t);
            }
        }
        if (!wrong.isEmpty()) {
            fail("These tests fail on the CORRECT Postage, so their expected value does not match the spec. "
                    + "The grader ignores them. Work out the right answer from the price table:" + wrong);
        }
    }

    @Test
    void atLeastFiveValidTests() {
        int n = PostageGradeTest.validTests().size();
        assertTrue(n >= 5, "You have " + n + " valid tests. The spec has five partitions of grams: "
                + "too light, three price bands, and too heavy. Start with one test in each.");
    }

    @Test
    void someTestChecksTheException() {
        Postage neverThrows = g -> g < 1 || g > 500 ? 0 : PostageGradeTest.correctCost(g);
        boolean checked = PostageGradeTest.validTests().stream()
                .anyMatch(m -> PostageGradeTest.run(m, neverThrows) != null);
        assertTrue(checked, "None of your tests notices a Postage that returns 0 instead of throwing. "
                + "The @throws clause is part of the spec. Test it with "
                + "assertThrows(IllegalArgumentException.class, () -> postage().cost(...))");
    }
}
