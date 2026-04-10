package com.cardemo.asm;

/**
 * Java translation of COBDATFT.asm
 * ASM subroutine: Date format conversion utility
 * Converts dates between formats (MMDDYYYY, YYYYMMDD, YYYYDDD, etc.)
 * Called from COBOL via CALL 'COBDATFT' USING date-work-area
 */
public class COBDATFT {

    // Function codes matching the ASM COBDATFT logic
    public static final String FUNC_MMDDYYYY_TO_YYYYMMDD = "01";
    public static final String FUNC_YYYYMMDD_TO_MMDDYYYY = "02";
    public static final String FUNC_YYYYMMDD_TO_YYYYDDD  = "03";
    public static final String FUNC_YYYYDDD_TO_YYYYMMDD  = "04";
    public static final String FUNC_MMDDYYYY_TO_YYYYDDD  = "05";
    public static final String FUNC_YYYYDDD_TO_MMDDYYYY  = "06";

    private String functionCode;
    private String inputDate;
    private String outputDate;
    private int returnCode;

    public COBDATFT() {
        this.functionCode = "";
        this.inputDate = "";
        this.outputDate = "";
        this.returnCode = 0;
    }

    /**
     * Main entry point - mirrors the ASM COBDATFT START 0 entry
     * Processes date conversion based on function code
     */
    public void execute() {
        returnCode = 0;
        outputDate = "";

        try {
            switch (functionCode) {
                case "01": // MMDDYYYY -> YYYYMMDD
                    convertMmddyyyyToYyyymmdd();
                    break;
                case "02": // YYYYMMDD -> MMDDYYYY
                    convertYyyymmddToMmddyyyy();
                    break;
                case "03": // YYYYMMDD -> YYYYDDD
                    convertYyyymmddToYyyyddd();
                    break;
                case "04": // YYYYDDD -> YYYYMMDD
                    convertYyyydddToYyyymmdd();
                    break;
                case "05": // MMDDYYYY -> YYYYDDD
                    convertMmddyyyyToYyyyddd();
                    break;
                case "06": // YYYYDDD -> MMDDYYYY
                    convertYyyydddToMmddyyyy();
                    break;
                default:
                    returnCode = 16; // Invalid function code
                    break;
            }
        } catch (Exception e) {
            returnCode = 12; // Conversion error
        }
    }

    private void convertMmddyyyyToYyyymmdd() {
        if (inputDate == null || inputDate.length() < 8) {
            returnCode = 8;
            return;
        }
        String mm = inputDate.substring(0, 2);
        String dd = inputDate.substring(2, 4);
        String yyyy = inputDate.substring(4, 8);
        if (!isValidDate(yyyy, mm, dd)) {
            returnCode = 8;
            return;
        }
        outputDate = yyyy + mm + dd;
    }

    private void convertYyyymmddToMmddyyyy() {
        if (inputDate == null || inputDate.length() < 8) {
            returnCode = 8;
            return;
        }
        String yyyy = inputDate.substring(0, 4);
        String mm = inputDate.substring(4, 6);
        String dd = inputDate.substring(6, 8);
        if (!isValidDate(yyyy, mm, dd)) {
            returnCode = 8;
            return;
        }
        outputDate = mm + dd + yyyy;
    }

    private void convertYyyymmddToYyyyddd() {
        if (inputDate == null || inputDate.length() < 8) {
            returnCode = 8;
            return;
        }
        String yyyy = inputDate.substring(0, 4);
        String mm = inputDate.substring(4, 6);
        String dd = inputDate.substring(6, 8);
        if (!isValidDate(yyyy, mm, dd)) {
            returnCode = 8;
            return;
        }
        int year = Integer.parseInt(yyyy);
        int month = Integer.parseInt(mm);
        int day = Integer.parseInt(dd);
        int dayOfYear = dayOfYear(year, month, day);
        outputDate = yyyy + String.format("%03d", dayOfYear);
    }

    private void convertYyyydddToYyyymmdd() {
        if (inputDate == null || inputDate.length() < 7) {
            returnCode = 8;
            return;
        }
        String yyyy = inputDate.substring(0, 4);
        String ddd = inputDate.substring(4, 7);
        int year = Integer.parseInt(yyyy);
        int dayOfYear = Integer.parseInt(ddd);
        if (dayOfYear < 1 || dayOfYear > (isLeapYear(year) ? 366 : 365)) {
            returnCode = 8;
            return;
        }
        int[] monthDay = monthDayFromDayOfYear(year, dayOfYear);
        outputDate = yyyy + String.format("%02d", monthDay[0])
                + String.format("%02d", monthDay[1]);
    }

    private void convertMmddyyyyToYyyyddd() {
        if (inputDate == null || inputDate.length() < 8) {
            returnCode = 8;
            return;
        }
        String mm = inputDate.substring(0, 2);
        String dd = inputDate.substring(2, 4);
        String yyyy = inputDate.substring(4, 8);
        if (!isValidDate(yyyy, mm, dd)) {
            returnCode = 8;
            return;
        }
        int year = Integer.parseInt(yyyy);
        int month = Integer.parseInt(mm);
        int day = Integer.parseInt(dd);
        int dayOfYear = dayOfYear(year, month, day);
        outputDate = yyyy + String.format("%03d", dayOfYear);
    }

    private void convertYyyydddToMmddyyyy() {
        if (inputDate == null || inputDate.length() < 7) {
            returnCode = 8;
            return;
        }
        String yyyy = inputDate.substring(0, 4);
        String ddd = inputDate.substring(4, 7);
        int year = Integer.parseInt(yyyy);
        int dayOfYear = Integer.parseInt(ddd);
        if (dayOfYear < 1 || dayOfYear > (isLeapYear(year) ? 366 : 365)) {
            returnCode = 8;
            return;
        }
        int[] monthDay = monthDayFromDayOfYear(year, dayOfYear);
        outputDate = String.format("%02d", monthDay[0])
                + String.format("%02d", monthDay[1]) + yyyy;
    }

    private boolean isValidDate(String yyyy, String mm, String dd) {
        try {
            int year = Integer.parseInt(yyyy);
            int month = Integer.parseInt(mm);
            int day = Integer.parseInt(dd);
            if (year < 1 || month < 1 || month > 12 || day < 1) return false;
            int maxDay = daysInMonth(year, month);
            return day <= maxDay;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private int daysInMonth(int year, int month) {
        int[] days = {0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (month == 2 && isLeapYear(year)) return 29;
        return days[month];
    }

    private boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    private int dayOfYear(int year, int month, int day) {
        int total = 0;
        for (int m = 1; m < month; m++) {
            total += daysInMonth(year, m);
        }
        return total + day;
    }

    private int[] monthDayFromDayOfYear(int year, int dayOfYear) {
        int remaining = dayOfYear;
        for (int m = 1; m <= 12; m++) {
            int dim = daysInMonth(year, m);
            if (remaining <= dim) {
                return new int[]{m, remaining};
            }
            remaining -= dim;
        }
        return new int[]{12, 31}; // fallback
    }

    // Getters and setters
    public String getFunctionCode() { return functionCode; }
    public void setFunctionCode(String functionCode) { this.functionCode = functionCode; }
    public String getInputDate() { return inputDate; }
    public void setInputDate(String inputDate) { this.inputDate = inputDate; }
    public String getOutputDate() { return outputDate; }
    public int getReturnCode() { return returnCode; }
}
