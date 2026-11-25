package practice.adts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class BorrowLogSmokeTest {
    @Test
    void callerListIsNotTheRep() {
        List<String> handedIn = new ArrayList<>();
        handedIn.add("Dune");
        BorrowLog log = new BorrowLog(handedIn);
        handedIn.add("Emma");
        assertEquals(List.of("Dune"), log.titles(),
                "the constructor must copy. The caller's later add is a different list");
    }

    @Test
    void returnedListCannotChangeTheLog() {
        BorrowLog log = new BorrowLog(new ArrayList<>(List.of("Dune")));
        assertThrows(UnsupportedOperationException.class, () -> log.titles().add("Emma"),
                "titles() must not hand back a modifiable alias of the rep");
        assertEquals(List.of("Dune"), log.titles());
    }

    @Test
    void plusReturnsANewLog() {
        BorrowLog first = new BorrowLog(List.of("Dune"));
        BorrowLog second = first.plus("Emma");
        assertEquals(List.of("Dune"), first.titles(), "plus must not modify this log");
        assertEquals(List.of("Dune", "Emma"), second.titles());
    }
}
