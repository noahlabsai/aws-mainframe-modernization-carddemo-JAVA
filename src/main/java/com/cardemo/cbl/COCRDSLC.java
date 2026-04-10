package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Java translation of COCRDSLC.cbl (887 lines)
 * ONLINE - Credit Card Detail/Search screen.
 * Paragraphs: 0000-MAIN, COMMON-RETURN, 1000-SEND-MAP, 1100-SCREEN-INIT,
 *   1200-SETUP-SCREEN-VARS, 1300-SETUP-SCREEN-ATTRS, 1400-SEND-SCREEN,
 *   2000-PROCESS-INPUTS, 2100-RECEIVE-MAP, 2200-EDIT-MAP-INPUTS,
 *   2210-EDIT-ACCOUNT, 2220-EDIT-CARD, 9000-READ-DATA,
 *   9100-GETCARD-BYACCTCARD, 9150-GETCARD-BYACCT,
 *   SEND-LONG-TEXT, SEND-PLAIN-TEXT, YYYY-STORE-PFKEY, ABEND-ROUTINE
 */
public class COCRDSLC {
    private static final Logger LOG = LoggerFactory.getLogger(COCRDSLC.class);

    // Literals (WS-LITERALS)
    private static final String LIT_THISPGM       = "COCRDSLC";
    private static final String LIT_THISTRANID     = "CCDL";
    private static final String LIT_THISMAPSET     = "COCRDSL";
    private static final String LIT_THISMAP        = "CCRDSLA";
    private static final String LIT_CCLISTPGM      = "COCRDLIC";
    private static final String LIT_CCLISTTRANID   = "CCLI";
    private static final String LIT_CCLISTMAPSET   = "COCRDLI";
    private static final String LIT_CCLISTMAP      = "CCRDSLA";
    private static final String LIT_MENUPGM        = "COMEN01C";
    private static final String LIT_MENUTRANID     = "CM00";
    private static final String LIT_CARDFILENAME   = "CARDDAT";
    private static final String LIT_CARDFILENAME_ACCT = "CARDAIX";

    // Interfaces
    public interface ScreenIO { void sendMap(String mapset, String map, Map<String,Object> d); Map<String,String> receiveMap(String mapset, String map); void sendText(String text); }
    public interface CardFileIO { CVACT02Y readByCardNum(String cardNum); CVACT02Y readByAcctId(String acctId); }
    public interface TransferControl { void xctl(String program, COCOM01Y commarea); void returnTransid(String transid, COCOM01Y commarea); }

    private final ScreenIO screenIO;
    private final CardFileIO cardFileIO;
    private final TransferControl transferControl;
    private COCOM01Y commarea;

    // WS-MISC-STORAGE
    private int wsRespCd;
    private int wsReasCd;
    private String wsTransid = "";
    private boolean inputOk;
    private boolean inputError;
    private boolean flgAcctfilterNotOk;
    private boolean flgAcctfilterIsValid;
    private boolean flgAcctfilterBlank;
    private boolean flgCardfilterNotOk;
    private boolean flgCardfilterIsValid;
    private boolean flgCardfilterBlank;
    private boolean wsReturnFlagOn;
    private boolean pfkValid;
    private String wsInfoMsg = "";
    private String wsReturnMsg = "";
    private boolean foundCardsForAccount;

    // CC-WORK-AREA (from CVCRD01Y)
    private String ccAcctId = "";
    private long ccAcctIdN;
    private String ccCardNum = "";
    private long ccCardNumN;

    // Card record fields for display
    private String cardEmbossedName = "";
    private String cardExpiryYear = "";
    private String cardExpiryMonth = "";
    private String cardActiveStatus = "";

    // WS-THIS-PROGCOMMAREA
    private String caFromProgram = "";
    private String caFromTranid = "";

    // Screen input fields
    private String acctSidI = "";
    private String cardSidI = "";

    public COCRDSLC(ScreenIO screenIO, CardFileIO cardFileIO, TransferControl transferControl, COCOM01Y commarea) {
        this.screenIO = screenIO;
        this.cardFileIO = cardFileIO;
        this.transferControl = transferControl;
        this.commarea = commarea != null ? commarea : new COCOM01Y();
    }

