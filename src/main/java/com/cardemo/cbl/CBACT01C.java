package com.cardemo.cbl;

import com.cardemo.cpy.CVACT01Y;
import com.cardemo.cpy.CODATECN;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/**
 * Java translation of CBACT01C.cbl
 * BATCH COBOL Program - READ THE ACCOUNT FILE AND WRITE INTO FILES.
 * Reads indexed ACCTFILE, writes to OUTFILE, ARRYFILE, VBRCFILE.
 *
 * COBOL paragraphs translated 1:1:
 *   0000-ACCTFILE-OPEN, 2000-OUTFILE-OPEN, 3000-ARRFILE-OPEN,
 *   4000-VBRFILE-OPEN, 1000-ACCTFILE-GET-NEXT, 1100-DISPLAY-ACCT-RECORD,
 *   1300-POPUL-ACCT-RECORD, 1350-WRITE-ACCT-RECORD,
 *   1400-POPUL-ARRAY-RECORD, 1450-WRITE-ARRY-RECORD,
 *   1500-POPUL-VBRC-RECORD, 1550-WRITE-VB1-RECORD,
 *   1575-WRITE-VB2-RECORD, 9000-ACCTFILE-CLOSE,
 *   9910-DISPLAY-IO-STATUS, 9999-ABEND-PROGRAM
 */
public class CBACT01C {

    private static final Logger LOG = LoggerFactory.getLogger(CBACT01C.class);

    // --- File paths (DD names) ---
    private final String acctfilePath;
    private final String outfilePath;
    private final String arryfilePath;
    private final String vbrcfilePath;

    // --- File status variables (COBOL: PIC XX) ---
    private String acctfileStatus = "00";
    private String outfileStatus  = "00";
    private String arryfileStatus = "00";
    private String vbrcfileStatus = "00";
    private String ioStatus       = "00";

    // --- Working storage ---
    private int applResult = 0;
    private boolean endOfFile = false;
    private int wsRecdLen = 0;

    // --- COPY CVACT01Y ---
    private final CVACT01Y accountRecord = new CVACT01Y();
    // --- COPY CODATECN ---
    private final CODATECN codatecnRec = new CODATECN();

    // --- OUT-FILE record fields ---
    private long outAcctId;
    private String outAcctActiveStatus = "";
    private BigDecimal outAcctCurrBal = BigDecimal.ZERO;
    private BigDecimal outAcctCreditLimit = BigDecimal.ZERO;
    private BigDecimal outAcctCashCreditLimit = BigDecimal.ZERO;
    private String outAcctOpenDate = "";
    private String outAcctExpiraionDate = "";
    private String outAcctReissueDate = "";
    private BigDecimal outAcctCurrCycCredit = BigDecimal.ZERO;
    private BigDecimal outAcctCurrCycDebit = BigDecimal.ZERO;
    private String outAcctGroupId = "";

    // --- ARRY-FILE record fields ---
    private long arrAcctId;
    private final BigDecimal[] arrAcctCurrBal = new BigDecimal[5];
    private final BigDecimal[] arrAcctCurrCycDebit = new BigDecimal[5];

    // --- VBRC-FILE record fields ---
    private long vb1AcctId;
    private String vb1AcctActiveStatus = "";
    private long vb2AcctId;
    private BigDecimal vb2AcctCurrBal = BigDecimal.ZERO;
    private BigDecimal vb2AcctCreditLimit = BigDecimal.ZERO;
    private String vb2AcctReissueYyyy = "";

    // --- WS-ACCT-REISSUE-DATE ---
    private String wsAcctReissueYyyy = "";

    // --- I/O streams ---
    private BufferedReader acctfileReader;
    private PrintWriter outfileWriter;
    private PrintWriter arryfileWriter;
    private PrintWriter vbrcfileWriter;

    private boolean applAok() { return applResult == 0; }
    private boolean applEof() { return applResult == 16; }

    public CBACT01C(String acctfilePath, String outfilePath,
                    String arryfilePath, String vbrcfilePath) {
        this.acctfilePath = acctfilePath;
        this.outfilePath = outfilePath;
        this.arryfilePath = arryfilePath;
        this.vbrcfilePath = vbrcfilePath;
        for (int i = 0; i < 5; i++) {
            arrAcctCurrBal[i] = BigDecimal.ZERO;
            arrAcctCurrCycDebit[i] = BigDecimal.ZERO;
        }
    }

