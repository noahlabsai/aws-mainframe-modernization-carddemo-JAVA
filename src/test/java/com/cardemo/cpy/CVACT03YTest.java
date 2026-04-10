package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CVACT03Y — Card cross-reference record (matches COBOL CVACT03Y.cpy).
 */
class CVACT03YTest {

    @Test
    void defaultValues() {
        CVACT03Y x = new CVACT03Y();
        assertEquals("", x.getXrefCardNum());
        assertEquals("", x.getXrefAcctId());
        assertEquals("", x.getXrefCustId());
    }

    @Test
    void settersAndGetters() {
        CVACT03Y x = new CVACT03Y();
        x.setXrefCardNum("4111111111111111");
        x.setXrefAcctId("00012345678");
        x.setXrefCustId("0001000001");
        assertEquals("4111111111111111", x.getXrefCardNum());
        assertEquals("00012345678", x.getXrefAcctId());
        assertEquals("0001000001", x.getXrefCustId());
    }
}
