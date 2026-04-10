package com.cardemo.common;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Java translation of CSUTLDWY.cpy / CSUTLDPY.cpy - Date validation utilities.
 * Replaces EDIT-DATE-CCYYMMDD and related paragraphs.
 *
 * Full date infrastructure is now split across:
 *   DateWorkArea.java      → CSUTLDWY.cpy (working storage)
 *   DateProcedures.java    → CSUTLDPY.cpy (procedure division)
 *   DateConditions.java    → CODATECN.cpy (condition names)
 *   DateData.java          → CSDAT01Y.cpy (date/time data)
 *   DateValidationService  → CSUTLDTC.cbl (CEEDAYS call)
 *
 * This class provides convenience wrappers.
 */
public final class DateUtil {

    private DateUtil() {}

    private static final DateTimeFormatter FMT_CCYYMMDD =
            DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter FMT_DISPLAY =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Validates a date string in CCYYMMDD format.
     * Equivalent to COBOL EDIT-DATE-CCYYMMDD paragraph.
     *
     * @param dateStr date in CCYYMMDD (8 chars)
     * @return true if valid date
     */
    public static boolean isValidDateCcyymmdd(String dateStr) {
        if (dateStr == null || dateStr.trim().length() != 8) {
            return false;
        }
        try {
            for (char c : dateStr.toCharArray()) {
                if (!Character.isDigit(c)) return false;
            }
            int year = Integer.parseInt(dateStr.substring(0, 4));
            int month = Integer.parseInt(dateStr.substring(4, 6));
            int day = Integer.parseInt(dateStr.substring(6, 8));
            if (year < 1 || month < 1 || month > 12 || day < 1 || day > 31) {
                return false;
            }
            LocalDate.parse(dateStr, FMT_CCYYMMDD);
            return true;
        } catch (DateTimeParseException | NumberFormatException e) {
            return false;
        }
    }

    /**
     * Converts CCYYMMDD to display format YYYY-MM-DD.
     */
    public static String formatForDisplay(String ccyymmdd) {
        if (!isValidDateCcyymmdd(ccyymmdd)) return ccyymmdd;
        LocalDate d = LocalDate.parse(ccyymmdd, FMT_CCYYMMDD);
        return d.format(FMT_DISPLAY);
    }

    /**
     * Gets current date in CCYYMMDD format.
     */
    public static String getCurrentDateCcyymmdd() {
        return LocalDate.now().format(FMT_CCYYMMDD);
    }

    /**
     * Gets current date in YYYY-MM-DD format.
     */
    public static String getCurrentDateDisplay() {
        return LocalDate.now().format(FMT_DISPLAY);
    }
}
