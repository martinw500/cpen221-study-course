package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class DnaSpliceGradeTest {
    private static String splice(String strand, String enzyme, int pos, String splicee) {
        return new DnaSplice(strand).cutAndSplice(enzyme, pos, splicee).sequence();
    }

    // ---- occurrences
    @Test
    void occurrencesNone() {
        assertEquals(0, new DnaSplice("ATACTC").occurrences("CCC"));
    }

    @Test
    void occurrencesSeveral() {
        assertEquals(2, new DnaSplice("ATCGGGATC").occurrences("ATC"));
    }

    @Test
    void occurrencesDoNotOverlap() {
        assertEquals(2, new DnaSplice("AAAAAA").occurrences("AAA"));
        assertEquals(3, new DnaSplice("AAAAAAAAA").occurrences("AAA"));
        assertEquals(1, new DnaSplice("AAAAAAA-AA").occurrences("AAAAAA"), "6 A's fit once in 9 A's");
    }

    @Test
    void occurrencesMatchAcrossJunkAndNotCodonAligned() {
        assertEquals(1, new DnaSplice("ATCGGGAXTT").occurrences("GGGATT"));
        assertEquals(1, new DnaSplice("AATCGGGAT").occurrences("ATC"), "the match does not start on a codon edge");
    }

    @Test
    void occurrencesBadEnzymeThrows() {
        DnaSplice d = new DnaSplice("ATCGGG");
        assertThrows(IllegalArgumentException.class, () -> d.occurrences(null));
        assertThrows(IllegalArgumentException.class, () -> d.occurrences(""));
        assertThrows(IllegalArgumentException.class, () -> d.occurrences("AT"));
        assertThrows(IllegalArgumentException.class, () -> d.occurrences("AXC"));
        assertThrows(IllegalArgumentException.class, () -> d.occurrences("atc"));
    }

    // ---- cutAndSplice
    @Test
    void labExamples() {
        assertEquals("ATCGGGCCATCTATT", splice("ATCGGGAXTT", "GGGATT", 3, "CCATCT"));
        assertEquals("ATACTC", splice("ATACTC", "CCC", 2, "CCATCT"));
        assertEquals("ACCATCTTCGGGATT", splice("ATCGGGAXTT", "ATC", 1, "CCATCT"));
    }

    @Test
    void absentEnzymeStillRemovesJunk() {
        assertEquals("ATACTC", splice("AT-AC!TC", "CCC", 0, "GGG"));
    }

    @Test
    void positionZeroPutsSpliceeBeforeTheEnzyme() {
        assertEquals("GGGATCTTT", splice("ATCTTT", "ATC", 0, "GGG"));
    }

    @Test
    void positionAtEndPutsSpliceeAfterTheEnzyme() {
        assertEquals("ATCGGGTTT", splice("ATCTTT", "ATC", 3, "GGG"));
    }

    @Test
    void everyOccurrenceIsSpliced() {
        assertEquals("AGGGTCGGAGGGTCT", splice("ATCGGATCT", "ATC", 1, "GGG"));
    }

    @Test
    void matchesDoNotOverlap() {
        assertEquals("AAAGGGAAAAAA", splice("AAAAAAAAA", "AAAAAA", 3, "GGG"));
    }

    @Test
    void strandIsNotChanged() {
        DnaSplice d = new DnaSplice("AT-CGGGATT");
        DnaSplice r = d.cutAndSplice("GGG", 1, "CCC");
        assertNotSame(d, r);
        assertEquals("AT-CGGGATT", d.sequence(), "the original strand keeps its junk and its sequence");
    }

    @Test
    void badArgumentsThrow() {
        DnaSplice d = new DnaSplice("ATCGGGATT");
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GG", 1, "CCC"), "enzyme not a site");
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GGG", 1, "CC"), "splicee not a site");
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GGG", 1, ""), "empty splicee");
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice(null, 1, "CCC"));
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GGG", 1, null));
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GGG", -1, "CCC"), "position < 0");
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GGG", 4, "CCC"), "position > enzyme length");
        assertThrows(IllegalArgumentException.class, () -> d.cutAndSplice("GXG", 1, "CCC"), "junk in enzyme");
    }
}
