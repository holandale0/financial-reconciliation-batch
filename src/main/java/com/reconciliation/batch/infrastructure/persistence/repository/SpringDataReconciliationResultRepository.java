package com.reconciliation.batch.infrastructure.persistence.repository;

import com.reconciliation.batch.infrastructure.persistence.entity.ReconciliationResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataReconciliationResultRepository
        extends JpaRepository<ReconciliationResultEntity, String> {
}
