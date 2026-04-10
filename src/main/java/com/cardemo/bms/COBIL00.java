package com.cardemo.bms;

/**
 * Java translation of COBIL00.bms - Billing/Payment Screen
 * BMS map COBIL0A within mapset COBIL00
 */
public class COBIL00 {
    private String trnname = "";
    private String title01 = "";
    private String curdate = "";
    private String pgmname = "";
    private String title02 = "";
    private String curtime = "";
    private String acctno = "";
    private String curbal = "";
    private String stmtbal = "";
    private String stmtdt = "";
    private String payamt = "";
    private String paydt = "";
    private String errmsg = "";
    private String fkeys = "";

    private byte acctnoAttr;
    private byte payamtAttr;
    private byte errmsgAttr;

    public COBIL00() { }

    public String getTrnname() { return trnname; }
    public void setTrnname(String v) { this.trnname = v; }
    public String getTitle01() { return title01; }
    public void setTitle01(String v) { this.title01 = v; }
    public String getCurdate() { return curdate; }
    public void setCurdate(String v) { this.curdate = v; }
    public String getPgmname() { return pgmname; }
    public void setPgmname(String v) { this.pgmname = v; }
    public String getTitle02() { return title02; }
    public void setTitle02(String v) { this.title02 = v; }
    public String getCurtime() { return curtime; }
    public void setCurtime(String v) { this.curtime = v; }
    public String getAcctno() { return acctno; }
    public void setAcctno(String v) { this.acctno = v; }
    public String getCurbal() { return curbal; }
    public void setCurbal(String v) { this.curbal = v; }
    public String getStmtbal() { return stmtbal; }
    public void setStmtbal(String v) { this.stmtbal = v; }
    public String getStmtdt() { return stmtdt; }
    public void setStmtdt(String v) { this.stmtdt = v; }
    public String getPayamt() { return payamt; }
    public void setPayamt(String v) { this.payamt = v; }
    public String getPaydt() { return paydt; }
    public void setPaydt(String v) { this.paydt = v; }
    public String getErrmsg() { return errmsg; }
    public void setErrmsg(String v) { this.errmsg = v; }
    public String getFkeys() { return fkeys; }
    public void setFkeys(String v) { this.fkeys = v; }
    public byte getAcctnoAttr() { return acctnoAttr; }
    public void setAcctnoAttr(byte v) { this.acctnoAttr = v; }
    public byte getPayamtAttr() { return payamtAttr; }
    public void setPayamtAttr(byte v) { this.payamtAttr = v; }
    public byte getErrmsgAttr() { return errmsgAttr; }
    public void setErrmsgAttr(byte v) { this.errmsgAttr = v; }
}
