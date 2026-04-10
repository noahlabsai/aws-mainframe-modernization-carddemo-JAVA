package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CVACT01Y — Account record copybook (matches COBOL CVACT01Y.cpy).
 */
class CVACT01YTest {

    @Test
    void defaultValues() {
        CVACT01Y a = new CVACT01Y();
        assertEquals(0L, a.getAcctId());
        assertEquals("", a.getAcctActiveStatus());
        assertEquals(BigDecimal.ZERO, a.getAcctCurrBal());
        assertEquals(BigDecimal.ZERO, a.getAcctCreditLimit());
        assertEquals(BigDecimal.ZERO, a.getAcctCashCreditLimit());
    }

    @Test
    void settersAndGetters() {
        CVACT01Y a = new CVACT01Y();
        a.setAcctId(12345678901L);
        a.setAcctActiveStatus("Y");
        a.setAcctCurrBal(new BigDecimal("5000.00"));
        a.setAcctCreditLimit(new BigDecimal("10000.00"));
        a.setAcctCashCreditLimit(new BigDecimal("2000.00"));
        a.setAcctOpenDate("20200101");
        a.setAcctExpiraionDate("20251231");
        a.setAcctReissueDate("20230601");
        a.setAcctCurrCycCredit(new BigDecimal("500.00"));
        a.setAcctCurrCycDebit(new BigDecimal("300.00"));
        a.setAcctGroupId("GRP001");

        assertEquals(12345678901L, a.getAcctId());
        assertEquals("Y", a.getAcctActiveStatus());
        assertEquals(new BigDecimal("5000.00"), a.getAcctCurrBal());
        assertEquals(new BigDecimal("10000.00"), a.getAcctCreditLimit());
        assertEquals(new BigDecimal("2000.00"), a.getAcctCashCreditLimit());
        assertEquals("20200101", a.getAcctOpenDate());
        assertEquals("20251231", a.getAcctExpiraionDate());
        assertEquals("20230601", a.getAcctReissueDate());
        assertEquals(new BigDecimal("500.00"), a.getAcctCurrCycCredit());
        assertEquals(new BigDecimal("300.00"), a.getAcctCurrCycDebit());
        assertEquals("GRP001", a.getAcctGroupId());
    }

    @Test
    void balanceCalculation() {
        CVACT01Y a = new CVACT01Y();
        a.setAcctCurrBal(new BigDecimal("5000.00"));
        a.setAcctCreditLimit(new BigDecimal("10000.00"));
        // Available credit = limit - balance
        BigDecimal available = a.getAcctCreditLimit().subtract(a.getAcctCurrBal());
        assertEquals(new BigDecimal("5000.00"), available);
    }
}
