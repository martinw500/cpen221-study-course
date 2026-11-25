package practice.threads;

/**
 * Sum {@code arr[lo .. hi)} with fork-join.
 *
 * <p>The client calls {@link #sum(int[])}, which calls {@code run} on the root
 * rather than {@code start}. You fill in {@link #run()} only.
 *
 * <p>The range is half-open. When {@code hi - lo} is below {@link #CUTOFF}, add
 * the elements in range into {@code ans} on this thread. Otherwise split into
 * two contiguous ranges that cover every index once, call {@code start} on the
 * left half, call {@code run} on the right half so it stays on this thread,
 * {@code join} the left, then set {@code ans} to the sum of the two halves.
 * {@code join} throws {@code InterruptedException}. Catch it, restore the
 * interrupt flag with {@code Thread.currentThread().interrupt()}, and stop.
 */
public class ArraySum extends Thread {
    public static final int CUTOFF = 4;

    private final int[] arr;
    private final int lo;
    private final int hi;
    private long ans;

    public ArraySum(int[] arr, int lo, int hi) {
        this.arr = arr;
        this.lo = lo;
        this.hi = hi;
    }

    public long result() {
        return ans;
    }

    /** Sum every element. {@code arr} is non-null. */
    public static long sum(int[] arr) {
        ArraySum root = new ArraySum(arr, 0, arr.length);
        root.run();
        return root.ans;
    }

    @Override
    public void run() {
        ans = 0;
    }
}
