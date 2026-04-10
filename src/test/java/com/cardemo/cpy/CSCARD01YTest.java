package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CSCARD01YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CSCARD01Y"));
    }

    @Test void testInstantiation() {
        CSCARD01Y rec = new CSCARD01Y();
        assertNotNull(rec);
    }
}
