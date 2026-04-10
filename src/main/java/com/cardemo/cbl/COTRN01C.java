package com.cardemo.cbl;

import com.cardemo.cpy.*;
import com.cardemo.cpy_bms.COTRN01;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Java translation of COTRN01C.cbl (331 lines COBOL)
 * ONLINE - View a Transaction from TRANSACT file
 * Paragraphs: MAIN-PARA, PROCESS-ENTER-KEY, RETURN-TO-PREV-SCREEN,
 *   SEND-TRNVIEW-SCREEN, RECEIVE-TRNVIEW-SCREEN, POPULATE-HEADER-INFO,
 *   READ-TRANSACT-FILE, CLEAR-CURRENT-SCREEN, INITIALIZE-ALL-FIELDS
 */
@Service
public class COTRN01C {

    private static final Logger LOG = LoggerFactory.getLogger(COTRN01C.class);
    private static final String WS_PGMNAME = "COTRN01C";
    private static final String WS_TRANID  = "CT01";
    private static final String WS_TRANSACT_FILE = "TRANSACT";

    @PersistenceContext private EntityManager em;

    /* ---- WORKING-STORAGE fields ---- */
    private String wsMessage = "";
    private boolean wsErrFlg = false;
    private boolean wsUsrModified = false;
    private int wsRespCd = 0;
    private int wsReasCd = 0;

    /* ---- Screen I/O model (COTRN1AI / COTRN1AO) ---- */
    private COTRN01.ScreenData screenIn  = new COTRN01.ScreenData();
    private COTRN01.ScreenData screenOut = new COTRN01.ScreenData();

    /* ---- COMMAREA context ---- */
    private COCOM01Y commarea;
    private String cdemoCt01TrnSelected = "";

    // ================================================================
    //  MAIN-PARA  (COBOL lines 88-126)
    // ================================================================
    public COTRN01.ScreenData mainPara(COCOM01Y commareaIn,
                                       COTRN01.ScreenData input,
                                       String eibaid,
                                       int eibcalen) {
        this.commarea = commareaIn;
        this.screenIn = (input != null) ? input : new COTRN01.ScreenData();
        this.screenOut = new COTRN01.ScreenData();
        this.wsErrFlg = false;
        this.wsUsrModified = false;
        this.wsMessage = "";
        screenOut.errmsg = "";

        if (eibcalen == 0) {
            /* First time — no COMMAREA, redirect to sign-on */
            commarea.setCdemoToProgram("COSGN00C");
            returnToPrevScreen();
            return screenOut;
        }

        if (!commarea.isCdemoPgmReenter()) {
            /* First entry into this program */
            commarea.setCdemoPgmReenter(true);
            screenOut = new COTRN01.ScreenData(); // LOW-VALUES
            screenOut.trnidinCursorPos = -1;

            cdemoCt01TrnSelected = commarea.getCdemoCt01TrnSelected();
            if (cdemoCt01TrnSelected != null
                    && !cdemoCt01TrnSelected.isBlank()) {
                screenIn.trnidin = cdemoCt01TrnSelected;
                processEnterKey();
            }
            sendTrnviewScreen();
        } else {
            /* Re-entry — receive screen, evaluate AID key */
            receiveTrnviewScreen();
            switch (eibaid) {
                case "ENTER":
                    processEnterKey();
                    break;
                case "PF3":
                    String fromPgm = commarea.getCdemoFromProgram();
                    if (fromPgm == null || fromPgm.isBlank()) {
                        commarea.setCdemoToProgram("COMEN01C");
                    } else {
                        commarea.setCdemoToProgram(fromPgm);
                    }
                    returnToPrevScreen();
                    return screenOut;
                case "PF4":
                    clearCurrentScreen();
                    break;
                case "PF5":
                    commarea.setCdemoToProgram("COTRN00C");
                    returnToPrevScreen();
                    return screenOut;
                default:
                    wsErrFlg = true;
                    wsMessage = CSMSG01Y.CCDA_MSG_INVALID_KEY;
                    sendTrnviewScreen();
                    break;
            }
        }

        /* EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA */
        commarea.setCdemoFromTranid(WS_TRANID);
        return screenOut;
    }

    // ================================================================
    //  PROCESS-ENTER-KEY  (COBOL lines 131-175)
    // ================================================================
    private void processEnterKey() {
        String trnIdInput = screenIn.trnidin;

        if (trnIdInput == null || trnIdInput.isBlank()) {
            wsErrFlg = true;
            wsMessage = "Tran ID can NOT be empty...";
            screenOut.trnidinCursorPos = -1;
            sendTrnviewScreen();
            return;
        }

        screenOut.trnidinCursorPos = -1;

        if (!wsErrFlg) {
            /* Clear output fields before read */
            screenOut.trnid    = "";
            screenOut.cardnum  = "";
            screenOut.ttypcd   = "";
            screenOut.tcatcd   = "";
            screenOut.trnsrc   = "";
            screenOut.trnamt   = "";
            screenOut.tdesc    = "";
            screenOut.torigdt  = "";
            screenOut.tprocdt  = "";
            screenOut.mid      = "";
            screenOut.mname    = "";
            screenOut.mcity    = "";
            screenOut.mzip     = "";

            readTransactFile(trnIdInput.trim());
        }

        if (!wsErrFlg) {
            /* Populate screen output from the record found */
            /* (screenOut fields already set in readTransactFile) */
            sendTrnviewScreen();
        }
    }

