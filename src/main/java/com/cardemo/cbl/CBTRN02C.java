package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Java translation of CBTRN02C.cbl
 * BATCH - Read daily transaction file, validate, post to transaction file,
 *         update account balances, write rejects.
 * Files: DALYTRAN(input), TRANSACT(output), XREF(input-indexed),
 *        DALYREJE(output), ACCOUNT(I-O indexed)
 */
public class CBTRN02C {

    private static final Logger LOG = LoggerFactory.getLogger(CBTRN02C.class);

    private final String dalytranPath;
    private final String transactPath;
    private final String xrefPath;
    private final String dalyrejePath;
    private final String acctPath;
    private final String tcatbalPath;

    private String dalytranStatus = "00";
    private String transactStatus = "00";
    private String xreffileStatus = "00";
    private String dalyrejeStatus = "00";
    private String acctfileStatus = "00";
    private String tcatbalfStatus = "00";
    private String ioStatus = "00";

    private int applResult = 0;
    private boolean endOfFile = false;

    private final CVTRA06Y dalytranRecord = new CVTRA06Y();
    private final CVTRA05Y tranRecord = new CVTRA05Y();
    private final CVACT01Y accountRecord = new CVACT01Y();
    private final CVACT03Y cardXrefRecord = new CVACT03Y();

    private final Map<String, String> xrefMap = new HashMap<>();
    private final Map<Long, String> acctMap = new HashMap<>();
    /** TCATBAL — keyed by acctId+typeCd+catCd → balance line */
    private final Map<String, String> tcatbalMap = new HashMap<>();
    private boolean wsCreateTrancatRec = false;

    private BufferedReader dalytranReader;
    private PrintWriter transactWriter;
    private PrintWriter dalyrejeWriter;

    private boolean applAok() { return applResult == 0; }
    private boolean applEof() { return applResult == 16; }

    public CBTRN02C(String dalytranPath, String transactPath,
                    String xrefPath, String dalyrejePath, String acctPath,
                    String tcatbalPath) {
        this.dalytranPath = dalytranPath;
        this.transactPath = transactPath;
        this.xrefPath = xrefPath;
        this.dalyrejePath = dalyrejePath;
        this.acctPath = acctPath;
        this.tcatbalPath = tcatbalPath;
    }

    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBTRN02C");
        perform0000DalytranOpen();
        perform0100TransactOpen();
        perform0200XreffileOpen();
        perform0300DalyrejeOpen();
        perform0400AcctfileOpen();
        perform0500TcatbalOpen();

        while (!endOfFile) {
            perform1000DalytranGetNext();
            if (!endOfFile) {
                perform1100ValidateTransaction();
            }
        }

