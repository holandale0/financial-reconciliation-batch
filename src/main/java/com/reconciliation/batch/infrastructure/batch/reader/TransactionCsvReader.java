package com.reconciliation.batch.infrastructure.batch.reader;

import com.reconciliation.batch.application.dto.TransactionDTO;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

@Configuration
public class TransactionCsvReader {

    @Value("${batch.input-file:input/transactions.csv}")
    private String inputFile;

    @Bean
    public FlatFileItemReader<TransactionDTO> transactionReader() {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("id", "amount", "status", "date");
        tokenizer.setDelimiter(",");

        DefaultLineMapper<TransactionDTO> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(new TransactionFieldSetMapper());

        return new FlatFileItemReaderBuilder<TransactionDTO>()
                .name("transactionReader")
                .resource(new FileSystemResource(inputFile))
                .linesToSkip(1)
                .lineMapper(lineMapper)
                .build();
    }
}
