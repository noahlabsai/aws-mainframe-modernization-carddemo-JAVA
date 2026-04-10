package com.cardemo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CardXrefRecord — matches COBOL CVACT03Y.cpy cross-reference record.
 */
class CardXrefRecordTest {

    @Test
    void defaultValues() {
        CardXrefRecord x = new CardXrefRecord();
        assertEquals(0L, x.getXrefCardNum());
        assertEquals("", x.getXrefAcctId());
        assertEquals("", x.getXrefCustId());
    }

    @Test
    void settersAndGetters() {
        CardXrefRecord x = new CardXrefRecord();
        x.setXrefCardNum(4111111111111111L);
        x.setXrefAcctId("00012345678");
        x.setXrefCustId("0001000001");
        assertEquals(4111111111111111L, x.getXrefCardNum());
        assertEquals("00012345678", x.getXrefAcctId());
        assertEquals("0001000001", x.getXrefCustId());
    }

    @Test
    void equalsAndHashCode() {
        CardXrefRecord x1 = new CardXrefRecord();
        x1.setXrefCardNum(4111111111111111L);
        CardXrefRecord x2 = new CardXrefRecord();
        x2.setXrefCardNum(4111111111111111L);
        assertEquals(x1, x2);
        assertEquals(x1.hashCode(), x2.hashCode());
    }
}
