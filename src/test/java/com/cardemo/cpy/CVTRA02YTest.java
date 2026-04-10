package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVTRA02YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVTRA02Y"));
    }

    @Test void testInstantiation() {
        CVTRA02Y rec = new CVTRA02Y();
        assertNotNull(rec);
    }
}
