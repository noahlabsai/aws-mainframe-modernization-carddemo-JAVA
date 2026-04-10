package com.cardemo.cbl;

import com.cardemo.cpy.*;
import com.cardemo.cpy_bms.COTRN00;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Java translation of COTRN00C.cbl (700 lines COBOL)
 * ONLINE - List Transactions from TRANSACT file
 * Paragraphs: MAIN-PARA, PROCESS-ENTER-KEY, PROCESS-PF7-KEY,
 *   PROCESS-PF8-KEY, PROCESS-PAGE-FORWARD, PROCESS-PAGE-BACKWARD,
 *   POPULATE-TRAN-DATA, INITIALIZE-TRAN-DATA, RETURN-TO-PREV-SCREEN,
 *   SEND-TRNLST-SCREEN, RECEIVE-TRNLST-SCREEN, POPULATE-HEADER-INFO,
 *   STARTBR-TRANSACT-FILE, READNEXT-TRANSACT-FILE,
 *   READPREV-TRANSACT-FILE, ENDBR-TRANSACT-FILE
 */
@Service
public class COTRN00C {

    private static final Logger LOG = LoggerFactory.getLogger(COTRN00C.class);
    private static final String WS_PGMNAME = "COTRN00C";
    private static final String WS_TRANID  = "CT00";
    private static final int PAGE_SIZE = 10;

    @PersistenceContext private EntityManager em;

    /* WORKING-STORAGE */
    private String  wsMessage = "";
    private boolean wsErrFlg = false;
    private boolean wsTransactEof = false;
    private boolean wsSendErase = true;
    private int     wsRespCd = 0;
    private int     wsReasCd = 0;
    private int     wsPageNum = 0;
    private boolean nextPageYes = false;

    /* Screen I/O */
    private COTRN00.ScreenData screenIn  = new COTRN00.ScreenData();
    private COTRN00.ScreenData screenOut = new COTRN00.ScreenData();
    private COCOM01Y commarea;
    private String xctlTarget = null;

    /* Browse state */
    private List<CVTRA05Y> browseResults;
    private int browseIndex = 0;
    private CVTRA05Y currentRecord;

    /* COMMAREA context fields */
    private String cdemoCt00TrnidFirst = "";
    private String cdemoCt00TrnidLast  = "";
    private int    cdemoCt00PageNum    = 0;
    private String cdemoCt00TrnSelFlg  = "";
    private String cdemoCt00TrnSelected = "";

    public String getXctlTarget() { return xctlTarget; }

