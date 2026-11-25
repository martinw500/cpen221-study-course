package practice.specs;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class IndexSpecsGradeTest {
    interface Find {
        int find(int[] a, int x);
    }

    record Input(int[] a, int x) {
        @Override
        public String toString() {
            return "a = " + Arrays.toString(a) + ", x = " + x;
        }

        boolean present() {
            return Arrays.stream(a).anyMatch(v -> v == x);
        }

        int smallest() {
            for (int i = 0; i < a.length; i++) {
                if (a[i] == x) {
                    return i;
                }
            }
            return -1;
        }

        int largest() {
            for (int i = a.length - 1; i >= 0; i--) {
                if (a[i] == x) {
                    return i;
                }
            }
            return -1;
        }
    }

    private static final int MIN = Integer.MIN_VALUE;
    private static final int MAX = Integer.MAX_VALUE;

    /** x occurs in a: legal for A, B and C. */
    static final List<Input> PRESENT = List.of(
            new Input(new int[] {7}, 7),
            new Input(new int[] {7, 7}, 7),
            new Input(new int[] {3, 7, 7}, 7),
            new Input(new int[] {7, 3, 7}, 7),
            new Input(new int[] {7, 7, 3}, 7),
            new Input(new int[] {2, 7, 7, 7, 2}, 7),
            new Input(new int[] {1, 2, 3}, 1),
            new Input(new int[] {1, 2, 3}, 3),
            new Input(new int[] {5, -1, 5, -1, 5}, -1),
            new Input(new int[] {5, -1, 5, -1, 5}, 5),
            new Input(new int[] {0, 0, 0}, 0),
            new Input(new int[] {-4}, -4),
            new Input(new int[] {9, 8, 7, 6}, 6),
            new Input(new int[] {MIN, MAX, MIN}, MIN));

    /** x does not occur in a: legal only for C. */
    static final List<Input> ABSENT = List.of(
            new Input(new int[] {}, 7),
            new Input(new int[] {1, 2}, 7),
            new Input(new int[] {7}, 8),
            new Input(new int[] {MIN}, MAX));

    /** What f does on in, as text: "returns 2" or "throws X". */
    static String outcome(Find f, Input in) {
        try {
            return "returns " + f.find(in.a().clone(), in.x());
        } catch (RuntimeException e) {
            return "throws " + e.getClass().getSimpleName();
        }
    }

    static boolean meetsA(Find f, Input in) {
        try {
            int i = f.find(in.a().clone(), in.x());
            return i >= 0 && i < in.a().length && in.a()[i] == in.x();
        } catch (RuntimeException e) {
            return false;
        }
    }

    static boolean meetsB(Find f, Input in) {
        try {
            return f.find(in.a().clone(), in.x()) == in.largest();
        } catch (RuntimeException e) {
            return false;
        }
    }

    static boolean meetsC(Find f, Input in) {
        try {
            int i = f.find(in.a().clone(), in.x());
            return in.present() && i == in.smallest();
        } catch (NoSuchElementException e) {
            return !in.present();
        } catch (RuntimeException e) {
            return false;
        }
    }

    interface Check {
        boolean holds(Find f, Input in);
    }

    /** Fails with a message naming the first legal input where f breaks the spec. */
    static void mustMeet(String spec, Find f, List<Input> inputs, Check check, String hint) {
        for (Input in : inputs) {
            if (!check.holds(f, in)) {
                fail("Spec " + spec + " is broken for " + in + ": your method " + outcome(f, in)
                        + ". " + hint);
            }
        }
    }

    static List<Input> all() {
        return java.util.stream.Stream.concat(PRESENT.stream(), ABSENT.stream()).toList();
    }

    @Test
    void meetsBReturnsTheLargestIndex() {
        mustMeet("B", IndexSpecs::meetsB, PRESENT, IndexSpecsGradeTest::meetsB,
                "B wants the LARGEST index whose value is x.");
    }

    @Test
    void meetsCReturnsTheSmallestIndex() {
        mustMeet("C", IndexSpecs::meetsC, PRESENT, IndexSpecsGradeTest::meetsC,
                "C wants the SMALLEST index whose value is x.");
    }

    @Test
    void meetsCThrowsWhenXIsMissing() {
        mustMeet("C", IndexSpecs::meetsC, ABSENT, IndexSpecsGradeTest::meetsC,
                "C's precondition allows a missing x, and its throws clause says what to do: "
                        + "throw new NoSuchElementException(). Returning -1 breaks C.");
    }

    @Test
    void meetsAOnlySatisfiesA() {
        mustMeet("A", IndexSpecs::meetsAOnly, PRESENT, IndexSpecsGradeTest::meetsA,
                "A accepts any index i with a[i] == x.");
    }

    @Test
    void meetsAOnlyBreaksB() {
        mustMeet("A", IndexSpecs::meetsAOnly, PRESENT, IndexSpecsGradeTest::meetsA,
                "Satisfy A first.");
        boolean broken = PRESENT.stream().anyMatch(in -> !meetsB(IndexSpecs::meetsAOnly, in));
        assertTrue(broken, "meetsAOnly returns the largest matching index on every input we tried, "
                + "so it looks like it satisfies B. A lets you return any match. Pick one B does not.");
    }

    @Test
    void meetsAOnlyBreaksC() {
        mustMeet("A", IndexSpecs::meetsAOnly, PRESENT, IndexSpecsGradeTest::meetsA,
                "Satisfy A first.");
        boolean broken = all().stream().anyMatch(in -> !meetsC(IndexSpecs::meetsAOnly, in));
        assertTrue(broken, "meetsAOnly does exactly what C says on every input we tried, including a "
                + "missing x. A's precondition never allows a missing x, so A does not care what you do "
                + "there. C does.");
    }

    @Test
    void doesNotModifyTheArray() {
        int[] a = {4, 7, 7, 1};
        IndexSpecs.meetsB(a, 7);
        IndexSpecs.meetsC(a, 7);
        IndexSpecs.meetsAOnly(a, 7);
        assertTrue(Arrays.equals(new int[] {4, 7, 7, 1}, a) && IndexSpecs.meetsB(a, 7) == 2,
                "none of the specs has a modifies clause, so a must not change (and meetsB must work)");
    }
}
