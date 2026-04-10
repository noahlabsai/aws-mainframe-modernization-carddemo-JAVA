package com.cardemo.common;

/**
 * Java translation of CVCRD01Y.cpy - CC-WORK-AREAS
 * Maps CICS AID keys and holds navigation/error state.
 * Also incorporates CSSTRPFY.cpy YYYY-STORE-PFKEY paragraph logic.
 */
public class CardWorkArea {

    /** AID key enum - translates COBOL 88-level conditions on CCARD-AID */
    public enum AidKey {
        ENTER, CLEAR, PA1, PA2,
        PFK01, PFK02, PFK03, PFK04, PFK05, PFK06,
        PFK07, PFK08, PFK09, PFK10, PFK11, PFK12
    }

    // CCARD-AID
    private AidKey aid;
    // CCARD-NEXT-PROG PIC X(8)
    private String nextProg = "";
    // CCARD-NEXT-MAPSET PIC X(7)
    private String nextMapset = "";
    // CCARD-NEXT-MAP PIC X(7)
    private String nextMap = "";
    // CCARD-ERROR-MSG PIC X(75)
    private String errorMsg = "";
    // CCARD-RETURN-MSG PIC X(75)
    private String returnMsg = "";
    // CC-ACCT-ID PIC X(11)
    private String acctId = "";
    // CC-CARD-NUM PIC X(16)
    private String cardNum = "";
    // CC-CUST-ID PIC X(09)
    private String custId = "";

    public AidKey getAid() { return aid; }
    public void setAid(AidKey aid) { this.aid = aid; }
    public boolean isAidEnter() { return aid == AidKey.ENTER; }
    public boolean isAidClear() { return aid == AidKey.CLEAR; }
    public boolean isAidPa1() { return aid == AidKey.PA1; }
    public boolean isAidPa2() { return aid == AidKey.PA2; }

    /** Check if a specific PF key (1-12) is pressed */
    public boolean isAidPfk(int num) {
        if (num < 1 || num > 12) return false;
        return aid == AidKey.values()[num + 3]; // PFK01 starts at index 4
    }

    public String getNextProg() { return nextProg; }
    public void setNextProg(String v) { this.nextProg = v; }
    public String getNextMapset() { return nextMapset; }
    public void setNextMapset(String v) { this.nextMapset = v; }
    public String getNextMap() { return nextMap; }
    public void setNextMap(String v) { this.nextMap = v; }
    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String v) { this.errorMsg = v; }
    public String getReturnMsg() { return returnMsg; }
    public void setReturnMsg(String v) { this.returnMsg = v; }
    /** 88 CCARD-RETURN-MSG-OFF VALUE LOW-VALUES */
    public boolean isReturnMsgOff() { return returnMsg == null || returnMsg.isEmpty(); }

    public String getAcctId() { return acctId; }
    public void setAcctId(String v) { this.acctId = v; }
    /** CC-ACCT-ID-N REDEFINES CC-ACCT-ID PIC 9(11) */
    public long getAcctIdNumeric() {
        try { return Long.parseLong(acctId.trim()); }
        catch (NumberFormatException e) { return 0L; }
    }

    public String getCardNum() { return cardNum; }
    public void setCardNum(String v) { this.cardNum = v; }
    /** CC-CARD-NUM-N REDEFINES CC-CARD-NUM PIC 9(16) */
    public long getCardNumNumeric() {
        try { return Long.parseLong(cardNum.trim()); }
        catch (NumberFormatException e) { return 0L; }
    }

    public String getCustId() { return custId; }
    public void setCustId(String v) { this.custId = v; }
    /** CC-CUST-ID-N REDEFINES CC-CUST-ID PIC 9(9) */
    public long getCustIdNumeric() {
        try { return Long.parseLong(custId.trim()); }
        catch (NumberFormatException e) { return 0L; }
    }

    /**
     * Translation of CSSTRPFY.cpy YYYY-STORE-PFKEY paragraph.
     * Maps EIBAID values to AidKey enum.
     * PF13-PF24 map to PFK01-PFK12 (matching COBOL behavior).
     */
    public void storePfKey(String keyName) {
        if (keyName == null) return;
        switch (keyName.trim().toUpperCase()) {
            case "ENTER": aid = AidKey.ENTER; break;
            case "CLEAR": aid = AidKey.CLEAR; break;
            case "PA1":   aid = AidKey.PA1; break;
            case "PA2":   aid = AidKey.PA2; break;
            case "PF1": case "PF13": aid = AidKey.PFK01; break;
            case "PF2": case "PF14": aid = AidKey.PFK02; break;
            case "PF3": case "PF15": aid = AidKey.PFK03; break;
            case "PF4": case "PF16": aid = AidKey.PFK04; break;
            case "PF5": case "PF17": aid = AidKey.PFK05; break;
            case "PF6": case "PF18": aid = AidKey.PFK06; break;
            case "PF7": case "PF19": aid = AidKey.PFK07; break;
            case "PF8": case "PF20": aid = AidKey.PFK08; break;
            case "PF9": case "PF21": aid = AidKey.PFK09; break;
            case "PF10": case "PF22": aid = AidKey.PFK10; break;
            case "PF11": case "PF23": aid = AidKey.PFK11; break;
            case "PF12": case "PF24": aid = AidKey.PFK12; break;
            default: break;
        }
    }
}
