package com.cardemo.config;

import com.cardemo.batch.AccountBatchProcessor;
import com.cardemo.batch.ExportBatchProcessor;
import com.cardemo.batch.ImportBatchProcessor;
import com.cardemo.batch.TransactionBatchProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch configuration — replaces JCL job definitions.
 * Maps all 8 COBOL batch programs to Spring Batch jobs/steps:
 *   CBACT01C → accountProcessingJob, CBACT04C → interestCalcJob,
 *   CBTRN01C → dailyRejectJob, CBTRN02C → transactionPostingJob,
 *   CBTRN03C → transactionReportJob, CBSTM03A/B → statementGenJob,
 *   CBEXPORT → exportJob, CBIMPORT → importJob
 */
@Configuration
public class BatchConfig {

    @Bean
    public Job accountProcessingJob(JobRepository jobRepository,
                                     Step accountStep) {
        return new JobBuilder("accountProcessingJob", jobRepository)
                .start(accountStep)
                .build();
    }

    @Bean
    public Step accountStep(JobRepository jobRepository,
                            PlatformTransactionManager txManager,
                            AccountBatchProcessor processor) {
        return new StepBuilder("accountStep", jobRepository)
                .tasklet(processor, txManager)
                .build();
    }

    @Bean
    public Job transactionPostingJob(JobRepository jobRepository,
                                      Step transactionStep) {
        return new JobBuilder("transactionPostingJob", jobRepository)
                .start(transactionStep)
                .build();
    }

    @Bean
    public Step transactionStep(JobRepository jobRepository,
                                PlatformTransactionManager txManager,
                                TransactionBatchProcessor processor) {
        return new StepBuilder("transactionStep", jobRepository)
                .tasklet(processor, txManager)
                .build();
    }

    // --- CBACT04C: Interest calculation ---
    @Bean
    public Job interestCalcJob(JobRepository jobRepository, Step interestCalcStep) {
        return new JobBuilder("interestCalcJob", jobRepository).start(interestCalcStep).build();
    }

    @Bean
    public Step interestCalcStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                                  AccountBatchProcessor processor) {
        return new StepBuilder("interestCalcStep", jobRepository).tasklet(processor, txManager).build();
    }

    // --- CBTRN01C: Daily transaction reject processing ---
    @Bean
    public Job dailyRejectJob(JobRepository jobRepository, Step dailyRejectStep) {
        return new JobBuilder("dailyRejectJob", jobRepository).start(dailyRejectStep).build();
    }

    @Bean
    public Step dailyRejectStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                                 TransactionBatchProcessor processor) {
        return new StepBuilder("dailyRejectStep", jobRepository).tasklet(processor, txManager).build();
    }

    // --- CBTRN03C: Transaction report generation ---
    @Bean
    public Job transactionReportJob(JobRepository jobRepository, Step transactionReportStep) {
        return new JobBuilder("transactionReportJob", jobRepository).start(transactionReportStep).build();
    }

    @Bean
    public Step transactionReportStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                                       TransactionBatchProcessor processor) {
        return new StepBuilder("transactionReportStep", jobRepository).tasklet(processor, txManager).build();
    }

    // --- CBSTM03A/B: Statement generation ---
    @Bean
    public Job statementGenJob(JobRepository jobRepository, Step statementGenStep) {
        return new JobBuilder("statementGenJob", jobRepository).start(statementGenStep).build();
    }

    @Bean
    public Step statementGenStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                                  AccountBatchProcessor processor) {
        return new StepBuilder("statementGenStep", jobRepository).tasklet(processor, txManager).build();
    }

    // --- CBEXPORT: Data export ---
    @Bean
    public Job exportJob(JobRepository jobRepository, Step exportStep) {
        return new JobBuilder("exportJob", jobRepository).start(exportStep).build();
    }

    @Bean
    public Step exportStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                           ExportBatchProcessor processor) {
        return new StepBuilder("exportStep", jobRepository).tasklet(processor, txManager).build();
    }

    // --- CBIMPORT: Data import ---
    @Bean
    public Job importJob(JobRepository jobRepository, Step importStep) {
        return new JobBuilder("importJob", jobRepository).start(importStep).build();
    }

    @Bean
    public Step importStep(JobRepository jobRepository, PlatformTransactionManager txManager,
                           ImportBatchProcessor processor) {
        return new StepBuilder("importStep", jobRepository).tasklet(processor, txManager).build();
    }
}
