package practice.threads;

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

    public static long sum(int[] arr) {
        ArraySum root = new ArraySum(arr, 0, arr.length);
        root.run();
        return root.ans;
    }

    @Override
    public void run() {
        if (hi - lo < CUTOFF) {
            long total = 0;
            for (int i = lo; i < hi; i++) {
                total += arr[i];
            }
            ans = total;
        } else {
            int mid = (lo + hi) / 2;
            ArraySum left = new ArraySum(arr, lo, mid);
            ArraySum right = new ArraySum(arr, mid, hi);
            left.start();
            right.run();
            try {
                left.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();   // restore the flag, then stop
                return;
            }
            ans = left.ans + right.ans;
        }
    }
}
