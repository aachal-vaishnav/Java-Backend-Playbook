package arr;

import java.util.Arrays;

public class SortArrayPerform {
    public int[] sortArray1(int[] arr){
        for (int i = 0; i < 100000; i++) {
            Arrays.sort(arr);
        }
        return arr;
    }
}
