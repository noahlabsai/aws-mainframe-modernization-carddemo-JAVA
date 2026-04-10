package com.cardemo.cpy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSDAT01Y — Date/Time data structure (matches COBOL CSDAT01Y.cpy).
 */
class CSDAT01YTest {

    @Test
    void defaultValuesAreZero() {
        CSDAT01Y d = new CSDAT01Y();
        assertEquals(0, d.getWsCurdate());
        assertEquals(0, d.getWsCurdateYear());
        assertEquals(0, d.getWsCurdateMonth());
        assertEquals(0, d.getWsCurdateDay());
        assertEquals(0, d.getWsCurtime());
    }

    @Test
    void acceptCurrentDateTime_PopulatesDate() {
        CSDAT01Y d = new CSDAT01Y();
        d.acceptCurrentDateTime();
        assertTrue(d.getWsCurdateYear() >= 2024);
        assertTrue(d.getWsCurdateMonth() >= 1 && d.getWsCurdateMonth() <= 12);
        assertTrue(d.getWsCurdateDay() >= 1 && d.getWsCurdateDay() <= 31);
        // CCYYMMDD format
        assertEquals(d.getWsCurdateYear() * 10000 + d.getWsCurdateMonth() * 100 + d.getWsCurdateDay(),
                d.getWsCurdate());
    }

    @Test
    void acceptCurrentDateTime_PopulatesTime() {
        CSDAT01Y d = new CSDAT01Y();
        d.acceptCurrentDateTime();
        assertTrue(d.getWsCurtimeHours() >= 0 && d.getWsCurtimeHours() <= 23);
        assertTrue(d.getWsCurtimeMinute() >= 0 && d.getWsCurtimeMinute() <= 59);
        assertTrue(d.getWsCurtimeSecond() >= 0 && d.getWsCurtimeSecond() <= 59);
        assertTrue(d.getWsCurtimeHundredth() >= 0 && d.getWsCurtimeHundredth() <= 99);
    }

    @Test
    void settersAndGetters() {
        CSDAT01Y d = new CSDAT01Y();
        d.setWsCurdateYear(2024);
        d.setWsCurdateMonth(6);
        d.setWsCurdateDay(15);
        d.setWsCurdate(20240615);
        assertEquals(2024, d.getWsCurdateYear());
        assertEquals(6, d.getWsCurdateMonth());
        assertEquals(15, d.getWsCurdateDay());
        assertEquals(20240615, d.getWsCurdate());
    }
}
