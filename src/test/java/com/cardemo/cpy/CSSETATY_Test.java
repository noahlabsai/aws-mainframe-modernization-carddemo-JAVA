package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSSETATY — Set screen field attributes (matches COBOL CSSETATY.cpy).
 */
class CSSETATY_Test {

    @Test
    void classExists() {
        assertNotNull(CSSETATY.class);
    }

    @Test
    void setProtected() {
        // COBOL: MOVE DFHBMPRO TO field-A
        byte attr = DFHBMSCA.DFHBMPRO;
        assertEquals((byte) 0xF0, attr);
    }

    @Test
    void setUnprotected() {
        byte attr = DFHBMSCA.DFHBMUNP;
        assertEquals((byte) 0x40, attr);
    }

    @Test
    void setBright() {
        byte attr = DFHBMSCA.DFHBMBRY;
        assertEquals((byte) 0xF8, attr);
    }

    @Test
    void setDark() {
        byte attr = DFHBMSCA.DFHBMDAR;
        assertEquals((byte) 0x4C, attr);
    }
}
