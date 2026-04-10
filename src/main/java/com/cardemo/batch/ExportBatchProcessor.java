package com.cardemo.batch;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Java translation of CBEXPORT.cbl - Export Customer Data for Branch Migration.
 * Reads normalized CardDemo tables and creates multi-record export file.
 *
 * COBOL flow:
 *   0000-MAIN-PROCESSING
 *     PERFORM 1000-INITIALIZE
 *     PERFORM 2000-EXPORT-CUSTOMERS
 *     PERFORM 3000-EXPORT-ACCOUNTS
 *     PERFORM 4000-EXPORT-XREFS
 *     PERFORM 5000-EXPORT-TRANSACTIONS
 *     PERFORM 5500-EXPORT-CARDS
 *     PERFORM 6000-FINALIZE
 */
@Component
public class ExportBatchProcessor {

    private static final Logger log = LoggerFactory.getLogger(ExportBatchProcessor.class);

    private static final String DEFAULT_BRANCH_ID = "0001";
    private static final String DEFAULT_REGION_CODE = "NORTH";
    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CardXrefRepository cardXrefRepository;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    /* Statistics — mirrors WS-EXPORT-STATISTICS */
    private long customerRecordsExported;
    private long accountRecordsExported;
    private long xrefRecordsExported;
    private long tranRecordsExported;
    private long cardRecordsExported;
    private long totalRecordsExported;

    private final AtomicLong sequenceCounter = new AtomicLong(0);

    public ExportBatchProcessor(CustomerRepository customerRepository,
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
    public ExportStatistics runExport(Path outputPath) {
        log.info("CBEXPORT: Starting Customer Data Export");

        resetStatistics();
        String formattedTimestamp = LocalDateTime.now().format(TS_FMT);
        String exportDate = formattedTimestamp.substring(0, 10);
        String exportTime = formattedTimestamp.substring(11, 19);

        log.info("CBEXPORT: Export Date: {}", exportDate);
        log.info("CBEXPORT: Export Time: {}", exportTime);

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            exportCustomers(writer, formattedTimestamp);
            exportAccounts(writer, formattedTimestamp);
            exportXrefs(writer, formattedTimestamp);
            exportTransactions(writer, formattedTimestamp);
            exportCards(writer, formattedTimestamp);
        } catch (IOException e) {
            log.error("CBEXPORT: ABENDING PROGRAM - {}", e.getMessage());
            throw new CardDemoException("CBEXPORT", "FILE-WRITE-ERROR", e.getMessage());
        }

        logFinalStatistics();
        return new ExportStatistics(customerRecordsExported, accountRecordsExported,
                xrefRecordsExported, tranRecordsExported, cardRecordsExported,
                totalRecordsExported);
    }

    /* ------------------------------------------------------------------ */
    /* 2000-EXPORT-CUSTOMERS                                              */
    /* ------------------------------------------------------------------ */
    private void exportCustomers(BufferedWriter writer, String timestamp) throws IOException {
        log.info("CBEXPORT: Processing customer records");
        List<CustomerRecord> customers = customerRepository.findAll();
        for (CustomerRecord c : customers) {
            ExportRecord rec = new ExportRecord();
            rec.setRecType("C");
            rec.setTimestamp(timestamp);
            rec.setSequenceNum(sequenceCounter.incrementAndGet());
            rec.setBranchId(DEFAULT_BRANCH_ID);
            rec.setRegionCode(DEFAULT_REGION_CODE);

            rec.setExpCustId((int) c.getCustId());
            rec.setExpCustFirstName(c.getCustFirstName());
            rec.setExpCustMiddleName(c.getCustMiddleName());
            rec.setExpCustLastName(c.getCustLastName());
            rec.setExpCustAddrLine1(c.getCustAddrLine1());
            rec.setExpCustAddrLine2(c.getCustAddrLine2());
            rec.setExpCustAddrLine3(c.getCustAddrLine3());
            rec.setExpCustAddrStateCd(c.getCustAddrStateCd());
            rec.setExpCustAddrCountryCd(c.getCustAddrCountryCd());
            rec.setExpCustAddrZip(c.getCustAddrZip());
            rec.setExpCustPhoneNum1(c.getCustPhoneNum1());
            rec.setExpCustPhoneNum2(c.getCustPhoneNum2());
            rec.setExpCustSsn((int) c.getCustSsn());
            rec.setExpCustGovtIssuedId(c.getCustGovtIssuedId());
            rec.setExpCustDobYyyyMmDd(c.getCustDobYyyyMmDd());
            rec.setExpCustEftAccountId(c.getCustEftAccountId());
            rec.setExpCustPriCardHolderInd(c.getCustPriCardHolderInd());
            rec.setExpCustFicoCreditScore(c.getCustFicoCreditScore());

            writer.write(rec.toFixedLengthRecord());
            writer.newLine();
            customerRecordsExported++;
            totalRecordsExported++;
        }
        log.info("CBEXPORT: Customers exported: {}", customerRecordsExported);
    }

