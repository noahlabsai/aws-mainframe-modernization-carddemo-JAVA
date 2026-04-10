package com.cardemo.service;

import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Translates COBIL00C.cbl - Bill payment processing.
 * Also covers CBSTM03A/B statement generation logic.
 */
@Service
@Transactional
public class BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CardXrefRepository cardXrefRepository;

    public BillingService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          CardXrefRepository cardXrefRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.cardXrefRepository = cardXrefRepository;
    }

    /**
     * Process bill payment - translates COBIL00C PROCESS-PAYMENT paragraph.
     */
    public void processPayment(long acctId, BigDecimal paymentAmount) {
        AccountRecord acct = accountRepository.findById(acctId)
                .orElseThrow(() -> new com.cardemo.common.CardDemoException(
                        "NFND", "COBIL00C", "Account not found: " + acctId));

        // COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - WS-PAYMENT-AMT
        acct.setAcctCurrBal(acct.getAcctCurrBal().subtract(paymentAmount));
        acct.setAcctCurrCycCredit(acct.getAcctCurrCycCredit().add(paymentAmount));
        accountRepository.save(acct);

        log.info("Payment processed for account {}: {}", acctId, paymentAmount);
    }

    /**
     * Generate statement data - translates CBSTM03A/B logic.
     */
    public StatementData generateStatement(long acctId) {
        AccountRecord acct = accountRepository.findById(acctId)
                .orElseThrow(() -> new com.cardemo.common.CardDemoException(
                        "NFND", "CBSTM03", "Account not found: " + acctId));

        List<CardXrefRecord> xrefs = cardXrefRepository.findByXrefAcctId(acctId);
        StatementData stmt = new StatementData();
        stmt.setAcctId(acctId);
        stmt.setCurrentBalance(acct.getAcctCurrBal());
        stmt.setCreditLimit(acct.getAcctCreditLimit());
        stmt.setCycleCredits(acct.getAcctCurrCycCredit());
        stmt.setCycleDebits(acct.getAcctCurrCycDebit());

        for (CardXrefRecord xref : xrefs) {
            List<TransactionRecord> trans =
                    transactionRepository.findByCardNumOrdered(xref.getXrefCardNum());
            stmt.getTransactions().addAll(trans);
        }

        return stmt;
    }

    public static class StatementData {
        private long acctId;
        private BigDecimal currentBalance = BigDecimal.ZERO;
        private BigDecimal creditLimit = BigDecimal.ZERO;
        private BigDecimal cycleCredits = BigDecimal.ZERO;
        private BigDecimal cycleDebits = BigDecimal.ZERO;
        private final java.util.List<TransactionRecord> transactions = new java.util.ArrayList<>();

        public long getAcctId() { return acctId; }
        public void setAcctId(long v) { this.acctId = v; }
        public BigDecimal getCurrentBalance() { return currentBalance; }
        public void setCurrentBalance(BigDecimal v) { this.currentBalance = v; }
        public BigDecimal getCreditLimit() { return creditLimit; }
        public void setCreditLimit(BigDecimal v) { this.creditLimit = v; }
        public BigDecimal getCycleCredits() { return cycleCredits; }
        public void setCycleCredits(BigDecimal v) { this.cycleCredits = v; }
        public BigDecimal getCycleDebits() { return cycleDebits; }
        public void setCycleDebits(BigDecimal v) { this.cycleDebits = v; }
        public java.util.List<TransactionRecord> getTransactions() { return transactions; }
    }
}
