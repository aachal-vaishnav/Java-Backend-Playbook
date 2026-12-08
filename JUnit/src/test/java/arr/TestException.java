package arr;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TestException {
    @Test
    void testSortArr_Exception(){
        //test case should pass if there is exception and fail if not
//        try {
//            SortArray sort = new SortArray();
//            int[] unsort = null;
//            sort.sortArray(unsort);
//            int[] sortArr = sort.sortArray(unsort);
//            for (int ele : sortArr) {
//                System.out.print(ele + " ");
//            }
//            System.out.println("Statement below exception");
//            fail();//explicitly fail test
//        }catch (NullPointerException e){
//            System.out.println("Array is Null");
//        }
        SortArray sort = new SortArray();
        int[] unsort = null;//{1,5,2,3,4}
        assertThrows(NullPointerException.class, ()-> sort.sortArray(unsort));
    }
}