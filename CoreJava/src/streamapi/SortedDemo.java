package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SortedDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Natural ordering (ascending) — needs Comparable, Integer already has it
        Stream<Integer> sorted = nums.stream()
                .filter(n -> n % 2 == 0)   // 4, 2, 6
                .sorted();                  // 2, 4, 6

        // System.out.println(sorted);  // WRONG: prints object reference, e.g. java.util.stream.SortedOps$...
        sorted.forEach(n -> System.out.println(n));   // 2, 4, 6

        // Custom order using a Comparator (Topic 10) — descending here
        nums.stream()
                .sorted((a, b) -> b - a)
                .forEach(n -> System.out.println("Descending: " + n));   // 7,6,5,4,3,2

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original unchanged
    }
}
