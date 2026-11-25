package practice.adts;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class PantrySmokeTest {
    @Test
    void emptyPantrySatisfiesTheRi() {
        assertDoesNotThrow(() -> new Pantry().checkRep(),
                "the empty creator must establish the RI. checkRep throws only when it is false");
    }

    @Test
    void addInsertsInOrderAndMergesARepeat() {
        Pantry pantry = new Pantry();
        pantry.add("milk", 2);
        pantry.add("eggs", 1);
        pantry.add("milk", 3);
        pantry.checkRep();
        assertEquals(5, pantry.count("milk"), "2 + 3. A second add merges, it does not insert milk again");
        assertEquals(1, pantry.count("eggs"));
        assertEquals(0, pantry.count("bread"), "an absent item has count 0. That is not an RI value");
    }
}
