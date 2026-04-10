package com.cardemo.cpy;

/**
 * Java translation of CODATECN.cpy
 * Date condition names and format constants
 */
public class CODATECN {

    // Date format constants
    public static final String DATE_FORMAT_CCYYMMDD = "CCYYMMDD";
    public static final String DATE_FORMAT_YYMMDD   = "YYMMDD";
    public static final String DATE_FORMAT_YYDDD     = "YYDDD";
    public static final String DATE_FORMAT_MMDDYY   = "MMDDYY";
    public static final String DATE_FORMAT_MMDDYYYY = "MMDDYYYY";

    // Instance fields matching COBOL CODATECN copybook WS items
    private String inpDate = "";
    private String type = "";
    private String outType = "";
    private String outDate = "";

    public CODATECN() {}

    // Getters/setters
    public String getInpDate() { return inpDate; }
    public void setInpDate(String v) { this.inpDate = v != null ? v : ""; }
    public String getType() { return type; }
    public void setType(String v) { this.type = v != null ? v : ""; }
    public String getOutType() { return outType; }
    public void setOutType(String v) { this.outType = v != null ? v : ""; }
    public String getOutDate() { return outDate; }
    public void setOutDate(String v) { this.outDate = v != null ? v : ""; }

    /** Simulate CALL 'COBDATFT' — format date from inpDate/type to outDate/outType */
    public void formatDate() {
        // Simple pass-through: in a real implementation this would reformat
        // For now, copy input to output (COBOL COBDATFT reformats dates)
        this.outDate = this.inpDate;
    }

    // 88-level condition equivalents
    public static boolean isFormatCcyymmdd(String fmt) { return DATE_FORMAT_CCYYMMDD.equals(fmt); }
    public static boolean isFormatYymmdd(String fmt)   { return DATE_FORMAT_YYMMDD.equals(fmt); }
    public static boolean isFormatYyddd(String fmt)     { return DATE_FORMAT_YYDDD.equals(fmt); }
    public static boolean isFormatMmddyy(String fmt)   { return DATE_FORMAT_MMDDYY.equals(fmt); }
    public static boolean isFormatMmddyyyy(String fmt) { return DATE_FORMAT_MMDDYYYY.equals(fmt); }
}
