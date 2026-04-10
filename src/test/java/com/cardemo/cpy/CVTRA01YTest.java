package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVTRA01YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVTRA01Y"));
    }

    @Test void testInstantiation() {
        CVTRA01Y rec = new CVTRA01Y();
        assertNotNull(rec);
    }
}
