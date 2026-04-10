package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Java translation of CBACT04C.cbl - Interest Calculator.
 * 5 files: TCATBAL(input), XREF(input), DISCGRP(input),
 *          ACCOUNT(I-O), TRANSACT(output).
 * All COBOL paragraphs translated 1:1.
 */
public class CBACT04C {

    private static final Logger LOG = LoggerFactory.getLogger(CBACT04C.class);

    // File paths (DD names)
    private final String tcatbalPath;
    private final String xrefPath;
    private final String discgrpPath;
    private final String acctPath;
    private final String transactPath;
    private final String parmDate;

    // File statuses
    private String tcatbalfStatus = "00";
    private String xreffileStatus = "00";
    private String discgrpStatus = "00";
    private String acctfileStatus = "00";
    private String tranfileStatus = "00";
    private String ioStatus = "00";

    // Working storage
    private int applResult = 0;
    private boolean endOfFile = false;
    private String wsLastAcctNum = "";
    private BigDecimal wsMonthlyInt = BigDecimal.ZERO;
    private BigDecimal wsTotalInt = BigDecimal.ZERO;
    private boolean wsFirstTime = true;
    private int wsRecordCount = 0;
    private int wsTranidSuffix = 0;

    // Data records (COPY books)
    private final CVACT01Y accountRecord = new CVACT01Y();
    private final CVACT03Y cardXrefRecord = new CVACT03Y();
    private final CVTRA05Y tranRecord = new CVTRA05Y();

    // TRAN-CAT-BAL fields
    private long trancatAcctId;
    private String trancatTypeCd = "";
    private int trancatCd;
    private BigDecimal tranCatBal = BigDecimal.ZERO;

    // DIS-GROUP fields
    private BigDecimal disIntRate = BigDecimal.ZERO;

    // Indexed file simulations (Map-based for random access)
    private final Map<Long, String> acctFileMap = new HashMap<>();
    private final Map<Long, String> xrefByAcctMap = new HashMap<>();
    private final Map<String, String> discgrpMap = new HashMap<>();

    // Sequential file I/O
    private BufferedReader tcatbalReader;
    private PrintWriter transactWriter;

    private boolean applAok() { return applResult == 0; }
    private boolean applEof() { return applResult == 16; }

    public CBACT04C(String tcatbalPath, String xrefPath, String discgrpPath,
                    String acctPath, String transactPath, String parmDate) {
        this.tcatbalPath = tcatbalPath;
        this.xrefPath = xrefPath;
        this.discgrpPath = discgrpPath;
        this.acctPath = acctPath;
        this.transactPath = transactPath;
        this.parmDate = parmDate != null ? parmDate : "2024-01-01";
    }

    /** PROCEDURE DIVISION */
    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBACT04C");
        perform0000TcatbalfOpen();
        perform0100XreffileOpen();
        perform0200DiscgrpOpen();
        perform0300AcctfileOpen();
        perform0400TranfileOpen();

        while (!endOfFile) {
            if (!endOfFile) {
                perform1000TcatbalfGetNext();
                if (!endOfFile) {
                    wsRecordCount++;
                    LOG.info("TRAN-CAT-BAL: acct={} type={} cat={} bal={}",
                            trancatAcctId, trancatTypeCd, trancatCd, tranCatBal);
                    String currentAcct = String.valueOf(trancatAcctId);
                    if (!currentAcct.equals(wsLastAcctNum)) {
                        if (!wsFirstTime) {
                            perform1050UpdateAccount();
                        } else {
                            wsFirstTime = false;
                        }
                        wsTotalInt = BigDecimal.ZERO;
                        wsLastAcctNum = currentAcct;
                        perform1100GetAcctData(trancatAcctId);
                        perform1110GetXrefData(trancatAcctId);
                    }
                    String discKey = accountRecord.getAcctGroupId().trim()
                            + trancatTypeCd + String.format("%04d", trancatCd);
                    perform1200GetInterestRate(discKey);
                    if (disIntRate.compareTo(BigDecimal.ZERO) != 0) {
                        perform1300ComputeInterest();
                        perform1400ComputeFees();
                    }
                }
            } else {
                perform1050UpdateAccount();
            }
        }

