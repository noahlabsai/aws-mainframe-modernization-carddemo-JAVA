package com.cardemo.service;

import com.cardemo.model.*;
import com.cardemo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Translates CBACT04C.cbl - Interest calculation batch logic.
 * Reads disclosure group rates, applies to account balances.
 */
@Service
@Transactional
public class InterestCalcService {

    private static final Logger log = LoggerFactory.getLogger(InterestCalcService.class);

    private final AccountRepository accountRepository;
    private final TranCatBalRepository tranCatBalRepository;
    private final DisGroupRepository disGroupRepository;

    public InterestCalcService(AccountRepository accountRepository,
                               TranCatBalRepository tranCatBalRepository,
                               DisGroupRepository disGroupRepository) {
        this.accountRepository = accountRepository;
        this.tranCatBalRepository = tranCatBalRepository;
        this.disGroupRepository = disGroupRepository;
    }

    /**
     * Calculate and apply interest for all accounts.
     * Translates CBACT04C PROCEDURE DIVISION main loop.
     */
    public void calculateInterestForAllAccounts() {
        List<AccountRecord> accounts = accountRepository.findAll();
        int processed = 0;

        for (AccountRecord acct : accounts) {
            if (!"Y".equals(acct.getAcctActiveStatus())) continue;

            List<DisGroupRecord> rates = disGroupRepository
                    .findByDisAcctGroupId(acct.getAcctGroupId());
            List<TranCatBalRecord> balances = tranCatBalRepository
                    .findByTrancatAcctId(acct.getAcctId());

            BigDecimal totalInterest = BigDecimal.ZERO;

            for (TranCatBalRecord bal : balances) {
                BigDecimal rate = findRate(rates, bal.getTrancatTypeCd(),
                        bal.getTrancatCd());
                if (rate.compareTo(BigDecimal.ZERO) > 0) {
                    // COMPUTE WS-INTEREST = BAL * (RATE / 12 / 100)
                    BigDecimal monthlyRate = rate
                            .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
                    BigDecimal interest = bal.getTranCatBal()
                            .multiply(monthlyRate)
                            .setScale(2, RoundingMode.HALF_UP);
                    totalInterest = totalInterest.add(interest);
                }
            }

            if (totalInterest.compareTo(BigDecimal.ZERO) != 0) {
                acct.setAcctCurrBal(acct.getAcctCurrBal().add(totalInterest));
                accountRepository.save(acct);
                processed++;
            }
        }

        log.info("Interest calculation complete. Accounts processed: {}", processed);
    }

    private BigDecimal findRate(List<DisGroupRecord> rates, String typeCd, int catCd) {
        return rates.stream()
                .filter(r -> r.getDisTranTypeCd().equals(typeCd)
                        && r.getDisTranCatCd() == catCd)
                .map(DisGroupRecord::getDisIntRate)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }
}
