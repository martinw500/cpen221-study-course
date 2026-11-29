package practice.org;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class OrgMemberSmokeTest {
    //  Ana 300
    //  +-- Ben 200
    //  |   +-- Dee 100
    //  |   +-- Eve 120
    //  +-- Cy 150
    static final OrgMember BEN = new Manager("Ben", 200, List.of(new Employee("Dee", 100), new Employee("Eve", 120)));
    static final OrgMember ANA = new Manager("Ana", 300, List.of(BEN, new Employee("Cy", 150)));

    @Test
    void payrollAddsEveryone() {
        assertEquals(870, ANA.payroll(), "300 + 200 + 100 + 120 + 150");
        assertEquals(420, BEN.payroll(), "200 + 100 + 120");
    }

    @Test
    void chainToEve() {
        assertEquals(List.of("Ana", "Ben", "Eve"), ANA.chainOfCommand("Eve"));
    }

    @Test
    void chainToYourselfAndToNobody() {
        assertEquals(List.of("Ana"), ANA.chainOfCommand("Ana"));
        assertEquals(List.of(), BEN.chainOfCommand("Cy"), "Cy does not report to Ben");
    }

    @Test
    void exampleIsValid() {
        assertTrue(ANA.isValid());
    }
}
