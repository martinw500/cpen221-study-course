package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class LambdasSmokeTest {
    @Test
    void sortsShortestFirst() {
        assertNotNull(Lambdas.byLengthThenAlpha(), "return a lambda, not null");
        List<String> words = new ArrayList<>(List.of("ccc", "a", "bb"));
        words.sort(Lambdas.byLengthThenAlpha());
        assertEquals(List.of("a", "bb", "ccc"), words);
    }

    @Test
    void longerThanThree() {
        assertNotNull(Lambdas.longerThan(3), "return a lambda, not null");
        assertTrue(Lambdas.longerThan(3).test("blue"));
        assertFalse(Lambdas.longerThan(3).test("red"));
    }

    @Test
    void addThenDouble() {
        assertNotNull(Lambdas.addThenDouble(1), "return a lambda, not null");
        assertEquals(8, Lambdas.addThenDouble(1).apply(3));
    }

    @Test
    void freshListIsEmpty() {
        assertNotNull(Lambdas.freshList(), "return a constructor reference, not null");
        assertTrue(Lambdas.freshList().get().isEmpty());
    }

    @Test
    void larger() {
        assertNotNull(Lambdas.larger(), "return a method reference, not null");
        assertEquals(7, Lambdas.larger().apply(7, 2));
    }
}
