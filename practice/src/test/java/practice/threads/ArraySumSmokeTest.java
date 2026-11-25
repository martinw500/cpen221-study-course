package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ArraySumSmokeTest {
    @Test
    void emptyAndTinyArraysStayInTheBaseCase() {
        assertEquals(0L, ArraySum.sum(new int[] {}));
        assertEquals(5L, ArraySum.sum(new int[] {5}));
        assertEquals(6L, ArraySum.sum(new int[] {1, 2, 3}));
    }

    @Test
    void fourElementsMustSplit() {
        assertEquals(10L, ArraySum.sum(new int[] {1, 2, 3, 4}));
    }
}
