package practice.org;

import java.util.List;

/** An OrgMember with no reports. */
public final class Employee implements OrgMember {
    private final String name;
    private final int salary;

    public Employee(String name, int salary) {
        this.name = name;
        this.salary = salary;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int salary() {
        return salary;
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

    /** name salary. Example: Dee 100 */
    @Override
    public String toString() {
        return name + " " + salary;
    }
}
