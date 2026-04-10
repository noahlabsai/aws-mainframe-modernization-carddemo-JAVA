package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of COUSR02C.cbl (415 lines, 12 paragraphs)
 * ONLINE - User Update screen (Admin function).
 */
public class COUSR02C {
    private static final Logger LOG = LoggerFactory.getLogger(COUSR02C.class);
    private static final String WS_PGMNAME = "COUSR02C";
    private static final String WS_TRANID = "CU02";

    public interface ScreenIO { void sendMap(String ms, String m, Map<String,Object> d); Map<String,String> receiveMap(String ms, String m); }
    public interface FileIO { Map<String,Object> read(String ds, String key); void rewrite(String ds, Map<String,Object> rec); int getResp(); }
    public interface TransferControl { void xctl(String pgm, COCOM01Y c); void returnTransid(String t, COCOM01Y c); }

    private final ScreenIO screenIO; private final FileIO fileIO; private final TransferControl xfer;
    private COCOM01Y commarea;
    private boolean errFlgOn, usrModified; private String wsMessage = "";
    private String usrIdIn="", fnameI="", lnameI="", passwdI="", usrTypeI="";
    private Map<String,Object> secUserData = new HashMap<>();

    public COUSR02C(ScreenIO screenIO, FileIO fileIO, TransferControl xfer, COCOM01Y commarea) {
        this.screenIO = screenIO; this.fileIO = fileIO; this.xfer = xfer;
        this.commarea = commarea != null ? commarea : new COCOM01Y();
    }

    /** MAIN-PARA */
    public void execute() {
        errFlgOn = false; usrModified = false; wsMessage = "";
        if (commarea.getEibcalen() == 0) { commarea.setCdemoToProgram("COSGN00C"); returnToPrevScreen(); return; }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            String sel = commarea.getCdemoCu02UsrSelected();
            if (sel != null && !sel.isBlank()) { usrIdIn = sel; processEnterKey(); }
            sendUsrupdScreen(); return;
        }
        receiveUsrupdScreen();
        String aid = commarea.getCcardAid() != null ? commarea.getCcardAid() : "ENTER";
        switch (aid) {
            case "ENTER": processEnterKey(); break;
            case "PFK03": updateUserInfo();
                String from = commarea.getCdemoFromProgram();
                commarea.setCdemoToProgram((from == null || from.isBlank()) ? "COADM01C" : from);
                returnToPrevScreen(); return;
            case "PFK04": clearCurrentScreen(); break;
            case "PFK05": updateUserInfo(); break;
            case "PFK12": commarea.setCdemoToProgram("COADM01C"); returnToPrevScreen(); return;
            default: errFlgOn = true; wsMessage = "Invalid key pressed. Please try again..."; sendUsrupdScreen(); break;
        }
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** PROCESS-ENTER-KEY */
    private void processEnterKey() {
        if (usrIdIn == null || usrIdIn.isBlank()) {
            errFlgOn = true; wsMessage = "User ID can NOT be empty..."; sendUsrupdScreen(); return;
        }
        if (!errFlgOn) {
            fnameI = ""; lnameI = ""; passwdI = ""; usrTypeI = "";
            readUserSecFile();
            if (!errFlgOn) {
                fnameI = (String) secUserData.getOrDefault("SEC-USR-FNAME", "");
                lnameI = (String) secUserData.getOrDefault("SEC-USR-LNAME", "");
                passwdI = (String) secUserData.getOrDefault("SEC-USR-PWD", "");
                usrTypeI = (String) secUserData.getOrDefault("SEC-USR-TYPE", "");
                sendUsrupdScreen();
            }
        }
    }

