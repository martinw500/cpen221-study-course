package practice.specs;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Runs the tests you wrote in PostageTest against the correct Postage and five
 * broken ones. Spoiler warning: the broken versions are written out below. Write
 * your tests from the spec first, and read these only after you pass.
 */
@Tag("grade")
class PostageGradeTest {
    static int correctCost(int g) {
        if (g < 1 || g > 500) {
            throw new IllegalArgumentException("grams must be in [1, 500]: " + g);
        }
        if (g <= 30) {
            return 100;
        }
        if (g <= 50) {
            return 150;
        }
        return 150 + 10 * ((g - 50 + 49) / 50);   // round the number of 50 g steps up
    }

    static final Postage CORRECT = PostageGradeTest::correctCost;

    private static final Postage BROKEN_1 = g -> g == 31 ? 100 : correctCost(g);       // edge 30/31
    private static final Postage BROKEN_2 = g -> g == 0 ? 100 : correctCost(g);        // accepts 0
    private static final Postage BROKEN_3 = g -> g > 50 && g <= 500
            ? 150 + 10 * ((g - 50) / 50)                                               // rounds down
            : correctCost(g);
    private static final Postage BROKEN_4 = g -> {                                     // rejects 500
        if (g == 500) {
            throw new IllegalArgumentException("too heavy");
        }
        return correctCost(g);
    };
    private static final Postage BROKEN_5 = g -> g == 501 ? 250 : correctCost(g);      // accepts 501

    /** The @Test methods in PostageTest, in name order. */
    static List<Method> studentTests() {
        return Arrays.stream(PostageTest.class.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(Test.class))
                .sorted(Comparator.comparing(Method::getName))
                .toList();
    }

    /** Runs one student test against impl. Returns null if it passed, or what it threw. */
    static Throwable run(Method test, Postage impl) {
        PostageTest instance = new PostageTest() {
            @Override
            Postage postage() {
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

    static boolean caught(Postage broken) {
        return validTests().stream().anyMatch(m -> run(m, broken) != null);
    }

    @Test
    void catchesBrokenVersion1() {
        assertTrue(caught(BROKEN_1), "Broken version 1 passed all your valid tests. It is wrong for one "
                + "weight only, right at the edge between the first two bands. Test both sides of each edge.");
    }

    @Test
    void catchesBrokenVersion2() {
        assertTrue(caught(BROKEN_2), "Broken version 2 passed all your valid tests. It is wrong for one "
                + "weight only: the largest weight that must throw. A test at -20 is not enough. "
                + "The boundary value is the one most likely to be wrong.");
    }

    @Test
    void catchesBrokenVersion3() {
        assertTrue(caught(BROKEN_3), "Broken version 3 passed all your valid tests. It is right at 100 g, "
                + "150 g, 200 g and every other multiple of 50, and wrong in between. The spec's two "
                + "examples are both multiples of 50, so copying them does not catch it. "
                + "Re-read \"or part of 50 g\".");
    }

    @Test
    void catchesBrokenVersion4() {
        assertTrue(caught(BROKEN_4), "Broken version 4 passed all your valid tests. It throws for one "
                + "legal weight: the heaviest one.");
    }

    @Test
    void catchesBrokenVersion5() {
        assertTrue(caught(BROKEN_5), "Broken version 5 passed all your valid tests. It is wrong for one "
                + "weight only, just above the legal range.");
    }
}
