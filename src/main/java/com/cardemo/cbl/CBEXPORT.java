package com.cardemo.cbl;

import com.cardemo.cpy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Java translation of CBEXPORT.cbl (583 lines, 22 paragraphs)
 * BATCH - Export Customer Data for Branch Migration.
 * Reads normalized CardDemo files and creates multi-record export file.
 */
public class CBEXPORT {
    private static final Logger LOG = LoggerFactory.getLogger(CBEXPORT.class);

    public interface IndexedFileReader<T> { T readNext(); boolean isEof(); void open(); void close(); String getStatus(); }
    public interface IndexedFileWriter { void open(); void write(Map<String,Object> record); void close(); String getStatus(); }

    private final IndexedFileReader<Map<String,Object>> customerInput;
    private final IndexedFileReader<Map<String,Object>> accountInput;
    private final IndexedFileReader<Map<String,Object>> xrefInput;
    private final IndexedFileReader<Map<String,Object>> transactionInput;
    private final IndexedFileReader<Map<String,Object>> cardInput;
    private final IndexedFileWriter exportOutput;

    // Export control
    private String wsExportDate = "", wsExportTime = "", wsFormattedTimestamp = "";
    private long wsSequenceCounter = 0;
    // Statistics
    private long customerRecordsExported = 0, accountRecordsExported = 0;
    private long xrefRecordsExported = 0, tranRecordsExported = 0;
    private long cardRecordsExported = 0, totalRecordsExported = 0;
    // Current records
    private Map<String,Object> currentCustomer, currentAccount, currentXref, currentTransaction, currentCard;

    public CBEXPORT(IndexedFileReader<Map<String,Object>> customerInput,
                    IndexedFileReader<Map<String,Object>> accountInput,
                    IndexedFileReader<Map<String,Object>> xrefInput,
                    IndexedFileReader<Map<String,Object>> transactionInput,
                    IndexedFileReader<Map<String,Object>> cardInput,
                    IndexedFileWriter exportOutput) {
        this.customerInput = customerInput; this.accountInput = accountInput;
        this.xrefInput = xrefInput; this.transactionInput = transactionInput;
        this.cardInput = cardInput; this.exportOutput = exportOutput;
    }

    /** 0000-MAIN-PROCESSING */
    public void execute() {
        initialize();
        exportCustomers();
        exportAccounts();
        exportXrefs();
        exportTransactions();
        exportCards();
        finalize_();
    }

    /** 1000-INITIALIZE */
    private void initialize() {
        LOG.info("CBEXPORT: Starting Customer Data Export");
        generateTimestamp();
        openFiles();
        LOG.info("CBEXPORT: Export Date: {} Time: {}", wsExportDate, wsExportTime);
    }

