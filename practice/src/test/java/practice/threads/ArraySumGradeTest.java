package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class ArraySumGradeTest {
    @Test
    void runForksAndJoins() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/threads/ArraySum.java"));
        int runAt = src.indexOf("public void run()");
        assertTrue(runAt >= 0, "run() is missing");
        String run = src.substring(runAt);
        assertTrue(run.contains(".start()"), "call start on the left half");
        assertTrue(run.contains(".join("), "join the left half before reading its ans");
        assertTrue(run.contains(".run()"), "call run on the right half");
    }

    @Test
    void negativesAndTheCutoffBoundary() {
        assertEquals(-6L, ArraySum.sum(new int[] {-1, -2, -3}));
        assertEquals(0L, ArraySum.sum(new int[] {0, 0, 0, 0, 0}));
        assertEquals(15L, ArraySum.sum(new int[] {1, 2, 3, 4, 5}));
    }

    @Test
    void matchesASequentialSum() {
        Random random = new Random(221);
        int[] values = new int[5000];
        long expect = 0;
        for (int i = 0; i < values.length; i++) {
            values[i] = random.nextInt(21) - 10;
            expect += values[i];
        }
        for (int trial = 0; trial < 20; trial++) {
            assertEquals(expect, ArraySum.sum(values));
        }
    }
}
