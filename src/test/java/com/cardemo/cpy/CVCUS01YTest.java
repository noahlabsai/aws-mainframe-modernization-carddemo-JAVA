package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CVCUS01Y — Customer record copybook (matches COBOL CVCUS01Y.cpy).
 */
class CVCUS01YTest {

    @Test
    void defaultValues() {
        CVCUS01Y c = new CVCUS01Y();
        assertEquals(0L, c.getCustId());
        assertEquals("", c.getCustFname());
        assertEquals("", c.getCustLname());
    }

    @Test
    void settersAndGetters() {
        CVCUS01Y c = new CVCUS01Y();
        c.setCustId(1000001L);
        c.setCustFname("JOHN");
        c.setCustMname("Q");
        c.setCustLname("PUBLIC");
        c.setCustAddrLine1("123 MAIN ST");
        c.setCustAddrStateCd("NY");
        c.setCustAddrZip("10001");
        c.setCustAddrCountryCd("US");
        c.setCustPhoneNum1("2125551234");
        c.setCustSsn(123456789);
        c.setCustDobCcyymmdd("19800115");
        c.setCustFicoCreditScore(750);

        assertEquals(1000001L, c.getCustId());
        assertEquals("JOHN", c.getCustFname());
        assertEquals("Q", c.getCustMname());
        assertEquals("PUBLIC", c.getCustLname());
        assertEquals("123 MAIN ST", c.getCustAddrLine1());
        assertEquals("NY", c.getCustAddrStateCd());
        assertEquals("10001", c.getCustAddrZip());
        assertEquals("US", c.getCustAddrCountryCd());
        assertEquals("2125551234", c.getCustPhoneNum1());
        assertEquals(123456789, c.getCustSsn());
        assertEquals("19800115", c.getCustDobCcyymmdd());
        assertEquals(750, c.getCustFicoCreditScore());
    }
}
