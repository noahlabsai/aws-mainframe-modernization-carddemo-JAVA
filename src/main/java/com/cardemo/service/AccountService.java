package com.cardemo.service;

import com.cardemo.common.CardDemoException;
import com.cardemo.model.AccountRecord;
import com.cardemo.repository.AccountRepository;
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
 * Translates COACTUPC.cbl (Account Update), COACTVWC.cbl (Account View),
 * and batch CBACT01C-04C account processing logic.
 */
@Service
@Transactional
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final int PAGE_SIZE = 7; // matches COBOL screen rows

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /** READ account by ID - replaces EXEC CICS READ DATASET('ACCTDAT') */
    public Optional<AccountRecord> findById(long acctId) {
        log.debug("Reading account: {}", acctId);
        return accountRepository.findById(acctId);
    }

    /** Browse accounts with paging - replaces STARTBR/READNEXT loop */
    public Page<AccountRecord> browseAccounts(long startAcctId, int page) {
        return accountRepository.findByAcctIdGreaterThanEqual(
                startAcctId, PageRequest.of(page, PAGE_SIZE));
    }

    /** WRITE new account - replaces EXEC CICS WRITE */
    public AccountRecord createAccount(AccountRecord account) {
        if (accountRepository.existsById(account.getAcctId())) {
            throw new CardDemoException("DUPL", "ACCTSERV",
                    "Account already exists: " + account.getAcctId());
        }
        log.info("Creating account: {}", account.getAcctId());
        return accountRepository.save(account);
    }

    /** REWRITE account - replaces EXEC CICS REWRITE */
    public AccountRecord updateAccount(AccountRecord account) {
        if (!accountRepository.existsById(account.getAcctId())) {
            throw new CardDemoException("NFND", "ACCTSERV",
                    "Account not found: " + account.getAcctId());
        }
        log.info("Updating account: {}", account.getAcctId());
        return accountRepository.save(account);
    }

    /** DELETE account - replaces EXEC CICS DELETE */
    public void deleteAccount(long acctId) {
        if (!accountRepository.existsById(acctId)) {
            throw new CardDemoException("NFND", "ACCTSERV",
                    "Account not found for delete: " + acctId);
        }
        log.info("Deleting account: {}", acctId);
        accountRepository.deleteById(acctId);
    }

    /** Update balance - translates CBTRN02C posting logic */
    public void updateBalance(long acctId, BigDecimal amount, String tranType) {
        AccountRecord acct = accountRepository.findById(acctId)
                .orElseThrow(() -> new CardDemoException("NFND", "ACCTSERV",
                        "Account not found for balance update: " + acctId));

        // Exact COBOL logic: add to current balance
        acct.setAcctCurrBal(acct.getAcctCurrBal().add(amount));

        // Update cycle credit/debit based on sign
        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
            acct.setAcctCurrCycCredit(acct.getAcctCurrCycCredit().add(amount));
        } else {
            acct.setAcctCurrCycDebit(acct.getAcctCurrCycDebit().add(amount.abs()));
        }

        accountRepository.save(acct);
        log.info("Updated balance for account {}: {} ({})", acctId, amount, tranType);
    }

    /** List all accounts - replaces batch sequential read */
    public List<AccountRecord> findAll() {
        return accountRepository.findAll();
    }

    /** Find by group - replaces COBOL group lookup */
    public List<AccountRecord> findByGroupId(String groupId) {
        return accountRepository.findByGroupId(groupId);
    }
}
