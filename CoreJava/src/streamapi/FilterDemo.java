package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class FilterDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Way 1: Predicate as a full anonymous class
        Predicate<Integer> p1 = new Predicate<Integer>() {
            @Override
            public boolean test(Integer n) {
                if (n % 2 == 0) return true;
                return false;
            }
        };

        // Way 2: Predicate as a lambda (same logic, much shorter)
        Predicate<Integer> p2 = n -> n % 2 == 0;

        // Using the Predicate object directly
        nums.stream()
                .filter(p1)
                .forEach(n -> System.out.println("Even (via object): " + n));

        // Passing the lambda straight into filter() — most common real-world style
        nums.stream()
                .filter(n -> n % 2 == 0)
                .forEach(n -> System.out.println("Even (inline): " + n));

        // filter() with a different condition
        nums.stream()
                .filter(n -> n > 4)
                .forEach(n -> System.out.println("Greater than 4: " + n));

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original untouched
    }
}