package com.cardemo.cbl;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSUTLDTC — date utility translation.
 * Verifies date validation logic matches COBOL CSUTLDTC.cbl.
 */
class CSUTLDTC_Test {

    @Test
    void validDateReturnsZeroReturnCode() {
        String result = CSUTLDTC.validate("20240115", "CCYYMMDD");
        assertEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void invalidDateReturnsNonZeroReturnCode() {
        String result = CSUTLDTC.validate("20231329", "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void leapYearDateValid() {
        String result = CSUTLDTC.validate("20240229", "CCYYMMDD");
        assertEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void nonLeapYearFeb29Invalid() {
        String result = CSUTLDTC.validate("20230229", "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void classExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cbl.CSUTLDTC"));
    }
}
