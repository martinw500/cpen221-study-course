package practice.exam.orders;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Six reports on a shop's orders.
 *
 * <p>Rules (as on the quiz): solve every method with lambdas and streams only, with no
 * loops and no local variables. Each method can be written as a single return statement,
 * which you may break across lines. Do not change anything outside the six method bodies.
 * The grading tests include one that reads this file and fails if it finds the keyword
 * {@code for}, {@code while} or {@code do}, or a call to {@code forEach}, outside comments.
 *
 * <p>Every example below uses this list (the total of each order is on the right):
 * <pre>
 * List&lt;Order&gt; orders = List.of(
 *     new Order("o1", "Mia", "pen", 10, 2),     // 20
 *     new Order("o2", "Sam", "book", 1, 30),    // 30
 *     new Order("o3", "Mia", "book", 2, 30),    // 60
 *     new Order("o4", "Ava", "pen", 5, 2),      // 10
 *     new Order("o5", "Sam", "mug", 3, 10),     // 30
 *     new Order("o6", "Ava", "book", 1, 30));   // 30
 * </pre>
 *
 * <p>In every method, {@code orders} is not null and has no null elements, and no argument
 * is null. No method may change {@code orders}.
 */
public final class Orders {
    private Orders() { }

    /**
     * Method 1. The ids of the orders placed by {@code customer}, in list order.
     * Example: idsFor(orders, "Mia") is [o1, o3].
     */
    public static List<String> idsFor(List<Order> orders, String customer) {
        return orders.stream()
                .filter(o -> o.customer().equals(customer))
                .map(Order::id)
                .collect(Collectors.toList());
    }

    /**
     * Method 2. The money taken for {@code item}: the sum of total() over the orders for
     * that item; 0 if there are none. Example: revenue(orders, "book") is 120 (30 + 60 + 30).
     */
    public static int revenue(List<Order> orders, String item) {
        return orders.stream()
                .filter(o -> o.item().equals(item))
                .mapToInt(Order::total)
                .sum();
    }

    /**
     * Method 3. The customers who ordered {@code item}, each name once, in alphabetical
     * order. Example: customersOf(orders, "book") is [Ava, Mia, Sam].
     */
    public static List<String> customersOf(List<Order> orders, String item) {
        return orders.stream()
                .filter(o -> o.item().equals(item))
                .map(Order::customer)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Method 4. The id of the order with the largest total. If several orders share the
     * largest total, the one that comes first in the list. An empty Optional if there are
     * no orders. Example: largestOrder(orders) is Optional[o3].
     */
    public static Optional<String> largestOrder(List<Order> orders) {
        return orders.stream()
                .reduce((a, b) -> b.total() > a.total() ? b : a)
                .map(Order::id);
    }

    /**
     * Method 5. For each item that was ordered, the total number of units ordered (the sum
     * of the quantities). An item nobody ordered is not a key. Example: unitsPerItem(orders)
     * is {pen=15, book=4, mug=3} (in any order).
     */
    public static Map<String, Integer> unitsPerItem(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::item, Collectors.summingInt(Order::quantity)));
    }

    /**
     * Method 6. The names of the {@code n} customers who spent the most (the sum of the
     * totals of their orders), biggest spender first. Customers who spent the same amount:
     * alphabetical order. If there are fewer than {@code n} customers, all of them.
     * Example: Mia spent 80, Sam 60 and Ava 40, so topCustomers(orders, 2) is [Mia, Sam].
     *
     * @param n &gt;= 0
     */
    public static List<String> topCustomers(List<Order> orders, int n) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::customer, Collectors.summingInt(Order::total)))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
