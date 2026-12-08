package streamapi;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class CountMinMaxDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        long count = nums.stream()
                .filter(n -> n % 2 == 0)
                .count();
        System.out.println("Even count: " + count);          // 3

        Optional<Integer> min = nums.stream().min((a, b) -> a - b);
        Optional<Integer> max = nums.stream().max((a, b) -> a - b);
        System.out.println("Min: " + min.get());              // 2
        System.out.println("Max: " + max.get());               // 7
    }
}
