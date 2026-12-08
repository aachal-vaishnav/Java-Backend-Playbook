package org.project.junit5learning;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReverseStringTest {
    @Test
    public void test(){
        ReverseString reverseString = new ReverseString();
        assertEquals("avaj",reverseString.reverseString("java"));
    }
    @Test
    public void test_MultiWord(){
        ReverseString reverseString = new ReverseString();
        assertEquals("ysae si avaj",reverseString.reverseString("java is easy"));
    }
    @Test
    public void test_MultiWord_N(){
        ReverseString reverseString = new ReverseString();
        assertNotEquals("ysae si avaj",reverseString.reverseString("java is easy"));
    }
    @Test
    public void test_true(){
        ReverseString reverseString = new ReverseString();
        assertTrue("Java".equals("Java"));
    }
    @Test
    public void test_false(){
        ReverseString reverseString = new ReverseString();
        assertFalse("Java".equals("java"));
    }
}