package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DFHAID constants — verifies all CICS AID key values.
 */
class DFHAIDTest {

    @Test
    void enterKey() {
        assertEquals("ENTER", DFHAID.DFHENTER);
    }

    @Test
    void pfKeys() {
        assertEquals("PF1", DFHAID.DFHPF1);
        assertEquals("PF3", DFHAID.DFHPF3);
        assertEquals("PF7", DFHAID.DFHPF7);
        assertEquals("PF8", DFHAID.DFHPF8);
        assertEquals("PF12", DFHAID.DFHPF12);
        assertEquals("PF24", DFHAID.DFHPF24);
    }

    @Test
    void clearKey() {
        assertEquals("CLEAR", DFHAID.DFHCLEAR);
    }

    @Test
    void paKeys() {
        assertEquals("PA1", DFHAID.DFHPA1);
        assertEquals("PA2", DFHAID.DFHPA2);
        assertEquals("PA3", DFHAID.DFHPA3);
    }
}
