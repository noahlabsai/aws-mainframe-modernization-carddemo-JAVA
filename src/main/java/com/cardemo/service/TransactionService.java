package com.cardemo.service;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Translates COTRN00C/01C/02C (online transaction screens) and
 * CBTRN01C/02C/03C (batch transaction processing) logic.
 */
@Service
@Transactional
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private static final int PAGE_SIZE = 10;

    private final TransactionRepository transactionRepository;
    private final TranCatBalRepository tranCatBalRepository;
    private final TranTypeRepository tranTypeRepository;
    private final TranCatRepository tranCatRepository;
    private final AccountService accountService;
    private final CardXrefRepository cardXrefRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              TranCatBalRepository tranCatBalRepository,
                              TranTypeRepository tranTypeRepository,
                              TranCatRepository tranCatRepository,
                              AccountService accountService,
                              CardXrefRepository cardXrefRepository) {
        this.transactionRepository = transactionRepository;
        this.tranCatBalRepository = tranCatBalRepository;
        this.tranTypeRepository = tranTypeRepository;
        this.tranCatRepository = tranCatRepository;
        this.accountService = accountService;
        this.cardXrefRepository = cardXrefRepository;
    }

    /**
     * Translates CBTRN02C 1500-A-LOOKUP-XREF paragraph.
     * COBOL: READ XREF-FILE RIDFLD(TRAN-CARD-NUM) → get XREF-ACCT-ID.
     * Card number is NOT the account ID — they are linked through XREF.
     */
    private long resolveAccountIdFromCard(String cardNum) {
        if (cardNum == null || cardNum.isBlank()) return 0;
        Optional<CardXrefRecord> xref = cardXrefRepository.findById(cardNum.trim());
        if (xref.isPresent()) {
            return xref.get().getXrefAcctId();
        }
        log.warn("XREF lookup failed for card: {} (COBOL reject code 100)", cardNum);
        return 0;
    }

    public Optional<TransactionRecord> findById(String tranId) {
        return transactionRepository.findById(tranId);
    }

    public Page<TransactionRecord> browseByCardNum(String cardNum, int page) {
        return transactionRepository.findByTranCardNum(
                cardNum, PageRequest.of(page, PAGE_SIZE));
    }

    public List<TransactionRecord> findByCardNum(String cardNum) {
        return transactionRepository.findByCardNumOrdered(cardNum);
    }

    /**
     * Translates CBTRN02C 2000-POST-TRANSACTION paragraph.
     * 1. Auto-generate tran ID (COBOL: STARTBR/READPREV on TRANSACT, highest key + 1)
     * 2. Write transaction record (COBOL: 2900-WRITE-TRANSACTION-FILE)
     * 3. Update category balance (COBOL: 2700-A/B-CREATE/UPDATE-TCATBAL-REC)
     * 4. Update account balance (COBOL: 2800-UPDATE-ACCOUNT-REC — REWRITE ACCT-CURR-BAL)
     */
    public TransactionRecord postTransaction(TransactionRecord tran) {
        // Validate transaction type exists (COBOL: 1500-VALIDATE-TRAN)
        Optional<TranTypeRecord> typeOpt = tranTypeRepository.findById(tran.getTranTypeCd());
        if (typeOpt.isEmpty()) {
            throw new CardDemoException("INVT", "TRANSERV",
                    "Invalid transaction type: " + tran.getTranTypeCd());
        }

        // Auto-generate transaction ID if not provided
        // COBOL: STARTBR TRANSACT RIDFLD(WS-TRAN-ID-HIGH) GTEQ
        //        READPREV TRANSACT → highest existing key, then +1
        if (tran.getTranId() == null || tran.getTranId().isBlank()) {
            tran.setTranId(generateNextTranId());
        } else if (transactionRepository.existsById(tran.getTranId())) {
            throw new CardDemoException("DUPL", "TRANSERV",
                    "Transaction already exists: " + tran.getTranId());
        }

        // 2900-WRITE-TRANSACTION-FILE
        TransactionRecord saved = transactionRepository.save(tran);

        // 2700-A/B — Update category balance by composite key (acct + type + cat)
        updateCategoryBalance(tran);

        // 2800-UPDATE-ACCOUNT-REC — Adjust account current balance
        // COBOL: ACCT-CURR-BAL = ACCT-CURR-BAL + TRAN-AMT, then REWRITE
        updateAccountBalance(tran);

        log.info("Posted transaction: {} amount: {}", tran.getTranId(), tran.getTranAmt());
        return saved;
    }

    /**
     * COBOL: STARTBR TRANSACT RIDFLD(HIGH-VALUES) GTEQ, READPREV → highest key.
     * Fallback to "0000000000000001" if file is empty.
     */
    private String generateNextTranId() {
        Optional<TransactionRecord> highest = transactionRepository.findTopByOrderByTranIdDesc();
        if (highest.isPresent()) {
            try {
                long id = Long.parseLong(highest.get().getTranId().trim()) + 1;
                return String.format("%016d", id);
            } catch (NumberFormatException e) {
                log.warn("Non-numeric tran ID found: {}", highest.get().getTranId());
            }
        }
        return "0000000000000001"; // COBOL empty-file fallback
    }

    /**
     * Translates CBTRN02C 2700-A-CREATE-TCATBAL-REC / 2700-B-UPDATE-TCATBAL-REC.
     * Lookup by composite key: ACCT-ID + TYPE-CD + CAT-CD.
     * If found → add amount to balance. If not → create new record.
     */
    private void updateCategoryBalance(TransactionRecord tran) {
        // COBOL: account ID comes from XREF lookup, NOT from card number directly
        long acctId = resolveAccountIdFromCard(tran.getTranCardNum());
        if (acctId == 0) {
            log.warn("Cannot update category balance — XREF lookup failed for card {}", tran.getTranCardNum());
            return;
        }
        // Lookup by all three composite key fields matching COBOL
        List<TranCatBalRecord> candidates = tranCatBalRepository.findByTrancatAcctId(acctId);
        Optional<TranCatBalRecord> existing = candidates.stream()
                .filter(r -> r.getTrancatTypeCd().equals(tran.getTranTypeCd())
                        && r.getTrancatCd() == tran.getTranCatCd())
                .findFirst();

        if (existing.isPresent()) {
            // 2700-B-UPDATE-TCATBAL-REC: ADD TRAN-AMT TO TRANCAT-BAL
            TranCatBalRecord bal = existing.get();
            bal.setTranCatBal(bal.getTranCatBal().add(tran.getTranAmt()));
            tranCatBalRepository.save(bal);
        } else {
            // 2700-A-CREATE-TCATBAL-REC: INITIALIZE, MOVE fields, WRITE
            TranCatBalRecord newBal = new TranCatBalRecord();
            newBal.setTrancatAcctId(acctId);
            newBal.setTrancatTypeCd(tran.getTranTypeCd());
            newBal.setTrancatCd(tran.getTranCatCd());
            newBal.setTranCatBal(tran.getTranAmt());
            tranCatBalRepository.save(newBal);
        }
    }

    /**
     * Translates CBTRN02C 2800-UPDATE-ACCOUNT-REC.
     * COBOL: ADD TRAN-AMT TO ACCT-CURR-BAL, REWRITE ACCOUNT-RECORD.
     */
    private void updateAccountBalance(TransactionRecord tran) {
        if (tran.getTranCardNum() == null) return;
        try {
            // COBOL 1500-B-LOOKUP-ACCT: resolve card → account via XREF
            long acctId = resolveAccountIdFromCard(tran.getTranCardNum());
            if (acctId == 0) {
                log.warn("Cannot update account balance — XREF lookup failed for card {}", tran.getTranCardNum());
                return;
            }
            AccountRecord acct = accountService.findById(acctId).orElse(null);
            if (acct != null) {
                acct.setAcctCurrBal(acct.getAcctCurrBal().add(tran.getTranAmt()));
                accountService.updateAccount(acct);
                log.debug("Updated account {} balance by {}", acct.getAcctId(), tran.getTranAmt());
            }
        } catch (Exception e) {
            log.error("Failed to update account balance for tran {}: {}",
                    tran.getTranId(), e.getMessage());
        }
    }

    public List<TranTypeRecord> getAllTranTypes() {
        return tranTypeRepository.findAll();
    }

    public List<TranCatRecord> getCategoriesByType(String typeCd) {
        return tranCatRepository.findByTranTypeCd(typeCd);
    }

    public List<TranCatBalRecord> getBalancesByAcctId(long acctId) {
        return tranCatBalRepository.findByTrancatAcctId(acctId);
    }
}
