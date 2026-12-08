
package service;

import doa.JavaCourse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseCourseTest {

    @Test
    void proceedWithCourse() {
        PurchaseCourse purchaseCourse = new PurchaseCourse();
        boolean status = purchaseCourse.proceedWithCourse(new JavaCourse());
        assertTrue(status);//true
        assertFalse(status);
    }
    @Test
    void proceedWithCourseFalse() {
        PurchaseCourse purchaseCourse = new PurchaseCourse();
        boolean status = purchaseCourse.proceedWithCourse(new JavaCourse());
        assertFalse(status);//true pass so test case will fail
    }
}