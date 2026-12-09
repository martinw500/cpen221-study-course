package practice.exam.expr;

import java.util.Map;

/** A product: left * right. */
public final class Mul implements Expr {
    private final Expr left;
    private final Expr right;

    public Mul(Expr left, Expr right) {
        this.left = left;
        this.right = right;
    }

    public Expr left() {
        return left;
    }

    public Expr right() {
        return right;
    }

    @Override
    public int eval(Map<String, Integer> env) {
        return left.eval(env) * right.eval(env);
    }

    @Override
    public int countVars() {
        return left.countVars() + right.countVars();
    }

    @Override
    public Expr simplify() {
        Expr l = left.simplify();          // simplify the parts first
        Expr r = right.simplify();
        if (l instanceof Num a && r instanceof Num b) {
            return new Num(a.value() * b.value());
        }
        if (r.equals(new Num(1))) {
            return l;
        }
        if (l.equals(new Num(1))) {
            return r;
        }
        return new Mul(l, r);
    }

    @Override
    public String toString() {
        return "(" + left + " * " + right + ")";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Mul e && e.left.equals(left) && e.right.equals(right);
    }

    @Override
    public int hashCode() {
        return 31 * left.hashCode() + right.hashCode() + 11;
    }
}
