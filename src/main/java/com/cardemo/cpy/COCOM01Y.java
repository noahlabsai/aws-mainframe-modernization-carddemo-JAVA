package com.cardemo.cpy;

/**
 * Java translation of COCOM01Y.cpy
 * Communication area for CardDemo application programs
 * 01 CARDDEMO-COMMAREA / CDEMO-CU00-INFO / CDEMO-CT00-INFO
 */
public class COCOM01Y {

    /** CDEMO-FROM-TRANID PIC X(04) */
    private String cdemoFromTranid = "";
    /** CDEMO-FROM-PROGRAM PIC X(08) */
    private String cdemoFromProgram = "";
    /** CDEMO-TO-TRANID PIC X(04) */
    private String cdemoToTranid = "";
    /** CDEMO-TO-PROGRAM PIC X(08) */
    private String cdemoToProgram = "";
    /** CDEMO-USER-ID PIC X(08) */
    private String cdemoUserId = "";
    /** CDEMO-USER-TYPE PIC X(01) */
    private String cdemoUserType = "";
    /** CDEMO-PGM-CONTEXT PIC 9(01) */
    private int cdemoPgmContext;

    // Customer info sub-area (CDEMO-CU00-INFO)
    /** CDEMO-CU00-CUST-ID PIC 9(09) */
    private int cdemoCu00CustId;
    /** CDEMO-CU00-ACCT-ID PIC 9(11) */
    private long cdemoCu00AcctId;
    /** CDEMO-CU00-CARD-NUM PIC X(16) */
    private String cdemoCu00CardNum = "";

    // Transaction info sub-area (CDEMO-CT00-INFO)
    /** CDEMO-CT00-TRAN-ID PIC X(16) */
    private String cdemoCt00TranId = "";
    /** CDEMO-CT00-ACCT-ID PIC 9(11) */
    private long cdemoCt00AcctId;
    /** CDEMO-CT00-CARD-NUM PIC X(16) */
    private String cdemoCt00CardNum = "";

    /** CDEMO-CUST-FNAME PIC X(25) */
    private String cdemoCustFname = "";
    /** CDEMO-CUST-MNAME PIC X(25) */
    private String cdemoCustMname = "";
    /** CDEMO-CUST-LNAME PIC X(25) */
    private String cdemoCustLname = "";
    /** CDEMO-ACCT-STATUS PIC X(01) */
    private String cdemoAcctStatus = "";
    /** CDEMO-ACCT-ID PIC 9(11) */
    private long cdemoAcctId;
    /** CDEMO-CARD-NUM PIC 9(16) */
    private long cdemoCardNum;

    /** CDEMO-LAST-MAP PIC X(07) */
    private String cdemoLastMap = "";
    /** CDEMO-LAST-MAPSET PIC X(07) */
    private String cdemoLastMapset = "";

    // User-management sub-area (used by COUSR00C/01C/02C/03C)
    private String cdemoCu02UsrSelected = "";
    private String cdemoCu03UsrSelected = "";

    // PF-key enter text (used by screen programs)
    private String cdemoPfkEnter = "";

    // Transaction sub-areas (defined locally in COTRN00C/01C/02C)
    /** CDEMO-CT01-TRN-SELECTED PIC X(16) */
    private String cdemoCt01TrnSelected = "";
    /** CDEMO-CT02-TRN-SELECTED PIC X(16) */
    private String cdemoCt02TrnSelected = "";

    // Billing sub-area (used by COBIL00C)
    /** CDEMO-CB00-TRN-SELECTED PIC X(16) */
    private String cdemoCb00TrnSelected = "";
    /** CDEMO-CB00-PAGE-NUM PIC 9(08) */
    private int cdemoCb00PageNum;

    public COCOM01Y() {}

    // --- Getters and Setters ---
    public String getCdemoFromTranid() { return cdemoFromTranid; }
    public void setCdemoFromTranid(String v) { this.cdemoFromTranid = v != null ? v : ""; }

    public String getCdemoFromProgram() { return cdemoFromProgram; }
    public void setCdemoFromProgram(String v) { this.cdemoFromProgram = v != null ? v : ""; }
    // Alias used by some programs
    public String getCdemoFromPgm() { return cdemoFromProgram; }
    public void setCdemoFromPgm(String v) { setCdemoFromProgram(v); }

    public String getCdemoToTranid() { return cdemoToTranid; }
    public void setCdemoToTranid(String v) { this.cdemoToTranid = v != null ? v : ""; }