        perform9000TcatbalfClose();
        perform9100XreffileClose();
        perform9200DiscgrpClose();
        perform9300AcctfileClose();
        perform9400TranfileClose();
        LOG.info("END OF EXECUTION OF PROGRAM CBACT04C");
    }

    /** 0000-TCATBALF-OPEN */
    private void perform0000TcatbalfOpen() {
        applResult = 8;
        try {
            tcatbalReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(tcatbalPath), StandardCharsets.UTF_8));
            tcatbalfStatus = "00"; applResult = 0;
        } catch (FileNotFoundException e) {
            tcatbalfStatus = "35"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING TRANSACTION CATEGORY BALANCE");
            ioStatus = tcatbalfStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 0100-XREFFILE-OPEN - load indexed xref into map */
    private void perform0100XreffileOpen() {
        applResult = 8;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(xrefPath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String s = String.format("%-50s", line);
                long acctId = parseLong(s.substring(16, 27));
                xrefByAcctMap.put(acctId, line);
            }
            xreffileStatus = "00"; applResult = 0;
        } catch (IOException e) {
            xreffileStatus = "35"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING CROSS REF FILE {}", xreffileStatus);
            ioStatus = xreffileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 0200-DISCGRP-OPEN - load indexed discgrp into map */
    private void perform0200DiscgrpOpen() {
        applResult = 8;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(discgrpPath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String s = String.format("%-50s", line);
                String key = s.substring(0, 16); // group(10)+type(2)+cat(4)
                discgrpMap.put(key.trim(), line);
            }
            discgrpStatus = "00"; applResult = 0;
        } catch (IOException e) {
            discgrpStatus = "35"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING DALY REJECTS FILE");
            ioStatus = discgrpStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 0300-ACCTFILE-OPEN - load indexed account into map (I-O mode) */
    private void perform0300AcctfileOpen() {
        applResult = 8;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new FileInputStream(acctPath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String s = String.format("%-300s", line);
                long acctId = parseLong(s.substring(0, 11));
                acctFileMap.put(acctId, line);
            }
            acctfileStatus = "00"; applResult = 0;
        } catch (IOException e) {
            acctfileStatus = "35"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING ACCOUNT MASTER FILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 0400-TRANFILE-OPEN */
    private void perform0400TranfileOpen() {
        applResult = 8;
        try {
            transactWriter = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(transactPath), StandardCharsets.UTF_8));
            tranfileStatus = "00"; applResult = 0;
        } catch (FileNotFoundException e) {
            tranfileStatus = "35"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING TRANSACTION FILE");
            ioStatus = tranfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1000-TCATBALF-GET-NEXT */
    private void perform1000TcatbalfGetNext() {
        try {
            String line = tcatbalReader.readLine();
            if (line == null) { tcatbalfStatus = "10"; }
            else {
                tcatbalfStatus = "00";
                String s = String.format("%-50s", line);
                trancatAcctId = parseLong(s.substring(0, 11));
                trancatTypeCd = s.substring(11, 13);
                trancatCd = parseInt(s.substring(13, 17));
                tranCatBal = parseDec(s.substring(17, 50));
            }
        } catch (IOException e) { tcatbalfStatus = "99"; }

        if ("00".equals(tcatbalfStatus)) { applResult = 0; }
        else if ("10".equals(tcatbalfStatus)) { applResult = 16; }
        else { applResult = 12; }

        if (applAok()) { /* CONTINUE */ }
        else if (applEof()) { endOfFile = true; }
        else {
            LOG.error("ERROR READING TRANSACTION CATEGORY FILE");
            ioStatus = tcatbalfStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1050-UPDATE-ACCOUNT */
    private void perform1050UpdateAccount() {
        accountRecord.setAcctCurrBal(
                accountRecord.getAcctCurrBal().add(wsTotalInt));
        accountRecord.setAcctCurrCycCredit(BigDecimal.ZERO);
        accountRecord.setAcctCurrCycDebit(BigDecimal.ZERO);
        // REWRITE - update in map
        long acctId = accountRecord.getAcctId();
        acctFileMap.put(acctId, serializeAccountRecord());
        acctfileStatus = "00"; applResult = 0;
        if (!applAok()) {
            LOG.error("ERROR RE-WRITING ACCOUNT FILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1100-GET-ACCT-DATA */
    private void perform1100GetAcctData(long acctId) {
        String line = acctFileMap.get(acctId);
        if (line != null) {
            parseAccountRecord(line);
            acctfileStatus = "00"; applResult = 0;
        } else {
            LOG.info("ACCOUNT NOT FOUND: {}", acctId);
            acctfileStatus = "23"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR READING ACCOUNT FILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1110-GET-XREF-DATA */
    private void perform1110GetXrefData(long acctId) {
        String line = xrefByAcctMap.get(acctId);
        if (line != null) {
            String s = String.format("%-50s", line);
            cardXrefRecord.setXrefCardNum(s.substring(0, 16));
            cardXrefRecord.setXrefAcctId(parseLong(s.substring(16, 27)));
            xreffileStatus = "00"; applResult = 0;
        } else {
            LOG.info("ACCOUNT NOT FOUND: {}", acctId);
            xreffileStatus = "23"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR READING XREF FILE");
            ioStatus = xreffileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1200-GET-INTEREST-RATE */
    private void perform1200GetInterestRate(String discKey) {
        String line = discgrpMap.get(discKey.trim());
        if (line != null) {
            String s = String.format("%-50s", line);
            disIntRate = parseDec(s.substring(16, 50));
            discgrpStatus = "00"; applResult = 0;
        } else {
            discgrpStatus = "23"; applResult = 0;
            LOG.info("DISCLOSURE GROUP RECORD MISSING");
            LOG.info("TRY WITH DEFAULT GROUP CODE");
            // 1200-A: try DEFAULT
            String defKey = String.format("%-10s", "DEFAULT")
                    + discKey.substring(10);
            perform1200AGetDefaultIntRate(defKey.trim());
        }
    }

    /** 1200-A-GET-DEFAULT-INT-RATE */
    private void perform1200AGetDefaultIntRate(String defKey) {
        String line = discgrpMap.get(defKey);
        if (line != null) {
            String s = String.format("%-50s", line);
            disIntRate = parseDec(s.substring(16, 50));
            discgrpStatus = "00"; applResult = 0;
        } else {
            discgrpStatus = "23"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR READING DEFAULT DISCLOSURE GROUP");
            ioStatus = discgrpStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1300-COMPUTE-INTEREST */
    private void perform1300ComputeInterest() {
        // COMPUTE WS-MONTHLY-INT = (TRAN-CAT-BAL * DIS-INT-RATE) / 1200
        wsMonthlyInt = tranCatBal.multiply(disIntRate)
                .divide(new BigDecimal("1200"), 2, RoundingMode.HALF_UP);
        wsTotalInt = wsTotalInt.add(wsMonthlyInt);
        perform1300BWriteTx();
    }

    /** 1300-B-WRITE-TX */
    private void perform1300BWriteTx() {
        wsTranidSuffix++;
        String tranId = parmDate + String.format("%06d", wsTranidSuffix);
        tranRecord.setTranId(tranId.length() > 16 ? tranId.substring(0, 16) : tranId);
        tranRecord.setTranTypeCd("01");
        tranRecord.setTranCatCd(5);
        tranRecord.setTranSource("System");
        tranRecord.setTranDesc("Int. for a/c " + accountRecord.getAcctId());
        tranRecord.setTranAmt(wsMonthlyInt);
        tranRecord.setTranMerchantId(0);
        tranRecord.setTranMerchantName("");
        tranRecord.setTranMerchantCity("");
        tranRecord.setTranMerchantZip("");
        tranRecord.setTranCardNum(cardXrefRecord.getXrefCardNum());
        String ts = getDb2FormatTimestamp();
        tranRecord.setTranOrigTs(ts);
        tranRecord.setTranProcTs(ts);

        transactWriter.println(serializeTranRecord());
        transactWriter.flush();
        if (transactWriter.checkError()) {
            tranfileStatus = "99"; applResult = 12;
        } else {
            tranfileStatus = "00"; applResult = 0;
        }
        if (!applAok()) {
            LOG.error("ERROR WRITING TRANSACTION RECORD");
            ioStatus = tranfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** 1400-COMPUTE-FEES - To be implemented (per COBOL comment) */
    private void perform1400ComputeFees() {
        // EXIT - COBOL says "To be implemented"
    }

    // --- CLOSE paragraphs ---
    private void perform9000TcatbalfClose() { closeReader(tcatbalReader, "TRANSACTION BALANCE"); }
    private void perform9100XreffileClose() { /* already closed in open */ }
    private void perform9200DiscgrpClose() { /* already closed in open */ }
    private void perform9300AcctfileClose() { writeBackAccountFile(); }
    private void perform9400TranfileClose() {
        if (transactWriter != null) transactWriter.close();
    }

    private void closeReader(BufferedReader r, String name) {
        applResult = 8;
        try { if (r != null) r.close(); applResult = 0; }
        catch (IOException e) { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING {} FILE", name);
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** Write back modified account records (simulates REWRITE) */
    private void writeBackAccountFile() {
        applResult = 8;
        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(acctPath), StandardCharsets.UTF_8))) {
            for (String rec : acctFileMap.values()) {
                w.println(rec);
            }
            acctfileStatus = "00"; applResult = 0;
        } catch (IOException e) {
            acctfileStatus = "99"; applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR CLOSING ACCOUNT FILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus(); perform9999AbendProgram();
        }
    }

    /** Z-GET-DB2-FORMAT-TIMESTAMP */
    private String getDb2FormatTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        return now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH.mm.ss.SS")) + "0000";
    }

    private void perform9999AbendProgram() {
        LOG.error("ABENDING PROGRAM");
        throw new RuntimeException("CBACT04C ABEND - ABCODE 999");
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

    // --- Parsing/serialization helpers ---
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
