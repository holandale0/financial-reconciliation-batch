package com.reconciliation.batch.application.usecase;

import com.reconciliation.batch.domain.gateway.ExternalTransactionGateway;
import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.domain.repository.TransactionRepository;
import com.reconciliation.batch.domain.service.ReconciliationService;
import org.springframework.stereotype.Component;

@Component
public class ProcessReconciliationUseCase {

    private final TransactionRepository repository;
    private final ReconciliationService service;
    private final ExternalTransactionGateway externalGateway;

    public ProcessReconciliationUseCase(
            TransactionRepository repository,
            ReconciliationService service,
            ExternalTransactionGateway externalGateway
    ) {
        this.repository = repository;
        this.service = service;
        this.externalGateway = externalGateway;
    }

    public ReconciliationResult execute(String externalId) {
        var internal = repository.findByExternalId(externalId).orElse(null);
        var external = externalGateway.findByExternalId(externalId);
        return service.reconcile(internal, external);
    }
}
