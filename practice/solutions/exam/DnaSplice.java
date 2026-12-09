package practice.exam;

/**
 * A DNA strand that can be cut and spliced. From Lab 3.
 *
 * <p>Nucleotides are the characters A, C, G, T. Everything else is junk. A strand is
 * immutable, and it always has a non-zero multiple of three nucleotides. A <b>site</b>
 * is a String of one or more codons with no junk: its length is a non-zero multiple of 3
 * and every character is A, C, G or T.
 *
 * <p>The constructor, {@code sequence()} and {@code withoutJunk()} are finished. You write
 * {@code occurrences} and {@code cutAndSplice}.
 */
public final class DnaSplice {
    private final String sequence;

    /**
     * @param sequence the strand, junk allowed
     * @throws IllegalArgumentException if sequence is null, or if its number of
     *         nucleotides is zero or not a multiple of three
     */
    public DnaSplice(String sequence) {
        if (sequence == null) {
            throw new IllegalArgumentException("sequence is null");
        }
        int count = 0;
        for (char c : sequence.toCharArray()) {
            if ("ACGT".indexOf(c) >= 0) {
                count++;
            }
        }
        if (count == 0 || count % 3 != 0) {
            throw new IllegalArgumentException("need a multiple of 3 nucleotides: " + sequence);
        }
        this.sequence = sequence;
    }

    private static void checkSite(String site) {
        if (site == null || site.isEmpty() || site.length() % 3 != 0) {
            throw new IllegalArgumentException("not a site: " + site);
        }
        for (char c : site.toCharArray()) {
            if ("ACGT".indexOf(c) < 0) {
                throw new IllegalArgumentException("not a site: " + site);
            }
        }
    }

    /** Returns the strand as it was given, junk included. */
    public String sequence() {
        return sequence;
    }

    /** Returns the strand with all junk removed. */
    public String withoutJunk() {
        StringBuilder sb = new StringBuilder();
        for (char c : sequence.toCharArray()) {
            if ("ACGT".indexOf(c) >= 0) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * How many times an enzyme occurs.
     *
     * <p>Look for the enzyme in {@code withoutJunk()}, from left to right. A match may
     * start at any index, not only at the start of a codon: "ATC" occurs once in
     * "AATCGGGAT". After a match, carry on after its last character, so matches never
     * overlap. "AAA" occurs twice
     * in "AAAAAA" and three times in "AAAAAAAAA".
     *
     * @param enzyme a site
     * @return the number of non-overlapping occurrences of enzyme in the strand without junk
     * @throws IllegalArgumentException if enzyme is not a site
     */
    public int occurrences(String enzyme) {
        checkSite(enzyme);
        String clean = withoutJunk();
        int count = 0;
        int i = 0;
        while (i < clean.length()) {
            if (clean.startsWith(enzyme, i)) {
                count++;
                i += enzyme.length();
            } else {
                i++;
            }
        }
        return count;
    }

    /**
     * Cuts the strand at every occurrence of an enzyme and splices in another site.
     *
     * <p>Work on {@code withoutJunk()}. Find the occurrences of {@code enzyme} as in
     * {@link #occurrences}. At each occurrence, cut the enzyme after its first
     * {@code position} characters, and put {@code splicee} in the gap. The result has no
     * junk. If the enzyme does not occur, the result is just the strand without junk.
     * This strand is not changed.
     *
     * <p>Examples:
     * <ul>
     *   <li>"ATCGGGAXTT", enzyme "GGGATT", position 3, splicee "CCATCT" gives
     *       "ATCGGGCCATCTATT";</li>
     *   <li>"ATACTC", enzyme "CCC", position 2, splicee "CCATCT" gives "ATACTC";</li>
     *   <li>"ATCGGGAXTT", enzyme "ATC", position 1, splicee "CCATCT" gives
     *       "ACCATCTTCGGGATT".</li>
     * </ul>
     *
     * @param enzyme a site
     * @param position where to cut inside the enzyme, from 0 (before it) to
     *        enzyme.length() (after it)
     * @param splicee a site
     * @return a new strand
     * @throws IllegalArgumentException if enzyme or splicee is not a site, or if position
     *         is outside [0, enzyme.length()]
     */
    public DnaSplice cutAndSplice(String enzyme, int position, String splicee) {
        checkSite(enzyme);
        checkSite(splicee);
        if (position < 0 || position > enzyme.length()) {
            throw new IllegalArgumentException("position out of range: " + position);
        }
        String clean = withoutJunk();
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < clean.length()) {
            if (clean.startsWith(enzyme, i)) {
                out.append(enzyme, 0, position).append(splicee).append(enzyme.substring(position));
                i += enzyme.length();
            } else {
                out.append(clean.charAt(i));
                i++;
            }
        }
        return new DnaSplice(out.toString());
    }
}
