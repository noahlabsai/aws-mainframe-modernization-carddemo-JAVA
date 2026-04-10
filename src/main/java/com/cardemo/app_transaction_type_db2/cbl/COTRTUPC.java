package com.cardemo.app_transaction_type_db2.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java 1:1 translation of COTRTUPC.cbl (1703 lines, ~30 paragraphs).
 * CICS/DB2/BMS — Accept and process TRANSACTION TYPE UPDATE.
 */
public class COTRTUPC {
    private static final Logger LOG = LoggerFactory.getLogger(COTRTUPC.class);

    // Literals (WS-LITERALS)
    private static final String LIT_THISPGM     = "COTRTUPC";
    private static final String LIT_THISTRANID   = "CTTU";
    private static final String LIT_THISMAPSET   = "COTRTUP";
    private static final String LIT_THISMAP      = "CTRTUPA";
    private static final String LIT_ADMINPGM     = "COADM01C";
    private static final String LIT_ADMINTRANID  = "CA00";
    private static final String LIT_LISTTPGM     = "COTRTLIC";

    // Change-action state constants
    private static final char CA_NOT_FETCHED   = '\0';
    private static final char CA_INVALID_KEYS  = 'K';
    private static final char CA_NOT_FOUND     = 'X';
    private static final char CA_SHOW          = 'S';
    private static final char CA_CREATE        = 'R';
    private static final char CA_CONFIRM_DEL   = '9';
    private static final char CA_START_DEL     = '8';
    private static final char CA_DEL_DONE      = '7';
    private static final char CA_DEL_FAILED    = '6';
    private static final char CA_CHG_NOT_OK    = 'E';
    private static final char CA_CHG_OK_UNCONF = 'N';
    private static final char CA_CHG_LOCK_ERR  = 'L';
    private static final char CA_CHG_FAILED    = 'F';
    private static final char CA_CHG_DONE      = 'C';
    private static final char CA_CHG_BACKED    = 'B';

    // AID constants
    public static final int AID_ENTER = 0x7D;
    public static final int AID_PF03  = 0xF3;
    public static final int AID_PF04  = 0xF4;
    public static final int AID_PF05  = 0xF5;
    public static final int AID_PF12  = 0xFC;

    // Working-storage fields
    private int wsRespCd, wsReasCd;
    private String wsEditVariableName = "", wsEditAlphanumOnly = "";
    private int wsEditAlphanumLength;
    private char wsEditAlphanumFlags = '\0';
    private int wsDispSqlcode;
    private char wsDatachangedFlag = '0';
    private char wsInputFlag = '0';
    private char wsEditTtypFlag = '\0';
    private char wsEditDescFlags = '\0';
    private boolean foundTrantypeInTable;
    private String wsInfoMsg = "", wsReturnMsg = "";

    // Commarea / program state
    private char ttupChangeAction = '\0';
    private String ttupOldTtypType = "", ttupOldTtypTypeDesc = "";
    private String ttupNewTtypType = "", ttupNewTtypTypeDesc = "";

    // DB2 host variables
    private String dclTrType = "", dclTrDescText = "";
    private int dclTrDescLen;

    private Map<String, Object> screenOut;
    private CardDemoCommarea commarea;
    private final ScreenIO screen;
    private final Db2IO db2;

