package practice.exam.expr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class ExprGradeTest {
    static Expr n(int v) { return new Num(v); }
    static Expr v(String name) { return new Var(name); }
    static Expr add(Expr l, Expr r) { return new Add(l, r); }
    static Expr mul(Expr l, Expr r) { return new Mul(l, r); }

    // ---- eval ----

    @Test
    void evalLeaves() {
        assertEquals(-7, n(-7).eval(Map.of()));
        assertEquals(5, v("x").eval(Map.of("x", 5)));
    }

    @Test
    void evalNested() {
        // x * x + 2 * y  with x = -3, y = 10
        Expr e = add(mul(v("x"), v("x")), mul(n(2), v("y")));
        assertEquals(29, e.eval(Map.of("x", -3, "y", 10)));
        assertEquals(0, mul(add(v("a"), n(1)), v("b")).eval(Map.of("a", -1, "b", 99)));
    }

    @Test
    void evalIgnoresUnusedVariables() {
        assertEquals(6, add(n(1), n(5)).eval(Map.of("x", 3)));
    }

    @Test
    void evalMissingVariableThrows() {
        assertThrows(NoSuchElementException.class, () -> v("z").eval(Map.of()));
        assertThrows(NoSuchElementException.class, () -> add(v("x"), mul(n(2), v("y"))).eval(Map.of("x", 1)),
                "y is two levels down and has no value");
    }

    // ---- countVars ----

    @Test
    void countVarsLeaves() {
        assertEquals(0, n(4).countVars());
        assertEquals(1, v("q").countVars());
    }

    @Test
    void countVarsCountsRepeats() {
        assertEquals(3, add(mul(v("x"), v("x")), v("y")).countVars(), "x * x + y: x counts twice");
        assertEquals(0, mul(add(n(1), n(2)), n(3)).countVars());
        assertEquals(4, mul(add(v("a"), n(1)), add(v("b"), mul(v("c"), v("a")))).countVars());
    }

    // ---- simplify ----

    @Test
    void simplifyLeavesAreUnchanged() {
        assertEquals(n(3), n(3).simplify());
        assertEquals(v("x"), v("x").simplify());
    }

    @Test
    void simplifyConstantFolding() {
        assertEquals(n(7), add(n(3), n(4)).simplify());
        assertEquals(n(-12), mul(n(3), n(-4)).simplify());
        assertEquals(n(21), mul(add(n(1), n(2)), add(n(3), n(4))).simplify(), "fold the parts, then the whole");
    }

    @Test
    void simplifyPlusZeroBothSides() {
        assertEquals(v("x"), add(v("x"), n(0)).simplify());
        assertEquals(v("x"), add(n(0), v("x")).simplify());
    }

    @Test
    void simplifyTimesOneBothSides() {
        assertEquals(v("y"), mul(v("y"), n(1)).simplify());
        assertEquals(v("y"), mul(n(1), v("y")).simplify());
    }

    @Test
    void simplifyIsBottomUp() {
        // 1 * (x + (0 * 4))  ->  1 * (x + 0)  ->  1 * x  ->  x
        assertEquals(v("x"), mul(n(1), add(v("x"), mul(n(0), n(4)))).simplify());
        // (x + (2 + -2)) * (3 + -2)  ->  (x + 0) * 1  ->  x
        assertEquals(v("x"), mul(add(v("x"), add(n(2), n(-2))), add(n(3), n(-2))).simplify());
    }

    @Test
    void simplifyKeepsWhatNoRuleCovers() {
        assertEquals(mul(v("x"), n(0)), mul(v("x"), n(0)).simplify(), "x * 0 is not a rule");
        assertEquals(add(v("x"), v("y")), add(v("x"), v("y")).simplify());
        assertEquals(mul(n(2), add(v("x"), n(3))), mul(n(2), add(v("x"), n(3))).simplify(), "a variable stops folding");
        assertEquals(add(v("x"), n(1)), add(v("x"), mul(n(1), n(1))).simplify(), "1 * 1 folds to 1, but x + 1 stays");
    }

    @Test
    void simplifyDoesNotChangeTheOriginal() {
        Expr e = add(v("x"), n(0));
        e.simplify();
        assertTrue(e instanceof Add && ((Add) e).right().equals(n(0)), "the original still has + 0");
    }

    // ---- toString ----

    @Test
    void toStringLeaves() {
        assertEquals("42", n(42).toString());
        assertEquals("-5", n(-5).toString());
        assertEquals("rate", v("rate").toString());
    }

    @Test
    void toStringParenthesizesEveryOperator() {
        assertEquals("(1 + 2)", add(n(1), n(2)).toString());
        assertEquals("(x + (2 * y))", add(v("x"), mul(n(2), v("y"))).toString());
        assertEquals("((x * x) * (x + -1))", mul(mul(v("x"), v("x")), add(v("x"), n(-1))).toString());
    }
}
