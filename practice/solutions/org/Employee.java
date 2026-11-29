package practice.org;

import java.util.ArrayList;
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
        return salary;                    // no one reports to an employee
    }

    @Override
    public List<String> chainOfCommand(String target) {
        List<String> path = new ArrayList<>();
        if (name.equals(target)) {
            path.add(name);               // the path to yourself is just you
        }
        return path;
    }

    @Override
    public boolean isValid() {
        return true;                      // one person: no report to out-earn, no name to repeat
    }

    @Override
    public void addNames(List<String> names) {
        names.add(name);
    }

    @Override
    public boolean salariesOk() {
        return true;
    }

    /** name salary. Example: Dee 100 */
    @Override
    public String toString() {
        return name + " " + salary;
    }
}
