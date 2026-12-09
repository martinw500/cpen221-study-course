package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.ForkJoinPool;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Quick tests: the examples from the javadoc, and one array big enough to split. */
@Tag("smoke")
class FirstIndexTaskSmokeTest {
    static final int[] SMALL = {4, 7, 1, 7, 9};

    static int task(int[] arr, int lo, int hi, int x) {
        return ForkJoinPool.commonPool().invoke(new FirstIndexTask(arr, lo, hi, x));
    }

    @Test
    void examples() {
        assertEquals(1, task(SMALL, 0, 5, 7));
        assertEquals(3, task(SMALL, 2, 5, 7));
        assertEquals(-1, task(SMALL, 4, 5, 7));
    }

    @Test
    void client() {
        assertEquals(1, FirstIndexTask.firstIndex(SMALL, 7));
        assertEquals(-1, FirstIndexTask.firstIndex(SMALL, 5));
    }

    @Test
    void bigArray() {
        int[] big = new int[5000];
        big[3210] = 1;
        assertEquals(3210, FirstIndexTask.firstIndex(big, 1));
    }
}
