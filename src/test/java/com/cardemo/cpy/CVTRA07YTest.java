package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVTRA07YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVTRA07Y"));
    }

    @Test void testInstantiation() {
        CVTRA07Y rec = new CVTRA07Y();
        assertNotNull(rec);
    }
}
