package com.reconciliation.batch.application.mapper;

import com.reconciliation.batch.application.dto.TransactionDTO;
import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.model.Transaction;

import java.time.LocalDateTime;

public class TransactionMapper {

    public static Transaction toDomain(TransactionDTO dto) {
        return new Transaction(
            null,
            dto.externalId(),
            dto.amount(),
            TransactionStatus.valueOf(dto.status()),
            LocalDateTime.now()
        );
    }
}