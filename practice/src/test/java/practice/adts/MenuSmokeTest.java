package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class MenuSmokeTest {
    @Test
    void dropsALaterDuplicateAndKeepsOrder() {
        Menu menu = new Menu(List.of("soup", "tea", "soup"));
        assertEquals(List.of("soup", "tea"), menu.dishes(),
                "the abstract value keeps the first soup, not a second copy");
        assertTrue(menu.contains("tea"));
        assertFalse(menu.contains("bread"));
    }

    @Test
    void withDoesNotChangeThisMenu() {
        Menu menu = new Menu(List.of("soup"));
        Menu next = menu.with("tea");
        assertEquals(List.of("soup"), menu.dishes());
        assertEquals(List.of("soup", "tea"), next.dishes());
    }
}
