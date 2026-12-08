package streamapi;

import java.util.Arrays;
import java.util.List;

public class FilterMapReduceDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        int result = nums.stream()
                .filter(n -> n % 2 == 0)    // keep even: 4, 2, 6
                .map(n -> n * 2)            // double them: 8, 4, 12
                .reduce(0, (c, e) -> c + e); // sum them: 0+8=8, 8+4=12, 12+12=24

        System.out.println(result);   // 24

        System.out.println(nums);     // [4, 5, 7, 3, 2, 6] — original list unchanged throughout
    }
}
