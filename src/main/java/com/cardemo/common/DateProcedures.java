package com.cardemo.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Java translation of CSUTLDPY.cpy - Procedure Division copybook for
 * DATE related code. Contains inline paragraphs:
 *   EDIT-DATE-CCYYMMDD
 *   EDIT-YEAR
 *   EDIT-MONTH
 *   EDIT-DAY
 *   EDIT-DATE-OF-BIRTH
 *
 * All paragraphs operate on a DateWorkArea (CSUTLDWY.cpy).
 */
public final class DateProcedures {

    private static final Logger log = LoggerFactory.getLogger(DateProcedures.class);

    private DateProcedures() {}

    /**
     * EDIT-DATE-CCYYMMDD paragraph.
     * Validates a date in CCYYMMDD format by checking year, month, day.
     * Sets editDateResult to 0 (valid) or 4 (invalid).
     */
    public static void editDateCcyymmdd(DateWorkArea wa) {
        wa.setEditDateResult(0);
        wa.setReturnMsg("");

        String dateStr = wa.getEditDateFrom();
        if (dateStr == null || dateStr.isBlank() || dateStr.length() < 8) {
            wa.setEditDateResult(4);
            wa.setReturnMsg("Date is blank or too short");
            return;
        }

        String yearStr = dateStr.substring(0, 4);
        String monthStr = dateStr.substring(4, 6);
        String dayStr = dateStr.substring(6, 8);

        editYear(wa, yearStr);
        if (wa.isEditDateInvalid()) return;

        editMonth(wa, monthStr);
        if (wa.isEditDateInvalid()) return;

        int year = Integer.parseInt(yearStr);
        int month = Integer.parseInt(monthStr);
        editDay(wa, dayStr, year, month);
    }

    /**
     * EDIT-YEAR paragraph.
     * COBOL: IF WS-EDIT-YEAR-N NOT NUMERIC OR < 1900 OR > 2099
     */
    public static void editYear(DateWorkArea wa, String yearStr) {
        wa.setYearBlank();
        if (yearStr == null || yearStr.isBlank()) {
            wa.setYearBlank();
            wa.setEditDateResult(4);
            wa.setReturnMsg("Year must be supplied.");
            return;
        }
        try {
            int year = Integer.parseInt(yearStr.trim());
            if (year < 1900 || year > 2099) {
                wa.setYearNotOk();
                wa.setEditDateResult(4);
                wa.setReturnMsg("Year must be between 1900 and 2099.");
            } else {
                wa.setYearOk();
            }
        } catch (NumberFormatException e) {
            wa.setYearNotOk();
            wa.setEditDateResult(4);
            wa.setReturnMsg("Year is not numeric.");
        }
    }

    /**
     * EDIT-MONTH paragraph.
     * COBOL: IF WS-EDIT-MONTH-N NOT NUMERIC OR < 01 OR > 12
     */
    public static void editMonth(DateWorkArea wa, String monthStr) {
        wa.setMonthBlank();
        if (monthStr == null || monthStr.isBlank()) {
            wa.setMonthBlank();
            wa.setEditDateResult(4);
            wa.setReturnMsg("Month must be supplied.");
            return;
        }
        try {
            int month = Integer.parseInt(monthStr.trim());
            if (month < 1 || month > 12) {
                wa.setMonthNotOk();
                wa.setEditDateResult(4);
                wa.setReturnMsg("Month must be between 01 and 12.");
            } else {
                wa.setMonthOk();
            }
        } catch (NumberFormatException e) {
            wa.setMonthNotOk();
            wa.setEditDateResult(4);
            wa.setReturnMsg("Month is not numeric.");
        }
    }

    /**
     * EDIT-DAY paragraph.
     * COBOL: validates day against month/year (leap year aware).
     */
    public static void editDay(DateWorkArea wa, String dayStr, int year, int month) {
        wa.setDayBlank();
        if (dayStr == null || dayStr.isBlank()) {
            wa.setDayBlank();
            wa.setEditDateResult(4);
            wa.setReturnMsg("Day must be supplied.");
            return;
        }
        try {
            int day = Integer.parseInt(dayStr.trim());
            int maxDay = getMaxDayForMonth(month, year);
            if (day < 1 || day > maxDay) {
                wa.setDayNotOk();
                wa.setEditDateResult(4);
                wa.setReturnMsg("Day must be between 01 and " + maxDay
                        + " for month " + month + ".");
            } else {
                wa.setDayOk();
            }
        } catch (NumberFormatException e) {
            wa.setDayNotOk();
            wa.setEditDateResult(4);
            wa.setReturnMsg("Day is not numeric.");
        }
    }

    /**
     * Max days per month — mirrors COBOL EVALUATE MONTH logic.
     */
    private static int getMaxDayForMonth(int month, int year) {
        return switch (month) {
            case 1, 3, 5, 7, 8, 10, 12 -> 31;
            case 4, 6, 9, 11 -> 30;
            case 2 -> isLeapYear(year) ? 29 : 28;
            default -> 0;
        };
    }

    /**
     * Leap year check — mirrors COBOL:
     *   IF (YEAR / 4 = 0 AND YEAR / 100 NOT = 0) OR YEAR / 400 = 0
     */
    private static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    /**
     * EDIT-DATE-OF-BIRTH paragraph.
     * Validates DOB is valid date AND not in the future.
     */
    public static void editDateOfBirth(DateWorkArea wa) {
        editDateCcyymmdd(wa);
        if (wa.isEditDateValid()) {
            String dateStr = wa.getEditDateFrom();
            java.time.LocalDate dob = java.time.LocalDate.of(
                    Integer.parseInt(dateStr.substring(0, 4)),
                    Integer.parseInt(dateStr.substring(4, 6)),
                    Integer.parseInt(dateStr.substring(6, 8)));
            if (dob.isAfter(java.time.LocalDate.now())) {
                wa.setEditDateResult(4);
                wa.setReturnMsg("Date of birth cannot be in the future.");
            }
        }
    }
}
