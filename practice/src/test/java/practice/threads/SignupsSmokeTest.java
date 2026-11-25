package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class SignupsSmokeTest {
    @Test
    void oneThreadDoesNotStoreANameTwice() {
        Signups sheet = new Signups();
        sheet.sign("Ada");
        sheet.sign("Ada");
        sheet.sign("Bea");
        assertEquals(2, sheet.size());
    }
}
