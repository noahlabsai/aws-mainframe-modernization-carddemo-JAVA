package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of COUSR03C.cbl (360 lines, 12 paragraphs)
 * ONLINE - User Delete screen (Admin function).
 */
public class COUSR03C {
    private static final Logger LOG = LoggerFactory.getLogger(COUSR03C.class);
    private static final String WS_PGMNAME = "COUSR03C";
    private static final String WS_TRANID = "CU03";

    public interface ScreenIO { void sendMap(String ms, String m, Map<String,Object> d); Map<String,String> receiveMap(String ms, String m); }
    public interface FileIO { Map<String,Object> read(String ds, String key); void delete(String ds, String key); int getResp(); }
    public interface TransferControl { void xctl(String pgm, COCOM01Y c); void returnTransid(String t, COCOM01Y c); }

    private final ScreenIO screenIO; private final FileIO fileIO; private final TransferControl xfer;
    private COCOM01Y commarea;
    private boolean errFlgOn; private String wsMessage = "";
    private String usrIdIn="", fnameI="", lnameI="", usrTypeI="";
    private Map<String,Object> secUserData = new HashMap<>();

    public COUSR03C(ScreenIO screenIO, FileIO fileIO, TransferControl xfer, COCOM01Y commarea) {
        this.screenIO = screenIO; this.fileIO = fileIO; this.xfer = xfer;
        this.commarea = commarea != null ? commarea : new COCOM01Y();
    }

    /** MAIN-PARA */
    public void execute() {
        errFlgOn = false; wsMessage = "";
        if (commarea.getEibcalen() == 0) { commarea.setCdemoToProgram("COSGN00C"); returnToPrevScreen(); return; }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            String sel = commarea.getCdemoCu03UsrSelected();
            if (sel != null && !sel.isBlank()) { usrIdIn = sel; processEnterKey(); }
            sendUsrdelScreen(); return;
        }
        receiveUsrdelScreen();
        String aid = commarea.getCcardAid() != null ? commarea.getCcardAid() : "ENTER";
        switch (aid) {
            case "ENTER": processEnterKey(); break;
            case "PFK03":
                String from = commarea.getCdemoFromProgram();
                commarea.setCdemoToProgram((from == null || from.isBlank()) ? "COADM01C" : from);
                returnToPrevScreen(); return;
            case "PFK04": clearCurrentScreen(); break;
            case "PFK05": deleteUserInfo(); break;
            case "PFK12": commarea.setCdemoToProgram("COADM01C"); returnToPrevScreen(); return;
            default: errFlgOn = true; wsMessage = "Invalid key pressed. Please try again..."; sendUsrdelScreen(); break;
        }
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** PROCESS-ENTER-KEY */
    private void processEnterKey() {
        if (usrIdIn == null || usrIdIn.isBlank()) {
            errFlgOn = true; wsMessage = "User ID can NOT be empty..."; sendUsrdelScreen(); return;
        }
        if (!errFlgOn) {
            fnameI = ""; lnameI = ""; usrTypeI = "";
            readUserSecFile();
            if (!errFlgOn) {
                fnameI = (String) secUserData.getOrDefault("SEC-USR-FNAME", "");
                lnameI = (String) secUserData.getOrDefault("SEC-USR-LNAME", "");
                usrTypeI = (String) secUserData.getOrDefault("SEC-USR-TYPE", "");
                sendUsrdelScreen();
            }
        }
    }

    /** DELETE-USER-INFO */
    private void deleteUserInfo() {
        if (usrIdIn == null || usrIdIn.isBlank()) {
            errFlgOn = true; wsMessage = "User ID can NOT be empty..."; sendUsrdelScreen(); return;
        }
        if (!errFlgOn) {
            readUserSecFile();
            if (!errFlgOn) deleteUserSecFile();
        }
    }

    /** RETURN-TO-PREV-SCREEN */
    private void returnToPrevScreen() {
        if (commarea.getCdemoToProgram() == null || commarea.getCdemoToProgram().isBlank()) commarea.setCdemoToProgram("COSGN00C");
        commarea.setCdemoFromTranid(WS_TRANID); commarea.setCdemoFromProgram(WS_PGMNAME); commarea.setCdemoPgmContext(0);
        xfer.xctl(commarea.getCdemoToProgram(), commarea);
    }

    /** SEND-USRDEL-SCREEN */
    private void sendUsrdelScreen() {
        populateHeaderInfo();
        Map<String,Object> d = new HashMap<>(headerData);
        d.put("ERRMSG", wsMessage); d.put("USRIDIN", usrIdIn); d.put("FNAME", fnameI);
        d.put("LNAME", lnameI); d.put("USRTYPE", usrTypeI);
        screenIO.sendMap("COUSR03", "COUSR3A", d);
    }

    /** RECEIVE-USRDEL-SCREEN */
    private void receiveUsrdelScreen() {
        Map<String,String> r = screenIO.receiveMap("COUSR03", "COUSR3A");
        usrIdIn = r.getOrDefault("USRIDIN","").trim(); fnameI = r.getOrDefault("FNAME","").trim();
        lnameI = r.getOrDefault("LNAME","").trim(); usrTypeI = r.getOrDefault("USRTYPE","").trim();
    }

    private final Map<String,Object> headerData = new HashMap<>();
    /** POPULATE-HEADER-INFO */
    private void populateHeaderInfo() {
        LocalDateTime now = LocalDateTime.now();
        headerData.put("TITLE01", COTTL01Y.CCDA_TITLE01); headerData.put("TITLE02", COTTL01Y.CCDA_TITLE02);
        headerData.put("TRNNAME", WS_TRANID); headerData.put("PGMNAME", WS_PGMNAME);
        headerData.put("CURDATE", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        headerData.put("CURTIME", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /** READ-USER-SEC-FILE */
    private void readUserSecFile() {
        secUserData = fileIO.read("USRSEC", usrIdIn.trim());
        int resp = fileIO.getResp();
        if (resp == 0) { wsMessage = "Press PF5 key to delete this user ..."; }
        else if (resp == 13) { errFlgOn = true; wsMessage = "User ID NOT found..."; }
        else { errFlgOn = true; wsMessage = "Unable to lookup User..."; }
    }

    /** DELETE-USER-SEC-FILE */
    private void deleteUserSecFile() {
        fileIO.delete("USRSEC", usrIdIn.trim());
        int resp = fileIO.getResp();
        if (resp == 0) { initializeAllFields(); wsMessage = "User " + usrIdIn.trim() + " has been deleted ..."; sendUsrdelScreen(); }
        else if (resp == 13) { errFlgOn = true; wsMessage = "User ID NOT found..."; sendUsrdelScreen(); }
        else { errFlgOn = true; wsMessage = "Unable to Update User..."; sendUsrdelScreen(); }
    }

    /** CLEAR-CURRENT-SCREEN */
    private void clearCurrentScreen() { initializeAllFields(); sendUsrdelScreen(); }

    /** INITIALIZE-ALL-FIELDS */
    private void initializeAllFields() {
        usrIdIn = ""; fnameI = ""; lnameI = ""; usrTypeI = ""; wsMessage = "";
    }
}
