package com.cardemo.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DailyTransactionRecord — matches COBOL CVTRA04Y.cpy daily transaction.
 */
class DailyTransactionRecordTest {

    @Test
    void defaultValues() {
        DailyTransactionRecord r = new DailyTransactionRecord();
        assertNotNull(r);
    }

    @Test
    void settersAndGetters() {
        DailyTransactionRecord r = new DailyTransactionRecord();
        r.setDalytranId("0000000001234567");
        r.setDalytranTypeCd("01");
        r.setDalytranCatCd(5001);
        r.setDalytranSource("ONLINE");
        r.setDalytranDesc("PURCHASE AT STORE");
        r.setDalytranAmt(new BigDecimal("99.99"));
        r.setDalytranCardNum("4111111111111111");
        r.setDalytranMerchId("MERCH001");
        r.setDalytranMerchName("ACME STORE");
        r.setDalytranMerchCity("NEW YORK");
        r.setDalytranMerchZip("10001");
        r.setDalytranOrigTs("2024-06-15-10.30.00.000000");

        assertEquals("0000000001234567", r.getDalytranId());
        assertEquals("01", r.getDalytranTypeCd());
        assertEquals(5001, r.getDalytranCatCd());
        assertEquals("ONLINE", r.getDalytranSource());
        assertEquals("PURCHASE AT STORE", r.getDalytranDesc());
        assertEquals(new BigDecimal("99.99"), r.getDalytranAmt());
        assertEquals("4111111111111111", r.getDalytranCardNum());
    }
}
