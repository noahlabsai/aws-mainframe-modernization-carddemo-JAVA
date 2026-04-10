package com.cardemo.cpy;

/**
 * Java translation of CSMSG02Y.cpy (CABENDD.CPY)
 * Work areas for abend routine
 * 01 ABEND-DATA
 */
public class CSMSG02Y {

    /** 05 ABEND-CODE PIC X(4) VALUE SPACES */
    private String abendCode = "";

    /** 05 ABEND-CULPRIT PIC X(8) VALUE SPACES */
    private String abendCulprit = "";

    /** 05 ABEND-REASON PIC X(50) VALUE SPACES */
    private String abendReason = "";

    /** 05 ABEND-MSG PIC X(72) VALUE SPACES */
    private String abendMsg = "";

    public CSMSG02Y() {}

    public String getAbendCode() { return abendCode; }
    public void setAbendCode(String v) { this.abendCode = v != null ? v : ""; }

    public String getAbendCulprit() { return abendCulprit; }
    public void setAbendCulprit(String v) { this.abendCulprit = v != null ? v : ""; }

    public String getAbendReason() { return abendReason; }
    public void setAbendReason(String v) { this.abendReason = v != null ? v : ""; }

    public String getAbendMsg() { return abendMsg; }
    public void setAbendMsg(String v) { this.abendMsg = v != null ? v : ""; }
}
