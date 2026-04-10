package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSMSG01Y — Common messages (matches COBOL CSMSG01Y.cpy).
 */
class CSMSG01YTest {

    @Test
    void thankYouMessage() {
        assertNotNull(CSMSG01Y.CCDA_MSG_THANK_YOU);
        assertTrue(CSMSG01Y.CCDA_MSG_THANK_YOU.contains("Thank you"));
        assertTrue(CSMSG01Y.CCDA_MSG_THANK_YOU.contains("CardDemo"));
        assertEquals(50, CSMSG01Y.CCDA_MSG_THANK_YOU.length());
    }

    @Test
    void invalidKeyMessage() {
        assertNotNull(CSMSG01Y.CCDA_MSG_INVALID_KEY);
        assertTrue(CSMSG01Y.CCDA_MSG_INVALID_KEY.contains("Invalid key"));
        assertEquals(50, CSMSG01Y.CCDA_MSG_INVALID_KEY.length());
    }
}
