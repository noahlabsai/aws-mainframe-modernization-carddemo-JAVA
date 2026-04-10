package com.cardemo.cbl;

import com.cardemo.cpy.*;
import com.cardemo.cpy_bms.COSGN00;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Java translation of COSGN00C.cbl (261 lines COBOL)
 * ONLINE - Signon Screen for the CardDemo Application
 * Paragraphs: MAIN-PARA, PROCESS-ENTER-KEY, SEND-SIGNON-SCREEN,
 *   SEND-PLAIN-TEXT, POPULATE-HEADER-INFO, READ-USER-SEC-FILE
 */
@Service
public class COSGN00C {

    private static final Logger LOG = LoggerFactory.getLogger(COSGN00C.class);
    private static final String WS_PGMNAME     = "COSGN00C";
    private static final String WS_TRANID      = "CC00";
    private static final String WS_USRSEC_FILE = "USRSEC  ";

    @PersistenceContext private EntityManager em;

    private String  wsMessage  = "";
    private boolean wsErrFlg   = false;
    private int     wsRespCd   = 0;
    private int     wsReasCd   = 0;
    private String  wsUserId   = "";
    private String  wsUserPwd  = "";

    private COSGN00.ScreenData screenIn  = new COSGN00.ScreenData();
    private COSGN00.ScreenData screenOut = new COSGN00.ScreenData();
    private COCOM01Y commarea;
    private String xctlTarget = null;
    private boolean plainTextSent = false;

    public String getXctlTarget()    { return xctlTarget; }
    public boolean isPlainTextSent() { return plainTextSent; }

    // MAIN-PARA (COBOL lines 73-100)
    public COSGN00.ScreenData mainPara(COCOM01Y commareaIn,
                                       COSGN00.ScreenData input,
                                       String eibaid, int eibcalen) {
        this.commarea = commareaIn;
        this.screenIn = (input != null) ? input : new COSGN00.ScreenData();
        this.screenOut = new COSGN00.ScreenData();
        this.wsErrFlg = false;
        this.wsMessage = "";
        this.xctlTarget = null;
        this.plainTextSent = false;
        screenOut.errmsg = "";

        if (eibcalen == 0) {
            screenOut = new COSGN00.ScreenData();
            screenOut.useridCursorPos = -1;
            sendSignonScreen();
        } else {
            switch (eibaid) {
                case "ENTER":
                    processEnterKey();
                    break;
                case "PF3":
                    wsMessage = CSMSG01Y.CCDA_MSG_THANK_YOU;
                    sendPlainText();
                    // COBOL: EXEC CICS RETURN END-EXEC (no TRANSID — unconditional end)
                    return screenOut; // caller must NOT continue to set commarea fields
                default:
                    wsErrFlg = true;
                    wsMessage = CSMSG01Y.CCDA_MSG_INVALID_KEY;
                    sendSignonScreen();
                    break;
            }
        }
        // COBOL: EXEC CICS RETURN TRANSID(WS-TRANID) COMMAREA(...)
        // Only reached for ENTER key path (PF3 returns early above)
        if (commarea != null) {
            commarea.setCdemoFromTranid(WS_TRANID);
        }
        return screenOut;
    }

    // PROCESS-ENTER-KEY (COBOL lines 105-137)
    private void processEnterKey() {
        String userIdIn = screenIn.userid;
        String passwdIn = screenIn.passwd;

        if (userIdIn == null || userIdIn.isBlank()) {
            wsErrFlg = true;
            wsMessage = "Please enter User ID ...";
            screenOut.useridCursorPos = -1;
            sendSignonScreen();
            return;
        }
        if (passwdIn == null || passwdIn.isBlank()) {
            wsErrFlg = true;
            wsMessage = "Please enter Password ...";
            screenOut.passwdCursorPos = -1;
            sendSignonScreen();
            return;
        }

        wsUserId  = userIdIn.trim().toUpperCase();
        wsUserPwd = passwdIn.trim().toUpperCase();
        if (commarea != null) {
            commarea.setCdemoUserId(wsUserId);
        }

        if (!wsErrFlg) {
            readUserSecFile();
        }
    }

    // SEND-SIGNON-SCREEN (COBOL lines 142-155)
    private void sendSignonScreen() {
        populateHeaderInfo();
        screenOut.errmsg = wsMessage;
        LOG.debug("COSGN00C: SEND MAP COSGN0A");
    }

    // SEND-PLAIN-TEXT (COBOL lines 160-169)
    private void sendPlainText() {
        screenOut.errmsg = wsMessage;
        plainTextSent = true;
        LOG.info("COSGN00C: SEND TEXT — {}", wsMessage);
    }

    // POPULATE-HEADER-INFO (COBOL lines 174-199)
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
        screenOut.applid = System.getProperty("cics.applid", "CARDDEMO");
        screenOut.sysid  = System.getProperty("cics.sysid", "CD01");
    }

    // READ-USER-SEC-FILE (COBOL lines 204-253)
    private void readUserSecFile() {
        try {
            CSUSR01Y secUser = em.find(CSUSR01Y.class, wsUserId);
            if (secUser == null) {
                wsErrFlg = true;
                wsMessage = "User not found. Try again ...";
                screenOut.useridCursorPos = -1;
                sendSignonScreen();
                return;
            }
            if (secUser.getSecUsrPwd() != null
                    && secUser.getSecUsrPwd().equals(wsUserPwd)) {
                commarea.setCdemoFromTranid(WS_TRANID);
                commarea.setCdemoFromProgram(WS_PGMNAME);
                commarea.setCdemoUserId(wsUserId);
                commarea.setCdemoUserType(secUser.getSecUsrType());
                commarea.setCdemoPgmContext(0);
                if (commarea.isCdemoUsrtypAdmin()) {
                    xctlTarget = "COADM01C";
                    LOG.info("COSGN00C: Admin user {} → XCTL COADM01C", wsUserId);
                } else {
                    xctlTarget = "COMEN01C";
                    LOG.info("COSGN00C: Regular user {} → XCTL COMEN01C", wsUserId);
                }
            } else {
                wsMessage = "Wrong Password. Try again ...";
                screenOut.passwdCursorPos = -1;
                sendSignonScreen();
            }
        } catch (Exception e) {
            wsErrFlg = true;
            wsMessage = "Unable to verify the User ...";
            screenOut.useridCursorPos = -1;
            sendSignonScreen();
            LOG.error("COSGN00C: Error reading USRSEC", e);
        }
    }
}
