package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CSLKPCDY_Test {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CSLKPCDY"));
    }

    @Test void testInstantiation() {
        CSLKPCDY rec = new CSLKPCDY();
        assertNotNull(rec);
    }
}
