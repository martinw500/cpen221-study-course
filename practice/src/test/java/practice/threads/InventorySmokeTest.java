package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class InventorySmokeTest {
    @Test
    void newItemsHaveZero() {
        assertEquals(0, new Inventory().available("pen"));
    }

    @Test
    void restockThenReserve() {
        Inventory inv = new Inventory();
        inv.restock("pen", 5);
        assertTrue(inv.reserve("pen", 3));
        assertEquals(2, inv.available("pen"));
    }

    @Test
    void notEnoughChangesNothing() {
        Inventory inv = new Inventory();
        inv.restock("pen", 2);
        assertFalse(inv.reserve("pen", 3), "only 2 available, so reserving 3 must fail");
        assertEquals(2, inv.available("pen"), "a failed reserve must not change the stock");
    }

    @Test
    void badArgumentsThrow() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.restock("pen", 0));
        assertThrows(IllegalArgumentException.class, () -> inv.reserve(null, 1));
    }
}
