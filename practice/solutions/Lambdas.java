package practice.streams;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class Lambdas {
    private Lambdas() { }

    public static Comparator<String> byLengthThenAlpha() {
        return (a, b) -> a.length() != b.length() ? a.length() - b.length() : a.compareTo(b);
        // also fine: Comparator.comparing(String::length).thenComparing(Comparator.naturalOrder())
    }

    public static Predicate<String> longerThan(int n) {
        return s -> s.length() > n;   // n is captured; it is effectively final
    }

    public static Function<Integer, Integer> addThenDouble(int k) {
        return x -> (x + k) * 2;
    }

    public static Supplier<List<String>> freshList() {
        return ArrayList::new;        // same as () -> new ArrayList<>()
    }

    public static BiFunction<Integer, Integer, Integer> larger() {
        return Integer::max;          // same as (a, b) -> Integer.max(a, b)
    }
}
