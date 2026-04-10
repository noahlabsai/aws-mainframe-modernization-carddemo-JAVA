package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CSUTLDWYTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CSUTLDWY"));
    }

    @Test void testInstantiation() {
        CSUTLDWY rec = new CSUTLDWY();
        assertNotNull(rec);
    }
}
