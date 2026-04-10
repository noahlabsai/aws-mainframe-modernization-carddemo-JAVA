package com.cardemo.app_transaction_type_db2.cbl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COTRTLICTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName(
            "com.cardemo.app_transaction_type_db2.cbl.COTRTLIC"));
    }
}
