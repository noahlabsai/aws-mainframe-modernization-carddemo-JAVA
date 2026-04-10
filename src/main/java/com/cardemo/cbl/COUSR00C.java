package com.cardemo.cbl;

import com.cardemo.cpy.*;
import com.cardemo.cpy_bms.COUSR00;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Java translation of COUSR00C.cbl (695 lines COBOL)
 * ONLINE - List Users from USRSEC file
 * Paragraphs: MAIN-PARA, PROCESS-ENTER-KEY, PROCESS-PF7-KEY,
 *   PROCESS-PF8-KEY, PROCESS-PAGE-FORWARD, PROCESS-PAGE-BACKWARD,
 *   POPULATE-USER-DATA, INITIALIZE-USER-DATA, RETURN-TO-PREV-SCREEN,
 *   SEND-USRLST-SCREEN, RECEIVE-USRLST-SCREEN, POPULATE-HEADER-INFO,
 *   STARTBR-USRSEC-FILE, READNEXT-USRSEC-FILE, READPREV-USRSEC-FILE,
 *   ENDBR-USRSEC-FILE
 */
@Service
public class COUSR00C {

    private static final Logger LOG = LoggerFactory.getLogger(COUSR00C.class);
    private static final String WS_PGMNAME = "COUSR00C";
    private static final String WS_TRANID  = "CU00";
    private static final int PAGE_SIZE = 10;

    @PersistenceContext private EntityManager em;

    private String  wsMessage = "";
    private boolean wsErrFlg = false;
    private boolean wsUsrsecEof = false;
    private boolean wsSendErase = true;
    private int     wsPageNum = 0;
    private boolean nextPageYes = false;

    private COUSR00.ScreenData screenIn  = new COUSR00.ScreenData();
    private COUSR00.ScreenData screenOut = new COUSR00.ScreenData();
    private COCOM01Y commarea;
    private String xctlTarget = null;

    private List<CSUSR01Y> browseResults;
    private int browseIndex = 0;
    private CSUSR01Y currentRecord;
    private String cdemoCu00UsridFirst = "";
    private String cdemoCu00UsridLast  = "";

    public String getXctlTarget() { return xctlTarget; }