        perform9000DalytranClose();
        perform9100TransactClose();
        perform9200XreffileClose();
        perform9300DalyrejeClose();
        perform9400AcctfileClose();
        perform9500TcatbalClose();
        LOG.info("END OF EXECUTION OF PROGRAM CBTRN02C");
    }

    private void perform0000DalytranOpen() {
        applResult = 8;
        try {
            dalytranReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(dalytranPath), StandardCharsets.UTF_8));
            dalytranStatus = "00"; applResult = 0;
        } catch (FileNotFoundException e) { dalytranStatus = "35"; applResult = 12; }
        if (!applAok()) { abortOpen("DAILY TRANSACTION", dalytranStatus); }
    }

    private void perform0100TransactOpen() {
        applResult = 8;
        try {
            transactWriter = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(transactPath, true), StandardCharsets.UTF_8));
            transactStatus = "00"; applResult = 0;
        } catch (FileNotFoundException e) { transactStatus = "35"; applResult = 12; }
        if (!applAok()) { abortOpen("TRANSACTION", transactStatus); }
    }

    private void perform0200XreffileOpen() {
        applResult = 8;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(xrefPath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String s = String.format("%-50s", line);
                String cardNum = s.substring(0, 16).trim();
                xrefMap.put(cardNum, line);
            }
            xreffileStatus = "00"; applResult = 0;
        } catch (IOException e) { xreffileStatus = "35"; applResult = 12; }
        if (!applAok()) { abortOpen("CROSS REFERENCE", xreffileStatus); }
    }

    private void perform0300DalyrejeOpen() {
        applResult = 8;
        try {
            dalyrejeWriter = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(dalyrejePath), StandardCharsets.UTF_8));
            dalyrejeStatus = "00"; applResult = 0;
        } catch (FileNotFoundException e) { dalyrejeStatus = "35"; applResult = 12; }
        if (!applAok()) { abortOpen("DAILY REJECTS", dalyrejeStatus); }
    }

    private void perform0400AcctfileOpen() {
        applResult = 8;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(acctPath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String s = String.format("%-300s", line);
                long acctId = parseLong(s.substring(0, 11));
                acctMap.put(acctId, line);
            }
            acctfileStatus = "00"; applResult = 0;
        } catch (IOException e) { acctfileStatus = "35"; applResult = 12; }
        if (!applAok()) { abortOpen("ACCOUNT MASTER", acctfileStatus); }
    }

    private void perform1000DalytranGetNext() {
        try {
            String line = dalytranReader.readLine();
            if (line == null) { dalytranStatus = "10"; }
            else { dalytranStatus = "00"; parseDalytranRecord(line); }
        } catch (IOException e) { dalytranStatus = "99"; }

        if ("00".equals(dalytranStatus)) { applResult = 0; }
        else if ("10".equals(dalytranStatus)) { applResult = 16; }
        else { applResult = 12; }

        if (applAok()) { /* CONTINUE */ }
        else if (applEof()) { endOfFile = true; }
        else {
            LOG.error("ERROR READING DAILY TRANSACTION FILE");
            ioStatus = dalytranStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1500-VALIDATE-TRAN — master validation paragraph */
    private int wsValidationFailReason = 0;
    private String wsValidationFailReasonDesc = "";

    private void perform1500ValidateTran() {
        wsValidationFailReason = 0;
        wsValidationFailReasonDesc = "";
        perform1500ALookupXref();
        if (wsValidationFailReason == 0) {
            perform1500BLookupAcct();
        }
    }

    /** 1500-A-LOOKUP-XREF */
    private void perform1500ALookupXref() {
        String cardNum = dalytranRecord.getDalytranCardNum().trim();
        String xrefLine = xrefMap.get(cardNum);
        if (xrefLine == null) {
            wsValidationFailReason = 100;
            wsValidationFailReasonDesc = "INVALID CARD NUMBER FOUND";
        } else {
            String xs = String.format("%-50s", xrefLine);
            xrefAcctId = parseLong(xs.substring(16, 27));
        }
    }

    /** 1500-B-LOOKUP-ACCT */
    private void perform1500BLookupAcct() {
        String acctLine = acctMap.get(xrefAcctId);
        if (acctLine == null) {
            wsValidationFailReason = 101;
            wsValidationFailReasonDesc = "ACCOUNT RECORD NOT FOUND";
            return;
        }
        parseAccountRecord(acctLine);

        // COMPUTE WS-TEMP-BAL = ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT
        BigDecimal wsTempBal = accountRecord.getAcctCurrCycCredit()
                .subtract(accountRecord.getAcctCurrCycDebit())
                .add(dalytranRecord.getDalytranAmt());
        if (accountRecord.getAcctCreditLimit().compareTo(wsTempBal) < 0) {
            wsValidationFailReason = 102;
            wsValidationFailReasonDesc = "OVERLIMIT TRANSACTION";
        }
        // Check expiration
        String acctExpDate = accountRecord.getAcctExpiraionDate().trim();
        String tranOrigTs = dalytranRecord.getDalytranOrigTs().trim();
        String tranDate = tranOrigTs.length() >= 10 ? tranOrigTs.substring(0, 10) : tranOrigTs;
        if (acctExpDate.compareTo(tranDate) < 0) {
            wsValidationFailReason = 103;
            wsValidationFailReasonDesc = "TRANSACTION RECEIVED AFTER ACCT EXPIRATION";
        }
    }

    private long xrefAcctId = 0;

    /** 1100-VALIDATE-TRANSACTION — orchestrator matching COBOL flow */
    private void perform1100ValidateTransaction() {
        perform1500ValidateTran();
        if (wsValidationFailReason != 0) {
            perform2500WriteRejectRec();
            return;
        }
        perform2000PostTransaction();
    }

    /** 2000-POST-TRANSACTION */
    private void perform2000PostTransaction() {
        tranRecord.setTranId(dalytranRecord.getDalytranId());
        tranRecord.setTranTypeCd(dalytranRecord.getDalytranTypeCd());
        tranRecord.setTranCatCd(dalytranRecord.getDalytranCatCd());
        tranRecord.setTranSource(dalytranRecord.getDalytranSource());
        tranRecord.setTranDesc(dalytranRecord.getDalytranDesc());
        tranRecord.setTranAmt(dalytranRecord.getDalytranAmt());
        tranRecord.setTranMerchantId(dalytranRecord.getDalytranMerchantId());
        tranRecord.setTranMerchantName(dalytranRecord.getDalytranMerchantName());
        tranRecord.setTranMerchantCity(dalytranRecord.getDalytranMerchantCity());
        tranRecord.setTranMerchantZip(dalytranRecord.getDalytranMerchantZip());
        tranRecord.setTranCardNum(dalytranRecord.getDalytranCardNum());
        tranRecord.setTranOrigTs(dalytranRecord.getDalytranOrigTs());
        String ts = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd-HH.mm.ss.SS")) + "0000";
        tranRecord.setTranProcTs(ts);

        perform2700UpdateTcatbal(xrefAcctId);
        perform2800UpdateAccountRec();
        perform2900WriteTransactionFile();
    }

    /** 2500-WRITE-REJECT-REC */
    private void perform2500WriteRejectRec() {
        String rejectRecord = serializeDalytranRecord()
                + " " + wsValidationFailReason + " " + wsValidationFailReasonDesc;
        dalyrejeWriter.println(rejectRecord);
        dalyrejeWriter.flush();
    }

    /** 2800-UPDATE-ACCOUNT-REC — REWRITE account with updated balances */
    private void perform2800UpdateAccountRec() {
        BigDecimal tranAmt = dalytranRecord.getDalytranAmt();
        accountRecord.setAcctCurrBal(accountRecord.getAcctCurrBal().add(tranAmt));
        if (tranAmt.compareTo(BigDecimal.ZERO) >= 0) {
            accountRecord.setAcctCurrCycCredit(
                    accountRecord.getAcctCurrCycCredit().add(tranAmt));
        } else {
            accountRecord.setAcctCurrCycDebit(
                    accountRecord.getAcctCurrCycDebit().add(tranAmt));
        }
        acctMap.put(xrefAcctId, serializeAccountRecord());
    }

    /** 2900-WRITE-TRANSACTION-FILE */
    private void perform2900WriteTransactionFile() {
        applResult = 8;
        transactWriter.println(serializeTranRecord());
        transactWriter.flush();
        transactStatus = "00";
        applResult = 0;
        if (!applAok()) {
            LOG.error("ERROR WRITING TO TRANSACTION FILE");
            ioStatus = transactStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    // --- CLOSE paragraphs ---
    private void perform9000DalytranClose() {
        try { if (dalytranReader != null) dalytranReader.close(); } catch (IOException e) { /* ignore */ }
    }
    private void perform9100TransactClose() {
        if (transactWriter != null) transactWriter.close();
    }
    private void perform9200XreffileClose() { /* loaded in memory */ }
    private void perform9300DalyrejeClose() {
        if (dalyrejeWriter != null) dalyrejeWriter.close();
    }
    private void perform9400AcctfileClose() {
        // Write back modified accounts
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(acctPath), StandardCharsets.UTF_8))) {
            for (String rec : acctMap.values()) { w.println(rec); }
        } catch (IOException e) {
            LOG.error("ERROR WRITING BACK ACCOUNT FILE");
        }
    }

    /** 0500-TCATBALF-OPEN — Open transaction category balance file */
    private void perform0500TcatbalOpen() {
        applResult = 8;
        try {
            File f = new File(tcatbalPath);
            if (f.exists()) {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(
                        new FileInputStream(f), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        if (line.length() >= 26) {
                            String key = line.substring(0, 26).trim(); // acctId(11)+typeCd(2)+catCd(4)+filler
                            tcatbalMap.put(key, line);
                        }
                    }
                }
            }
            tcatbalfStatus = "00"; applResult = 0;
        } catch (IOException e) { tcatbalfStatus = "35"; applResult = 12; }
        if (!applAok()) { abortOpen("TCATBAL", tcatbalfStatus); }
    }

    /** 2700-UPDATE-TCATBAL — Update transaction category balance record */
    private void perform2700UpdateTcatbal(long acctId) {
        String typeCd = dalytranRecord.getDalytranTypeCd();
        int catCd = dalytranRecord.getDalytranCatCd();
        String key = String.format("%011d%-2s%04d", acctId, typeCd, catCd);
        String existing = tcatbalMap.get(key);
        BigDecimal tranAmt = dalytranRecord.getDalytranAmt();
        if (existing != null && existing.length() >= 38) {
            // READ existing — update balance
            BigDecimal bal = parseDec(existing.substring(26, 38));
            bal = bal.add(tranAmt);
            tcatbalMap.put(key, String.format("%-26s%012.2f", key, bal));
        } else {
            // Record not found — create new (COBOL: WRITE FD-TRAN-CAT-BAL-RECORD)
            tcatbalMap.put(key, String.format("%-26s%012.2f", key, tranAmt));
        }
    }

    /** 9500-TCATBALF-CLOSE — Write back and close TCATBAL file */
    private void perform9500TcatbalClose() {
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(tcatbalPath), StandardCharsets.UTF_8))) {
            for (String rec : tcatbalMap.values()) { w.println(rec); }
        } catch (IOException e) {
            LOG.error("ERROR WRITING BACK TCATBAL FILE");
        }
    }

    private void abortOpen(String name, String status) {
        LOG.error("ERROR OPENING {} FILE STATUS:{}", name, status);
        ioStatus = status;
        perform9910DisplayIoStatus(); perform9999AbendProgram();
    }

    private void perform9999AbendProgram() {
        LOG.error("ABENDING PROGRAM");
        throw new RuntimeException("CBTRN02C ABEND - ABCODE 999");
    }

    private void perform9910DisplayIoStatus() {
        String stat1 = ioStatus.length() > 0 ? ioStatus.substring(0, 1) : "0";
        String stat2 = ioStatus.length() > 1 ? ioStatus.substring(1, 2) : "0";
        boolean isNumeric;
        try { Integer.parseInt(ioStatus); isNumeric = true; }
        catch (NumberFormatException e) { isNumeric = false; }
        String ioStatus04;
        if (!isNumeric || "9".equals(stat1)) {
            int binaryVal = stat2.charAt(0);
            ioStatus04 = stat1 + String.format("%03d", binaryVal);
        } else { ioStatus04 = "00" + ioStatus; }
        LOG.info("FILE STATUS IS: NNNN{}", ioStatus04);
    }

    // --- Parse/serialize helpers ---
    private void parseDalytranRecord(String line) {
        String s = String.format("%-350s", line);
        dalytranRecord.setDalytranId(s.substring(0, 16));
        dalytranRecord.setDalytranTypeCd(s.substring(16, 18));
        dalytranRecord.setDalytranCatCd(parseInt(s.substring(18, 22)));
        dalytranRecord.setDalytranSource(s.substring(22, 32));
        dalytranRecord.setDalytranDesc(s.substring(32, 132));
        dalytranRecord.setDalytranAmt(parseDec(s.substring(132, 144)));
        dalytranRecord.setDalytranMerchantId(parseInt(s.substring(144, 153)));
        dalytranRecord.setDalytranMerchantName(s.substring(153, 203));
        dalytranRecord.setDalytranMerchantCity(s.substring(203, 253));
        dalytranRecord.setDalytranMerchantZip(s.substring(253, 263));
        dalytranRecord.setDalytranCardNum(s.substring(263, 279));
        dalytranRecord.setDalytranOrigTs(s.substring(279, 305));
        dalytranRecord.setDalytranProcTs(s.substring(305, 331));
    }

    private void parseAccountRecord(String line) {
        String s = String.format("%-300s", line);
        accountRecord.setAcctId(parseLong(s.substring(0, 11)));
        accountRecord.setAcctActiveStatus(s.substring(11, 12));
        accountRecord.setAcctCurrBal(parseDec(s.substring(12, 24)));
        accountRecord.setAcctCreditLimit(parseDec(s.substring(24, 36)));
        accountRecord.setAcctCashCreditLimit(parseDec(s.substring(36, 48)));
        accountRecord.setAcctOpenDate(s.substring(48, 58));
        accountRecord.setAcctExpiraionDate(s.substring(58, 68));
        accountRecord.setAcctReissueDate(s.substring(68, 78));
        accountRecord.setAcctCurrCycCredit(parseDec(s.substring(78, 90)));
        accountRecord.setAcctCurrCycDebit(parseDec(s.substring(90, 102)));
        accountRecord.setAcctAddrZip(s.substring(102, 112));
        accountRecord.setAcctGroupId(s.substring(112, 122));
    }

    private String serializeAccountRecord() {
        return String.format("%011d%-1s%012.2f%012.2f%012.2f%-10s%-10s%-10s%012.2f%012.2f%-10s%-10s",
                accountRecord.getAcctId(), accountRecord.getAcctActiveStatus(),
                accountRecord.getAcctCurrBal(), accountRecord.getAcctCreditLimit(),
                accountRecord.getAcctCashCreditLimit(), accountRecord.getAcctOpenDate(),
                accountRecord.getAcctExpiraionDate(), accountRecord.getAcctReissueDate(),
                accountRecord.getAcctCurrCycCredit(), accountRecord.getAcctCurrCycDebit(),
                accountRecord.getAcctAddrZip(), accountRecord.getAcctGroupId());
    }

    private String serializeTranRecord() {
        return String.format("%-16s%-2s%04d%-10s%-100s%012.2f%09d%-50s%-50s%-10s%-16s%-26s%-26s",
                tranRecord.getTranId(), tranRecord.getTranTypeCd(),
                tranRecord.getTranCatCd(), tranRecord.getTranSource(),
                tranRecord.getTranDesc(), tranRecord.getTranAmt(),
                tranRecord.getTranMerchantId(), tranRecord.getTranMerchantName(),
                tranRecord.getTranMerchantCity(), tranRecord.getTranMerchantZip(),
                tranRecord.getTranCardNum(), tranRecord.getTranOrigTs(),
                tranRecord.getTranProcTs());
    }

    private String serializeDalytranRecord() {
        return String.format("%-16s%-2s%04d%-10s%-100s%012.2f%09d%-50s%-50s%-10s%-16s%-26s%-26s",
                dalytranRecord.getDalytranId(), dalytranRecord.getDalytranTypeCd(),
                dalytranRecord.getDalytranCatCd(), dalytranRecord.getDalytranSource(),
                dalytranRecord.getDalytranDesc(), dalytranRecord.getDalytranAmt(),
                dalytranRecord.getDalytranMerchantId(), dalytranRecord.getDalytranMerchantName(),
                dalytranRecord.getDalytranMerchantCity(), dalytranRecord.getDalytranMerchantZip(),
                dalytranRecord.getDalytranCardNum(), dalytranRecord.getDalytranOrigTs(),
                dalytranRecord.getDalytranProcTs());
    }

    private BigDecimal parseDec(String s) {
        try { return new BigDecimal(s.trim()); } catch (Exception e) { return BigDecimal.ZERO; }
    }
    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0L; }
    }
    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
}
