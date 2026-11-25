package practice.demo;

import java.util.List;

/**
 * Run this before the exercises: {@code ./gradlew run --quiet}
 *
 * <p>Watch the order of the lines. A stream pipeline does not walk the
 * list until a terminal operation starts it.
 */
public class Trace {
    public static void main(String[] args) {
        List<String> words = List.of("red", "blue", "red", "green", "gold");

        System.out.println("1. about to assemble a pipeline");
        var pending = words.stream().filter(w -> {
            System.out.println("  checked " + w);
            return w.length() > 3;
        });
        System.out.println("2. pipeline exists. 'checked' lines above this would mean filter already ran.");

        System.out.println("3. calling count()");
        long n = pending.count();
        System.out.println("4. count = " + n);

        try {
            pending.count();
            System.out.println("5. second count worked");
        } catch (IllegalStateException e) {
            System.out.println("5. second terminal throws " + e.getClass().getSimpleName());
        }

        System.out.println("6. filter then limit(2): " + words.stream()
                .filter(w -> w.length() > 3)
                .limit(2)
                .toList());
        System.out.println("7. limit(2) then filter: " + words.stream()
                .limit(2)
                .filter(w -> w.length() > 3)
                .toList());
        System.out.println("8. distinct: " + words.stream().distinct().toList());
        System.out.println("9. sum of lengths: " + words.stream()
                .map(String::length)
                .reduce(0, Integer::sum));
        System.out.println("10. empty reduce: " + List.<String>of().stream().reduce((a, b) -> a));
    }
}
