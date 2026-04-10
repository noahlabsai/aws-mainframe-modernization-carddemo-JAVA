package com.cardemo.cbl;

import com.cardemo.cpy.*;
import com.cardemo.cpy_bms.COUSR01;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Java translation of COUSR01C.cbl (299 lines COBOL)
 * ONLINE - Add New User to USRSEC file
 * Paragraphs: MAIN-PARA, PROCESS-ENTER-KEY, RETURN-TO-PREV-SCREEN,
 *   SEND-USRADD-SCREEN, RECEIVE-USRADD-SCREEN, POPULATE-HEADER-INFO,
 *   READ-USER-SEC-FILE, WRITE-USER-SEC-FILE, CLEAR-CURRENT-SCREEN,
 *   INITIALIZE-ALL-FIELDS
 */
@Service
public class COUSR01C {

    private static final Logger LOG = LoggerFactory.getLogger(COUSR01C.class);
    private static final String WS_PGMNAME = "COUSR01C";
    private static final String WS_TRANID  = "CU01";

    @PersistenceContext private EntityManager em;

    private String  wsMessage = "";
    private boolean wsErrFlg = false;
    private String wsUsrFirstName = "";
    private String wsUsrLastName = "";
    private String wsUsrId = "";
    private String wsUsrPwd = "";
    private String wsUsrType = "";
    private COUSR01.ScreenData screenIn  = new COUSR01.ScreenData();
    private COUSR01.ScreenData screenOut = new COUSR01.ScreenData();
    private COCOM01Y commarea;
    private String xctlTarget = null;

    public String getXctlTarget() { return xctlTarget; }

    // MAIN-PARA (COBOL lines 73-105)
    public COUSR01.ScreenData mainPara(COCOM01Y commareaIn,
                                       COUSR01.ScreenData input,
                                       String eibaid, int eibcalen) {
        this.commarea = commareaIn;
        this.screenIn = (input != null) ? input : new COUSR01.ScreenData();
        this.screenOut = new COUSR01.ScreenData();
        this.wsErrFlg = false; this.wsMessage = ""; this.xctlTarget = null;

        if (eibcalen == 0) {
            commarea.setCdemoToProgram("COSGN00C");
            returnToPrevScreen(); return screenOut;
        }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            initializeAllFields(); sendUsraddScreen();
        } else {
            receiveUsraddScreen();
            switch (eibaid) {
                case "ENTER": processEnterKey(); break;
                case "PF3":
                    commarea.setCdemoToProgram("COUSR00C");
                    returnToPrevScreen(); return screenOut;
                case "PF4": clearCurrentScreen(); break;
                default:
                    wsErrFlg = true;
                    wsMessage = CSMSG01Y.CCDA_MSG_INVALID_KEY;
                    sendUsraddScreen(); break;
            }
        }
        commarea.setCdemoFromTranid(WS_TRANID);
        return screenOut;
    }

    // PROCESS-ENTER-KEY (COBOL lines 110-160)
    private void processEnterKey() {
        String uid = screenIn.usridin;
        String fn  = screenIn.fname;
        String ln  = screenIn.lname;
        String ut  = screenIn.utype;
        String pw  = screenIn.passwd;

        if (uid == null || uid.isBlank()) {
            wsErrFlg = true; wsMessage = "User ID can NOT be empty...";
            sendUsraddScreen(); return;
        }
        if (fn == null || fn.isBlank()) {
            wsErrFlg = true; wsMessage = "First Name can NOT be empty...";
            sendUsraddScreen(); return;
        }
        if (ln == null || ln.isBlank()) {
            wsErrFlg = true; wsMessage = "Last Name can NOT be empty...";
            sendUsraddScreen(); return;
        }
        if (ut == null || ut.isBlank()) {
            wsErrFlg = true; wsMessage = "User Type can NOT be empty...";
            sendUsraddScreen(); return;
        }
        if (pw == null || pw.isBlank()) {
            wsErrFlg = true; wsMessage = "Password can NOT be empty...";
            sendUsraddScreen(); return;
        }

        /* Check if user already exists */
        CSUSR01Y existing = em.find(CSUSR01Y.class, uid.trim().toUpperCase());
        if (existing != null) {
            wsErrFlg = true; wsMessage = "User ID already exists...";
            sendUsraddScreen(); return;
        }

        writeUserSecFile(uid.trim().toUpperCase(), fn.trim(), ln.trim(),
                ut.trim().toUpperCase(), pw.trim());
        if (!wsErrFlg) {
            wsMessage = "User has been successfully added.";
            initializeAllFields();
            sendUsraddScreen();
        }
    }

    // WRITE-USER-SEC-FILE (COBOL lines 165-195)
    private void writeUserSecFile(String uid, String fn, String ln,
                                  String ut, String pw) {
        try {
            CSUSR01Y newUser = new CSUSR01Y();
            newUser.setSecUsrId(uid);
            newUser.setSecUsrFname(fn);
            newUser.setSecUsrLname(ln);
            newUser.setSecUsrType(ut);
            newUser.setSecUsrPwd(pw);
            em.persist(newUser);
            em.flush();
        } catch (Exception e) {
            wsErrFlg = true;
            wsMessage = "Unable to add user...";
            LOG.error("COUSR01C: WRITE error", e);
            sendUsraddScreen();
        }
    }

    // RETURN-TO-PREV-SCREEN
    private void returnToPrevScreen() {
        commarea.setCdemoFromTranid(WS_TRANID);
        commarea.setCdemoFromProgram(WS_PGMNAME);
        commarea.setCdemoPgmContext(0);
        xctlTarget = commarea.getCdemoToProgram();
    }

    // SEND-USRADD-SCREEN
    private void sendUsraddScreen() {
        populateHeaderInfo(); screenOut.errmsg = wsMessage;
    }

    // RECEIVE-USRADD-SCREEN
    private void receiveUsraddScreen() {
        // EXEC CICS RECEIVE MAP('COUSR1A') MAPSET('COUSR01') INTO(COUSR1AI)
        // In Java, screenIn is populated by the caller before execute()
        // Extract fields from screen input (COBOL: RECEIVE MAP)
        if (screenIn.fname != null) wsUsrFirstName = screenIn.fname.trim();
        if (screenIn.lname != null) wsUsrLastName = screenIn.lname.trim();
        if (screenIn.usridin != null) wsUsrId = screenIn.usridin.trim();
        if (screenIn.passwd != null) wsUsrPwd = screenIn.passwd.trim();
        if (screenIn.utype != null) wsUsrType = screenIn.utype.trim();
    }

    // POPULATE-HEADER-INFO
    private void populateHeaderInfo() {
        LocalDate now = LocalDate.now(); LocalTime time = LocalTime.now();
        screenOut.title01 = COTTL01Y.CCDA_TITLE01;
        screenOut.title02 = COTTL01Y.CCDA_TITLE02;
        screenOut.trnname = WS_TRANID; screenOut.pgmname = WS_PGMNAME;
        screenOut.curdate = String.format("%02d/%02d/%02d",
                now.getMonthValue(), now.getDayOfMonth(), now.getYear() % 100);
        screenOut.curtime = time.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    // CLEAR-CURRENT-SCREEN
    private void clearCurrentScreen() { initializeAllFields(); sendUsraddScreen(); }

    // INITIALIZE-ALL-FIELDS
    private void initializeAllFields() {
        screenIn = new COUSR01.ScreenData();
        screenOut = new COUSR01.ScreenData();
        wsMessage = "";
    }
}
