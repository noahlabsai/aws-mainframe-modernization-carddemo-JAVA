package com.cardemo.batch;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Java translation of CBIMPORT.cbl - Import Customer Data from Branch
 * Migration Export. Reads multi-record export file and splits into
 * normalized CardDemo tables.
 *
 * COBOL flow:
 *   0000-MAIN-PROCESSING
 *     PERFORM 1000-INITIALIZE
 *     PERFORM 2000-PROCESS-IMPORT-FILE
 *     PERFORM 9000-FINALIZE
 */
@Component
public class ImportBatchProcessor {

    private static final Logger log = LoggerFactory.getLogger(ImportBatchProcessor.class);

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CardXrefRepository cardXrefRepository;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    /* WS-IMPORT-STATISTICS */
    private long customerRecordsImported;
    private long accountRecordsImported;
    private long xrefRecordsImported;
    private long tranRecordsImported;
    private long cardRecordsImported;
    private long errorRecordsWritten;
    private long totalRecordsRead;

    public ImportBatchProcessor(CustomerRepository customerRepository,
                                AccountRepository accountRepository,
                                CardXrefRepository cardXrefRepository,
                                TransactionRepository transactionRepository,
                                CardRepository cardRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
    }

    /**
     * Main entry — mirrors 0000-MAIN-PROCESSING.
     */
    @Transactional
    public ImportStatistics runImport(Path inputPath) {
        log.info("CBIMPORT: Starting Customer Data Import");
        resetStatistics();

        try (BufferedReader reader = Files.newBufferedReader(inputPath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                totalRecordsRead++;
                processRecord(line);
            }
        } catch (IOException e) {
            log.error("CBIMPORT: ABENDING PROGRAM - {}", e.getMessage());
            throw new CardDemoException("CBIMPORT", "FILE-READ-ERROR", e.getMessage());
        }

        logFinalStatistics();
        return new ImportStatistics(customerRecordsImported, accountRecordsImported,
                xrefRecordsImported, tranRecordsImported, cardRecordsImported,
                errorRecordsWritten, totalRecordsRead);
    }

    /* ------------------------------------------------------------------ */
    /* 2000-PROCESS-IMPORT-FILE — route by record type                    */
    /* ------------------------------------------------------------------ */
    private void processRecord(String line) {
        if (line == null || line.isEmpty()) {
            errorRecordsWritten++;
            return;
        }
        String recType = line.substring(0, 1);
        try {
            switch (recType) {
                case "C" -> importCustomer(line);
                case "A" -> importAccount(line);
                case "X" -> importXref(line);
                case "T" -> importTransaction(line);
                case "D" -> importCard(line);
                default -> {
                    log.warn("CBIMPORT: Unknown record type '{}' at record {}",
                            recType, totalRecordsRead);
                    errorRecordsWritten++;
                }
            }
        } catch (Exception e) {
            log.error("CBIMPORT: Error processing record {}: {}",
                    totalRecordsRead, e.getMessage());
            errorRecordsWritten++;
        }
    }

    /* ------------------------------------------------------------------ */
    /* 2200-CREATE-CUSTOMER — mirrors MOVE fields from export rec         */
    /* ------------------------------------------------------------------ */
    private void importCustomer(String line) {
        ExportRecord exp = ExportRecord.fromFixedLengthRecord(line);
        CustomerRecord c = new CustomerRecord();
        c.setCustId(exp.getExpCustId());
        c.setCustFirstName(exp.getExpCustFirstName());
        c.setCustMiddleName(exp.getExpCustMiddleName());
        c.setCustLastName(exp.getExpCustLastName());
        c.setCustAddrLine1(exp.getExpCustAddrLine1());
        c.setCustAddrLine2(exp.getExpCustAddrLine2());
        c.setCustAddrLine3(exp.getExpCustAddrLine3());
        c.setCustAddrStateCd(exp.getExpCustAddrStateCd());
        c.setCustAddrCountryCd(exp.getExpCustAddrCountryCd());
        c.setCustAddrZip(exp.getExpCustAddrZip());
        c.setCustPhoneNum1(exp.getExpCustPhoneNum1());
        c.setCustPhoneNum2(exp.getExpCustPhoneNum2());
        c.setCustSsn(exp.getExpCustSsn());
        c.setCustGovtIssuedId(exp.getExpCustGovtIssuedId());
        c.setCustDobYyyyMmDd(exp.getExpCustDobYyyyMmDd());
        c.setCustEftAccountId(exp.getExpCustEftAccountId());
        c.setCustPriCardHolderInd(exp.getExpCustPriCardHolderInd());
        c.setCustFicoCreditScore(exp.getExpCustFicoCreditScore());
        customerRepository.save(c);
        customerRecordsImported++;
    }

