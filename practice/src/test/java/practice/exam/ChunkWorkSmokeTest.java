package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Quick tests: the examples from the javadoc. */
@Tag("smoke")
@Timeout(10)
class ChunkWorkSmokeTest {
    @Test
    void chunkStart() {
        assertEquals(0, ChunkWork.chunkStart(10, 3, 0));
        assertEquals(3, ChunkWork.chunkStart(10, 3, 1));
        assertEquals(6, ChunkWork.chunkStart(10, 3, 2));
        assertEquals(10, ChunkWork.chunkStart(10, 3, 3));
    }

    @Test
    void countMatching() throws InterruptedException {
        assertEquals(3, ChunkWork.countMatching(new int[]{1, 4, 6, 7, 10}, v -> v % 2 == 0, 2));
    }

    @Test
    void sum() throws InterruptedException {
        assertEquals(15L, ChunkWork.sum(new int[]{1, 2, 3, 4, 5}, 2));
    }
}