    // 88-level testers
    private boolean isNotFetched()    { return ttupChangeAction==CA_NOT_FETCHED||ttupChangeAction==' '; }
    private boolean isInvKeys()       { return ttupChangeAction==CA_INVALID_KEYS; }
    private boolean isNotFound()      { return ttupChangeAction==CA_NOT_FOUND; }
    private boolean isShow()          { return ttupChangeAction==CA_SHOW; }
    private boolean isCreate()        { return ttupChangeAction==CA_CREATE; }
    private boolean isConfirmDel()    { return ttupChangeAction==CA_CONFIRM_DEL; }
    private boolean isDelInProg()     { return "9876".indexOf(ttupChangeAction)>=0; }
    private boolean isDelDone()       { return ttupChangeAction==CA_DEL_DONE; }
    private boolean isDelFailed()     { return ttupChangeAction==CA_DEL_FAILED; }
    private boolean isChgMade()       { return "ENLF".indexOf(ttupChangeAction)>=0; }
    private boolean isChgNotOk()      { return ttupChangeAction==CA_CHG_NOT_OK; }
    private boolean isChgOkUnconf()   { return ttupChangeAction==CA_CHG_OK_UNCONF; }
    private boolean isChgFailed()     { return ttupChangeAction=='L'||ttupChangeAction=='F'; }
    private boolean isChgLockErr()    { return ttupChangeAction==CA_CHG_LOCK_ERR; }
    private boolean isChgButFailed()  { return ttupChangeAction==CA_CHG_FAILED; }
    private boolean isChgDone()       { return ttupChangeAction==CA_CHG_DONE; }
    private boolean isChgBacked()     { return ttupChangeAction==CA_CHG_BACKED; }
    private boolean tfValid()         { return wsEditTtypFlag=='\0'; }
    private boolean tfNotOk()         { return wsEditTtypFlag=='0'; }
    private boolean tfBlank()         { return wsEditTtypFlag=='B'; }
    private boolean descNotOk()       { return wsEditDescFlags=='0'; }
    private boolean descBlank()       { return wsEditDescFlags=='B'; }
    private boolean inputErr()        { return wsInputFlag=='1'; }
    private boolean msgOff()          { return wsReturnMsg==null||wsReturnMsg.isBlank(); }
    private static boolean blank(String s) { return s==null||s.isBlank(); }
    private static String safe(String s)   { return s==null?"":s; }

    // Interfaces
    public interface ScreenIO {
        void sendMap(String mapset, String map, Map<String,Object> data);
        Map<String,String> receiveMap(String mapset, String map);
        int getAid();
        void xctl(String program, Object commarea);
        void syncpoint();
        void returnTransid(String transid, Object commarea);
        void sendText(String text);
    }
    public interface Db2IO {
        Map<String,Object> selectTransactionType(String trType);
        int updateTransactionType(String trType, String trDesc);
        int insertTransactionType(String trType, String trDesc);
        int deleteTransactionType(String trType);
        int getLastSqlcode();
        String getLastSqlerrm();
    }

    public static class AbendException extends RuntimeException {
        public AbendException(String m) { super(m); }
    }

    public COTRTUPC(ScreenIO screen, Db2IO db2, CardDemoCommarea commarea) {
        this.screen = screen;
        this.db2 = db2;
        this.commarea = commarea != null ? commarea : new CardDemoCommarea();
    }

    // =================================================================
    // 0000-MAIN
    // =================================================================
    public void mainParagraph() {
        try {
            initWs();
            wsReturnMsg = "";
            if (commarea.eibcalen == 0
                || (LIT_ADMINPGM.equals(commarea.fromProgram) && !commarea.pgmReenter)
                || (LIT_LISTTPGM.equals(commarea.fromProgram) && !commarea.pgmReenter)) {
                commarea = new CardDemoCommarea();
                initProgCa();
                commarea.pgmEnter = true;
                ttupChangeAction = CA_NOT_FETCHED;
            }
            yyyyStorePfkey();
            pfkValid = false;
            checkPfkeys0001();
            simulateInitialEntry();
            evaluateMainAction();
        } catch (AbendException ae) {
            abendRoutine(ae.getMessage());
        }
    }

    private boolean pfkValid;

    private void simulateInitialEntry() {
        int aid = screen.getAid();
        boolean reset = false;
        if (aid==AID_PF12 && (isShow()||isCreate()||isNotFound())) reset = true;
        if (isChgDone()) reset = true;
        if (isChgFailed()) reset = true;
        if (isChgBacked() && blank(ttupOldTtypType) && blank(ttupOldTtypTypeDesc)) reset = true;
        if (isDelDone()) reset = true;
        if (isDelFailed()) reset = true;
        if (reset) { commarea.pgmEnter=true; commarea.pgmReenter=false; ttupChangeAction=CA_NOT_FETCHED; }
    }

