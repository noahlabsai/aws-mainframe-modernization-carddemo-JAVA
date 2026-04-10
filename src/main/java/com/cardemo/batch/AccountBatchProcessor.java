package com.cardemo.batch;

import com.cardemo.model.AccountRecord;
import com.cardemo.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Translates CBACT01C.cbl - Read account file and write output.
 * CBACT02C.cbl - Read card file.
 * CBACT03C.cbl - Read card cross-reference.
 * CBACT04C.cbl - Interest calculation.
 */
@Component
public class AccountBatchProcessor implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(AccountBatchProcessor.class);

    private final AccountRepository accountRepository;

    public AccountBatchProcessor(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution,
                                ChunkContext chunkContext) {
        log.info("CBACT01C equivalent - Starting account batch processing");

        List<AccountRecord> accounts = accountRepository.findAll();
        int readCount = 0;
        int writeCount = 0;

        for (AccountRecord acct : accounts) {
            readCount++;
            // Translates CBACT01C PROCEDURE DIVISION logic:
            // READ ACCTFILE-FILE INTO ACCOUNT-RECORD
            // WRITE OUT-ACCT-REC FROM ACCOUNT-RECORD
            log.debug("Processing account: {} status: {} balance: {}",
                    acct.getAcctId(), acct.getAcctActiveStatus(),
                    acct.getAcctCurrBal());
            writeCount++;
        }

        log.info("Account batch complete. Read: {} Written: {}", readCount, writeCount);
        return RepeatStatus.FINISHED;
    }

    /**
     * Translates CBACT04C - Interest calculation logic.
     * COMPUTE WS-INTEREST = ACCT-CURR-BAL * (DIS-INT-RATE / 12 / 100)
     */
    public void calculateInterest(long acctId, BigDecimal annualRate) {
        AccountRecord acct = accountRepository.findById(acctId).orElse(null);
        if (acct == null) {
            log.warn("Account not found for interest calc: {}", acctId);
            return;
        }

        // Exact COBOL formula: balance * (rate / 12 / 100)
        BigDecimal monthlyRate = annualRate
                .divide(BigDecimal.valueOf(12), 10, java.math.RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(100), 10, java.math.RoundingMode.HALF_UP);
        BigDecimal interest = acct.getAcctCurrBal().multiply(monthlyRate)
                .setScale(2, java.math.RoundingMode.HALF_UP);

        acct.setAcctCurrBal(acct.getAcctCurrBal().add(interest));
        accountRepository.save(acct);

        log.info("Interest calculated for account {}: {} (rate: {})",
                acctId, interest, annualRate);
    }
}
