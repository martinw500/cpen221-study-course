package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class BorrowLogGradeTest {
    @Test
    void emptyLogAndTwoIndependentPlusCalls() {
        BorrowLog empty = new BorrowLog(List.of());
        assertEquals(List.of(), empty.titles());
        BorrowLog one = empty.plus("Dune");
        BorrowLog other = empty.plus("Emma");
        assertEquals(List.of(), empty.titles(), "both plus calls start from the empty log");
        assertEquals(List.of("Dune"), one.titles());
        assertEquals(List.of("Emma"), other.titles());
    }

    @Test
    void copyIsIndependentOfALaterClear() {
        List<String> handedIn = new ArrayList<>(List.of("Dune", "Emma"));
        BorrowLog log = new BorrowLog(handedIn);
        handedIn.clear();
        assertEquals(List.of("Dune", "Emma"), log.titles(),
                "clearing the caller's list must not clear the log");
    }
}
