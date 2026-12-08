package org.project.junit5learning;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ShapesTest {
    @Test
    public void testAreaSquare(){
        Shapes shape = new Shapes();
        assertEquals(576,shape.areaSquare(24));
    }
}