    /* ------------------------------------------------------------------ */
    /* 3000-EXPORT-ACCOUNTS                                               */
    /* ------------------------------------------------------------------ */
    private void exportAccounts(BufferedWriter writer, String timestamp) throws IOException {
        log.info("CBEXPORT: Processing account records");
        List<AccountRecord> accounts = accountRepository.findAll();
        for (AccountRecord a : accounts) {
            ExportRecord rec = new ExportRecord();
            rec.setRecType("A");
            rec.setTimestamp(timestamp);
            rec.setSequenceNum(sequenceCounter.incrementAndGet());
            rec.setBranchId(DEFAULT_BRANCH_ID);
            rec.setRegionCode(DEFAULT_REGION_CODE);

            rec.setExpAcctId(a.getAcctId());
            rec.setExpAcctActiveStatus(a.getAcctActiveStatus());
            rec.setExpAcctCurrBal(a.getAcctCurrBal());
            rec.setExpAcctCreditLimit(a.getAcctCreditLimit());
            rec.setExpAcctCashCreditLimit(a.getAcctCashCreditLimit());
            rec.setExpAcctOpenDate(a.getAcctOpenDate());
            rec.setExpAcctExpiraionDate(a.getAcctExpiraionDate());
            rec.setExpAcctReissueDate(a.getAcctReissueDate());
            rec.setExpAcctCurrCycCredit(a.getAcctCurrCycCredit());
            rec.setExpAcctCurrCycDebit(a.getAcctCurrCycDebit());
            rec.setExpAcctAddrZip(a.getAcctAddrZip());
            rec.setExpAcctGroupId(a.getAcctGroupId());

            writer.write(rec.toFixedLengthRecord());
            writer.newLine();
            accountRecordsExported++;
            totalRecordsExported++;
        }
        log.info("CBEXPORT: Accounts exported: {}", accountRecordsExported);
    }

    /* ------------------------------------------------------------------ */
    /* 4000-EXPORT-XREFS                                                  */
    /* ------------------------------------------------------------------ */
    private void exportXrefs(BufferedWriter writer, String timestamp) throws IOException {
        log.info("CBEXPORT: Processing cross-reference records");
        List<CardXrefRecord> xrefs = cardXrefRepository.findAll();
        for (CardXrefRecord x : xrefs) {
            ExportRecord rec = new ExportRecord();
            rec.setRecType("X");
            rec.setTimestamp(timestamp);
            rec.setSequenceNum(sequenceCounter.incrementAndGet());
            rec.setBranchId(DEFAULT_BRANCH_ID);
            rec.setRegionCode(DEFAULT_REGION_CODE);

            rec.setExpXrefCardNum(x.getXrefCardNum());
            rec.setExpXrefCustId((int) x.getXrefCustId());
            rec.setExpXrefAcctId(x.getXrefAcctId());

            writer.write(rec.toFixedLengthRecord());
            writer.newLine();
            xrefRecordsExported++;
            totalRecordsExported++;
        }
        log.info("CBEXPORT: Cross-references exported: {}", xrefRecordsExported);
    }

