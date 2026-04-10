package com.cardemo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SecUserData — verifies field structure matches COBOL COUSR01Y.cpy.
 * COBOL: SEC-USR-ID PIC X(08), SEC-USR-PWD PIC X(08),
 *        SEC-USR-FNAME PIC X(20), SEC-USR-LNAME PIC X(20),
 *        SEC-USR-TYPE PIC X(01)
 */
class SecUserDataTest {

    @Test
    void defaultConstructor() {
        SecUserData user = new SecUserData();
        assertNotNull(user);
    }

    @Test
    void userIdField() {
        SecUserData user = new SecUserData();
        user.setUserId("USER0001");
        assertEquals("USER0001", user.getUserId());
    }

    @Test
    void passwordField() {
        SecUserData user = new SecUserData();
        user.setPassword("PASS1234");
        assertEquals("PASS1234", user.getPassword());
    }

    @Test
    void userTypeField() {
        SecUserData user = new SecUserData();
        user.setUserType("A");
        assertEquals("A", user.getUserType());
    }

    @Test
    void nameFields() {
        SecUserData user = new SecUserData();
        user.setFirstName("JOHN");
        user.setLastName("DOE");
        assertEquals("JOHN", user.getFirstName());
        assertEquals("DOE", user.getLastName());
    }
}
