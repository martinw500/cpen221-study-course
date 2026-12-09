package practice.exam.expr;

import java.util.Map;

/** A sum: left + right. */
public final class Add implements Expr {
    private final Expr left;
    private final Expr right;

    public Add(Expr left, Expr right) {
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
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public int countVars() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Expr simplify() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Add e && e.left.equals(left) && e.right.equals(right);
    }

    @Override
    public int hashCode() {
        return 31 * left.hashCode() + right.hashCode() + 7;
    }
}
