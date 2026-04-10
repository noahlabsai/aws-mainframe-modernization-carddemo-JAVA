package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CSTRAN01YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CSTRAN01Y"));
    }

    @Test void testInstantiation() {
        CSTRAN01Y rec = new CSTRAN01Y();
        assertNotNull(rec);
    }
}
