package com.reconciliation.batch.domain.repository;

import com.reconciliation.batch.domain.enums.TransactionStatus;
import com.reconciliation.batch.domain.model.Transaction;

import java.util.Optional;

public interface TransactionRepository {
    Optional<Transaction> findByExternalId(String externalId);
    void save(Transaction transaction);
    void updateStatus(String id, TransactionStatus status);
}