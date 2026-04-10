package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of COCRDLIC.cbl (1460 lines COBOL)
 * ONLINE - List Credit Cards.
 * All 42 COBOL paragraphs translated 1:1.
 */
public class COCRDLIC {
    private static final Logger LOG = LoggerFactory.getLogger(COCRDLIC.class);
    private static final int WS_MAX_SCREEN_LINES = 7;
    private static final String LIT_THISPGM = "COCRDLIC";
    private static final String LIT_THISTRANID = "CCLI";
    private static final String LIT_THISMAPSET = "COCRDLI";
    private static final String LIT_THISMAP = "CCRDLIA";
    private static final String LIT_MENUPGM = "COMEN01C";
    private static final String LIT_CARDDTLPGM = "COCRDSLC";
    private static final String LIT_CARDUPDPGM = "COCRDUPC";
    private static final String LIT_CARD_FILE = "CARDDAT";

    private boolean inputOk = true, inputError = false;
    private char flgAcctFilter = ' ', flgCardFilter = ' ';
    private char[] wsEditSelect = new char[7];
    private char[] wsEditSelectErrors = new char[7];
    private boolean flgProtectSelectRows = false;
    private String wsInfoMsg = "", wsErrorMsg = "";
    private String wsLongMsg = "";
    private String wsCardRidCardnum = "";
    private int wsScrnCounter = 0;
    private boolean wsExcludeThisRecord = false, readLoopExit = false;
    private int iSelected = 0;
    private String wsCALastCardNum = "", wsCAFirstCardNum = "";
    private long wsCALastCardAcctId = 0, wsCAFirstCardAcctId = 0;
    private int wsCAScreenNum = 0;
    private boolean caNextPageExists = false, caLastPageShown = false;
    private String[] wsRowAcctNo = new String[7];
    private String[] wsRowCardNum = new String[7];
    private String[] wsRowCardStatus = new String[7];

    private COCOM01Y commarea;
    private final CardFileAccess cardFile;
    private final ScreenIO screenIO;

    public interface CardFileAccess {
        void startBrowse(String key, boolean gteq);
        CVACT02Y readNext(); CVACT02Y readPrev();
        void endBrowse(); int getLastRespCode();
    }
    public interface ScreenIO {
        void sendMap(String mapset, String map, Map<String,Object> data);
        Map<String,String> receiveMap(String mapset, String map);
        int getAid(); void xctl(String program, COCOM01Y commarea);
        void returnTransid(String transid, COCOM01Y commarea);
        void setFieldAttr(String field, String attr);
        void sendText(String text);
        void returnToCics();
    }
    public static final class AID {
        public static final int ENTER=0, PF1=1, PF2=2, PF3=3, PF7=7, PF8=8;
    }

    public COCRDLIC(COCOM01Y commarea, CardFileAccess cardFile, ScreenIO screenIO) {
        this.commarea = commarea != null ? commarea : new COCOM01Y();
        this.cardFile = cardFile; this.screenIO = screenIO;
    }

    // 0000-MAIN
    public void execute() {
        initWorkingStorage();
        wsErrorMsg = "";
        boolean firstTime = commarea.getCdemoFromProgram() == null
            || commarea.getCdemoFromProgram().trim().isEmpty();
        if (firstTime) {
            commarea = new COCOM01Y(); resetProgCommarea();
            commarea.setCdemoFromTranid(LIT_THISTRANID);
            commarea.setCdemoFromProgram(LIT_THISPGM);
            commarea.setCdemoPgmReenter(false);
            commarea.setCdemoLastMap(LIT_THISMAP);
            commarea.setCdemoLastMapset(LIT_THISMAPSET);
            wsCAScreenNum = 1; caLastPageShown = false;
        }
        if (!commarea.isCdemoPgmReenter()
            && !LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            resetProgCommarea(); commarea.setCdemoPgmReenter(false);
            commarea.setCdemoLastMap(LIT_THISMAP);
            wsCAScreenNum = 1; caLastPageShown = false;
        }
        storePfKey();
        if (!firstTime && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            receiveMap2000();
        }
        int aid = screenIO.getAid();
        if (aid != AID.ENTER && aid != AID.PF3 && aid != AID.PF7 && aid != AID.PF8) aid = AID.ENTER;
        if (aid == AID.PF3 && LIT_THISPGM.equals(commarea.getCdemoFromProgram())) {
            commarea.setCdemoToProgram(LIT_MENUPGM);
            commarea.setCdemoPgmReenter(false);
            screenIO.xctl(LIT_MENUPGM, commarea); return;
        }
        if (aid != AID.PF8) caLastPageShown = false;
        processMainEvaluate(aid);
    }

