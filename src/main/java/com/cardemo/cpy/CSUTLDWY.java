package com.cardemo.cpy;

/**
 * Java translation of CSUTLDWY.cpy
 * Working Storage for DATE related code
 * 10 WS-EDIT-DATE-CCYYMMDD and related fields
 */
public class CSUTLDWY {

    // --- 10 WS-EDIT-DATE-CCYYMMDD ---
    /** 25 WS-EDIT-DATE-CC PIC X(2) */
    private String wsEditDateCc = "";
    /** 25 WS-EDIT-DATE-YY PIC X(2) */
    private String wsEditDateYy = "";
    /** 20 WS-EDIT-DATE-MM PIC X(2) */
    private String wsEditDateMm = "";
    /** 20 WS-EDIT-DATE-DD PIC X(2) */
    private String wsEditDateDd = "";

    // --- Flags ---
    /** WS-EDIT-DATE-FLGS */
    private boolean inputError;
    private boolean inputOk = true;

    /** FLG-YEAR flags */
    private boolean flgYearOk = true;
    private boolean flgYearNotOk;
    private boolean flgYearNotNumeric;
    private boolean flgYearZeros;

    /** FLG-MONTH flags */
    private boolean flgMonthOk = true;
    private boolean flgMonthNotOk;
    private boolean flgMonthNotNumeric;
    private boolean flgMonthZeros;

    /** FLG-DAY flags */
    private boolean flgDayOk = true;
    private boolean flgDayNotOk;
    private boolean flgDayNotNumeric;
    private boolean flgDayZeros;

    /** WS-RETURN-MSG PIC X(80) */
    private String wsReturnMsg = "";

    /** WS-EDIT-DATE-CCYYMMDD as full string */
    public String getWsEditDateCcyymmdd() {
        return wsEditDateCc + wsEditDateYy + wsEditDateMm + wsEditDateDd;
    }

    public void setWsEditDateCcyymmdd(String v) {
        String s = v != null ? v : "        ";
        while (s.length() < 8) s += " ";
        wsEditDateCc = s.substring(0, 2);
        wsEditDateYy = s.substring(2, 4);
        wsEditDateMm = s.substring(4, 6);
        wsEditDateDd = s.substring(6, 8);
    }

    /** WS-VALID-MONTH check (01-12) */
    public boolean isWsValidMonth() {
        try {
            int mm = Integer.parseInt(wsEditDateMm.trim());
            return mm >= 1 && mm <= 12;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** WS-VALID-DAY check (01-31) */
    public boolean isWsValidDay() {
        try {
            int dd = Integer.parseInt(wsEditDateDd.trim());
            return dd >= 1 && dd <= 31;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Reset all flags to OK state */
    public void resetFlags() {
        inputError = false;
        inputOk = true;
        flgYearOk = true; flgYearNotOk = false; flgYearNotNumeric = false; flgYearZeros = false;
        flgMonthOk = true; flgMonthNotOk = false; flgMonthNotNumeric = false; flgMonthZeros = false;
        flgDayOk = true; flgDayNotOk = false; flgDayNotNumeric = false; flgDayZeros = false;
        wsReturnMsg = "";
    }

    public CSUTLDWY() {}

    // --- Getters and Setters ---
    public String getWsEditDateCc() { return wsEditDateCc; }
    public void setWsEditDateCc(String v) { this.wsEditDateCc = v != null ? v : ""; }

    public String getWsEditDateYy() { return wsEditDateYy; }
    public void setWsEditDateYy(String v) { this.wsEditDateYy = v != null ? v : ""; }

    public String getWsEditDateMm() { return wsEditDateMm; }
    public void setWsEditDateMm(String v) { this.wsEditDateMm = v != null ? v : ""; }

    public String getWsEditDateDd() { return wsEditDateDd; }
    public void setWsEditDateDd(String v) { this.wsEditDateDd = v != null ? v : ""; }

    public boolean isInputError() { return inputError; }
    public void setInputError(boolean v) { this.inputError = v; this.inputOk = !v; }

    public boolean isInputOk() { return inputOk; }
    public void setInputOk(boolean v) { this.inputOk = v; this.inputError = !v; }

    public boolean isFlgYearOk() { return flgYearOk; }
    public void setFlgYearOk(boolean v) { this.flgYearOk = v; this.flgYearNotOk = !v; }

    public boolean isFlgYearNotOk() { return flgYearNotOk; }
    public void setFlgYearNotOk(boolean v) { this.flgYearNotOk = v; this.flgYearOk = !v; }

    public boolean isFlgYearNotNumeric() { return flgYearNotNumeric; }
    public void setFlgYearNotNumeric(boolean v) { this.flgYearNotNumeric = v; }

    public boolean isFlgYearZeros() { return flgYearZeros; }
    public void setFlgYearZeros(boolean v) { this.flgYearZeros = v; }

    public boolean isFlgMonthOk() { return flgMonthOk; }
    public void setFlgMonthOk(boolean v) { this.flgMonthOk = v; this.flgMonthNotOk = !v; }

    public boolean isFlgMonthNotOk() { return flgMonthNotOk; }
    public void setFlgMonthNotOk(boolean v) { this.flgMonthNotOk = v; this.flgMonthOk = !v; }

    public boolean isFlgMonthNotNumeric() { return flgMonthNotNumeric; }
    public void setFlgMonthNotNumeric(boolean v) { this.flgMonthNotNumeric = v; }

    public boolean isFlgMonthZeros() { return flgMonthZeros; }
    public void setFlgMonthZeros(boolean v) { this.flgMonthZeros = v; }

    public boolean isFlgDayOk() { return flgDayOk; }
    public void setFlgDayOk(boolean v) { this.flgDayOk = v; this.flgDayNotOk = !v; }

    public boolean isFlgDayNotOk() { return flgDayNotOk; }
    public void setFlgDayNotOk(boolean v) { this.flgDayNotOk = v; this.flgDayOk = !v; }

    public boolean isFlgDayNotNumeric() { return flgDayNotNumeric; }
    public void setFlgDayNotNumeric(boolean v) { this.flgDayNotNumeric = v; }

    public boolean isFlgDayZeros() { return flgDayZeros; }
    public void setFlgDayZeros(boolean v) { this.flgDayZeros = v; }

    public String getWsReturnMsg() { return wsReturnMsg; }
    public void setWsReturnMsg(String v) { this.wsReturnMsg = v != null ? v : ""; }
}