    /** UPDATE-USER-INFO */
    private void updateUserInfo() {
        if (usrIdIn == null || usrIdIn.isBlank()) { errFlgOn = true; wsMessage = "User ID can NOT be empty..."; sendUsrupdScreen(); return; }
        if (fnameI == null || fnameI.isBlank()) { errFlgOn = true; wsMessage = "First Name can NOT be empty..."; sendUsrupdScreen(); return; }
        if (lnameI == null || lnameI.isBlank()) { errFlgOn = true; wsMessage = "Last Name can NOT be empty..."; sendUsrupdScreen(); return; }
        if (passwdI == null || passwdI.isBlank()) { errFlgOn = true; wsMessage = "Password can NOT be empty..."; sendUsrupdScreen(); return; }
        if (usrTypeI == null || usrTypeI.isBlank()) { errFlgOn = true; wsMessage = "User Type can NOT be empty..."; sendUsrupdScreen(); return; }
        if (!errFlgOn) {
            readUserSecFile();
            if (!errFlgOn) {
                usrModified = false;
                if (!fnameI.equals(secUserData.get("SEC-USR-FNAME"))) { secUserData.put("SEC-USR-FNAME", fnameI); usrModified = true; }
                if (!lnameI.equals(secUserData.get("SEC-USR-LNAME"))) { secUserData.put("SEC-USR-LNAME", lnameI); usrModified = true; }
                if (!passwdI.equals(secUserData.get("SEC-USR-PWD"))) { secUserData.put("SEC-USR-PWD", passwdI); usrModified = true; }
                if (!usrTypeI.equals(secUserData.get("SEC-USR-TYPE"))) { secUserData.put("SEC-USR-TYPE", usrTypeI); usrModified = true; }
                if (usrModified) { updateUserSecFile(); }
                else { wsMessage = "Please modify to update ..."; sendUsrupdScreen(); }
            }
        }
    }

    /** RETURN-TO-PREV-SCREEN */
    private void returnToPrevScreen() {
        if (commarea.getCdemoToProgram() == null || commarea.getCdemoToProgram().isBlank()) commarea.setCdemoToProgram("COSGN00C");
        commarea.setCdemoFromTranid(WS_TRANID); commarea.setCdemoFromProgram(WS_PGMNAME); commarea.setCdemoPgmContext(0);
        xfer.xctl(commarea.getCdemoToProgram(), commarea);
    }

    /** SEND-USRUPD-SCREEN */
    private void sendUsrupdScreen() {
        populateHeaderInfo();
        Map<String,Object> d = new HashMap<>(headerData);
        d.put("ERRMSG", wsMessage); d.put("USRIDIN", usrIdIn); d.put("FNAME", fnameI);
        d.put("LNAME", lnameI); d.put("PASSWD", passwdI); d.put("USRTYPE", usrTypeI);
        screenIO.sendMap("COUSR02", "COUSR2A", d);
    }

    /** RECEIVE-USRUPD-SCREEN */
    private void receiveUsrupdScreen() {
        Map<String,String> r = screenIO.receiveMap("COUSR02", "COUSR2A");
        usrIdIn = r.getOrDefault("USRIDIN","").trim(); fnameI = r.getOrDefault("FNAME","").trim();
        lnameI = r.getOrDefault("LNAME","").trim(); passwdI = r.getOrDefault("PASSWD","").trim();
        usrTypeI = r.getOrDefault("USRTYPE","").trim();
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
        if (resp == 0) { wsMessage = "Press PF5 key to save your updates ..."; }
        else if (resp == 13) { errFlgOn = true; wsMessage = "User ID NOT found..."; }
        else { errFlgOn = true; wsMessage = "Unable to lookup User..."; }
    }

    /** UPDATE-USER-SEC-FILE */
    private void updateUserSecFile() {
        fileIO.rewrite("USRSEC", secUserData);
        int resp = fileIO.getResp();
        if (resp == 0) { wsMessage = "User " + usrIdIn.trim() + " has been updated ..."; sendUsrupdScreen(); }
        else if (resp == 13) { errFlgOn = true; wsMessage = "User ID NOT found..."; sendUsrupdScreen(); }
        else { errFlgOn = true; wsMessage = "Unable to Update User..."; sendUsrupdScreen(); }
    }

    /** CLEAR-CURRENT-SCREEN */
    private void clearCurrentScreen() { initializeAllFields(); sendUsrupdScreen(); }

    /** INITIALIZE-ALL-FIELDS */
    private void initializeAllFields() {
        usrIdIn = ""; fnameI = ""; lnameI = ""; passwdI = ""; usrTypeI = ""; wsMessage = "";
    }
}
