package practice.recursion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class RecurSmokeTest {
    @Test
    void countSevens() {
        assertEquals(2, Recur.countDigit(1717, 7));
    }

    @Test
    void racecarIsAPalindrome() {
        assertTrue(Recur.isPalindrome("racecar"));
        assertFalse(Recur.isPalindrome("racecars"));
    }

    @Test
    void smallTilings() {
        assertEquals(1, Recur.tilings(2), "only 2");
        assertEquals(1, Recur.tilings(3), "only 3");
        assertEquals(2, Recur.tilings(5), "2+3 and 3+2");
    }

    @Test
    void lowerBoundExamples() {
        int[] a = {1, 3, 3, 8};
        assertEquals(1, Recur.lowerBound(a, 3), "the FIRST 3");
        assertEquals(3, Recur.lowerBound(a, 4), "first element >= 4 is the 8");
        assertEquals(4, Recur.lowerBound(a, 9), "nothing is >= 9: the length");
    }

    @Test
    void twoToTheTen() {
        assertEquals(1024.0, Recur.power(2, 10), 1e-9);
    }
}
