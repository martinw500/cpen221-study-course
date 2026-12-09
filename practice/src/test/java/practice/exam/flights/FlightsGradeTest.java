package practice.exam.flights;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
class FlightsGradeTest {
    static final List<Flight> FLIGHTS = FlightsSmokeTest.FLIGHTS;
    static final List<Flight> NONE = List.of();

    static Flight f(String code, String from, String to, int minutes, int price) {
        return new Flight(code, from, to, minutes, price);
    }

    // ---- the rule: no loops ----

    @Test
    void rule_noLoops() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/exam/flights/Flights.java"))
                .replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'", " ");
        Matcher m = Pattern.compile("\\b(for|while|do)\\b|\\bforEach(Ordered)?\\s*\\(").matcher(src);
        boolean found = m.find();
        assertTrue(!found, () -> "Flights.java uses a loop (" + m.group() + "): solve every method with a stream, no loops");
    }

    // ---- Method 1: codesFrom ----

    @Test
    void method1_example() {
        assertEquals(List.of("AC101", "WS202", "AC303", "PD606"), Flights.codesFrom(FLIGHTS, "Vancouver"));
        assertEquals(List.of("AC505"), Flights.codesFrom(FLIGHTS, "Toronto"));
    }

    @Test
    void method1_noMatchOrEmpty() {
        assertEquals(List.of(), Flights.codesFrom(FLIGHTS, "Montreal"));
        assertEquals(List.of(), Flights.codesFrom(NONE, "Vancouver"));
    }

    @Test
    void method1_fromNotTo() {
        // a flight that flies TO the city does not count
        assertEquals(List.of("B"), Flights.codesFrom(List.of(f("A", "X", "Y", 10, 10), f("B", "Y", "X", 10, 10)), "Y"));
    }

    // ---- Method 2: minutesTo ----

    @Test
    void method2_example() {
        assertEquals(1095, Flights.minutesTo(FLIGHTS, "Toronto"));
        assertEquals(85, Flights.minutesTo(FLIGHTS, "Calgary"));
    }

    @Test
    void method2_noMatchOrEmpty() {
        assertEquals(0, Flights.minutesTo(FLIGHTS, "Vancouver"));
        assertEquals(0, Flights.minutesTo(NONE, "Toronto"));
    }

    @Test
    void method2_repeatedValues() {
        // two flights with the same minutes both count
        assertEquals(200, Flights.minutesTo(List.of(f("A", "X", "Y", 100, 5), f("B", "Z", "Y", 100, 5)), "Y"));
    }

    // ---- Method 3: destinationsUnder ----

    @Test
    void method3_example() {
        assertEquals(List.of("Calgary", "Montreal", "Toronto"), Flights.destinationsUnder(FLIGHTS, 300));
    }

    @Test
    void method3_priceIsInclusive() {
        assertEquals(List.of("Calgary", "Montreal"), Flights.destinationsUnder(FLIGHTS, 299));
        assertEquals(List.of("Calgary", "Montreal"), Flights.destinationsUnder(FLIGHTS, 160));
        assertEquals(List.of(), Flights.destinationsUnder(FLIGHTS, 159));
    }

    @Test
    void method3_eachCityOnceSorted() {
        assertEquals(List.of("Calgary", "Montreal", "Toronto"), Flights.destinationsUnder(FLIGHTS, 1000));
        assertEquals(List.of(), Flights.destinationsUnder(NONE, 1000));
    }

    // ---- Method 4: cheapest ----

    @Test
    void method4_example() {
        assertEquals(Optional.of("PD606"), Flights.cheapest(FLIGHTS, "Vancouver", "Toronto"));
        assertEquals(Optional.of("WS404"), Flights.cheapest(FLIGHTS, "Calgary", "Toronto"));
    }

    @Test
    void method4_noSuchFlight() {
        assertEquals(Optional.empty(), Flights.cheapest(FLIGHTS, "Vancouver", "Montreal"));
        assertEquals(Optional.empty(), Flights.cheapest(FLIGHTS, "Toronto", "Vancouver"));
        assertEquals(Optional.empty(), Flights.cheapest(NONE, "Vancouver", "Toronto"));
    }

    @Test
    void method4_tieGoesToTheEarlierFlight() {
        assertEquals(Optional.of("AC101"), Flights.cheapest(FLIGHTS.subList(0, 3), "Vancouver", "Toronto"));
        List<Flight> three = List.of(f("A", "X", "Y", 50, 90), f("B", "X", "Y", 40, 80), f("C", "X", "Y", 30, 80));
        assertEquals(Optional.of("B"), Flights.cheapest(three, "X", "Y"));
    }

    @Test
    void method4_bothCitiesMustMatch() {
        List<Flight> list = List.of(f("A", "X", "Z", 50, 10), f("B", "W", "Y", 50, 20), f("C", "X", "Y", 50, 30));
        assertEquals(Optional.of("C"), Flights.cheapest(list, "X", "Y"));
    }

    // ---- Method 5: departuresPerCity ----

    @Test
    void method5_example() {
        assertEquals(Map.of("Vancouver", 4L, "Calgary", 1L, "Toronto", 1L), Flights.departuresPerCity(FLIGHTS));
    }

    @Test
    void method5_emptyHasNoKeys() {
        assertEquals(Map.of(), Flights.departuresPerCity(NONE));
    }

    @Test
    void method5_onlyDepartureCitiesAreKeys() {
        Map<String, Long> m = Flights.departuresPerCity(FLIGHTS);
        assertTrue(!m.containsKey("Montreal"), "Montreal has no departing flight, so it is not a key");
    }

    // ---- Method 6: byDuration ----

    @Test
    void method6_example() {
        assertEquals(List.of("AC505", "WS202", "WS404", "AC303", "AC101", "PD606"), Flights.byDuration(FLIGHTS));
    }

    @Test
    void method6_sameLengthCheaperFirst() {
        List<Flight> list = List.of(f("A", "X", "Y", 60, 300), f("B", "X", "Y", 60, 100), f("C", "X", "Y", 30, 900));
        assertEquals(List.of("C", "B", "A"), Flights.byDuration(list));
    }

    @Test
    void method6_sameLengthAndPriceKeepListOrder() {
        List<Flight> list = List.of(f("Z", "X", "Y", 60, 100), f("M", "X", "Y", 60, 100), f("A", "X", "Y", 60, 100));
        assertEquals(List.of("Z", "M", "A"), Flights.byDuration(list));
        assertEquals(List.of(), Flights.byDuration(NONE));
    }

    @Test
    void method6_doesNotChangeTheList() {
        List<Flight> list = new ArrayList<>(FLIGHTS);
        Flights.byDuration(list);
        assertEquals(FLIGHTS, list);
    }
}
