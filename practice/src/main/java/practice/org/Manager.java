package practice.org;

import java.util.List;

/**
 * An OrgMember with a list of direct reports, each of which is an OrgMember.
 * The list may be empty.
 */
public final class Manager implements OrgMember {
    private final String name;
    private final int salary;
    private final List<OrgMember> reports;

    public Manager(String name, int salary, List<OrgMember> reports) {
        this.name = name;
        this.salary = salary;
        this.reports = List.copyOf(reports);   // defensive copy, and unmodifiable
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int salary() {
        return salary;
    }

    /** @return the direct reports (an unmodifiable list) */
    public List<OrgMember> reports() {
        return reports;
    }

    @Override
    public int payroll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<String> chainOfCommand(String target) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean isValid() {
        throw new UnsupportedOperationException("TODO");
    }

    /** name salary [reports]. Example: Ben 200 [Dee 100, Eve 120] */
    @Override
    public String toString() {
        return name + " " + salary + " " + reports;
    }
}
