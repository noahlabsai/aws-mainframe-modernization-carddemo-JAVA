package com.cardemo.app_authorization_ims_db2_mq.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 1:1 translation of COPAUS0C.cbl (1033 lines).
 * Authorization Module — Summary View of Authorization Messages.
 * CICS/IMS/BMS program with paging through IMS DL/I segments.
 */
public class COPAUS0C {
    private static final Logger LOG = LoggerFactory.getLogger(COPAUS0C.class);

    // ================================================================
    // WS-VARIABLES (lines 32–68)
    // ================================================================
    private static final String WS_PGM_AUTH_SMRY = "COPAUS0C";
    private static final String WS_PGM_AUTH_DTL  = "COPAUS1C";
    private static final String WS_PGM_MENU      = "COMEN01C";
    private static final String WS_CICS_TRANID   = "CPVS";
    private static final String WS_ACCTFILENAME  = "ACCTDAT ";
    private static final String WS_CUSTFILENAME  = "CUSTDAT ";
    private static final String WS_CARDFILENAME  = "CARDDAT ";
    private static final String WS_CARDXREFNAME_ACCT_PATH = "CXACAIX ";
    private static final String WS_CCXREF_FILE   = "CCXREF  ";

    private String wsMessage = "";
    private String wsAcctId = "";
    private String wsAuthKeySave = "";
    private char   wsAuthAprvStat = ' ';
    private int    wsRespCd;
    private int    wsReasCd;
    private int    wsRecCount;
    private int    wsIdx;
    private int    wsPageNum;
    private String wsAuthAmt = "";
    private String wsDisplayAmt12 = "";
    private String wsDisplayAmt9 = "";
    private String wsDisplayCount = "";
    private String wsAuthDate = "00/00/00";
    private String wsAuthTime = "00:00:00";

    // WS-XREF-RID (lines 63–68)
    private String wsCardRidCardnum = "";
    private long   wsCardRidCustId;
    private String wsCardRidCustIdX = "";
    private long   wsCardRidAcctId;
    private String wsCardRidAcctIdX = "";

    // WS-IMS-VARIABLES (lines 70–87)
    private static final String PSB_NAME = "PSBPAUTB";
    private static final int PAUT_PCB_NUM = 1;
    private String imsReturnCode = "  ";
    private boolean imsPsbSchd = false;

    // WS-SWITCHES (lines 90–115)
    private char wsXrefReadFlg = 'N';
    private char wsAcctMasterReadFlg = 'N';
    private char wsCustMasterReadFlg = 'N';
    private char wsPautSmrySegFlg = 'N';
    private char wsErrFlg = 'N';
    private char wsAuthsEof = 'N';
    private char wsSendEraseFlg = 'Y';

    // CDEMO-CPVS-INFO (commarea extension, lines 117–128)
    private String cdemoCpvsPauSelFlg = "";
    private String cdemoCpvsPauSelected = "";
    private String[] cdemoCpvsPaukeyPrevPg = new String[20];
    private String cdemoCpvsPaukeyLast = "";
    private int    cdemoCpvsPageNum;
    private char   cdemoCpvsNextPageFlg = 'N';
    private String[] cdemoCpvsAuthKeys = new String[5];

    // IMS Segment data
    private PendingAuthSummary pendingAuthSummary = new PendingAuthSummary();
    private PendingAuthDetails pendingAuthDetails = new PendingAuthDetails();

    // Screen I/O and file I/O
    private final ScreenIO screenIO;
    private final FileIO fileIO;
    private final ImsIO imsIO;
    private Map<String, Object> screenIn = new HashMap<>();
    private Map<String, Object> screenOut = new HashMap<>();

    // Copybook records
    private CVACT01Y accountRecord = new CVACT01Y();
    private CVACT03Y cardXrefRecord = new CVACT03Y();
    private CVCUS01Y customerRecord = new CVCUS01Y();
    private CardDemoCommarea commarea;

    // DFHAID constants
    private static final int DFHENTER = 0;
    private static final int DFHPF3 = 3;
    private static final int DFHPF7 = 7;
    private static final int DFHPF8 = 8;

