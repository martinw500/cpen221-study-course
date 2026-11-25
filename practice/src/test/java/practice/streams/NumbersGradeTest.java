package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class NumbersGradeTest {
    @Test
    void noLoops() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/streams/Numbers.java")).replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", ""); // comments may mention "for"
        assertFalse(src.contains("for ") || src.contains("for(") || src.contains("while"));
        assertFalse(src.contains("forEach"));
    }

    @Test
    void emptyInputs() {
        assertEquals(List.of(), Numbers.evens(List.of()));
        assertEquals(List.of(), Numbers.doubled(List.of()));
        assertEquals(0, Numbers.sum(List.of()));
        assertEquals(Optional.empty(), Numbers.firstOver(List.of(), 0));
    }

    @Test
    void negativesAndZero() {
        assertEquals(List.of(-2, 0), Numbers.evens(List.of(-2, -1, 0)));
        assertEquals(List.of(-4, -2, 0), Numbers.doubled(List.of(-2, -1, 0)));
        assertEquals(-3, Numbers.sum(List.of(-2, -1, 0)));
    }

    @Test
    void firstOverIsStrictAndStops() {
        assertEquals(Optional.empty(), Numbers.firstOver(List.of(4, 4), 4));
        assertEquals(Optional.of(9), Numbers.firstOver(List.of(1, 9, 8), 5));
    }
}
