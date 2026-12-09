package practice.exam.expr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class ExprSmokeTest {
    // (x + 2) * y
    static final Expr E = new Mul(new Add(new Var("x"), new Num(2)), new Var("y"));

    @Test
    void eval() {
        assertEquals(20, E.eval(Map.of("x", 3, "y", 4)), "(3 + 2) * 4");
    }

    @Test
    void countVars() {
        assertEquals(2, E.countVars());
    }

    @Test
    void simplifyPlusZero() {
        // (x + 0) * (2 + 3)  becomes  x * 5
        Expr e = new Mul(new Add(new Var("x"), new Num(0)), new Add(new Num(2), new Num(3)));
        assertEquals(new Mul(new Var("x"), new Num(5)), e.simplify());
    }

    @Test
    void toStringParenthesizes() {
        assertEquals("((x + 2) * y)", E.toString());
    }
}
