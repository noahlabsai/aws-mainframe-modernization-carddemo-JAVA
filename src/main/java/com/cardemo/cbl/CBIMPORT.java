package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of CBIMPORT.cbl (488 lines, 16 paragraphs)
 * BATCH - Import Customer Data from Branch Migration Export.
 * Reads multi-record export file and splits into normalized target files.
 */
public class CBIMPORT {
    private static final Logger LOG = LoggerFactory.getLogger(CBIMPORT.class);

    public interface SeqFileReader { Map<String,Object> readNext(); boolean isEof(); void open(); void close(); String getStatus(); }
    public interface SeqFileWriter { void write(Map<String,Object> record); void open(); void close(); String getStatus(); }

    private final SeqFileReader exportInput;
    private final SeqFileWriter customerOutput, accountOutput, xrefOutput, transactionOutput, cardOutput, errorOutput;

    private String wsImportDate = "", wsImportTime = "";
    private long totalRecordsRead=0, customerRecordsImported=0, accountRecordsImported=0;
    private long xrefRecordsImported=0, tranRecordsImported=0, cardRecordsImported=0;
    private long errorRecordsWritten=0, unknownRecordTypeCount=0;
    private Map<String,Object> currentExportRecord;

    public CBIMPORT(SeqFileReader exportInput, SeqFileWriter customerOutput, SeqFileWriter accountOutput,
                    SeqFileWriter xrefOutput, SeqFileWriter transactionOutput, SeqFileWriter cardOutput, SeqFileWriter errorOutput) {
        this.exportInput = exportInput; this.customerOutput = customerOutput; this.accountOutput = accountOutput;
        this.xrefOutput = xrefOutput; this.transactionOutput = transactionOutput; this.cardOutput = cardOutput; this.errorOutput = errorOutput;
    }

    /** 0000-MAIN-PROCESSING */
    public void execute() { initialize(); processExportFile(); validateImport(); finalize_(); }

    /** 1000-INITIALIZE */
    private void initialize() {
        LOG.info("CBIMPORT: Starting Customer Data Import");
        LocalDateTime now = LocalDateTime.now();
        wsImportDate = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        wsImportTime = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        openFiles();
        LOG.info("CBIMPORT: Import Date: {} Time: {}", wsImportDate, wsImportTime);
    }

    /** 1100-OPEN-FILES */
    private void openFiles() {
        exportInput.open(); checkStatus("EXPORT-INPUT", exportInput.getStatus());
        customerOutput.open(); checkStatus("CUSTOMER-OUTPUT", customerOutput.getStatus());
        accountOutput.open(); checkStatus("ACCOUNT-OUTPUT", accountOutput.getStatus());
        xrefOutput.open(); checkStatus("XREF-OUTPUT", xrefOutput.getStatus());
        transactionOutput.open(); checkStatus("TRANSACTION-OUTPUT", transactionOutput.getStatus());
        cardOutput.open(); checkStatus("CARD-OUTPUT", cardOutput.getStatus());
        errorOutput.open(); checkStatus("ERROR-OUTPUT", errorOutput.getStatus());
    }

    private void checkStatus(String name, String status) {
        if (!"00".equals(status)) { LOG.error("Cannot open {}, Status: {}", name, status); abendProgram(); }
    }

    /** 2000-PROCESS-EXPORT-FILE */
    private void processExportFile() {
        readExportRecord();
        while (!exportInput.isEof()) { totalRecordsRead++; processRecordByType(); readExportRecord(); }
    }

    /** 2100-READ-EXPORT-RECORD */
    private void readExportRecord() {
        currentExportRecord = exportInput.readNext();
        if (!exportInput.isEof() && !"00".equals(exportInput.getStatus())) { LOG.error("Reading EXPORT-INPUT, Status: {}", exportInput.getStatus()); abendProgram(); }
    }

    /** 2200-PROCESS-RECORD-BY-TYPE */
    private void processRecordByType() {
        String recType = (String) currentExportRecord.getOrDefault("EXPORT-REC-TYPE", "");
        switch (recType) {
            case "C": processCustomerRecord(); break;
            case "A": processAccountRecord(); break;
            case "X": processXrefRecord(); break;
            case "T": processTranRecord(); break;
            case "D": processCardRecord(); break;
            default: processUnknownRecord(); break;
        }
    }

