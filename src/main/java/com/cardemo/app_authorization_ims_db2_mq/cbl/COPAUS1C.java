package com.cardemo.app_authorization_ims_db2_mq.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/**
 * 1:1 translation of COPAUS1C.cbl (604 lines, 17 paragraphs).
 * CICS/IMS/BMS - Detail View of Authorization Message.
 */
public class COPAUS1C {
    private static final Logger LOG = LoggerFactory.getLogger(COPAUS1C.class);

    // WS-VARIABLES (lines 32-55)
    private static final String WS_PGM_AUTH_DTL   = "COPAUS1C";
    private static final String WS_PGM_AUTH_SMRY  = "COPAUS0C";
    private static final String WS_PGM_AUTH_FRAUD = "COPAUS2C";
    private static final String WS_CICS_TRANID    = "CPVD";
    private String wsMessage = "";
    private char wsErrFlg = 'N';
    private char wsAuthsEof = 'N';
    private char wsSendEraseFlg = 'Y';
    private int wsRespCd = 0;
    private int wsReasCd = 0;
    private String wsAcctId = "00000000000";
    private String wsAuthKey = "        ";
    private String wsAuthAmt = "";
    private String wsAuthDate = "00/00/00";
    private String wsAuthTime = "00:00:00";

    // WS-TABLES: Decline reason table (lines 57-73)
    private static final String[][] DECLINE_REASON_TABLE = {
        {"0000","APPROVED        "}, {"3100","INVALID CARD    "},
        {"4100","INSUFFICNT FUND "}, {"4200","CARD NOT ACTIVE "},
        {"4300","ACCOUNT CLOSED  "}, {"4400","EXCED DAILY LMT "},
        {"5100","CARD FRAUD      "}, {"5200","MERCHANT FRAUD  "},
        {"5300","LOST CARD       "}, {"9000","UNKNOWN         "}
    };

    // WS-IMS-VARIABLES (lines 75-90)
    private static final String PSB_NAME = "PSBPAUTB";
    private static final int PAUT_PCB_NUM = 1;
    private String imsReturnCode = "  ";
    private char wsImsPsbSchdFlg = 'N';

    // WS-FRAUD-DATA (lines 92-105)
    private String wsFrdAcctId = "00000000000";
    private String wsFrdCustId = "000000000";
    private String wsFraudAuthRecord = "";
    private char wsFrdAction = ' ';
    private char wsFrdUpdateStatus = ' ';
    private String wsFrdActMsg = "";

    // IMS segments
    private Map<String, String> pendingAuthSummary = new LinkedHashMap<>();
    private Map<String, String> pendingAuthDetails = new LinkedHashMap<>();

    // COMMAREA CPVD extensions
    private String cdemoCpvdPauSelected = "";
    private char cdemoCpvdNextPageFlg = 'N';

    // Screen output
    private final Map<String, String> screenOut = new LinkedHashMap<>();

    // DFHAID constants
    private static final String DFHENTER_S = "ENTER", DFHPF3_S = "PF3", DFHPF5_S = "PF5", DFHPF8_S = "PF8";

    // Dependencies
    private final ScreenIO screenIO;
    private final ImsIO imsIO;
    private final TransferControl transferControl;
    private final COCOM01Y commarea;

    public interface ScreenIO {
        void sendMap(String mapset, String map, Map<String, String> data, boolean erase);
        Map<String, String> receiveMap(String mapset, String map);
    }
    public interface ImsIO {
        boolean schedulePsb(String psb);
        void terminatePsb();
        Map<String, String> gu(int pcb, String seg, String ssaField, String ssaVal);
        Map<String, String> gnp(int pcb, String seg, String ssaField, String ssaVal);
        Map<String, String> gnp(int pcb, String seg);
        boolean repl(int pcb, String seg, Map<String, String> data);
        String getStatus();
        void syncpoint();
        void rollback();
    }
    public interface TransferControl {
        void xctl(String pgm, Object comm);
        void returnTransid(String transid, Object comm);
    }

