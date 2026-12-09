package practice.exam;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ParkingSmokeTest {
    @Test
    void everyTestPassesOnTheCorrectVersion() {
        StringBuilder wrong = new StringBuilder();
        for (Method m : ParkingGradeTest.studentTests()) {
            Throwable t = ParkingGradeTest.run(m, ParkingGradeTest.CORRECT);
            if (t != null) {
                wrong.append("\n  ").append(m.getName()).append(": ").append(t);
            }
        }
        if (!wrong.isEmpty()) {
            fail("These tests fail on the CORRECT Parking, so their expected value does not match the spec. "
                    + "The grader ignores them. Work out the right answer from the fee table:" + wrong);
        }
    }

    @Test
    void atLeastSixValidTests() {
        int n = ParkingGradeTest.validTests().size();
        assertTrue(n >= 6, "You have " + n + " valid tests. The spec has partitions of minutes: "
                + "too short, free, first hour, hourly steps, the cap, too long. Start with one test in each.");
    }

    @Test
    void someTestChecksTheException() {
        Parking neverThrows = m -> m < 1 || m > 1440 ? 0 : ParkingGradeTest.correctFee(m);
        boolean checked = ParkingGradeTest.validTests().stream()
                .anyMatch(m -> ParkingGradeTest.run(m, neverThrows) != null);
        assertTrue(checked, "None of your tests notices a Parking that returns 0 instead of throwing. "
                + "Test it with assertThrows(IllegalArgumentException.class, () -> parking().fee(...))");
    }
}
