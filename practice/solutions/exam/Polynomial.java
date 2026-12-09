package practice.exam;

import java.util.Arrays;

public final class Polynomial {
    // Rep invariant: coeffs != null; coeffs.length >= 1; coeffs.length == 1 or coeffs[last] != 0.
    // Abstraction function: AF(coeffs) = coeffs[0] + coeffs[1] x + ... + coeffs[n-1] x^(n-1).
    private final int[] coeffs;

    public Polynomial(int[] coefficients) {
        if (coefficients == null || coefficients.length == 0) throw new IllegalArgumentException("no coefficients");
        int n = coefficients.length;
        while (n > 1 && coefficients[n - 1] == 0) n--;
        this.coeffs = Arrays.copyOf(coefficients, n);
        checkRep();
    }

    private void checkRep() {
        if (coeffs == null || coeffs.length < 1) throw new IllegalStateException("empty rep");
        if (coeffs.length > 1 && coeffs[coeffs.length - 1] == 0) throw new IllegalStateException("trailing zero");
    }

    public int degree() {
        return coeffs.length - 1;
    }

    public int coefficient(int i) {
        if (i < 0) throw new IllegalArgumentException("negative power");
        return i < coeffs.length ? coeffs[i] : 0;
    }

    public int[] coefficients() {
        return coeffs.clone();
    }

    public boolean isZero() {
        return coeffs.length == 1 && coeffs[0] == 0;
    }

    public Polynomial plus(Polynomial other) {
        int n = Math.max(coeffs.length, other.coeffs.length);
        int[] sum = new int[n];
        for (int i = 0; i < n; i++) sum[i] = coefficient(i) + other.coefficient(i);
        return new Polynomial(sum);
    }

    public Polynomial times(Polynomial other) {
        int[] prod = new int[coeffs.length + other.coeffs.length - 1];
        for (int i = 0; i < coeffs.length; i++) {
            for (int j = 0; j < other.coeffs.length; j++) prod[i + j] += coeffs[i] * other.coeffs[j];
        }
        return new Polynomial(prod);
    }

    public long at(int x) {
        long result = 0;
        for (int i = coeffs.length - 1; i >= 0; i--) result = result * x + coeffs[i];
        return result;
    }

    @Override
    public String toString() {
        if (isZero()) return "0";
        StringBuilder sb = new StringBuilder();
        for (int i = coeffs.length - 1; i >= 0; i--) {
            int c = coeffs[i];
            if (c == 0) continue;
            if (sb.length() == 0) {
                if (c < 0) sb.append("-");
            } else {
                sb.append(c < 0 ? " - " : " + ");
            }
            int abs = Math.abs(c);
            if (i == 0 || abs != 1) sb.append(abs);
            if (i >= 1) sb.append("x");
            if (i >= 2) sb.append("^").append(i);
        }
        return sb.toString();
    }
}
