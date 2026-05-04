package com.reconciliation.batch.infrastructure.persistence.repository;

import com.reconciliation.batch.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataTransactionRepository
        extends JpaRepository<TransactionEntity, String> {

    Optional<TransactionEntity> findByExternalId(String externalId);
}