package streamapi;

import java.util.Arrays;
import java.util.List;

public class LimitSkipPeekDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        nums.stream()
                .limit(3)                        // take only the FIRST 3 elements
                .forEach(n -> System.out.println("Limited: " + n));   // 4, 5, 7

        nums.stream()
                .skip(3)                         // skip the FIRST 3 elements, take the rest
                .forEach(n -> System.out.println("Skipped: " + n));   // 3, 2, 6

        nums.stream()
                .peek(n -> System.out.println("Peeking at: " + n))   // for debugging, runs for each element
                .filter(n -> n % 2 == 0)
                .forEach(n -> System.out.println("Result: " + n));
    }
}