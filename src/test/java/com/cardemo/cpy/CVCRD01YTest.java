package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CVCRD01Y — Card record copybook (matches COBOL CVCRD01Y.cpy).
 */
class CVCRD01YTest {

    @Test
    void defaultValues() {
        CVCRD01Y c = new CVCRD01Y();
        assertEquals(0L, c.getCardNum());
        assertEquals(0L, c.getCardAcctId());
        assertEquals("", c.getCardActiveStatus());
    }

    @Test
    void settersAndGetters() {
        CVCRD01Y c = new CVCRD01Y();
        c.setCardNum(4111111111111111L);
        c.setCardAcctId(12345678901L);
        c.setCardActiveStatus("Y");
        c.setCardCvvCd("123");
        c.setCardEmbossedName("JOHN DOE");
        c.setCardExpiraionDate("2025-12-31");
        assertEquals(4111111111111111L, c.getCardNum());
        assertEquals(12345678901L, c.getCardAcctId());
        assertEquals("Y", c.getCardActiveStatus());
        assertEquals("123", c.getCvvCd());
        assertEquals("JOHN DOE", c.getCardEmbossedName());
    }
}
