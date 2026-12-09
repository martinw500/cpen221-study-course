package practice.exam;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class PolynomialGradeTest {
    static Polynomial p(int... c) {
        return new Polynomial(c);
    }

    @Test
    void constructorChecks() {
        assertThrows(IllegalArgumentException.class, () -> new Polynomial(null));
        assertThrows(IllegalArgumentException.class, () -> new Polynomial(new int[0]));
    }

    @Test
    void normalization() {
        assertArrayEquals(new int[] {0}, p(0, 0, 0).coefficients());
        assertArrayEquals(new int[] {0}, p(0).coefficients());
        assertArrayEquals(new int[] {0, 0, 1}, p(0, 0, 1, 0, 0).coefficients());
        assertArrayEquals(new int[] {7}, p(7, 0).coefficients());
        assertEquals(0, p(0, 0).degree());
        assertEquals(2, p(1, 0, -4, 0).degree());
        assertTrue(p(0, 0).isZero());
        assertFalse(p(0, 1).isZero());
        assertFalse(p(3).isZero());
    }

    @Test
    void coefficient() {
        Polynomial q = p(5, -1, 3);
        assertEquals(5, q.coefficient(0));
        assertEquals(-1, q.coefficient(1));
        assertEquals(3, q.coefficient(2));
        assertEquals(0, q.coefficient(3));
        assertEquals(0, q.coefficient(1000));
        assertThrows(IllegalArgumentException.class, () -> q.coefficient(-1));
    }

    @Test
    void constructorCopiesTheArray() {
        int[] in = {1, 2, 3};
        Polynomial q = new Polynomial(in);
        in[0] = 99;
        in[2] = 0;
        assertArrayEquals(new int[] {1, 2, 3}, q.coefficients());
        assertEquals(1, q.coefficient(0));
        assertEquals(2, q.degree());
    }

    @Test
    void constructorCopiesEvenWhenThereIsNothingToTrim() {
        int[] in = {4};
        Polynomial q = new Polynomial(in);
        in[0] = 5;
        assertEquals(4, q.coefficient(0));
    }

    @Test
    void coefficientsReturnsACopy() {
        Polynomial q = p(1, 2, 3);
        int[] out = q.coefficients();
        out[0] = 99;
        out[2] = 0;
        assertArrayEquals(new int[] {1, 2, 3}, q.coefficients());
        assertEquals(1, q.coefficient(0));
        assertNotSameArray(q.coefficients(), q.coefficients());
    }

    private static void assertNotSameArray(int[] a, int[] b) {
        assertFalse(a == b, "every call must return a new array");
    }

    @Test
    void plus() {
        assertArrayEquals(new int[] {2, 0, 3}, p(1, 2).plus(p(1, -2, 3)).coefficients());
        assertTrue(p(1, 2).plus(p(-1, -2)).isZero());
        assertArrayEquals(new int[] {1, 2, 3, 4}, p(1, 2).plus(p(0, 0, 3, 4)).coefficients());
        assertEquals(0, p(1, 2, 3).plus(p(0, 0, -3)).plus(p(0, -2)).degree());
        assertArrayEquals(new int[] {1}, p(1, 2, 3).plus(p(0, -2, -3)).coefficients());
    }

    @Test
    void times() {
        assertArrayEquals(new int[] {1, 0, -1}, p(1, 1).times(p(1, -1)).coefficients());
        assertTrue(p(0).times(p(1, 2, 3)).isZero());
        assertTrue(p(1, 2, 3).times(p(0)).isZero());
        assertArrayEquals(new int[] {2, 4, 6}, p(2).times(p(1, 2, 3)).coefficients());
        assertArrayEquals(new int[] {1, 4, 6, 4, 1}, p(1, 1).times(p(1, 1)).times(p(1, 1)).times(p(1, 1)).coefficients());
    }

    @Test
    void operationsLeaveTheirOperandsAlone() {
        Polynomial a = p(1, 2);
        Polynomial b = p(3, 4, 5);
        a.plus(b);
        a.times(b);
        assertArrayEquals(new int[] {1, 2}, a.coefficients());
        assertArrayEquals(new int[] {3, 4, 5}, b.coefficients());
    }

    @Test
    void resultsDoNotShareArraysWithOperands() {
        Polynomial a = p(1, 2, 3);
        Polynomial sum = a.plus(p(0));
        int[] out = sum.coefficients();
        out[0] = 42;
        assertArrayEquals(new int[] {1, 2, 3}, a.coefficients());
        assertArrayEquals(new int[] {1, 2, 3}, sum.coefficients());
    }

    @Test
    void evaluate() {
        assertEquals(15, p(5, -1, 3).at(2));
        assertEquals(5, p(5, -1, 3).at(0));
        assertEquals(7, p(5, -1, 3).at(1));
        assertEquals(0, p(0).at(100));
        assertEquals(1_000_000_000_000L, p(0, 0, 0, 0, 1).at(1000));
        assertEquals(-1, p(1, 0, -2).at(1));
    }

    @Test
    void toStringExamples() {
        assertEquals("3x^2 - x + 5", p(5, -1, 3).toString());
        assertEquals("x^3 - 1", p(-1, 0, 0, 1).toString());
        assertEquals("-2x", p(0, -2).toString());
        assertEquals("0", p(0, 0).toString());
        assertEquals("-x^2 + x", p(0, 1, -1).toString());
        assertEquals("x", p(0, 1).toString());
        assertEquals("1", p(1).toString());
        assertEquals("-1", p(-1).toString());
        assertEquals("x + 1", p(1, 1).toString());
        assertEquals("2x^2 + 3", p(3, 0, 2).toString());
        assertEquals("-x^2 - x - 1", p(-1, -1, -1).toString());
        assertEquals("10x^10", p(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 10).toString());
    }
}
