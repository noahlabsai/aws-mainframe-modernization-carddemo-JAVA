package com.cardemo.bms;

/**
 * Java translation of COSGN00.bms - Login Screen
 * BMS map COSGN0A within mapset COSGN00
 * Fields: TRNNAME, TITLE01, CURDATE, PGMNAME, TITLE02, CURTIME,
 *         APPLIDL, SESSION, USERID, PASSWD, ERRMSG, FKEYS
 */
public class COSGN00 {
    private String trnname = "";      // PIC X(4) - Transaction name
    private String title01 = "";      // PIC X(40) - Screen title line 1
    private String curdate = "";      // PIC X(8) - Current date
    private String pgmname = "";      // PIC X(8) - Program name
    private String title02 = "";      // PIC X(40) - Screen title line 2
    private String curtime = "";      // PIC X(8) - Current time
    private String applidl = "";      // PIC X(8) - CICS APPLID
    private String session = "";      // PIC X(8) - Session ID
    private String userid = "";       // PIC X(8) - User ID input
    private String passwd = "";       // PIC X(8) - Password input
    private String errmsg = "";       // PIC X(78) - Error message
    private String fkeys = "";        // PIC X(24) - Function key labels

    // Attribute bytes for each field (for SEND MAP with attributes)
    private byte trnameAttr;
    private byte title01Attr;
    private byte curdateAttr;
    private byte pgmnameAttr;
    private byte title02Attr;
    private byte curtimeAttr;
    private byte applidlAttr;
    private byte sessionAttr;
    private byte useridAttr;
    private byte passwdAttr;
    private byte errmsgAttr;
    private byte fkeysAttr;

    public COSGN00() { }

    // Getters and setters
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
    public String getApplidl() { return applidl; }
    public void setApplidl(String v) { this.applidl = v; }
    public String getSession() { return session; }
    public void setSession(String v) { this.session = v; }
    public String getUserid() { return userid; }
    public void setUserid(String v) { this.userid = v; }
    public String getPasswd() { return passwd; }
    public void setPasswd(String v) { this.passwd = v; }
    public String getErrmsg() { return errmsg; }
    public void setErrmsg(String v) { this.errmsg = v; }
    public String getFkeys() { return fkeys; }
    public void setFkeys(String v) { this.fkeys = v; }

    public byte getTrnameAttr() { return trnameAttr; }
    public void setTrnameAttr(byte v) { this.trnameAttr = v; }
    public byte getTitle01Attr() { return title01Attr; }
    public void setTitle01Attr(byte v) { this.title01Attr = v; }
    public byte getCurdateAttr() { return curdateAttr; }
    public void setCurdateAttr(byte v) { this.curdateAttr = v; }
    public byte getPgmnameAttr() { return pgmnameAttr; }
    public void setPgmnameAttr(byte v) { this.pgmnameAttr = v; }
    public byte getTitle02Attr() { return title02Attr; }
    public void setTitle02Attr(byte v) { this.title02Attr = v; }
    public byte getCurtimeAttr() { return curtimeAttr; }
    public void setCurtimeAttr(byte v) { this.curtimeAttr = v; }
    public byte getApplidlAttr() { return applidlAttr; }
    public void setApplidlAttr(byte v) { this.applidlAttr = v; }
    public byte getSessionAttr() { return sessionAttr; }
    public void setSessionAttr(byte v) { this.sessionAttr = v; }
    public byte getUseridAttr() { return useridAttr; }
    public void setUseridAttr(byte v) { this.useridAttr = v; }
    public byte getPasswdAttr() { return passwdAttr; }
    public void setPasswdAttr(byte v) { this.passwdAttr = v; }
    public byte getErrmsgAttr() { return errmsgAttr; }
    public void setErrmsgAttr(byte v) { this.errmsgAttr = v; }
    public byte getFkeysAttr() { return fkeysAttr; }
    public void setFkeysAttr(byte v) { this.fkeysAttr = v; }
}
