package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVACT02YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVACT02Y"));
    }

    @Test void testInstantiation() {
        CVACT02Y rec = new CVACT02Y();
        assertNotNull(rec);
    }
}
