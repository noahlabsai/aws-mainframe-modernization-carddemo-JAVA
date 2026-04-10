package com.cardemo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CustomerRecord — matches COBOL CVCUS01Y.cpy customer record structure.
 */
class CustomerRecordTest {

    @Test
    void defaultValues() {
        CustomerRecord c = new CustomerRecord();
        assertEquals(0L, c.getCustId());
        assertEquals("", c.getCustFname());
        assertEquals("", c.getCustLname());
    }

    @Test
    void settersAndGetters() {
        CustomerRecord c = new CustomerRecord();
        c.setCustId(1000001L);
        c.setCustFname("JOHN");
        c.setCustMname("Q");
        c.setCustLname("PUBLIC");
        c.setCustAddrLine1("123 MAIN ST");
        c.setCustAddrLine2("APT 4B");
        c.setCustAddrLine3("");
        c.setCustAddrStateCd("NY");
        c.setCustAddrZip("10001");
        c.setCustAddrCountryCd("US");
        c.setCustPhoneNum1("2125551234");
        c.setCustPhoneNum2("2125555678");
        c.setCustSsn(123456789);
        c.setCustGovtIssuedId("DL12345678");
        c.setCustDobCcyymmdd("19800115");
        c.setCustEftAcctId("CHECKING001");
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
        assertEquals("DL12345678", c.getCustGovtIssuedId());
        assertEquals("19800115", c.getCustDobCcyymmdd());
        assertEquals("CHECKING001", c.getCustEftAcctId());
        assertEquals(750, c.getCustFicoCreditScore());
    }

    @Test
    void equalsAndHashCode() {
        CustomerRecord c1 = new CustomerRecord();
        c1.setCustId(1000001L);
        CustomerRecord c2 = new CustomerRecord();
        c2.setCustId(1000001L);
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }
}
