package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of COBIL00C.cbl (573 lines, 16 paragraphs)
 * ONLINE - Bill Payment screen.
 */
public class COBIL00C {
    private static final Logger LOG = LoggerFactory.getLogger(COBIL00C.class);
    private static final String WS_PGMNAME = "COBIL00C";
    private static final String WS_TRANID = "CB00";

    public interface ScreenIO { void sendMap(String ms, String m, Map<String,Object> d); Map<String,String> receiveMap(String ms, String m); }
    public interface FileIO {
        Map<String,Object> read(String ds, String key); void rewrite(String ds, Map<String,Object> rec);
        void write(String ds, Map<String,Object> rec, String key);
        void startBrowse(String ds, String key); Map<String,Object> readPrev(String ds); void endBrowse(String ds);
        int getResp(); int getResp2();
    }
    public interface TransferControl { void xctl(String pgm, COCOM01Y c); void returnTransid(String t, COCOM01Y c); }

    private final ScreenIO screenIO; private final FileIO fileIO; private final TransferControl xfer;
    private COCOM01Y commarea;
    private boolean errFlgOn; private String wsMessage = "";
    private String cursorField = "ACTIDIN";
    // Screen fields
    private String actIdIn = "", curBalI = "", confirmI = "";
    // File data
    private Map<String,Object> accountRecord = new HashMap<>();
    private Map<String,Object> xrefRecord = new HashMap<>();
    private Map<String,Object> tranRecord = new HashMap<>();
    private long wsTranIdNum = 0;

    public COBIL00C(ScreenIO screenIO, FileIO fileIO, TransferControl xfer, COCOM01Y commarea) {
        this.screenIO = screenIO; this.fileIO = fileIO; this.xfer = xfer;
        this.commarea = commarea != null ? commarea : new COCOM01Y();
    }

