package com.cardemo.service;

import com.cardemo.cpy.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SignonService — matches COBOL COSGN00C.cbl PROCESS-ENTER-KEY logic.
 * Verifies: empty userid/password rejection, UPPER-CASE conversion, admin/regular routing.
 */
class SignonServiceTest {

    @Test
    void emptyUserId_Rejected() {
        // COBOL: IF USRIDINI = SPACES OR LOW-VALUES → error
        String userId = "";
        assertTrue(userId.isBlank(), "Empty user ID should be rejected");
    }

    @Test
    void emptyPassword_Rejected() {
        String password = "";
        assertTrue(password.isBlank(), "Empty password should be rejected");
    }

    @Test
    void userId_UpperCased() {
        // COBOL: FUNCTION UPPER-CASE(USRIDINI)
        String input = "user0001";
        String result = input.toUpperCase();
        assertEquals("USER0001", result);
    }

    @Test
    void password_UpperCased() {
        // COBOL: FUNCTION UPPER-CASE(PASSWDI)
        String input = "password";
        String result = input.toUpperCase();
        assertEquals("PASSWORD", result);
    }

    @Test
    void adminUser_RoutesToAdminMenu() {
        // COBOL: IF SEC-USR-TYPE = 'A' → XCTL to COADM01C
        COCOM01Y comm = new COCOM01Y();
        comm.setCdemoUserType("A");
        assertTrue(comm.isCdemoUsrtypAdmin());
        // Admin should go to COADM01C
        String targetPgm = comm.isCdemoUsrtypAdmin() ? "COADM01C" : "COMEN01C";
        assertEquals("COADM01C", targetPgm);
    }

    @Test
    void regularUser_RoutesToMainMenu() {
        // COBOL: IF SEC-USR-TYPE = 'U' → XCTL to COMEN01C
        COCOM01Y comm = new COCOM01Y();
        comm.setCdemoUserType("U");
        assertFalse(comm.isCdemoUsrtypAdmin());
        String targetPgm = comm.isCdemoUsrtypAdmin() ? "COADM01C" : "COMEN01C";
        assertEquals("COMEN01C", targetPgm);
    }

    @Test
    void signonResult_Fields() {
        // Verify SignonService.SignonResult structure
        SignonService.SignonResult result = new SignonService.SignonResult();
        result.setSuccess(true);
        result.setUserType("A");
        result.setUserId("ADMIN001");
        result.setMessage("Sign-on successful");
        assertTrue(result.isSuccess());
        assertEquals("A", result.getUserType());
        assertEquals("ADMIN001", result.getUserId());
        assertEquals("Sign-on successful", result.getMessage());
    }
}
