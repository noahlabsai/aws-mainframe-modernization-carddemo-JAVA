package com.cardemo.bms;

/**
 * Java translation of COCRDSL.bms - Card Selection Screen
 * BMS map CCRDSLA within mapset COCRDSL
 */
public class COCRDSL {
    private String trnname = "";
    private String title01 = "";
    private String curdate = "";
    private String pgmname = "";
    private String title02 = "";
    private String curtime = "";
    private String acctno = "";
    private String cardno = "";
    private String crdname = "";
    private String crdstcd = "";
    private String sel = "";
    private String errmsg = "";
    private String fkeys = "";

    private byte acctnoAttr;
    private byte selAttr;
    private byte errmsgAttr;

    public COCRDSL() { }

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
    public String getCardno() { return cardno; }
    public void setCardno(String v) { this.cardno = v; }
    public String getCrdname() { return crdname; }
    public void setCrdname(String v) { this.crdname = v; }
    public String getCrdstcd() { return crdstcd; }
    public void setCrdstcd(String v) { this.crdstcd = v; }
    public String getSel() { return sel; }
    public void setSel(String v) { this.sel = v; }
    public String getErrmsg() { return errmsg; }
    public void setErrmsg(String v) { this.errmsg = v; }
    public String getFkeys() { return fkeys; }
    public void setFkeys(String v) { this.fkeys = v; }
    public byte getAcctnoAttr() { return acctnoAttr; }
    public void setAcctnoAttr(byte v) { this.acctnoAttr = v; }
    public byte getSelAttr() { return selAttr; }
    public void setSelAttr(byte v) { this.selAttr = v; }
    public byte getErrmsgAttr() { return errmsgAttr; }
    public void setErrmsgAttr(byte v) { this.errmsgAttr = v; }
}
