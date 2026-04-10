package com.cardemo.batch;

import com.cardemo.common.CardDemoException;
import com.cardemo.common.DateUtil;
import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Translates CBTRN01C.cbl - Read daily transactions.
 * CBTRN02C.cbl - Post transactions (validate, update balances).
 * CBTRN03C.cbl - Generate transaction report.
 */
@Component
public class TransactionBatchProcessor implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(TransactionBatchProcessor.class);

    private final TransactionRepository transactionRepository;
    private final CardXrefRepository cardXrefRepository;
    private final AccountRepository accountRepository;
    private final TranCatBalRepository tranCatBalRepository;
    private final TranTypeRepository tranTypeRepository;

    // Counters matching COBOL WS variables
    private int tranReadCount = 0;
    private int tranPostedCount = 0;
    private int tranRejectedCount = 0;

    public TransactionBatchProcessor(
            TransactionRepository transactionRepository,
            CardXrefRepository cardXrefRepository,
            AccountRepository accountRepository,
            TranCatBalRepository tranCatBalRepository,
            TranTypeRepository tranTypeRepository) {
        this.transactionRepository = transactionRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.accountRepository = accountRepository;
        this.tranCatBalRepository = tranCatBalRepository;
        this.tranTypeRepository = tranTypeRepository;
    }

    /**
     * Main batch execution - translates CBTRN02C PROCEDURE DIVISION.
     */
    @Override
    public RepeatStatus execute(StepContribution contribution,
                                ChunkContext chunkContext) {
        log.info("CBTRN02C equivalent - Starting transaction posting");
        tranReadCount = 0;
        tranPostedCount = 0;
        tranRejectedCount = 0;

        List<TransactionRecord> dailyTrans = transactionRepository.findAll();
        List<TransactionRecord> rejects = new ArrayList<>();

        for (TransactionRecord tran : dailyTrans) {
            tranReadCount++;
            try {
                processTransaction(tran);
                tranPostedCount++;
            } catch (CardDemoException e) {
                tranRejectedCount++;
                rejects.add(tran);
                log.warn("Transaction rejected: {} - {}", tran.getTranId(),
                        e.getMessage());
            }
        }

        log.info("Transaction posting complete. Read: {} Posted: {} Rejected: {}",
                tranReadCount, tranPostedCount, tranRejectedCount);
        return RepeatStatus.FINISHED;
    }

    /**
     * PROCESS-TRANSACTION paragraph from CBTRN02C.
     */
    private void processTransaction(TransactionRecord tran) {
        // VALIDATE-TRAN-TYPE
        validateTranType(tran);
        // VALIDATE-CARD-XREF
        CardXrefRecord xref = validateCardXref(tran);
        // UPDATE-ACCOUNT-BALANCE
        updateAccountBalance(xref.getXrefAcctId(), tran);
        // UPDATE-TCATBAL
        updateTranCatBalance(xref.getXrefAcctId(), tran);
        // WRITE-TRANSACTION-FILE
        transactionRepository.save(tran);
    }

    /** VALIDATE-TRAN-TYPE paragraph */
    private void validateTranType(TransactionRecord tran) {
        if (tran.getTranTypeCd() == null || tran.getTranTypeCd().trim().isEmpty()) {
            throw new CardDemoException("INVT", "CBTRN02C",
                    "Transaction type is blank");
        }
        Optional<TranTypeRecord> typeOpt =
                tranTypeRepository.findById(tran.getTranTypeCd());
        if (typeOpt.isEmpty()) {
            throw new CardDemoException("INVT", "CBTRN02C",
                    "Invalid transaction type: " + tran.getTranTypeCd());
        }
    }

    /** VALIDATE-CARD-XREF paragraph */
    private CardXrefRecord validateCardXref(TransactionRecord tran) {
        if (tran.getTranCardNum() == null || tran.getTranCardNum().trim().isEmpty()) {
            throw new CardDemoException("INVC", "CBTRN02C",
                    "Card number is blank");
        }
        return cardXrefRepository.findById(tran.getTranCardNum())
                .orElseThrow(() -> new CardDemoException("NFND", "CBTRN02C",
                        "Card not found in xref: " + tran.getTranCardNum()));
    }

    /** UPDATE-ACCOUNT paragraph */
    private void updateAccountBalance(long acctId, TransactionRecord tran) {
        AccountRecord acct = accountRepository.findById(acctId)
                .orElseThrow(() -> new CardDemoException("NFND", "CBTRN02C",
                        "Account not found: " + acctId));

        // COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL + TRAN-AMT
        acct.setAcctCurrBal(acct.getAcctCurrBal().add(tran.getTranAmt()));

        if (tran.getTranAmt().compareTo(BigDecimal.ZERO) >= 0) {
            acct.setAcctCurrCycCredit(
                    acct.getAcctCurrCycCredit().add(tran.getTranAmt()));
        } else {
            acct.setAcctCurrCycDebit(
                    acct.getAcctCurrCycDebit().add(tran.getTranAmt().abs()));
        }

        accountRepository.save(acct);
    }

    /** UPDATE-TCATBAL paragraph */
    private void updateTranCatBalance(long acctId, TransactionRecord tran) {
        List<TranCatBalRecord> bals = tranCatBalRepository.findByTrancatAcctId(acctId);
        Optional<TranCatBalRecord> existing = bals.stream()
                .filter(b -> b.getTrancatTypeCd().equals(tran.getTranTypeCd())
                        && b.getTrancatCd() == tran.getTranCatCd())
                .findFirst();

        if (existing.isPresent()) {
            TranCatBalRecord bal = existing.get();
            bal.setTranCatBal(bal.getTranCatBal().add(tran.getTranAmt()));
            tranCatBalRepository.save(bal);
        } else {
            TranCatBalRecord newBal = new TranCatBalRecord();
            newBal.setTrancatAcctId(acctId);
            newBal.setTrancatTypeCd(tran.getTranTypeCd());
            newBal.setTrancatCd(tran.getTranCatCd());
            newBal.setTranCatBal(tran.getTranAmt());
            tranCatBalRepository.save(newBal);
        }
    }

    public int getTranReadCount() { return tranReadCount; }
    public int getTranPostedCount() { return tranPostedCount; }
    public int getTranRejectedCount() { return tranRejectedCount; }
}
