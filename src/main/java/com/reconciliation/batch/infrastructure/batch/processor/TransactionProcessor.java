package com.reconciliation.batch.infrastructure.batch.processor;

import com.reconciliation.batch.application.dto.TransactionDTO;
import com.reconciliation.batch.application.usecase.ProcessReconciliationUseCase;
import com.reconciliation.batch.domain.model.ReconciliationResult;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class TransactionProcessor
        implements ItemProcessor<TransactionDTO, ReconciliationResult> {

    private final ProcessReconciliationUseCase useCase;

    public TransactionProcessor(ProcessReconciliationUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public ReconciliationResult process(TransactionDTO item) {
        return useCase.execute(item.externalId());
    }
}