    /** 2300-PROCESS-CUSTOMER-RECORD */
    private void processCustomerRecord() {
        Map<String,Object> cust = new LinkedHashMap<>();
        cust.put("CUST-ID", currentExportRecord.get("EXP-CUST-ID"));
        cust.put("CUST-FIRST-NAME", currentExportRecord.get("EXP-CUST-FIRST-NAME"));
        cust.put("CUST-MIDDLE-NAME", currentExportRecord.get("EXP-CUST-MIDDLE-NAME"));
        cust.put("CUST-LAST-NAME", currentExportRecord.get("EXP-CUST-LAST-NAME"));
        cust.put("CUST-ADDR-LINE-1", currentExportRecord.get("EXP-CUST-ADDR-LINE-1"));
        cust.put("CUST-ADDR-LINE-2", currentExportRecord.get("EXP-CUST-ADDR-LINE-2"));
        cust.put("CUST-ADDR-LINE-3", currentExportRecord.get("EXP-CUST-ADDR-LINE-3"));
        cust.put("CUST-ADDR-STATE-CD", currentExportRecord.get("EXP-CUST-ADDR-STATE-CD"));
        cust.put("CUST-ADDR-COUNTRY-CD", currentExportRecord.get("EXP-CUST-ADDR-COUNTRY-CD"));
        cust.put("CUST-ADDR-ZIP", currentExportRecord.get("EXP-CUST-ADDR-ZIP"));
        cust.put("CUST-PHONE-NUM-1", currentExportRecord.get("EXP-CUST-PHONE-NUM-1"));
        cust.put("CUST-PHONE-NUM-2", currentExportRecord.get("EXP-CUST-PHONE-NUM-2"));
        cust.put("CUST-SSN", currentExportRecord.get("EXP-CUST-SSN"));
        cust.put("CUST-GOVT-ISSUED-ID", currentExportRecord.get("EXP-CUST-GOVT-ISSUED-ID"));
        cust.put("CUST-DOB-YYYY-MM-DD", currentExportRecord.get("EXP-CUST-DOB-YYYY-MM-DD"));
        cust.put("CUST-EFT-ACCOUNT-ID", currentExportRecord.get("EXP-CUST-EFT-ACCOUNT-ID"));
        cust.put("CUST-PRI-CARD-HOLDER-IND", currentExportRecord.get("EXP-CUST-PRI-CARD-HOLDER-IND"));
        cust.put("CUST-FICO-CREDIT-SCORE", currentExportRecord.get("EXP-CUST-FICO-CREDIT-SCORE"));
        customerOutput.write(cust);
        if (!"00".equals(customerOutput.getStatus())) { LOG.error("Writing customer record, Status: {}", customerOutput.getStatus()); abendProgram(); }
        customerRecordsImported++;
    }

    /** 2400-PROCESS-ACCOUNT-RECORD */
    private void processAccountRecord() {
        Map<String,Object> acct = new LinkedHashMap<>();
        acct.put("ACCT-ID", currentExportRecord.get("EXP-ACCT-ID"));
        acct.put("ACCT-ACTIVE-STATUS", currentExportRecord.get("EXP-ACCT-ACTIVE-STATUS"));
        acct.put("ACCT-CURR-BAL", currentExportRecord.get("EXP-ACCT-CURR-BAL"));
        acct.put("ACCT-CREDIT-LIMIT", currentExportRecord.get("EXP-ACCT-CREDIT-LIMIT"));
        acct.put("ACCT-CASH-CREDIT-LIMIT", currentExportRecord.get("EXP-ACCT-CASH-CREDIT-LIMIT"));
        acct.put("ACCT-OPEN-DATE", currentExportRecord.get("EXP-ACCT-OPEN-DATE"));
        acct.put("ACCT-EXPIRAION-DATE", currentExportRecord.get("EXP-ACCT-EXPIRAION-DATE"));
        acct.put("ACCT-REISSUE-DATE", currentExportRecord.get("EXP-ACCT-REISSUE-DATE"));
        acct.put("ACCT-CURR-CYC-CREDIT", currentExportRecord.get("EXP-ACCT-CURR-CYC-CREDIT"));
        acct.put("ACCT-CURR-CYC-DEBIT", currentExportRecord.get("EXP-ACCT-CURR-CYC-DEBIT"));
        acct.put("ACCT-ADDR-ZIP", currentExportRecord.get("EXP-ACCT-ADDR-ZIP"));
        acct.put("ACCT-GROUP-ID", currentExportRecord.get("EXP-ACCT-GROUP-ID"));
        accountOutput.write(acct);
        if (!"00".equals(accountOutput.getStatus())) { LOG.error("Writing account record, Status: {}", accountOutput.getStatus()); abendProgram(); }
        accountRecordsImported++;
    }

    /** 2500-PROCESS-XREF-RECORD */
    private void processXrefRecord() {
        Map<String,Object> xref = new LinkedHashMap<>();
        xref.put("XREF-CARD-NUM", currentExportRecord.get("EXP-XREF-CARD-NUM"));
        xref.put("XREF-CUST-ID", currentExportRecord.get("EXP-XREF-CUST-ID"));
        xref.put("XREF-ACCT-ID", currentExportRecord.get("EXP-XREF-ACCT-ID"));
        xrefOutput.write(xref);
        if (!"00".equals(xrefOutput.getStatus())) { LOG.error("Writing xref record, Status: {}", xrefOutput.getStatus()); abendProgram(); }
        xrefRecordsImported++;
    }

