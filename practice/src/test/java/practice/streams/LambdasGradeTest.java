package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class LambdasGradeTest {
    @Test
    void equalLengthsAreAlphabetical() {
        List<String> words = new ArrayList<>(List.of("bob", "al", "amy", "zz", "c"));
        words.sort(Lambdas.byLengthThenAlpha());
        assertEquals(List.of("c", "al", "zz", "amy", "bob"), words);
        assertEquals(0, Lambdas.byLengthThenAlpha().compare("same", "same"));
    }

    @Test
    void longerThanIsStrict() {
        assertFalse(Lambdas.longerThan(4).test("blue"));
        assertFalse(Lambdas.longerThan(0).test(""));
    }

    @Test
    void eachCallCapturesItsOwnK() {
        var plusOne = Lambdas.addThenDouble(1);
        var plusTen = Lambdas.addThenDouble(10);
        assertEquals(2, plusOne.apply(0));
        assertEquals(20, plusTen.apply(0));
        assertEquals(-2, Lambdas.addThenDouble(-3).apply(2));
    }

    @Test
    void freshListIsNewAndMutableEachTime() {
        List<String> a = Lambdas.freshList().get();
        a.add("x");
        List<String> b = Lambdas.freshList().get();
        assertNotSame(a, b);
        assertEquals(0, b.size());
    }

    @Test
    void largerWithNegativesAndTies() {
        assertEquals(-1, Lambdas.larger().apply(-1, -5));
        assertEquals(4, Lambdas.larger().apply(4, 4));
    }
}
