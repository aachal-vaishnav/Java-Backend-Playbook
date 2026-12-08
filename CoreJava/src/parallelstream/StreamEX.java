package parallelstream;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StreamEX {
    public static void main(String[] args) {
        int size = 10_000;
        List<Integer> nums = new ArrayList<>(size);
        Random ran = new Random();

        for(int i=1; i<=size; i++) {
            int n = ran.nextInt(100);//upper bound
            nums.add(n);
        }
        int sum1 = nums.stream()
                .map(i->i*2)
                .reduce(0,(c,e)->c+e);
        System.out.println(sum1);

        long startSeq = System.currentTimeMillis();

        int sum2 = nums.stream()
                .map(i-> {
                    try {
                        Thread.sleep(1);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return i*2;
                })
                .mapToInt(i->i)
                .sum();

        System.out.println(sum2);
        long endSeq = System.currentTimeMillis();
        System.out.println(startSeq+" "+endSeq);//diff - 17

        long startPar = System.currentTimeMillis();
        int sum3 = nums.parallelStream()
                .map(i-> {
                    try {
                        Thread.sleep(1);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return i*2;
                })
                .mapToInt(i->i)
                .sum();

        System.out.println(sum3);
        long endPar = System.currentTimeMillis();
        System.out.println(startPar+" "+endPar); //diff - 5
    }
}