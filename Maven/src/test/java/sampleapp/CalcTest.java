package sampleapp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CalcTest {
    @Test
    void testCalc() {
        // jar for JUnit comes from the dependency we added in pom.xml
        Calculation calc = new Calculation();
        int aRes = calc.divide(10, 5);   // actual result
        int eRes = 2;                    // expected result

        // static import from the JUnit library; compares expected vs actual
        assertEquals(eRes, aRes);
    }
}
// Result: 1 test passed
