package com.reconciliation.batch.domain.gateway;

import com.reconciliation.batch.domain.model.Transaction;

public interface ExternalTransactionGateway {
    Transaction findByExternalId(String externalId);
}