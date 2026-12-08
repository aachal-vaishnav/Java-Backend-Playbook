package org.project.junit5learning;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CalcTest {
    @Test
    public void testDivide() {
        Calc calc = new Calc();
        int actualRes = calc.divide(10,2);
        int expectRes = 5;
        assertEquals(expectRes,actualRes);
    }
}