    /** PROCEDURE DIVISION */
    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBACT01C");
        perform0000AcctfileOpen();
        perform2000OutfileOpen();
        perform3000ArrfileOpen();
        perform4000VbrfileOpen();

        while (!endOfFile) {
            perform1000AcctfileGetNext();
            if (!endOfFile) {
                LOG.info("{}", accountRecord);
            }
        }

        perform9000AcctfileClose();
        LOG.info("END OF EXECUTION OF PROGRAM CBACT01C");
    }

    /** 1000-ACCTFILE-GET-NEXT */
    private void perform1000AcctfileGetNext() {
        readNextAcctRecord();
        if ("00".equals(acctfileStatus)) {
            applResult = 0;
            arrAcctId = 0;
            for (int i = 0; i < 5; i++) {
                arrAcctCurrBal[i] = BigDecimal.ZERO;
                arrAcctCurrCycDebit[i] = BigDecimal.ZERO;
            }
            perform1100DisplayAcctRecord();
            perform1300PopulAcctRecord();
            perform1350WriteAcctRecord();
            perform1400PopulArrayRecord();
            perform1450WriteArryRecord();
            vb1AcctId = 0;
            vb1AcctActiveStatus = "";
            perform1500PopulVbrcRecord();
            perform1550WriteVb1Record();
            perform1575WriteVb2Record();
        } else if ("10".equals(acctfileStatus)) {
            applResult = 16;
        } else {
            applResult = 12;
        }

        if (applAok()) {
            // CONTINUE
        } else if (applEof()) {
            endOfFile = true;
        } else {
            LOG.error("ERROR READING ACCOUNT FILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 1100-DISPLAY-ACCT-RECORD */
    private void perform1100DisplayAcctRecord() {
        LOG.info("ACCT-ID                 :{}", accountRecord.getAcctId());
        LOG.info("ACCT-ACTIVE-STATUS      :{}", accountRecord.getAcctActiveStatus());
        LOG.info("ACCT-CURR-BAL           :{}", accountRecord.getAcctCurrBal());
        LOG.info("ACCT-CREDIT-LIMIT       :{}", accountRecord.getAcctCreditLimit());
        LOG.info("ACCT-CASH-CREDIT-LIMIT  :{}", accountRecord.getAcctCashCreditLimit());
        LOG.info("ACCT-OPEN-DATE          :{}", accountRecord.getAcctOpenDate());
        LOG.info("ACCT-EXPIRAION-DATE     :{}", accountRecord.getAcctExpiraionDate());
        LOG.info("ACCT-REISSUE-DATE       :{}", accountRecord.getAcctReissueDate());
        LOG.info("ACCT-CURR-CYC-CREDIT    :{}", accountRecord.getAcctCurrCycCredit());
        LOG.info("ACCT-CURR-CYC-DEBIT     :{}", accountRecord.getAcctCurrCycDebit());
        LOG.info("ACCT-GROUP-ID           :{}", accountRecord.getAcctGroupId());
        LOG.info("-------------------------------------------------");
    }

    /** 1300-POPUL-ACCT-RECORD */
    private void perform1300PopulAcctRecord() {
        outAcctId = accountRecord.getAcctId();
        outAcctActiveStatus = accountRecord.getAcctActiveStatus();
        outAcctCurrBal = accountRecord.getAcctCurrBal();
        outAcctCreditLimit = accountRecord.getAcctCreditLimit();
        outAcctCashCreditLimit = accountRecord.getAcctCashCreditLimit();
        outAcctOpenDate = accountRecord.getAcctOpenDate();
        outAcctExpiraionDate = accountRecord.getAcctExpiraionDate();

        String reissueDate = accountRecord.getAcctReissueDate();
        codatecnRec.setInpDate(reissueDate);
        parseReissueDate(reissueDate);
        codatecnRec.setType("2");
        codatecnRec.setOutType("2");
        codatecnRec.formatDate(); // CALL 'COBDATFT'
        outAcctReissueDate = codatecnRec.getOutDate();

        outAcctCurrCycCredit = accountRecord.getAcctCurrCycCredit();
        if (accountRecord.getAcctCurrCycDebit().compareTo(BigDecimal.ZERO) == 0) {
            outAcctCurrCycDebit = new BigDecimal("2525.00");
        } else {
            outAcctCurrCycDebit = accountRecord.getAcctCurrCycDebit();
        }
        outAcctGroupId = accountRecord.getAcctGroupId();
    }

    /** 1350-WRITE-ACCT-RECORD */
    private void perform1350WriteAcctRecord() {
        String rec = String.format("%-11d%-1s%12s%12s%12s%-10s%-10s%-10s%12s%12s%-10s",
                outAcctId, outAcctActiveStatus,
                fmtDec(outAcctCurrBal), fmtDec(outAcctCreditLimit),
                fmtDec(outAcctCashCreditLimit), outAcctOpenDate,
                outAcctExpiraionDate, outAcctReissueDate,
                fmtDec(outAcctCurrCycCredit), fmtDec(outAcctCurrCycDebit),
                outAcctGroupId);
        outfileWriter.println(rec);
        outfileWriter.flush();
        if (outfileWriter.checkError()) {
            outfileStatus = "99";
            LOG.error("ACCOUNT FILE WRITE STATUS IS:{}", outfileStatus);
            ioStatus = outfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 1400-POPUL-ARRAY-RECORD */
    private void perform1400PopulArrayRecord() {
        arrAcctId = accountRecord.getAcctId();
        arrAcctCurrBal[0] = accountRecord.getAcctCurrBal();
        arrAcctCurrCycDebit[0] = new BigDecimal("1005.00");
        arrAcctCurrBal[1] = accountRecord.getAcctCurrBal();
        arrAcctCurrCycDebit[1] = new BigDecimal("1525.00");
        arrAcctCurrBal[2] = new BigDecimal("-1025.00");
        arrAcctCurrCycDebit[2] = new BigDecimal("-2500.00");
    }

    /** 1450-WRITE-ARRY-RECORD */
    private void perform1450WriteArryRecord() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%011d", arrAcctId));
        for (int i = 0; i < 5; i++) {
            sb.append(fmtDec(arrAcctCurrBal[i]));
            sb.append(fmtDec(arrAcctCurrCycDebit[i]));
        }
        sb.append("    "); // ARR-FILLER PIC X(04)
        arryfileWriter.println(sb.toString());
        arryfileWriter.flush();
        if (arryfileWriter.checkError()) {
            arryfileStatus = "99";
            LOG.error("ACCOUNT FILE WRITE STATUS IS:{}", arryfileStatus);
            ioStatus = arryfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 1500-POPUL-VBRC-RECORD */
    private void perform1500PopulVbrcRecord() {
        vb1AcctId = accountRecord.getAcctId();
        vb2AcctId = accountRecord.getAcctId();
        vb1AcctActiveStatus = accountRecord.getAcctActiveStatus();
        vb2AcctCurrBal = accountRecord.getAcctCurrBal();
        vb2AcctCreditLimit = accountRecord.getAcctCreditLimit();
        vb2AcctReissueYyyy = wsAcctReissueYyyy;
        LOG.info("VBRC-REC1:{}{}", String.format("%011d", vb1AcctId), vb1AcctActiveStatus);
        LOG.info("VBRC-REC2:{}{}{}{}", String.format("%011d", vb2AcctId),
                fmtDec(vb2AcctCurrBal), fmtDec(vb2AcctCreditLimit), vb2AcctReissueYyyy);
    }

    /** 1550-WRITE-VB1-RECORD */
    private void perform1550WriteVb1Record() {
        wsRecdLen = 12;
        String rec = String.format("%011d%s", vb1AcctId, vb1AcctActiveStatus);
        vbrcfileWriter.println(rec.substring(0, Math.min(wsRecdLen, rec.length())));
        vbrcfileWriter.flush();
        if (vbrcfileWriter.checkError()) {
            vbrcfileStatus = "99";
            ioStatus = vbrcfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 1575-WRITE-VB2-RECORD */
    private void perform1575WriteVb2Record() {
        wsRecdLen = 39;
        String rec = String.format("%011d%12s%12s%-4s",
                vb2AcctId, fmtDec(vb2AcctCurrBal),
                fmtDec(vb2AcctCreditLimit), vb2AcctReissueYyyy);
        vbrcfileWriter.println(rec.substring(0, Math.min(wsRecdLen, rec.length())));
        vbrcfileWriter.flush();
        if (vbrcfileWriter.checkError()) {
            vbrcfileStatus = "99";
            ioStatus = vbrcfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 0000-ACCTFILE-OPEN */
    private void perform0000AcctfileOpen() {
        applResult = 8;
        try {
            acctfileReader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(acctfilePath), StandardCharsets.UTF_8));
            acctfileStatus = "00";
            applResult = 0;
        } catch (FileNotFoundException e) {
            acctfileStatus = "35";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING ACCTFILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 2000-OUTFILE-OPEN */
    private void perform2000OutfileOpen() {
        applResult = 8;
        try {
            outfileWriter = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(outfilePath), StandardCharsets.UTF_8));
            outfileStatus = "00";
            applResult = 0;
        } catch (FileNotFoundException e) {
            outfileStatus = "35";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING OUTFILE {}", outfileStatus);
            ioStatus = outfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 3000-ARRFILE-OPEN */
    private void perform3000ArrfileOpen() {
        applResult = 8;
        try {
            arryfileWriter = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(arryfilePath), StandardCharsets.UTF_8));
            arryfileStatus = "00";
            applResult = 0;
        } catch (FileNotFoundException e) {
            arryfileStatus = "35";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING ARRAYFILE {}", arryfileStatus);
            ioStatus = arryfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 4000-VBRFILE-OPEN */
    private void perform4000VbrfileOpen() {
        applResult = 8;
        try {
            vbrcfileWriter = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(vbrcfilePath), StandardCharsets.UTF_8));
            vbrcfileStatus = "00";
            applResult = 0;
        } catch (FileNotFoundException e) {
            vbrcfileStatus = "35";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR OPENING VBRC FILE {}", vbrcfileStatus);
            ioStatus = vbrcfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 9000-ACCTFILE-CLOSE */
    private void perform9000AcctfileClose() {
        applResult = 8;
        try {
            if (acctfileReader != null) acctfileReader.close();
            if (outfileWriter != null) outfileWriter.close();
            if (arryfileWriter != null) arryfileWriter.close();
            if (vbrcfileWriter != null) vbrcfileWriter.close();
            acctfileStatus = "00";
            applResult = 0;
        } catch (IOException e) {
            acctfileStatus = "99";
            applResult = 12;
        }
        if (!applAok()) {
            LOG.error("ERROR CLOSING ACCOUNT FILE");
            ioStatus = acctfileStatus;
            perform9910DisplayIoStatus();
            perform9999AbendProgram();
        }
    }

    /** 9999-ABEND-PROGRAM */
    private void perform9999AbendProgram() {
        LOG.error("ABENDING PROGRAM");
        throw new RuntimeException("CBACT01C ABEND - ABCODE 999");
    }

    /** 9910-DISPLAY-IO-STATUS */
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
        } else {
            ioStatus04 = "00" + ioStatus;
        }
        LOG.info("FILE STATUS IS: NNNN{}", ioStatus04);
    }

    /** READ ACCTFILE-FILE INTO ACCOUNT-RECORD */
    private void readNextAcctRecord() {
        try {
            String line = acctfileReader.readLine();
            if (line == null) {
                acctfileStatus = "10";
                return;
            }
            acctfileStatus = "00";
            parseAccountRecord(line);
        } catch (IOException e) {
            acctfileStatus = "99";
        }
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

    private void parseReissueDate(String date) {
        String p = String.format("%-10s", date != null ? date : "");
        wsAcctReissueYyyy = p.substring(0, 4);
    }

    private BigDecimal parseDec(String s) {
        try { return new BigDecimal(s.trim()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); }
        catch (Exception e) { return 0L; }
    }

    private String fmtDec(BigDecimal v) {
        return String.format("%12.2f", v != null ? v : BigDecimal.ZERO);
    }
}
