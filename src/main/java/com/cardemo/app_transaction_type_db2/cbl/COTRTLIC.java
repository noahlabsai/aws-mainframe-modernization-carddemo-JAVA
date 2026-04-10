package com.cardemo.app_transaction_type_db2.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of COTRTLIC.cbl (2098 lines, 48 paragraphs).
 * CICS/DB2/BMS — List Transaction Types for updates and deletes.
 */
public class COTRTLIC {
    private static final Logger LOG = LoggerFactory.getLogger(COTRTLIC.class);
    private static final String LIT_THISPGM = "COTRTLIC";
    private static final String LIT_THISTRANID = "CTLI";
    private static final String LIT_THISMAPSET = "COTRTLI";
    private static final String LIT_THISMAP = "CTRTLIA";
    private static final String LIT_ADMINPGM = "COADM01C";
    private static final String LIT_ADMINTRANID = "CA00";
    private static final String LIT_ADDTPGM = "COTRTUPC";
    private static final String LIT_ADDTTRANID = "CTTU";
    private static final int WS_MAX_SCREEN_LINES = 7;
    private static final String LIT_ALPHANUM =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private int wsRespCd, wsReasCd;
    private String wsTransId = "";
    private boolean inputOk = true;
    private char wsEditTypeFlag = ' ', wsEditDescFlag = ' ';
    private boolean flgTypefilterChanged, flgDescfilterChanged;
    private boolean flgDeletedYes, flgUpdateCompleted;
    private boolean flgRowSelectionChanged, flgBadActionsSelected;
    private char wsArrayDescriptionFlg = ' ';
    private boolean changesHaveOccurred, flgProtectSelectRows;
    private String wsEditVariableName = "", wsEditAlphanumOnly = "";
    private int wsEditAlphanumLength;
    private char wsEditAlphanumFlags = ' ';
    private int wsRecordsCount;
    private String[] wsRowTrCodeIn = new String[WS_MAX_SCREEN_LINES];
    private String[] wsRowTrDescIn = new String[WS_MAX_SCREEN_LINES];
    private char[] wsEditSelect = new char[WS_MAX_SCREEN_LINES];
    private boolean[] wsRowSelectError = new boolean[WS_MAX_SCREEN_LINES];
    private int wsI, wsISelected;
    private int wsActionsRequested, wsDeletesRequested, wsUpdatesRequested;
    private int wsNoActionsSelected, wsValidActionsSelected;
    private String wsLongMsg = "", wsInfoMsg = "", wsReturnMsg = "";
    private boolean pfkValid;
    private String wsStartKey = "", wsTypeCdFilter = "", wsTypeDescFilter = "";
    private String wsInTypeCd = "", wsInTypeDesc = "";
    private int wsRowNumber;
    private boolean readLoopExit;
    private String wsCaTypeCd = "", wsCaTypeDesc = "";
    private String[] wsCaRowTrCodeOut = new String[WS_MAX_SCREEN_LINES];
    private String[] wsCaRowTrDescOut = new String[WS_MAX_SCREEN_LINES];
    private int wsCaRowSelected;
    private String wsCaLastTrCode = "", wsCaFirstTrCode = "";
    private int wsCaScreenNum;
    private boolean caLastPageShown, caNextPageExists;
    private boolean caDeleteRequested, caUpdateRequested;
    private boolean wsDb2Error;
    private String wsDb2CurrentAction = "";
    private int wsDispSqlcode;
    private Map<String, Object> screenOut;

    public interface ScreenIO {
        void sendMap(String mapset, String map, Map<String, Object> data);
        Map<String, String> receiveMap(String mapset, String map);
        int getAid();
        void xctl(String program, Object commarea);
        void syncpoint();
        void returnTransid(String transid, Object commarea);
        void sendText(String text);
    }
    public interface Db2IO {
        void openForwardCursor(String startKey, char typeFlag, String typeCdFilter,
                               char descFlag, String descFilter);
        void openBackwardCursor(String startKey, char typeFlag, String typeCdFilter,
                                char descFlag, String descFilter);
        String[] fetchForward();
        String[] fetchBackward();
        void closeForwardCursor();
        void closeBackwardCursor();
        int getLastSqlcode();
        String getSqlErrorMsg();
        int countFiltered(char typeFlag, String typeCdFilter,
                          char descFlag, String descFilter);
        void updateTranType(String trType, String trDesc);
        void deleteTranType(String trType);
    }

    private final ScreenIO screenIO;
    private final Db2IO db2IO;
    private final COCOM01Y commarea;

