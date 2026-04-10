package com.cardemo.bms;

/**
 * Java translation of COACTUP.bms - Account Update Screen
 * BMS map CACTUPA within mapset COACTUP
 * Large screen with account details, customer info, card info
 */
public class COACTUP {
    private String trnname = "";
    private String title01 = "";
    private String curdate = "";
    private String pgmname = "";
    private String title02 = "";
    private String curtime = "";
    private String actidin = "";
    private String atefld = "";
    private String actsttus = "";
    private String curbal = "";
    private String crdlimit = "";
    private String cashadvl = "";
    private String openyy = "";
    private String openmm = "";
    private String opendd = "";
    private String expyy = "";
    private String expmm = "";
    private String expdd = "";
    private String retefld = "";
    private String grtefld = "";
    private String aptefld = "";
    private String fistname = "";
    private String midname = "";
    private String lastname = "";
    private String atefld2 = "";
    private String addr1 = "";
    private String addr2 = "";
    private String sttefld = "";
    private String zipfld = "";
    private String cntyfld = "";
    private String phonef1 = "";
    private String phonef2 = "";
    private String phonef3 = "";
    private String fico = "";
    private String confirm = "";
    private String errmsg = "";
    private String fkeys = "";
    private String infomsg = "";

    // Attribute bytes
    private byte actidinAttr;
    private byte actsttusAttr;
    private byte curbalAttr;
    private byte crdlimitAttr;
    private byte cashadvlAttr;
    private byte confirmAttr;
    private byte errmsgAttr;

    public COACTUP() { }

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
    public String getActidin() { return actidin; }
    public void setActidin(String v) { this.actidin = v; }
    public String getAtefld() { return atefld; }
    public void setAtefld(String v) { this.atefld = v; }
    public String getActsttus() { return actsttus; }
    public void setActsttus(String v) { this.actsttus = v; }
    public String getCurbal() { return curbal; }
    public void setCurbal(String v) { this.curbal = v; }
    public String getCrdlimit() { return crdlimit; }
    public void setCrdlimit(String v) { this.crdlimit = v; }
    public String getCashadvl() { return cashadvl; }
    public void setCashadvl(String v) { this.cashadvl = v; }
    public String getOpenyy() { return openyy; }
    public void setOpenyy(String v) { this.openyy = v; }
    public String getOpenmm() { return openmm; }
    public void setOpenmm(String v) { this.openmm = v; }
    public String getOpendd() { return opendd; }
    public void setOpendd(String v) { this.opendd = v; }
    public String getExpyy() { return expyy; }
    public void setExpyy(String v) { this.expyy = v; }
    public String getExpmm() { return expmm; }
    public void setExpmm(String v) { this.expmm = v; }
    public String getExpdd() { return expdd; }
    public void setExpdd(String v) { this.expdd = v; }
    public String getRetefld() { return retefld; }
    public void setRetefld(String v) { this.retefld = v; }
    public String getGrtefld() { return grtefld; }
    public void setGrtefld(String v) { this.grtefld = v; }
    public String getAptefld() { return aptefld; }
    public void setAptefld(String v) { this.aptefld = v; }
    public String getFistname() { return fistname; }
    public void setFistname(String v) { this.fistname = v; }
    public String getMidname() { return midname; }
    public void setMidname(String v) { this.midname = v; }
    public String getLastname() { return lastname; }
    public void setLastname(String v) { this.lastname = v; }
    public String getAtefld2() { return atefld2; }
    public void setAtefld2(String v) { this.atefld2 = v; }
    public String getAddr1() { return addr1; }
    public void setAddr1(String v) { this.addr1 = v; }
    public String getAddr2() { return addr2; }
    public void setAddr2(String v) { this.addr2 = v; }
    public String getSttefld() { return sttefld; }
    public void setSttefld(String v) { this.sttefld = v; }
    public String getZipfld() { return zipfld; }
    public void setZipfld(String v) { this.zipfld = v; }
    public String getCntyfld() { return cntyfld; }
    public void setCntyfld(String v) { this.cntyfld = v; }
    public String getPhonef1() { return phonef1; }
    public void setPhonef1(String v) { this.phonef1 = v; }
    public String getPhonef2() { return phonef2; }
    public void setPhonef2(String v) { this.phonef2 = v; }
    public String getPhonef3() { return phonef3; }
    public void setPhonef3(String v) { this.phonef3 = v; }
    public String getFico() { return fico; }
    public void setFico(String v) { this.fico = v; }
    public String getConfirm() { return confirm; }
    public void setConfirm(String v) { this.confirm = v; }
    public String getErrmsg() { return errmsg; }
    public void setErrmsg(String v) { this.errmsg = v; }
    public String getFkeys() { return fkeys; }
    public void setFkeys(String v) { this.fkeys = v; }
    public String getInfomsg() { return infomsg; }
    public void setInfomsg(String v) { this.infomsg = v; }

    public byte getActidinAttr() { return actidinAttr; }
    public void setActidinAttr(byte v) { this.actidinAttr = v; }
    public byte getActsttusAttr() { return actsttusAttr; }
    public void setActsttusAttr(byte v) { this.actsttusAttr = v; }
    public byte getCurbalAttr() { return curbalAttr; }
    public void setCurbalAttr(byte v) { this.curbalAttr = v; }
    public byte getCrdlimitAttr() { return crdlimitAttr; }
    public void setCrdlimitAttr(byte v) { this.crdlimitAttr = v; }
    public byte getCashadvlAttr() { return cashadvlAttr; }
    public void setCashadvlAttr(byte v) { this.cashadvlAttr = v; }
    public byte getConfirmAttr() { return confirmAttr; }
    public void setConfirmAttr(byte v) { this.confirmAttr = v; }
    public byte getErrmsgAttr() { return errmsgAttr; }
    public void setErrmsgAttr(byte v) { this.errmsgAttr = v; }
}
