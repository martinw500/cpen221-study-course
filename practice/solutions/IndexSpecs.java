package practice.specs;

import java.util.NoSuchElementException;

public final class IndexSpecs {
    private IndexSpecs() { }

    /** Scan from the right. B says nothing about a missing x, so no check is needed. */
    public static int meetsB(int[] a, int x) {
        int i = a.length - 1;
        while (a[i] != x) {
            i--;
        }
        return i;
    }

    /** Scan from the left. C covers a missing x too, so it must throw. */
    public static int meetsC(int[] a, int x) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] == x) {
                return i;
            }
        }
        throw new NoSuchElementException(x + " does not occur in a");
    }

    /**
     * First match, and -1 when x is missing. A allows it: A never sees a missing x.
     * It breaks B on {7, 7} (returns 0, B wants 1). It breaks C on {1} with x = 7
     * (returns -1, C wants an exception).
     */
    public static int meetsAOnly(int[] a, int x) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] == x) {
                return i;
            }
        }
        return -1;
    }
}