    // ================================================================
    //  RETURN-TO-PREV-SCREEN  (COBOL lines 180-193)
    // ================================================================
    private void returnToPrevScreen() {
        String toPgm = commarea.getCdemoToProgram();
        if (toPgm == null || toPgm.isBlank()) {
            commarea.setCdemoToProgram("COSGN00C");
        }
        commarea.setCdemoFromTranid(WS_TRANID);
        commarea.setCdemoFromProgram(WS_PGMNAME);
        commarea.setCdemoPgmContext(0);
        /* EXEC CICS XCTL PROGRAM(CDEMO-TO-PROGRAM) COMMAREA */
        LOG.info("COTRN01C: XCTL to {}", commarea.getCdemoToProgram());
    }

    // ================================================================
    //  SEND-TRNVIEW-SCREEN  (COBOL lines 198-211)
    // ================================================================
    private void sendTrnviewScreen() {
        populateHeaderInfo();
        screenOut.errmsg = wsMessage;
        /* EXEC CICS SEND MAP('COTRN1A') MAPSET('COTRN01') ERASE CURSOR */
        LOG.debug("COTRN01C: SEND MAP COTRN1A");
    }

    // ================================================================
    //  RECEIVE-TRNVIEW-SCREEN  (COBOL lines 216-225)
    // ================================================================
    private void receiveTrnviewScreen() {
        /* EXEC CICS RECEIVE MAP('COTRN1A') MAPSET('COTRN01')
                     INTO(COTRN1AI) RESP RESP2 */
        LOG.debug("COTRN01C: RECEIVE MAP COTRN1A");
    }

    // ================================================================
    //  POPULATE-HEADER-INFO  (COBOL lines 230-252)
    // ================================================================
    private void populateHeaderInfo() {
        LocalDate now = LocalDate.now();
        LocalTime time = LocalTime.now();

        screenOut.title01 = COTTL01Y.CCDA_TITLE01;
        screenOut.title02 = COTTL01Y.CCDA_TITLE02;
        screenOut.trnname = WS_TRANID;
        screenOut.pgmname = WS_PGMNAME;
        screenOut.curdate = String.format("%02d/%02d/%02d",
                now.getMonthValue(), now.getDayOfMonth(), now.getYear() % 100);
        screenOut.curtime = time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    // ================================================================
    //  READ-TRANSACT-FILE  (COBOL lines 257-289)
    // ================================================================
    private void readTransactFile(String tranId) {
        /* EXEC CICS READ DATASET(WS-TRANSACT-FILE)
                     INTO(TRAN-RECORD) RIDFLD(TRAN-ID) UPDATE RESP RESP2 */
        try {
            CVTRA05Y tran = em.find(CVTRA05Y.class, tranId);
            if (tran == null) {
                /* DFHRESP(NOTFND) */
                wsErrFlg = true;
                wsMessage = "Transaction ID NOT found...";
                screenOut.trnidinCursorPos = -1;
                sendTrnviewScreen();
                return;
            }
            /* DFHRESP(NORMAL) — populate screen fields */
            BigDecimal amt = tran.getTranAmt();
            String fmtAmt = (amt != null)
                    ? String.format("%+011.2f", amt.doubleValue()) : "+00000000.00";

            screenOut.trnid   = tran.getTranId();
            screenOut.cardnum = tran.getTranCardNum();
            screenOut.ttypcd  = tran.getTranTypeCd();
            screenOut.tcatcd  = String.valueOf(tran.getTranCatCd());
            screenOut.trnsrc  = tran.getTranSource();
            screenOut.trnamt  = fmtAmt;
            screenOut.tdesc   = tran.getTranDesc();
            screenOut.torigdt = tran.getTranOrigTs();
            screenOut.tprocdt = tran.getTranProcTs();
            screenOut.mid     = String.valueOf(tran.getTranMerchantId());
            screenOut.mname   = tran.getTranMerchantName();
            screenOut.mcity   = tran.getTranMerchantCity();
            screenOut.mzip    = tran.getTranMerchantZip();
        } catch (Exception e) {
            /* WHEN OTHER */
            LOG.error("COTRN01C: RESP:{} REAS:{}", wsRespCd, wsReasCd, e);
            wsErrFlg = true;
            wsMessage = "Unable to lookup Transaction...";
            screenOut.trnidinCursorPos = -1;
            sendTrnviewScreen();
        }
    }

    // ================================================================
    //  CLEAR-CURRENT-SCREEN  (COBOL lines 294-297)
    // ================================================================
    private void clearCurrentScreen() {
        initializeAllFields();
        sendTrnviewScreen();
    }

    // ================================================================
    //  INITIALIZE-ALL-FIELDS  (COBOL lines 302-320)
    // ================================================================
    private void initializeAllFields() {
        screenOut.trnidinCursorPos = -1;
        screenIn.trnidin  = "";
        screenOut.trnid   = "";
        screenOut.cardnum = "";
        screenOut.ttypcd  = "";
        screenOut.tcatcd  = "";
        screenOut.trnsrc  = "";
        screenOut.trnamt  = "";
        screenOut.tdesc   = "";
        screenOut.torigdt = "";
        screenOut.tprocdt = "";
        screenOut.mid     = "";
        screenOut.mname   = "";
        screenOut.mcity   = "";
        screenOut.mzip    = "";
        wsMessage = "";
    }
}
