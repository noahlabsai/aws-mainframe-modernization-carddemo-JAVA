package com.cardemo.app_authorization_ims_db2_mq.cpy;

/**
 * Java 1:1 translation of CSDB2RWY.cpy (46 lines).
 * DB2 row work area copybook — fraud report table row.
 */
public class CSDB2RWY {
    private String cardNum = "";
    private String acctId = "";
    private String authDate = "";
    private String authTime = "";
    private String fraudRptDate = "";
    private String fraudType = "";
    private String fraudDesc = "";

    public String getCardNum() { return cardNum; }
    public void setCardNum(String v) { this.cardNum = v; }
    public String getAcctId() { return acctId; }
    public void setAcctId(String v) { this.acctId = v; }
    public String getAuthDate() { return authDate; }
    public void setAuthDate(String v) { this.authDate = v; }
    public String getAuthTime() { return authTime; }
    public void setAuthTime(String v) { this.authTime = v; }
    public String getFraudRptDate() { return fraudRptDate; }
    public void setFraudRptDate(String v) { this.fraudRptDate = v; }
    public String getFraudType() { return fraudType; }
    public void setFraudType(String v) { this.fraudType = v; }
    public String getFraudDesc() { return fraudDesc; }
    public void setFraudDesc(String v) { this.fraudDesc = v; }

    public void initialize() {
        cardNum = ""; acctId = ""; authDate = ""; authTime = "";
        fraudRptDate = ""; fraudType = ""; fraudDesc = "";
    }
}
