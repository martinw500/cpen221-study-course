package practice.adts;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class PantryGradeTest {
    @Test
    void legalRepsPass() {
        assertDoesNotThrow(() -> new Pantry(List.of("eggs", "milk"), List.of(1, 4)).checkRep());
        assertDoesNotThrow(() -> new Pantry(List.of("eggs"), List.of(2)).checkRep());
    }

    @Test
    void brokenRepsThrowIllegalState() {
        assertThrows(IllegalStateException.class,
                () -> new Pantry(List.of("milk", "eggs"), List.of(4, 1)).checkRep(),
                "names must be strictly increasing. This rep is the same map, and it is still illegal");
        assertThrows(IllegalStateException.class,
                () -> new Pantry(List.of("eggs", "eggs"), List.of(1, 2)).checkRep(),
                "a duplicate name is two counts for one item. The RI forbids it");
        assertThrows(IllegalStateException.class,
                () -> new Pantry(List.of("eggs"), List.of(0)).checkRep(),
                "qty must be > 0. Zero is how count() reports an absent item, not a stored one");
        assertThrows(IllegalStateException.class,
                () -> new Pantry(List.of("eggs"), List.of(1, 2)).checkRep(),
                "the lists are parallel, so the lengths have to match");
        assertThrows(IllegalStateException.class,
                () -> new Pantry(Arrays.asList("eggs", null), List.of(1, 1)).checkRep(),
                "a null name is an RI failure. Check it before calling compareTo, or this throws NullPointerException instead");
    }

    @Test
    void addsKeepTheRiOnAFreshPantry() {
        Pantry pantry = new Pantry();
        pantry.add("oats", 1);
        pantry.add("apples", 2);
        pantry.add("apples", 2);
        pantry.checkRep();
        assertEquals(4, pantry.count("apples"));
        assertEquals(1, pantry.count("oats"));
        assertEquals(0, pantry.count("flour"), "count does not add a missing item to the rep");
        pantry.checkRep();
    }
}
