package practice.exam;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class PolynomialSmokeTest {
    @Test
    void trailingZerosAreTrimmed() {
        Polynomial p = new Polynomial(new int[] {1, 2, 0, 0});
        assertEquals(1, p.degree());
        assertArrayEquals(new int[] {1, 2}, p.coefficients());
    }

    @Test
    void coefficientAboveTheDegreeIsZero() {
        assertEquals(0, new Polynomial(new int[] {5, -1, 3}).coefficient(10));
    }

    @Test
    void evaluate() {
        assertEquals(15, new Polynomial(new int[] {5, -1, 3}).at(2));
    }

    @Test
    void toStringExample() {
        assertEquals("3x^2 - x + 5", new Polynomial(new int[] {5, -1, 3}).toString());
    }

    @Test
    void emptyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Polynomial(new int[0]));
    }
}
