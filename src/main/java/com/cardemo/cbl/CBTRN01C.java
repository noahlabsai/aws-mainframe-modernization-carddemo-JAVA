package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

/**
 * Java 1:1 translation of CBTRN01C.cbl (495 lines, 18 paragraphs).
 * BATCH — Post records from daily transaction file.
 * FILE-CONTROL: DALYTRAN (seq), CUSTOMER/XREF/CARD/ACCOUNT/TRANSACT (indexed).
 */
public class CBTRN01C {
    private static final Logger LOG = LoggerFactory.getLogger(CBTRN01C.class);

    // ---------------------------------------------------------------
    // FILE-CONTROL interfaces
    // ---------------------------------------------------------------
    public interface SeqFileReader {
        Map<String, Object> readNext();
        boolean isEof();
        void open();
        void close();
        String getStatus();
    }
    public interface IndexedFileReader {
        Map<String, Object> read(String key);
        void open();
        void close();
        String getStatus();
    }

    // ---------------------------------------------------------------
    // FILE SECTION — FD record keys
    // ---------------------------------------------------------------
    // FD DALYTRAN-FILE: FD-TRAN-ID PIC X(16), FD-CUST-DATA PIC X(334)
    // FD CUSTOMER-FILE: FD-CUST-ID PIC 9(09), FD-CUST-DATA PIC X(491)
    // FD XREF-FILE:     FD-XREF-CARD-NUM PIC X(16), FD-XREF-DATA PIC X(34)
    // FD CARD-FILE:     FD-CARD-NUM PIC X(16), FD-CARD-DATA PIC X(134)
    // FD ACCOUNT-FILE:  FD-ACCT-ID PIC 9(11), FD-ACCT-DATA PIC X(289)
    // FD TRANSACT-FILE: FD-TRANS-ID PIC X(16), FD-ACCT-DATA PIC X(334)

    private final SeqFileReader dalyTranFile;
    private final IndexedFileReader customerFile;
    private final IndexedFileReader xrefFile;
    private final IndexedFileReader cardFile;
    private final IndexedFileReader accountFile;
    private final IndexedFileReader transactFile;

    // ---------------------------------------------------------------
    // WORKING-STORAGE SECTION — all fields from COBOL
    // ---------------------------------------------------------------
    // COPY CVTRA06Y — daily transaction record layout (handled via Map)
    private String dalyTranStatus1 = " ", dalyTranStatus2 = " ";   // DALYTRAN-STATUS
    // COPY CVCUS01Y — customer record layout (handled via Map)
    private String custFileStatus1 = " ", custFileStatus2 = " ";   // CUSTFILE-STATUS
    // COPY CVACT03Y — xref record layout (handled via Map)
    private String xrefFileStatus1 = " ", xrefFileStatus2 = " ";   // XREFFILE-STATUS
    // COPY CVACT02Y — card record layout (handled via Map)
    private String cardFileStatus1 = " ", cardFileStatus2 = " ";   // CARDFILE-STATUS
    // COPY CVACT01Y — account record layout (handled via Map)
    private String acctFileStatus1 = " ", acctFileStatus2 = " ";   // ACCTFILE-STATUS
    // COPY CVTRA05Y — transaction record layout (handled via Map)
    private String tranFileStatus1 = " ", tranFileStatus2 = " ";   // TRANFILE-STATUS

    // IO-STATUS (used by Z-DISPLAY-IO-STATUS)
    private String ioStat1 = " ", ioStat2 = " ";

    // TWO-BYTES-BINARY / TWO-BYTES-ALPHA (REDEFINES)
    private int twoByteBinary = 0;
    private char twoBytesLeft = ' ', twoBytesRight = ' ';

    // IO-STATUS-04
    private int ioStatus0401 = 0;
    private int ioStatus0403 = 0;
    private String ioStatus04 = "0000";

