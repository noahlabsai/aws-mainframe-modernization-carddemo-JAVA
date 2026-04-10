package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CSUTLDPYTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CSUTLDPY"));
    }

    @Test void testInstantiation() {
        CSUTLDPY rec = new CSUTLDPY();
        assertNotNull(rec);
    }
}
