package com.cardemo.cbl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COCRDLICTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cbl.COCRDLIC"));
    }

    @Test void testClassIsNotAbstract() throws Exception {
        Class<?> c = Class.forName("com.cardemo.cbl.COCRDLIC");
        assertFalse(java.lang.reflect.Modifier.isAbstract(c.getModifiers()));
    }

    @Test void testHasExecuteMethod() throws Exception {
        Class<?> c = Class.forName("com.cardemo.cbl.COCRDLIC");
        boolean found = false;
        for (var m : c.getDeclaredMethods()) {
            if (m.getName().equals("execute")) { found = true; break; }
        }
        assertTrue(found, "COCRDLIC should have an execute() method");
    }
}