    // APPL-RESULT PIC S9(09) COMP
    private int applResult = 0;
    // 88 APPL-AOK VALUE 0
    private boolean applAok() { return applResult == 0; }
    // 88 APPL-EOF VALUE 16
    private boolean applEof() { return applResult == 16; }

    // WS-TRAN-RECORD-CNT PIC 9(09) COMP VALUE 0
    private int wsTranRecordCnt = 0;
    // WS-XREF-READ-STATUS PIC 9(02) VALUE 0
    private int wsXrefReadStatus = 0;
    // WS-ACCT-READ-STATUS PIC 9(02) VALUE 0
    private int wsAcctReadStatus = 0;

    // ABCODE PIC S9(09) COMP VALUE 0
    private int abcode = 0;
    // TIMING PIC S9(09) COMP VALUE 0
    private int timing = 0;

    // Current records
    private Map<String, Object> dalyTranRecord;
    private Map<String, Object> xrefRecord;
    private Map<String, Object> accountRecord;

    // End-of-file flag
    private boolean endOfDailyTransFile = false;

    // ---------------------------------------------------------------
    // CONSTRUCTOR
    // ---------------------------------------------------------------
    public CBTRN01C(SeqFileReader dalyTranFile, IndexedFileReader customerFile,
                    IndexedFileReader xrefFile, IndexedFileReader cardFile,
                    IndexedFileReader accountFile, IndexedFileReader transactFile) {
        this.dalyTranFile = dalyTranFile;
        this.customerFile = customerFile;
        this.xrefFile = xrefFile;
        this.cardFile = cardFile;
        this.accountFile = accountFile;
        this.transactFile = transactFile;
    }

    // ---------------------------------------------------------------
    // PROCEDURE DIVISION
    // ---------------------------------------------------------------

    /** MAIN-PARA */
    public void execute() {
        LOG.info("START OF EXECUTION OF PROGRAM CBTRN01C");
        openDalyTran0000();
        openCustFile0100();
        openXrefFile0200();
        openCardFile0300();
        openAcctFile0400();
        openTranFile0500();

        dalyTranGetNext1000();
        while (!applEof()) {
            LOG.info("{}", dalyTranRecord);
            wsTranRecordCnt++;
            wsXrefReadStatus = 0;
            String cardNum = (String) dalyTranRecord.getOrDefault("DALYTRAN-CARD-NUM", "");
            lookupXref2000(cardNum);
            if (wsXrefReadStatus == 0) {
                wsAcctReadStatus = 0;
                String acctId = (String) xrefRecord.getOrDefault("XREF-ACCT-ID", "");
                readAccount3000(acctId);
                if (wsAcctReadStatus != 0) {
                    LOG.info("ACCOUNT {} NOT FOUND", acctId);
                }
            } else {
                LOG.info("CARD NUMBER {} COULD NOT BE VERIFIED. SKIPPING TRANSACTION ID-{}",
                        cardNum, dalyTranRecord.getOrDefault("DALYTRAN-ID", ""));
            }
            dalyTranGetNext1000();
        }

        closeDalyTran9000();
        closeCustFile9100();
        closeXrefFile9200();
        closeCardFile9300();
        closeAcctFile9400();
        closeTranFile9500();
        LOG.info("END OF EXECUTION OF PROGRAM CBTRN01C");
    }