    /* ------------------------------------------------------------------ */
    /* 5000-EXPORT-TRANSACTIONS                                           */
    /* ------------------------------------------------------------------ */
    private void exportTransactions(BufferedWriter writer, String timestamp) throws IOException {
        log.info("CBEXPORT: Processing transaction records");
        List<TransactionRecord> trans = transactionRepository.findAll();
        for (TransactionRecord t : trans) {
            ExportRecord rec = new ExportRecord();
            rec.setRecType("T");
            rec.setTimestamp(timestamp);
            rec.setSequenceNum(sequenceCounter.incrementAndGet());
            rec.setBranchId(DEFAULT_BRANCH_ID);
            rec.setRegionCode(DEFAULT_REGION_CODE);

            rec.setExpTranId(t.getTranId());
            rec.setExpTranTypeCd(t.getTranTypeCd());
            rec.setExpTranCatCd(t.getTranCatCd());
            rec.setExpTranSource(t.getTranSource());
            rec.setExpTranDesc(t.getTranDesc());
            rec.setExpTranAmt(t.getTranAmt());
            rec.setExpTranMerchantId((int) t.getTranMerchantId());
            rec.setExpTranMerchantName(t.getTranMerchantName());
            rec.setExpTranMerchantCity(t.getTranMerchantCity());
            rec.setExpTranMerchantZip(t.getTranMerchantZip());
            rec.setExpTranCardNum(t.getTranCardNum());
            rec.setExpTranOrigTs(t.getTranOrigTs());
            rec.setExpTranProcTs(t.getTranProcTs());

            writer.write(rec.toFixedLengthRecord());
            writer.newLine();
            tranRecordsExported++;
            totalRecordsExported++;
        }
        log.info("CBEXPORT: Transactions exported: {}", tranRecordsExported);
    }

    /* ------------------------------------------------------------------ */
    /* 5500-EXPORT-CARDS                                                  */
    /* ------------------------------------------------------------------ */
    private void exportCards(BufferedWriter writer, String timestamp) throws IOException {
        log.info("CBEXPORT: Processing card records");
        List<CardRecord> cards = cardRepository.findAll();
        for (CardRecord c : cards) {
            ExportRecord rec = new ExportRecord();
            rec.setRecType("D");
            rec.setTimestamp(timestamp);
            rec.setSequenceNum(sequenceCounter.incrementAndGet());
            rec.setBranchId(DEFAULT_BRANCH_ID);
            rec.setRegionCode(DEFAULT_REGION_CODE);

            rec.setExpCardNum(c.getCardNum());
            rec.setExpCardAcctId(c.getCardAcctId());
            rec.setExpCardCvvCd(c.getCardCvvCd());
            rec.setExpCardEmbossedName(c.getCardEmbossedName());
            rec.setExpCardExpiraionDate(c.getCardExpiraionDate());
            rec.setExpCardActiveStatus(c.getCardActiveStatus());

            writer.write(rec.toFixedLengthRecord());
            writer.newLine();
            cardRecordsExported++;
            totalRecordsExported++;
        }
        log.info("CBEXPORT: Cards exported: {}", cardRecordsExported);
    }

    /* ------------------------------------------------------------------ */
    /* 6000-FINALIZE                                                      */
    /* ------------------------------------------------------------------ */
    private void logFinalStatistics() {
        log.info("CBEXPORT: Export completed");
        log.info("CBEXPORT: Customers Exported: {}", customerRecordsExported);
        log.info("CBEXPORT: Accounts Exported: {}", accountRecordsExported);
        log.info("CBEXPORT: XRefs Exported: {}", xrefRecordsExported);
        log.info("CBEXPORT: Transactions Exported: {}", tranRecordsExported);
        log.info("CBEXPORT: Cards Exported: {}", cardRecordsExported);
        log.info("CBEXPORT: Total Records Exported: {}", totalRecordsExported);
    }

    private void resetStatistics() {
        customerRecordsExported = 0;
        accountRecordsExported = 0;
        xrefRecordsExported = 0;
        tranRecordsExported = 0;
        cardRecordsExported = 0;
        totalRecordsExported = 0;
        sequenceCounter.set(0);
    }

    /**
     * Immutable statistics result — mirrors WS-EXPORT-STATISTICS.
     */
    public record ExportStatistics(
            long customerRecords,
            long accountRecords,
            long xrefRecords,
            long tranRecords,
            long cardRecords,
            long totalRecords
    ) {}
}