    public COTRTLIC(ScreenIO sio, Db2IO db2, COCOM01Y comm) {
        this.screenIO = Objects.requireNonNull(sio);
        this.db2IO = Objects.requireNonNull(db2);
        this.commarea = comm != null ? comm : new COCOM01Y();
        initCaRows();
    }

    private void initCaRows() {
        wsCaRowTrCodeOut = new String[WS_MAX_SCREEN_LINES];
        wsCaRowTrDescOut = new String[WS_MAX_SCREEN_LINES];
        Arrays.fill(wsCaRowTrCodeOut, "");
        Arrays.fill(wsCaRowTrDescOut, "");
    }

    // 0000-MAIN
    public void execute() {
        screenOut = null; wsDb2Error = false;
        wsReturnMsg = ""; wsInfoMsg = ""; inputOk = true;
        flgDeletedYes = false; flgUpdateCompleted = false;
        flgTypefilterChanged = false; flgDescfilterChanged = false;
        flgRowSelectionChanged = false; flgBadActionsSelected = false;
        flgProtectSelectRows = false; changesHaveOccurred = false;
        Arrays.fill(wsEditSelect, '\0');
        Arrays.fill(wsRowSelectError, false);
        wsActionsRequested = 0; wsDeletesRequested = 0;
        wsUpdatesRequested = 0; wsNoActionsSelected = 0;
        wsValidActionsSelected = 0; wsTransId = LIT_THISTRANID;

        int eibcalen = commarea.getEibcalen();
        if (eibcalen == 0) {
            commarea.setCdemoFromTranid(LIT_THISTRANID);
            commarea.setCdemoFromProgram(LIT_THISPGM);
            commarea.setCdemoUsrtyp("ADMIN");
            commarea.setCdemoPgmContext(0);
            commarea.setCdemoLastMap(LIT_THISMAP);
            commarea.setCdemoLastMapset(LIT_THISMAPSET);
            wsCaScreenNum = 1; caLastPageShown = false;
            wsCaTypeCd = ""; wsCaTypeDesc = ""; initCaRows();
        }
        storePfKey();
        boolean fromMenu = (commarea.getCdemoPgmContext() == 0
                && !LIT_THISPGM.equals(commarea.getCdemoFromProgram()));
        boolean returnFromAdd = (commarea.getCcardAidPfkey() == 3
                && LIT_ADDTTRANID.equals(commarea.getCdemoFromTranid()));
        if (fromMenu || returnFromAdd) {
            wsCaTypeCd = ""; wsCaTypeDesc = ""; initCaRows();
            commarea.setCdemoPgmContext(0); commarea.setCcardAidPfkey(0);
            commarea.setCdemoLastMap(LIT_THISMAP);
            wsCaScreenNum = 1; caLastPageShown = false;
        }
        if (eibcalen > 0 && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            receiveMap1000();
        }
        int aid = commarea.getCcardAidPfkey();
        pfkValid = (aid == 0 || aid == 2 || aid == 3 || aid == 7 || aid == 8
                || (aid == 10 && (caDeleteRequested || caUpdateRequested)));
        if (!pfkValid) { commarea.setCcardAidPfkey(0); aid = 0; }
        if (aid == 3) { handlePf3Exit(); return; }
        if (aid == 2 && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            handlePf2Add(); return;
        }
        if (aid != 8) { caLastPageShown = false; }
        if (aid == 10) {
            if ((caDeleteRequested || caUpdateRequested)
                    && !flgTypefilterChanged && !flgDescfilterChanged
                    && !flgRowSelectionChanged) { /* keep F10 */ }
            else { aid = 0; commarea.setCcardAidPfkey(0); }
        }
        primingQuery9998();
        if (wsDb2Error) { sendLongText(); commonReturn(); return; }
        mainEvaluate(aid);
    }

