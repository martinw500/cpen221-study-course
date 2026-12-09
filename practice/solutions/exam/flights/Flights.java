package practice.exam.flights;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Six queries over a list of flights.
 *
 * <p>Rules for this question (as on the quiz): solve every method with lambdas and streams
 * only, with no loops and no local variables. Each method can be written as a single return
 * statement, which you may break across lines. Do not change anything outside the six
 * method bodies.
 *
 * <p>The grading tests include one that reads this file and fails if it finds the keyword
 * {@code for}, {@code while} or {@code do}, or a call to {@code forEach}, outside comments.
 * On the quiz, local variables are checked by hand after the quiz.
 *
 * <p>Every example below uses this list:
 * <pre>
 * List&lt;Flight&gt; flights = List.of(
 *     new Flight("AC101", "Vancouver", "Toronto", 290, 420),
 *     new Flight("WS202", "Vancouver", "Calgary", 85, 160),
 *     new Flight("AC303", "Vancouver", "Toronto", 285, 420),
 *     new Flight("WS404", "Calgary", "Toronto", 220, 300),
 *     new Flight("AC505", "Toronto", "Montreal", 75, 160),
 *     new Flight("PD606", "Vancouver", "Toronto", 300, 390));
 * </pre>
 *
 * <p>In every method, {@code flights} is not null and has no null elements, and no
 * argument is null. No method may change {@code flights}.
 */
public final class Flights {
    private Flights() { }

    /**
     * Method 1. The codes of the flights that leave from {@code city}, in list order.
     * Example: codesFrom(flights, "Vancouver") is [AC101, WS202, AC303, PD606].
     */
    public static List<String> codesFrom(List<Flight> flights, String city) {
        return flights.stream()
                .filter(f -> f.getFrom().equals(city))
                .map(Flight::getCode)
                .collect(Collectors.toList());
    }

    /**
     * Method 2. The total minutes of all the flights that fly to {@code city}; 0 if no
     * flight flies there. Example: minutesTo(flights, "Toronto") is 1095
     * (290 + 285 + 220 + 300).
     */
    public static int minutesTo(List<Flight> flights, String city) {
        return flights.stream()
                .filter(f -> f.getTo().equals(city))
                .mapToInt(Flight::getMinutes)
                .sum();
    }

    /**
     * Method 3. The cities that at least one flight costing at most {@code maxPrice} flies
     * to, each city once, in alphabetical order. Example: destinationsUnder(flights, 300)
     * is [Calgary, Montreal, Toronto].
     */
    public static List<String> destinationsUnder(List<Flight> flights, int maxPrice) {
        return flights.stream()
                .filter(f -> f.getPrice() <= maxPrice)
                .map(Flight::getTo)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Method 4. The code of the cheapest flight that leaves from {@code from} and flies to
     * {@code to}. If several of them share the lowest price, the one that comes first in the
     * list. An empty Optional if there is no such flight. Examples:
     * cheapest(flights, "Vancouver", "Toronto") is Optional[PD606], and
     * cheapest(flights, "Vancouver", "Montreal") is Optional.empty.
     */
    public static Optional<String> cheapest(List<Flight> flights, String from, String to) {
        return flights.stream()
                .filter(f -> f.getFrom().equals(from) && f.getTo().equals(to))
                .reduce((a, b) -> b.getPrice() < a.getPrice() ? b : a)
                .map(Flight::getCode);
    }

    /**
     * Method 5. For each city that at least one flight leaves from, the number of flights
     * that leave from it. A city that no flight leaves from is not a key. Example:
     * departuresPerCity(flights) is {Vancouver=4, Calgary=1, Toronto=1} (in any order).
     */
    public static Map<String, Long> departuresPerCity(List<Flight> flights) {
        return flights.stream()
                .collect(Collectors.groupingBy(Flight::getFrom, Collectors.counting()));
    }

    /**
     * Method 6. The codes of all the flights, shortest flight first. Flights of the same
     * length: the cheaper one first. Same length and same price: in list order. Example:
     * byDuration(flights) is [AC505, WS202, WS404, AC303, AC101, PD606].
     */
    public static List<String> byDuration(List<Flight> flights) {
        return flights.stream()
                .sorted(Comparator.comparingInt(Flight::getMinutes)
                        .thenComparingInt(Flight::getPrice))
                .map(Flight::getCode)
                .collect(Collectors.toList());
    }
}
