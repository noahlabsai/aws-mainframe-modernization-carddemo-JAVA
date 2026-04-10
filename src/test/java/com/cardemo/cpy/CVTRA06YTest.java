package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CVTRA06YTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CVTRA06Y"));
    }

    @Test void testInstantiation() {
        CVTRA06Y rec = new CVTRA06Y();
        assertNotNull(rec);
    }
}
