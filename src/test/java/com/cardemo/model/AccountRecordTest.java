package com.cardemo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

/**
 * Tests for AccountRecord — verifies field structure matches COBOL CVACT01Y.cpy.
 * COBOL: ACCT-ID PIC 9(11), ACCT-ACTIVE-STATUS PIC X(01),
 *        ACCT-CURR-BAL PIC S9(10)V99, ACCT-CREDIT-LIMIT PIC S9(10)V99, etc.
 */
class AccountRecordTest {

    @Test
    void defaultConstructor() {
        AccountRecord rec = new AccountRecord();
        assertNotNull(rec);
    }

    @Test
    void acctIdField() {
        AccountRecord rec = new AccountRecord();
        rec.setAcctId(80000001L);
        assertEquals(80000001L, rec.getAcctId());
    }

    @Test
    void acctActiveStatus() {
        AccountRecord rec = new AccountRecord();
        rec.setAcctActiveStatus("Y");
        assertEquals("Y", rec.getAcctActiveStatus());
    }

    @Test
    void balanceFieldsAreBigDecimal() {
        AccountRecord rec = new AccountRecord();
        rec.setAcctCurrBal(new BigDecimal("1234.56"));
        rec.setAcctCreditLimit(new BigDecimal("5000.00"));
        assertEquals(new BigDecimal("1234.56"), rec.getAcctCurrBal());
        assertEquals(new BigDecimal("5000.00"), rec.getAcctCreditLimit());
    }
}
