package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class DNASmokeTest {
    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new DNA(null),
                "null must throw IllegalArgumentException (not NullPointerException)");
    }

    @Test
    void constructorRejectsWrongNucleotideCount() {
        assertThrows(IllegalArgumentException.class, () -> new DNA("ACGT"),
                "\"ACGT\" has 4 nucleotides, not a multiple of 3");
    }

    @Test
    void constructorKeepsJunk() {
        assertEquals("ACGT-!BAG", new DNA("ACGT-!BAG").sequence(), "junk stays in the sequence");
    }

    @Test
    void nucleotideCountCountsLetters() {
        assertEquals(3, new DNA("ATCGAA").nucleotideCount('A'));
        assertEquals(0, new DNA("ATCGAA").nucleotideCount('X'));
    }

    @Test
    void codonSetSplitsIntoThrees() {
        assertEquals(Set.of("ATC", "GAA"), new DNA("ATCGAA").codonSet());
    }

    @Test
    void totalMassOfASmallSequence() {
        assertEquals(792.7, new DNA("ATCGAA").totalMass(), 1e-9,
                "3 * 135.128 + 111.103 + 151.128 + 125.107 = 792.722, rounded to one digit");
    }

    @Test
    void aShortSequenceIsNotAProtein() {
        assertEquals(false, new DNA("ATGCCCTAA").isProtein(), "only 3 codons: you need at least five");
    }

    @Test
    void mutateCodonReplacesAndCleans() {
        DNA d = new DNA("AT-CGA!A");
        d.mutateCodon("ATC", "GGG");
        assertEquals("GGGGAA", d.sequence());
    }
}
