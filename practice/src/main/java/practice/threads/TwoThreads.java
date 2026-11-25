package practice.threads;

/**
 * Sum an array using two threads by hand: one for each half.
 *
 * <p>Make a {@code long[] parts = new long[2]}. Create two {@code Thread}s from
 * lambdas: the first adds arr[0 .. mid) into parts[0], the second adds
 * arr[mid .. length) into parts[1]. Start both, join both, then return
 * parts[0] + parts[1].
 *
 * <p>{@code join} throws the checked {@code InterruptedException}. This method
 * declares it, so you do not need a try/catch here.
 */
public final class TwoThreads {
    private TwoThreads() { }

    public static long sum(int[] arr) throws InterruptedException {
        throw new UnsupportedOperationException("TODO");
    }
}
