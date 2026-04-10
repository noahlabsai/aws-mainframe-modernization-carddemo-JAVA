package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CODATECN — Date condition names (matches COBOL CODATECN.cpy).
 * COBOL 88-level conditions for date validation results.
 */
class CODATECN_Test {

    @Test
    void classExists() {
        assertNotNull(CODATECN.class);
    }

    @Test
    void dateValid_Constant() {
        // COBOL: 88 DATE-IS-VALID VALUE 0
        assertEquals(0, CODATECN.DATE_IS_VALID);
    }

    @Test
    void dateInvalid_Constant() {
        // COBOL: 88 DATE-IS-INVALID VALUE 1
        assertEquals(1, CODATECN.DATE_IS_INVALID);
    }

    @Test
    void monthInvalid_Constant() {
        assertEquals(2, CODATECN.MONTH_IS_INVALID);
    }

    @Test
    void dayInvalid_Constant() {
        assertEquals(3, CODATECN.DAY_IS_INVALID);
    }

    @Test
    void yearInvalid_Constant() {
        assertEquals(4, CODATECN.YEAR_IS_INVALID);
    }
}