    // MAIN-PARA (COBOL lines 88-120)
    public COTRN00.ScreenData mainPara(COCOM01Y commareaIn,
                                       COTRN00.ScreenData input,
                                       String eibaid, int eibcalen) {
        this.commarea = commareaIn;
        this.screenIn = (input != null) ? input : new COTRN00.ScreenData();
        this.screenOut = new COTRN00.ScreenData();
        this.wsErrFlg = false;
        this.wsTransactEof = false;
        this.nextPageYes = false;
        this.wsSendErase = true;
        this.wsMessage = "";
        this.xctlTarget = null;
        screenOut.errmsg = "";
        screenOut.trnidinCursorPos = -1;

        if (eibcalen == 0) {
            commarea.setCdemoToProgram("COSGN00C");
            returnToPrevScreen();
            return screenOut;
        }

        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            screenOut = new COTRN00.ScreenData();
            processEnterKey();
            sendTrnlstScreen();
        } else {
            receiveTrnlstScreen();
            switch (eibaid) {
                case "ENTER":
                    processEnterKey();
                    break;
                case "PF3":
                    commarea.setCdemoToProgram("COMEN01C");
                    returnToPrevScreen();
                    return screenOut;
                case "PF7":
                    processPf7Key();
                    break;
                case "PF8":
                    processPf8Key();
                    break;
                default:
                    wsErrFlg = true;
                    screenOut.trnidinCursorPos = -1;
                    wsMessage = CSMSG01Y.CCDA_MSG_INVALID_KEY;
                    sendTrnlstScreen();
                    break;
            }
        }
        commarea.setCdemoFromTranid(WS_TRANID);
        return screenOut;
    }

    // PROCESS-ENTER-KEY (COBOL lines 125-195)
    private void processEnterKey() {
        /* Check 10 selection fields */
        cdemoCt00TrnSelFlg = "";
        cdemoCt00TrnSelected = "";
        for (int i = 0; i < PAGE_SIZE; i++) {
            if (screenIn.selFields[i] != null && !screenIn.selFields[i].isBlank()) {
                cdemoCt00TrnSelFlg = screenIn.selFields[i];
                cdemoCt00TrnSelected = screenIn.trnidFields[i];
                break;
            }
        }

        if (!cdemoCt00TrnSelFlg.isBlank() && !cdemoCt00TrnSelected.isBlank()) {
            if (cdemoCt00TrnSelFlg.equalsIgnoreCase("S")) {
                commarea.setCdemoToProgram("COTRN01C");
                commarea.setCdemoFromTranid(WS_TRANID);
                commarea.setCdemoFromProgram(WS_PGMNAME);
                commarea.setCdemoPgmContext(0);
                commarea.setCdemoCt01TrnSelected(cdemoCt00TrnSelected);
                xctlTarget = "COTRN01C";
                return;
            } else {
                wsMessage = "Invalid selection. Valid value is S";
                screenOut.trnidinCursorPos = -1;
            }
        }

        /* Validate tran ID input */
        String trnIdInput = screenIn.trnidin;
        if (trnIdInput == null || trnIdInput.isBlank()) {
            trnIdInput = "";
        } else {
            try {
                Long.parseLong(trnIdInput.trim());
            } catch (NumberFormatException e) {
                wsErrFlg = true;
                wsMessage = "Tran ID must be Numeric ...";
                screenOut.trnidinCursorPos = -1;
                sendTrnlstScreen();
                return;
            }
        }

        screenOut.trnidinCursorPos = -1;
        cdemoCt00PageNum = 0;
        processPageForward(trnIdInput.trim());

        if (!wsErrFlg) {
            screenOut.trnidin = "";
        }
    }

    // PROCESS-PF7-KEY (COBOL lines 200-218)
    private void processPf7Key() {
        String startKey = cdemoCt00TrnidFirst;
        if (startKey == null || startKey.isBlank()) startKey = "";
        nextPageYes = true;
        screenOut.trnidinCursorPos = -1;

        if (cdemoCt00PageNum > 1) {
            processPageBackward(startKey);
        } else {
            wsMessage = "You are already at the top of the page...";
            wsSendErase = false;
            sendTrnlstScreen();
        }
    }

    // PROCESS-PF8-KEY (COBOL lines 223-240)
    private void processPf8Key() {
        String startKey = cdemoCt00TrnidLast;
        if (startKey == null || startKey.isBlank()) startKey = "9999999999999999";
        screenOut.trnidinCursorPos = -1;

        if (nextPageYes) {
            processPageForward(startKey);
        } else {
            wsMessage = "You are already at the bottom of the page...";
            wsSendErase = false;
            sendTrnlstScreen();
        }
    }

    // PROCESS-PAGE-FORWARD (COBOL lines 245-300)
    private void processPageForward(String startKey) {
        startbrTransactFile(startKey, true);
        if (wsErrFlg) return;

        /* Initialize 10 rows */
        for (int i = 0; i < PAGE_SIZE; i++) {
            initializeTranData(i);
        }

        int idx = 0;
        while (idx < PAGE_SIZE && !wsTransactEof && !wsErrFlg) {
            readnextTransactFile();
            if (!wsTransactEof && !wsErrFlg) {
                populateTranData(idx);
                idx++;
            }
        }

        if (!wsTransactEof && !wsErrFlg) {
            cdemoCt00PageNum++;
            /* Peek ahead */
            readnextTransactFile();
            nextPageYes = !wsTransactEof && !wsErrFlg;
        } else {
            nextPageYes = false;
            if (idx > 0) cdemoCt00PageNum++;
        }

        screenOut.pagenum = String.valueOf(cdemoCt00PageNum);
        screenOut.trnidin = "";
        sendTrnlstScreen();
    }

    // PROCESS-PAGE-BACKWARD (COBOL lines 305-360)
    private void processPageBackward(String startKey) {
        startbrTransactFile(startKey, false);
        if (wsErrFlg) return;

        for (int i = 0; i < PAGE_SIZE; i++) {
            initializeTranData(i);
        }

        int idx = PAGE_SIZE - 1;
        while (idx >= 0 && !wsTransactEof && !wsErrFlg) {
            readprevTransactFile();
            if (!wsTransactEof && !wsErrFlg) {
                populateTranData(idx);
                idx--;
            }
        }

        if (!wsTransactEof && !wsErrFlg) {
            readprevTransactFile();
            if (nextPageYes) {
                if (!wsTransactEof && !wsErrFlg && cdemoCt00PageNum > 1) {
                    cdemoCt00PageNum--;
                } else {
                    cdemoCt00PageNum = 1;
                }
            }
        }

        screenOut.pagenum = String.valueOf(cdemoCt00PageNum);
        sendTrnlstScreen();
    }

    // POPULATE-TRAN-DATA (COBOL lines 365-440)
    private void populateTranData(int idx) {
        if (currentRecord == null) return;
        BigDecimal amt = currentRecord.getTranAmt();
        String fmtAmt = (amt != null)
                ? String.format("%+011.2f", amt.doubleValue()) : "";
        String origTs = currentRecord.getTranOrigTs();
        String trnDate = "";
        if (origTs != null && origTs.length() >= 10) {
            trnDate = origTs.substring(5, 7) + "/" + origTs.substring(8, 10)
                    + "/" + origTs.substring(2, 4);
        }

        screenOut.trnidFields[idx] = currentRecord.getTranId();
        screenOut.tdateFields[idx] = trnDate;
        screenOut.tdescFields[idx] = currentRecord.getTranDesc();
        screenOut.tamtFields[idx]  = fmtAmt;

        if (idx == 0) cdemoCt00TrnidFirst = currentRecord.getTranId();
        if (idx == PAGE_SIZE - 1) cdemoCt00TrnidLast = currentRecord.getTranId();
    }

    // INITIALIZE-TRAN-DATA (COBOL lines 445-510)
    private void initializeTranData(int idx) {
        screenOut.trnidFields[idx] = "";
        screenOut.tdateFields[idx] = "";
        screenOut.tdescFields[idx] = "";
        screenOut.tamtFields[idx]  = "";
        screenOut.selFields[idx]   = "";
    }

    // RETURN-TO-PREV-SCREEN (COBOL lines 515-528)
    private void returnToPrevScreen() {
        String toPgm = commarea.getCdemoToProgram();
        if (toPgm == null || toPgm.isBlank()) {
            commarea.setCdemoToProgram("COSGN00C");
        }
        commarea.setCdemoFromTranid(WS_TRANID);
        commarea.setCdemoFromProgram(WS_PGMNAME);
        commarea.setCdemoPgmContext(0);
        xctlTarget = commarea.getCdemoToProgram();
        LOG.info("COTRN00C: XCTL to {}", xctlTarget);
    }

    // SEND-TRNLST-SCREEN (COBOL lines 533-555)
    private void sendTrnlstScreen() {
        populateHeaderInfo();
        screenOut.errmsg = wsMessage;
        LOG.debug("COTRN00C: SEND MAP COTRN0A erase={}", wsSendErase);
    }

    // RECEIVE-TRNLST-SCREEN (COBOL lines 560-570)
    private void receiveTrnlstScreen() {
        LOG.debug("COTRN00C: RECEIVE MAP COTRN0A");
    }

    // POPULATE-HEADER-INFO (COBOL lines 575-600)
    private void populateHeaderInfo() {
        LocalDate now  = LocalDate.now();
        LocalTime time = LocalTime.now();
        screenOut.title01 = COTTL01Y.CCDA_TITLE01;
        screenOut.title02 = COTTL01Y.CCDA_TITLE02;
        screenOut.trnname = WS_TRANID;
        screenOut.pgmname = WS_PGMNAME;
        screenOut.curdate = String.format("%02d/%02d/%02d",
                now.getMonthValue(), now.getDayOfMonth(), now.getYear() % 100);
        screenOut.curtime = time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    // STARTBR-TRANSACT-FILE (COBOL lines 605-630)
    private void startbrTransactFile(String startKey, boolean forward) {
        try {
            String jpql = forward
                    ? "SELECT t FROM CVTRA05Y t WHERE t.tranId >= :key ORDER BY t.tranId ASC"
                    : "SELECT t FROM CVTRA05Y t WHERE t.tranId <= :key ORDER BY t.tranId DESC";
            TypedQuery<CVTRA05Y> q = em.createQuery(jpql, CVTRA05Y.class);
            q.setParameter("key", startKey);
            q.setMaxResults(PAGE_SIZE + 2);
            browseResults = q.getResultList();
            browseIndex = 0;
            wsTransactEof = browseResults.isEmpty();
            if (wsTransactEof) {
                wsMessage = "You are at the top of the page...";
                screenOut.trnidinCursorPos = -1;
                sendTrnlstScreen();
            }
        } catch (Exception e) {
            LOG.error("COTRN00C: STARTBR error", e);
            wsErrFlg = true;
            wsMessage = "Unable to lookup transaction...";
            screenOut.trnidinCursorPos = -1;
            sendTrnlstScreen();
        }
    }

    // READNEXT-TRANSACT-FILE (COBOL lines 635-660)
    private void readnextTransactFile() {
        if (browseResults == null || browseIndex >= browseResults.size()) {
            wsTransactEof = true;
            wsMessage = "You have reached the bottom of the page...";
            return;
        }
        currentRecord = browseResults.get(browseIndex++);
    }

    // READPREV-TRANSACT-FILE (COBOL lines 665-690)
    // COBOL: EXEC CICS READPREV — reads backwards through browse results
    private void readprevTransactFile() {
        if (browseResults == null || browseIndex < 0) {
            wsTransactEof = true;
            wsMessage = "You have reached the top of the page...";
            return;
        }
        currentRecord = browseResults.get(browseIndex--);
    }

    /** STARTBR-TRANSACT-FILE — EXEC CICS STARTBR (single-arg overload) */
    private void startbrTransactFile(String key) {
        startbrTransactFile(key, true);
    }

    /** ENDBR-TRANSACT-FILE — EXEC CICS ENDBR */
    private void endbrTransactFile() {
        browseResults = null; browseIndex = 0;
    }
}
