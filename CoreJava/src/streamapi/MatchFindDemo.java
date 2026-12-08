package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class MatchFindDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        boolean anyEven = nums.stream().anyMatch(n -> n % 2 == 0);
        System.out.println("Any even? " + anyEven);          // true

        boolean allEven = nums.stream().allMatch(n -> n % 2 == 0);
        System.out.println("All even? " + allEven);           // false

        boolean noneNegative = nums.stream().noneMatch(n -> n < 0);
        System.out.println("None negative? " + noneNegative); // true

        Optional<Integer> firstEven = nums.stream()
                .filter(n -> n % 2 == 0)
                .findFirst();
        System.out.println("First even: " + firstEven.get()); // 4
    }
}