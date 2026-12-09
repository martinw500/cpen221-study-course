package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Grading tests for ChunkWork. The countMatching tests use a test that records which thread
 * tested each element, to check the rules in the class javadoc.
 */
@Tag("grade")
@Timeout(20)
class ChunkWorkGradeTest {

    /** 0, 1, 2, ..., n - 1: the value at each index is the index. */
    static int[] range(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = i;
        }
        return a;
    }

    // ---- chunkStart ----

    @Test
    void chunkStart_examples() {
        assertEquals(0, ChunkWork.chunkStart(10, 3, 0));
        assertEquals(3, ChunkWork.chunkStart(10, 3, 1));
        assertEquals(6, ChunkWork.chunkStart(10, 3, 2));
        assertEquals(10, ChunkWork.chunkStart(10, 3, 3));
    }

    @Test
    void chunkStart_evenAndEmpty() {
        assertEquals(25, ChunkWork.chunkStart(100, 4, 1));
        assertEquals(100, ChunkWork.chunkStart(100, 4, 4));
        assertEquals(0, ChunkWork.chunkStart(0, 5, 3));
        assertEquals(1, ChunkWork.chunkStart(2, 5, 3));
    }

    @Test
    void chunkStart_noOverflow() {
        assertEquals(1_500_000_000, ChunkWork.chunkStart(2_000_000_000, 4, 3));
        assertEquals(Integer.MAX_VALUE, ChunkWork.chunkStart(Integer.MAX_VALUE, 7, 7));
    }

    // ---- countMatching: answers ----

    @Test
    void countMatching_answers() throws InterruptedException {
        int[] a = {1, 4, 6, 7, 10};
        assertEquals(3, ChunkWork.countMatching(a, v -> v % 2 == 0, 2));
        assertEquals(3, ChunkWork.countMatching(a, v -> v % 2 == 0, 1));
        assertEquals(0, ChunkWork.countMatching(a, v -> v > 100, 3));
        assertEquals(5, ChunkWork.countMatching(a, v -> true, 5));
    }

    @Test
    void countMatching_emptyAndMoreThreadsThanElements() throws InterruptedException {
        assertEquals(0, ChunkWork.countMatching(new int[0], v -> true, 4));
        assertEquals(1, ChunkWork.countMatching(new int[]{3, 8}, v -> v == 8, 5));
    }

    @Test
    void countMatching_largeWithManyThreads() throws InterruptedException {
        // 8 threads each counting 500,000 matches: a shared counter would lose some
        int[] a = new int[4_000_000];
        assertEquals(4_000_000, ChunkWork.countMatching(a, v -> true, 8));
        assertEquals(1_333_334, ChunkWork.countMatching(range(4_000_000), v -> v % 3 == 0, 8));
    }

    // ---- countMatching: the rules ----

    /** Runs countMatching on 0..length-1 and returns, for each thread, the values it tested. */
    static Map<Thread, List<Integer>> record(int length, int nThreads) throws InterruptedException {
        Map<Thread, List<Integer>> seen = new ConcurrentHashMap<>();
        int count = ChunkWork.countMatching(range(length), v -> {
            seen.computeIfAbsent(Thread.currentThread(), t -> Collections.synchronizedList(new ArrayList<>())).add(v);
            return v % 2 == 0;
        }, nThreads);
        assertEquals((length + 1) / 2, count, "the count of even numbers in 0.." + (length - 1));
        return seen;
    }

    @Test
    void countMatching_eachElementTestedOnce() throws InterruptedException {
        Map<Thread, List<Integer>> seen = record(1000, 4);
        List<Integer> all = new ArrayList<>();
        seen.values().forEach(all::addAll);
        Collections.sort(all);
        assertEquals(1000, all.size(), "test.test should be called once per element");
        for (int i = 0; i < 1000; i++) {
            assertEquals(i, all.get(i), "test.test should be called once per element");
        }
    }

    @Test
    void countMatching_notOnTheCallingThread() throws InterruptedException {
        Map<Thread, List<Integer>> seen = record(1000, 3);
        assertFalse(seen.containsKey(Thread.currentThread()), "the calling thread should not test any element");
    }

    @Test
    void countMatching_oneThreadPerChunk() throws InterruptedException {
        for (int n : new int[]{1, 3, 4, 7}) {
            int length = 1000;
            Map<Thread, List<Integer>> seen = record(length, n);
            assertEquals(n, seen.size(), "with " + n + " threads, " + n + " different threads should test elements");
            Set<List<Integer>> expected = new HashSet<>();
            for (int i = 0; i < n; i++) {
                List<Integer> chunk = new ArrayList<>();
                for (int j = (int) ((long) i * length / n); j < (int) ((long) (i + 1) * length / n); j++) {
                    chunk.add(j);
                }
                expected.add(chunk);
            }
            Set<List<Integer>> actual = new HashSet<>();
            for (List<Integer> vs : seen.values()) {
                List<Integer> sorted = new ArrayList<>(vs);
                Collections.sort(sorted);
                actual.add(sorted);
            }
            assertEquals(expected, actual, "with " + n + " threads, thread i should test exactly chunk i");
        }
    }

    @Test
    void countMatching_joinsEveryThread() throws InterruptedException {
        Map<Thread, List<Integer>> seen = record(1000, 4);
        for (Thread t : seen.keySet()) {
            assertNotSame(Thread.currentThread(), t);
            assertFalse(t.isAlive(), "every thread should be joined before countMatching returns");
        }
    }

    @Test
    void countMatching_threadsRunAtTheSameTime() throws InterruptedException {
        // Each thread waits at a barrier on its first element until all 4 threads are there.
        // If the threads run one after another, the first one waits in vain and this fails.
        int n = 4;
        CyclicBarrier barrier = new CyclicBarrier(n);
        Set<Thread> arrived = ConcurrentHashMap.newKeySet();
        AtomicReference<String> problem = new AtomicReference<>();
        int count = ChunkWork.countMatching(range(400), v -> {
            if (arrived.add(Thread.currentThread())) {
                try {
                    barrier.await(5, TimeUnit.SECONDS);
                } catch (Exception e) {
                    problem.compareAndSet(null, "the " + n + " threads were not all running at the same time: "
                            + "start every thread before joining any");
                }
            }
            return true;
        }, n);
        assertNull(problem.get(), problem.get());
        assertEquals(400, count);
    }

    // ---- sum ----

    @Test
    void sum_examples() throws InterruptedException {
        assertEquals(15L, ChunkWork.sum(new int[]{1, 2, 3, 4, 5}, 2));
        assertEquals(15L, ChunkWork.sum(new int[]{1, 2, 3, 4, 5}, 1));
        assertEquals(-2L, ChunkWork.sum(new int[]{-5, 3, -1, 1}, 3));
    }

    @Test
    void sum_emptyAndMoreThreadsThanElements() throws InterruptedException {
        assertEquals(0L, ChunkWork.sum(new int[0], 4));
        assertEquals(7L, ChunkWork.sum(new int[]{7}, 3));
    }

    @Test
    void sum_largeNeedsLong() throws InterruptedException {
        int[] a = new int[3_000_000];
        java.util.Arrays.fill(a, Integer.MAX_VALUE);
        assertEquals(3_000_000L * Integer.MAX_VALUE, ChunkWork.sum(a, 8));
    }

    @Test
    void sum_largeRange() throws InterruptedException {
        int n = 2_000_000;
        assertEquals((long) n * (n - 1) / 2, ChunkWork.sum(range(n), 7));
    }

    @Test
    void sum_doesNotChangeTheArray() throws InterruptedException {
        int[] a = {4, 5, 6};
        ChunkWork.sum(a, 2);
        assertTrue(java.util.Arrays.equals(new int[]{4, 5, 6}, a));
    }
}