    /** 2600-PROCESS-TRAN-RECORD */
    private void processTranRecord() {
        Map<String,Object> tran = new LinkedHashMap<>();
        tran.put("TRAN-ID", currentExportRecord.get("EXP-TRAN-ID"));
        tran.put("TRAN-TYPE-CD", currentExportRecord.get("EXP-TRAN-TYPE-CD"));
        tran.put("TRAN-CAT-CD", currentExportRecord.get("EXP-TRAN-CAT-CD"));
        tran.put("TRAN-SOURCE", currentExportRecord.get("EXP-TRAN-SOURCE"));
        tran.put("TRAN-DESC", currentExportRecord.get("EXP-TRAN-DESC"));
        tran.put("TRAN-AMT", currentExportRecord.get("EXP-TRAN-AMT"));
        tran.put("TRAN-MERCHANT-ID", currentExportRecord.get("EXP-TRAN-MERCHANT-ID"));
        tran.put("TRAN-MERCHANT-NAME", currentExportRecord.get("EXP-TRAN-MERCHANT-NAME"));
        tran.put("TRAN-MERCHANT-CITY", currentExportRecord.get("EXP-TRAN-MERCHANT-CITY"));
        tran.put("TRAN-MERCHANT-ZIP", currentExportRecord.get("EXP-TRAN-MERCHANT-ZIP"));
        tran.put("TRAN-CARD-NUM", currentExportRecord.get("EXP-TRAN-CARD-NUM"));
        tran.put("TRAN-ORIG-TS", currentExportRecord.get("EXP-TRAN-ORIG-TS"));
        tran.put("TRAN-PROC-TS", currentExportRecord.get("EXP-TRAN-PROC-TS"));
        transactionOutput.write(tran);
        if (!"00".equals(transactionOutput.getStatus())) { LOG.error("Writing transaction record, Status: {}", transactionOutput.getStatus()); abendProgram(); }
        tranRecordsImported++;
    }

    /** 2650-PROCESS-CARD-RECORD */
    private void processCardRecord() {
        Map<String,Object> card = new LinkedHashMap<>();
        card.put("CARD-NUM", currentExportRecord.get("EXP-CARD-NUM"));
        card.put("CARD-ACCT-ID", currentExportRecord.get("EXP-CARD-ACCT-ID"));
        card.put("CARD-CVV-CD", currentExportRecord.get("EXP-CARD-CVV-CD"));
        card.put("CARD-EMBOSSED-NAME", currentExportRecord.get("EXP-CARD-EMBOSSED-NAME"));
        card.put("CARD-EXPIRAION-DATE", currentExportRecord.get("EXP-CARD-EXPIRAION-DATE"));
        card.put("CARD-ACTIVE-STATUS", currentExportRecord.get("EXP-CARD-ACTIVE-STATUS"));
        cardOutput.write(card);
        if (!"00".equals(cardOutput.getStatus())) { LOG.error("Writing card record, Status: {}", cardOutput.getStatus()); abendProgram(); }
        cardRecordsImported++;
    }

    /** 2700-PROCESS-UNKNOWN-RECORD */
    private void processUnknownRecord() {
        unknownRecordTypeCount++;
        Map<String,Object> err = new LinkedHashMap<>();
        err.put("ERR-TIMESTAMP", LocalDateTime.now().toString());
        err.put("ERR-RECORD-TYPE", currentExportRecord.getOrDefault("EXPORT-REC-TYPE", "?"));
        err.put("ERR-SEQUENCE", currentExportRecord.getOrDefault("EXPORT-SEQUENCE-NUM", 0));
        err.put("ERR-MESSAGE", "Unknown record type encountered");
        writeError(err);
    }

    /** 2750-WRITE-ERROR */
    private void writeError(Map<String,Object> err) {
        errorOutput.write(err);
        if (!"00".equals(errorOutput.getStatus())) { LOG.error("Writing error record, Status: {}", errorOutput.getStatus()); }
        errorRecordsWritten++;
    }

    /** 3000-VALIDATE-IMPORT */
    private void validateImport() {
        LOG.info("CBIMPORT: Import validation completed");
        LOG.info("CBIMPORT: No validation errors detected");
    }

    /** 4000-FINALIZE */
    private void finalize_() {
        exportInput.close(); customerOutput.close(); accountOutput.close();
        xrefOutput.close(); transactionOutput.close(); cardOutput.close(); errorOutput.close();
        LOG.info("CBIMPORT: Import completed");
        LOG.info("CBIMPORT: Total Records Read: {}", totalRecordsRead);
        LOG.info("CBIMPORT: Customers Imported: {}", customerRecordsImported);
        LOG.info("CBIMPORT: Accounts Imported: {}", accountRecordsImported);
        LOG.info("CBIMPORT: XRefs Imported: {}", xrefRecordsImported);
        LOG.info("CBIMPORT: Transactions Imported: {}", tranRecordsImported);
        LOG.info("CBIMPORT: Cards Imported: {}", cardRecordsImported);
        LOG.info("CBIMPORT: Errors Written: {}", errorRecordsWritten);
        LOG.info("CBIMPORT: Unknown Record Types: {}", unknownRecordTypeCount);
    }

    /** 9999-ABEND-PROGRAM */
    private void abendProgram() {
        LOG.error("CBIMPORT: ABENDING PROGRAM");
        throw new RuntimeException("CBIMPORT: ABEND");
    }
}
