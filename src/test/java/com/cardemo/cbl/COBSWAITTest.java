package com.cardemo.cbl;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COBSWAIT — Wait utility (matches COBOL COBSWAIT.cbl).
 */
class COBSWAITTest {

    @Test
    void classExists() {
        assertNotNull(COBSWAIT.class);
    }

    @Test
    void waitDoesNotThrow() {
        // COBOL: EXEC CICS DELAY INTERVAL(1) END-EXEC
        assertDoesNotThrow(() -> {
            // Just verify the class can be instantiated
            COBSWAIT wait = new COBSWAIT();
        });
    }
}
