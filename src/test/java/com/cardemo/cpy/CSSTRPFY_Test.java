package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSSTRPFY — Store PF Key utility (matches COBOL CSSTRPFY.cpy).
 */
class CSSTRPFY_Test {

    @Test
    void storePfKey_Enter() {
        COCOM01Y comm = new COCOM01Y();
        CSSTRPFY.storePfKey(comm, DFHAID.DFHENTER);
        assertEquals("00", comm.getCdemoPfkEnter());
    }

    @Test
    void storePfKey_PF3() {
        COCOM01Y comm = new COCOM01Y();
        CSSTRPFY.storePfKey(comm, DFHAID.DFHPF3);
        assertEquals("03", comm.getCdemoPfkEnter());
    }

    @Test
    void storePfKey_PF7() {
        COCOM01Y comm = new COCOM01Y();
        CSSTRPFY.storePfKey(comm, DFHAID.DFHPF7);
        assertEquals("07", comm.getCdemoPfkEnter());
    }

    @Test
    void storePfKey_PF8() {
        COCOM01Y comm = new COCOM01Y();
        CSSTRPFY.storePfKey(comm, DFHAID.DFHPF8);
        assertEquals("08", comm.getCdemoPfkEnter());
    }

    @Test
    void storePfKey_Unknown() {
        COCOM01Y comm = new COCOM01Y();
        CSSTRPFY.storePfKey(comm, "UNKNOWN");
        assertEquals("99", comm.getCdemoPfkEnter());
    }
}
