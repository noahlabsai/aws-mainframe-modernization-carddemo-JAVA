package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for COMEN02Y — Main Menu Options.
 * Verifies exact 1:1 match with COBOL COMEN02Y.cpy.
 * COBOL: 05 CDEMO-MENU-OPT-COUNT PIC 9(02) VALUE 11.
 */
class COMEN02Y_MenuTest {

    @Test
    void optCount_Is11() {
        assertEquals(11, COMEN02Y.CDEMO_MENU_OPT_COUNT);
    }

    @Test
    void option1_AccountView() {
        assertEquals(1, COMEN02Y.getOptNum(1));
        assertTrue(COMEN02Y.getOptName(1).trim().contains("Account View"));
        assertEquals("COACTVWC", COMEN02Y.getPgmName(1).trim());
        assertEquals('U', COMEN02Y.getUsrType(1));
    }

    @Test
    void option2_AccountUpdate() {
        assertEquals(2, COMEN02Y.getOptNum(2));
        assertTrue(COMEN02Y.getOptName(2).trim().contains("Account Update"));
        assertEquals("COACTUPC", COMEN02Y.getPgmName(2).trim());
        assertEquals('U', COMEN02Y.getUsrType(2));
    }

    @Test
    void option3_CreditCardView() {
        assertEquals(3, COMEN02Y.getOptNum(3));
        assertTrue(COMEN02Y.getOptName(3).trim().contains("Credit Card") ||
                   COMEN02Y.getOptName(3).trim().contains("Card View"));
        assertEquals("COCRDSLC", COMEN02Y.getPgmName(3).trim());
    }

    @Test
    void option4_CreditCardUpdate() {
        assertEquals(4, COMEN02Y.getOptNum(4));
        assertTrue(COMEN02Y.getOptName(4).trim().contains("Credit Card") ||
                   COMEN02Y.getOptName(4).trim().contains("Card Update"));
        assertEquals("COCRDUPC", COMEN02Y.getPgmName(4).trim());
    }

    @Test
    void option5_TransactionList() {
        assertEquals(5, COMEN02Y.getOptNum(5));
        assertTrue(COMEN02Y.getOptName(5).trim().contains("Transaction List"));
        assertEquals("COTRN00C", COMEN02Y.getPgmName(5).trim());
    }

    @Test
    void option6_TransactionView() {
        assertEquals(6, COMEN02Y.getOptNum(6));
        assertTrue(COMEN02Y.getOptName(6).trim().contains("Transaction View"));
        assertEquals("COTRN01C", COMEN02Y.getPgmName(6).trim());
    }

    @Test
    void option7_TransactionAdd() {
        assertEquals(7, COMEN02Y.getOptNum(7));
        assertTrue(COMEN02Y.getOptName(7).trim().contains("Transaction Add"));
        assertEquals("COTRN02C", COMEN02Y.getPgmName(7).trim());
    }

    @Test
    void option8_BillPayment() {
        assertEquals(8, COMEN02Y.getOptNum(8));
        assertTrue(COMEN02Y.getOptName(8).trim().contains("Bill Payment"));
        assertEquals("COBIL00C", COMEN02Y.getPgmName(8).trim());
    }

    @Test
    void option9_ReportSubmit() {
        assertEquals(9, COMEN02Y.getOptNum(9));
        assertTrue(COMEN02Y.getOptName(9).trim().contains("Report"));
        assertEquals("CORPT00C", COMEN02Y.getPgmName(9).trim());
    }

    @Test
    void option10_PendingAuth() {
        assertEquals(10, COMEN02Y.getOptNum(10));
        assertTrue(COMEN02Y.getOptName(10).trim().contains("Pending Auth"));
        assertEquals("COPAUS0C", COMEN02Y.getPgmName(10).trim());
    }

    @Test
    void option11_CreditCardList() {
        assertEquals(11, COMEN02Y.getOptNum(11));
        assertTrue(COMEN02Y.getOptName(11).trim().contains("Credit Card List"));
        assertEquals("COCRDLIC", COMEN02Y.getPgmName(11).trim());
    }

    @Test
    void option12_Filler() {
        // COBOL: 12th entry is filler (all zeros/spaces)
        assertEquals(0, COMEN02Y.getOptNum(12));
    }

    @Test
    void allOptionsAreUserType_U() {
        for (int i = 1; i <= 11; i++) {
            assertEquals('U', COMEN02Y.getUsrType(i),
                    "Option " + i + " should be user type 'U'");
        }
    }

    @Test
    void optNameLength_35() {
        for (int i = 1; i <= 11; i++) {
            assertEquals(35, COMEN02Y.getOptName(i).length(),
                    "Option " + i + " name should be 35 chars (PIC X(35))");
        }
    }

    @Test
    void pgmNameLength_8() {
        for (int i = 1; i <= 11; i++) {
            assertEquals(8, COMEN02Y.getPgmName(i).length(),
                    "Option " + i + " pgm name should be 8 chars (PIC X(08))");
        }
    }

    @Test
    void outOfRange_ReturnsFiller() {
        COMEN02Y.MenuOption opt = COMEN02Y.getOption(0);
        assertEquals(COMEN02Y.getOption(12).optNum, opt.optNum);
    }
}
