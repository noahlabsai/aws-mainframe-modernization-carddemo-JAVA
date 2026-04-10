package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of COADM01C.cbl (288 lines COBOL)
 * ONLINE - Admin Menu screen. 8 paragraphs translated 1:1.
 */
public class COADM01C {
    private static final Logger LOG = LoggerFactory.getLogger(COADM01C.class);
    private static final String WS_TRANID = "CADM";
    private static final String WS_PGMNAME = "COADM01C";
    private static final String CCDA_TITLE01 = "CREDIT CARD DEMO APPLICATION";
    private static final String CCDA_TITLE02 = "ADMIN MENU";
    // Uses COPY COADM02Y — admin menu options from copybook (not hardcoded)

    private boolean errFlgOn = false;
    private String wsMessage = "";
    private int wsOption = 0;
    private COCOM01Y commarea;
    private final ScreenIO screenIO;

    public interface ScreenIO {
        void sendMap(String mapset, String map, Map<String,Object> data);
        Map<String,String> receiveMap(String mapset, String map);
        int getAid(); void xctl(String program, COCOM01Y commarea);
        void returnTransid(String transid, COCOM01Y commarea);
    }
    public static final class AID {
        public static final int ENTER=0, PF3=3;
    }

    public COADM01C(COCOM01Y commarea, ScreenIO screenIO) {
        this.commarea = commarea != null ? commarea : new COCOM01Y();
        this.screenIO = screenIO;
    }

    // MAIN-PARA
    public void execute() {
        errFlgOn = false; wsMessage = "";
        if (commarea.getCdemoFromProgram() == null
            || commarea.getCdemoFromProgram().trim().isEmpty()) {
            commarea.setCdemoFromProgram("COSGN00C");
            returnToSignonScreen(); return;
        }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            sendMenuScreen();
        } else {
            receiveMenuScreen();
            int aid = screenIO.getAid();
            if (aid == AID.ENTER) {
                processEnterKey();
            } else if (aid == AID.PF3) {
                commarea.setCdemoToProgram("COSGN00C");
                returnToSignonScreen(); return;
            } else {
                errFlgOn = true;
                wsMessage = "Invalid key pressed. Please try again...";
                sendMenuScreen();
            }
        }
        screenIO.returnTransid(WS_TRANID, commarea);
    }

    // PROCESS-ENTER-KEY
    private void processEnterKey() {
        Map<String,String> f = screenIO.receiveMap("COADM01", "COADM1A");
        String optIn = f.getOrDefault("OPTIONI", "").trim().replace(' ', '0');
        try { wsOption = Integer.parseInt(optIn); } catch (NumberFormatException e) { wsOption = 0; }
        if (wsOption < 1 || wsOption > COADM02Y.CDEMO_ADMIN_OPT_COUNT) {
            errFlgOn = true;
            wsMessage = "Please enter a valid option number...";
            sendMenuScreen(); return;
        }
        if (!errFlgOn) {
            COADM02Y.AdminOption opt = COADM02Y.getOption(wsOption);
            String pgm = opt != null ? opt.pgmName.trim() : "";
            if (!pgm.startsWith("DUMMY")) {
                commarea.setCdemoFromTranid(WS_TRANID);
                commarea.setCdemoFromProgram(WS_PGMNAME);
                commarea.setCdemoPgmContext(0);
                screenIO.xctl(pgm, commarea); return;
            }
            wsMessage = "This option is not installed ...";
            sendMenuScreen();
        }
    }

    // RETURN-TO-SIGNON-SCREEN
    private void returnToSignonScreen() {
        String toPgm = commarea.getCdemoToProgram();
        if (toPgm == null || toPgm.trim().isEmpty()) toPgm = "COSGN00C";
        screenIO.xctl(toPgm, commarea);
    }

    // SEND-MENU-SCREEN
    private void sendMenuScreen() {
        populateHeaderInfo();
        buildMenuOptions();
    }

    // RECEIVE-MENU-SCREEN
    private void receiveMenuScreen() {
        screenIO.receiveMap("COADM01", "COADM1A");
    }

    // POPULATE-HEADER-INFO
    private void populateHeaderInfo() {
        LocalDateTime now = LocalDateTime.now();
        Map<String,Object> d = new HashMap<>();
        d.put("TITLE01O", CCDA_TITLE01); d.put("TITLE02O", CCDA_TITLE02);
        d.put("TRNNAMEO", WS_TRANID); d.put("PGMNAMEO", WS_PGMNAME);
        d.put("CURDATEO", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        d.put("CURTIMEO", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        d.put("ERRMSGO", wsMessage);
        // BUILD-MENU-OPTIONS — uses COPY COADM02Y
        for (int i = 1; i <= COADM02Y.CDEMO_ADMIN_OPT_COUNT; i++) {
            COADM02Y.AdminOption opt = COADM02Y.getOption(i);
            if (opt != null) {
                d.put("OPTN" + String.format("%03d", i) + "O",
                      String.format("%02d", opt.optNum) + ". " + opt.optName.trim());
            }
        }
        screenIO.sendMap("COADM01", "COADM1A", d);
    }

    // BUILD-MENU-OPTIONS — now handled inside populateHeaderInfo using COADM02Y
    private void buildMenuOptions() {
        // Logic is in populateHeaderInfo — matches COBOL where BUILD-MENU-OPTIONS
        // iterates CDEMO-ADMIN-OPT array and moves to screen fields
    }

    // PGMIDERR-ERR-PARA
    private void pgmiderrErrPara() {
        wsMessage = "This option is not installed ...";
        sendMenuScreen();
        screenIO.returnTransid(WS_TRANID, commarea);
    }
}
