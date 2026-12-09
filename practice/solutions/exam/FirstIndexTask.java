package practice.exam;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Finds the first place where a number appears in an array, with divide and conquer in the
 * ForkJoin framework.
 *
 * <p>A task covers the range {@code [lo, hi)} of {@code arr}: from {@code arr[lo]} up to
 * {@code arr[hi - 1]}. Its answer is the smallest index {@code i} with {@code lo <= i < hi}
 * and {@code arr[i] == x}, or -1 if {@code x} is not in that range. Indexes are indexes into
 * the whole array, not counted from {@code lo}.
 *
 * <p>Example: for {@code arr = {4, 7, 1, 7, 9}} and {@code x = 7}, the task for
 * {@code [0, 5)} answers 1, the task for {@code [2, 5)} answers 3, and the task for
 * {@code [4, 5)} answers -1.
 *
 * <p>Rules:
 * <ul>
 *   <li>A range shorter than {@link #CUTOFF} is the base case: search it with a loop.</li>
 *   <li>A longer range splits into {@code [lo, mid)} and {@code [mid, hi)} with
 *       {@code mid = (lo + hi) / 2}. Fork the left task, compute the right task on this
 *       worker, then join the left task, in that order.</li>
 *   <li>The grading tests check the answers on small and large arrays and on ranges that do
 *       not start at 0, and they read this file to check that it calls {@code fork()} and
 *       {@code join()}.</li>
 * </ul>
 * Do not change the fields, the constructor or any signature.
 */
public class FirstIndexTask extends RecursiveTask<Integer> {
    public static final int CUTOFF = 1000;

    private final int[] arr;
    private final int lo;
    private final int hi;
    private final int x;

    /**
     * A task for the range [lo, hi) of arr.
     *
     * @param arr not null
     * @param lo  0 &lt;= lo &lt;= hi
     * @param hi  hi &lt;= arr.length
     * @param x   the number to look for
     */
    public FirstIndexTask(int[] arr, int lo, int hi, int x) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
        this.x = x;
    }

    /**
     * TODO 1. The smallest index i with lo &lt;= i &lt; hi and arr[i] == x, or -1 if there
     * is none. Uses the base case and the split described above.
     */
    @Override
    protected Integer compute() {
        if (hi - lo < CUTOFF) {
            for (int i = lo; i < hi; i++) {
                if (arr[i] == x) {
                    return i;
                }
            }
            return -1;
        }
        int mid = (lo + hi) / 2;
        FirstIndexTask left = new FirstIndexTask(arr, lo, mid, x);
        FirstIndexTask right = new FirstIndexTask(arr, mid, hi, x);
        left.fork();
        int rightAns = right.compute();
        int leftAns = left.join();
        return leftAns != -1 ? leftAns : rightAns;
    }

    /**
     * TODO 2. The client. Returns the smallest index i with arr[i] == x, or -1 if x is not
     * in arr. Runs one task for the whole array in {@code ForkJoinPool.commonPool()}.
     * Example: firstIndex(new int[]{4, 7, 1, 7, 9}, 7) is 1.
     *
     * @param arr not null; may be empty
     */
    public static int firstIndex(int[] arr, int x) {
        return ForkJoinPool.commonPool().invoke(new FirstIndexTask(arr, 0, arr.length, x));
    }
}
