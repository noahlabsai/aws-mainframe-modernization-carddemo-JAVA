package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COMEN02Y copybook translation.
 * Verifies menu options match original COBOL COMEN02Y.cpy exactly.
 */
class COMEN02YTest {

    @Test
    void menuOptionCountIs11() {
        assertEquals(11, COMEN02Y.CDEMO_MENU_OPT_COUNT);
    }

    @Test
    void option1IsAccountView() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(1);
        assertEquals(1, opt.optNum);
        assertEquals("Account View", opt.optName.trim());
        assertEquals("COACTVWC", opt.pgmName.trim());
    }

    @Test
    void option2IsAccountUpdate() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(2);
        assertEquals("Account Update", opt.optName.trim());
        assertEquals("COACTUPC", opt.pgmName.trim());
    }

    @Test
    void option3IsCreditCardList() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(3);
        assertEquals("Credit Card List", opt.optName.trim());
        assertEquals("COCRDLIC", opt.pgmName.trim());
    }

    @Test
    void option4IsCreditCardView() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(4);
        assertEquals("Credit Card View", opt.optName.trim());
        assertEquals("COCRDSLC", opt.pgmName.trim());
    }

    @Test
    void option5IsCreditCardUpdate() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(5);
        assertEquals("Credit Card Update", opt.optName.trim());
        assertEquals("COCRDUPC", opt.pgmName.trim());
    }

    @Test
    void option6IsTransactionList() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(6);
        assertEquals("Transaction List", opt.optName.trim());
        assertEquals("COTRN00C", opt.pgmName.trim());
    }

    @Test
    void option7IsTransactionView() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(7);
        assertEquals("Transaction View", opt.optName.trim());
        assertEquals("COTRN01C", opt.pgmName.trim());
    }

    @Test
    void option8IsTransactionAdd() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(8);
        assertEquals("Transaction Add", opt.optName.trim());
        assertEquals("COTRN02C", opt.pgmName.trim());
    }

    @Test
    void option9IsBillPayment() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(9);
        assertEquals("Bill Payment", opt.optName.trim());
        assertEquals("COBIL00C", opt.pgmName.trim());
    }

    @Test
    void option10IsPendingAuth() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(10);
        assertEquals("Pending Auth", opt.optName.trim());
        assertEquals("COPAUS0C", opt.pgmName.trim());
    }

    @Test
    void option11IsReportSubmit() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(11);
        assertEquals("Report Submit", opt.optName.trim());
        assertEquals("CORPT00C", opt.pgmName.trim());
    }

    @Test
    void outOfRangeReturnsNull() {
        assertNull(COMEN02Y.getOption(0));
        assertNull(COMEN02Y.getOption(12));
        assertNull(COMEN02Y.getOption(-1));
    }
}