    private void mainEvaluate(int aid) {
        if (!inputOk) {
            commarea.setCcardErrorMsg(wsReturnMsg); setThisProgContext();
            wsStartKey = wsCaFirstTrCode;
            if (wsEditTypeFlag != '0' && wsEditDescFlag != '0') readForward8000();
            sendMap2000(); commonReturn();
        } else if (aid == 7 && wsCaScreenNum <= 1) {
            wsStartKey = wsCaFirstTrCode;
            readForward8000(); sendMap2000(); commonReturn();
        } else if (aid == 8 && caNextPageExists) {
            wsStartKey = wsCaLastTrCode; wsCaScreenNum++;
            readForward8000(); Arrays.fill(wsEditSelect, '\0');
            sendMap2000(); commonReturn();
        } else if (aid == 7 && wsCaScreenNum > 1) {
            wsStartKey = wsCaFirstTrCode; wsCaScreenNum--;
            readBackwards8100(); Arrays.fill(wsEditSelect, '\0');
            sendMap2000(); commonReturn();
        } else if (aid == 0 && wsDeletesRequested > 0
                && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            wsStartKey = wsCaFirstTrCode;
            if (wsEditTypeFlag != '0' && wsEditDescFlag != '0') readForward8000();
            sendMap2000(); commonReturn();
        } else if (aid == 10 && wsDeletesRequested > 0
                && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            deleteRecord9300();
            if (!caDeleteRequested) flgDeletedYes = true;
            wsStartKey = wsCaFirstTrCode; readForward8000(); sendMap2000();
            if (flgDeletedYes) {
                commarea.setCdemoPgmContext(0);
                wsCaScreenNum = 1; caLastPageShown = false; initCaRows();
            }
            commonReturn();
        } else if (aid == 0 && wsUpdatesRequested > 0
                && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            wsStartKey = wsCaFirstTrCode;
            if (wsEditTypeFlag != '0' && wsEditDescFlag != '0') readForward8000();
            sendMap2000(); commonReturn();
        } else if (aid == 10 && wsUpdatesRequested > 0
                && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            updateRecord9200();
            if (!caUpdateRequested) flgUpdateCompleted = true;
            wsStartKey = wsCaFirstTrCode;
            readForward8000(); sendMap2000(); commonReturn();
        } else {
            wsStartKey = wsCaFirstTrCode;
            readForward8000(); sendMap2000(); commonReturn();
        }
    }

    private void commonReturn() {
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
        screenIO.returnTransid(LIT_THISTRANID, commarea);
    }

    // 1000-RECEIVE-MAP
    private void receiveMap1000() { receiveScreen1100(); editInputs1200(); }

    // 1100-RECEIVE-SCREEN
    private void receiveScreen1100() {
        Map<String, String> mapIn = screenIO.receiveMap(LIT_THISMAPSET, LIT_THISMAP);
        wsInTypeCd = mapIn.getOrDefault("TRTYPE", "");
        wsInTypeDesc = mapIn.getOrDefault("TRDESC", "");
        for (int i = 0; i < WS_MAX_SCREEN_LINES; i++) {
            String sel = mapIn.getOrDefault("TRTSEL" + (i + 1), "");
            wsEditSelect[i] = sel.isEmpty() ? '\0' : sel.charAt(0);
            wsRowTrCodeIn[i] = mapIn.getOrDefault("TRTTYP" + (i + 1), "");
            String desc = mapIn.getOrDefault("TRTYPD" + (i + 1), "");
            wsRowTrDescIn[i] = ("*".equals(desc.trim()) || desc.isBlank()) ? "" : desc.trim();
        }
    }

    // 1200-EDIT-INPUTS
    private void editInputs1200() {
        inputOk = true; flgProtectSelectRows = false;
        editArray1210(); editDesc1230(); editTypeCd1220(); crossEdits1290();
    }

    // 1210-EDIT-ARRAY
    private void editArray1210() {
        wsActionsRequested = 0; wsNoActionsSelected = 0;
        wsDeletesRequested = 0; wsUpdatesRequested = 0; wsValidActionsSelected = 0;
        if (flgTypefilterChanged || flgDescfilterChanged) {
            Arrays.fill(wsEditSelect, '\0'); return;
        }
        for (int i = 0; i < WS_MAX_SCREEN_LINES; i++) {
            char s = wsEditSelect[i];
            if (s == '\0' || s == ' ') wsNoActionsSelected++;
            else if (Character.toUpperCase(s) == 'D') wsDeletesRequested++;
            else if (Character.toUpperCase(s) == 'U') wsUpdatesRequested++;
        }
        wsActionsRequested = WS_MAX_SCREEN_LINES - wsNoActionsSelected;
        wsValidActionsSelected = wsDeletesRequested + wsUpdatesRequested;
        wsISelected = 0; flgBadActionsSelected = false;
        for (int i = WS_MAX_SCREEN_LINES - 1; i >= 0; i--) {
            char s = Character.toUpperCase(wsEditSelect[i]);
            if (s == 'D' || s == 'U') {
                wsISelected = i + 1;
                if (wsActionsRequested > 1) {
                    wsRowSelectError[i] = true; flgBadActionsSelected = true;
                }
                if (s == 'U') { wsI = i; editArrayDesc1211(); }
            } else if (s != '\0' && s != ' ') {
                inputOk = false; wsRowSelectError[i] = true;
                flgBadActionsSelected = true;
                wsReturnMsg = "Action code selected is invalid";
            }
        }
        flgRowSelectionChanged = (wsISelected != wsCaRowSelected);
        wsCaRowSelected = wsISelected;
        if (wsActionsRequested > 1) {
            inputOk = false; wsReturnMsg = "Please select only 1 action";
        }
    }

