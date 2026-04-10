package com.cardemo.cbl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSUTLDTC — Date validation utility.
 * Matches COBOL CSUTLDTC.cbl A000-MAIN paragraph.
 */
class CSUTLDTC_DateValidationTest {

    @Test
    void validDate_CCYYMMDD() {
        String result = CSUTLDTC.validate("20240115", "CCYYMMDD");
        assertEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void validDate_CCYY_MM_DD() {
        String result = CSUTLDTC.validate("2024-01-15", "CCYY-MM-DD");
        assertEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void invalidDate_BadMonth() {
        String result = CSUTLDTC.validate("20241315", "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void invalidDate_BadDay() {
        String result = CSUTLDTC.validate("20240132", "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void invalidDate_Feb29NonLeap() {
        String result = CSUTLDTC.validate("20230229", "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void validDate_Feb29Leap() {
        String result = CSUTLDTC.validate("20240229", "CCYYMMDD");
        assertEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void emptyDate_ReturnsError() {
        String result = CSUTLDTC.validate("", "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @Test
    void nullDate_ReturnsError() {
        String result = CSUTLDTC.validate(null, "CCYYMMDD");
        assertNotEquals(0, CSUTLDTC.getReturnCode(result));
    }

    @ParameterizedTest
    @CsvSource({
        "20240101, CCYYMMDD, 0",
        "20241231, CCYYMMDD, 0",
        "20240630, CCYYMMDD, 0",
        "00000000, CCYYMMDD, 1",
        "99999999, CCYYMMDD, 1"
    })
    void parameterizedDateValidation(String date, String format, int expectedRc) {
        String result = CSUTLDTC.validate(date, format);
        if (expectedRc == 0) {
            assertEquals(0, CSUTLDTC.getReturnCode(result));
        } else {
            assertNotEquals(0, CSUTLDTC.getReturnCode(result));
        }
    }
}
