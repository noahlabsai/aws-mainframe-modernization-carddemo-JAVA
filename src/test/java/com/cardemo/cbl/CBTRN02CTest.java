package com.cardemo.cbl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CBTRN02CTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cbl.CBTRN02C"));
    }

    @Test void testHasExecuteMethod() throws Exception {
        Class<?> c = Class.forName("com.cardemo.cbl.CBTRN02C");
        boolean found = false;
        for (var m : c.getDeclaredMethods()) {
            if (m.getName().equals("execute")) { found = true; break; }
        }
        assertTrue(found, "CBTRN02C should have an execute() method");
    }
}
