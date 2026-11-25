package practice.specs;

/**
 * Postage for a letter. You do not implement this. You write tests for it in
 * src/test/java/practice/specs/PostageTest.java, from this spec alone.
 */
public interface Postage {
    /**
     * The price to mail a letter, in cents.
     *
     * <pre>
     *   1 to 30 g     100 cents
     *   31 to 50 g    150 cents
     *   51 to 500 g   150 cents, plus 10 cents for every 50 g, or part of 50 g,
     *                 above 50 g. For example, 100 g costs 160 and 150 g costs 170.
     * </pre>
     *
     * @param grams the weight of the letter
     * @return the price in cents
     * @throws IllegalArgumentException if grams &lt; 1 or grams &gt; 500
     */
    int cost(int grams);
}
