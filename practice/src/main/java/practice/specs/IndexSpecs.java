package practice.specs;

/**
 * Three specs for one signature, {@code int find(int[] a, int x)}:
 *
 * <pre>
 * Spec A   requires: a is not null, and x occurs in a
 *          effects:  returns some i such that a[i] == x
 *
 * Spec B   requires: a is not null, and x occurs in a
 *          effects:  returns the largest i such that a[i] == x
 *
 * Spec C   requires: a is not null
 *          effects:  returns the smallest i such that a[i] == x
 *          throws:   NoSuchElementException if x does not occur in a
 * </pre>
 *
 * Write one method for each comment below. To satisfy a spec, a method must do
 * what the spec says for every input its precondition allows. What it does on
 * other inputs does not matter for that spec.
 *
 * <p>The tests call each method on many legal inputs. For "does not satisfy",
 * they look for one input, legal for that spec, where your method breaks it.
 */
public final class IndexSpecs {
    private IndexSpecs() { }

    /** Satisfies Spec B. */
    public static int meetsB(int[] a, int x) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Satisfies Spec C. */
    public static int meetsC(int[] a, int x) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Satisfies Spec A, but does not satisfy Spec B, and does not satisfy Spec C. */
    public static int meetsAOnly(int[] a, int x) {
        throw new UnsupportedOperationException("TODO");
    }
}
