package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java translation of PADFLPCB.CPY
 * IMS PCB (Program Communication Block) for Payment Auth Detail File
 */
public class PADFLPCB {
    private String dbdName = "";
    private String segmentLevel = "";
    private String statusCode = "";
    private String procOptions = "";
    private int segmentNameFb = 0;
    private int keyLength = 0;
    private int numSensSegs = 0;
    private String keyFeedback = "";

    public String getDbdName() { return dbdName; }
    public void setDbdName(String v) { this.dbdName = v; }
    public String getSegmentLevel() { return segmentLevel; }
    public void setSegmentLevel(String v) { this.segmentLevel = v; }
    public String getStatusCode() { return statusCode; }
    public void setStatusCode(String v) { this.statusCode = v; }
    public String getProcOptions() { return procOptions; }
    public void setProcOptions(String v) { this.procOptions = v; }
    public int getSegmentNameFb() { return segmentNameFb; }
    public void setSegmentNameFb(int v) { this.segmentNameFb = v; }
    public int getKeyLength() { return keyLength; }
    public void setKeyLength(int v) { this.keyLength = v; }
    public int getNumSensSegs() { return numSensSegs; }
    public void setNumSensSegs(int v) { this.numSensSegs = v; }
    public String getKeyFeedback() { return keyFeedback; }
    public void setKeyFeedback(String v) { this.keyFeedback = v; }
}
