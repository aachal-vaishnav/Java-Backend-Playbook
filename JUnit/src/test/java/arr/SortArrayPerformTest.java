package arr;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class SortArrayPerformTest {

    @Test
    void sortArray1() {
        //test performance of unit
        SortArrayPerform sort = new SortArrayPerform();
        int[] unsort = {3,12,45,1,6,8};
        //timeout,supplier
        //if particular method take 10 millis it will pass either fail
        assertTimeout(Duration.ofMillis(10),()->sort.sortArray1(unsort));
    }
}