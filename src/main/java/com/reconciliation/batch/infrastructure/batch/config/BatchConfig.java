package com.reconciliation.batch.infrastructure.batch.config;

import com.reconciliation.batch.application.dto.TransactionDTO;
import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.infrastructure.batch.processor.TransactionProcessor;
import com.reconciliation.batch.infrastructure.batch.writer.ReconciliationWriter;
import com.reconciliation.batch.shared.exception.BusinessException;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.batch.item.support.CompositeItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

@Configuration
public class BatchConfig {

    @Value("${batch.chunk-size:100}")
    private int chunkSize;

    @Value("${batch.output-file:output/reconciliation-result.csv}")
    private String outputFile;

    @Bean
    public Job reconciliationJob(JobRepository jobRepository, Step reconciliationStep) {
        return new JobBuilder("reconciliationJob", jobRepository)
                .start(reconciliationStep)
                .build();
    }

    @Bean
    public Step reconciliationStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<TransactionDTO> transactionReader,
            TransactionProcessor processor,
            CompositeItemWriter<ReconciliationResult> compositeReconciliationWriter) {
        return new StepBuilder("reconciliationStep", jobRepository)
                .<TransactionDTO, ReconciliationResult>chunk(chunkSize, transactionManager)
                .reader(transactionReader)
                .processor(processor)
                .writer(compositeReconciliationWriter)
                .faultTolerant()
                .retryLimit(3)
                .retry(Exception.class)
                .skipLimit(10)
                .skip(BusinessException.class)
                .build();
    }

    @Bean
    public CompositeItemWriter<ReconciliationResult> compositeReconciliationWriter(
            ReconciliationWriter dbWriter,
            FlatFileItemWriter<ReconciliationResult> csvReconciliationWriter) {
        CompositeItemWriter<ReconciliationResult> composite = new CompositeItemWriter<>();
        composite.setDelegates(List.of(dbWriter, csvReconciliationWriter));
        return composite;
    }

    @Bean
    public FlatFileItemWriter<ReconciliationResult> csvReconciliationWriter() {
        String[] fieldNames = {
            "transactionId", "externalId", "amountInternal", "amountExternal",
            "statusInternal", "statusExternal", "result", "reason", "date"
        };
        String header = "TRANSACTION_ID,EXTERNAL_ID,AMOUNT_INTERNAL,AMOUNT_EXTERNAL," +
                        "STATUS_INTERNAL,STATUS_EXTERNAL,RESULT,REASON,DATE";

        BeanWrapperFieldExtractor<ReconciliationResult> extractor = new BeanWrapperFieldExtractor<>();
        extractor.setNames(fieldNames);

        DelimitedLineAggregator<ReconciliationResult> aggregator = new DelimitedLineAggregator<>();
        aggregator.setDelimiter(",");
        aggregator.setFieldExtractor(extractor);

        return new FlatFileItemWriterBuilder<ReconciliationResult>()
                .name("csvReconciliationWriter")
                .resource(new FileSystemResource(outputFile))
                .headerCallback(writer -> writer.write(header))
                .lineAggregator(aggregator)
                .shouldDeleteIfExists(true)
                .build();
    }
}