    /** 0000-MAIN */
    public void execute() {
        try {
            ccAcctId = ""; ccCardNum = ""; wsReturnMsg = ""; wsInfoMsg = "";
            inputOk = false; inputError = false; foundCardsForAccount = false;
            flgAcctfilterBlank = false; flgAcctfilterNotOk = false; flgAcctfilterIsValid = false;
            flgCardfilterBlank = false; flgCardfilterNotOk = false; flgCardfilterIsValid = false;
            wsTransid = LIT_THISTRANID;
            wsReturnMsg = "";
            pfkValid = false;

            storePfkey();

            // Validate PF keys
            String aid = commarea.getCcardAid() != null ? commarea.getCcardAid() : "";
            if ("ENTER".equals(aid) || "PFK03".equals(aid)) { pfkValid = true; }
            if (!pfkValid) { aid = "ENTER"; }

            // EVALUATE TRUE
            if ("PFK03".equals(aid)) {
                processPf3Exit();
                return;
            } else if (commarea.isCdemoPgmEnter() && LIT_CCLISTPGM.equals(commarea.getCdemoFromProgram())) {
                // Coming from credit card list - criteria already validated
                inputOk = true;
                ccAcctIdN = commarea.getCdemoAcctId();
                ccCardNumN = commarea.getCdemoCardNum();
                ccAcctId = String.valueOf(ccAcctIdN);
                ccCardNum = String.valueOf(ccCardNumN);
                readData9000();
                sendMap1000();
                commonReturn();
                return;
            } else if (commarea.isCdemoPgmEnter()) {
                // Coming from some other context - gather criteria
                sendMap1000();
                commonReturn();
                return;
            } else if (commarea.isCdemoPgmReenter()) {
                processInputs2000();
                if (inputError) {
                    sendMap1000();
                    commonReturn();
                    return;
                } else {
                    readData9000();
                    sendMap1000();
                    commonReturn();
                    return;
                }
            } else {
                // WHEN OTHER - unexpected
                wsReturnMsg = "UNEXPECTED DATA SCENARIO";
                screenIO.sendText(wsReturnMsg);
                return;
            }
        } catch (Exception e) {
            LOG.error("ABEND in COCRDSLC: {}", e.getMessage(), e);
            abendRoutine(e.getMessage());
        }
    }

    /** PF3 exit - XCTL to calling program or main menu */
    private void processPf3Exit() {
        String toTranid = (commarea.getCdemoFromTranid() == null || commarea.getCdemoFromTranid().isBlank())
                ? LIT_MENUTRANID : commarea.getCdemoFromTranid();
        String toProgram = (commarea.getCdemoFromProgram() == null || commarea.getCdemoFromProgram().isBlank())
                ? LIT_MENUPGM : commarea.getCdemoFromProgram();
        commarea.setCdemoToTranid(toTranid);
        commarea.setCdemoToProgram(toProgram);
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoUserType("U");
        commarea.setCdemoPgmEnter(true);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
        transferControl.xctl(toProgram, commarea);
    }

    /** COMMON-RETURN */
    private void commonReturn() {
        commarea.setCcardErrorMsg(wsReturnMsg);
        transferControl.returnTransid(LIT_THISTRANID, commarea);
    }

    /** 1000-SEND-MAP */
    private void sendMap1000() {
        screenInit1100();
        setupScreenVars1200();
        setupScreenAttrs1300();
        sendScreen1400();
    }

