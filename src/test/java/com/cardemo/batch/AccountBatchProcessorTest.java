package com.cardemo.batch;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AccountBatchProcessorTest {

    @Test void testClassExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.batch.AccountBatchProcessor"));
    }
}