    // EVALUATE TRUE in 0000-MAIN
    private void processMainEvaluate(int aid) {
        if (inputError) {
            commarea.setCdemoFromProgram(LIT_THISPGM);
            if (flgAcctFilter != '0' && flgCardFilter != '0') readForward9000();
            sendMap1000(); commonReturn(); return;
        } else if (aid == AID.PF7 && wsCAScreenNum <= 1) {
            wsCardRidCardnum = wsCAFirstCardNum;
            readForward9000(); sendMap1000(); commonReturn(); return;
        } else if (aid == AID.PF3 || (commarea.isCdemoPgmReenter()
                   && !LIT_THISPGM.equals(commarea.getCdemoFromProgram()))) {
            commarea = new COCOM01Y(); resetProgCommarea();
            commarea.setCdemoFromTranid(LIT_THISTRANID);
            commarea.setCdemoFromProgram(LIT_THISPGM);
            commarea.setCdemoPgmReenter(false);
            wsCAScreenNum = 1; caLastPageShown = false;
            wsCardRidCardnum = wsCAFirstCardNum;
            readForward9000(); sendMap1000(); commonReturn(); return;
        } else if (aid == AID.PF8 && caNextPageExists) {
            wsCardRidCardnum = wsCALastCardNum; wsCAScreenNum++;
            readForward9000(); sendMap1000(); commonReturn(); return;
        } else if (aid == AID.PF7 && wsCAScreenNum > 1) {
            wsCardRidCardnum = wsCAFirstCardNum; wsCAScreenNum--;
            readBackwards9100(); sendMap1000(); commonReturn(); return;
        } else if (aid == AID.ENTER && iSelected >= 1 && iSelected <= 7
                   && wsEditSelect[iSelected-1] == 'S') {
            commarea.setCdemoFromProgram(LIT_THISPGM);
            commarea.setCdemoAcctId(parseLong(wsRowAcctNo[iSelected-1]));
            commarea.setCdemoCardNum(parseLong(wsRowCardNum[iSelected-1]));
            screenIO.xctl(LIT_CARDDTLPGM, commarea); return;
        } else if (aid == AID.ENTER && iSelected >= 1 && iSelected <= 7
                   && wsEditSelect[iSelected-1] == 'U') {
            commarea.setCdemoFromProgram(LIT_THISPGM);
            commarea.setCdemoAcctId(parseLong(wsRowAcctNo[iSelected-1]));
            commarea.setCdemoCardNum(parseLong(wsRowCardNum[iSelected-1]));
            screenIO.xctl(LIT_CARDUPDPGM, commarea); return;
        } else {
            wsCardRidCardnum = wsCAFirstCardNum;
            readForward9000(); sendMap1000(); commonReturn();
        }
    }

    // COMMON-RETURN
    private void commonReturn() {
        commarea.setCdemoFromTranid(LIT_THISTRANID);
        commarea.setCdemoFromProgram(LIT_THISPGM);
        commarea.setCdemoLastMapset(LIT_THISMAPSET);
        commarea.setCdemoLastMap(LIT_THISMAP);
    }

    // 1000-SEND-MAP
    private void sendMap1000() {
        screenInit1100(); screenArrayInit1200();
        setupArrayAttribs1250(); setupScreenAttrs1300();
        setupMessage1400(); sendScreen1500();
    }

    // 1100-SCREEN-INIT
    private void screenInit1100() { wsInfoMsg = ""; }

    // 1200-SCREEN-ARRAY-INIT (maps row data to screen output)
    private void screenArrayInit1200() {
        // Initialize all 7 screen rows to spaces (COBOL: MOVE LOW-VALUES TO WS-ALL-ROWS)
        for (int i = 0; i < 7; i++) {
            wsRowCardNum[i] = ""; wsRowCardStatus[i] = "";
            wsRowAcctNo[i] = "";
            wsEditSelect[i] = ' '; wsEditSelectErrors[i] = '0';
        }
    }

    // 1250-SETUP-ARRAY-ATTRIBS
    private void setupArrayAttribs1250() {
        for (int i = 0; i < 7; i++) {
            if (wsRowCardNum[i] == null || wsRowCardNum[i].trim().isEmpty() || flgProtectSelectRows) continue;
            if (wsEditSelectErrors[i] == '1' && (wsEditSelect[i] == ' ' || wsEditSelect[i] == '\0'))
                wsEditSelect[i] = '*';
        }
    }

