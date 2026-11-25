package practice.net;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class LineBufferSmokeTest {
    @Test
    void oneReadCanSplitALine() {
        LineBuffer buffer = new LineBuffer();
        assertEquals(List.of(), buffer.push("hel"),
                "no newline yet, so this read is not a message. The bytes stay buffered");
        assertEquals(List.of("hello"), buffer.push("lo\n"));
    }

    @Test
    void oneReadCanHoldTwoLines() {
        LineBuffer buffer = new LineBuffer();
        assertEquals(List.of("a", "b"), buffer.push("a\nb\n"));
    }
}
