package practice.streams;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Each method returns a function as a value. Replace every {@code null} with a
 * lambda or a method reference. One return statement each.
 */
public final class Lambdas {
    private Lambdas() { }

    /** Shorter strings first. Equal lengths: alphabetical, using compareTo. */
    public static Comparator<String> byLengthThenAlpha() {
        return null;
    }

    /** True when the string has strictly more than {@code n} characters. */
    public static Predicate<String> longerThan(int n) {
        return null;
    }

    /** Takes x and returns (x + k) * 2. */
    public static Function<Integer, Integer> addThenDouble(int k) {
        return null;
    }

    /** Every call to get() returns a new, empty, mutable list. Try a constructor reference. */
    public static Supplier<List<String>> freshList() {
        return null;
    }

    /** The larger of two integers. Try a method reference. */
    public static BiFunction<Integer, Integer, Integer> larger() {
        return null;
    }
}