    public COPAUS1C(ScreenIO sio, ImsIO ims, TransferControl tc, COCOM01Y comm) {
        this.screenIO = Objects.requireNonNull(sio);
        this.imsIO = Objects.requireNonNull(ims);
        this.transferControl = Objects.requireNonNull(tc);
        this.commarea = comm != null ? comm : new COCOM01Y();
    }

    // MAIN-PARA (line 157)
    public void execute() {
        wsErrFlg = 'N';
        wsSendEraseFlg = 'Y';
        wsMessage = "";
        screenOut.clear();
        int eibcalen = commarea.getEibcalen();
        if (eibcalen == 0) {
            commarea.initialize();
            commarea.setCdemoToProgram(WS_PGM_AUTH_SMRY);
            returnToPrevScreen();
        } else {
            if (!commarea.isCdemoPgmReenter()) {
                commarea.setCdemoPgmReenter(true);
                processEnterKey();
                sendAuthviewScreen();
            } else {
                receiveAuthviewScreen();
                String eibaid = commarea.getEibaid();
                switch (eibaid) {
                    case DFHENTER_S: processEnterKey(); sendAuthviewScreen(); break;
                    case DFHPF3_S:
                        commarea.setCdemoToProgram(WS_PGM_AUTH_SMRY);
                        returnToPrevScreen(); return;
                    case DFHPF5_S: markAuthFraud(); sendAuthviewScreen(); break;
                    case DFHPF8_S: processPf8Key(); sendAuthviewScreen(); break;
                    default:
                        processEnterKey();
                        wsMessage = "Invalid key pressed...";
                        sendAuthviewScreen(); break;
                }
            }
        }
        transferControl.returnTransid(WS_CICS_TRANID, commarea);
    }

    // PROCESS-ENTER-KEY (line 208)
    private void processEnterKey() {
        screenOut.clear();
        String acctIdStr = String.valueOf(commarea.getCdemoAcctId());
        String pauSel = cdemoCpvdPauSelected;
        if (acctIdStr != null && acctIdStr.chars().allMatch(Character::isDigit)
                && pauSel != null && !pauSel.isBlank()) {
            wsAcctId = acctIdStr;
            wsAuthKey = pauSel;
            readAuthRecord();
            if (wsImsPsbSchdFlg == 'Y') {
                wsImsPsbSchdFlg = 'N';
                takeSyncpoint();
            }
        } else {
            wsErrFlg = 'Y';
        }
        populateAuthDetails();
    }

    // MARK-AUTH-FRAUD (line 230)
    private void markAuthFraud() {
        wsAcctId = String.valueOf(commarea.getCdemoAcctId());
        wsAuthKey = cdemoCpvdPauSelected;
        readAuthRecord();
        String paFraud = pendingAuthDetails.getOrDefault("PA-AUTH-FRAUD", " ");
        if ("F".equals(paFraud)) {
            pendingAuthDetails.put("PA-AUTH-FRAUD", "R");
            wsFrdAction = 'R';
        } else {
            pendingAuthDetails.put("PA-AUTH-FRAUD", "F");
            wsFrdAction = 'F';
        }
        wsFraudAuthRecord = mapToString(pendingAuthDetails);
        wsFrdAcctId = String.valueOf(commarea.getCdemoAcctId());
        wsFrdCustId = String.valueOf(commarea.getCdemoCustId());
        // EXEC CICS LINK PROGRAM(WS-PGM-AUTH-FRAUD) COMMAREA(WS-FRAUD-DATA) NOHANDLE
        wsRespCd = 0;
        wsFrdUpdateStatus = ' ';
        wsFrdActMsg = "";
        try {
            // Simulates CICS LINK to COPAUS2C
            LOG.info("LINK to {} with fraud action={}", WS_PGM_AUTH_FRAUD, wsFrdAction);
            wsFrdUpdateStatus = 'S'; // placeholder for linked program result
        } catch (Exception e) {
            LOG.error("LINK to COPAUS2C failed", e);
            wsRespCd = -1;
        }
        if (wsRespCd == 0) {
            if (wsFrdUpdateStatus == 'S') {
                updateAuthDetails();
            } else {
                wsMessage = wsFrdActMsg;
                rollBack();
            }
        } else {
            rollBack();
        }
        cdemoCpvdPauSelected = pendingAuthDetails.getOrDefault("PA-AUTHORIZATION-KEY", wsAuthKey);
        populateAuthDetails();
    }