    /** 1100-SCREEN-INIT */
    private void screenInit1100() {
        LocalDateTime now = LocalDateTime.now();
        screenData.clear();
        screenData.put("TITLE01", COTTL01Y.CCDA_TITLE01);
        screenData.put("TITLE02", COTTL01Y.CCDA_TITLE02);
        screenData.put("TRNNAME", LIT_THISTRANID);
        screenData.put("PGMNAME", LIT_THISPGM);
        screenData.put("CURDATE", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        screenData.put("CURTIME", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
    private final Map<String,Object> screenData = new HashMap<>();

    /** 1200-SETUP-SCREEN-VARS */
    private void setupScreenVars1200() {
        if (commarea.getEibcalen() == 0) {
            wsInfoMsg = "Please enter Account and Card Number";
        } else {
            if (commarea.getCdemoAcctId() == 0) {
                screenData.put("ACCTSID", "");
            } else {
                screenData.put("ACCTSID", ccAcctId);
            }
            if (commarea.getCdemoCardNum() == 0) {
                screenData.put("CARDSID", "");
            } else {
                screenData.put("CARDSID", ccCardNum);
            }
            if (foundCardsForAccount) {
                screenData.put("CRDNAME", cardEmbossedName);
                screenData.put("EXPMON", cardExpiryMonth);
                screenData.put("EXPYEAR", cardExpiryYear);
                screenData.put("CRDSTCD", cardActiveStatus);
            }
        }
        if (wsInfoMsg.isBlank()) { wsInfoMsg = "Please enter Account and Card Number"; }
        screenData.put("ERRMSG", wsReturnMsg);
        screenData.put("INFOMSG", wsInfoMsg);
    }

    /** 1300-SETUP-SCREEN-ATTRS */
    private void setupScreenAttrs1300() {
        boolean fromList = LIT_CCLISTMAPSET.equals(commarea.getCdemoLastMapset())
                && LIT_CCLISTPGM.equals(commarea.getCdemoFromProgram());
        screenData.put("ACCTSID_PROT", fromList);
        screenData.put("CARDSID_PROT", fromList);

        // Cursor position
        if (flgAcctfilterNotOk || flgAcctfilterBlank) {
            screenData.put("CURSOR", "ACCTSID");
        } else if (flgCardfilterNotOk || flgCardfilterBlank) {
            screenData.put("CURSOR", "CARDSID");
        } else {
            screenData.put("CURSOR", "ACCTSID");
        }

        // Color
        if (fromList) {
            screenData.put("ACCTSID_COLOR", "DEFAULT");
            screenData.put("CARDSID_COLOR", "DEFAULT");
        }
        if (flgAcctfilterNotOk) { screenData.put("ACCTSID_COLOR", "RED"); }
        if (flgCardfilterNotOk) { screenData.put("CARDSID_COLOR", "RED"); }
        if (flgAcctfilterBlank && commarea.isCdemoPgmReenter()) {
            screenData.put("ACCTSID", "*");
            screenData.put("ACCTSID_COLOR", "RED");
        }
        if (flgCardfilterBlank && commarea.isCdemoPgmReenter()) {
            screenData.put("CARDSID", "*");
            screenData.put("CARDSID_COLOR", "RED");
        }
        if (wsInfoMsg.isBlank()) {
            screenData.put("INFOMSG_HIDDEN", true);
        } else {
            screenData.put("INFOMSG_HIDDEN", false);
        }
    }

    /** 1400-SEND-SCREEN */
    private void sendScreen1400() {
        commarea.setCcardNextMapset(LIT_THISMAPSET);
        commarea.setCcardNextMap(LIT_THISMAP);
        commarea.setCdemoPgmReenter(true);
        screenIO.sendMap(LIT_THISMAPSET, LIT_THISMAP, screenData);
    }

    /** 2000-PROCESS-INPUTS */
    private void processInputs2000() {
        receiveMap2100();
        editMapInputs2200();
        commarea.setCcardErrorMsg(wsReturnMsg);
        commarea.setCcardNextProg(LIT_THISPGM);
        commarea.setCcardNextMapset(LIT_THISMAPSET);
        commarea.setCcardNextMap(LIT_THISMAP);
    }

    /** 2100-RECEIVE-MAP */
    private void receiveMap2100() {
        Map<String,String> received = screenIO.receiveMap(LIT_THISMAPSET, LIT_THISMAP);
        acctSidI = received.getOrDefault("ACCTSID", "").trim();
        cardSidI = received.getOrDefault("CARDSID", "").trim();
    }

    /** 2200-EDIT-MAP-INPUTS */
    private void editMapInputs2200() {
        inputOk = true; inputError = false;
        flgCardfilterIsValid = true; flgAcctfilterIsValid = true;
        flgAcctfilterBlank = false; flgAcctfilterNotOk = false;
        flgCardfilterBlank = false; flgCardfilterNotOk = false;

        // Replace * with empty
        if ("*".equals(acctSidI) || acctSidI.isBlank()) { ccAcctId = ""; } else { ccAcctId = acctSidI; }
        if ("*".equals(cardSidI) || cardSidI.isBlank()) { ccCardNum = ""; } else { ccCardNum = cardSidI; }

        editAccount2210();
        editCard2220();

        // Cross field edits
        if (flgAcctfilterBlank && flgCardfilterBlank) {
            wsReturnMsg = "No input received";
            inputError = true;
        }
    }

    /** 2210-EDIT-ACCOUNT */
    private void editAccount2210() {
        flgAcctfilterNotOk = true;
        // Not supplied
        if (ccAcctId.isEmpty() || "0".repeat(11).equals(ccAcctId)) {
            inputError = true;
            flgAcctfilterBlank = true; flgAcctfilterNotOk = false;
            if (wsReturnMsg.isEmpty()) { wsReturnMsg = "Account number not provided"; }
            commarea.setCdemoAcctId(0);
            return;
        }
        // Not numeric / not 11 chars
        if (!ccAcctId.matches("\\d+")) {
            inputError = true; flgAcctfilterNotOk = true;
            if (wsReturnMsg.isEmpty()) { wsReturnMsg = "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER"; }
            commarea.setCdemoAcctId(0);
            return;
        }
        commarea.setCdemoAcctId(Long.parseLong(ccAcctId));
        flgAcctfilterIsValid = true; flgAcctfilterNotOk = false;
    }

    /** 2220-EDIT-CARD */
    private void editCard2220() {
        flgCardfilterNotOk = true;
        if (ccCardNum.isEmpty() || "0".repeat(16).equals(ccCardNum)) {
            inputError = true;
            flgCardfilterBlank = true; flgCardfilterNotOk = false;
            if (wsReturnMsg.isEmpty()) { wsReturnMsg = "Card number not provided"; }
            commarea.setCdemoCardNum(0);
            return;
        }
        if (!ccCardNum.matches("\\d+")) {
            inputError = true; flgCardfilterNotOk = true;
            if (wsReturnMsg.isEmpty()) { wsReturnMsg = "CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER"; }
            commarea.setCdemoCardNum(0);
            return;
        }
        ccCardNumN = Long.parseLong(ccCardNum);
        commarea.setCdemoCardNum(ccCardNumN);
        flgCardfilterIsValid = true; flgCardfilterNotOk = false;
    }

    /** 9000-READ-DATA */
    private void readData9000() {
        getCardByAcctCard9100();
    }

    /** 9100-GETCARD-BYACCTCARD */
    private void getCardByAcctCard9100() {
        try {
            CVACT02Y card = cardFileIO.readByCardNum(ccCardNum);
            if (card == null) {
                inputError = true; flgAcctfilterNotOk = true; flgCardfilterNotOk = true;
                if (wsReturnMsg.isEmpty()) { wsReturnMsg = "Did not find cards for this search condition"; }
            } else {
                foundCardsForAccount = true;
                cardEmbossedName = card.getCardEmbossedName();
                String expDt = card.getCardExpiraionDate();
                cardExpiryYear = expDt != null && expDt.length() >= 4 ? expDt.substring(0, 4) : "";
                cardExpiryMonth = expDt != null && expDt.length() >= 7 ? expDt.substring(5, 7) : "";
                cardActiveStatus = card.getCardActiveStatus();
            }
        } catch (Exception e) {
            inputError = true; flgAcctfilterNotOk = true;
            wsReturnMsg = "File Error: READ on " + LIT_CARDFILENAME + " returned RESP " + e.getMessage();
        }
    }

    /** 9150-GETCARD-BYACCT */
    private void getCardByAcct9150() {
        try {
            CVACT02Y card = cardFileIO.readByAcctId(String.valueOf(ccAcctIdN));
            if (card == null) {
                inputError = true; flgAcctfilterNotOk = true;
                wsReturnMsg = "Did not find this account in cards database";
            } else {
                foundCardsForAccount = true;
                cardEmbossedName = card.getCardEmbossedName();
                String expDt2 = card.getCardExpiraionDate();
                cardExpiryYear = expDt2 != null && expDt2.length() >= 4 ? expDt2.substring(0, 4) : "";
                cardExpiryMonth = expDt2 != null && expDt2.length() >= 7 ? expDt2.substring(5, 7) : "";
                cardActiveStatus = card.getCardActiveStatus();
            }
        } catch (Exception e) {
            inputError = true; flgAcctfilterNotOk = true;
            wsReturnMsg = "File Error: READ on " + LIT_CARDFILENAME_ACCT + " returned RESP " + e.getMessage();
        }
    }

    /** SEND-LONG-TEXT */
    private void sendLongText(String msg) { screenIO.sendText(msg); }

    /** SEND-PLAIN-TEXT */
    private void sendPlainText() { screenIO.sendText(wsReturnMsg); }

    /** YYYY-STORE-PFKEY (from CSSTRPFY copybook) */
    private void storePfkey() {
        // Maps EIBAID to CCARD-AID-* flags - handled by commarea
    }

    /** ABEND-ROUTINE */
    private void abendRoutine(String msg) {
        if (msg == null || msg.isBlank()) { msg = "UNEXPECTED ABEND OCCURRED."; }
        LOG.error("ABEND in {}: {}", LIT_THISPGM, msg);
        throw new RuntimeException("ABEND 9999: " + msg);
    }
}
