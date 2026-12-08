package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class StreamBasics {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Old ways to loop (still valid, just not stream style)
        for (int i = 0; i < nums.size(); i++) {
            System.out.println(nums.get(i));
        }
        for (int n : nums) {
            System.out.println(n);
        }

        // forEach() is a method of the List/Collection interface itself (Java 8+), no stream needed
        nums.forEach(n -> System.out.println(n));

        // Creating a stream FROM the list
        Stream<Integer> s1 = nums.stream();

        // filter() is an INTERMEDIATE operation — returns a NEW stream, does not touch s1 or nums
        Stream<Integer> s2 = s1.filter(n -> n % 2 == 0);

        // s1.forEach(n -> System.out.println(n));
        // ERROR if uncommented: IllegalStateException: stream has already been operated upon or closed
        // WHY: calling .filter() on s1 already "used up" s1 internally to build s2's pipeline

        s2.forEach(n -> System.out.println(n));   // 4, 2, 6 — this is fine, s2 has NOT been used yet

        System.out.println(nums);                  // [4, 5, 7, 3, 2, 6] — ORIGINAL LIST UNCHANGED
    }
}