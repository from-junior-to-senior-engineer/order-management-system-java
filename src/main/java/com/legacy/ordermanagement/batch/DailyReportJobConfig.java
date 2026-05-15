package com.legacy.ordermanagement.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configuration for the Daily Report Spring Batch job.
 * Defines the job flow: read orders → process → write CSV.
 */
@Configuration
public class DailyReportJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final OrderItemReader orderItemReader;
    private final OrderReportProcessor orderReportProcessor;
    private final OrderReportWriter orderReportWriter;

    public DailyReportJobConfig(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager,
                                OrderItemReader orderItemReader,
                                OrderReportProcessor orderReportProcessor,
                                OrderReportWriter orderReportWriter) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.orderItemReader = orderItemReader;
        this.orderReportProcessor = orderReportProcessor;
        this.orderReportWriter = orderReportWriter;
    }

    @Bean
    public Step dailyReportStep() {
        return new StepBuilder("dailyReportStep", jobRepository)
                .chunk(10, transactionManager)
                .reader(orderItemReader)
                .processor(orderReportProcessor)
                .writer(orderReportWriter)
                .build();
    }

    @Bean
    public Job dailyReportJob(@Qualifier("dailyReportStep") Step dailyReportStep) {
        return new JobBuilder("dailyReportJob", jobRepository)
                .start(dailyReportStep)
                .build();
    }
}
