package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of COMEN01C.cbl (308 lines COBOL)
 * ONLINE - Main Menu screen. 7 paragraphs translated 1:1.
 */
public class COMEN01C {
    private static final Logger LOG = LoggerFactory.getLogger(COMEN01C.class);
    private static final String WS_TRANID = "CM00";
    private static final String WS_PGMNAME = "COMEN01C";
    private static final String CCDA_TITLE01 = "CREDIT CARD DEMO APPLICATION";
    private static final String CCDA_TITLE02 = "MAIN MENU";

    // COPY COMEN02Y — menu options loaded from copybook, not hardcoded
    // The original COBOL uses: COPY COMEN02Y in WORKING-STORAGE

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
        int inquireProgram(String pgm); // 0=normal, other=not found
    }
    public static final class AID {
        public static final int ENTER=0, PF3=3;
    }

    public COMEN01C(COCOM01Y commarea, ScreenIO screenIO) {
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
        Map<String,String> f = screenIO.receiveMap("COMEN01", "COMEN1A");
        String optIn = f.getOrDefault("OPTIONI", "").trim().replace(' ', '0');
        try { wsOption = Integer.parseInt(optIn); } catch (NumberFormatException e) { wsOption = 0; }
        if (wsOption < 1 || wsOption > COMEN02Y.CDEMO_MENU_OPT_COUNT) {
            errFlgOn = true;
            wsMessage = "Please enter a valid option number...";
            sendMenuScreen(); return;
        }
        // Check user type restriction — COBOL: IF CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'
        //   AND CDEMO-USER-TYPE NOT = 'A' ...
        COMEN02Y.MenuOption selectedOpt = COMEN02Y.getOption(wsOption);
        String usrType = commarea.getCdemoUserType() != null ? commarea.getCdemoUserType() : "U";
        if (selectedOpt.usrType == 'A' && !"A".equalsIgnoreCase(usrType)) {
            errFlgOn = true;
            wsMessage = "No access - Admin Only option... ";
            sendMenuScreen(); return;
        }
        if (!errFlgOn) {
            String pgm = selectedOpt.pgmName.trim();
            // COBOL: EVALUATE TRUE
            if ("COPAUS0C".equals(pgm)) {
                // WHEN CDEMO-MENU-OPT-PGMNAME(WS-OPTION) = 'COPAUS0C'
                // EXEC CICS INQUIRE PROGRAM(...) NOHANDLE
                int resp = screenIO.inquireProgram(pgm);
                if (resp == 0) {
                    // DFHRESP(NORMAL) — program installed
                    commarea.setCdemoFromTranid(WS_TRANID);
                    commarea.setCdemoFromProgram(WS_PGMNAME);
                    commarea.setCdemoPgmContext(0);
                    screenIO.xctl(pgm, commarea); return;
                } else {
                    // Not installed — DFHRED color on error msg
                    wsMessage = "This option " + selectedOpt.optName.trim()
                              + " is not installed...";
                    sendMenuScreen(); return;
                }
            } else if (pgm.startsWith("DUMMY")) {
                // WHEN CDEMO-MENU-OPT-PGMNAME(WS-OPTION)(1:5) = 'DUMMY'
                // DFHGREEN color on message
                wsMessage = "This option " + selectedOpt.optName.trim()
                          + "is coming soon ...";
                sendMenuScreen(); return;
            } else {
                // WHEN OTHER — normal XCTL
                commarea.setCdemoFromTranid(WS_TRANID);
                commarea.setCdemoFromProgram(WS_PGMNAME);
                commarea.setCdemoPgmContext(0);
                screenIO.xctl(pgm, commarea); return;
            }
        }
    }

    // RETURN-TO-SIGNON-SCREEN
    private void returnToSignonScreen() {
        String toPgm = commarea.getCdemoToProgram();
        if (toPgm == null || toPgm.trim().isEmpty()) toPgm = "COSGN00C";
        screenIO.xctl(toPgm, commarea);
    }

    // SEND-MENU-SCREEN (COBOL lines 213-224)
    private void sendMenuScreen() {
        populateHeaderInfo();
        buildMenuOptions();
    }

    // RECEIVE-MENU-SCREEN
    private void receiveMenuScreen() {
        screenIO.receiveMap("COMEN01", "COMEN1A");
    }

    // POPULATE-HEADER-INFO
    private void populateHeaderInfo() {
        LocalDateTime now = LocalDateTime.now();
        screenData.put("TITLE01O", CCDA_TITLE01); screenData.put("TITLE02O", CCDA_TITLE02);
        screenData.put("TRNNAMEO", WS_TRANID); screenData.put("PGMNAMEO", WS_PGMNAME);
        screenData.put("CURDATEO", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        screenData.put("CURTIMEO", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        screenData.put("ERRMSGO", wsMessage);
    }

    private final Map<String,Object> screenData = new HashMap<>();

    /** BUILD-MENU-OPTIONS — populates menu option lines on screen from COMEN02Y copybook
     *  Original COBOL:
     *    PERFORM VARYING WS-IDX FROM 1 BY 1
     *      UNTIL WS-IDX > CDEMO-MENU-OPT-COUNT
     *      STRING CDEMO-MENU-OPT-NUM(WS-IDX) '. '
     *             CDEMO-MENU-OPT-NAME(WS-IDX)
     *             DELIMITED BY SIZE INTO WS-MENU-ITEMS(WS-IDX)
     *    END-PERFORM
     */
    private void buildMenuOptions() {
        for (int wsIdx = 1; wsIdx <= COMEN02Y.CDEMO_MENU_OPT_COUNT; wsIdx++) {
            COMEN02Y.MenuOption opt = COMEN02Y.getOption(wsIdx);
            String line = String.format("%02d", opt.optNum) + ". " + opt.optName.trim();
            screenData.put("OPTN" + String.format("%03d", wsIdx) + "O", line);
        }
        screenIO.sendMap("COMEN01", "COMEN1A", screenData);
    }
}
