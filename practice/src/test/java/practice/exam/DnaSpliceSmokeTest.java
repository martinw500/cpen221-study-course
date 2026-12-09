package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class DnaSpliceSmokeTest {
    @Test
    void occurrencesCountsAMatch() {
        assertEquals(1, new DnaSplice("ATCGGGATT").occurrences("GGG"));
    }

    @Test
    void occurrencesIgnoresJunkInTheStrand() {
        assertEquals(1, new DnaSplice("ATCGGGAXTT").occurrences("GGGATT"),
                "the enzyme only shows up after the junk X is removed");
    }

    @Test
    void firstLabExample() {
        assertEquals("ATCGGGCCATCTATT",
                new DnaSplice("ATCGGGAXTT").cutAndSplice("GGGATT", 3, "CCATCT").sequence());
    }

    @Test
    void enzymeAbsentJustCleans() {
        assertEquals("ATACTC", new DnaSplice("ATACTC").cutAndSplice("CCC", 2, "CCATCT").sequence());
    }

    @Test
    void secondLabExample() {
        assertEquals("ACCATCTTCGGGATT",
                new DnaSplice("ATCGGGAXTT").cutAndSplice("ATC", 1, "CCATCT").sequence());
    }

    @Test
    void badSiteThrows() {
        assertThrows(IllegalArgumentException.class, () -> new DnaSplice("ATCGGG").cutAndSplice("AT", 1, "CCC"));
    }
}