    // 1211-EDIT-ARRAY-DESC
    private void editArrayDesc1211() {
        changesHaveOccurred = false;
        String inDesc = wsRowTrDescIn[wsI] != null ? wsRowTrDescIn[wsI].trim().toUpperCase() : "";
        String caDesc = wsCaRowTrDescOut[wsI] != null ? wsCaRowTrDescOut[wsI].trim().toUpperCase() : "";
        if (inDesc.equals(caDesc)) {
            wsReturnMsg = "No change detected with respect to database values."; return;
        }
        changesHaveOccurred = true; wsArrayDescriptionFlg = '0';
        wsEditVariableName = "Transaction Desc";
        wsEditAlphanumOnly = wsRowTrDescIn[wsI] != null ? wsRowTrDescIn[wsI] : "";
        wsEditAlphanumLength = 50; editAlphanumReqd1240();
        wsArrayDescriptionFlg = wsEditAlphanumFlags;
    }

    // 1220-EDIT-TYPECD
    private void editTypeCd1220() {
        wsEditTypeFlag = ' ';
        if (wsInTypeCd == null || wsInTypeCd.isBlank() || "00".equals(wsInTypeCd)) {
            wsEditTypeFlag = ' '; wsTypeCdFilter = "00";
        } else if (!wsInTypeCd.matches("\\d{1,2}")) {
            inputOk = false; wsEditTypeFlag = '0'; flgProtectSelectRows = true;
            wsReturnMsg = "TYPE CODE FILTER,IF SUPPLIED MUST BE A 2 DIGIT NUMBER";
        } else { wsTypeCdFilter = wsInTypeCd; wsEditTypeFlag = '1'; }
        if (wsInTypeCd != null && wsInTypeCd.equals(wsCaTypeCd)) {
            flgTypefilterChanged = false;
        } else if (wsEditTypeFlag == ' '
                && (wsCaTypeCd == null || wsCaTypeCd.isBlank() || "00".equals(wsCaTypeCd))) {
            flgTypefilterChanged = false;
        } else {
            wsCaFirstTrCode = ""; wsCaLastTrCode = ""; wsCaScreenNum = 0;
            if (wsInTypeCd != null) wsCaTypeCd = wsInTypeCd;
            flgTypefilterChanged = true;
        }
    }

    // 1230-EDIT-DESC
    private void editDesc1230() {
        wsEditDescFlag = ' ';
        if (wsInTypeDesc == null || wsInTypeDesc.isBlank()) { wsEditDescFlag = ' '; }
        else { wsEditDescFlag = '1'; wsTypeDescFilter = "%" + wsInTypeDesc.trim() + "%"; }
        if (wsInTypeDesc != null && wsInTypeDesc.equals(wsCaTypeDesc)) {
            flgDescfilterChanged = false;
        } else if (wsEditDescFlag == ' '
                && (wsCaTypeDesc == null || wsCaTypeDesc.isBlank())) {
            flgDescfilterChanged = false;
        } else {
            wsCaFirstTrCode = ""; wsCaLastTrCode = ""; wsCaScreenNum = 0;
            if (wsInTypeDesc != null) wsCaTypeDesc = wsInTypeDesc;
            flgDescfilterChanged = true;
        }
    }

    // 1240-EDIT-ALPHANUM-REQD
    private void editAlphanumReqd1240() {
        wsEditAlphanumFlags = '0';
        String val = wsEditAlphanumOnly != null ? wsEditAlphanumOnly : "";
        String trimmed = val.length() > wsEditAlphanumLength
                ? val.substring(0, wsEditAlphanumLength).trim() : val.trim();
        if (trimmed.isEmpty()) {
            inputOk = false; wsEditAlphanumFlags = 'B';
            if (wsReturnMsg.isBlank()) wsReturnMsg = wsEditVariableName.trim() + " must be supplied.";
            return;
        }
        for (char c : trimmed.toCharArray()) {
            if (LIT_ALPHANUM.indexOf(c) < 0 && c != ' ') {
                inputOk = false; wsEditAlphanumFlags = '0';
                if (wsReturnMsg.isBlank())
                    wsReturnMsg = wsEditVariableName.trim() + " can have numbers or alphabets only.";
                return;
            }
        }
        wsEditAlphanumFlags = '\0';
    }

