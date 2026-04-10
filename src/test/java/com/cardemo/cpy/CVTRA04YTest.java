package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVTRA04YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVTRA04Y"));
    }

    @Test void testInstantiation() {
        CVTRA04Y rec = new CVTRA04Y();
        assertNotNull(rec);
    }
}