    public interface ScreenIO {
        void sendMap(String mapset, String map, Map<String, Object> data, boolean erase);
        Map<String, Object> receiveMap(String mapset, String map);
        void xctl(String program, CardDemoCommarea comm);
        void returnTransid(String tranid, CardDemoCommarea comm);
    }
    public interface FileIO {
        Map<String, Object> read(String dataset, String key);
    }
    public interface ImsIO {
        Map<String, Object> schedPsb(String psbName);
        void termPsb();
        Map<String, Object> gu(int pcb, String segment, String whereField, String whereValue);
        Map<String, Object> gnp(int pcb, String segment);
    }

    // ================================================================
    // CONSTRUCTOR
    // ================================================================
    public COPAUS0C(ScreenIO screenIO, FileIO fileIO, ImsIO imsIO, CardDemoCommarea commarea) {
        this.screenIO = screenIO;
        this.fileIO = fileIO;
        this.imsIO = imsIO;
        this.commarea = commarea != null ? commarea : new CardDemoCommarea();
        Arrays.fill(cdemoCpvsPaukeyPrevPg, "");
        Arrays.fill(cdemoCpvsAuthKeys, "");
    }

    // ================================================================
    // MAIN-PARA (line 175)
    // ================================================================
    public void execute(int eibcalen, int eibaid) {
        wsErrFlg = 'N';
        wsAuthsEof = 'N';
        cdemoCpvsNextPageFlg = 'N';
        wsSendEraseFlg = 'Y';
        wsMessage = "";
        screenOut.clear();

        if (eibcalen == 0) {
            commarea = new CardDemoCommarea();
            commarea.toProgram = WS_PGM_AUTH_SMRY;
            commarea.pgmReenter = true;
            screenOut.clear();
            wsAcctId = "";
            sendPaulstScreen();
        } else {
            if (!commarea.pgmReenter) {
                commarea.pgmReenter = true;
                screenOut.clear();
                if (isNumeric(commarea.acctId)) {
                    wsAcctId = commarea.acctId;
                    screenOut.put("ACCTIDO", wsAcctId);
                } else {
                    screenOut.put("ACCTIDO", "");
                    wsAcctId = "";
                }
                gatherDetails();
                wsSendEraseFlg = 'Y';
                sendPaulstScreen();
            } else {
                receivePaulstScreen();
                switch (eibaid) {
                    case DFHENTER:
                        processEnterKey();
                        screenOut.put("ACCTIDO", wsAcctId.isEmpty() ? "" : wsAcctId);
                        sendPaulstScreen();
                        break;
                    case DFHPF3:
                        commarea.toProgram = WS_PGM_MENU;
                        returnToPrevScreen();
                        sendPaulstScreen();
                        break;
                    case DFHPF7:
                        processPf7Key();
                        sendPaulstScreen();
                        break;
                    case DFHPF8:
                        processPf8Key();
                        sendPaulstScreen();
                        break;
                    default:
                        wsErrFlg = 'Y';
                        wsMessage = "Invalid key pressed. Please try again...";
                        sendPaulstScreen();
                        break;
                }
            }
        }
        screenIO.returnTransid(WS_CICS_TRANID, commarea);
    }

    // ================================================================
    // PROCESS-ENTER-KEY (line 237)
    // ================================================================
    private void processEnterKey() {
        String acctInput = str(screenIn.get("ACCTIDI"));
        if (acctInput.isBlank()) {
            wsAcctId = "";
            wsErrFlg = 'Y';
            wsMessage = "Please enter Acct Id...";
        } else if (!isNumeric(acctInput)) {
            wsAcctId = "";
            wsErrFlg = 'Y';
            wsMessage = "Acct Id must be Numeric ...";
        } else {
            wsAcctId = acctInput;
            commarea.acctId = acctInput;
            // Check selection fields SEL0001I–SEL0005I
            String selFlg = "";
            String selKey = "";
            for (int i = 1; i <= 5; i++) {
                String sel = str(screenIn.get("SEL000" + i + "I"));
                if (!sel.isBlank()) {
                    selFlg = sel;
                    selKey = cdemoCpvsAuthKeys[i - 1];
                    break;
                }
            }
            cdemoCpvsPauSelFlg = selFlg;
            cdemoCpvsPauSelected = selKey;
            if (!selFlg.isBlank() && !selKey.isBlank()) {
                if (selFlg.equalsIgnoreCase("S")) {
                    commarea.toProgram = WS_PGM_AUTH_DTL;
                    commarea.fromTranid = WS_CICS_TRANID;
                    commarea.fromProgram = WS_PGM_AUTH_SMRY;
                    commarea.pgmContext = 0;
                    commarea.pgmReenter = false;
                    screenIO.xctl(commarea.toProgram, commarea);
                } else {
                    wsMessage = "Invalid selection. Valid value is S";
                }
            }
        }
        gatherDetails();
    }

