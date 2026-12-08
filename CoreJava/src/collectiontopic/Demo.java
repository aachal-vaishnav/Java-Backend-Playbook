package collectiontopic;

import java.util.*;

public class Demo {
    public static void main(String[] args) {
        Collection<Integer> nums = new ArrayList<>();
        nums.add(10);nums.add(20);nums.add(30);nums.add(40);nums.add(50);
        for(int n: nums) System.out.println(n);
        System.out.println(nums);

        Set<Integer> set = new HashSet<>();
        set.add(10);set.add(20);set.add(30);set.add(40);set.add(50);
        for(int n: set) System.out.println(n);
        System.out.println(set);

        Set<Integer> tSet = new TreeSet<>();
        tSet.add(10);tSet.add(20);tSet.add(30);tSet.add(40);tSet.add(50);
        for(int n: tSet) System.out.println(n);
        System.out.println(tSet);

        Iterator<Integer> values = nums.iterator();

        while(values.hasNext()){
            System.out.println(values.next());
        }
    }
}