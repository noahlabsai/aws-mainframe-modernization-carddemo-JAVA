package com.cardemo.cbl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COUSR01CTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cbl.COUSR01C"));
    }

    @Test void testClassIsNotAbstract() throws Exception {
        Class<?> c = Class.forName("com.cardemo.cbl.COUSR01C");
        assertFalse(java.lang.reflect.Modifier.isAbstract(c.getModifiers()));
    }

    @Test void testHasExecuteMethod() throws Exception {
        Class<?> c = Class.forName("com.cardemo.cbl.COUSR01C");
        boolean found = false;
        for (var m : c.getDeclaredMethods()) {
            if (m.getName().equals("execute")) { found = true; break; }
        }
        assertTrue(found, "COUSR01C should have an execute() method");
    }
}