    public String getCdemoToProgram() { return cdemoToProgram; }
    public void setCdemoToProgram(String v) { this.cdemoToProgram = v != null ? v : ""; }

    public String getCdemoUserId() { return cdemoUserId; }
    public void setCdemoUserId(String v) { this.cdemoUserId = v != null ? v : ""; }

    public String getCdemoUserType() { return cdemoUserType; }
    public void setCdemoUserType(String v) { this.cdemoUserType = v != null ? v : ""; }

    public int getCdemoPgmContext() { return cdemoPgmContext; }
    public void setCdemoPgmContext(int v) { this.cdemoPgmContext = v; }

    public int getCdemoCu00CustId() { return cdemoCu00CustId; }
    public void setCdemoCu00CustId(int v) { this.cdemoCu00CustId = v; }

    public long getCdemoCu00AcctId() { return cdemoCu00AcctId; }
    public void setCdemoCu00AcctId(long v) { this.cdemoCu00AcctId = v; }

    public String getCdemoCu00CardNum() { return cdemoCu00CardNum; }
    public void setCdemoCu00CardNum(String v) { this.cdemoCu00CardNum = v != null ? v : ""; }

    public String getCdemoCt00TranId() { return cdemoCt00TranId; }
    public void setCdemoCt00TranId(String v) { this.cdemoCt00TranId = v != null ? v : ""; }

    public long getCdemoCt00AcctId() { return cdemoCt00AcctId; }
    public void setCdemoCt00AcctId(long v) { this.cdemoCt00AcctId = v; }

    public String getCdemoCt00CardNum() { return cdemoCt00CardNum; }
    public void setCdemoCt00CardNum(String v) { this.cdemoCt00CardNum = v != null ? v : ""; }

    public String getCdemoLastMap() { return cdemoLastMap; }
    public void setCdemoLastMap(String v) { this.cdemoLastMap = v != null ? v : ""; }

    public String getCdemoLastMapset() { return cdemoLastMapset; }
    public void setCdemoLastMapset(String v) { this.cdemoLastMapset = v != null ? v : ""; }

    // 88-level condition helpers for CDEMO-PGM-CONTEXT
    public boolean isCdemoPgmReenter() { return cdemoPgmContext == 1; }
    public void setCdemoPgmReenter(boolean v) { this.cdemoPgmContext = v ? 1 : 0; }

    // Customer name fields
    public String getCdemoCustFname() { return cdemoCustFname; }
    public void setCdemoCustFname(String v) { this.cdemoCustFname = v != null ? v : ""; }
    public String getCdemoCustMname() { return cdemoCustMname; }
    public void setCdemoCustMname(String v) { this.cdemoCustMname = v != null ? v : ""; }
    public String getCdemoCustLname() { return cdemoCustLname; }
    public void setCdemoCustLname(String v) { this.cdemoCustLname = v != null ? v : ""; }

    public String getCdemoAcctStatus() { return cdemoAcctStatus; }
    public void setCdemoAcctStatus(String v) { this.cdemoAcctStatus = v != null ? v : ""; }

    public long getCdemoAcctId() { return cdemoAcctId; }
    public void setCdemoAcctId(long v) { this.cdemoAcctId = v; }

    public long getCdemoCardNum() { return cdemoCardNum; }
    public void setCdemoCardNum(long v) { this.cdemoCardNum = v; }

    // User-management sub-area
    public String getCdemoCu02UsrSelected() { return cdemoCu02UsrSelected; }
    public void setCdemoCu02UsrSelected(String v) { this.cdemoCu02UsrSelected = v != null ? v : ""; }
    public String getCdemoCu03UsrSelected() { return cdemoCu03UsrSelected; }
    public void setCdemoCu03UsrSelected(String v) { this.cdemoCu03UsrSelected = v != null ? v : ""; }

    // PF-key enter
    public String getCdemoPfkEnter() { return cdemoPfkEnter; }
    public void setCdemoPfkEnter(String v) { this.cdemoPfkEnter = v != null ? v : ""; }

    // Transaction selection
    public String getCdemoCt01TrnSelected() { return cdemoCt01TrnSelected; }
    public void setCdemoCt01TrnSelected(String v) { this.cdemoCt01TrnSelected = v != null ? v : ""; }
    public String getCdemoCt02TrnSelected() { return cdemoCt02TrnSelected; }
    public void setCdemoCt02TrnSelected(String v) { this.cdemoCt02TrnSelected = v != null ? v : ""; }

