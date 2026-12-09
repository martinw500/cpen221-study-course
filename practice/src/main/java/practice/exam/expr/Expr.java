package practice.exam.expr;

import java.util.Map;

/**
 * An immutable arithmetic expression over ints.
 *
 * <pre>
 * Expr = Num(value: int) + Var(name: String) + Add(left: Expr, right: Expr) + Mul(left: Expr, right: Expr)
 * </pre>
 *
 * Example: (x + 2) * y is new Mul(new Add(new Var("x"), new Num(2)), new Var("y")).
 * equals and hashCode are provided: two expressions are equal if they have the same shape
 * and the same numbers and names.
 *
 * <p>You may add helper methods to this interface. If you do, implement them in all four
 * classes, and do not make them static.
 */
public interface Expr {

    /**
     * @param env the value of each variable, for example {x=3, y=4}
     * @return the value of this expression when each variable has its value in env
     * @throws java.util.NoSuchElementException if a variable in this expression is not a
     *         key of env
     */
    int eval(Map<String, Integer> env);

    /**
     * @return the number of Var nodes in this expression. A variable that appears twice
     *         counts twice: x * x + y has 3.
     */
    int countVars();

    /**
     * Simplifies bottom-up: first simplify each part, then apply these rules to the result.
     * <ul>
     *   <li>Constant folding: Num a + Num b becomes Num (a + b), and Num a * Num b becomes
     *       Num (a * b).</li>
     *   <li>e + 0 and 0 + e become e.</li>
     *   <li>e * 1 and 1 * e become e.</li>
     * </ul>
     * Num and Var are already simple. No other rules: x * 0 stays as it is.
     *
     * @return the simplified expression. This expression does not change.
     */
    Expr simplify();

    /**
     * @return this expression with a pair of parentheses around every Add and every Mul,
     *         and one space on each side of + and *. Numbers print as Integer.toString
     *         prints them, variables as their name. Example: ((x + 2) * y)
     */
    @Override
    String toString();
}
