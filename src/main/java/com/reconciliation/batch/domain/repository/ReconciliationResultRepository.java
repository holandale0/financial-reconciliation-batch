package com.reconciliation.batch.domain.repository;

import com.reconciliation.batch.domain.model.ReconciliationResult;

public interface ReconciliationResultRepository {
    void save(ReconciliationResult result);
}
