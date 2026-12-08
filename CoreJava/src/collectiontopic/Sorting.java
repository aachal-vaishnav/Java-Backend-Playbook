package collectiontopic;

import java.util.*;

public class Sorting {
    public static void main(String[] args) {
        List<Integer> num = new ArrayList<>();
        num.add(100); num.add(23); num.add(123); num.add(88);

        Collections.sort(num);
        System.out.println(num);

        Comparator<Integer> comSort = new Comparator<Integer>() {
            @Override
            public int compare(Integer i, Integer j) {
                //based on last digit vale
                if(i%10 > j%10){
                    return 1;
                }else return -1;
            }
        };
        Collections.sort(num, comSort);
        System.out.println(num);
    }
}
