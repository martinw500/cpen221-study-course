package practice.basics;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class BasicsGradeTest {
    @Test
    void countVowelsEdges() {
        assertEquals(0, Basics.countVowels(""));
        assertEquals(0, Basics.countVowels("rhythm"));
        assertEquals(5, Basics.countVowels("AEIOU"));
        assertEquals(2, Basics.countVowels("y u a?!"), "only a, e, i, o, u count; y is not a vowel here");
    }

    @Test
    void reversedIsANewArray() {
        int[] a = {1, 2, 3, 4};
        int[] r = Basics.reversed(a);
        assertArrayEquals(new int[] {4, 3, 2, 1}, r);
        assertArrayEquals(new int[] {1, 2, 3, 4}, a, "the input array must not change");
        assertNotSame(a, r, "return a new array, not the same one");
        assertArrayEquals(new int[] {}, Basics.reversed(new int[] {}));
        assertArrayEquals(new int[] {7}, Basics.reversed(new int[] {7}));
    }

    @Test
    void secondLargestWithNegativesAndOrder() {
        assertEquals(-5, Basics.secondLargest(new int[] {-1, -5, -9}),
                "all negative: did you start your 'best so far' at 0?");
        assertEquals(1, Basics.secondLargest(new int[] {2, 1}));
        assertEquals(1, Basics.secondLargest(new int[] {1, 2}));
        assertEquals(Integer.MIN_VALUE, Basics.secondLargest(new int[] {Integer.MIN_VALUE, 0}));
        assertEquals(8, Basics.secondLargest(new int[] {9, 9, 9, 8, 8}));
    }

    @Test
    void initialsWithExtraSpaces() {
        assertEquals("AL", Basics.initials("  ada   lovelace "));
        assertEquals("G", Basics.initials("grace"));
        assertEquals("ABC", Basics.initials("a b c"));
        assertEquals("JRT", Basics.initials("John Ronald Tolkien"));
    }

    @Test
    void leapYearCenturies() {
        assertTrue(Basics.isLeapYear(2000), "divisible by 400: leap");
        assertFalse(Basics.isLeapYear(1900), "divisible by 100 but not 400: not leap");
        assertFalse(Basics.isLeapYear(2100));
        assertTrue(Basics.isLeapYear(1996));
        assertFalse(Basics.isLeapYear(2019));
    }
}
