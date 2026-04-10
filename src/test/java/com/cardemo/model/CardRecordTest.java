package com.cardemo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CardRecord — matches COBOL CVCRD01Y.cpy card record structure.
 */
class CardRecordTest {

    @Test
    void defaultValues() {
        CardRecord c = new CardRecord();
        assertEquals("", c.getCardActiveStatus());
        assertEquals(0L, c.getCardAcctId());
        assertEquals(0L, c.getCardNum());
    }

    @Test
    void settersAndGetters() {
        CardRecord c = new CardRecord();
        c.setCardNum(4111111111111111L);
        c.setCardAcctId(12345678901L);
        c.setCardActiveStatus("Y");
        c.setCardCvvCd("123");
        c.setCardEmbossedName("JOHN DOE");
        c.setCardExpiraionDate("2025-12-31");

        assertEquals(4111111111111111L, c.getCardNum());
        assertEquals(12345678901L, c.getCardAcctId());
        assertEquals("Y", c.getCardActiveStatus());
        assertEquals("123", c.getCardCvvCd());
        assertEquals("JOHN DOE", c.getCardEmbossedName());
        assertEquals("2025-12-31", c.getCardExpiraionDate());
    }

    @Test
    void equalsAndHashCode() {
        CardRecord c1 = new CardRecord();
        c1.setCardNum(4111111111111111L);
        CardRecord c2 = new CardRecord();
        c2.setCardNum(4111111111111111L);
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    void notEqual_DifferentCardNum() {
        CardRecord c1 = new CardRecord();
        c1.setCardNum(4111111111111111L);
        CardRecord c2 = new CardRecord();
        c2.setCardNum(4222222222222222L);
        assertNotEquals(c1, c2);
    }
}
