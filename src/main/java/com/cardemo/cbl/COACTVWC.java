package com.cardemo.cbl;

import com.cardemo.cpy.*;
import com.cardemo.cpy_bms.COACTVW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Java 1:1 translation of COACTVWC.cbl (942 lines, 38 paragraphs)
 * ONLINE — Accept and process Account View request
 */
@Service
public class COACTVWC {

    private static final Logger LOG = LoggerFactory.getLogger(COACTVWC.class);

    private static final String LIT_THISPGM        = "COACTVWC";
    private static final String LIT_THISTRANID      = "CAVW";
    private static final String LIT_THISMAPSET      = "COACTVW ";
    private static final String LIT_THISMAP         = "CACTVWA";
    private static final String LIT_MENUPGM         = "COMEN01C";
    private static final String LIT_MENUTRANID      = "CM00";
    private static final String LIT_ACCTFILENAME    = "ACCTDAT ";
    private static final String LIT_CUSTFILENAME    = "CUSTDAT ";
    private static final String LIT_CARDXREFNAME_ACCT_PATH = "CXACAIX ";

    private static final String INPUT_OK    = "0";
    private static final String INPUT_ERROR = "1";
    private static final String FLG_ACCTFILTER_NOT_OK   = "0";
    private static final String FLG_ACCTFILTER_ISVALID  = "1";
    private static final String FLG_ACCTFILTER_BLANK    = " ";

    private int wsRespCd = 0;
    private int wsReasCd = 0;
    private String wsTransId = "";
    private String wsInputFlag = "\u0000";
    private String wsPfkFlag = "\u0000";
    private String wsEditAcctFlag = " ";
    private String wsEditCustFlag = " ";
    private long   wsCardRidCustId  = 0;
    private long   wsCardRidAcctId  = 0;
    private boolean foundAcctInMaster = false;
    private boolean foundCustInMaster = false;
    private String errorOpname = "";
    private String errorFile   = "";
    private String wsInfoMsg    = "";
    private String wsReturnMsg  = "";
    private String ccAcctId = "";
    private String ccardAid = "ENTER";

    private COACTVW.ScreenData screenIn  = null;
    private COACTVW.ScreenData screenOut = null;
    private COCOM01Y commarea = null;
    private CVACT01Y accountRecord = new CVACT01Y();
    private CVACT03Y cardXrefRecord = new CVACT03Y();
    private CVCUS01Y custRecord = new CVCUS01Y();
    private String xctlTarget = null;

    public String getXctlTarget() { return xctlTarget; }

    @PersistenceContext
    private EntityManager em;

    // 0000-MAIN
    public COACTVW.ScreenData mainPara(COCOM01Y commareaIn,
                                       COACTVW.ScreenData input,
                                       String aid) {
        xctlTarget = null;
        screenIn = (input != null) ? input : new COACTVW.ScreenData();
        screenOut = new COACTVW.ScreenData();
        commarea = (commareaIn != null) ? commareaIn : new COCOM01Y();
        ccardAid = (aid != null) ? aid.toUpperCase() : "ENTER";
        wsRespCd = 0; wsReasCd = 0;
        wsTransId = LIT_THISTRANID;
        wsReturnMsg = ""; wsInfoMsg = "";
        wsInputFlag = "\u0000"; wsPfkFlag = "\u0000";
        wsEditAcctFlag = " "; wsEditCustFlag = " ";
        foundAcctInMaster = false; foundCustInMaster = false;
        ccAcctId = "";

        boolean firstEntry = commarea.getCdemoFromPgm() == null
                || commarea.getCdemoFromPgm().trim().isEmpty()
                || (LIT_MENUPGM.equals(commarea.getCdemoFromPgm().trim())
                    && !commarea.isCdemoPgmReenter());
        if (firstEntry) { commarea = new COCOM01Y(); }

        boolean pfkValid = "ENTER".equals(ccardAid) || "PF3".equals(ccardAid);
        if (!pfkValid) { ccardAid = "ENTER"; }

        if ("PF3".equals(ccardAid)) {
            handlePf3Exit();
            return screenOut;
        } else if (!commarea.isCdemoPgmReenter()) {
            sendMap1000();
            commonReturn();
            return screenOut;
        } else {
            processInputs2000();
            if (INPUT_ERROR.equals(wsInputFlag)) {
                sendMap1000();
            } else {
                readAcct9000();
                sendMap1000();
            }
            commonReturn();
            return screenOut;
        }
    }

