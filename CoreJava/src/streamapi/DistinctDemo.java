package streamapi;

import java.util.Arrays;
import java.util.List;

public class DistinctDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6, 4, 5, 2);

        nums.stream()
                .distinct()
                .forEach(n -> System.out.println(n));   // 4, 5, 7, 3, 2, 6 (order preserved, duplicates gone)

        // Combined with filter and sorted
        nums.stream()
                .filter(n -> n % 2 == 0)
                .distinct()
                .sorted()
                .forEach(n -> System.out.println("Unique evens sorted: " + n));   // 2, 4, 6

        System.out.println(nums);   // original list, with duplicates, is unchanged
    }
}