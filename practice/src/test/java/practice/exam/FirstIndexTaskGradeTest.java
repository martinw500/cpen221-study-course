package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ForkJoinPool;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Grading tests for FirstIndexTask. */
@Tag("grade")
@Timeout(10)
class FirstIndexTaskGradeTest {
    static final int N = 1_000_000;

    static int task(int[] arr, int lo, int hi, int x) {
        return ForkJoinPool.commonPool().invoke(new FirstIndexTask(arr, lo, hi, x));
    }

    /** 0, 1, 2, ..., n - 1: the value at each index is the index. */
    static int[] range(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = i;
        }
        return a;
    }

    // ---- below the cutoff: the base case alone ----

    @Test
    void smallFirstLastMissing() {
        int[] a = {5, 3, 5, 8};
        assertEquals(0, FirstIndexTask.firstIndex(a, 5));
        assertEquals(1, FirstIndexTask.firstIndex(a, 3));
        assertEquals(3, FirstIndexTask.firstIndex(a, 8));
        assertEquals(-1, FirstIndexTask.firstIndex(a, 4));
    }

    @Test
    void emptyArrayAndEmptyRange() {
        assertEquals(-1, FirstIndexTask.firstIndex(new int[0], 0));
        assertEquals(-1, task(new int[]{1, 2, 3}, 1, 1, 2));
    }

    @Test
    void smallRangeNotStartingAtZero() {
        int[] a = {9, 2, 9, 4, 2, 6, 2};
        assertEquals(4, task(a, 2, 7, 2), "indexes are into the whole array");
        assertEquals(-1, task(a, 2, 4, 2), "arr[hi] is outside the range");
        assertEquals(-1, task(a, 5, 6, 2));
    }

    @Test
    void justBelowAndAtTheCutoff() {
        int[] a = new int[FirstIndexTask.CUTOFF];
        a[FirstIndexTask.CUTOFF - 1] = 7;
        assertEquals(FirstIndexTask.CUTOFF - 1, FirstIndexTask.firstIndex(a, 7));
        assertEquals(-1, task(a, 0, FirstIndexTask.CUTOFF - 1, 7));
    }

    // ---- large arrays: the split ----

    @Test
    void largeFirstAndLast() {
        int[] a = range(N);
        assertEquals(0, FirstIndexTask.firstIndex(a, 0));
        assertEquals(N - 1, FirstIndexTask.firstIndex(a, N - 1));
    }

    @Test
    void largeAtAndBesideSplitPoints() {
        int[] a = range(N);
        for (int i : new int[]{N / 2 - 1, N / 2, N / 2 + 1, N / 4, 3 * N / 4, 999, 1000, 123_457}) {
            assertEquals(i, FirstIndexTask.firstIndex(a, i), "x is at index " + i);
        }
    }

    @Test
    void largeMissing() {
        assertEquals(-1, FirstIndexTask.firstIndex(range(N), N));
        assertEquals(-1, FirstIndexTask.firstIndex(range(N), -1));
    }

    @Test
    void largeOnlyInTheRightHalf() {
        int[] a = new int[N];
        a[N - 3] = 5;
        assertEquals(N - 3, FirstIndexTask.firstIndex(a, 5), "when the left half has no x, the answer is the right half's");
    }

    @Test
    void largeInBothHalvesGivesTheLeftOne() {
        int[] a = new int[N];
        a[700_000] = 5;
        a[400_000] = 5;
        a[900_000] = 5;
        assertEquals(400_000, FirstIndexTask.firstIndex(a, 5));
        int[] all = new int[N];
        assertEquals(0, FirstIndexTask.firstIndex(all, 0));
    }

    @Test
    void largeRangeNotStartingAtZero() {
        int[] a = new int[N];
        a[10] = 5;
        a[600_001] = 5;
        assertEquals(600_001, task(a, 11, N, 5));
        assertEquals(-1, task(a, 11, 600_001, 5));
        assertEquals(10, task(a, 3, 500_000, 5));
    }

    // ---- it really uses fork and join ----

    @Test
    void usesForkAndJoin() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/exam/FirstIndexTask.java"))
                .replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", " ");
        assertTrue(src.contains(".fork()"), "compute() should fork the left task");
        assertTrue(src.contains(".join()"), "compute() should join the left task");
    }
}
