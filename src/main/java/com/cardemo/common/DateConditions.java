package com.cardemo.common;

/**
 * Java translation of CODATECN.cpy - Date condition names.
 *
 * COBOL defines 88-level conditions on WS-EDIT-DATE-RESULT:
 *   88 WS-EDIT-DATE-VALID     VALUE 0
 *   88 WS-EDIT-DATE-INVALID   VALUE 4
 *
 * And on WS-DATE-VALIDATION-RESULT fields:
 *   88 WS-DATE-VAL-OK         VALUE 'VALID'
 *   88 WS-DATE-VAL-NOTOK      VALUE 'INVALID'
 *
 * Also defines date format constants used by CSUTLDPY.cpy.
 */
public final class DateConditions {

    private DateConditions() {}

    /* ------------------------------------------------------------------ */
    /* WS-EDIT-DATE-RESULT severity codes                                 */
    /* ------------------------------------------------------------------ */
    public static final int DATE_VALID = 0;
    public static final int DATE_INVALID = 4;

    /* ------------------------------------------------------------------ */
    /* Date format masks — used by CSUTLDPY.cpy EDIT-DATE-CCYYMMDD etc.   */
    /* ------------------------------------------------------------------ */
    public static final String FMT_CCYYMMDD = "YYYYMMDD";
    public static final String FMT_CCYY_MM_DD = "YYYY-MM-DD";
    public static final String FMT_MMDDYYYY = "MMDDYYYY";
    public static final String FMT_MM_DD_YYYY = "MM/DD/YYYY";

    /* ------------------------------------------------------------------ */
    /* Validation flags — mirrors 88-level conditions                     */
    /* ------------------------------------------------------------------ */
    public static final String VAL_OK = "VALID";
    public static final String VAL_NOTOK = "INVALID";

    /**
     * Check if a DateValidationService result indicates valid date.
     * Mirrors: IF WS-DATE-VAL-OK
     */
    public static boolean isValid(DateValidationService.DateValidationResult result) {
        return result != null && result.severity() == DATE_VALID;
    }

    /**
     * Check if a DateValidationService result indicates invalid date.
     * Mirrors: IF WS-DATE-VAL-NOTOK
     */
    public static boolean isInvalid(DateValidationService.DateValidationResult result) {
        return result == null || result.severity() == DATE_INVALID;
    }
}
