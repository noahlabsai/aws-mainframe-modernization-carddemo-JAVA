package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVEXPORTTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVEXPORT"));
    }

    @Test void testInstantiation() {
        CVEXPORT rec = new CVEXPORT();
        assertNotNull(rec);
    }
}
