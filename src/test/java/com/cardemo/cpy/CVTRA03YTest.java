package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVTRA03YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVTRA03Y"));
    }

    @Test void testInstantiation() {
        CVTRA03Y rec = new CVTRA03Y();
        assertNotNull(rec);
    }
}
