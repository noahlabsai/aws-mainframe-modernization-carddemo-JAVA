package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COADM02Y — Admin Menu Options (matches COBOL COADM02Y.cpy exactly).
 */
class COADM02YTest {

    @Test
    void optCountIs6() {
        assertEquals(6, COADM02Y.CDEMO_ADMIN_OPT_COUNT);
    }

    @Test
    void option1_UserList() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(1);
        assertNotNull(opt);
        assertEquals(1, opt.optNum);
        assertTrue(opt.optName.trim().equals("User List (Security)"));
        assertTrue(opt.pgmName.trim().equals("COUSR00C"));
    }

    @Test
    void option2_UserAdd() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(2);
        assertNotNull(opt);
        assertEquals(2, opt.optNum);
        assertTrue(opt.optName.trim().equals("User Add (Security)"));
        assertTrue(opt.pgmName.trim().equals("COUSR01C"));
    }

    @Test
    void option3_UserUpdate() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(3);
        assertNotNull(opt);
        assertTrue(opt.optName.trim().equals("User Update (Security)"));
        assertTrue(opt.pgmName.trim().equals("COUSR02C"));
    }

    @Test
    void option4_UserDelete() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(4);
        assertNotNull(opt);
        assertTrue(opt.optName.trim().equals("User Delete (Security)"));
        assertTrue(opt.pgmName.trim().equals("COUSR03C"));
    }

    @Test
    void option5_TranTypeList() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(5);
        assertNotNull(opt);
        assertTrue(opt.optName.trim().contains("Transaction Type List"));
        assertTrue(opt.pgmName.trim().equals("COTRTLIC"));
    }

    @Test
    void option6_TranTypeMaint() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(6);
        assertNotNull(opt);
        assertTrue(opt.optName.trim().contains("Transaction Type Maintenance"));
        assertTrue(opt.pgmName.trim().equals("COTRTUPC"));
    }

    @Test
    void outOfRange_ReturnsNull() {
        assertNull(COADM02Y.getOption(0));
        assertNull(COADM02Y.getOption(7));
        assertNull(COADM02Y.getOption(-1));
    }

    @Test
    void optNameIsPaddedTo35() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(1);
        assertEquals(35, opt.optName.length());
    }

    @Test
    void pgmNameIsPaddedTo8() {
        COADM02Y.AdminOption opt = COADM02Y.getOption(1);
        assertEquals(8, opt.pgmName.length());
    }
}
