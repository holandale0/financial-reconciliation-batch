package com.reconciliation.batch.infrastructure.batch.reader;

import com.reconciliation.batch.application.dto.TransactionDTO;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

public class TransactionFieldSetMapper implements FieldSetMapper<TransactionDTO> {

    @Override
    public TransactionDTO mapFieldSet(FieldSet fieldSet) throws BindException {
        return new TransactionDTO(
                fieldSet.readString("id"),
                fieldSet.readBigDecimal("amount"),
                fieldSet.readString("status")
        );
    }
}
