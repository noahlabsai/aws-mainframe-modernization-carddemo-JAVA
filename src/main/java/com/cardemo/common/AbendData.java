package com.cardemo.common;

/**
 * Java translation of CSMSG02Y.cpy - Abend (abnormal end) data.
 * In Java, this maps to structured error handling.
 */
public class AbendData {

    /** ABEND-CODE PIC X(4) */
    private String abendCode = "";
    /** ABEND-CULPRIT PIC X(8) */
    private String abendCulprit = "";
    /** ABEND-REASON PIC X(50) */
    private String abendReason = "";
    /** ABEND-MSG PIC X(72) */
    private String abendMsg = "";

    public AbendData() {}

    public AbendData(String code, String culprit, String reason, String msg) {
        this.abendCode = code != null ? code : "";
        this.abendCulprit = culprit != null ? culprit : "";
        this.abendReason = reason != null ? reason : "";
        this.abendMsg = msg != null ? msg : "";
    }

    public String getAbendCode() { return abendCode; }
    public void setAbendCode(String v) { this.abendCode = v != null ? v : ""; }
    public String getAbendCulprit() { return abendCulprit; }
    public void setAbendCulprit(String v) { this.abendCulprit = v != null ? v : ""; }
    public String getAbendReason() { return abendReason; }
    public void setAbendReason(String v) { this.abendReason = v != null ? v : ""; }
    public String getAbendMsg() { return abendMsg; }
    public void setAbendMsg(String v) { this.abendMsg = v != null ? v : ""; }
}
