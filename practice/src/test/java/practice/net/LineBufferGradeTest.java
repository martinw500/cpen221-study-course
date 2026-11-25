package practice.net;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class LineBufferGradeTest {
    @Test
    void emptyLineAndATailThatWaits() {
        LineBuffer buffer = new LineBuffer();
        assertEquals(List.of("a", ""), buffer.push("a\n\n"),
                "\"\\n\" ends a line even when the line has no characters");
        assertEquals(List.of("cd"), buffer.push("cd\npartial"));
        assertEquals(List.of("partialX"), buffer.push("X\n"),
                "partial from the previous push is the start of this line");
        assertEquals(List.of(), buffer.push(""));
    }

    @Test
    void twoBuffersDoNotShareLeftovers() {
        LineBuffer one = new LineBuffer();
        LineBuffer two = new LineBuffer();
        one.push("keep");
        assertEquals(List.of("go"), two.push("go\n"));
        assertEquals(List.of("keep-on"), one.push("-on\n"));
    }
}
