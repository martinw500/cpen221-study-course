package practice.exam.expr;

import java.util.Map;

/** A variable, such as x. */
public final class Var implements Expr {
    private final String name;

    public Var(String name) {
        this.name = name;
    }

    public String name() {
        return name;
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
        return o instanceof Var v && v.name.equals(name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
