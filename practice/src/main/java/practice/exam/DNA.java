package practice.exam;

import java.util.Set;

/**
 * A DNA sequence. From PR1.4 and Lab 2.
 *
 * <p>The nucleotides are the upper case characters A, C, G and T. Any other
 * character, lower case a, c, g and t included, is <b>junk</b>. Junk stays in the sequence, but is ignored when the sequence
 * is split into codons. A <b>codon</b> is a group of three consecutive nucleotides, with
 * junk skipped. For example, "ACGT-!BAG" has two codons: "ACG" and "TAG".
 *
 * <p>Do not change any method signature.
 */
public class DNA {
    private String sequence;

    /**
     * Makes a DNA object. The sequence is stored as it is, junk and all.
     *
     * @param sequence the sequence, for example "ATCGAA" or "ACGT-!BAG"
     * @throws IllegalArgumentException if sequence is null, or if the number of
     *         nucleotides in it is zero or is not a multiple of three. "ACGT", "---"
     *         and "ATCGAxbTTz" are rejected.
     */
    public DNA(String sequence) {
        // TODO 1
        this.sequence = sequence;
    }

    /** Returns the sequence, with its junk. */
    public String sequence() {
        return sequence;
    }

    /**
     * Counts one nucleotide.
     *
     * @param c any character
     * @return how many times c occurs in the sequence, or 0 if c is not one of
     *         A, C, G, T. For "ATCGAA", nucleotideCount('A') is 3 and
     *         nucleotideCount('X') is 0.
     */
    public int nucleotideCount(char c) {
        // TODO 2
        return 0;
    }

    /**
     * The distinct codons.
     *
     * @return a set with every distinct codon of the sequence. For "ATCGAA" it is
     *         {"ATC", "GAA"}, for "AAAAAA" it is {"AAA"}, and for "ACGT-!BAG" it is
     *         {"ACG", "TAG"}.
     */
    public Set<String> codonSet() {
        // TODO 3
        return Set.of();
    }

    /**
     * The mass of the sequence in atomic mass units (u). A is 135.128, C is 111.103,
     * G is 151.128, T is 125.107, and every junk character is 100.000.
     *
     * @return the total mass, rounded to one digit after the decimal point
     *         ({@code Math.round(mass * 10.0) / 10.0}). "ATCGAA" has mass 792.7.
     */
    public double totalMass() {
        // TODO 4
        return 0;
    }

    /**
     * Is this a protein-coding gene? It is when all of these hold, ignoring junk when
     * finding the codons:
     * <ul>
     *   <li>the first codon is ATG;</li>
     *   <li>the last codon is TAA, TAG or TGA;</li>
     *   <li>there are at least five codons, counting the start and stop codons (a codon
     *       that repeats counts each time);</li>
     *   <li>the C and G nucleotides together make up at least 30% of the total mass
     *       (junk counts in the total, at 100.000 u each; use the unrounded mass).</li>
     * </ul>
     */
    public boolean isProtein() {
        // TODO 5
        return false;
    }

    /**
     * Replaces codons, and removes the junk.
     *
     * <p>A <i>valid codon</i> is a String of exactly three characters, each one of
     * A, C, G, T. If originalCodon or newCodon is not a valid codon (null counts as not
     * valid), nothing changes at all: the sequence keeps its junk. Otherwise every codon
     * of the sequence that equals originalCodon becomes newCodon, and all junk is
     * removed (even if originalCodon does not occur). The sequence is then the codons
     * joined together.
     *
     * <p>Example: "AT-CGA!A" with mutateCodon("ATC", "GGG") becomes "GGGGAA".
     */
    public void mutateCodon(String originalCodon, String newCodon) {
        // TODO 6
    }
}