    // ================================================================
    // GATHER-DETAILS (line 345)
    // ================================================================
    private void gatherDetails() {
        cdemoCpvsPageNum = 0;
        if (!wsAcctId.isEmpty()) {
            gatherAccountDetails();
            initializeAuthData();
            if (wsPautSmrySegFlg == 'Y') {
                processPageForward();
            }
        }
    }

    // ================================================================
    // PROCESS-PF7-KEY (line 362) — Page backward
    // ================================================================
    private void processPf7Key() {
        if (cdemoCpvsPageNum > 1) {
            cdemoCpvsPageNum--;
            wsAuthKeySave = cdemoCpvsPaukeyPrevPg[cdemoCpvsPageNum - 1];
            getAuthSummary();
            wsSendEraseFlg = 'N';
            cdemoCpvsNextPageFlg = 'Y';
            initializeAuthData();
            processPageForward();
        } else {
            wsMessage = "You are already at the top of the page...";
            wsSendEraseFlg = 'N';
        }
    }

    // ================================================================
    // PROCESS-PF8-KEY (line 385) — Page forward
    // ================================================================
    private void processPf8Key() {
        if (cdemoCpvsPaukeyLast == null || cdemoCpvsPaukeyLast.isBlank()) {
            wsAuthKeySave = "";
        } else {
            wsAuthKeySave = cdemoCpvsPaukeyLast;
            getAuthSummary();
            repositionAuthorizations();
        }
        wsSendEraseFlg = 'N';
        if (cdemoCpvsNextPageFlg == 'Y') {
            initializeAuthData();
            processPageForward();
        } else {
            wsMessage = "You are already at the bottom of the page...";
        }
    }

    // ================================================================
    // PROCESS-PAGE-FORWARD (line 410)
    // ================================================================
    private void processPageForward() {
        if (wsErrFlg == 'N') {
            wsIdx = 1;
            cdemoCpvsPaukeyLast = "";
            while (wsIdx <= 5 && wsAuthsEof == 'N' && wsErrFlg == 'N') {
                if (wsIdx == 1 && cdemoCpvsPageNum > 0) {
                    repositionAuthorizations();
                } else {
                    getAuthorizations();
                }
                if (wsAuthsEof == 'N' && wsErrFlg == 'N') {
                    populateAuthList();
                    wsIdx++;
                    cdemoCpvsPaukeyLast = pendingAuthDetails.authorizationKey;
                    if (wsIdx == 2) {
                        cdemoCpvsPageNum++;
                        if (cdemoCpvsPageNum <= 20) {
                            cdemoCpvsPaukeyPrevPg[cdemoCpvsPageNum - 1] =
                                pendingAuthDetails.authorizationKey;
                        }
                    }
                }
            }
            // Peek ahead
            if (wsAuthsEof == 'N' && wsErrFlg == 'N') {
                getAuthorizations();
                cdemoCpvsNextPageFlg = (wsAuthsEof == 'N' && wsErrFlg == 'N') ? 'Y' : 'N';
            }
        }
    }