    /** MAIN-PARA */
    public void execute() {
        errFlgOn = false; wsMessage = "";
        if (commarea.getEibcalen() == 0) { commarea.setCdemoToProgram("COSGN00C"); returnToPrevScreen(); return; }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true); cursorField = "ACTIDIN";
            String sel = commarea.getCdemoCb00TrnSelected();
            if (sel != null && !sel.isBlank()) { actIdIn = sel; processEnterKey(); }
            sendBillpayScreen(); return;
        }
        receiveBillpayScreen();
        String aid = commarea.getCcardAid() != null ? commarea.getCcardAid() : "ENTER";
        switch (aid) {
            case "ENTER": processEnterKey(); break;
            case "PFK03":
                String from = commarea.getCdemoFromProgram();
                commarea.setCdemoToProgram((from == null || from.isBlank()) ? "COMEN01C" : from);
                returnToPrevScreen(); return;
            case "PFK04": clearCurrentScreen(); break;
            default: errFlgOn = true; wsMessage = "Invalid key pressed. Please try again..."; sendBillpayScreen(); break;
        }
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** PROCESS-ENTER-KEY */
    private void processEnterKey() {
        if (actIdIn == null || actIdIn.isBlank()) {
            errFlgOn = true; wsMessage = "Acct ID can NOT be empty..."; cursorField = "ACTIDIN"; sendBillpayScreen(); return;
        }
        if (!errFlgOn) {
            String acctId = actIdIn.trim();
            String conf = confirmI != null ? confirmI.trim().toUpperCase() : "";
            if ("Y".equals(conf)) {
                readAcctdatFile(acctId);
                if (!errFlgOn) {
                    readCxacaixFile(acctId);
                    if (!errFlgOn) {
                        // Get last tran ID
                        fileIO.startBrowse("TRANSACT", String.valueOf(Long.MAX_VALUE));
                        Map<String,Object> lastTran = fileIO.readPrev("TRANSACT");
                        fileIO.endBrowse("TRANSACT");
                        wsTranIdNum = lastTran != null ? ((Number) lastTran.getOrDefault("TRAN-ID", 0L)).longValue() + 1 : 1;
                        // Build new transaction
                        tranRecord = new LinkedHashMap<>();
                        BigDecimal bal = (BigDecimal) accountRecord.getOrDefault("ACCT-CURR-BAL", BigDecimal.ZERO);
                        tranRecord.put("TRAN-ID", wsTranIdNum);
                        tranRecord.put("TRAN-TYPE-CD", "02"); tranRecord.put("TRAN-CAT-CD", 2);
                        tranRecord.put("TRAN-SOURCE", "POS TERM"); tranRecord.put("TRAN-DESC", "BILL PAYMENT - ONLINE");
                        tranRecord.put("TRAN-AMT", bal);
                        tranRecord.put("TRAN-CARD-NUM", xrefRecord.get("XREF-CARD-NUM"));
                        tranRecord.put("TRAN-MERCHANT-ID", 999999999L);
                        tranRecord.put("TRAN-MERCHANT-NAME", "BILL PAYMENT");
                        tranRecord.put("TRAN-MERCHANT-CITY", "N/A"); tranRecord.put("TRAN-MERCHANT-ZIP", "N/A");
                        String ts = getCurrentTimestamp();
                        tranRecord.put("TRAN-ORIG-TS", ts); tranRecord.put("TRAN-PROC-TS", ts);
                        writeTransactFile();
                        if (!errFlgOn) {
                            accountRecord.put("ACCT-CURR-BAL", bal.subtract(bal));
                            updateAcctdatFile();
                        }
                    }
                }
            } else if ("N".equals(conf)) {
                clearCurrentScreen(); errFlgOn = true;
            } else if (conf.isEmpty()) {
                readAcctdatFile(acctId);
                if (!errFlgOn) {
                    BigDecimal bal = (BigDecimal) accountRecord.getOrDefault("ACCT-CURR-BAL", BigDecimal.ZERO);
                    curBalI = bal.toPlainString();
                    if (bal.compareTo(BigDecimal.ZERO) <= 0) {
                        errFlgOn = true; wsMessage = "You have nothing to pay..."; cursorField = "ACTIDIN";
                    } else { wsMessage = "Confirm to make a bill payment..."; cursorField = "CONFIRM"; }
                }
            } else {
                errFlgOn = true; wsMessage = "Invalid value. Valid values are (Y/N)..."; cursorField = "CONFIRM";
            }
            sendBillpayScreen();
        }
    }

    /** GET-CURRENT-TIMESTAMP */
    private String getCurrentTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        return now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.000000"));
    }

    /** RETURN-TO-PREV-SCREEN */
    private void returnToPrevScreen() {
        if (commarea.getCdemoToProgram() == null || commarea.getCdemoToProgram().isBlank()) commarea.setCdemoToProgram("COSGN00C");
        commarea.setCdemoFromTranid(WS_TRANID); commarea.setCdemoFromProgram(WS_PGMNAME); commarea.setCdemoPgmContext(0);
        xfer.xctl(commarea.getCdemoToProgram(), commarea);
    }

    /** SEND-BILLPAY-SCREEN */
    private void sendBillpayScreen() {
        populateHeaderInfo();
        Map<String,Object> d = new HashMap<>(headerData);
        d.put("ERRMSG", wsMessage); d.put("ACTIDIN", actIdIn); d.put("CURBAL", curBalI);
        d.put("CONFIRM", confirmI); d.put("CURSOR", cursorField);
        screenIO.sendMap("COBIL00", "COBIL0A", d);
    }

    /** RECEIVE-BILLPAY-SCREEN */
    private void receiveBillpayScreen() {
        Map<String,String> r = screenIO.receiveMap("COBIL00", "COBIL0A");
        actIdIn = r.getOrDefault("ACTIDIN","").trim(); curBalI = r.getOrDefault("CURBAL","").trim();
        confirmI = r.getOrDefault("CONFIRM","").trim();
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

    /** READ-ACCTDAT-FILE */
    private void readAcctdatFile(String acctId) {
        accountRecord = fileIO.read("ACCTDAT", acctId);
        int resp = fileIO.getResp();
        if (resp == 13) { errFlgOn = true; wsMessage = "Account ID NOT found..."; cursorField = "ACTIDIN"; }
        else if (resp != 0) { errFlgOn = true; wsMessage = "Unable to lookup Account..."; cursorField = "ACTIDIN"; }
    }

    /** UPDATE-ACCTDAT-FILE */
    private void updateAcctdatFile() {
        fileIO.rewrite("ACCTDAT", accountRecord);
        int resp = fileIO.getResp();
        if (resp == 13) { errFlgOn = true; wsMessage = "Account ID NOT found..."; cursorField = "ACTIDIN"; }
        else if (resp != 0) { errFlgOn = true; wsMessage = "Unable to Update Account..."; cursorField = "ACTIDIN"; }
    }

    /** READ-CXACAIX-FILE */
    private void readCxacaixFile(String acctId) {
        xrefRecord = fileIO.read("CXACAIX", acctId);
        int resp = fileIO.getResp();
        if (resp == 13) { errFlgOn = true; wsMessage = "Account ID NOT found..."; cursorField = "ACTIDIN"; }
        else if (resp != 0) { errFlgOn = true; wsMessage = "Unable to lookup XREF AIX file..."; cursorField = "ACTIDIN"; }
    }

    /** WRITE-TRANSACT-FILE */
    private void writeTransactFile() {
        fileIO.write("TRANSACT", tranRecord, String.valueOf(wsTranIdNum));
        int resp = fileIO.getResp();
        if (resp == 0) {
            initializeAllFields(); wsMessage = "Payment successful. Your Transaction ID is " + wsTranIdNum + ".";
        } else if (resp == 14 || resp == 15) {
            errFlgOn = true; wsMessage = "Tran ID already exist..."; cursorField = "ACTIDIN";
        } else {
            errFlgOn = true; wsMessage = "Unable to Add Bill pay Transaction..."; cursorField = "ACTIDIN";
        }
    }

    /** STARTBR-TRANSACT-FILE */
    private void startbrTransactFile(String key) {
        fileIO.startBrowse("TRANSACT", key);
        int resp = fileIO.getResp();
        if (resp != 0) { errFlgOn = true; wsMessage = "Unable to start browse on Transaction file..."; }
    }

    /** READPREV-TRANSACT-FILE */
    private Map<String,Object> readprevTransactFile() {
        Map<String,Object> rec = fileIO.readPrev("TRANSACT");
        int resp = fileIO.getResp();
        if (resp == 20) { return null; /* end of file */ }
        else if (resp != 0) { errFlgOn = true; wsMessage = "Unable to read Transaction file..."; }
        return rec;
    }

    /** ENDBR-TRANSACT-FILE */
    private void endbrTransactFile() {
        fileIO.endBrowse("TRANSACT");
    }

    /** CLEAR-CURRENT-SCREEN */
    private void clearCurrentScreen() { initializeAllFields(); sendBillpayScreen(); }

    /** INITIALIZE-ALL-FIELDS */
    private void initializeAllFields() {
        actIdIn = ""; curBalI = ""; confirmI = ""; wsMessage = ""; cursorField = "ACTIDIN";
    }
}
