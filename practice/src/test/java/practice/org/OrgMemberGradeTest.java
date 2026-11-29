package practice.org;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class OrgMemberGradeTest {
    static OrgMember e(String name, int salary) {
        return new Employee(name, salary);
    }

    static OrgMember m(String name, int salary, OrgMember... reports) {
        return new Manager(name, salary, List.of(reports));
    }

    @Test
    void singleEmployee() {
        OrgMember zoe = e("Zoe", 90);
        assertEquals(90, zoe.payroll());
        assertEquals(List.of("Zoe"), zoe.chainOfCommand("Zoe"));
        assertEquals(List.of(), zoe.chainOfCommand("Ana"));
        assertTrue(zoe.isValid());
    }

    @Test
    void managerWithNoReports() {
        OrgMember lone = m("Lou", 250);
        assertEquals(250, lone.payroll());
        assertEquals(List.of("Lou"), lone.chainOfCommand("Lou"));
        assertEquals(List.of(), lone.chainOfCommand("Ana"));
        assertTrue(lone.isValid(), "no reports: nothing to out-earn, no name repeated");
    }

    @Test
    void targetMissing() {
        OrgMember chart = m("A", 500, m("B", 400, e("C", 100)), e("D", 200));
        assertEquals(List.of(), chart.chainOfCommand("Zed"));
        assertEquals(List.of(), chart.chainOfCommand("b"), "names are compared exactly");
    }

    @Test
    void targetDeepInTheLastBranch() {
        //  A 900
        //  +-- B 500
        //  |   +-- C 100
        //  +-- D 800
        //      +-- E 300
        //      +-- F 700
        //          +-- G 600
        //              +-- H 50
        OrgMember chart = m("A", 900,
                m("B", 500, e("C", 100)),
                m("D", 800, e("E", 300), m("F", 700, m("G", 600, e("H", 50)))));
        assertEquals(List.of("A", "D", "F", "G", "H"), chart.chainOfCommand("H"));
        assertEquals(List.of("A", "B", "C"), chart.chainOfCommand("C"));
        assertEquals(List.of("D", "F"), ((Manager) chart).reports().get(1).chainOfCommand("F"));
        assertEquals(3950, chart.payroll());
        assertTrue(chart.isValid());
    }

    @Test
    void chainDoesNotChangeTheChart() {
        OrgMember chart = m("A", 500, m("B", 400, e("C", 100)));
        chart.chainOfCommand("C");
        assertEquals(List.of("A", "B", "C"), chart.chainOfCommand("C"), "a second call gives the same path");
    }

    @Test
    void salaryRuleBrokenDeepDown() {
        //  A 900  >  B 500  >  C 400  <  D 450   (D out-earns C, two levels below the top)
        OrgMember chart = m("A", 900, m("B", 500, m("C", 400, e("D", 450))), e("E", 100));
        assertFalse(chart.isValid(), "rule 1 must hold at every manager, not just the top");
    }

    @Test
    void equalSalaryIsNotGreater() {
        assertFalse(m("A", 300, e("B", 300)).isValid(), "a manager must earn MORE than each report");
        assertFalse(m("A", 900, e("X", 10), m("B", 300, e("C", 300))).isValid(), "equal salaries deeper down");
    }

    @Test
    void reportOnlyComparedWithDirectManager() {
        // D earns more than the manager B, but D reports to A, not to B: valid
        OrgMember chart = m("A", 500, m("B", 200, e("C", 100)), e("D", 450));
        assertTrue(chart.isValid(), "rule 1 compares a manager only with their own direct reports");
        assertTrue(m("A", 200, m("B", 150, e("C", 100))).isValid());
    }

    @Test
    void nameRepeatedInDifferentBranches() {
        //  A 900
        //  +-- B 500
        //  |   +-- Sam 100
        //  +-- C 600
        //      +-- Sam 200
        OrgMember chart = m("A", 900, m("B", 500, e("Sam", 100)), m("C", 600, e("Sam", 200)));
        assertFalse(chart.isValid(), "rule 2 is global: no manager sees both Sams among its direct reports");
    }

    @Test
    void nameRepeatedAboveAndBelow() {
        OrgMember chart = m("Ana", 900, m("Ben", 500, m("Cy", 400, e("Ana", 100))));
        assertFalse(chart.isValid(), "the top name appears again deep down");
        assertFalse(m("A", 900, e("B", 100), e("B", 200)).isValid(), "two direct reports with the same name");
    }

    @Test
    void validSubchartOfAnInvalidChart() {
        OrgMember ben = m("Ben", 500, e("Dee", 100));
        OrgMember chart = m("Ana", 400, ben);   // Ben out-earns Ana
        assertFalse(chart.isValid());
        assertTrue(ben.isValid(), "isValid looks at the chart rooted at this member only");
    }
}