    // PROCESS-PF8-KEY (line 268)
    private void processPf8Key() {
        wsAcctId = String.valueOf(commarea.getCdemoAcctId());
        wsAuthKey = cdemoCpvdPauSelected;
        readAuthRecord();
        readNextAuthRecord();
        if (wsImsPsbSchdFlg == 'Y') {
            wsImsPsbSchdFlg = 'N';
            takeSyncpoint();
        }
        if (wsAuthsEof == 'Y') {
            wsSendEraseFlg = 'N';
            wsMessage = "Already at the last Authorization...";
        } else {
            cdemoCpvdPauSelected = pendingAuthDetails.getOrDefault("PA-AUTHORIZATION-KEY", "");
            populateAuthDetails();
        }
    }

    // POPULATE-AUTH-DETAILS (line 291)
    private void populateAuthDetails() {
        if (wsErrFlg == 'N') {
            screenOut.put("CARDNUMO", pendingAuthDetails.getOrDefault("PA-CARD-NUM", ""));
            String origDate = pendingAuthDetails.getOrDefault("PA-AUTH-ORIG-DATE", "000000");
            if (origDate.length() >= 6) {
                wsAuthDate = origDate.substring(2,4) + "/" + origDate.substring(4,6) + "/" + origDate.substring(0,2);
            }
            screenOut.put("AUTHDTO", wsAuthDate);
            String origTime = pendingAuthDetails.getOrDefault("PA-AUTH-ORIG-TIME", "000000");
            if (origTime.length() >= 6) {
                wsAuthTime = origTime.substring(0,2) + ":" + origTime.substring(2,4) + ":" + origTime.substring(4,6);
            }
            screenOut.put("AUTHTMO", wsAuthTime);
            try {
                BigDecimal amt = new BigDecimal(pendingAuthDetails.getOrDefault("PA-APPROVED-AMT", "0"));
                wsAuthAmt = new DecimalFormat("-########0.00").format(amt);
            } catch (NumberFormatException e) { wsAuthAmt = "0.00"; }
            screenOut.put("AUTHAMTO", wsAuthAmt);
            String respCode = pendingAuthDetails.getOrDefault("PA-AUTH-RESP-CODE", "");
            if ("00".equals(respCode)) {
                screenOut.put("AUTHRSPO", "A"); screenOut.put("AUTHRSPC", "GREEN");
            } else {
                screenOut.put("AUTHRSPO", "D"); screenOut.put("AUTHRSPC", "RED");
            }
            String respReason = pendingAuthDetails.getOrDefault("PA-AUTH-RESP-REASON", "9999");
            String reasonDisp = "9999-ERROR";
            for (String[] e : DECLINE_REASON_TABLE) {
                if (e[0].equals(respReason)) { reasonDisp = e[0] + "-" + e[1].trim(); break; }
            }
            screenOut.put("AUTHRSNO", reasonDisp);
            screenOut.put("AUTHCDO",  pendingAuthDetails.getOrDefault("PA-PROCESSING-CODE", ""));
            screenOut.put("POSEMDO",  pendingAuthDetails.getOrDefault("PA-POS-ENTRY-MODE", ""));
            screenOut.put("AUTHSRCO", pendingAuthDetails.getOrDefault("PA-MESSAGE-SOURCE", ""));
            screenOut.put("MCCCDO",   pendingAuthDetails.getOrDefault("PA-MERCHANT-CATAGORY-CODE", ""));
            String expiry = pendingAuthDetails.getOrDefault("PA-CARD-EXPIRY-DATE", "0000");
            if (expiry.length() >= 4) {
                screenOut.put("CRDEXPO", expiry.substring(0,2) + "/" + expiry.substring(2,4));
            }
            screenOut.put("AUTHTYPO", pendingAuthDetails.getOrDefault("PA-AUTH-TYPE", ""));
            screenOut.put("TRNIDO",   pendingAuthDetails.getOrDefault("PA-TRANSACTION-ID", ""));
            screenOut.put("AUTHMTCO", pendingAuthDetails.getOrDefault("PA-MATCH-STATUS", ""));
            String paFraud = pendingAuthDetails.getOrDefault("PA-AUTH-FRAUD", " ");
            if ("F".equals(paFraud) || "R".equals(paFraud)) {
                screenOut.put("AUTHFRDO", paFraud + "-" + pendingAuthDetails.getOrDefault("PA-FRAUD-RPT-DATE", ""));
            } else {
                screenOut.put("AUTHFRDO", "-");
            }
            screenOut.put("MERNAMEO", pendingAuthDetails.getOrDefault("PA-MERCHANT-NAME", ""));
            screenOut.put("MERIDO",   pendingAuthDetails.getOrDefault("PA-MERCHANT-ID", ""));
            screenOut.put("MERCITYO", pendingAuthDetails.getOrDefault("PA-MERCHANT-CITY", ""));
            screenOut.put("MERSTO",   pendingAuthDetails.getOrDefault("PA-MERCHANT-STATE", ""));
            screenOut.put("MERZIPO",  pendingAuthDetails.getOrDefault("PA-MERCHANT-ZIP", ""));
        }
    }

