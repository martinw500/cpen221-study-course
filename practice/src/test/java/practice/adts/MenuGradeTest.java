package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class MenuGradeTest {
    @Test
    void inputListAndReturnedListAreNotTheRep() {
        List<String> handedIn = new ArrayList<>();
        handedIn.add("soup");
        Menu menu = new Menu(handedIn);
        handedIn.add("tea");
        assertEquals(List.of("soup"), menu.dishes(),
                "storing the caller's list is representation exposure");
        assertThrows(UnsupportedOperationException.class, () -> menu.dishes().add("bread"),
                "returning the rep list lets a client break the no-duplicates rule");
        assertEquals(List.of("soup"), menu.dishes());
    }

    @Test
    void withAnExistingDishDoesNotAppendItAgain() {
        Menu menu = new Menu(List.of("soup", "tea"));
        Menu again = menu.with("soup");
        assertEquals(List.of("soup", "tea"), again.dishes(),
                "the spec allows returning this menu when the dish is already there");
        assertEquals(List.of("soup", "tea"), menu.dishes());
    }

    @Test
    void emptyMenu() {
        Menu menu = new Menu(List.of());
        assertEquals(List.of(), menu.dishes());
        assertEquals(List.of("soup"), menu.with("soup").dishes());
    }
}
