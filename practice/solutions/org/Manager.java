package practice.org;

import java.util.ArrayList;
import java.util.HashSet;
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
        int total = salary;
        for (OrgMember r : reports) {
            total += r.payroll();
        }
        return total;
    }

    @Override
    public List<String> chainOfCommand(String target) {
        List<String> path = new ArrayList<>();
        if (name.equals(target)) {
            path.add(name);
            return path;
        }
        for (OrgMember r : reports) {
            List<String> below = r.chainOfCommand(target);
            if (!below.isEmpty()) {       // found under this report: put my name in front
                path.add(name);
                path.addAll(below);
                return path;
            }
        }
        return path;                      // no one here is named target
    }

    @Override
    public boolean isValid() {
        // rule 1 is local (a manager against direct reports), checked everywhere by salariesOk;
        // rule 2 is global, so collect every name once and look for a repeat
        List<String> names = new ArrayList<>();
        addNames(names);
        return salariesOk() && new HashSet<>(names).size() == names.size();
    }

    @Override
    public void addNames(List<String> names) {
        names.add(name);
        for (OrgMember r : reports) {
            r.addNames(names);
        }
    }

    @Override
    public boolean salariesOk() {
        for (OrgMember r : reports) {
            if (r.salary() >= salary || !r.salariesOk()) {
                return false;
            }
        }
        return true;
    }

    /** name salary [reports]. Example: Ben 200 [Dee 100, Eve 120] */
    @Override
    public String toString() {
        return name + " " + salary + " " + reports;
    }
}
