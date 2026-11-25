package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class InventoryGradeTest {
    @Test
    void allArgumentChecks() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.restock(null, 1));
        assertThrows(IllegalArgumentException.class, () -> inv.restock("a", -1));
        assertThrows(IllegalArgumentException.class, () -> inv.reserve("a", 0));
        assertThrows(IllegalArgumentException.class, () -> inv.reserve("a", -3));
    }

    @Test
    void reserveExactlyAll() {
        Inventory inv = new Inventory();
        inv.restock("a", 4);
        inv.restock("a", 1);
        assertTrue(inv.reserve("a", 5));
        assertEquals(0, inv.available("a"));
        assertEquals(false, inv.reserve("a", 1));
    }

    @Test
    void itemsAreSeparate() {
        Inventory inv = new Inventory();
        inv.restock("a", 3);
        inv.restock("b", 7);
        assertTrue(inv.reserve("b", 7));
        assertEquals(3, inv.available("a"));
        assertEquals(0, inv.available("b"));
    }

    private static void runAll(List<Thread> threads) throws InterruptedException {
        for (Thread t : threads) {
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
    }

    @Test
    void neverOversellsUnderManyThreads() throws InterruptedException {
        for (int trial = 0; trial < 20; trial++) {
            Inventory inv = new Inventory();
            inv.restock("pen", 10_000);
            AtomicInteger sold = new AtomicInteger();
            List<Thread> threads = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                threads.add(new Thread(() -> {
                    for (int i = 0; i < 2_000; i++) {
                        if (inv.reserve("pen", 1)) {
                            sold.incrementAndGet();
                        }
                    }
                }));
            }
            runAll(threads);
            assertEquals(10_000, sold.get(), "trial " + trial + ": 16000 tries on 10000 pens must sell "
                    + "exactly 10000. The check and the update in reserve must happen under one lock");
            assertEquals(0, inv.available("pen"), "trial " + trial);
        }
    }

    @Test
    void concurrentRestocksAreNotLost() throws InterruptedException {
        for (int trial = 0; trial < 20; trial++) {
            Inventory inv = new Inventory();
            List<Thread> threads = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                threads.add(new Thread(() -> {
                    for (int i = 0; i < 2_000; i++) {
                        inv.restock("cup", 1);
                    }
                }));
            }
            runAll(threads);
            assertEquals(16_000, inv.available("cup"), "trial " + trial + ": a restock was lost");
        }
    }
}
