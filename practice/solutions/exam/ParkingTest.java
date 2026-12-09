package practice.exam;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Partitions on minutes: below 1 (throws), 1..15, 16..60, 61..360 in hourly steps,
 * above the cap (421 would cost 1700), above 1440 (throws).
 */
abstract class ParkingTest {
    abstract Parking parking();

    @Test
    void fifteenMinutesIsFree() {
        assertEquals(0, parking().fee(15));
    }

    @Test
    void oneMinuteIsFree() {
        assertEquals(0, parking().fee(1));
    }

    @Test
    void sixteenMinutesCosts300() {
        assertEquals(300, parking().fee(16));
    }

    @Test
    void sixtyMinutesIsStillTheFirstHour() {
        assertEquals(300, parking().fee(60));
    }

    @Test
    void sixtyOneMinutesPaysForAPartHour() {
        assertEquals(500, parking().fee(61));
    }

    @Test
    void oneHundredTwentyMinutesIsTwoFullHours() {
        assertEquals(500, parking().fee(120));
    }

    @Test
    void oneHundredTwentyOneMinutesStartsAnotherHour() {
        assertEquals(700, parking().fee(121));
    }

    @Test
    void feeReachesTheCapJustAfterSixHours() {
        assertEquals(1300, parking().fee(360));
        assertEquals(1500, parking().fee(361));
    }

    @Test
    void feeNeverGoesAboveTheCap() {
        assertEquals(1500, parking().fee(421));
        assertEquals(1500, parking().fee(1440));
    }

    @Test
    void zeroMinutesThrows() {
        assertThrows(IllegalArgumentException.class, () -> parking().fee(0));
    }

    @Test
    void negativeThrows() {
        assertThrows(IllegalArgumentException.class, () -> parking().fee(-5));
    }

    @Test
    void justOverADayThrows() {
        assertThrows(IllegalArgumentException.class, () -> parking().fee(1441));
    }
}
