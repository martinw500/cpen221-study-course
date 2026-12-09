package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class DNAGradeTest {
    // ---- constructor
    @Test
    void constructorAcceptsValid() {
        assertEquals("ATCGAA", new DNA("ATCGAA").sequence());
        assertEquals("ACGT-!BAG", new DNA("ACGT-!BAG").sequence());
        assertEquals("---A-C-G---", new DNA("---A-C-G---").sequence());
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new DNA(null));
    }

    @Test
    void constructorRejectsEmptyAndJunkOnly() {
        assertThrows(IllegalArgumentException.class, () -> new DNA(""), "no nucleotides");
        assertThrows(IllegalArgumentException.class, () -> new DNA("---"), "zero nucleotides");
        assertThrows(IllegalArgumentException.class, () -> new DNA("xyz"), "lower case is junk, so zero nucleotides");
    }

    @Test
    void constructorRejectsNotMultipleOfThree() {
        assertThrows(IllegalArgumentException.class, () -> new DNA("ACGT"));
        assertThrows(IllegalArgumentException.class, () -> new DNA("ATCGAxbTTz"), "7 nucleotides");
        assertThrows(IllegalArgumentException.class, () -> new DNA("AC"));
        assertThrows(IllegalArgumentException.class, () -> new DNA("acg"), "lower case letters are junk: 0 nucleotides");
    }

    // ---- nucleotideCount
    @Test
    void nucleotideCountOfEachLetter() {
        DNA d = new DNA("ATCGAA");
        assertEquals(3, d.nucleotideCount('A'));
        assertEquals(1, d.nucleotideCount('C'));
        assertEquals(1, d.nucleotideCount('G'));
        assertEquals(1, d.nucleotideCount('T'));
    }

    @Test
    void nucleotideCountOfNonNucleotideIsZero() {
        DNA d = new DNA("ACGT-!BAG");
        assertEquals(0, d.nucleotideCount('X'));
        assertEquals(0, d.nucleotideCount('-'), "junk that is in the sequence still counts as 0");
        assertEquals(0, d.nucleotideCount('B'));
        assertEquals(0, d.nucleotideCount('a'), "lower case a is not a nucleotide");
    }

    @Test
    void nucleotideCountSkipsJunkInBetween() {
        assertEquals(4, new DNA("A-A-G-A-T-C-C-A-T").nucleotideCount('A'), "junk between the letters must not stop the count");
    }

    // ---- codonSet
    @Test
    void codonSetBasic() {
        assertEquals(Set.of("ATC", "GAA"), new DNA("ATCGAA").codonSet());
        assertEquals(Set.of("AAA"), new DNA("AAAAAA").codonSet());
    }

    @Test
    void codonSetIgnoresJunk() {
        assertEquals(Set.of("ACG", "TAG"), new DNA("ACGT-!BAG").codonSet());
        assertEquals(Set.of("ACG"), new DNA("A-C-G-A-C-G").codonSet());
        assertEquals(Set.of("ACG", "TTT"), new DNA("--AC--GTT---T--").codonSet());
    }

    // ---- totalMass
    @Test
    void totalMassPlain() {
        assertEquals(792.7, new DNA("ATCGAA").totalMass(), 1e-9);
        assertEquals(405.4, new DNA("AAA").totalMass(), 1e-9, "3 * 135.128 = 405.384");
    }

    @Test
    void totalMassCountsJunkAs100() {
        assertEquals(1108.7, new DNA("ACGT-!BAG").totalMass(), 1e-9,
                "6 nucleotides 808.722 plus three junk characters at 100 each");
    }

    @Test
    void totalMassRoundsToOneDigit() {
        assertEquals(999.9, new DNA("CCCCCCCCC").totalMass(), 1e-9, "9 * 111.103 = 999.927");
        assertEquals(453.4, new DNA("GGG").totalMass(), 1e-9, "3 * 151.128 = 453.384");
    }

    // ---- isProtein
    @Test
    void isProteinTrueExample() {
        assertTrue(new DNA("ATGCCCGGGCCCTAG").isProtein());
        assertTrue(new DNA("ATGCCCGGGCCCTAA").isProtein(), "TAA is a stop codon");
        assertTrue(new DNA("ATGCCCGGGCCCTGA").isProtein(), "TGA is a stop codon");
    }

    @Test
    void isProteinNeedsStartCodon() {
        assertFalse(new DNA("TTGCCCGGGCCCTAG").isProtein());
    }

    @Test
    void isProteinNeedsStopCodon() {
        assertFalse(new DNA("ATGCCCGGGCCCTTT").isProtein());
    }

    @Test
    void isProteinNeedsFiveCodons() {
        assertFalse(new DNA("ATGCCCGGGTAG").isProtein(), "4 codons");
        assertTrue(new DNA("ATGCCCGGGGGGTAG").isProtein(), "5 codons is enough");
    }

    @Test
    void isProteinNeedsEnoughCytosineAndGuanine() {
        assertFalse(new DNA("ATGAAATTTAAATAA").isProtein(), "start, 5 codons, stop, but too few C and G");
    }

    @Test
    void isProteinIgnoresJunkWhenFindingCodons() {
        assertTrue(new DNA("A-TG-CCCGG!GCCCT-AG").isProtein(), "junk is skipped when finding the codons");
        assertTrue(new DNA("-ATGCCCGGGCCCTAA-").isProtein(), "junk at the ends is skipped too");
    }

    @Test
    void isProteinCountsJunkInTheTotalMass() {
        assertTrue(new DNA("ATGCCCGGGCCCTAG").isProtein());
        assertFalse(new DNA("ATGCCCGGGCCCTAG" + "-".repeat(40)).isProtein(),
                "40 junk characters add 4000 u to the total: C and G drop below 30%");
    }

    // ---- mutateCodon
    @Test
    void mutateReplacesEveryOccurrence() {
        DNA d = new DNA("ATCGAAATC");
        d.mutateCodon("ATC", "TTT");
        assertEquals("TTTGAATTT", d.sequence());
    }

    @Test
    void mutateRemovesJunkEvenWhenCodonAbsent() {
        DNA d = new DNA("AT-CGA!A");
        d.mutateCodon("CCC", "AAA");
        assertEquals("ATCGAA", d.sequence());
    }

    @Test
    void mutateWorksOnCodonsNotOnSubstrings() {
        DNA d = new DNA("ATCGAA");
        d.mutateCodon("TCG", "AAA");
        assertEquals("ATCGAA", d.sequence(), "TCG straddles two codons, it is not a codon of this sequence");
    }

    @Test
    void mutateIgnoresInvalidCodonsAndKeepsJunk() {
        DNA d = new DNA("AT-CGA!A");
        d.mutateCodon("AT", "GGG");
        d.mutateCodon("ATC", "GG");
        d.mutateCodon("ATC", "GGX");
        d.mutateCodon("ATC", null);
        d.mutateCodon(null, "GGG");
        d.mutateCodon("atc", "GGG");
        assertEquals("AT-CGA!A", d.sequence(), "an invalid codon means no effect at all, junk included");
    }

    @Test
    void mutateUpdatesOtherObservers() {
        DNA d = new DNA("A-TCGAA");
        d.mutateCodon("GAA", "CCC");
        assertEquals(Set.of("ATC", "CCC"), d.codonSet());
        assertEquals(0, d.nucleotideCount('-'));
        assertEquals(4, d.nucleotideCount('C'));
    }
}
