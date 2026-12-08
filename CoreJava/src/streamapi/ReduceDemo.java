package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ReduceDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // reduce(identity, accumulator): identity = starting value, accumulator = combining logic
        int sum = nums.stream()
                .reduce(0, (c, e) -> c + e);
        //             identity=0  c=carry (running result), e=current element
        System.out.println("Sum: " + sum);              // 27

        int product = nums.stream()
                .reduce(1, (c, e) -> c * e);   // identity 1 for multiplication
        System.out.println("Product: " + product);       // 5040

        int max = nums.stream()
                .reduce(Integer.MIN_VALUE, (c, e) -> c > e ? c : e);
        System.out.println("Max via reduce: " + max);     // 7

        // reduce() WITHOUT an identity value returns an Optional<T>
        // (because if the stream is EMPTY, there is no result to return)
        Optional<Integer> sumOpt = nums.stream().reduce((c, e) -> c + e);
        System.out.println(sumOpt.get());                 // 27
        System.out.println(sumOpt.isPresent());            // true

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original untouched
    }
}