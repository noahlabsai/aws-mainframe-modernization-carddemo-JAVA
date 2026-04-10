package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DFHBMSCA — BMS Screen Attribute constants (matches CICS DFHBMSCA copybook).
 */
class DFHBMSCATest {

    @Test
    void fieldAttributes_MatchCICSHexValues() {
        assertEquals((byte) 0x00, DFHBMSCA.DFHBMPEM);
        assertEquals((byte) 0xF0, DFHBMSCA.DFHBMPRO);
        assertEquals((byte) 0xF0, DFHBMSCA.DFHBMASK);
        assertEquals((byte) 0x40, DFHBMSCA.DFHBMUNP);
        assertEquals((byte) 0x50, DFHBMSCA.DFHBMUNN);
        assertEquals((byte) 0xF8, DFHBMSCA.DFHBMBRY);
        assertEquals((byte) 0x4C, DFHBMSCA.DFHBMDAR);
        assertEquals((byte) 0xC1, DFHBMSCA.DFHBMFSE);
    }

    @Test
    void colorConstants_AllPresent() {
        assertEquals("DEFAULT", DFHBMSCA.DFHDFLT);
        assertEquals("BLUE", DFHBMSCA.DFHBLUE);
        assertEquals("RED", DFHBMSCA.DFHRED);
        assertEquals("PINK", DFHBMSCA.DFHPINK);
        assertEquals("GREEN", DFHBMSCA.DFHGREEN);
        assertEquals("TURQUOISE", DFHBMSCA.DFHTURQ);
        assertEquals("YELLOW", DFHBMSCA.DFHYELLO);
        assertEquals("WHITE", DFHBMSCA.DFHWHITE);
    }

    @Test
    void highlightConstants_AllPresent() {
        assertEquals("OFF", DFHBMSCA.DFHOFF);
        assertEquals("BLINK", DFHBMSCA.DFHBLINK);
        assertEquals("REVERSE", DFHBMSCA.DFHREVRS);
        assertEquals("UNDERLINE", DFHBMSCA.DFHUNDLN);
    }
}
