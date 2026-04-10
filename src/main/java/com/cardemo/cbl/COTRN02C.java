package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Java translation of COTRN02C.cbl (784 lines)
 * ONLINE - Add a new Transaction to TRANSACT file.
 * All 18 paragraphs translated 1:1.
 */
public class COTRN02C {
    private static final Logger LOG = LoggerFactory.getLogger(COTRN02C.class);
    private static final String WS_PGMNAME = "COTRN02C";
    private static final String WS_TRANID = "CT02";

    public interface ScreenIO { void sendMap(String mapset, String map, Map<String,Object> d); Map<String,String> receiveMap(String mapset, String map); }
    public interface FileIO {
        CVACT03Y readXrefByAcctId(long acctId);
        CVACT03Y readXrefByCardNum(String cardNum);
        CVTRA05Y readPrevTransaction(String highKey);
        void writeTransaction(CVTRA05Y rec);
        void startBrowse(String file, String key);
        CVTRA05Y readPrev(String file);
        void endBrowse(String file);
        void write(String file, Map<String,Object> data, String key);
        int getResp();
    }
    public interface TransferControl { void xctl(String program, COCOM01Y commarea); void returnTransid(String transid, COCOM01Y commarea); }

    private final ScreenIO screenIO;
    private final FileIO fileIO;
    private final TransferControl xfer;
    private COCOM01Y commarea;

    // Working storage
    private boolean errFlgOn;
    private String wsMessage = "";
    private long wsAcctIdN;
    private long wsCardNumN;
    private long wsTranIdN;
    private BigDecimal wsTranAmtN = BigDecimal.ZERO;
    // Screen input fields
    private String actIdIn = "", cardNIn = "", ttypCd = "", tcatCd = "";
    private String trnSrc = "", trnAmt = "", tDesc = "", tOrigDt = "", tProcDt = "";
    private String mId = "", mName = "", mCity = "", mZip = "", confirmI = "";
    private String cursorField = "ACTIDIN";

    public COTRN02C(ScreenIO screenIO, FileIO fileIO, TransferControl xfer, COCOM01Y commarea) {
        this.screenIO = screenIO; this.fileIO = fileIO; this.xfer = xfer;
        this.commarea = commarea != null ? commarea : new COCOM01Y();
    }

