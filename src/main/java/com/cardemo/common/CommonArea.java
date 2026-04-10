package com.cardemo.common;

/**
 * Java translation of COCOM01Y.cpy - Communication area for CardDemo.
 * This replaces the COBOL COMMAREA passed between CICS programs.
 */
public class CommonArea {

    private String cdemoFromTranid = "";
    private String cdemoFromProgram = "";
    private String cdemoToTranid = "";
    private String cdemoToProgram = "";
    private String cdemoUserId = "";
    private String cdemoUserType = "";
    private String cdemoUserFname = "";
    private String cdemoUserLname = "";
    private String cdemoPgmContext = "";
    private int cdemoPgmReenter;
    private String cdemoLastMap = "";
    private String cdemoLastMapset = "";
    private long cdemoAcctId;
    private String cdemoCardNum = "";
    private long cdemoCustomerId;
    private String cdemoAcctStatus = "";
    private int cdemoAcctCurrPage;
    private int cdemoAcctTotalPages;

    public CommonArea() {}

    // --- Getters and Setters ---
    public String getCdemoFromTranid() { return cdemoFromTranid; }
    public void setCdemoFromTranid(String v) { this.cdemoFromTranid = v != null ? v : ""; }
    public String getCdemoFromProgram() { return cdemoFromProgram; }
    public void setCdemoFromProgram(String v) { this.cdemoFromProgram = v != null ? v : ""; }
    public String getCdemoToTranid() { return cdemoToTranid; }
    public void setCdemoToTranid(String v) { this.cdemoToTranid = v != null ? v : ""; }
    public String getCdemoToProgram() { return cdemoToProgram; }
    public void setCdemoToProgram(String v) { this.cdemoToProgram = v != null ? v : ""; }
    public String getCdemoUserId() { return cdemoUserId; }
    public void setCdemoUserId(String v) { this.cdemoUserId = v != null ? v : ""; }
    public String getCdemoUserType() { return cdemoUserType; }
    public void setCdemoUserType(String v) { this.cdemoUserType = v != null ? v : ""; }
    public String getCdemoUserFname() { return cdemoUserFname; }
    public void setCdemoUserFname(String v) { this.cdemoUserFname = v != null ? v : ""; }
    public String getCdemoUserLname() { return cdemoUserLname; }
    public void setCdemoUserLname(String v) { this.cdemoUserLname = v != null ? v : ""; }
    public String getCdemoPgmContext() { return cdemoPgmContext; }
    public void setCdemoPgmContext(String v) { this.cdemoPgmContext = v != null ? v : ""; }
    public int getCdemoPgmReenter() { return cdemoPgmReenter; }
    public void setCdemoPgmReenter(int v) { this.cdemoPgmReenter = v; }
    public String getCdemoLastMap() { return cdemoLastMap; }
    public void setCdemoLastMap(String v) { this.cdemoLastMap = v != null ? v : ""; }
    public String getCdemoLastMapset() { return cdemoLastMapset; }
    public void setCdemoLastMapset(String v) { this.cdemoLastMapset = v != null ? v : ""; }
    public long getCdemoAcctId() { return cdemoAcctId; }
    public void setCdemoAcctId(long v) { this.cdemoAcctId = v; }
    public String getCdemoCardNum() { return cdemoCardNum; }
    public void setCdemoCardNum(String v) { this.cdemoCardNum = v != null ? v : ""; }
    public long getCdemoCustomerId() { return cdemoCustomerId; }
    public void setCdemoCustomerId(long v) { this.cdemoCustomerId = v; }
    public String getCdemoAcctStatus() { return cdemoAcctStatus; }
    public void setCdemoAcctStatus(String v) { this.cdemoAcctStatus = v != null ? v : ""; }
    public int getCdemoAcctCurrPage() { return cdemoAcctCurrPage; }
    public void setCdemoAcctCurrPage(int v) { this.cdemoAcctCurrPage = v; }
    public int getCdemoAcctTotalPages() { return cdemoAcctTotalPages; }
    public void setCdemoAcctTotalPages(int v) { this.cdemoAcctTotalPages = v; }
}