    private void evaluateMainAction() {
        int aid = screen.getAid();
        // PF03
        if (aid==AID_PF03) { handlePf03(); return; }
        // Initial entry
        if ((!commarea.pgmReenter && LIT_ADMINPGM.equals(commarea.fromProgram))
            || (!commarea.pgmReenter && LIT_LISTTPGM.equals(commarea.fromProgram))
            || (commarea.pgmEnter && isNotFetched())) {
            handleInitialEntry(); return;
        }
        // PF04 + confirm delete -> execute
        if (aid==AID_PF04 && isConfirmDel()) {
            ttupChangeAction=CA_START_DEL; deleteProcessing9800(); sendMap3000(); commonReturn(); return;
        }
        // PF04 + show -> ask confirm
        if (aid==AID_PF04 && isShow()) {
            ttupChangeAction=CA_CONFIRM_DEL; sendMap3000(); commonReturn(); return;
        }
        // PF05 + not found -> create
        if (aid==AID_PF05 && isNotFound()) {
            ttupChangeAction=CA_CREATE; sendMap3000(); commonReturn(); return;
        }
        // PF05 + changes ok -> save
        if (aid==AID_PF05 && isChgOkUnconf()) {
            writeProcessing9600(); sendMap3000(); commonReturn(); return;
        }
        // PF12 cancel
        if (aid==AID_PF12 && (isChgOkUnconf()||isConfirmDel()||isShow())) {
            foundTrantypeInTable=true; decideAction2000(); sendMap3000(); commonReturn(); return;
        }
        // Invalid key
        if ("Invalid key pressed".equals(wsReturnMsg)) {
            sendMap3000(); commonReturn(); return;
        }
        // OTHER
        processInputs1000(); decideAction2000(); sendMap3000(); commonReturn();
    }

    private void commonReturn() {
        commarea.errorMsg = wsReturnMsg;
        screen.returnTransid(LIT_THISTRANID, commarea);
    }

    // =================================================================
    // 0001-CHECK-PFKEYS
    // =================================================================
    private void checkPfkeys0001() {
        int aid = screen.getAid();
        boolean v = false;
        if (aid==AID_PF03) v=true;
        if (aid==AID_ENTER && !isConfirmDel()) v=true;
        if (aid==AID_PF04 && (isShow()||isConfirmDel())) v=true;
        if (aid==AID_PF05 && (isChgOkUnconf()||isNotFound()||isDelInProg())) v=true;
        if (aid==AID_PF12 && (isChgOkUnconf()||isShow()||isNotFound()||isConfirmDel()||isCreate())) v=true;
        pfkValid = v;
        if (!v && msgOff()) wsReturnMsg = "Invalid key pressed";
    }

    // =================================================================
    // 1000-PROCESS-INPUTS
    // =================================================================
    private void processInputs1000() {
        receiveMap1100();
        storeMapInNew1150();
        editMapInputs1200();
        commarea.errorMsg = wsReturnMsg;
        commarea.nextProg = LIT_THISPGM;
        commarea.nextMapset = LIT_THISMAPSET;
        commarea.nextMap = LIT_THISMAP;
    }

    private void receiveMap1100() {
        Map<String,String> m = screen.receiveMap(LIT_THISMAPSET, LIT_THISMAP);
        if (m != null) {
            ttupNewTtypType     = safe(m.get("TRTYPCDI"));
            ttupNewTtypTypeDesc = safe(m.get("TRTYDSCI"));
        }
    }

    private void storeMapInNew1150() {
        if (isNotFound() && screen.getAid()!=AID_PF05
            && ttupNewTtypType.trim().equals(ttupNewTtypType.trim())) {
            return; // same key re-sent
        }
        String cd = ttupNewTtypType, ds = ttupNewTtypTypeDesc;
        ttupNewTtypType = ("*".equals(cd)||cd.isBlank()) ? "" : cd.trim();
        ttupNewTtypTypeDesc = ("*".equals(ds)||ds.isBlank()) ? "" : ds.trim();
    }

