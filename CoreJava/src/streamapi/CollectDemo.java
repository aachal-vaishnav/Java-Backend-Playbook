package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CollectDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        List<Integer> evenList = nums.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
        System.out.println(evenList);        // [4, 2, 6]

        Set<Integer> evenSet = nums.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toSet());
        System.out.println(evenSet);         // [4, 2, 6] (order not guaranteed, Topic 10)

        String joined = nums.stream()
                .map(String::valueOf)         // method reference — same as n -> String.valueOf(n)
                .collect(Collectors.joining(", "));
        System.out.println(joined);          // 4, 5, 7, 3, 2, 6

        System.out.println(nums);            // original unchanged
    }
}