package practice.exam;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Runs the tests you wrote in ParkingTest against the correct Parking and four
 * broken ones. Spoiler warning: the broken versions are written out below. Write
 * your tests from the spec first, and read these only after you pass.
 */
@Tag("grade")
class ParkingGradeTest {
    static int correctFee(int m) {
        if (m < 1 || m > 1440) {
            throw new IllegalArgumentException("minutes must be in [1, 1440]: " + m);
        }
        if (m <= 15) {
            return 0;
        }
        if (m <= 60) {
            return 300;
        }
        return Math.min(1500, 300 + 200 * ((m - 60 + 59) / 60));
    }

    static final Parking CORRECT = ParkingGradeTest::correctFee;

    private static final Parking BROKEN_1 = m -> m == 15 ? 300 : correctFee(m);          // edge 15/16
    private static final Parking BROKEN_2 = m -> m > 60 && m <= 1440                      // rounds down
            ? Math.min(1500, 300 + 200 * ((m - 60) / 60))
            : correctFee(m);
    private static final Parking BROKEN_3 = m -> m > 60 && m <= 1440                      // no cap
            ? 300 + 200 * ((m - 60 + 59) / 60)
            : correctFee(m);
    private static final Parking BROKEN_4 = m -> m == 1441 ? 1500 : correctFee(m);        // accepts 1441

    /** The @Test methods in ParkingTest, in name order. */
    static List<Method> studentTests() {
        return Arrays.stream(ParkingTest.class.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(Test.class))
                .sorted(Comparator.comparing(Method::getName))
                .toList();
    }

    /** Runs one student test against impl. Returns null if it passed, or what it threw. */
    static Throwable run(Method test, Parking impl) {
        ParkingTest instance = new ParkingTest() {
            @Override
            Parking parking() {
                return impl;
            }
        };
        try {
            test.setAccessible(true);
            test.invoke(instance);
            return null;
        } catch (InvocationTargetException e) {
            return e.getCause();
        } catch (ReflectiveOperationException e) {
            return e;
        }
    }

    /** Tests that pass on the correct implementation. Only these count. */
    static List<Method> validTests() {
        return studentTests().stream().filter(m -> run(m, CORRECT) == null).toList();
    }

    static boolean caught(Parking broken) {
        return validTests().stream().anyMatch(m -> run(m, broken) != null);
    }

    @Test
    void catchesBrokenVersion1() {
        assertTrue(caught(BROKEN_1), "Broken version 1 passed all your valid tests. It is wrong for one "
                + "length only, right at the edge between the free band and the first paid band.");
    }

    @Test
    void catchesBrokenVersion2() {
        assertTrue(caught(BROKEN_2), "Broken version 2 passed all your valid tests. It is right at 120 "
                + "minutes, 180 minutes and every full hour, and wrong in between. Re-read \"or part of an hour\".");
    }

    @Test
    void catchesBrokenVersion3() {
        assertTrue(caught(BROKEN_3), "Broken version 3 passed all your valid tests. It is right for short "
                + "stays and wrong for long ones. Is there a line in the spec about a maximum?");
    }

    @Test
    void catchesBrokenVersion4() {
        assertTrue(caught(BROKEN_4), "Broken version 4 passed all your valid tests. It is wrong for one "
                + "length only, just above the legal range.");
    }
}