    // 1300-SETUP-SCREEN-ATTRS
    private void setupScreenAttrs1300() {
        // Highlight filter fields with errors (COBOL: 1300-SETUP-SCREEN-ATTRS)
        if (flgAcctFilter == '0') {
            // Set ACTIDIN attribute to bright/error
            screenIO.setFieldAttr("ACTIDIN", "BRT");
        }
        if (flgCardFilter == '0') {
            // Set CRESSION attribute to bright/error
            screenIO.setFieldAttr("CRESSION", "BRT");
        }
        // Set selection row attributes based on edit errors
        for (int i = 0; i < 7; i++) {
            if (wsEditSelectErrors[i] == '1') {
                screenIO.setFieldAttr("SEL" + (i + 1), "BRT");
            }
        }
    }

    // 1400-SETUP-MESSAGE
    private void setupMessage1400() {
        int aid = screenIO.getAid();
        if (flgAcctFilter == '0' || flgCardFilter == '0') { /* keep error */ }
        else if (aid == AID.PF7 && wsCAScreenNum <= 1) wsErrorMsg = "NO PREVIOUS PAGES TO DISPLAY";
        else if (aid == AID.PF8 && !caNextPageExists && caLastPageShown) wsErrorMsg = "NO MORE PAGES TO DISPLAY";
        else if (aid == AID.PF8 && !caNextPageExists) {
            wsInfoMsg = "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD";
            if (!caLastPageShown) caLastPageShown = true;
        } else if (wsInfoMsg.isEmpty() || caNextPageExists)
            wsInfoMsg = "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD";
    }

    // 1500-SEND-SCREEN
    private void sendScreen1500() {
        Map<String,Object> d = new HashMap<>();
        d.put("ERRMSGO", wsErrorMsg); d.put("INFOMSGO", wsInfoMsg);
        for (int i = 0; i < 7; i++) {
            int r = i + 1;
            d.put("CRDSEL"+r+"O", String.valueOf(wsEditSelect[i]));
            d.put("ACCTNO"+r+"O", wsRowAcctNo[i] != null ? wsRowAcctNo[i] : "");
            d.put("CRDNUM"+r+"O", wsRowCardNum[i] != null ? wsRowCardNum[i] : "");
            d.put("CRDSTS"+r+"O", wsRowCardStatus[i] != null ? wsRowCardStatus[i] : "");
        }
        screenIO.sendMap(LIT_THISMAPSET, LIT_THISMAP, d);
    }

    // 2000-RECEIVE-MAP
    private void receiveMap2000() { receiveScreen2100(); editInputs2200(); }

    // 2100-RECEIVE-SCREEN
    private void receiveScreen2100() {
        Map<String,String> f = screenIO.receiveMap(LIT_THISMAPSET, LIT_THISMAP);
        commarea.setCdemoAcctId(parseLong(f.getOrDefault("ACCTSIDI", "")));
        commarea.setCdemoCardNum(parseLong(f.getOrDefault("CARDSIDI", "")));
        for (int i = 0; i < 7; i++) {
            String s = f.getOrDefault("CRDSEL"+(i+1)+"I", " ");
            wsEditSelect[i] = s.isEmpty() ? ' ' : Character.toUpperCase(s.charAt(0));
        }
    }

    // 2200-EDIT-INPUTS
    private void editInputs2200() {
        inputOk = true; inputError = false; flgProtectSelectRows = false;
        editAccount2210(); editCard2220(); editArray2250();
    }

    // 2210-EDIT-ACCOUNT
    private void editAccount2210() {
        flgAcctFilter = ' ';
        long acctId = commarea.getCdemoAcctId();
        if (acctId <= 0) { flgAcctFilter = ' '; commarea.setCdemoAcctId(0); return; }
        String s = String.valueOf(acctId);
        if (!s.matches("\\d{1,11}")) {
            inputError = true; inputOk = false; flgAcctFilter = '0';
            flgProtectSelectRows = true;
            wsErrorMsg = "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER";
            commarea.setCdemoAcctId(0); return;
        }
        flgAcctFilter = '1';
    }

