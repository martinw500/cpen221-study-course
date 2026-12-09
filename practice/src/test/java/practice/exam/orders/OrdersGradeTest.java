package practice.exam.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Grading tests: each method has its own tests, so one broken method does not fail the others. */
@Tag("grade")
class OrdersGradeTest {
    static final List<Order> ORDERS = OrdersSmokeTest.ORDERS;
    static final List<Order> NONE = List.of();

    static Order o(String id, String customer, String item, int quantity, int unitPrice) {
        return new Order(id, customer, item, quantity, unitPrice);
    }

    // ---- the rule: no loops ----

    @Test
    void rule_noLoops() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/exam/orders/Orders.java"))
                .replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'", " ");
        Matcher m = Pattern.compile("\\b(for|while|do)\\b|\\bforEach(Ordered)?\\s*\\(").matcher(src);
        boolean found = m.find();
        assertFalse(found, () -> "Orders.java uses a loop (" + m.group() + "): solve every method with a stream");
    }

    // ---- Method 1: idsFor ----

    @Test
    void method1_example() {
        assertEquals(List.of("o1", "o3"), Orders.idsFor(ORDERS, "Mia"));
        assertEquals(List.of("o2", "o5"), Orders.idsFor(ORDERS, "Sam"));
    }

    @Test
    void method1_noneOrEmpty() {
        assertEquals(List.of(), Orders.idsFor(ORDERS, "Zoe"));
        assertEquals(List.of(), Orders.idsFor(NONE, "Mia"));
    }

    // ---- Method 2: revenue ----

    @Test
    void method2_example() {
        assertEquals(120, Orders.revenue(ORDERS, "book"));
        assertEquals(30, Orders.revenue(ORDERS, "pen"));
    }

    @Test
    void method2_usesQuantityTimesPrice() {
        assertEquals(21, Orders.revenue(List.of(o("a", "X", "cup", 3, 7)), "cup"));
    }

    @Test
    void method2_noneOrEmpty() {
        assertEquals(0, Orders.revenue(ORDERS, "lamp"));
        assertEquals(0, Orders.revenue(NONE, "book"));
    }

    // ---- Method 3: customersOf ----

    @Test
    void method3_example() {
        assertEquals(List.of("Ava", "Mia", "Sam"), Orders.customersOf(ORDERS, "book"));
        assertEquals(List.of("Ava", "Mia"), Orders.customersOf(ORDERS, "pen"));
    }

    @Test
    void method3_eachNameOnce() {
        List<Order> list = List.of(o("1", "Zed", "cup", 1, 1), o("2", "Amy", "cup", 1, 1), o("3", "Zed", "cup", 1, 1));
        assertEquals(List.of("Amy", "Zed"), Orders.customersOf(list, "cup"));
    }

    @Test
    void method3_noneOrEmpty() {
        assertEquals(List.of(), Orders.customersOf(ORDERS, "lamp"));
        assertEquals(List.of(), Orders.customersOf(NONE, "book"));
    }

    // ---- Method 4: largestOrder ----

    @Test
    void method4_example() {
        assertEquals(Optional.of("o3"), Orders.largestOrder(ORDERS));
    }

    @Test
    void method4_byTotalNotQuantityOrPrice() {
        List<Order> list = List.of(o("many", "X", "pen", 100, 1), o("dear", "X", "ring", 1, 90), o("both", "X", "cup", 20, 6));
        assertEquals(Optional.of("both"), Orders.largestOrder(list));
    }

    @Test
    void method4_tieGoesToTheEarlierOrder() {
        // o2, o5 and o6 all total 30; without o3 the largest total is 30
        List<Order> noO3 = List.of(ORDERS.get(0), ORDERS.get(1), ORDERS.get(3), ORDERS.get(4), ORDERS.get(5));
        assertEquals(Optional.of("o2"), Orders.largestOrder(noO3));
    }

    @Test
    void method4_empty() {
        assertEquals(Optional.empty(), Orders.largestOrder(NONE));
    }

    // ---- Method 5: unitsPerItem ----

    @Test
    void method5_example() {
        assertEquals(Map.of("pen", 15, "book", 4, "mug", 3), Orders.unitsPerItem(ORDERS));
    }

    @Test
    void method5_quantitiesNotOrderCounts() {
        assertEquals(Map.of("cup", 7), Orders.unitsPerItem(List.of(o("1", "A", "cup", 3, 1), o("2", "B", "cup", 4, 1))));
    }

    @Test
    void method5_empty() {
        assertEquals(Map.of(), Orders.unitsPerItem(NONE));
    }

    // ---- Method 6: topCustomers ----

    @Test
    void method6_example() {
        assertEquals(List.of("Mia", "Sam"), Orders.topCustomers(ORDERS, 2));
        assertEquals(List.of("Mia"), Orders.topCustomers(ORDERS, 1));
    }

    @Test
    void method6_fewerThanN() {
        assertEquals(List.of("Mia", "Sam", "Ava"), Orders.topCustomers(ORDERS, 10));
        assertEquals(List.of(), Orders.topCustomers(NONE, 3));
    }

    @Test
    void method6_zero() {
        assertEquals(List.of(), Orders.topCustomers(ORDERS, 0));
    }

    @Test
    void method6_tiesAlphabetical() {
        List<Order> list = List.of(o("1", "Zoe", "pen", 1, 50), o("2", "Bo", "pen", 1, 50), o("3", "Cy", "pen", 1, 70),
                o("4", "Al", "pen", 1, 10), o("5", "Al", "pen", 1, 40));
        assertEquals(List.of("Cy", "Al", "Bo", "Zoe"), Orders.topCustomers(list, 4));
    }

    @Test
    void method6_sumsEveryOrderOfACustomer() {
        // Ava has two cheap orders that beat Ben's one bigger order
        List<Order> list = List.of(o("1", "Ben", "pen", 1, 50), o("2", "Ava", "pen", 1, 30), o("3", "Ava", "cup", 1, 30));
        assertEquals(List.of("Ava", "Ben"), Orders.topCustomers(list, 2));
    }

    @Test
    void method6_doesNotChangeTheList() {
        List<Order> list = new ArrayList<>(ORDERS);
        Orders.topCustomers(list, 3);
        Orders.largestOrder(list);
        assertEquals(ORDERS, list);
    }
}