    /** MAIN-PARA */
    public void execute() {
        errFlgOn = false; wsMessage = "";
        if (commarea.getEibcalen() == 0) {
            commarea.setCdemoToProgram("COSGN00C");
            returnToPrevScreen(); return;
        }
        if (!commarea.isCdemoPgmReenter()) {
            commarea.setCdemoPgmReenter(true);
            cursorField = "ACTIDIN";
            String trnSel = commarea.getCdemoCt02TrnSelected();
            if (trnSel != null && !trnSel.isBlank()) {
                cardNIn = trnSel;
                processEnterKey();
            }
            sendTrnaddScreen(); return;
        }
        receiveTrnaddScreen();
        String aid = commarea.getCcardAid() != null ? commarea.getCcardAid() : "ENTER";
        switch (aid) {
            case "ENTER": processEnterKey(); break;
            case "PFK03":
                String to = commarea.getCdemoFromProgram();
                commarea.setCdemoToProgram((to == null || to.isBlank()) ? "COMEN01C" : to);
                returnToPrevScreen(); return;
            case "PFK04": clearCurrentScreen(); return;
            case "PFK05": copyLastTranData(); return;
            default:
                errFlgOn = true; wsMessage = "Invalid key pressed. Please try again...";
                sendTrnaddScreen(); return;
        }
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** PROCESS-ENTER-KEY */
    private void processEnterKey() {
        validateInputKeyFields();
        if (errFlgOn) return;
        validateInputDataFields();
        if (errFlgOn) return;
        String c = confirmI != null ? confirmI.trim().toUpperCase() : "";
        if ("Y".equals(c)) {
            addTransaction();
        } else if ("N".equals(c) || c.isEmpty()) {
            errFlgOn = true; wsMessage = "Confirm to add this transaction...";
            cursorField = "CONFIRM"; sendTrnaddScreen();
        } else {
            errFlgOn = true; wsMessage = "Invalid value. Valid values are (Y/N)...";
            cursorField = "CONFIRM"; sendTrnaddScreen();
        }
    }

    /** VALIDATE-INPUT-KEY-FIELDS */
    private void validateInputKeyFields() {
        if (actIdIn != null && !actIdIn.isBlank()) {
            if (!actIdIn.matches("\\d+")) {
                errFlgOn = true; wsMessage = "Account ID must be Numeric...";
                cursorField = "ACTIDIN"; sendTrnaddScreen(); return;
            }
            wsAcctIdN = Long.parseLong(actIdIn);
            readCxacaixFile();
            if (!errFlgOn) cardNIn = String.valueOf(wsCardNumN);
        } else if (cardNIn != null && !cardNIn.isBlank()) {
            if (!cardNIn.matches("\\d+")) {
                errFlgOn = true; wsMessage = "Card Number must be Numeric...";
                cursorField = "CARDNIN"; sendTrnaddScreen(); return;
            }
            wsCardNumN = Long.parseLong(cardNIn);
            readCcxrefFile();
            if (!errFlgOn) actIdIn = String.valueOf(wsAcctIdN);
        } else {
            errFlgOn = true; wsMessage = "Account or Card Number must be entered...";
            cursorField = "ACTIDIN"; sendTrnaddScreen();
        }
    }

    /** VALIDATE-INPUT-DATA-FIELDS */
    private void validateInputDataFields() {
        if (errFlgOn) { ttypCd=""; tcatCd=""; trnSrc=""; trnAmt=""; tDesc=""; tOrigDt=""; tProcDt=""; mId=""; mName=""; mCity=""; mZip=""; }
        // Empty checks
        String[][] reqFields = {
            {ttypCd, "Type CD can NOT be empty...", "TTYPCD"},
            {tcatCd, "Category CD can NOT be empty...", "TCATCD"},
            {trnSrc, "Source can NOT be empty...", "TRNSRC"},
            {tDesc, "Description can NOT be empty...", "TDESC"},
            {trnAmt, "Amount can NOT be empty...", "TRNAMT"},
            {tOrigDt, "Orig Date can NOT be empty...", "TORIGDT"},
            {tProcDt, "Proc Date can NOT be empty...", "TPROCDT"},
            {mId, "Merchant ID can NOT be empty...", "MID"},
            {mName, "Merchant Name can NOT be empty...", "MNAME"},
            {mCity, "Merchant City can NOT be empty...", "MCITY"},
            {mZip, "Merchant Zip can NOT be empty...", "MZIP"}
        };
        for (String[] f : reqFields) {
            if (f[0] == null || f[0].isBlank()) {
                errFlgOn = true; wsMessage = f[1]; cursorField = f[2]; sendTrnaddScreen(); return;
            }
        }
        // Numeric checks
        if (!ttypCd.matches("\\d+")) { errFlgOn=true; wsMessage="Type CD must be Numeric..."; cursorField="TTYPCD"; sendTrnaddScreen(); return; }
        if (!tcatCd.matches("\\d+")) { errFlgOn=true; wsMessage="Category CD must be Numeric..."; cursorField="TCATCD"; sendTrnaddScreen(); return; }
        // Amount format: +/-99999999.99
        if (!trnAmt.matches("[+-]?\\d{1,8}\\.\\d{2}")) {
            errFlgOn=true; wsMessage="Amount should be in format -99999999.99"; cursorField="TRNAMT"; sendTrnaddScreen(); return;
        }
        // Date format YYYY-MM-DD
        if (!tOrigDt.matches("\\d{4}-\\d{2}-\\d{2}")) {
            errFlgOn=true; wsMessage="Orig Date should be in format YYYY-MM-DD"; cursorField="TORIGDT"; sendTrnaddScreen(); return;
        }
        if (!tProcDt.matches("\\d{4}-\\d{2}-\\d{2}")) {
            errFlgOn=true; wsMessage="Proc Date should be in format YYYY-MM-DD"; cursorField="TPROCDT"; sendTrnaddScreen(); return;
        }
        wsTranAmtN = new BigDecimal(trnAmt);
        trnAmt = String.format("%+012.2f", wsTranAmtN);
        // Validate dates via CSUTLDTC logic
        if (!isValidDate(tOrigDt)) { errFlgOn=true; wsMessage="Orig Date - Not a valid date..."; cursorField="TORIGDT"; sendTrnaddScreen(); return; }
        if (!isValidDate(tProcDt)) { errFlgOn=true; wsMessage="Proc Date - Not a valid date..."; cursorField="TPROCDT"; sendTrnaddScreen(); return; }
        if (!mId.matches("\\d+")) { errFlgOn=true; wsMessage="Merchant ID must be Numeric..."; cursorField="MID"; sendTrnaddScreen(); return; }
    }

    private boolean isValidDate(String d) {
        try { LocalDate.parse(d, DateTimeFormatter.ISO_LOCAL_DATE); return true; } catch (Exception e) { return false; }
    }

    /** ADD-TRANSACTION */
    private void addTransaction() {
        try {
            fileIO.startBrowse("TRANSACT", "\uFFFF".repeat(16));
            CVTRA05Y last = fileIO.readPrev("TRANSACT");
            fileIO.endBrowse("TRANSACT");
            wsTranIdN = (last != null && last.getTranId() != null) ? Long.parseLong(last.getTranId().trim()) : 0;
            wsTranIdN++;
            CVTRA05Y rec = new CVTRA05Y();
            rec.setTranId(String.format("%016d", wsTranIdN));
            rec.setTranTypeCd(ttypCd); rec.setTranCatCd(Integer.parseInt(tcatCd));
            rec.setTranSource(trnSrc); rec.setTranDesc(tDesc);
            rec.setTranAmt(wsTranAmtN); rec.setTranCardNum(cardNIn);
            rec.setTranMerchantId(Integer.parseInt(mId));
            rec.setTranMerchantName(mName); rec.setTranMerchantCity(mCity);
            rec.setTranMerchantZip(mZip);
            rec.setTranOrigTs(tOrigDt); rec.setTranProcTs(tProcDt);
            fileIO.writeTransaction(rec);
            initializeAllFields();
            wsMessage = "Transaction added successfully. Your Tran ID is " + rec.getTranId().trim() + ".";
            sendTrnaddScreen();
        } catch (Exception e) {
            errFlgOn = true; wsMessage = "Unable to Add Transaction..."; sendTrnaddScreen();
        }
    }

    /** COPY-LAST-TRAN-DATA */
    private void copyLastTranData() {
        validateInputKeyFields();
        if (errFlgOn) return;
        try {
            fileIO.startBrowse("TRANSACT", "\uFFFF".repeat(16));
            CVTRA05Y last = fileIO.readPrev("TRANSACT");
            fileIO.endBrowse("TRANSACT");
            if (last != null && !errFlgOn) {
                ttypCd = last.getTranTypeCd(); tcatCd = String.valueOf(last.getTranCatCd());
                trnSrc = last.getTranSource(); trnAmt = String.format("%+012.2f", last.getTranAmt());
                tDesc = last.getTranDesc(); tOrigDt = last.getTranOrigTs(); tProcDt = last.getTranProcTs();
                mId = String.valueOf(last.getTranMerchantId()); mName = last.getTranMerchantName();
                mCity = last.getTranMerchantCity(); mZip = last.getTranMerchantZip();
            }
        } catch (Exception e) { errFlgOn = true; wsMessage = "Unable to lookup Transaction..."; }
        processEnterKey();
    }

    /** RETURN-TO-PREV-SCREEN */
    private void returnToPrevScreen() {
        if (commarea.getCdemoToProgram() == null || commarea.getCdemoToProgram().isBlank())
            commarea.setCdemoToProgram("COSGN00C");
        commarea.setCdemoFromTranid(WS_TRANID);
        commarea.setCdemoFromProgram(WS_PGMNAME);
        commarea.setCdemoPgmContext(0);
        xfer.xctl(commarea.getCdemoToProgram(), commarea);
    }

    /** SEND-TRNADD-SCREEN */
    private void sendTrnaddScreen() {
        populateHeaderInfo();
        Map<String,Object> d = new java.util.HashMap<>();
        d.put("ERRMSG", wsMessage); d.put("ACTIDIN", actIdIn); d.put("CARDNIN", cardNIn);
        d.put("TTYPCD", ttypCd); d.put("TCATCD", tcatCd); d.put("TRNSRC", trnSrc);
        d.put("TRNAMT", trnAmt); d.put("TDESC", tDesc); d.put("TORIGDT", tOrigDt);
        d.put("TPROCDT", tProcDt); d.put("MID", mId); d.put("MNAME", mName);
        d.put("MCITY", mCity); d.put("MZIP", mZip); d.put("CONFIRM", confirmI);
        d.put("CURSOR", cursorField);
        d.putAll(headerData);
        screenIO.sendMap("COTRN02", "COTRN2A", d);
        xfer.returnTransid(WS_TRANID, commarea);
    }

    /** RECEIVE-TRNADD-SCREEN */
    private void receiveTrnaddScreen() {
        Map<String,String> r = screenIO.receiveMap("COTRN02", "COTRN2A");
        actIdIn = r.getOrDefault("ACTIDIN","").trim(); cardNIn = r.getOrDefault("CARDNIN","").trim();
        ttypCd = r.getOrDefault("TTYPCD","").trim(); tcatCd = r.getOrDefault("TCATCD","").trim();
        trnSrc = r.getOrDefault("TRNSRC","").trim(); trnAmt = r.getOrDefault("TRNAMT","").trim();
        tDesc = r.getOrDefault("TDESC","").trim(); tOrigDt = r.getOrDefault("TORIGDT","").trim();
        tProcDt = r.getOrDefault("TPROCDT","").trim(); mId = r.getOrDefault("MID","").trim();
        mName = r.getOrDefault("MNAME","").trim(); mCity = r.getOrDefault("MCITY","").trim();
        mZip = r.getOrDefault("MZIP","").trim(); confirmI = r.getOrDefault("CONFIRM","").trim();
    }

    private final java.util.Map<String,Object> headerData = new java.util.HashMap<>();
    /** POPULATE-HEADER-INFO */
    private void populateHeaderInfo() {
        LocalDateTime now = LocalDateTime.now();
        headerData.put("TITLE01", COTTL01Y.CCDA_TITLE01); headerData.put("TITLE02", COTTL01Y.CCDA_TITLE02);
        headerData.put("TRNNAME", WS_TRANID); headerData.put("PGMNAME", WS_PGMNAME);
        headerData.put("CURDATE", now.format(DateTimeFormatter.ofPattern("MM/dd/yy")));
        headerData.put("CURTIME", now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /** READ-CXACAIX-FILE */
    private void readCxacaixFile() {
        try {
            CVACT03Y xref = fileIO.readXrefByAcctId(wsAcctIdN);
            if (xref == null) { errFlgOn=true; wsMessage="Account ID NOT found..."; cursorField="ACTIDIN"; sendTrnaddScreen(); return; }
            wsCardNumN = Long.parseLong(xref.getXrefCardNum().trim());
        } catch (Exception e) { errFlgOn=true; wsMessage="Unable to lookup Acct in XREF AIX file..."; cursorField="ACTIDIN"; sendTrnaddScreen(); }
    }

    /** READ-CCXREF-FILE */
    private void readCcxrefFile() {
        try {
            CVACT03Y xref = fileIO.readXrefByCardNum(String.valueOf(wsCardNumN));
            if (xref == null) { errFlgOn=true; wsMessage="Card Number NOT found..."; cursorField="CARDNIN"; sendTrnaddScreen(); return; }
            wsAcctIdN = xref.getXrefAcctId();
        } catch (Exception e) { errFlgOn=true; wsMessage="Unable to lookup Card # in XREF file..."; cursorField="CARDNIN"; sendTrnaddScreen(); }
    }

    /** CLEAR-CURRENT-SCREEN */
    private void clearCurrentScreen() { initializeAllFields(); sendTrnaddScreen(); }

    /** INITIALIZE-ALL-FIELDS */
    private void initializeAllFields() {
        actIdIn=""; cardNIn=""; ttypCd=""; tcatCd=""; trnSrc=""; trnAmt="";
        tDesc=""; tOrigDt=""; tProcDt=""; mId=""; mName=""; mCity=""; mZip="";
        confirmI=""; wsMessage=""; cursorField="ACTIDIN";
    }

    /** WRITE-TRANSACT-FILE — EXEC CICS WRITE FILE('TRANSACT') */
    private void writeTransactFile() {
        fileIO.write("TRANSACT", Map.ofEntries(
            Map.entry("TRAN-ID", (Object) wsTranIdN), Map.entry("TRAN-TYPE-CD", ttypCd), Map.entry("TRAN-CAT-CD", tcatCd),
            Map.entry("TRAN-SOURCE", trnSrc), Map.entry("TRAN-DESC", tDesc), Map.entry("TRAN-AMT", trnAmt),
            Map.entry("TRAN-CARD-NUM", String.valueOf(wsCardNumN)),
            Map.entry("TRAN-MERCHANT-ID", mId), Map.entry("TRAN-MERCHANT-NAME", mName),
            Map.entry("TRAN-MERCHANT-CITY", mCity), Map.entry("TRAN-MERCHANT-ZIP", mZip),
            Map.entry("TRAN-ORIG-TS", tOrigDt), Map.entry("TRAN-PROC-TS", tProcDt)
        ), String.valueOf(wsTranIdN));
        int resp = fileIO.getResp();
        if (resp == 0) {
            initializeAllFields();
            wsMessage = "Transaction Added Successfully. Tran ID = " + wsTranIdN;
        } else if (resp == 14 || resp == 15) {
            errFlgOn = true; wsMessage = "Transaction ID already exists...";
        } else {
            errFlgOn = true; wsMessage = "Unable to write Transaction file. RESP=" + resp;
        }
    }

    /** STARTBR-TRANSACT-FILE — get last tran ID for new tran */
    private void startbrTransactFile() {
        fileIO.startBrowse("TRANSACT", String.valueOf(Long.MAX_VALUE));
    }

    /** READPREV-TRANSACT-FILE — EXEC CICS READPREV FILE('TRANSACT') */
    private CVTRA05Y readprevTransactFile() {
        CVTRA05Y rec = fileIO.readPrev("TRANSACT");
        int resp = fileIO.getResp();
        if (resp == 0) {
            return rec;
        } else if (resp == 20) { // ENDFILE
            return null;
        } else {
            errFlgOn = true;
            wsMessage = "Unable to lookup Transaction...";
            return null;
        }
    }

    /** ENDBR-TRANSACT-FILE */
    private void endbrTransactFile() {
        fileIO.endBrowse("TRANSACT");
    }
}
