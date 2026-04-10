package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for COCOM01Y (COMMAREA) translation.
 * Verifies field structure matches original COBOL COCOM01Y.cpy.
 */
class COCOM01YTest {

    @Test
    void defaultValuesAreEmpty() {
        COCOM01Y ca = new COCOM01Y();
        assertEquals("", ca.getCdemoFromTranid());
        assertEquals("", ca.getCdemoFromProgram());
        assertEquals("", ca.getCdemoToTranid());
        assertEquals("", ca.getCdemoToProgram());
        assertEquals("", ca.getCdemoUserId());
        assertEquals("", ca.getCdemoUserType());
    }

    @Test
    void pgmContextDefaultsToZero() {
        COCOM01Y ca = new COCOM01Y();
        assertEquals(0, ca.getCdemoPgmContext());
    }

    @Test
    void setAndGetTranids() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoFromTranid("CM00");
        ca.setCdemoToTranid("CA00");
        assertEquals("CM00", ca.getCdemoFromTranid());
        assertEquals("CA00", ca.getCdemoToTranid());
    }

    @Test
    void setAndGetPrograms() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoFromProgram("COMEN01C");
        ca.setCdemoToProgram("COACTVWC");
        assertEquals("COMEN01C", ca.getCdemoFromProgram());
        assertEquals("COACTVWC", ca.getCdemoToProgram());
    }

    @Test
    void setAndGetUserInfo() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoUserId("USER0001");
        ca.setCdemoUserType("U");
        assertEquals("USER0001", ca.getCdemoUserId());
        assertEquals("U", ca.getCdemoUserType());
    }

    @Test
    void adminUserTypeCheck() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoUserType("A");
        assertTrue(ca.isCdemoUsrtypAdmin());
        ca.setCdemoUserType("U");
        assertFalse(ca.isCdemoUsrtypAdmin());
    }

    @Test
    void pgmReenterFlag() {
        COCOM01Y ca = new COCOM01Y();
        // Default context is 0 (not reenter)
        assertEquals(0, ca.getCdemoPgmContext());
        ca.setCdemoPgmContext(1);
        assertEquals(1, ca.getCdemoPgmContext());
    }

    @Test
    void cu00SubgroupFields() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoCu00CustId(1000001L);
        ca.setCdemoCu00AcctId(80000001L);
        ca.setCdemoCu00CardNum("4111111111111111");
        assertEquals(1000001L, ca.getCdemoCu00CustId());
        assertEquals(80000001L, ca.getCdemoCu00AcctId());
        assertEquals("4111111111111111", ca.getCdemoCu00CardNum());
    }

    @Test
    void ct00SubgroupFields() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoCt00TranId("T0000001");
        assertEquals("T0000001", ca.getCdemoCt00TranId());
    }

    @Test
    void nullSafeSetters() {
        COCOM01Y ca = new COCOM01Y();
        ca.setCdemoFromTranid(null);
        assertEquals("", ca.getCdemoFromTranid());
        ca.setCdemoUserId(null);
        assertEquals("", ca.getCdemoUserId());
    }
}
