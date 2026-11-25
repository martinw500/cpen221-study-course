package practice.specs;

public final class Readings {
    private Readings() { }

    public static double average(int[] readings) {
        long sum = 0;                          // long: two big ints overflow an int sum
        for (int r : readings) {
            sum += r;
        }
        return (double) sum / readings.length; // cast first, or int / int drops the fraction
    }

    public static long sumOfSquares(int[] readings) {
        long sum = 0;
        for (int r : readings) {
            sum += (long) r * r;               // (long) r * r, not (long) (r * r)
        }
        return sum;
    }

    public static int firstPeak(int[] readings) {
        int best = 0;                          // start from a real element, not from max = 0
        for (int i = 1; i < readings.length; i++) {
            if (readings[i] > readings[best]) { // > keeps the first of a tie
                best = i;
            }
        }
        return best;
    }

    public static int countInRange(int[] readings, int lo, int hi) {
        int count = 0;
        for (int r : readings) {
            if (lo <= r && r < hi) {
                count++;
            }
        }
        return count;
    }
}