    /** 1050-GENERATE-TIMESTAMP */
    private void generateTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        wsExportDate = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        wsExportTime = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        wsFormattedTimestamp = wsExportDate + " " + wsExportTime + ".00";
    }

    /** 1100-OPEN-FILES */
    private void openFiles() {
        customerInput.open(); if (!"00".equals(customerInput.getStatus())) { LOG.error("Cannot open CUSTOMER-INPUT, Status: {}", customerInput.getStatus()); abendProgram(); }
        accountInput.open(); if (!"00".equals(accountInput.getStatus())) { LOG.error("Cannot open ACCOUNT-INPUT, Status: {}", accountInput.getStatus()); abendProgram(); }
        xrefInput.open(); if (!"00".equals(xrefInput.getStatus())) { LOG.error("Cannot open XREF-INPUT, Status: {}", xrefInput.getStatus()); abendProgram(); }
        transactionInput.open(); if (!"00".equals(transactionInput.getStatus())) { LOG.error("Cannot open TRANSACTION-INPUT, Status: {}", transactionInput.getStatus()); abendProgram(); }
        cardInput.open(); if (!"00".equals(cardInput.getStatus())) { LOG.error("Cannot open CARD-INPUT, Status: {}", cardInput.getStatus()); abendProgram(); }
        exportOutput.open(); if (!"00".equals(exportOutput.getStatus())) { LOG.error("Cannot open EXPORT-OUTPUT, Status: {}", exportOutput.getStatus()); abendProgram(); }
    }

    /** 2000-EXPORT-CUSTOMERS */
    private void exportCustomers() {
        LOG.info("CBEXPORT: Processing customer records");
        readCustomerRecord();
        while (!customerInput.isEof()) { createCustomerExpRec(); readCustomerRecord(); }
        LOG.info("CBEXPORT: Customers exported: {}", customerRecordsExported);
    }

    /** 2100-READ-CUSTOMER-RECORD */
    private void readCustomerRecord() {
        currentCustomer = customerInput.readNext();
        if (!customerInput.isEof() && !"00".equals(customerInput.getStatus())) { LOG.error("Reading CUSTOMER-INPUT, Status: {}", customerInput.getStatus()); abendProgram(); }
    }

    /** 2200-CREATE-CUSTOMER-EXP-REC */
    private void createCustomerExpRec() {
        Map<String,Object> exp = newExportRecord("C");
        exp.put("EXP-CUST-ID", currentCustomer.get("CUST-ID"));
        exp.put("EXP-CUST-FIRST-NAME", currentCustomer.get("CUST-FIRST-NAME"));
        exp.put("EXP-CUST-MIDDLE-NAME", currentCustomer.get("CUST-MIDDLE-NAME"));
        exp.put("EXP-CUST-LAST-NAME", currentCustomer.get("CUST-LAST-NAME"));
        exp.put("EXP-CUST-ADDR-LINE-1", currentCustomer.get("CUST-ADDR-LINE-1"));
        exp.put("EXP-CUST-ADDR-LINE-2", currentCustomer.get("CUST-ADDR-LINE-2"));
        exp.put("EXP-CUST-ADDR-LINE-3", currentCustomer.get("CUST-ADDR-LINE-3"));
        exp.put("EXP-CUST-ADDR-STATE-CD", currentCustomer.get("CUST-ADDR-STATE-CD"));
        exp.put("EXP-CUST-ADDR-COUNTRY-CD", currentCustomer.get("CUST-ADDR-COUNTRY-CD"));
        exp.put("EXP-CUST-ADDR-ZIP", currentCustomer.get("CUST-ADDR-ZIP"));
        exp.put("EXP-CUST-PHONE-NUM-1", currentCustomer.get("CUST-PHONE-NUM-1"));
        exp.put("EXP-CUST-PHONE-NUM-2", currentCustomer.get("CUST-PHONE-NUM-2"));
        exp.put("EXP-CUST-SSN", currentCustomer.get("CUST-SSN"));
        exp.put("EXP-CUST-GOVT-ISSUED-ID", currentCustomer.get("CUST-GOVT-ISSUED-ID"));
        exp.put("EXP-CUST-DOB-YYYY-MM-DD", currentCustomer.get("CUST-DOB-YYYY-MM-DD"));
        exp.put("EXP-CUST-EFT-ACCOUNT-ID", currentCustomer.get("CUST-EFT-ACCOUNT-ID"));
        exp.put("EXP-CUST-PRI-CARD-HOLDER-IND", currentCustomer.get("CUST-PRI-CARD-HOLDER-IND"));
        exp.put("EXP-CUST-FICO-CREDIT-SCORE", currentCustomer.get("CUST-FICO-CREDIT-SCORE"));
        writeExportRecord(exp);
        customerRecordsExported++; totalRecordsExported++;
    }

    /** 3000-EXPORT-ACCOUNTS */
    private void exportAccounts() {
        LOG.info("CBEXPORT: Processing account records");
        readAccountRecord();
        while (!accountInput.isEof()) { createAccountExpRec(); readAccountRecord(); }
        LOG.info("CBEXPORT: Accounts exported: {}", accountRecordsExported);
    }

    /** 3100-READ-ACCOUNT-RECORD */
    private void readAccountRecord() {
        currentAccount = accountInput.readNext();
        if (!accountInput.isEof() && !"00".equals(accountInput.getStatus())) { LOG.error("Reading ACCOUNT-INPUT, Status: {}", accountInput.getStatus()); abendProgram(); }
    }

    /** 3200-CREATE-ACCOUNT-EXP-REC */
    private void createAccountExpRec() {
        Map<String,Object> exp = newExportRecord("A");
        exp.put("EXP-ACCT-ID", currentAccount.get("ACCT-ID"));
        exp.put("EXP-ACCT-ACTIVE-STATUS", currentAccount.get("ACCT-ACTIVE-STATUS"));
        exp.put("EXP-ACCT-CURR-BAL", currentAccount.get("ACCT-CURR-BAL"));
        exp.put("EXP-ACCT-CREDIT-LIMIT", currentAccount.get("ACCT-CREDIT-LIMIT"));
        exp.put("EXP-ACCT-CASH-CREDIT-LIMIT", currentAccount.get("ACCT-CASH-CREDIT-LIMIT"));
        exp.put("EXP-ACCT-OPEN-DATE", currentAccount.get("ACCT-OPEN-DATE"));
        exp.put("EXP-ACCT-EXPIRAION-DATE", currentAccount.get("ACCT-EXPIRAION-DATE"));
        exp.put("EXP-ACCT-REISSUE-DATE", currentAccount.get("ACCT-REISSUE-DATE"));
        exp.put("EXP-ACCT-CURR-CYC-CREDIT", currentAccount.get("ACCT-CURR-CYC-CREDIT"));
        exp.put("EXP-ACCT-CURR-CYC-DEBIT", currentAccount.get("ACCT-CURR-CYC-DEBIT"));
        exp.put("EXP-ACCT-ADDR-ZIP", currentAccount.get("ACCT-ADDR-ZIP"));
        exp.put("EXP-ACCT-GROUP-ID", currentAccount.get("ACCT-GROUP-ID"));
        writeExportRecord(exp);
        accountRecordsExported++; totalRecordsExported++;
    }

    /** 4000-EXPORT-XREFS */
    private void exportXrefs() {
        LOG.info("CBEXPORT: Processing cross-reference records");
        readXrefRecord();
        while (!xrefInput.isEof()) { createXrefExportRecord(); readXrefRecord(); }
        LOG.info("CBEXPORT: Cross-references exported: {}", xrefRecordsExported);
    }

    /** 4100-READ-XREF-RECORD */
    private void readXrefRecord() {
        currentXref = xrefInput.readNext();
        if (!xrefInput.isEof() && !"00".equals(xrefInput.getStatus())) { LOG.error("Reading XREF-INPUT, Status: {}", xrefInput.getStatus()); abendProgram(); }
    }

    /** 4200-CREATE-XREF-EXPORT-RECORD */
    private void createXrefExportRecord() {
        Map<String,Object> exp = newExportRecord("X");
        exp.put("EXP-XREF-CARD-NUM", currentXref.get("XREF-CARD-NUM"));
        exp.put("EXP-XREF-CUST-ID", currentXref.get("XREF-CUST-ID"));
        exp.put("EXP-XREF-ACCT-ID", currentXref.get("XREF-ACCT-ID"));
        writeExportRecord(exp);
        xrefRecordsExported++; totalRecordsExported++;
    }

    /** 5000-EXPORT-TRANSACTIONS */
    private void exportTransactions() {
        LOG.info("CBEXPORT: Processing transaction records");
        readTransactionRecord();
        while (!transactionInput.isEof()) { createTranExpRec(); readTransactionRecord(); }
        LOG.info("CBEXPORT: Transactions exported: {}", tranRecordsExported);
    }

    /** 5100-READ-TRANSACTION-RECORD */
    private void readTransactionRecord() {
        currentTransaction = transactionInput.readNext();
        if (!transactionInput.isEof() && !"00".equals(transactionInput.getStatus())) { LOG.error("Reading TRANSACTION-INPUT, Status: {}", transactionInput.getStatus()); abendProgram(); }
    }

    /** 5200-CREATE-TRAN-EXP-REC */
    private void createTranExpRec() {
        Map<String,Object> exp = newExportRecord("T");
        exp.put("EXP-TRAN-ID", currentTransaction.get("TRAN-ID"));
        exp.put("EXP-TRAN-TYPE-CD", currentTransaction.get("TRAN-TYPE-CD"));
        exp.put("EXP-TRAN-CAT-CD", currentTransaction.get("TRAN-CAT-CD"));
        exp.put("EXP-TRAN-SOURCE", currentTransaction.get("TRAN-SOURCE"));
        exp.put("EXP-TRAN-DESC", currentTransaction.get("TRAN-DESC"));
        exp.put("EXP-TRAN-AMT", currentTransaction.get("TRAN-AMT"));
        exp.put("EXP-TRAN-MERCHANT-ID", currentTransaction.get("TRAN-MERCHANT-ID"));
        exp.put("EXP-TRAN-MERCHANT-NAME", currentTransaction.get("TRAN-MERCHANT-NAME"));
        exp.put("EXP-TRAN-MERCHANT-CITY", currentTransaction.get("TRAN-MERCHANT-CITY"));
        exp.put("EXP-TRAN-MERCHANT-ZIP", currentTransaction.get("TRAN-MERCHANT-ZIP"));
        exp.put("EXP-TRAN-CARD-NUM", currentTransaction.get("TRAN-CARD-NUM"));
        exp.put("EXP-TRAN-ORIG-TS", currentTransaction.get("TRAN-ORIG-TS"));
        exp.put("EXP-TRAN-PROC-TS", currentTransaction.get("TRAN-PROC-TS"));
        writeExportRecord(exp);
        tranRecordsExported++; totalRecordsExported++;
    }

    /** 5500-EXPORT-CARDS */
    private void exportCards() {
        LOG.info("CBEXPORT: Processing card records");
        readCardRecord();
        while (!cardInput.isEof()) { createCardExportRecord(); readCardRecord(); }
        LOG.info("CBEXPORT: Cards exported: {}", cardRecordsExported);
    }

    /** 5600-READ-CARD-RECORD */
    private void readCardRecord() {
        currentCard = cardInput.readNext();
        if (!cardInput.isEof() && !"00".equals(cardInput.getStatus())) { LOG.error("Reading CARD-INPUT, Status: {}", cardInput.getStatus()); abendProgram(); }
    }

    /** 5700-CREATE-CARD-EXPORT-RECORD */
    private void createCardExportRecord() {
        Map<String,Object> exp = newExportRecord("D");
        exp.put("EXP-CARD-NUM", currentCard.get("CARD-NUM"));
        exp.put("EXP-CARD-ACCT-ID", currentCard.get("CARD-ACCT-ID"));
        exp.put("EXP-CARD-CVV-CD", currentCard.get("CARD-CVV-CD"));
        exp.put("EXP-CARD-EMBOSSED-NAME", currentCard.get("CARD-EMBOSSED-NAME"));
        exp.put("EXP-CARD-EXPIRAION-DATE", currentCard.get("CARD-EXPIRAION-DATE"));
        exp.put("EXP-CARD-ACTIVE-STATUS", currentCard.get("CARD-ACTIVE-STATUS"));
        writeExportRecord(exp);
        cardRecordsExported++; totalRecordsExported++;
    }

    /** 6000-FINALIZE */
    private void finalize_() {
        customerInput.close(); accountInput.close(); xrefInput.close();
        transactionInput.close(); cardInput.close(); exportOutput.close();
        LOG.info("CBEXPORT: Export completed");
        LOG.info("CBEXPORT: Customers Exported: {}", customerRecordsExported);
        LOG.info("CBEXPORT: Accounts Exported: {}", accountRecordsExported);
        LOG.info("CBEXPORT: XRefs Exported: {}", xrefRecordsExported);
        LOG.info("CBEXPORT: Transactions Exported: {}", tranRecordsExported);
        LOG.info("CBEXPORT: Cards Exported: {}", cardRecordsExported);
        LOG.info("CBEXPORT: Total Records Exported: {}", totalRecordsExported);
    }

    /** 9999-ABEND-PROGRAM */
    private void abendProgram() {
        LOG.error("CBEXPORT: ABENDING PROGRAM");
        throw new RuntimeException("CBEXPORT: ABEND");
    }

    // Helper: create new export record with common fields
    private Map<String,Object> newExportRecord(String recType) {
        Map<String,Object> rec = new LinkedHashMap<>();
        rec.put("EXPORT-REC-TYPE", recType);
        rec.put("EXPORT-TIMESTAMP", wsFormattedTimestamp);
        wsSequenceCounter++;
        rec.put("EXPORT-SEQUENCE-NUM", wsSequenceCounter);
        rec.put("EXPORT-BRANCH-ID", "0001");
        rec.put("EXPORT-REGION-CODE", "NORTH");
        return rec;
    }

    private void writeExportRecord(Map<String,Object> rec) {
        exportOutput.write(rec);
        if (!"00".equals(exportOutput.getStatus())) { LOG.error("Writing export record, Status: {}", exportOutput.getStatus()); abendProgram(); }
    }
}
