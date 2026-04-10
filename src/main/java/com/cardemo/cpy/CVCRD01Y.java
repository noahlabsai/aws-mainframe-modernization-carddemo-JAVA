package com.cardemo.cpy;

/**
 * Java translation of CVCRD01Y.cpy
 * 01 CC-WORK-AREAS - Card work areas and AID key definitions
 */
public class CVCRD01Y {

    // --- 05 CC-WORK-AREA ---
    /** 10 CCARD-AID PIC X(5) */
    private String ccardAid = "";

    // 88-level conditions for CCARD-AID
    public boolean isCcardAidEnter()  { return "ENTER".equals(ccardAid); }
    public boolean isCcardAidClear()  { return "CLEAR".equals(ccardAid); }
    public boolean isCcardAidPa1()    { return "PA1".equals(ccardAid.trim()); }
    public boolean isCcardAidPa2()    { return "PA2".equals(ccardAid.trim()); }
    public boolean isCcardAidPf1()    { return "PF1".equals(ccardAid.trim()); }
    public boolean isCcardAidPf2()    { return "PF2".equals(ccardAid.trim()); }
    public boolean isCcardAidPf3()    { return "PF3".equals(ccardAid.trim()); }
    public boolean isCcardAidPf4()    { return "PF4".equals(ccardAid.trim()); }
    public boolean isCcardAidPf5()    { return "PF5".equals(ccardAid.trim()); }
    public boolean isCcardAidPf6()    { return "PF6".equals(ccardAid.trim()); }
    public boolean isCcardAidPf7()    { return "PF7".equals(ccardAid.trim()); }
    public boolean isCcardAidPf8()    { return "PF8".equals(ccardAid.trim()); }
    public boolean isCcardAidPf9()    { return "PF9".equals(ccardAid.trim()); }
    public boolean isCcardAidPf10()   { return "PF10".equals(ccardAid.trim()); }
    public boolean isCcardAidPf11()   { return "PF11".equals(ccardAid.trim()); }
    public boolean isCcardAidPf12()   { return "PF12".equals(ccardAid.trim()); }

    /** 10 CCARD-LAST-SCREEN PIC X(4) */
    private String ccardLastScreen = "";
    /** 10 CCARD-NEXT-SCREEN PIC X(4) */
    private String ccardNextScreen = "";

    public CVCRD01Y() {}

    // --- Getters and Setters ---
    public String getCcardAid() { return ccardAid; }
    public void setCcardAid(String v) { this.ccardAid = v != null ? v : ""; }

    public String getCcardLastScreen() { return ccardLastScreen; }
    public void setCcardLastScreen(String v) { this.ccardLastScreen = v != null ? v : ""; }

    public String getCcardNextScreen() { return ccardNextScreen; }
    public void setCcardNextScreen(String v) { this.ccardNextScreen = v != null ? v : ""; }
}
