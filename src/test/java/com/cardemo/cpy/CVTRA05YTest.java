package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CVTRA05Y — Transaction record copybook (matches COBOL CVTRA05Y.cpy).
 */
class CVTRA05YTest {

    @Test
    void defaultValues() {
        CVTRA05Y t = new CVTRA05Y();
        assertEquals("", t.getTranId());
        assertEquals("", t.getTranTypeCd());
        assertEquals(0, t.getTranCatCd());
        assertEquals(BigDecimal.ZERO, t.getTranAmt());
        assertEquals("", t.getTranCardNum());
    }

    @Test
    void settersAndGetters() {
        CVTRA05Y t = new CVTRA05Y();
        t.setTranId("0000000001234567");
        t.setTranTypeCd("01");
        t.setTranCatCd(5001);
        t.setTranSource("ONLINE");
        t.setTranDesc("PURCHASE AT STORE");
        t.setTranAmt(new BigDecimal("99.99"));
        t.setTranCardNum("4111111111111111");
        t.setTranMerchId("MERCH001");
        t.setTranMerchName("ACME STORE");
        t.setTranMerchCity("NEW YORK");
        t.setTranMerchZip("10001");
        t.setTranOrigTs("2024-06-15-10.30.00.000000");

        assertEquals("0000000001234567", t.getTranId());
        assertEquals("01", t.getTranTypeCd());
        assertEquals(5001, t.getTranCatCd());
        assertEquals("ONLINE", t.getTranSource());
        assertEquals("PURCHASE AT STORE", t.getTranDesc());
        assertEquals(new BigDecimal("99.99"), t.getTranAmt());
        assertEquals("4111111111111111", t.getTranCardNum());
        assertEquals("MERCH001", t.getTranMerchId());
        assertEquals("ACME STORE", t.getTranMerchName());
        assertEquals("NEW YORK", t.getTranMerchCity());
        assertEquals("10001", t.getTranMerchZip());
        assertEquals("2024-06-15-10.30.00.000000", t.getTranOrigTs());
    }
}
