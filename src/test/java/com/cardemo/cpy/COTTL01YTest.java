package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COTTL01Y — Screen titles (matches COBOL COTTL01Y.cpy).
 */
class COTTL01YTest {

    @Test
    void title01_MatchesCOBOL() {
        assertEquals(40, COTTL01Y.CCDA_TITLE01.length());
        assertTrue(COTTL01Y.CCDA_TITLE01.contains("AWS Mainframe Modernization"));
    }

    @Test
    void title02_MatchesCOBOL() {
        assertEquals(40, COTTL01Y.CCDA_TITLE02.length());
        assertTrue(COTTL01Y.CCDA_TITLE02.contains("CardDemo"));
    }

    @Test
    void thankYou_MatchesCOBOL() {
        assertEquals(40, COTTL01Y.CCDA_THANK_YOU.length());
        assertTrue(COTTL01Y.CCDA_THANK_YOU.contains("Thank you"));
    }
}
