package com.cardemo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

/**
 * Tests for TransactionRecord — verifies field structure matches COBOL CVTRA05Y.cpy.
 * COBOL: TRAN-ID PIC X(16), TRAN-AMT PIC S9(10)V99, TRAN-TYPE-CD PIC X(02), etc.
 */
class TransactionRecordTest {

    @Test
    void defaultConstructor() {
        TransactionRecord rec = new TransactionRecord();
        assertNotNull(rec);
    }

    @Test
    void tranIdField() {
        TransactionRecord rec = new TransactionRecord();
        rec.setTranId("T000000000000001");
        assertEquals("T000000000000001", rec.getTranId());
    }

    @Test
    void tranAmountIsBigDecimal() {
        TransactionRecord rec = new TransactionRecord();
        rec.setTranAmt(new BigDecimal("99.99"));
        assertEquals(new BigDecimal("99.99"), rec.getTranAmt());
    }

    @Test
    void tranTypeCd() {
        TransactionRecord rec = new TransactionRecord();
        rec.setTranTypeCd("SA");
        assertEquals("SA", rec.getTranTypeCd());
    }

    @Test
    void tranCardNum() {
        TransactionRecord rec = new TransactionRecord();
        rec.setTranCardNum("4111111111111111");
        assertEquals("4111111111111111", rec.getTranCardNum());
    }
}
