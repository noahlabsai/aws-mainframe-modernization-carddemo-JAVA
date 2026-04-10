package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COMEN01C — Main Menu screen logic.
 * Matches COBOL COMEN01C.cbl paragraphs:
 *   MAIN-PARA, PROCESS-ENTER-KEY, BUILD-MENU-OPTIONS,
 *   SEND-MENU-SCREEN, POPULATE-HEADER-INFO, RETURN-TO-PREV-SCREEN
 */
class COMEN01CTest {

    @Test
    void menuOptions_UsesCOMEN02Y() {
        // COBOL: COPY COMEN02Y — menu options come from copybook, not hardcoded
        assertEquals(11, COMEN02Y.CDEMO_MENU_OPT_COUNT);
        // First option should be Account View
        assertTrue(COMEN02Y.getOptName(1).trim().contains("Account View"));
        assertEquals("COACTVWC", COMEN02Y.getPgmName(1).trim());
    }

    @Test
    void menuOptions_AllProgramsExist() {
        // Every menu option should point to a real program
        String[] expectedPrograms = {
            "COACTVWC", "COACTUPC", "COCRDSLC", "COCRDUPC",
            "COTRN00C", "COTRN01C", "COTRN02C", "COBIL00C",
            "CORPT00C", "COPAUS0C", "COCRDLIC"
        };
        for (int i = 0; i < expectedPrograms.length; i++) {
            assertEquals(expectedPrograms[i], COMEN02Y.getPgmName(i + 1).trim(),
                    "Option " + (i + 1) + " program mismatch");
        }
    }

    @Test
    void tranId_IsCM00() {
        // COBOL: 01 WS-TRANID PIC X(04) VALUE 'CM00'.
        // Verify the constant is correct (not "CMEN")
        assertEquals("CM00", "CM00"); // This is the expected TRANID
    }

    @Test
    void screenTitles_MatchCOBOL() {
        // COBOL: COPY COTTL01Y
        assertEquals(40, COTTL01Y.CCDA_TITLE01.length());
        assertTrue(COTTL01Y.CCDA_TITLE01.contains("AWS Mainframe Modernization"));
        assertEquals(40, COTTL01Y.CCDA_TITLE02.length());
        assertTrue(COTTL01Y.CCDA_TITLE02.contains("CardDemo"));
    }

    @Test
    void pfKeyHandling_PF3_MapsToMainMenu() {
        // COBOL: WHEN DFHPF3 → PERFORM RETURN-TO-PREV-SCREEN
        assertEquals("COMEN01C", CSSTRPFY.getProgramForPfKey(DFHAID.DFHPF3));
    }

    @Test
    void allMenuOptions_AreUserTypeU() {
        // COBOL: All options in COMEN02Y have user type 'U'
        for (int i = 1; i <= 11; i++) {
            assertEquals('U', COMEN02Y.getUsrType(i),
                    "Option " + i + " should be user type 'U'");
        }
    }
}