    /* ------------------------------------------------------------------ */
    /* 3200-CREATE-ACCOUNT                                                */
    /* ------------------------------------------------------------------ */
    private void importAccount(String line) {
        ExportRecord exp = ExportRecord.fromFixedLengthRecord(line);
        AccountRecord a = new AccountRecord();
        a.setAcctId(exp.getExpAcctId());
        a.setAcctActiveStatus(exp.getExpAcctActiveStatus());
        a.setAcctCurrBal(exp.getExpAcctCurrBal());
        a.setAcctCreditLimit(exp.getExpAcctCreditLimit());
        a.setAcctCashCreditLimit(exp.getExpAcctCashCreditLimit());
        a.setAcctOpenDate(exp.getExpAcctOpenDate());
        a.setAcctExpiraionDate(exp.getExpAcctExpiraionDate());
        a.setAcctReissueDate(exp.getExpAcctReissueDate());
        a.setAcctCurrCycCredit(exp.getExpAcctCurrCycCredit());
        a.setAcctCurrCycDebit(exp.getExpAcctCurrCycDebit());
        a.setAcctAddrZip(exp.getExpAcctAddrZip());
        a.setAcctGroupId(exp.getExpAcctGroupId());
        accountRepository.save(a);
        accountRecordsImported++;
    }

    /* ------------------------------------------------------------------ */
    /* 4200-CREATE-XREF                                                   */
    /* ------------------------------------------------------------------ */
    private void importXref(String line) {
        ExportRecord exp = ExportRecord.fromFixedLengthRecord(line);
        CardXrefRecord x = new CardXrefRecord();
        x.setXrefCardNum(exp.getExpXrefCardNum());
        x.setXrefCustId(exp.getExpXrefCustId());
        x.setXrefAcctId(exp.getExpXrefAcctId());
        cardXrefRepository.save(x);
        xrefRecordsImported++;
    }

    /* ------------------------------------------------------------------ */
    /* 5200-CREATE-TRANSACTION                                            */
    /* ------------------------------------------------------------------ */
    private void importTransaction(String line) {
        ExportRecord exp = ExportRecord.fromFixedLengthRecord(line);
        TransactionRecord t = new TransactionRecord();
        t.setTranId(exp.getExpTranId());
        t.setTranTypeCd(exp.getExpTranTypeCd());
        t.setTranCatCd(exp.getExpTranCatCd());
        t.setTranSource(exp.getExpTranSource());
        t.setTranDesc(exp.getExpTranDesc());
        t.setTranAmt(exp.getExpTranAmt());
        t.setTranMerchantId(exp.getExpTranMerchantId());
        t.setTranMerchantName(exp.getExpTranMerchantName());
        t.setTranMerchantCity(exp.getExpTranMerchantCity());
        t.setTranMerchantZip(exp.getExpTranMerchantZip());
        t.setTranCardNum(exp.getExpTranCardNum());
        t.setTranOrigTs(exp.getExpTranOrigTs());
        t.setTranProcTs(exp.getExpTranProcTs());
        transactionRepository.save(t);
        tranRecordsImported++;
    }

    /* ------------------------------------------------------------------ */
    /* 5600-CREATE-CARD                                                   */
    /* ------------------------------------------------------------------ */
    private void importCard(String line) {
        ExportRecord exp = ExportRecord.fromFixedLengthRecord(line);
        CardRecord c = new CardRecord();
        c.setCardNum(exp.getExpCardNum());
        c.setCardAcctId(exp.getExpCardAcctId());
        c.setCardCvvCd(exp.getExpCardCvvCd());
        c.setCardEmbossedName(exp.getExpCardEmbossedName());
        c.setCardExpiraionDate(exp.getExpCardExpiraionDate());
        c.setCardActiveStatus(exp.getExpCardActiveStatus());
        cardRepository.save(c);
        cardRecordsImported++;
    }

    private void logFinalStatistics() {
        log.info("CBIMPORT: Import completed");
        log.info("CBIMPORT: Total Records Read: {}", totalRecordsRead);
        log.info("CBIMPORT: Customers Imported: {}", customerRecordsImported);
        log.info("CBIMPORT: Accounts Imported: {}", accountRecordsImported);
        log.info("CBIMPORT: XRefs Imported: {}", xrefRecordsImported);
        log.info("CBIMPORT: Transactions Imported: {}", tranRecordsImported);
        log.info("CBIMPORT: Cards Imported: {}", cardRecordsImported);
        log.info("CBIMPORT: Error Records: {}", errorRecordsWritten);
    }

    private void resetStatistics() {
        customerRecordsImported = 0;
        accountRecordsImported = 0;
        xrefRecordsImported = 0;
        tranRecordsImported = 0;
        cardRecordsImported = 0;
        errorRecordsWritten = 0;
        totalRecordsRead = 0;
    }

    public record ImportStatistics(
            long customerRecords, long accountRecords,
            long xrefRecords, long tranRecords, long cardRecords,
            long errorRecords, long totalRecords
    ) {}
}