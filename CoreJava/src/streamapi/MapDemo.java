package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class MapDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Way 1: Function as a full anonymous class
        Function<Integer, Integer> fun1 = new Function<Integer, Integer>() {
            @Override
            public Integer apply(Integer n) {
                return n * 2;
            }
        };

        // Way 2: Function as a lambda
        Function<Integer, Integer> fun2 = n -> n * 2;

        nums.stream()
                .map(fun1)
                .forEach(n -> System.out.println("Doubled (via object): " + n));

        nums.stream()
                .map(n -> n * 2)
                .forEach(n -> System.out.println("Doubled (inline): " + n));

        // map() can change the TYPE too — Integer -> String
        nums.stream()
                .map(n -> "Number-" + n)
                .forEach(s -> System.out.println(s));   // Number-4, Number-5, ...

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original untouched
    }
}