    // Billing selection
    public String getCdemoCb00TrnSelected() { return cdemoCb00TrnSelected; }
    public void setCdemoCb00TrnSelected(String v) { this.cdemoCb00TrnSelected = v != null ? v : ""; }
    public int getCdemoCb00PageNum() { return cdemoCb00PageNum; }
    public void setCdemoCb00PageNum(int v) { this.cdemoCb00PageNum = v; }

    // 88-level conditions for CDEMO-USER-TYPE
    public boolean isCdemoUsrtypAdmin() { return "A".equals(cdemoUserType); }
    public boolean isCdemoUsrtypUser() { return "U".equals(cdemoUserType); }

    // 88-level for CDEMO-PGM-CONTEXT
    public boolean isCdemoPgmEnter() { return cdemoPgmContext == 0; }
    public void setCdemoPgmEnter(boolean v) { this.cdemoPgmContext = v ? 0 : 1; }

    // Alias: setCdemoUsrtyp -> setCdemoUserType (used by some cbl/ programs)
    public void setCdemoUsrtyp(String v) { setCdemoUserType(v); }
    public String getCdemoUsrtyp() { return getCdemoUserType(); }

    // Alias: getCdemoCustId -> getCdemoCu00CustId (used by some cbl/ programs)
    public int getCdemoCustId() { return cdemoCu00CustId; }
    public void setCdemoCustId(int v) { this.cdemoCu00CustId = v; }

    // --- CICS EIB fields (EXEC INTERFACE BLOCK) ---
    private int eibcalen;
    private String eibaid = "";
    private int resp;
    private int ctx;

    public int getEibcalen() { return eibcalen; }
    public void setEibcalen(int v) { this.eibcalen = v; }
    public String getEibaid() { return eibaid; }
    public void setEibaid(String v) { this.eibaid = v != null ? v : ""; }
    public int getResp() { return resp; }
    public void setResp(int v) { this.resp = v; }
    public int getCtx() { return ctx; }
    public void setCtx(int v) { this.ctx = v; }

    // --- CCARD-AID fields (BMS AID byte) ---
    private String ccardAid = "";
    private int ccardAidPfkey;
    private String ccardErrorMsg = "";
    // --- CCARD-NEXT fields (screen navigation) ---
    private String ccardNextProg = "";
    private String ccardNextMapset = "";
    private String ccardNextMap = "";

    public String getCcardAid() { return ccardAid; }
    public void setCcardAid(String v) { this.ccardAid = v != null ? v : ""; }
    public int getCcardAidPfkey() { return ccardAidPfkey; }
    public void setCcardAidPfkey(int v) { this.ccardAidPfkey = v; }
    public String getCcardErrorMsg() { return ccardErrorMsg; }
    public void setCcardErrorMsg(String v) { this.ccardErrorMsg = v != null ? v : ""; }
    public String getCcardNextProg() { return ccardNextProg; }
    public void setCcardNextProg(String v) { this.ccardNextProg = v != null ? v : ""; }
    public String getCcardNextMapset() { return ccardNextMapset; }
    public void setCcardNextMapset(String v) { this.ccardNextMapset = v != null ? v : ""; }
    public String getCcardNextMap() { return ccardNextMap; }
    public void setCcardNextMap(String v) { this.ccardNextMap = v != null ? v : ""; }

    /** Reset all fields to initial values (COBOL INITIALIZE) */
    public void initialize() {
        cdemoFromTranid = ""; cdemoFromProgram = "";
        cdemoToTranid = ""; cdemoToProgram = "";
        cdemoUserId = ""; cdemoUserType = "";
        cdemoPgmContext = 0;
        cdemoCu00CustId = 0; cdemoCu00AcctId = 0; cdemoCu00CardNum = "";
        cdemoCt00TranId = ""; cdemoCt00AcctId = 0; cdemoCt00CardNum = "";
        cdemoLastMap = ""; cdemoLastMapset = "";
        cdemoCustFname = ""; cdemoCustMname = ""; cdemoCustLname = "";
        cdemoAcctStatus = ""; cdemoAcctId = 0; cdemoCardNum = 0;
        cdemoCu02UsrSelected = ""; cdemoCu03UsrSelected = "";
        cdemoPfkEnter = "";
        cdemoCt01TrnSelected = ""; cdemoCt02TrnSelected = "";
        eibcalen = 0; eibaid = ""; resp = 0; ctx = 0;
        ccardAid = ""; ccardAidPfkey = 0; ccardErrorMsg = "";
        ccardNextProg = ""; ccardNextMapset = ""; ccardNextMap = "";
        cdemoCb00TrnSelected = ""; cdemoCb00PageNum = 0;
    }
}
