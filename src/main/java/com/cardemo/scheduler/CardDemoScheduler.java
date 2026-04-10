package com.cardemo.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Java translation of scheduler/CardDemo.ca7 and CardDemo.controlm
 * CA-7 / Control-M job scheduling definitions.
 * In Java/Spring these become @Scheduled tasks.
 */
@Component
public class CardDemoScheduler {
    private static final Logger log = LoggerFactory.getLogger(CardDemoScheduler.class);

    private final JobLauncher jobLauncher;
    private final Job transactionPostingJob;
    private final Job dailyRejectJob;
    private final Job interestCalcJob;
    private final Job statementGenJob;
    private final Job transactionReportJob;
    private final Job exportJob;
    private final Job importJob;

    public CardDemoScheduler(JobLauncher jobLauncher,
                             @Qualifier("transactionPostingJob") Job transactionPostingJob,
                             @Qualifier("dailyRejectJob") Job dailyRejectJob,
                             @Qualifier("interestCalcJob") Job interestCalcJob,
                             @Qualifier("statementGenJob") Job statementGenJob,
                             @Qualifier("transactionReportJob") Job transactionReportJob,
                             @Qualifier("exportJob") Job exportJob,
                             @Qualifier("importJob") Job importJob) {
        this.jobLauncher = jobLauncher;
        this.transactionPostingJob = transactionPostingJob;
        this.dailyRejectJob = dailyRejectJob;
        this.interestCalcJob = interestCalcJob;
        this.statementGenJob = statementGenJob;
        this.transactionReportJob = transactionReportJob;
        this.exportJob = exportJob;
        this.importJob = importJob;
    }

    private JobParameters buildParams() {
        return new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();
    }

    /**
     * Daily transaction processing - runs at 2:00 AM
     * Equivalent to CA-7 DALYTRAN job
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void dailyTransactionProcessing() {
        log.info("SCHEDULER: Starting daily transaction processing (CBTRN02C)");
        try { jobLauncher.run(transactionPostingJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Transaction posting job failed", e); }
    }

    /**
     * Daily rejected transactions report - runs at 3:00 AM
     * Equivalent to CA-7 DALYREJS job
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void dailyRejectedTransactions() {
        log.info("SCHEDULER: Starting daily rejected transactions report (CBTRN01C)");
        try { jobLauncher.run(dailyRejectJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Daily reject job failed", e); }
    }

    /**
     * Interest calculation - runs at 1:00 AM on 1st of month
     * Equivalent to CA-7 INTCALC job
     */
    @Scheduled(cron = "0 0 1 1 * *")
    public void monthlyInterestCalculation() {
        log.info("SCHEDULER: Starting monthly interest calculation (CBACT04C)");
        try { jobLauncher.run(interestCalcJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Interest calc job failed", e); }
    }

    /**
     * Statement generation - runs at 4:00 AM on 1st of month
     * Equivalent to CA-7 CREASTMT job
     */
    @Scheduled(cron = "0 0 4 1 * *")
    public void monthlyStatementGeneration() {
        log.info("SCHEDULER: Starting monthly statement generation (CBSTM03A/B)");
        try { jobLauncher.run(statementGenJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Statement gen job failed", e); }
    }

    /**
     * Transaction report - runs at 5:00 AM daily
     * Equivalent to CA-7 TRANREPT job
     */
    @Scheduled(cron = "0 0 5 * * *")
    public void dailyTransactionReport() {
        log.info("SCHEDULER: Starting daily transaction report (CBTRN03C)");
        try { jobLauncher.run(transactionReportJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Transaction report job failed", e); }
    }

    /**
     * Transaction backup - runs at 11:00 PM daily
     * Equivalent to CA-7 TRANBKP job
     */
    @Scheduled(cron = "0 0 23 * * *")
    public void dailyTransactionBackup() {
        log.info("SCHEDULER: Starting daily transaction backup (CBEXPORT)");
        try { jobLauncher.run(exportJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Export/backup job failed", e); }
    }

    /**
     * Export processing - runs at 6:00 AM daily
     * Equivalent to CA-7 CBEXPORT job
     */
    @Scheduled(cron = "0 0 6 * * *")
    public void dailyExportProcessing() {
        log.info("SCHEDULER: Starting daily export processing (CBEXPORT)");
        try { jobLauncher.run(exportJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Export job failed", e); }
    }

    /**
     * Import processing - runs at 7:00 AM daily
     * Equivalent to CA-7 CBIMPORT job
     */
    @Scheduled(cron = "0 0 7 * * *")
    public void dailyImportProcessing() {
        log.info("SCHEDULER: Starting daily import processing (CBIMPORT)");
        try { jobLauncher.run(importJob, buildParams()); }
        catch (Exception e) { log.error("SCHEDULER: Import job failed", e); }
    }
}
