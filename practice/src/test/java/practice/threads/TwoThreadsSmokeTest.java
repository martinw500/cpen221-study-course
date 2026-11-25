package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class TwoThreadsSmokeTest {
    @Test
    void sumOfOneToSix() throws Exception {
        assertEquals(21L, TwoThreads.sum(new int[] {1, 2, 3, 4, 5, 6}));
    }
}
