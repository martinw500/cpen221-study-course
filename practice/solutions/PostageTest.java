package practice.specs;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * One reference test plan. Partitions on grams: below 1 (throws), 1..30, 31..50,
 * 51..500, above 500 (throws). Each band is tested at both edges, and the last band
 * also in the middle of a 50 g step, where "part of 50 g" matters.
 */
abstract class PostageTest {
    abstract Postage postage();

    @Test
    void thirtyGramsIsStillTheFirstBand() {
        assertEquals(100, postage().cost(30));
    }

    @Test
    void oneGramIsTheLightestLegalLetter() {
        assertEquals(100, postage().cost(1));
    }

    @Test
    void zeroGramsThrows() {
        assertThrows(IllegalArgumentException.class, () -> postage().cost(0));
    }

    @Test
    void negativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () -> postage().cost(-20));
    }

    @Test
    void thirtyOneGramsStartsTheSecondBand() {
        assertEquals(150, postage().cost(31));
    }

    @Test
    void fiftyGramsEndsTheSecondBand() {
        assertEquals(150, postage().cost(50));
    }

    @Test
    void fiftyOneGramsPaysForAPartStep() {
        assertEquals(160, postage().cost(51));
    }

    @Test
    void partOfAStepInTheMiddleOfTheBand() {
        assertEquals(180, postage().cost(175));
    }

    @Test
    void fiveHundredGramsIsTheHeaviestLegalLetter() {
        assertEquals(240, postage().cost(500));
    }

    @Test
    void fiveHundredAndOneGramsThrows() {
        assertThrows(IllegalArgumentException.class, () -> postage().cost(501));
    }
}