    // =================================================================
    // 1200-EDIT-MAP-INPUTS
    // =================================================================
    private void editMapInputs1200() {
        wsInputFlag = '0';
        // Same key re-sent when not found
        if (isNotFound()) {
            if (screen.getAid()!=AID_PF05) ttupChangeAction = CA_NOT_FETCHED;
            wsEditTtypFlag = '\0';
            return;
        }
        // Validate search keys unless creating/confirming
        if (!isCreate() && !isChgOkUnconf()) {
            editTrantype1210();
            if (tfBlank()) {
                if (msgOff()) wsReturnMsg = "No input received";
                ttupChangeAction = CA_NOT_FETCHED;
                return;
            }
            if (tfNotOk()) {
                ttupChangeAction = CA_INVALID_KEYS;
                return;
            }
            if (isNotFetched()) return;
        }
        wsEditTtypFlag = '\0';
        compareOldNew1205();
        if (wsDatachangedFlag=='0' || isChgOkUnconf() || isChgDone()) {
            wsEditDescFlags = '\0';
            return;
        }
        ttupChangeAction = CA_CHG_NOT_OK;
        wsEditVariableName = "Transaction Desc";
        wsEditAlphanumOnly = ttupNewTtypTypeDesc;
        wsEditAlphanumLength = 50;
        editAlphanumReqd1230();
        wsEditDescFlags = wsEditAlphanumFlags;
        if (!inputErr()) ttupChangeAction = CA_CHG_OK_UNCONF;
    }

    // =================================================================
    // 1205-COMPARE-OLD-NEW
    // =================================================================
    private void compareOldNew1205() {
        wsDatachangedFlag = '0';
        boolean typeEq = ttupNewTtypType.trim().equalsIgnoreCase(ttupOldTtypType.trim());
        boolean descEq = ttupNewTtypTypeDesc.trim().equalsIgnoreCase(ttupOldTtypTypeDesc.trim())
                       && ttupNewTtypTypeDesc.trim().length()==ttupOldTtypTypeDesc.trim().length();
        if (typeEq && descEq) {
            if (msgOff()) wsReturnMsg = "No change detected with respect to values fetched.";
        } else {
            if (msgOff()) wsReturnMsg = "";
            wsDatachangedFlag = '1';
        }
    }

    // =================================================================
    // 1210-EDIT-TRANTYPE
    // =================================================================
    private void editTrantype1210() {
        wsEditTtypFlag = '0';
        wsEditVariableName = "Tran Type code";
        wsEditAlphanumOnly = ttupNewTtypType;
        wsEditAlphanumLength = 2;
        editNumReqd1245();
        wsEditTtypFlag = wsEditAlphanumFlags;
        if (tfValid()) {
            try {
                int n = Integer.parseInt(ttupNewTtypType.trim());
                ttupNewTtypType = String.format("%02d", n);
            } catch (NumberFormatException e) { wsEditTtypFlag = '0'; }
        }
    }

