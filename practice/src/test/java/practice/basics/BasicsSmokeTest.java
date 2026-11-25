package practice.basics;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class BasicsSmokeTest {
    @Test
    void countVowelsIgnoresCase() {
        assertEquals(4, Basics.countVowels("Java IO"));
    }

    @Test
    void reversedSmall() {
        assertArrayEquals(new int[] {3, 2, 1}, Basics.reversed(new int[] {1, 2, 3}));
    }

    @Test
    void secondLargestSkipsTies() {
        assertEquals(5, Basics.secondLargest(new int[] {5, 9, 9, 2}),
                "9 appears twice, but the second-largest DIFFERENT value is 5");
    }

    @Test
    void initialsSimple() {
        assertEquals("AL", Basics.initials("ada lovelace"));
    }

    @Test
    void leapYears() {
        assertTrue(Basics.isLeapYear(2024));
        assertFalse(Basics.isLeapYear(2023));
    }
}
