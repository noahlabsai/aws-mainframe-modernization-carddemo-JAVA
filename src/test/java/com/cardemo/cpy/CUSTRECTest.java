package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class CUSTRECTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.CUSTREC"));
    }

    @Test void testInstantiation() {
        CUSTREC rec = new CUSTREC();
        assertNotNull(rec);
    }
}