    // 1290-CROSS-EDITS
    private void crossEdits1290() {
        if (wsEditTypeFlag != '1' && wsEditDescFlag != '1') return;
        checkFilters9100();
        if (wsRecordsCount == 0) {
            inputOk = false;
            if (wsEditTypeFlag == '1') wsEditTypeFlag = '0';
            if (wsEditDescFlag == '1') wsEditDescFlag = '0';
            flgProtectSelectRows = true;
            wsReturnMsg = "No Records found for these filter conditions";
        }
    }

    // 2000-SEND-MAP
    private void sendMap2000() {
        screenOut = new LinkedHashMap<>();
        screenInit2100(); setupArrayAttribs2200(); screenArrayInit2300();
        setupScreenAttrs2400(); setupMessage2500(); sendScreen2600();
    }

    // 2100-SCREEN-INIT
    private void screenInit2100() {
        LocalDateTime now = LocalDateTime.now();
        screenOut.put("TITLE01", COTTL01Y.CCDA_TITLE01);
        screenOut.put("TITLE02", COTTL01Y.CCDA_TITLE02);
        screenOut.put("TRNNAME", LIT_THISTRANID);
        screenOut.put("PGMNAME", LIT_THISPGM);
        screenOut.put("CURDATE", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        screenOut.put("CURTIME", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        screenOut.put("PAGENO", wsCaScreenNum);
        wsInfoMsg = "";
    }

    // 2200-SETUP-ARRAY-ATTRIBS
    private void setupArrayAttribs2200() {
        for (int i = WS_MAX_SCREEN_LINES - 1; i >= 0; i--) {
            screenOut.put("TRTYPDA" + (i + 1), "PROT");
            boolean rowEmpty = wsCaRowTrCodeOut[i] == null || wsCaRowTrCodeOut[i].isEmpty();
            if (rowEmpty || flgProtectSelectRows) {
                screenOut.put("TRTSELA" + (i + 1), "PROT");
            } else {
                if (wsRowSelectError[i]) {
                    screenOut.put("TRTSELC" + (i + 1), "RED");
                    screenOut.put("CURSOR", "TRTSEL" + (i + 1));
                }
                char sel = Character.toUpperCase(wsEditSelect[i]);
                boolean onlyOneValid = wsValidActionsSelected == 1;
                if (sel == 'D' && onlyOneValid && !flgBadActionsSelected) {
                    screenOut.put("TRTTYPC" + (i + 1), "NEUTRAL");
                    screenOut.put("TRTYPDC" + (i + 1), "NEUTRAL");
                    screenOut.put("CURSOR", "TRTSEL" + (i + 1));
                }
                if (sel == 'U' && onlyOneValid && !flgBadActionsSelected) {
                    screenOut.put("TRTTYPC" + (i + 1), "NEUTRAL");
                    if (flgUpdateCompleted) {
                        screenOut.put("CURSOR", "TRTSEL" + (i + 1));
                        screenOut.put("TRTYPDC" + (i + 1), "NEUTRAL");
                    } else {
                        screenOut.put("CURSOR", "TRTYPD" + (i + 1));
                        screenOut.put("TRTYPDA" + (i + 1), "FSET");
                        if (wsArrayDescriptionFlg != '\0' && wsArrayDescriptionFlg != ' ')
                            screenOut.put("TRTYPDC" + (i + 1), "RED");
                    }
                }
                screenOut.put("TRTSELA" + (i + 1), "FSET");
            }
        }
    }

    // 2300-SCREEN-ARRAY-INIT
    private void screenArrayInit2300() {
        for (int i = 0; i < WS_MAX_SCREEN_LINES; i++) {
            boolean rowEmpty = wsCaRowTrCodeOut[i] == null || wsCaRowTrCodeOut[i].isEmpty();
            if (rowEmpty) continue;
            char sel = Character.toUpperCase(wsEditSelect[i]);
            boolean onlyOneValid = wsValidActionsSelected == 1;
            if (sel == 'D' && onlyOneValid && !flgBadActionsSelected) {
                if (flgDeletedYes) wsEditSelect[i] = '\0';
                else caDeleteRequested = true;
            }
            screenOut.put("TRTTYPO" + (i + 1), wsCaRowTrCodeOut[i]);
            if (sel == 'U' && onlyOneValid && !flgBadActionsSelected) {
                if (flgUpdateCompleted) wsEditSelect[i] = '\0';
                else caUpdateRequested = true;
                if (changesHaveOccurred) {
                    if (wsArrayDescriptionFlg == 'B') screenOut.put("TRTYPDO" + (i + 1), "*");
                    else screenOut.put("TRTYPDO" + (i + 1), wsRowTrDescIn[i]);
                } else screenOut.put("TRTYPDO" + (i + 1), wsCaRowTrDescOut[i]);
            } else screenOut.put("TRTYPDO" + (i + 1), wsCaRowTrDescOut[i]);
            screenOut.put("TRTSELO" + (i + 1), String.valueOf(wsEditSelect[i]));
        }
    }

    // 2400-SETUP-SCREEN-ATTRS
    private void setupScreenAttrs2400() {
        int eibcalen = commarea.getEibcalen();
        boolean fromAdmin = commarea.getCdemoPgmContext() == 0
                && LIT_ADMINPGM.equals(commarea.getCdemoFromProgram());
        if (eibcalen > 0 && !fromAdmin) {
            if (wsActionsRequested > 0) {
                screenOut.put("TRTYPEO", wsInTypeCd);
                screenOut.put("TRTYPEA", "ASF"); screenOut.put("TRTYPEC", "BLUE");
            } else if (wsEditTypeFlag == '1' || wsEditTypeFlag == '0') {
                screenOut.put("TRTYPEO", wsInTypeCd); screenOut.put("TRTYPEA", "FSET");
            } else { screenOut.put("TRTYPEO", ""); screenOut.put("TRTYPEA", "FSET"); }
            if (wsActionsRequested > 0) {
                screenOut.put("TRDESCO", wsInTypeDesc);
                screenOut.put("TRDESCA", "ASF"); screenOut.put("TRDESCC", "BLUE");
            } else if (wsEditDescFlag == '1' || wsEditDescFlag == '0') {
                screenOut.put("TRDESCO", wsInTypeDesc); screenOut.put("TRDESCA", "FSET");
            } else { screenOut.put("TRDESCA", "FSET"); }
        }
        if (wsEditTypeFlag == '0') {
            screenOut.put("TRTYPEC", "RED"); screenOut.put("CURSOR", "TRTYPE");
        }
        if (wsEditDescFlag == '0') {
            screenOut.put("TRDESCC", "RED"); screenOut.put("CURSOR", "TRDESC");
        }
        int aid = commarea.getCcardAidPfkey();
        if (inputOk && !(wsActionsRequested > 0 && aid != 7 && aid != 8))
            screenOut.put("CURSOR", "TRTYPE");
    }

    // 2500-SETUP-MESSAGE
    private void setupMessage2500() {
        int aid = commarea.getCcardAidPfkey();
        if (flgDeletedYes) {
            wsInfoMsg = "HIGHLIGHTED row deleted.Hit Enter to continue";
        } else if (flgUpdateCompleted) {
            wsInfoMsg = "HIGHLIGHTED row was updated";
        } else if (wsEditTypeFlag == '0' || wsEditDescFlag == '0') {
            /* keep error in wsReturnMsg */
        } else if (aid == 0 && wsDeletesRequested > 0
                && wsActionsRequested == 1 && wsValidActionsSelected == 1) {
            if (wsInfoMsg.isEmpty() && !flgTypefilterChanged && !flgDescfilterChanged)
                wsInfoMsg = "Delete HIGHLIGHTED row ? Press F10 to confirm";
        } else if (aid == 0 && wsUpdatesRequested > 0
                && wsActionsRequested == 1 && wsValidActionsSelected == 1) {
            if (wsInfoMsg.isEmpty() && !flgTypefilterChanged && !flgDescfilterChanged)
                wsInfoMsg = "Update HIGHLIGHTED row. Press F10 to save";
        } else if (aid == 7 && wsCaScreenNum <= 1) {
            wsReturnMsg = "No previous pages to display";
        } else if (aid == 8 && !caNextPageExists && caLastPageShown) {
            wsReturnMsg = "No more pages to display";
        } else if (aid == 8 && !caNextPageExists) {
            if (wsInfoMsg.isEmpty()) wsInfoMsg = "Type U to update, D to delete any record";
            if (!caLastPageShown) caLastPageShown = true;
        } else if (wsInfoMsg.isEmpty() || caNextPageExists) {
            wsInfoMsg = "Type U to update, D to delete any record";
        }
        screenOut.put("ERRMSG", wsReturnMsg);
        if (!wsInfoMsg.isEmpty()) {
            int mid = (45 - wsInfoMsg.trim().length()) / 2;
            screenOut.put("INFOMSG", " ".repeat(Math.max(0, mid)) + wsInfoMsg.trim());
            screenOut.put("INFOMSGC", "NEUTRAL");
        }
    }

    // 2600-SEND-SCREEN
    private void sendScreen2600() { screenIO.sendMap(LIT_THISMAPSET, LIT_THISMAP, screenOut); }

    // 8000-READ-FORWARD
    private void readForward8000() {
        initCaRows();
        db2IO.openForwardCursor(wsStartKey, wsEditTypeFlag, wsTypeCdFilter,
                wsEditDescFlag, wsTypeDescFilter);
        wsDispSqlcode = db2IO.getLastSqlcode();
        if (wsDispSqlcode != 0) {
            wsDb2Error = true; wsDb2CurrentAction = "C-TR-TYPE-FORWARD Open";
            formatDb2Message9999(); return;
        }
        wsRowNumber = 0; caNextPageExists = true; readLoopExit = false;
        while (!readLoopExit) {
            String[] row = db2IO.fetchForward();
            wsDispSqlcode = db2IO.getLastSqlcode();
            if (wsDispSqlcode == 0 && row != null) {
                wsRowNumber++;
                wsCaRowTrCodeOut[wsRowNumber - 1] = row[0];
                wsCaRowTrDescOut[wsRowNumber - 1] = row[1];
                if (wsRowNumber == 1) {
                    wsCaFirstTrCode = row[0];
                    if (wsCaScreenNum == 0) wsCaScreenNum = 1;
                }
                if (wsRowNumber == WS_MAX_SCREEN_LINES) {
                    readLoopExit = true; wsCaLastTrCode = row[0];
                    String[] peek = db2IO.fetchForward();
                    int peekSql = db2IO.getLastSqlcode();
                    if (peekSql == 0 && peek != null) {
                        caNextPageExists = true; wsCaLastTrCode = peek[0];
                    } else if (peekSql == 100) {
                        caNextPageExists = false;
                        if (wsReturnMsg.isBlank() && commarea.getCcardAidPfkey() == 8)
                            wsReturnMsg = "No more pages for these search conditions";
                    } else {
                        wsDb2CurrentAction = "C-TR-TYPE-FORWARD fetch";
                        formatDb2Message9999();
                    }
                }
            } else if (wsDispSqlcode == 100) {
                readLoopExit = true; caNextPageExists = false;
                wsCaLastTrCode = (wsRowNumber > 0 && wsCaRowTrCodeOut[wsRowNumber - 1] != null)
                        ? wsCaRowTrCodeOut[wsRowNumber - 1] : "";
                if (wsReturnMsg.isBlank() && commarea.getCcardAidPfkey() == 8)
                    wsReturnMsg = "No more pages for these search conditions";
                if (wsCaScreenNum == 1 && wsRowNumber == 0)
                    wsReturnMsg = "No records found for this search condition.";
            } else {
                readLoopExit = true; wsDb2Error = true;
                wsDb2CurrentAction = "C-TR-TYPE-FORWARD close";
                formatDb2Message9999();
            }
        }
        db2IO.closeForwardCursor();
    }

    // 8100-READ-BACKWARDS
    private void readBackwards8100() {
        initCaRows(); wsCaLastTrCode = wsCaFirstTrCode;
        wsRowNumber = WS_MAX_SCREEN_LINES; caNextPageExists = true; readLoopExit = false;
        db2IO.openBackwardCursor(wsStartKey, wsEditTypeFlag, wsTypeCdFilter,
                wsEditDescFlag, wsTypeDescFilter);
        while (!readLoopExit) {
            String[] row = db2IO.fetchBackward();
            wsDispSqlcode = db2IO.getLastSqlcode();
            if (wsDispSqlcode == 0 && row != null) {
                wsCaRowTrCodeOut[wsRowNumber - 1] = row[0];
                wsCaRowTrDescOut[wsRowNumber - 1] = row[1];
                wsRowNumber--;
                if (wsRowNumber == 0) { readLoopExit = true; wsCaFirstTrCode = row[0]; }
            } else {
                readLoopExit = true; wsDb2Error = true;
                if (wsReturnMsg.isBlank()) {
                    wsDb2CurrentAction = "Error on fetch Cursor C-TR-TYPE-BACKWARD";
                    formatDb2Message9999();
                }
            }
        }
        db2IO.closeBackwardCursor();
    }

    // 9100-CHECK-FILTERS
    private void checkFilters9100() {
        wsRecordsCount = db2IO.countFiltered(wsEditTypeFlag, wsTypeCdFilter,
                wsEditDescFlag, wsTypeDescFilter);
        wsDispSqlcode = db2IO.getLastSqlcode();
        if (wsDispSqlcode != 0) {
            inputOk = false;
            if (wsReturnMsg.isBlank()) {
                wsDb2CurrentAction = "Error reading TRANSACTION_TYPE table ";
                formatDb2Message9999();
            }
        }
    }

    // 9200-UPDATE-RECORD
    private void updateRecord9200() {
        String trType = wsRowTrCodeIn[wsISelected - 1];
        String trDesc = wsRowTrDescIn[wsISelected - 1] != null
                ? wsRowTrDescIn[wsISelected - 1].trim() : "";
        db2IO.updateTranType(trType, trDesc);
        wsDispSqlcode = db2IO.getLastSqlcode();
        if (wsDispSqlcode == 0) {
            screenIO.syncpoint(); caUpdateRequested = false;
            if (wsInfoMsg.isEmpty()) wsInfoMsg = "HIGHLIGHTED row was updated";
        } else if (wsDispSqlcode == 100) {
            caUpdateRequested = true;
            if (wsReturnMsg.isBlank()) {
                wsDb2CurrentAction = "Record not found. Deleted by others ? ";
                formatDb2Message9999();
            }
        } else if (wsDispSqlcode == -911) {
            caUpdateRequested = true; inputOk = false;
            if (wsReturnMsg.isBlank()) {
                wsDb2CurrentAction = "Deadlock. Someone else updating ?";
                formatDb2Message9999();
            }
        } else {
            caUpdateRequested = true;
            if (wsReturnMsg.isBlank()) {
                wsDb2CurrentAction = "Update failed with"; formatDb2Message9999();
            }
        }
    }

    // 9300-DELETE-RECORD
    private void deleteRecord9300() {
        String trType = wsRowTrCodeIn[wsISelected - 1];
        db2IO.deleteTranType(trType);
        wsDispSqlcode = db2IO.getLastSqlcode();
        if (wsDispSqlcode == 0) {
            screenIO.syncpoint(); caDeleteRequested = false;
            if (wsInfoMsg.isEmpty()) wsInfoMsg = "HIGHLIGHTED row deleted.Hit Enter to continue";
        } else if (wsDispSqlcode == -532) {
            caDeleteRequested = true;
            if (wsReturnMsg.isBlank()) {
                wsDb2CurrentAction = "Please delete associated child records first:";
                formatDb2Message9999();
            }
        } else {
            if (wsReturnMsg.isBlank()) {
                wsDb2CurrentAction = "Delete failed with message:"; formatDb2Message9999();
            }
        }
    }

    // 9998-PRIMING-QUERY
    private void primingQuery9998() { wsDb2Error = false; }

    // 9999-FORMAT-DB2-MESSAGE
    private void formatDb2Message9999() {
        wsReturnMsg = wsDb2CurrentAction + " SQLCODE=" + wsDispSqlcode;
        wsLongMsg = wsReturnMsg;
        LOG.error("DB2 error: {}", wsReturnMsg);
    }

    private void sendPlainText() { screenIO.sendText(wsReturnMsg); }
    private void sendLongText() { screenIO.sendText(wsLongMsg); }
    private void storePfKey() { commarea.setCcardAidPfkey(screenIO.getAid()); }

    private void handlePf3Exit() {
        String toTranid = commarea.getCdemoFromTranid();
        if (toTranid == null || toTranid.isBlank() || LIT_THISTRANID.equals(toTranid))
            commarea.setCdemoToTranid(LIT_ADMINTRANID);
        else commarea.setCdemoToTranid(toTranid);
        String fromPgm = commarea.getCdemoFromProgram();
        if (fromPgm == null || fromPgm.isBlank() || LIT_THISPGM.equals(fromPgm))
            commarea.setCdemoToProgram(LIT_ADMINPGM);
        else commarea.setCdemoToProgram(fromPgm);
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoUsrtyp("ADMIN");
        commarea.setCdemoPgmContext(0);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
        screenIO.syncpoint();
        screenIO.xctl(commarea.getCdemoToProgram(), commarea);
    }

    private void handlePf2Add() {
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoUsrtyp("USER");
        commarea.setCdemoPgmContext(0);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
        commarea.setCdemoToProgram(LIT_ADDTPGM);
        screenIO.xctl(LIT_ADDTPGM, commarea);
    }

    private void setThisProgContext() {
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
        commarea.setCdemoToProgram(LIT_THISPGM);
    }
}
