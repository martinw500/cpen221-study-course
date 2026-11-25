package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class TwoThreadsGradeTest {
    @Test
    void usesStartAndJoin() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/threads/TwoThreads.java"))
                .replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", "");
        assertTrue(src.split("\\.start\\(\\)").length - 1 >= 2, "start both threads");
        assertTrue(src.split("\\.join\\(\\)").length - 1 >= 2, "join both threads before reading their results");
        assertTrue(!src.contains(".run()"), "run() would do the work on this thread; use start()");
    }

    @Test
    void emptyArray() throws Exception {
        assertEquals(0L, TwoThreads.sum(new int[] {}), "empty array: 0");
    }

    @Test
    void oddLengthAndNegatives() throws Exception {
        assertEquals(5L, TwoThreads.sum(new int[] {5}), "one element: it is all in the second half");
        assertEquals(-3L, TwoThreads.sum(new int[] {-1, -1, -1}));
    }

    @Test
    void manyRuns() throws Exception {
        Random r = new Random(221);
        for (int k = 0; k < 50; k++) {   // a missing join tends to show up over many runs
            int[] a = r.ints(100_000, -1000, 1000).toArray();
            assertEquals(Arrays.stream(a).asLongStream().sum(), TwoThreads.sum(a));
        }
    }
}
