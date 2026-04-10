package com.cardemo.service;

import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Translates CORPT00C.cbl (Report generation) and CBTRN03C.cbl
 * (Transaction report batch) logic.
 */
@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private static final String REPORT_NAME = "DALYREPT";
    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CardXrefRepository cardXrefRepository;

    public ReportService(TransactionRepository transactionRepository,
                         AccountRepository accountRepository,
                         CardXrefRepository cardXrefRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.cardXrefRepository = cardXrefRepository;
    }

    /**
     * Generate transaction report - translates CBTRN03C batch logic.
     * Reads all transactions, groups by account, produces report.
     */
    public String generateTransactionReport() {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        String timestamp = LocalDateTime.now().format(TS_FMT);
        int pageNum = 1;
        int lineCount = 0;
        BigDecimal grandTotal = BigDecimal.ZERO;

        // Report header
        pw.printf("%-38s%n", REPORT_NAME);
        pw.printf("AWS Mainframe Modernization - CardDemo Transaction Report%n");
        pw.printf("Generated: %s    Page: %d%n", timestamp, pageNum);
        pw.println("=".repeat(80));
        pw.printf("%-16s %-2s %-4s %-11s %-50s%n",
                "TRAN-ID", "TY", "CAT", "AMOUNT", "DESCRIPTION");
        pw.println("-".repeat(80));
        lineCount = 6;

        List<TransactionRecord> transactions = transactionRepository.findAll();
        int totalRecords = transactions.size();

        // CBTRN03C groups transactions by account via XREF lookup
        // Group by card number → resolve to account via XREF
        Map<Long, List<TransactionRecord>> byAccount = new TreeMap<>();
        for (TransactionRecord tran : transactions) {
            long acctId = 0;
            if (tran.getTranCardNum() != null && !tran.getTranCardNum().isBlank()) {
                Optional<CardXrefRecord> xref = cardXrefRepository.findById(tran.getTranCardNum());
                if (xref.isPresent()) {
                    acctId = xref.get().getXrefAcctId();
                }
            }
            byAccount.computeIfAbsent(acctId, k -> new ArrayList<>()).add(tran);
        }

        // Print grouped by account (CBTRN03C: 1000-PROCESS-TRANSACTIONS)
        for (Map.Entry<Long, List<TransactionRecord>> entry : byAccount.entrySet()) {
            long acctId = entry.getKey();
            List<TransactionRecord> acctTrans = entry.getValue();
            BigDecimal acctTotal = BigDecimal.ZERO;

            // Account header (CBTRN03C: 1100-PRINT-ACCOUNT-HEADER)
            if (lineCount >= 50) {
                pageNum++;
                pw.printf("%nPage: %d%n", pageNum);
                pw.println("-".repeat(80));
                lineCount = 2;
            }
            pw.printf("%n  ACCOUNT: %011d%n", acctId);
            Optional<AccountRecord> acctRec = accountRepository.findById(acctId);
            if (acctRec.isPresent()) {
                pw.printf("  STATUS: %s  BALANCE: %11.2f  LIMIT: %11.2f%n",
                        acctRec.get().getAcctActiveStatus(),
                        acctRec.get().getAcctCurrBal(),
                        acctRec.get().getAcctCreditLimit());
            }
            pw.println("  " + "-".repeat(76));
            lineCount += 4;

            for (TransactionRecord tran : acctTrans) {
                if (lineCount >= 55) {
                    pageNum++;
                    pw.printf("%nPage: %d%n", pageNum);
                    pw.println("-".repeat(80));
                    lineCount = 2;
                }
                pw.printf("    %-16s %-2s %04d %11.2f %-50s%n",
                        tran.getTranId(),
                        tran.getTranTypeCd(),
                        tran.getTranCatCd(),
                        tran.getTranAmt(),
                        tran.getTranDesc());
                acctTotal = acctTotal.add(tran.getTranAmt());
                lineCount++;
            }
            pw.printf("  ACCOUNT TOTAL: %11.2f  (%d transactions)%n",
                    acctTotal, acctTrans.size());
            lineCount++;
            grandTotal = grandTotal.add(acctTotal);
        }

        pw.println("=".repeat(80));
        pw.printf("GRAND TOTAL: %11.2f%n", grandTotal);
        pw.printf("TOTAL RECORDS: %d%n", totalRecords);
        pw.flush();

        log.info("Generated transaction report: {} records, {} accounts, total: {}",
                totalRecords, byAccount.size(), grandTotal);
        return sw.toString();
    }
}
