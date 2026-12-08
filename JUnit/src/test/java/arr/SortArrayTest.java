package arr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SortArrayTest {

    @Test
    void sortArray() {
        SortArray sort = new SortArray();
        int[] exp = {1,2,3,4};
        int[] act = {2,3,1,4};
        sort.sortArray(act);
        assertArrayEquals(exp,act);
    }
}