    // ---------------------------------------------------------------
    // 1000-DALYTRAN-GET-NEXT
    // ---------------------------------------------------------------
    /** 1000-DALYTRAN-GET-NEXT */
    private void dalyTranGetNext1000() {
        applResult = 8;  // MOVE 8 TO APPL-RESULT
        dalyTranRecord = dalyTranFile.readNext();
        String st = dalyTranFile.getStatus();
        updateFileStatus(st);
        if ("00".equals(st)) {
            applResult = 0;  // MOVE 0 TO APPL-RESULT
        } else if ("10".equals(st)) {
            applResult = 16; // MOVE 16 TO APPL-RESULT (EOF)
        } else {
            applResult = 12; // MOVE 12 TO APPL-RESULT (error)
        }
        if (applAok()) {
            // CONTINUE — record read successfully
        } else if (applEof()) {
            endOfDailyTransFile = true;
        } else {
            LOG.error("ERROR READING DAILY TRANSACTION FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    // ---------------------------------------------------------------
    // 2000-LOOKUP-XREF
    // ---------------------------------------------------------------
    /** 2000-LOOKUP-XREF */
    private void lookupXref2000(String cardNum) {
        xrefRecord = xrefFile.read(cardNum);
        String st = xrefFile.getStatus();
        if (xrefRecord != null && "00".equals(st)) {
            LOG.info("SUCCESSFUL READ OF XREF");
            LOG.info("CARD NUMBER: {}", xrefRecord.get("XREF-CARD-NUM"));
            LOG.info("ACCOUNT ID : {}", xrefRecord.get("XREF-ACCT-ID"));
            LOG.info("CUSTOMER ID: {}", xrefRecord.get("XREF-CUST-ID"));
        } else {
            // INVALID KEY
            LOG.info("INVALID CARD NUMBER FOR XREF");
            wsXrefReadStatus = 4;
        }
    }

    // ---------------------------------------------------------------
    // 3000-READ-ACCOUNT
    // ---------------------------------------------------------------
    /** 3000-READ-ACCOUNT */
    private void readAccount3000(String acctId) {
        accountRecord = accountFile.read(acctId);
        String st = accountFile.getStatus();
        if (accountRecord != null && "00".equals(st)) {
            LOG.info("SUCCESSFUL READ OF ACCOUNT FILE");
        } else {
            LOG.info("INVALID ACCOUNT NUMBER FOUND");
            wsAcctReadStatus = 4;
        }
    }

    // ---------------------------------------------------------------
    // 0000-DALYTRAN-OPEN through 0500-TRANFILE-OPEN
    // Each: MOVE 8 TO APPL-RESULT, OPEN, check status, check APPL-AOK
    // ---------------------------------------------------------------
    /** 0000-DALYTRAN-OPEN */
    private void openDalyTran0000() {
        applResult = 8;
        dalyTranFile.open();
        String st = dalyTranFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR OPENING DAILY TRANSACTION FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 0100-CUSTFILE-OPEN */
    private void openCustFile0100() {
        applResult = 8;
        customerFile.open();
        String st = customerFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR OPENING CUSTOMER FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 0200-XREFFILE-OPEN */
    private void openXrefFile0200() {
        applResult = 8;
        xrefFile.open();
        String st = xrefFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR OPENING CROSS REF FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 0300-CARDFILE-OPEN */
    private void openCardFile0300() {
        applResult = 8;
        cardFile.open();
        String st = cardFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR OPENING CARD FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 0400-ACCTFILE-OPEN */
    private void openAcctFile0400() {
        applResult = 8;
        accountFile.open();
        String st = accountFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR OPENING ACCOUNT FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 0500-TRANFILE-OPEN */
    private void openTranFile0500() {
        applResult = 8;
        transactFile.open();
        String st = transactFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR OPENING TRANSACTION FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    // ---------------------------------------------------------------
    // 9000-DALYTRAN-CLOSE through 9500-TRANFILE-CLOSE
    // Each: ADD 8 TO ZERO GIVING APPL-RESULT, CLOSE, check, check APPL-AOK
    // ---------------------------------------------------------------
    /** 9000-DALYTRAN-CLOSE */
    private void closeDalyTran9000() {
        applResult = 8;  // ADD 8 TO ZERO GIVING APPL-RESULT
        dalyTranFile.close();
        String st = dalyTranFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING CUSTOMER FILE");  // matches COBOL typo
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 9100-CUSTFILE-CLOSE */
    private void closeCustFile9100() {
        applResult = 8;
        customerFile.close();
        String st = customerFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING CUSTOMER FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 9200-XREFFILE-CLOSE */
    private void closeXrefFile9200() {
        applResult = 8;
        xrefFile.close();
        String st = xrefFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING CROSS REF FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 9300-CARDFILE-CLOSE */
    private void closeCardFile9300() {
        applResult = 8;
        cardFile.close();
        String st = cardFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING CARD FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 9400-ACCTFILE-CLOSE */
    private void closeAcctFile9400() {
        applResult = 8;
        accountFile.close();
        String st = accountFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING ACCOUNT FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    /** 9500-TRANFILE-CLOSE */
    private void closeTranFile9500() {
        applResult = 8;
        transactFile.close();
        String st = transactFile.getStatus();
        if ("00".equals(st)) { applResult = 0; } else { applResult = 12; }
        if (!applAok()) {
            LOG.error("ERROR CLOSING TRANSACTION FILE");
            setIoStatus(st);
            zDisplayIoStatus();
            zAbendProgram();
        }
    }

    // ---------------------------------------------------------------
    // Z-ABEND-PROGRAM — COBOL calls CEE3ABD with ABCODE=999, TIMING=0
    // ---------------------------------------------------------------
    /** Z-ABEND-PROGRAM */
    private void zAbendProgram() {
        LOG.error("ABENDING PROGRAM");
        timing = 0;
        abcode = 999;
        // CALL 'CEE3ABD' USING ABCODE, TIMING
        throw new RuntimeException("CBTRN01C: CEE3ABD ABEND code=" + abcode + " timing=" + timing);
    }

    // ---------------------------------------------------------------
    // Z-DISPLAY-IO-STATUS — full binary conversion logic from COBOL
    // ---------------------------------------------------------------
    /** Z-DISPLAY-IO-STATUS */
    private void zDisplayIoStatus() {
        // IF IO-STATUS NOT NUMERIC OR IO-STAT1 = '9'
        boolean isNumeric;
        try { Integer.parseInt(ioStat1 + ioStat2); isNumeric = true; }
        catch (NumberFormatException e) { isNumeric = false; }

        if (!isNumeric || "9".equals(ioStat1)) {
            // MOVE IO-STAT1 TO IO-STATUS-04(1:1)
            // MOVE 0 TO TWO-BYTES-BINARY
            // MOVE IO-STAT2 TO TWO-BYTES-RIGHT
            // MOVE TWO-BYTES-BINARY TO IO-STATUS-0403
            twoByteBinary = 0;
            twoBytesRight = ioStat2.charAt(0);
            twoByteBinary = (int) twoBytesRight;
            ioStatus0403 = twoByteBinary;
            ioStatus04 = ioStat1 + String.format("%03d", ioStatus0403);
            LOG.error("FILE STATUS IS: NNNN{}", ioStatus04);
        } else {
            // MOVE '0000' TO IO-STATUS-04
            // MOVE IO-STATUS TO IO-STATUS-04(3:2)
            ioStatus04 = "00" + ioStat1 + ioStat2;
            LOG.error("FILE STATUS IS: NNNN{}", ioStatus04);
        }
    }

    // ---------------------------------------------------------------
    // Helper: set IO-STATUS from file status string
    // ---------------------------------------------------------------
    private void setIoStatus(String status) {
        if (status != null && status.length() >= 2) {
            ioStat1 = status.substring(0, 1);
            ioStat2 = status.substring(1, 2);
        } else if (status != null && status.length() == 1) {
            ioStat1 = status;
            ioStat2 = " ";
        } else {
            ioStat1 = " ";
            ioStat2 = " ";
        }
    }

    private void updateFileStatus(String st) {
        if (st != null && st.length() >= 2) {
            dalyTranStatus1 = st.substring(0, 1);
            dalyTranStatus2 = st.substring(1, 2);
        }
    }
}