    // MAIN-PARA (COBOL lines 88-120)
    public COUSR00.ScreenData mainPara(COCOM01Y commareaIn,
                                       COUSR00.ScreenData input,
                                       String eibaid, int eibcalen) {
        this.commarea = commareaIn;
        this.screenIn = (input != null) ? input : new COUSR00.ScreenData();
        this.screenOut = new COUSR00.ScreenData();
        this.wsErrFlg = false;
        this.wsUsrsecEof = false;
        this.nextPageYes = false;
        this.wsSendErase = true;
        this.wsMessage = "";
        this.xctlTarget = null;

        if (eibcalen == 0) {
            commarea.setCdemoToProgram("COSGN00C");
            returnToPrevScreen();
            return screenOut;
        }

        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            screenOut = new COUSR00.ScreenData();
            processEnterKey();
            sendUsrlstScreen();
        } else {
            receiveUsrlstScreen();
            switch (eibaid) {
                case "ENTER": processEnterKey(); break;
                case "PF3":
                    commarea.setCdemoToProgram("COADM01C");
                    returnToPrevScreen();
                    return screenOut;
                case "PF5":
                    commarea.setCdemoToProgram("COUSR01C");
                    commarea.setCdemoFromTranid(WS_TRANID);
                    commarea.setCdemoFromProgram(WS_PGMNAME);
                    xctlTarget = "COUSR01C";
                    return screenOut;
                case "PF7": processPf7Key(); break;
                case "PF8": processPf8Key(); break;
                default:
                    wsErrFlg = true;
                    wsMessage = CSMSG01Y.CCDA_MSG_INVALID_KEY;
                    sendUsrlstScreen();
                    break;
            }
        }
        commarea.setCdemoFromTranid(WS_TRANID);
        return screenOut;
    }

    // PROCESS-ENTER-KEY (COBOL lines 125-195)
    private void processEnterKey() {
        String selFlg = "";
        String selUsrid = "";
        for (int i = 0; i < PAGE_SIZE; i++) {
            if (screenIn.selFields[i] != null && !screenIn.selFields[i].isBlank()) {
                selFlg = screenIn.selFields[i];
                selUsrid = screenIn.usridFields[i];
                break;
            }
        }

        if (!selFlg.isBlank() && !selUsrid.isBlank()) {
            switch (selFlg.toUpperCase()) {
                case "U":
                    commarea.setCdemoToProgram("COUSR02C");
                    commarea.setCdemoCu02UsrSelected(selUsrid);
                    xctlTarget = "COUSR02C";
                    return;
                case "D":
                    commarea.setCdemoToProgram("COUSR03C");
                    commarea.setCdemoCu03UsrSelected(selUsrid);
                    xctlTarget = "COUSR03C";
                    return;
                default:
                    wsMessage = "Invalid selection. Valid: U=Update, D=Delete";
                    break;
            }
        }

        String usrIdInput = screenIn.usridin;
        if (usrIdInput == null) usrIdInput = "";
        wsPageNum = 0;
        processPageForward(usrIdInput.trim());
    }

    // PROCESS-PF7-KEY
    private void processPf7Key() {
        if (wsPageNum > 1) {
            processPageBackward(cdemoCu00UsridFirst);
        } else {
            wsMessage = "You are already at the top of the page...";
            wsSendErase = false;
            sendUsrlstScreen();
        }
    }

    // PROCESS-PF8-KEY
    private void processPf8Key() {
        if (nextPageYes) {
            processPageForward(cdemoCu00UsridLast);
        } else {
            wsMessage = "You are already at the bottom of the page...";
            wsSendErase = false;
            sendUsrlstScreen();
        }
    }

    // PROCESS-PAGE-FORWARD
    private void processPageForward(String startKey) {
        startbrUsrsecFile(startKey, true);
        if (wsErrFlg) return;
        for (int i = 0; i < PAGE_SIZE; i++) initializeUserData(i);

        int idx = 0;
        while (idx < PAGE_SIZE && !wsUsrsecEof && !wsErrFlg) {
            readnextUsrsecFile();
            if (!wsUsrsecEof && !wsErrFlg) {
                populateUserData(idx);
                idx++;
            }
        }

        if (!wsUsrsecEof && !wsErrFlg) {
            wsPageNum++;
            readnextUsrsecFile();
            nextPageYes = !wsUsrsecEof && !wsErrFlg;
        } else {
            nextPageYes = false;
            if (idx > 0) wsPageNum++;
        }
        screenOut.pagenum = String.valueOf(wsPageNum);
        sendUsrlstScreen();
    }

    // PROCESS-PAGE-BACKWARD
    private void processPageBackward(String startKey) {
        startbrUsrsecFile(startKey, false);
        if (wsErrFlg) return;
        for (int i = 0; i < PAGE_SIZE; i++) initializeUserData(i);

        int idx = PAGE_SIZE - 1;
        while (idx >= 0 && !wsUsrsecEof && !wsErrFlg) {
            readprevUsrsecFile();
            if (!wsUsrsecEof && !wsErrFlg) {
                populateUserData(idx);
                idx--;
            }
        }
        if (wsPageNum > 1) wsPageNum--;
        screenOut.pagenum = String.valueOf(wsPageNum);
        sendUsrlstScreen();
    }

    // POPULATE-USER-DATA
    private void populateUserData(int idx) {
        if (currentRecord == null) return;
        screenOut.usridFields[idx] = currentRecord.getSecUsrId();
        screenOut.fnameFields[idx] = currentRecord.getSecUsrFname();
        screenOut.lnameFields[idx] = currentRecord.getSecUsrLname();
        screenOut.utypeFields[idx] = currentRecord.getSecUsrType();
        if (idx == 0) cdemoCu00UsridFirst = currentRecord.getSecUsrId();
        if (idx == PAGE_SIZE - 1) cdemoCu00UsridLast = currentRecord.getSecUsrId();
    }

    // INITIALIZE-USER-DATA
    private void initializeUserData(int idx) {
        screenOut.selFields[idx]  = "";
        screenOut.usridFields[idx] = "";
        screenOut.fnameFields[idx] = "";
        screenOut.lnameFields[idx] = "";
        screenOut.utypeFields[idx] = "";
    }

    // RETURN-TO-PREV-SCREEN
    private void returnToPrevScreen() {
        commarea.setCdemoFromTranid(WS_TRANID);
        commarea.setCdemoFromProgram(WS_PGMNAME);
        commarea.setCdemoPgmContext(0);
        xctlTarget = commarea.getCdemoToProgram();
        LOG.info("COUSR00C: XCTL to {}", xctlTarget);
    }

    // SEND-USRLST-SCREEN
    private void sendUsrlstScreen() {
        populateHeaderInfo();
        screenOut.errmsg = wsMessage;
        LOG.debug("COUSR00C: SEND MAP COUSR0A erase={}", wsSendErase);
    }

    // RECEIVE-USRLST-SCREEN
    private void receiveUsrlstScreen() {
        LOG.debug("COUSR00C: RECEIVE MAP COUSR0A");
    }

    // POPULATE-HEADER-INFO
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

    // STARTBR-USRSEC-FILE
    private void startbrUsrsecFile(String startKey, boolean forward) {
        try {
            String jpql = forward
                    ? "SELECT u FROM CSUSR01Y u WHERE u.secUsrId >= :key ORDER BY u.secUsrId ASC"
                    : "SELECT u FROM CSUSR01Y u WHERE u.secUsrId <= :key ORDER BY u.secUsrId DESC";
            TypedQuery<CSUSR01Y> q = em.createQuery(jpql, CSUSR01Y.class);
            q.setParameter("key", startKey);
            q.setMaxResults(PAGE_SIZE + 2);
            browseResults = q.getResultList();
            browseIndex = 0;
            wsUsrsecEof = browseResults.isEmpty();
        } catch (Exception e) {
            LOG.error("COUSR00C: STARTBR error", e);
            wsErrFlg = true;
            wsMessage = "Unable to lookup users...";
            sendUsrlstScreen();
        }
    }

    /** READNEXT-USER-SEC-FILE (READNEXT-USRSEC-FILE) */
    private void readnextUsrsecFile() {
        if (browseResults == null || browseIndex >= browseResults.size()) {
            wsUsrsecEof = true;
            return;
        }
        currentRecord = browseResults.get(browseIndex++);
    }

    /** READPREV-USER-SEC-FILE (READPREV-USRSEC-FILE) */
    private void readprevUsrsecFile() {
        if (browseResults == null || browseIndex >= browseResults.size()) {
            wsUsrsecEof = true;
            return;
        }
        currentRecord = browseResults.get(browseIndex++);
    }

    /** STARTBR-USER-SEC-FILE (STARTBR-USRSEC-FILE) — EXEC CICS STARTBR FILE('USRSEC') (single-arg overload) */
    private void startbrUsrsecFile(String key) {
        startbrUsrsecFile(key, true);
    }

    /** ENDBR-USER-SEC-FILE (ENDBR-USRSEC-FILE) — EXEC CICS ENDBR FILE('USRSEC') */
    private void endbrUsrsecFile() {
        browseResults = null; browseIndex = 0;
    }
}
