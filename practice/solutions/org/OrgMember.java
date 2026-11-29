package practice.org;

import java.util.List;

/**
 * An org chart: a member of an organization together with everyone who reports to them,
 * directly or indirectly. An immutable, recursive datatype.
 *
 * <pre>
 * OrgMember = Employee(name: String, salary: int)
 *           + Manager(name: String, salary: int, reports: List&lt;OrgMember&gt;)
 * </pre>
 *
 * <p>You may add helper methods to this interface. If you do, implement them in both
 * Employee and Manager, and do not make them static.
 */
public interface OrgMember {

    /** @return this member's name */
    String name();

    /** @return this member's salary */
    int salary();

    /**
     * @return the total salary of this member and of everyone who reports to them,
     *         directly or indirectly
     */
    int payroll();

    /**
     * Assumes no name appears more than once in the chart.
     *
     * @return the names on the path from this member down to the member named target,
     *         starting with this member's name and ending with target; an empty list if
     *         no one in this chart is named target
     */
    List<String> chainOfCommand(String target);

    /**
     * An org chart is valid if (1) every manager's salary is greater than the salary of
     * each of their direct reports, and (2) no name appears more than once in the chart.
     *
     * @return true if and only if both rules hold everywhere in the chart rooted at this
     *         member, not only at this member
     */
    boolean isValid();

    // ---- helpers added to the interface, so both variants implement them ----

    /** Adds the name of every member of this chart, this one included, to names. */
    void addNames(List<String> names);

    /** True if and only if every manager in this chart earns more than each direct report. */
    boolean salariesOk();
}
