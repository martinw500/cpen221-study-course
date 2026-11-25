package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class NumbersSmokeTest {
    @Test
    void evensKeepsOrder() {
        assertEquals(List.of(2, 4), Numbers.evens(List.of(1, 2, 3, 4, 5)));
    }

    @Test
    void doubledKeepsOrder() {
        assertEquals(List.of(2, 4, 6), Numbers.doubled(List.of(1, 2, 3)));
    }

    @Test
    void sumAddsAll() {
        assertEquals(6, Numbers.sum(List.of(1, 2, 3)));
    }

    @Test
    void firstOverSkipsSmallerValues() {
        assertEquals(Optional.of(5), Numbers.firstOver(List.of(1, 5, 3), 4));
    }
}
