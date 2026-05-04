package com.reconciliation.batch.infrastructure.persistence.repository;

import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.domain.repository.ReconciliationResultRepository;
import com.reconciliation.batch.infrastructure.persistence.entity.ReconciliationResultEntity;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public class ReconciliationResultRepositoryImpl implements ReconciliationResultRepository {

    private final SpringDataReconciliationResultRepository repository;

    public ReconciliationResultRepositoryImpl(SpringDataReconciliationResultRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(ReconciliationResult result) {
        ReconciliationResultEntity entity = ReconciliationResultEntity.builder()
                .transactionId(result.getTransactionId())
                .externalId(result.getExternalId())
                .amountInternal(result.getAmountInternal())
                .amountExternal(result.getAmountExternal())
                .statusInternal(result.getStatusInternal() != null ? result.getStatusInternal().name() : null)
                .statusExternal(result.getStatusExternal() != null ? result.getStatusExternal().name() : null)
                .result(result.getResult().name())
                .reason(result.getReason())
                .createdAt(LocalDateTime.now())
                .build();
        repository.save(entity);
    }
}