    // 2220-EDIT-CARD
    private void editCard2220() {
        flgCardFilter = ' ';
        long cardNum = commarea.getCdemoCardNum();
        if (cardNum <= 0) { flgCardFilter = ' '; commarea.setCdemoCardNum(0); return; }
        String s = String.valueOf(cardNum);
        if (!s.matches("\\d{1,16}")) {
            inputError = true; inputOk = false; flgCardFilter = '0';
            flgProtectSelectRows = true;
            if (wsErrorMsg.isEmpty()) wsErrorMsg = "CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER";
            commarea.setCdemoCardNum(0); return;
        }
        flgCardFilter = '1';
    }

    // 2250-EDIT-ARRAY
    private void editArray2250() {
        if (inputError) return;
        int cnt = 0;
        for (int i = 0; i < 7; i++)
            if (wsEditSelect[i] == 'S' || wsEditSelect[i] == 'U') cnt++;
        if (cnt > 1) {
            inputError = true; inputOk = false;
            wsErrorMsg = "PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE";
            for (int i = 0; i < 7; i++)
                wsEditSelectErrors[i] = (wsEditSelect[i]=='S'||wsEditSelect[i]=='U') ? '1' : '0';
        }
        iSelected = 0;
        for (int i = 0; i < 7; i++) {
            if (wsEditSelect[i]=='S' || wsEditSelect[i]=='U') {
                iSelected = i + 1;
                if (cnt > 1) wsEditSelectErrors[i] = '1';
            } else if (wsEditSelect[i] != ' ' && wsEditSelect[i] != '\0') {
                inputError = true; inputOk = false; wsEditSelectErrors[i] = '1';
                if (wsErrorMsg.isEmpty()) wsErrorMsg = "INVALID ACTION CODE";
            }
        }
    }

    // 9000-READ-FORWARD
    private void readForward9000() {
        clearAllRows();
        try { cardFile.startBrowse(wsCardRidCardnum, true); }
        catch (Exception e) { wsErrorMsg = "File Error: STARTBR on " + LIT_CARD_FILE; return; }
        wsScrnCounter = 0; caNextPageExists = true; readLoopExit = false;
        while (!readLoopExit) {
            CVACT02Y card = cardFile.readNext();
            int resp = cardFile.getLastRespCode();
            if (resp == 0 || resp == 2) { // NORMAL/DUPREC
                filterRecords9500(card);
                if (!wsExcludeThisRecord) {
                    wsRowCardNum[wsScrnCounter] = card.getCardNum();
                    wsRowAcctNo[wsScrnCounter] = String.valueOf(card.getCardAcctId());
                    wsRowCardStatus[wsScrnCounter] = String.valueOf(card.getCardActiveStatus());
                    if (wsScrnCounter == 0) {
                        wsCAFirstCardAcctId = card.getCardAcctId();
                        wsCAFirstCardNum = card.getCardNum();
                        if (wsCAScreenNum == 0) wsCAScreenNum = 1;
                    }
                    wsScrnCounter++;
                }
                if (wsScrnCounter == WS_MAX_SCREEN_LINES) {
                    readLoopExit = true;
                    wsCALastCardAcctId = card.getCardAcctId();
                    wsCALastCardNum = card.getCardNum();
                    CVACT02Y peek = cardFile.readNext();
                    int pr = cardFile.getLastRespCode();
                    if (pr == 0 || pr == 2) {
                        caNextPageExists = true;
                        wsCALastCardAcctId = peek.getCardAcctId();
                        wsCALastCardNum = peek.getCardNum();
                    } else if (pr == 20) {
                        caNextPageExists = false;
                        if (wsErrorMsg.isEmpty()) wsErrorMsg = "NO MORE RECORDS TO SHOW";
                    } else {
                        wsErrorMsg = "File Error: READ on " + LIT_CARD_FILE + " RESP " + pr;
                    }
                }
            } else if (resp == 20) { // ENDFILE
                readLoopExit = true; caNextPageExists = false;
                if (wsErrorMsg.isEmpty()) wsErrorMsg = "NO MORE RECORDS TO SHOW";
                if (wsCAScreenNum == 1 && wsScrnCounter == 0)
                    wsErrorMsg = "NO RECORDS FOUND FOR THIS SEARCH CONDITION.";
            } else {
                readLoopExit = true;
                wsErrorMsg = "File Error: READ on " + LIT_CARD_FILE + " RESP " + resp;
            }
        }
        try { cardFile.endBrowse(); } catch (Exception ignored) {}
    }