    // ================================================================
    // GET-AUTHORIZATIONS (line 460) — DLI GNP child segment
    // ================================================================
    private void getAuthorizations() {
        Map<String, Object> result = imsIO.gnp(PAUT_PCB_NUM, "PAUTDTL1");
        imsReturnCode = str(result.get("DIBSTAT"));
        if ("  ".equals(imsReturnCode) || "FW".equals(imsReturnCode)) {
            wsAuthsEof = 'N';
            pendingAuthDetails = mapToAuthDetails(result);
        } else if ("GE".equals(imsReturnCode) || "GB".equals(imsReturnCode)) {
            wsAuthsEof = 'Y';
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while reading AUTH Details: Code:" + imsReturnCode;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // REPOSITION-AUTHORIZATIONS (line 488)
    // ================================================================
    private void repositionAuthorizations() {
        Map<String, Object> result = imsIO.gnp(PAUT_PCB_NUM, "PAUTDTL1");
        imsReturnCode = str(result.get("DIBSTAT"));
        if ("  ".equals(imsReturnCode) || "FW".equals(imsReturnCode)) {
            wsAuthsEof = 'N';
            pendingAuthDetails = mapToAuthDetails(result);
        } else if ("GE".equals(imsReturnCode) || "GB".equals(imsReturnCode)) {
            wsAuthsEof = 'Y';
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while repos. AUTH Details: Code:" + imsReturnCode;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // POPULATE-AUTH-LIST (line 515) — format one auth row into screen
    // ================================================================
    private void populateAuthList() {
        wsAuthAmt = formatAmt(pendingAuthDetails.approvedAmt);
        // Format time HH:MM:SS from HHMMSS
        String origTime = pendingAuthDetails.authOrigTime;
        if (origTime.length() >= 6) {
            wsAuthTime = origTime.substring(0, 2) + ":" + origTime.substring(2, 4) + ":" + origTime.substring(4, 6);
        }
        // Format date MM/DD/YY from YYMMDD
        String origDate = pendingAuthDetails.authOrigDate;
        if (origDate.length() >= 6) {
            wsAuthDate = origDate.substring(2, 4) + "/" + origDate.substring(4, 6) + "/" + origDate.substring(0, 2);
        }
        wsAuthAprvStat = "00".equals(pendingAuthDetails.authRespCode) ? 'A' : 'D';
        String idx = String.format("%02d", wsIdx);
        cdemoCpvsAuthKeys[wsIdx - 1] = pendingAuthDetails.authorizationKey;
        screenOut.put("TRNID" + idx + "I", pendingAuthDetails.transactionId);
        screenOut.put("PDATE" + idx + "I", wsAuthDate);
        screenOut.put("PTIME" + idx + "I", wsAuthTime);
        screenOut.put("PTYPE" + idx + "I", pendingAuthDetails.authType);
        screenOut.put("PAPRV" + idx + "I", String.valueOf(wsAuthAprvStat));
        screenOut.put("PSTAT" + idx + "I", pendingAuthDetails.matchStatus);
        screenOut.put("PAMT0" + idx + "I", wsAuthAmt);
        screenOut.put("SEL000" + wsIdx + "A", "UNPROT");
    }

    // ================================================================
    // INITIALIZE-AUTH-DATA (line 610) — clear all 5 rows
    // ================================================================
    private void initializeAuthData() {
        for (int i = 1; i <= 5; i++) {
            String idx = String.format("%02d", i);
            screenOut.put("SEL000" + i + "A", "PROT");
            screenOut.put("TRNID" + idx + "I", "");
            screenOut.put("PDATE" + idx + "I", "");
            screenOut.put("PTIME" + idx + "I", "");
            screenOut.put("PTYPE" + idx + "I", "");
            screenOut.put("PAPRV" + idx + "I", "");
            screenOut.put("PSTAT" + idx + "I", "");
            screenOut.put("PAMT0" + idx + "I", "");
        }
    }

    // ================================================================
    // RETURN-TO-PREV-SCREEN (line 660)
    // ================================================================
    private void returnToPrevScreen() {
        if (commarea.toProgram == null || commarea.toProgram.isBlank()) {
            commarea.toProgram = "COSGN00C";
        }
        commarea.fromTranid = WS_CICS_TRANID;
        commarea.fromProgram = WS_PGM_AUTH_SMRY;
        commarea.pgmContext = 0;
        screenIO.xctl(commarea.toProgram, commarea);
    }

    // ================================================================
    // SEND-PAULST-SCREEN (line 680)
    // ================================================================
    private void sendPaulstScreen() {
        if (imsPsbSchd) {
            imsPsbSchd = false;
            // SYNCPOINT equivalent — commit IMS
        }
        populateHeaderInfo();
        screenOut.put("ERRMSGO", wsMessage);
        screenIO.sendMap("COPAU00", "COPAU0A", screenOut, wsSendEraseFlg == 'Y');
    }

    // ================================================================
    // RECEIVE-PAULST-SCREEN (line 710)
    // ================================================================
    private void receivePaulstScreen() {
        screenIn = screenIO.receiveMap("COPAU00", "COPAU0A");
    }

    // ================================================================
    // POPULATE-HEADER-INFO (line 725)
    // ================================================================
    private void populateHeaderInfo() {
        LocalDateTime now = LocalDateTime.now();
        screenOut.put("TITLE01O", "AWS CardDemo");
        screenOut.put("TITLE02O", "Authorization Summary");
        screenOut.put("TRNNAMEO", WS_CICS_TRANID);
        screenOut.put("PGMNAMEO", WS_PGM_AUTH_SMRY);
        screenOut.put("CURDATEO", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        screenOut.put("CURTIMEO", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    // ================================================================
    // GATHER-ACCOUNT-DETAILS (line 745)
    // ================================================================
    private void gatherAccountDetails() {
        getCardXrefByAcct();
        getAcctDataByAcct();
        getCustDataByCust();
        // Populate screen with customer/account info
        screenOut.put("CUSTIDO", String.valueOf(customerRecord.getCustId()));
        String midInit = customerRecord.getCustMiddleName().isEmpty() ? "" :
            customerRecord.getCustMiddleName().substring(0, 1);
        String cname = (customerRecord.getCustFirstName().trim() + " " +
            midInit + " " + customerRecord.getCustLastName().trim()).trim();
        screenOut.put("CNAMEO", cname);
        String addr1 = customerRecord.getCustAddrLine1().trim() + "," +
            customerRecord.getCustAddrLine2().trim();
        screenOut.put("ADDR001O", addr1);
        String zip = customerRecord.getCustAddrZip();
        String addr2 = customerRecord.getCustAddrLine3().trim() + "," +
            customerRecord.getCustAddrStateCd() + "," +
            (zip.length() >= 5 ? zip.substring(0, 5) : zip);
        screenOut.put("ADDR002O", addr2);
        screenOut.put("PHONE1O", customerRecord.getCustPhoneNum1());
        screenOut.put("CREDLIMO", formatAmt12(accountRecord.getAcctCreditLimit()));
        screenOut.put("CASHLIMO", formatAmt9(accountRecord.getAcctCashCreditLimit()));

        getAuthSummary();
        if (wsPautSmrySegFlg == 'Y') {
            screenOut.put("APPRCNTO", String.format("%03d", pendingAuthSummary.approvedAuthCnt));
            screenOut.put("DECLCNTO", String.format("%03d", pendingAuthSummary.declinedAuthCnt));
            screenOut.put("CREDBALO", formatAmt12(pendingAuthSummary.creditBalance));
            screenOut.put("CASHBALO", formatAmt9(pendingAuthSummary.cashBalance));
            screenOut.put("APPRAMTO", formatAmt9(pendingAuthSummary.approvedAuthAmt));
            screenOut.put("DECLAMTO", formatAmt9(pendingAuthSummary.declinedAuthAmt));
        } else {
            screenOut.put("APPRCNTO", "0");
            screenOut.put("DECLCNTO", "0");
            screenOut.put("CREDBALO", "0");
            screenOut.put("CASHBALO", "0");
            screenOut.put("APPRAMTO", "0");
            screenOut.put("DECLAMTO", "0");
        }
    }

    // ================================================================
    // GETCARDXREF-BYACCT (line 812)
    // ================================================================
    private void getCardXrefByAcct() {
        wsCardRidAcctIdX = wsAcctId;
        Map<String, Object> result = fileIO.read(WS_CARDXREFNAME_ACCT_PATH, wsCardRidAcctIdX);
        wsRespCd = intVal(result.get("RESP"));
        wsReasCd = intVal(result.get("RESP2"));
        if (wsRespCd == 0) { // NORMAL
            cardXrefRecord = mapToXref(result);
            commarea.custId = String.valueOf(cardXrefRecord.getXrefCustId());
            commarea.cardNum = cardXrefRecord.getXrefCardNum();
        } else if (wsRespCd == 13) { // NOTFND
            wsMessage = "Account:" + wsAcctId + " not found in XREF file. Resp:" +
                wsRespCd + " Reas:" + wsReasCd;
            sendPaulstScreen();
        } else {
            wsErrFlg = 'Y';
            wsMessage = "Account:" + wsCardRidAcctIdX +
                " System error while reading XREF file. Resp:" + wsRespCd + " Reas:" + wsReasCd;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // GETACCTDATA-BYACCT (line 865)
    // ================================================================
    private void getAcctDataByAcct() {
        wsCardRidAcctIdX = String.valueOf(cardXrefRecord.getXrefAcctId());
        Map<String, Object> result = fileIO.read(WS_ACCTFILENAME, wsCardRidAcctIdX);
        wsRespCd = intVal(result.get("RESP"));
        wsReasCd = intVal(result.get("RESP2"));
        if (wsRespCd == 0) {
            accountRecord = mapToAccount(result);
        } else if (wsRespCd == 13) {
            wsMessage = "Account:" + wsCardRidAcctIdX + " not found in ACCT file. Resp:" +
                wsRespCd + " Reas:" + wsReasCd;
            sendPaulstScreen();
        } else {
            wsErrFlg = 'Y';
            wsMessage = "Account:" + wsCardRidAcctIdX +
                " System error while reading ACCT file. Resp:" + wsRespCd + " Reas:" + wsReasCd;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // GETCUSTDATA-BYCUST (line 915)
    // ================================================================
    private void getCustDataByCust() {
        wsCardRidCustIdX = String.valueOf(cardXrefRecord.getXrefCustId());
        Map<String, Object> result = fileIO.read(WS_CUSTFILENAME, wsCardRidCustIdX);
        wsRespCd = intVal(result.get("RESP"));
        wsReasCd = intVal(result.get("RESP2"));
        if (wsRespCd == 0) {
            customerRecord = mapToCust(result);
        } else if (wsRespCd == 13) {
            wsMessage = "Customer:" + wsCardRidCustIdX + " not found in CUST file. Resp:" +
                wsRespCd + " Reas:" + wsReasCd;
            sendPaulstScreen();
        } else {
            wsErrFlg = 'Y';
            wsMessage = "Customer:" + wsCardRidCustIdX +
                " System error while reading CUST file. Resp:" + wsRespCd + " Reas:" + wsReasCd;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // GET-AUTH-SUMMARY (line 965) — DLI GU root segment
    // ================================================================
    private void getAuthSummary() {
        schedulePsb();
        Map<String, Object> result = imsIO.gu(PAUT_PCB_NUM, "PAUTSUM0", "ACCNTID", commarea.acctId);
        imsReturnCode = str(result.get("DIBSTAT"));
        if ("  ".equals(imsReturnCode) || "FW".equals(imsReturnCode)) {
            wsPautSmrySegFlg = 'Y';
            pendingAuthSummary = mapToAuthSummary(result);
        } else if ("GE".equals(imsReturnCode)) {
            wsPautSmrySegFlg = 'N';
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while reading AUTH Summary: Code:" + imsReturnCode;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // SCHEDULE-PSB (line 1000)
    // ================================================================
    private void schedulePsb() {
        Map<String, Object> result = imsIO.schedPsb(PSB_NAME);
        imsReturnCode = str(result.get("DIBSTAT"));
        if ("TC".equals(imsReturnCode)) {
            imsIO.termPsb();
            result = imsIO.schedPsb(PSB_NAME);
            imsReturnCode = str(result.get("DIBSTAT"));
        }
        if ("  ".equals(imsReturnCode) || "FW".equals(imsReturnCode)) {
            imsPsbSchd = true;
        } else {
            wsErrFlg = 'Y';
            wsMessage = " System error while scheduling PSB: Code:" + imsReturnCode;
            sendPaulstScreen();
        }
    }

    // ================================================================
    // UTILITY / MAPPING HELPERS
    // ================================================================
    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private static int intVal(Object o) {
        if (o == null) return 0;
        try { return Integer.parseInt(o.toString()); } catch (NumberFormatException e) { return 0; }
    }
    private static boolean isNumeric(String s) {
        if (s == null || s.isBlank()) return false;
        return s.chars().allMatch(Character::isDigit);
    }
    private static String formatAmt(BigDecimal amt) {
        return amt == null ? "0.00" : String.format("%12.2f", amt).trim();
    }
    private static String formatAmt12(BigDecimal amt) {
        return amt == null ? "0.00" : String.format("%12.2f", amt).trim();
    }
    private static String formatAmt9(BigDecimal amt) {
        return amt == null ? "0.00" : String.format("%9.2f", amt).trim();
    }

    private PendingAuthDetails mapToAuthDetails(Map<String, Object> m) {
        PendingAuthDetails d = new PendingAuthDetails();
        d.authorizationKey = str(m.get("PA-AUTHORIZATION-KEY"));
        d.transactionId    = str(m.get("PA-TRANSACTION-ID"));
        d.approvedAmt      = new BigDecimal(str(m.getOrDefault("PA-APPROVED-AMT", "0")));
        d.authOrigTime     = str(m.get("PA-AUTH-ORIG-TIME"));
        d.authOrigDate     = str(m.get("PA-AUTH-ORIG-DATE"));
        d.authRespCode     = str(m.get("PA-AUTH-RESP-CODE"));
        d.authType         = str(m.get("PA-AUTH-TYPE"));
        d.matchStatus      = str(m.get("PA-MATCH-STATUS"));
        return d;
    }
    private PendingAuthSummary mapToAuthSummary(Map<String, Object> m) {
        PendingAuthSummary s = new PendingAuthSummary();
        s.approvedAuthCnt  = intVal(m.get("PA-APPROVED-AUTH-CNT"));
        s.declinedAuthCnt  = intVal(m.get("PA-DECLINED-AUTH-CNT"));
        s.creditBalance    = new BigDecimal(str(m.getOrDefault("PA-CREDIT-BALANCE", "0")));
        s.cashBalance      = new BigDecimal(str(m.getOrDefault("PA-CASH-BALANCE", "0")));
        s.approvedAuthAmt  = new BigDecimal(str(m.getOrDefault("PA-APPROVED-AUTH-AMT", "0")));
        s.declinedAuthAmt  = new BigDecimal(str(m.getOrDefault("PA-DECLINED-AUTH-AMT", "0")));
        return s;
    }
    private CVACT03Y mapToXref(Map<String, Object> m) {
        CVACT03Y x = new CVACT03Y();
        x.setXrefCardNum(str(m.get("XREF-CARD-NUM")));
        x.setXrefCustId(intVal(m.get("XREF-CUST-ID")));
        x.setXrefAcctId(intVal(m.get("XREF-ACCT-ID")));
        return x;
    }
    private CVACT01Y mapToAccount(Map<String, Object> m) {
        CVACT01Y a = new CVACT01Y();
        a.setAcctCreditLimit(new BigDecimal(str(m.getOrDefault("ACCT-CREDIT-LIMIT", "0"))));
        a.setAcctCashCreditLimit(new BigDecimal(str(m.getOrDefault("ACCT-CASH-CREDIT-LIMIT", "0"))));
        return a;
    }
    private CVCUS01Y mapToCust(Map<String, Object> m) {
        CVCUS01Y c = new CVCUS01Y();
        c.setCustId(intVal(m.get("CUST-ID")));
        c.setCustFirstName(str(m.get("CUST-FIRST-NAME")));
        c.setCustMiddleName(str(m.get("CUST-MIDDLE-NAME")));
        c.setCustLastName(str(m.get("CUST-LAST-NAME")));
        c.setCustAddrLine1(str(m.get("CUST-ADDR-LINE-1")));
        c.setCustAddrLine2(str(m.get("CUST-ADDR-LINE-2")));
        c.setCustAddrLine3(str(m.get("CUST-ADDR-LINE-3")));
        c.setCustAddrStateCd(str(m.get("CUST-ADDR-STATE-CD")));
        c.setCustAddrZip(str(m.get("CUST-ADDR-ZIP")));
        c.setCustPhoneNum1(str(m.get("CUST-PHONE-NUM-1")));
        return c;
    }

    // ================================================================
    // INNER CLASSES — IMS Segment layouts
    // ================================================================
    public static class PendingAuthSummary {
        public String acctId = "";
        public int approvedAuthCnt;
        public int declinedAuthCnt;
        public BigDecimal creditBalance = BigDecimal.ZERO;
        public BigDecimal cashBalance = BigDecimal.ZERO;
        public BigDecimal approvedAuthAmt = BigDecimal.ZERO;
        public BigDecimal declinedAuthAmt = BigDecimal.ZERO;
    }

    public static class PendingAuthDetails {
        public String authorizationKey = "";
        public String transactionId = "";
        public BigDecimal approvedAmt = BigDecimal.ZERO;
        public String authOrigTime = "";
        public String authOrigDate = "";
        public String authRespCode = "";
        public String authType = "";
        public String matchStatus = "";
    }

    public static class CardDemoCommarea {
        public String toProgram = "";
        public String fromProgram = "";
        public String fromTranid = "";
        public String acctId = "";
        public String custId = "";
        public String cardNum = "";
        public boolean pgmReenter = false;
        public int pgmContext = 0;
    }
}
