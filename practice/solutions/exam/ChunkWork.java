package practice.exam;

import java.util.function.IntPredicate;

/**
 * Splits work on an array across a fixed number of threads, one chunk each.
 *
 * <p>To split {@code length} elements into {@code n} chunks, chunk {@code i} (for
 * {@code 0 <= i < n}) is the range {@code [chunkStart(length, n, i), chunkStart(length, n, i + 1))}.
 * Example: 10 elements in 3 chunks gives [0, 3), [3, 6) and [6, 10).
 *
 * <p>Rules for {@link #countMatching} and {@link #sum}:
 * <ul>
 *   <li>Create exactly {@code nThreads} new {@code Thread}s. Thread {@code i} works on chunk
 *       {@code i} and on nothing else. The calling thread does not work on any chunk.</li>
 *   <li>Each thread stores its own result in its own slot of an array ({@code results[i]}).
 *       No two threads write to the same variable: no shared counter.</li>
 *   <li>Start every thread before you join any of them, so that they all run at the same
 *       time. After joining all of them, combine the slots on the calling thread.</li>
 * </ul>
 * The grading tests check the first and third rules on {@link #countMatching} by recording
 * which thread tests each element. A lambda may only use local variables that never change,
 * so copy a loop variable first ({@code int k = i;}) and use the copy inside the lambda.
 */
public final class ChunkWork {
    private ChunkWork() { }

    /**
     * TODO 1. The first index of chunk {@code i} when {@code length} elements are split into
     * {@code n} chunks: {@code i * length / n}, rounded down. Careful: {@code i * length} can
     * be larger than the biggest {@code int}. Examples: chunkStart(10, 3, 1) is 3,
     * chunkStart(10, 3, 3) is 10, and chunkStart(2_000_000_000, 4, 3) is 1_500_000_000.
     *
     * @param length &gt;= 0
     * @param n      &gt;= 1
     * @param i      0 &lt;= i &lt;= n
     */
    public static int chunkStart(int length, int n, int i) {
        return (int) ((long) i * length / n);
    }

    /**
     * TODO 2. The number of elements {@code v} of {@code arr} for which {@code test.test(v)}
     * is true, computed by {@code nThreads} threads as described above. Calls
     * {@code test.test} exactly once for each element. Example: for {1, 4, 6, 7, 10}, the
     * test {@code v -> v % 2 == 0} and 2 threads, the answer is 3.
     *
     * @param arr      not null; not changed
     * @param test     not null; safe to call from several threads at once
     * @param nThreads &gt;= 1
     */
    public static int countMatching(int[] arr, IntPredicate test, int nThreads)
            throws InterruptedException {
        int[] results = new int[nThreads];
        Thread[] threads = new Thread[nThreads];
        for (int i = 0; i < nThreads; i++) {
            int k = i;
            int lo = chunkStart(arr.length, nThreads, k);
            int hi = chunkStart(arr.length, nThreads, k + 1);
            threads[k] = new Thread(() -> {
                int count = 0;
                for (int j = lo; j < hi; j++) {
                    if (test.test(arr[j])) {
                        count++;
                    }
                }
                results[k] = count;
            });
            threads[k].start();
        }
        int total = 0;
        for (int i = 0; i < nThreads; i++) {
            threads[i].join();
            total += results[i];
        }
        return total;
    }

    /**
     * TODO 3. The sum of the elements of {@code arr}, as a {@code long}, computed by
     * {@code nThreads} threads as described above. 0 for an empty array. Example:
     * sum({1, 2, 3, 4, 5}, 2) is 15.
     *
     * @param arr      not null; not changed
     * @param nThreads &gt;= 1
     */
    public static long sum(int[] arr, int nThreads) throws InterruptedException {
        long[] results = new long[nThreads];
        Thread[] threads = new Thread[nThreads];
        for (int i = 0; i < nThreads; i++) {
            int k = i;
            int lo = chunkStart(arr.length, nThreads, k);
            int hi = chunkStart(arr.length, nThreads, k + 1);
            threads[k] = new Thread(() -> {
                long s = 0;
                for (int j = lo; j < hi; j++) {
                    s += arr[j];
                }
                results[k] = s;
            });
            threads[k].start();
        }
        long total = 0;
        for (int i = 0; i < nThreads; i++) {
            threads[i].join();
            total += results[i];
        }
        return total;
    }
}
