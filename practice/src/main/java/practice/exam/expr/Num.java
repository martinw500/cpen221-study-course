package practice.exam.expr;

import java.util.Map;

/** A number. */
public final class Num implements Expr {
    private final int value;

    public Num(int value) {
        this.value = value;
    }

    public int value() {
        return value;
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
        return o instanceof Num n && n.value == value;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }
}
