package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSUSR01Y — Security user record (matches COBOL CSUSR01Y.cpy).
 */
class CSUSR01YTest {

    @Test
    void defaultValues() {
        CSUSR01Y u = new CSUSR01Y();
        assertEquals("", u.getSecUsrId());
        assertEquals("", u.getSecUsrFname());
        assertEquals("", u.getSecUsrLname());
        assertEquals("", u.getSecUsrPwd());
        assertEquals("", u.getSecUsrType());
    }

    @Test
    void settersAndGetters() {
        CSUSR01Y u = new CSUSR01Y();
        u.setSecUsrId("USER0001");
        u.setSecUsrFname("JOHN");
        u.setSecUsrLname("DOE");
        u.setSecUsrPwd("PASSWORD");
        u.setSecUsrType("A");
        assertEquals("USER0001", u.getSecUsrId());
        assertEquals("JOHN", u.getSecUsrFname());
        assertEquals("DOE", u.getSecUsrLname());
        assertEquals("PASSWORD", u.getSecUsrPwd());
        assertEquals("A", u.getSecUsrType());
    }

    @Test
    void adminUserType() {
        CSUSR01Y u = new CSUSR01Y();
        u.setSecUsrType("A");
        assertEquals("A", u.getSecUsrType());
    }

    @Test
    void regularUserType() {
        CSUSR01Y u = new CSUSR01Y();
        u.setSecUsrType("U");
        assertEquals("U", u.getSecUsrType());
    }
}