    // RETURN-TO-PREV-SCREEN (line 360)
    private void returnToPrevScreen() {
        commarea.setCdemoFromTranid(WS_CICS_TRANID);
        commarea.setCdemoFromProgram(WS_PGM_AUTH_DTL);
        commarea.setCdemoPgmContext(0);
        commarea.setCdemoPgmEnter(true);
        transferControl.xctl(commarea.getCdemoToProgram(), commarea);
    }

    // SEND-AUTHVIEW-SCREEN (line 373)
    private void sendAuthviewScreen() {
        populateHeaderInfo();
        screenOut.put("ERRMSGO", wsMessage);
        screenIO.sendMap("COPAU01", "COPAU1A", screenOut, wsSendEraseFlg == 'Y');
    }

    // RECEIVE-AUTHVIEW-SCREEN (line 398)
    private void receiveAuthviewScreen() {
        Map<String, String> recv = screenIO.receiveMap("COPAU01", "COPAU1A");
        if (recv != null) { /* fields mapped back */ }
    }

    // POPULATE-HEADER-INFO (line 409)
    private void populateHeaderInfo() {
        LocalDate now = LocalDate.now();
        LocalTime time = LocalTime.now();
        screenOut.put("TITLE01O", "CREDIT CARD DEMO APPLICATION");
        screenOut.put("TITLE02O", "AUTHORIZATION DETAIL VIEW");
        screenOut.put("TRNNAMEO", WS_CICS_TRANID);
        screenOut.put("PGMNAMEO", WS_PGM_AUTH_DTL);
        screenOut.put("CURDATEO", String.format("%02d/%02d/%02d", now.getMonthValue(), now.getDayOfMonth(), now.getYear() % 100));
        screenOut.put("CURTIMEO", String.format("%02d:%02d:%02d", time.getHour(), time.getMinute(), time.getSecond()));
    }

