package com.reconciliation.batch.domain.service;

import com.reconciliation.batch.domain.model.ReconciliationResult;
import com.reconciliation.batch.domain.model.Transaction;

public interface ReconciliationService {
    ReconciliationResult reconcile(Transaction internal, Transaction external);
}