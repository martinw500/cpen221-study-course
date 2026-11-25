package practice.streams;

import java.util.List;
import java.util.Optional;

public final class Numbers {
    private Numbers() { }

    public static List<Integer> evens(List<Integer> nums) {
        return nums.stream().filter(n -> n % 2 == 0).toList();
    }

    public static List<Integer> doubled(List<Integer> nums) {
        return nums.stream().map(n -> n * 2).toList();
    }

    public static int sum(List<Integer> nums) {
        return nums.stream().mapToInt(n -> n).sum();
    }

    public static Optional<Integer> firstOver(List<Integer> nums, int limit) {
        return nums.stream().filter(n -> n > limit).findFirst();
    }
}