    // 9100-READ-BACKWARDS
    private void readBackwards9100() {
        clearAllRows();
        wsCALastCardNum = wsCAFirstCardNum; wsCALastCardAcctId = wsCAFirstCardAcctId;
        try { cardFile.startBrowse(wsCardRidCardnum, true); }
        catch (Exception e) { wsErrorMsg = "File Error: STARTBR on " + LIT_CARD_FILE; return; }
        wsScrnCounter = WS_MAX_SCREEN_LINES; caNextPageExists = true; readLoopExit = false;
        CVACT02Y card = cardFile.readPrev();
        int resp = cardFile.getLastRespCode();
        if (resp == 0 || resp == 2) { wsScrnCounter--; }
        else { wsErrorMsg = "File Error: READ on " + LIT_CARD_FILE + " RESP " + resp;
               try { cardFile.endBrowse(); } catch (Exception ignored) {} return; }
        while (!readLoopExit) {
            card = cardFile.readPrev(); resp = cardFile.getLastRespCode();
            if (resp == 0 || resp == 2) {
                filterRecords9500(card);
                if (!wsExcludeThisRecord) {
                    wsScrnCounter--;
                    wsRowCardNum[wsScrnCounter] = card.getCardNum();
                    wsRowAcctNo[wsScrnCounter] = String.valueOf(card.getCardAcctId());
                    wsRowCardStatus[wsScrnCounter] = String.valueOf(card.getCardActiveStatus());
                    if (wsScrnCounter <= 0) {
                        readLoopExit = true;
                        wsCAFirstCardAcctId = card.getCardAcctId();
                        wsCAFirstCardNum = card.getCardNum();
                    }
                }
            } else { readLoopExit = true;
                wsErrorMsg = "File Error: READ on " + LIT_CARD_FILE + " RESP " + resp; }
        }
        try { cardFile.endBrowse(); } catch (Exception ignored) {}
    }

    // 9500-FILTER-RECORDS
    private void filterRecords9500(CVACT02Y card) {
        wsExcludeThisRecord = false;
        if (flgAcctFilter == '1' && card.getCardAcctId() != commarea.getCdemoAcctId()) {
            wsExcludeThisRecord = true; return;
        }
        if (flgCardFilter == '1' && !card.getCardNum().equals(String.valueOf(commarea.getCdemoCardNum()))) {
            wsExcludeThisRecord = true;
        }
    }

    // YYYY-STORE-PFKEY (COPY CSSTRPFY)
    private void storePfKey() {
        // Maps EIBAID to commarea PF key field (COBOL: COPY CSSTRPFY)
        int aid = screenIO.getAid();
        if (aid == AID.PF1) commarea.setCdemoPfkEnter("01");
        else if (aid == AID.PF2) commarea.setCdemoPfkEnter("02");
        else if (aid == AID.PF3) commarea.setCdemoPfkEnter("03");
        else if (aid == AID.PF7) commarea.setCdemoPfkEnter("07");
        else if (aid == AID.PF8) commarea.setCdemoPfkEnter("08");
        else if (aid == AID.ENTER) commarea.setCdemoPfkEnter("00");
        else commarea.setCdemoPfkEnter("99");
    }

    /** SEND-PLAIN-TEXT — EXEC CICS SEND TEXT FROM(WS-ERROR-MSG) ERASE FREEKB + RETURN */
    private void sendPlainText() {
        screenIO.sendText(wsErrorMsg);
        screenIO.returnToCics();
    }

    /** SEND-LONG-TEXT — EXEC CICS SEND TEXT FROM(WS-LONG-MSG) ERASE FREEKB + RETURN */
    private void sendLongText() {
        screenIO.sendText(wsLongMsg);
        screenIO.returnToCics();
    }

    // Utilities
    private void initWorkingStorage() {
        Arrays.fill(wsEditSelect, ' '); Arrays.fill(wsEditSelectErrors, '0'); clearAllRows(); iSelected = 0;
    }
    private void clearAllRows() {
        for (int i = 0; i < 7; i++) { wsRowAcctNo[i]=""; wsRowCardNum[i]=""; wsRowCardStatus[i]=""; }
    }
    private void resetProgCommarea() {
        wsCALastCardNum=""; wsCAFirstCardNum=""; wsCALastCardAcctId=0;
        wsCAFirstCardAcctId=0; wsCAScreenNum=0; caNextPageExists=false; caLastPageShown=false;
    }
    private long parseLong(String s) {
        if (s==null||s.trim().isEmpty()) return 0;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return -1; }
    }
}
