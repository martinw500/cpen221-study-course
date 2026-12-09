package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class IsbnGradeTest {
    // ---- checkDigit
    @Test
    void checkDigitDigits() {
        assertEquals('2', Isbn.checkDigit("030640615"));
        assertEquals('8', Isbn.checkDigit("013110362"));
    }

    @Test
    void checkDigitCanBeZero() {
        assertEquals('0', Isbn.checkDigit("000000000"), "sum 0: (11 - 0) % 11 = 0, not 11");
    }

    @Test
    void checkDigitCanBeX() {
        assertEquals('X', Isbn.checkDigit("080442957"), "0-8044-2957-X");
    }

    @Test
    void checkDigitBadInput() {
        assertThrows(IllegalArgumentException.class, () -> Isbn.checkDigit(null));
        assertThrows(IllegalArgumentException.class, () -> Isbn.checkDigit("12345678"), "8 digits");
        assertThrows(IllegalArgumentException.class, () -> Isbn.checkDigit("1234567890"), "10 characters");
        assertThrows(IllegalArgumentException.class, () -> Isbn.checkDigit("12345678X"), "X is not a digit here");
        assertThrows(IllegalArgumentException.class, () -> Isbn.checkDigit("12-456789"));
    }

    // ---- constructor
    @Test
    void constructorAcceptsValid() {
        assertEquals("0306406152", new Isbn("0306406152").digits());
        assertEquals("080442957X", new Isbn("080442957X").digits(), "X is a valid check digit");
        assertEquals("0306406152", new Isbn("-0-3-0-6-4-0-6-1-5-2-").digits(), "hyphens anywhere");
    }

    @Test
    void constructorRejectsWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn("030640615"));
        assertThrows(IllegalArgumentException.class, () -> new Isbn("03064061522"));
        assertThrows(IllegalArgumentException.class, () -> new Isbn(""));
        assertThrows(IllegalArgumentException.class, () -> new Isbn("-"));
    }

    @Test
    void constructorRejectsWrongCheckDigit() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn("0306406151"));
        assertThrows(IllegalArgumentException.class, () -> new Isbn("0-306-40615-X"));
    }

    @Test
    void constructorRejectsLowerCaseXAndLetters() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn("080442957x"), "lower case x");
        assertThrows(IllegalArgumentException.class, () -> new Isbn("03064O6152"), "letter O, not zero");
        assertThrows(IllegalArgumentException.class, () -> new Isbn("X306406152"), "X only at the end");
    }

    @Test
    void constructorRejectsOtherSeparators() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn("0 306 40615 2"), "only hyphens are allowed");
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Isbn(null));
    }

    // ---- format and toIsbn13
    @Test
    void formatGroups() {
        assertEquals("0-306-40615-2", new Isbn("0306406152").format());
        assertEquals("0-804-42957-X", new Isbn("080442957X").format());
    }

    @Test
    void formatIgnoresTheHyphensGiven() {
        assertEquals("0-306-40615-2", new Isbn("03-0640-6152").format());
    }

    @Test
    void toIsbn13Examples() {
        assertEquals("9780306406157", new Isbn("0306406152").toIsbn13());
        assertEquals("9780804429573", new Isbn("080442957X").toIsbn13(), "the old check digit X is dropped");
        assertEquals("9780131103627", new Isbn("0131103628").toIsbn13());
        assertEquals("9780000000002", new Isbn("0000000000").toIsbn13());
    }

    @Test
    void toIsbn13CheckDigitCanBeZero() {
        assertEquals("9780000000040", new Isbn("0000000043").toIsbn13(), "sum is 50: (10 - 0) % 10 = 0, not 10");
    }
}
