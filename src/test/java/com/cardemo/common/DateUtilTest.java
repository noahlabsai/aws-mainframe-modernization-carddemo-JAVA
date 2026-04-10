package com.cardemo.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DateUtil — matches COBOL CSUTLDTC.cbl + CODATECN.cpy date validation.
 */
class DateUtilTest {

    @ParameterizedTest
    @CsvSource({
        "20240115, true",
        "20240229, true",
        "20241231, true",
        "20240101, true",
    })
    void validDates(String dateStr, boolean expected) {
        assertEquals(expected, DateUtil.isValidDateCcyymmdd(dateStr));
    }

    @ParameterizedTest
    @CsvSource({
        "20230229, false",
        "20241301, false",
        "20240132, false",
        "00000000, false",
    })
    void invalidDates(String dateStr, boolean expected) {
        assertEquals(expected, DateUtil.isValidDateCcyymmdd(dateStr));
    }

    @Test
    void nullDate_ReturnsFalse() {
        assertFalse(DateUtil.isValidDateCcyymmdd(null));
    }

    @Test
    void emptyDate_ReturnsFalse() {
        assertFalse(DateUtil.isValidDateCcyymmdd(""));
    }

    @Test
    void formatForDisplay_ValidDate() {
        String result = DateUtil.formatForDisplay("20240115");
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void getCurrentDateCcyymmdd_ReturnsEightChars() {
        String today = DateUtil.getCurrentDateCcyymmdd();
        assertNotNull(today);
        assertEquals(8, today.length());
        assertTrue(DateUtil.isValidDateCcyymmdd(today));
    }

    @Test
    void getCurrentDateDisplay_NotEmpty() {
        String display = DateUtil.getCurrentDateDisplay();
        assertNotNull(display);
        assertFalse(display.isEmpty());
    }
}
