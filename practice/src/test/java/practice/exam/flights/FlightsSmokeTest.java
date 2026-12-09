package practice.exam.flights;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Quick tests: the examples from the javadoc, one test per method. */
@Tag("smoke")
class FlightsSmokeTest {
    static final List<Flight> FLIGHTS = List.of(
            new Flight("AC101", "Vancouver", "Toronto", 290, 420),
            new Flight("WS202", "Vancouver", "Calgary", 85, 160),
            new Flight("AC303", "Vancouver", "Toronto", 285, 420),
            new Flight("WS404", "Calgary", "Toronto", 220, 300),
            new Flight("AC505", "Toronto", "Montreal", 75, 160),
            new Flight("PD606", "Vancouver", "Toronto", 300, 390));

    @Test
    void method1_codesFrom() {
        assertEquals(List.of("AC101", "WS202", "AC303", "PD606"), Flights.codesFrom(FLIGHTS, "Vancouver"));
    }

    @Test
    void method2_minutesTo() {
        assertEquals(1095, Flights.minutesTo(FLIGHTS, "Toronto"));
    }

    @Test
    void method3_destinationsUnder() {
        assertEquals(List.of("Calgary", "Montreal", "Toronto"), Flights.destinationsUnder(FLIGHTS, 300));
    }

    @Test
    void method4_cheapest() {
        assertEquals(Optional.of("PD606"), Flights.cheapest(FLIGHTS, "Vancouver", "Toronto"));
        assertEquals(Optional.empty(), Flights.cheapest(FLIGHTS, "Vancouver", "Montreal"));
    }

    @Test
    void method5_departuresPerCity() {
        assertEquals(Map.of("Vancouver", 4L, "Calgary", 1L, "Toronto", 1L), Flights.departuresPerCity(FLIGHTS));
    }

    @Test
    void method6_byDuration() {
        assertEquals(List.of("AC505", "WS202", "WS404", "AC303", "AC101", "PD606"), Flights.byDuration(FLIGHTS));
    }
}