    // =================================================================
    // 1230-EDIT-ALPHANUM-REQD
    // =================================================================
    private void editAlphanumReqd1230() {
        wsEditAlphanumFlags = '0';
        String v = safe(wsEditAlphanumOnly);
        String t = v.substring(0, Math.min(v.length(), wsEditAlphanumLength)).trim();
        if (t.isEmpty()) {
            wsInputFlag='1'; wsEditAlphanumFlags='B';
            if (msgOff()) wsReturnMsg = wsEditVariableName.trim()+" must be supplied.";
            return;
        }
        for (char c : t.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c!=' ') {
                wsInputFlag='1'; wsEditAlphanumFlags='0';
                if (msgOff()) wsReturnMsg = wsEditVariableName.trim()+" can have numbers or alphabets only.";
                return;
            }
        }
        wsEditAlphanumFlags = '\0';
    }

    // =================================================================
    // 1245-EDIT-NUM-REQD
    // =================================================================
    private void editNumReqd1245() {
        wsEditAlphanumFlags = '0';
        String v = safe(wsEditAlphanumOnly);
        String t = v.substring(0, Math.min(v.length(), wsEditAlphanumLength)).trim();
        if (t.isEmpty()) {
            wsInputFlag='1'; wsEditAlphanumFlags='B';
            if (msgOff()) wsReturnMsg = wsEditVariableName.trim()+" must be supplied.";
            return;
        }
        try {
            int n = Integer.parseInt(t);
            if (n==0) {
                wsInputFlag='1'; wsEditAlphanumFlags='0';
                if (msgOff()) wsReturnMsg = wsEditVariableName.trim()+" must not be zero.";
                return;
            }
        } catch (NumberFormatException e) {
            wsInputFlag='1'; wsEditAlphanumFlags='0';
            if (msgOff()) wsReturnMsg = wsEditVariableName.trim()+" must be numeric.";
            return;
        }
        wsEditAlphanumFlags = '\0';
    }

    // =================================================================
    // 2000-DECIDE-ACTION
    // =================================================================
    private void decideAction2000() {
        int aid = screen.getAid();
        if (isNotFetched()) { /* fall through */ }
        if (aid==AID_PF12) {
            if (tfValid()) {
                wsReturnMsg = "";
                readTrantype9000();
                ttupChangeAction = foundTrantypeInTable ? CA_SHOW : CA_NOT_FOUND;
            } else {
                if (isConfirmDel()) {
                    wsReturnMsg = "Delete was cancelled";
                    ttupChangeAction = CA_NOT_FETCHED;
                } else if (isChgOkUnconf()) {
                    wsReturnMsg = "Update was cancelled";
                    ttupChangeAction = CA_CHG_BACKED;
                } else {
                    ttupChangeAction = CA_NOT_FETCHED;
                }
            }
            return;
        }
        if (isShow()) {
            if (inputErr() || "No change detected with respect to values fetched.".equals(wsReturnMsg)
                || "Invalid Key pressed. ".equals(wsReturnMsg)) {
                /* no state change */ } else { ttupChangeAction = CA_CHG_OK_UNCONF; }
            return;
        }
        if (isChgNotOk()) return;
        if (isChgBacked()) { ttupChangeAction = CA_CHG_NOT_OK; return; }
        if (isInvKeys()) return;
        if (aid==AID_PF05 && isNotFound()) { ttupChangeAction = CA_CREATE; return; }
        if (isChgOkUnconf()) return;
        if (isChgDone()) {
            ttupChangeAction = CA_SHOW;
            if (blank(commarea.fromTranid)) {
                commarea.acctId=0; commarea.cardNum=0; commarea.acctStatus="";
            }
            return;
        }
        LOG.error("UNEXPECTED DATA SCENARIO in 2000-DECIDE-ACTION");
        throw new AbendException("UNEXPECTED DATA SCENARIO");
    }

    // =================================================================
    // 3000-SEND-MAP
    // =================================================================
    private void sendMap3000() {
        screenInit3100(); setupScreenVars3200(); setupInfomsg3250();
        setupScreenAttrs3300(); setupInfomsgAttrs3390(); setupPfkeyAttrs3391();
        sendScreen3400();
    }

    private void screenInit3100() {
        screenOut = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        screenOut.put("TITLE01O","CARD DEMO");
        screenOut.put("TITLE02O","TRANSACTION TYPE UPDATE");
        screenOut.put("TRNNAMEO",LIT_THISTRANID);
        screenOut.put("PGMNAMEO",LIT_THISPGM);
        screenOut.put("CURDATEO",now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        screenOut.put("CURTIMEO",now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void setupScreenVars3200() {
        if (commarea.pgmEnter) return;
        if (isNotFetched()) {
            showInitialValues3201();
        } else if (isShow()||isConfirmDel()||isDelFailed()||isDelDone()||isChgBacked()) {
            ttupNewTtypType=""; ttupNewTtypTypeDesc="";
            wsEditDescFlags='\0';
            showOriginalValues3202();
        } else if (isChgMade()||isChgNotOk()||isNotFound()||isInvKeys()||isCreate()||isChgDone()) {
            showUpdatedValues3203();
        } else {
            ttupNewTtypType=""; ttupNewTtypTypeDesc="";
            showOriginalValues3202();
        }
    }

    /** 3201-SHOW-INITIAL-VALUES — MOVE LOW-VALUES to screen fields */
    private void showInitialValues3201() {
        screenOut.put("TRTYPCDO",""); screenOut.put("TRTYDSCO","");
    }

    /** 3202-SHOW-ORIGINAL-VALUES — show fetched DB values */
    private void showOriginalValues3202() {
        wsNonKeyFlags = '\0';
        screenOut.put("TRTYPCDO",ttupOldTtypType);
        screenOut.put("TRTYDSCO",ttupOldTtypTypeDesc);
    }

    /** 3203-SHOW-UPDATED-VALUES — show user-entered values */
    private void showUpdatedValues3203() {
        screenOut.put("TRTYPCDO",ttupNewTtypType);
        screenOut.put("TRTYDSCO",ttupNewTtypTypeDesc);
    }

    private char wsNonKeyFlags = '\0';

    private void setupInfomsg3250() {
        if (commarea.pgmEnter || isNotFetched() || isInvKeys())
            wsInfoMsg = "Enter transaction type to be maintained";
        else if (isNotFound())
            wsInfoMsg = "Press F05 to add. F12 to cancel";
        else if ((isShow()||isChgBacked()) && blank(ttupOldTtypType))
            wsInfoMsg = "Enter transaction type to be maintained";
        else if (isChgBacked()||isChgNotOk())
            wsInfoMsg = "Update transaction type details shown.";
        else if (isConfirmDel())
            wsInfoMsg = "Delete this record ? Press F4 to confirm";
        else if (isDelFailed())
            wsInfoMsg = "Changes unsuccessful";
        else if (isDelDone())
            wsInfoMsg = "Delete successful.";
        else if (isCreate())
            wsInfoMsg = "Enter new transaction type details.";
        else if (isChgOkUnconf())
            wsInfoMsg = "Changes validated.Press F5 to save";
        else if (isChgDone())
            wsInfoMsg = "Changes committed to database";
        else if (isChgLockErr()||isChgButFailed())
            wsInfoMsg = "Changes unsuccessful";
        else
            wsInfoMsg = "Enter transaction type to be maintained";

        screenOut.put("INFOMSGO", wsInfoMsg);
        screenOut.put("ERRMSGO", wsReturnMsg);
    }

    // =================================================================
    // 3300-SETUP-SCREEN-ATTRS
    // =================================================================
    private void setupScreenAttrs3300() {
        protectAllAttrs3310();
        if (isNotFetched()||isInvKeys()||isNotFound()||(isChgBacked()&&blank(ttupOldTtypType))) {
            unprotectFewAttrs3320();
            screenOut.put("TRTYPCDA","UNPROTECT");
        } else if (isShow()||isChgNotOk()||isCreate()||isChgBacked()) {
            unprotectFewAttrs3320();
            screenOut.put("TRTYDSCA","UNPROTECT");
        } else if (isChgOkUnconf()||isChgDone()||isDelInProg()) {
            /* keep protected */
        } else {
            unprotectFewAttrs3320();
            screenOut.put("TRTYPCDA","UNPROTECT");
        }
        // Cursor
        if (isNotFetched()||isNotFound()||isInvKeys()||tfNotOk()||tfBlank()
            ||isChgDone()||(isChgBacked()&&blank(ttupOldTtypType))) {
            screenOut.put("CURSOR","TRTYPCDI");
        } else {
            screenOut.put("CURSOR","TRTYDSCI");
        }
        // Colors
        if (tfNotOk()||isDelFailed()) screenOut.put("TRTYPCDC","RED");
        if (tfBlank()&&commarea.pgmReenter) { screenOut.put("TRTYPCDO","*"); screenOut.put("TRTYPCDC","RED"); }
        if (isNotFetched()||isNotFound()||isInvKeys()||tfBlank()||tfNotOk()) return;
        if (descNotOk()||descBlank()) screenOut.put("TRTYDSCC","RED");
    }

    /** 3310-PROTECT-ALL-ATTRS — set all field attributes to ASKIP (protected) */
    private void protectAllAttrs3310() {
        screenOut.put("TRTYPCDA","PROTECT");
        screenOut.put("TRTYDSCA","PROTECT");
        screenOut.put("INFOMSGA","PROTECT");
    }

    /** 3320-UNPROTECT-FEW-ATTRS — selectively unprotect editable fields */
    private void unprotectFewAttrs3320() {
        // Base unprotect — caller will further customize
    }

    private void setupInfomsgAttrs3390() {
        screenOut.put("INFOMSGA", blank(wsInfoMsg) ? "DARK" : "BRIGHT");
    }

    private void setupPfkeyAttrs3391() {
        screenOut.put("FKEYSA", isConfirmDel() ? "DARK" : "BRIGHT");
        if (isShow()||isConfirmDel()) screenOut.put("FKEY04A","BRIGHT");
        if (isChgOkUnconf()||isNotFound()) screenOut.put("FKEY05A","BRIGHT");
        if (isChgOkUnconf()||isShow()||isNotFound()||isConfirmDel()||isCreate())
            screenOut.put("FKEY12A","BRIGHT");
    }

    private void sendScreen3400() {
        commarea.nextMapset = LIT_THISMAPSET;
        commarea.nextMap = LIT_THISMAP;
        screen.sendMap(LIT_THISMAPSET, LIT_THISMAP, screenOut);
    }

    // =================================================================
    // 9000-READ-TRANTYPE
    // =================================================================
    private void readTrantype9000() {
        ttupOldTtypType=""; ttupOldTtypTypeDesc=""; wsInfoMsg="";
        getTransactionType9100();
        if (tfNotOk()) return;
        storeFetchedData9500();
    }

    private void getTransactionType9100() {
        dclTrType = ttupNewTtypType;
        Map<String,Object> row = db2.selectTransactionType(dclTrType);
        int sql = db2.getLastSqlcode(); wsDispSqlcode = sql;
        if (sql==0 && row!=null) {
            foundTrantypeInTable = true;
            dclTrType = safe((String)row.get("TR_TYPE"));
            dclTrDescText = safe((String)row.get("TR_DESCRIPTION"));
            dclTrDescLen = dclTrDescText.length();
        } else if (sql==100) {
            wsInputFlag='1'; wsEditTtypFlag='0'; foundTrantypeInTable=false;
            if (msgOff()) wsReturnMsg = "No record found for this key in database";
        } else {
            wsInputFlag='1'; wsEditTtypFlag='0'; foundTrantypeInTable=false;
            if (msgOff()) wsReturnMsg = "Error accessing: TRANSACTION_TYPE table. SQLCODE:"
                +wsDispSqlcode+":"+db2.getLastSqlerrm();
        }
    }

    private void storeFetchedData9500() {
        ttupOldTtypType = dclTrType;
        ttupOldTtypTypeDesc = dclTrDescText.substring(0,Math.min(dclTrDescLen,dclTrDescText.length()));
    }

    // =================================================================
    // 9600-WRITE-PROCESSING
    // =================================================================
    private void writeProcessing9600() {
        dclTrType = ttupNewTtypType;
        dclTrDescText = ttupNewTtypTypeDesc.trim();
        dclTrDescLen = dclTrDescText.length();
        int sql = db2.updateTransactionType(dclTrType, dclTrDescText);
        wsDispSqlcode = sql;
        if (sql==0) { screen.syncpoint(); }
        else if (sql==100) { insertRecord9700(); }
        else if (sql==-911) { wsInputFlag='1'; if (msgOff()) wsReturnMsg="Could not lock record for update"; }
        else if (sql<0) { wsReturnMsg="Error updating: TRANSACTION_TYPE Table. SQLCODE:"+wsDispSqlcode+":"+db2.getLastSqlerrm(); }
        // Post-processing state
        if ("Could not lock record for update".equals(wsReturnMsg)) ttupChangeAction=CA_CHG_LOCK_ERR;
        else if (wsReturnMsg!=null && (wsReturnMsg.startsWith("Error updating:")||"Update of record failed".equals(wsReturnMsg)))
            ttupChangeAction=CA_CHG_FAILED;
        else if ("Record changed by some one else. Please review".equals(wsReturnMsg)) ttupChangeAction=CA_SHOW;
        else ttupChangeAction=CA_CHG_DONE;
    }

    private void insertRecord9700() {
        int sql = db2.insertTransactionType(dclTrType, dclTrDescText);
        wsDispSqlcode = sql;
        if (sql==0) screen.syncpoint();
        else wsReturnMsg = "Error inserting record into: TRANSACTION_TYPE Table. SQLCODE:"+wsDispSqlcode+":"+db2.getLastSqlerrm();
    }

    // =================================================================
    // 9800-DELETE-PROCESSING
    // =================================================================
    private void deleteProcessing9800() {
        dclTrType = ttupOldTtypType;
        int sql = db2.deleteTransactionType(dclTrType);
        wsDispSqlcode = sql;
        if (sql==0) { ttupChangeAction=CA_DEL_DONE; screen.syncpoint(); }
        else if (sql==-532) {
            wsReturnMsg="Please delete associated child records first:SQLCODE :"+wsDispSqlcode+":"+db2.getLastSqlerrm();
            ttupChangeAction=CA_DEL_FAILED;
        } else {
            wsReturnMsg="Delete failed with message:SQLCODE :"+wsDispSqlcode+":"+db2.getLastSqlerrm();
            ttupChangeAction=CA_DEL_FAILED;
        }
    }

    // =================================================================
    // Utility / navigation methods
    // =================================================================
    private void yyyyStorePfkey() { commarea.lastAid = screen.getAid(); }

    private void handlePf03() {
        commarea.toTranid = blank(commarea.fromTranid) ? LIT_ADMINTRANID : commarea.fromTranid;
        commarea.toProgram = blank(commarea.fromProgram) ? LIT_ADMINPGM : commarea.fromProgram;
        commarea.fromTranid = LIT_THISTRANID;
        commarea.fromProgram = LIT_THISPGM;
        commarea.userType = "ADMIN";
        commarea.pgmEnter = true; commarea.pgmReenter = false;
        commarea.lastMapset = LIT_THISMAPSET; commarea.lastMap = LIT_THISMAP;
        screen.syncpoint();
        screen.xctl(commarea.toProgram, commarea);
    }

    private void handleInitialEntry() {
        initProgCa(); initWs(); commarea.acctId = 0;
        sendMap3000();
        commarea.pgmReenter = true; commarea.pgmEnter = false;
        ttupChangeAction = CA_NOT_FETCHED;
        commonReturn();
    }

    private void abendRoutine(String msg) {
        if (blank(msg)) msg = "UNEXPECTED ABEND OCCURRED.";
        LOG.error("ABEND in {}: {}", LIT_THISPGM, msg);
        screen.sendText("ABEND: "+LIT_THISPGM+" - "+msg);
    }

    private void initWs() {
        wsRespCd=0; wsReasCd=0; wsInputFlag='0'; wsDatachangedFlag='0';
        wsReturnMsg=""; wsInfoMsg=""; wsEditTtypFlag='\0'; wsEditDescFlags='\0';
        wsEditAlphanumFlags='\0'; foundTrantypeInTable=false;
    }

    private void initProgCa() {
        ttupChangeAction=CA_NOT_FETCHED;
        ttupOldTtypType=""; ttupOldTtypTypeDesc="";
        ttupNewTtypType=""; ttupNewTtypTypeDesc="";
    }

    // =================================================================
    // CardDemoCommarea - shared commarea structure
    // =================================================================
    public static class CardDemoCommarea {
        public int eibcalen;
        public boolean pgmEnter, pgmReenter;
        public String fromProgram="", fromTranid="", toProgram="", toTranid="";
        public String nextProg="", nextMapset="", nextMap="", lastMapset="", lastMap="";
        public String errorMsg="", userType="", acctStatus="";
        public long acctId, cardNum;
        public int lastAid;
    }
}
