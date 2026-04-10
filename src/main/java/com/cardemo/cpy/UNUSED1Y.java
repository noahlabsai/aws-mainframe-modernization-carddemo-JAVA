package com.cardemo.cpy;

/**
 * Java translation of UNUSED1Y.cpy
 * 01 UNUSED-DATA - placeholder record, not actively used
 */
public class UNUSED1Y {

    /** 05 UNUSED-ID PIC X(08) */
    private String unusedId = "";
    /** 05 UNUSED-FNAME PIC X(20) */
    private String unusedFname = "";
    /** 05 UNUSED-LNAME PIC X(20) */
    private String unusedLname = "";
    /** 05 UNUSED-PWD PIC X(08) */
    private String unusedPwd = "";
    /** 05 UNUSED-TYPE PIC X(01) */
    private String unusedType = "";
    /** 05 UNUSED-FILLER PIC X(23) - not mapped */

    public UNUSED1Y() {}

    public String getUnusedId() { return unusedId; }
    public void setUnusedId(String v) { this.unusedId = v != null ? v : ""; }

    public String getUnusedFname() { return unusedFname; }
    public void setUnusedFname(String v) { this.unusedFname = v != null ? v : ""; }

    public String getUnusedLname() { return unusedLname; }
    public void setUnusedLname(String v) { this.unusedLname = v != null ? v : ""; }

    public String getUnusedPwd() { return unusedPwd; }
    public void setUnusedPwd(String v) { this.unusedPwd = v != null ? v : ""; }

    public String getUnusedType() { return unusedType; }
    public void setUnusedType(String v) { this.unusedType = v != null ? v : ""; }
}
