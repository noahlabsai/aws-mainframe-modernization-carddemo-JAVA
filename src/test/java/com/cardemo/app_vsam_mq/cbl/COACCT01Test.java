package com.cardemo.app_vsam_mq.cbl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COACCT01Test {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName(
            "com.cardemo.app_vsam_mq.cbl.COACCT01"));
    }
}
