package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COADM01C — Admin Menu screen logic.
 * Matches COBOL COADM01C.cbl paragraphs:
 *   MAIN-PARA, PROCESS-ENTER-KEY, BUILD-ADMIN-OPTIONS,
 *   SEND-MENU-SCREEN, POPULATE-HEADER-INFO, RETURN-TO-PREV-SCREEN
 */
class COADM01CTest {

    @Test
    void adminMenuOptions_UsesCOADM02Y() {
        // COBOL: COPY COADM02Y — admin menu options from copybook
        assertEquals(6, COADM02Y.CDEMO_ADMIN_OPT_COUNT);
    }

    @Test
    void adminMenuOptions_AllProgramsCorrect() {
        String[] expectedPrograms = {
            "COUSR00C", "COUSR01C", "COUSR02C", "COUSR03C",
            "COTRTLIC", "COTRTUPC"
        };
        for (int i = 0; i < expectedPrograms.length; i++) {
            assertEquals(expectedPrograms[i], COADM02Y.getOption(i + 1).pgmName.trim(),
                    "Admin option " + (i + 1) + " program mismatch");
        }
    }

    @Test
    void adminMenuOptions_CorrectNames() {
        assertTrue(COADM02Y.getOption(1).optName.trim().contains("User List"));
        assertTrue(COADM02Y.getOption(2).optName.trim().contains("User Add"));
        assertTrue(COADM02Y.getOption(3).optName.trim().contains("User Update"));
        assertTrue(COADM02Y.getOption(4).optName.trim().contains("User Delete"));
        assertTrue(COADM02Y.getOption(5).optName.trim().contains("Transaction Type List"));
        assertTrue(COADM02Y.getOption(6).optName.trim().contains("Transaction Type Maintenance"));
    }

    @Test
    void classExists() {
        assertDoesNotThrow(() -> Class.forName("com.cardemo.cbl.COADM01C"));
    }
}