    // PF3 exit logic (extracted from 0000-MAIN EVALUATE)
    private void handlePf3Exit() {
        if (commarea.getCdemoFromTranid() == null
                || commarea.getCdemoFromTranid().trim().isEmpty()) {
            commarea.setCdemoToTranid(LIT_MENUTRANID);
        } else {
            commarea.setCdemoToTranid(commarea.getCdemoFromTranid());
        }
        if (commarea.getCdemoFromPgm() == null
                || commarea.getCdemoFromPgm().trim().isEmpty()) {
            commarea.setCdemoToProgram(LIT_MENUPGM);
        } else {
            commarea.setCdemoToProgram(commarea.getCdemoFromPgm());
        }
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromPgm(LIT_THISPGM);
        commarea.setCdemoPgmReenter(false);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
        xctlTarget = commarea.getCdemoToProgram();
    }

    // COMMON-RETURN
    private void commonReturn() {
        screenOut.errmsg = wsReturnMsg;
        commarea.setCdemoFromTranid(LIT_THISTRANID);
    }

    // 1000-SEND-MAP
    private void sendMap1000() {
        screenInit1100();
        setupScreenVars1200();
        setupScreenAttrs1300();
        sendScreen1400();
    }

    // 1100-SCREEN-INIT
    private void screenInit1100() {
        screenOut = new COACTVW.ScreenData();
        LocalDate now = LocalDate.now();
        LocalTime time = LocalTime.now();
        screenOut.title01 = COTTL01Y.CCDA_TITLE01;
        screenOut.title02 = COTTL01Y.CCDA_TITLE02;
        screenOut.trnname = LIT_THISTRANID;
        screenOut.pgmname = LIT_THISPGM;
        String mm = String.format("%02d", now.getMonthValue());
        String dd = String.format("%02d", now.getDayOfMonth());
        String yy = String.valueOf(now.getYear()).substring(2);
        screenOut.curdate = mm + "/" + dd + "/" + yy;
        screenOut.curtime = String.format("%02d:%02d:%02d",
                time.getHour(), time.getMinute(), time.getSecond());
    }

    // 1200-SETUP-SCREEN-VARS
    private void setupScreenVars1200() {
        if (!commarea.isCdemoPgmReenter()) {
            wsInfoMsg = "Enter or update id of account to display";
        } else {
            if (FLG_ACCTFILTER_BLANK.equals(wsEditAcctFlag)) {
                screenOut.acctsid = "";
            } else {
                screenOut.acctsid = ccAcctId;
            }
            if (foundAcctInMaster || foundCustInMaster) {
                screenOut.acstatus = accountRecord.getAcctActiveStatus();
                screenOut.acurbal  = fmtDec(accountRecord.getAcctCurrBal());
                screenOut.acrdlim  = fmtDec(accountRecord.getAcctCreditLimit());
                screenOut.acshlim  = fmtDec(accountRecord.getAcctCashCreditLimit());
                screenOut.acrcycr  = fmtDec(accountRecord.getAcctCurrCycCredit());
                screenOut.acrcydb  = fmtDec(accountRecord.getAcctCurrCycDebit());
                screenOut.adtopen  = accountRecord.getAcctOpenDate();
                screenOut.aexpdt   = accountRecord.getAcctExpiraionDate();
                screenOut.areisdt  = accountRecord.getAcctReissueDate();
                screenOut.aaddgrp  = accountRecord.getAcctGroupId();
            }
            if (foundCustInMaster) {
                screenOut.acstnum  = String.valueOf(custRecord.getCustId());
                String ssn = String.format("%09d", custRecord.getCustSsn());
                if (ssn.length() >= 9) {
                    screenOut.acstssn = ssn.substring(0,3) + "-"
                            + ssn.substring(3,5) + "-" + ssn.substring(5,9);
                }
                screenOut.acstfco  = String.valueOf(custRecord.getCustFicoCreditScore());
                screenOut.acstdob  = custRecord.getCustDobYyyyMmDd();
                screenOut.acsfnam  = custRecord.getCustFirstName();
                screenOut.acsmnam  = custRecord.getCustMiddleName();
                screenOut.acslnam  = custRecord.getCustLastName();
                screenOut.acsadl1  = custRecord.getCustAddrLine1();
                screenOut.acsadl2  = custRecord.getCustAddrLine2();
                screenOut.acscity  = custRecord.getCustAddrLine3();
                screenOut.acsstte  = custRecord.getCustAddrStateCd();
                screenOut.acszipc  = custRecord.getCustAddrZip();
                screenOut.acsctry  = custRecord.getCustAddrCountryCd();
                screenOut.acsphn1  = custRecord.getCustPhoneNum1();
                screenOut.acsphn2  = custRecord.getCustPhoneNum2();
                screenOut.acsgovt  = custRecord.getCustGovtIssuedId();
                screenOut.acseftc  = custRecord.getCustEftAccountId();
                screenOut.acspflg  = custRecord.getCustPriCardHolderInd();
            }
        }
        if (wsInfoMsg == null || wsInfoMsg.trim().isEmpty()) {
            wsInfoMsg = "Enter or update id of account to display";
        }
        screenOut.errmsg  = wsReturnMsg;
        screenOut.infomsg = wsInfoMsg;
    }

