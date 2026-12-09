package practice.exam;

/**
 * An immutable polynomial with int coefficients, such as 3x^2 - x + 5.
 *
 * <p>Write the rep invariant and abstraction function above the field, make the constructor
 * establish the rep invariant, and call {@code checkRep()} at the end of the constructor and
 * of every method that builds a Polynomial. Do not change any signature or the field.
 *
 * <p>Rules the tests enforce:
 * <ul>
 *   <li>The rep is kept normalized: no trailing zero coefficients except that the zero
 *       polynomial is the single coefficient 0. So {1, 2, 0, 0} and {1, 2} are the same
 *       polynomial.
 *   <li>Nothing a client holds can change a Polynomial: not the array passed to the
 *       constructor, and not any array a method returns.
 * </ul>
 */
public final class Polynomial {
    // TODO 1: write the rep invariant and the abstraction function here.
    private final int[] coeffs;

    /**
     * @param coefficients coefficients from the constant term up: {5, -1, 3} is 5 - x + 3x^2
     * @throws IllegalArgumentException if coefficients is null or empty
     */
    public Polynomial(int[] coefficients) {
        // TODO 2
        this.coeffs = new int[] {0};
    }

    /** Throws IllegalStateException if the rep invariant is false. */
    private void checkRep() {
        // TODO 3
    }

    /** The degree: the highest power with a non-zero coefficient. The zero polynomial has degree 0. */
    public int degree() {
        // TODO 4
        return -1;
    }

    /**
     * The coefficient of x^i, which is 0 when i is above the degree.
     *
     * @throws IllegalArgumentException if i is negative
     */
    public int coefficient(int i) {
        // TODO 5
        return -1;
    }

    /** The coefficients from the constant term up, with no trailing zeros ({0} for zero). A new array each call. */
    public int[] coefficients() {
        // TODO 6
        return null;
    }

    /** Is this the zero polynomial? */
    public boolean isZero() {
        // TODO 7
        return false;
    }

    /** The sum of this and other. {1, 2} plus {1, -2} is the zero polynomial. */
    public Polynomial plus(Polynomial other) {
        // TODO 8
        return null;
    }

    /** The product of this and other. (1 + x) times (1 - x) is 1 - x^2. */
    public Polynomial times(Polynomial other) {
        // TODO 9
        return null;
    }

    /**
     * The value at x. at(2) of 5 - x + 3x^2 is 15. Compute in long, not int: x^4 at x = 1000
     * is 10^12, which does not fit in an int. Results that do not fit in a long are not tested.
     */
    public long at(int x) {
        // TODO 10
        return -1;
    }

    /**
     * Highest power first, terms joined by " + " or " - ", zero terms skipped. A coefficient
     * of 1 or -1 is written without the 1, except for the constant term. Powers: "x^2", "x",
     * and nothing for the constant. The zero polynomial is "0".
     * Examples: "3x^2 - x + 5", "x^3 - 1", "-2x", "0", "-x^2 + x".
     * A negative leading coefficient is written with a leading minus: "-x^2 + x".
     */
    @Override
    public String toString() {
        // TODO 11
        return "";
    }
}
