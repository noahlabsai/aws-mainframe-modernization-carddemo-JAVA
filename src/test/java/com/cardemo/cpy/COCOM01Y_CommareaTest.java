package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for COCOM01Y — CARDDEMO-COMMAREA.
 * Verifies all fields match COBOL COCOM01Y.cpy structure.
 */
class COCOM01Y_CommareaTest {

    @Test
    void defaultValues_AllEmpty() {
        COCOM01Y c = new COCOM01Y();
        assertEquals("", c.getCdemoFromTranid());
        assertEquals("", c.getCdemoFromProgram());
        assertEquals("", c.getCdemoToTranid());
        assertEquals("", c.getCdemoToProgram());
        assertEquals("", c.getCdemoUserId());
        assertEquals("", c.getCdemoUserType());
        assertFalse(c.isCdemoUsrtypAdmin());
        assertFalse(c.isCdemoPgmReenter());
    }

    @Test
    void programNavigation() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoFromProgram("COSGN00C");
        c.setCdemoFromTranid("CS00");
        c.setCdemoToProgram("COMEN01C");
        c.setCdemoToTranid("CM00");
        assertEquals("COSGN00C", c.getCdemoFromProgram());
        assertEquals("CS00", c.getCdemoFromTranid());
        assertEquals("COMEN01C", c.getCdemoToProgram());
        assertEquals("CM00", c.getCdemoToTranid());
    }

    @Test
    void userType_Admin() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoUserType("A");
        assertTrue(c.isCdemoUsrtypAdmin());
    }

    @Test
    void userType_Regular() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoUserType("U");
        assertFalse(c.isCdemoUsrtypAdmin());
    }

    @Test
    void pgmReenter_Flag() {
        COCOM01Y c = new COCOM01Y();
        assertFalse(c.isCdemoPgmReenter());
        c.setCdemoPgmReenter(true);
        assertTrue(c.isCdemoPgmReenter());
        c.setCdemoPgmReenter(false);
        assertFalse(c.isCdemoPgmReenter());
    }

    @Test
    void pfKeyStorage() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoPfkEnter("03");
        assertEquals("03", c.getCdemoPfkEnter());
    }

    @Test
    void customerSubgroup_CU00() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoCu00CustId("0001000001");
        c.setCdemoCu00CustFname("JOHN");
        c.setCdemoCu00CustLname("DOE");
        assertEquals("0001000001", c.getCdemoCu00CustId());
        assertEquals("JOHN", c.getCdemoCu00CustFname());
        assertEquals("DOE", c.getCdemoCu00CustLname());
    }

    @Test
    void transactionSubgroup_CT00() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoCt00TranId("0000000001234567");
        c.setCdemoCt00CardNum("4111111111111111");
        assertEquals("0000000001234567", c.getCdemoCt00TranId());
        assertEquals("4111111111111111", c.getCdemoCt00CardNum());
    }

    @Test
    void accountSubgroup() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoAcctId("00012345678");
        c.setCdemoAcctStatus("Y");
        assertEquals("00012345678", c.getCdemoAcctId());
        assertEquals("Y", c.getCdemoAcctStatus());
    }

    @Test
    void cardSubgroup() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoCardNum("4111111111111111");
        assertEquals("4111111111111111", c.getCdemoCardNum());
    }

    @Test
    void lastMapAndMapset() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoLastMap("COACTUP");
        c.setCdemoLastMapset("COACTUP");
        assertEquals("COACTUP", c.getCdemoLastMap());
        assertEquals("COACTUP", c.getCdemoLastMapset());
    }

    @Test
    void pgmContext() {
        COCOM01Y c = new COCOM01Y();
        c.setCdemoPgmContext(0);
        assertEquals(0, c.getCdemoPgmContext());
        c.setCdemoPgmContext(1);
        assertEquals(1, c.getCdemoPgmContext());
    }
}
