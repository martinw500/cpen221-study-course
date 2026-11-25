package practice.threads;

public final class TwoThreads {
    private TwoThreads() { }

    public static long sum(int[] arr) throws InterruptedException {
        long[] parts = new long[2];      // the array reference is effectively final; its slots can change
        int mid = arr.length / 2;
        Thread a = new Thread(() -> {
            for (int i = 0; i < mid; i++) parts[0] += arr[i];
        });
        Thread b = new Thread(() -> {
            for (int i = mid; i < arr.length; i++) parts[1] += arr[i];
        });
        a.start();
        b.start();                       // both halves now run at the same time
        a.join();
        b.join();                        // without these, parts may still be 0
        return parts[0] + parts[1];
    }
}
