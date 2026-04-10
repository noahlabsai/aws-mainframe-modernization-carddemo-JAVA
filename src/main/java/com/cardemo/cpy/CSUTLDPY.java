package com.cardemo.cpy;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Java translation of CSUTLDPY.cpy
 * Procedure Division Copybook for DATE related code
 * EDIT-DATE-CCYYMMDD, EDIT-YEAR, EDIT-MONTH, EDIT-DAY paragraphs
 */
public final class CSUTLDPY {

    private CSUTLDPY() {}

    /**
     * EDIT-DATE-CCYYMMDD paragraph.
     * Validates a CCYYMMDD date string and populates the work area flags.
     * @param workArea the CSUTLDWY work area to validate and update
     */
    public static void editDateCcyymmdd(CSUTLDWY workArea) {
        workArea.resetFlags();

        // PERFORM EDIT-YEAR
        editYear(workArea);
        if (workArea.isInputError()) return;

        // PERFORM EDIT-MONTH
        editMonth(workArea);
        if (workArea.isInputError()) return;

        // PERFORM EDIT-DAY
        editDay(workArea);
        if (workArea.isInputError()) return;

        // Final validation: check the date is actually valid
        try {
            int year = Integer.parseInt(workArea.getWsEditDateCc() + workArea.getWsEditDateYy());
            int month = Integer.parseInt(workArea.getWsEditDateMm());
            int day = Integer.parseInt(workArea.getWsEditDateDd());
            LocalDate.of(year, month, day);
        } catch (Exception e) {
            workArea.setInputError(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Invalid date combination.");
        }
    }

    /**
     * EDIT-YEAR paragraph.
     * Validates the century + year portion (CCYY).
     */
    public static void editYear(CSUTLDWY workArea) {
        String ccyy = workArea.getWsEditDateCc() + workArea.getWsEditDateYy();

        // Check numeric
        if (!isNumeric(ccyy)) {
            workArea.setInputError(true);
            workArea.setFlgYearNotOk(true);
            workArea.setFlgYearNotNumeric(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Year must be numeric.");
            return;
        }

        // Check zeros
        int yearVal = Integer.parseInt(ccyy);
        if (yearVal == 0) {
            workArea.setInputError(true);
            workArea.setFlgYearNotOk(true);
            workArea.setFlgYearZeros(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Year must be supplied.");
            return;
        }

        workArea.setFlgYearOk(true);
    }

    /**
     * EDIT-MONTH paragraph.
     * Validates the month portion (MM).
     */
    public static void editMonth(CSUTLDWY workArea) {
        String mm = workArea.getWsEditDateMm();

        // Check numeric
        if (!isNumeric(mm)) {
            workArea.setInputError(true);
            workArea.setFlgMonthNotOk(true);
            workArea.setFlgMonthNotNumeric(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Month must be numeric.");
            return;
        }

        int monthVal = Integer.parseInt(mm);

        // Check zeros
        if (monthVal == 0) {
            workArea.setInputError(true);
            workArea.setFlgMonthNotOk(true);
            workArea.setFlgMonthZeros(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Month must be supplied.");
            return;
        }

        // Check range 01-12
        if (!workArea.isWsValidMonth()) {
            workArea.setInputError(true);
            workArea.setFlgMonthNotOk(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Month not valid (01-12).");
            return;
        }

        workArea.setFlgMonthOk(true);
    }

    /**
     * EDIT-DAY paragraph.
     * Validates the day portion (DD) considering month and leap year.
     */
    public static void editDay(CSUTLDWY workArea) {
        String dd = workArea.getWsEditDateDd();

        // Check numeric
        if (!isNumeric(dd)) {
            workArea.setInputError(true);
            workArea.setFlgDayNotOk(true);
            workArea.setFlgDayNotNumeric(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Day must be numeric.");
            return;
        }

        int dayVal = Integer.parseInt(dd);

        // Check zeros
        if (dayVal == 0) {
            workArea.setInputError(true);
            workArea.setFlgDayNotOk(true);
            workArea.setFlgDayZeros(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Day must be supplied.");
            return;
        }

        // Check day is valid for the given month/year
        try {
            int year = Integer.parseInt(workArea.getWsEditDateCc() + workArea.getWsEditDateYy());
            int month = Integer.parseInt(workArea.getWsEditDateMm());
            YearMonth ym = YearMonth.of(year, month);
            if (dayVal < 1 || dayVal > ym.lengthOfMonth()) {
                workArea.setInputError(true);
                workArea.setFlgDayNotOk(true);
                workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                        + " : Day not valid for month.");
                return;
            }
        } catch (Exception e) {
            workArea.setInputError(true);
            workArea.setFlgDayNotOk(true);
            workArea.setWsReturnMsg("Date " + workArea.getWsEditDateCcyymmdd()
                    + " : Day validation error.");
            return;
        }

        workArea.setFlgDayOk(true);
    }

    /**
     * Check if a string is purely numeric.
     */
    private static boolean isNumeric(String s) {
        if (s == null || s.isEmpty()) return false;
        for (char c : s.toCharArray()) {
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
