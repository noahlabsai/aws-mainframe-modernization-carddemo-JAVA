package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSMSG02Y — Abend data structure (matches COBOL CSMSG02Y.cpy / CABENDD.CPY).
 */
class CSMSG02YTest {

    @Test
    void defaultsAreEmpty() {
        CSMSG02Y a = new CSMSG02Y();
        assertEquals("", a.getAbendCode());
        assertEquals("", a.getAbendCulprit());
        assertEquals("", a.getAbendReason());
        assertEquals("", a.getAbendMsg());
    }

    @Test
    void settersHandleNull() {
        CSMSG02Y a = new CSMSG02Y();
        a.setAbendCode(null);
        a.setAbendCulprit(null);
        a.setAbendReason(null);
        a.setAbendMsg(null);
        assertEquals("", a.getAbendCode());
        assertEquals("", a.getAbendCulprit());
        assertEquals("", a.getAbendReason());
        assertEquals("", a.getAbendMsg());
    }

    @Test
    void settersStoreValues() {
        CSMSG02Y a = new CSMSG02Y();
        a.setAbendCode("9999");
        a.setAbendCulprit("COSGN00C");
        a.setAbendReason("FILE NOT FOUND");
        a.setAbendMsg("ABEND IN COSGN00C - FILE NOT FOUND");
        assertEquals("9999", a.getAbendCode());
        assertEquals("COSGN00C", a.getAbendCulprit());
        assertEquals("FILE NOT FOUND", a.getAbendReason());
        assertEquals("ABEND IN COSGN00C - FILE NOT FOUND", a.getAbendMsg());
    }
}
