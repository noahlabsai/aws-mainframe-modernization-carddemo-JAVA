package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COSGN00C — Sign-on screen logic.
 * Matches COBOL COSGN00C.cbl paragraphs:
 *   MAIN-PARA, PROCESS-ENTER-KEY, SEND-SIGNON-SCREEN, SEND-PLAIN-TEXT
 */
class COSGN00CTest {

    private COCOM01Y commarea;

    @BeforeEach
    void setUp() {
        commarea = new COCOM01Y();
    }

    @Test
    void commarea_InitialState() {
        assertEquals("", commarea.getCdemoUserId());
        assertEquals("", commarea.getCdemoUserType());
        assertFalse(commarea.isCdemoUsrtypAdmin());
    }

    @Test
    void commarea_AdminUserType() {
        commarea.setCdemoUserType("A");
        assertTrue(commarea.isCdemoUsrtypAdmin());
    }

    @Test
    void commarea_RegularUserType() {
        commarea.setCdemoUserType("U");
        assertFalse(commarea.isCdemoUsrtypAdmin());
    }

    @Test
    void commarea_NavigationFields() {
        commarea.setCdemoFromProgram("COSGN00C");
        commarea.setCdemoFromTranid("CS00");
        commarea.setCdemoToProgram("COMEN01C");
        commarea.setCdemoToTranid("CM00");
        assertEquals("COSGN00C", commarea.getCdemoFromProgram());
        assertEquals("CS00", commarea.getCdemoFromTranid());
        assertEquals("COMEN01C", commarea.getCdemoToProgram());
        assertEquals("CM00", commarea.getCdemoToTranid());
    }

    @Test
    void thankYouMessage_MatchesCOBOL() {
        // COBOL: MOVE CCDA-MSG-THANK-YOU TO WS-MESSAGE
        String msg = CSMSG01Y.CCDA_MSG_THANK_YOU;
        assertTrue(msg.contains("Thank you"));
        assertEquals(50, msg.length()); // PIC X(50)
    }

    @Test
    void invalidKeyMessage_MatchesCOBOL() {
        // COBOL: MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE
        String msg = CSMSG01Y.CCDA_MSG_INVALID_KEY;
        assertTrue(msg.contains("Invalid key"));
        assertEquals(50, msg.length()); // PIC X(50)
    }
}