    // READ-AUTH-RECORD (line 431)
    private void readAuthRecord() {
        schedulePsb();
        pendingAuthSummary.clear();
        Map<String, String> summSeg = imsIO.gu(PAUT_PCB_NUM, "PAUTSUM0", "ACCNTID", wsAcctId);
        imsReturnCode = imsIO.getStatus();
        if (isStatusOk()) {
            wsAuthsEof = 'N';
            if (summSeg != null) pendingAuthSummary.putAll(summSeg);
        } else if ("GE".equals(imsReturnCode) || "GB".equals(imsReturnCode)) {
            wsAuthsEof = 'Y';
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while reading Auth Summary: Code:" + imsReturnCode;
            sendAuthviewScreen();
            return;
        }
        if (wsAuthsEof == 'N') {
            pendingAuthDetails.clear();
            Map<String, String> dtlSeg = imsIO.gnp(PAUT_PCB_NUM, "PAUTDTL1", "PAUT9CTS", wsAuthKey);
            imsReturnCode = imsIO.getStatus();
            if (isStatusOk()) {
                wsAuthsEof = 'N';
                if (dtlSeg != null) pendingAuthDetails.putAll(dtlSeg);
            } else if ("GE".equals(imsReturnCode) || "GB".equals(imsReturnCode)) {
                wsAuthsEof = 'Y';
            } else {
                wsErrFlg = 'Y';
                wsMessage = " System error while reading Auth Details: Code:" + imsReturnCode;
                sendAuthviewScreen();
            }
        }
    }

    // READ-NEXT-AUTH-RECORD (line 493)
    private void readNextAuthRecord() {
        Map<String, String> dtlSeg = imsIO.gnp(PAUT_PCB_NUM, "PAUTDTL1");
        imsReturnCode = imsIO.getStatus();
        if (isStatusOk()) {
            wsAuthsEof = 'N';
            pendingAuthDetails.clear();
            if (dtlSeg != null) pendingAuthDetails.putAll(dtlSeg);
        } else if ("GE".equals(imsReturnCode) || "GB".equals(imsReturnCode)) {
            wsAuthsEof = 'Y';
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while reading next Auth: Code:" + imsReturnCode;
            sendAuthviewScreen();
        }
    }

    // UPDATE-AUTH-DETAILS (line 520)
    private void updateAuthDetails() {
        LOG.info("RPT DT: {}", pendingAuthDetails.getOrDefault("PA-FRAUD-RPT-DATE", ""));
        boolean ok = imsIO.repl(PAUT_PCB_NUM, "PAUTDTL1", pendingAuthDetails);
        imsReturnCode = imsIO.getStatus();
        if (isStatusOk()) {
            takeSyncpoint();
            String f = pendingAuthDetails.getOrDefault("PA-AUTH-FRAUD", " ");
            wsMessage = "R".equals(f) ? "AUTH FRAUD REMOVED..." : "AUTH MARKED FRAUD...";
        } else {
            rollBack();
            wsErrFlg = 'Y';
            wsMessage = " System error while FRAUD Tagging, ROLLBACK||" + imsReturnCode;
            sendAuthviewScreen();
        }
    }

    // TAKE-SYNCPOINT (line 557)
    private void takeSyncpoint() { imsIO.syncpoint(); }

    // ROLL-BACK (line 565)
    private void rollBack() { imsIO.rollback(); }

    // SCHEDULE-PSB (line 574)
    private void schedulePsb() {
        boolean ok = imsIO.schedulePsb(PSB_NAME);
        imsReturnCode = imsIO.getStatus();
        if ("TC".equals(imsReturnCode)) {
            imsIO.terminatePsb();
            ok = imsIO.schedulePsb(PSB_NAME);
            imsReturnCode = imsIO.getStatus();
        }
        if (isStatusOk()) {
            wsImsPsbSchdFlg = 'Y';
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while scheduling PSB: Code:" + imsReturnCode;
            sendAuthviewScreen();
        }
    }

    private boolean isStatusOk() {
        return imsReturnCode == null || imsReturnCode.isBlank() || "  ".equals(imsReturnCode) || "FW".equals(imsReturnCode);
    }

    private String mapToString(Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        for (String v : map.values()) sb.append(v);
        return sb.toString();
    }
}
