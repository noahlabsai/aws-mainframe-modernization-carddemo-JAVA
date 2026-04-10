package com.cardemo.cpy;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COSTM01Test {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cpy.COSTM01"));
    }

    @Test void testInstantiation() {
        COSTM01 rec = new COSTM01();
        assertNotNull(rec);
    }
}
