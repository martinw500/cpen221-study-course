package practice.exam.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Quick tests: the examples from the javadoc, one test per method. */
@Tag("smoke")
class OrdersSmokeTest {
    static final List<Order> ORDERS = List.of(
            new Order("o1", "Mia", "pen", 10, 2),
            new Order("o2", "Sam", "book", 1, 30),
            new Order("o3", "Mia", "book", 2, 30),
            new Order("o4", "Ava", "pen", 5, 2),
            new Order("o5", "Sam", "mug", 3, 10),
            new Order("o6", "Ava", "book", 1, 30));

    @Test
    void method1_idsFor() {
        assertEquals(List.of("o1", "o3"), Orders.idsFor(ORDERS, "Mia"));
    }

    @Test
    void method2_revenue() {
        assertEquals(120, Orders.revenue(ORDERS, "book"));
    }

    @Test
    void method3_customersOf() {
        assertEquals(List.of("Ava", "Mia", "Sam"), Orders.customersOf(ORDERS, "book"));
    }

    @Test
    void method4_largestOrder() {
        assertEquals(Optional.of("o3"), Orders.largestOrder(ORDERS));
    }

    @Test
    void method5_unitsPerItem() {
        assertEquals(Map.of("pen", 15, "book", 4, "mug", 3), Orders.unitsPerItem(ORDERS));
    }

    @Test
    void method6_topCustomers() {
        assertEquals(List.of("Mia", "Sam"), Orders.topCustomers(ORDERS, 2));
    }
}
