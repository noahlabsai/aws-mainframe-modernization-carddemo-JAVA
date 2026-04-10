package com.cardemo.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for TranCatBalRecord — matches COBOL CVTRA06Y.cpy transaction category balance.
 */
class TranCatBalRecordTest {

    @Test
    void defaultValues() {
        TranCatBalRecord r = new TranCatBalRecord();
        assertEquals(0L, r.getTrancatAcctId());
        assertEquals(0, r.getTrancatTypeCd());
        assertEquals(0, r.getTrancatCd());
        assertEquals(BigDecimal.ZERO, r.getTrancatBal());
    }

    @Test
    void settersAndGetters() {
        TranCatBalRecord r = new TranCatBalRecord();
        r.setTrancatAcctId(12345678901L);
        r.setTrancatTypeCd(1);
        r.setTrancatCd(5001);
        r.setTrancatBal(new BigDecimal("1234.56"));
        assertEquals(12345678901L, r.getTrancatAcctId());
        assertEquals(1, r.getTrancatTypeCd());
        assertEquals(5001, r.getTrancatCd());
        assertEquals(new BigDecimal("1234.56"), r.getTrancatBal());
    }
}