    // 1300-SETUP-SCREEN-ATTRS
    private void setupScreenAttrs1300() {
        if (FLG_ACCTFILTER_NOT_OK.equals(wsEditAcctFlag)) {
            screenOut.acctsidColor = "RED";
        } else {
            screenOut.acctsidColor = "DEFAULT";
        }
        if (FLG_ACCTFILTER_BLANK.equals(wsEditAcctFlag)
                && commarea.isCdemoPgmReenter()) {
            screenOut.acctsid = "*";
            screenOut.acctsidColor = "RED";
        }
    }

    // 1400-SEND-SCREEN
    private void sendScreen1400() {
        commarea.setCdemoPgmReenter(true);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
    }

    // 2000-PROCESS-INPUTS
    private void processInputs2000() {
        // 2100-RECEIVE-MAP (screenIn already populated)
        editMapInputs2200();
        commarea.setCdemoFromPgm(LIT_THISPGM);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
    }

    // 2200-EDIT-MAP-INPUTS
    private void editMapInputs2200() {
        wsInputFlag = INPUT_OK;
        wsEditAcctFlag = FLG_ACCTFILTER_ISVALID;
        String acctInput = screenIn.acctsid;
        if ("*".equals(acctInput) || acctInput == null
                || acctInput.trim().isEmpty()) {
            ccAcctId = "";
        } else {
            ccAcctId = acctInput.trim();
        }
        editAccount2210();
        if (FLG_ACCTFILTER_BLANK.equals(wsEditAcctFlag)) {
            wsReturnMsg = "No input received";
        }
    }

    // 2210-EDIT-ACCOUNT
    private void editAccount2210() {
        wsEditAcctFlag = FLG_ACCTFILTER_NOT_OK;
        if (ccAcctId.isEmpty()) {
            wsInputFlag = INPUT_ERROR;
            wsEditAcctFlag = FLG_ACCTFILTER_BLANK;
            if (wsReturnMsg.isEmpty()) {
                wsReturnMsg = "Account number not provided";
            }
            commarea.setCdemoAcctId(0);
            return;
        }
        try {
            long acctNum = Long.parseLong(ccAcctId);
            if (acctNum == 0) throw new NumberFormatException("zero");
            commarea.setCdemoAcctId(acctNum);
            wsEditAcctFlag = FLG_ACCTFILTER_ISVALID;
        } catch (NumberFormatException e) {
            wsInputFlag = INPUT_ERROR;
            wsEditAcctFlag = FLG_ACCTFILTER_NOT_OK;
            if (wsReturnMsg.isEmpty()) {
                wsReturnMsg = "Account Filter must  be a non-zero 11 digit number";
            }
            commarea.setCdemoAcctId(0);
        }
    }

    // 9000-READ-ACCT
    private void readAcct9000() {
        wsInfoMsg = "";
        wsCardRidAcctId = commarea.getCdemoAcctId();
        getCardXrefByAcct9200();
        if (FLG_ACCTFILTER_NOT_OK.equals(wsEditAcctFlag)) return;
        getAcctDataByAcct9300();
        if (!foundAcctInMaster) return;
        wsCardRidCustId = commarea.getCdemoCustId();
        getCustDataByCust9400();
    }

