package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class IsbnSmokeTest {
    @Test
    void checkDigitOfTheExample() {
        assertEquals('2', Isbn.checkDigit("030640615"), "sum is 130, 130 % 11 = 9, 11 - 9 = 2");
    }

    @Test
    void constructorRemovesHyphens() {
        assertEquals("0306406152", new Isbn("0-306-40615-2").digits());
    }

    @Test
    void constructorRejectsWrongCheckDigit() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn("0306406153"));
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn(null));
    }

    @Test
    void formatGroupsTheDigits() {
        assertEquals("0-306-40615-2", new Isbn("0306406152").format());
    }

    @Test
    void toIsbn13OfTheExample() {
        assertEquals("9780306406157", new Isbn("0306406152").toIsbn13());
    }
}