    // 9200-GETCARDXREF-BYACCT
    private void getCardXrefByAcct9200() {
        try {
            String acctIdStr = String.format("%011d", wsCardRidAcctId);
            CVACT03Y xref = em.createQuery(
                    "SELECT x FROM CVACT03Y x WHERE x.xrefAcctId = :acctId",
                    CVACT03Y.class)
                    .setParameter("acctId", acctIdStr)
                    .setMaxResults(1)
                    .getResultStream().findFirst().orElse(null);
            if (xref != null) {
                cardXrefRecord = xref;
                commarea.setCdemoCustId((int) xref.getXrefCustId());
                commarea.setCdemoCardNum(Long.parseLong(xref.getXrefCardNum().trim()));
            } else {
                wsInputFlag = INPUT_ERROR;
                wsEditAcctFlag = FLG_ACCTFILTER_NOT_OK;
                if (wsReturnMsg.isEmpty()) {
                    wsReturnMsg = "Account:" + acctIdStr
                            + " not found in Cross ref file.  Resp:"
                            + wsRespCd + " Reas:" + wsReasCd;
                }
            }
        } catch (Exception e) {
            wsInputFlag = INPUT_ERROR;
            wsEditAcctFlag = FLG_ACCTFILTER_NOT_OK;
            wsReturnMsg = "File Error: READ on " + LIT_CARDXREFNAME_ACCT_PATH
                    + " returned RESP " + wsRespCd + ",RESP2 " + wsReasCd;
            LOG.error("9200-GETCARDXREF-BYACCT error: {}", e.getMessage());
        }
    }

    // 9300-GETACCTDATA-BYACCT
    private void getAcctDataByAcct9300() {
        try {
            String acctIdStr = String.format("%011d", wsCardRidAcctId);
            CVACT01Y acct = em.find(CVACT01Y.class, acctIdStr);
            if (acct != null) {
                accountRecord = acct;
                foundAcctInMaster = true;
            } else {
                wsInputFlag = INPUT_ERROR;
                wsEditAcctFlag = FLG_ACCTFILTER_NOT_OK;
                foundAcctInMaster = false;
                if (wsReturnMsg.isEmpty()) {
                    wsReturnMsg = "Account:" + acctIdStr
                            + " not found in Acct Master file.Resp:"
                            + wsRespCd + " Reas:" + wsReasCd;
                }
            }
        } catch (Exception e) {
            wsInputFlag = INPUT_ERROR;
            wsEditAcctFlag = FLG_ACCTFILTER_NOT_OK;
            wsReturnMsg = "File Error: READ on " + LIT_ACCTFILENAME
                    + " returned RESP " + wsRespCd + ",RESP2 " + wsReasCd;
            LOG.error("9300-GETACCTDATA-BYACCT error: {}", e.getMessage());
        }
    }

    // 9400-GETCUSTDATA-BYCUST
    private void getCustDataByCust9400() {
        try {
            String custIdStr = String.format("%09d", wsCardRidCustId);
            CVCUS01Y cust = em.find(CVCUS01Y.class, custIdStr);
            if (cust != null) {
                custRecord = cust;
                foundCustInMaster = true;
            } else {
                wsInputFlag = INPUT_ERROR;
                wsEditCustFlag = FLG_ACCTFILTER_NOT_OK;
                foundCustInMaster = false;
                if (wsReturnMsg.isEmpty()) {
                    wsReturnMsg = "CustId:" + custIdStr
                            + " not found in customer master.Resp: "
                            + wsRespCd + " REAS:" + wsReasCd;
                }
            }
        } catch (Exception e) {
            wsInputFlag = INPUT_ERROR;
            wsEditCustFlag = FLG_ACCTFILTER_NOT_OK;
            wsReturnMsg = "File Error: READ on " + LIT_CUSTFILENAME
                    + " returned RESP " + wsRespCd + ",RESP2 " + wsReasCd;
            LOG.error("9400-GETCUSTDATA-BYCUST error: {}", e.getMessage());
        }
    }

    // SEND-PLAIN-TEXT (debug)
    private void sendPlainText() { LOG.warn("SEND-PLAIN-TEXT: {}", wsReturnMsg); }

    // SEND-LONG-TEXT (debug)
    private void sendLongText(String msg) { LOG.warn("SEND-LONG-TEXT: {}", msg); }

    // ABEND-ROUTINE
    private void abendRoutine(String code, String reason) {
        LOG.error("ABEND in {}: code={} reason={}", LIT_THISPGM, code, reason);
        throw new RuntimeException("ABEND " + code + ": " + reason);
    }

    // Utility
    private String fmtDec(java.math.BigDecimal val) {
        return (val == null) ? "0.00" : val.toPlainString();
    }
}
